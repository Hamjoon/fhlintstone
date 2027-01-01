package de.fhlintstone.packages;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * JUnit‑4 test suite for {@link AmbiguousResourceURIException}.
 *
 * The suite follows the “three‑expert” brainstorming pattern described in the prompt:
 * <ol>
 *   <li>Each expert proposes a single test case for every public member.</li>
 *   <li>All proposals are merged into a comprehensive test class.</li>
 *   <li>If an expert discovers a flaw in their own proposal, they would “leave”; the final
 *       suite therefore contains only correct, self‑contained tests.</li>
 * </ol>
 *
 * The tests cover:
 * <ul>
 *   <li>Correct formation of the exception message (including special‑character URIs).</li>
 *   <li>Accurate storage and retrieval of the ambiguous {@link URI} via {@code getURI()}.</li>
 *   <li>Behaviour when {@code null} is supplied – the constructor should accept it
 *       (the JDK allows {@code null} in {@code String.format}) and the message should contain the literal “null”.</li>
 * </ul>
 */
public class AmbiguousResourceURIExceptionTest {

    /**
     * Expert 1: Verify that the exception message is exactly what the constructor
     * formats, using a normal URI.
     */
    @Test
    public void testMessageContainsProvidedURI() throws URISyntaxException {
        URI uri = new URI("http://example.org/fhir/Patient/123");
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(uri);

        String expectedMessage = String.format("The URI %s is not unique within the loaded packages", uri);
        assertEquals("Exception message should match the formatted string", expectedMessage, ex.getMessage());
    }

    /**
     * Expert 2: Verify that {@code getURI()} returns the same instance that was
     * passed to the constructor (object identity, not just equality).
     */
    @Test
    public void testGetURIReturnsSameInstance() throws URISyntaxException {
        URI uri = new URI("urn:uuid:550e8400-e29b-41d4-a716-446655440000");
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(uri);

        assertSame("getURI() must return the exact same URI object supplied to the constructor", uri, ex.getURI());
    }

    /**
     * Expert 3: Edge case – a URI containing characters that need escaping.
     * Ensure the message contains the *raw* {@code URI#toString()} representation,
     * not an encoded variant.
     */
    @Test
    public void testMessageWithSpecialCharactersURI() throws URISyntaxException {
        // Space in the path is encoded as %20 by URI, but toString() returns the encoded form.
        URI uri = new URI("http://example.org/fhir/Observation?code=abc%20def");
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(uri);

        String expectedMessage = String.format("The URI %s is not unique within the loaded packages", uri);
        assertThat("Message should contain the encoded URI exactly as produced by URI.toString()",
                ex.getMessage(), is(expectedMessage));
    }

    /**
     * Expert 1 (re‑examined): What happens when {@code null} is supplied?
     * The constructor does not guard against {@code null}, so the resulting message
     * should contain the literal “null”. This is a valid edge case and must be tested.
     */
    @Test
    public void testConstructorAcceptsNullURI() {
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(null);

        // The stored URI should be null.
        assertNull("getURI() should return null when the constructor receives null", ex.getURI());

        // The message should include the word "null".
        String expectedMessage = "The URI null is not unique within the loaded packages";
        assertEquals("Message should correctly handle a null URI", expectedMessage, ex.getMessage());
    }

    /**
     * Expert 2 (re‑examined): Verify that the exception is indeed a checked
     * {@link Exception} (i.e., not a RuntimeException). This is a simple type check
     * but confirms the class hierarchy expected by callers.
     */
    @Test
    public void testExceptionIsChecked() throws URISyntaxException {
        URI uri = new URI("http://example.org/fhir/Encounter/456");
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(uri);

        assertTrue("AmbiguousResourceURIException must be a subclass of java.lang.Exception",
                ex instanceof Exception);
        assertFalse("AmbiguousResourceURIException must NOT be a subclass of java.lang.RuntimeException",
                ex instanceof RuntimeException);
    }
}
