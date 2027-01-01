/*
 * Tests for de.fhlintstone.packages.AmbiguousResourceURIException
 */
package de.fhlintstone.packages;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.URI;
import java.net.URISyntaxException;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;

/**
 * JUnit 4 test suite covering every public member of {@link AmbiguousResourceURIException}:
 * <ul>
 *     <li>{@code AmbiguousResourceURIException(URI)}</li>
 *     <li>{@code URI getURI()}</li>
 * </ul>
 * plus the inherited {@link Throwable} behaviour that the class relies on.
 */
public class AmbiguousResourceURIExceptionTest {

    /* ------------------------------------------------------------------ */
    /* helpers                                                            */
    /* ------------------------------------------------------------------ */

    /**
     * The exact message template used by the production code.
     */
    private static String expectedMessage(URI uri) {
        return String.format("The URI %s is not unique within the loaded packages", uri);
    }

    /* ================================================================== */
    /* 1. BASIC FUNCTIONALITY                                             */
    /* ================================================================== */

    @Test
    public void constructorStoresGivenUriAndGetterReturnsIt() {
        URI uri = URI.create("https://build.fhir.org/ig/example/Patient/patient-example");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertNotNull("the exception must be created", exception);
        assertEquals(uri, exception.getURI());
    }

    @Test
    public void getterReturnsExactlyTheSameUriInstance() {
        URI uri = URI.create("urn:oid:1.2.3.4.5");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        // no defensive copy, no wrapping - identity must be preserved
        assertSame(uri, exception.getURI());
    }

    @Test
    public void messageFollowsDocumentedTemplate() {
        URI uri = URI.create("http://example.com/fhir/StructureDefinition/my-structure");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertEquals(expectedMessage(uri), exception.getMessage());
        assertTrue(exception.getMessage().startsWith("The URI http://example.com/fhir/StructureDefinition/my-structure"));
        assertTrue(exception.getMessage().endsWith("is not unique within the loaded packages"));
    }

    @Test
    public void messageUsesUriToStringRepresentation() {
        URI uri = URI.create("fhir:Patient/123?summary=true#elem");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertThat(exception.getMessage(), Matchers.containsString(uri.toString()));
    }

    @Test
    public void exceptionIsAnInstanceOfTheCheckedExceptionType() {
        AmbiguousResourceURIException exception =
                new AmbiguousResourceURIException(URI.create("http://example.com/a"));

        assertTrue(exception instanceof AmbiguousResourceURIException);
        assertTrue("must remain a checked exception", exception instanceof Exception);
        assertFalse("must not be an unchecked exception", exception instanceof RuntimeException);
    }

    @Test
    public void exceptionCanBeCaughtAsDeclaredExceptionType() throws Exception {
        URI uri = URI.create("http://example.com/b");

        try {
            throw new AmbiguousResourceURIException(uri);
        } catch (AmbiguousResourceURIException e) {
            assertEquals(uri, e.getURI());
        }
    }

    /* ================================================================== */
    /* 2. EDGE CASES AND EXCEPTION HANDLING                               */
    /* ================================================================== */

    @Test
    public void nullUriIsAcceptedAndRenderedAsLiteralNull() {
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(null);

        assertNull("a null URI must simply be carried along", exception.getURI());
        assertEquals("The URI null is not unique within the loaded packages", exception.getMessage());
    }

    @Test
    public void nullUriDoesNotTriggerAnyFurtherExceptionOnRepeatedAccess() {
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(null);

        // repeated calls must be stable and side effect free
        assertNull(exception.getURI());
        assertNull(exception.getURI());
        assertEquals(expectedMessage(null), exception.getMessage());
    }

    @Test
    public void uriFieldIsImmutableAcrossRepeatedGetters() {
        URI uri = URI.create("http://example.com/c");
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        URI first = exception.getURI();
        exception.getMessage();          // touch other members
        exception.printStackTrace(new PrintStream(new ByteArrayOutputStream()));
        URI second = exception.getURI();

        assertSame(first, second);
        assertEquals(uri, second);
    }

    @Test
    public void noCauseIsAttachedByDefault() {
        AmbiguousResourceURIException exception =
                new AmbiguousResourceURIException(URI.create("http://example.com/d"));

        assertNull("the current implementation carries no cause", exception.getCause());
        assertNull(exception.getInitializedCause());
    }

    @Test
    public void noSuppressedExceptionsArePresentByDefault() {
        AmbiguousResourceURIException exception =
                new AmbiguousResourceURIException(URI.create("http://example.com/e"));

        assertEquals(0, exception.getSuppressed().length);
        assertArrayEquals(new Throwable[0], exception.getSuppressed());
    }

    @Test
    public void toStringContainsSimpleClassNameAndMessage() {
        URI uri = URI.create("http://example.com/f");
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertEquals("de.fhlintstone.packages.AmbiguousResourceURIException: " + expectedMessage(uri),
                exception.toString());
        assertTrue(exception.toString().startsWith(AmbiguousResourceURIException.class.getSimpleName() + ": "));
    }

