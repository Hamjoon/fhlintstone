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
        // Arrange: StringifiedValue only offers the full constructor
        // (PrimitiveDatatype, String, String, boolean), so the instance is created
        // with an unset datatype and an unset value (both null).
        final StringifiedValue stringifiedValue =
                new StringifiedValue(null, null, null, false);

        // Act
        final String actual = stringifiedValue.toString();

        // Assert: the rendering follows the documented pattern
        // "StringifiedValue [datatype=<datatype>, value=<value>]"
        assertThat(actual, Matchers.notNullValue());
        assertThat(actual, Matchers.startsWith("StringifiedValue [datatype="));
        assertThat(actual, Matchers.endsWith("]"));
        assertThat(actual, Matchers.containsString(", value="));
        assertThat(actual, Matchers.is("StringifiedValue [datatype=null, value=null]"));

        // The rendering must be stable/repeatable and must not depend on any side effects.
        assertThat(stringifiedValue.toString(), Matchers.is(actual));
    }
}
