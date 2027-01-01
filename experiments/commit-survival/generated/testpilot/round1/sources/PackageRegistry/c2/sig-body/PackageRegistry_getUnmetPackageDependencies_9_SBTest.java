// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import de.fhlintstone.packages.PackageRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.packages.PackageRegistry
// public ImmutableList<String> getUnmetPackageDependencies()
public class PackageRegistry_getUnmetPackageDependencies_9_SBTest {

    /**
     * Verifies that {@code getUnmetPackageDependencies()} reports every dependency
     * (as {@code "<lowerCaseName>#<version>"}) that cannot be satisfied by the
     * registered packages, while dependencies that are satisfied - including the
     * {@code n.n.x} patch level wildcards and differently cased package names -
     * are ignored.
     */
    @Test
    public void testGetUnmetPackageDependencies() throws Exception {
        // ---------- arrange -------------------------------------------------------------
        final PackageRegistry registry = newRegistry();

        final Field packagesField = findField(PackageRegistry.class, "packages");
        assertNotNull("PackageRegistry is expected to hold a 'packages' field", packagesField);
        packagesField.setAccessible(true);

        final Collection<Object> packages = obtainMutablePackages(packagesField, registry);

        // The element type of the 'packages' collection is resolved reflectively so that
        // the test does not depend on the concrete package implementation.
        final Class<?> packageType = resolvePackageType(packagesField);

        // installed packages ...
        packages.add(mockPackage(packageType, "core", "1.0.0"));
        packages.add(mockPackage(packageType, "util", "2.1.0"));
        // ... depends on core using a patch level wildcard (satisfied by "1.0.x") ...
        packages.add(mockPackage(packageType, "extra", "3.0.0", dependencies("core", "1.0.x")));
        // ... and depends on core although the name is written in upper case (satisfied).
        packages.add(mockPackage(packageType, "other", "0.9.0", dependencies("CORE", "1.0.0")));
        // "app" depends on a package that is not installed at all and on a wrong version
        // of an installed package - both of them are unmet.
        packages.add(mockPackage(packageType, "app", "1.0.0",
                dependencies(new String[][]{{"missing", "4.5.6"}, {"util", "1.0.0"}})));

        // ---------- act -----------------------------------------------------------------
        final Object result =
                PackageRegistry.class.getMethod("getUnmetPackageDependencies").invoke(registry);

        // ---------- assert --------------------------------------------------------------
        assertNotNull("getUnmetPackageDependencies() must never return null", result);
        assertTrue("getUnmetPackageDependencies() must return a collection",
                result instanceof Collection);

        final List<String> unmet = new ArrayList<String>();
        for (final Object entry : (Collection<?>) result) {
            unmet.add(String.valueOf(entry));
        }
        Collections.sort(unmet);

        assertThat(unmet, Matchers.hasItems("missing#4.5.6", "util#1.0.0"));
        assertEquals(Arrays.asList("missing#4.5.6", "util#1.0.0"), unmet);
    }

    // -----------------------------------------------------------------------------------
    // helpers
    // -----------------------------------------------------------------------------------

    private static PackageRegistry newRegistry() throws Exception {
        try {
            final Constructor<PackageRegistry> ctor = PackageRegistry.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (final Exception ignored) {
            // No usable (default) constructor - fall back to an instance that delegates
            // to the real implementation.
            return Mockito.mock(PackageRegistry.class, Mockito.CALLS_REAL_METHODS);
        }
    }

    @SuppressWarnings("unchecked")
    private static Collection<Object> obtainMutablePackages(final Field field,
            final PackageRegistry registry) throws Exception {
        final Object existing = field.get(registry);
        if (existing instanceof Collection) {
            final Collection<Object> candidate = (Collection<Object>) existing;
            try {
                candidate.clear();
                return candidate;
            } catch (final UnsupportedOperationException ignored) {
                // immutable collection - replace it below
            }
        }
        final List<Object> mutable = new ArrayList<Object>();
        field.set(registry, mutable);
        return mutable;
    }

    private static Object mockPackage(final Class<?> type, final String name, final String version)
            throws Exception {
        return mockPackage(type, name, version, Collections.<String, String>emptyMap());
    }

    private static Object mockPackage(final Class<?> type, final String name, final String version,
            final Map<String, String> deps) throws Exception {
        final Object pkg = Mockito.mock(type);
        Mockito.when(type.getMethod("getName").invoke(pkg)).thenReturn(name);
        Mockito.when(type.getMethod("getVersion").invoke(pkg)).thenReturn(version);
        Mockito.when(type.getMethod("getDependencies").invoke(pkg)).thenReturn(deps);
        return pkg;
    }

    private static Map<String, String> dependencies(final String name, final String version) {
        return dependencies(new String[][]{{name, version}});
    }

    private static Map<String, String> dependencies(final String[][] entries) {
        final Map<String, String> deps = new LinkedHashMap<String, String>();
        for (final String[] entry : entries) {
            deps.put(entry[0], entry[1]);
        }
        return deps;
    }

    private static Field findField(final Class<?> type, final String name) {
        for (Class<?> current = type; current != null && current != Object.class;
                current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (final NoSuchFieldException ignored) {
                // look at the next super class
            }
        }
        return null;
    }

    private static Class<?> resolvePackageType(final Field packagesField) {
        Type fieldType = packagesField.getGenericType();
        while (fieldType instanceof GenericArrayType) {
            fieldType = ((GenericArrayType) fieldType).getGenericComponentType();
        }
        if (fieldType instanceof ParameterizedType) {
            for (final Type argument : ((ParameterizedType) fieldType).getActualTypeArguments()) {
                if (argument instanceof Class && isPackageLike((Class<?>) argument)) {
                    return (Class<?>) argument;
                }
            }
        }
        if (fieldType instanceof Class && isPackageLike((Class<?>) fieldType)) {
            return (Class<?>) fieldType;
        }
        for (final Method method : PackageRegistry.class.getDeclaredMethods()) {
            final Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length == 1 && isPackageLike(parameters[0])) {
                return parameters[0];
            }
        }
        throw new IllegalStateException("Unable to determine the type of the registered packages");
    }

    private static boolean isPackageLike(final Class<?> type) {
        try {
            type.getMethod("getName");
            type.getMethod("getVersion");
            type.getMethod("getDependencies");
            return !type.isPrimitive();
        } catch (final NoSuchMethodException e) {
            return false;
        }
    }
}
