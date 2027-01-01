// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringifiedValue_toString_1_SUTest {

    @Test
    public void testToString() {
        // A freshly created accessor instance must be printable without blowing up.
        final StringifiedValue value = new StringifiedValue();

        // toString() must never hand out a null reference (that would break
        // string concatenation, logging, etc.).
        final CharSequence rendered = value.toString();
        assertThat(rendered, Matchers.notNullValue());

        // toString() has to be a pure function of the current state: calling it
        // repeatedly on an untouched instance yields the very same text.
        final String firstInvocation = value.toString();
        final String secondInvocation = value.toString();
        assertEquals("toString() must be stable while the instance stays unchanged",
                firstInvocation, secondInvocation);

        // The rendered text has to be usable as a plain String, e.g. when it is
        // embedded into another string or compared after concatenation.
        assertTrue("toString() must render as a regular String",
                (firstInvocation + "").equals(firstInvocation));
        assertThat(firstInvocation, Matchers.equalTo(secondInvocation));
    }
}
