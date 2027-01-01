package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Tests {@link PropertyAccessorR4B#getMaxCardinality()}, which delegates the call to the
 * wrapped property ({@code return this.property.getMaxCardinality();}).
 */
public class PropertyAccessorR4B_getMaxCardinality_5_SBTest {

    private static final int STUBBED_MAX_CARDINALITY = 4;

    @Test
    public void testGetMaxCardinality() throws Exception {
        PropertyAccessorR4B accessor = createAccessorWithStubbedProperty(STUBBED_MAX_CARDINALITY);

        assertNotNull("could not create a PropertyAccessorR4B instance", accessor);

        // the accessor must forward the call to its property
        assertEquals(STUBBED_MAX_CARDINALITY, accessor.getMaxCardinality());
        assertThat(accessor.getMaxCardinality(), Matchers.equalTo(STUBBED_MAX_CARDINALITY));
    }

    /**
     * Builds a {@link PropertyAccessorR4B} whose wrapped property answers
     * {@code getMaxCardinality()} with the given value.
     */
    private static PropertyAccessorR4B createAccessorWithStubbedProperty(int maxCardinality) throws Exception {
        Field propertyField = findPropertyField(PropertyAccessorR4B.class);
        if (propertyField == null) {
            throw new IllegalStateException("PropertyAccessorR4B exposes no property to delegate to");
        }

        Object property = mockProperty(propertyField.getType(), maxCardinality);
        if (property != null) {
            PropertyAccessorR4B accessor =
                    instantiate(PropertyAccessorR4B.class, propertyField.getType(), property);
            if (accessor != null) {
                return accessor;
            }
        }

        // last resort: create the instance without running a constructor and inject the property
        PropertyAccessorR4B accessor =
                Mockito.mock(PropertyAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        if (property != null) {
            setFieldValue(accessor, propertyField, property);
        }
        return accessor;
    }

    private static Object mockProperty(Class<?> propertyType, int maxCardinality) {
        try {
            Object property = Mockito.mock(propertyType);

            Method getter = findNoArgMethod(propertyType, "getMaxCardinality");
            if (getter == null) {
                return null;
            }
            getter.setAccessible(true);

            // invoking the stub records the call, so it can be stubbed afterwards
            Object recorded = getter.invoke(property);
            Mockito.when(recorded).thenReturn(maxCardinality);

            return property;
        } catch (Throwable t) {
            return null;
        }
    }

    private static PropertyAccessorR4B instantiate(Class<?> accessorType, Class<?> propertyType, Object property) {
        for (Constructor<?> constructor : accessorType.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean acceptsProperty = false;
            boolean resolvable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> parameterType = parameterTypes[i];
                if (parameterType.isAssignableFrom(propertyType)) {
                    arguments[i] = property;
                    acceptsProperty = true;
                } else if (parameterType.isPrimitive()) {
                    arguments[i] = defaultValue(parameterType);
                } else {
                    try {
                        arguments[i] = Mockito.mock(parameterType);
                    } catch (Throwable t) {
                        resolvable = false;
                        break;
                    }
                }
            }

            if (!resolvable || !acceptsProperty) {
                continue;
            }

            try {
                constructor.setAccessible(true);
                return (PropertyAccessorR4B) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }

        try {
            Constructor<?> noArgConstructor = accessorType.getDeclaredConstructor();
            noArgConstructor.setAccessible(true);
            PropertyAccessorR4B instance = (PropertyAccessorR4B) noArgConstructor.newInstance();
            Field propertyField = findPropertyField(accessorType);
            if (propertyField != null) {
                setFieldValue(instance, propertyField, property);
            }
            return instance;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object defaultValue(Class<?> primitiveType) {
        if (boolean.class.equals(primitiveType)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(primitiveType)) {
            return (byte) 0;
        }
        if (short.class.equals(primitiveType)) {
            return (short) 0;
        }
        if (char.class.equals(primitiveType)) {
            return (char) 0;
        }
        if (long.class.equals(primitiveType)) {
            return 0L;
        }
        if (float.class.equals(primitiveType)) {
            return 0f;
        }
        if (double.class.equals(primitiveType)) {
            return 0d;
        }
        return 0;
    }

    private static void setFieldValue(Object target, Field field, Object value) {
        try {
            field.setAccessible(true);
            field.set(target, value);
        } catch (Throwable ignored) {
            // ignore; a failing assertion reports the problem
        }
    }

    private static Field findPropertyField(Class<?> type) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField("property");
            } catch (NoSuchFieldException ignored) {
                // look further up the hierarchy
            }
        }
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())
                        && findNoArgMethod(field.getType(), "getMaxCardinality") != null) {
                    return field;
                }
            }
        }
        return null;
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        try {
            return type.getMethod(name);
        } catch (NoSuchMethodException ignored) {
            // fall back to a declared-method search
        }
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method method : c.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getParameterCount() == 0) {
                    return method;
                }
            }
        }
        return null;
    }
}
