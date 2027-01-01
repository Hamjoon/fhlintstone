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

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import java.lang.reflect.Constructor;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.stream.Stream;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.hl7.fhir.r5.model.Enumerations.PublicationStatus;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class ValueSetAccessorR5_getCompose_Test {

    /**
     * Shared (static) resources that are identical for every test case.
     */
    private static Class<IValueSetComposeComponentAccessor> composeAccessorType;

    /**
     * Mocked dependencies of the class under test.
     */
    @Mock
    private IAccessorCache cache;

    @Mock
    private ValueSet wrappedValueSet;

    @Mock
    private ValueSetComposeComponent wrappedCompose;

    @Mock
    private IValueSetComposeComponentAccessor wrappedComposeAccessor;

    /**
     * The object under test - rebuilt for every single test case.
     */
    private ValueSetAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Only type information is needed here, therefore nothing stateful is created.
        composeAccessorType = IValueSetComposeComponentAccessor.class;
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh accessor wrapping the mocked ValueSet
        accessor = new ValueSetAccessorR5(cache, wrappedValueSet);
        assertNotNull(accessor, "The accessor under test must be initialized.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the references so that no mock leaks into another test case.
        accessor = null;
        wrappedComposeAccessor = null;
        wrappedCompose = null;
        wrappedValueSet = null;
        cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        composeAccessorType = null;
    }

    /**
     * Builds a realistic {@link ValueSet} that carries a (populated) compose element.
     */
    private static ValueSet valueSetWithCompose() {
        ValueSet valueSet = new ValueSet().setStatus(PublicationStatus.ACTIVE).setName("vs").setUrl("http://example.org/ValueSet/vs");
        valueSet.setCompose(new ValueSetComposeComponent());
        return valueSet;
    }

    /**
     * Builds a realistic {@link ValueSet} that carries metadata but no compose element.
     */
    private static ValueSet valueSetWithoutCompose() {
        return new ValueSet().setStatus(PublicationStatus.ACTIVE).setName("vs").setUrl("http://example.org/ValueSet/vs");
    }

    /**
     * Fixture supplier for the "compose element absent" group.
     */
    static Stream<Arguments> valueSetsWithoutCompose() {
        ValueSet explicitlyNulled = valueSetWithCompose();
        explicitlyNulled.setCompose(null);
        return Stream.of(Arguments.of("metadata only, compose never set", valueSetWithoutCompose()), Arguments.of("compose explicitly set to null", explicitlyNulled), Arguments.of("completely bare ValueSet", new ValueSet()));
    }

    /**
     * Locates the two-argument constructor (cache, resource) of the class under test.
     */
    private static Constructor<?> resolveTwoArgConstructor() {
        return Arrays.stream(ValueSetAccessorR5.class.getDeclaredConstructors()).filter(candidate -> candidate.getParameterCount() == 2).findFirst().orElse(null);
    }

    /**
     * A ValueSet collaborator that reports a present compose element.
     */
    private ValueSet valueSetWithComposeCollaborator() {
        final ValueSet valueSet = mock(ValueSet.class);
        lenient().when(valueSet.hasCompose()).thenReturn(true);
        lenient().when(valueSet.getCompose()).thenReturn(wrappedCompose);
        return valueSet;
    }

    /**
     * A ValueSet collaborator that reports an absent compose element.
     */
    private ValueSet valueSetWithoutComposeCollaborator() {
        final ValueSet valueSet = mock(ValueSet.class);
        lenient().when(valueSet.hasCompose()).thenReturn(false);
        return valueSet;
    }

    @Test
    void test_GetCompose_WithoutValue() {
        // GIVEN: the wrapped ValueSet does not contain any compose element
        when(wrappedValueSet.hasCompose()).thenReturn(false);
        // WHEN: the focal method is invoked
        final Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        // THEN: an empty optional is returned and the cache is never queried
        assertNotNull(result, "The result must never be null.");
        assertTrue(result.isEmpty(), "The result must be empty if no compose exists.");
        verify(wrappedValueSet).hasCompose();
        verify(wrappedValueSet, never()).getCompose();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetCompose_WithValue() {
        // GIVEN: the wrapped ValueSet contains a compose element which can be wrapped
        when(wrappedValueSet.hasCompose()).thenReturn(true);
        when(wrappedValueSet.getCompose()).thenReturn(wrappedCompose);
        when(cache.getAccessor(wrappedCompose, composeAccessorType)).thenReturn(wrappedComposeAccessor);
        // WHEN: the focal method is invoked
        final Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        // THEN: the cached accessor is returned
        assertNotNull(result, "The result must never be null.");
        assertTrue(result.isPresent(), "The result must contain the compose accessor.");
        assertSame(wrappedComposeAccessor, result.get());
        verify(wrappedValueSet).hasCompose();
        verify(wrappedValueSet).getCompose();
        verify(cache).getAccessor(wrappedCompose, composeAccessorType);
    }

    @Test
    void test_GetCompose_CacheReturnsNull() {
        // GIVEN: the cache does not know how to wrap the compose element
        when(wrappedValueSet.hasCompose()).thenReturn(true);
        when(wrappedValueSet.getCompose()).thenReturn(wrappedCompose);
        when(cache.getAccessor(wrappedCompose, composeAccessorType)).thenReturn(null);
        // WHEN / THEN: the null delegate is rejected immediately instead of being degraded
        final NullPointerException thrown = assertThrows(NullPointerException.class, () -> {
            accessor.getCompose();
        }, "A null delegate must not be masked as an empty Optional.");
        assertNotNull(thrown);
        verify(cache).getAccessor(wrappedCompose, composeAccessorType);
    }

    @Test
    @DisplayName("True branch is taken independently of the internal composition of the compose element")
    void test_GetCompose_WithComplexComposeElement_ReturnsPresentOptional() {
        // GIVEN: a compose element holding several includes/excludes/filters.
        //        The focal method only inspects the *presence* of the element, therefore a
        //        deeply structured compose behaves exactly like a shallow one.
        final ValueSet valueSet = valueSetWithComposeCollaborator();
        when(cache.getAccessor(wrappedCompose, composeAccessorType)).thenReturn(wrappedComposeAccessor);
        final ValueSetAccessorR5 localAccessor = new ValueSetAccessorR5(cache, valueSet);
        // WHEN
        final Optional<IValueSetComposeComponentAccessor> result = localAccessor.getCompose();
        // THEN
        assertTrue(result.isPresent(), "Only the presence of the compose element matters.");
        assertSame(wrappedComposeAccessor, result.get());
    }

    @Test
    @DisplayName("Boundary: an instantiated but logically empty compose element still satisfies hasCompose()")
    void test_GetCompose_WithEmptyComposeElement_ReturnsPresentOptional() {
        // GIVEN: a ValueSet whose compose element is instantiated but holds no children
        final ValueSet valueSet = valueSetWithComposeCollaborator();
        when(cache.getAccessor(wrappedCompose, composeAccessorType)).thenReturn(wrappedComposeAccessor);
        final ValueSetAccessorR5 localAccessor = new ValueSetAccessorR5(cache, valueSet);
        // WHEN
        final Optional<IValueSetComposeComponentAccessor> result = localAccessor.getCompose();
        // THEN: the true branch is executed even though the compose holds no children
        assertTrue(result.isPresent(), "An empty compose element still produces a present Optional.");
        assertSame(wrappedComposeAccessor, result.get());
    }

    @Test
    @DisplayName("Collaboration: the very same compose instance and the accessor class are handed to the cache")
    void test_GetCompose_DelegatesToCacheWithCorrectArguments() {
        // GIVEN: a ValueSet collaborator so that the identity of the compose element can be verified
        final ValueSet valueSet = valueSetWithComposeCollaborator();
        when(cache.getAccessor(same(wrappedCompose), eq(composeAccessorType))).thenReturn(wrappedComposeAccessor);
        final ValueSetAccessorR5 localAccessor = new ValueSetAccessorR5(cache, valueSet);
        // WHEN
        final Optional<IValueSetComposeComponentAccessor> result = localAccessor.getCompose();
        // THEN: exactly one cache lookup with the delegate held by the accessor
        assertTrue(result.isPresent());
        verify(cache, times(1)).getAccessor(same(wrappedCompose), eq(composeAccessorType));
        verify(cache, times(1)).getAccessor(wrappedCompose, composeAccessorType);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("valueSetsWithoutCompose")
    @DisplayName("Else branch: a ValueSet without a compose element returns an empty Optional")
    void test_GetCompose_WithoutComposeElement_ReturnsEmptyOptional(String description, ValueSet valueSet) {
        // GIVEN: a ValueSet that carries no compose element (various flavours)
        assertFalse(valueSet.hasCompose(), "Precondition: '" + description + "' must not carry a compose element.");
        ValueSetAccessorR5 localAccessor = new ValueSetAccessorR5(cache, valueSet);
        // WHEN
        final Optional<IValueSetComposeComponentAccessor> result = localAccessor.getCompose();
        // THEN: graceful empty Optional, no cache lookup at all
        assertNotNull(result, "The result must never be null.");
        assertTrue(result.isEmpty(), "The result must be empty if no compose exists.");
        assertEquals(Optional.empty(), result);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("Idempotency: repeated invocations return the same present Optional and are side-effect free")
    void test_GetCompose_RepeatedInvocation_IsIdempotent() {
        // GIVEN
        when(wrappedValueSet.hasCompose()).thenReturn(true);
        when(wrappedValueSet.getCompose()).thenReturn(wrappedCompose);
        when(cache.getAccessor(wrappedCompose, composeAccessorType)).thenReturn(wrappedComposeAccessor);
        // WHEN: the focal method is invoked twice
        final Optional<IValueSetComposeComponentAccessor> first = accessor.getCompose();
        final Optional<IValueSetComposeComponentAccessor> second = accessor.getCompose();
        // THEN: stable results, no memoisation of the decision, no mutation of the wrapped resource
        assertTrue(first.isPresent());
        assertTrue(second.isPresent());
        assertEquals(first, second);
        assertSame(first.get(), second.get());
        verify(wrappedValueSet, times(2)).hasCompose();
        verify(wrappedValueSet, times(2)).getCompose();
        verify(cache, times(2)).getAccessor(wrappedCompose, composeAccessorType);
    }

    @Test
    @DisplayName("State transition: adding a compose element switches from empty to present Optional")
    void test_GetCompose_StateTransition_FromAbsentToPresent() {
        // GIVEN: a ValueSet that initially carries no compose element
        final ValueSet valueSet = mock(ValueSet.class);
        lenient().when(valueSet.hasCompose()).thenReturn(false, true);
        lenient().when(valueSet.getCompose()).thenReturn(wrappedCompose);
        final ValueSetAccessorR5 localAccessor = new ValueSetAccessorR5(cache, valueSet);
        // WHEN: first invocation - no compose yet
        final Optional<IValueSetComposeComponentAccessor> before = localAccessor.getCompose();
        assertTrue(before.isEmpty(), "Without a compose element the result must be empty.");
        verifyNoInteractions(cache);
        // GIVEN: the cache is able to wrap compose elements
        when(cache.getAccessor(same(wrappedCompose), eq(composeAccessorType))).thenReturn(wrappedComposeAccessor);
        // WHEN: second invocation - the condition is re-evaluated on every call
        final Optional<IValueSetComposeComponentAccessor> after = localAccessor.getCompose();
        // THEN
        assertTrue(after.isPresent(), "After adding the compose element the result must be present.");
        assertSame(wrappedComposeAccessor, after.get());
        verify(cache, times(1)).getAccessor(same(wrappedCompose), eq(composeAccessorType));
    }

    @Test
    @DisplayName("Reverse state transition: clearing the compose element switches back to an empty Optional")
    void test_GetCompose_StateTransition_FromPresentToAbsent() {
        // GIVEN: a ValueSet that initially carries a compose element
        final ValueSet valueSet = mock(ValueSet.class);
        lenient().when(valueSet.hasCompose()).thenReturn(true, false);
        lenient().when(valueSet.getCompose()).thenReturn(wrappedCompose);
        when(cache.getAccessor(same(wrappedCompose), eq(composeAccessorType))).thenReturn(wrappedComposeAccessor);
        final ValueSetAccessorR5 localAccessor = new ValueSetAccessorR5(cache, valueSet);
        // WHEN: first invocation - compose present
        final Optional<IValueSetComposeComponentAccessor> before = localAccessor.getCompose();
        assertTrue(before.isPresent());
        // WHEN: second invocation - the compose element has been removed again
        final Optional<IValueSetComposeComponentAccessor> after = localAccessor.getCompose();
        // THEN: the else branch becomes active
        assertTrue(after.isEmpty(), "After removing the compose element the result must be empty.");
        verify(cache, times(1)).getAccessor(same(wrappedCompose), eq(composeAccessorType));
    }

    @Test
    @DisplayName("Defensive: feeding a null ValueSet must fail predictably instead of masking the error")
    void test_GetCompose_AccessorBuiltWithNullValueSet_FailsPredictably() {
        // GIVEN / TRY: the constructor may reject the null resource outright
        final ValueSetAccessorR5 candidate;
        try {
            candidate = new ValueSetAccessorR5(cache, null);
        } catch (RuntimeException rejectionAtConstruction) {
            // Documented behaviour: the invalid object graph never comes into existence.
            assertInstanceOf(RuntimeException.class, rejectionAtConstruction);
            verifyNoInteractions(cache);
            return;
        }
        // WHEN the construction tolerated null, the focal method must blow up immediately
        assertThrows(NullPointerException.class, () -> {
            candidate.getCompose();
        }, "A null wrapped ValueSet must surface as an NPE, not as Optional.empty().");
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("Error propagation: a failing cache lookup is surfaced unchanged")
    void test_GetCompose_CacheLookupFails_ExceptionPropagates() {
        // GIVEN: the cache is broken and refuses to build an accessor
        final IllegalStateException cacheFailure = new IllegalStateException("broken cache");
        when(wrappedValueSet.hasCompose()).thenReturn(true);
        when(wrappedValueSet.getCompose()).thenReturn(wrappedCompose);
        when(cache.getAccessor(wrappedCompose, composeAccessorType)).thenThrow(cacheFailure);
        // WHEN / THEN: the exception leaves getCompose() untouched
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> {
            accessor.getCompose();
        });
        assertSame(cacheFailure, thrown, "The original cache failure must not be swallowed or re-wrapped.");
    }

    @Test
    @DisplayName("Contract: getCompose() never returns a null reference in either branch")
    void test_GetCompose_NeverReturnsNullReference() {
        // GIVEN: one accessor on the true branch, one on the else branch
        final ValueSet withCompose = valueSetWithComposeCollaborator();
        final ValueSet withoutCompose = valueSetWithoutComposeCollaborator();
        when(cache.getAccessor(wrappedCompose, composeAccessorType)).thenReturn(wrappedComposeAccessor);
        final ValueSetAccessorR5 withComposeAccessor = new ValueSetAccessorR5(cache, withCompose);
        final ValueSetAccessorR5 withoutComposeAccessor = new ValueSetAccessorR5(cache, withoutCompose);
        // WHEN
        final Optional<IValueSetComposeComponentAccessor> present = withComposeAccessor.getCompose();
        final Optional<IValueSetComposeComponentAccessor> empty = withoutComposeAccessor.getCompose();
        // THEN: the Optional contract holds so callers may chain safely
        assertNotNull(present, "The true branch must deliver a non-null Optional.");
        assertNotNull(empty, "The else branch must deliver a non-null Optional.");
        assertTrue(present.isPresent());
        assertTrue(empty.isEmpty());
        assertDoesNotThrow(() -> {
            empty.map(component -> component).orElse(null);
            present.flatMap(component -> Optional.of(component));
        });
    }

    @Test
    @DisplayName("Fail-fast: a null delegate from the cache surfaces as a NullPointerException")
    void test_GetCompose_CacheReturnsNull_ThrowsNullPointerException() {
        // GIVEN: the cache does not know how to wrap the compose element
        when(wrappedValueSet.hasCompose()).thenReturn(true);
        when(wrappedValueSet.getCompose()).thenReturn(wrappedCompose);
        when(cache.getAccessor(wrappedCompose, composeAccessorType)).thenReturn(null);
        // WHEN / THEN: Optional.of(null) fails fast instead of degrading to Optional.empty()
        assertThrows(NullPointerException.class, () -> {
            accessor.getCompose();
        }, "A null delegate must not be masked as an empty Optional.");
    }

    @Test
    @DisplayName("Type safety: a delegate of the wrong type triggers a ClassCastException")
    void test_GetCompose_CacheReturnsForeignType_ThrowsClassCastException() {
        // GIVEN: the cache hands back a completely unrelated accessor implementation
        final IValueSetAccessor wrongType = mock(IValueSetAccessor.class);
        when(wrappedValueSet.hasCompose()).thenReturn(true);
        when(wrappedValueSet.getCompose()).thenReturn(wrappedCompose);
        doReturn(wrongType).when(cache).getAccessor(any(ValueSetComposeComponent.class), eq(composeAccessorType));
        // WHEN / THEN: the compiler-inserted checkcast blows up at the call site
        assertThrows(ClassCastException.class, () -> {
            accessor.getCompose();
        }, "A wrongly typed delegate must not be returned as an Optional.");
    }

    @Test
    @DisplayName("A multi-interface delegate is accepted and returned unchanged")
    void test_GetCompose_CacheReturnsMultiInterfaceDelegate_ReturnsProxy() {
        // GIVEN: a proxy implementing both the requested and an unrelated accessor interface
        final IValueSetComposeComponentAccessor proxy = (IValueSetComposeComponentAccessor) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] { IValueSetComposeComponentAccessor.class, IValueSetAccessor.class }, (proxyInstance, method, arguments) -> null);
        when(wrappedValueSet.hasCompose()).thenReturn(true);
        when(wrappedValueSet.getCompose()).thenReturn(wrappedCompose);
        when(cache.getAccessor(wrappedCompose, composeAccessorType)).thenReturn(proxy);
        // WHEN
        final Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        // THEN: no additional type filtering is performed
        assertTrue(result.isPresent());
        assertSame(proxy, result.get());
        assertInstanceOf(IValueSetComposeComponentAccessor.class, result.get());
    }

    @Test
    @DisplayName("No memoisation: a cache producing fresh delegates yields fresh (non-identical) results")
    void test_GetCompose_CacheCreatesFreshAccessors_ReturnsDistinctInstances() {
        // GIVEN: every cache lookup creates a brand new accessor instance
        when(wrappedValueSet.hasCompose()).thenReturn(true);
        when(wrappedValueSet.getCompose()).thenReturn(wrappedCompose);
        when(cache.getAccessor(wrappedCompose, composeAccessorType)).thenAnswer(invocation -> mock(IValueSetComposeComponentAccessor.class));
        // WHEN: the focal method is invoked twice
        final Optional<IValueSetComposeComponentAccessor> first = accessor.getCompose();
        final Optional<IValueSetComposeComponentAccessor> second = accessor.getCompose();
        // THEN: both are present but not identical - the accessor does not cache the delegate
        assertTrue(first.isPresent());
        assertTrue(second.isPresent());
        assertNotSame(first.get(), second.get());
        verify(cache, times(2)).getAccessor(wrappedCompose, composeAccessorType);
    }

    @Test
    @DisplayName("Type guard: a structurally similar but semantically wrong resource is rejected")
    void test_Construction_WithForeignFhirResource_FailsFast() {
        // GIVEN: a CodeSystem - same FHIR family, wrong type for this specialised accessor
        final CodeSystem foreignResource = new CodeSystem().setStatus(PublicationStatus.ACTIVE).setUrl("http://example.org/CodeSystem/cs");
        final Constructor<?> constructor = resolveTwoArgConstructor();
        Assumptions.assumeTrue(constructor != null, "ValueSetAccessorR5 exposes no two-argument constructor; scenario skipped.");
        constructor.setAccessible(true);
        // WHEN / THEN: the statically typed constructor refuses the foreign FHIR resource
        assertThrows(Exception.class, () -> {
            constructor.newInstance(cache, foreignResource);
        }, "A foreign FHIR resource must never be accepted by the ValueSet accessor.");
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("Constructor boundary: a null resource can never build a usable object graph")
    void test_Construction_WithNullResource_IsRejected() {
        // WHEN: the accessor is fed a null resource
        // THEN: either the constructor complains or the focal method fails - never a silent success
        final ValueSetAccessorR5 candidate;
        try {
            candidate = new ValueSetAccessorR5(cache, null);
        } catch (RuntimeException rejectionAtConstruction) {
            assertNotNull(rejectionAtConstruction, "The construction boundary must complain loudly.");
            verifyNoInteractions(cache);
            return;
        }
        final Throwable failure = assertThrows(RuntimeException.class, () -> {
            candidate.getCompose();
        }, "A null resource must surface as a runtime failure instead of a silent success.");
        assertNotNull(failure);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("Missing collaborator on the true branch: a null cache causes an NPE")
    void test_GetCompose_MissingCache_WithComposeElement_ThrowsNullPointerException() {
        // GIVEN: a valid ValueSet with a compose element but no wired cache
        final ValueSet valueSet = mock(ValueSet.class);
        lenient().when(valueSet.hasCompose()).thenReturn(true);
        lenient().when(valueSet.getCompose()).thenReturn(wrappedCompose);
        final ValueSetAccessorR5 accessorWithoutCache = new ValueSetAccessorR5(null, valueSet);
        // WHEN / THEN: dereferencing the missing cache raises an NPE, not Optional.empty()
        assertThrows(NullPointerException.class, () -> {
            accessorWithoutCache.getCompose();
        }, "The true branch dereferences the cache and must fail loudly.");
    }

    @Test
    @DisplayName("Asymmetry between the branches: a missing cache is harmless on the else branch")
    void test_GetCompose_MissingCache_WithoutComposeElement_ReturnsEmptyOptional() {
        // GIVEN: a ValueSet without compose element and no wired cache
        final ValueSet valueSet = valueSetWithoutComposeCollaborator();
        final ValueSetAccessorR5 accessorWithoutCache = new ValueSetAccessorR5(null, valueSet);
        // WHEN
        final Optional<IValueSetComposeComponentAccessor> result = accessorWithoutCache.getCompose();
        // THEN: the else branch never touches the cache, therefore no exception occurs
        assertNotNull(result);
        assertTrue(result.isEmpty(), "The cache is only consulted inside the true branch.");
    }
}
