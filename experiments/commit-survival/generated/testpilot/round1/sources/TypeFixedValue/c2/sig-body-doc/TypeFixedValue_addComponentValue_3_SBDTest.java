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

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests {@link TypeFixedValue#addComponentValue(ITypeFixedValue)}, which adds a
 * component of a complex fixed value to the parent value.
 */
public class TypeFixedValue_addComponentValue_3_SBDTest {

    /**
     * Adds two component values to a fixed value and verifies that both components
     * are kept (in insertion order) by the parent value.
     */
    @Test
    public void testAddComponentValue() throws Exception {
        // given: a parent fixed value without any component and two component values
        TypeFixedValue fixedValue = new TypeFixedValue(Mockito.mock(StringifiedValue.class));
        ITypeFixedValue firstComponent = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue secondComponent = Mockito.mock(ITypeFixedValue.class);

        assertTrue("fixed value must start without components",
                readComponentValues(fixedValue).isEmpty());

        // when: the components are added to the parent value
        fixedValue.addComponentValue(firstComponent);
        fixedValue.addComponentValue(secondComponent);

        // then: both components are stored, in the order they were added
        List<?> componentValues = readComponentValues(fixedValue);
        assertEquals("both component values must have been added", 2, componentValues.size());
        assertThat(componentValues, Matchers.contains(firstComponent, secondComponent));

        // and: adding the same component again stores it a second time (no deduplication)
        fixedValue.addComponentValue(firstComponent);
        assertThat(readComponentValues(fixedValue),
                Matchers.contains(firstComponent, secondComponent, firstComponent));
    }

    /**
     * Reads the internal component list of the given fixed value.
     *
     * @param fixedValue the value whose components are read
     * @return a mutable copy of the stored component values
     * @throws Exception if the component list cannot be accessed
     */
    private static List<?> readComponentValues(TypeFixedValue fixedValue) throws Exception {
        Field componentValueList = TypeFixedValue.class.getDeclaredField("componentValueList");
        componentValueList.setAccessible(true);
        Object value = componentValueList.get(fixedValue);
        assertNotNull("the component value list must be initialised", value);
        return new ArrayList<Object>((List<?>) value);
    }
}
