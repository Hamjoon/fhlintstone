// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.accessors.model.CanonicalTypeAccessorR4
// public Optional<String> getValue()
// @Override
//     public Optional<String> getValue() {
//         if (this.canonicalType.hasValue()) {
//             return Optional.of(this.canonicalType.getValue());
//         } else {
//             return Optional.empty();
//         }
//     }
public class CanonicalTypeAccessorR4_getValue_1_SBTest {

    private static final String CANONICAL_URL = "http://example.com/fhir/ValueSet/example";

    @Test
    public void testGetValue() throws Exception {
        // given an accessor whose canonical type does carry a value
        CanonicalTypeAccessorR4 accessor = newAccessor(true, CANONICAL_URL);

        // when
        Optional<String> result = accessor.getValue();

        // then
        assertNotNull("getValue() must never return null", result);
        assertTrue("Expected a present optional value", result.isPresent());
        assertThat(result, Matchers.is(Optional.of(CANONICAL_URL)));
        assertEquals(CANONICAL_URL, result.get());

        // and given an accessor whose canonical type is empty
        CanonicalTypeAccessorR4 emptyAccessor = newAccessor(false, null);

        // when
        Optional<String> emptyResult = emptyAccessor.getValue();

        // then
        assertNotNull("getValue() must never return null", emptyResult);
        assertFalse("Expected an empty optional value", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.is(Optional.<String>empty()));
    }

    /**
     * Creates an accessor whose canonical type behaves like a value holder reporting
     * {@code hasValue} / {@code getValue}.
     */
    private static CanonicalTypeAccessorR4 newAccessor(final boolean hasValue, final String value) throws Exception {
        Field valueField = findValueField();
        final Class<?> valueType = valueField.getType();

        @SuppressWarnings("unchecked")
        Class<Object> mockableType = (Class<Object>) valueType;

        Answer<Object> answer = new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                String name = invocation.getMethod().getName();
                if (invocation.getArguments().length == 0) {
                    if ("hasValue".equals(name)) {
                        return Boolean.valueOf(hasValue);
                    }
                    if ("getValue".equals(name)) {
                        return value;
                    }
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };

        Object holder = Mockito.mock(mockableType, answer);
        return instantiate(holder, valueType);
    }

    private static CanonicalTypeAccessorR4 instantiate(Object holder, Class<?> valueType) throws Exception {
        Constructor<?>[] constructors = CanonicalTypeAccessorR4.class.getDeclaredConstructors();

        // preferred: a constructor taking the value holder directly
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isAssignableFrom(valueType)) {
                constructor.setAccessible(true);
                return (CanonicalTypeAccessorR4) constructor.newInstance(holder);
            }
        }

        // fallback: any constructor, filling the remaining arguments and injecting the holder
        Exception failure = null;
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isAssignableFrom(valueType)) {
                    arguments[i] = holder;
                } else {
                    arguments[i] = createArgument(parameterTypes[i], valueType, holder);
                }
            }
            try {
                constructor.setAccessible(true);
                CanonicalTypeAccessorR4 accessor = (CanonicalTypeAccessorR4) constructor.newInstance(arguments);
                setValueField(accessor, holder);
                return accessor;
            } catch (Exception e) {
                failure = e;
            }
        }
        throw new AssertionError("Unable to create an instance of " + CanonicalTypeAccessorR4.class.getName(), failure);
    }

    private static Object createArgument(Class<?> parameterType, Class<?> valueType, Object holder) {
        if (parameterType.isPrimitive()) {
            return defaultValue(parameterType);
        }
        if (parameterType.isAssignableFrom(valueType)) {
            return holder;
        }
        try {
            @SuppressWarnings("unchecked")
            Class<Object> type = (Class<Object>) parameterType;
            return Mockito.mock(type);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == char.class) {
            return Character.valueOf((char) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }

    private static void setValueField(CanonicalTypeAccessorR4 accessor, Object holder) throws Exception {
        Field field = findValueField();
        field.setAccessible(true);
        field.set(accessor, holder);
    }

    private static Field findValueField() {
        Class<?> current = CanonicalTypeAccessorR4.class;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if (field.isSynthetic()) {
                    continue;
                }
                if (hasNoArgBooleanMethod(field.getType(), "hasValue")) {
                    return field;
                }
            }
            current = current.getSuperclass();
        }
        try {
            return CanonicalTypeAccessorR4.class.getDeclaredField("canonicalType");
        } catch (NoSuchFieldException e) {
            throw new AssertionError("No canonical type field found on " + CanonicalTypeAccessorR4.class.getName(), e);
        }
    }

    private static boolean hasNoArgBooleanMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name)
                    && method.getParameterTypes().length == 0
                    && (method.getReturnType() == Boolean.TYPE || method.getReturnType() == Boolean.class)) {
                return true;
            }
        }
        return false;
    }
}
