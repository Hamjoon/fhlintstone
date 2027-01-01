/*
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
 */
package de.fhlintstone.packages;

import java.net.URI;
import java.net.URISyntaxException;

import de.fhlintstone.packages.AmbiguousResourceURIException;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit 4 test suite for {@link AmbiguousResourceURIException}.
 *
 * Public API under test:
 *   - public AmbiguousResourceURIException(URI uri)
 *   - public URI getURI()
 *
 * All URI objects are constructed for real (URI.create / new URI), nothing is mocked.
 */
public class AmbiguousResourceURIExceptionTest {

    /** A realistic, canonical FHIR structure-definition URI. */
    private static final String PATIENT_URI = "http://hl7.org/fhir/StructureDefinition/Patient";

    // ---------------------------------------------------------------------------------------------
    // Typical use cases
    // ---------------------------------------------------------------------------------------------

    /**
     * Basic happy path: the URI handed to the constructor must be reported by getURI().
     */
    @Test
    public void testConstructorStoresUriAndGetterReturnsIt() {
        URI uri = URI.create(PATIENT_URI);

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertNotNull("the exception instance must be created", exception);
        assertThat(exception.getURI(), Matchers.equalTo(uri));
        assertThat(exception.getURI().toString(), Matchers.equalTo(PATIENT_URI));
    }

    /**
     * The getter is a plain accessor: repeated calls return the very same instance (no copy,
     * no state change, no lazy computation).
     */
    @Test
    public void testGetURIReturnsExactlyTheGivenInstanceEveryTime() {
        URI uri = URI.create(PATIENT_URI);
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        URI firstCall = exception.getURI();
        URI secondCall = exception.getURI();

        assertThat(firstCall, Matchers.sameInstance(uri));
        assertThat(secondCall, Matchers.sameInstance(firstCall));
        assertThat(exception.getURI(), Matchers.sameInstance(uri));
    }

    /**
     * Resource lookups in FHIR often deal with relative references - the exception must not
     * require an absolute URI.
     */
    @Test
    public void testConstructorAcceptsRelativeReference() throws URISyntaxException {
        URI uri = new URI("StructureDefinition/Patient");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertThat(exception.getURI(), Matchers.equalTo(uri));
        assertThat(exception.getURI().toString(), Matchers.equalTo("StructureDefinition/Patient"));
        assertFalse("a relative reference is not absolute", exception.getURI().isAbsolute());
    }

    /**
     * The exception is a *checked* exception (extends Exception, not RuntimeException), so
     * callers are forced to declare or catch it.
     */
    @Test
    public void testExceptionIsACheckedException() {
        assertTrue("must derive from Exception",
                Exception.class.isAssignableFrom(AmbiguousResourceURIException.class));
        assertTrue("must derive from Throwable",
                Throwable.class.isAssignableFrom(AmbiguousResourceURIException.class));
        assertFalse("must NOT be an unchecked exception",
                RuntimeException.class.isAssignableFrom(AmbiguousResourceURIException.class));
    }

    /**
     * End-to-end usage: the exception is thrown by a lookup and carries the ambiguous URI
     * back to the catching code unchanged.
     */
    @Test
    public void testExceptionCanBeThrownAndCaught() {
        URI uri = URI.create(PATIENT_URI);

        try {
            simulateAmbiguousLookup(uri);
            fail("an AmbiguousResourceURIException was expected");
        } catch (AmbiguousResourceURIException e) {
            assertThat(e.getURI(), Matchers.sameInstance(uri));
            assertThat(e.getURI(), Matchers.equalTo(URI.create(PATIENT_URI)));
        }
    }

    /**
     * The message built inside the constructor (via super(String.format(...))) names the
     * offending URI so the failure is diagnosable.
     */
    @Test
    public void testMessageMentionsTheAmbiguousUri() {
        URI uri = URI.create(PATIENT_URI);

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertNotNull(exception.getMessage());
        assertThat(exception.getMessage(), Matchers.containsString(PATIENT_URI));
    }

    // ---------------------------------------------------------------------------------------------
    // Edge cases
    // ---------------------------------------------------------------------------------------------

    /**
     * The constructor performs no input validation, therefore a null URI is tolerated and is
     * simply handed back by the getter (no NullPointerException may be assumed).
     */
    @Test
    public void testConstructorToleratesNullUri() {
        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(null);

        assertNotNull(exception);
        assertNull("the stored URI stays null when null was supplied", exception.getURI());
    }

    /**
     * Boundary value: the empty URI ("").
     */
    @Test
    public void testConstructorAcceptsEmptyUri() throws Exception {
        URI empty = new URI("");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(empty);

        assertThat(exception.getURI(), Matchers.equalTo(empty));
        assertThat(exception.getURI().toString(), Matchers.equalTo(""));
    }

    /**
     * Opaque URIs (URN style) are supported as well - no scheme handling is applied.
     */
    @Test
    public void testConstructorAcceptsOpaqueUrn() {
        URI urn = URI.create("urn:oid:1.2.276.0.76.10.8.1751.5");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(urn);

        assertThat(exception.getURI(), Matchers.equalTo(urn));
        assertThat(exception.getURI().toString(),
                Matchers.equalTo("urn:oid:1.2.276.0.76.10.8.1751.5"));
    }

