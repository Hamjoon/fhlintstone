package de.fhlintstone.packages;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.net.URI;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link AmbiguousResourceURIException}.
 *
 * <p>The class under test has two members: the constructor
 * {@code AmbiguousResourceURIException(URI)} (which also fixes the exception message) and
 * {@code getURI()}. Everything else (toString, stack trace, serialization, checked-exception
 * semantics) is inherited from {@link Throwable} / {@link Exception} and is verified here only
 * insofar as this class relies on it.</p>
 */
public class AmbiguousResourceURIExceptionTest {

    /** Exact template used by the constructor: "The URI %s is not unique within the loaded packages". */
    private static final String MESSAGE_TEMPLATE = "The URI %s is not unique within the loaded packages";

    private static final String CLASS_NAME = "de.fhlintstone.packages.AmbiguousResourceURIException";

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static AmbiguousResourceURIException newException(String uriString) {
        return new AmbiguousResourceURIException(URI.create(uriString));
    }

    /** Helper used to prove the exception can be declared in a {@code throws} clause. */
    private static void throwForUri(URI uri) throws AmbiguousResourceURIException {
        throw new AmbiguousResourceURIException(uri);
    }

    // ==================================================================
    // Constructor: happy path
    // ==================================================================

    @Test
    public void constructorStoresTheGivenUriInstance() {
        URI uri = URI.create("http://example.org/fhir/Patient");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        // the very same instance must be retained (final field, direct assignment)
        assertSame(uri, exception.getURI());
    }

    @Test
    public void constructorKeepsComplexUriUnchanged() {
        URI uri = URI.create("http://example.org/fhir/Patient/123/_history/2?_format=json#meta");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertSame(uri, exception.getURI());
        assertEquals(uri, exception.getURI());
        assertEquals("http://example.org/fhir/Patient/123/_history/2?_format=json#meta",
                exception.getURI().toString());
    }

    @Test
    public void constructorKeepsRelativeUriUnchanged() {
        URI relative = URI.create("Patient/123/_history/1");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(relative);

        assertSame(relative, exception.getURI());
        assertEquals("Patient/123/_history/1", exception.getURI().toString());
    }

    // ==================================================================
    // Constructor: message formatting
    // ==================================================================

    @Test
    public void messageIsFormattedExactlyAsDocumented() {
        URI uri = URI.create("http://example.org/fhir/StructureDefinition/patient");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertEquals("The URI http://example.org/fhir/StructureDefinition/patient"
                + " is not unique within the loaded packages", exception.getMessage());
        assertEquals(String.format(MESSAGE_TEMPLATE, uri), exception.getMessage());
    }

    @Test
    public void messageEmbedsTheReturnedUri() {
        AmbiguousResourceURIException exception =
                newException("https://example.org/fhir/Patient?identifier=1234");

        assertThat(exception.getMessage(), containsString(exception.getURI().toString()));
        assertThat(exception.getMessage(), containsString("is not unique within the loaded packages"));
    }

    @Test
    public void messageIsStableAcrossInvocations() {
        AmbiguousResourceURIException exception = newException("http://example.org/fhir/Observation");

        String first = exception.getMessage();
        String second = exception.getMessage();

        assertNotNull(first);
        assertEquals(first, second);
        assertEquals(first, exception.getMessage());
    }

    // ==================================================================
    // Constructor: edge cases
    // ==================================================================

    @Test
    public void constructorAcceptsNullUriWithoutThrowing() {
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(null);

        assertNull(exception.getURI());
        assertThat(exception.getURI(), nullValue());
    }

    @Test
    public void messageForNullUriUsesTheLiteralNull() {
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(null);

        // String.format("%s", null) renders "null"
        assertEquals("The URI null is not unique within the loaded packages", exception.getMessage());
    }

    @Test
    public void constructorAcceptsEmptyUri() {
        AmbiguousResourceURIException exception = newException("");

        assertEquals(URI.create(""), exception.getURI());
        assertEquals("", exception.getURI().toString());
        // two spaces: the empty URI renders as nothing
        assertEquals("The URI  is not unique within the loaded packages", exception.getMessage());
    }

    @Test
    public void constructorAcceptsPercentEncodedAndSpecialCharacters() {
        URI uri = URI.create("https://example.org/fhir/Patient?name=J%C3%B6s%C3%A9&active=true#all");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertSame(uri, exception.getURI());
        assertEquals(String.format(MESSAGE_TEMPLATE, uri), exception.getMessage());
        assertThat(exception.getMessage(), containsString("J%C3%B6s%C3%A9"));
    }

    // ==================================================================
    // getURI()
    // ==================================================================

    @Test
    public void getUriIsIdempotent() {
        URI uri = URI.create("http://example.org/fhir/MedicationRequest");
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertSame(uri, exception.getURI());
        assertSame(uri, exception.getURI());
        assertSame(exception.getURI(), exception.getURI());
    }

