// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public int getMinCardinality()
// @Override
//     public int getMinCardinality() {
//         return this.property.getMinCardinality();
//     }
public class PropertyAccessorR4B_getMinCardinality_4_SBTest {

    /** Value the wrapped property is stubbed with. */
    private static final int MIN_CARDINALITY = 3;

    @Test
    public void testGetMinCardinality() throws Exception {
        // the accessor delegates to its wrapped property
        Field propertyField = findPropertyField(PropertyAccessorR4B.class);
        Class<?> propertyType = propertyField.getType();
        assertTrue("the wrapped property must expose getMinCardinality()",
                exposesIntGetter(propertyType, "getMinCardinality"));

        Object property = newProperty(propertyType);
        boolean stubbed = Mockito.mockingDetails(property).isMock();

        PropertyAccessorR4B accessor = newAccessor(propertyType, property);
        assertNotNull("the accessor under test must be created", accessor);
        propertyField.set(accessor, property);

        int expected = stubbed
                ? MIN_CARDINALITY
                : ((Number) propertyType.getMethod("getMinCardinality").invoke(property)).intValue();

        assertEquals("getMinCardinality() must return the minimum cardinality of the wrapped property",
                expected, accessor.getMinCardinality());

        if (stubbed) {
            assertTrue("getMinCardinality() has to delegate to the wrapped property",
                    Mockito.mockingDetails(property).getInvocations().stream()
                            .anyMatch(invocation -> "getMinCardinality".equals(invocation.getMethod().getName())));
        }
    }

    private static Field findPropertyField(Class<?> type) throws NoSuchFieldException {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField("property");
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException notHere) {
                // keep looking in the super classes
            }
        }
        throw new NoSuchFieldException("no 'property' field found in " + type.getName());
    }

    private static boolean exposesIntGetter(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (name.equals(method.getName())
                    && method.getParameterCount() == 0
                    && (method.getReturnType() == Integer.TYPE || method.getReturnType() == Integer.class)) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private static Object newProperty(Class<?> propertyType) {
        try {
            return Mockito.mock((Class<Object>) propertyType, new MinCardinalityAnswer());
        } catch (Throwable notMockable) {
            try {
                Constructor<?> constructor = propertyType.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor.newInstance();
            } catch (Throwable notInstantiable) {
                throw new IllegalStateException("unable to create an instance of " + propertyType.getName(),
                        notInstantiable);
            }
        }
    }

    private static PropertyAccessorR4B newAccessor(Class<?> propertyType, Object property) throws Exception {
        List<Constructor<?>> candidates = new ArrayList<>();
        for (Constructor<?> constructor : PropertyAccessorR4B.class.getDeclaredConstructors()) {
            candidates.add(constructor);
        }
        candidates.sort(new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });

        Exception failure = null;
        for (Constructor<?> constructor : candidates) {
            try {
                constructor.setAccessible(true);
                Object[] arguments = argumentsFor(constructor, propertyType, property);
                return (PropertyAccessorR4B) constructor.newInstance(arguments);
            } catch (Exception e) {
                failure = e;
            }
        }
        if (failure != null) {
            throw failure;
        }
        throw new IllegalStateException("PropertyAccessorR4B offers no usable constructor");
    }

    private static Object[] argumentsFor(Constructor<?> constructor, Class<?> propertyType, Object property) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isAssignableFrom(propertyType)) {
                arguments[i] = property;
            } else if (parameterType.isPrimitive()) {
                arguments[i] = defaultValueOf(parameterType);
            } else {
                try {
                    arguments[i] = Mockito.mock(parameterType);
                } catch (Throwable notMockable) {
                    arguments[i] = null;
                }
            }
        }
        return arguments;
    }

    private static Object defaultValueOf(Class<?> type) {
        if (type == Boolean.TYPE) {
            return Boolean.FALSE;
        }
        if (type == Byte.TYPE) {
            return (byte) 0;
        }
        if (type == Short.TYPE) {
            return (short) 0;
        }
        if (type == Character.TYPE) {
            return (char) 0;
        }
        if (type == Integer.TYPE) {
            return 0;
        }
        if (type == Long.TYPE) {
            return 0L;
        }
        if (type == Float.TYPE) {
            return 0f;
        }
        if (type == Double.TYPE) {
            return 0d;
        }
        return null;
    }

    /** Stubs {@code getMinCardinality()} and falls back to Mockito's default answers for everything else. */
    private static final class MinCardinalityAnswer implements Answer<Object> {
        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();
            if ("getMinCardinality".equals(method.getName()) && method.getParameterCount() == 0) {
                return Integer.valueOf(MIN_CARDINALITY);
            }
            try {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            } catch (Throwable problem) {
                return null;
            }
        }
    }
}
