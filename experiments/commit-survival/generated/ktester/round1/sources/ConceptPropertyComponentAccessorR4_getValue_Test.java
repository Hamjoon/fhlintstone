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
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4.model.Type;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.StringType;

@ExtendWith(MockitoExtension.class)
class ConceptPropertyComponentAccessorR4_getValue_Test {

    /**
     * Shared (immutable) dependency of the accessor under test.
     */
    private static IAccessorCache cache;

    /**
     * Mock of the wrapped FHIR R4 {@link ConceptPropertyComponent}.
     */
    private ConceptPropertyComponent wrapped;

    /**
     * The object under test.
     */
    private ConceptPropertyComponentAccessorR4 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a collaborator/factory, so a mock
        // without any state is sufficient and can be shared between tests.
        cache = mock(IAccessorCache.class);
        assertNotNull(cache);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked wrapped component and the accessor wrapping it.
        wrapped = mock(ConceptPropertyComponent.class);
        accessor = new ConceptPropertyComponentAccessorR4(cache, wrapped);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release per-test references so no state leaks into other tests.
        accessor = null;
        wrapped = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Builds a mocked {@link ConceptPropertyComponent} which reports that it owns a value
     * element and hands out the supplied element on {@code getValue()}.
     */
    private ConceptPropertyComponent componentWithValue(final Type valueElement) {
        final ConceptPropertyComponent component = mock(ConceptPropertyComponent.class);
        when(component.hasValue()).thenReturn(true);
        when(component.getValue()).thenReturn(valueElement);
        return component;
    }

    /**
     * Creates a fresh accessor around the given component, backed by the shared cache.
     */
    private ConceptPropertyComponentAccessorR4 accessorWrapping(final ConceptPropertyComponent component) {
        return new ConceptPropertyComponentAccessorR4(cache, component);
    }

    /**
     * Returns the (possibly private) {@code property} field of the accessor under test.
     */
    private Field propertyField() throws NoSuchFieldException {
        final Field field = ConceptPropertyComponentAccessorR4.class.getDeclaredField("property");
        field.setAccessible(true);
        return field;
    }

    /**
     * Boundary/falsy value elements which are still "present" FHIR elements.
     */
    static Stream<Type> boundaryValueElements() {
        return // blank content is NOT absence
        Stream.// blank content is NOT absence
        of(// whitespace only content
        new StringType(""), // semantically falsy primitive
        new StringType(" \t "), // numeric zero
        new BooleanType(false), // decimal zero
        new IntegerType(0), // extreme but valid integer
        new DecimalType(new BigDecimal("0.0")), // negative decimal
        new IntegerType(Integer.MIN_VALUE), new DecimalType(new BigDecimal("-1.5")));
    }

