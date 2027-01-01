// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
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

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public int getMaxCardinality()
// @Override
//     public int getMaxCardinality() {
//         return this.property.getMaxCardinality();
//     }
public class PropertyAccessorR5_getMaxCardinality_5_SBTest {

    @Test
    public void testGetMaxCardinality() throws Exception {
        final int expectedMaxCardinality = 5;

        // getMaxCardinality() only forwards the call to the wrapped property,
        // so that collaborator is replaced by a mock.
        Field propertyField = null;
        for (Class<?> type = PropertyAccessorR5.class; type != null && propertyField == null; type = type.getSuperclass()) {
            try {
                propertyField = type.getDeclaredField("property");
            } catch (NoSuchFieldException notDeclaredHere) {
                // continue with the next class of the hierarchy
            }
        }
        assertNotNull("PropertyAccessorR5 is expected to provide a 'property' field", propertyField);
        propertyField.setAccessible(true);

        Class<?> propertyType = propertyField.getType();
        Object property = Mockito.mock(propertyType);

        Method getMaxCardinality = propertyType.getMethod("getMaxCardinality");
        Integer recordedResult = (Integer) getMaxCardinality.invoke(property);
        Mockito.when(recordedResult).thenReturn(expectedMaxCardinality);

        // Create the accessor without depending on the exact constructor signature.
        PropertyAccessorR5 accessor = null;
        Constructor<?>[] constructors = PropertyAccessorR5.class.getDeclaredConstructors();
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    Class<?> parameterType = parameterTypes[i];
                    if (parameterType == propertyType) {
                        arguments[i] = property;
                    } else if (parameterType == String.class) {
                        arguments[i] = "";
                    } else if (parameterType == boolean.class) {
                        arguments[i] = Boolean.FALSE;
                    } else if (parameterType == byte.class) {
                        arguments[i] = Byte.valueOf((byte) 0);
                    } else if (parameterType == short.class) {
                        arguments[i] = Short.valueOf((short) 0);
                    } else if (parameterType == char.class) {
                        arguments[i] = Character.valueOf((char) 0);
                    } else if (parameterType == int.class) {
                        arguments[i] = Integer.valueOf(0);
                    } else if (parameterType == long.class) {
                        arguments[i] = Long.valueOf(0L);
                    } else if (parameterType == float.class) {
                        arguments[i] = Float.valueOf(0f);
                    } else if (parameterType == double.class) {
                        arguments[i] = Double.valueOf(0d);
                    } else {
                        arguments[i] = Mockito.mock(parameterType);
                    }
                }
                accessor = (PropertyAccessorR5) constructor.newInstance(arguments);
                break;
            } catch (Exception cannotUseThisConstructor) {
                // try the next declared constructor
            }
        }
        if (accessor == null) {
            // Last resort: an instance that is created without running any constructor.
            accessor = Mockito.mock(PropertyAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        }
        assertNotNull("Could not create a PropertyAccessorR5 instance", accessor);

        // Make sure the accessor works with the mocked property.
        propertyField.set(accessor, property);

        assertEquals(expectedMaxCardinality, accessor.getMaxCardinality());
    }
}
