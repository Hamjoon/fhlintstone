/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.packages;

import java.net.URI;

import de.fhlintstone.packages.AmbiguousResourceURIException;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AmbiguousResourceURIException}.
 */
public class AmbiguousResourceURIExceptionTest {

    private static final String PATIENT_URI = "http://hl7.org/fhir/Patient";

    /**
     * The exception must be a checked exception, i.e. derive from {@link Exception} and not from
     * {@link RuntimeException}.
     */
    @Test
    public void testIsCheckedException() {
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(URI.create(PATIENT_URI));

        assertTrue("AmbiguousResourceURIException must be an Exception",
                exception instanceof Exception);
        assertFalse("AmbiguousResourceURIException must not be a RuntimeException",
                exception instanceof RuntimeException);
    }

    /**
     * The URI handed to the constructor must be returned unchanged by {@code getURI()}.
     */
    @Test
    public void testGetURIReturnsConstructorArgument() {
        URI uri = URI.create(PATIENT_URI);

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertSame("getURI() must return exactly the URI passed to the constructor", uri, exception.getURI());
    }

    /**
     * A structurally equal but distinct URI instance must also be returned correctly.
     */
    @Test
    public void testGetURIEqualButDistinctInstance() {
        URI uri = URI.create("https://example.org/fhir/StructureDefinition/my-structure?version=1.0.0#fragment");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(URI.create(uri.toString()));

        assertNotNull(exception.getURI());
        assertEquals(uri, exception.getURI());
        assertThat(exception.getURI(), Matchers.is(Matchers.not(Matchers.sameInstance(uri))));
    }

    /**
     * {@code getURI()} must always deliver the same instance when called repeatedly.
     */
    @Test
    public void testGetURIIsStableAcrossCalls() {
        URI uri = URI.create("urn:oid:1.2.276.0.7232100.1");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertSame(exception.getURI(), exception.getURI());
    }

    /**
     * The message must be built from the given URI as described in the class documentation.
     */
    @Test
    public void testMessageContainsUri() {
        URI uri = URI.create(PATIENT_URI);

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        String expected = String.format("The URI %s is not unique within the loaded packages", uri);
        assertEquals(expected, exception.getMessage());
    }

    /**
     * The message must mention the ambiguous URI for any URI scheme.
     */
    @Test
    public void testMessageForVariousUris() {
        String[] uris = new String[] {
                "http://hl7.org/fhir/Patient",
                "https://example.org/fhir/ValueSet/demo",
                "file:/tmp/packages/core-resources.json",
                "urn:oid:1.2.276.0.7232100.1",
                "mailto:someone@example.org"
        };

        for (String value : uris) {
            URI uri = URI.create(value);
            AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

            assertEquals(String.format("The URI %s is not unique within the loaded packages", uri),
                    exception.getMessage());
            assertThat(exception.getMessage(), Matchers.containsString(value));
        }
    }

    /**
     * A {@code null} URI must still produce a valid exception whose {@code getURI()} returns
     * {@code null} and whose message contains the literal {@code null}.
     */
    @Test
    public void testNullUri() {
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(null);

        assertNull(exception.getURI());
        assertNotNull(exception.getMessage());
        assertThat(exception.getMessage(), Matchers.containsString("null"));
        assertThat(exception.getMessage(), Matchers.startsWith("The URI "));
    }

    /**
     * An empty URI must be accepted and reported back.
     */
    @Test
    public void testEmptyUri() {
        URI uri = URI.create("");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertEquals(uri, exception.getURI());
        assertEquals("", exception.getURI().toString());
        assertThat(exception.getMessage(), Matchers.containsString("is not unique within the loaded packages"));
    }

    /**
     * No cause must be attached to the exception since only a message is passed to the superclass.
     */
    @Test
    public void testNoCauseIsSet() {
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(URI.create(PATIENT_URI));

        assertNull(exception.getCause());
    }

    /**
     * The stack trace must initially be empty because nothing was thrown yet.
     */
    @Test
    public void testStackTraceIsEmptyBeforeThrowing() {
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(URI.create(PATIENT_URI));

        assertEquals(0, exception.getStackTrace().length);
    }

    /**
     * Two exceptions created for the same URI must not share state, but must be equal in their
     * observable content.
     */
    @Test
    public void testTwoInstancesAreIndependent() {
        URI uri = URI.create(PATIENT_URI);

        AmbiguousResourceURIException first = new AmbiguousResourceURIException(uri);
        AmbiguousResourceURIException second = new AmbiguousResourceURIException(URI.create(PATIENT_URI));

        assertNotSame(first, second);
        assertEquals(first.getURI(), second.getURI());
        assertEquals(first.getMessage(), second.getMessage());
    }

    /**
     * The {@code toString()} representation must contain the fully qualified class name and the
     * generated message.
     */
    @Test
    public void testToString() {
        URI uri = URI.create(PATIENT_URI);

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        String text = exception.toString();
        assertNotNull(text);
        assertThat(text, Matchers.containsString(AmbiguousResourceURIException.class.getName()));
        assertThat(text, Matchers.containsString(String.format("The URI %s is not unique within the loaded packages", uri)));
    }

    /**
     * The exception must be throwable and catchable as {@link Exception}.
     */
    @Test
    public void testThrowableAndCatchableAsException() throws Exception {
        final URI uri = URI.create(PATIENT_URI);

        try {
            throw new AmbiguousResourceURIException(uri);
        } catch (Exception caught) {
            assertTrue(caught instanceof AmbiguousResourceURIException);
            assertEquals(uri, ((AmbiguousResourceURIException) caught).getURI());
        }
    }

    /**
     * Once thrown, the stack trace of the exception must have been filled.
     * @throws Exception should never happen
     */
    @Test
    public void testStackTraceIsFilledAfterThrowing() {
        try {
            throw new AmbiguousResourceURIException(URI.create(PATIENT_URI));
        } catch (AmbiguousResourceURIException exception) {
            assertTrue(exception.getStackTrace().length > 0);
            assertEquals(uriAsString(PATIENT_URI), exception.getURI().toString());
        }
    }

    private static String uriAsString(String value) {
        return URI.create(value).toString();
    }
}
