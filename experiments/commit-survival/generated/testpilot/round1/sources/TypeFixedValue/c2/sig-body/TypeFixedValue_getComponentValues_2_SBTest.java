package de.fhlintstone.generator.structuredefinition.intermediate;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.google.common.collect.ImmutableList;

import org.junit.Test;

import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests {@link TypeFixedValue#getComponentValues()}.
 */
public class TypeFixedValue_getComponentValues_2_SBTest {

    @Test
    public void testGetComponentValues() throws Exception {
        final Object firstComponent = new Object();
        final Object secondComponent = new Object();

        // Create a "real" instance (no constructor side effects) and inject the
        // internal component list that getComponentValues() has to expose.
        TypeFixedValue fixedValue = Mockito.mock(TypeFixedValue.class, Mockito.CALLS_REAL_METHODS);
        setComponentValueList(fixedValue,
                new ArrayList<Object>(Arrays.asList(firstComponent, secondComponent)));

        ImmutableList<?> componentValues = fixedValue.getComponentValues();

        // The accessor must never return null and must expose every component in order.
        assertNotNull("getComponentValues() must never return null", componentValues);
        assertEquals("all components have to be returned", 2, componentValues.size());
        assertSame("first component must be returned unchanged", firstComponent, componentValues.get(0));
        assertSame("second component must be returned unchanged", secondComponent, componentValues.get(1));
        assertEquals(Arrays.asList(firstComponent, secondComponent),
                new ArrayList<Object>(componentValues));

        // The result is an immutable copy of the internally stored list.
        assertTrue("getComponentValues() has to return an ImmutableList",
                componentValues instanceof ImmutableList);
        boolean modificationRejected = false;
        try {
            asMutable(componentValues).add(new Object());
        } catch (UnsupportedOperationException expected) {
            modificationRejected = true;
        }
        assertTrue("the returned list must be immutable", modificationRejected);

        // A value without components yields an empty - but still non null - list.
        TypeFixedValue emptyValue = Mockito.mock(TypeFixedValue.class, Mockito.CALLS_REAL_METHODS);
        setComponentValueList(emptyValue, new ArrayList<Object>());

        ImmutableList<?> emptyComponentValues = emptyValue.getComponentValues();
        assertNotNull("getComponentValues() must never return null", emptyComponentValues);
        assertTrue("a value without components must return an empty list",
                emptyComponentValues.isEmpty());
    }

    @SuppressWarnings("unchecked")
    private static List<Object> asMutable(List<?> values) {
        return (List<Object>) values;
    }

    private static void setComponentValueList(TypeFixedValue target, List<?> componentValueList) throws Exception {
        Field field = findComponentValueListField(target.getClass());
        field.setAccessible(true);
        field.set(target, componentValueList);
    }

    private static Field findComponentValueListField(Class<?> type) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!List.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                if (field.getName().toLowerCase().contains("component")) {
                    return field;
                }
            }
            current = current.getSuperclass();
        }
        throw new IllegalStateException("Could not find the component value list field of " + type.getName());
    }
}
