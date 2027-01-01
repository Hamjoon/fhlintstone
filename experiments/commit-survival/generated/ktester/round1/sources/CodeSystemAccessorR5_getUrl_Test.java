package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.function.Supplier;
import java.util.stream.Stream;
// Add other imports if necessary
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import de.fhlintstone.accessors.IAccessorCache;

@ExtendWith(MockitoExtension.class)
class CodeSystemAccessorR5_getUrl_Test {

    private static final String LOREM_IPSUM = "Lorem ipsum";

    /**
     * Dependency of the target class (accessor cache / factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Wrapped FHIR R5 resource.
     */
    @Mock
    private CodeSystem wrapped;

    /**
     * The object under test.
     */
    private CodeSystemAccessorR5 accessor;

    /**
     * Well known canonical url of the HL7 terminology infrastructure.
     */
    private static final String HL7_URL = "http://terminology.hl7.org/CodeSystem/v2-0203";

    /**
     * Typical locally hosted canonical url.
     */
    private static final String LOCAL_URL = "http://example.org/fhir/CodeSystem/test-cs";

    /**
     * URN style (non HTTP) canonical url.
     */
    private static final String URN_URL = "urn:oid:2.16.840.1.113883.2.4.3.11.60.20.77.2.7";

    /**
     * Url containing a query string and a fragment.
     */
    private static final String URL_WITH_QUERY_AND_FRAGMENT = "http://example.org/cs?version=1.0.0#active";

    /**
     * Url containing non ASCII characters (ä ö ü テ ス ト).
     */
    private static final String UNICODE_URL = "http://example.org/CodeSystem/\u00e4\u00f6\u00fc-\u30c6\u30b9\u30c8";

    /**
     * Simple url used by the contract / idempotency tests.
     */
    private static final String CS_URL = "http://example.org/cs";

    /**
     * Second url used to document the live reference behaviour.
     */
    private static final String CS_URL_V2 = "http://example.org/cs2";

    @BeforeEach
    void setupBeforeEach() {
        // Given: an accessor wrapping a (mocked) CodeSystem and using a mocked cache
        accessor = new CodeSystemAccessorR5(cache, wrapped);
        assertNotNull(accessor, "The accessor under test must be initialized");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test
        accessor = null;
    }

    /**
     * Normal / boundary cases in which the wrapped {@link CodeSystem} carries a url element.
     * The accessor must hand the value over verbatim inside a present {@link Optional}.
     */
    static Stream<Arguments> presentUrlScenarios() {
        return Stream.of(Arguments.of("HL7 terminology url", HL7_URL), Arguments.of("locally hosted canonical url", LOCAL_URL), Arguments.of("URN style (non HTTP) url", URN_URL), Arguments.of("url with query string and fragment", URL_WITH_QUERY_AND_FRAGMENT), Arguments.of("url with unicode characters", UNICODE_URL), Arguments.of("extremely long url (> 10k characters)", buildVeryLongUrl()));
    }

    /**
     * Cases in which the wrapped {@link CodeSystem} does not carry a usable url element.
     * HAPI treats {@code null} and the empty string as "not present", whereas a whitespace
     * only value is still a regular (non empty) value.
     */
    static Stream<Arguments> absentUrlScenarios() {
        return Stream.of(Arguments.of("freshly created CodeSystem without url", new CodeSystem(), false, null), Arguments.of("url explicitly set to the empty string", new CodeSystem().setUrl(""), false, null), Arguments.of("url set and afterwards cleared again", new CodeSystem().setUrl(CS_URL).setUrl(null), false, null), Arguments.of("whitespace only url is kept verbatim", new CodeSystem().setUrl(" "), true, " "));
    }

    /**
     * Creates an accessor around the given (real) {@link CodeSystem} instance.
     */
    private CodeSystemAccessorR5 newAccessor(final CodeSystem codeSystem) {
        return new CodeSystemAccessorR5(cache, codeSystem);
    }

