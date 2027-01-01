package de.fhlintstone.accessors.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR5_getUrl_Test {

    private static final String URL_VALUE = "http://hl7.org/fhir/StructureDefinition/Patient";

    @Mock
    private IAccessorCache cache;

    private StructureDefinition wrapped;

    private StructureDefinitionAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        this.wrapped = mock(StructureDefinition.class);
        this.accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertNotNull(this.accessor, "accessor must be created");
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
        this.wrapped = null;
    }

    static Stream<Arguments> delegateWithPresentUrlProvider() {
        return // canonical FHIR url
        Stream.// canonical FHIR url
        of(// non-canonical / custom url -> returned character-for-character
        Arguments.of("http://hl7.org/fhir/StructureDefinition/Patient", false), // url + name + description -> only hasUrl() drives the outcome
        Arguments.of("https://example.org/fhir/StructureDefinition/my-custom-resource", false), Arguments.of("http://hl7.org/fhir/StructureDefinition/Patient", true));
    }

    static Stream<Arguments> delegateWithoutUrlProvider() {
        return // url element never set / null
        Stream.// url element never set / null
        of(// explicitly set but empty -> hasUrl() == false
        Arguments.of(new StructureDefinition()), // other elements populated, url intentionally left unset -> no synthesis
        Arguments.of(new StructureDefinition().setUrl("")), Arguments.of(new StructureDefinition().setName("SomeName").setType("my-resource").setDescription("desc")));
    }

    static Stream<Arguments> contractProvider() {
        return Stream.of(Arguments.of("http://hl7.org/fhir/StructureDefinition/Observation"), Arguments.of((String) null));
    }

    static Stream<Arguments> blankUrlProvider() {
        return // three space characters
        Stream.// three space characters
        of(// tab + newline control characters
        Arguments.of("   "), // leading/trailing spaces around a canonical url -> NOT normalized
        Arguments.of("\t\n"), Arguments.of(" http://hl7.org/fhir/StructureDefinition/Patient "));
    }

    /**
     * Creates a {@link StructureDefinitionAccessorR5} whose private final {@code structureDefinition}
     * field stays {@code null}.
     *
     * <p>Preferred route: {@code sun.misc.Unsafe#allocateInstance} which bypasses every constructor.
     * If the JVM refuses that (module restrictions), the fallback clears the final field reflectively
     * on a normally constructed instance - both routes exercise the very same null-dereference path.</p>
     */
    private StructureDefinitionAccessorR5 allocateInstanceBypassingConstructor() throws Exception {
        try {
            final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            final Field unsafeField = unsafeClass.getDeclaredField("theUnsafe");
            unsafeField.setAccessible(true);
            final Object unsafe = unsafeField.get(null);
            final Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return (StructureDefinitionAccessorR5) allocateInstance.invoke(unsafe, StructureDefinitionAccessorR5.class);
        } catch (ReflectiveOperationException | RuntimeException fallbackNeeded) {
            // fall through to the reflective field clearing below
        }
        final StructureDefinitionAccessorR5 instance = new StructureDefinitionAccessorR5(mock(IAccessorCache.class), new StructureDefinition());
        final Field field = StructureDefinitionAccessorR5.class.getDeclaredField("structureDefinition");
        field.setAccessible(true);
        field.set(instance, null);
        return instance;
    }

    @Test
    void test_GetUrl_WithoutValue() {
        // given
        when(wrapped.hasUrl()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getUrl();
        // then
        assertNotNull(result, "result must never be null");
        assertTrue(result.isEmpty(), "result must be empty when url is not set");
    }

    @Test
    void test_GetUrl_WithValue() {
        // given
        when(wrapped.hasUrl()).thenReturn(true);
        when(wrapped.getUrl()).thenReturn(URL_VALUE);
        // when
        final Optional<String> result = accessor.getUrl();
        // then
        assertNotNull(result, "result must never be null");
        assertTrue(result.isPresent(), "result must be present when url is set");
        assertEquals(URL_VALUE, result.get(), "returned url must match the wrapped value");
    }

    @Test
    void test_GetUrl_WithEmptyStringValue() {
        // given
        when(wrapped.hasUrl()).thenReturn(true);
        when(wrapped.getUrl()).thenReturn("");
        // when
        final Optional<String> result = accessor.getUrl();
        // then
        assertNotNull(result, "result must never be null");
        assertTrue(result.isPresent(), "an empty but set url is still present");
        assertEquals("", result.get(), "empty url string must be returned as-is");
    }

    /**
     * Covers the 'true' branch of {@code if (this.structureDefinition.hasUrl())} with different
     * url values: canonical FHIR urls, arbitrary/custom urls and a delegate that carries further
     * populated elements (name/description). The value must always be returned verbatim inside a
     * present {@link Optional}; no trimming, normalisation or validation is performed and other
     * elements never influence the outcome.
     */
    @ParameterizedTest(name = "[{index}] url=''{0}'' (otherElementsPopulated={1})")
    @MethodSource("delegateWithPresentUrlProvider")
    void test_GetUrl_WhenUrlElementIsPresent(final String url, final boolean populateOtherElements) {
        // given
        final StructureDefinition delegate = new StructureDefinition().setUrl(url);
        if (populateOtherElements) {
            // additional populated elements must not change the branch selection
            delegate.setName("Patient").setDescription("Basic patient resource");
        }
        final StructureDefinitionAccessorR5 localAccessor = new StructureDefinitionAccessorR5(cache, delegate);
        // when
        final Optional<String> result = localAccessor.getUrl();
        // then
        assertNotNull(result, "result must never be null");
        assertTrue(result.isPresent(), "Optional must be present whenever hasUrl() is true");
        assertEquals(url, result.get(), "the wrapped url must be returned verbatim");
    }

    /**
     * Covers the 'else' branch: an empty {@link Optional} (never {@code null}) is returned when the
     * delegate contains no url primitive - regardless of whether the url was never set, explicitly
     * set to an empty string (HAPI's {@code hasUrl()} is false for empty primitives) or whether
     * other elements are populated.
     */
    @ParameterizedTest(name = "[{index}] delegate without url: {0}")
    @MethodSource("delegateWithoutUrlProvider")
    void test_GetUrl_WhenUrlElementIsAbsent(final StructureDefinition delegate) {
        // given
        final StructureDefinitionAccessorR5 localAccessor = new StructureDefinitionAccessorR5(cache, delegate);
        // when
        final Optional<String> result = localAccessor.getUrl();
        // then
        assertNotNull(result, "an empty Optional must be returned instead of null");
        assertFalse(result.isPresent(), "isPresent() must be false when no url element exists");
        assertTrue(result.isEmpty(), "Optional must be empty");
        assertThrows(NoSuchElementException.class, result::get, "get() on an empty Optional must fail");
    }

    /**
     * Verifies the general contract of the focal method: it never returns a {@code null} reference,
     * it is stateless/idempotent (repeated invocations yield equal results) and no
     * {@link NullPointerException} escapes for a completely empty (non-null) delegate.
     */
    @ParameterizedTest(name = "[{index}] url={0}")
    @MethodSource("contractProvider")
    void test_GetUrl_Contract_NeverNullAndIdempotent(final String url) {
        // given - a null url argument models a completely empty StructureDefinition instance
        final StructureDefinition delegate = (url == null) ? new StructureDefinition() : new StructureDefinition().setUrl(url);
        final StructureDefinitionAccessorR5 localAccessor = new StructureDefinitionAccessorR5(cache, delegate);
        // when - two consecutive invocations
        final Optional<String> firstCall = localAccessor.getUrl();
        final Optional<String> secondCall = localAccessor.getUrl();
        // then
        assertNotNull(firstCall, "getUrl() must never return null");
        assertNotNull(secondCall, "repeated invocations must never return null");
        assertEquals(firstCall, secondCall, "getUrl() must be idempotent/stateless");
        assertEquals(firstCall.isPresent(), secondCall.isPresent(), "presence must stay stable");
        firstCall.ifPresent(value -> assertEquals(url, value, "present value must equal the delegate url"));
    }

    /**
     * Boundary conditions: HAPI FHIR's {@code hasUrl()} only rejects {@code null} and zero-length
     * values, therefore visually blank primitives are considered "has value". The accessor must
     * follow those semantics exactly and must NOT trim or validate the stored value.
     */
    @ParameterizedTest(name = "[{index}] blank url=''{0}''")
    @MethodSource("blankUrlProvider")
    void test_GetUrl_WithBlankOrWhitespaceOnlyUrl(final String url) {
        // given - the delegate explicitly reports the (blank) url as being present
        final StructureDefinition delegate = mock(StructureDefinition.class);
        when(delegate.hasUrl()).thenReturn(true);
        when(delegate.getUrl()).thenReturn(url);
        final StructureDefinitionAccessorR5 localAccessor = new StructureDefinitionAccessorR5(cache, delegate);
        // when
        final Optional<String> result = localAccessor.getUrl();
        // then
        assertNotNull(result, "result must never be null");
        assertTrue(result.isPresent(), "a non-empty (even if blank) primitive counts as 'has value'");
        assertEquals(url, result.get(), "no trimming/normalisation must be applied");
        verify(delegate, times(1)).hasUrl();
        verify(delegate, times(1)).getUrl();
    }

    /**
     * Uncovered exception scenario: the focal method dereferences its private field without any null
     * check. Consequently a null delegate can only end in a {@link NullPointerException} - either
     * already during construction (if the super constructor guards with
     * {@code Objects.requireNonNull}) or at the point of the branch condition. In both variants no
     * {@link Optional} may ever be produced.
     */
    @Test
    void test_GetUrl_WithNullDelegate_ThrowsNullpointerException() {
        assertThrows(NullPointerException.class, () -> {
            // given / when - construction and invocation are executed inside the assertion so that
            // either the constructor guard or the field dereference triggers the failure
            final StructureDefinitionAccessorR5 brokenAccessor = new StructureDefinitionAccessorR5(cache, null);
            brokenAccessor.getUrl();
        }, "a null delegate must never silently degrade into Optional.empty()");
    }

    /**
     * Second construction route: an instance created bypassing the constructor (framework-driven
     * instantiation used by caches/serializers) leaves the final field {@code null}. This proves the
     * failure is a genuine null dereference inside {@code getUrl()} and not merely a constructor
     * precondition.
     */
    @Test
    void test_GetUrl_InstanceCreatedBypassingConstructor_ThrowsNullpointerException() throws Exception {
        // given
        final StructureDefinitionAccessorR5 orphan = allocateInstanceBypassingConstructor();
        assertNotNull(orphan, "helper must deliver an instance whose delegate field stays null");
        // when / then
        assertThrows(NullPointerException.class, orphan::getUrl, "getUrl() must throw NPE when the wrapped StructureDefinition is null");
    }

    /**
     * Contrast case to the two null-delegate tests above: a non-null but completely empty delegate
     * (equivalent to parsing the JSON resource "{}") must lead to the legitimate empty-result path
     * without any exception.
     */
    @Test
    void test_GetUrl_EmptyButNonNullDelegate_ReturnsEmptyOptionalWithoutException() {
        // given - a fresh, data-less StructureDefinition (all primitives absent)
        final StructureDefinition emptyDelegate = new StructureDefinition();
        final StructureDefinitionAccessorR5 localAccessor = new StructureDefinitionAccessorR5(cache, emptyDelegate);
        // when
        final Optional<String> result = localAccessor.getUrl();
        // then - no exception, empty Optional
        assertNotNull(result, "result must never be null");
        assertTrue(result.isEmpty(), "an empty delegate yields an empty Optional");
    }

    /**
     * Confirms that the 'true' branch really delegates to {@code StructureDefinition#getUrl()} and
     * wraps the returned value into a present {@link Optional}.
     */
    @Test
    void test_GetUrl_MockedDelegateWithURL_DelegatesToWrappedObject() {
        // given
        when(wrapped.hasUrl()).thenReturn(true);
        when(wrapped.getUrl()).thenReturn(URL_VALUE);
        // when
        final Optional<String> result = accessor.getUrl();
        // then
        assertNotNull(result, "result must never be null");
        assertEquals(Optional.of(URL_VALUE), result, "Optional must contain the delegated url");
        verify(wrapped, times(1)).hasUrl();
        verify(wrapped, times(1)).getUrl();
    }

    /**
     * Confirms the short circuit of the 'false' branch: when {@code hasUrl()} reports {@code false},
     * {@code StructureDefinition#getUrl()} must never be consulted.
     */
    @Test
    void test_GetUrl_MockedDelegateWithoutUrl_DoesNotReadUrl() {
        // given
        when(wrapped.hasUrl()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getUrl();
        // then
        assertNotNull(result, "result must never be null");
        assertTrue(result.isEmpty(), "empty Optional when the delegate reports no url");
        verify(wrapped, times(1)).hasUrl();
        verify(wrapped, never()).getUrl();
    }
}
