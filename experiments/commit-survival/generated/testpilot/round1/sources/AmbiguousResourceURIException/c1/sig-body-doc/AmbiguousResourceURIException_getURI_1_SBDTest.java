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

// /**
//      * Returns the ambiguous URI.
//      * @return the ambiguous URI
//      */
// de.fhlintstone.packages.AmbiguousResourceURIException
// public URI getURI()
// public URI getURI() {
//         return this.uri;
//     }
public class AmbiguousResourceURIException_getURI_1_SBDTest {

    @Test
    public void testGetURI() {
        // given
        URI ambiguousURI = URI.create("classpath:META-INF/resources/ambiguous.txt?source=jar");

        // when
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(ambiguousURI);
        URI result = exception.getURI();

        // then
        assertThat("getURI() must return the URI the exception was created with",
                result, Matchers.is(ambiguousURI));
        assertThat("getURI() must return an equal URI",
                result, Matchers.equalTo(ambiguousURI));
        assertEquals(ambiguousURI, result);
        assertEquals("classpath:META-INF/resources/ambiguous.txt?source=jar", result.toString());
    }
}
