/*
 * SecuredSecretValueTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.security.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.toolarium.common.security.SecureSecret;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;


/**
 * Test the {@link SecuredSecretValue}.
 *
 * @author patrick
 */
public class SecuredSecretValueTest {
    private static final String MASK = "...";

    /**
     * The previous secret is destroyed when a new one is set
     */
    @Test
    public void testSetValueDestroysPreviousSecret() {
        try (SecuredSecretValue value = new SecuredSecretValue("old".toCharArray())) {
            SecureSecret previous = value.getValue();
            SecureSecret next = new SecureSecret("new".toCharArray());
            value.setValue(next, MASK);
            assertTrue(previous.isDestroyed());
            assertFalse(next.isDestroyed());
            assertEquals("new", value.useChars(String::new));

            // setting the same secret again must not destroy it
            value.setValue(next);
            assertFalse(next.isDestroyed());
        }
    }


    /**
     * After close a new secret must not be accepted, otherwise a live secret would be held while isDestroyed() returns true
     */
    @Test
    public void testSetValueAfterCloseIsRefused() {
        SecuredSecretValue value = new SecuredSecretValue("old".toCharArray());
        value.close();
        assertTrue(value.isDestroyed());

        SecureSecret next = new SecureSecret("new".toCharArray());
        try {
            assertThrows(IllegalStateException.class, () -> value.setValue(next));
            assertThrows(IllegalStateException.class, () -> value.setValue(next, MASK));
            assertTrue(value.isDestroyed());
            assertNull(value.getValue());
            assertFalse(next.isDestroyed());
        } finally {
            next.destroy();
        }
    }


    /**
     * After setValue(null) the value is destroyed and a new secret must not be accepted
     */
    @Test
    public void testSetValueAfterSetNullIsRefused() {
        SecuredSecretValue value = new SecuredSecretValue("old".toCharArray());
        SecureSecret old = value.getValue();
        value.setValue(null);
        assertTrue(value.isDestroyed());
        assertTrue(old.isDestroyed());

        SecureSecret next = new SecureSecret("new".toCharArray());
        try {
            assertThrows(IllegalStateException.class, () -> value.setValue(next));
            assertThrows(IllegalStateException.class, () -> value.setValue(next, MASK));
            assertNull(value.getValue());
            assertFalse(next.isDestroyed());
        } finally {
            next.destroy();
        }

        // a wrapper whose secret was destroyed directly does not accept a new secret either
        SecuredSecretValue value2 = new SecuredSecretValue("old".toCharArray());
        value2.getValue().destroy();
        SecureSecret next2 = new SecureSecret("new".toCharArray());
        try {
            assertThrows(IllegalStateException.class, () -> value2.setValue(next2));
        } finally {
            next2.destroy();
            value2.close();
        }
    }


    /**
     * A concurrent setValue and destroy must never leave a live secret in a destroyed value
     *
     * @throws InterruptedException in case of an interrupt
     */
    @Test
    public void testConcurrentSetValueAndDestroy() throws InterruptedException {
        for (int round = 0; round < 20; round++) {
            SecuredSecretValue value = new SecuredSecretValue("start".toCharArray());
            List<SecureSecret> accepted = Collections.synchronizedList(new ArrayList<SecureSecret>());
            Thread setter = new Thread(() -> {
                for (int i = 0; i < 1000; i++) {
                    SecureSecret next = new SecureSecret(("s" + i).toCharArray());
                    try {
                        value.setValue(next);
                        accepted.add(next);
                    } catch (IllegalStateException e) {
                        next.destroy();
                        return;
                    }
                }
            });
            setter.start();
            value.destroy();
            setter.join();

            assertTrue(value.isDestroyed());
            assertNull(value.getValue());
            for (SecureSecret secret : accepted) {
                assertTrue(secret.isDestroyed());
            }
        }
    }


    /**
     * Replacing the secret must not disturb concurrent readers: they get the previous or the new secret
     *
     * @throws InterruptedException in case of an interrupt
     */
    @Test
    public void testReplaceSecretWhileReading() throws InterruptedException {
        final SecuredSecretValue value = new SecuredSecretValue("s0".toCharArray());
        final AtomicBoolean stop = new AtomicBoolean();
        final AtomicReference<Throwable> failure = new AtomicReference<>();
        final CountDownLatch started = new CountDownLatch(3);
        Thread[] readers = new Thread[3];
        for (int i = 0; i < readers.length; i++) {
            readers[i] = new Thread(() -> {
                try {
                    while (!stop.get()) {
                        assertFalse(value.isDestroyed());
                        assertEquals('s', (char) value.use(bytes -> (char) bytes[0]));
                        assertEquals('s', (char) value.useChars(chars -> chars[0]));
                        started.countDown();
                    }
                } catch (Throwable e) {
                    failure.compareAndSet(null, e);
                    started.countDown();
                }
            });
            readers[i].setDaemon(true);
            readers[i].start();
        }

        started.await();
        for (int i = 1; i <= 5_000; i++) {
            SecureSecret next = new SecureSecret(("s" + i).toCharArray());
            if (i % 2 == 0) {
                value.setValue(next);
            } else {
                value.setValue(next, MASK);
            }
        }
        stop.set(true);
        for (Thread reader : readers) {
            reader.join(30_000L);
            assertFalse(reader.isAlive());
        }

        assertNull(failure.get(), () -> "Reader failed: " + failure.get());
        value.close();
        assertTrue(value.isDestroyed());
    }


    /**
     * An exception of the function is passed through and the function is not called again, also if the secret was replaced
     */
    @Test
    public void testExceptionOfFunctionIsNotRetried() {
        try (SecuredSecretValue value = new SecuredSecretValue("old".toCharArray())) {
            final AtomicInteger calls = new AtomicInteger();
            final IllegalStateException expected = new IllegalStateException("function failed");
            assertSame(expected, assertThrows(IllegalStateException.class, () -> value.use(bytes -> {
                calls.incrementAndGet();
                value.setValue(new SecureSecret("next".toCharArray()));
                throw expected;
            })));
            assertSame(expected, assertThrows(IllegalStateException.class, () -> value.useChars(chars -> {
                calls.incrementAndGet();
                value.setValue(new SecureSecret("newer".toCharArray()));
                throw expected;
            })));
            assertEquals(2, calls.get());
            assertEquals("newer", value.useChars(String::new));

            value.destroy();
            assertThrows(IllegalStateException.class, () -> value.use(bytes -> calls.incrementAndGet()));
            assertThrows(IllegalStateException.class, () -> value.useChars(chars -> calls.incrementAndGet()));
            assertEquals(2, calls.get());
        }
    }
}
