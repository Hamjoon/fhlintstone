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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r5.model.DataType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.util.Optional;
import java.util.stream.Stream;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.IntegerType;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.UriType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.hl7.fhir.r4.model.Type;
import org.hl7.fhir.r4.model.Type;
import org.hl7.fhir.r4.model.Type;

@ExtendWith(MockitoExtension.class)
class ConceptPropertyComponentAccessorR5_getValue_Test {

    /**
     * The wrapped FHIR R5 element (dependency of the target class).
     */
    private ConceptPropertyComponent property;

    /**
     * The accessor cache / factory handed over to the target class.
     */
    private IAccessorCache cache;

    /**
     * The value element returned by {@code property.getValue()}.
     */
    private DataType value;

    /**
     * The accessor the cache is expected to deliver for the value element.
     */
    private ITypeAccessor wrappedValue;

    /**
     * The object under test.
     */
    private ConceptPropertyComponentAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: the collaborators of ConceptPropertyComponentAccessorR5
        property = mock(ConceptPropertyComponent.class);
        cache = mock(IAccessorCache.class);
        value = mock(DataType.class);
        wrappedValue = mock(ITypeAccessor.class);
        accessor = new ConceptPropertyComponentAccessorR5(cache, property);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        wrappedValue = null;
        value = null;
        cache = null;
        property = null;
    }

    /**
     * Creates a <b>real</b> {@link ConceptPropertyComponent} whose {@code value[x]} member is
     * populated with the handed over FHIR data type instance.
     */
