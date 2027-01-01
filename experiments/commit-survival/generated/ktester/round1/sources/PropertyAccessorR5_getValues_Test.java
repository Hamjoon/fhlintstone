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
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.Property;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import com.google.common.collect.ImmutableList;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR5_getValues_Test {

    /**
     * Dependency (accessor cache / factory) handed over to the target class.
     */
    private IAccessorCache cache;

    /**
     * Wrapped external resource of the target class.
     */
    private Property property;

    /**
     * Raw values delivered by the wrapped property.
     */
    private Base value1;

    private Base value2;

    private Base value3;

    /**
     * Expected accessors returned by the cache for the raw values above.
     */
    private IBaseAccessor valueAccessor1;

    private IBaseAccessor valueAccessor2;

    private IBaseAccessor valueAccessor3;

    /**
     * Object under test.
     */
    private PropertyAccessorR5 accessor;

    /**
     * Small builder collecting raw FHIR values together with the accessors the cache shall hand
     * out for them, so that tests can assert size, order and identity in one go.
     */
    private static final class ValueFixture {

        private final List<Base> rawValues = new ArrayList<>();

        private final List<IBaseAccessor> accessors = new ArrayList<>();

        /**
         * Adds a distinct raw value plus the accessor the cache shall return for it.
         */
        ValueFixture add(final int index) {
            rawValues.add(mock(Base.class, "value " + index));
            accessors.add(mock(IBaseAccessor.class, "accessor " + index));
            return this;
        }

        /**
         * Stubs the cache so that every raw value maps to its pre-created accessor.
         */
        ValueFixture stubbedIn(final IAccessorCache cache) {
            for (int i = 0; i < rawValues.size(); i++) {
                when(cache.getAccessor(rawValues.get(i), IBaseAccessor.class)).thenReturn(accessors.get(i));
            }
            return this;
        }

        List<Base> rawValues() {
            return rawValues;
        }

        List<IBaseAccessor> accessors() {
            return accessors;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        cache = mock(IAccessorCache.class);
        property = mock(Property.class);
        value1 = mock(Base.class, "value 1");
        value2 = mock(Base.class, "value 2");
        value3 = mock(Base.class, "value 3");
        valueAccessor1 = mock(IBaseAccessor.class, "accessor 1");
        valueAccessor2 = mock(IBaseAccessor.class, "accessor 2");
        valueAccessor3 = mock(IBaseAccessor.class, "accessor 3");
        accessor = new PropertyAccessorR5(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        cache = null;
        property = null;
        value1 = null;
        value2 = null;
        value3 = null;
        valueAccessor1 = null;
        valueAccessor2 = null;
        valueAccessor3 = null;
    }

    /**
     * Overrides the private {@code property} field of the object under test. Used to violate the
     * non-null precondition of the wrapped resource without touching production code.
     */
    private static void setPropertyField(final PropertyAccessorR5 target, final Property value) {
        try {
            final Field field = PropertyAccessorR5.class.getDeclaredField("property");
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("unable to override the wrapped property", e);
        }
    }

    @Test
    void test_GetValues() {
        // given
        when(property.getValues()).thenReturn(List.of(value1, value2, value3));
        when(cache.getAccessor(value1, IBaseAccessor.class)).thenReturn(valueAccessor1);
        when(cache.getAccessor(value2, IBaseAccessor.class)).thenReturn(valueAccessor2);
        when(cache.getAccessor(value3, IBaseAccessor.class)).thenReturn(valueAccessor3);
        // when
        final var values = accessor.getValues();
        // then
        assertThat(values).containsExactly(valueAccessor1, valueAccessor2, valueAccessor3);
        verify(cache).getAccessor(value1, IBaseAccessor.class);
        verify(cache).getAccessor(value2, IBaseAccessor.class);
        verify(cache).getAccessor(value3, IBaseAccessor.class);
    }

    @Test
    void test_GetValuesWithoutValues() {
        // given
        when(property.getValues()).thenReturn(List.of());
        // when
        final var values = accessor.getValues();
        // then
        assertThat(values).isEmpty();
    }

    @Test
    void test_GetValuesWithSingleValue() {
        // given
        when(property.getValues()).thenReturn(List.of(value2));
        when(cache.getAccessor(value2, IBaseAccessor.class)).thenReturn(valueAccessor2);
        // when
        final var values = accessor.getValues();
        // then
        assertThat(values).containsExactly(valueAccessor2);
    }

    /**
     * A property without any value must short-circuit the stream and produce a non-null, empty
     * immutable list. The accessor cache is never queried in that case.
     */
    @Test
    void test_GetValues_EmptyPropertyValues() {
        // given - a property whose value list is empty
        when(property.getValues()).thenReturn(List.of());
        // when
        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        // then
        assertThat(values).isNotNull();
        assertThat(values).isEmpty();
        assertThat(values).hasSize(0);
        verifyNoInteractions(cache);
    }

    /**
     * Exactly one property value is mapped to exactly one accessor - and it is the very instance
     * the cache handed out (identity check).
     */
    @Test
    void test_GetValues_SingleValueMapping() {
        // given
        when(property.getValues()).thenReturn(List.of(value2));
        when(cache.getAccessor(value2, IBaseAccessor.class)).thenReturn(valueAccessor2);
        // when
        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        // then
        assertThat(values).hasSize(1);
        assertThat(values.get(0)).isSameAs(valueAccessor2);
        verify(cache).getAccessor(value2, IBaseAccessor.class);
        verifyNoMoreInteractions(cache);
    }

    /**
     * Three values are mapped one-to-one, the original order of {@code Property.getValues()} is
     * preserved and every value is passed to the cache exactly once (with {@code IBaseAccessor.class}
     * as requested accessor type, no other overload/argument is used).
     */
    @Test
    void test_GetValues_MapsEveryValueExactlyOnceAndPreservesOrder() {
        // given
        when(property.getValues()).thenReturn(List.of(value1, value2, value3));
        when(cache.getAccessor(value1, IBaseAccessor.class)).thenReturn(valueAccessor1);
        when(cache.getAccessor(value2, IBaseAccessor.class)).thenReturn(valueAccessor2);
        when(cache.getAccessor(value3, IBaseAccessor.class)).thenReturn(valueAccessor3);
        // when
        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        // then - no reordering, no dropping
        assertThat(values).containsExactly(valueAccessor1, valueAccessor2, valueAccessor3);
        // then - exactly one cache query per value, with the value itself as first argument
        verify(cache, times(1)).getAccessor(value1, IBaseAccessor.class);
        verify(cache, times(1)).getAccessor(value2, IBaseAccessor.class);
        verify(cache, times(1)).getAccessor(value3, IBaseAccessor.class);
        verifyNoMoreInteractions(cache);
    }

    /**
     * Data driven counterpart of the mapping tests: for any number of property values the result
     * size mirrors the value count and the order is kept end-to-end.
     */
    @ParameterizedTest(name = "#{index}: {0} property values produce {0} accessors")
    @ValueSource(ints = { 0, 1, 2, 3, 5, 10 })
    void test_GetValues_ResultSizeMirrorsValueCount(final int valueCount) {
        // given
        final ValueFixture fixture = new ValueFixture();
        for (int i = 0; i < valueCount; i++) {
            fixture.add(i);
        }
        fixture.stubbedIn(cache);
        when(property.getValues()).thenReturn(fixture.rawValues());
        // when
        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        // then
        assertThat(values).hasSize(valueCount);
        assertThat(values).containsExactlyElementsOf(fixture.accessors());
        verify(cache, times(valueCount)).getAccessor(any(), eq(IBaseAccessor.class));
    }

    /**
     * The mapping is type agnostic: values of different FHIR types (here represented by three
     * differently shaped raw values) are all delegated to the cache without any filtering or
     * type specific handling.
     */
    @Test
    void test_GetValues_IsTypeAgnostic() {
        // given - three raw values standing for String / Integer / CodeableConcept
        final Base stringValue = mock(Base.class, "StringType value");
        final Base integerValue = mock(Base.class, "IntegerType value");
        final Base conceptValue = mock(Base.class, "CodeableConcept value");
        final IBaseAccessor stringAccessor = mock(IBaseAccessor.class, "string accessor");
        final IBaseAccessor integerAccessor = mock(IBaseAccessor.class, "integer accessor");
        final IBaseAccessor conceptAccessor = mock(IBaseAccessor.class, "concept accessor");
        when(property.getValues()).thenReturn(List.of(stringValue, integerValue, conceptValue));
        when(cache.getAccessor(stringValue, IBaseAccessor.class)).thenReturn(stringAccessor);
        when(cache.getAccessor(integerValue, IBaseAccessor.class)).thenReturn(integerAccessor);
        when(cache.getAccessor(conceptValue, IBaseAccessor.class)).thenReturn(conceptAccessor);
        // when
        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        // then - no ClassCastException, no filtering, every type produced its accessor
        assertThat(values).hasSize(3);
        assertThat(values).containsExactly(stringAccessor, integerAccessor, conceptAccessor);
    }

    /**
     * The returned list is a Guava {@link ImmutableList}: callers cannot mutate it and repeated
     * invocations deliver equal (content wise) lists.
     */
    @Test
    void test_GetValues_ReturnsAnImmutableList() {
        // given
        when(property.getValues()).thenReturn(List.of(value1));
        when(cache.getAccessor(value1, IBaseAccessor.class)).thenReturn(valueAccessor1);
        // when
        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        // then - Guava immutable list
        assertThat(values).isInstanceOf(ImmutableList.class);
        assertThat(values).containsExactly(valueAccessor1);
        // then - every mutating operation is rejected
        assertThatThrownBy(() -> values.add(valueAccessor2)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> values.set(0, valueAccessor2)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> values.remove(0)).isInstanceOf(UnsupportedOperationException.class);
        // when - a second invocation
        final ImmutableList<IBaseAccessor> secondCall = accessor.getValues();
        // then - equal content (not necessarily the same instance)
        assertThat(secondCall).isEqualTo(values);
        assertThat(secondCall).hasSize(1);
    }

    /**
     * If the cache cannot produce an accessor (returns {@code null}), the collect step rejects the
     * null element with a {@link NullPointerException}.
     */
    @Test
    void test_GetValues_FailsWhenTheCacheProducesNoAccessor() {
        // given
        when(property.getValues()).thenReturn(List.of(value1));
        when(cache.getAccessor(value1, IBaseAccessor.class)).thenReturn((IBaseAccessor) null);
        // when / then
        assertThatThrownBy(() -> accessor.getValues()).isInstanceOf(NullPointerException.class);
    }

    /**
     * Exceptions raised by the cache while creating an accessor are propagated unchanged - they are
     * neither swallowed nor wrapped.
     */
    @Test
    void test_GetValues_PropagatesCacheExceptionsUnchanged() {
        // given
        final IllegalStateException cacheFailure = new IllegalStateException("cannot build accessor");
        when(property.getValues()).thenReturn(List.of(value1));
        when(cache.getAccessor(value1, IBaseAccessor.class)).thenThrow(cacheFailure);
        // when / then - the very same exception instance reaches the caller
        assertThatThrownBy(() -> accessor.getValues()).isSameAs(cacheFailure);
    }

    /**
     * The wrapped property is a non-null precondition of the accessor: dereferencing it fails with
     * a {@link NullPointerException} before the cache is touched at all.
     */
    @Test
    void test_GetValues_FailsWhenTheWrappedPropertyIsMissing() {
        // given - violate the precondition by clearing the private 'property' field
        setPropertyField(accessor, null);
        // when / then
        assertThatThrownBy(() -> accessor.getValues()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    /**
     * Documents the per-element cache resolution: the expression
     * {@code getCache().getAccessor(value, IBaseAccessor.class)} lives inside the map lambda, hence
     * the cache is looked up once per mapped element and asked exactly once per value.
     */
    @Test
    void test_GetValues_ResolvesTheCacheForEveryMappedElement() {
        // given
        final ValueFixture fixture = new ValueFixture().add(0).add(1).add(2);
        fixture.stubbedIn(cache);
        when(property.getValues()).thenReturn(fixture.rawValues());
        // when
        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        // then - one cache query per element, nothing more
        assertThat(values).hasSize(3);
        verify(cache, times(3)).getAccessor(any(), eq(IBaseAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    /**
     * Boundary combination of the empty-value path with a cache that must not be used: the stream
     * short-circuits before any cache resolution happens, so an unusable cache cannot break an
     * empty property.
     */
    @Test
    void test_GetValues_EmptyPropertyNeverTouchesTheCache() {
        // given - empty property, the cache stays completely untouched (a hostile cache would
        // therefore be irrelevant here)
        when(property.getValues()).thenReturn(List.of());
        // when
        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        // then
        assertThat(values).isEmpty();
        verifyNoInteractions(cache);
    }

    /**
     * Structurally equal but distinct values are mapped positionally - there is no Set-like
     * collapsing of equal entries.
     */
    @Test
    void test_GetValues_KeepsDuplicateValuesAsSeparateEntries() {
        // given - two equal but distinct raw values
        final Base duplicate1 = mock(Base.class, "duplicate 1");
        final Base duplicate2 = mock(Base.class, "duplicate 2");
        final IBaseAccessor duplicateAccessor1 = mock(IBaseAccessor.class, "duplicate accessor 1");
        final IBaseAccessor duplicateAccessor2 = mock(IBaseAccessor.class, "duplicate accessor 2");
        when(property.getValues()).thenReturn(List.of(duplicate1, duplicate2));
        when(cache.getAccessor(duplicate1, IBaseAccessor.class)).thenReturn(duplicateAccessor1);
        when(cache.getAccessor(duplicate2, IBaseAccessor.class)).thenReturn(duplicateAccessor2);
        // when
        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        // then
        assertThat(values).hasSize(2);
        assertThat(values).containsExactly(duplicateAccessor1, duplicateAccessor2);
    }

    /**
     * A cache that interns/reuses accessors does not change the cardinality of the result: the list
     * length mirrors the value count even if all elements reference one object.
     */
    @Test
    void test_GetValues_KeepsMultiplicityWhenTheCacheInternsAccessors() {
        // given
        final IBaseAccessor interned = mock(IBaseAccessor.class, "interned accessor");
        when(property.getValues()).thenReturn(List.of(value1, value2, value3));
        when(cache.getAccessor(any(), eq(IBaseAccessor.class))).thenReturn(interned);
        // when
        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        // then - three entries, all referencing the very same accessor instance
        assertThat(values).hasSize(3);
        assertThat(values).containsExactly(interned, interned, interned);
        verify(cache, times(3)).getAccessor(any(), eq(IBaseAccessor.class));
    }

    /**
     * {@code getValues()} re-reads {@code Property.getValues()} on every invocation (live view),
     * while already returned immutable snapshots stay stable.
     */
    @Test
    void test_GetValues_RereadsThePropertyValuesOnEveryInvocation() {
        // given - the property gains one value between the two invocations
        final List<Base> beforeMutation = List.of(value1);
        final List<Base> afterMutation = List.of(value1, value2);
        when(property.getValues()).thenReturn(beforeMutation, afterMutation);
        when(cache.getAccessor(value1, IBaseAccessor.class)).thenReturn(valueAccessor1);
        when(cache.getAccessor(value2, IBaseAccessor.class)).thenReturn(valueAccessor2);
        // when
        final ImmutableList<IBaseAccessor> firstCall = accessor.getValues();
        final ImmutableList<IBaseAccessor> secondCall = accessor.getValues();
        // then
        assertThat(firstCall).containsExactly(valueAccessor1);
        assertThat(secondCall).containsExactly(valueAccessor1, valueAccessor2);
        // then - the first snapshot was NOT retroactively changed
        assertThat(firstCall).hasSize(1);
    }

    /**
     * Replacing the value set of the property (setValue semantics) is fully reflected: stale values
     * are dropped and only the current values are mapped.
     */
    @Test
    void test_GetValues_ReflectsAReplacedValueSet() {
        // given - only the second value is present now
        when(property.getValues()).thenReturn(List.of(value2));
        when(cache.getAccessor(value2, IBaseAccessor.class)).thenReturn(valueAccessor2);
        // when
        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        // then
        assertThat(values).hasSize(1);
        assertThat(values).containsExactly(valueAccessor2);
        verify(cache, times(1)).getAccessor(any(), eq(IBaseAccessor.class));
    }

    /**
     * Scale/boundary check for the collect step: 1000 values are mapped one-to-one without
     * truncation, index mixing or reordering.
     */
    @Test
    void test_GetValues_LargeValueListIsMappedCompletely() {
        // given
        final int size = 1000;
        final ValueFixture fixture = new ValueFixture();
        for (int i = 0; i < size; i++) {
            fixture.add(i);
        }
        fixture.stubbedIn(cache);
        when(property.getValues()).thenReturn(fixture.rawValues());
        // when
        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        // then
        assertThat(values).hasSize(size);
        assertThat(values).containsExactlyElementsOf(fixture.accessors());
        verify(cache, times(size)).getAccessor(any(), eq(IBaseAccessor.class));
    }

    /**
     * A valid property but an unresolved cache must fail loudly - never return an empty or partial
     * list. (If the base class already guards a missing cache at construction time, that guard is
     * accepted as the documented behaviour.)
     */
    @Test
    void test_GetValues_FailsLoudlyWithoutAWiredCache() {
        // given
        lenient().when(property.getValues()).thenReturn(List.of(value1));
        final PropertyAccessorR5 unwiredAccessor;
        try {
            unwiredAccessor = new PropertyAccessorR5(null, property);
        } catch (RuntimeException missingCacheGuard) {
            // the base class refuses to build an accessor without a cache - acceptable
            return;
        }
        // when / then - the missing dependency surfaces as a runtime exception
        assertThatThrownBy(unwiredAccessor::getValues).isInstanceOf(RuntimeException.class);
    }

    /**
     * {@code getAccessor} is generic; a cache violating its contract surfaces as a runtime
     * exception (typically a {@link ClassCastException} from the compiler inserted checkcast) at
     * the mapping step. {@code getValues()} performs no defensive type validation.
     */
    @Test
    void test_GetValues_DoesNotValidateTheCacheResultType() {
        // given - the cache returns an object that is no IBaseAccessor
        when(property.getValues()).thenReturn(List.of(value1));
        doReturn(new Object()).when(cache).getAccessor(value1, IBaseAccessor.class);
        // when / then - the violation is not wrapped, it just blows up
        final Throwable failure = catchThrowable(() -> accessor.getValues());
        assertThat(failure).isInstanceOf(RuntimeException.class);
    }

    /**
     * Mid-stream failure: the collect step is all-or-nothing, so a caller can never observe a
     * truncated accessor list.
     */
    @Test
    void test_GetValues_FailsAtomicallyWhenAMiddleMappingYieldsNull() {
        // given - the middle value has no accessor
        when(property.getValues()).thenReturn(List.of(value1, value2, value3));
        when(cache.getAccessor(value1, IBaseAccessor.class)).thenReturn(valueAccessor1);
        when(cache.getAccessor(value2, IBaseAccessor.class)).thenReturn((IBaseAccessor) null);
        lenient().when(cache.getAccessor(value3, IBaseAccessor.class)).thenReturn(valueAccessor3);
        // when / then - the whole operation fails, no partial list escapes
        assertThatThrownBy(() -> accessor.getValues()).isInstanceOf(NullPointerException.class);
    }

    /**
     * {@code getValues()} is a pure read/mapping operation: the underlying model keeps the very
     * same instances in the same order and the result contains accessors, never clones of the
     * FHIR values.
     */
    @Test
    void test_GetValues_DoesNotModifyTheSourceProperty() {
        // given
        final List<Base> sourceValues = List.of(value1, value2);
        when(property.getValues()).thenReturn(sourceValues);
        when(cache.getAccessor(value1, IBaseAccessor.class)).thenReturn(valueAccessor1);
        when(cache.getAccessor(value2, IBaseAccessor.class)).thenReturn(valueAccessor2);
        // when
        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        // then - the model is untouched (size, identities, order)
        assertThat(property.getValues()).isSameAs(sourceValues);
        assertThat(property.getValues()).hasSize(2);
        assertThat(property.getValues().get(0)).isSameAs(value1);
        assertThat(property.getValues().get(1)).isSameAs(value2);
        // then - the result holds cache produced accessors, not the raw values
        assertThat(values).containsExactly(valueAccessor1, valueAccessor2);
    }

    /**
     * Read-only concurrency check: parallel readers see a consistent, correctly sized and ordered
     * result set - no ConcurrentModificationException and no cross-thread corruption.
     */
    @Test
    void test_GetValues_IsSafeForConcurrentReaders() throws InterruptedException, ExecutionException {
        // given
        final ValueFixture fixture = new ValueFixture().add(0).add(1).add(2).add(3).add(4);
        fixture.stubbedIn(cache);
        when(property.getValues()).thenReturn(fixture.rawValues());
        final ImmutableList<IBaseAccessor> expected = ImmutableList.copyOf(fixture.accessors());
        final int threadCount = 8;
        final int iterationsPerThread = 100;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            final List<Future<Throwable>> failures = new ArrayList<>();
            for (int t = 0; t < threadCount; t++) {
                failures.add(executor.submit(() -> {
                    for (int i = 0; i < iterationsPerThread; i++) {
                        final ImmutableList<IBaseAccessor> values = accessor.getValues();
                        if (values == null || !values.equals(expected)) {
                            return new AssertionError("unexpected result: " + values);
                        }
                    }
                    return null;
                }));
            }
            // when / then - every worker finished without an error
            executor.shutdown();
            assertThat(executor.awaitTermination(60, TimeUnit.SECONDS)).isTrue();
            for (final Future<Throwable> failure : failures) {
                final Throwable thrown = failure.get();
                if (thrown != null) {
                    throw new AssertionError(thrown);
                }
            }
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * The property object is present but delivers no value collection: {@code stream()} on the
     * null result fails before any mapping happens and the cache is never consulted.
     */
    @Test
    void test_GetValues_FailsWhenThePropertyValueCollectionIsNull() {
        // given
        when(property.getValues()).thenReturn((List<Base>) null);
        // when / then
        assertThatThrownBy(() -> accessor.getValues()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    /**
     * The null-collection failure is evaluated per invocation (the property is re-read every call)
     * and no defensive snapshot or memoized result hides the broken state from the caller.
     */
    @Test
    void test_GetValues_EvaluatesThePropertyOnEveryInvocation() {
        // given
        final List<Base> sourceValues = List.of(value1, value2);
        when(cache.getAccessor(value1, IBaseAccessor.class)).thenReturn(valueAccessor1);
        when(cache.getAccessor(value2, IBaseAccessor.class)).thenReturn(valueAccessor2);
        when(property.getValues()).thenReturn(sourceValues);
        // when - first call succeeds
        final ImmutableList<IBaseAccessor> firstCall = accessor.getValues();
        // given - the value collection breaks
        when(property.getValues()).thenReturn((List<Base>) null);
        // then - the failure is visible on the next call and the old snapshot stays intact
        assertThatThrownBy(() -> accessor.getValues()).isInstanceOf(NullPointerException.class);
        assertThat(firstCall).hasSize(2);
        assertThat(firstCall).containsExactly(valueAccessor1, valueAccessor2);
        // given - the property recovers
        when(property.getValues()).thenReturn(sourceValues);
        // when
        final ImmutableList<IBaseAccessor> thirdCall = accessor.getValues();
        // then - nothing is cached/memoized, the healthy state is served again
        assertThat(thirdCall).hasSize(2);
        assertThat(thirdCall).containsExactly(valueAccessor1, valueAccessor2);
    }
}
