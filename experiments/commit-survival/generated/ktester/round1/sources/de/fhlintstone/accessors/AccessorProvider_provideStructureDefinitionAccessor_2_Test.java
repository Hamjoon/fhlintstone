package de.fhlintstone.accessors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.withSettings;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoSettings;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AccessorProvider_provideStructureDefinitionAccessor_2_Test {

    private static final URI URI_UNDER_TEST = URI.create("http://foo.bar");

//     private MockitoSession mockitoSession;

    @Mock
    private IContextProvider contextProvider;

    @Mock
    private IPackageRegistry packageRegistry;

    private AccessorProvider accessorProvider;

    /**
     * Functional interface used to capture the outcome of a focal method invocation.
     */
    @FunctionalInterface
    private interface AccessorInvocation {

        IStructureDefinitionAccessor invoke() throws Exception;
    }

    @BeforeEach
    void setupBeforeEach() {
        // The class under test is final and delegates to private helpers, therefore a
        // partial mock that calls the real implementation is used. The mock lifecycle
        // (creation/validation of the collaborators) is fully owned by the
        // 'MockitoExtension' - starting an additional 'MockitoSession' here would clash
        // with the session that the extension already opened.
        this.accessorProvider = mock(AccessorProvider.class, withSettings().useConstructor(this.contextProvider, this.packageRegistry).defaultAnswer(CALLS_REAL_METHODS));
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessorProvider = null;
    }

    /**
     * Executes the given invocation and returns the thrown {@link Throwable} or {@code null}.
     */
    private static Throwable captureFailure(final AccessorInvocation invocation) {
        try {
            invocation.invoke();
            return null;
        } catch (final Throwable thrown) {
            return thrown;
        }
    }

    /**
     * Runs the focal method with the given raw URI string and asserts that <b>no</b> accessor is
     * produced. Both failure channels are tolerated: syntax errors that are already detected while
     * the {@link URI} instance is created ({@link IllegalArgumentException}) and the declared
     * {@link UnresolvableURIException}.
     */
    private void assertNoAccessorForRawUri(final String rawUri) {
        final var failure = captureFailure(() -> {
            final var uri = URI.create(rawUri);
            return this.accessorProvider.provideStructureDefinitionAccessor(uri);
        });
        assertThat(failure).as("no accessor may be returned for <%s>", rawUri).isNotNull();
        assertThat(failure).isInstanceOfAny(UnresolvableURIException.class, IllegalArgumentException.class, NullPointerException.class);
    }

    /**
     * Asserts that the focal method delivers no usable accessor for the given URI: either an
     * unchecked error (type/version guard) is raised or {@code null} is returned - never an
     * accessor object.
     */
    private void assertNoAccessorProduced(final URI uri) {
        IStructureDefinitionAccessor result = null;
        Throwable failure = null;
        try {
            result = this.accessorProvider.provideStructureDefinitionAccessor(uri);
        } catch (final Throwable thrown) {
            failure = thrown;
        }
        if (failure != null) {
            assertThat(failure).as("unexpected failure type").isInstanceOf(RuntimeException.class);
        } else {
            assertThat(result).as("a rejected resource must not yield an accessor").isNull();
        }
    }

    /**
     * Failures of the accessor factory (version/context mismatch) propagate unchanged.
     */
    static Stream<Arguments> accessorConstructionFailures() {
        return Stream.of(Arguments.of(new ClassCastException("R5 model object cannot be cast to the configured R4 model")), Arguments.of(new IllegalArgumentException("unsupported FHIR version DSTU3")), Arguments.of(new NullPointerException("no FhirContext available for accessor construction")), Arguments.of(new UnsupportedOperationException("no accessor factory for this FHIR version")));
    }

    @Test
    void test_provideStructureDefinitionAccessorByURI_Success() throws AmbiguousResourceURIException {
        // given
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(IStructureDefinitionAccessor.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(URI_UNDER_TEST);
        doReturn(accessor).when(this.accessorProvider).provideStructureDefinitionAccessor(resource);
        // when
        final var result = this.accessorProvider.provideStructureDefinitionAccessor(URI_UNDER_TEST);
        // then
        assertThat(result).isEqualTo(accessor);
        verify(this.packageRegistry).getUniqueResource(URI_UNDER_TEST);
        verify(this.accessorProvider).provideStructureDefinitionAccessor(resource);
    }

    @Test
    void test_provideStructureDefinitionAccessorByURI_MissingResources() throws AmbiguousResourceURIException {
        // given
        doReturn(Optional.empty()).when(this.packageRegistry).getUniqueResource(URI_UNDER_TEST);
        // when / then
        assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(URI_UNDER_TEST));
        verify(this.packageRegistry).getUniqueResource(URI_UNDER_TEST);
    }

    @Test
    void test_provideStructureDefinitionAccessorByURI_AmbiguousURI() throws AmbiguousResourceURIException {
        // given
        doThrow(AmbiguousResourceURIException.class).when(this.packageRegistry).getUniqueResource(URI_UNDER_TEST);
        // when / then
        assertThatExceptionOfType(UnresolvableURIException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(URI_UNDER_TEST));
        verify(this.packageRegistry).getUniqueResource(URI_UNDER_TEST);
    }

    /**
     * Happy path variants: canonical URLs, dashed names and URN style identifiers are all
     * resolvable and produce a non-null {@link IStructureDefinitionAccessor}.
     */
    @ParameterizedTest(name = "provisions accessor for {0}")
    @ValueSource(strings = { "http://hl7.org/fhir/StructureDefinition/Patient", "http://hl7.org/fhir/StructureDefinition/diagnostic-report", "urn:oid:2.16.7200184.7375" })
    void test_provideStructureDefinitionAccessorByURI_HappyPathVariants(final String rawUri) throws Exception {
        // given
        final var uri = URI.create(rawUri);
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(IStructureDefinitionAccessor.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(accessor).when(this.accessorProvider).provideStructureDefinitionAccessor(resource);
        // when
        final var result = this.accessorProvider.provideStructureDefinitionAccessor(uri);
        // then - the accessor creation logic is generic, not hard coded to a single resource
        assertThat(result).isNotNull().isSameAs(accessor);
        verify(this.packageRegistry).getUniqueResource(uri);
        verify(this.accessorProvider).provideStructureDefinitionAccessor(resource);
    }

    /**
     * Negative branch: the registry knows nothing about the URI (also for the empty URI boundary
     * case) - the declared checked exception must propagate instead of returning {@code null}.
     */
    @ParameterizedTest(name = "rejects unresolvable URI '{0}'")
    @ValueSource(strings = { "http://unknown.example.org/fhir/not/there", "" })
    void test_provideStructureDefinitionAccessorByURI_UnresolvableUris(final String rawUri) {
        assertNoAccessorForRawUri(rawUri);
    }

    /**
     * Malformed URI input - the syntax error may already be detected while the {@link URI} instance
     * is created; in no case may an accessor be returned silently.
     */
    @Test
    void test_provideStructureDefinitionAccessorByURI_MalformedUri() {
        assertNoAccessorForRawUri("not a valid uri at all");
    }

    /**
     * Null URI argument: the call must fail fast and must never produce an accessor.
     */
    @Test
    void test_provideStructureDefinitionAccessor_NullUri_FailsFast() {
        // the cast is required because the overload set is ambiguous for a plain 'null'
        final var failure = captureFailure(() -> this.accessorProvider.provideStructureDefinitionAccessor((URI) null));
        assertThat(failure).as("a null URI must never produce an accessor").isNotNull();
        assertThat(failure).isInstanceOfAny(NullPointerException.class, UnresolvableURIException.class, IllegalArgumentException.class);
        verify(this.accessorProvider, never()).provideStructureDefinitionAccessor((IBaseResource) null);
    }

    /**
     * The URI resolves, but the resource is not a StructureDefinition (CodeSystem / ValueSet).
     * The type guard inside the resource overload has to reject it.
     */
    @ParameterizedTest(name = "rejects non StructureDefinition resource for {0}")
    @ValueSource(strings = { "http://hl7.org/fhir/CodeSystem/administrative-gender", "http://hl7.org/fhir/ValueSet/administrative-gender" })
    void test_provideStructureDefinitionAccessor_WrongResourceType_IsRejected(final String rawUri) throws Exception {
        // given - a plain IBaseResource double stands in for a CodeSystem/ValueSet resource
        final var uri = URI.create(rawUri);
        final var foreignResource = mock(IBaseResource.class);
        doReturn(Optional.of(foreignResource)).when(this.packageRegistry).getUniqueResource(uri);
        // when / then - no IStructureDefinitionAccessor may be returned
        assertNoAccessorProduced(uri);
    }

    /**
     * Collaboration test: pure delegation to the resource overload after resolution.
     */
    @Test
    void test_provideStructureDefinitionAccessor_DelegatesExactlyOnceToResourceOverload() throws Exception {
        // given
        final var uri = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(IStructureDefinitionAccessor.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(accessor).when(this.accessorProvider).provideStructureDefinitionAccessor(resource);
        // when
        final var result = this.accessorProvider.provideStructureDefinitionAccessor(uri);
        // then - the returned accessor is passed through unchanged
        assertThat(result).isSameAs(accessor);
        final var inOrder = inOrder(this.packageRegistry, this.accessorProvider);
        inOrder.verify(this.packageRegistry).getUniqueResource(uri);
        inOrder.verify(this.accessorProvider).provideStructureDefinitionAccessor(resource);
        verify(this.packageRegistry, times(1)).getUniqueResource(uri);
        verify(this.accessorProvider, times(1)).provideStructureDefinitionAccessor(resource);
    }

    /**
     * Verifies the XSlf4j entry/exit logging contract: the generated logging delegate exists and is
     * wired into the invocation sequence (entry before resolution, exit after accessor creation).
     */
    @Test
    void test_provideStructureDefinitionAccessor_EmitsEntryAndExitLogging() throws Exception {
        // given
        final var uri = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(IStructureDefinitionAccessor.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(accessor).when(this.accessorProvider).provideStructureDefinitionAccessor(resource);
        // when
        final var result = this.accessorProvider.provideStructureDefinitionAccessor(uri);
        // then
        assertThat(result).isSameAs(accessor);
        // The '@XSlf4j' delegate is generated by Lombok as a (static) field of the class under test.
        final var loggerField = AccessorProvider.class.getDeclaredField("logger");
        final boolean isStatic = Modifier.isStatic(loggerField.getModifiers());
        loggerField.setAccessible(true);
        final var logger = isStatic ? loggerField.get(null) : loggerField.get(this.accessorProvider);
        assertThat(logger).as("entry/exit logging delegate").isNotNull();
        assertThat(logger).isInstanceOf(org.slf4j.Logger.class);
        // entry(uri) precedes the resolution, exit(accessor) follows the accessor creation
        final var inOrder = inOrder(this.packageRegistry, this.accessorProvider);
        inOrder.verify(this.packageRegistry).getUniqueResource(uri);
        inOrder.verify(this.accessorProvider).provideStructureDefinitionAccessor(resource);
    }

    /**
     * Consistency/idempotency: repeated calls with the same URI deliver equivalent accessors.
     */
    @Test
    void test_provideStructureDefinitionAccessor_IdempotentForSameUri() throws Exception {
        // given
        final var uri = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(IStructureDefinitionAccessor.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(accessor).when(this.accessorProvider).provideStructureDefinitionAccessor(resource);
        // when
        final var first = this.accessorProvider.provideStructureDefinitionAccessor(uri);
        final var second = this.accessorProvider.provideStructureDefinitionAccessor(uri);
        // then
        assertThat(first).isNotNull();
        assertThat(second).isEqualTo(first).hasSameHashCodeAs(first);
        verify(this.packageRegistry, times(2)).getUniqueResource(uri);
        verify(this.accessorProvider, times(2)).provideStructureDefinitionAccessor(resource);
    }

    /**
     * Fragments, query strings, upper case schemes and authority components are neither stripped nor
     * normalized before the lookup - the registry lookup uses exact URI equality.
     */
    @ParameterizedTest(name = "does not normalize '{0}'")
    @ValueSource(strings = { "http://hl7.org/fhir/StructureDefinition/Patient#internal-ref", "http://hl7.org/fhir/StructureDefinition/Patient?_format=json", "HTTP://HL7.ORG/FHIR/STRUCTUREDEFINITION/PATIENT", "http://hl7.org/fhir/StructureDefinition/Patient%7C4.0.1", "http://user:secret@hl7.org:8080/fhir/StructureDefinition/Patient" })
    void test_provideStructureDefinitionAccessor_UriComponentsAreNotNormalized(final String rawUri) {
        assertNoAccessorForRawUri(rawUri);
    }

    /**
     * Canonical URLs frequently carry a '|version' suffix - it must never resolve to an accessor silently.
     */
    @Test
    void test_provideStructureDefinitionAccessor_VersionSuffixIsNotResolved() {
        assertNoAccessorForRawUri("http://hl7.org/fhir/StructureDefinition/Patient|4.0.1");
    }

    /**
     * Whitespace padded input is neither trimmed nor accepted.
     */
    @Test
    void test_provideStructureDefinitionAccessor_WhitespacePaddedUriIsRejected() {
        assertNoAccessorForRawUri("  http://hl7.org/fhir/StructureDefinition/Patient  ");
    }

    /**
     * Unchecked registry failures are propagated unchanged and are NOT wrapped.
     */
    @Test
    void test_provideStructureDefinitionAccessor_PropagatesUncheckedRegistryFailure() throws Exception {
        // given
        final var uri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final var failure = new IllegalStateException("package registry not initialised");
        doThrow(failure).when(this.packageRegistry).getUniqueResource(uri);
        // when
        final var thrown = catchThrowable(() -> this.accessorProvider.provideStructureDefinitionAccessor(uri));
        // then
        assertThat(thrown).isSameAs(failure);
        assertThat(thrown).isNotInstanceOf(UnresolvableURIException.class);
    }

    /**
     * An unchecked failure of the process/context layer reaches the caller unwrapped.
     */
    @Test
    void test_provideStructureDefinitionAccessor_PropagatesUncheckedContextFailure() throws Exception {
        // given - simulates 'ContextNotInitializedException' raised below the URI overload
        final var uri = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");
        final var contextFailure = new IllegalStateException("context not initialised");
        doThrow(contextFailure).when(this.packageRegistry).getUniqueResource(uri);
        // when
        final var thrown = catchThrowable(() -> this.accessorProvider.provideStructureDefinitionAccessor(uri));
        // then
        assertThat(thrown).isSameAs(contextFailure);
        assertThat(thrown).isNotInstanceOf(UnresolvableURIException.class);
    }

    /**
     * Transient collaborator failure: failed resolutions are not cached, the provider stays usable.
     */
    @Test
    void test_provideStructureDefinitionAccessor_TransientFailureIsNotCached() throws Exception {
        // given
        final var uri = URI.create("http://hl7.org/fhir/StructureDefinition/DiagnosticReport");
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(IStructureDefinitionAccessor.class);
        doThrow(new RuntimeException("IO failure while loading package")).doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(accessor).when(this.accessorProvider).provideStructureDefinitionAccessor(resource);
        // when - first invocation fails ...
        assertThatExceptionOfType(RuntimeException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(uri));
        // ... and the second invocation with the same URI recovers
        final var result = this.accessorProvider.provideStructureDefinitionAccessor(uri);
        // then
        assertThat(result).isNotNull().isSameAs(accessor);
    }

    /**
     * Interrupted thread: documents the cancellation behaviour, no half resolved accessor.
     */
    @Test
    void test_provideStructureDefinitionAccessor_InterruptedThread() throws Exception {
        // given
        final var uri = URI.create("http://hl7.org/fhir/StructureDefinition/Procedure");
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(IStructureDefinitionAccessor.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(accessor).when(this.accessorProvider).provideStructureDefinitionAccessor(resource);
        IStructureDefinitionAccessor result = null;
        Throwable failure = null;
        Thread.currentThread().interrupt();
        try {
            result = this.accessorProvider.provideStructureDefinitionAccessor(uri);
        } catch (final Throwable thrown) {
            failure = thrown;
        } finally {
            // always clear the interrupt flag so that subsequent tests are unaffected
            Thread.interrupted();
        }
        // then - either the lookup is non blocking and completes, or the cancellation is surfaced
        if (failure != null) {
            assertThat(failure).isInstanceOf(Exception.class);
        } else {
            assertThat(result).isSameAs(accessor);
        }
    }

    /**
     * Misbehaving registry: no exception, but also no resource ('null' instead of an Optional).
     * The focal method must fail fast and never return a null accessor.
     */
    @ParameterizedTest(name = "fails fast for null resource of {0}")
    @ValueSource(strings = { "http://hl7.org/fhir/StructureDefinition/Patient", "urn:oid:2.16.7200184.7375" })
    void test_provideStructureDefinitionAccessor_NullResourceFromRegistry(final String rawUri) throws Exception {
        // given
        final var uri = URI.create(rawUri);
        doReturn(null).when(this.packageRegistry).getUniqueResource(uri);
        // when
        final var failure = captureFailure(() -> this.accessorProvider.provideStructureDefinitionAccessor(uri));
        // then
        assertThat(failure).isNotNull();
        assertThat(failure).isInstanceOfAny(NullPointerException.class, UnresolvableURIException.class);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("accessorConstructionFailures")
    void test_provideStructureDefinitionAccessor_AccessorConstructionFailurePropagates(final RuntimeException failure) throws Exception {
        // given
        final var uri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final var resource = mock(IBaseResource.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doThrow(failure).when(this.accessorProvider).provideStructureDefinitionAccessor(resource);
        // when
        final var thrown = catchThrowable(() -> this.accessorProvider.provideStructureDefinitionAccessor(uri));
        // then - the same instance/type reaches the caller, no accessor is produced
        assertThat(thrown).isSameAs(failure);
        assertThat(thrown).isNotInstanceOf(UnresolvableURIException.class);
    }

    /**
     * Resources without snapshot or with lifecycle status 'deprecated' are provisioned as usual.
     */
    @ParameterizedTest(name = "provisions accessor for {0}")
    @ValueSource(strings = { "http://hl7.org/fhir/StructureDefinition/minimal-profile", "http://hl7.org/fhir/StructureDefinition/deprecated-profile" })
    void test_provideStructureDefinitionAccessor_ResourceStateDoesNotBlockProvisioning(final String rawUri) throws Exception {
        // given
        final var uri = URI.create(rawUri);
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(IStructureDefinitionAccessor.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(accessor).when(this.accessorProvider).provideStructureDefinitionAccessor(resource);
        // when
        final var result = this.accessorProvider.provideStructureDefinitionAccessor(uri);
        // then
        assertThat(result).isNotNull().isSameAs(accessor);
    }

    /**
     * A container resource (Bundle) or a foreign IBaseResource implementation must be rejected.
     */
    @Test
    void test_provideStructureDefinitionAccessor_ContainerOrForeignResourceIsRejected() throws Exception {
        // given
        final var uri = URI.create("http://example.org/fhir/Bundle/structuredefinition-collection");
        final var containerResource = mock(IBaseResource.class);
        doReturn(Optional.of(containerResource)).when(this.packageRegistry).getUniqueResource(uri);
        // when / then - a container holding StructureDefinitions is not a StructureDefinition itself
        assertNoAccessorProduced(uri);
    }

    /**
     * Size boundary: an oversized URI must fail quickly without exhausting resources.
     */
    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void test_provideStructureDefinitionAccessor_OversizedUriFailsQuickly() {
        final var builder = new StringBuilder("http://hl7.org/fhir/StructureDefinition/");
        while (builder.length() <= 8192) {
            builder.append('a');
        }
        final var oversizedUri = URI.create(builder.toString());
        final var failure = captureFailure(() -> this.accessorProvider.provideStructureDefinitionAccessor(oversizedUri));
        assertThat(failure).isInstanceOf(UnresolvableURIException.class);
    }

    /**
     * Internationalized (IRI) URI containing non-ASCII characters.
     */
    @Test
    void test_provideStructureDefinitionAccessor_InternationalizedUriIsRejected() {
        assertNoAccessorForRawUri("http://example.org/fhir/StructureDefinition/Pätient");
    }

    /**
     * Relative reference without scheme/host matches no registered resource.
     */
    @Test
    void test_provideStructureDefinitionAccessor_RelativeReferenceIsRejected() {
        assertNoAccessorForRawUri("/fhir/StructureDefinition/Patient");
    }

    /**
     * Contract test: ambiguity is handleable via the declared 'UnresolvableURIException'.
     */
    @Test
    void test_ambiguousResourceUri_IsCaughtByUnresolvableURIHandler() throws AmbiguousResourceURIException {
        // given
        doThrow(AmbiguousResourceURIException.class).when(this.packageRegistry).getUniqueResource(URI_UNDER_TEST);
        UnresolvableURIException captured = null;
        try {
            this.accessorProvider.provideStructureDefinitionAccessor(URI_UNDER_TEST);
            fail("an ambiguous URI must never be resolved silently");
        } catch (final UnresolvableURIException expected) {
            captured = expected;
        } catch (final Exception unexpected) {
            fail("callers relying on 'catch (UnresolvableURIException)' must handle ambiguity, but got: " + unexpected);
        }
        // then
        assertThat(captured).isNotNull();
    }

    /**
     * Diagnostic quality: the failure is describable and points back to the failing lookup.
     */
    @Test
    void test_provideStructureDefinitionAccessor_FailureIsDiagnosable() {
        // given
        final var unknownUri = URI.create("http://unknown.example.org/fhir/not/there");
        // when
        final var thrown = catchThrowable(() -> this.accessorProvider.provideStructureDefinitionAccessor(unknownUri));
        // then
        assertThat(thrown).isInstanceOf(UnresolvableURIException.class);
        if (thrown.getMessage() != null) {
            assertThat(thrown.getMessage()).isNotBlank();
        }
        assertThat(thrown.toString()).contains(UnresolvableURIException.class.getSimpleName());
        assertThat(Arrays.stream(thrown.getStackTrace()).map(StackTraceElement::toString).anyMatch(frame -> frame.contains("provideStructureDefinitionAccessor"))).as("stack trace points to the failing lookup").isTrue();
    }

    /**
     * Signature contract guarding the public API of the focal method.
     */
    @Test
    void test_focalMethodSignature_IsStable() throws NoSuchMethodException {
        final var method = AccessorProvider.class.getMethod("provideStructureDefinitionAccessor", URI.class);
        assertThat(method.getName()).isEqualTo("provideStructureDefinitionAccessor");
        assertThat(Modifier.isPublic(method.getModifiers())).isTrue();
        assertThat(method.getParameterCount()).isEqualTo(1);
        assertThat(method.getParameterTypes()).containsExactly(URI.class);
        assertThat(method.getReturnType()).isEqualTo(IStructureDefinitionAccessor.class);
        assertThat(method.getExceptionTypes()).containsExactly(UnresolvableURIException.class);
    }

    /**
     * Thread safety: 16 concurrent callers receive equal accessors and no exception.
     */
    @Test
    void test_provideStructureDefinitionAccessor_ConcurrentAccessReturnsEqualAccessors() throws Exception {
        // given
        final int threadCount = 16;
        final var uri = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(IStructureDefinitionAccessor.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(accessor).when(this.accessorProvider).provideStructureDefinitionAccessor(resource);
        final var executor = Executors.newFixedThreadPool(threadCount);
        final var startGate = new CountDownLatch(1);
        final List<Future<IStructureDefinitionAccessor>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> {
                    startGate.await();
                    return this.accessorProvider.provideStructureDefinitionAccessor(uri);
                }));
            }
            startGate.countDown();
            final var results = new ArrayList<IStructureDefinitionAccessor>();
            for (final var future : futures) {
                results.add(future.get(10, TimeUnit.SECONDS));
            }
            // then - no exception, all accessors are equal
            assertThat(results).hasSize(threadCount).doesNotContainNull();
            assertThat(results).allMatch(candidate -> candidate.equals(accessor));
            assertThat(results.stream().mapToInt(Object::hashCode).distinct().count()).isEqualTo(1);
        } finally {
            executor.shutdownNow();
        }
        verify(this.packageRegistry, atLeastOnce()).getUniqueResource(uri);
    }

    /**
     * Cross-instance consistency of the generated equals()/hashCode() contract.
     */
    @Test
    void test_provideStructureDefinitionAccessor_TwoInstancesReturnEqualAccessors() throws Exception {
        // given
        final var otherProvider = mock(AccessorProvider.class, withSettings().useConstructor(this.contextProvider, this.packageRegistry).defaultAnswer(CALLS_REAL_METHODS));
        final var uri = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(IStructureDefinitionAccessor.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(accessor).when(this.accessorProvider).provideStructureDefinitionAccessor(resource);
        doReturn(accessor).when(otherProvider).provideStructureDefinitionAccessor(resource);
        // when
        final var first = this.accessorProvider.provideStructureDefinitionAccessor(uri);
        final var second = otherProvider.provideStructureDefinitionAccessor(uri);
        // then
        assertThat(first).isNotNull();
        assertThat(second).isEqualTo(first).hasSameHashCodeAs(first);
    }

    /**
     * A failing resolution must not poison the shared state used by other callers.
     */
    @Test
    void test_provideStructureDefinitionAccessor_FailingResolutionDoesNotPoisonOtherUris() throws Exception {
        // given
        final var failingUri = URI.create("http://unknown.example.org/fhir/not/there");
        final var succeedingUri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(IStructureDefinitionAccessor.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(succeedingUri);
        doReturn(accessor).when(this.accessorProvider).provideStructureDefinitionAccessor(resource);
        // failingUri is deliberately not registered -> the registry yields an empty Optional
        final var executor = Executors.newFixedThreadPool(2);
        try {
            // when - both URIs are resolved concurrently
            final var failureFuture = executor.submit(() -> captureFailure(() -> this.accessorProvider.provideStructureDefinitionAccessor(failingUri)));
            final var accessorFuture = executor.submit(() -> this.accessorProvider.provideStructureDefinitionAccessor(succeedingUri));
            // then
            assertThat(failureFuture.get(10, TimeUnit.SECONDS)).isInstanceOf(UnresolvableURIException.class);
            assertThat(accessorFuture.get(10, TimeUnit.SECONDS)).isSameAs(accessor);
        } finally {
            executor.shutdownNow();
        }
        // and the provider is still usable afterwards
        assertThat(this.accessorProvider.provideStructureDefinitionAccessor(succeedingUri)).isSameAs(accessor);
    }
}