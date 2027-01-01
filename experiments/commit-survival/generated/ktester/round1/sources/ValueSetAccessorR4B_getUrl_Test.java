package de.fhlintstone.accessors.model;

import java.util.Optional;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Arrays;
import java.util.NoSuchElementException;
// removed below - see actual imports
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ValueSetAccessorR4B_getUrl_Test {

    /**
     * Dependency of the class under test (accessor cache / factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Wrapped FHIR resource of the class under test.
     */
    @Mock
    private ValueSet valueSet;

    /**
     * Instance under test.
     */
    private ValueSetAccessorR4B accessor;

    @BeforeEach
    void setupBeforeEach() {
        // Given: the wrapped resource and the accessor cache are mocked,
        // the accessor under test wraps the mocked resource.
        accessor = new ValueSetAccessorR4B(cache, valueSet);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        Mockito.validateMockitoUsage();
    }

    // ---------------------------------------------------------------------------------------------
    private ValueSetAccessorR4B accessorWrapping(ValueSet resource) {
        return new ValueSetAccessorR4B(cache, resource);
    }

    static Stream<Arguments> provideValueSetsWithUrl() {
        return Stream.of(Arguments.of("plain http canonical url", "http://hl7.org/fhir/ValueSet/administrative-gender"), Arguments.of("urn/oid based canonical url", "urn:oid:2.16.840.1.113883.2.4.3.11.60.20.23.1"));
    }

    static Stream<Arguments> provideValueSetsWithoutUrl() {
        return Stream.of(Arguments.of("freshly created ValueSet", (Supplier<ValueSet>) ValueSet::new), Arguments.of("only name populated", (Supplier<ValueSet>) () -> new ValueSet().setName("Local ValueSet")), Arguments.of("url element exists but is an empty string", (Supplier<ValueSet>) () -> new ValueSet().setUrl("")));
    }

    static Stream<Arguments> provideUntrimmedUrls() {
        return Stream.of(Arguments.of("whitespace only url", " "), Arguments.of("padded url", "   http://hl7.org/fhir/ValueSet/administrative-gender   "), Arguments.of("control character (newline)", "\n"));
    }

    static Stream<Arguments> provideSpecialCharacterUrls() {
        final char[] filler = new char[5000];
        Arrays.fill(filler, 'a');
        return Stream.of(Arguments.of("query parameters and fragment", "http://example.com/fhir/ValueSet/lab-observations?version=1.0.0&_format=json#loinc-code-system"), Arguments.of("dashes and dots inside the path", "http://loinc.org/valueset/8867-4"), Arguments.of("non-ASCII / multibyte characters", "https://dev.example.org/fhir/ValueSet/qualit\u00e4t-\u0105 \u0107-\u6d4b\u8bd5"), Arguments.of("extremely long url (5000+ characters)", "http://example.com/" + new String(filler)));
    }

    @Test
    @DisplayName("getUrl() returns an empty Optional if the wrapped ValueSet has no url")
    void test_GetUrl_WithoutValue() {
        // Given
        when(valueSet.hasUrl()).thenReturn(false);
        // When
        final Optional<String> url = accessor.getUrl();
        // Then
        assertNotNull(url, "The returned Optional must never be null.");
        assertTrue(url.isEmpty(), "The returned Optional must be empty.");
        assertFalse(url.isPresent(), "The returned Optional must not contain a value.");
        verify(valueSet, times(1)).hasUrl();
        verify(valueSet, never()).getUrl();
    }

    @Test
    @DisplayName("getUrl() returns the url of the wrapped ValueSet if present")
    void test_GetUrl_WithValue() {
        // Given
        final String expectedUrl = "http://hl7.org/fhir/ValueSet/example";
        when(valueSet.hasUrl()).thenReturn(true);
        when(valueSet.getUrl()).thenReturn(expectedUrl);
        // When
        final Optional<String> url = accessor.getUrl();
        // Then
        assertNotNull(url, "The returned Optional must never be null.");
        assertTrue(url.isPresent(), "The returned Optional must contain a value.");
        assertEquals(expectedUrl, url.get(), "The returned url must match the wrapped url.");
        verify(valueSet, times(1)).hasUrl();
        verify(valueSet, times(1)).getUrl();
    }

    @Test
    @DisplayName("getUrl() does not touch the accessor cache")
    void test_GetUrl_DoesNotUseCache() {
        // Given
        when(valueSet.hasUrl()).thenReturn(true);
        when(valueSet.getUrl()).thenReturn("Lorem ipsum");
        // When
        final Optional<String> url = accessor.getUrl();
        // Then
        assertEquals(Optional.of("Lorem ipsum"), url);
        verifyNoInteractions(cache);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @DisplayName("getUrl() returns the url of a ValueSet that provides one (true branch)")
    @MethodSource("provideValueSetsWithUrl")
    void test_GetUrl_TrueBranch_ReturnsWrappedUrl(String scenario, String url) {
        // Given: a real ValueSet carrying a canonical url
        final ValueSet resource = new ValueSet().setUrl(url);
        final ValueSetAccessorR4B target = accessorWrapping(resource);
        // When
        final Optional<String> result = target.getUrl();
        // Then: the true branch is taken and the very same string is propagated
        assertNotNull(result, scenario);
        assertTrue(result.isPresent(), scenario);
        assertEquals(url, result.get(), scenario);
        assertEquals(Optional.of(url), result, scenario);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @DisplayName("getUrl() returns an empty Optional if the ValueSet carries no url (else branch)")
    @MethodSource("provideValueSetsWithoutUrl")
    void test_GetUrl_ElseBranch_ReturnsEmpty(String scenario, Supplier<ValueSet> factory) {
        // Given
        final ValueSetAccessorR4B target = accessorWrapping(factory.get());
        // When
        final Optional<String> result = target.getUrl();
        // Then: empty Optional instead of null and instead of an exception
        assertNotNull(result, scenario);
        assertTrue(result.isEmpty(), scenario);
        assertFalse(result.isPresent(), scenario);
        assertThrows(NoSuchElementException.class, result::get, scenario);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @DisplayName("getUrl() performs no trimming/validation - values are propagated verbatim")
    @MethodSource("provideUntrimmedUrls")
    void test_GetUrl_NoTrimmingNorValidation(String scenario, String rawUrl) {
        // Given
        final ValueSetAccessorR4B target = accessorWrapping(new ValueSet().setUrl(rawUrl));
        // When
        final Optional<String> result = target.getUrl();
        // Then: byte-for-byte identical content, no normalization whatsoever
        assertNotNull(result, scenario);
        assertTrue(result.isPresent(), scenario);
        assertEquals(rawUrl, result.get(), scenario);
        assertEquals(rawUrl.length(), result.get().length(), scenario);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @DisplayName("getUrl() keeps complex, special and non-ASCII urls unchanged")
    @MethodSource("provideSpecialCharacterUrls")
    void test_GetUrl_SpecialCharactersArePreserved(String scenario, String rawUrl) {
        // Given
        final ValueSetAccessorR4B target = accessorWrapping(new ValueSet().setUrl(rawUrl));
        // When
        final Optional<String> result = target.getUrl();
        // Then
        assertNotNull(result, scenario);
        assertTrue(result.isPresent(), scenario);
        assertEquals(rawUrl, result.get(), scenario);
        assertEquals(rawUrl.length(), result.get().length(), "No truncation of the canonical url may happen (" + scenario + ").");
    }

    @Test
    @DisplayName("getUrl() is idempotent - repeated reads yield stable, equal and non-null results")
    void test_GetUrl_RepeatedInvocation_IsStable() {
        // Given
        final String url = "http://hl7.org/fhir/ValueSet/value-set-1";
        final ValueSetAccessorR4B target = accessorWrapping(new ValueSet().setUrl(url));
        // When
        final Optional<String> first = target.getUrl();
        final Optional<String> second = target.getUrl();
        // Then
        assertNotNull(first, "The contract forbids returning null.");
        assertNotNull(second, "The contract forbids returning null.");
        assertEquals(first, second, "Repeated reads must be stable.");
        assertEquals(Optional.of(url), first);
        assertEquals(first.get(), second.get());
    }

    @Test
    @DisplayName("getUrl() result honours the Optional equals/hashCode contract")
    void test_GetUrl_OptionalEqualityContract() {
        // Given
        final String url = "http://hl7.org/fhir/ValueSet/value-set-2";
        final ValueSetAccessorR4B target = accessorWrapping(new ValueSet().setUrl(url));
        // When
        final Optional<String> result = target.getUrl();
        // Then: exactly the expected wrapper with exactly the expected value
        assertEquals(Optional.of(url), result);
        assertEquals(Optional.of(url).hashCode(), result.hashCode());
    }

    @Test
    @DisplayName("getUrl() empty result behaves according to the Optional consumer contract")
    void test_GetUrl_EmptyOptionalContract() {
        // Given
        final ValueSetAccessorR4B target = accessorWrapping(new ValueSet());
        // When
        final Optional<String> result = target.getUrl();
        // Then: typical consumer operations must not raise any exception
        assertEquals(Optional.empty(), result);
        assertFalse(result.isPresent());
        assertEquals("fallback", result.orElse("fallback"));
        assertTrue(result.map(String::length).isEmpty());
    }

    @Test
    @DisplayName("getUrl() switches to the true branch when a url is added after accessor creation")
    void test_GetUrl_Mutation_AddUrlAfterCreation() {
        // Given: an accessor wrapping a ValueSet without url
        final ValueSet resource = new ValueSet();
        final ValueSetAccessorR4B target = accessorWrapping(resource);
        // When / Then: first read reports absence ...
        assertTrue(target.getUrl().isEmpty(), "Before the url is set the accessor must report absence.");
        // ... the url is added later on the very same (mutable) instance ...
        resource.setUrl("http://hl7.org/fhir/ValueSet/later-added");
        // ... and the second read now takes the true branch.
        final Optional<String> after = target.getUrl();
        assertTrue(after.isPresent(), "After setting the url the accessor must report presence.");
        assertEquals("http://hl7.org/fhir/ValueSet/later-added", after.get());
    }

    @Test
    @DisplayName("getUrl() switches back to the empty branch when a present url is removed (no stale caching)")
    void test_GetUrl_Mutation_ClearUrlAfterCreation() {
        // Given: an accessor wrapping a ValueSet with a url
        final ValueSet resource = new ValueSet().setUrl("http://hl7.org/fhir/ValueSet/temporary");
        final ValueSetAccessorR4B target = accessorWrapping(resource);
        assertEquals(Optional.of("http://hl7.org/fhir/ValueSet/temporary"), target.getUrl());
        // When: the underlying url element is emptied again (hasUrl() turns false)
        resource.getUrlElement().setValue("");
        // Then: no stale value is served anymore
        assertTrue(target.getUrl().isEmpty(), "After clearing the url the accessor must fall back to the empty Optional branch.");
    }

    @Test
    @DisplayName("getUrl() isolates only the url element of a fully populated ValueSet")
    void test_GetUrl_FullyPopulatedValueSet() {
        // Given
        final ValueSet resource = new ValueSet().setName("Gender ValueSet").setDescription("Common genders").setUrl("http://hl7.org/fhir/ValueSet/administrative-gender");
        final ValueSetAccessorR4B target = accessorWrapping(resource);
        // When
        final Optional<String> url = target.getUrl();
        // Then: url is served correctly and sibling accessors stay independent
        assertTrue(url.isPresent());
        assertEquals("http://hl7.org/fhir/ValueSet/administrative-gender", url.get());
        assertTrue(target.getName().isPresent(), "The name accessor must work independently.");
        assertEquals("Gender ValueSet", target.getName().get());
        assertTrue(target.getDescription().isPresent(), "The description accessor must work independently.");
        assertEquals("Common genders", target.getDescription().get());
    }

    @Test
    @DisplayName("getUrl() stays empty although description and status are populated")
    void test_GetUrl_OnlyDescriptiveMetadataPresent() {
        // Given
        final ValueSet resource = new ValueSet().setDescription("Only a description, no url");
        // When / Then: presence of unrelated metadata never triggers the true branch
        assertTrue(accessorWrapping(resource).getUrl().isEmpty());
    }

    @Test
    @DisplayName("getUrl() stays empty when only the compose structure is configured")
    void test_GetUrl_OnlyComposeStructurePresent() {
        // Given: a structure-only ValueSet (compose element, no url)
        final ValueSet resource = new ValueSet().setCompose(new ValueSet.ValueSetComposeComponent());
        final ValueSetAccessorR4B target = accessorWrapping(resource);
        // When / Then: the decision is based solely on the url element
        assertTrue(target.getUrl().isEmpty());
    }

    @Test
    @DisplayName("getUrl() throws NullPointerException when the wrapped ValueSet is null")
    void test_GetUrl_NullDelegate_ThrowsNullPointerException() {
        // Given: the accessor stores the delegate by reference and dereferences it immediately
        final ValueSetAccessorR4B target = new ValueSetAccessorR4B(cache, null);
        // When / Then: no defensive null-check exists -> unchecked NPE surfaces
        assertThrows(NullPointerException.class, target::getUrl, "A null delegate must surface as a NullPointerException.");
    }

    @Test
    @DisplayName("getUrl() keeps throwing NullPointerException deterministically on repeated invocation")
    void test_GetUrl_NullDelegate_ThrowsDeterministically() {
        // Given
        final ValueSetAccessorR4B target = new ValueSetAccessorR4B(cache, null);
        // When / Then: the failure mode is stable and side-effect free
        assertThrows(NullPointerException.class, target::getUrl);
        assertThrows(NullPointerException.class, target::getUrl);
    }
}
