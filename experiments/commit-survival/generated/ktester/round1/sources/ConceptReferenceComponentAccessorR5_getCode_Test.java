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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;

@ExtendWith(MockitoExtension.class)
class ConceptReferenceComponentAccessorR5_getCode_Test {

    /**
     * Shared (static) dependency of the accessor under test.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR R5 object (external resource / dependency).
     */
    @Mock
    private ConceptReferenceComponent component;

    /**
     * The accessor instance under test.
     */
    private ConceptReferenceComponentAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a collaborator, therefore a mock is sufficient.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: build the accessor around the mocked wrapped element.
        accessor = new ConceptReferenceComponentAccessorR5(cache, component);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Creates a fresh accessor wrapping a <b>real</b> (unmocked) FHIR component.
     * Used whenever the test needs genuine HAPI model semantics instead of a stub.
     */
    private ConceptReferenceComponentAccessorR5 accessorWrapping(final ConceptReferenceComponent realComponent) {
        final ConceptReferenceComponentAccessorR5 realAccessor = new ConceptReferenceComponentAccessorR5(cache, realComponent);
        assertNotNull(realAccessor);
        return realAccessor;
    }

    /**
     * Small helper keeping the "must not throw" intent explicit.
     */
    private Optional<String> assertDoesNotThrowWrapper(final ConceptReferenceComponentAccessorR5 target) {
        return assertThrowsFree(target);
    }

    private Optional<String> assertThrowsFree(final ConceptReferenceComponentAccessorR5 target) {
        final Optional<String> result = org.junit.jupiter.api.Assertions.assertDoesNotThrow(() -> target.getCode());
        return result;
    }

    /**
     * Data provider with all special character variants under test.
     */
    private static Stream<String> specialCodes() {
        return // non-ASCII accented characters (no charset conversion / normalisation)
        Stream.// non-ASCII accented characters (no charset conversion / normalisation)
        of(// supplementary character encoded as a UTF-16 surrogate pair
        "cäöüß_ÄÖÜ", // embedded control characters (tab / newline)
        "code-\uD83D\uDE00", // multi segment coded value (system|code|version style)
        "tab\there\nline2", "http://example.org/cs|CODE|2020-01-01");
    }

    @Test
    void test_GetCode_WithoutValue() {
        // Given
        when(component.hasCode()).thenReturn(false);
        // When
        final Optional<String> code = accessor.getCode();
        // Then
        assertNotNull(code);
        assertTrue(code.isEmpty());
        assertEquals(Optional.empty(), code);
        verify(component).hasCode();
        verify(component, never()).getCode();
    }

    @Test
    void test_GetCode_WithValue() {
        // Given
        when(component.hasCode()).thenReturn(true);
        when(component.getCode()).thenReturn("Lorem ipsum");
        // When
        final Optional<String> code = accessor.getCode();
        // Then
        assertNotNull(code);
        assertTrue(code.isPresent());
        assertEquals("Lorem ipsum", code.get());
        verify(component).hasCode();
        verify(component).getCode();
    }

    @Test
    void test_GetCode_WithEmptyStringValue() {
        // Given
        when(component.hasCode()).thenReturn(true);
        when(component.getCode()).thenReturn("");
        // When
        final Optional<String> code = accessor.getCode();
        // Then
        assertNotNull(code);
        assertTrue(code.isPresent());
        assertEquals("", code.get());
        verify(component).hasCode();
        verify(component).getCode();
    }

    /**
     * Scenario 1 (parameterised): the wrapped component carries a code, therefore the accessor
     * must take the 'if' branch and return a present Optional carrying exactly that code.
     * Covers an OID style code, a plain code and a SNOMED style coded value.
     */
    @ParameterizedTest(name = "[{index}] code = \"{0}\"")
    @ValueSource(strings = { "urn:oid:1.2.3.4#codeA", "simple-code", "http://snomed.info/sct|1234567890" })
    void test_GetCode_PositiveBranch_ReturnsPresentOptionalWithExactValue(final String code) {
        // Given: a real component whose 'code' element is populated
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent().setCode(code);
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        // When
        final Optional<String> result = realAccessor.getCode();
        // Then: present Optional holding the unchanged value
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(code, result.get());
    }