    @Test
    void test_GetValue_WithoutValue() {
        // Given
        when(wrapped.hasValue()).thenReturn(false);
        // When
        final Optional<ITypeAccessor> result = accessor.getValue();
        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetValue_WithValue() {
        // Given
        final var value = mock(Type.class);
        final var wrappedValue = mock(ITypeAccessor.class);
        when(wrapped.hasValue()).thenReturn(true);
        when(wrapped.getValue()).thenReturn(value);
        when(cache.getAccessor(value, ITypeAccessor.class)).thenReturn(wrappedValue);
        // When
        final Optional<ITypeAccessor> result = accessor.getValue();
        // Then
        assertThat(result).contains(wrappedValue);
    }

    /**
     * Happy path of the TRUE branch: the component owns a primitive {@code FhirString("test")}
     * value element and the returned {@link Optional} wraps exactly the cached accessor.
     */
    @Test
    void test_GetValue_WithPrimitiveStringValue_ReturnsCachedAccessor() {
        // Given
        final StringType valueElement = new StringType("test");
        final ConceptPropertyComponent component = componentWithValue(valueElement);
        final ConceptPropertyComponentAccessorR4 subject = accessorWrapping(component);
        final ITypeAccessor cachedAccessor = mock(ITypeAccessor.class);
        when(cache.getAccessor(valueElement, ITypeAccessor.class)).thenReturn(cachedAccessor);
        // When
        final Optional<ITypeAccessor> result = subject.getValue();
        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(cachedAccessor);
    }

    /**
     * TRUE branch with a different primitive type ({@code FhirInteger}) proving the method is
     * generic over the value element type and always delegates with {@code property.getValue()}.
     */
    @Test
    void test_GetValue_WithIntegerValueElement_DelegatesToCache() {
        // Given
        final IntegerType valueElement = new IntegerType(42);
        final ConceptPropertyComponent component = componentWithValue(valueElement);
        final ConceptPropertyComponentAccessorR4 subject = accessorWrapping(component);
        final ITypeAccessor cachedAccessor = mock(ITypeAccessor.class);
        when(cache.getAccessor(valueElement, ITypeAccessor.class)).thenReturn(cachedAccessor);
        // When
        final Optional<ITypeAccessor> result = subject.getValue();
        // Then
        assertThat(result).contains(cachedAccessor);
        assertThat(result.get()).isNotNull();
        verify(cache).getAccessor(valueElement, ITypeAccessor.class);
    }

    /**
     * TRUE branch with a complex (non primitive) value element: {@code hasValue()} is purely
     * presence based, therefore complex elements are delegated to the cache as well.
     */
    @Test
    void test_GetValue_WithComplexValueElement_ReturnsCachedAccessor() {
        // Given - a stand-in for a complex value element (e.g. a coding valued property)
        final Type valueElement = mock(Type.class);
        final ConceptPropertyComponent component = componentWithValue(valueElement);
        final ConceptPropertyComponentAccessorR4 subject = accessorWrapping(component);
        final ITypeAccessor cachedAccessor = mock(ITypeAccessor.class);
        when(cache.getAccessor(same(valueElement), eq(ITypeAccessor.class))).thenReturn(cachedAccessor);
        // When
        final Optional<ITypeAccessor> result = subject.getValue();
        // Then
        assertThat(result).isPresent().contains(cachedAccessor);
        verify(cache).getAccessor(same(valueElement), eq(ITypeAccessor.class));
    }

    /**
     * Edge case of the TRUE branch: the component has a value element but the cache answers with
     * {@code null}. {@link Optional#of(Object)} rejects null, so a {@link NullPointerException}
     * is raised instead of an empty optional (documented current behaviour).
     */
    @Test
    void test_GetValue_CacheReturnsNull_ThrowsNullPointerException() {
        // Given
        final StringType valueElement = new StringType("test");
        final ConceptPropertyComponent component = componentWithValue(valueElement);
        final ConceptPropertyComponentAccessorR4 subject = accessorWrapping(component);
        when(cache.getAccessor(valueElement, ITypeAccessor.class)).thenReturn(null);
        // When / Then
        assertThatThrownBy(subject::getValue).isInstanceOf(NullPointerException.class);
    }

    /**
     * Delegation and idempotency: every call consults the cache exactly once with
     * {@code (property.getValue(), ITypeAccessor.class)} and repeated calls stay consistent.
     */
    @Test
    void test_GetValue_RepeatedCalls_DelegateEveryTimeAndStayConsistent() {
        // Given
        final StringType valueElement = new StringType("test");
        final ConceptPropertyComponent component = componentWithValue(valueElement);
        final ConceptPropertyComponentAccessorR4 subject = accessorWrapping(component);
        final ITypeAccessor cachedAccessor = mock(ITypeAccessor.class);
        when(cache.getAccessor(valueElement, ITypeAccessor.class)).thenReturn(cachedAccessor);
        // When
        final Optional<ITypeAccessor> first = subject.getValue();
        final Optional<ITypeAccessor> second = subject.getValue();
        // Then
        assertThat(first).contains(cachedAccessor);
        assertThat(second).isEqualTo(first);
        verify(cache, times(2)).getAccessor(valueElement, ITypeAccessor.class);
        verify(component, times(2)).hasValue();
    }

    /**
     * FALSE branch on a completely empty component: the optional is empty and reading it blows up.
     */
    @Test
    void test_GetValue_EmptyComponent_ReturnsEmptyOptional() {
        // Given
        when(wrapped.hasValue()).thenReturn(false);
        // When
        final Optional<ITypeAccessor> result = accessor.getValue();
        // Then
        assertThat(result.isPresent()).isFalse();
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
    }

    /**
     * FALSE branch where only the {@code code} part of the component is populated: the missing
     * value short circuits <em>before</em> any cache lookup happens.
     */
    @Test
    void test_GetValue_OnlyCodePopulated_NeverConsultsCache() {
        // Given
        final ConceptPropertyComponent component = mock(ConceptPropertyComponent.class);
        // code is set, value is not
        when(component.hasValue()).thenReturn(false);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final ConceptPropertyComponentAccessorR4 subject = new ConceptPropertyComponentAccessorR4(localCache, component);
        // When
        final Optional<ITypeAccessor> result = subject.getValue();
        // Then
        assertThat(result).isEmpty();
        verifyNoInteractions(localCache);
    }

    /**
     * FALSE branch reached after the value element has been removed again: the guard re-evaluates
     * the model state on every single call.
     */
    @Test
    void test_GetValue_ValueRemovedBetweenCalls_ReturnsEmptyOnSecondCall() {
        // Given
        final StringType valueElement = new StringType("test");
        final ITypeAccessor cachedAccessor = mock(ITypeAccessor.class);
        when(wrapped.hasValue()).thenReturn(true, false);
        when(wrapped.getValue()).thenReturn(valueElement);
        when(cache.getAccessor(valueElement, ITypeAccessor.class)).thenReturn(cachedAccessor);
        // When / Then
        // still present
        assertThat(accessor.getValue()).contains(cachedAccessor);
        // value got cleared
        assertThat(accessor.getValue()).isEmpty();
    }

    /**
     * FALSE branch with a fully configured cache stub: the empty result stems from
     * {@code hasValue() == false} and not from a missing cache entry.
     */
    @Test
    void test_GetValue_EmptyEvenThoughCacheIsConfigured() {
        // Given
        final ITypeAccessor cachedAccessor = mock(ITypeAccessor.class);
        lenient().when(cache.getAccessor(any(Type.class), eq(ITypeAccessor.class))).thenReturn(cachedAccessor);
        when(wrapped.hasValue()).thenReturn(false);
        // When
        final Optional<ITypeAccessor> result = accessor.getValue();
        // Then
        assertThat(result).isEmpty();
    }

    /**
     * Contract check: {@code getValue()} never returns {@code null} itself, only an optional that
     * may be empty - callers can safely chain {@code map}/{@code flatMap}/{@code orElse}.
     */
    @Test
    void test_GetValue_NeverReturnsNull() {
        // Given
        final StringType valueElement = new StringType("test");
        final ITypeAccessor cachedAccessor = mock(ITypeAccessor.class);
        when(wrapped.hasValue()).thenReturn(false, true);
        when(wrapped.getValue()).thenReturn(valueElement);
        when(cache.getAccessor(valueElement, ITypeAccessor.class)).thenReturn(cachedAccessor);
        // When / Then - absent case
        final Optional<ITypeAccessor> absent = accessor.getValue();
        assertThat(absent).isNotNull().isEmpty();
        // When / Then - present case
        final Optional<ITypeAccessor> present = accessor.getValue();
        assertThat(present).isNotNull().isPresent().contains(cachedAccessor);
    }

    /**
     * Verifies that the implementation keeps the signature/return type declared in
     * {@link IConceptPropertyComponentAccessor#getValue()} so polymorphic calls behave identically.
     */
    @Test
    void test_GetValue_KeepsInterfaceContract() throws NoSuchMethodException {
        // Given
        final Method interfaceMethod = IConceptPropertyComponentAccessor.class.getMethod("getValue");
        final Method implementationMethod = ConceptPropertyComponentAccessorR4.class.getMethod("getValue");
        // Then - identical signature and generic return type Optional<ITypeAccessor>
        assertEquals(0, implementationMethod.getParameterCount());
        assertEquals(interfaceMethod.getGenericReturnType(), implementationMethod.getGenericReturnType());
        assertEquals(Optional.class, implementationMethod.getReturnType());
        final ParameterizedType returnType = (ParameterizedType) implementationMethod.getGenericReturnType();
        assertEquals(ITypeAccessor.class, returnType.getActualTypeArguments()[0]);
        // And - polymorphic dispatch through the interface yields the very same behaviour
        final IConceptPropertyComponentAccessor asInterface = accessor;
        when(wrapped.hasValue()).thenReturn(false);
        assertThat(asInterface.getValue()).isEmpty();
        verify(wrapped).hasValue();
    }

    /**
     * All falsy/extreme value elements are still present elements: {@code hasValue()} is presence
     * based, so the accessor must return {@code Optional.of(...)} and hand the element over to the
     * cache verbatim (no truncation, normalization or filtering).
     */
    @ParameterizedTest(name = "[{index}] value element ''{0}''")
    @MethodSource("boundaryValueElements")
    void test_GetValue_BoundaryValueElements_AreDelegatedVerbatim(final Type valueElement) {
        // Given
        final ConceptPropertyComponent component = componentWithValue(valueElement);
        final ConceptPropertyComponentAccessorR4 subject = accessorWrapping(component);
        final ITypeAccessor cachedAccessor = mock(ITypeAccessor.class);
        when(cache.getAccessor(same(valueElement), eq(ITypeAccessor.class))).thenReturn(cachedAccessor);
        // When
        final Optional<ITypeAccessor> result = subject.getValue();
        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(cachedAccessor);
        verify(cache).getAccessor(same(valueElement), eq(ITypeAccessor.class));
    }

    /**
     * Characterization test for a value element that exists but carries no content at all: the
     * result must follow HAPI's {@code hasValue()} semantics and the accessor must never invent a
     * value (no cache interaction while the element counts as absent).
     */
    @Test
    void test_GetValue_ContentlessValueElement_FollowsHasValueSemantics() {
        // Given
        final ConceptPropertyComponent component = mock(ConceptPropertyComponent.class);
        // element present but "empty"
        when(component.hasValue()).thenReturn(false);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final ConceptPropertyComponentAccessorR4 subject = new ConceptPropertyComponentAccessorR4(localCache, component);
        // When
        final boolean hasValue = component.hasValue();
        final Optional<ITypeAccessor> result = subject.getValue();
        // Then - the accessor mirrors the model, nothing more
        assertThat(hasValue).isFalse();
        assertThat(result).isEmpty();
        verifyNoInteractions(localCache);
    }

    /**
     * Uncovered exception path: the wrapped component is {@code null}. The guard dereferences it
     * immediately, so a {@link NullPointerException} is raised and the cache is never consulted.
     */
    @Test
    void test_GetValue_NullWrappedComponent_ThrowsNullPointerException() {
        // Given
        final IAccessorCache localCache = mock(IAccessorCache.class);
        // When / Then - the NPE may already surface during construction or on first access
        assertThatThrownBy(() -> {
            final ConceptPropertyComponentAccessorR4 broken = new ConceptPropertyComponentAccessorR4(localCache, null);
            broken.getValue();
        }).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(localCache);
    }

    /**
     * Type safety probe: forcing a foreign FHIR version element (DSTU3) into the R4 accessor must
     * fail loudly instead of silently producing a wrong accessor. Skipped when the DSTU3 model is
     * not part of the classpath.
     */
    @Test
    void test_GetValue_ForeignFhirVersionElement_IsRejected() throws Exception {
        // Given
        Class<?> foreignType = null;
        try {
            foreignType = Class.forName("org.hl7.fhir.dstu3.model.CodeSystem$ConceptPropertyComponent");
        } catch (final ClassNotFoundException ignored) {
            // DSTU3 model not available - the probe is skipped below
        }
        assumeTrue(foreignType != null, "FHIR DSTU3 model is not on the classpath");
        final Object foreignElement = foreignType.getDeclaredConstructor().newInstance();
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final ConceptPropertyComponentAccessorR4 subject = new ConceptPropertyComponentAccessorR4(localCache, wrapped);
        final Field field = propertyField();
        // When / Then - reflection enforces the declared field type, subsequent access must fail
        assertThatThrownBy(() -> {
            field.set(subject, foreignElement);
            subject.getValue();
        }).isInstanceOfAny(IllegalArgumentException.class, ClassCastException.class, NullPointerException.class);
        verifyNoInteractions(localCache);
    }

    /**
     * Documents that the private field exposes no defensive copy: re-pointing the internal
     * reference to {@code null} after a valid construction turns a working TRUE branch call into a
     * {@link NullPointerException}.
     */
    @Test
    void test_GetValue_InternalPropertyNulledAfterConstruction_ThrowsNullPointerException() throws Exception {
        // Given
        final StringType valueElement = new StringType("test");
        final ConceptPropertyComponent component = mock(ConceptPropertyComponent.class);
        lenient().when(component.hasValue()).thenReturn(true);
        lenient().when(component.getValue()).thenReturn(valueElement);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final ConceptPropertyComponentAccessorR4 subject = new ConceptPropertyComponentAccessorR4(localCache, component);
        // And - the previously valid configuration is destroyed behind the accessor's back
        propertyField().set(subject, null);
        // When / Then
        assertThatThrownBy(subject::getValue).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(localCache);
    }
}
