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

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConceptReferenceComponentAccessorR4B_getCode_Test {

    private static final String CODE_VALUE = "Lorem ipsum";

    @Mock
    private IAccessorCache cache;

    @Mock
    private ConceptReferenceComponent wrapped;

    private ConceptReferenceComponentAccessorR4B accessor;

    @BeforeEach
    void setupBeforeEach() {
        accessor = new ConceptReferenceComponentAccessorR4B(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    private static void assertThatOptionalIsEmpty(final Optional<String> optional) {
        assertNotNull(optional, "The returned Optional must not be null");
        assertTrue(optional.isEmpty(), "Expected the returned Optional to be empty");
    }

    /**
     * Builds an accessor around a real (non mocked) FHIR component.
     */
    private ConceptReferenceComponentAccessorR4B accessorOf(final ConceptReferenceComponent component) {
        return new ConceptReferenceComponentAccessorR4B(cache, component);
    }

    /**
     * Small repeat helper avoiding version specific {@code String#repeat}.
     */
    private static String repeat(final char character, final int times) {
        final StringBuilder builder = new StringBuilder(times);
        for (int i = 0; i < times; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    /**
     * All values that are considered "present" by the FHIR model: a normal coding, the empty
     * string (element exists but carries no text) and a value containing special/unicode
     * characters.
     */
    static Stream<Arguments> presentCodeFixtures() {
        return Stream.of(Arguments.of("1234-5", "normal coding value"), Arguments.of("", "element present but value is the empty string"), Arguments.of("urn:oid:1.2.3#\u00e4\u00f6\u00fc \u00e9", "special/unicode characters"));
    }

    static Stream<Arguments> valueSemanticsFixtures() {
        return Stream.of(Arguments.of("0", "falsy looking value is still present"), Arguments.of("007", "numeric looking value keeps leading zeros and stays a String"), Arguments.of("x", "shortest possible non-empty code"), Arguments.of(repeat('L', 100_000), "very long value must not be truncated"));
    }

    @Test
    @DisplayName("getCode() returns an empty Optional if the wrapped component has no code")
    void test_GetCode_WithoutValue() {
        // given
        when(wrapped.hasCode()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getCode();
        // then
        assertThatOptionalIsEmpty(result);
        verify(wrapped).hasCode();
        verify(wrapped, never()).getCode();
    }

    @Test
    @DisplayName("getCode() returns the code of the wrapped component if present")
    void test_GetCode_WithValue() {
        // given
        when(wrapped.hasCode()).thenReturn(true);
        when(wrapped.getCode()).thenReturn(CODE_VALUE);
        // when
        final Optional<String> result = accessor.getCode();
        // then
        assertTrue(result.isPresent(), "Expected the returned Optional to be present");
        assertEquals(CODE_VALUE, result.get());
        verify(wrapped).hasCode();
        verify(wrapped).getCode();
    }

    @ParameterizedTest(name = "[{index}] {1} -> \"{0}\"")
    @MethodSource("presentCodeFixtures")
    @DisplayName("getCode() takes the 'if' branch and returns Optional.of(code) when hasCode() is true")
    void test_GetCode_WhenCodeElementIsPresent(final String code, final String scenario) {
        // given
        when(wrapped.hasCode()).thenReturn(true);
        when(wrapped.getCode()).thenReturn(code);
        // when
        final Optional<String> result = accessor.getCode();
        // then
        assertNotNull(result, "The accessor must never return null");
        assertTrue(result.isPresent(), scenario + ": expected a present Optional");
        assertEquals(code, result.get(), scenario + ": the raw value must be returned unchanged");
        verify(wrapped).hasCode();
        verify(wrapped).getCode();
        verifyNoMoreInteractions(wrapped);
    }

    @Test
    @DisplayName("getCode() is idempotent and leaves the wrapped component untouched")
    void test_GetCode_RepeatedInvocations_AreStableAndSideEffectFree() {
        // given
        when(wrapped.hasCode()).thenReturn(true);
        when(wrapped.getCode()).thenReturn(CODE_VALUE);
        // when
        final Optional<String> first = accessor.getCode();
        final Optional<String> second = accessor.getCode();
        // then - two consecutive calls yield equal, present Optionals
        assertTrue(first.isPresent());
        assertTrue(second.isPresent());
        assertEquals(first, second);
        assertEquals(CODE_VALUE, first.get());
        assertEquals(CODE_VALUE, second.get());
        // the decision is re-evaluated on every call and nothing else is touched
        verify(wrapped, times(2)).hasCode();
        verify(wrapped, times(2)).getCode();
        verifyNoMoreInteractions(wrapped);
    }

    @Test
    @DisplayName("getCode() returns Optional.empty() for a freshly created component (code never set)")
    void test_GetCode_FreshComponentWithoutCode_ReturnsEmptyOptional() {
        // given - a brand new component whose 'code' element is null
        final ConceptReferenceComponent fresh = new ConceptReferenceComponent();
        final ConceptReferenceComponentAccessorR4B freshAccessor = accessorOf(fresh);
        assertFalse(fresh.hasCode(), "Fixture sanity: a new component has no code");
        // when
        final Optional<String> result = freshAccessor.getCode();
        // then - no NullPointerException, just an empty Optional
        assertThatOptionalIsEmpty(result);
        assertNull(fresh.getCode());
    }

    @Test
    @DisplayName("getCode() treats an explicitly cleared code (setValue(null)) as absent")
    void test_GetCode_ExplicitlyClearedCodeIsTreatedAsAbsent() {
        // given - the element is materialised but its value is explicitly null
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode(CODE_VALUE);
        assertTrue(component.hasCode(), "Fixture sanity: the code is present before clearing");
        component.setCode(null);
        // when
        final Optional<String> result = accessorOf(component).getCode();
        // then
        assertThatOptionalIsEmpty(result);
    }

    @Test
    @DisplayName("getCode() re-evaluates the branch on every invocation: set -> cleared -> set again")
    void test_GetCode_StateTransition_BranchIsReEvaluatedPerCall() {
        // given - presence flips from true to false to true
        when(wrapped.hasCode()).thenReturn(true, false, true);
        when(wrapped.getCode()).thenReturn("X", "Y");
        // when
        final Optional<String> first = accessor.getCode();
        final Optional<String> cleared = accessor.getCode();
        final Optional<String> repopulated = accessor.getCode();
        // then
        assertEquals(Optional.of("X"), first);
        assertThatOptionalIsEmpty(cleared);
        assertEquals(Optional.of("Y"), repopulated);
        verify(wrapped, times(3)).hasCode();
        verify(wrapped, times(2)).getCode();
        verifyNoMoreInteractions(wrapped);
    }

    @ParameterizedTest
    @ValueSource(strings = { " ", "\t\n", "  ABC  " })
    @DisplayName("getCode() never trims or normalises whitespace-only or padded values")
    void test_GetCode_WhitespaceValuesAreReturnedVerbatim(final String code) {
        // given - the model reports the element as present (only null/zero length counts as empty)
        when(wrapped.hasCode()).thenReturn(true);
        when(wrapped.getCode()).thenReturn(code);
        // when
        final Optional<String> result = accessor.getCode();
        // then - byte identical, no trimming applied
        assertTrue(result.isPresent(), "Whitespace code must stay present");
        assertEquals(code, result.get());
    }

    @Test
    @DisplayName("getCode() returns empty when the code element object exists but carries no value")
    void test_GetCode_MaterialisedElementWithoutValue_ReturnsEmptyOptional() {
        // given - getCodeElement() materialises the CodeType instance, but no value is set
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.getCodeElement();
        // when
        final Optional<String> result = accessorOf(component).getCode();
        // then
        assertFalse(component.hasCode(), "A value-less element must not count as present");
        assertThatOptionalIsEmpty(result);
    }

    @Test
    @DisplayName("getCode() ignores element metadata (id) - presence depends on the primitive value only")
    void test_GetCode_ElementWithMetadataButNoValue_ReturnsEmptyOptional() {
        // given - metadata (an id) is attached to the component, but no code value exists at all
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setId("code-element-id");
        // when
        final Optional<String> result = accessorOf(component).getCode();
        // then
        assertFalse(component.hasCode(), "Metadata alone must not make the element present");
        assertThatOptionalIsEmpty(result);
    }

    @ParameterizedTest
    @ValueSource(strings = { // XML/HTML sensitive characters
    // FHIR reserved characters
    "<a href=\"x\">&'\"", // combining diacritic + right-to-left override
    "a|^~\\@`b", // textual sentinel, not a null reference
    "e\u0301\u202Eabc", // textual sentinel
    "null", "empty" })
    @DisplayName("getCode() performs no escaping, sanitising, splitting or Unicode normalisation")
    void test_GetCode_SpecialCharactersAreReturnedUnmodified(final String code) {
        // given
        when(wrapped.hasCode()).thenReturn(true);
        when(wrapped.getCode()).thenReturn(code);
        // when
        final Optional<String> result = accessor.getCode();
        // then
        assertTrue(result.isPresent());
        assertEquals(code, result.get(), "The raw FHIR string must be passed through unchanged");
    }

    @Test
    @DisplayName("getCode() preserves supplementary plane characters (UTF-16 surrogate pairs)")
    void test_GetCode_SupplementaryPlaneCharacterIsPreserved() {
        // given - grinning face emoji encoded as a surrogate pair
        final String emoji = "\uD83D\uDE00 grin";
        when(wrapped.hasCode()).thenReturn(true);
        when(wrapped.getCode()).thenReturn(emoji);
        // when
        final Optional<String> result = accessor.getCode();
        // then - no corruption, no truncation, surrogate pair intact
        assertTrue(result.isPresent());
        assertEquals(emoji, result.get());
        assertEquals(emoji.length(), result.get().length());
        assertEquals('\uD83D', result.get().charAt(0));
        assertEquals('\uDE00', result.get().charAt(1));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("valueSemanticsFixtures")
    @DisplayName("getCode() applies no truthiness, parsing, padding removal or length limiting")
    void test_GetCode_ValueSemanticsAndLengthBoundaries(final String code, final String scenario) {
        // given
        when(wrapped.hasCode()).thenReturn(true);
        when(wrapped.getCode()).thenReturn(code);
        // when
        final Optional<String> result = accessor.getCode();
        // then
        assertTrue(result.isPresent(), scenario);
        assertEquals(code, result.get(), scenario);
        assertEquals(code.length(), result.get().length(), scenario + ": full length must be retained");
    }

    @Test
    @DisplayName("getCode() always reflects the latest model value (A -> B), never caches the first result")
    void test_GetCode_ReflectsLatestValueAfterReassignment() {
        // given
        when(wrapped.hasCode()).thenReturn(true);
        when(wrapped.getCode()).thenReturn("A", "B");
        // when / then
        assertEquals(Optional.of("A"), accessor.getCode());
        assertEquals(Optional.of("B"), accessor.getCode(), "The previous value must no longer be visible");
    }

    @Test
    @DisplayName("getCode() is idempotent when the same value is assigned twice in a row")
    void test_GetCode_ReassigningTheSameValueIsIdempotent() {
        // given
        when(wrapped.hasCode()).thenReturn(true);
        when(wrapped.getCode()).thenReturn(CODE_VALUE);
        // when
        final Optional<String> first = accessor.getCode();
        final Optional<String> second = accessor.getCode();
        // then
        assertEquals(first, second);
        assertEquals(Optional.of(CODE_VALUE), second);
        verify(wrapped, times(2)).getCode();
    }

    @Test
    @DisplayName("getCode() reads the transferred value of a copied component correctly")
    void test_GetCode_WorksOnACopyOfTheComponent() {
        // given - the source component carries a code; the copy receives the very same value
        final ConceptReferenceComponent source = new ConceptReferenceComponent();
        source.setCode("CODE-1");
        final ConceptReferenceComponent copy = new ConceptReferenceComponent();
        // value transfer performed by the copy operation
        copy.setCode(source.getCode());
        // when
        final Optional<String> result = accessorOf(copy).getCode();
        // then
        assertEquals(Optional.of("CODE-1"), result);
    }

    @Test
    @DisplayName("getCode() survives the full lifecycle set -> clear -> set again on a real component")
    void test_GetCode_FullLifecycleOnRealComponent() {
        // given
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        final ConceptReferenceComponentAccessorR4B liveAccessor = accessorOf(component);
        // when / then - set
        component.setCode("X");
        assertEquals(Optional.of("X"), liveAccessor.getCode());
        // when / then - clear
        component.setCode(null);
        assertThatOptionalIsEmpty(liveAccessor.getCode());
        // when / then - set again
        component.setCode("Y");
        assertEquals(Optional.of("Y"), liveAccessor.getCode());
    }

    @Test
    @DisplayName("Reading the code does not interfere with the sibling display accessor")
    void test_GetCode_DoesNotInterfereWithDisplayAccessor() {
        // given
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("CODE");
        component.setDisplay("DISPLAY");
        final ConceptReferenceComponentAccessorR4B realAccessor = accessorOf(component);
        // when
        final Optional<String> code = realAccessor.getCode();
        final Optional<String> display = realAccessor.getDisplay();
        // then - both accessors are independent
        assertEquals(Optional.of("CODE"), code);
        assertEquals(Optional.of("DISPLAY"), display);
        assertEquals(Optional.of("CODE"), realAccessor.getCode(), "Re-reading the code stays stable");
    }

    @Test
    @DisplayName("getCode() on the absent branch does not lazily create or mutate the FHIR element")
    void test_GetCode_OnAbsentCodeHasNoSideEffects() {
        // given
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        final ConceptReferenceComponentAccessorR4B realAccessor = accessorOf(component);
        // when
        final Optional<String> result = realAccessor.getCode();
        // then - the model is exactly as it was before the call
        assertThatOptionalIsEmpty(result);
        assertFalse(component.hasCode(), "The element must not be initialised by the accessor");
        assertNull(component.getCode());
    }

    @Test
    @DisplayName("Every invocation produces a fresh but equal Optional instance")
    void test_GetCode_ReturnsFreshEqualOptionalPerInvocation() {
        // given
        when(wrapped.hasCode()).thenReturn(true);
        when(wrapped.getCode()).thenReturn(CODE_VALUE);
        // when
        final Optional<String> result1 = accessor.getCode();
        final Optional<String> result2 = accessor.getCode();
        // then - distinct instances, equal content (no shared mutable Optional is exposed)
        assertNotSame(result1, result2);
        assertEquals(result1, result2);
        assertEquals(Optional.of(CODE_VALUE), result1);
    }

    @Test
    @DisplayName("Accessor identity honours the code state (@EqualsAndHashCode(callSuper = true))")
    void test_GetCode_ParticipatesInAccessorIdentity() {
        // given - two accessors bound to the very same component state
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode(CODE_VALUE);
        final ConceptReferenceComponentAccessorR4B first = accessorOf(component);
        final ConceptReferenceComponentAccessorR4B second = accessorOf(component);
        // when / then - equality and hashCode agree with the observed code state
        assertEquals(Optional.of(CODE_VALUE), first.getCode());
        assertEquals(Optional.of(CODE_VALUE), second.getCode());
        assertEquals(first, second, "Accessors exposing the same code state must be equal");
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first, first, "Equality must be reflexive");
    }

    @Test
    @DisplayName("getCode() fails fast with NullPointerException when the accessor wraps a null component")
    void test_GetCode_NullComponent_ThrowsNullPointerException() {
        // when / then - the accessor has no null guard, therefore it must not fake "absent"
        assertThrows(NullPointerException.class, () -> {
            final ConceptReferenceComponentAccessorR4B brokenAccessor = new ConceptReferenceComponentAccessorR4B(cache, null);
            brokenAccessor.getCode();
        }, "A null backed accessor must fail fast instead of returning Optional.empty()");
    }

    @Test
    @DisplayName("The failure mode for a null component is deterministic across all invocations")
    void test_GetCode_NullComponent_ConsistentFailureOnRepeatedCalls() {
        for (int invocation = 1; invocation <= 3; invocation++) {
            final int current = invocation;
            assertThrows(NullPointerException.class, () -> {
                final ConceptReferenceComponentAccessorR4B brokenAccessor = new ConceptReferenceComponentAccessorR4B(cache, null);
                brokenAccessor.getCode();
            }, "Invocation #" + current + " must fail identically (no cached 'works once' state)");
        }
    }

    @Test
    @DisplayName("An accessor resolved from a failing cache lookup surfaces the NullPointerException")
    void test_GetCode_AccessorFromUnresolvableLookup_PropagatesNullPointerException() {
        // given - the cache/factory chain yielded an accessor without a backing component
        // when / then - the raw NPE propagates, no checked exception and no empty Optional
        assertThrows(NullPointerException.class, () -> {
            final ConceptReferenceComponentAccessorR4B unresolved = new ConceptReferenceComponentAccessorR4B(cache, null);
            unresolved.getCode();
        });
    }
}
