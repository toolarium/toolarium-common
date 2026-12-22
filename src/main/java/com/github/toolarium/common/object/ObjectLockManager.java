/*
 * ObjectLockManager.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.object;

import com.github.toolarium.common.statistic.StatisticCounter;
import com.github.toolarium.common.util.DateUtil;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * Defines the object lock manager
 * 
 * @author patrick
 */
public class ObjectLockManager implements IObjectLockManager, Serializable {
    private static final long serialVersionUID = -5129430604369864926L;
    private static final Logger LOG = LoggerFactory.getLogger(ObjectLockManager.class);
    private static final long CLEANUP_AFTER_UNLOCK_INTERVAL_NANOS = 1_000_000_000L;
    private static final long MAX_UNLOCK_TIMEOUT_NANOS = Long.MAX_VALUE / 2; // about 146 years, keeps the comparisons overflow-safe
    private volatile Integer lockSize;
    private transient Map<Object, Long> lockMap;
    private transient Map<Object, UnlockedElement> unlockMap;
    private transient TreeSet<UnlockedElement> unlockExpirations; // the entries of the unlock map, the next to expire first
    private transient long unlockSequence;
    private final StatisticCounter lockStatistic;
    private final StatisticCounter unlockStatistic;
    private final StatisticCounter ignoreLockStatistic;
    private volatile long lockSizeReachedCounter;
    private volatile Long unlockTimeout;
    private transient volatile boolean isInitialized;
    private volatile boolean cleanupAfterUnlock;
    private transient Long lastCleanupAfterUnlock; // based on System.nanoTime, null if there was no cleanup yet
    private transient ReadWriteLock rwLock = new ReentrantReadWriteLock();


    /**
     * Constructor
     */
    public ObjectLockManager() {
        this(null, null);
    }

    
    /**
     * Constructor
     * 
     * @param lockSize defines the lock size
     * @param unlockTimeout the timeout after unlock an object is still not be able to lock
     */
    public ObjectLockManager(Integer lockSize, Long unlockTimeout) {
        this.lockSize = null;
        this.lockMap = null;
        this.unlockMap = null;
        this.lockStatistic = new StatisticCounter();
        this.unlockStatistic = new StatisticCounter();
        this.ignoreLockStatistic = new StatisticCounter();
        this.lockSizeReachedCounter = 0;
        this.unlockTimeout = unlockTimeout;
        this.isInitialized = false;
        this.cleanupAfterUnlock = true;
        
        setObjectLockSize(lockSize);
    }


    /**
     * @see com.github.toolarium.common.object.IObjectLockManager#setObjectLockSize(Integer)
     */
    @Override
    public IObjectLockManager setObjectLockSize(Integer lockSize) throws IllegalArgumentException {
        if (lockSize != null && lockSize < 0) {
            throw new IllegalArgumentException("Invalid lock size!");
        }
        
        this.lockSize = lockSize;
        return this;
    }


    /**
     * Sets the unlock timeout. In case the timeout is set to null, the blocked unlocked elements are released.
     *
     * @see com.github.toolarium.common.object.IObjectLockManager#setUnlockTimeout(java.lang.Long)
     */
    @Override
    public IObjectLockManager setUnlockTimeout(Long unlockTimeout) {
        if (unlockTimeout != null && unlockTimeout < 0) {
            throw new IllegalArgumentException("Invalid timeout!");
        }

        rwLock.writeLock().lock();
        try {
            this.unlockTimeout = unlockTimeout;
            if (unlockTimeout == null && unlockMap != null) {
                // without unlock timeout the entries are never checked or removed again
                unlockMap.clear();
                unlockExpirations.clear();
            }
        } finally {
            rwLock.writeLock().unlock();
        }

        return this;
    }


