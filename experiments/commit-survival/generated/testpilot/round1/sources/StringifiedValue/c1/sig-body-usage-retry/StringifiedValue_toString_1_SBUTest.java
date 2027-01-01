// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringifiedValue_toString_1_SBUTest {

    @Test
    public void testToString() {
        // A freshly created StringifiedValue has no datatype/value assigned yet,
        // therefore toString() must render the fixed skeleton
        // "StringifiedValue [datatype=<datatype>, value=<value>]"
        // with the current (unassigned) state of both properties.
        //
        // The class only offers the all-args constructor
        // StringifiedValue(PrimitiveDatatype, String, String, boolean),
        // so the instance is created with unassigned (null / default) values.
        final StringifiedValue stringifiedValue =
                new StringifiedValue(null, null, null, false);

        final String result = stringifiedValue.toString();

        // never null - toString() always delivers a formatted representation
        assertThat(result, Matchers.notNullValue());

        // the literal prefix/suffix produced by the implementation
        assertThat(result, Matchers.startsWith("StringifiedValue [datatype="));
        assertThat(result, Matchers.endsWith("]"));

        // both properties are rendered, separated by ", value="
        assertThat(result, Matchers.containsString(", value="));

        // complete structure: "StringifiedValue [datatype=..., value=...]"
        assertThat(result, Matchers.matchesRegex("StringifiedValue \\[datatype=.*, value=.*\\]"));

        // for an uninitialised instance both properties are still null
        assertThat(result, Matchers.is("StringifiedValue [datatype=null, value=null]"));
    }
}
