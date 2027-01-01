/*
 * JUnit 4 test suite for de.fhlintstone.packages.AmbiguousResourceURIException
 *
 * The tests cover:
 * 1. Public constructor behavior
 * 2. getURI() accessor
 * 3. Message formatting (including normal, special‑character and null URI cases)
 *
 * All tests are written using only the public API of AmbiguousResourceURIException
 * and standard JDK / JUnit/Hamcrest classes.
 */
package de.fhlintstone.packages;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Comprehensive unit tests for {@link AmbiguousResourceURIException}.
 */
public class AmbiguousResourceURIExceptionTest {

    /**
     * Helper that creates a simple URI for the given string.
     * Wraps URISyntaxException as a RuntimeException because test data is static.
     */
    private static URI uri(String s) {
        try {
            return new URI(s);
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    /* -------------------------------------------------
     *  1. BASIC CONSTRUCTOR & MESSAGE VERIFICATION
     * ------------------------------------------------- */

    @Test
    public void testConstructorCreatesExceptionWithCorrectMessage() {
        URI testUri = uri("http://example.com/resource/123");
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(testUri);

        // The message should be exactly as defined in the constructor
        String expectedMessage = String.format("The URI %s is not unique within the loaded packages", testUri);
        assertEquals("Exception message should match the formatted string", expectedMessage, ex.getMessage());
    }

    @Test
    public void testGetURIReturnsSameInstance() {
        URI testUri = uri("urn:uuid:deadbeef-1234-5678-9abc-def012345678");
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(testUri);

        assertSame("getURI() must return the exact URI instance passed to the constructor", testUri, ex.getURI());
    }

    /* -------------------------------------------------
     *  2. EDGE CASES – NULL URI
     * ------------------------------------------------- */

    @Test
    public void testConstructorAcceptsNullURI() {
        // According to the source, null is allowed (no explicit null‑check)
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(null);

        // Message should contain the literal string "null"
        assertThat(ex.getMessage(), containsString("The URI null is not unique"));
        // getURI() must return null
        assertNull("getURI() should return null when constructor argument is null", ex.getURI());
    }

    /* -------------------------------------------------
     *  3. EDGE CASES – SPECIAL Characters in URI
     * ------------------------------------------------- */

    @Test
    public void testMessageFormattingWithSpecialCharacters() {
        // URI containing spaces, query parameters and fragments
        URI specialUri = uri("http://example.com/path with spaces?query=val%20ue#frag ment");
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(specialUri);

        // Verify that the message contains the exact URI string (including spaces and encoding)
        String expectedMessagePart = "http://example.com/path with spaces?query=val%20ue#frag ment";
        assertThat("Message must contain the original URI string", ex.getMessage(), containsString(expectedMessagePart));
        assertSame(specialUri, ex.getURI());
    }

    /* -------------------------------------------------
     *  4. INTEGRATION‑LIKE SCENARIO – USING EXCEPTION IN A TRY/CATCH BLOCK
     * ------------------------------------------------- */

    @Test
    public void testExceptionCanBeCaughtAndInspected() {
        URI uri = uri("scheme://host/resource");
        try {
            // Simulate a method that throws the exception
            throw new AmbiguousResourceURIException(uri);
        } catch (AmbiguousResourceURIException e) {
            // Inside catch block we can still access the URI and the message
            assertEquals(uri, e.getURI());
            assertThat(e.getMessage(), startsWith("The URI "));
        }
    }
}
