// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

// /**
//      * Adds a component of a complex fixed value to the parent value.
//      *
//      * @param value the value to add
//      */
// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public void addComponentValue(ITypeFixedValue value)
public class TypeFixedValue_addComponentValue_3_SDTest {

    @Test
    public void testAddComponentValue() throws Exception {
        TypeFixedValue fixedValue = newFixedValue();

        ITypeFixedValue firstComponent = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue secondComponent = Mockito.mock(ITypeFixedValue.class);

        // adding a component value must not fail and must register the component
        fixedValue.addComponentValue(firstComponent);
        fixedValue.addComponentValue(secondComponent);

        List<Object> storedValues = storedValues(fixedValue);

        assertTrue("the added component value is not part of the fixed value",
                storedValues.contains(firstComponent));
        assertTrue("the added component value is not part of the fixed value",
                storedValues.contains(secondComponent));
    }

    /**
     * Creates a new, empty {@link TypeFixedValue} instance. The no arg constructor is
     * preferred, otherwise the constructor with the fewest parameters is used and its
     * arguments are filled with mocks / default values.
     */
    private static TypeFixedValue newFixedValue() throws Exception {
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : TypeFixedValue.class.getDeclaredConstructors()) {
            if (candidate.getParameterTypes().length == 0) {
                constructor = candidate;
                break;
            }
            if (constructor == null
                    || candidate.getParameterTypes().length < constructor.getParameterTypes().length) {
                constructor = candidate;
            }
        }
        assertNotNull("TypeFixedValue does not declare any constructor", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValue(parameterTypes[i]);
        }
        return (TypeFixedValue) constructor.newInstance(arguments);
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return type.isInterface() ? Mockito.mock(type) : null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == char.class) {
            return Character.valueOf('\0');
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
        return Double.valueOf(0d);
    }

    /**
     * Collects all values that are currently held by the given object (including the
     * contents of collections, maps and arrays in the whole class hierarchy).
     */
    private static List<Object> storedValues(Object target) throws IllegalAccessException {
        List<Object> values = new ArrayList<Object>();
        Class<?> type = target.getClass();
        while (type != null && type != Object.class) {
            for (Field field : type.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                collect(field.get(target), values);
            }
            type = type.getSuperclass();
        }
        return values;
    }

    private static void collect(Object value, List<Object> values) {
        if (value == null) {
            return;
        }
        if (value instanceof Collection) {
            for (Object element : (Collection<?>) value) {
                collect(element, values);
            }
            return;
        }
        if (value instanceof Map) {
            for (Object element : ((Map<?, ?>) value).values()) {
                collect(element, values);
            }
            return;
        }
        if (value.getClass().isArray()) {
            for (int i = 0; i < Array.getLength(value); i++) {
                collect(Array.get(value, i), values);
            }
            return;
        }
        values.add(value);
    }
}
