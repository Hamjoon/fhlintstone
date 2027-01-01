// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class PackageRegistry_clear_1_SBTest {

    @Test
    public void testClear() throws Exception {
        PackageRegistry registry = new PackageRegistry();
        assertNotNull("the registry under test must be created", registry);

        // clear() must remove every entry of the internal registries
        registry.clear();

        assertTrue("'packages' must be empty after clear()", isEmpty(registry, "packages"));
        assertTrue("'resourcesByPackage' must be empty after clear()", isEmpty(registry, "resourcesByPackage"));
        assertTrue("'resourcesByURI' must be empty after clear()", isEmpty(registry, "resourcesByURI"));
        assertTrue("'resourcesByType' must be empty after clear()", isEmpty(registry, "resourcesByType"));

        // clearing an already cleared registry must be harmless (idempotent)
        registry.clear();

        assertTrue("'packages' must still be empty after a second clear()", isEmpty(registry, "packages"));
        assertTrue("'resourcesByPackage' must still be empty after a second clear()", isEmpty(registry, "resourcesByPackage"));
        assertTrue("'resourcesByURI' must still be empty after a second clear()", isEmpty(registry, "resourcesByURI"));
        assertTrue("'resourcesByType' must still be empty after a second clear()", isEmpty(registry, "resourcesByType"));
    }

    private static boolean isEmpty(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        Object value = field.get(target);
        assertNotNull("field '" + fieldName + "' must be initialised", value);
        if (value instanceof Collection) {
            return ((Collection<?>) value).isEmpty();
        }
        if (value instanceof Map) {
            return ((Map<?, ?>) value).isEmpty();
        }
        fail("Unsupported collection type for field '" + fieldName + "': " + value.getClass().getName());
        return false;
    }
}