    @Test
    public void stackTraceIsMaterialisedForAThrownException() {
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(URI.create("http://example.com/g"));

        try {
            throw exception;
        } catch (AmbiguousResourceURIException e) {
            assertNotNull(e.getStackTrace());
            assertTrue(e.getStackTrace().length > 0);
            assertEquals(AmbiguousResourceURIException.class.getName(), e.getStackTrace()[0].getClassName());
        }
    }

    @Test
    public void stackTraceIsPrintableWithoutThrowing() {
        final AmbiguousResourceURIException exception =
                new AmbiguousResourceURIException(URI.create("http://example.com/h"));

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream stream = new PrintStream(buffer);
        try {
            exception.printStackTrace(stream);
            stream.flush();
        } finally {
            stream.close();
        }

        String printed = buffer.toString();
        assertTrue(printed.contains(AmbiguousResourceURIException.class.getName()));
        assertTrue(printed.contains(expectedMessage(URI.create("http://example.com/h"))));
    }

    @Test
    public void fillInStackTraceWorksOnANeverThrownInstance() {
        AmbiguousResourceURIException exception =
                new AmbiguousResourceURIException(URI.create("http://example.com/i"));

        int before = exception.getStackTrace().length;
        exception.fillInStackTrace();
        int after = exception.getStackTrace().length;

        assertTrue(after >= before);
        assertTrue(after > 0);
        // the payload must survive a stack trace refresh
        assertEquals(URI.create("http://example.com/i"), exception.getURI());
    }

    @Test
    public void relativeAndOpaqueUrisAreSupported() {
        URI relative = URI.create("some/relative/path");
        URI opaque = URI.create("tag:last-part-of-example");

        assertEquals(relative, new AmbiguousResourceURIException(relative).getURI());
        assertEquals(opaque, new AmbiguousResourceURIException(opaque).getURI());
        assertEquals(expectedMessage(opaque), new AmbiguousResourceURIException(opaque).getMessage());
    }

    @Test
    public void uriWithQueryAndFragmentIsKeptIntact() throws URISyntaxException {
        URI uri = new URI("https://example.com/fhir?bundle=id#frag");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertEquals(uri, exception.getURI());
        assertEquals("query", exception.getURI().getQuery());
        assertEquals("fragment", exception.getURI().getFragment());
        assertEquals(expectedMessage(uri), exception.getMessage());
    }

    @Test
    public void nonAsciiCharactersSurviveTheRoundTrip() {
        URI uri = URI.create("http://example.com/fhir/Patient/patient-beispiel-%C3%BC");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertEquals(uri, exception.getURI());
        assertThat(exception.getMessage(), Matchers.containsString("patient-beispiel-%C3%BC"));
    }

    @Test
    public void percentSignsInsideTheUriDoNotBreakFormatting() {
        // guards against misuse of the URI text as a format string
        URI uri = URI.create("http://example.com/%s%d%n");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertEquals(expectedMessage(uri), exception.getMessage());
        assertEquals(uri, exception.getURI());
    }

    @Test
    public void veryLongUriIsHandledWithoutTruncation() {
        StringBuilder builder = new StringBuilder("http://example.com/");
        for (int i = 0; i < 200; i++) {
            builder.append("segment").append(i).append('/');
        }
        URI uri = URI.create(builder.toString());

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertEquals(uri, exception.getURI());
        assertTrue(exception.getMessage().contains(uri.toString()));
    }

    @Test
    public void instancesWithEqualUrisUseIdentitySemantics() {
        URI uri = URI.create("http://example.com/j");

        AmbiguousResourceURIException first = new AmbiguousResourceURIException(uri);
        AmbiguousResourceURIException second = new AmbiguousResourceURIException(uri);

        assertEquals(first.getURI(), second.getURI());
        assertNotSame(first, second);
        assertNotEquals(first, second);                       // equals() is not overridden
        assertEquals(first.hashCode(), Integer.valueOf(System.identityHashCode(first)));
        assertFalse(first.equals(second));
    }

    @Test
    public void sameExceptionInstanceCanBeReusedForSeveralThrows() throws Exception {
        URI uri = URI.create("http://example.com/k");
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        for (int i = 0; i < 2; i++) {
            try {
                throw exception;
            } catch (AmbiguousResourceURIException e) {
                assertSame(exception, e);
                assertSame(uri, e.getURI());
                assertEquals(expectedMessage(uri), e.getMessage());
            }
        }
    }

    @Test
    public void exceptionCanWrapAnotherThrowableThroughInitCause() {
        URI uri = URI.create("http://example.com/l");
        IllegalStateException root = new IllegalStateException("multiple resources found");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);
        exception.initCause(root);

        assertSame(root, exception.getCause());
        assertSame(uri, exception.getURI());
        assertEquals(expectedMessage(uri), exception.getMessage());
    }

    @Test
    public void suppressedExceptionsCanBeAddedWithoutLosingPayload() {
        URI uri = URI.create("http://example.com/m");
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);
        Throwable suppressed = new RuntimeException("secondary problem");

        exception.addSuppressed(suppressed);

        assertEquals(1, exception.getSuppressed().length);
        assertSame(suppressed, exception.getSuppressed()[0]);
        assertSame(uri, exception.getURI());
    }
}
