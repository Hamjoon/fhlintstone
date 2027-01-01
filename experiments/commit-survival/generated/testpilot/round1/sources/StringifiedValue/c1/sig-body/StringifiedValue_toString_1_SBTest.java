// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StringifiedValue
// public String toString()
// @Override
//     public String toString() {
//         return "StringifiedValue [datatype=" + this.datatype + ", value=" + this.value + "]";
//     }
public class StringifiedValue_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: a value together with its datatype description.
        String datatype = "java.lang.String";
        String value = "Hello World";

        StringifiedValue stringifiedValue = new StringifiedValue(datatype, value);

        // Act
        String result = stringifiedValue.toString();

        // Assert: the representation must contain the class name, the datatype
        // and the value in the documented order.
        assertNotNull("toString() must not return null", result);
        assertThat(result, Matchers.is(
                "StringifiedValue [datatype=" + datatype + ", value=" + value + "]"));
        assertThat(result, Matchers.containsString("StringifiedValue [datatype="));
        assertThat(result, Matchers.containsString(", value=" + value + "]"));
    }
}
