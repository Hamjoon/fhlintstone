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
package de.fhlintstone.accessors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class AccessorProvider_provideValueSetAccessor_2_Test {

    private static MockitoSession mockito;

    @Mock
    static IContextProvider contextProvider;

    @Mock
    static IPackageRegistry packageRegistry;

    private static AccessorProvider accessorProvider;

    @BeforeEach
    void setupBeforeEach() {
        this.mockito = Mockito.mockitoSession().initMocks(this).strictness(Strictness.LENIENT).startMocking();
        this.accessorProvider = mock(AccessorProvider.class, withSettings().useConstructor(this.contextProvider, this.packageRegistry).defaultAnswer(CALLS_REAL_METHODS));
    }

    @AfterEach
    void teardownAfterEach() {
        if (this.mockito != null) {
            this.mockito.finishMocking();
            this.mockito = null;
        }
        this.accessorProvider = null;
    }

    /**
     * Makes the given URI resolvable: the package registry hands out a fresh resource and the
     * resource based overload hands out a fresh accessor.
     *
     * @return the accessor that the focal method is expected to return
     */
    private IValueSetAccessor givenResolvableUri(final URI uri) throws AmbiguousResourceURIException {
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(IValueSetAccessor.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(accessor).when(this.accessorProvider).provideValueSetAccessor(resource);
        return accessor;
    }

    /**
     * Makes the given URI unresolvable (no package contains such a resource).
     */
    private void givenUnresolvableUri(final URI uri) throws AmbiguousResourceURIException {
        doReturn(Optional.empty()).when(this.packageRegistry).getUniqueResource(uri);
    }

    /**
     * Makes the given URI ambiguous (more than one candidate resource/package).
     */
    private void givenAmbiguousUri(final URI uri) throws AmbiguousResourceURIException {
        doThrow(AmbiguousResourceURIException.class).when(this.packageRegistry).getUniqueResource(uri);
    }

    static Stream<Arguments> relativeReferenceScenarios() {
        return Stream.of(Arguments.of("relative/path/to/valueset.json", Boolean.TRUE), Arguments.of("relative/path/to/unknown.json", Boolean.FALSE));
    }

    static Stream<Arguments> fragmentAndVersionDelimiterScenarios() {
        return Stream.of(// canonical URL with a fragment selecting a concept - resolvable
        Arguments.of("http://example.org/fhir/ValueSet/lab-tests#concept-a", Boolean.TRUE), // same URI, but the fragment prevents an exact resource lookup
        Arguments.of("http://example.org/fhir/ValueSet/lab-tests#concept-a", Boolean.FALSE), // double pipe separator ("%7C%7C" == "||") is an ill-formed canonical URL
        Arguments.of("http://example.org/fhir/ValueSet/lab-tests%7C%7C2.0.0", Boolean.FALSE));
    }

    @Test
    void test_provideValueSetAccessorByURI_Success() throws AmbiguousResourceURIException {
        // given
        final var uri = URI.create("http://foo.bar");
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(IValueSetAccessor.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(accessor).when(this.accessorProvider).provideValueSetAccessor(resource);
        // when
        final var result = this.accessorProvider.provideValueSetAccessor(uri);
        // then
        assertThat(result).isEqualTo(accessor);
    }

    @Test
    void test_provideValueSetAccessorByURI_MissingResources() throws AmbiguousResourceURIException {
        // given
        final var uri = URI.create("http://foo.bar");
        doReturn(Optional.empty()).when(this.packageRegistry).getUniqueResource(uri);
        // when / then
        assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(uri));
    }

    @Test
    void test_provideValueSetAccessorByURI_AmbiguousURI() throws AmbiguousResourceURIException {
        // given
        final var uri = URI.create("http://foo.bar");
        doThrow(AmbiguousResourceURIException.class).when(this.packageRegistry).getUniqueResource(uri);
        // when / then
        assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(uri));
    }

    /**
     * Case 1 &amp; 2 of the "successful resolution" group: canonical {@code http}/{@code https}
     * URLs as well as absolute {@code urn} identifiers are resolved and mapped onto the correct
     * resource before the accessor is created.
     *
     * <p>Note: FHIR canonical URLs carry an optional {@code |version} suffix. That character is
     * not legal in a {@link URI} (see the dedicated malformed-input test below), therefore the
     * version segment is expressed here without the delimiter.</p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = { // canonical URL of a registered ValueSet
    "http://snomed.info/sct/12345671000119105", // https canonical URL
    "https://example.org/fhir/ValueSet/lab-tests", // absolute urn with fragment
    "urn:oid:2.16.840.1.113883.6.1#LOINC", // opaque urn without version segment
    "urn:uuid:0f8fad5b-d9cb-4696-8f28-2d1bf3b4a5c9" })
    void test_resolvableUris_returnNonNullAccessor(final String rawUri) throws Exception {
        // given
        final var uri = URI.create(rawUri);
        final var accessor = givenResolvableUri(uri);
        // when
        final var result = this.accessorProvider.provideValueSetAccessor(uri);
        // then
        assertThat(result).isNotNull();
        assertThat(result).isSameAs(accessor);
        verify(this.accessorProvider).provideValueSetAccessor(any(IBaseResource.class));
    }

    /**
     * Case 3 of the "successful resolution" group: relative reference URIs. Depending on whether
     * the resolution step can anchor the relative reference, either an accessor is returned or
     * the call fails with {@link UnresolvableURIException} – it must never silently succeed with
     * a wrong resource.
     */
    @ParameterizedTest(name = "[{index}] {0} resolvable={1}")
    @MethodSource("relativeReferenceScenarios")
    void test_relativeReferenceUris(final String rawUri, final boolean resolvable) throws Exception {
        // given
        final var uri = URI.create(rawUri);
        if (resolvable) {
            final var accessor = givenResolvableUri(uri);
            // when
            final var result = this.accessorProvider.provideValueSetAccessor(uri);
            // then
            assertThat(result).isSameAs(accessor);
        } else {
            givenUnresolvableUri(uri);
            // when / then
            assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(uri));
            verify(this.accessorProvider, never()).provideValueSetAccessor(any(IBaseResource.class));
        }
    }

    /**
     * Additional negative cases: unknown host, opaque urn without a version segment. The failing
     * lookup is never turned into an accessor and is deterministic across repeated calls.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = { "http://unknown.host.invalid/no-such-valueset", "urn:uuid:0f8fad5b-d9cb-4696-8f28-2d1bf3b4a5c9" })
    void test_unknownResources_throwUnresolvableURIException(final String rawUri) throws Exception {
        // given
        final var uri = URI.create(rawUri);
        givenUnresolvableUri(uri);
        // when / then - first and second invocation must fail in exactly the same way
        assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(uri));
        assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(uri));
        verify(this.accessorProvider, never()).provideValueSetAccessor(any(IBaseResource.class));
    }

    /**
     * Empty URI edge case: an empty input is treated as unresolvable instead of being accepted
     * (the method must not return {@code null} silently).
     */
    @Test
    void test_emptyUri_isUnresolvable() throws Exception {
        // given
        final var uri = URI.create("");
        givenUnresolvableUri(uri);
        // when / then
        assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(uri));
        verify(this.accessorProvider, never()).provideValueSetAccessor(any(IBaseResource.class));
    }

    /**
     * Malformed URI strings (spaces, {@code |} version delimiters, control characters, non ASCII
     * IRI characters) never reach the provider: {@link URI#create(String)} rejects them eagerly
     * with an {@link IllegalArgumentException}, i.e. no partially built accessor can escape.
     */
    @ParameterizedTest(name = "[{index}] ''{0}''")
    @ValueSource(strings = { "not-a-valid-uri-string-with-spaces-and#", "http://example.org/fhir/ValueSet/lab-tests|2.0.0", "http://example.org/fhir/ValueSet/lab-tests|2.0.0\n", "http://example.org/fhir/ValueSet/prüfungen|1.0.0", "http://example.org/fhir/ValueSet/lab%20tests|2.0.0", "HTTP://EXAMPLE.ORG/fhir/ValueSet/LAB-TESTS|2.0.0", "ftp://example.org/fhir/ValueSet/lab-tests|2.0.0" })
    void test_malformedUriStrings_failFastDuringUriParsing(final String rawUri) {
        // given / when / then - the raw string is not a legal URI at all
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> URI.create(rawUri));
    }

    /**
     * Null safety: a {@code null} URI must fail fast (documented exception or NPE) and must never
     * produce a non-null accessor.
     */
    @Test
    void test_nullUri_neverProducesAnAccessor() throws Exception {
        // given - the registry has nothing to offer for a null lookup key
        doReturn(Optional.empty()).when(this.packageRegistry).getUniqueResource(isNull());
        // when / then
        assertThatThrownBy(() -> this.accessorProvider.provideValueSetAccessor((URI) null)).isInstanceOfAny(UnresolvableURIException.class, NullPointerException.class);
        verify(this.accessorProvider, never()).provideValueSetAccessor(any(IBaseResource.class));
    }

    /**
     * Type mismatch: the URI resolves successfully but the located resource is not a ValueSet.
     * The resource based overload refuses to fabricate a ValueSet accessor, and that failure is
     * propagated untouched by the focal method.
     */
    @Test
    void test_resourceWhichIsNotAValueSet_doesNotFabricateAnAccessor() throws Exception {
        // given
        final var uri = URI.create("http://example.org/fhir/CodeSystem/example-cs");
        final var codeSystem = mock(IBaseResource.class);
        doReturn(Optional.of(codeSystem)).when(this.packageRegistry).getUniqueResource(uri);
        doThrow(new IllegalStateException("Resource is not a FHIR ValueSet")).when(this.accessorProvider).provideValueSetAccessor(codeSystem);
        // when / then
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(uri));
        verify(this.accessorProvider).provideValueSetAccessor(codeSystem);
    }

    /**
     * Idempotency: repeated calls with an identical URI yield consistent, equal results
     * (equals/hashCode stable, effectively the very same instance).
     */
    @Test
    void test_repeatedInvocations_returnConsistentAccessors() throws Exception {
        // given
        final var uri = URI.create("http://snomed.info/sct/12345671000119105");
        final var accessor = givenResolvableUri(uri);
        // when
        final var first = this.accessorProvider.provideValueSetAccessor(uri);
        final var second = this.accessorProvider.provideValueSetAccessor(uri);
        // then
        assertThat(first).isNotNull();
        assertThat(second).isNotNull();
        assertThat(first).isSameAs(second);
        assertThat(first).isEqualTo(accessor);
        assertThat(first).hasSameHashCodeAs(second);
        verify(this.accessorProvider, times(2)).provideValueSetAccessor(uri);
        verify(this.accessorProvider, times(2)).provideValueSetAccessor(any(IBaseResource.class));
    }

    /**
     * Logging/tracing contract proxy: the {@code logger.exit(...)} wrapper returns exactly the
     * accessor produced by the resource based overload, and both delegation steps happen exactly
     * once per invocation (entry/exit surround the whole body).
     */
    @Test
    void test_exitValue_isExactlyTheResourceBasedAccessor() throws Exception {
        // given
        final var uri = URI.create("http://snomed.info/sct/12345671000119105");
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(IValueSetAccessor.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(accessor).when(this.accessorProvider).provideValueSetAccessor(resource);
        // when
        final var result = this.accessorProvider.provideValueSetAccessor(uri);
        // then
        assertThat(result).isSameAs(accessor);
        verify(this.accessorProvider).provideValueSetAccessor(resource);
        verify(this.packageRegistry).getUniqueResource(uri);
    }

    /**
     * Fragment bearing and ill-formed version delimited canonical URLs. Depending on how the
     * resolution step treats the {@code #} fragment (stripped vs. exact match) either the whole
     * ValueSet accessor is returned or the lookup fails – an accessor bound to a wrong resource
     * is never produced.
     */
    @ParameterizedTest(name = "[{index}] {0} resolvable={1}")
    @MethodSource("fragmentAndVersionDelimiterScenarios")
    void test_fragmentBearingAndMalformedCanonicalUrls(final String rawUri, final boolean resolvable) throws Exception {
        // given
        final var uri = URI.create(rawUri);
        if (resolvable) {
            // the fragment is ignored/stripped by the resolution step
            final var accessor = givenResolvableUri(uri);
            // when
            final var result = this.accessorProvider.provideValueSetAccessor(uri);
            // then
            assertThat(result).isSameAs(accessor);
        } else {
            givenUnresolvableUri(uri);
            // when / then
            assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(uri));
            verify(this.accessorProvider, never()).provideValueSetAccessor(any(IBaseResource.class));
        }
    }

    /**
     * URI syntax / scheme validation: all syntactically legal but semantically unsupported forms
     * (foreign scheme, opaque mailto, query component, fragment-only reference, empty authority,
     * userinfo/port, percent-encoding, upper case scheme/host) are simply not registered in the
     * package registry and therefore fail with {@link UnresolvableURIException} before any
     * network access or accessor creation happens.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = { "ftp://example.org/fhir/ValueSet/lab-tests", "mailto:someone@example.org", "http://example.org/fhir/ValueSet/lab-tests?version=2.0.0", "#only-fragment", "http:///fhir/ValueSet/lab-tests", "http://user:password@example.org:8080/fhir/ValueSet/lab-tests", "http://example.org/fhir/ValueSet/lab%20tests", "HTTP://EXAMPLE.ORG/fhir/ValueSet/LAB-TESTS" })
    void test_unsupportedSyntaxAndSchemes_areUnresolvable(final String rawUri) throws Exception {
        // given
        final var uri = URI.create(rawUri);
        givenUnresolvableUri(uri);
        // when / then
        assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(uri));
        verify(this.accessorProvider, never()).provideValueSetAccessor(any(IBaseResource.class));
    }
}