    /**
     * If the given list or one of its elements throws an exception, no element is locked by this call and the
     * exception is passed to the caller.
     *
     * @see com.github.toolarium.common.object.IObjectLockManager#lock(java.util.List)
     */
    @Override
    public <L extends Serializable> List<L> lock(List<L> theObjectLockList) {
        rwLock.writeLock().lock();
        final List<L> resultList = new ArrayList<L>();
        boolean completed = false;
        try {
            if (!isInitialized) {
                init();
            }

            long unlockStatisticCounter = 0;
            long ignoreStatisticCounter = 0;
            final Integer currentLockSize = lockSize;
            if (currentLockSize != null && currentLockSize == 0) {
                // lock size 0: nothing can be locked
                if (theObjectLockList != null && !theObjectLockList.isEmpty()) {
                    lockSizeReachedCounter++;
                }
            } else if (theObjectLockList != null && lockMap != null) {
                int numberOfLockedElements = 0;
                Iterator<L> lockIterator = theObjectLockList.iterator();
                while (lockIterator.hasNext()) {
                    L lock = lockIterator.next();
                    if (lock == null) {
                        continue; // null elements can not be locked, they are ignored
                    }

                    UnlockedElement unlockedElement = null;
                    if (unlockTimeout != null) {
                        unlockedElement = unlockMap.get(lock); // check unlock cache
                        if (unlockedElement != null && unlockedElement.isExpired(System.nanoTime())) {
                            unlockMap.remove(lock); // its too old
                            unlockExpirations.remove(unlockedElement);
                            unlockedElement = null;
                        }
                    }

                    if (unlockedElement != null) { // hit found in unlock cache, ignore it
                        unlockStatisticCounter++;
                        if (LOG.isDebugEnabled()) {
                            LOG.debug("Found key in blocked unlock list: " + lock);
                        }
                    } else if (lockMap.containsKey(lock)) { // lock found in lock map, ignore it
                        ignoreStatisticCounter++;
                        if (LOG.isDebugEnabled()) {
                            LOG.debug("Key already locked: " + lock);
                        }
                    } else {
                        long timestamp = System.currentTimeMillis();
                        resultList.add(lock);
                        lockMap.put(lock, timestamp);
                        numberOfLockedElements++;

                        if (LOG.isDebugEnabled()) {
                            LOG.debug("Add lock (" + DateUtil.getInstance().toTimestampString(new Date(timestamp)) + "): " + lock);
                        }
                    }

                    if (currentLockSize != null && currentLockSize <= numberOfLockedElements) {
                        // max of locks reached: count it only if elements are left unlocked because of the limit
                        if (lockIterator.hasNext()) {
                            if (LOG.isDebugEnabled()) {
                                LOG.debug("Max lock size reached: " + numberOfLockedElements);
                            }

                            lockSizeReachedCounter++;
                        }
                        break;
                    }
                }
            }

            unlockStatistic.add(unlockStatisticCounter);
            ignoreLockStatistic.add(ignoreStatisticCounter);
            lockStatistic.add(resultList.size());
            completed = true;
            return resultList;
        } finally {
            try {
                if (!completed) {
                    releaseLocks(resultList); // the caller does not get the list, nobody could unlock the elements
                }
            } finally {
                rwLock.writeLock().unlock();
            }
        }
    }