//     private static ConceptPropertyComponent propertyWith(org.hl7.fhir.r5.model.Type valueElement) throws Exception {
//         final ConceptPropertyComponent component = new ConceptPropertyComponent();
//         component.setValue(valueElement);
//         return component;
//     }

    /**
     * Small convenience builder for a populated {@link StringType}.
     */
    private static StringType stringType(final String content) {
        final StringType result = new StringType();
        result.setValue(content);
        return result;
    }

    /**
     * Fixture provider: real components carrying a value element of different FHIR types.
     * (The concrete runtime type is irrelevant for {@code getValue()} – it is generic over
     * any FHIR {@code Type}.)
     */
    static Stream<Arguments> populatedValueElements() throws Exception {
        final StringType stringValue = stringType("some string value");
        final BooleanType booleanValue = new BooleanType();
        booleanValue.setValue(Boolean.TRUE);
        final UriType uriValue = new UriType();
        uriValue.setValue("http://example.org/value");
        final IntegerType integerValue = new IntegerType();
        integerValue.setValue(Integer.valueOf(42));
        return Stream.of(Arguments.of("StringType", propertyWith(stringValue)), Arguments.of("BooleanType", propertyWith(booleanValue)), Arguments.of("UriType", propertyWith(uriValue)), Arguments.of("IntegerType", propertyWith(integerValue)));
    }

    /**
     * Fixture provider: different runtime failures of the cache resolution.
     */
    static Stream<Arguments> cacheFailures() throws Exception {
        return Stream.of(Arguments.of("IllegalArgumentException", propertyWith(new IntegerType()), new IllegalArgumentException("No accessor registered for de.fhlintstone.accessors.model.IntegerTypeAccessorR5")), Arguments.of("IllegalStateException", propertyWith(stringType("some string value")), new IllegalStateException("Accessor cache is closed")), Arguments.of("ClassCastException", propertyWith(new BooleanType()), new ClassCastException("Cannot cast CodeSystem.ConceptPropertyComponent.Type accessor to ITypeAccessor")));
    }

    /**
     * Fixture provider: value elements that exist but carry no inner content.
     */
    static Stream<Arguments> presentButEmptyValueElements() throws Exception {
        // element present, inner value == null
        final IntegerType emptyInteger = new IntegerType();
        // no booleanValue assigned
        final BooleanType emptyBoolean = new BooleanType();
        // only metadata attached
        final StringType metadataOnly = new StringType();
        metadataOnly.setId("v-1");
        return Stream.of(Arguments.of("empty IntegerType", propertyWith(emptyInteger)), Arguments.of("empty BooleanType", propertyWith(emptyBoolean)), Arguments.of("StringType with id only", propertyWith(metadataOnly)));
    }

    @Test
    void test_GetValue_WithoutValue() {
        // GIVEN
        when(property.hasValue()).thenReturn(false);
        // WHEN
        final var result = accessor.getValue();
        // THEN
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetValue_WithValue() {
        // GIVEN
        when(property.hasValue()).thenReturn(true);
        when(property.getValue()).thenReturn(value);
        when(cache.getAccessor(value, ITypeAccessor.class)).thenReturn(wrappedValue);
        // WHEN
        final var result = accessor.getValue();
        // THEN
        assertThat(result).contains(wrappedValue);
    }

    @ParameterizedTest(name = "[{index}] value element of type {0}")
    @MethodSource("populatedValueElements")
    @DisplayName("A populated property is resolved through the cache into an ITypeAccessor")
    void testGetValueWhenPropertyHasValue(String valueTypeLabel, ConceptPropertyComponent populatedProperty) throws Exception {
        // GIVEN
        when(cache.getAccessor(any(), eq(ITypeAccessor.class))).thenReturn(wrappedValue);
        property = populatedProperty;
        accessor = new ConceptPropertyComponentAccessorR5(cache, property);
        // sanity check of the fixture: the value element really exists
        assertThat(property.hasValue()).isTrue();
        // WHEN
        final Optional<ITypeAccessor> result = accessor.getValue();
        // THEN
        assertThat(result).isPresent();
        assertThat(result).contains(wrappedValue);
        // the cache has to be asked for exactly the element that is stored inside the property
        verify(cache).getAccessor(eq(property.getValue()), eq(ITypeAccessor.class));
    }

    /**
     * Default/empty state: a freshly created component has no value element at all.
     */
    @Test
    @DisplayName("A brand new (empty) component yields Optional.empty() and never touches the cache")
    void testGetValueWhenPropertyIsEmpty() throws Exception {
        // GIVEN – re-initialise the fixtures with a real, completely empty component
        property = new ConceptPropertyComponent();
        accessor = new ConceptPropertyComponentAccessorR5(cache, property);
        // WHEN
        final Optional<ITypeAccessor> result = accessor.getValue();
        // THEN
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        verifyNoInteractions(cache);
    }

    /**
     * Boundary case: a value was set and removed again. HAPI's generated setter for choice
     * elements rejects {@code null}, therefore the "cleared" state is simulated with a stub.
     */
    @Test
    @DisplayName("A component whose value has been cleared again yields Optional.empty()")
    void testGetValueWhenValueWasSetAndClearedAgain() {
        // GIVEN
        final ConceptPropertyComponent cleared = mock(ConceptPropertyComponent.class);
        when(cleared.hasValue()).thenReturn(false);
        property = cleared;
        accessor = new ConceptPropertyComponentAccessorR5(cache, property);
        // WHEN
        final Optional<ITypeAccessor> result = accessor.getValue();
        // THEN
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    /**
     * Realistic deserialization scenario: other members are present, {@code value} is absent.
     */
    @Test
    @DisplayName("A deserialized component without a 'value' member yields Optional.empty()")
    void testGetValueWhenDeserializedPropertyHasNoValueMember() throws Exception {
        // GIVEN – only sibling members (url/system/...) are populated
        final ConceptPropertyComponent parsed = new ConceptPropertyComponent();
        parsed.setUrl("http://example.org/fhir/CodeSystem/example#property");
        property = parsed;
        accessor = new ConceptPropertyComponentAccessorR5(cache, property);
        // WHEN
        final Optional<ITypeAccessor> result = accessor.getValue();
        // THEN
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    /**
     * Repeated invocation must be side-effect free and always delegate to the cache.
     */
    @Test
    @DisplayName("Two consecutive calls return the very same cached accessor instance")
    void testGetValueIsIdempotentAndDelegatesToTheCacheOnEveryCall() throws Exception {
        // GIVEN
        final StringType stable = stringType("stable");
        property = propertyWith(stable);
        accessor = new ConceptPropertyComponentAccessorR5(cache, property);
        when(cache.getAccessor(any(), eq(ITypeAccessor.class))).thenReturn(wrappedValue);
        // WHEN
        final Optional<ITypeAccessor> first = accessor.getValue();
        final Optional<ITypeAccessor> second = accessor.getValue();
        // THEN
        assertThat(first).contains(wrappedValue);
        assertThat(second).contains(wrappedValue);
        assertThat(first.get()).isSameAs(second.get());
        verify(cache, times(2)).getAccessor(eq(stable), eq(ITypeAccessor.class));
    }

    /**
     * Error/boundary path: {@code Optional.of(null)} is not allowed by the JDK.
     */
    @Test
    @DisplayName("A cache that cannot resolve an accessor causes a NullPointerException")
    void testGetValueWhenCacheReturnsNullThrowsNullPointerException() throws Exception {
        // GIVEN
        property = propertyWith(stringType("x"));
        accessor = new ConceptPropertyComponentAccessorR5(cache, property);
        when(cache.getAccessor(any(), eq(ITypeAccessor.class))).thenReturn(null);
        // WHEN / THEN – documented failure mode of the current implementation
        assertThrows(NullPointerException.class, () -> accessor.getValue());
    }

    /**
     * The method reads the <i>live</i> value of the wrapped property, not a snapshot.
     */
    @Test
    @DisplayName("Replacing the value element changes the result of subsequent calls")
    void testGetValueAlwaysReadsTheLiveValueOfTheWrappedProperty() throws Exception {
        // GIVEN
        final StringType firstValue = stringType("first");
        final StringType secondValue = stringType("second");
        final ITypeAccessor firstAccessor = mock(ITypeAccessor.class);
        final ITypeAccessor secondAccessor = mock(ITypeAccessor.class);
        property = propertyWith(firstValue);
        accessor = new ConceptPropertyComponentAccessorR5(cache, property);
        when(cache.getAccessor(eq(firstValue), eq(ITypeAccessor.class))).thenReturn(firstAccessor);
        when(cache.getAccessor(eq(secondValue), eq(ITypeAccessor.class))).thenReturn(secondAccessor);
        // WHEN – first read, then the wrapped value is replaced
        final Optional<ITypeAccessor> beforeChange = accessor.getValue();
        property.setValue(secondValue);
        final Optional<ITypeAccessor> afterChange = accessor.getValue();
        // THEN
        assertThat(beforeChange).contains(firstAccessor);
        assertThat(afterChange).contains(secondAccessor);
        verify(cache).getAccessor(eq(firstValue), eq(ITypeAccessor.class));
        verify(cache).getAccessor(eq(secondValue), eq(ITypeAccessor.class));
    }

    /**
     * Defensive-programming gap: no null check on the wrapped backbone element.
     */
    @Test
    @DisplayName("A null property leads to a NullPointerException before any cache interaction")
    void testGetValueWithNullWrappedPropertyThrowsNullPointerException() {
        // WHEN / THEN – construction plus first call must blow up on 'this.property.hasValue()'
        assertThrows(NullPointerException.class, () -> {
            final ConceptPropertyComponentAccessorR5 withNullProperty = new ConceptPropertyComponentAccessorR5(cache, (ConceptPropertyComponent) null);
            withNullProperty.getValue();
        });
        // the failure happens strictly before the cache is reached
        verifyNoInteractions(cache);
    }

    /**
     * {@code hasValue() == true} but the inherited cache reference was never injected.
     */
    @Test
    @DisplayName("An uninitialized cache causes a NullPointerException in the then-branch")
    void testGetValueWhenCacheIsNotInitializedAndPropertyHasValue() throws Exception {
        // GIVEN
        final ConceptPropertyComponent populated = propertyWith(stringType("http://terminology.hl7.org/CodeSystem/v3-ActCode#IMP"));
        final ConceptPropertyComponentAccessorR5 withoutCache = new ConceptPropertyComponentAccessorR5((IAccessorCache) null, populated);
        // WHEN / THEN – the chained call getCache().getAccessor(...) dereferences null
        assertThrows(NullPointerException.class, () -> withoutCache.getValue());
    }

    /**
     * Complement: the else-branch never dereferences the (null) cache.
     */
    @Test
    @DisplayName("An uninitialized cache is harmless as long as no value element is present")
    void testGetValueWhenCacheIsNotInitializedAndPropertyIsEmpty() throws Exception {
        // GIVEN
        final ConceptPropertyComponent empty = new ConceptPropertyComponent();
        final ConceptPropertyComponentAccessorR5 withoutCache = new ConceptPropertyComponentAccessorR5((IAccessorCache) null, empty);
        // WHEN – must not throw, the else-branch is taken
        final Optional<ITypeAccessor> result = withoutCache.getValue();
        // THEN
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("cacheFailures")
    @DisplayName("Runtime exceptions of the cache are propagated unchanged")
    void testGetValuePropagatesExceptionsThrownByCacheLookup(String label, ConceptPropertyComponent populatedProperty, RuntimeException failure) throws Exception {
        // GIVEN
        when(cache.getAccessor(any(), eq(ITypeAccessor.class))).thenThrow(failure);
        property = populatedProperty;
        accessor = new ConceptPropertyComponentAccessorR5(cache, property);
        // WHEN
        final RuntimeException thrown = assertThrows(RuntimeException.class, () -> accessor.getValue());
        // THEN – same type, same instance, same message: nothing is swallowed or converted
        assertThat(thrown).isSameAs(failure);
        assertThat(thrown).isExactlyInstanceOf(failure.getClass());
        assertThat(thrown).hasMessage(failure.getMessage());
        verify(cache).getAccessor(eq(property.getValue()), eq(ITypeAccessor.class));
    }

    /**
     * Per-value-type failure isolation: the failure depends only on the cache behaviour.
     */
    @Test
    @DisplayName("A failing lookup for one value type leaves the component reusable")
    void testGetValueIsolatesCacheFailuresPerValueType() throws Exception {
        // GIVEN
        final UriType uriValue = new UriType();
        uriValue.setValue("http://example.org/value");
        final StringType okValue = stringType("ok");
        property = propertyWith(uriValue);
        accessor = new ConceptPropertyComponentAccessorR5(cache, property);
        when(cache.getAccessor(isA(UriType.class), eq(ITypeAccessor.class))).thenThrow(new UnsupportedOperationException("no accessor registered for UriType"));
        when(cache.getAccessor(isA(StringType.class), eq(ITypeAccessor.class))).thenReturn(wrappedValue);
        // WHEN – the first lookup fails ...
        assertThrows(UnsupportedOperationException.class, () -> accessor.getValue());
        // ... and after replacing the value the second call succeeds
        property.setValue(okValue);
        final Optional<ITypeAccessor> result = accessor.getValue();
        // THEN
        assertThat(result).isNotEmpty();
        assertThat(result).contains(wrappedValue);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("presentButEmptyValueElements")
    @DisplayName("'Element present' – not 'content present' – decides the Optional")
    void testGetValueWithPresentButEmptyValueElement(String label, ConceptPropertyComponent componentWithEmptyElement) throws Exception {
        // GIVEN
        when(cache.getAccessor(any(), eq(ITypeAccessor.class))).thenReturn(wrappedValue);
        property = componentWithEmptyElement;
        accessor = new ConceptPropertyComponentAccessorR5(cache, property);
        // WHEN
        final Optional<ITypeAccessor> result = accessor.getValue();
        // THEN – no NoSuchElementException, the (empty) element is still resolved
        assertThat(property.hasValue()).isTrue();
        assertThat(result).isPresent();
        assertThat(result).contains(wrappedValue);
        verify(cache).getAccessor(eq(property.getValue()), eq(ITypeAccessor.class));
    }

    /**
     * Failure-recovery contract: a failed lookup must not invalidate the FHIR value.
     */
    @Test
    @DisplayName("After a failing lookup the value is intact and a retry succeeds")
    void testGetValueStaysRetryableAfterAFailingCacheLookup() throws Exception {
        // GIVEN
        final StringType stable = stringType("stable");
        property = propertyWith(stable);
        accessor = new ConceptPropertyComponentAccessorR5(cache, property);
        when(cache.getAccessor(any(), eq(ITypeAccessor.class))).thenThrow(new IllegalStateException("transient cache failure")).thenReturn(wrappedValue);
        // WHEN – the first attempt fails ...
        assertThrows(IllegalStateException.class, () -> accessor.getValue());
        // THEN – the underlying FHIR state is untouched ...
        assertThat(property.hasValue()).isTrue();
        assertThat(property.getValue()).isEqualTo(stable);
        // ... therefore a retry delivers the accessor
        assertThat(accessor.getValue()).contains(wrappedValue);
        verify(cache, times(2)).getAccessor(eq(stable), eq(ITypeAccessor.class));
    }

    /**
     * The guard condition itself is unguarded.
     */
    @Test
    @DisplayName("An exception thrown by hasValue() propagates directly")
    void testGetValueWhenHasValueEvaluationFails() {
        // GIVEN
        final ConceptPropertyComponent corrupted = mock(ConceptPropertyComponent.class);
        when(corrupted.hasValue()).thenThrow(new IllegalStateException("corrupted FHIR model"));
        accessor = new ConceptPropertyComponentAccessorR5(cache, corrupted);
        // WHEN / THEN
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> accessor.getValue());
        assertThat(thrown).hasMessage("corrupted FHIR model");
        // the cache is never queried
        verifyNoInteractions(cache);
    }

    /**
     * Second unguarded dereference inside the then-branch.
     */
    @Test
    @DisplayName("An exception thrown by getValue() prevents the cache lookup")
    void testGetValueWhenValueGetterExplodes() {
        // GIVEN
        final ConceptPropertyComponent inconsistent = mock(ConceptPropertyComponent.class);
        when(inconsistent.hasValue()).thenReturn(true);
        when(inconsistent.getValue()).thenThrow(new NullPointerException("internally inconsistent"));
        accessor = new ConceptPropertyComponentAccessorR5(cache, inconsistent);
        // WHEN / THEN
        final NullPointerException thrown = assertThrows(NullPointerException.class, () -> accessor.getValue());
        assertThat(thrown).hasMessage("internally inconsistent");
        // getAccessor(...) is never invoked – not even with a null argument
        verify(cache, never()).getAccessor(any(), eq(ITypeAccessor.class));
    }
}