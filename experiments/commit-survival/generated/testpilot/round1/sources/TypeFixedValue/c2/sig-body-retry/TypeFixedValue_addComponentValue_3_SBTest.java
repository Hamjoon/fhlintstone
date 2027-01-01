package de.fhlintstone.generator.structuredefinition.intermediate;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

// Use this package and copy the imports your test needs.
import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TypeFixedValue_addComponentValue_3_SBTest {

    @Test
    public void testAddComponentValue() throws Exception {
        // Create an instance without invoking a (possibly parameterised) constructor.
        TypeFixedValue typeFixedValue = Mockito.mock(TypeFixedValue.class, Mockito.CALLS_REAL_METHODS);

        // Make sure the internal list exists (field initialisers are not executed by the mock).
        Field componentValueListField = findField(TypeFixedValue.class, "componentValueList");
        componentValueListField.setAccessible(true);

        Object existingValue = componentValueListField.get(typeFixedValue);
        @SuppressWarnings("unchecked")
        List<Object> componentValueList;
        if (existingValue instanceof List) {
            componentValueList = (List<Object>) existingValue;
        } else {
            componentValueList = new ArrayList<Object>();
            componentValueListField.set(typeFixedValue, componentValueList);
        }

        int sizeBefore = componentValueList.size();

        ITypeFixedValue firstValue = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue secondValue = Mockito.mock(ITypeFixedValue.class);

        typeFixedValue.addComponentValue(firstValue);
        typeFixedValue.addComponentValue(secondValue);

        // Every added component value must be stored, in insertion order.
        assertThat(componentValueList, Matchers.hasSize(sizeBefore + 2));
        assertThat(componentValueList, Matchers.hasItem(firstValue));
        assertThat(componentValueList, Matchers.hasItem(secondValue));
        assertThat(componentValueList.indexOf(firstValue) < componentValueList.indexOf(secondValue),
                Matchers.is(true));

        // Adding the very same value again stores it a second time (no de-duplication).
        typeFixedValue.addComponentValue(firstValue);
        assertThat(componentValueList, Matchers.hasSize(sizeBefore + 3));
        assertThat(componentValueList, Matchers.hasItem(firstValue));
        assertThat(componentValueList, Matchers.hasItem(secondValue));

        int firstCount = 0;
        int secondCount = 0;
        for (Object element : componentValueList) {
            if (element == firstValue) {
                firstCount++;
            } else if (element == secondValue) {
                secondCount++;
            }
        }
        assertThat(firstCount, Matchers.is(2));
        assertThat(secondCount, Matchers.is(1));
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
