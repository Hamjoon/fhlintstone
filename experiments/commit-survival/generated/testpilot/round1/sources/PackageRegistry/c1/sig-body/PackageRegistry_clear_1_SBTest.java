// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;

// de.fhlintstone.packages.PackageRegistry
// public void clear()
// @Override
//     public void clear() {
//         logger.entry();
//         this.packages.clear();
//         this.resourcesByPackage.clear();
//         this.resourcesByURI.clear();
//         this.resourcesByType.clear();
//         logger.exit();
//     }
public class PackageRegistry_clear_1_SBTest {

    /** Names of the internal indexes that clear() is expected to empty. */
    private static final String[] INDEXES = {
            "packages", "resourcesByPackage", "resourcesByURI", "resourcesByType"
    };

    @Test
    public void testClear() throws Exception {
        PackageRegistry registry = newRegistry();

        // Take hold of the internal indexes and put at least one entry into each of them.
        Object[] indexes = new Object[INDEXES.length];
        for (int i = 0; i < INDEXES.length; i++) {
            indexes[i] = indexOf(registry, INDEXES[i]);
            seed(indexes[i]);
        }

        // When
        registry.clear();

        // Then every index has to be empty afterwards.
        for (int i = 0; i < INDEXES.length; i++) {
            assertTrue("'" + INDEXES[i] + "' has not been cleared by clear()", isCleared(indexes[i]));
        }
    }

    private static PackageRegistry newRegistry() throws Exception {
        Exception lastError = null;
        for (Constructor<?> constructor : PackageRegistry.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            try {
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                }
                return (PackageRegistry) constructor.newInstance(arguments);
            } catch (Exception e) {
                lastError = e;
            }
        }
        throw new AssertionError("Could not instantiate " + PackageRegistry.class.getName(), lastError);
    }

    private static Object indexOf(PackageRegistry registry, String name) throws Exception {
        Field field = findField(name);
        field.setAccessible(true);
        Object value = field.get(registry);
        if (value == null) {
            value = Mockito.mock(field.getType());
            field.set(registry, value);
        }
        return value;
    }

    private static Field findField(String name) {
        for (Class<?> type = PackageRegistry.class; type != null; type = type.getSuperclass()) {
            try {
                return type.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // look in the next class of the hierarchy
            }
        }
        throw new AssertionError("Field '" + name + "' not found on " + PackageRegistry.class.getName());
    }

    @SuppressWarnings("unchecked")
    private static void seed(Object index) {
        if (isMock(index)) {
            return;
        }
        if (index instanceof Map) {
            ((Map<Object, Object>) index).put("seed", null);
        } else if (index instanceof Collection) {
            ((Collection<Object>) index).add(null);
        } else {
            fail("Unsupported index type: " + index.getClass().getName());
        }
    }

    private static boolean isCleared(Object index) {
        if (isMock(index)) {
            if (index instanceof Map) {
                Mockito.verify((Map<?, ?>) index).clear();
                return true;
            }
            if (index instanceof Collection) {
                Mockito.verify((Collection<?>) index).clear();
                return true;
            }
            return false;
        }
        if (index instanceof Map) {
            return ((Map<?, ?>) index).isEmpty();
        }
        if (index instanceof Collection) {
            return ((Collection<?>) index).isEmpty();
        }
        return false;
    }

    private static boolean isMock(Object object) {
        return Mockito.mockingDetails(object).isMock();
    }
}
