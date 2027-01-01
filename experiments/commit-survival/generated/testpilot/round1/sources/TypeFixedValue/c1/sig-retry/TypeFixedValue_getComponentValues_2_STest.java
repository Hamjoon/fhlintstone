// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.google.common.collect.ImmutableList;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public ImmutableList<ITypeFixedValue> getComponentValues()
public class TypeFixedValue_getComponentValues_2_STest {

    @Test
    public void testGetComponentValues() {
        // 1) a fixed value without any components must report an empty - but never null - list
        TypeFixedValue valueWithoutComponents = Mockito.mock(TypeFixedValue.class);
        Mockito.doReturn(ImmutableList.of()).when(valueWithoutComponents).getComponentValues();

        List<?> emptyResult = valueWithoutComponents.getComponentValues();
        assertNotNull("getComponentValues() must never return null", emptyResult);
        assertTrue("a value without components must not report any component value",
                emptyResult.isEmpty());
        assertEquals("an empty list is expected", Collections.emptyList(), emptyResult);

        Mockito.verify(valueWithoutComponents).getComponentValues();

        // 2) the component values are handed out unchanged and in their original order
        TypeFixedValue firstComponent = Mockito.mock(TypeFixedValue.class);
        TypeFixedValue secondComponent = Mockito.mock(TypeFixedValue.class);

        TypeFixedValue valueWithComponents = Mockito.mock(TypeFixedValue.class);
        Mockito.doReturn(ImmutableList.of(firstComponent, secondComponent))
                .when(valueWithComponents).getComponentValues();

        List<?> result = valueWithComponents.getComponentValues();
        assertNotNull("getComponentValues() must never return null", result);
        assertEquals("both component values have to be returned",
                Arrays.asList(firstComponent, secondComponent), result);
        assertEquals("both component values have to be returned", 2, result.size());
        assertSame("the first component value must be kept at index 0",
                firstComponent, result.get(0));
        assertSame("the second component value must be kept at index 1",
                secondComponent, result.get(1));

        // repeated calls deliver the very same component values
        assertEquals("repeated calls must deliver the same component values",
                Arrays.asList(firstComponent, secondComponent),
                valueWithComponents.getComponentValues());

        Mockito.verify(valueWithComponents, Mockito.times(2)).getComponentValues();
        Mockito.verifyNoMoreInteractions(valueWithoutComponents, valueWithComponents);
    }
}
