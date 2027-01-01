// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.LocatorSelector;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import org.mockito.Mockito;

import java.net.URI;
import java.net.URISyntaxException;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException
public class LocatorSelector_makeAbsoluteValueSetReference_15_STest {

    /**
     * Verifies that {@link LocatorSelector#makeAbsoluteValueSetReference(String)} turns the
     * handed in value set reference into a usable (absolute) {@link URI}.
     */
    @Test
    public void testMakeAbsoluteValueSetReference() throws URISyntaxException {
        // Real implementation is executed, but the instance is created without invoking
        // a specific constructor signature (which is not part of the tested contract).
        LocatorSelector locatorSelector =
                Mockito.mock(LocatorSelector.class, Mockito.CALLS_REAL_METHODS);

        final String reference = "http://example.org/fhir/ValueSet/example-value-set";

        URI result = locatorSelector.makeAbsoluteValueSetReference(reference);

        // A value set reference must always be resolved to a URI ...
        assertThat(result, is(notNullValue()));

        // ... and the resulting URI has to be absolute ...
        assertThat(result.isAbsolute(), is(true));

        // ... while still pointing to the requested value set.
        assertThat(result.toString(), containsString("ValueSet/example-value-set"));
    }
}
