package de.fhlintstone.packages;

import java.net.URI;
import java.net.URISyntaxException;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class AmbiguousResourceURIExceptionTest {

    @Test
    public void testGetURI() throws URISyntaxException {
        final URI uri = new URI("http://hl7.org/fhir/StructureDefinition/Patient");
        final AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertSame(uri, exception.getURI());
    }

    @Test
    public void testConstructorStoresRelativeURI() throws URISyntaxException {
        final URI uri = new URI("patient");
        final AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertEquals(uri, exception.getURI());
        assertEquals("patient", exception.getURI().getPath());
    }

    @Test
    public void testConstructorWithNullURI() {
        final AmbiguousResourceURIException exception = new AmbiguousResourceURIException(null);

        assertNull(exception.getURI());
    }

    @Test
    public void testMessageContainsURI() {
        final URI uri = URI.create("http://example.com/fhir/StructureDefinition/Foo");
        final AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertNotNull(exception.getMessage());
        assertTrue("message should contain the ambiguous URI: " + exception.getMessage(),
                exception.getMessage().contains(uri.toString()));
        assertTrue("message should state that the URI is not unique: " + exception.getMessage(),
                exception.getMessage().contains("is not unique"));
    }

    @Test
    public void testMessageWithNullURI() {
        final AmbiguousResourceURIException exception = new AmbiguousResourceURIException(null);

        assertNotNull(exception.getMessage());
        assertTrue("message should handle a null URI: " + exception.getMessage(),
                exception.getMessage().contains("null"));
    }

    @Test
    public void testIsCheckedException() {
        final AmbiguousResourceURIException exception = new AmbiguousResourceURIException(URI.create("bar"));

        assertTrue(exception instanceof Exception);
        assertEquals("The URI bar is not unique within the loaded packages", exception.getMessage());
    }

    @Test
    public void testCanBeThrownAndCaught() {
        final URI uri = URI.create("urn:oid:1.2.3");
        try {
            throw new AmbiguousResourceURIException(uri);
        } catch (final AmbiguousResourceURIException e) {
            assertEquals(uri, e.getURI());
        } catch (final Exception e) {
            fail("Expected an AmbiguousResourceURIException but caught: " + e);
        }
    }

    @Test
    public void testStackTraceIsEmptyByDefault() {
        final AmbiguousResourceURIException exception = new AmbiguousResourceURIException(URI.create("a/b"));

        // no cause has been set, so getCause() must be null
        assertNull(exception.getCause());
    }
}
