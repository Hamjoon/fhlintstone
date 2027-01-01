// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public boolean isList()
// @Override
//     public boolean isList() {
//         return this.property.isList();
//     }
public class PropertyAccessorR4B_isList_8_SBTest {

    @Test
    public void testIsList() throws Exception {
        // Create an instance of the accessor without invoking a constructor and
        // let every unstubbed call run the real implementation.
        PropertyAccessorR4B accessor =
                Mockito.mock(PropertyAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        // Inject a mocked "property" into the accessor.
        Field propertyField = findField(PropertyAccessorR4B.class, "property");
        propertyField.setAccessible(true);

        Class<?> propertyType = propertyField.getType();
        Object property = Mockito.mock(propertyType);
        propertyField.set(accessor, property);

        Method isListOnProperty = propertyType.getMethod("isList");
        isListOnProperty.setAccessible(true);

        // Case 1: the wrapped property reports a list.
        Object reported = isListOnProperty.invoke(property);
        Mockito.when(reported).thenReturn(Boolean.TRUE);
        assertTrue("isList() must delegate to the wrapped property", accessor.isList());

        // Case 2: the wrapped property does not report a list.
        reported = isListOnProperty.invoke(property);
        Mockito.when(reported).thenReturn(Boolean.FALSE);
        assertFalse("isList() must delegate to the wrapped property", accessor.isList());
    }

    /**
     * Searches the given type and its super types for a declared field with the given name.
     */
    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ex) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("No field '" + name + "' found in " + type.getName());
    }
}