    /**
     * Every component of a hierarchical URI (scheme, authority, path, query, fragment) must be
     * preserved byte for byte.
     */
    @Test
    public void testConstructorPreservesQueryPathAndFragment() throws Exception {
        URI uri = new URI("http://example.org/fhir/Patient?name=Fred&active=true#conflict");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertThat(exception.getURI().getScheme(), Matchers.equalTo("http"));
        assertThat(exception.getURI().getHost(), Matchers.equalTo("example.org"));
        assertThat(exception.getURI().getPath(), Matchers.equalTo("/fhir/Patient"));
        assertThat(exception.getURI().getQuery(), Matchers.equalTo("name=Fred&active=true"));
        assertThat(exception.getURI().getFragment(), Matchers.equalTo("conflict"));
        assertThat(exception.getURI(), Matchers.equalTo(uri));
    }

    /**
     * Percent-encoding must not be decoded or re-encoded by the exception.
     */
    @Test
    public void testConstructorKeepsPercentEncodingVerbatim() throws Exception {
        URI uri = new URI("http://example.org/fhir/Patient%20Rule");

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(uri);

        assertThat(exception.getURI().toASCIIString(),
                Matchers.equalTo("http://example.org/fhir/Patient%20Rule"));
        assertThat(exception.getURI().getRawPath(),
                Matchers.equalTo("/fhir/Patient%20Rule"));
    }

    /**
     * Two URIs differing only in case are distinct resources; the exception keeps them apart.
     */
    @Test
    public void testCaseDifferencesArePreserved() {
        URI upper = URI.create("http://example.org/fhir/Patient");
        URI lower = URI.create("http://example.org/fhir/patient");

        AmbiguousResourceURIException upperCase = new AmbiguousResourceURIException(upper);
        AmbiguousResourceURIException lowerCase = new AmbiguousResourceURIException(lower);

        assertThat(upperCase.getURI(), Matchers.equalTo(upper));
        assertThat(lowerCase.getURI(), Matchers.equalTo(lower));
        assertThat(upperCase.getURI(), Matchers.not(Matchers.equalTo(lowerCase.getURI())));
    }

    /**
     * A long URI is retained completely (truncation/normalisation must not happen).
     */
    @Test
    public void testVeryLongUriIsRetainedUnchanged() {
        StringBuilder builder = new StringBuilder("http://example.org/fhir/StructureDefinition/");
        for (int i = 0; i < 200; i++) {
            builder.append("Segment").append(i).append('-');
        }
        URI longUri = URI.create(builder.toString());

        AmbiguousResourceURIException exception = new AmbiguousResourceURIException(longUri);

        assertThat(exception.getURI(), Matchers.equalTo(longUri));
        assertThat(exception.getURI().toString(), Matchers.equalTo(longUri.toString()));
        assertThat(exception.getURI().toString().length(), Matchers.equalTo(longUri.toString().length()));
    }

    /**
     * The URI field is final and per-instance: two exceptions never share or overwrite state.
     */
    @Test
    public void testIndependentInstancesKeepTheirOwnUri() {
        URI patient = URI.create(PATIENT_URI);
        URI observation = URI.create("http://example.org/fhir/Observation");

        AmbiguousResourceURIException patientException = new AmbiguousResourceURIException(patient);
        AmbiguousResourceURIException observationException = new AmbiguousResourceURIException(observation);

        assertThat(patientException.getURI(), Matchers.equalTo(patient));
        assertThat(observationException.getURI(), Matchers.equalTo(observation));
        assertNotSame(patientException.getURI(), observationException.getURI());

        // reading one instance must not influence the other
        assertThat(patientException.getURI(), Matchers.equalTo(patient));
    }

    // ---------------------------------------------------------------------------------------------
    // Error scenarios
    // ---------------------------------------------------------------------------------------------

    /**
     * Malformed URI strings are rejected while parsing the URI (URISyntaxException); such a
     * value can never reach the exception constructor.
     */
    @Test(expected = URISyntaxException.class)
    public void testMalformedUriStringIsRejectedWhileParsing() throws Exception {
        new URI("http://example.org/fhir/Pat ient"); // illegal blank character
    }

    /**
     * A URI containing characters that URI cannot represent leads to an IllegalArgumentException
     * at parse time - again upstream of the exception under test.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testIllegalCharacterIsRejectedWhileCreatingUri() {
        URI.create("http://example.org/fhir/Pa tient"); // blank is illegal for URI.create
    }

    // ---------------------------------------------------------------------------------------------
    // Helper
    // ---------------------------------------------------------------------------------------------

    /**
     * Simulates an {@code IPackageRegistry} lookup that discovered several resources claiming the
     * same, supposedly unique, URI.
     */
    private void simulateAmbiguousLookup(URI uri) throws AmbiguousResourceURIException {
        throw new AmbiguousResourceURIException(uri);
    }
}
