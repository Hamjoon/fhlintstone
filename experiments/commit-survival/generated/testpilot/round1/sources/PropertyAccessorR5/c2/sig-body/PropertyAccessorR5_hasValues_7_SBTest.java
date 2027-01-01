// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
// public boolean hasValues()
// @Override
//     public boolean hasValues() {
//         return this.property.hasValues();
//     }
public class PropertyAccessorR5_hasValues_7_SBTest {

    @Test
    public void testHasValues() throws Exception {
        // locate the wrapped property of the accessor under test
        Field propertyField = findField(PropertyAccessorR5.class, "property");
        assertNotNull("PropertyAccessorR5 is expected to hold a 'property'", propertyField);
        propertyField.setAccessible(true);

        Class<?> propertyType = propertyField.getType();
        Object property = Mockito.mock(propertyType);

        Method propertyHasValues = findMethod(propertyType, "hasValues");
        assertNotNull("the wrapped property must provide hasValues()", propertyHasValues);

        // the wrapped property reports values -> the accessor must report values
        Mockito.when(((Boolean) propertyHasValues.invoke(property))).thenReturn(true);

        Object accessor = createAccessor(property);
        propertyField.set(accessor, property);

        Method hasValues = PropertyAccessorR5.class.getMethod("hasValues");

        assertTrue("hasValues() must forward a positive result of the wrapped property",
                (Boolean) hasValues.invoke(accessor));

        // the wrapped property reports no values -> the accessor must report no values
        Mockito.when(((Boolean) propertyHasValues.invoke(property))).thenReturn(false);

        assertFalse("hasValues() must forward a negative result of the wrapped property",
                (Boolean) hasValues.invoke(accessor));
    }

    /**
     * Creates an instance of the accessor under test, injecting the given (mocked) property
     * whenever a matching constructor parameter exists.
     */
    private static Object createAccessor(Object property) throws Exception {
        Constructor<?>[] constructors = PropertyAccessorR5.class.getDeclaredConstructors();
        Exception lastFailure = null;

        for (int pass = 0; pass < 2; pass++) {
            for (Constructor<?> constructor : constructors) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                boolean injectsProperty = parameterTypes.length == 0;

                for (int i = 0; i < parameterTypes.length; i++) {
                    if (parameterTypes[i].isInstance(property)) {
                        arguments[i] = property;
                        injectsProperty = true;
                    } else if (parameterTypes[i] == int.class) {
                        arguments[i] = Integer.valueOf(0);
                    } else if (parameterTypes[i] == long.class) {
                        arguments[i] = Long.valueOf(0L);
                    } else if (parameterTypes[i] == boolean.class) {
                        arguments[i] = Boolean.FALSE;
                    } else if (parameterTypes[i] == double.class) {
                        arguments[i] = Double.valueOf(0.0d);
                    } else {
                        arguments[i] = null;
                    }
                }

                if (pass == 0 && !injectsProperty) {
                    continue; // first pass only tries constructors really taking the property
                }

                try {
                    constructor.setAccessible(true);
                    return constructor.newInstance(arguments);
                } catch (Exception e) {
                    lastFailure = e;
                }
            }
        }

        throw new IllegalStateException("Could not instantiate PropertyAccessorR5", lastFailure);
    }

    private static Field findField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignore) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null) {
            try {
                Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignore) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
