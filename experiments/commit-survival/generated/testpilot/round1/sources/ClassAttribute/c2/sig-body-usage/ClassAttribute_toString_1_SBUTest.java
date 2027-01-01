// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassAttribute_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Create an instance whose real (production) behaviour is used, so that the
        // inherited/implemented toString() of ClassAttribute is executed. All fields
        // stay at their default values (null) because no construction logic runs.
        final ClassAttribute attribute = Mockito.mock(ClassAttribute.class, Mockito.CALLS_REAL_METHODS);

        final String result = attribute.toString();

        // sanity checks
        assertThat(result, Matchers.notNullValue());

        // the rendered representation must follow the documented layout
        assertThat(result, Matchers.startsWith("ClassAttribute [name="));
        assertThat(result, Matchers.endsWith("]"));
        assertThat(result, Matchers.containsString("name="));
        assertThat(result, Matchers.containsString("element="));
        assertThat(result, Matchers.containsString("attributeType="));

        // exact expectation for an attribute whose name, element id and attribute type
        // are all unset (null)
        assertThat(result, Matchers.is("ClassAttribute [name=null, element=null, attributeType=null]"));
    }
}
