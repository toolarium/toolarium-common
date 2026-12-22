/*
 * CompareMaps.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.compare.map;

import com.github.toolarium.common.compare.map.impl.MapDifference;
import com.github.toolarium.common.compare.map.impl.SortedMapDifference;
import com.github.toolarium.common.compare.map.impl.ValueDifference;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentSkipListMap;


/**
 * Implements the functionality to compare two maps.
 * 
 * @author patrick
 */
public final class CompareMaps {
    /** Marks a key which is not present, to distinguish it from a null value */
    private static final Object NOT_PRESENT = new Object();

    
    /**
     * Private class, the only instance of the singelton which will be created by accessing the holder class.
     */
    private static final class HOLDER {
        static final CompareMaps INSTANCE = new CompareMaps();
    }

    
    /**
     * Constructor
     */
    private CompareMaps() {
        // NOP
    }

    
    /**
     * Get the instance
     *
     * @return the instance
     */
    public static CompareMaps getInstance() {
        return HOLDER.INSTANCE;
    }

    
    /**
     * Compare two maps: The difference is an immutable snapshot of the state of the maps at the time this method is called. It
     * will never change, even if the maps change at a later time.
     *
     * <p>Since this method uses {@code HashMap} instances internally, the keys of
     * the supplied maps must be well-behaved with respect to {@link Object#equals} and {@link Object#hashCode}.
     * A key which one map can not hold (e.g. a {@code null} key and a {@code TreeMap} with natural ordering) is
     * treated as not present in that map. Whether a key of the left map is present in the right map is always decided
     * by the lookup of the right map (e.g. a case-insensitive {@code TreeMap}), a key of the right map is only on the
     * right side if no key of the left map matched it. In case the left map is a {@code SortedMap} the result maps
     * are sorted by its comparator, {@code null} keys are sorted first. In case one of the maps is an
     * {@code IdentityHashMap} (and the left map is not sorted) the result maps compare the keys by identity.
     *
     * <p>Be aware, in case the left map is a {@code SortedMap} its comparator is also used for the keys which are only
     * in the right map: a key which it can not compare with the other keys (e.g. an incompatible type) results in the
     * exception of the comparator, usually a {@code ClassCastException}. Keys which it treats as equal (e.g. {@code "A"}
     * and {@code "a"} in case of a case-insensitive comparator) are merged into one entry.
     *
     * <p>The right map can be changed by other threads if it supports it (e.g. a {@code ConcurrentHashMap}): a key which
     * is removed or added during the comparison is either compared with its value or treated as not present.
     *
     * @param <K> the key
     * @param <V> the value
     * @param left the map to treat as the "left" map for purposes of comparison
     * @param right the map to treat as the "right" map for purposes of comparison
     * @return the difference between the two maps
     */
    @SuppressWarnings("unchecked")
    public <K, V> IMapDifference<K, V> compare(Map<? extends K, ? extends V> left, Map<? extends K, ? extends V> right) {
        if (left instanceof SortedMap) {
            final SortedMap<K, ? extends V> sortedLeft = (SortedMap<K, ? extends V>) left;
            Comparator<? super K> comparator = nullSafeComparator(sortedLeft.comparator());
            final SortedMap<K, V> onlyOnLeft = new TreeMap<>(comparator);
            final SortedMap<K, V> onlyOnRight = new TreeMap<>(comparator);
            final SortedMap<K, V> onBoth = new TreeMap<>(comparator);
            final SortedMap<K, IValueDifference<V>> differences = new TreeMap<>(comparator);
            compare(left, right, onlyOnLeft, onlyOnRight, onBoth, differences);
            return new SortedMapDifference<K, V>(onlyOnLeft, onlyOnRight, onBoth, differences);
        }

        if (left instanceof IdentityHashMap || right instanceof IdentityHashMap) {
            // keys which are equal but not identical must not collapse in the result
            final Map<K, V> onlyOnLeft = new IdentityHashMap<>();
            final Map<K, V> onlyOnRight = new IdentityHashMap<>();
            final Map<K, V> onBoth = new IdentityHashMap<>();
            final Map<K, IValueDifference<V>> differences = new IdentityHashMap<>();
            compare(left, right, onlyOnLeft, onlyOnRight, onBoth, differences);
            return new MapDifference<K, V>(onlyOnLeft, onlyOnRight, onBoth, differences);
        }

        final Map<K, V> onlyOnLeft = new LinkedHashMap<>();
        final Map<K, V> onlyOnRight = new LinkedHashMap<>();
        final Map<K, V> onBoth = new LinkedHashMap<>();
        final Map<K, IValueDifference<V>> differences = new LinkedHashMap<>();
        compare(left, right, onlyOnLeft, onlyOnRight, onBoth, differences);
        return new MapDifference<K, V>(onlyOnLeft, onlyOnRight, onBoth, differences);
    }

    
    /**
     * Compare: the presence of a left key is checked with the lookup of the right map and the matched right keys are
     * tracked with the same semantics, so a key pair is either matched or reported on its own side, never both.
     *
     * @param <K> the key
     * @param <V> the value
     * @param left the left map
     * @param right the right map
     * @param onlyOnLeft only on left side
     * @param onlyOnRight only on right side
     * @param onBoth on both side
     * @param differences the differences
     */
    private <K, V> void compare(Map<? extends K, ? extends V> left, Map<? extends K, ? extends V> right, 
                                Map<K, V> onlyOnLeft, Map<K, V> onlyOnRight, Map<K, V> onBoth, Map<K, IValueDifference<V>> differences) {
        if (right == null) {
            if (left != null) {
                onlyOnLeft.putAll(left);
            }
            return;
        }

        final Set<Object> matchedRightKeys = newKeySet(right);
        final Set<Object> missingRightKeys = newKeySet(right);
        if (left != null) {
            for (Entry<? extends K, ? extends V> entry : left.entrySet()) {
                K leftKey = entry.getKey();
                V leftValue = entry.getValue();
                
                final Object value = getValue(right, leftKey);
                if (value != NOT_PRESENT) {
                    matchedRightKeys.add(leftKey);
                    @SuppressWarnings("unchecked")
                    final V rightValue = (V) value;
    
                    if ((leftValue == null && rightValue == null) || (leftValue != null && leftValue.equals(rightValue))) {
                        onBoth.put(leftKey, leftValue);
                    } else {
                        differences.put(leftKey, new ValueDifference<V>(leftValue, rightValue));
                    } 
                } else {
                    addMissingKey(right, missingRightKeys, leftKey);
                    onlyOnLeft.put(leftKey, leftValue);
                }
            }
        }

        for (Entry<? extends K, ? extends V> entry : right.entrySet()) {
            // a key which was missing before was added by another thread in the meantime: it is already reported on the left side
            if (!matchedRightKeys.contains(entry.getKey()) && !missingRightKeys.contains(entry.getKey())) {
                onlyOnRight.put(entry.getKey(), entry.getValue());
            }
        }
    }


