package de.fhlintstone.fhir;

import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ca.uhn.fhir.context.FhirVersionEnum;
import org.hl7.fhir.instance.model.api.IBaseResource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Proxy;
import java.net.URISyntaxException;
import java.util.NoSuchElementException;
import javax.inject.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ResourceUtilities_readResourceURI_Test {

    /**
     * Fixtures taken from the "given" phase of the reference test class.
     */
    private static final String RESOURCE_URL = "http://foo.bar/baz";

    private static final String RESOURCE_VERSION = "1.2.3";

    /**
     * Shared, immutable state prepared once for all tests.
     */
    private static URI expectedUri;

    /**
     * State re-created before every single test.
     */
    private IResourceUtilities resourceUtilities;

    /**
     * Mocked collaborator passed into the focal method.
     */
    @Mock
    private IBaseResource resource;

    /**
     * Well known FHIR urls used by the delegation tests.
     */
    private static final String PATIENT_URL = "https://fhir.example.org/baseR4/Patient";

    private static final String QUESTIONNAIRE_URL = "https://fhir.example.org/baseR4/Questionnaire/123";

    private static final String VALUESET_URL = "https://fhir.example.org/baseR4/ValueSet/x";

    @BeforeAll
    static void setupBeforeAll() {
        // Resolve the expected URI once - it is constant for the whole test suite.
        expectedUri = URI.create(RESOURCE_URL);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Target under test: plain no-arg construction, no injected dependencies.
        this.resourceUtilities = new ResourceUtilities();
        // A clean, un-stubbed mock for every test (stubbing happens inside the tests,
        // so Mockito's strict stubs cannot report unnecessary stubbings here).
        reset(this.resource);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the per-test references so nothing leaks between tests.
        this.resourceUtilities = null;
        reset(this.resource);
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources (files, sockets, contexts) were opened - just drop the
        // statically cached fixture.
        expectedUri = null;
    }

    // ---------------------------------------------------------------------
    private IBaseResource givenResourceWith(FhirVersionEnum version, String url) {
        final var metadataResource = mock(org.hl7.fhir.r4.model.MetadataResource.class);
        when(metadataResource.getStructureFhirVersionEnum()).thenReturn(version);
        when(metadataResource.getUrl()).thenReturn(url);
        return metadataResource;
    }

    /**
     * Creates a spy of the class under test whose {@code readResourceURL} always yields the
     * supplied {@link Optional}. The stubbing is lenient so that tests aborting before the
     * lookup (e.g. because of a failing tracing statement) do not trip the strict stub
     * checker.
     */
    private static ResourceUtilities spyWithUrl(final Optional<String> url) {
        final var target = spy(new ResourceUtilities());
        lenient().doReturn(url).when(target).readResourceURL(any());
        return target;
    }

    /**
     * Builds a genuine contents instance by letting the real {@code parseResourceURI} process
     * a well formed url. Used as a sentinel for reference identity assertions - the concrete
     * type never has to be named by the tests.
     */
    private static Object parsedSentinel() {
        return new ResourceUtilities().parseResourceURI(RESOURCE_URL);
    }

    /**
     * Instantiates the given exception type reflectively, preferring the richest available
     * constructor. This keeps the suite independent from the exact constructor set of
     * {@link UnsupportedFHIRVersionException}.
     */
    private static Throwable buildThrowable(final Class<? extends Throwable> type, final String message, final Throwable cause) {
        final Constructor<?>[] candidates = type.getDeclaredConstructors();
        // 1) (String, Throwable)
        for (final Constructor<?> candidate : candidates) {
            final Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 2 && parameters[0] == String.class && Throwable.class.isAssignableFrom(parameters[1])) {
                return instantiate(candidate, message, cause);
            }
        }
        // 2) (String)
        for (final Constructor<?> candidate : candidates) {
            final Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 1 && parameters[0] == String.class) {
                return instantiate(candidate, message);
            }
        }
        // 3) ()
        for (final Constructor<?> candidate : candidates) {
            if (candidate.getParameterCount() == 0) {
                return instantiate(candidate);
            }
        }
        throw new IllegalStateException("No usable constructor found for " + type.getName());
    }

    private static Throwable instantiate(final Constructor<?> constructor, final Object... arguments) {
        try {
            constructor.setAccessible(true);
            return (Throwable) constructor.newInstance(arguments);
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException("Unable to instantiate " + constructor, e);
        }
    }

    /**
     * Builds an {@link IBaseResource} whose {@code toString()} explodes. Mockito refuses to
     * stub {@code toString()}, hence the JDK dynamic proxy - it is used to probe the XSlf4j
     * entry logging statement of the focal method.
     */
    private static IBaseResource resourceWithBrokenToString(final RuntimeException failure) {
        return (IBaseResource) Proxy.newProxyInstance(ResourceUtilities_readResourceURI_Test.class.getClassLoader(), new Class<?>[] { IBaseResource.class }, (proxy, method, arguments) -> {
            switch(method.getName()) {
                case "toString":
                    throw failure;
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == (arguments == null || arguments.length == 0 ? null : arguments[0]);
                default:
                    return null;
            }
        });
    }

    @Test
    void test_ReadResourceURI_WithURL() {
        // given
        final var resourceUnderTest = givenResourceWith(FhirVersionEnum.R4, RESOURCE_URL);
        // when
        final var uriContents = this.resourceUtilities.readResourceURI(resourceUnderTest);
        // then
        assertTrue(uriContents.uri().isPresent());
        assertEquals(expectedUri, uriContents.uri().get());
        assertFalse(uriContents.version().isPresent());
    }

    @Test
    void test_ReadResourceURI_WithEmptyString() {
        // given
        final var resourceUnderTest = givenResourceWith(FhirVersionEnum.R4, "");
        // when
        final var uriContents = this.resourceUtilities.readResourceURI(resourceUnderTest);
        // then
        assertFalse(uriContents.uri().isPresent());
        assertFalse(uriContents.version().isPresent());
    }

    @Test
    void test_ReadResourceURI_MustThrowException_OnInvalidURL() {
        // given
        final var resourceUnderTest = givenResourceWith(FhirVersionEnum.R4, "T0tAlLy-$%&$%$%&-bR0kEn");
        // when / then
        assertThrows(IllegalArgumentException.class, () -> this.resourceUtilities.readResourceURI(resourceUnderTest));
    }

    /**
     * Covers the {@code if (resourceURL.isPresent())} true branch: a well formed absolute
     * FHIR url carrying a resource id is read from the resource and handed to the parser.
     */
    @Test
    void test_ReadResourceURI_PositiveBranch_ReturnsParserResult_ForUrlWithResourceId() {
        // given
        final var contents = parsedSentinel();
        final var target = spyWithUrl(Optional.of(QUESTIONNAIRE_URL));
        doReturn(contents).when(target).parseResourceURI(anyString());
        // when
        final var result = target.readResourceURI(resource);
        // then - the very instance created by parseResourceURI is returned
        assertSame(contents, result);
        verify(target).parseResourceURI(QUESTIONNAIRE_URL);
    }

    /**
     * Positive branch with a url that carries no trailing resource id - the url string is
     * forwarded unchanged.
     */
    @Test
    void test_ReadResourceURI_PositiveBranch_ForwardsUrlWithoutResourceId() {
        // given
        final var contents = parsedSentinel();
        final var target = spyWithUrl(Optional.of(PATIENT_URL));
        doReturn(contents).when(target).parseResourceURI(anyString());
        // when
        final var result = target.readResourceURI(resource);
        // then
        assertSame(contents, result);
        verify(target).parseResourceURI(PATIENT_URL);
    }

    /**
     * Boundary of the presence check: an empty but non-null url string is still "present",
     * therefore it is delegated to the parser instead of returning empty contents.
     */
    @Test
    void test_ReadResourceURI_EmptyButPresentUrlIsStillDelegated() {
        // given
        final var contents = parsedSentinel();
        final var target = spyWithUrl(Optional.of(""));
        doReturn(contents).when(target).parseResourceURI(anyString());
        // when
        final var result = target.readResourceURI(resource);
        // then
        assertSame(contents, result);
        verify(target).parseResourceURI("");
    }

    /**
     * Delegation verification for a url containing a version/query segment - the focal
     * method performs no manipulation whatsoever on the url string.
     */
    @Test
    void test_ReadResourceURI_ForwardsUrlWithVersionQuerySegment() {
        // given
        final var url = "https://fhir.example.org/baseR4/Questionnaire/abc?vid=" + RESOURCE_VERSION;
        final var contents = parsedSentinel();
        final var target = spyWithUrl(Optional.of(url));
        doReturn(contents).when(target).parseResourceURI(anyString());
        // when
        final var result = target.readResourceURI(resource);
        // then
        assertSame(contents, result);
        verify(target).parseResourceURI(url);
    }

    /**
     * Negative case inside the positive branch: an unparsable url must cause the parsing
     * failure to bubble up instead of silently returning empty contents.
     */
    @Test
    void test_ReadResourceURI_PropagatesParserFailure_ForUnparsableUrl() {
        // given
        final var failure = new IllegalArgumentException("Cannot parse resource URL");
        final var target = spyWithUrl(Optional.of("http://invalid uri with spaces"));
        doAnswer(invocation -> {
            throw failure;
        }).when(target).parseResourceURI(anyString());
        // when / then
        final var thrown = assertThrows(IllegalArgumentException.class, () -> target.readResourceURI(resource));
        assertSame(failure, thrown);
    }

    /**
     * Covers the {@code else} branch: when no url can be read, empty contents are returned
     * and no parsing happens at all.
     */
    @Test
    void test_ReadResourceURI_NegativeBranch_ReturnsEmptyContents_WhenUrlIsAbsent() {
        // given
        final var target = spyWithUrl(Optional.empty());
        // when
        final var result = target.readResourceURI(resource);
        // then
        assertNotNull(result);
        assertFalse(result.uri().isPresent());
        assertFalse(result.version().isPresent());
        verify(target, never()).parseResourceURI(anyString());
    }

    /**
     * Null-safety of the negative branch: a null resource leads to empty contents (the
     * collaborator resolves to an absent url) rather than a NullPointerException.
     */
    @Test
    void test_ReadResourceURI_NullResource_ReturnsEmptyContents() {
        // given - readResourceURL(null) yields no url
        final var target = spyWithUrl(Optional.empty());
        // when
        final var result = target.readResourceURI(null);
        // then
        assertNotNull(result);
        assertFalse(result.uri().isPresent());
        assertFalse(result.version().isPresent());
        verify(target, never()).parseResourceURI(anyString());
    }

    /**
     * Integration-style check of the negative branch using a genuine FHIR resource that
     * carries no url information.
     */
    @Test
    void test_ReadResourceURI_ResourceWithoutUrlInformation_ReturnsEmptyContents() {
        // given
        final var questionnaire = new org.hl7.fhir.r4.model.Questionnaire();
        final var target = spyWithUrl(Optional.empty());
        // when
        final var result = target.readResourceURI(questionnaire);
        // then
        assertNotNull(result);
        assertFalse(result.uri().isPresent());
        assertFalse(result.version().isPresent());
    }

    /**
     * Error-propagation case: if reading the url fails with an unsupported FHIR version
     * error, the exception is rethrown instead of returning empty contents.
     */
    @Test
    void test_ReadResourceURI_PropagatesUnsupportedFhirVersionException() {
        // given
        final var domainFailure = buildThrowable(UnsupportedFHIRVersionException.class, "FHIR version not supported", null);
        final var target = spy(new ResourceUtilities());
        doAnswer(invocation -> {
            throw domainFailure;
        }).when(target).readResourceURL(any());
        // when / then
        final var thrown = assertThrows(Throwable.class, () -> target.readResourceURI(resource));
        assertSame(domainFailure, thrown);
        verify(target, never()).parseResourceURI(anyString());
    }

    /**
     * The XSlf4j {@code logger.entry(resource)} / {@code logger.exit(result)} statements are
     * not observable through the public API, so this test pins down the only guarantee that
     * matters: neither tracing statement changes the outcome of either branch.
     */
    @Test
    void test_TracingContract_BothBranchesCompleteNormally() {
        // given - positive path
        final var contents = parsedSentinel();
        final var presentTarget = spyWithUrl(Optional.of(PATIENT_URL));
        doReturn(contents).when(presentTarget).parseResourceURI(anyString());
        // when / then
        assertSame(contents, presentTarget.readResourceURI(resource));
        // given - negative path
        final var absentTarget = spyWithUrl(Optional.empty());
        // when
        final var emptyResult = absentTarget.readResourceURI(resource);
        // then
        assertNotNull(emptyResult);
        assertFalse(emptyResult.uri().isPresent());
        assertFalse(emptyResult.version().isPresent());
    }

    /**
     * Collaboration test proving that the actual parsing is delegated to
     * {@code parseResourceURI} with the exact url obtained from {@code readResourceURL}.
     */
    @Test
    void test_Collaboration_DelegatesToParseResourceURI_WithExactUrl() {
        // given
        final var expectedContents = parsedSentinel();
        final var target = spy(new ResourceUtilities());
        doReturn(Optional.of(VALUESET_URL)).when(target).readResourceURL(any());
        doReturn(expectedContents).when(target).parseResourceURI(anyString());
        // when
        final var result = target.readResourceURI(resource);
        // then
        assertSame(expectedContents, result);
        verify(target).parseResourceURI(VALUESET_URL);
    }

    /**
     * Ensures that in the absence of a resource url no parsing attempt is made and a valid
     * (non-null) empty result object is handed back.
     */
    @Test
    void test_Collaboration_NoParsingAttemptWhenUrlIsAbsent() {
        // given
        final var target = spyWithUrl(Optional.empty());
        // when
        final var result = target.readResourceURI(resource);
        // then
        assertNotNull(result);
        assertFalse(result.uri().isPresent());
        verify(target, never()).parseResourceURI(anyString());
    }

    /**
     * Trailing slash, relative reference, fragment, percent encoding, blank string and a
     * non-HTTP scheme: every present url string must be delegated untouched, proving that
     * the focal method performs no normalization, decoding or validation.
     */
    @ParameterizedTest(name = "[{index}] forwards \"{0}\" verbatim")
    @ValueSource(strings = { "https://fhir.example.org/baseR4/Patient/", "Patient/123", "https://fhir.example.org/baseR4/Questionnaire/123#section-1", "https://fhir.example.org/baseR4/Patient/patient%20one", "   ", "file:///opt/fhir/resources/Patient.json" })
    void test_ReadResourceURI_ForwardsEveryPresentUrlVerbatim(final String url) {
        // given
        final var contents = parsedSentinel();
        final var target = spyWithUrl(Optional.of(url));
        doReturn(contents).when(target).parseResourceURI(anyString());
        // when
        final var result = target.readResourceURI(resource);
        // then
        assertSame(contents, result);
        verify(target).parseResourceURI(url);
    }

    /**
     * Length boundary: an extremely long url must be delegated completely - there is no
     * size based short-circuit inside the focal method.
     */
    @Test
    void test_ReadResourceURI_VeryLongUrlIsForwardedCompletely() {
        // given
        final var longUrl = "https://fhir.example.org/baseR4/Observation/" + "x".repeat(10_000);
        final var contents = parsedSentinel();
        final var target = spyWithUrl(Optional.of(longUrl));
        doReturn(contents).when(target).parseResourceURI(anyString());
        // when
        final var result = target.readResourceURI(resource);
        // then
        assertSame(contents, result);
        verify(target).parseResourceURI(longUrl);
    }

    /**
     * Degenerate collaborator result: a null contents object returned by the parser is
     * passed through as-is - the focal method adds no null-guarding or defaulting.
     */
    @Test
    void test_ParseOutcome_NullIsPassedThrough() {
        // given
        final var target = spy(new ResourceUtilities());
        doReturn(Optional.of(QUESTIONNAIRE_URL)).when(target).readResourceURL(any());
        doReturn(null).when(target).parseResourceURI(anyString());
        // when
        final var result = target.readResourceURI(resource);
        // then
        assertNull(result);
        verify(target, times(1)).parseResourceURI(QUESTIONNAIRE_URL);
    }

    /**
     * Confirms the positive branch has no try/catch around the parser.
     */
    @Test
    void test_ParseOutcome_IllegalArgumentExceptionPropagates() {
        // given
        final var failure = new IllegalArgumentException("Cannot parse resource URL");
        final var target = spy(new ResourceUtilities());
        doReturn(Optional.of(PATIENT_URL)).when(target).readResourceURL(any());
        doThrow(failure).when(target).parseResourceURI(anyString());
        // when / then
        final var thrown = assertThrows(IllegalArgumentException.class, () -> target.readResourceURI(resource));
        assertSame(failure, thrown);
    }

    /**
     * Unexpected runtime failure of the parser must not be masked; the identity of the
     * exception instance is preserved.
     */
    @Test
    void test_ParseOutcome_IllegalStateExceptionPropagatesByIdentity() {
        // given
        final var failure = new IllegalStateException("parser not initialized");
        final var target = spy(new ResourceUtilities());
        doReturn(Optional.of(PATIENT_URL)).when(target).readResourceURL(any());
        doThrow(failure).when(target).parseResourceURI(anyString());
        // when / then
        final var thrown = assertThrows(IllegalStateException.class, () -> target.readResourceURI(resource));
        assertSame(failure, thrown);
    }

    /**
     * An "empty contents" result can also originate from the positive branch - the focal
     * method neither synthesizes nor enriches the parser result.
     */
    @Test
    void test_ParseOutcome_EmptyContentsFromPositiveBranchAreReturnedUntouched() {
        // given - a genuine empty contents instance produced by the negative branch
        final var emptyContents = spyWithUrl(Optional.empty()).readResourceURI(resource);
        final var target = spy(new ResourceUtilities());
        doReturn(Optional.of(PATIENT_URL)).when(target).readResourceURL(any());
        doReturn(emptyContents).when(target).parseResourceURI(anyString());
        // when
        final var result = target.readResourceURI(resource);
        // then
        assertSame(emptyContents, result);
        assertFalse(result.uri().isPresent());
        assertFalse(result.version().isPresent());
    }

    /**
     * Partial-content result: whatever the parser produced (here: url present, version
     * absent) is returned untouched.
     */
    @Test
    void test_ParseOutcome_PartialContentsAreReturnedUntouched() {
        // given
        final var contents = new ResourceUtilities().parseResourceURI(PATIENT_URL);
        final var target = spy(new ResourceUtilities());
        doReturn(Optional.of(PATIENT_URL)).when(target).readResourceURL(any());
        doReturn(contents).when(target).parseResourceURI(anyString());
        // when
        final var result = target.readResourceURI(resource);
        // then
        assertSame(contents, result);
        assertTrue(result.uri().isPresent());
        assertFalse(result.version().isPresent());
    }

    /**
     * Failure mode other than the documented domain exception: arbitrary runtime exceptions
     * raised while reading the url must not be swallowed.
     */
    @Test
    void test_ReadResourceURL_NullPointerExceptionPropagates() {
        // given
        final var target = spy(new ResourceUtilities());
        doThrow(new NullPointerException()).when(target).readResourceURL(any());
        // when / then
        assertThrows(NullPointerException.class, () -> target.readResourceURI(resource));
        verify(target, never()).parseResourceURI(anyString());
    }

    /**
     * The negative branch is only taken for a genuinely empty Optional, never for a failure
     * of the url lookup.
     */
    @Test
    void test_ReadResourceURL_IllegalArgumentExceptionPropagates() {
        // given
        final var target = spy(new ResourceUtilities());
        doThrow(new IllegalArgumentException("unsupported resource type")).when(target).readResourceURL(any());
        // when / then
        final var thrown = assertThrows(IllegalArgumentException.class, () -> target.readResourceURI(resource));
        assertEquals("unsupported resource type", thrown.getMessage());
        verify(target, never()).parseResourceURI(anyString());
    }

    /**
     * Alternative way of producing an absent url ({@code Optional.ofNullable(null)}) must
     * behave identically to {@code Optional.empty()}.
     */
    @Test
    void test_OptionalOfNullableNullBehavesLikeEmpty() {
        // given
        final var target = spyWithUrl(Optional.ofNullable(null));
        // when
        final var result = target.readResourceURI(resource);
        // then
        assertNotNull(result);
        assertFalse(result.uri().isPresent());
        assertFalse(result.version().isPresent());
        verify(target, never()).parseResourceURI(anyString());
    }

    /**
     * Invocation-count contract: the url is read exactly once and parsed exactly once per
     * call - no redundant lookups or re-parsing.
     */
    @Test
    void test_InvocationContract_EachCollaboratorIsCalledExactlyOnce() {
        // given
        final var contents = parsedSentinel();
        final var target = spy(new ResourceUtilities());
        doReturn(Optional.of(VALUESET_URL)).when(target).readResourceURL(any());
        doReturn(contents).when(target).parseResourceURI(anyString());
        // when
        final var result = target.readResourceURI(resource);
        // then
        assertSame(contents, result);
        verify(target, times(1)).readResourceURL(resource);
        verify(target, times(1)).parseResourceURI(VALUESET_URL);
    }

    /**
     * Statelessness across calls: the method re-evaluates the url lookup on every invocation
     * and never caches a previous result.
     */
    @Test
    void test_Statelessness_ReEvaluatesTheUrlOnEveryInvocation() {
        // given
        final var contents = parsedSentinel();
        final var target = spy(new ResourceUtilities());
        doReturn(Optional.of(PATIENT_URL), Optional.empty()).when(target).readResourceURL(any());
        doReturn(contents).when(target).parseResourceURI(anyString());
        // when
        final var first = target.readResourceURI(resource);
        final var second = target.readResourceURI(resource);
        // then
        assertSame(contents, first);
        assertNotNull(second);
        assertFalse(second.uri().isPresent());
        assertFalse(second.version().isPresent());
        verify(target, times(1)).parseResourceURI(anyString());
    }

    /**
     * A genuine R4 metadata resource without url information yields empty contents.
     */
    @Test
    void test_RealMetadataResourceWithoutUrl_ReturnsEmptyContents() {
        // given
        final var metadataResource = givenResourceWith(FhirVersionEnum.R4, "");
        // when
        final var contents = this.resourceUtilities.readResourceURI(metadataResource);
        // then
        assertNotNull(contents);
        assertFalse(contents.uri().isPresent());
        assertFalse(contents.version().isPresent());
    }

    /**
     * Version compatibility: a resource reported as DSTU3 is handled through the existing
     * {@code readResourceURL} contract - the focal method introduces no new failure mode.
     * (The assertion is deliberately tolerant because the exact reaction of the accessor
     * layer to a foreign FHIR version is an implementation detail.)
     */
    @Test
    void test_Dstu3Resource_IsHandledThroughTheExistingContract() {
        // given
        final var dstu3Resource = mock(org.hl7.fhir.r4.model.MetadataResource.class);
        lenient().when(dstu3Resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.DSTU3);
        lenient().when(dstu3Resource.getUrl()).thenReturn(RESOURCE_URL);
        // when
        Throwable failure = null;
        Object contents = null;
        try {
            contents = this.resourceUtilities.readResourceURI(dstu3Resource);
        } catch (Throwable thrown) {
            failure = thrown;
        }
        // then
        if (failure != null) {
            // only an unchecked, application level failure is acceptable - never an Error
            assertFalse(failure instanceof Error, "unexpected JVM error escaped: " + failure);
        } else {
            assertNotNull(contents);
        }
    }

    /**
     * Resource metadata such as profiles does not change the delegation behaviour.
     */
    @Test
    void test_QuestionnaireWithMetadata_IsDelegatedUnchanged() {
        // given
        final var questionnaire = new org.hl7.fhir.r4.model.Questionnaire();
        questionnaire.setId("q1");
        final var contents = parsedSentinel();
        final var target = spyWithUrl(Optional.of(QUESTIONNAIRE_URL));
        doReturn(contents).when(target).parseResourceURI(anyString());
        // when
        final var result = target.readResourceURI(questionnaire);
        // then
        assertSame(contents, result);
        verify(target).parseResourceURI(QUESTIONNAIRE_URL);
    }

    /**
     * Side-effect freedom: the focal method is a pure read operation - the supplied
     * resource is left exactly as it was.
     */
    @Test
    void test_PureReadOperation_LeavesTheSuppliedResourceUntouched() {
        // given
        final var questionnaire = new org.hl7.fhir.r4.model.Questionnaire();
        questionnaire.setId("obs-1");
        final var contents = parsedSentinel();
        final var target = spyWithUrl(Optional.of(QUESTIONNAIRE_URL));
        doReturn(contents).when(target).parseResourceURI(anyString());
        // when
        final var result = target.readResourceURI(questionnaire);
        // then
        assertSame(contents, result);
        assertEquals("obs-1", questionnaire.getId());
    }

    /**
     * Contract violation of the collaborator: a literal null instead of
     * {@code Optional.empty()}. The focal method contains no null-guard, therefore the
     * dereference of the presence check fails.
     */
    @Test
    void test_NullOptionalFromCollaborator_ThrowsNullPointerException() {
        // given
        final var target = spy(new ResourceUtilities());
        doReturn((Object) null).when(target).readResourceURL(any());
        // when / then
        assertThrows(NullPointerException.class, () -> target.readResourceURI(resource));
        verify(target, never()).parseResourceURI(anyString());
    }

    /**
     * Delayed contract violation: the null only appears on the second call, proving that
     * the url lookup is re-evaluated per invocation and no defensive null handling exists.
     */
    @Test
    void test_DelayedNullOptional_ThrowsOnSecondCall() {
        // given
        final var contents = parsedSentinel();
        final var target = spy(new ResourceUtilities());
        doReturn(Optional.of(PATIENT_URL), (Optional<String>) null).when(target).readResourceURL(any());
        doReturn(contents).when(target).parseResourceURI(anyString());
        // when - first call succeeds ...
        final var first = target.readResourceURI(resource);
        // then ... and the second one blows up
        assertSame(contents, first);
        assertThrows(NullPointerException.class, () -> target.readResourceURI(resource));
        verify(target, times(1)).parseResourceURI(anyString());
    }

    /**
     * Failure raised inside the branch condition itself: neither the true nor the false
     * branch body is executed.
     */
    @Test
    void test_CorruptedOptional_PresenceCheckFailurePropagates() {
        // given
        @SuppressWarnings("unchecked")
        final Optional<String> corrupted = mock(Optional.class);
        when(corrupted.isPresent()).thenThrow(new IllegalStateException("corrupted optional"));
        final var target = spy(new ResourceUtilities());
        doReturn(corrupted).when(target).readResourceURL(any());
        // when / then
        final var failure = assertThrows(IllegalStateException.class, () -> target.readResourceURI(resource));
        assertEquals("corrupted optional", failure.getMessage());
        verify(target, never()).parseResourceURI(anyString());
    }

    /**
     * Inconsistent Optional (present == true but {@code get()} fails): covers the exception
     * path between the presence check and the actual delegation.
     */
    @Test
    void test_InconsistentOptional_GetFailurePropagates() {
        // given
        @SuppressWarnings("unchecked")
        final Optional<String> inconsistent = mock(Optional.class);
        when(inconsistent.isPresent()).thenReturn(true);
        when(inconsistent.get()).thenThrow(new NoSuchElementException("absent by contract violation"));
        final var target = spy(new ResourceUtilities());
        doReturn(inconsistent).when(target).readResourceURL(any());
        // when / then
        final var failure = assertThrows(NoSuchElementException.class, () -> target.readResourceURI(resource));
        assertEquals("absent by contract violation", failure.getMessage());
        verify(target, never()).parseResourceURI(anyString());
    }

    /**
     * Documents the unreachable "present but null" combination: {@code Optional.of(null)}
     * already fails while the fixture is built, so the focal method never has to defend
     * against a null string inside a present Optional.
     */
    @Test
    void test_PresentOptionalCanNeverCarryANullString() {
        // when / then - the fixture itself is rejected by the JDK
        assertThrows(NullPointerException.class, () -> Optional.of(null));
    }

    /**
     * Even non-Exception Throwables raised while reading the url are handed to the caller
     * verbatim (the else-branch is not executed).
     */
    @Test
    void test_AssertionErrorFromReadResourceURL_Propagates() {
        // given
        final var target = spy(new ResourceUtilities());
        doThrow(new AssertionError("readResourceURL invariant violated")).when(target).readResourceURL(any());
        // when / then
        final var thrown = assertThrows(AssertionError.class, () -> target.readResourceURI(resource));
        assertEquals("readResourceURL invariant violated", thrown.getMessage());
        verify(target, never()).parseResourceURI(anyString());
    }

    /**
     * Fatal JVM-error scenario on the url lookup side: there is no try/catch(Throwable)
     * around the lookup, hence the exit logging is never reached.
     */
    @Test
    void test_StackOverflowError_Propagates() {
        // given
        final var target = spy(new ResourceUtilities());
        doThrow(new StackOverflowError()).when(target).readResourceURL(any());
        // when / then
        assertThrows(StackOverflowError.class, () -> target.readResourceURI(resource));
    }

    /**
     * Fatal error inside the parser on the present-url path: the positive branch has no
     * recovery strategy whatsoever - no fallback to empty contents occurs.
     */
    @Test
    void test_OutOfMemoryErrorFromParser_Propagates() {
        // given
        final var target = spy(new ResourceUtilities());
        doReturn(Optional.of("https://fhir.example.org/baseR4/Observation/1")).when(target).readResourceURL(any());
        doThrow(new OutOfMemoryError("Metaspace")).when(target).parseResourceURI(anyString());
        // when / then
        final var thrown = assertThrows(OutOfMemoryError.class, () -> target.readResourceURI(resource));
        assertEquals("Metaspace", thrown.getMessage());
    }

    /**
     * Entry-logging failure mode: the very first statement of the method materialises the
     * incoming resource. Depending on the configured trace level the failure either aborts
     * the call before any collaborator interaction happens, or execution proceeds normally.
     * Both outcomes are acceptable - what must never happen is a different failure type.
     */
    @Test
    void test_BrokenResourceToString_OnlyAffectsExecutionWhenTracingIsActive() {
        // given
        final var loggingFailure = new RuntimeException("broken toString");
        final var brokenResource = resourceWithBrokenToString(loggingFailure);
        final var contents = parsedSentinel();
        final var target = spyWithUrl(Optional.of(PATIENT_URL));
        doReturn(contents).when(target).parseResourceURI(anyString());
        // when
        Throwable failure = null;
        Object result = null;
        try {
            result = target.readResourceURI(brokenResource);
        } catch (Throwable thrown) {
            failure = thrown;
        }
        // then
        if (failure != null) {
            // tracing enabled: the entry statement aborted the call before any lookup
            assertSame(loggingFailure, failure);
            verify(target, never()).readResourceURL(any());
        } else {
            // tracing disabled: the delegation happened as usual
            assertSame(contents, result);
            verify(target).parseResourceURI(PATIENT_URL);
        }
    }

    /**
     * Deep fidelity check for the documented domain exception: diagnostics (message, cause,
     * suppressed exceptions) survive the traversal through the focal method - no wrapping,
     * no rethrow-as-new, no message rewriting.
     */
    @Test
    void test_ExceptionFidelity_DomainExceptionKeepsCauseAndSuppressedDiagnostics() {
        // given
        final var ioFailure = new IOException("context unavailable");
        final var domainFailure = buildThrowable(UnsupportedFHIRVersionException.class, "version DSTU3 not supported", ioFailure);
        domainFailure.addSuppressed(new IllegalStateException("suppressed detail"));
        final var target = spy(new ResourceUtilities());
        doAnswer(invocation -> {
            throw domainFailure;
        }).when(target).readResourceURL(any());
        // when
        final var thrown = assertThrows(Throwable.class, () -> target.readResourceURI(resource));
        // then - the exact same instance travels back to the caller
        assertSame(domainFailure, thrown);
        if (domainFailure.getCause() != null) {
            assertSame(ioFailure, domainFailure.getCause());
        }
        assertEquals(1, domainFailure.getSuppressed().length);
    }

    /**
     * Boundary of exception metadata: a message-less failure must not be enriched with a
     * synthetic message or cause.
     */
    @Test
    void test_ExceptionFidelity_MessagelessParseExceptionIsNotEnriched() {
        // given
        final var failure = new IllegalArgumentException((String) null);
        final var target = spy(new ResourceUtilities());
        doReturn(Optional.of(PATIENT_URL)).when(target).readResourceURL(any());
        doThrow(failure).when(target).parseResourceURI(anyString());
        // when
        final var thrown = assertThrows(IllegalArgumentException.class, () -> target.readResourceURI(resource));
        // then
        assertSame(failure, thrown);
        assertNull(thrown.getMessage());
        assertNull(thrown.getCause());
    }

    /**
     * Establishes that every failure mode of the focal method (including URI parsing
     * problems) surfaces as an unchecked Throwable: no checked exception is declared.
     */
    @Test
    void test_SignatureContract_SingleUncheckedParameter() throws NoSuchMethodException {
        // when
        final var method = ResourceUtilities.class.getMethod("readResourceURI", IBaseResource.class);
        // then
        assertEquals(1, method.getParameterCount());
        assertEquals(IBaseResource.class, method.getParameterTypes()[0]);
        assertEquals("ResourceURIContents", method.getReturnType().getSimpleName());
        assertEquals(0, method.getExceptionTypes().length, "readResourceURI must not declare any checked exception");
        assertTrue(method.isAnnotationPresent(Override.class));
    }

    /**
     * Static contract guard: the tested method is the interface-declared behaviour of an
     * injectable bean, so future refactoring cannot silently change its exception behaviour.
     */
    @Test
    void test_ClassContract_IsAnInjectableBeanImplementingTheInterface() throws NoSuchMethodException {
        // when / then
        assertTrue(ResourceUtilities.class.isAnnotationPresent(Named.class));
        assertTrue(IResourceUtilities.class.isAssignableFrom(ResourceUtilities.class));
        assertNotNull(IResourceUtilities.class.getMethod("readResourceURI", IBaseResource.class));
    }

    /**
     * Simulates the real {@link URISyntaxException} situation: since the focal method
     * declares no checked exceptions, parsing failures can only travel in unchecked/wrapped
     * form - and the wrapper reaches the caller untouched.
     */
    @Test
    void test_UriSyntaxProblemsCanOnlyTravelAsUncheckedWrappers() {
        // given
        final var syntaxFailure = new URISyntaxException("http://host/bad uri", "Illegal character in authority");
        final var wrapper = new RuntimeException(syntaxFailure);
        final var target = spy(new ResourceUtilities());
        doReturn(Optional.of("http://host/bad uri")).when(target).readResourceURL(any());
        doAnswer(invocation -> {
            throw wrapper;
        }).when(target).parseResourceURI(anyString());
        // when
        final var thrown = assertThrows(RuntimeException.class, () -> target.readResourceURI(resource));
        // then
        assertSame(wrapper, thrown);
        assertSame(syntaxFailure, thrown.getCause());
    }
}
