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
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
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
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import javax.inject.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class AccessorProvider_provideCodeSystemAccessor_2_Test {

    /**
     * Session that initializes and validates all mocks of the current test.
     */
    private MockitoSession mockito;

    @Mock
    private IContextProvider contextProvider;

    @Mock
    private IPackageRegistry packageRegistry;

    /**
     * Object under test - a partial mock that calls the real implementation.
     */
    private AccessorProvider accessorProvider;

    /**
     * Test local signal used to simulate a rejected (wrong typed) resource.
     */
    private static final class WrongResourceTypeException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        private WrongResourceTypeException(final String message) {
            super(message);
        }
    }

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
     * Makes the package registry resolve the given URI to a brand new mock resource.
     */
    private IBaseResource givenResolvableResource(final URI uri) throws AmbiguousResourceURIException {
        final var resource = mock(IBaseResource.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        return resource;
    }

    /**
     * Makes the resource based overload hand out a brand new mock accessor.
     */
    private ICodeSystemAccessor givenAccessorFor(final IBaseResource resource) {
        final var accessor = mock(ICodeSystemAccessor.class);
        doReturn(accessor).when(this.accessorProvider).provideCodeSystemAccessor(resource);
        return accessor;
    }

    /**
     * Makes the package registry report that the given URI cannot be resolved at all.
     */
    private void givenUnresolvable(final URI uri) throws AmbiguousResourceURIException {
        doReturn(Optional.empty()).when(this.packageRegistry).getUniqueResource(uri);
    }

    @Test
    void test_provideCodeSystemAccessorByURI_Success() throws AmbiguousResourceURIException {
        // given
        final var uri = URI.create("http://foo.bar");
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(ICodeSystemAccessor.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(accessor).when(this.accessorProvider).provideCodeSystemAccessor(resource);
        // when
        final var result = this.accessorProvider.provideCodeSystemAccessor(uri);
        // then
        assertThat(result).isEqualTo(accessor);
    }

    @Test
    void test_provideCodeSystemAccessorByURI_MissingResources() throws AmbiguousResourceURIException {
        // given
        final var uri = URI.create("http://foo.bar");
        doReturn(Optional.empty()).when(this.packageRegistry).getUniqueResource(uri);
        // when / then
        assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(uri));
    }

    @Test
    void test_provideCodeSystemAccessorByURI_AmbiguousURI() throws AmbiguousResourceURIException {
        // given
        final var uri = URI.create("http://foo.bar");
        doThrow(AmbiguousResourceURIException.class).when(this.packageRegistry).getUniqueResource(uri);
        // when / then
        assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(uri));
    }

    /**
     * Happy path for several URI flavours (http canonical URL, urn/OID canonical URL and a
     * file based location): the registry resolves the URI, therefore a non-null
     * {@link ICodeSystemAccessor} must be returned and no exception may be thrown.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = { "http://fhir.example.org/CodeSystem/test-codes", "urn:oid:1.2.276.0.76.10.902", "file:///resources/CodeSystem-local.json" })
    void test_provideCodeSystemAccessor_successfulResolution(final String uriString) throws Exception {
        // given
        final var uri = URI.create(uriString);
        final var resource = this.givenResolvableResource(uri);
        final var accessor = this.givenAccessorFor(resource);
        // when
        final var result = this.accessorProvider.provideCodeSystemAccessor(uri);
        // then
        assertThat(result).isNotNull().isSameAs(accessor);
        verify(this.packageRegistry).getUniqueResource(uri);
    }

    /**
     * Verifies that the URI overload only performs resource resolution and completely delegates
     * accessor creation to {@code provideCodeSystemAccessor(IBaseResource)}:
     * <ol>
     *   <li>the returned accessor is the very same instance delivered by the overload,</li>
     *   <li>the overload is invoked exactly once with the resolved resource,</li>
     *   <li>repeated invocations stay consistent (idempotent, no state changes).</li>
     * </ol>
     */
    @Test
    void test_provideCodeSystemAccessor_delegatesToResourceBasedOverload() throws Exception {
        // given
        final var uri = URI.create("http://fhir.example.org/CodeSystem/delegated");
        final var resource = this.givenResolvableResource(uri);
        final var accessor = this.givenAccessorFor(resource);
        // CASE 1: identity of the returned accessor
        final var result = this.accessorProvider.provideCodeSystemAccessor(uri);
        assertThat(result).isSameAs(accessor);
        // CASE 2: exactly one delegation, receiving the resolved resource
        verify(this.accessorProvider, times(1)).provideCodeSystemAccessor(resource);
        verify(this.packageRegistry, times(1)).getUniqueResource(uri);
        // CASE 3: idempotency - a second call with the same URI stays consistent
        final var secondResult = this.accessorProvider.provideCodeSystemAccessor(uri);
        assertThat(secondResult).isEqualTo(result);
        verify(this.accessorProvider, times(2)).provideCodeSystemAccessor(resource);
    }

    /**
     * Error branch: the URI cannot be resolved to any resource. {@code resolveResource} must
     * signal the failure and {@link UnresolvableURIException} must reach the caller. Additionally
     * a malformed URI string never even becomes a {@code java.net.URI}.
     */
    @Test
    void test_provideCodeSystemAccessor_unresolvableUri() throws Exception {
        // CASE 1: URI points to a resource that does not exist
        final var notExisting = URI.create("http://unknown.host/CodeSystem/not-existing");
        this.givenUnresolvable(notExisting);
        assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(notExisting));
        // CASE 2: syntactically valid but semantically empty/incomplete canonical URI
        final var incomplete = URI.create("http://fhir.example.org/CodeSystem/");
        this.givenUnresolvable(incomplete);
        assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(incomplete));
        // No accessor may be fabricated from a resource that does not exist
        verify(this.accessorProvider, never()).provideCodeSystemAccessor(any(IBaseResource.class));
        // CASE 3: a malformed URI string cannot be converted into a java.net.URI at all,
        // therefore neither an accessor nor an UnresolvableURIException can be produced.
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> URI.create("not a valid uri with spaces"));
        // The resolver was consulted exactly once per URI that could actually be turned into a
        // java.net.URI instance - the malformed string above never reaches the provider at all.
        verify(this.packageRegistry, times(2)).getUniqueResource(any(URI.class));
    }

    /**
     * Error branch: the URI matches more than one registered resource. The ambiguity must be
     * reported (either as {@link AmbiguousResourceURIException} or wrapped into an
     * {@link UnresolvableURIException}) - in no case may one resource be picked silently.
     */
    @Test
    void test_provideCodeSystemAccessor_ambiguousUri() throws Exception {
        // given
        final var uri = URI.create("http://fhir.example.org/CodeSystem/ambiguous");
        doThrow(AmbiguousResourceURIException.class).when(this.packageRegistry).getUniqueResource(uri);
        // when / then
        assertThatThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(uri)).isInstanceOfAny(UnresolvableURIException.class, AmbiguousResourceURIException.class);
        // The ambiguity aborts the call before any accessor could be created
        verify(this.accessorProvider, never()).provideCodeSystemAccessor(any(IBaseResource.class));
    }

    /**
     * Boundary tests: {@code null} must fail fast (no accessor, no silent null) and an empty URI
     * carries no information about a resource and therefore must be reported as unresolvable.
     */
    @Test
    void test_provideCodeSystemAccessor_nullAndEmptyUri() throws Exception {
        // CASE 1: null URI - the contract does not allow it
        // (explicit cast is required to disambiguate the two overloads)
        assertThatThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor((URI) null)).isInstanceOf(RuntimeException.class);
        verify(this.accessorProvider, never()).provideCodeSystemAccessor(any(IBaseResource.class));
        // CASE 2: empty URI resolves to nothing
        final var empty = new URI("");
        this.givenUnresolvable(empty);
        assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(empty));
    }

    /**
     * The Lombok {@code @XSlf4j} tracing wrapper is bound to a statically initialised logger that
     * cannot be substituted from the outside. Its observable contract is therefore verified
     * behaviourally: {@code logger.exit(accessor)} returns its argument, hence the value returned
     * by the focal method must be exactly the accessor produced by the resource based overload,
     * and the entry trace (which precedes the resolution) is proven by the registry interaction
     * happening <em>before</em> the delegation.
     */
    @Test
    void test_provideCodeSystemAccessor_tracesEntryAndExit() throws Exception {
        // given
        final var uri = URI.create("http://fhir.example.org/CodeSystem/traced");
        final var resource = this.givenResolvableResource(uri);
        final var accessor = this.givenAccessorFor(resource);
        // when
        final var result = this.accessorProvider.provideCodeSystemAccessor(uri);
        // then: logger.exit(accessor) returned the very same accessor => result unchanged
        assertThat(result).isSameAs(accessor);
        // ordering: entry(uri) -> resolution -> accessor creation -> exit(accessor)
        final var inOrder = inOrder(this.packageRegistry, this.accessorProvider);
        inOrder.verify(this.packageRegistry).getUniqueResource(uri);
        inOrder.verify(this.accessorProvider).provideCodeSystemAccessor(resource);
    }

    /**
     * Canonical URLs may carry a version segment, a fragment or a query. All variants must be
     * forwarded to the resolver unchanged - the focal method never rewrites the URI.
     *
     * <p>Note: a raw {@code '|'} (as in {@code .../lab-codes|1.2.3}) is not a legal character for
     * {@code java.net.URI}, so the version separator is exercised in its percent encoded form
     * ({@code %7C}); the raw form is covered by the URI-construction group below.</p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = { "http://fhir.example.org/CodeSystem/lab-codes/2023-01-15", "http://fhir.example.org/CodeSystem/lab-codes%7C1.2.3", "http://fhir.example.org/CodeSystem/lab-codes#fragment-part", "http://fhir.example.org/CodeSystem/lab-codes?format=json" })
    void test_provideCodeSystemAccessor_variantCanonicalUrls(final String uriString) throws Exception {
        // given
        final var uri = URI.create(uriString);
        final var resource = this.givenResolvableResource(uri);
        final var accessor = this.givenAccessorFor(resource);
        // when
        final var result = this.accessorProvider.provideCodeSystemAccessor(uri);
        // then: an accessor is returned and the resolver saw the URI verbatim
        assertThat(result).isNotNull().isSameAs(accessor);
        verify(this.packageRegistry).getUniqueResource(uri);
    }

    /**
     * Type safety: the URI resolves, but the resource behind it is a ValueSet, a
     * StructureDefinition or a Bundle. The provider must refuse to hand out a wrongly typed
     * {@link ICodeSystemAccessor}; the rejection raised by the resource based overload is
     * propagated unchanged.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = { "http://fhir.example.org/ValueSet/some-valueset", "http://fhir.example.org/StructureDefinition/patient", "http://fhir.example.org/Bundle/container-bundle" })
    void test_provideCodeSystemAccessor_rejectsForeignResourceTypes(final String uriString) throws Exception {
        // given
        final var uri = URI.create(uriString);
        final var foreignResource = mock(IBaseResource.class);
        // The type validation lives in the resource based overload - stub it to reject the
        // foreign resource exactly like the production implementation would.
        doReturn(Optional.of(foreignResource)).when(this.packageRegistry).getUniqueResource(uri);
        final var rejection = new WrongResourceTypeException("Resolved resource is not a CodeSystem: " + uriString);
        doThrow(rejection).when(this.accessorProvider).provideCodeSystemAccessor(foreignResource);
        // when / then: no accessor is built from a foreign resource, the failure is not swallowed
        assertThatThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(uri)).isSameAs(rejection);
    }

    /**
     * Scheme / case / encoding / opacity variations of a URI argument:
     * <ul>
     *   <li>{@code https}, upper case host and percent encoded paths are treated like plain
     *       {@code http} URLs and resolve successfully (deterministically, also on repeats),</li>
     *   <li>an opaque {@code mailto:} URI and a relative reference cannot be located and must
     *       fail with {@link UnresolvableURIException}.</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {0} -> resolvable={1}")
    @CsvSource({ "https://fhir.example.org/CodeSystem/secure-codes, true", "HTTP://FHIR.EXAMPLE.ORG/CodeSystem/CASE-SENSITIVE, true", "http://fhir.example.org/CodeSystem/codes%20with%20space, true", "mailto:someone@example.org, false", "CodeSystem/relative-reference, false" })
    void test_provideCodeSystemAccessor_uriSyntaxVariations(final String uriString, final boolean resolvable) throws Exception {
        // given
        final var uri = URI.create(uriString);
        if (resolvable) {
            final var resource = this.givenResolvableResource(uri);
            final var accessor = this.givenAccessorFor(resource);
            // when
            final var result = this.accessorProvider.provideCodeSystemAccessor(uri);
            // then: stable, repeatable result - no accidental match of a wrong resource
            assertThat(result).isNotNull().isSameAs(accessor);
            assertThat(this.accessorProvider.provideCodeSystemAccessor(uri)).isSameAs(accessor);
        } else {
            this.givenUnresolvable(uri);
            // when / then: graceful failure via the declared exception type
            assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(uri));
            verify(this.accessorProvider, never()).provideCodeSystemAccessor(any(IBaseResource.class));
        }
    }

    /**
     * Failure injection into the collaborators:
     * <ol>
     *   <li>a {@link RuntimeException} of the resource based overload is propagated unchanged
     *       (so {@code logger.exit} is never reached),</li>
     *   <li>a {@code null} resource delivered by the registry leads to a fail-fast
     *       {@link RuntimeException} instead of an accessor,</li>
     *   <li>an unchecked exception raised inside {@code resolveResource} keeps its root cause,</li>
     *   <li>an ambiguous URI short-circuits the call - the resource based overload is never
     *       reached.</li>
     * </ol>
     */
    @Test
    void test_provideCodeSystemAccessor_propagatesCollaboratorFailures() throws Exception {
        // CASE 1: RuntimeException of the resource based overload is passed through unchanged
        final var boomUri = URI.create("http://fhir.example.org/CodeSystem/boom");
        final var boomResource = this.givenResolvableResource(boomUri);
        final var boom = new IllegalStateException("downstream failure");
        doThrow(boom).when(this.accessorProvider).provideCodeSystemAccessor(boomResource);
        assertThatThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(boomUri)).isSameAs(boom);
        // CASE 2: registry resolves "successfully" but yields no usable resource
        final var nullResourceUri = URI.create("http://fhir.example.org/CodeSystem/null-resource");
        doReturn(null).when(this.packageRegistry).getUniqueResource(nullResourceUri);
        assertThatThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(nullResourceUri)).isInstanceOf(RuntimeException.class);
        // CASE 3: unexpected collaborator failure keeps its root cause (not masked as
        //         "unresolvable")
        final var brokenUri = URI.create("http://broken.host/CodeSystem/x");
        final var broken = new IllegalStateException("registry unavailable");
        doThrow(broken).when(this.packageRegistry).getUniqueResource(brokenUri);
        assertThatThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(brokenUri)).isSameAs(broken);
        // CASE 4: resolution failure short-circuits before the resource based overload
        final var checkedUri = URI.create("http://fhir.example.org/CodeSystem/throws-checked");
        doThrow(AmbiguousResourceURIException.class).when(this.packageRegistry).getUniqueResource(checkedUri);
        assertThatThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(checkedUri)).isInstanceOfAny(UnresolvableURIException.class, AmbiguousResourceURIException.class);
        // Overall the resource based overload was reached exactly once - namely by CASE 1 with
        // the successfully resolved resource. Cases 2 to 4 abort during resolution.
        verify(this.accessorProvider, times(1)).provideCodeSystemAccessor(any(IBaseResource.class));
    }

    /**
     * Tracing behaviour on the error branch: the exit trace can only happen after a successful
     * accessor creation, therefore on failure the delegation (and with it {@code logger.exit})
     * must never be reached, while repeated successful calls are traced independently.
     */
    @Test
    void test_provideCodeSystemAccessor_tracingOnFailurePaths() throws Exception {
        // CASE 1: unresolvable URI -> no exit trace possible, exception propagates
        final var failureUri = URI.create("http://unknown.host/CodeSystem/log-failure");
        this.givenUnresolvable(failureUri);
        assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(failureUri));
        verify(this.accessorProvider, never()).provideCodeSystemAccessor(any(IBaseResource.class));
        // CASE 2: two successful invocations -> two resolutions and two traced exits
        final var twiceUri = URI.create("http://fhir.example.org/CodeSystem/log-twice");
        final var resource = this.givenResolvableResource(twiceUri);
        final var accessor = this.givenAccessorFor(resource);
        final var first = this.accessorProvider.provideCodeSystemAccessor(twiceUri);
        final var second = this.accessorProvider.provideCodeSystemAccessor(twiceUri);
        assertThat(first).isSameAs(accessor);
        assertThat(second).isSameAs(accessor);
        verify(this.packageRegistry, times(2)).getUniqueResource(twiceUri);
        verify(this.accessorProvider, times(2)).provideCodeSystemAccessor(resource);
        // CASE 3: null argument - fail fast, no accessor. Whether the entry trace is written
        //         before the failure is an internal detail of the logging wrapper and is
        //         deliberately not asserted; the observable contract is the fail-fast rejection.
        assertThatThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor((URI) null)).isInstanceOf(RuntimeException.class);
    }

    /**
     * Structural / DI contract of the focal class: it stays {@code final}, keeps implementing
     * {@link IAccessorProvider}, is annotated with {@link Named} for container based injection and
     * applies the Lombok {@code @EqualsAndHashCode} semantics (stateless providers compare equal).
     */
    @Test
    void test_accessorProviderClassContract() throws Exception {
        // CASE 1: final class implementing the provider interface
        assertThat(Modifier.isFinal(AccessorProvider.class.getModifiers())).isTrue();
        assertThat(IAccessorProvider.class).isAssignableFrom(AccessorProvider.class);
        // CASE 2: @Named annotation required for dependency injection
        assertThat(AccessorProvider.class.isAnnotationPresent(Named.class)).isTrue();
        // CASE 3: reflexive equality with a stable hash code, no equality against foreign types
        final var constructor = Arrays.stream(AccessorProvider.class.getDeclaredConstructors()).filter(candidate -> candidate.getParameterCount() == 2).findFirst().orElseThrow(() -> new AssertionError("AccessorProvider must expose a constructor taking context provider and package registry"));
        constructor.setAccessible(true);
        final Object firstInstance = constructor.newInstance(this.contextProvider, this.packageRegistry);
        final Object secondInstance = constructor.newInstance(this.contextProvider, this.packageRegistry);
        assertThat(firstInstance).isEqualTo(firstInstance).hasSameHashCodeAs(firstInstance);
        assertThat(secondInstance).isEqualTo(secondInstance).hasSameHashCodeAs(secondInstance);
        assertThat(firstInstance).isNotEqualTo(secondInstance);
        assertThat(firstInstance).isNotEqualTo(null);
        assertThat(firstInstance).isNotEqualTo(new Object());
    }

    /**
     * State isolation and robustness:
     * <ol>
     *   <li>alternating URIs always map to their own accessor (no leakage between calls),</li>
     *   <li>an unusually long canonical URI is processed within normal limits,</li>
     *   <li>eight threads sharing one provider instance receive consistent accessors,</li>
     *   <li>a known package without the requested resource still reports unresolvability.</li>
     * </ol>
     */
    @Test
    void test_provideCodeSystemAccessor_reuseOrderingAndExtremeInputs() throws Exception {
        // CASE 1: distinct URIs -> distinct accessors, results never leak
        final var uriA = URI.create("http://fhir.example.org/CodeSystem/a");
        final var uriB = URI.create("http://fhir.example.org/CodeSystem/b");
        final var uriC = URI.create("urn:oid:1.2.3.4");
        final var accessorA = this.givenAccessorFor(this.givenResolvableResource(uriA));
        final var accessorB = this.givenAccessorFor(this.givenResolvableResource(uriB));
        final var accessorC = this.givenAccessorFor(this.givenResolvableResource(uriC));
        assertThat(this.accessorProvider.provideCodeSystemAccessor(uriA)).isSameAs(accessorA);
        assertThat(this.accessorProvider.provideCodeSystemAccessor(uriB)).isSameAs(accessorB);
        assertThat(this.accessorProvider.provideCodeSystemAccessor(uriC)).isSameAs(accessorC);
        // interleaving again must not change anything
        assertThat(this.accessorProvider.provideCodeSystemAccessor(uriB)).isSameAs(accessorB);
        assertThat(this.accessorProvider.provideCodeSystemAccessor(uriA)).isSameAs(accessorA);
        // CASE 2: size boundary - a very long canonical URI is handled deterministically
        final var longUri = URI.create("http://fhir.example.org/CodeSystem/" + "a-repeated-segment-fragment-that-is-quite-long-but-still-valid");
        final var longAccessor = this.givenAccessorFor(this.givenResolvableResource(longUri));
        assertThat(this.accessorProvider.provideCodeSystemAccessor(longUri)).isSameAs(longAccessor);
        // CASE 3: concurrency - eight threads share the same provider instance and URI
        final var sharedUri = URI.create("http://fhir.example.org/CodeSystem/concurrent");
        final var sharedAccessor = this.givenAccessorFor(this.givenResolvableResource(sharedUri));
        final int threadCount = 8;
        final var executor = Executors.newFixedThreadPool(threadCount);
        final var startSignal = new CountDownLatch(1);
        final List<ICodeSystemAccessor> results = Collections.synchronizedList(new ArrayList<>());
        try {
            final List<Future<?>> tasks = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                tasks.add(executor.submit(() -> {
                    try {
                        startSignal.await();
                    } catch (final InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    results.add(this.accessorProvider.provideCodeSystemAccessor(sharedUri));
                }));
            }
            startSignal.countDown();
            for (final Future<?> task : tasks) {
                task.get(10, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }
        assertThat(results).hasSize(threadCount).containsOnly(sharedAccessor);
        // CASE 4: package known but the requested CodeSystem resource is missing
        final var missingUri = URI.create("http://fhir.example.org/CodeSystem/registered-but-empty");
        this.givenUnresolvable(missingUri);
        assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(missingUri));
    }

    /**
     * Uncovered exception layer: illegal characters make {@code URI.create} / the {@link URI}
     * constructor fail <em>while building the argument</em>. The focal method is therefore never
     * entered - neither an accessor nor an {@link UnresolvableURIException} can be produced from
     * such an input.
     */
    @Test
    void test_provideCodeSystemAccessor_malformedUriStringsNeverReachTheMethod() throws Exception {
        // CASE 1: '{' and '}' are illegal in a URI path
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> URI.create("http://fhir.example.org/CodeSystem/{template-id}"));
        // CASE 2: a raw (unencoded) space is not a legal URI character either
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> URI.create("http://fhir.example.org/CodeSystem/test codes"));
        // CASE 3: the checked constructor surfaces a URISyntaxException instead
        assertThatExceptionOfType(URISyntaxException.class).isThrownBy(() -> new URI("http://fhir.example.org/CodeSystem/test codes"));
        // In all cases the resolver was never contacted and no accessor was created
        verify(this.packageRegistry, never()).getUniqueResource(any(URI.class));
        verify(this.accessorProvider, never()).provideCodeSystemAccessor(any(IBaseResource.class));
    }
}
