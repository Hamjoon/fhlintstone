// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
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
        // isList() is a pure delegation to the wrapped property:
        //     return this.property.isList();
        // Therefore an accessor is built around a mocked property and the test
        // verifies that the value reported by the wrapped property is forwarded.

        // --- create the accessor under test (constructor arguments are mocked) ---
        PropertyAccessorR4 accessor = null;
        for (Constructor<?> constructor : PropertyAccessorR4.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            try {
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                }
                accessor = (PropertyAccessorR4) constructor.newInstance(arguments);
                break;
            } catch (Exception ignored) {
                // this constructor cannot be used, try the next declared one
            }
        }
        assertNotNull("PropertyAccessorR4 could not be instantiated", accessor);

        // --- inject a mock as the wrapped "property" -----------------------------
        Field propertyField = null;
        for (Class<?> type = PropertyAccessorR4.class; type != null && propertyField == null; type = type.getSuperclass()) {
            try {
                propertyField = type.getDeclaredField("property");
            } catch (NoSuchFieldException ignored) {
                // keep looking in the super classes
            }
        }
        assertNotNull("PropertyAccessorR4 has no 'property' field", propertyField);
        propertyField.setAccessible(true);

        Class<?> propertyType = propertyField.getType();
        Object property = Mockito.mock(propertyType);
        propertyField.set(accessor, property);

        // --- locate the delegated method on the wrapped property -----------------
        Method isList = null;
        for (Class<?> type = propertyType; type != null && isList == null; type = type.getSuperclass()) {
            for (Method candidate : type.getDeclaredMethods()) {
                if ("isList".equals(candidate.getName()) && candidate.getParameterTypes().length == 0) {
                    isList = candidate;
                    break;
                }
            }
        }
        assertNotNull("the wrapped property has no isList() method", isList);
        isList.setAccessible(true);

        // --- the wrapped property is a list -> the accessor is a list ------------
        Mockito.when(isList.invoke(property)).thenReturn(true);
        assertTrue("isList() must return the value of the wrapped property", accessor.isList());

        // --- the wrapped property is not a list -> the accessor is not a list ----
        Mockito.when(isList.invoke(property)).thenReturn(false);
        assertFalse("isList() must return the value of the wrapped property", accessor.isList());
    }
}
