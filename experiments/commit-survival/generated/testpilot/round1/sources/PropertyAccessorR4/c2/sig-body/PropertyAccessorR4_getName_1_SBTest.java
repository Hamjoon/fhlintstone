// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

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
import java.lang.reflect.Modifier;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String getName() -> returns this.property.getName()
public class PropertyAccessorR4_getName_1_SBTest {

    private static final String EXPECTED_NAME = "sampleProperty";

    @Test
    public void testGetName() throws Throwable {
        // The accessor delegates to the wrapped property, so a property exposing getName() is required.
        Field propertyField = findPropertyField();
        Class<?> propertyType = propertyField.getType();
        Method propertyGetName = noArgMethod(propertyType, "getName");
        assertNotNull("The wrapped property must provide a no-arg getName() method", propertyGetName);

        Object property = Mockito.mock(propertyType);
        Mockito.when(propertyGetName.invoke(property)).thenReturn(EXPECTED_NAME);

        PropertyAccessorR4 accessor = createAccessor(propertyField, propertyType, property);

        String name = accessor.getName();

        assertEquals(EXPECTED_NAME, name);
        assertThat(name, Matchers.equalTo(EXPECTED_NAME));
    }

    /**
     * Creates an accessor that holds the given property: either through one of its constructors
     * or, as a fallback, without running a constructor at all.
     */
    private static PropertyAccessorR4 createAccessor(Field propertyField, Class<?> propertyType, Object property)
            throws Throwable {
        propertyField.setAccessible(true);

        for (Constructor<?> constructor : PropertyAccessorR4.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                Object instance = constructor.newInstance(argumentsFor(constructor, propertyType, property));
                if (propertyField.get(instance) == property) {
                    return (PropertyAccessorR4) instance;
                }
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }

        // No usable constructor: instantiate without a constructor and inject the property.
        PropertyAccessorR4 accessor = Mockito.mock(PropertyAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        propertyField.set(accessor, property);
        return accessor;
    }

    private static Object[] argumentsFor(Constructor<?> constructor, Class<?> propertyType, Object property) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isAssignableFrom(propertyType)) {
                arguments[i] = property;
            } else if (parameterType.isInterface()
                    || (!parameterType.isPrimitive() && !Modifier.isFinal(parameterType.getModifiers()))) {
                arguments[i] = Mockito.mock(parameterType);
            } else if (parameterType == String.class) {
                arguments[i] = "";
            } else if (parameterType == boolean.class) {
                arguments[i] = Boolean.FALSE;
            } else if (parameterType == char.class) {
                arguments[i] = (char) 0;
            } else if (parameterType == byte.class) {
                arguments[i] = (byte) 0;
            } else if (parameterType == short.class) {
                arguments[i] = (short) 0;
            } else if (parameterType == int.class) {
                arguments[i] = 0;
            } else if (parameterType == long.class) {
                arguments[i] = 0L;
            } else if (parameterType == float.class) {
                arguments[i] = 0F;
            } else if (parameterType == double.class) {
                arguments[i] = 0D;
            } else {
                arguments[i] = null;
            }
        }
        return arguments;
    }

    /**
     * Locates the field that holds the wrapped property (preferring the one named "property").
     */
    private static Field findPropertyField() {
        Field fallback = null;
        for (Class<?> type = PropertyAccessorR4.class; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (noArgMethod(field.getType(), "getName") == null) {
                    continue;
                }
                if ("property".equalsIgnoreCase(field.getName())) {
                    return field;
                }
                if (fallback == null) {
                    fallback = field;
                }
            }
        }
        if (fallback != null) {
            return fallback;
        }
        throw new AssertionError("Could not determine the property field of " + PropertyAccessorR4.class);
    }

    private static Method noArgMethod(Class<?> type, String name) {
        if (type == null || type.isPrimitive() || type.isArray()) {
            return null;
        }
        try {
            Method method = type.getMethod(name);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException ignored) {
            // fall through and look at declared methods
        }
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getParameterCount() == 0) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        return null;
    }
}
