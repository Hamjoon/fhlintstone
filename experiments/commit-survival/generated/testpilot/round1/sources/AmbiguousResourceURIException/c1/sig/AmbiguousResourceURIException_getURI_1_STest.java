// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import java.net.URI;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.packages.AmbiguousResourceURIException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.packages.AmbiguousResourceURIException
// public URI getURI()
public class AmbiguousResourceURIException_getURI_1_STest {

    @Test
    public void testGetURI() {
        URI uri = URI.create("http://example.com/resources/ambiguous");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        // The getter must return exactly the URI the exception was created with.
        assertThat(exception.getURI(), Matchers.is(uri));
        assertEquals(uri, exception.getURI());

        // A second call must deliver the same, unmodified value.
        assertEquals(exception.getURI(), exception.getURI());
    }
}