    /**
     * Verifies that a {@code null} wrapped resource never degrades into a silently returned
     * {@link Optional#empty()}: the accessor must fail loudly with a {@link NullPointerException},
     * either eagerly during construction or lazily during the first {@code getUrl()} call.
     */
    private void assertNullWrappedResourceFails(final Supplier<CodeSystemAccessorR5> factory) {
        final CodeSystemAccessorR5 candidate;
        try {
            candidate = factory.get();
        } catch (final NullPointerException eagerFailure) {
            // Accepted: the constructor validates its argument eagerly.
            return;
        } catch (final RuntimeException unexpected) {
            fail("A null wrapped resource must lead to a NullPointerException, but got: " + unexpected);
            return;
        }
        assertNotNull(candidate, "If construction succeeds, the accessor instance must exist");
        assertThrows(NullPointerException.class, candidate::getUrl, "getUrl() must not silently return Optional.empty() for a null wrapped resource");
    }

    /**
     * Sets the private final field holding the wrapped resource to {@code null} (reflection).
     */
    private static void forceWrappedResourceToNull(final Object target) throws Exception {
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                final Field field = type.getDeclaredField("codeSystem");
                field.setAccessible(true);
                field.set(target, null);
                return;
            } catch (final NoSuchFieldException ignored) {
                type = type.getSuperclass();
            }
        }
        throw new IllegalStateException("Could not locate the wrapped 'codeSystem' field");
    }

    /**
     * Builds an url consisting of more than 10 000 characters.
     */
    private static String buildVeryLongUrl() {
        final StringBuilder builder = new StringBuilder("http://example.org/");
        for (int i = 0; i < 10_000; i++) {
            builder.append('a');
        }
        return builder.toString();
    }

    @Test
    @DisplayName("getUrl() returns an empty Optional if the wrapped CodeSystem has no url")
    void test_GetUrl_WithoutUrl() {
        // Given
        when(wrapped.hasUrl()).thenReturn(false);
        // When
        final Optional<String> url = accessor.getUrl();
        // Then
        assertThat(url).isEmpty();
        verify(wrapped, never()).getUrl();
    }

    @Test
    @DisplayName("getUrl() returns the url of the wrapped CodeSystem if present")
    void test_GetUrl_WithUrl() {
        // Given
        when(wrapped.hasUrl()).thenReturn(true);
        when(wrapped.getUrl()).thenReturn(LOREM_IPSUM);
        // When
        final Optional<String> url = accessor.getUrl();
        // Then
        assertThat(url).isPresent().contains(LOREM_IPSUM);
        verify(wrapped).hasUrl();
        verify(wrapped).getUrl();
    }

    @Test
    @DisplayName("getUrl() never returns null")
    void test_GetUrl_NeverReturnsNull() {
        // Given
        when(wrapped.hasUrl()).thenReturn(false);
        // When / Then
        assertNotNull(accessor.getUrl());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("presentUrlScenarios")
    @DisplayName("getUrl() returns the url of the wrapped CodeSystem verbatim if it is present")
    void testGetUrlWithPresentUrl(final String scenario, final String url) {
        // Given: a real (non mocked) CodeSystem carrying the url under test
        final CodeSystem codeSystem = new CodeSystem().setUrl(url);
        final CodeSystemAccessorR5 target = newAccessor(codeSystem);
        // When
        final Optional<String> result = target.getUrl();
        // Then: a present Optional holding exactly the given url - no trimming, no validation
        assertNotNull(result, "getUrl() must never return null");
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(url);
        assertThat(result).isEqualTo(Optional.of(url));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("absentUrlScenarios")
    @DisplayName("getUrl() returns an empty Optional whenever the wrapped CodeSystem has no url")
    void testGetUrlWhenUrlAbsent(final String scenario, final CodeSystem codeSystem, final boolean expectedPresent, final String expectedValue) {
        // Given
        final CodeSystemAccessorR5 target = newAccessor(codeSystem);
        // When
        final Optional<String> result = target.getUrl();
        // Then
        assertNotNull(result, "getUrl() must never return null - not even for an absent url");
        if (expectedPresent) {
            assertThat(result).isPresent().contains(expectedValue);
        } else {
            assertThat(result).isEmpty();
            assertThat(result.isPresent()).isFalse();
            assertThat(result.orElse(null)).isNull();
        }
    }

    @Test
    @DisplayName("getUrl() is side effect free: repeated calls return equal, non null Optionals")
    void testGetUrlIsIdempotentAndNeverNull() {
        // Given
        final CodeSystemAccessorR5 target = newAccessor(new CodeSystem().setUrl(CS_URL));
        // When
        final Optional<String> first = target.getUrl();
        final Optional<String> second = target.getUrl();
        // Then
        assertNotNull(first);
        assertNotNull(second);
        assertThat(first).isEqualTo(second).contains(CS_URL);
    }

    @Test
    @DisplayName("getUrl() delegates to the wrapped CodeSystem without altering the value")
    void testGetUrlDelegatesToWrappedResource() {
        // Given
        final CodeSystem codeSystem = new CodeSystem().setUrl(CS_URL);
        final CodeSystemAccessorR5 target = newAccessor(codeSystem);
        // When
        final Optional<String> result = target.getUrl();
        // Then: exactly Optional.of(codeSystem.getUrl())
        assertThat(result).isEqualTo(Optional.of(codeSystem.getUrl()));
        assertThat(result.get()).isEqualTo(codeSystem.getUrl());
    }

    @Test
    @DisplayName("getUrl() does not touch the accessor cache collaborator")
    void testGetUrlDoesNotInteractWithCache() {
        // Given
        final CodeSystemAccessorR5 target = newAccessor(new CodeSystem().setUrl(CS_URL));
        // ignore whatever the constructor may have done
        clearInvocations(cache);
        // When
        final Optional<String> result = target.getUrl();
        // Then
        assertThat(result).contains(CS_URL);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getUrl() reflects later mutations of the shared CodeSystem instance")
    void testGetUrlReflectsLiveMutationsOfWrappedResource() {
        // Given: the accessor holds a reference to the very same CodeSystem instance
        final CodeSystem codeSystem = new CodeSystem().setUrl(CS_URL);
        final CodeSystemAccessorR5 target = newAccessor(codeSystem);
        assertThat(target.getUrl()).contains(CS_URL);
        // When: the shared resource is mutated after construction
        codeSystem.setUrl(CS_URL_V2);
        // Then: the change is immediately visible through the accessor
        assertThat(target.getUrl()).contains(CS_URL_V2);
    }

    @Test
    @DisplayName("getUrl() completes normally (no exception) for a fully populated CodeSystem")
    void testGetUrlDoesNotThrowForPopulatedResource() {
        // Given
        final CodeSystemAccessorR5 target = newAccessor(new CodeSystem().setUrl(CS_URL));
        // When / Then
        assertDoesNotThrow(() -> assertThat(target.getUrl()).isPresent());
    }

    @Test
    @DisplayName("A null wrapped resource fails with NullPointerException - never with an empty Optional")
    void testGetUrlWithNullCodeSystemReference() {
        // Given / When / Then: eager (constructor) or lazy (first invocation) failure is accepted,
        //                       a silently returned Optional.empty() is not.
        assertNullWrappedResourceFails(() -> new CodeSystemAccessorR5(cache, null));
    }

    @Test
    @DisplayName("A null wrapped resource combined with a null cache still fails with NullPointerException")
    void testGetUrlWithNullResourceAndNullCache() {
        // Given / When / Then: the failure mode is independent of the optional cache collaborator
        assertNullWrappedResourceFails(() -> new CodeSystemAccessorR5((IAccessorCache) null, (CodeSystem) null));
    }

    @Test
    @DisplayName("getUrl() throws a NullPointerException if the wrapped reference becomes null afterwards")
    void testGetUrlWithNullWrappedFieldAfterConstruction() throws Exception {
        // Given: a properly initialised accessor ...
        final CodeSystemAccessorR5 target = newAccessor(new CodeSystem().setUrl(CS_URL));
        assertThat(target.getUrl()).contains(CS_URL);
        // ... whose private final field is forced to null via reflection
        forceWrappedResourceToNull(target);
        // When / Then: getUrl() relies on the field being non null and contains no null guard
        assertThrows(NullPointerException.class, target::getUrl);
    }
}