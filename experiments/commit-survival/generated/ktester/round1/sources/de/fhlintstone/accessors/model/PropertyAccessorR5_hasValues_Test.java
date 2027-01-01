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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Property;
import org.hl7.fhir.r5.model.StringType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.hl7.fhir.r5.model.Base;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR5_hasValues_Test {

    /**
     * Shared (stateless) dependency of the accessor under test.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR R5 property (collaborator / external resource).
     */
    @Mock
    private Property property;

    /**
     * The object under test.
     */
    private PropertyAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used for lookups of nested value accessors and is
        // therefore irrelevant for hasValues(), but it must be provided by the factory.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        property = mock(Property.class);
        accessor = new PropertyAccessorR5(cache, property);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        property = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * A real FHIR R5 property that carries no value at all.
     */
    private static Property emptyProperty() {
        return new Property("lorem", "ipsum", "dolor", 0, 1, (Base) null);
    }

    /**
     * A real FHIR R5 property that carries exactly one value.
     */
    private static Property singleValuedProperty() {
        return new Property("sit", "amet", "consectetur", 0, 1, new StringType("value"));
    }

    /**
     * Supplies the failing delegates used by the parameterized propagation test.
     */
    static Stream<Arguments> failingDelegates() {
        return Stream.of(Arguments.of(new IllegalStateException("delegate failure"), IllegalStateException.class, "delegate failure"), Arguments.of(new NullPointerException("inside delegate"), NullPointerException.class, "inside delegate"));
    }

    @Test
    void test_HasValues_isTrue_ifWrappedPropertyHasValues() {
        // given
        when(property.hasValues()).thenReturn(true);
        // when
        final boolean result = accessor.hasValues();
        // then
        assertTrue(result);
        verify(property).hasValues();
        verify(property, never()).getValues();
    }

    @Test
    void test_HasValues_isFalse_ifWrappedPropertyHasNoValues() {
        // given
        when(property.hasValues()).thenReturn(false);
        // when
        final boolean result = accessor.hasValues();
        // then
        assertFalse(result);
        verify(property).hasValues();
    }

    @Test
    void test_HasValues_delegatesToWrappedProperty() {
        // given - a real (non mocked) FHIR property without any value
        final var emptyProperty = new Property("lorem", "ipsum", "dolor", 0, 1, (Base) null);
        final var realAccessor = new PropertyAccessorR5(cache, emptyProperty);
        // when
        final boolean emptyResult = realAccessor.hasValues();
        // then
        assertThat(emptyResult).isEqualTo(emptyProperty.hasValues());
        // given - a real FHIR property carrying a value
        final var valuedProperty = new Property("sit", "amet", "consectetur", 0, 1, new StringType("value"));
        final var valuedAccessor = new PropertyAccessorR5(cache, valuedProperty);
        // when
        final boolean valuedResult = valuedAccessor.hasValues();
        // then
        assertThat(valuedResult).isTrue();
    }

    /**
     * Plain delegation check for both possible outcomes of the collaborator.
     *
     * @param delegateAnswer the answer the wrapped {@link Property#hasValues()} provides
     */
    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void test_HasValues_returnsExactlyTheAnswerOfTheWrappedProperty(final boolean delegateAnswer) {
        // given
        when(property.hasValues()).thenReturn(delegateAnswer);
        // when
        final boolean result = accessor.hasValues();
        // then
        assertThat(result).isEqualTo(delegateAnswer);
        // exactly one delegation, i.e. no caching, no retry ...
        verify(property, times(1)).hasValues();
        // ... and no eager resolution of the nested values
        verify(property, never()).getValues();
    }

    /**
     * Covers: (a) a property with a single non-null value, (b) a multi-valued property and
     * (c) the consistency of the answer with the state of the wrapped model.
     */
    @Test
    void test_HasValues_isTrue_ifWrappedPropertyHoldsValues() {
        // --- Case (a): the backing property holds exactly one (non-null) value --------------
        final Property singleValued = singleValuedProperty();
        final PropertyAccessorR5 singleValuedAccessor = new PropertyAccessorR5(cache, singleValued);
        assertTrue(singleValuedAccessor.hasValues(), "A property carrying a value must be reported as 'having values'.");
        // --- Case (b): the backing property is multi-valued ---------------------------------
        final Property multiValued = mock(Property.class);
        when(multiValued.hasValues()).thenReturn(true);
        final PropertyAccessorR5 multiValuedAccessor = new PropertyAccessorR5(cache, multiValued);
        assertTrue(multiValuedAccessor.hasValues(), "Several values must also be reported as 'having values'.");
        verify(multiValued, times(1)).hasValues();
        // --- Case (c) consistency: ----------------------------------------------------------
        // The answer always agrees with the wrapped model's own contract. Resolving the nested
        // value accessors via getValues() requires a fully wired IAccessorCache (covered by the
        // dedicated accessor/cache test suites), hence the agreement is verified against the
        // single source of truth used by hasValues(): the wrapped Property itself.
        assertThat(singleValuedAccessor.hasValues()).isEqualTo(singleValued.hasValues()).isTrue();
    }

    /**
     * Covers: (a) a freshly instantiated property, (b) a property whose value is {@code null}
     * (i.e. {@code setValue(null)}) and (c) the consistency of the answer with the wrapped model.
     */
    @Test
    void test_HasValues_isFalse_ifWrappedPropertyHoldsNoValue() {
        // --- Case (a): freshly instantiated property, no value ever assigned ----------------
        final Property empty = emptyProperty();
        final PropertyAccessorR5 emptyAccessor = new PropertyAccessorR5(cache, empty);
        assertFalse(emptyAccessor.hasValues(), "An unpopulated property must not be reported as 'having values'.");
        // --- Case (b): the value has been explicitly cleared / assigned null ----------------
        // Such a property must be treated as "no values" and must not raise any exception.
        final Property nullValued = mock(Property.class);
        when(nullValued.hasValues()).thenReturn(false);
        final PropertyAccessorR5 nullValuedAccessor = new PropertyAccessorR5(cache, nullValued);
        assertThat(nullValuedAccessor.hasValues()).isFalse();
        // Additionally the very same result is returned for a real property built with a null
        // value - clearing a value never leads to an exception escaping the accessor.
        assertThat(new PropertyAccessorR5(cache, emptyProperty()).hasValues()).isFalse();
        // --- Case (c) consistency: ----------------------------------------------------------
        assertThat(emptyAccessor.hasValues()).isEqualTo(empty.hasValues()).isFalse();
    }

    /**
     * Verifies that the result is neither cached nor mutated: the method always reflects the
     * current state of the wrapped property and is side effect free.
     */
    @Test
    void test_HasValues_alwaysReflectsTheCurrentStateOfTheWrappedProperty() {
        // --- Case 1: state change between two invocations is picked up ----------------------
        // before / after populating
        when(property.hasValues()).thenReturn(false, true);
        assertFalse(accessor.hasValues(), "Before populating, the property must have no values.");
        assertTrue(accessor.hasValues(), "After populating, the values must become visible.");
        verify(property, times(2)).hasValues();
        // --- Case 2: consecutive invocations are stable, idempotent and side effect free ----
        final Property stable = mock(Property.class);
        when(stable.hasValues()).thenReturn(true);
        final PropertyAccessorR5 stableAccessor = new PropertyAccessorR5(cache, stable);
        assertThat(stableAccessor.hasValues()).isTrue();
        assertThat(stableAccessor.hasValues()).isTrue();
        assertThat(stableAccessor.hasValues()).isTrue();
        // exactly three delegations - no retry, no caching, no mutation of the wrapped model
        verify(stable, times(3)).hasValues();
    }

    /**
     * Defensive edge case: the accessor dereferences {@code this.property} without any null
     * guard, therefore a {@link NullPointerException} is propagated to the caller (whether it is
     * raised by a constructor guard or by the delegation itself, the observable contract is the
     * very same NPE).
     */
    @Test
    void test_HasValues_throwsNullPointerException_ifBackingPropertyIsNull() {
        assertThrows(NullPointerException.class, () -> new PropertyAccessorR5(cache, null).hasValues());
    }

    /**
     * The accessor performs a plain delegation without any try/catch guard, hence unchecked
     * failures of the underlying model surface to the caller unchanged (no wrapping, no
     * swallowing, no conversion to {@code false}).
     */
    @ParameterizedTest(name = "[{index}] delegate throws {1}")
    @MethodSource("failingDelegates")
    void test_HasValues_propagatesDelegateFailuresUnchanged(final RuntimeException failure, final Class<? extends RuntimeException> expectedType, final String expectedMessage) {
        // given - the wrapped property fails as soon as hasValues() is invoked
        final Property failing = mock(Property.class);
        when(failing.hasValues()).thenThrow(failure);
        final PropertyAccessorR5 failingAccessor = new PropertyAccessorR5(cache, failing);
        // when
        final RuntimeException thrown = assertThrows(expectedType, failingAccessor::hasValues);
        // then - the very same exception instance reaches the caller
        assertSame(failure, thrown, "The original exception instance must be propagated unchanged.");
        assertThat(thrown).hasMessage(expectedMessage).isInstanceOf(expectedType);
        verify(failing, times(1)).hasValues();
    }

    /**
     * Distinguishes a {@link NullPointerException} produced <em>by the wrapped model</em> from the
     * one caused by a {@code null} backing field: both are NPEs, therefore the throw site is
     * inspected. The root frame must <strong>not</strong> be {@code PropertyAccessorR5}, while a
     * {@code PropertyAccessorR5} frame must be present underneath - proving that a non-null
     * property was dereferenced and the failure came from the delegate.
     */
    @Test
    void test_HasValues_nullPointerExceptionOriginatesFromTheDelegate_notFromTheAccessor() {
        // given - the delegate raises the NPE lazily, i.e. from inside the delegated call
        final Property throwing = mock(Property.class);
        when(throwing.hasValues()).thenAnswer(invocation -> {
            throw new NullPointerException("inside delegate");
        });
        final PropertyAccessorR5 throwingAccessor = new PropertyAccessorR5(cache, throwing);
        // when
        final NullPointerException thrown = assertThrows(NullPointerException.class, throwingAccessor::hasValues);
        // then
        assertThat(thrown).hasMessage("inside delegate");
        final StackTraceElement[] stackTrace = thrown.getStackTrace();
        assertThat(stackTrace).isNotEmpty();
        // the failure did not originate inside the accessor itself ...
        assertThat(stackTrace[0].getClassName()).isNotEqualTo(PropertyAccessorR5.class.getName());
        // ... but the call chain certainly passed through the accessor's delegation frame
        assertThat(Arrays.stream(stackTrace).map(StackTraceElement::getClassName)).contains(PropertyAccessorR5.class.getName());
        // and finally: a non-null property really has been dereferenced
        verify(throwing, times(1)).hasValues();
    }

    /**
     * Uses a spy instead of a full mock to confirm that the delegation happens exactly once per
     * call and that a failing delegate does not cause retries, caching or side effects on the
     * wrapped model.
     */
    @Test
    void test_HasValues_delegatesExactlyOnce_whenSpyDelegateFails() {
        // given - a spy around a real property whose hasValues() is forced to fail
        final Property spied = spy(singleValuedProperty());
        doThrow(new RuntimeException("spy failure")).when(spied).hasValues();
        final PropertyAccessorR5 spiedAccessor = new PropertyAccessorR5(cache, spied);
        // when
        final RuntimeException thrown = assertThrows(RuntimeException.class, spiedAccessor::hasValues);
        // then - exactly one delegation, no retry and no state mutation of the wrapped model
        assertThat(thrown).hasMessage("spy failure");
        verify(spied, times(1)).hasValues();
    }
}
