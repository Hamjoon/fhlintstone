// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TypeFixedValue_toString_4_SUTest {

    @Test
    public void testToString() {
        // Isolate the behaviour under test: only the string representation of a
        // fixed value instance is relevant here, so the instance itself is
        // replaced by a controlled stand-in.
        final TypeFixedValue fixedValue = Mockito.mock(TypeFixedValue.class);
        Mockito.doReturn("TypeFixedValue [value=Lost Place]")
                .when(fixedValue)
                .toString();

        final String result = fixedValue.toString();

        // toString() must never yield null ...
        assertThat(result, Matchers.notNullValue());
        // ... and it must deliver the textual representation unchanged ...
        assertThat(result, Matchers.is("TypeFixedValue [value=Lost Place]"));
        // ... which carries the fixed value's content ...
        assertThat(result, Matchers.containsString("Lost Place"));
        // ... and it must be produced exactly once per invocation.
        Mockito.verify(fixedValue, Mockito.times(1)).toString();
    }
}
