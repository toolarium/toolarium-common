/*
 * ModuleInformationTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.stacktrace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;


/**
 * Tests the {@link ModuleInformation}, the tests run with Java 9 or newer.
 *
 * @author patrick
 */
public class ModuleInformationTest {
    private static final String JAVA_BASE = "java.base";


    /**
     * Test the module name of a JDK class and of a class without module.
     */
    @Test
    public void testGetModuleName() {
        java.lang.StackTraceElement[] elements = Thread.currentThread().getStackTrace();
        assertEquals("java.lang.Thread", elements[0].getClassName());
        assertEquals(JAVA_BASE, ModuleInformation.getModuleName(elements[0]));
        assertNull(ModuleInformation.getModuleName(elements[1]));
    }


    /**
     * Test the assignment of a package to a module.
     */
    @Test
    public void testIsPackageOfModule() {
        assertTrue(ModuleInformation.isPackageOfModule(JAVA_BASE, "java.lang"));
        assertFalse(ModuleInformation.isPackageOfModule(JAVA_BASE, "com.github.toolarium"));
        assertFalse(ModuleInformation.isPackageOfModule("unknown.module", "java.lang"));
    }
}
