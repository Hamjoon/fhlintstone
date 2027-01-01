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

public class PropertyAccessorR4_getName_1_SBUTest {

    @Test
    public void testGetName() throws Exception {
        final String expectedName = "Extension.extension:colorAbsent";

        // PropertyAccessorR4#getName() simply forwards to the name of the wrapped property.
        Field propertyField = null;
        for (Class<?> type = PropertyAccessorR4.class; type != null && propertyField == null; type = type.getSuperclass()) {
            try {
                propertyField = type.getDeclaredField("property");
            } catch (NoSuchFieldException ignored) {
                // keep looking in the super classes
            }
        }
        assertNotNull("PropertyAccessorR4 is expected to wrap a property", propertyField);
        propertyField.setAccessible(true);

        // Mock the wrapped property and stub its getName() to a known value.
        Class<?> propertyType = propertyField.getType();
        Object property = Mockito.mock(propertyType);
        Method getNameOfProperty = propertyType.getMethod("getName");
        Mockito.when((String) getNameOfProperty.invoke(property)).thenReturn(expectedName);

        // Create the accessor under test, reusing the mocked property wherever the constructor expects it.
        PropertyAccessorR4 accessor = null;
        for (Constructor<?> constructor : PropertyAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isAssignableFrom(propertyType)) {
                    arguments[i] = property;
                } else {
                    try {
                        arguments[i] = Mockito.mock(parameterTypes[i]);
                    } catch (RuntimeException cannotMock) {
                        usable = false;
                        break;
                    }
                }
            }
            if (!usable) {
                continue;
            }
            constructor.setAccessible(true);
            try {
                accessor = (PropertyAccessorR4) constructor.newInstance(arguments);
                break;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next constructor signature
            }
        }
        assertNotNull("PropertyAccessorR4 could not be instantiated", accessor);

        // Make sure the accessor really holds the mocked property.
        propertyField.set(accessor, property);

        assertThat(accessor.getName(), Matchers.equalTo(expectedName));
    }
}
