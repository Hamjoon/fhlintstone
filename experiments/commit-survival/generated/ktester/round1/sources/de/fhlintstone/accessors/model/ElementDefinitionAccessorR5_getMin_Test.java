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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR5_getMin_Test {

    /**
     * Shared dependency of the class under test (accessor cache / factory).
     */
    private static IAccessorCache cache;

    /**
     * The wrapped (external) resource.
     */
    @Mock
    private ElementDefinition elementDefinition;

    /**
     * The object under test.
     */
    private ElementDefinitionAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a collaborator for nested accessors,
        // which are not touched by getMin(). A plain mock is sufficient here.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: build the accessor around the mocked ElementDefinition
        accessor = new ElementDefinitionAccessorR5(cache, elementDefinition);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        // release references and make sure no stubbing leaks into other tests
        reset(elementDefinition);
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Builds a dedicated accessor around a real (non-mocked) model, so that scenarios which
     * depend on genuine HAPI behaviour can be expressed.
     */
    private ElementDefinitionAccessorR5 accessorOver(final ElementDefinition definition) {
        return new ElementDefinitionAccessorR5(cache, definition);
    }

    @Test
    void test_GetMin_WithoutValue() {
        // given
        when(elementDefinition.hasMin()).thenReturn(false);
        // when
        final Optional<Integer> result = accessor.getMin();
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetMin_WithValue() {
        // given
        when(elementDefinition.hasMin()).thenReturn(true);
        when(elementDefinition.getMin()).thenReturn(1);
        // when
        final Optional<Integer> result = accessor.getMin();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(1);
    }

    @Test
    void test_GetMin_WithZeroValue() {
        // given
        when(elementDefinition.hasMin()).thenReturn(true);
        when(elementDefinition.getMin()).thenReturn(0);
        // when
        final Optional<Integer> result = accessor.getMin();
        // then
        assertThat(result).contains(0);
    }

    @Test
    void test_GetMin_WithLargeValue() {
        // given
        when(elementDefinition.hasMin()).thenReturn(true);
        when(elementDefinition.getMin()).thenReturn(Integer.MAX_VALUE);
        // when
        final Optional<Integer> result = accessor.getMin();
        // then
        assertThat(result).contains(Integer.MAX_VALUE);
    }

    @Test
    void test_GetMin_IsConsistentOnRepeatedInvocation() {
        // given
        when(elementDefinition.hasMin()).thenReturn(true);
        when(elementDefinition.getMin()).thenReturn(42);
        // when
        final Optional<Integer> first = accessor.getMin();
        final Optional<Integer> second = accessor.getMin();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(second).contains(42);
    }

    @Test
    void test_GetMin_RepeatedInvocationIsIdempotentAndHasNoSideEffects() {
        // given: a model whose minimum is present
        final ElementDefinition definition = new ElementDefinition();
        definition.setMin(2);
        final ElementDefinitionAccessorR5 localAccessor = accessorOver(definition);
        // when: the no-argument method is invoked twice on the very same instance
        final Optional<Integer> first = localAccessor.getMin();
        final Optional<Integer> second = localAccessor.getMin();
        // then: stable, equal results ...
        assertThat(first).contains(2);
        assertThat(second).isEqualTo(first);
        // ... and the wrapped model is left untouched by the reader
        assertThat(definition.hasMin()).isTrue();
        assertThat(definition.getMin()).isEqualTo(Integer.valueOf(2));
    }

    @Test
    void test_GetMin_NeverThrowsForAMissingMinimumAndAlwaysReturnsAnOptional() {
        // given: a completely untouched model (contract check on a properly built accessor)
        final ElementDefinition definition = new ElementDefinition();
        final ElementDefinitionAccessorR5 localAccessor = accessorOver(definition);
        // when / then: no exception escapes, the result is always an Optional
        final Optional<Integer> result = localAccessor.getMin();
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @ParameterizedTest(name = "min = {0}")
    @CsvSource({ "0", "1", "2147483647", "-1" })
    void test_GetMin_BoundaryCardinalityValues(final int min) {
        // given: model carrying the boundary value (0 = lower bound, MAX = upper bound,
        //        -1 = invalid but storable, 1 = typical smallest positive value)
        final ElementDefinition definition = new ElementDefinition();
        definition.setMin(min);
        final ElementDefinitionAccessorR5 localAccessor = accessorOver(definition);
        // when
        final Optional<Integer> result = localAccessor.getMin();
        // then: the raw value is propagated unchanged - presence is never confused with a
        //       falsy value (0 must stay present), no rounding/clamping/validation happens
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(min);
    }

    @Test
    void test_GetMin_AbsentAndExplicitlyClearedMinimum() {
        // given: a model where the optional child element was never set
        final ElementDefinition untouched = new ElementDefinition();
        // when / then: the hasMin() guard yields an empty Optional instead of a default (0)
        assertThat(accessorOver(untouched).getMin()).isEmpty();
        // given: a previously resolved value whose element is removed afterwards.
        //        The mock simulates hasMin() flipping from true to false (dynamic guard).
        reset(elementDefinition);
        when(elementDefinition.hasMin()).thenReturn(true, false);
        when(elementDefinition.getMin()).thenReturn(4);
        final ElementDefinitionAccessorR5 localAccessor = new ElementDefinitionAccessorR5(cache, elementDefinition);
        // when / then: the accessor consults the model on every invocation - the stale 4
        //              is not returned once the element disappeared
        assertThat(localAccessor.getMin()).contains(4);
        assertThat(localAccessor.getMin()).isEmpty();
    }

    @Test
    void test_GetMin_LateMutationIsVisibleButHandedOutSnapshotsStayImmutable() {
        // given: accessor over a model without a minimum
        final ElementDefinition definition = new ElementDefinition();
        final ElementDefinitionAccessorR5 localAccessor = accessorOver(definition);
        // when / then: before the mutation the minimum is absent ...
        assertThat(localAccessor.getMin()).isEmpty();
        // ... and after the mutation it becomes visible immediately (reference semantics)
        definition.setMin(3);
        assertThat(localAccessor.getMin()).contains(3);
        // given: a snapshot handed out before a further mutation
        definition.setMin(1);
        final Optional<Integer> first = localAccessor.getMin();
        // when: the model is changed again
        definition.setMin(5);
        final Optional<Integer> second = localAccessor.getMin();
        // then: the old Optional is an immutable snapshot, the new call sees the new value
        assertThat(first).contains(1);
        assertThat(second).contains(5);
        // given: value fidelity check against the model itself
        final ElementDefinition fidelityModel = new ElementDefinition();
        fidelityModel.setMin(7);
        final Optional<Integer> forwarded = accessorOver(fidelityModel).getMin();
        // then: the accessor forwards the model value unchanged and never returns null
        assertThat(forwarded).isNotNull();
        assertThat(forwarded).contains(fidelityModel.getMin());
    }

    @Test
    void test_GetMin_NoSharedStateBetweenAccessorInstances() {
        // given: two independent models / accessors
        final ElementDefinition defA = new ElementDefinition();
        defA.setMin(0);
        final ElementDefinition defB = new ElementDefinition();
        defB.setMin(4);
        final ElementDefinitionAccessorR5 accessorA = accessorOver(defA);
        final ElementDefinitionAccessorR5 accessorB = accessorOver(defB);
        // when / then: each accessor resolves its own wrapped definition
        assertThat(accessorA.getMin()).contains(0);
        assertThat(accessorB.getMin()).contains(4);
        // given: one accessor over a present model, one over a model whose minimum is absent
        final ElementDefinition defC = new ElementDefinition();
        defC.setMin(2);
        final ElementDefinition absentModel = mock(ElementDefinition.class);
        when(absentModel.hasMin()).thenReturn(false);
        // when / then: absence propagation is scoped to the individual wrapped model
        assertThat(accessorOver(defC).getMin()).contains(2);
        assertThat(accessorOver(absentModel).getMin()).isEmpty();
    }

    @Test
    void test_GetMin_DifferentAndEqualWrappedDefinitionsDriveTheEqualityContract() {
        // given: otherwise identical definitions differing only in their minimum
        final ElementDefinition defA = new ElementDefinition();
        defA.setMin(1);
        final ElementDefinition defB = new ElementDefinition();
        defB.setMin(2);
        final ElementDefinitionAccessorR5 accessorA = accessorOver(defA);
        final ElementDefinitionAccessorR5 accessorB = accessorOver(defB);
        // then: @EqualsAndHashCode(callSuper = true) includes the wrapped model, therefore
        //       differing minima make the accessors unequal
        assertThat(accessorA).isNotEqualTo(accessorB);
        assertThat(accessorA.getMin()).contains(1);
        assertThat(accessorB.getMin()).contains(2);
        // given: structurally equal definitions carrying the same minimum
        final ElementDefinition defC = new ElementDefinition();
        defC.setMin(3);
        final ElementDefinition defD = new ElementDefinition();
        defD.setMin(3);
        final ElementDefinitionAccessorR5 accessorC = accessorOver(defC);
        final ElementDefinitionAccessorR5 accessorD = accessorOver(defD);
        // then: equality, hashing and getMin() behave consistently
        assertThat(accessorC).isEqualTo(accessorD);
        assertThat(accessorC.hashCode()).isEqualTo(accessorD.hashCode());
        assertThat(accessorC.getMin()).contains(3);
        assertThat(accessorD.getMin()).contains(3);
    }

    @Test
    void test_GetMin_NullModelFailsLoudlyInsteadOfReturningEmpty() {
        // given / when / then: an unusable model must fail loudly (either during construction
        //                      or on the invocation) and must never masquerade as "absent"
        assertThatThrownBy(() -> {
            ElementDefinitionAccessorR5 broken = new ElementDefinitionAccessorR5(cache, null);
            broken.getMin();
        }).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_GetMin_ModelLevelConversionFailuresArePropagatedAndNeverMaskedAsEmpty() {
        // given: the model reports a present min but blows up while converting the lexical
        //        content ("abc", out-of-range magnitudes such as 4294967296, ...)
        reset(elementDefinition);
        when(elementDefinition.hasMin()).thenReturn(true);
        when(elementDefinition.getMin()).thenThrow(new NumberFormatException("For input string: \"abc\""));
        final ElementDefinitionAccessorR5 localAccessor = new ElementDefinitionAccessorR5(cache, elementDefinition);
        // when / then: the failure propagates - getMin() neither catches nor degrades it
        assertThatThrownBy(localAccessor::getMin).isInstanceOf(RuntimeException.class);
        // given: extreme magnitude beyond Integer.MAX_VALUE
        reset(elementDefinition);
        when(elementDefinition.hasMin()).thenReturn(true);
        when(elementDefinition.getMin()).thenThrow(new NumberFormatException("out of range: 4294967296"));
        final ElementDefinitionAccessorR5 overflowingAccessor = new ElementDefinitionAccessorR5(cache, elementDefinition);
        // when / then: range handling is delegated to the model; no ArithmeticException,
        //              no fabricated Optional.empty()
        assertThatThrownBy(overflowingAccessor::getMin).isInstanceOf(NumberFormatException.class);
        // given: a fractional lexical value which the model truncates to 1
        reset(elementDefinition);
        when(elementDefinition.hasMin()).thenReturn(true);
        when(elementDefinition.getMin()).thenReturn(1);
        final ElementDefinitionAccessorR5 truncatingAccessor = new ElementDefinitionAccessorR5(cache, elementDefinition);
        // when / then: no sanitisation logic lives inside getMin() - the model's value is used
        assertThat(truncatingAccessor.getMin()).contains(1);
    }

    @Test
    void test_GetMin_PresenceIsDrivenByHasMinAndExtraMetadataIsIgnored() {
        // given: the min element is attached but carries the primitive default value
        reset(elementDefinition);
        when(elementDefinition.hasMin()).thenReturn(true);
        when(elementDefinition.getMin()).thenReturn(0);
        final ElementDefinitionAccessorR5 localAccessor = new ElementDefinitionAccessorR5(cache, elementDefinition);
        // when / then: presence detection is hasMin()-based, hence Optional.of(0) - never empty
        final Optional<Integer> result = localAccessor.getMin();
        assertThat(result).isPresent();
        assertThat(result.get()).isZero();
        // given: a definition whose cardinality-related primitive carries extra metadata
        final ElementDefinition extended = new ElementDefinition();
        extended.setMin(2);
        extended.addExtension(new Extension("http://example.org/note", new StringType("remark")));
        // when / then: the pure reader ignores the additional metadata completely
        assertThat(accessorOver(extended).getMin()).contains(2);
    }

    @Test
    void test_GetMin_PrivateGetterStaysEncapsulatedAndWrappedReferenceCannotBeRepointed() throws Exception {
        // given: an accessor over a definition with minimum 1
        final ElementDefinition defA = new ElementDefinition();
        defA.setMin(1);
        final ElementDefinitionAccessorR5 localAccessor = accessorOver(defA);
        // the Lombok-generated getter is private -> unreachable through the public API
        final Method privateGetter = ElementDefinitionAccessorR5.class.getDeclaredMethod("getElementDefinition");
        assertThat(Modifier.isPrivate(privateGetter.getModifiers())).isTrue();
        assertThrows(IllegalAccessException.class, () -> privateGetter.invoke(localAccessor));
        // the wrapped reference cannot be re-pointed by ordinary reflective means
        final Field field = ElementDefinitionAccessorR5.class.getDeclaredField("elementDefinition");
        final ElementDefinition defB = new ElementDefinition();
        defB.setMin(2);
        assertThrows(IllegalAccessException.class, () -> field.set(localAccessor, defB));
        assertThat(localAccessor.getMin()).contains(1);
        // forcing the field to null (constructor bypass) must fail loudly on the dereference
        field.setAccessible(true);
        field.set(localAccessor, null);
        assertThrows(NullPointerException.class, localAccessor::getMin);
    }

    @Test
    void test_GetMin_DeclaredOnAFinalClassWithAStableSignature() throws Exception {
        // given: the class under test is declared final, so no subclass can override getMin()
        assertThat(Modifier.isFinal(ElementDefinitionAccessorR5.class.getModifiers())).isTrue();
        // when: the public contract is inspected reflectively
        final Method getMin = ElementDefinitionAccessorR5.class.getMethod("getMin");
        // then: no-argument method returning java.util.Optional - the implementation under
        //       test is the only implementation of the contract
        assertThat(getMin.getParameterCount()).isZero();
        assertThat(getMin.getReturnType()).isEqualTo(Optional.class);
        assertThat(Modifier.isPublic(getMin.getModifiers())).isTrue();
    }

    @Test
    void test_GetMin_ConcurrentReadsWhileTheModelMutatesAreFailureFree() throws Exception {
        // given: a model with a minimum and an accessor wrapping it
        final ElementDefinition definition = new ElementDefinition();
        definition.setMin(1);
        final ElementDefinitionAccessorR5 localAccessor = accessorOver(definition);
        final int readers = 8;
        final int iterations = 1000;
        final ExecutorService pool = Executors.newFixedThreadPool(readers + 1);
        final CountDownLatch startSignal = new CountDownLatch(1);
        final AtomicBoolean mutating = new AtomicBoolean(true);
        final AtomicReference<Throwable> failure = new AtomicReference<>();
        final Set<Integer> observedValues = ConcurrentHashMap.newKeySet();
        final List<Future<?>> readerFutures = new ArrayList<>();
        // given: reader threads hammering the read-only accessor
        for (int i = 0; i < readers; i++) {
            readerFutures.add(pool.submit(() -> {
                try {
                    startSignal.await();
                    for (int n = 0; n < iterations; n++) {
                        final Optional<Integer> value = localAccessor.getMin();
                        if (value.isPresent()) {
                            observedValues.add(value.get());
                        }
                    }
                } catch (Throwable t) {
                    failure.compareAndSet(null, t);
                }
            }));
        }
        // given: a driver thread alternating the stored minimum
        final Future<?> driver = pool.submit(() -> {
            try {
                startSignal.await();
                while (mutating.get()) {
                    definition.setMin(1);
                    definition.setMin(2);
                }
            } catch (Throwable t) {
                failure.compareAndSet(null, t);
            }
        });
        // when: readers and driver run concurrently
        startSignal.countDown();
        for (final Future<?> future : readerFutures) {
            future.get(30, TimeUnit.SECONDS);
        }
        mutating.set(false);
        driver.get(30, TimeUnit.SECONDS);
        pool.shutdownNow();
        // then: no hard failure escaped (no NPE, no ConcurrentModificationException) ...
        assertThat(failure.get()).isNull();
        // ... and every observed value stems from a legitimate state of the model
        for (final Integer observedValue : observedValues) {
            assertThat(observedValue).isIn(1, 2);
        }
        // ... finally the settled value is readable
        definition.setMin(2);
        assertThat(localAccessor.getMin()).contains(2);
    }

    @Test
    void test_GetMin_WrapsTheExactInstanceIncludingDetachedCopies() {
        // given: an accessor bound to a detached copy of a definition
        final ElementDefinition source = new ElementDefinition();
        source.setMin(3);
        final ElementDefinition copy = source.copy();
        final ElementDefinitionAccessorR5 localAccessor = accessorOver(copy);
        // when: the source definition is edited afterwards
        source.setMin(9);
        // then: the accessor keeps seeing the copy it was constructed with
        assertThat(localAccessor.getMin()).contains(3);
        // given: a definition built the same way a deserialised profile element would look
        //        (path + explicit minimum 0)
        final ElementDefinition deserialisedLike = new ElementDefinition();
        deserialisedLike.setPath("Patient.name");
        deserialisedLike.setMin(0);
        // when / then: the JSON literal 0 survives as a present minimum
        assertThat(accessorOver(deserialisedLike).getMin()).contains(0);
    }
}
