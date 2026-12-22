/*
 * SecretCleaner.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.security;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * Registers an action which is executed as soon as an object is garbage collected. It uses the cleaner of the JVM:
 * {@code java.lang.ref.Cleaner} since Java 9, {@code sun.misc.Cleaner} on Java 8. Both are resolved by reflection,
 * since neither of them is available in all supported Java versions.
 *
 * @author patrick
 */
final class SecretCleaner {
    private static final Logger LOG = LoggerFactory.getLogger(SecretCleaner.class);
    private static final Object CLEANER;
    private static final Method REGISTER;
    private static final Method CLEAN;

    static {
        Object cleaner = null;
        Method register = null;
        Method clean = null;
        try {
            Class<?> cleanerClass = Class.forName("java.lang.ref.Cleaner");
            Object instance = cleanerClass.getMethod("create").invoke(null);
            Method registerMethod = cleanerClass.getMethod("register", Object.class, Runnable.class);
            clean = Class.forName("java.lang.ref.Cleaner$Cleanable").getMethod("clean");
            register = registerMethod;
            cleaner = instance;
        } catch (ReflectiveOperationException | RuntimeException e) {
            if (LOG.isDebugEnabled()) {
                LOG.debug("java.lang.ref.Cleaner is not available: {}", getMessage(e));
            }

            // Java 8: the static method create registers the action
            try {
                Class<?> cleanerClass = Class.forName("sun.misc.Cleaner", true, null);
                Method createMethod = cleanerClass.getMethod("create", Object.class, Runnable.class);
                clean = cleanerClass.getMethod("clean");
                register = createMethod;
            } catch (ReflectiveOperationException | RuntimeException ex) {
                LOG.warn("No cleaner available, a secret is only wiped if it is destroyed explicitly: {}", getMessage(ex));
            }
        }
        CLEANER = cleaner;
        REGISTER = register;
        CLEAN = clean;
    }


    /**
     * Constructor
     */
    private SecretCleaner() {
    }


    /**
     * Registers an action which is executed when the object is garbage collected or when the returned handle is run,
     * whichever happens first. The action must not reference the object and must be safe to be executed more than once.
     *
     * @param obj the object to observe
     * @param action the action
     * @return the handle to execute the action explicitly
     */
    static Runnable register(Object obj, Runnable action) {
        if (REGISTER == null) {
            return action;
        }

        final Object cleanable;
        try {
            cleanable = REGISTER.invoke(CLEANER, obj, action);
        } catch (IllegalAccessException | InvocationTargetException e) {
            if (LOG.isDebugEnabled()) {
                LOG.debug("Could not register the cleaner: {}", getMessage(e), e);
            }
            LOG.warn("Could not register the cleaner, the secret is only wiped if it is destroyed explicitly: {}", getMessage(e));
            return action;
        }

        return () -> clean(cleanable, action);
    }


    /**
     * Executes the action by the cleaner, which also removes the registration.
     *
     * @param cleanable the registration
     * @param action the action, it is executed directly in case the cleaner fails
     */
    private static void clean(Object cleanable, Runnable action) {
        try {
            CLEAN.invoke(cleanable);
        } catch (IllegalAccessException | InvocationTargetException e) {
            if (LOG.isDebugEnabled()) {
                LOG.debug("Could not execute the cleaner: {}", getMessage(e), e);
            }
            action.run();
        }
    }


    /**
     * Gets the description of an exception. In case of an {@link InvocationTargetException} it is the one of its cause,
     * since it has no message itself.
     *
     * @param e the exception
     * @return the description
     */
    private static String getMessage(Exception e) {
        if (e instanceof InvocationTargetException && e.getCause() != null) {
            return e.getCause().toString();
        }

        return e.toString();
    }
}
