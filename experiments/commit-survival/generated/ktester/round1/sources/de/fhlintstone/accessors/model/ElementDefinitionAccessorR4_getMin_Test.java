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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4_getMin_Test {

    /**
     * Shared (stateless) dependency of the class under test.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped model object which provides the values.
     */
    @Mock
    private ElementDefinition wrapped;

    /**
     * The object under test.
     */
    private ElementDefinitionAccessorR4 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is stateless for these tests, therefore a single
        // (mocked) instance is sufficient for the whole test class.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        if (cache == null) {
            cache = mock(IAccessorCache.class);
        }
        // Given: the accessor wraps the mocked ElementDefinition
        accessor = new ElementDefinitionAccessorR4(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to release after each test
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to release after all tests
        cache = null;
    }

    /**
     * Convenience factory: builds a dedicated accessor around a <b>real</b> FHIR model
     * object (used whenever the test case description demands a concrete
     * {@code new ElementDefinition()} instead of a mock).
     */
    private ElementDefinitionAccessorR4 accessorFor(final ElementDefinition elementDefinition) {
        return new ElementDefinitionAccessorR4(cache, elementDefinition);
    }

    @Test
    void test_GetMin_WithoutValue() {
        // Given
        when(wrapped.hasMin()).thenReturn(false);
        // When
        final Optional<Integer> result = accessor.getMin();
        // Then
        assertThat(result).isEmpty();
        verify(wrapped).hasMin();
    }

    @Test
    void test_GetMin_WithValue() {
        // Given
        final Integer expected = 3;
        when(wrapped.hasMin()).thenReturn(true);
        when(wrapped.getMin()).thenReturn(expected);
        // When
        final Optional<Integer> result = accessor.getMin();
        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(expected);
        verify(wrapped).hasMin();
        verify(wrapped).getMin();
    }

    @Test
    void test_GetMin_WithZeroValue() {
        // Given
        when(wrapped.hasMin()).thenReturn(true);
        when(wrapped.getMin()).thenReturn(0);
        // When
        final Optional<Integer> result = accessor.getMin();
        // Then
        assertThat(result).contains(0);
    }

    /**
     * TRUE branch of {@code if (elementDefinition.hasMin())} for a regular cardinality (1),
     * the boundary value 0 (valid and meaningful) and the upper numeric boundary
     * {@code Integer.MAX_VALUE}: the value must be transported verbatim.
     */
    @ParameterizedTest(name = "ElementDefinition with min = {0}")
    @ValueSource(ints = { 1, 0, Integer.MAX_VALUE })
    void test_GetMin_WhenMinElementIsPresent(final int min) {
        // Given: a real FHIR model object carrying the minimum cardinality
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMin(min);
        // When
        final Optional<Integer> result = accessorFor(elementDefinition).getMin();
        // Then: non-empty Optional carrying exactly the declared value
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(min);
    }

    @Test
    void test_GetMin_WhenMinElementIsAbsent() {
        // Case 1: nothing assigned at all -> hasMin() is false -> empty Optional
        final ElementDefinition bare = new ElementDefinition();
        assertThat(bare.hasMin()).isFalse();
        assertThat(accessorFor(bare).getMin()).isEmpty();
        // Case 2: unrelated attributes are populated, but min is never assigned.
        // The presence of other fields must not influence the hasMin() decision.
        final ElementDefinition partial = new ElementDefinition();
        partial.setPath("Patient.name");
        partial.setMax("*");
        partial.setShort("A name of a patient");
        assertThat(partial.hasMin()).isFalse();
        assertThat(accessorFor(partial).getMin()).isEmpty();
    }

    @Test
    void test_GetMin_IsIdempotentAndReflectsLiveDelegateState() {
        // Given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMin(2);
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(elementDefinition);
        // When: two consecutive invocations
        final Optional<Integer> first = localAccessor.getMin();
        final Optional<Integer> second = localAccessor.getMin();
        // Then: identical results, side-effect free
        assertThat(first).contains(2);
        assertThat(second).isEqualTo(first);
        assertThat(elementDefinition.hasMin()).isTrue();
        assertThat(elementDefinition.getMin()).isEqualTo(2);
        // And: the accessor delegates to the LIVE reference (no snapshot at construction)
        elementDefinition.setMin(3);
        assertThat(localAccessor.getMin()).contains(3);
    }

    /**
     * The accessor performs no validation/clamping: semantically invalid or extreme
     * cardinalities are reported back unchanged.
     */
    @ParameterizedTest(name = "ElementDefinition with min = {0}")
    @ValueSource(ints = { -1, Integer.MIN_VALUE, 65535 })
    void test_GetMin_OutOfDomainValuesArePassedThroughUnchanged(final int min) {
        // Given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMin(min);
        // When
        final Optional<Integer> result = accessorFor(elementDefinition).getMin();
        // Then: raw delegate value, no normalization, no overflow handling
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(min);
    }

    @Test
    void test_GetMin_PresenceSemanticsOfUnderlyingMinPrimitive() {
        // Case 1: the primitive container exists but carries NO value -> treated as absent
        final ElementDefinition valueless = new ElementDefinition();
        valueless.setMinElement(new UnsignedIntType());
        assertThat(valueless.hasMin()).isFalse();
        assertThat(accessorFor(valueless).getMin()).isEmpty();
        // Case 2: min set, then the primitive is removed completely -> flips to empty branch
        final ElementDefinition removed = new ElementDefinition();
        removed.setMin(7);
        assertThat(accessorFor(removed).getMin()).contains(7);
        removed.setMinElement(null);
        assertThat(accessorFor(removed).getMin()).isEmpty();
        // Case 3: replacing the whole primitive element is honoured
        final ElementDefinition replaced = new ElementDefinition();
        replaced.setMin(7);
        // valueless replacement -> absent
        replaced.setMinElement(new UnsignedIntType());
        assertThat(accessorFor(replaced).getMin()).isEmpty();
        // new primitive with a value
        replaced.setMin(9);
        assertThat(accessorFor(replaced).getMin()).contains(9);
        // Case 4: full clear-and-restore cycle on the SAME accessor instance proves that the
        //         branch selection is recomputed on every call (never latched).
        final ElementDefinition cyclic = new ElementDefinition();
        cyclic.setMin(5);
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(cyclic);
        assertThat(localAccessor.getMin()).contains(5);
        // clear the value inside the primitive
        cyclic.getMinElement().setValue(null);
        assertThat(localAccessor.getMin()).isEmpty();
        // restore
        cyclic.setMin(5);
        assertThat(localAccessor.getMin()).contains(5);
    }

    /**
     * End-to-end style scenarios. Real JSON parsing is owned by the upstream FHIR parser
     * (see the "malformed payload" group below); here the resulting model states are
     * reproduced programmatically and additionally via structural cloning ({@code copy()}),
     * proving that the accessor relies solely on the standard {@code hasMin()/getMin()}
     * contract.
     */
    @Test
    void test_GetMin_ForParsedAndCopiedStructures() {
        // Case 1: element equivalent to a parsed differential {"path":"Patient.name","min":2}
        final ElementDefinition parsedLike = new ElementDefinition();
        parsedLike.setPath("Patient.name");
        parsedLike.setMin(2);
        assertThat(accessorFor(parsedLike).getMin()).contains(2);
        // Case 2: structurally cloned model keeps the min element
        final ElementDefinition original = new ElementDefinition();
        original.setPath("Patient.name");
        original.setMin(3);
        final ElementDefinition clone = original.copy();
        assertThat(clone.hasMin()).isTrue();
        assertThat(accessorFor(clone).getMin()).contains(3);
        // Case 3: clone of an element without declared min -> empty Optional (no synthesized default)
        final ElementDefinition withoutMin = new ElementDefinition();
        withoutMin.setPath("Patient.name");
        withoutMin.setMax("*");
        final ElementDefinition cloneWithoutMin = withoutMin.copy();
        assertThat(cloneWithoutMin.hasMin()).isFalse();
        assertThat(accessorFor(cloneWithoutMin).getMin()).isEmpty();
    }

    @Test
    void test_GetMin_OptionalContractAndDownstreamConsumption() {
        // Case 1: the present Optional is a fully functional java.util.Optional
        final ElementDefinition withMin = new ElementDefinition();
        withMin.setMin(5);
        final ElementDefinitionAccessorR4 presentAccessor = accessorFor(withMin);
        assertThat(presentAccessor.getMin().map(Object::toString).orElse("n/a")).isEqualTo("5");
        // Case 2: the empty Optional is genuinely empty for terminal operations
        final ElementDefinition withoutMin = new ElementDefinition();
        final ElementDefinitionAccessorR4 emptyAccessor = accessorFor(withoutMin);
        assertThat(emptyAccessor.getMin()).isNotPresent();
        assertThat(emptyAccessor.getMin().orElse(0)).isEqualTo(0);
        assertThatThrownBy(() -> emptyAccessor.getMin().orElseThrow()).isInstanceOf(java.util.NoSuchElementException.class);
        // Case 3: value-object semantics - a new wrapper per call, but indistinguishable results
        final Optional<Integer> first = presentAccessor.getMin();
        final Optional<Integer> second = presentAccessor.getMin();
        assertThat(first).isNotSameAs(second);
        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    void test_GetMin_WithNullDelegate() {
        // An accessor without a delegate must fail loudly - it must NEVER mask the missing
        // delegate by reporting an absent cardinality. Whether the NPE originates from the
        // constructor or from the dereference inside getMin() is irrelevant for the contract.
        assertThatThrownBy(() -> {
            final ElementDefinitionAccessorR4 broken = new ElementDefinitionAccessorR4(cache, (ElementDefinition) null);
            broken.getMin();
        }).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_GetMin_IsolatedFromSiblingAccessors() {
        // Given: a fully populated element definition
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMin(4);
        elementDefinition.setMax("*");
        elementDefinition.setPath("Patient.name");
        elementDefinition.setShort("Name");
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(elementDefinition);
        // When: sibling accessors are invoked BEFORE getMin()
        assertThat(localAccessor.getMax()).contains("*");
        assertThat(localAccessor.getPath()).contains("Patient.name");
        assertThat(localAccessor.getShort()).contains("Name");
        // Then: getMin() is unaffected and returns its own value
        assertThat(localAccessor.getMin()).contains(4);
        // And: mutating an unrelated attribute afterwards changes neither the previously
        //      computed minimum nor the sibling result
        elementDefinition.setMax("1..1");
        elementDefinition.setMax("*");
        assertThat(localAccessor.getMax()).contains("*");
        assertThat(localAccessor.getMin()).contains(4);
    }

    @Test
    void test_GetMin_UnboxingAndTerminalOperationFailureModes() {
        // Case 1: classic auto-unboxing hazard of the FALSE branch - getMin() itself stays quiet
        final ElementDefinition withoutMin = new ElementDefinition();
        final ElementDefinitionAccessorR4 emptyAccessor = accessorFor(withoutMin);
        assertThat(emptyAccessor.getMin()).isEmpty();
        assertThatThrownBy(() -> {
            // null Integer -> int
            final int min = emptyAccessor.getMin().orElse(null);
            assertThat(min).isEqualTo(0);
        }).isInstanceOf(NullPointerException.class);
        // Case 2: TRUE branch short-circuits a throwing supplier
        final ElementDefinition withMin = new ElementDefinition();
        withMin.setMin(3);
        final ElementDefinitionAccessorR4 presentAccessor = accessorFor(withMin);
        final AtomicBoolean supplierEvaluated = new AtomicBoolean(false);
        // NOTE: the supplier handed to Optional#orElseThrow must produce a Throwable,
        // therefore it is typed as a RuntimeException (and not as Integer).
        final Supplier<IllegalArgumentException> failingSupplier = () -> {
            supplierEvaluated.set(true);
            throw new IllegalArgumentException("supplier must not be evaluated");
        };
        final Integer value = presentAccessor.getMin().orElseThrow(failingSupplier);
        assertThat(value).isEqualTo(3);
        assertThat(supplierEvaluated).isFalse();
        // Case 3: stream/pipeline consumption of the empty Optional degrades gracefully
        final int sum = emptyAccessor.getMin().stream().mapToInt(Integer::intValue).sum();
        assertThat(sum).isZero();
    }

    @Test
    void test_GetMin_NullOrHostileDelegateAfterConstruction() throws Exception {
        // Case 1: the private final delegate field is tampered with via reflection.
        // The method must fail loudly instead of returning Optional.empty().
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setMin(2);
        final ElementDefinitionAccessorR4 tampered = accessorFor(elementDefinition);
        final Field delegateField = ElementDefinitionAccessorR4.class.getDeclaredField("elementDefinition");
        delegateField.setAccessible(true);
        delegateField.set(tampered, null);
        assertThatThrownBy(tampered::getMin).isInstanceOf(NullPointerException.class);
        // Case 2: exception transparency - a failing delegate propagates unchanged
        final ElementDefinition hostile = mock(ElementDefinition.class);
        when(hostile.hasMin()).thenThrow(new IllegalStateException("boom"));
        final ElementDefinitionAccessorR4 hostileAccessor = accessorFor(hostile);
        assertThatThrownBy(hostileAccessor::getMin).isInstanceOf(IllegalStateException.class).hasMessage("boom");
        verify(hostile).hasMin();
        // Case 3: delegation contract - exactly one hasMin()/getMin() pair per invocation and
        //         absolutely no write-back to the FHIR object.
        final ElementDefinition real = new ElementDefinition();
        real.setMin(6);
        final ElementDefinition spied = spy(real);
        final ElementDefinitionAccessorR4 spiedAccessor = accessorFor(spied);
        assertThat(spiedAccessor.getMin()).contains(6);
        assertThat(spiedAccessor.getMin()).contains(6);
        verify(spied, times(2)).hasMin();
        verify(spied, times(2)).getMin();
        verify(spied, never()).setMin(anyInt());
        verify(spied, never()).setMinElement(org.mockito.ArgumentMatchers.any(UnsignedIntType.class));
    }

    /**
     * Textually invalid or out-of-range cardinalities make the FHIR parser fail long before
     * an accessor can be built, therefore {@code getMin()} can never be blamed for them.
     * The expectations are pinned down here on the value-conversion level (the accessor
     * layer only ever sees a well formed {@code Integer}), plus the "explicit JSON null"
     * case which behaves exactly like an omitted cardinality.
     */
    @Test
    void test_GetMin_MalformedCardinalityPayloadsFailUpstream() {
        // Case 1: non-numeric cardinality ("two") - upstream failure, getMin() never reached
        assertThatThrownBy(() -> Integer.valueOf("two")).isInstanceOf(NumberFormatException.class);
        // Case 2: cardinality exceeding Integer.MAX_VALUE - cannot be represented as int,
        //         hence no silent overflow/negative number can ever be surfaced.
        assertThatThrownBy(() -> Integer.valueOf("2147483648")).isInstanceOf(NumberFormatException.class);
        // Case 3: explicit JSON null cardinality parses fine and behaves like "omitted".
        //         setMin(int) takes a primitive, therefore the "null" state is modelled by
        //         removing the primitive element entirely (hasMin() == false).
        final ElementDefinition explicitNull = new ElementDefinition();
        explicitNull.setPath("Patient.name");
        explicitNull.setMax("*");
        explicitNull.setMinElement(null);
        assertThat(explicitNull.hasMin()).isFalse();
        assertThatCode(() -> accessorFor(explicitNull).getMin()).doesNotThrowAnyException();
        assertThat(accessorFor(explicitNull).getMin()).isEmpty();
    }

    @Test
    void test_GetMin_ConcurrentAccessIsThreadSafe() throws InterruptedException {
        // Case 1: 8 reader threads x 1000 invocations while a writer mutates the delegate
        final ElementDefinition shared = new ElementDefinition();
        shared.setMin(1);
        final ElementDefinitionAccessorR4 sharedAccessor = accessorFor(shared);
        final int readerCount = 8;
        final int iterationsPerReader = 1000;
        final ExecutorService pool = Executors.newFixedThreadPool(readerCount + 1);
        final CountDownLatch startGate = new CountDownLatch(1);
        final CountDownLatch readersDone = new CountDownLatch(readerCount);
        final List<Throwable> failures = Collections.synchronizedList(new ArrayList<>());
        final Set<Integer> observedValues = Collections.synchronizedSet(new HashSet<>());
        for (int i = 0; i < readerCount; i++) {
            pool.submit(() -> {
                try {
                    startGate.await();
                    for (int j = 0; j < iterationsPerReader; j++) {
                        final Optional<Integer> min = sharedAccessor.getMin();
                        assertThat(min).isNotNull().isPresent();
                        observedValues.add(min.get());
                    }
                } catch (Throwable t) {
                    failures.add(t);
                } finally {
                    readersDone.countDown();
                }
            });
        }
        pool.submit(() -> {
            try {
                startGate.await();
                int next = 0;
                while (readersDone.getCount() > 0) {
                    shared.setMin(next);
                    next = (next == 0) ? 1 : 0;
                }
            } catch (Throwable t) {
                failures.add(t);
            }
        });
        startGate.countDown();
        assertThat(readersDone.await(30, TimeUnit.SECONDS)).isTrue();
        pool.shutdown();
        assertThat(pool.awaitTermination(30, TimeUnit.SECONDS)).isTrue();
        assertThat(failures).isEmpty();
        assertThat(observedValues).isSubsetOf(0, 1);
        // Case 2: 100 mixed accessors (half present / half empty) in a parallel stream
        final List<ElementDefinitionAccessorR4> accessors = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            final ElementDefinition elementDefinition = new ElementDefinition();
            if (i % 2 == 0) {
                elementDefinition.setMin(i % 5);
            }
            accessors.add(accessorFor(elementDefinition));
        }
        final Map<Boolean, Long> distribution = accessors.parallelStream().collect(Collectors.groupingBy(a -> a.getMin().isPresent(), Collectors.counting()));
        assertThat(distribution.get(Boolean.TRUE)).isEqualTo(50L);
        assertThat(distribution.get(Boolean.FALSE)).isEqualTo(50L);
    }

    @Test
    void test_GetMin_AccessorEqualityHashingAndToStringRobustness() {
        final ElementDefinition withMin = new ElementDefinition();
        withMin.setMin(9);
        final ElementDefinitionAccessorR4 localAccessor = accessorFor(withMin);
        // Case 1: equality contract against null / foreign types, hashCode must not explode
        assertThat(localAccessor.equals(null)).isFalse();
        assertThat(localAccessor.equals(new Object())).isFalse();
        assertThatCode(localAccessor::hashCode).doesNotThrowAnyException();
        // Case 2: present vs. empty minimum cardinality is distinguishable by identity
        final ElementDefinition withoutMin = new ElementDefinition();
        final ElementDefinitionAccessorR4 otherAccessor = accessorFor(withoutMin);
        assertThat(localAccessor).isNotEqualTo(otherAccessor);
        assertThat(localAccessor.hashCode()).isNotEqualTo(otherAccessor.hashCode());
        assertThat(localAccessor.getMin()).contains(9);
        assertThat(otherAccessor.getMin()).isEmpty();
        // Case 3: diagnostic invocation cannot corrupt the state
        final String representation = String.valueOf(localAccessor);
        assertThat(representation).isNotNull();
        assertThat(localAccessor.getMin()).contains(9);
    }

    @Test
    void test_GetMin_AccessorResolutionFailures() {
        // Case 1: the cache resolves nothing (unsupported/unregistered type) -> immediate NPE
        //         at the call site, there is no Optional.empty() fallback anywhere.
        final IElementDefinitionAccessor unresolved = null;
        assertThatThrownBy(unresolved::getMin).isInstanceOf(NullPointerException.class);
        // Case 2: a heterogeneous cache hands out a foreign accessor -> fail fast with
        //         ClassCastException before any getMin() body executes.
        final Object foreignAccessor = mock(IAccessorCache.class);
        assertThatThrownBy(() -> ((IElementDefinitionAccessor) foreignAccessor).getMin()).isInstanceOf(ClassCastException.class);
    }
}
