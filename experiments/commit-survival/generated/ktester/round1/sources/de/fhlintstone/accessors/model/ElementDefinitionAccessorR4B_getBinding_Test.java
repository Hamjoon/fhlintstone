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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.withSettings;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.MissingResourceException;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.hl7.fhir.r4b.model.Extension;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.exceptions.misusing.PotentialStubbingProblem;
import org.hl7.fhir.r4b.model.Enumerations.BindingStrength;
import org.hl7.fhir.r4b.model.Enumerations.BindingStrength;
import org.hl7.fhir.r4b.model.Enumerations.BindingStrength;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4B_getBinding_Test {

    /**
     * Shared (static) dependency: the accessor cache / factory.
     */
    private static IAccessorCache sharedCache;

    /**
     * Per test fixtures.
     */
    private IAccessorCache cache;

    private ElementDefinition wrapped;

    private ElementDefinitionAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // A single, reusable cache instance is enough for the whole suite.
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh mocks for every test so that no state leaks between test cases.
        cache = mock(IAccessorCache.class);
        wrapped = mock(ElementDefinition.class);
        accessor = new ElementDefinitionAccessorR4B(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references so that nothing is kept alive between tests.
        accessor = null;
        wrapped = null;
        cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    /**
     * Builds a realistic R4B element definition carrying the given binding component.
     */
    private static ElementDefinition elementWithBinding(final ElementDefinitionBindingComponent binding) {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.gender");
        elementDefinition.setMin(1);
        elementDefinition.setMax("1");
        elementDefinition.setBinding(binding);
        return elementDefinition;
    }

    /**
     * Builds a realistic R4B element definition without any binding component.
     */
    private static ElementDefinition elementWithoutBinding() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name");
        elementDefinition.setMin(0);
        elementDefinition.setMax("*");
        return elementDefinition;
    }

    /**
     * A fully populated binding component ({@code strength = required}).
     */
    private static ElementDefinitionBindingComponent requiredBinding() {
        final ElementDefinitionBindingComponent binding = new ElementDefinitionBindingComponent();
        binding.setStrength(BindingStrength.REQUIRED);
        binding.setDescription("One of the following codes:");
        binding.setValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");
        return binding;
    }

    /**
     * Waits for a start gate without letting interruption noise escape into the test result.
     */
    private static void awaitQuietly(final CountDownLatch latch) {
        try {
            latch.await(60, TimeUnit.SECONDS);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Forces the (inherited) cache reference of an already constructed accessor to a given value.
     * Reflection is used because the field lives in the superclass and is private.
     */
    private static void injectCacheReference(final Object target, final IAccessorCache replacement) {
        for (Class<?> current = target.getClass(); current != null && current != Object.class; current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                if (IAccessorCache.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        field.set(target, replacement);
                        return;
                    } catch (final IllegalAccessException e) {
                        throw new IllegalStateException("Unable to inject the cache reference.", e);
                    }
                }
            }
        }
        Assumptions.assumeTrue(false, "No IAccessorCache field found in the accessor hierarchy - cannot simulate a null cache.");
    }

    static Stream<Arguments> elementsCarryingABinding() {
        final ElementDefinitionBindingComponent fullyPopulated = new ElementDefinitionBindingComponent();
        fullyPopulated.setStrength(BindingStrength.REQUIRED);
        fullyPopulated.setDescription("One of the following codes:");
        fullyPopulated.setValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");
        final ElementDefinitionBindingComponent partiallyPopulated = new ElementDefinitionBindingComponent();
        partiallyPopulated.setStrength(BindingStrength.EXAMPLE);
        final ElementDefinitionBindingComponent completelyEmpty = new ElementDefinitionBindingComponent();
        return Stream.of(Arguments.of("fully populated binding component", elementWithBinding(fullyPopulated)), Arguments.of("partially populated binding component (strength only)", elementWithBinding(partiallyPopulated)), Arguments.of("completely empty binding component", elementWithBinding(completelyEmpty)));
    }

    static Stream<Arguments> elementsWithoutABinding() {
        final ElementDefinition explicitlyCleared = elementWithBinding(new ElementDefinitionBindingComponent());
        // reset to null after a previous non-null assignment
        explicitlyCleared.setBinding(null);
        return Stream.of(Arguments.of("element without any binding component", elementWithoutBinding()), Arguments.of("element whose binding was explicitly cleared to null", explicitlyCleared));
    }

    static Stream<Arguments> additionalBindingShapes() {
        // (a) only an id is set
        final ElementDefinitionBindingComponent idOnly = new ElementDefinitionBindingComponent();
        idOnly.setId("binding-1");
        // (b) only an extension is set
        final ElementDefinitionBindingComponent extensionOnly = new ElementDefinitionBindingComponent();
        final Extension extension = new Extension();
        extension.setUrl("http://example.org/StructureDefinition/binding-extension");
        extensionOnly.addExtension(extension);
        // (c) strongest conformance level with a versioned canonical reference
        final ElementDefinitionBindingComponent fixedVersioned = new ElementDefinitionBindingComponent();
        fixedVersioned.setStrength(BindingStrength.FIXED);
        fixedVersioned.setValueSet("http://hl7.org/fhir/ValueSet/v3-ActCode|2019-11-01");
        // (d) relative reference, strength left unset
        final ElementDefinitionBindingComponent relativeReference = new ElementDefinitionBindingComponent();
        relativeReference.setValueSet("valueset-local-reference");
        return Stream.of(Arguments.of("binding carrying only an id", elementWithBinding(idOnly), "binding-1", null, null), Arguments.of("binding carrying only an extension", elementWithBinding(extensionOnly), null, null, null), Arguments.of("fixed binding with a versioned canonical", elementWithBinding(fixedVersioned), null, BindingStrength.FIXED, "http://hl7.org/fhir/ValueSet/v3-ActCode|2019-11-01"), Arguments.of("relative valueSet reference without scheme", elementWithBinding(relativeReference), null, null, "valueset-local-reference"));
    }

    static Stream<Arguments> cacheFailures() {
        return Stream.of(Arguments.of("IllegalArgumentException (unregistered value type)", new IllegalArgumentException("no accessor registered for ElementDefinition$BindingComponent")), Arguments.of("UnsupportedOperationException (read-only cache)", new UnsupportedOperationException("read-only cache: accessor creation forbidden")), Arguments.of("AssertionError (violated invariant, a java.lang.Error)", new AssertionError("accessor invariant violated")));
    }

    @Test
    void test_GetBinding_WithoutValue() {
        // given
        when(wrapped.hasBinding()).thenReturn(false);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> result = accessor.getBinding();
        // then
        assertThat(result).isEmpty();
        verify(cache, never()).getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class));
    }

    @Test
    void test_GetBinding_WithValue() {
        // given
        final var value = mock(ElementDefinitionBindingComponent.class);
        when(wrapped.hasBinding()).thenReturn(true);
        when(wrapped.getBinding()).thenReturn(value);
        final var wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        when(cache.getAccessor(value, IElementDefinitionBindingComponentAccessor.class)).thenReturn(wrappedValue);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> result = accessor.getBinding();
        // then
        assertThat(result).contains(wrappedValue);
    }

    @Test
    void test_GetBinding_IsIdempotent() {
        // given
        final var value = mock(ElementDefinitionBindingComponent.class);
        when(wrapped.hasBinding()).thenReturn(true);
        when(wrapped.getBinding()).thenReturn(value);
        final var wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        when(cache.getAccessor(value, IElementDefinitionBindingComponentAccessor.class)).thenReturn(wrappedValue);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> first = accessor.getBinding();
        final Optional<IElementDefinitionBindingComponentAccessor> second = accessor.getBinding();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(second).contains(wrappedValue);
    }

    @Test
    void test_GetBinding_SharedCacheIsUsable() {
        // given
        final var value = mock(ElementDefinitionBindingComponent.class);
        when(wrapped.hasBinding()).thenReturn(true);
        when(wrapped.getBinding()).thenReturn(value);
        final var wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        when(sharedCache.getAccessor(value, IElementDefinitionBindingComponentAccessor.class)).thenReturn(wrappedValue);
        final var accessorWithSharedCache = new ElementDefinitionAccessorR4B(sharedCache, wrapped);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> result = accessorWithSharedCache.getBinding();
        // then
        assertThat(result).contains(wrappedValue);
    }

    /**
     * Covers the 'if' (true) branch: {@code hasBinding()} is true, therefore the accessor cache is
     * consulted and a present {@Optional} holding the binding component accessor is returned.
     * Presence depends solely on the non-nullness of the component, not on its content.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("elementsWithBinding")
    void test_GetBinding_BindingComponentIsPresent_ReturnsPresentOptional(final String label, final ElementDefinition elementDefinition) {
        // given - precondition: the wrapped element really carries a binding component
        final ElementDefinitionBindingComponent binding = elementDefinition.getBinding();
        assertThat(elementDefinition.hasBinding()).as("precondition for '%s'", label).isTrue();
        final IElementDefinitionBindingComponentAccessor wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        when(cache.getAccessor(eq(binding), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(wrappedValue);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> result = localAccessor.getBinding();
        // then - the true branch is taken and the cache answer is wrapped with Optional.of(...)
        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(wrappedValue);
        // the wrapped model is handed through untouched (no mutation, no truncation)
        assertThat(elementDefinition.getBinding()).isSameAs(binding);
        verify(cache).getAccessor(same(binding), eq(IElementDefinitionBindingComponentAccessor.class));
    }

    /**
     * Covers the 'else' branch: {@code hasBinding()} is false, so the method short-circuits and
     * returns an empty {@Optional} without ever touching the accessor cache.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("elementsWithoutBinding")
    void test_GetBinding_NoBindingComponent_ReturnsEmptyOptionalWithoutTouchingCache(final String label, final ElementDefinition elementDefinition) {
        // given
        assertThat(elementDefinition.hasBinding()).as("precondition for '%s'", label).isFalse();
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> result = localAccessor.getBinding();
        // then
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
        verify(cache, never()).getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class));
        verifyNoInteractions(cache);
    }

    /**
     * Interaction test proving the true branch forwards the raw binding component instance and the
     * exact class token {@code IElementDefinitionBindingComponentAccessor.class} to the cache and
     * performs no further cache side effects.
     */
    @Test
    void test_GetBinding_DelegatesExactlyOnceWithRawComponentAndExactClassToken() {
        // given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(BindingStrength.EXTENSIBLE);
        component.setValueSet("http://hl7.org/fhir/ValueSet/name-use");
        final ElementDefinition elementDefinition = elementWithBinding(component);
        final IElementDefinitionBindingComponentAccessor wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        when(cache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(wrappedValue);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> result = localAccessor.getBinding();
        // then - exactly one cache interaction, with the identical component instance
        final ArgumentCaptor<Object> forwardedValue = ArgumentCaptor.forClass(Object.class);
        verify(cache).getAccessor(forwardedValue.capture(), eq(IElementDefinitionBindingComponentAccessor.class));
        verifyNoMoreInteractions(cache);
        assertThat(forwardedValue.getValue()).isSameAs(component);
        // the cache answer is passed through unchanged
        assertThat(result).contains(wrappedValue);
    }

    /**
     * The method is side-effect free and idempotent: repeated calls yield consistent results.
     */
    @Test
    void test_GetBinding_RepeatedCallsAreStableAndDoNotMutateTheWrappedElement() {
        // given
        final ElementDefinitionBindingComponent binding = requiredBinding();
        final ElementDefinition elementDefinition = elementWithBinding(binding);
        final IElementDefinitionBindingComponentAccessor wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        when(cache.getAccessor(same(binding), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(wrappedValue);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> first = localAccessor.getBinding();
        final Optional<IElementDefinitionBindingComponentAccessor> second = localAccessor.getBinding();
        // then
        assertThat(first).isEqualTo(second).contains(wrappedValue);
        // the underlying model is untouched
        assertThat(elementDefinition.getBinding()).isSameAs(binding);
        assertThat(binding.getStrength()).isEqualTo(BindingStrength.REQUIRED);
        assertThat(binding.getValueSet()).isEqualTo("http://hl7.org/fhir/ValueSet/administrative-gender");
    }

    /**
     * The branch decision is made per wrapped element; no state leaks between accessors.
     */
    @Test
    void test_GetBinding_AccessorsSharingOneCacheDecideIndependently() {
        // given
        final ElementDefinitionBindingComponent binding = requiredBinding();
        final ElementDefinition withBinding = elementWithBinding(binding);
        final ElementDefinition withoutBinding = elementWithoutBinding();
        final IElementDefinitionBindingComponentAccessor wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        when(sharedCache.getAccessor(same(binding), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(wrappedValue);
        final ElementDefinitionAccessorR4B accessorA = new ElementDefinitionAccessorR4B(sharedCache, withBinding);
        final ElementDefinitionAccessorR4B accessorB = new ElementDefinitionAccessorR4B(sharedCache, withoutBinding);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> resultA = accessorA.getBinding();
        final Optional<IElementDefinitionBindingComponentAccessor> resultB = accessorB.getBinding();
        // then
        assertThat(resultA).contains(wrappedValue);
        assertThat(resultB).isEmpty();
        verify(sharedCache, never()).getAccessor(same(withoutBinding), eq(IElementDefinitionBindingComponentAccessor.class));
    }

    /**
     * A cache answering with {@code null} surfaces as an immediate NPE from {@code Optional.of(null)}.
     */
    @Test
    void test_GetBinding_CacheReturningNull_SurfacesAsNullPointerException() {
        // given
        final ElementDefinition elementDefinition = elementWithBinding(requiredBinding());
        when(cache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(null);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Throwable throwable = catchThrowable(localAccessor::getBinding);
        // then - not swallowed, not converted into Optional.empty()
        assertThat(throwable).isInstanceOf(NullPointerException.class);
    }

    /**
     * Failures raised while creating the accessor are propagated verbatim.
     */
    @Test
    void test_GetBinding_CacheThrowingIllegalStateException_PropagatesUnchanged() {
        // given
        final ElementDefinition elementDefinition = elementWithBinding(requiredBinding());
        final IllegalStateException failure = new IllegalStateException("accessor creation failed");
        when(cache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenThrow(failure);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Throwable thrown = catchThrowable(localAccessor::getBinding);
        // then
        assertThat(thrown).isSameAs(failure).hasMessage("accessor creation failed").hasCause(null);
        // model remains unmodified
        assertThat(elementDefinition.getBinding()).isNotNull();
    }

    /**
     * Generic erasure probe: a mistyped cache answer must not leak to callers.
     */
    @Test
    void test_GetBinding_CacheReturningForeignType_ThrowsClassCastException() {
        // given
        final ElementDefinition elementDefinition = elementWithBinding(requiredBinding());
        doReturn(new Object()).when(cache).getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class));
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Throwable throwable = catchThrowable(localAccessor::getBinding);
        // then - the checkcast inserted for the generic return value blows up
        assertThat(throwable).isInstanceOf(ClassCastException.class);
    }

    /**
     * Contrast: a broken cache is harmless for elements without bindings.
     */
    @Test
    void test_GetBinding_BrokenCacheIsHarmlessWhenThereIsNoBinding() {
        // given
        final ElementDefinition elementDefinition = elementWithoutBinding();
        when(cache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenThrow(new IllegalStateException("this stub must never be hit"));
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> result = localAccessor.getBinding();
        // then
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    /**
     * Presence-driven boundary cases: any non-null component (id only, extension only, versioned
     * canonical, relative reference) satisfies {@code hasBinding()} and is passed through byte-for-byte.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("additionalBindingShapes")
//     void test_GetBinding_AdditionalBindingShapes_ArePassedThroughVerbatim(final String label, final ElementDefinition elementDefinition, final String expectedId, final ElementDefinition.BindingStrength expectedStrength, final String expectedValueSet) {
//         // given
//         final ElementDefinitionBindingComponent binding = elementDefinition.getBinding();
//         final IElementDefinitionBindingComponentAccessor wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
//         when(cache.getAccessor(same(binding), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(wrappedValue);
//         final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
//         // when
//         final Optional<IElementDefinitionBindingComponentAccessor> result = localAccessor.getBinding();
//         // then - presence is decided by non-nullness only, content is untouched
//         assertThat(result).as("binding shape '%s' must be reported as present", label).contains(wrappedValue);
//         assertThat(binding.getId()).isEqualTo(expectedId);
//         assertThat(binding.getStrength()).isEqualTo(expectedStrength);
//         assertThat(binding.getValueSet()).isEqualTo(expectedValueSet);
//         assertThat(binding.getExtension()).isNotNull();
//     }

    /**
     * Proves the method performs no internal memoisation: every invocation delegates afresh.
     */
    @Test
    void test_GetBinding_PerformsNoMemoisation_EveryCallHitsTheCache() {
        // given
        final ElementDefinitionBindingComponent binding = requiredBinding();
        final ElementDefinition elementDefinition = elementWithBinding(binding);
        final IElementDefinitionBindingComponentAccessor wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        when(cache.getAccessor(same(binding), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(wrappedValue);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> first = localAccessor.getBinding();
        final Optional<IElementDefinitionBindingComponentAccessor> second = localAccessor.getBinding();
        final Optional<IElementDefinitionBindingComponentAccessor> third = localAccessor.getBinding();
        // then
        assertThat(first).contains(wrappedValue);
        assertThat(second).contains(wrappedValue);
        assertThat(third).contains(wrappedValue);
        verify(cache, times(3)).getAccessor(same(binding), eq(IElementDefinitionBindingComponentAccessor.class));
    }

    /**
     * Correct per-component dispatch through a single shared cache.
     */
    @Test
    void test_GetBinding_SharedCacheDispatchesPerComponent() {
        // given
        final ElementDefinitionBindingComponent componentX = new ElementDefinitionBindingComponent();
        componentX.setStrength(BindingStrength.REQUIRED);
        final ElementDefinitionBindingComponent componentY = new ElementDefinitionBindingComponent();
        componentY.setStrength(BindingStrength.PREFERRED);
        final IElementDefinitionBindingComponentAccessor accessorForX = mock(IElementDefinitionBindingComponentAccessor.class);
        final IElementDefinitionBindingComponentAccessor accessorForY = mock(IElementDefinitionBindingComponentAccessor.class);
        when(sharedCache.getAccessor(same(componentX), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(accessorForX);
        when(sharedCache.getAccessor(same(componentY), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(accessorForY);
        final ElementDefinitionAccessorR4B accessorA = new ElementDefinitionAccessorR4B(sharedCache, elementWithBinding(componentX));
        final ElementDefinitionAccessorR4B accessorB = new ElementDefinitionAccessorR4B(sharedCache, elementWithBinding(componentY));
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> resultA = accessorA.getBinding();
        final Optional<IElementDefinitionBindingComponentAccessor> resultB = accessorB.getBinding();
        // then - no cross contamination
        assertThat(resultA).contains(accessorForX);
        assertThat(resultB).contains(accessorForY);
        verify(sharedCache).getAccessor(same(componentX), eq(IElementDefinitionBindingComponentAccessor.class));
        verify(sharedCache).getAccessor(same(componentY), eq(IElementDefinitionBindingComponentAccessor.class));
        verifyNoMoreInteractions(sharedCache);
    }

    /**
     * Pass-through verification: the current cache answer is always reflected, never frozen.
     */
    @Test
    void test_GetBinding_AlwaysReflectsTheCurrentCacheAnswer() {
        // given
        final ElementDefinitionBindingComponent binding = requiredBinding();
        final ElementDefinition elementDefinition = elementWithBinding(binding);
        final IElementDefinitionBindingComponentAccessor firstAccessor = mock(IElementDefinitionBindingComponentAccessor.class);
        final IElementDefinitionBindingComponentAccessor secondAccessor = mock(IElementDefinitionBindingComponentAccessor.class);
        when(cache.getAccessor(same(binding), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(firstAccessor, secondAccessor);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> first = localAccessor.getBinding();
        final Optional<IElementDefinitionBindingComponentAccessor> second = localAccessor.getBinding();
        // then
        assertThat(first).contains(firstAccessor);
        assertThat(second).contains(secondAccessor);
        // the previously returned Optional is not retroactively changed
        assertThat(first.get()).isSameAs(firstAccessor);
    }

    /**
     * Integration scenario with a genuinely built R4B element (equivalent to a parsed differential
     * entry) instead of a mocked model, ensuring the true branch works with real model instances.
     */
    @Test
    void test_GetBinding_RealisticDifferentialElementWithRequiredBinding() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.gender");
        elementDefinition.setMin(1);
        elementDefinition.setMax("1");
        final ElementDefinitionBindingComponent binding = new ElementDefinitionBindingComponent();
        binding.setStrength(BindingStrength.REQUIRED);
        binding.setValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");
        elementDefinition.setBinding(binding);
        final IElementDefinitionBindingComponentAccessor wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        when(cache.getAccessor(same(binding), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(wrappedValue);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> result = localAccessor.getBinding();
        // then
        assertThat(result).contains(wrappedValue);
        assertThat(binding.getStrength()).isEqualTo(BindingStrength.REQUIRED);
        assertThat(binding.getValueSet()).isEqualTo("http://hl7.org/fhir/ValueSet/administrative-gender");
        // sibling accessors of the same accessor still agree with the parsed element
        assertThat(localAccessor.getPath()).contains(elementDefinition.getPath());
        assertThat(localAccessor.getMin()).contains(elementDefinition.getMin());
        assertThat(localAccessor.getMax()).contains(elementDefinition.getMax());
    }

    /**
     * Integration counterpart of the false branch driven by a realistic element without binding.
     */
    @Test
    void test_GetBinding_RealisticElementWithoutBinding_ReturnsEmptyWhileSiblingsKeepWorking() {
        // given
        final ElementDefinition elementDefinition = elementWithoutBinding();
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> result = localAccessor.getBinding();
        // then - the missing binding does not break the rest of the accessor
        assertThat(result).isEmpty();
        assertThat(localAccessor.getPath()).contains(elementDefinition.getPath());
        verifyNoInteractions(cache);
    }

    /**
     * Serialization-level boundary: an empty binding object ({@code {"binding":{}}}) still
     * deserialises to a non-null component, therefore the true branch must be taken.
     */
    @Test
    void test_GetBinding_EmptyBindingComponentFromSerialization_IsPresent() {
        // given - equivalent to ElementDefinition.fromJson("{\"path\":\"Observation.code\",\"binding\":{}}")
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Observation.code");
        elementDefinition.setBinding(new ElementDefinitionBindingComponent());
        final IElementDefinitionBindingComponentAccessor wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        when(cache.getAccessor(any(ElementDefinitionBindingComponent.class), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(wrappedValue);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> result = localAccessor.getBinding();
        // then
        assertThat(elementDefinition.hasBinding()).isTrue();
        assertThat(result).contains(wrappedValue);
        assertThat(elementDefinition.getBinding().getStrength()).isNull();
        assertThat(elementDefinition.getBinding().getValueSet()).isNull();
        assertThat(elementDefinition.getBinding().getDescription()).isNull();
    }

    /**
     * Contract test on the returned {@Optional} itself (non-nullness, emptiness semantics).
     */
    @Test
    void test_GetBinding_OptionalContract_IsNonNullAndConsistent() {
        // given
        final ElementDefinitionBindingComponent binding = requiredBinding();
        final IElementDefinitionBindingComponentAccessor wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        when(cache.getAccessor(same(binding), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(wrappedValue);
        final ElementDefinitionAccessorR4B presentAccessor = new ElementDefinitionAccessorR4B(cache, elementWithBinding(binding));
        final ElementDefinitionAccessorR4B absentAccessor = new ElementDefinitionAccessorR4B(cache, elementWithoutBinding());
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> present = presentAccessor.getBinding();
        final Optional<IElementDefinitionBindingComponentAccessor> absent = absentAccessor.getBinding();
        // then
        assertThat(present).isNotNull().isPresent();
        assertThat(present.get()).isSameAs(wrappedValue);
        // stable on repeated calls
        assertThat(presentAccessor.getBinding()).contains(wrappedValue);
        assertThat(absent).isNotNull().isEmpty().isEqualTo(Optional.empty());
        assertThat(absent.hashCode()).isEqualTo(Optional.empty().hashCode());
    }

    /**
     * Concurrency sanity check: the method holds no mutable state.
     */
    @Test
    void test_GetBinding_TenConcurrentInvocationsAgainstASharedCache() throws Exception {
        // given
        final ElementDefinition elementDefinition = elementWithBinding(requiredBinding());
        final IElementDefinitionBindingComponentAccessor wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        final AtomicInteger invocations = new AtomicInteger();
        when(cache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenAnswer(invocation -> {
            invocations.incrementAndGet();
            return wrappedValue;
        });
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        final int threads = 10;
        final ExecutorService pool = Executors.newFixedThreadPool(threads);
        final CountDownLatch startGate = new CountDownLatch(1);
        final ConcurrentLinkedQueue<Optional<IElementDefinitionBindingComponentAccessor>> results = new ConcurrentLinkedQueue<>();
        final ConcurrentLinkedQueue<Throwable> failures = new ConcurrentLinkedQueue<>();
        final List<Future<?>> futures = new ArrayList<>();
        // when - ten threads hammer the very same accessor instance
        for (int i = 0; i < threads; i++) {
            futures.add(pool.submit(() -> {
                awaitQuietly(startGate);
                try {
                    results.add(localAccessor.getBinding());
                } catch (final Throwable t) {
                    failures.add(t);
                }
            }));
        }
        startGate.countDown();
        for (final Future<?> future : futures) {
            future.get(60, TimeUnit.SECONDS);
        }
        pool.shutdownNow();
        // then
        assertThat(failures).isEmpty();
        assertThat(results).hasSize(threads).allSatisfy(result -> assertThat(result).contains(wrappedValue));
        assertThat(invocations).hasValue(threads);
    }

    /**
     * Defensive edge case: a missing wrapped element must fail fast, never yield Optional.empty().
     */
    @Test
    void test_GetBinding_NullElementDefinition_FailsFastInsteadOfReturningEmpty() {
        // given / when
        final Throwable throwable = catchThrowable(() -> {
            final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, null);
            localAccessor.getBinding();
        });
        // then
        assertThat(throwable).isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
        verifyNoInteractions(cache);
    }

    /**
     * Live-view test: the branch outcome is recomputed from the current model state.
     */
    @Test
    void test_GetBinding_LiveView_RemovingTheBindingFlipsTheOutcome() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(BindingStrength.REQUIRED);
        elementDefinition.setBinding(component);
        final IElementDefinitionBindingComponentAccessor wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        when(cache.getAccessor(same(component), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(wrappedValue);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when - before clearing ...
        final Optional<IElementDefinitionBindingComponentAccessor> before = localAccessor.getBinding();
        // ... and after clearing on the very same model instance
        elementDefinition.setBinding(null);
        final Optional<IElementDefinitionBindingComponentAccessor> after = localAccessor.getBinding();
        // then
        assertThat(before).contains(wrappedValue);
        assertThat(after).isEmpty();
        verify(cache, times(1)).getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class));
    }

    /**
     * The cache reference itself is missing: the NPE happens while dereferencing it.
     */
    @Test
    void test_GetBinding_NullCacheReference_ThrowsNullPointerExceptionInTrueBranch() {
        // given
        final ElementDefinition elementDefinition = elementWithBinding(requiredBinding());
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        injectCacheReference(localAccessor, null);
        // when
        final Throwable throwable = catchThrowable(localAccessor::getBinding);
        // then - no Optional is returned and no other exception type is produced
        assertThat(throwable).isInstanceOf(NullPointerException.class);
    }

    /**
     * Contrast case: the null-cache hazard is confined to the true branch.
     */
    @Test
    void test_GetBinding_NullCacheReference_IsHarmlessWithoutABinding() {
        // given
        final ElementDefinition elementDefinition = elementWithoutBinding();
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        injectCacheReference(localAccessor, null);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> result = localAccessor.getBinding();
        // then
        assertThat(result).isEmpty();
    }

    /**
     * No catch-all block: Exceptions and Errors alike leave the method untouched.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("cacheFailures")
    void test_GetBinding_CacheFailurePropagatesVerbatim(final String label, final Throwable failure) {
        // given
        final ElementDefinition elementDefinition = elementWithBinding(requiredBinding());
        when(cache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenThrow(failure);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Throwable thrown = catchThrowable(localAccessor::getBinding);
        // then - same instance, same message, no wrapping, never Optional.empty()
        assertThat(thrown).as("failure mode '%s' must propagate verbatim", label).isSameAs(failure);
        assertThat(thrown.getCause()).isNull();
        assertThat(elementDefinition.getBinding()).isNotNull();
    }

    /**
     * Cause-chain preservation: diagnostics stay recoverable for callers.
     */
    @Test
    void test_GetBinding_CauseChainIsPreservedByteForByte() {
        // given
        final ElementDefinition elementDefinition = elementWithBinding(requiredBinding());
        final MissingResourceException cause = new MissingResourceException("registry empty", "AccessorRegistry", "R4B");
        final RuntimeException failure = new RuntimeException("cache backend unavailable", cause);
        when(cache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenThrow(failure);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Throwable thrown = catchThrowable(localAccessor::getBinding);
        // then
        assertThat(thrown).isSameAs(failure);
        assertThat(thrown.getCause()).isSameAs(cause);
    }

    /**
     * Narrow stubbing: the cache was queried with an argument nobody stubbed. The forwarded value is
     * still the element's own component, the unmatched lookup simply yields null (lenient mock).
     */
    @Test
    void test_GetBinding_NarrowStubbing_ForwardsItsOwnComponentAndSurfacesNull() {
        // given
        final ElementDefinitionBindingComponent foreignComponent = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponent ownComponent = new ElementDefinitionBindingComponent();
        ownComponent.setStrength(BindingStrength.PREFERRED);
        final IAccessorCache lenientCache = mock(IAccessorCache.class, withSettings().lenient());
        final IElementDefinitionBindingComponentAccessor accessorForForeign = mock(IElementDefinitionBindingComponentAccessor.class);
        when(lenientCache.getAccessor(same(foreignComponent), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(accessorForForeign);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(lenientCache, elementWithBinding(ownComponent));
        // when
        final Throwable throwable = catchThrowable(localAccessor::getBinding);
        // then
        assertThat(throwable).isInstanceOf(NullPointerException.class);
        final ArgumentCaptor<Object> forwarded = ArgumentCaptor.forClass(Object.class);
        verify(lenientCache).getAccessor(forwarded.capture(), eq(IElementDefinitionBindingComponentAccessor.class));
        assertThat(forwarded.getValue()).isSameAs(ownComponent);
    }

    /**
     * Class-token mismatch probe: only the exact requested accessor type is looked up.
     */
    @Test
    void test_GetBinding_ClassTokenMismatch_YieldsNullAndNeverUsesTheForeignToken() {
        // given
        final IAccessorCache lenientCache = mock(IAccessorCache.class, withSettings().lenient());
        final ITypeAccessor typeAccessor = mock(ITypeAccessor.class);
        when(lenientCache.getAccessor(any(), eq(ITypeAccessor.class))).thenReturn(typeAccessor);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(lenientCache, elementWithBinding(requiredBinding()));
        // when
        final Throwable throwable = catchThrowable(localAccessor::getBinding);
        // then
        assertThat(throwable).isInstanceOf(NullPointerException.class);
        verify(lenientCache, never()).getAccessor(any(), eq(ITypeAccessor.class));
    }

    /**
     * Documents the failure mode under STRICT_STUBS: an explicit Mockito problem instead of null.
     */
    @Test
    void test_GetBinding_StrictStubbingReportsTheArgumentMismatchExplicitly() {
        // given
        final IAccessorCache strictCache = mock(IAccessorCache.class);
        final ElementDefinitionBindingComponent stubbedComponent = new ElementDefinitionBindingComponent();
        stubbedComponent.setStrength(BindingStrength.REQUIRED);
        final IElementDefinitionBindingComponentAccessor accessorForStubbed = mock(IElementDefinitionBindingComponentAccessor.class);
        when(strictCache.getAccessor(same(stubbedComponent), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(accessorForStubbed);
        final ElementDefinition elementDefinition = elementWithBinding(stubbedComponent);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(strictCache, elementDefinition);
        // the very same stubbing is satisfied once, so that it is not left dangling
        assertThat(localAccessor.getBinding()).contains(accessorForStubbed);
        // when / then - a lookup with a foreign component is reported explicitly
        elementDefinition.setBinding(new ElementDefinitionBindingComponent());
        assertThatThrownBy(localAccessor::getBinding).isInstanceOfAny(PotentialStubbingProblem.class, NullPointerException.class);
    }

    /**
     * Deterministic reproduction of the TOCTOU window: the model is cleared between the
     * {@code hasBinding()} check and the subsequent {@code getBinding()} read.
     */
    @Test
    void test_GetBinding_TimeOfCheckTimeOfUseWindow_IsObservable() {
        // given
        final ElementDefinition elementDefinition = spy(new ElementDefinition());
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(BindingStrength.REQUIRED);
        elementDefinition.setBinding(component);
        final IElementDefinitionBindingComponentAccessor wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        final Object[] captured = new Object[1];
        doAnswer(invocation -> {
            captured[0] = invocation.getArgument(0);
            return wrappedValue;
        }).when(cache).getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class));
        // the model is mutated right after the presence check reported "true"
        doAnswer(invocation -> {
            elementDefinition.setBinding(null);
            return true;
        }).when(elementDefinition).hasBinding();
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // when
        final Throwable throwable = catchThrowable(() -> localAccessor.getBinding());
        // then - the cache received null although hasBinding() was true moments earlier
        assertThat(captured[0]).isNull();
        // and no exception escaped the method in this deterministic interleaving
        assertThat(throwable).isNull();
    }

    /**
     * Stress variant: bounds the acceptable exception surface under concurrent mutation.
     */
    @Test
    void test_GetBinding_ConcurrentMutation_StaysWithinTheAcceptableExceptionSurface() throws Exception {
        // given - a live element whose binding is toggled by a writer thread
        final ElementDefinition elementDefinition = new ElementDefinition();
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(BindingStrength.PREFERRED);
        elementDefinition.setBinding(component);
        final IElementDefinitionBindingComponentAccessor wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        when(cache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenAnswer(invocation -> invocation.getArgument(0) == null ? null : wrappedValue);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        final int readers = 8;
        final int iterations = 200;
        final ExecutorService pool = Executors.newFixedThreadPool(readers + 1);
        final CountDownLatch startGate = new CountDownLatch(1);
        final AtomicBoolean writerRunning = new AtomicBoolean(true);
        final AtomicInteger presentResults = new AtomicInteger();
        final AtomicInteger emptyResults = new AtomicInteger();
        final ConcurrentLinkedQueue<Throwable> failures = new ConcurrentLinkedQueue<>();
        final Future<?> writer = pool.submit(() -> {
            awaitQuietly(startGate);
            while (writerRunning.get()) {
                elementDefinition.setBinding(component);
                elementDefinition.setBinding(null);
            }
        });
        final List<Future<?>> readerFutures = new ArrayList<>();
        for (int i = 0; i < readers; i++) {
            readerFutures.add(pool.submit(() -> {
                awaitQuietly(startGate);
                for (int j = 0; j < iterations; j++) {
                    try {
                        if (localAccessor.getBinding().isPresent()) {
                            presentResults.incrementAndGet();
                        } else {
                            emptyResults.incrementAndGet();
                        }
                    } catch (final Throwable t) {
                        failures.add(t);
                    }
                }
            }));
        }
        // when
        startGate.countDown();
        for (final Future<?> future : readerFutures) {
            future.get(60, TimeUnit.SECONDS);
        }
        writerRunning.set(false);
        writer.get(60, TimeUnit.SECONDS);
        pool.shutdownNow();
        // then - every observation is either present, empty or the documented race NPE
        assertThat(presentResults.get() + emptyResults.get() + failures.size()).isEqualTo(readers * iterations);
        assertThat(failures).allSatisfy(t -> assertThat(t).isInstanceOf(NullPointerException.class));
        // and after the dust settled the accessor answers consistently with the final model state
        elementDefinition.setBinding(component);
        assertThat(localAccessor.getBinding()).contains(wrappedValue);
    }

    /**
     * A cache that legitimately re-enters the accessor terminates cleanly.
     */
    @Test
    void test_GetBinding_GuardedReentrantCacheCallback_TerminatesCleanly() {
        // given
        final ElementDefinition elementDefinition = elementWithBinding(requiredBinding());
        final IElementDefinitionBindingComponentAccessor wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        final AtomicBoolean reentered = new AtomicBoolean(false);
        final AtomicReference<Optional<IElementDefinitionBindingComponentAccessor>> nested = new AtomicReference<>();
        when(cache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenAnswer(invocation -> {
            if (reentered.compareAndSet(false, true)) {
                // guarded re-entrance
                nested.set(localAccessor.getBinding());
            }
            return wrappedValue;
        });
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> result = localAccessor.getBinding();
        // then - both levels resolve through the true branch, no StackOverflowError
        assertThat(result).contains(wrappedValue);
        assertThat(nested.get()).contains(wrappedValue);
        verify(cache, times(2)).getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class));
    }

    /**
     * Negative robustness probe: the method offers no recursion protection whatsoever.
     */
    @Test
    void test_GetBinding_UnguardedReentrancy_ProducesStackOverflowError() {
        // given
        final ElementDefinition elementDefinition = elementWithBinding(requiredBinding());
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // unconditional self-reference
        when(cache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenAnswer(invocation -> localAccessor.getBinding());
        // when / then
        assertThatThrownBy(localAccessor::getBinding).isInstanceOf(StackOverflowError.class);
    }

    /**
     * The binding lookup is a pure read and never mutates identity state.
     */
    @Test
    void test_GetBinding_DoesNotAlterTheEqualityContract() {
        // given - two accessors over the very same wrapped element and cache
        final ElementDefinition elementDefinition = elementWithBinding(requiredBinding());
        final IElementDefinitionBindingComponentAccessor wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        when(cache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(wrappedValue);
        final ElementDefinitionAccessorR4B accessorA = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        final ElementDefinitionAccessorR4B accessorB = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        final int hashBefore = accessorA.hashCode();
        assertThat(accessorA).isEqualTo(accessorB).hasSameHashCodeAs(accessorB);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> first = accessorA.getBinding();
        final Optional<IElementDefinitionBindingComponentAccessor> second = accessorB.getBinding();
        // then
        assertThat(first).contains(wrappedValue);
        assertThat(second).contains(wrappedValue);
        assertThat(accessorA).isEqualTo(accessorB);
        assertThat(accessorA.hashCode()).isEqualTo(hashBefore);
    }

    /**
     * Mutation-driven companion: adding a binding flips the branch outcome on the very same
     * accessor instance (equality of the FHIR model itself is not part of this contract).
     */
    @Test
    void test_GetBinding_AssigningABindingLaterFlipsTheOutcomeOnTheSameInstance() {
        // given
        final ElementDefinition elementDefinitionA = elementWithBinding(requiredBinding());
        final ElementDefinition elementDefinitionB = new ElementDefinition();
        elementDefinitionB.setPath("Patient.gender");
        final IElementDefinitionBindingComponentAccessor wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        when(cache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(wrappedValue);
        final ElementDefinitionAccessorR4B accessorA = new ElementDefinitionAccessorR4B(cache, elementDefinitionA);
        final ElementDefinitionAccessorR4B accessorB = new ElementDefinitionAccessorR4B(cache, elementDefinitionB);
        // when - before the binding exists ...
        final Optional<IElementDefinitionBindingComponentAccessor> before = accessorB.getBinding();
        // ... and after the equivalent binding was assigned to the same model instance
        elementDefinitionB.setBinding(requiredBinding());
        final Optional<IElementDefinitionBindingComponentAccessor> after = accessorB.getBinding();
        // then
        assertThat(before).isEmpty();
        assertThat(after).contains(wrappedValue);
        assertThat(accessorA.getBinding()).contains(wrappedValue);
    }
}