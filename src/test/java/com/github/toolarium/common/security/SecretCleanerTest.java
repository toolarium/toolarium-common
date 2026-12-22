/*
 * SecretCleanerTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;


/**
 * Tests the {@link SecretCleaner}.
 *
 * @author patrick
 */
public class SecretCleanerTest {

    /**
     * Test the action is executed only once if the handle is run several times.
     */
    @Test
    public void testExplicitRun() {
        final Object obj = new Object();
        final AtomicInteger counter = new AtomicInteger();
        Runnable handle = SecretCleaner.register(obj, counter::incrementAndGet);
        assertEquals(0, counter.get());

        handle.run();
        handle.run();
        assertEquals(1, counter.get());
    }


    /**
     * Test the action is executed as soon as the object is garbage collected.
     *
     * @throws InterruptedException in case of interrupt
     */
    @Test
    public void testRunAfterGarbageCollection() throws InterruptedException {
        final CountDownLatch latch = new CountDownLatch(1);
        SecretCleaner.register(new Object(), latch::countDown);

        boolean executed = false;
        for (int i = 0; i < 100 && !executed; i++) {
            System.gc(); // CHECKSTYLE IGNORE THIS LINE
            executed = latch.await(100, TimeUnit.MILLISECONDS);
        }
        assertTrue(executed, "action was not executed");
    }
}
