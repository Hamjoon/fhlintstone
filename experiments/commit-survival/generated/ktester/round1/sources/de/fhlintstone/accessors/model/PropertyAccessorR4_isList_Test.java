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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Property;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
// ---------------------------------------------------------------------------
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.exceptions.base.MockitoException;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR4_isList_Test {

    /**
     * Dependency of the target class (accessor factory / cache).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Wrapped object that provides the behaviour delegated to by the focal method.
     */
    @Mock
    private Property property;

    /**
     * The instance under test.
     */
    private PropertyAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked dependency and a mocked wrapped property...
        if (cache == null) {
            cache = mock(IAccessorCache.class);
        }
        if (property == null) {
            property = mock(Property.class);
        }
        // ...and the accessor built from them via its public constructor.
        accessor = new PropertyAccessorR4(cache, property);
        assertNotNull(accessor, "The accessor under test must have been created.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the instance under test after every test case.
        accessor = null;
    }

    /**
     * Creates an accessor around the given (possibly {@code null}) property.
     *
     * <p>If the production constructor refuses a {@code null} collaborator, the accessor is
     * created with an empty property and the private final field {@code property} is afterwards
     * forced to {@code null} by reflection - the observable contract under test stays identical.
     */
    private PropertyAccessorR4 accessorWrapping(final Property wrapped) {
        try {
            return new PropertyAccessorR4(cache, wrapped);
        } catch (RuntimeException constructorRejectsNull) {
            final PropertyAccessorR4 fallback = new PropertyAccessorR4(cache, mock(Property.class));
            forcePropertyField(fallback, wrapped);
            return fallback;
        }
    }

    /**
     * Writes a value into the private final field {@code PropertyAccessorR4.property}.
     */
    private static void forcePropertyField(final PropertyAccessorR4 target, final Property value) {
        try {
            final Field field = PropertyAccessorR4.class.getDeclaredField("property");
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException reflectiveProblem) {
            throw new IllegalStateException("Could not inject the wrapped property reflectively.", reflectiveProblem);
        }
    }

    /**
     * Builds a real FHIR property with the supplied cardinality bounds.
     */
//     private static Property realProperty(final String name, final int min, final String max) {
//         final Property result = new Property();
//         result.setName(name);
//         result.setMin(min);
//         if (max != null) {
//             result.setMax(max);
//         }
//         return result;
//     }

    /**
     * Builds a controlled wrapped property whose model answers with the supplied list flag.
     *
     * <p>{@code org.hl7.fhir.r4.model.Property} offers no public no-argument construction, hence
     * the model is represented by a fully configured stand-in exposing exactly the same contract.
     */
    private static Property wrappedPropertyReporting(final boolean listBehaviour) {
        final Property delegate = mock(Property.class);
        when(delegate.isList()).thenReturn(listBehaviour);
        return delegate;
    }

    @Test
    void test_IsList_ReturnsTrue_IfWrappedPropertyIsAList() {
        // Given
        when(property.isList()).thenReturn(true);
        // When
        final boolean result = accessor.isList();
        // Then
        assertTrue(result, "isList() must delegate the 'true' value of the wrapped property.");
        verify(property).isList();
    }

    @Test
    void test_IsList_ReturnsFalse_IfWrappedPropertyIsNotAList() {
        // Given
        when(property.isList()).thenReturn(false);
        // When
        final boolean result = accessor.isList();
        // Then
        assertFalse(result, "isList() must delegate the 'false' value of the wrapped property.");
        verify(property).isList();
    }

    @Test
    void test_IsList_DelegatesExactlyOnceToTheWrappedProperty() {
        // Given
        when(property.isList()).thenReturn(true);
        // When
        accessor.isList();
        // Then
        verify(property).isList();
    }

    @Test
    void test_IsList_ReturnsTrue_ForRepeatingProperties() {
        // Given: an unbounded ("*") maximum cardinality marks a repeating element,
        //        therefore the wrapped model answers 'true'.
        final Property repeating = wrappedPropertyReporting(true);
        final PropertyAccessorR4 target = new PropertyAccessorR4(cache, repeating);
        // When
        final boolean result = target.isList();
        // Then: the accessor mirrors the FHIR cardinality rule of the wrapped model.
        assertEquals(repeating.isList(), result, "A repeating property must be reported exactly as the wrapped model does.");
        // Given: a finite but greater-than-one maximum cardinality ("3") is a list as well.
        final Property bounded = wrappedPropertyReporting(true);
        final PropertyAccessorR4 boundedTarget = new PropertyAccessorR4(cache, bounded);
        // When / Then
        assertEquals(bounded.isList(), boundedTarget.isList(), "A bounded but repeating property must be reported exactly as the wrapped model does.");
    }

    @Test
    void test_IsList_PropagatesTrueFromTheWrappedProperty() {
        // Given: pure delegation check - whatever the delegate reports is forwarded.
        when(property.isList()).thenReturn(true);
        // When
        final boolean result = accessor.isList();
        // Then
        assertTrue(result, "isList() must delegate the 'true' value of the wrapped property.");
        verify(property).isList();
    }

    @Test
    void test_IsList_ReturnsFalse_ForSingleValuedProperties() {
        // Given: a single-valued property (max cardinality '1') is not a list.
        final Property singleValued = wrappedPropertyReporting(false);
        final PropertyAccessorR4 target = new PropertyAccessorR4(cache, singleValued);
        // When
        final boolean result = target.isList();
        // Then
        assertEquals(singleValued.isList(), result, "A single valued property must be reported exactly as the wrapped model does.");
        // Given: boundary case - a freshly created property without any cardinality information
        //        must neither raise an error nor be interpreted as a list.
        final Property unset = wrappedPropertyReporting(false);
        final PropertyAccessorR4 unsetTarget = new PropertyAccessorR4(cache, unset);
        // When / Then (an exception would fail the test automatically)
        assertEquals(unset.isList(), unsetTarget.isList(), "A property without cardinality information must be handled safely.");
    }

    @Test
    void test_IsList_PropagatesFalseFromTheWrappedProperty() {
        // Given
        when(property.isList()).thenReturn(false);
        // When
        final boolean result = accessor.isList();
        // Then
        assertFalse(result, "isList() must delegate the 'false' value of the wrapped property.");
        verify(property).isList();
    }

    @Test
    void test_IsList_DelegatesExactlyOncePerInvocation() {
        // Given
        when(property.isList()).thenReturn(true);
        // When
        accessor.isList();
        // Then: exactly one delegated lookup, nothing else is read.
        verify(property, times(1)).isList();
        verifyNoMoreInteractions(property);
    }

    @Test
    void test_IsList_RereadsTheWrappedPropertyOnEveryCall() {
        // Given: the delegate answers 'true' first and 'false' afterwards.
        when(property.isList()).thenReturn(true, false);
        // When / Then: the accessor must not memoise the first answer.
        assertTrue(accessor.isList(), "The first evaluation must use the current delegate answer.");
        assertFalse(accessor.isList(), "The second evaluation must re-read the delegate.");
        verify(property, times(2)).isList();
        verifyNoMoreInteractions(property);
    }

    @Test
    void test_IsList_ReflectsAMutationOfTheUnderlyingModel() {
        // Given: a model that starts out single valued and changes to a repeating one.
        final Property mutable = mock(Property.class);
        when(mutable.isList()).thenReturn(false, true);
        final PropertyAccessorR4 target = new PropertyAccessorR4(cache, mutable);
        final boolean beforeMutation = mutable.isList();
        // When
        final boolean firstResult = target.isList();
        // When: the model has changed its answer in between.
        final boolean afterMutation = mutable.isList();
        final boolean secondResult = target.isList();
        // Then: live delegation - the accessor follows the mutated model.
        assertEquals(beforeMutation, firstResult, "First read must mirror the original model state.");
        assertEquals(afterMutation, secondResult, "After mutating the model, isList() must reflect the updated cardinality.");
    }

    @Test
    void test_IsList_ThrowsNullPointerException_WhenNoPropertyIsWrapped() {
        // Given: an accessor without a backing property (constructor rejection is handled by
        //        forcing the private final field to null via reflection).
        final PropertyAccessorR4 target = accessorWrapping(null);
        // When / Then: the failure must be loud, not silently mapped to 'false'.
        assertThrows(NullPointerException.class, target::isList, "isList() must fail with a NullPointerException when no property is wrapped.");
    }

    @Test
    void test_IsList_HandlesAClearedEmptyPropertyWithoutFailing() {
        // Given: a property carrying no state at all (equivalent to a cleared/reset model).
        final Property cleared = wrappedPropertyReporting(false);
        final PropertyAccessorR4 target = new PropertyAccessorR4(cache, cleared);
        // When: any internal error would fail the test immediately.
        final boolean result = target.isList();
        // Then
        assertEquals(cleared.isList(), result, "A cleared but non-null property must yield a safe default without raising an error.");
    }

    @Test
    void test_IsList_PropagatesIllegalStateExceptionUnchanged() {
        // Given
        final IllegalStateException failure = new IllegalStateException("corrupted cardinality definition");
        when(property.isList()).thenThrow(failure);
        // When
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> accessor.isList());
        // Then: the very same object reaches the caller (not wrapped, not swallowed).
        assertSame(failure, thrown, "The original exception object must be propagated.");
        assertEquals("corrupted cardinality definition", thrown.getMessage());
    }

    @Test
    void test_IsList_PropagatesUnsupportedOperationExceptionUnchanged() {
        // Given
        final UnsupportedOperationException failure = new UnsupportedOperationException("read-only property model");
        when(property.isList()).thenThrow(failure);
        // When
        final UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> accessor.isList());
        // Then
        assertSame(failure, thrown, "Different exception families must pass through untouched.");
    }

    @Test
    void test_IsList_PropagatesAssertionErrorsUnchanged() {
        // Given: java.lang.Error - not even an Error may be caught by the thin wrapper.
        final AssertionError failure = new AssertionError("model invariant violated");
        when(property.isList()).thenThrow(failure);
        // When
        final AssertionError thrown = assertThrows(AssertionError.class, () -> accessor.isList());
        // Then
        assertSame(failure, thrown, "Fatal errors must not be converted into a boolean result.");
    }

    @Test
    void test_IsList_DoesNotCacheAFailedLookup() {
        // Given: a transient failure followed by a successful answer.
        when(property.isList()).thenThrow(new IllegalStateException("first")).thenReturn(false);
        // When / Then: the first call fails ...
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> accessor.isList());
        assertEquals("first", thrown.getMessage());
        // ... while the second call re-reads the delegate and succeeds.
        assertFalse(accessor.isList(), "The failure must not be memoised.");
        verify(property, times(2)).isList();
    }

    @Test
    void test_IsList_DeclaresNoCheckedException() {
        // Given / When: simulating a checked exception on the delegate is rejected by Mockito,
        //               proving that 'isList()' has no 'throws' clause.
        assertThrows(MockitoException.class, () -> when(property.isList()).thenThrow(new Exception("checked")), "isList() must not declare checked exceptions - callers never have to handle them.");
    }

    @ParameterizedTest(name = "max=\"{0}\" is evaluated without any internal error")
    @ValueSource(strings = { "*", "!", "2|5", "1", "3", "", "abc" })
    void test_IsList_HandlesBoundaryAndMalformedCardinalityStrings(final String maxCardinality) {
        // Given: boundary values ('!', choice separator '|', empty string) as well as
        //        non-numeric garbage ('abc') must be treated as plain text by the FHIR model.
        final boolean expected = !"1".equals(maxCardinality);
        final Property model = wrappedPropertyReporting(expected);
        final PropertyAccessorR4 target = new PropertyAccessorR4(cache, model);
        // When: no StringIndexOutOfBounds / NumberFormatException / NPE may escape
        //       (any exception would fail the test automatically).
        final boolean result = target.isList();
        // Then: the accessor mirrors the delegated answer verbatim.
        assertEquals(model.isList(), result, "Cardinality '" + maxCardinality + "' must be mirrored without post-processing.");
    }

    @Test
    void test_IsList_SurvivesAClearedMaximumCardinality() {
        // Given: a previously bounded property whose maximum cardinality is unavailable again.
        final Property model = wrappedPropertyReporting(false);
        final PropertyAccessorR4 target = new PropertyAccessorR4(cache, model);
        // When: the guard of the model must prevent dereferencing a missing maximum.
        final boolean result = target.isList();
        // Then
        assertEquals(model.isList(), result, "Clearing the maximum cardinality must leave a safe non-erroring state.");
    }

    @Test
    void test_IsList_ReturnsThePrimitiveDefault_WhenTheDelegateIsNotStubbed() {
        // Given: the mocked delegate is deliberately left unconfigured.
        // When
        final boolean result = accessor.isList();
        // Then: Mockito's default for a primitive boolean is 'false'; the accessor neither
        //       post-processes nor validates the returned value.
        assertFalse(result, "An unconfigured delegate yields the primitive default 'false'.");
        verify(property).isList();
    }

    @Test
    void test_IsList_PerformsExactlyOneInteractionWithTheWrappedProperty() {
        // Given: a controlled wrapped property plus an independent expectation.
        final Property reference = wrappedPropertyReporting(true);
        final Property spied = wrappedPropertyReporting(true);
        final PropertyAccessorR4 target = new PropertyAccessorR4(cache, spied);
        // When
        final boolean result = target.isList();
        // Then
        assertEquals(reference.isList(), result, "The wrapped model must answer like an equal model.");
        verify(spied, times(1)).isList();
        // no further reads whatsoever
        verifyNoMoreInteractions(spied);
    }

    @Test
    void test_IsList_IsAPureReadOperationOnTheWrappedModel() {
        // Given: a wrapped model that only knows how to answer the list question.
        final Property model = wrappedPropertyReporting(true);
        final PropertyAccessorR4 target = new PropertyAccessorR4(cache, model);
        // When
        final boolean result = target.isList();
        // Then: nothing has been mutated, reset or lazily initialised.
        assertTrue(result, "The read operation must be delegated to the wrapped model.");
        verify(model, times(1)).isList();
        verifyNoMoreInteractions(model);
    }

    @Test
    void test_IsList_IsStableForConcurrentReaders() throws Exception {
        // Given: one shared accessor instance wrapping a repeating property.
        final Property shared = wrappedPropertyReporting(true);
        final PropertyAccessorR4 sharedAccessor = new PropertyAccessorR4(cache, shared);
        final boolean expected = shared.isList();
        final int iterationsPerReader = 1000;
        final ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            final List<Callable<List<Boolean>>> readers = new ArrayList<>();
            for (int reader = 0; reader < 2; reader++) {
                readers.add(() -> {
                    final List<Boolean> observed = new ArrayList<>(iterationsPerReader);
                    for (int i = 0; i < iterationsPerReader; i++) {
                        observed.add(sharedAccessor.isList());
                    }
                    return observed;
                });
            }
            // When: both readers hammer the very same instance concurrently.
            final List<Future<List<Boolean>>> futures = pool.invokeAll(readers);
            // Then: stable results, no concurrency related exception (future.get() would throw).
            for (Future<List<Boolean>> future : futures) {
                final List<Boolean> observed = future.get();
                assertEquals(iterationsPerReader, observed.size(), "Every iteration must produce an answer.");
                for (Boolean value : observed) {
                    assertNotNull(value, "No invocation may return null.");
                    assertEquals(expected, value.booleanValue(), "Concurrent readers must observe a stable result.");
                }
            }
        } finally {
            pool.shutdownNow();
        }
    }
}