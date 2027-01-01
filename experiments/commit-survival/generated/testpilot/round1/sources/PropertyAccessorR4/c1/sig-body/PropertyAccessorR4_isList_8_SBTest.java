// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public boolean isList()
// @Override
//     public boolean isList() {
//         return this.property.isList();
//     }
public class PropertyAccessorR4_isList_8_SBTest {

    @Test
    public void testIsList() throws Exception {
        // Create an instance whose real methods are executed, so that the
        // production code of PropertyAccessorR4#isList() is really invoked.
        PropertyAccessorR4 accessor =
                Mockito.mock(PropertyAccessorR4.class, Mockito.CALLS_REAL_METHODS);

        // Provide the wrapped property the accessor delegates to.
        Field propertyField = findField(PropertyAccessorR4.class, "property");
        propertyField.setAccessible(true);

        Class<?> propertyType = propertyField.getType();
        Object property = Mockito.mock(propertyType);
        propertyField.set(accessor, property);

        Method propertyIsList = findNoArgMethod(propertyType, "isList");
        propertyIsList.setAccessible(true);

        // The wrapped property reports a list -> the accessor must report a list.
        Mockito.when(((Boolean) propertyIsList.invoke(property))).thenReturn(true);
        assertTrue("isList() must delegate to the wrapped property", accessor.isList());

        // The wrapped property reports no list -> the accessor must report no list.
        Mockito.when(((Boolean) propertyIsList.invoke(property))).thenReturn(false);
        assertFalse("isList() must delegate to the wrapped property", accessor.isList());
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue with the next level of the hierarchy
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Method findNoArgMethod(Class<?> type, String name) throws NoSuchMethodException {
        try {
            return type.getMethod(name);
        } catch (NoSuchMethodException ignored) {
            // not public / not directly visible, search the hierarchy
        }
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredMethod(name);
            } catch (NoSuchMethodException ignored) {
                // continue with the next level of the hierarchy
            }
        }
        for (Method candidate : type.getMethods()) {
            if (candidate.getName().equals(name) && candidate.getParameterCount() == 0) {
                return candidate;
            }
        }
        throw new NoSuchMethodException(name);
    }
}