    /**
     * Create an empty key set which uses the same key semantics as the given map, e.g. the comparator of a
     * {@link SortedMap} or the identity of an {@link IdentityHashMap}.
     *
     * @param map the map
     * @return the new empty key set
     */
    @SuppressWarnings("unchecked")
    private static Set<Object> newKeySet(Map<?, ?> map) {
        if (map instanceof SortedMap) {
            return new TreeSet<Object>((Comparator<Object>) ((SortedMap<?, ?>) map).comparator());
        }

        if (map instanceof IdentityHashMap) {
            return Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
        }

        return new HashSet<Object>();
    }


    /**
     * Remember a key which is missing in the given map. This is only necessary for a map which can be changed by other
     * threads: in any other map a missing key can not appear later.
     *
     * @param map the map
     * @param missingKeys the missing keys, with the same key semantics as the map
     * @param key the missing key
     */
    private static void addMissingKey(Map<?, ?> map, Set<Object> missingKeys, Object key) {
        if (!(map instanceof ConcurrentMap)) {
            return;
        }

        try {
            missingKeys.add(key);
        } catch (NullPointerException | ClassCastException e) {
            // NOP: the map can not hold this key, so it can not be added by another thread
        }
    }


    /**
     * Get the value of a key. The value is read before the presence of the key is checked, so that a key which is removed
     * by another thread is not treated as present with a {@code null} value. In case the map can not hold the key (e.g. a {@code null} key in a
     * {@code TreeMap} with natural ordering or a key of an incompatible type), the key is treated as not present.
     *
     * @param map the map
     * @param key the key
     * @return the value (can be null) or {@link #NOT_PRESENT} if the map does not contain the key
     */
    private Object getValue(Map<?, ?> map, Object key) {
        try {
            // getOrDefault with a marker object is not possible: a map can restrict the default value to its value type
            final Object value = map.get(key);
            if (value == null && (map instanceof ConcurrentHashMap || map instanceof ConcurrentSkipListMap || !map.containsKey(key))) {
                // the concurrent maps of the JDK can not hold null values
                return NOT_PRESENT;
            }

            if (value == null) {
                // best effort, an atomic lookup is not possible for a map with null values: a null value or the key was added by another thread in the meantime
                return map.get(key);
            }

            return value;
        } catch (NullPointerException | ClassCastException e) {
            // the map can not hold this key, so it is not present
            return NOT_PRESENT;
        }
    }


    /**
     * Get a comparator for the sorted result maps. A comparator is returned which sorts {@code null} keys first and all
     * other keys by the given comparator (or by natural ordering in case of a {@code null} comparator), so that
     * {@code null} keys of the other map can be held.
     *
     * @param <K> the key
     * @param comparator the comparator of the sorted map or null for natural ordering
     * @return the comparator to use
     */
    @SuppressWarnings("unchecked")
    private static <K> Comparator<? super K> nullSafeComparator(Comparator<? super K> comparator) {
        if (comparator != null) {
            return Comparator.nullsFirst(comparator);
        }

        Comparator<Object> naturalOrder = (a, b) -> ((Comparable<Object>) a).compareTo(b);
        return Comparator.nullsFirst(naturalOrder);
    }
}