    /**
     * @see com.github.toolarium.common.object.IObjectLockManager#unlock(java.util.List)
     */
    @Override
    public <L extends Serializable> List<L> unlock(List<L> theObjectLockList) {
        rwLock.writeLock().lock();
        try {
            if (!isInitialized) {
                init();
            }

            if (theObjectLockList == null || lockMap == null) {
                return theObjectLockList;
            }

            final Long currentUnlockTimeout = unlockTimeout; // read once, it may be changed concurrently
            boolean addedToUnlockMap = false;
            for (L lock : theObjectLockList) {
                if (lock == null) {
                    continue; // null elements are never locked, they are ignored
                }

                Long timestamp = lockMap.remove(lock);

                if (currentUnlockTimeout != null && timestamp != null) {
                    addToUnlockMap(lock, currentUnlockTimeout); // set to unlock map cache
                    addedToUnlockMap = true;

                    if (LOG.isDebugEnabled()) {
                        LOG.debug("Removed lock (" + DateUtil.getInstance().toTimestampString(new Date(timestamp)) + "): " + lock);
                    }
                }
            }

            // cleanup at most once per second: lock checks the unlock timeout itself, the cleanup only frees memory
            final long now = System.nanoTime();
            if (addedToUnlockMap && cleanupAfterUnlock
                    && (lastCleanupAfterUnlock == null || (now - lastCleanupAfterUnlock) >= CLEANUP_AFTER_UNLOCK_INTERVAL_NANOS)) {
                lastCleanupAfterUnlock = now;
                cleanup();
            }

            return theObjectLockList;
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    
    /**
     * Define if the cleanup of unlock timeout should be forced after an unlock. It runs at most once per second.
     *
     * @param cleanupAfterUnlock true or false
     */
    public void cleanupAfterUnlock(boolean cleanupAfterUnlock) {
        this.cleanupAfterUnlock = cleanupAfterUnlock;
    }

    
    /**
     * Cleanup too old unlock elements. Only the expired elements are visited.
     */
    public void cleanup() {
        rwLock.writeLock().lock();
        try {
            if (unlockExpirations == null) {
                return;
            }

            final long now = System.nanoTime();
            while (!unlockExpirations.isEmpty() && unlockExpirations.first().isExpired(now)) {
                unlockMap.remove(unlockExpirations.pollFirst().element);
            }
        } finally {
            rwLock.writeLock().unlock();
        }
    }


    /**
     * @see com.github.toolarium.common.object.IObjectLockManager#releaseResource()
     */
    @Override
    public void releaseResource() {
        rwLock.writeLock().lock();
        try {
            this.lockMap = null;
            this.unlockMap = null;
            this.unlockExpirations = null;
            this.isInitialized = false;
        } finally {
            rwLock.writeLock().unlock();
        }
    }


    /**
     * @see com.github.toolarium.common.object.IObjectLockManager#getLockStatistic()
     */
    @Override
    public StatisticCounter getLockStatistic() {
        return lockStatistic;
    }


    /**
     * @see com.github.toolarium.common.object.IObjectLockManager#getUnlockStatistic()
     */
    @Override
    public StatisticCounter getUnlockStatistic() {
        return unlockStatistic;
    }


    /**
     * @see com.github.toolarium.common.object.IObjectLockManager#getIgnoreLockStatistic()
     */
    @Override
    public StatisticCounter getIgnoreLockStatistic() {
        return ignoreLockStatistic;
    }


    /**
     * @see com.github.toolarium.common.object.IObjectLockManager#getNumberOfLockSizeReached()
     */
    @Override
    public long getNumberOfLockSizeReached() {
        return lockSizeReachedCounter;
    }


    /**
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        int lockMapSize = 0;
        int unlockMapSize = 0;
        boolean initialized;
        rwLock.readLock().lock();
        try {
            final Map<Object, Long> currentLockMap = lockMap;
            if (currentLockMap != null) {
                lockMapSize = currentLockMap.size();
            }

            final Map<Object, UnlockedElement> currentUnlockMap = unlockMap;
            if (currentUnlockMap != null) {
                unlockMapSize = currentUnlockMap.size();
            }
            initialized = isInitialized;
        } finally {
            rwLock.readLock().unlock();
        }

        double lockAvg = lockStatistic.getAverage();
        return "ObjectLockManager [isInitialized=" + initialized 
                + ", lockSize=" + lockSize + ", lockMap=" + lockMapSize + ", unlockMap=" + unlockMapSize
                + ", lockStatistic=" + lockAvg + ", ignoreLockStatistic=" + ignoreLockStatistic 
                + ", unlockStatistic=" + unlockStatistic 
                + ", lockSizeReachedCounter=" + lockSizeReachedCounter + "]";
    }


    /**
     * Initialize
     */
    protected void init() {
        if (isInitialized) {
            return;
        }

        if (LOG.isDebugEnabled()) {
            LOG.debug("Initialize...");
        }
        
        if (lockMap == null) {
            this.lockMap = new ConcurrentHashMap<Object, Long>();
        }
        
        if (unlockMap == null) {
            this.unlockMap = new ConcurrentHashMap<Object, UnlockedElement>();
            this.unlockExpirations = new TreeSet<UnlockedElement>();
        }
        
        this.isInitialized = true;
    }


    /**
     * Releases the elements which were locked by a failed lock call. The caller must hold the write lock.
     *
     * @param elements the elements to release
     */
    private void releaseLocks(List<?> elements) {
        for (Object element : elements) {
            try {
                lockMap.remove(element);
            } catch (RuntimeException e) {
                // the original exception is passed to the caller, continue with the other elements
                if (LOG.isDebugEnabled()) {
                    LOG.debug("Could not release the lock: {}", e.getMessage(), e);
                }
            }
        }
    }


    /**
     * Adds an unlocked element to the unlock map, it can not be locked again until the timeout is expired. A very
     * large timeout is limited to about 146 years. The caller must hold the write lock.
     *
     * @param element the unlocked element
     * @param timeout the unlock timeout in milliseconds
     */
    private void addToUnlockMap(Object element, long timeout) {
        final long timeoutNanos = Math.min(MAX_UNLOCK_TIMEOUT_NANOS, TimeUnit.MILLISECONDS.toNanos(Math.max(0L, timeout)));
        final UnlockedElement unlockedElement = new UnlockedElement(element, System.nanoTime() + timeoutNanos, unlockSequence++);
        final UnlockedElement previous = unlockMap.put(element, unlockedElement);
        if (previous != null) {
            unlockExpirations.remove(previous);
        }
        unlockExpirations.add(unlockedElement);
    }


    /**
     * Writes the state under the lock, so that a consistent snapshot is serialized.
     *
     * @param out the object output stream
     * @throws IOException if an I/O error occurs
     */
    private void writeObject(ObjectOutputStream out) throws IOException {
        rwLock.readLock().lock();
        try {
            out.defaultWriteObject();
        } finally {
            rwLock.readLock().unlock();
        }
    }


    /**
     * Restores the transient state after deserialization: the lock is re-created and the (transient) lock maps
     * are initialized again on the next lock or unlock call.
     *
     * @param in the object input stream
     * @throws IOException if an I/O error occurs
     * @throws ClassNotFoundException if the class cannot be found
     */
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        rwLock = new ReentrantReadWriteLock();
        isInitialized = false;
        lockMap = null;
        unlockMap = null;
    }


    /**
     * Defines an unlocked element with its expiration, ordered by the expiration.
     *
     * @author patrick
     */
    private static final class UnlockedElement implements Comparable<UnlockedElement> {
        private final Object element;
        private final long expirationNanos;
        private final long sequence;


        /**
         * Constructor for UnlockedElement
         *
         * @param element the element
         * @param expirationNanos the expiration, based on {@link System#nanoTime()}
         * @param sequence the unique sequence to distinguish elements with the same expiration
         */
        private UnlockedElement(Object element, long expirationNanos, long sequence) {
            this.element = element;
            this.expirationNanos = expirationNanos;
            this.sequence = sequence;
        }


        /**
         * Checks if the element is expired. The difference is compared, since {@link System#nanoTime()} may overflow.
         *
         * @param now the current value of {@link System#nanoTime()}
         * @return true if it is expired
         */
        private boolean isExpired(long now) {
            return expirationNanos - now <= 0;
        }


        /**
         * @see java.lang.Comparable#compareTo(java.lang.Object)
         */
        @Override
        public int compareTo(UnlockedElement other) {
            final int result = Long.signum(expirationNanos - other.expirationNanos);
            if (result != 0) {
                return result;
            }
            return Long.compare(sequence, other.sequence);
        }


        /**
         * @see java.lang.Object#hashCode()
         */
        @Override
        public int hashCode() {
            return Long.hashCode(sequence);
        }


        /**
         * The sequence is unique, so an element is only equal to itself.
         *
         * @see java.lang.Object#equals(java.lang.Object)
         */
        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }
}
