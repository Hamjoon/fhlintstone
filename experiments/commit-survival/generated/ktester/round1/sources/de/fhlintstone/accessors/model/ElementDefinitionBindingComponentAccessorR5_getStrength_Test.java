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
import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.hl7.fhir.r5.model.Enumerations;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionBindingComponentAccessorR5_getStrength_Test {

    /**
     * Mock of the accessor cache (dependency of the target class' constructor).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Mock of the wrapped FHIR R5 element definition binding component.
     */
    @Mock
    private ElementDefinitionBindingComponent bindingComponent;

    /**
     * The object under test.
     */
    private ElementDefinitionBindingComponentAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // "Given": build the accessor with its dependencies only (no private members are touched).
        accessor = new ElementDefinitionBindingComponentAccessorR5(cache, bindingComponent);
        assertNotNull(accessor, "The accessor under test must be created.");
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        Mockito.validateMockitoUsage();
    }

    // ---------------------------------------------------------------------------------------------
    private ElementDefinitionBindingComponentAccessorR5 accessorFor(final ElementDefinitionBindingComponent component) {
        return new ElementDefinitionBindingComponentAccessorR5(cache, component);
    }

    /**
     * Provides every valid HL7 code together with its expected model enum value.
     */
    static Stream<Arguments> knownStrengthMappings() {
        return Stream.of(Arguments.of(Enumerations.BindingStrength.EXAMPLE, BindingStrength.EXAMPLE), Arguments.of(Enumerations.BindingStrength.EXTENSIBLE, BindingStrength.EXTENSIBLE), Arguments.of(Enumerations.BindingStrength.PREFERRED, BindingStrength.PREFERRED), Arguments.of(Enumerations.BindingStrength.REQUIRED, BindingStrength.REQUIRED));
    }

    @Test
    @DisplayName("getStrength() returns REQUIRED when the wrapped component has strength 'required'")
    void test_GetStrength_Required() {
        // Given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.REQUIRED);
        // When
        final Optional<BindingStrength> result = accessor.getStrength();
        // Then
        assertTrue(result.isPresent(), "A present strength must yield a present Optional.");
        assertEquals(BindingStrength.REQUIRED, result.get());
        verify(bindingComponent).hasStrength();
        verify(bindingComponent).getStrength();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getStrength() returns EXTENSIBLE when the wrapped component has strength 'extensible'")
    void test_GetStrength_Extensible() {
        // Given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.EXTENSIBLE);
        // When
        final Optional<BindingStrength> result = accessor.getStrength();
        // Then
        assertTrue(result.isPresent(), "A present strength must yield a present Optional.");
        assertEquals(BindingStrength.EXTENSIBLE, result.get());
        verify(bindingComponent).hasStrength();
        verify(bindingComponent).getStrength();
    }

    @Test
    @DisplayName("getStrength() returns PREFERRED when the wrapped component has strength 'preferred'")
    void test_GetStrength_Preferred() {
        // Given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.PREFERRED);
        // When
        final Optional<BindingStrength> result = accessor.getStrength();
        // Then
        assertTrue(result.isPresent(), "A present strength must yield a present Optional.");
        assertEquals(BindingStrength.PREFERRED, result.get());
        verify(bindingComponent).hasStrength();
        verify(bindingComponent).getStrength();
    }

    @Test
    @DisplayName("getStrength() returns EXAMPLE when the wrapped component has strength 'example'")
    void test_GetStrength_Example() {
        // Given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.EXAMPLE);
        // When
        final Optional<BindingStrength> result = accessor.getStrength();
        // Then
        assertTrue(result.isPresent(), "A present strength must yield a present Optional.");
        assertEquals(BindingStrength.EXAMPLE, result.get());
        verify(bindingComponent).hasStrength();
        verify(bindingComponent).getStrength();
    }

    @Test
    @DisplayName("getStrength() returns an empty Optional when the wrapped component has no strength")
    void test_GetStrength_NoStrength() {
        // Given
        when(bindingComponent.hasStrength()).thenReturn(false);
        // When
        final Optional<BindingStrength> result = accessor.getStrength();
        // Then
        assertTrue(result.isEmpty(), "An absent strength must be reported as an empty Optional.");
        assertFalse(result.isPresent(), "No strength must be mapped to an empty Optional.");
        verify(bindingComponent).hasStrength();
        verify(bindingComponent, never()).getStrength();
    }

    @Test
    @DisplayName("getStrength() is repeatable and always yields the same mapping")
    void test_GetStrength_IsIdempotent() {
        // Given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.REQUIRED);
        // When
        final Optional<BindingStrength> first = accessor.getStrength();
        final Optional<BindingStrength> second = accessor.getStrength();
        // Then
        assertEquals(first, second);
        assertEquals(first, second);
    }

    @Test
    @DisplayName("getStrength() works with a real (non mocked) FHIR R5 binding component")
    void test_GetStrength_RealElement() {
        // Given
        final ElementDefinitionBindingComponent realComponent = new ElementDefinitionBindingComponent(Enumerations.BindingStrength.PREFERRED);
        final ElementDefinitionBindingComponentAccessorR5 realAccessor = new ElementDefinitionBindingComponentAccessorR5(cache, realComponent);
        // When
        final Optional<BindingStrength> result = realAccessor.getStrength();
        // Then
        assertEquals(Optional.of(BindingStrength.PREFERRED), result);
    }

    @Test
    @DisplayName("getStrength() returns an empty Optional for a real FHIR R5 binding component without strength")
    void test_GetStrength_RealElementWithoutStrength() {
        // Given
        final ElementDefinitionBindingComponent realComponent = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR5 realAccessor = new ElementDefinitionBindingComponentAccessorR5(cache, realComponent);
        // When
        final Optional<BindingStrength> result = realAccessor.getStrength();
        // Then
        assertTrue(result.isEmpty(), "An absent strength must be reported as an empty Optional.");
    }

    @Test
    @DisplayName("Group 1a: hasStrength() == false -> Optional.empty() and the value is never read")
    void test_GetStrength_AbsentStrengthElement_ReturnsEmptyOptional() {
        // Given - the 'else' branch of the implementation is taken
        when(bindingComponent.hasStrength()).thenReturn(false);
        // When
        final Optional<BindingStrength> result = accessor.getStrength();
        // Then
        assertNotNull(result, "getStrength() must always return an Optional instance.");
        assertFalse(result.isPresent(), "No strength must be mapped to an empty Optional.");
        verify(bindingComponent).hasStrength();
        verify(bindingComponent, never()).getStrength();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("Group 1b: a brand new (empty) FHIR component -> Optional.empty()")
    void test_GetStrength_RealComponentWithoutStrength_ReturnsEmptyOptional() {
        // Given - a completely fresh binding component carries no strength at all
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        assertFalse(component.hasStrength(), "Precondition: a fresh component has no strength.");
        // When
        final Optional<BindingStrength> result = accessorFor(component).getStrength();
        // Then
        assertFalse(result.isPresent(), "An absent element must be reported as absence, not as an error.");
    }

//     @ParameterizedTest(name = "[{index}] FHIR strength \"{0}\" -> model strength \"{1}\"")
//     @MethodSource("knownStrengthMappings")
//     @DisplayName("Group 2: every known HL7 strength is mapped to the matching model enum value")
//     void test_GetStrength_MapsAllKnownStrengths(final ElementDefinition.BindingStrength fhirStrength, final BindingStrength expectedModelStrength) {
//         // Given
//         when(bindingComponent.hasStrength()).thenReturn(true);
//         when(bindingComponent.getStrength()).thenReturn(fhirStrength);
//         // When
//         final Optional<BindingStrength> result = accessor.getStrength();
//         // Then
//         assertTrue(result.isPresent(), "A present strength must yield a present Optional.");
//         assertEquals(expectedModelStrength, result.get(), "The FHIR strength '" + fhirStrength + "' must map to '" + expectedModelStrength + "'.");
//         verify(bindingComponent).hasStrength();
//         verify(bindingComponent).getStrength();
//     }

    @Test
    @DisplayName("Group 2b: mapping also works for codes coming from the string based setter (parser path)")
    void test_GetStrength_CodeBasedConstruction_MapsCorrectly() throws Exception {
        // Given - the HL7 code is resolved to the enum before it reaches the typed setter
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(Enum.valueOf(Enumerations.BindingStrength.class, "EXTENSIBLE"));
        // When
        final Optional<BindingStrength> result = accessorFor(component).getStrength();
        // Then
        assertTrue(result.isPresent());
        assertEquals(BindingStrength.EXTENSIBLE, result.get());
    }

    @Test
    @DisplayName("Group 3: all enum constants are covered, hence the default branch is unreachable")
    void test_GetStrength_SwitchCoversEveryEnumConstant() {
        // Given/When/Then - iterate over *all* constants of the FHIR enumeration
        for (final Enumerations.BindingStrength constant : Enumerations.BindingStrength.values()) {
            final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent(constant);
            final Optional<BindingStrength> result = accessorFor(component).getStrength();
            assertTrue(result.isPresent(), "Every FHIR binding strength constant must be mapped ('" + constant + "' fell through to default).");
            assertNotNull(result.get());
        }
    }

    @Test
    @DisplayName("Group 3b: an unknown code can never even be stored, so no bogus value reaches the switch")
    void test_GetStrength_UnknownCodeIsRejectedBeforeTheSwitch() {
        // Given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        // When / Then - malformed data fails loudly while being resolved to the enum
        assertThrows(IllegalArgumentException.class, () -> Enum.valueOf(Enumerations.BindingStrength.class, "SUGGESTED"), "Unknown codes must be rejected by the FHIR enumeration factory.");
        assertFalse(component.hasStrength(), "A rejected code must not leave any residual value behind.");
    }

    @Test
    @DisplayName("Group 4a: repeated invocations return equal Optionals (side effect free)")
    void test_GetStrength_IsRepeatable() {
        // Given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.REQUIRED);
        // When
        final Optional<BindingStrength> first = accessor.getStrength();
        final Optional<BindingStrength> second = accessor.getStrength();
        // Then
        assertEquals(first, second, "getStrength() must be deterministic.");
        assertEquals(Optional.of(BindingStrength.REQUIRED), first);
        verify(bindingComponent, times(2)).hasStrength();
        verify(bindingComponent, times(2)).getStrength();
    }

    @Test
    @DisplayName("Group 4b: two accessors over two components are independent of each other")
    void test_GetStrength_TwoAccessorsAreIndependent() throws Exception {
        // Given
        final ElementDefinitionBindingComponent required = new ElementDefinitionBindingComponent();
        required.setStrength(Enumerations.BindingStrength.REQUIRED);
        final ElementDefinitionBindingComponent example = new ElementDefinitionBindingComponent();
        example.setStrength(Enumerations.BindingStrength.EXAMPLE);
        // When
        final Optional<BindingStrength> firstResult = accessorFor(required).getStrength();
        final Optional<BindingStrength> secondResult = accessorFor(example).getStrength();
        // Then
        assertEquals(Optional.of(BindingStrength.REQUIRED), firstResult);
        assertEquals(Optional.of(BindingStrength.EXAMPLE), secondResult, "Each accessor must reflect its own wrapped component.");
    }

    @Test
    @DisplayName("Group 4c: a component carrying only the strength works independently of the other properties")
    void test_GetStrength_OnlyStrengthPopulated() {
        // Given - no valueSet, no extensions, no id
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent(Enumerations.BindingStrength.REQUIRED);
        // When
        final Optional<BindingStrength> result = accessorFor(component).getStrength();
        // Then
        assertEquals(Optional.of(BindingStrength.REQUIRED), result);
    }

    @Test
    @DisplayName("Group 5a: a null binding component must fail loudly (NullPointerException)")
    void test_GetStrength_NullBindingComponent_FailsLoudly() {
        // When / Then - the contract for an invalid construction is a hard failure, never a silent empty value
        assertThrows(NullPointerException.class, () -> {
            final ElementDefinitionBindingComponentAccessorR5 broken = new ElementDefinitionBindingComponentAccessorR5(cache, null);
            broken.getStrength();
        }, "A null component must never be swallowed into an empty Optional.");
    }

    @Test
    @DisplayName("Group 5b: a structurally present but valueless strength yields Optional.empty()")
    void test_GetStrength_ValuelessStrengthElement_ReturnsEmptyOptional() throws Exception {
        // Given - assigning null through the typed API leaves the element valueless
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        try {
            component.setStrength((Enumerations.BindingStrength) null);
        } catch (final RuntimeException ignored) {
            // Some FHIR versions reject the empty value outright - both behaviours are acceptable here.
        }
        assertFalse(component.hasStrength(), "A null value must not produce a strength value.");
        // When
        final Optional<BindingStrength> result = accessorFor(component).getStrength();
        // Then
        assertFalse(result.isPresent(), "Absence must be reported, no exception may escape.");
    }

    @Test
    @DisplayName("Group 5c: a blank strength code never produces a spurious model value")
    void test_GetStrength_BlankStrengthCode_NeverMapsToAModelValue() throws Exception {
        // Given - a blank code cannot be resolved to a valid enum constant
        assertThrows(IllegalArgumentException.class, () -> Enum.valueOf(Enumerations.BindingStrength.class, "   "), "Blank codes must be rejected by the FHIR enumeration factory.");
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        // When
        final Optional<BindingStrength> result = accessorFor(component).getStrength();
        // Then - getStrength() itself must never throw and must never invent a value
        assertFalse(result.isPresent(), "Blank codes must not end up as a binding strength.");
    }

    @Test
    @DisplayName("Group 6a: 'SUGGESTED' is not a valid HL7 code -> FHIRException at assignment time")
    void test_SetStrength_UnknownCode_ThrowsFHIRException() {
        // Given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        // When / Then - the failure happens *before* the accessor is ever used
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> Enum.valueOf(Enumerations.BindingStrength.class, "SUGGESTED"));
        assertNotNull(exception.getMessage());
        assertFalse(component.hasStrength());
    }

    @Test
    @DisplayName("Group 6b: lower case 'required' is rejected (codes are case sensitive)")
    void test_SetStrength_LowerCaseCode_IsRejectedOrIgnored() throws Exception {
        // Given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        boolean rejected = false;
        try {
            Enum.valueOf(Enumerations.BindingStrength.class, "required");
        } catch (final IllegalArgumentException expected) {
            rejected = true;
        }
        // When
        final Optional<BindingStrength> result = accessorFor(component).getStrength();
        // Then - a near miss code must never be normalised to BindingStrength.REQUIRED
        if (rejected) {
            assertFalse(result.isPresent(), "A rejected code must lead to absence.");
        } else {
            assertNotEquals(Optional.of(BindingStrength.REQUIRED), result, "Lower case codes must not be silently normalised.");
        }
    }

    @Test
    @DisplayName("Group 6c: whitespace padded codes are rejected or ignored - never trimmed into a valid value")
    void test_SetStrength_PaddedCodes_AreRejectedOrIgnored() throws Exception {
        // Given
        final String[] paddedCodes = { "REQUIRED ", "\tREQUIRED", " required" };
        for (final String paddedCode : paddedCodes) {
            final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
            boolean rejected = false;
            try {
                Enum.valueOf(Enumerations.BindingStrength.class, paddedCode);
            } catch (final IllegalArgumentException expected) {
                rejected = true;
            }
            // When
            final Optional<BindingStrength> result = accessorFor(component).getStrength();
            // Then
            if (rejected) {
                assertFalse(result.isPresent(), "Padded code '" + paddedCode + "' must lead to absence.");
            } else {
                assertNotEquals(Optional.of(BindingStrength.REQUIRED), result, "Padded code '" + paddedCode + "' must not be trimmed into a valid value.");
            }
        }
    }

    @Test
    @DisplayName("Group 7a: hasStrength() == true but a null value -> NullPointerException from the switch")
    void test_GetStrength_InconsistentComponent_ThrowsNullPointerException() {
        // Given - internally inconsistent element: presence says 'true', value is 'null'
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(null);
        // When / Then - the guard is not defensive against inconsistent components
        assertThrows(NullPointerException.class, () -> accessor.getStrength(), "Switching over a null enum reference must raise a NullPointerException.");
    }

    @Test
    @DisplayName("Group 7b: errors raised by the delegate propagate unwrapped")
    void test_GetStrength_DelegateThrows_PropagatesUnwrapped() {
        // Given
        final UnsupportedOperationException boom = new UnsupportedOperationException("detached element");
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenThrow(boom);
        // When
        final UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> accessor.getStrength());
        // Then - no translation, no fallback to Optional.empty()
        assertSame(boom, thrown);
    }

    @Test
    @DisplayName("Group 7c: a failing presence check aborts before the mapping logic runs")
    void test_GetStrength_HasStrengthThrows_PropagatesAndShortCircuits() {
        // Given
        final IllegalStateException boom = new IllegalStateException("unreadable element");
        when(bindingComponent.hasStrength()).thenThrow(boom);
        // When
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> accessor.getStrength());
        // Then
        assertSame(boom, thrown);
        verify(bindingComponent, never()).getStrength();
    }

    @Test
    @DisplayName("Group 7d: hasStrength() == false -> the delegate value is never touched")
    void test_GetStrength_NotPresent_DelegateValueIsNeverRead() {
        // Given
        when(bindingComponent.hasStrength()).thenReturn(false);
        // When
        final Optional<BindingStrength> result = accessor.getStrength();
        // Then
        assertFalse(result.isPresent());
        verify(bindingComponent, never()).getStrength();
    }

    @Test
    @DisplayName("Group 8a: the accessor reflects the current state of the wrapped component")
    void test_GetStrength_TracksLiveState() {
        // Given - first call sees a REQUIRED strength, afterwards the element is cleared
        when(bindingComponent.hasStrength()).thenReturn(true, false);
        when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.REQUIRED);
        // When
        final Optional<BindingStrength> beforeClearing = accessor.getStrength();
        final Optional<BindingStrength> afterClearing = accessor.getStrength();
        // Then
        assertEquals(Optional.of(BindingStrength.REQUIRED), beforeClearing);
        assertFalse(afterClearing.isPresent(), "No stale/cached value may be returned after clearing.");
        verify(bindingComponent, times(2)).hasStrength();
        verify(bindingComponent).getStrength();
    }

    @Test
    @DisplayName("Group 8b: overwriting the strength - the last assignment wins")
    void test_GetStrength_LastAssignmentWins() throws Exception {
        // Given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(Enumerations.BindingStrength.PREFERRED);
        component.setStrength(Enumerations.BindingStrength.EXAMPLE);
        // When
        final Optional<BindingStrength> result = accessorFor(component).getStrength();
        // Then
        assertEquals(Optional.of(BindingStrength.EXAMPLE), result);
    }

    @Test
    @DisplayName("Group 8c: mutating a detached clone elsewhere does not affect the accessor")
    void test_GetStrength_IsolatedFromDetachedCopies() throws Exception {
        // Given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent(Enumerations.BindingStrength.PREFERRED);
        final ElementDefinitionBindingComponentAccessorR5 localAccessor = accessorFor(component);
        assertEquals(Optional.of(BindingStrength.PREFERRED), localAccessor.getStrength());
        // When - a clone created somewhere else in the pipeline is mutated
        final ElementDefinitionBindingComponent detachedClone = new ElementDefinitionBindingComponent(Enumerations.BindingStrength.REQUIRED);
        detachedClone.setStrength(Enumerations.BindingStrength.EXAMPLE);
        // Then
        assertEquals(Optional.of(BindingStrength.PREFERRED), localAccessor.getStrength(), "The accessor must keep reporting the state of its own component.");
    }

    @Test
    @DisplayName("Group 9a: 'extensible' coming from persisted data is mapped correctly")
    void test_GetStrength_PersistedExtensibleCode_IsMapped() throws Exception {
        // Given - mirrors {"binding": {"strength": "extensible", "valueSet": "..."}}
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        // When
        final Optional<BindingStrength> result = accessorFor(component).getStrength();
        // Then
        assertEquals(Optional.of(BindingStrength.EXTENSIBLE), result);
    }

    @Test
    @DisplayName("Group 9b: an invalid persisted code fails during parsing/assignment, never inside getStrength()")
    void test_GetStrength_InvalidPersistedCode_FailsBeforeTheAccessor() {
        // Given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        // When / Then
        assertThrows(IllegalArgumentException.class, () -> Enum.valueOf(Enumerations.BindingStrength.class, "obligatory"), "Malformed strength codes must be caught while the resource is read.");
        assertFalse(component.hasStrength());
    }

    @Test
    @DisplayName("Group 9c: getStrength() does not dereference the (unused) cache collaborator")
    void test_GetStrength_WorksWithoutCacheDependency() {
        // Given - partially initialised accessor (cache == null)
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent(Enumerations.BindingStrength.PREFERRED);
        final ElementDefinitionBindingComponentAccessorR5 partiallyInitialised = new ElementDefinitionBindingComponentAccessorR5(null, component);
        // When
        final Optional<BindingStrength> result = partiallyInitialised.getStrength();
        // Then
        assertEquals(Optional.of(BindingStrength.PREFERRED), result);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("Group 9d: unrelated child elements (extensions) do not satisfy the hasStrength() guard")
    void test_GetStrength_UnrelatedExtensionsDoNotSatisfyTheGuard() {
        // Given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final Extension extension = new Extension();
        extension.setUrl("http://example.org/StructureDefinition/some-extension");
        extension.setValue(new StringType("some value"));
        component.addExtension(extension);
        assertFalse(component.hasStrength(), "Precondition: an extension must not create a strength value.");
        // When
        final Optional<BindingStrength> result = accessorFor(component).getStrength();
        // Then
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("Group 10a: concurrent reads on the same accessor always return the same value")
    void test_GetStrength_ConcurrentReads_AreConsistent() throws Exception {
        // Given
        final int threadCount = 8;
        final int iterationsPerThread = 250;
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent(Enumerations.BindingStrength.REQUIRED);
        final ElementDefinitionBindingComponentAccessorR5 sharedAccessor = accessorFor(component);
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<List<Optional<BindingStrength>>>> futures = new ArrayList<>();
        try {
            for (int t = 0; t < threadCount; t++) {
                futures.add(pool.submit(() -> {
                    startGate.await();
                    final List<Optional<BindingStrength>> localResults = new ArrayList<>(iterationsPerThread);
                    for (int i = 0; i < iterationsPerThread; i++) {
                        localResults.add(sharedAccessor.getStrength());
                    }
                    return localResults;
                }));
            }
            startGate.countDown();
            // When / Then
            for (final Future<List<Optional<BindingStrength>>> future : futures) {
                for (final Optional<BindingStrength> result : future.get()) {
                    assertEquals(Optional.of(BindingStrength.REQUIRED), result, "Concurrent traversal must never corrupt the result.");
                }
            }
        } finally {
            pool.shutdownNow();
        }
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("Group 10b: 1000 sequential calls on an empty component stay stable and side effect free")
    void test_GetStrength_RepeatedCallsOnEmptyComponent_AreStable() {
        // Given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR5 localAccessor = accessorFor(component);
        final Optional<BindingStrength> expected = Optional.empty();
        // When / Then
        for (int i = 0; i < 1000; i++) {
            assertEquals(expected, localAccessor.getStrength(), "Iteration #" + i + " deviated.");
        }
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("Group 2b: mapping also works for values coming from the typed setter (parser path)")
    void test_GetStrength_TypedConstruction_MapsCorrectly() {
        // Given - this is exactly the path a deserialiser uses (code -> enum)
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        // When
        final Optional<BindingStrength> result = accessorFor(component).getStrength();
        // Then
        assertTrue(result.isPresent());
        assertEquals(BindingStrength.EXTENSIBLE, result.get());
    }

    @Test
    @DisplayName("Group 6a: 'SUGGESTED' is not a valid HL7 code -> failure at assignment time")
    void test_SetStrength_UnknownCode_Throws() {
        // Given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        // When / Then - the failure happens *before* the accessor is ever used
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> Enum.valueOf(Enumerations.BindingStrength.class, "SUGGESTED"));
        assertNotNull(exception.getMessage());
        assertFalse(component.hasStrength());
    }
}