    @Test
    public void getUriReturnsEqualValueForEquivalentButDistinctUriInstances() {
        URI first = URI.create("http://example.org/fhir/Patient?_id=1");
        URI second = URI.create("http://example.org/fhir/Patient?_id=1");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(second);

        assertEquals(first, exception.getURI());
        assertSame(second, exception.getURI());
    }

    @Test
    public void getUriReturnsNullWhenConstructedWithNull() {
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(null);

        assertNull(exception.getURI());
    }

    // ==================================================================
    // Exception semantics (checked exception)
    // ==================================================================

    @Test
    public void exceptionIsACheckedException() {
        AmbiguousResourceURIException exception = newException("http://example.org/fhir/Patient");

        assertTrue(exception instanceof Exception);
        assertFalse(exception instanceof RuntimeException);
        assertFalse(exception instanceof Error);
    }

    @Test
    public void exceptionHasNoCause() {
        AmbiguousResourceURIException exception = newException("http://example.org/fhir/Patient");

        // only super(String) is used by the constructor, therefore no cause is attached
        assertNull(exception.getCause());
        assertNull(exception.getSuppressed());
        assertEquals(0, exception.getSuppressed().length);
    }

    @Test
    public void exceptionCanBeThrownAndCaughtWithItsUriIntact() {
        URI uri = URI.create("http://example.org/fhir/ValueSet/lab-codes");

        try {
            throw new AmbiguousResourceURIException(uri);
        } catch (AmbiguousResourceURIException e) {
            assertSame(uri, e.getURI());
            assertEquals(String.format(MESSAGE_TEMPLATE, uri), e.getMessage());
        }
    }

    @Test
    public void exceptionCanBeDeclaredInAThrowsClause() {
        URI uri = URI.create("http://example.org/fhir/CapabilityStatement");

        try {
            throwForUri(uri);
            fail("expected an AmbiguousResourceURIException to be thrown");
        } catch (AmbiguousResourceURIException e) {
            assertSame(uri, e.getURI());
            assertThat(e.getMessage(), startsWith("The URI http://example.org/fhir/CapabilityStatement "));
        }
    }

    @Test
    public void stackTraceContainsTheConstructorFrame() {
        AmbiguousResourceURIException exception = newException("http://example.org/fhir/Patient");

        StackTraceElement[] trace = exception.getStackTrace();
        assertNotNull(trace);
        assertTrue("stack trace must not be empty", trace.length > 0);

        boolean hasConstructorFrame = false;
        for (StackTraceElement element : trace) {
            if (CLASS_NAME.equals(element.getClassName()) && "<init>".equals(element.getMethodName())) {
                hasConstructorFrame = true;
                break;
            }
        }
        assertTrue("stack trace should contain the constructor frame", hasConstructorFrame);
    }

    @Test
    public void toStringContainsFullyQualifiedClassNameAndMessage() {
        AmbiguousResourceURIException exception = newException("http://example.org/fhir/Patient");

        assertEquals(CLASS_NAME + ": " + exception.getMessage(), exception.toString());
        assertThat(exception.toString(), startsWith(CLASS_NAME + ": "));
    }

    @Test
    public void printStackTraceWritesClassNameAndMessage() {
        AmbiguousResourceURIException exception = newException("http://example.org/fhir/Patient");

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        exception.printStackTrace(new PrintWriter(bytes, true));
        String printed = bytes.toString();

        assertThat(printed, containsString(CLASS_NAME));
        assertThat(printed, containsString(exception.getMessage()));
    }

    @Test
    public void distinctInstancesWithEqualUriAreNotTheSameObject() {
        URI uri = URI.create("http://example.org/fhir/Patient");
        AmbiguousResourceURIException first = new AmbiguousResourceURIException(uri);
        AmbiguousResourceURIException second = new AmbiguousResourceURIException(uri);

        // Throwable does not override equals(): identity semantics apply
        assertSame(first.getURI(), second.getURI());
        assertFalse(first.equals(second));
        assertTrue(first.equals(first));
    }

    @Test
    public void exceptionSurvivesSerializationRoundTrip() throws IOException, ClassNotFoundException {
        URI uri = URI.create("https://example.org/fhir/Patient/123");
        AmbiguousResourceURIException original = new AmbiguousResourceURIException(uri);

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ObjectOutputStream out = new ObjectOutputStream(bytes);
        out.writeObject(original);
        out.flush();
        out.close();

        ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()));
        AmbiguousResourceURIException restored = (AmbiguousResourceURIException) in.readObject();
        in.close();

        assertEquals(uri, restored.getURI());
        assertEquals(original.getMessage(), restored.getMessage());
    }
}
