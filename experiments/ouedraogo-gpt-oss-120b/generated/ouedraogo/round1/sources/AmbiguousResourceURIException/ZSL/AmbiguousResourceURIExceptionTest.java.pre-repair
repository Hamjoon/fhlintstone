/*
 * JUnit 4 test suite for AmbiguousResourceURIException
 *
 * This test class verifies the behavior of all public members of
 * de.fhlintstone.packages.AmbiguousResourceURIException.
 *
 * The tests cover:
 *   • Proper storage of the supplied URI.
 *   • Correct formatting of the exception message.
 *   • Handling of a null URI argument.
 *   • Message consistency with URIs containing special characters.
 *
 * No external mocking frameworks are required; the tests use only the
 * standard library and JUnit 4 assertions.
 */
package de.fhlintstone.packages;

// Import the class under test
import de.fhlintstone.packages.AmbiguousResourceURIException;

// JUnit 4 imports
import org.junit.Test;
import static org.junit.Assert.*;

// Hamcrest for expressive assertions (optional but included per template)
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

// java.net.URI is used to construct test URIs
import java.net.URI;

/**
 * Test suite for {@link AmbiguousResourceURIException}.
 */
public class AmbiguousResourceURIExceptionTest {

    /**
     * Verifies that the constructor stores the supplied URI and that the
     * exception message follows the defined format.
     */
    @Test
    public void testConstructorSetsMessageAndURI() {
        // Arrange
        URI testUri = URI.create("http://example.org/fhir/Patient/123");

        // Act
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(testUri);

        // Assert
        // The getter must return the exact same URI instance
        assertSame("getURI() should return the URI passed to the constructor", testUri, ex.getURI());

        // The message must be formatted exactly as defined in the source
        String expectedMessage = String.format("The URI %s is not unique within the loaded packages", testUri);
        assertEquals("Exception message does not match expected format", expectedMessage, ex.getMessage());

        // Additional sanity check using Hamcrest
        assertThat("Message should contain the URI string", ex.getMessage(), containsString(testUri.toString()));
    }

    /**
     * Ensures that passing {@code null} as the URI does not cause a NullPointerException
     * and that the message reflects the literal string {@code "null"}.
     */
    @Test
    public void testConstructorWithNullURI() {
        // Act
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(null);

        // Assert
        // The stored URI must be null
        assertNull("getURI() should return null when constructed with null", ex.getURI());

        // The message should contain the word "null"
        String expectedMessage = "The URI null is not unique within the loaded packages";
        assertEquals("Message for null URI does not match expected format", expectedMessage, ex.getMessage());
        assertThat("Message should explicitly contain the word 'null'", ex.getMessage(), containsString("null"));
    }

    /**
     * Tests that URIs containing special characters (query parameters, fragments, and encoded spaces)
     * are correctly inserted into the exception message without alteration.
     */
    @Test
    public void testMessageFormattingWithSpecialCharacters() {
        // Arrange
        // URI with query, fragment and an encoded space (%20)
        URI specialUri = URI.create("https://example.com/fhir/Observation?code=abc%20def#section-1");

        // Act
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(specialUri);

        // Assert
        // Verify the getter returns the same URI
        assertSame("Getter should return the original special URI", specialUri, ex.getURI());

        // Build the expected message using the same format as the class
        String expectedMessage = String.format("The URI %s is not unique within the loaded packages", specialUri);
        assertEquals("Message with special characters does not match expected format", expectedMessage, ex.getMessage());

        // Ensure that the message contains the exact string representation of the URI
        assertThat("Message should contain the full special URI", ex.getMessage(), containsString(specialUri.toString()));
    }

    /**
     * Verifies that the exception is a subclass of {@link java.lang.Exception}
     * and therefore behaves like a standard checked exception.
     */
    @Test
    public void testExceptionInheritance() {
        URI uri = URI.create("urn:example:test");
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(uri);

        // The class must be assignable to java.lang.Exception
        assertTrue("AmbiguousResourceURIException should be an instance of Exception", ex instanceof Exception);
        // And also an instance of Throwable (inherited)
        assertTrue("AmbiguousResourceURIException should be an instance of Throwable", ex instanceof Throwable);
    }

    /**
     * Confirms that the exception's message is immutable after construction.
     * Attempting to change the message via reflection is not part of the public API,
     * but we can assert that subsequent calls to {@code getMessage()} consistently
     * return the original string.
     */
    @Test
    public void testMessageImmutability() {
        URI uri = URI.create("http://example.org/resource");
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(uri);

        String firstCall = ex.getMessage();
        String secondCall = ex.getMessage();

        assertEquals("Message should be identical across multiple getMessage() calls", firstCall, secondCall);
    }
}
