/*
 * UuidUtilTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * Test the {@link UuidUtil}.
 *
 * @author patrick
 */
public class UuidUtilTest {
    private static final Logger LOG = LoggerFactory.getLogger(UuidUtilTest.class);


    /**
     * Test that getInstance always returns the same singleton.
     */
    @Test
    public void testSingleton() {
        assertSame(UuidUtil.getInstance(), UuidUtil.getInstance());
    }


    /**
     * Test that newMessageId returns a valid UUID v7 string in canonical form.
     */
    @Test
    public void testNewMessageIdFormat() {
        for (int i = 0; i < 20; i++) {
            String id = UuidUtil.getInstance().newMessageId();
            assertNotNull(id);
            assertTrue(id.matches("[0-9a-f]{8}-[0-9a-f]{4}-7[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}"), "Unexpected format: " + id);
        }
    }


    /**
     * Test that newUUID returns a UUID with version 7 and RFC variant.
     */
    @Test
    public void testVersionAndVariant() {
        UUID uuid = UuidUtil.getInstance().newUUID(System.currentTimeMillis());
        if (LOG.isDebugEnabled()) {
            LOG.debug("Generated UUID v7: {}", uuid);
        }
        assertEquals(7, uuid.version(), "Expected version 7");
        assertEquals(2, uuid.variant(), "Expected RFC variant (2)");
    }


    /**
     * Test that getTimestamp extracts the same timestamp that was passed to newUUID.
     */
    @Test
    public void testTimestampRoundtrip() {
        long[] timestamps = {0L, 1L, 1_000L, System.currentTimeMillis(), Long.MAX_VALUE >>> 16};
        for (long ts : timestamps) {
            UUID uuid = UuidUtil.getInstance().newUUID(ts);
            assertEquals(ts, UuidUtil.getInstance().getTimestamp(uuid), "Timestamp roundtrip failed for: " + ts);
        }
    }


    /**
     * Test that UUIDs generated for strictly increasing timestamps are ordered accordingly
     * by their natural UUID comparison (most significant bits first).
     */
    @Test
    public void testTimestampOrdering() {
        long base = System.currentTimeMillis();
        List<UUID> uuids = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            uuids.add(UuidUtil.getInstance().newUUID(base + i));
        }

        for (int i = 0; i < uuids.size() - 1; i++) {
            UUID a = uuids.get(i);
            UUID b = uuids.get(i + 1);
            assertTrue(a.compareTo(b) < 0, "UUID for t=" + (base + i) + " must sort before t=" + (base + i + 1));
            assertTrue(a.toString().compareTo(b.toString()) < 0, "String form must also be ordered");
        }
    }


    /**
     * Test that newMessageId produces no duplicates across many calls.
     */
    @Test
    public void testUniqueness() {
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < 10_000; i++) {
            String id = UuidUtil.getInstance().newMessageId();
            assertTrue(ids.add(id), "Duplicate id generated: " + id);
        }
    }


    /**
     * Test that the random bits within the same millisecond vary (not all zero).
     */
    @Test
    public void testRandomBitsVary() {
        long ts = System.currentTimeMillis();
        Set<UUID> uuids = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            uuids.add(UuidUtil.getInstance().newUUID(ts));
        }
        assertTrue(uuids.size() > 90, "Random bits show too little variation: only " + uuids.size() + " distinct values");
    }


    /**
     * Test that the timestamp embedded in newMessageId is close to the current system time.
     */
    @Test
    public void testMessageIdTimestampIsCurrentTime() {
        long before = System.currentTimeMillis();
        UUID uuid = UUID.fromString(UuidUtil.getInstance().newMessageId());
        long after = System.currentTimeMillis();

        long embedded = UuidUtil.getInstance().getTimestamp(uuid);
        assertTrue(embedded >= before && embedded <= after,
                "Embedded timestamp " + embedded + " not in [" + before + ", " + after + "]");
    }
}
