// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public boolean hasValues()
// @Override
//     public boolean hasValues() {
//         return this.property.hasValues();
//     }
public class PropertyAccessorR4B_hasValues_7_SBTest {

    @Test
    public void testHasValues() throws Exception {
        // the accessor simply delegates to its "property"
        Field propertyField = findField(PropertyAccessorR4B.class, "property");
        assertNotNull("PropertyAccessorR4B is expected to hold a 'property'", propertyField);
        propertyField.setAccessible(true);

        Class<?> propertyType = propertyField.getType();
        Method hasValuesMethod = findMethod(propertyType, "hasValues");
        assertNotNull("the property type is expected to provide hasValues()", hasValuesMethod);
        hasValuesMethod.setAccessible(true);

        for (boolean expected : new boolean[] { true, false }) {
            Object property = Mockito.mock(propertyType);
            if (expected && !Boolean.TRUE.equals(hasValuesMethod.invoke(property))) {
                Mockito.when((Boolean) hasValuesMethod.invoke(property)).thenReturn(Boolean.TRUE);
            }

            PropertyAccessorR4B accessor = newAccessor(property, propertyField);

            assertThat("hasValues() should delegate to the property (expected " + expected + ")",
                    Boolean.valueOf(accessor.hasValues()), Matchers.is(Boolean.valueOf(expected)));
        }
    }

    private static PropertyAccessorR4B newAccessor(Object property, Field propertyField) throws Exception {
        Constructor<?> noArgConstructor = null;
        for (Constructor<?> constructor : PropertyAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 0) {
                noArgConstructor = constructor;
                continue;
            }
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> parameterType = parameterTypes[i];
                if (parameterType.isInstance(property)) {
                    arguments[i] = property;
                } else if (parameterType == String.class) {
                    arguments[i] = "";
                } else if (parameterType == boolean.class) {
                    arguments[i] = Boolean.FALSE;
                } else if (parameterType == int.class) {
                    arguments[i] = Integer.valueOf(0);
                } else if (parameterType.isInterface()
                        || (!parameterType.isPrimitive() && !Modifier.isFinal(parameterType.getModifiers()))) {
                    arguments[i] = Mockito.mock(parameterType);
                } else {
                    usable = false;
                    break;
                }
            }
            if (usable) {
                constructor.setAccessible(true);
                return (PropertyAccessorR4B) constructor.newInstance(arguments);
            }
        }
        if (noArgConstructor != null) {
            noArgConstructor.setAccessible(true);
            PropertyAccessorR4B accessor = (PropertyAccessorR4B) noArgConstructor.newInstance();
            propertyField.set(accessor, property);
            return accessor;
        }
        throw new IllegalStateException("Unable to instantiate " + PropertyAccessorR4B.class.getName());
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // look further up the hierarchy
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterTypes().length == 0) {
                return method;
            }
        }
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name);
                if (method.getParameterTypes().length == 0) {
                    return method;
                }
            } catch (NoSuchMethodException ignored) {
                // look further up the hierarchy
            }
        }
        return null;
    }
}
