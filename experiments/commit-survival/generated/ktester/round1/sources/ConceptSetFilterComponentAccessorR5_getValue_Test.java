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
package de.fhlintstone.accessors.model;

import java.util.Optional;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StringType;

@ExtendWith(MockitoExtension.class)
class ConceptSetFilterComponentAccessorR5_getValue_Test {

    /**
     * Shared (immutable) dependency of the class under test.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR R5 model object (test double).
     */
    private ConceptSetFilterComponent filter;

    /**
     * The instance under test.
     */
    private ConceptSetFilterComponentAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is stateless w.r.t. getValue(), so a single
        // shared test double is sufficient for all test cases.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a mocked ConceptSetFilterComponent wrapped by the accessor
        filter = mock(ConceptSetFilterComponent.class);
        accessor = new ConceptSetFilterComponentAccessorR5(cache, filter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the interaction records / release references of the per-test doubles
        reset(filter);
        filter = null;
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Builds an accessor around a <b>real</b> (non mocked) HAPI model instance.
     * Many scenarios require genuine HAPI semantics (e.g. {@code hasValue()} treating an
     * empty string as "not set"), therefore the shared cache is reused but a fresh accessor
     * is created per scenario.
     */
    private ConceptSetFilterComponentAccessorR5 accessorFor(final ConceptSetFilterComponent component) {
        return new ConceptSetFilterComponentAccessorR5(cache, component);
    }

    /**
     * Non-empty values for the TRUE branch.
     */
    static Stream<Arguments> provideNonEmptyValues() {
        return Stream.of(Arguments.of("concept-in-code-system"), Arguments.of("urn:oid:1.2.250.1.2389.1064"), Arguments.of("a"));
    }

    /**
     * Whitespace, control characters, markup and multi script values.
     */
    static Stream<Arguments> provideWhitespaceAndSpecialValues() {
        return // three spaces only - blank but NOT empty
        Stream.// three spaces only - blank but NOT empty
        of(// leading / trailing blanks must survive
        Arguments.of("   "), // embedded control characters
        Arguments.of("  concept-in-code-system  "), // XML/HTML metacharacters and quotes
        Arguments.of("line1\nline2\ttab"), // umlauts, check mark, variation selector and CJK
        Arguments.of("<a href=\"x\">&amp;</a>|'\""), Arguments.of("Pr\u00fcfstand\u2714\ufe0f\u65e5\u672c\u8a9e"));
    }

    /**
     * Numeric / boolean looking values that must stay textual.
     */
    static Stream<Arguments> provideTypeSensitiveValues() {
        return Stream.of(Arguments.of("123"), Arguments.of("true"));
    }

    @Test
    @DisplayName("getValue() returns an empty Optional if the wrapped component has no value")
    void test_GetValue_WithoutValue() {
        // GIVEN
        when(filter.hasValue()).thenReturn(false);
        // WHEN
        final Optional<String> result = accessor.getValue();
        // THEN
        assertNotNull(result, "The returned Optional must never be null.");
        assertTrue(result.isEmpty(), "The returned Optional must be empty.");
        verify(filter).hasValue();
        verify(filter, never()).getValue();
    }

    @Test
    @DisplayName("getValue() returns the value of the wrapped component if present")
    void test_GetValue_WithValue() {
        // GIVEN
        when(filter.hasValue()).thenReturn(true);
        when(filter.getValue()).thenReturn("Lorem ipsum");
        // WHEN
        final Optional<String> result = accessor.getValue();
        // THEN
        assertNotNull(result, "The returned Optional must never be null.");
        assertTrue(result.isPresent(), "The returned Optional must contain a value.");
        assertEquals("Lorem ipsum", result.get());
        verify(filter).hasValue();
        verify(filter).getValue();
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = { "", "code", "system-code", "Lorem ipsum dolor sit amet", "äöüß ßäöü", "  padded value  ", "1234567890" })
    @DisplayName("getValue() passes through arbitrary non-empty values unchanged")
    void test_GetValue_WithVariousValues(final String value) {
        // GIVEN
        when(filter.hasValue()).thenReturn(true);
        when(filter.getValue()).thenReturn(value);
        // WHEN
        final Optional<String> result = accessor.getValue();
        // THEN
        assertTrue(result.isPresent());
        assertEquals(value, result.get());
    }

    @Test
    @DisplayName("getValue() is idempotent and does not touch the accessor cache")
    void test_GetValue_IsIdempotentAndCacheUnused() {
        // GIVEN
        clearInvocations(cache);
        when(filter.hasValue()).thenReturn(true);
        when(filter.getValue()).thenReturn("dolor");
        // WHEN
        final Optional<String> first = accessor.getValue();
        final Optional<String> second = accessor.getValue();
        // THEN
        assertEquals(first, second);
        assertEquals(second, accessor.getValue());
        verifyNoInteractions(cache);
    }

    @ParameterizedTest(name = "[{index}] value = \"{0}\"")
    @MethodSource("provideNonEmptyValues")
    @DisplayName("getValue() wraps a present value of a real component in Optional.of(...)")
    void test_GetValue_RealComponentWithValue_ReturnsPresentOptional(final String value) {
        // GIVEN: a genuine HAPI component carrying the value under test
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent().setValue(value);
        final ConceptSetFilterComponentAccessorR5 sut = accessorFor(component);
        // WHEN
        final Optional<String> result = sut.getValue();
        // THEN: no exception, present Optional holding the exact value
        assertNotNull(result);
        assertTrue(result.isPresent(), "hasValue() is true, therefore the Optional must be present.");
        assertEquals(value, result.get());
        assertTrue(component.hasValue(), "sanity check: the model really reports a value");
    }

    @Test
    @DisplayName("getValue() returns only the most recently assigned value (no internal caching)")
    void test_GetValue_RealComponent_ReassignedValue_ReturnsLatestOnly() {
        // GIVEN
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setValue("first");
        component.setValue("second");
        final ConceptSetFilterComponentAccessorR5 sut = accessorFor(component);
        // WHEN
        final Optional<String> result = sut.getValue();
        // THEN
        assertEquals(Optional.of("second"), result);
    }

    @Test
    @DisplayName("getValue() returns Optional.empty() for a freshly created component")
    void test_GetValue_RealComponentWithoutValue_ReturnsEmptyOptional() {
        // GIVEN
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR5 sut = accessorFor(component);
        // WHEN
        final Optional<String> result = sut.getValue();
        // THEN
        assertFalse(result.isPresent());
        assertTrue(result.isEmpty());
        assertEquals(Optional.empty(), result);
        // reading the empty Optional must fail the standard way
        assertThrows(NoSuchElementException.class, result::get);
    }

    @Test
    @DisplayName("getValue() returns Optional.empty() when the value was set to an empty string")
    void test_GetValue_EmptyStringValue_ReturnsEmptyOptional() {
        // GIVEN: HAPI treats "" as "not set" -> hasValue() == false
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent().setValue("");
        final ConceptSetFilterComponentAccessorR5 sut = accessorFor(component);
        // WHEN
        final Optional<String> result = sut.getValue();
        // THEN
        assertFalse(component.hasValue(), "HAPI must report an empty primitive as 'not set'.");
        assertEquals(Optional.empty(), result);
    }

    @Test
    @DisplayName("getValue() ignores sibling elements (system/code/display) - only 'value' matters")
    void test_GetValue_SiblingElementsPopulatedWithoutValue_ReturnsEmptyOptional() {
        // GIVEN: a component carrying everything except the 'value' primitive
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setId("filter-1");
        component.addExtension(new Extension().setUrl("http://example.org#other").setValue(new StringType("ignored")));
        final ConceptSetFilterComponentAccessorR5 sut = accessorFor(component);
        // WHEN
        final Optional<String> result = sut.getValue();
        // THEN
        assertEquals(Optional.empty(), result);
    }

    @Test
    @DisplayName("getValue() returns Optional.empty() after the value has been cleared (null)")
    void test_GetValue_ValueClearedToNull_ReturnsEmptyOptional() {
        // GIVEN
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setValue("temp");
        component.setValue((String) null);
        final ConceptSetFilterComponentAccessorR5 sut = accessorFor(component);
        // WHEN
        final Optional<String> result = sut.getValue();
        // THEN: must degrade to Optional.empty(), never Optional.of(null)
        assertEquals(Optional.empty(), result);
    }

    @Test
    @DisplayName("getValue() is idempotent/stateless for populated and unpopulated filters")
    void test_GetValue_RepeatedCalls_AreIdempotent() {
        // GIVEN
        final ConceptSetFilterComponent populated = new ConceptSetFilterComponent().setValue("concept-in-code-system");
        final ConceptSetFilterComponent unpopulated = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR5 populatedAccessor = accessorFor(populated);
        final ConceptSetFilterComponentAccessorR5 emptyAccessor = accessorFor(unpopulated);
        // WHEN / THEN - TRUE branch
        assertEquals(Optional.of("concept-in-code-system"), populatedAccessor.getValue());
        assertEquals(Optional.of("concept-in-code-system"), populatedAccessor.getValue());
        assertEquals(populatedAccessor.getValue(), populatedAccessor.getValue());
        // WHEN / THEN - FALSE branch
        assertEquals(Optional.empty(), emptyAccessor.getValue());
        assertEquals(Optional.empty(), emptyAccessor.getValue());
        // the model itself is untouched by repeated reads
        assertTrue(populated.hasValue());
        assertEquals("concept-in-code-system", populated.getValue());
    }

    @Test
    @DisplayName("getValue() only consults the 'value' element - no interference with getOp()/getProperty()")
    void test_GetValue_OnlyConsultsValueElement_NoInterferenceWithOtherAccessors() {
        // GIVEN
        when(filter.hasValue()).thenReturn(true);
        when(filter.getValue()).thenReturn("concept-in-code-system");
        // WHEN
        final Optional<String> result = accessor.getValue();
        // THEN: exactly one hasValue() probe and one value read happened
        assertEquals(Optional.of("concept-in-code-system"), result);
        verify(filter).hasValue();
        verify(filter).getValue();
        verifyNoMoreInteractions(filter);
        // a second accessor over the very same model yields the same answer
        assertEquals(result, accessorFor(filter).getValue());
    }

    @ParameterizedTest(name = "[{index}] value = [{0}]")
    @MethodSource("provideWhitespaceAndSpecialValues")
    @DisplayName("getValue() transports whitespace, control characters, markup and Unicode verbatim")
    void test_GetValue_WhitespaceAndSpecialCharacters_PassedThroughVerbatim(final String value) {
        // GIVEN
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent().setValue(value);
        final ConceptSetFilterComponentAccessorR5 sut = accessorFor(component);
        // WHEN
        final Optional<String> result = sut.getValue();
        // THEN: byte-for-byte fidelity - no trimming, escaping, encoding or sanitising
        assertTrue(result.isPresent());
        assertEquals(value, result.get());
        assertEquals(value.length(), result.get().length());
    }

    @Test
    @DisplayName("getValue() passes very large values through completely (no truncation)")
    void test_GetValue_LargeValue_NotTruncated() {
        // GIVEN: 5000 x "ab" == 10000 characters
        final StringBuilder builder = new StringBuilder(10_000);
        for (int i = 0; i < 5000; i++) {
            builder.append("ab");
        }
        final String large = builder.toString();
        assertEquals(10_000, large.length());
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent().setValue(large);
        final ConceptSetFilterComponentAccessorR5 sut = accessorFor(component);
        // WHEN
        final Optional<String> result = sut.getValue();
        // THEN
        assertTrue(result.isPresent());
        assertEquals(10_000, result.get().length());
        assertEquals(large, result.get());
    }

    @ParameterizedTest(name = "[{index}] value = \"{0}\"")
    @MethodSource("provideTypeSensitiveValues")
    @DisplayName("getValue() keeps numeric/boolean looking values textual (Optional<String>)")
    void test_GetValue_TypeSensitiveLookingValues_RemainStrings(final String value) {
        // GIVEN
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent().setValue(value);
        final ConceptSetFilterComponentAccessorR5 sut = accessorFor(component);
        // WHEN
        final Optional<String> result = sut.getValue();
        // THEN
        assertTrue(result.isPresent());
        assertEquals(value, result.get());
        // generic type sanity: the Optional really carries a String
        final String unwrapped = result.get();
        assertEquals(value, unwrapped);
    }

    @Test
    @DisplayName("getValue() observes a FALSE -> TRUE transition on the same accessor instance")
    void test_GetValue_MutationAfterConstruction_FalseToTrueTransition() {
        // GIVEN
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR5 sut = accessorFor(component);
        // WHEN / THEN - before population
        assertEquals(Optional.empty(), sut.getValue());
        // WHEN the model is populated afterwards
        component.setValue("late-value");
        // THEN the SAME accessor immediately reports the new value
        assertEquals(Optional.of("late-value"), sut.getValue());
    }

    @Test
    @DisplayName("getValue() observes a TRUE -> FALSE transition and never caches the first result")
    void test_GetValue_MutationAfterConstruction_TrueToFalseTransition() {
        // GIVEN
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent().setValue("early");
        final ConceptSetFilterComponentAccessorR5 sut = accessorFor(component);
        // WHEN / THEN - before clearing
        assertEquals(Optional.of("early"), sut.getValue());
        // WHEN the value is cleared
        component.setValue("");
        // THEN
        assertEquals(Optional.empty(), sut.getValue());
    }

    @Test
    @DisplayName("getValue() returns empty even when inherited BackboneElement members are populated")
    void test_GetValue_InheritedMembersPopulatedWithoutValue_ReturnsEmptyOptional() {
        // GIVEN: id and an extension are set - 'value' is not
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setId("comp-1");
        component.addExtension(new Extension().setUrl("http://example.org#e").setValue(new StringType("meta")));
        final ConceptSetFilterComponentAccessorR5 sut = accessorFor(component);
        // WHEN
        final Optional<String> result = sut.getValue();
        // THEN
        assertEquals(Optional.empty(), result);
    }

    @Test
    @DisplayName("getValue() works on a deep copy and original/copy stay independent")
    void test_GetValue_CopiedComponent_IndependentResults() {
        // GIVEN
        final ConceptSetFilterComponent src = new ConceptSetFilterComponent().setValue("copied-value");
        final ConceptSetFilterComponent copy = (ConceptSetFilterComponent) src.copy();
        final ConceptSetFilterComponentAccessorR5 srcAccessor = accessorFor(src);
        final ConceptSetFilterComponentAccessorR5 copyAccessor = accessorFor(copy);
        // WHEN
        final Optional<String> fromSrc = srcAccessor.getValue();
        final Optional<String> fromCopy = copyAccessor.getValue();
        // THEN: equal results, independent objects
        assertEquals(Optional.of("copied-value"), fromSrc);
        assertEquals(fromSrc, fromCopy);
        assertNotSame(src, copy);
        // mutating the copy must not leak into the original
        copy.setValue("mutated-copy");
        assertEquals(Optional.of("copied-value"), srcAccessor.getValue());
        assertEquals(Optional.of("mutated-copy"), copyAccessor.getValue());
    }

    @Test
    @DisplayName("Structurally identical filters yield equal Optionals and equal accessors")
    void test_GetValue_StructurallyIdenticalFilters_EqualOptionalsAndEqualAccessors() {
        // GIVEN: two separately constructed but structurally identical components
        final ConceptSetFilterComponent first = new ConceptSetFilterComponent().setValue("same");
        final ConceptSetFilterComponent second = new ConceptSetFilterComponent().setValue("same");
        final ConceptSetFilterComponentAccessorR5 firstAccessor = accessorFor(first);
        final ConceptSetFilterComponentAccessorR5 secondAccessor = accessorFor(second);
        // WHEN
        final Optional<String> firstResult = firstAccessor.getValue();
        final Optional<String> secondResult = secondAccessor.getValue();
        // THEN: identical results ...
        assertEquals(Optional.of("same"), firstResult);
        assertEquals(firstResult, secondResult);
        assertEquals(firstResult.hashCode(), secondResult.hashCode());
        // ... and the generated equals/hashCode contract (@EqualsAndHashCode(callSuper = true))
        assertEquals(first, second, "HAPI models compare structurally");
        assertEquals(firstAccessor, secondAccessor);
        assertEquals(firstAccessor.hashCode(), secondAccessor.hashCode());
        // reflexive baseline of the identity contract
        assertEquals(firstAccessor, firstAccessor);
        assertEquals(firstAccessor.hashCode(), firstAccessor.hashCode());
    }

    @Test
    @DisplayName("getValue() fails fast with NullPointerException when no component is wrapped")
    void test_GetValue_NullFilter_FailsFastWithNullPointerException() {
        // GIVEN / WHEN / THEN: either the constructor or the dereference inside getValue()
        // must raise an NPE - a silent Optional.empty() or an IllegalStateException is forbidden.
        final Throwable throwable = assertThrows(NullPointerException.class, () -> {
            final ConceptSetFilterComponentAccessorR5 broken = new ConceptSetFilterComponentAccessorR5(cache, null);
            broken.getValue();
        });
        assertFalse(throwable instanceof IllegalStateException, "Must fail with NullPointerException, not IllegalStateException.");
    }

    @Test
    @DisplayName("getValue() is side-effect free and hands out an immutable Optional wrapper")
    void test_GetValue_IsSideEffectFreeAndReturnsImmutableResult() {
        // GIVEN
        final ConceptSetFilterComponent component = new ConceptSetFilterComponent().setValue("concept-in-code-system");
        final ConceptSetFilterComponentAccessorR5 sut = accessorFor(component);
        // WHEN
        final Optional<String> first = sut.getValue();
        final Optional<String> second = sut.getValue();
        // THEN: the model is unchanged ...
        assertTrue(component.hasValue());
        assertEquals("concept-in-code-system", component.getValue());
        // ... and each call produces an equal but independently created Optional
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotSame(first, second);
        // Optional exposes no mutator - the handed out value cannot be altered
        assertEquals("concept-in-code-system", first.orElseThrow());
        assertEquals(Optional.of("concept-in-code-system"), sut.getValue());
    }

    @Test
    @DisplayName("Concurrent reads on a populated filter always return the same value")
    void test_GetValue_ConcurrentReads_PopulatedFilter() {
        // GIVEN
        final ConceptSetFilterComponent shared = new ConceptSetFilterComponent().setValue("concept-in-code-system");
        final ConceptSetFilterComponentAccessorR5 sharedAccessor = accessorFor(shared);
        // WHEN 8 threads read concurrently
        final List<Optional<String>> results = IntStream.range(0, 8).parallel().mapToObj(i -> sharedAccessor.getValue()).collect(Collectors.toList());
        // THEN
        assertEquals(8, results.size());
        results.forEach(result -> {
            assertTrue(result.isPresent(), "Every thread must see a present Optional.");
            assertEquals("concept-in-code-system", result.get());
        });
    }

    @Test
    @DisplayName("Concurrent reads on an unpopulated filter always return Optional.empty()")
    void test_GetValue_ConcurrentReads_UnpopulatedFilter() {
        // GIVEN
        final ConceptSetFilterComponent shared = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR5 sharedAccessor = accessorFor(shared);
        // WHEN
        final List<Optional<String>> results = IntStream.range(0, 8).parallel().mapToObj(i -> sharedAccessor.getValue()).collect(Collectors.toList());
        // THEN
        assertEquals(8, results.size());
        results.forEach(result -> {
            assertNotNull(result);
            assertTrue(result.isEmpty(), "Every thread must observe stable empty-Optional semantics.");
        });
    }

    @Test
    @DisplayName("getValue() throws NPE when hasValue() is true but getValue() returns null")
    void test_GetValue_HasValueTrueButGetValueNull_ThrowsNullPointerException() {
        // GIVEN: a lying model - hasValue() == true, getValue() == null
        when(filter.hasValue()).thenReturn(true);
        when(filter.getValue()).thenReturn(null);
        // WHEN / THEN: the strict Optional.of(...) factory fails fast ...
        final NullPointerException error = assertThrows(NullPointerException.class, () -> accessor.getValue());
        // ... it must NOT degrade into Optional.empty() / Optional.ofNullable()
        assertNull(error.getMessage(), "Optional.of(null) raises an NPE without a custom message.");
        verify(filter).hasValue();
        verify(filter).getValue();
    }

    @Test
    @DisplayName("getValue() re-evaluates the condition per call - a later null causes an NPE")
    void test_GetValue_ModelFlipsFromValueToNull_SecondCallThrowsNullPointerException() {
        // GIVEN: first call sees a value, second call sees null
        when(filter.hasValue()).thenReturn(true);
        when(filter.getValue()).thenReturn("first").thenReturn(null);
        // WHEN / THEN: the first invocation succeeds ...
        final Optional<String> first = accessor.getValue();
        assertEquals(Optional.of("first"), first);
        // ... the second one blows up because nothing is cached/re-validated
        assertThrows(NullPointerException.class, () -> accessor.getValue());
        verify(filter, times(2)).hasValue();
        verify(filter, times(2)).getValue();
    }

    @Test
    @DisplayName("hasValue() is the sole decision input of getValue() (spy isolates the condition)")
    void test_GetValue_SpyWithForcedHasValue_HasValueIsSoleDecisionInput() {
        // GIVEN: a genuine component whose primitive is the empty string ...
        final ConceptSetFilterComponent emptyString = new ConceptSetFilterComponent().setValue("");
        final ConceptSetFilterComponent emptySpy = spy(emptyString);
        // force the TRUE branch
        doReturn(true).when(emptySpy).hasValue();
        // WHEN: the underlying primitive still yields "" (not null) ...
        final Optional<String> result = accessorFor(emptySpy).getValue();
        // THEN: the strict factory happily wraps it - no blank check, no trimming
        assertTrue(result.isPresent());
        assertEquals("", result.get());
        verify(emptySpy).hasValue();
        verify(emptySpy).getValue();
        // GIVEN: a component with an unset primitive, hasValue() forced to true
        final ConceptSetFilterComponent unset = new ConceptSetFilterComponent();
        final ConceptSetFilterComponent unsetSpy = spy(unset);
        doReturn(true).when(unsetSpy).hasValue();
        // WHEN / THEN: getValue() returns null -> Optional.of(null) fails with an NPE
        assertThrows(NullPointerException.class, () -> accessorFor(unsetSpy).getValue());
    }
}
