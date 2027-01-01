// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.util.Arrays;
import java.util.List;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public String toString()
// @Override
//     public String toString() {
//         if (this.value.isPresent()) {
//             return "TypeFixedValue [elementID=" + this.elementId + ", value=" + this.value.get() + "]";
//         } else {
//             return "TypeFixedValue [elementID=" + this.elementId + ", values={ "
//                     + this.componentValueList.stream().map(Object::toString).collect(Collectors.joining(", ")) + " }]";
//         }
//     }
public class TypeFixedValue_toString_4_SBTest {

    @Test
    public void testToString() {
        // Two dummy stringified values whose textual representation is fixed.
        StringifiedValue first = Mockito.mock(StringifiedValue.class);
        Mockito.when(first.toString()).thenReturn("alpha");
        StringifiedValue second = Mockito.mock(StringifiedValue.class);
        Mockito.when(second.toString()).thenReturn("beta");

        // Case 1: a single fixed value is present -> "value=<value>" branch.
        TypeFixedValue withSingleValue = new TypeFixedValue("elem-1", first);
        String singleResult = withSingleValue.toString();

        assertEquals("TypeFixedValue [elementID=elem-1, value=alpha]", singleResult);
        assertThat(singleResult, Matchers.startsWith("TypeFixedValue [elementID="));
        assertThat(singleResult, Matchers.endsWith(", value=alpha]"));
        assertThat(singleResult, Matchers.not(Matchers.containsString("values")));

        // Case 2: no single value but a list of component values -> "values={ ... }" branch.
        List<StringifiedValue> components = Arrays.asList(first, second);
        TypeFixedValue withComponentValues = new TypeFixedValue("elem-2", components);
        String listResult = withComponentValues.toString();

        assertEquals("TypeFixedValue [elementID=elem-2, values={ alpha, beta }]", listResult);
        assertThat(listResult, Matchers.startsWith("TypeFixedValue [elementID="));
        assertThat(listResult, Matchers.containsString("values={ "));
        assertThat(listResult, Matchers.endsWith(" }]"));

        // The rendered text must stay stable for repeated calls.
        assertEquals(listResult, withComponentValues.toString());
        assertEquals(singleResult, withSingleValue.toString());
    }
}
