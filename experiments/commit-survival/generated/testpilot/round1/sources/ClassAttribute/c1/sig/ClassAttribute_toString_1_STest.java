// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.accessors.implementations.IMappedType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// de.fhlintstone.generator.structuredefinition.code.ClassAttribute
// public String toString()
public class ClassAttribute_toString_1_STest {

    /**
     * Verifies the contract of {@link ClassAttribute#toString()}:
     * it returns a non null, reproducible String that describes the current
     * state of the attribute (its textual state is part of the result).
     */
    @Test
    public void testToString() throws Exception {
        // Create an instance without relying on a concrete constructor signature.
        ClassAttribute attribute = newAttribute();
        assertNotNull("Could not create a ClassAttribute instance", attribute);

        // Give the attribute a recognisable state so that toString() has something to render.
        List<String> renderedValues = new ArrayList<String>();
        for (Field field : ClassAttribute.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())) {
                continue;
            }
            field.setAccessible(true);
            Class<?> fieldType = field.getType();
            if (String.class.equals(fieldType)) {
                String value = "sample-" + field.getName();
                field.set(attribute, value);
                renderedValues.add(value);
            } else if (IMappedType.class.isAssignableFrom(fieldType)) {
                field.set(attribute, Mockito.mock(IMappedType.class));
            } else if (Collection.class.isAssignableFrom(fieldType)) {
                field.set(attribute, new ArrayList<Object>());
            } else if (Map.class.isAssignableFrom(fieldType)) {
                field.set(attribute, new HashMap<Object, Object>());
            } else if (fieldType.isPrimitive()) {
                field.set(attribute, defaultValue(fieldType));
            }
        }

        String result = attribute.toString();

        // toString() must never be null ...
        assertThat("toString() must never return null", result, Matchers.notNullValue());
        // ... must be reproducible ...
        assertThat("toString() must be reproducible", result, Matchers.is(attribute.toString()));
        // ... and must actually describe the attribute.
        assertThat("toString() must describe the attribute", result, Matchers.not(Matchers.emptyString()));

        if (!renderedValues.isEmpty()) {
            boolean exposesState = false;
            for (String value : renderedValues) {
                if (result.contains(value)) {
                    exposesState = true;
                    break;
                }
            }
            assertTrue("toString() should expose the state of the attribute, but returned: " + result,
                    exposesState);
        }
    }

    private static ClassAttribute newAttribute() throws Exception {
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : ClassAttribute.class.getDeclaredConstructors()) {
            if (constructor == null || candidate.getParameterCount() < constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        if (constructor == null) {
            return null;
        }
        constructor.setAccessible(true);
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValue(parameterTypes[i]);
        }
        return (ClassAttribute) constructor.newInstance(arguments);
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return (byte) 0;
        }
        if (short.class.equals(type)) {
            return (short) 0;
        }
        if (char.class.equals(type)) {
            return (char) 0;
        }
        if (int.class.equals(type)) {
            return 0;
        }
        if (long.class.equals(type)) {
            return 0L;
        }
        if (float.class.equals(type)) {
            return 0f;
        }
        return (double) 0;
    }
}
