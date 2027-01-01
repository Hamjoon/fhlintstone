package de.fhlintstone.packages;

import org.junit.Test;
import java.net.URI;
import java.net.URISyntaxException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link AmbiguousResourceURIException}.
 *
 * These tests verify:
 * <ul>
 *   <li>the constructor stores the supplied {@link URI} correctly,</li>
 *   <li>the generated exception message follows the documented format,</li>
 *   <li>behaviour when {@code null} is supplied as the URI,</li>
 *   <li>that the class is a checked exception (i.e., extends {@link Exception}).</li>
 * </ul>
 */
public class AmbiguousResourceURIExceptionTest {

    /**
     * Helper to create a {@link URI} without having to handle {@link URISyntaxException} in each test.
     */
    private static URI uri(String s) {
        try {
            return new URI(s);
        } catch (URISyntaxException e) {
            // Fail fast – the test data is under our control.
            throw new IllegalArgumentException("Invalid test URI: " + s, e);
        }
    }

    @Test
    public void testConstructorSetsURIAndMessage() {
        URI testUri = uri("http://example.org/fhir/Patient/123");
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(testUri);

        // Verify the stored URI is exactly the one we passed.
        assertSame("getURI() should return the same instance supplied to the constructor", testUri, ex.getURI());

        // Verify the message follows the format defined in the source.
        String expectedMessage = String.format("The URI %s is not unique within the loaded packages", testUri);
        assertEquals("Exception message does not match the expected format", expectedMessage, ex.getMessage());
    }

    @Test
    public void testMessageFormattingWithVariousURIs() {
        // Simple path URI
        URI simple = uri("/local/path");
        AmbiguousResourceURIException exSimple = new AmbiguousResourceURIException(simple);
        assertThat(exSimple.getMessage(), containsString(simple.toString()));

        // URI with query parameters
        URI withQuery = uri("https://example.com/resource?id=42&active=true");
        AmbiguousResourceURIException exQuery = new AmbiguousResourceURIException(withQuery);
        assertThat(exQuery.getMessage(), containsString(withQuery.toString()));

        // URI with fragment
        URI withFragment = uri("urn:uuid:1234-5678#section2");
        AmbiguousResourceURIException exFragment = new AmbiguousResourceURIException(withFragment);
        assertThat(exFragment.getMessage(), containsString(withFragment.toString()));

        // URI containing spaces (encoded as %20)
        URI withSpaces = uri("file:///C:/Program%20Files/App/app.jar");
        AmbiguousResourceURIException exSpaces = new AmbiguousResourceURIException(withSpaces);
        assertThat(exSpaces.getMessage(), containsString(withSpaces.toString()));
    }

    @Test
    public void testConstructorWithNullURI() {
        // According to the source, null is allowed – String.format will render "null".
        AmbiguousResourceURIException ex = new AmbiguousResourceURIException(null);

        // The stored URI should be null.
        assertNull("getURI() should return null when the constructor is given null", ex.getURI());

        // The message should contain the literal string "null".
        String expectedMessage = "The URI null is not unique within the loaded packages";
        assertEquals("Message for null URI does not match expected format", expectedMessage, ex.getMessage());
    }

    @Test
    public void testExceptionIsCheckedException() {
        // Verify that the class extends java.lang.Exception (i.e., it is a checked exception).
        assertTrue("AmbiguousResourceURIException should be a subclass of Exception",
                Exception.class.isAssignableFrom(AmbiguousResourceURIException.class));

        // Also verify that it is not a RuntimeException.
        assertFalse("AmbiguousResourceURIException should not be a RuntimeException",
                RuntimeException.class.isAssignableFrom(AmbiguousResourceURIException.class));
    }

    @Test
    public void testSerializabilityContract() {
        // The class does not implement Serializable explicitly, but as it extends Exception,
        // it inherits serializability. This test ensures that the object can be serialized
        // and deserialized without loss of the URI field.
        URI originalUri = uri("http://example.org/resource");
        AmbiguousResourceURIException original = new AmbiguousResourceURIException(originalUri);

        try {
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            java.io.ObjectOutputStream out = new java.io.ObjectOutputStream(bos);
            out.writeObject(original);
            out.flush();

            java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(bos.toByteArray());
            java.io.ObjectInputStream in = new java.io.ObjectInputStream(bis);
            Object deserialized = in.readObject();

            assertThat("Deserialized object should be an AmbiguousResourceURIException",
                    deserialized, instanceOf(AmbiguousResourceURIException.class));

            AmbiguousResourceURIException deserializedEx = (AmbiguousResourceURIException) deserialized;
            assertEquals("URI after deserialization should match original", originalUri, deserializedEx.getURI());
            assertEquals("Message after deserialization should match original", original.getMessage(), deserializedEx.getMessage());
        } catch (Exception e) {
            fail("Serialization test failed with unexpected exception: " + e);
        }
    }
}
