/*
 * UuidUtil.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.util;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;


/**
 * Generates time-ordered message ids as UUID version 7 (RFC 9562): 48 bit unix timestamp in milliseconds,
 * followed by 74 random bits. Ids of later milliseconds sort after ids of earlier milliseconds, which keeps
 * database indexes on the message id compact. The random bits are taken from {@link ThreadLocalRandom}
 * (no lock contention); the ids are unique but not meant to be unguessable.
 *
 * @author patrick
 */
public final class UuidUtil {
    private static final int TIMESTAMP_SHIFT = 16;
    private static final long VERSION_7 = 0x7000L;
    private static final long RANDOM_A_MASK = 0x0FFFL;
    private static final long RANDOM_B_MASK = 0x3FFFFFFFFFFFFFFFL;
    private static final long VARIANT_RFC = 0x8000000000000000L;


    /**
     * Private class, the only instance of the singleton which will be created by accessing the holder class.
     */
    private static final class HOLDER {
        static final UuidUtil INSTANCE = new UuidUtil();
    }


    /**
     * Constructor
     */
    private UuidUtil() {
        // NOP
    }


    /**
     * Get the instance.
     *
     * @return the instance
     */
    public static UuidUtil getInstance() {
        return HOLDER.INSTANCE;
    }


    /**
     * Create a new message id as UUID version 7 string.
     *
     * @return the new message id
     */
    public String newMessageId() {
        return newUUID(System.currentTimeMillis()).toString();
    }


    /**
     * Create a new UUID version 7 for the given timestamp.
     *
     * @param timestamp the unix timestamp in milliseconds
     * @return the new UUID
     */
    public UUID newUUID(long timestamp) {
        final ThreadLocalRandom random = ThreadLocalRandom.current();
        final long mostSignificantBits = (timestamp << TIMESTAMP_SHIFT) | VERSION_7 | (random.nextLong() & RANDOM_A_MASK);
        final long leastSignificantBits = (random.nextLong() & RANDOM_B_MASK) | VARIANT_RFC;
        return new UUID(mostSignificantBits, leastSignificantBits);
    }


    /**
     * Get the unix timestamp in milliseconds embedded in a UUID version 7.
     *
     * @param uuid the UUID version 7
     * @return the unix timestamp in milliseconds
     */
    public long getTimestamp(UUID uuid) {
        return uuid.getMostSignificantBits() >>> TIMESTAMP_SHIFT;
    }
}
