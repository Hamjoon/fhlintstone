// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.net.URI;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.packages.AmbiguousResourceURIException
// public URI getURI()
// public URI getURI() {
//         return this.uri;
//     }
public class AmbiguousResourceURIException_getURI_1_SBTest {

    @Test
    public void testGetURI() {
        URI uri = URI.create("jar:file:/opt/libs/ambiguous-library.jar!/de/fhlintstone/Resource.class");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        // getURI() must return exactly the URI the exception was created with
        assertThat(exception.getURI(), Matchers.sameInstance(uri));
        assertEquals(uri, exception.getURI());

        // the returned value is a URI and is not modified by further calls
        assertTrue(exception.getURI() instanceof URI);
        assertEquals("jar:file:/opt/libs/ambiguous-library.jar!/de/fhlintstone/Resource.class",
                exception.getURI().toString());
        assertSame(exception.getURI(), exception.getURI());
    }
}
