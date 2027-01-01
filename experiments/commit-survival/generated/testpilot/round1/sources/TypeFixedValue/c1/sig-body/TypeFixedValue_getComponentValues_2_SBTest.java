// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class TypeFixedValue_getComponentValues_2_SBTest {

    @Test
    public void testGetComponentValues() throws Exception {
        ITypeFixedValue firstComponent = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue secondComponent = Mockito.mock(ITypeFixedValue.class);

        List<ITypeFixedValue> components =
                new ArrayList<ITypeFixedValue>(Arrays.asList(firstComponent, secondComponent));

        TypeFixedValue fixedValue = newTypeFixedValue(components);

        List<ITypeFixedValue> componentValues = fixedValue.getComponentValues();

        // every component value is reported, in its original order
        assertEquals(2, componentValues.size());
        assertThat(componentValues, Matchers.contains(firstComponent, secondComponent));

        // the result is stable, repeated calls report the same component values
        assertThat(fixedValue.getComponentValues(), Matchers.contains(firstComponent, secondComponent));

        // the returned list is an immutable copy of the internal state
        try {
            componentValues.add(firstComponent);
            fail("getComponentValues() must return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected: an ImmutableList cannot be modified
        }

        // a value without any component reports an empty list
        TypeFixedValue valueWithoutComponents = newTypeFixedValue(Collections.<ITypeFixedValue>emptyList());
        assertTrue(valueWithoutComponents.getComponentValues().isEmpty());
    }

    /** Creates a {@link TypeFixedValue} whose internal component list is the given one. */
    private static TypeFixedValue newTypeFixedValue(List<ITypeFixedValue> components) throws Exception {
        TypeFixedValue fixedValue = instantiate(components);
        setComponentValueList(fixedValue, components);
        return fixedValue;
    }

    private static TypeFixedValue instantiate(List<ITypeFixedValue> components) throws Exception {
        List<String> problems = new ArrayList<String>();
        for (Constructor<?> constructor : TypeFixedValue.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = argumentFor(parameterTypes[i], components, problems);
            }
            try {
                constructor.setAccessible(true);
                return (TypeFixedValue) constructor.newInstance(arguments);
            } catch (Exception problem) {
                problems.add(constructor + " -> " + problem);
            }
        }
        try {
            return Mockito.mock(TypeFixedValue.class, Mockito.CALLS_REAL_METHODS);
        } catch (RuntimeException problem) {
            problems.add(problem.toString());
        }
        throw new AssertionError("Unable to create a TypeFixedValue instance: " + problems);
    }

    private static Object argumentFor(Class<?> parameterType, List<ITypeFixedValue> components,
                                      List<String> problems) {
        if (Collection.class.isAssignableFrom(parameterType) || Iterable.class.isAssignableFrom(parameterType)) {
            return ImmutableList.copyOf(components);
        }
        if (parameterType == String.class) {
            return "";
        }
        if (parameterType == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (parameterType == char.class) {
            return Character.valueOf('\u0000');
        }
        if (parameterType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (parameterType == int.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class) {
            return Long.valueOf(0L);
        }
        if (parameterType == float.class) {
            return Float.valueOf(0.0f);
        }
        if (parameterType == double.class) {
            return Double.valueOf(0.0d);
        }
        if (parameterType.isInterface() || StringifiedValue.class.isAssignableFrom(parameterType)) {
            try {
                return Mockito.mock(parameterType);
            } catch (RuntimeException problem) {
                problems.add(problem.toString());
                return null;
            }
        }
        return null;
    }

    private static void setComponentValueList(TypeFixedValue fixedValue, List<ITypeFixedValue> components)
            throws Exception {
        for (Class<?> type = fixedValue.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField("componentValueList");
                field.setAccessible(true);
                field.set(fixedValue, ImmutableList.copyOf(components));
                return;
            } catch (NoSuchFieldException notFound) {
                // continue with the next class of the hierarchy
            }
        }
        throw new AssertionError("TypeFixedValue does not expose a 'componentValueList' field");
    }
}