    /**
     * Scenario 1 (interaction view): the positive branch queries the delegate exactly once per accessor.
     */
    @Test
    void test_GetCode_PositiveBranch_QueriesDelegateExactlyOnce() {
        // Given
        when(component.hasCode()).thenReturn(true);
        when(component.getCode()).thenReturn("urn:oid:1.2.3.4#codeA");
        // When
        final Optional<String> result = accessor.getCode();
        // Then
        assertTrue(result.isPresent());
        assertEquals("urn:oid:1.2.3.4#codeA", result.get());
        verify(component, times(1)).hasCode();
        verify(component, times(1)).getCode();
    }

    /**
     * Scenario 2a: component created without any code -> empty Optional, no exception.
     */
    @Test
    void test_GetCode_NegativeBranch_ComponentWithoutCode() {
        // Given
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        // When
        final Optional<String> result = realAccessor.getCode();
        // Then
        assertNotNull(result);
        assertFalse(result.isPresent());
        assertNull(result.orElse(null));
        assertEquals(Optional.empty(), result);
    }

    /**
     * Scenario 2b: sibling elements (display) are present while 'code' is absent -> still the negative branch.
     */
    @Test
    void test_GetCode_NegativeBranch_SiblingElementsPresentButNoCode() {
        // Given: a component carrying a display but no code at all
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent().setDisplay("Display only");
        assertTrue(realComponent.hasDisplay(), "sanity check: the sibling element really is present");
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        // When
        final Optional<String> result = realAccessor.getCode();
        // Then: hasCode() only reacts to the 'code' element
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    /**
     * Scenario 2c: explicitly clearing/nulling the code must be handled by the negative branch (no NPE).
     */
    @Test
    void test_GetCode_NegativeBranch_ExplicitlyClearedCode() {
        // Given: a component whose code element is set to null
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent().setCode((String) null);
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        // When / Then: no NullPointerException, an empty Optional is returned
        final Optional<String> result = assertDoesNotThrowWrapper(realAccessor);
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    /**
     * Scenario 3a: an empty-but-set code element still satisfies the presence check, so the positive
     * branch is executed and the empty string is wrapped. Because HAPI marks a truly empty primitive
     * as "not present", the delegate behaviour is stubbed here to isolate the accessor logic and to
     * document that <b>no blank-check filtering</b> is performed by the accessor.
     */
    @Test
    void test_GetCode_Boundary_EmptyStringIsWrappedWhenDelegateReportsPresence() {
        // Given: delegate reports that a (blank) code element exists
        when(component.hasCode()).thenReturn(true);
        when(component.getCode()).thenReturn("");
        // When
        final Optional<String> result = accessor.getCode();
        // Then: NOT Optional.empty() - the empty string is passed through untouched
        assertTrue(result.isPresent());
        assertEquals("", result.get());
        verify(component).hasCode();
        verify(component).getCode();
    }

    /**
     * Scenario 3b: whitespace-only codes are passed through untouched (no trimming).
     */
    @Test
    void test_GetCode_Boundary_WhitespaceOnlyCodeIsPreserved() {
        // Given
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent().setCode("   ");
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        // When
        final Optional<String> result = realAccessor.getCode();
        // Then: whitespace preserved, no trimming applied
        assertTrue(result.isPresent());
        assertEquals("   ", result.get());
        assertEquals("   ", realComponent.getCode());
    }

    /**
     * Scenario 4a: getCode() is stateless/idempotent and does not mutate the wrapped component.
     */
    @Test
    void test_GetCode_IsRepeatableAndDoesNotMutateTheWrappedComponent() {
        // Given
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent().setCode("code-1");
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        // When: two consecutive invocations
        final Optional<String> first = realAccessor.getCode();
        final Optional<String> second = realAccessor.getCode();
        // Then
        assertEquals(first, second);
        assertTrue(first.isPresent());
        assertEquals("code-1", first.get());
        assertEquals("code-1", realComponent.getCode(), "the wrapped component must stay untouched");
    }

    /**
     * Scenario 4b: reading the code does not influence the display accessor.
     */
    @Test
    void test_GetCode_DoesNotAffectTheDisplayAccessor() {
        // Given
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent().setCode("code-1");
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        // When
        final Optional<String> code = realAccessor.getCode();
        final Optional<String> display = realAccessor.getDisplay();
        // Then: each accessor evaluates its own presence check independently
        assertTrue(code.isPresent());
        assertEquals("code-1", code.get());
        assertFalse(display.isPresent());
        assertEquals(Optional.empty(), display);
    }

    /**
     * Scenario 4c: a null delegate is not guarded - a NullPointerException is the observable behaviour.
     */
    @Test
    void test_GetCode_NullDelegateCausesNullPointerException() {
        // When / Then: the NPE may surface at construction time or upon the first invocation
        assertThrows(NullPointerException.class, () -> {
            final ConceptReferenceComponentAccessorR5 nullDelegateAccessor = new ConceptReferenceComponentAccessorR5(cache, null);
            nullDelegateAccessor.getCode();
        });
    }

    /**
     * Scenario 5: every special/unicode/control character survives the Optional wrapper unchanged.
     */
    @ParameterizedTest
    @MethodSource("specialCodes")
    void test_GetCode_PassesSpecialCharactersThroughUnchanged(final String code) {
        // Given
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent().setCode(code);
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        // When
        final Optional<String> result = realAccessor.getCode();
        // Then: character-for-character identical, no encoding, splitting or escaping
        assertTrue(result.isPresent());
        assertEquals(code, result.get());
    }

    /**
     * Scenario 5 (surrogate pair detail): the supplementary character is neither split nor rejected.
     */
    @Test
    void test_GetCode_SupplementaryCharacterIsKeptIntact() {
        // Given: "code-" (5 chars) + one emoji represented by two UTF-16 units
        final String code = "code-\uD83D\uDE00";
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent().setCode(code);
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        // When
        final Optional<String> result = realAccessor.getCode();
        // Then
        assertTrue(result.isPresent());
        assertEquals(code, result.get());
        assertEquals(7, result.get().length(), "5 ASCII chars + 2 UTF-16 units of the surrogate pair");
        assertEquals(6, result.get().codePoints().count(), "5 ASCII code points + 1 supplementary code point");
    }

    /**
     * Scenario 6: minimal (length 1) and large (length 10000) values are forwarded verbatim.
     */
    @ParameterizedTest(name = "[{index}] code length = {0}")
    @ValueSource(ints = { 1, 10000 })
    void test_GetCode_ForwardsAnyLengthVerbatim(final int expectedLength) {
        // Given: single character or a large value built programmatically
        final String code = expectedLength == 1 ? "A" : IntStream.range(0, expectedLength).mapToObj(i -> "x").collect(Collectors.joining());
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent().setCode(code);
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        // When
        final Optional<String> result = realAccessor.getCode();
        // Then: no truncation, buffering or validation
        assertTrue(result.isPresent());
        assertEquals(expectedLength, result.get().length());
        assertEquals(code, result.get());
    }

    /**
     * Scenario 7a: populated -> cleared switches the accessor to the negative branch on the next call.
     */
    @Test
    void test_GetCode_ReEvaluatesAfterClearingTheCode() {
        // Given
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent().setCode("first");
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        // When / Then: first call sees the value ...
        assertEquals(Optional.of("first"), realAccessor.getCode());
        // ... and after clearing the code the negative branch is taken
        realComponent.setCode(null);
        assertEquals(Optional.empty(), realAccessor.getCode());
    }

    /**
     * Scenario 7b: updating the code is reflected immediately - no memoisation of the old value.
     */
    @Test
    void test_GetCode_ReEvaluatesAfterUpdatingTheCode() {
        // Given
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent().setCode("old");
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        assertEquals(Optional.of("old"), realAccessor.getCode());
        // When: the code element is replaced
        realComponent.setCode("new");
        // Then: the stale value is never returned again
        assertEquals(Optional.of("new"), realAccessor.getCode());
    }

    /**
     * Scenario 7c: reverse transition (empty -> present) proves the branch is recomputed per call.
     */
    @Test
    void test_GetCode_ReEvaluatesAfterSettingTheCodeLate() {
        // Given
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent();
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        assertEquals(Optional.empty(), realAccessor.getCode());
        // When: the code is set after the first (negative) evaluation
        realComponent.setCode("late");
        // Then
        assertEquals(Optional.of("late"), realAccessor.getCode());
    }

    /**
     * Scenario 8a: the override is visible through the interface type used by consumers.
     */
    @Test
    void test_GetCode_IsVisibleThroughTheInterfaceType() {
        // Given
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent().setCode("iface-code");
        final IConceptReferenceComponentAccessor interfaceAccessor = new ConceptReferenceComponentAccessorR5(cache, realComponent);
        // When
        final Optional<String> result = interfaceAccessor.getCode();
        // Then: identical to the concrete-class invocation
        assertEquals(Optional.of("iface-code"), result);
    }

    /**
     * Scenario 8b: the accessor exposes exactly the model's own code value.
     */
    @Test
    void test_GetCode_IsConsistentWithTheWrappedModel() {
        // Given
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent().setCode("delegate-check");
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        // When
        final Optional<String> result = realAccessor.getCode();
        // Then
        assertTrue(realComponent.hasCode());
        assertTrue(result.isPresent());
        assertEquals(realComponent.getCode(), result.get());
    }

    /**
     * Scenario 8c: value based semantics of two accessors wrapping equivalent components.
     */
    @Test
    void test_GetCode_AccessorsOfEquivalentComponentsBehaveIdentically() {
        // Given: two separate but equivalent components
        final ConceptReferenceComponent first = new ConceptReferenceComponent().setCode("same-code");
        final ConceptReferenceComponent second = new ConceptReferenceComponent().setCode("same-code");
        final ConceptReferenceComponentAccessorR5 firstAccessor = accessorWrapping(first);
        final ConceptReferenceComponentAccessorR5 secondAccessor = accessorWrapping(second);
        // When
        final Optional<String> firstResult = firstAccessor.getCode();
        final Optional<String> secondResult = secondAccessor.getCode();
        // Then: equal results ...
        assertEquals(firstResult, secondResult);
        assertEquals("same-code", firstResult.get());
        // ... and value based accessor semantics (@EqualsAndHashCode(callSuper = true))
        assertEquals(firstAccessor, secondAccessor);
        assertEquals(firstAccessor.hashCode(), secondAccessor.hashCode());
    }

    /**
     * Scenario 8d: works for a component taken out of an assembled structure rather than a fresh reference.
     */
    @Test
    void test_GetCode_WorksForComponentTakenOutOfAnAssembledStructure() {
        // Given: a component retrieved from a list modelling a parsed structure
        final List<ConceptReferenceComponent> components = new ArrayList<>();
        components.add(new ConceptReferenceComponent().setCode("parsed-code"));
        final ConceptReferenceComponent nestedComponent = components.get(0);
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(nestedComponent);
        // When
        final Optional<String> result = realAccessor.getCode();
        // Then
        assertEquals(Optional.of("parsed-code"), result);
    }

    /**
     * Scenario 9a: consumer side defaulting logic is bypassed because the value really is wrapped.
     */
    @Test
    void test_GetCode_OrElseUsesTheWrappedValue() {
        // Given
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent().setCode("fallback-test");
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        // When
        final Optional<String> result = realAccessor.getCode();
        // Then
        assertTrue(result.isPresent());
        assertEquals("fallback-test", result.orElse("DEFAULT"));
    }

    /**
     * Scenario 9b: the Optional supports transformation without side effects on the wrapped model.
     */
    @Test
    void test_GetCode_MapTransformsValueWithoutTouchingTheModel() {
        // Given
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent().setCode("upper-me");
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        // When
        final String transformed = realAccessor.getCode().map(String::toUpperCase).orElse("");
        // Then
        assertEquals("UPPER-ME", transformed);
        assertEquals("upper-me", realComponent.getCode(), "the wrapped model must remain unchanged");
    }

    /**
     * Scenario 9c: the original casing is preserved (no lower-casing / normalisation).
     */
    @Test
    void test_GetCode_PreservesOriginalCasing() {
        // Given
        final ConceptReferenceComponent realComponent = new ConceptReferenceComponent().setCode("case-Sensitivity");
        final ConceptReferenceComponentAccessorR5 realAccessor = accessorWrapping(realComponent);
        // When
        final Optional<String> result = realAccessor.getCode();
        // Then
        assertEquals(Optional.of("case-Sensitivity"), result);
    }
}
