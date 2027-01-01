package de.fhlintstone.generator.structuredefinition.intermediate;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class TypeFixedValue_toString_4_SBUTest {

    @Test
    public void testToString() throws Exception {
        // ---- branch 1: a single fixed value is present ----------------------
        TypeFixedValue city = fixture("city", Optional.of("Lost Place"), Collections.emptyList());
        assertNotNull(city);
        assertEquals("TypeFixedValue [elementID=city, value=Lost Place]", city.toString());

        TypeFixedValue postalCode = fixture("postal-code", Optional.of("973156"), Collections.emptyList());
        assertEquals("TypeFixedValue [elementID=postal-code, value=973156]", postalCode.toString());

        // ---- branch 2: no single value, but (possibly several) components ---
        TypeFixedValue withoutComponents = fixture("address", Optional.empty(), Collections.emptyList());
        assertEquals("TypeFixedValue [elementID=address, values={  }]", withoutComponents.toString());

        TypeFixedValue withComponents = fixture("address", Optional.empty(), Arrays.asList(city, postalCode));
        assertEquals("TypeFixedValue [elementID=address, values={ "
                        + "TypeFixedValue [elementID=city, value=Lost Place], "
                        + "TypeFixedValue [elementID=postal-code, value=973156] }]",
                withComponents.toString());

        assertTrue(withComponents.toString().startsWith("TypeFixedValue [elementID=address, values={ "));
        assertTrue(withComponents.toString().endsWith(" }]"));
    }

    /**
     * Creates a {@link TypeFixedValue} instance and injects the state that
     * {@code toString()} evaluates (elementId, value and componentValueList).
     */
    private static TypeFixedValue fixture(String elementId, Optional<?> value, List<?> componentValues)
            throws Exception {
        TypeFixedValue fixture = instantiate();
        setField(fixture, "elementId", elementId);
        setField(fixture, "value", value);
        setField(fixture, "componentValueList", componentValues);
        return fixture;
    }

    /**
     * Instantiates the class under test through whichever declared constructor
     * accepts the supplied "neutral" arguments.
     */
    private static TypeFixedValue instantiate() throws Exception {
        Exception lastFailure = null;
        for (Constructor<?> constructor : TypeFixedValue.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = neutralValue(parameterTypes[i]);
            }
            try {
                return (TypeFixedValue) constructor.newInstance(arguments);
            } catch (Exception exception) {
                lastFailure = exception;
            }
        }
        throw new AssertionError("Unable to create an instance of TypeFixedValue", lastFailure);
    }

    private static Object neutralValue(Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('\0');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0D);
        }
        if (type == String.class) {
            return "";
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (List.class.isAssignableFrom(type)) {
            return new ArrayList<>();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        return null;
    }

    private static void setField(Object target, String name, Object newValue) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                field.set(target, newValue);
                return;
            } catch (NoSuchFieldException alreadyChecked) {
                // continue with the next entry of the class hierarchy
            }
        }
        throw new NoSuchFieldException(name);
    }
}
