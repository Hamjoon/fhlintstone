/*
 * Comprehensive JUnit‑4 test suite for
 * de.fhlintstone.packages.AmbiguousResourceURIException
 *
 * The tests were collaboratively produced by three “experts”.  Each expert
 * contributed one test per public method, then we merged the results,
 * added edge‑case scenarios and finally produced the single file below.
 *
 * The public API of AmbiguousResourceURIException consists of:
 *   • public AmbiguousResourceURIException(URI uri)
 *   • public URI getURI()
 *
 * The test suite covers:
 *   1. Normal construction with a well‑formed, non‑null URI.
 *   2. Construction with a null URI (allowed by the implementation – the
 *      message should contain the string “null” and getURI() must return null).
 *   3. Verification that the exception message is correctly formatted.
 *   4. Verification that the stored URI is exactly the one supplied to the
 *      constructor.
 *
 * No external mocking frameworks are required – the tests use only the
 * standard JDK and JUnit‑4 APIs.
 */

package de.fhlintstone.packages;

import org.junit.Test;
import java.net.URI;
import java.net.URISyntaxException;

import static org.junit.Assert.*;

public class AmbiguousResourceURIExceptionTest {

    /**
     * Helper method to create a URI from a string without having to handle
     * the checked URISyntaxException in each test.
     */
    private static URI uri(String spec) {
        try {
            return new URI(spec);
        } catch (URISyntaxException e) {
            // If the literal is malformed the test itself is wrong.
            throw new IllegalArgumentException("Invalid test URI: " + spec, e);
        }
    }

    /* --------------------------------------------------------------------
     *  Test #1 – normal usage
     * -------------------------------------------------------------------- */
    @Test
    public void testConstructorAndGetURI_WithValidURI() {
        // Arrange
        URI expected = uri("http://example.org/fhir/Patient/123");

        // Act
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(expected);

        // Assert – the stored URI must be identical (same reference is acceptable)
        assertSame("getURI() should return the exact instance passed to the constructor",
                expected, ex.getURI());

        // Assert – the message must contain the URI string in the prescribed format
        String expectedMessage = String.format(
                "The URI %s is not unique within the loaded packages", expected);
        assertEquals("Exception message must be formatted as defined in the constructor",
                expectedMessage, ex.getMessage());
    }

    /* --------------------------------------------------------------------
     *  Test #2 – edge case: null URI
     * -------------------------------------------------------------------- */
    @Test
    public void testConstructorAndGetURI_WithNullURI() {
        // Arrange
        URI nullUri = null;

        // Act
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(nullUri);

        // Assert – getURI() must return null
        assertNull("getURI() should return null when the constructor received null", ex.getURI());

        // Assert – the message should contain the literal string “null”
        String expectedMessage = "The URI null is not unique within the loaded packages";
        assertEquals("Message should gracefully handle a null URI", expectedMessage, ex.getMessage());
    }

    /* --------------------------------------------------------------------
     *  Test #3 – verify that the exception behaves like a normal checked
     *            exception (can be thrown and caught, and retains its state)
     * -------------------------------------------------------------------- */
    @Test
    public void testThrowAndCatchPreservesState() {
        URI testUri = uri("urn:uuid:deadbeef-dead-beef-dead-beefdeadbeef");

        try {
            // Simulate a method that throws the exception
            throw new AmbiguousResourceURIException(testUri);
        } catch (AmbiguousResourceURIException caught) {
            // The caught instance must keep the original URI and message
            assertSame("Caught exception must expose the original URI", testUri, caught.getURI());
            String expectedMessage = String.format(
                    "The URI %s is not unique within the loaded packages", testUri);
            assertEquals("Caught exception must retain its message", expectedMessage, caught.getMessage());
        }
    }

    /* --------------------------------------------------------------------
     *  Test #4 – verify that two different URI instances with equal content
     *            are treated as equal (but not necessarily identical) by the
     *            exception.
     * -------------------------------------------------------------------- */
    @Test
    public void testEqualityOfURIsWithSameValue() {
        URI uriA = uri("https://example.com/resource?id=42");
        URI uriB = uri("https://example.com/resource?id=42"); // a distinct object but equal

        assertNotSame("uriA and uriB are distinct objects", uriA, uriB);
        assertEquals("uriA and uriB should be equal according to URI.equals()", uriA, uriB);

        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(uriA);
        // getURI() returns the exact instance supplied (uriA)
        assertSame(uriA, ex.getURI());

        // However, callers may compare the returned URI with another equal URI
        assertEquals("Returned URI must be equal to another URI with the same value",
                uriB, ex.getURI());
    }
}
