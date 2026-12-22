/*
 * ModuleInformation.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.stacktrace;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.Set;


/**
 * Access to the module information of the JVM. It is resolved by reflection, since modules only exist since Java 9:
 * on Java 8 no module is known.
 *
 * @author patrick
 */
final class ModuleInformation {
    private static final Method GET_MODULE_NAME;
    private static final Method FIND_MODULE;
    private static final Method GET_PACKAGES;
    private static final Object BOOT_LAYER;

    static {
        Method getModuleName = null;
        Method findModule = null;
        Method getPackages = null;
        Object bootLayer = null;
        try {
            Class<?> moduleLayerClass = Class.forName("java.lang.ModuleLayer");
            final Object layer = moduleLayerClass.getMethod("boot").invoke(null);
            Method findModuleMethod = moduleLayerClass.getMethod("findModule", String.class);
            Method getPackagesMethod = Class.forName("java.lang.Module").getMethod("getPackages");
            getModuleName = java.lang.StackTraceElement.class.getMethod("getModuleName");
            findModule = findModuleMethod;
            getPackages = getPackagesMethod;
            bootLayer = layer;
        } catch (ReflectiveOperationException | RuntimeException e) {
            // Java 8: there are no modules
            getModuleName = null;
        }
        GET_MODULE_NAME = getModuleName;
        FIND_MODULE = findModule;
        GET_PACKAGES = getPackages;
        BOOT_LAYER = bootLayer;
    }


    /**
     * Constructor
     */
    private ModuleInformation() {
    }


    /**
     * Gets the module name of a java stack trace element.
     *
     * @param element the java stack trace element
     * @return the module name or null if it is unknown
     */
    static String getModuleName(java.lang.StackTraceElement element) {
        if (GET_MODULE_NAME == null) {
            return null;
        }

        try {
            return (String) GET_MODULE_NAME.invoke(element);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }


    /**
     * Checks if a package belongs to a module of the boot layer.
     *
     * @param moduleName the module name
     * @param packageName the package name
     * @return true if the module exists and contains the package
     */
    static boolean isPackageOfModule(String moduleName, String packageName) {
        if (BOOT_LAYER == null) {
            return false;
        }

        try {
            Optional<?> module = (Optional<?>) FIND_MODULE.invoke(BOOT_LAYER, moduleName);
            return module.isPresent() && ((Set<?>) GET_PACKAGES.invoke(module.get())).contains(packageName);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }
}
