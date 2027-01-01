package de.fhlintstone.packages;

import java.net.URI;

import de.fhlintstone.packages.AmbiguousResourceURIException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// /**
//      * Returns the ambiguous URI.
//      * @return the ambiguous URI
//      */
// de.fhlintstone.packages.AmbiguousResourceURIException
// public URI getURI()
public class AmbiguousResourceURIException_getURI_1_SDTest {

    @Test
    public void testGetURI() {
        // given
        URI ambiguousURI = URI.create("resource://example.org/ambiguous/path?query=1#fragment");

        // when
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(ambiguousURI);

        // then
        assertNotNull("getURI() must not return null", exception.getURI());
        assertThat(exception.getURI(), Matchers.is(ambiguousURI));
        assertEquals(ambiguousURI, exception.getURI());
    }
}
