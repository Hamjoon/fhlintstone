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

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

/**
 * NOTE: {@link IExtensionAccessor} is intentionally NOT re-declared here - the production
 * interface {@code de.fhlintstone.accessors.model.IExtensionAccessor} (same package) is used.
 * Only {@link DuplicateTypes#IExtensionAccessor} below carries the very same <em>simple name</em>
 * while being a completely different runtime type.
 */
@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR5_getModifierExtensions_Test {

    /**
     * Shared (stateless) collaborator, created once for all test cases.
     */
    private static IAccessorCache cache;

    /**
     * Freshly mocked wrapped resource for every test case.
     */
    private StructureDefinition wrappedStructureDefinition;

    /**
     * The object under test.
     */
    private StructureDefinitionAccessorR5 accessor;

    /**
     * Stand-in for a legitimate accessor "of another flavour" (e.g. an element/type-ref accessor).
     * It is a real object of the library's spirit, just not an {@link IExtensionAccessor}.
     */
    private static final class ForeignAccessor {
    }

    /**
     * Holder that exposes a type whose <em>simple name</em> is identical to the production
     * interface {@code IExtensionAccessor} but which is a completely different runtime type.
     *
     * <p>A genuine duplicate class loaded by a second {@code java.net.URLClassLoader} cannot be
     * produced inside a plain unit test (it would require bytecode generation), therefore this
     * same-named distinct type is used to prove that the element type contract is enforced by the
     * JVM class <em>identity</em> and not by the class name.
     */
    private static final class DuplicateTypes {

        /**
         * Same simple name as the production interface, different runtime type.
         */
        interface IExtensionAccessor {
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a factory/collaborator, therefore a plain mock
        // without any state is sufficient and can safely be shared between the test cases.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        wrappedStructureDefinition = mock(StructureDefinition.class);
        accessor = new StructureDefinitionAccessorR5(cache, wrappedStructureDefinition);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        wrappedStructureDefinition = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Forces the private {@code structureDefinition} field of the given accessor to {@code null}
     * (reflection is used because the field is private and final).
     */
    private static void forceStructureDefinitionToNull(final StructureDefinitionAccessorR5 target) {
        try {
            final Field field = StructureDefinitionAccessorR5.class.getDeclaredField("structureDefinition");
            field.setAccessible(true);
            field.set(target, null);
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new AssertionError("Could not force the private 'structureDefinition' field to null", e);
        }
    }

    /**
     * Builds a thread-safe cache mock that resolves every component through the supplied registry
     * (identity based) and falls back to Mockito's default answers for all other methods.
     */
    private static IAccessorCache registryBackedCache(final Map<Extension, IExtensionAccessor> registry) {
        return mock(IAccessorCache.class, invocation -> {
            if ("getAccessor".equals(invocation.getMethod().getName())) {
                final Object component = invocation.getArgument(0);
                return registry.get(component);
            }
            return Answers.RETURNS_DEFAULTS.answer(invocation);
        });
    }

    @Test
    void test_GetModifierExtensions_NoElements() {
        // given
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of());
        // when
        final var result = accessor.getModifierExtensions();
        // then
        assertThat(result).isEmpty();
        verify(wrappedStructureDefinition).getModifierExtension();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetModifierExtensions_SingleElement() {
        // given
        final var extension = mock(Extension.class);
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of(extension));
        final var expected = mock(IExtensionAccessor.class);
        when(cache.getAccessor(extension, IExtensionAccessor.class)).thenReturn(expected);
        // when
        final var result = accessor.getModifierExtensions();
        // then
        assertThat(result).containsExactly(expected);
        verify(cache, times(1)).getAccessor(extension, IExtensionAccessor.class);
    }

    @Test
    void test_GetModifierExtensions_ListWithContent() {
        // given
        final var value1 = mock(Extension.class);
        final var value2 = mock(Extension.class);
        final var value3 = mock(Extension.class);
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of(value1, value2, value3));
        final var wrappedValue1 = mock(IExtensionAccessor.class);
        final var wrappedValue2 = mock(IExtensionAccessor.class);
        final var wrappedValue3 = mock(IExtensionAccessor.class);
        when(cache.getAccessor(value1, IExtensionAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, IExtensionAccessor.class)).thenReturn(wrappedValue2);
        when(cache.getAccessor(value3, IExtensionAccessor.class)).thenReturn(wrappedValue3);
        // when
        final var result = accessor.getModifierExtensions();
        // then
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
        verify(cache).getAccessor(value1, IExtensionAccessor.class);
        verify(cache).getAccessor(value2, IExtensionAccessor.class);
        verify(cache).getAccessor(value3, IExtensionAccessor.class);
    }

    @Test
    void test_GetModifierExtensions_PreservesOrderOfWrappedElements() {
        // given
        final var first = mock(Extension.class);
        final var second = mock(Extension.class);
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of(first, second));
        final var wrappedFirst = mock(IExtensionAccessor.class);
        final var wrappedSecond = mock(IExtensionAccessor.class);
        when(cache.getAccessor(first, IExtensionAccessor.class)).thenReturn(wrappedFirst);
        when(cache.getAccessor(second, IExtensionAccessor.class)).thenReturn(wrappedSecond);
        // when
        final var result = accessor.getModifierExtensions();
        // then
        assertThat(result).containsExactly(wrappedFirst, wrappedSecond);
        assertThat(result.get(0)).isSameAs(wrappedFirst);
        assertThat(result.get(1)).isSameAs(wrappedSecond);
    }

    @Test
    void test_GetModifierExtensions_ResultIsImmutable() {
        // given
        final var extension = mock(Extension.class);
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of(extension));
        final var expected = mock(IExtensionAccessor.class);
        when(cache.getAccessor(extension, IExtensionAccessor.class)).thenReturn(expected);
        // when
        final var result = accessor.getModifierExtensions();
        // then
        assertThatThrownBy(() -> result.add(mock(IExtensionAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void test_GetModifierExtensions_RepeatedInvocationsAreStable() {
        // given
        final var extension = mock(Extension.class);
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of(extension));
        final var expected = mock(IExtensionAccessor.class);
        when(cache.getAccessor(extension, IExtensionAccessor.class)).thenReturn(expected);
        // when
        final var firstResult = accessor.getModifierExtensions();
        final var secondResult = accessor.getModifierExtensions();
        // then
        assertThat(firstResult).isEqualTo(secondResult);
        assertThat(firstResult).containsExactly(expected);
    }

    /**
     * Covers: a StructureDefinition without modifier extensions (HAPI default list) and one whose
     * modifierExtension element was explicitly initialised with an empty list. Both must yield a
     * non-null, empty immutable list and the cache must never be consulted.
     */
    @Test
    void test_GetModifierExtensions_EmptyModifierExtensionHandling() {
        // Case 1: no setModifierExtension()/addModifierExtension() ever called -> HAPI default list.
        final IAccessorCache defaultCache = mock(IAccessorCache.class);
        final StructureDefinition defaultEmptyResource = mock(StructureDefinition.class);
        when(defaultEmptyResource.getModifierExtension()).thenReturn(List.of());
        final StructureDefinitionAccessorR5 defaultEmptyAccessor = new StructureDefinitionAccessorR5(defaultCache, defaultEmptyResource);
        final ImmutableList<IExtensionAccessor> defaultResult = defaultEmptyAccessor.getModifierExtensions();
        assertThat(defaultResult).isNotNull();
        assertThat(defaultResult).isEmpty();
        assertThat(defaultResult).hasSize(0);
        verify(defaultEmptyResource).getModifierExtension();
        verifyNoInteractions(defaultCache);
        // Case 2: the modifierExtension element was explicitly initialised to an empty list.
        final IAccessorCache explicitCache = mock(IAccessorCache.class);
        final StructureDefinition explicitlyEmptyResource = mock(StructureDefinition.class);
        when(explicitlyEmptyResource.getModifierExtension()).thenReturn(new ArrayList<>());
        final StructureDefinitionAccessorR5 explicitEmptyAccessor = new StructureDefinitionAccessorR5(explicitCache, explicitlyEmptyResource);
        final ImmutableList<IExtensionAccessor> explicitResult = explicitEmptyAccessor.getModifierExtensions();
        assertThat(explicitResult).isNotNull();
        assertThat(explicitResult).isEmpty();
        verifyNoInteractions(explicitCache);
    }

    /**
     * Covers: exactly one modifier component is mapped to the accessor delivered by the cache and
     * the delegation contract (identical component reference + {@code IExtensionAccessor.class}
     * token, exactly one lookup).
     */
    @Test
    void test_GetModifierExtensions_SingleModifierExtensionMapping() {
        // given - one modifier extension component, e.g. url 'http://example.org/sd#modifier'
        final Extension extension = mock(Extension.class);
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of(extension));
        final IExtensionAccessor expected = mock(IExtensionAccessor.class);
        when(cache.getAccessor(extension, IExtensionAccessor.class)).thenReturn(expected);
        // when
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // then - case 1: the list holds exactly the accessor provided by the cache
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1).containsExactly(expected);
        // then - case 2: delegation contract, the raw component is forwarded unchanged
        final ArgumentCaptor<Extension> componentCaptor = ArgumentCaptor.forClass(Extension.class);
        verify(cache, times(1)).getAccessor(componentCaptor.capture(), eq(IExtensionAccessor.class));
        assertThat(componentCaptor.getValue()).isSameAs(extension);
    }

    /**
     * Covers: encounter order/completeness for several modifier components (plain extensions must
     * be ignored) and the generic element type contract (no nulls, all IExtensionAccessor).
     */
    @Test
    void test_GetModifierExtensions_MultipleModifierExtensionsOrderingAndCompleteness() {
        // Case 1: three modifier components (A, B, C) plus one plain extension that must be ignored.
        final StructureDefinition resource = new StructureDefinition();
        resource.addExtension(new Extension().setUrl("http://example.org/plain"));
        final Extension modifierA = new Extension().setUrl("http://example.org/sd#A");
        final Extension modifierB = new Extension().setUrl("http://example.org/sd#B");
        final Extension modifierC = new Extension().setUrl("http://example.org/sd#C");
        resource.addModifierExtension(modifierA);
        resource.addModifierExtension(modifierB);
        resource.addModifierExtension(modifierC);
        final IAccessorCache orderedCache = mock(IAccessorCache.class);
        final IExtensionAccessor wrappedA = mock(IExtensionAccessor.class);
        final IExtensionAccessor wrappedB = mock(IExtensionAccessor.class);
        final IExtensionAccessor wrappedC = mock(IExtensionAccessor.class);
        when(orderedCache.getAccessor(same(modifierA), eq(IExtensionAccessor.class))).thenReturn(wrappedA);
        when(orderedCache.getAccessor(same(modifierB), eq(IExtensionAccessor.class))).thenReturn(wrappedB);
        when(orderedCache.getAccessor(same(modifierC), eq(IExtensionAccessor.class))).thenReturn(wrappedC);
        final StructureDefinitionAccessorR5 orderedAccessor = new StructureDefinitionAccessorR5(orderedCache, resource);
        final ImmutableList<IExtensionAccessor> orderedResult = orderedAccessor.getModifierExtensions();
        assertThat(orderedResult).hasSize(3).containsExactly(wrappedA, wrappedB, wrappedC).doesNotHaveDuplicates();
        verify(orderedCache, times(3)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        // Case 2: element type contract - every entry is an IExtensionAccessor, no null placeholders.
        final IAccessorCache answeringCache = mock(IAccessorCache.class, invocation -> {
            if ("getAccessor".equals(invocation.getMethod().getName())) {
                return mock(IExtensionAccessor.class);
            }
            return Answers.RETURNS_DEFAULTS.answer(invocation);
        });
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of(mock(Extension.class), mock(Extension.class), mock(Extension.class)));
        final StructureDefinitionAccessorR5 answeringAccessor = new StructureDefinitionAccessorR5(answeringCache, wrappedStructureDefinition);
        final ImmutableList<IExtensionAccessor> answeringResult = answeringAccessor.getModifierExtensions();
        assertThat(answeringResult).hasSize(3).doesNotContainNull().allMatch(element -> element instanceof IExtensionAccessor);
    }

    /**
     * Covers: single element and bulk mutation attempts on the returned collection are rejected and
     * the content stays untouched (real ImmutableList, not a mutable ArrayList).
     */
    @Test
    void test_GetModifierExtensions_ReturnedCollectionIsImmutable() {
        // given - two modifier extensions
        final Extension first = mock(Extension.class);
        final Extension second = mock(Extension.class);
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of(first, second));
        final IExtensionAccessor wrappedFirst = mock(IExtensionAccessor.class);
        final IExtensionAccessor wrappedSecond = mock(IExtensionAccessor.class);
        when(cache.getAccessor(same(first), eq(IExtensionAccessor.class))).thenReturn(wrappedFirst);
        when(cache.getAccessor(same(second), eq(IExtensionAccessor.class))).thenReturn(wrappedSecond);
        final ImmutableList<IExtensionAccessor> result = accessor.getModifierExtensions();
        // Case 1: single element mutation attempts fail fast
        assertThatThrownBy(() -> result.add(mock(IExtensionAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.set(0, wrappedSecond)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(0)).isInstanceOf(UnsupportedOperationException.class);
        // Case 2: bulk mutation attempts are rejected as well
        assertThatThrownBy(() -> result.addAll(List.of(wrappedFirst, wrappedSecond))).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(result::clear).isInstanceOf(UnsupportedOperationException.class);
        // then - the original content is unchanged
        assertThat(result).hasSize(2).containsExactly(wrappedFirst, wrappedSecond);
    }

    /**
     * Covers: idempotency/side-effect freedom of consecutive calls and the fact that the accessor
     * never caches a stale result but always derives it from the current model.
     */
    @Test
    void test_GetModifierExtensions_RepeatedInvocationsAreStableAndModelDerived() {
        // Case 1: two consecutive calls deliver equal lists and do not mutate the model.
        final Extension first = mock(Extension.class);
        final Extension second = mock(Extension.class);
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of(first, second));
        final IExtensionAccessor wrappedFirst = mock(IExtensionAccessor.class);
        final IExtensionAccessor wrappedSecond = mock(IExtensionAccessor.class);
        when(cache.getAccessor(same(first), eq(IExtensionAccessor.class))).thenReturn(wrappedFirst);
        when(cache.getAccessor(same(second), eq(IExtensionAccessor.class))).thenReturn(wrappedSecond);
        final ImmutableList<IExtensionAccessor> firstResult = accessor.getModifierExtensions();
        final ImmutableList<IExtensionAccessor> secondResult = accessor.getModifierExtensions();
        assertThat(firstResult).isEqualTo(secondResult).hasSize(2).containsExactly(wrappedFirst, wrappedSecond);
        verify(wrappedStructureDefinition, never()).addModifierExtension(any(Extension.class));
        verify(wrappedStructureDefinition, never()).setModifierExtension(anyList());
        // Case 2: adding a third component to the underlying model is reflected by the next call.
        final List<Extension> backingList = new ArrayList<>(List.of(first, second));
        final Extension third = mock(Extension.class);
        final IExtensionAccessor wrappedThird = mock(IExtensionAccessor.class);
        when(cache.getAccessor(same(third), eq(IExtensionAccessor.class))).thenReturn(wrappedThird);
        final StructureDefinition mutableResource = mock(StructureDefinition.class);
        when(mutableResource.getModifierExtension()).thenAnswer(invocation -> backingList);
        final StructureDefinitionAccessorR5 mutableAccessor = new StructureDefinitionAccessorR5(cache, mutableResource);
        assertThat(mutableAccessor.getModifierExtensions()).hasSize(2);
        backingList.add(third);
        assertThat(mutableAccessor.getModifierExtensions()).hasSize(3).containsExactly(wrappedFirst, wrappedSecond, wrappedThird);
    }

    /**
     * Covers: exceptions raised by the cache are propagated unchanged and a corrupted model
     * (null component) surfaces the failure immediately instead of returning a broken list.
     */
    @Test
    void test_GetModifierExtensions_PropagatesFailuresOutOfTheCache() {
        // Case 1: the cache refuses to build an accessor -> exception reaches the caller unchanged.
        final Extension extension = mock(Extension.class);
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of(extension));
        when(cache.getAccessor(same(extension), eq(IExtensionAccessor.class))).thenThrow(new IllegalStateException("accessor not found"));
        assertThatThrownBy(accessor::getModifierExtensions).isInstanceOf(IllegalStateException.class).hasMessage("accessor not found");
        // Case 2: the modifierExtension list contains a null component (corrupted/legacy model).
        final IAccessorCache nullComponentCache = mock(IAccessorCache.class);
        final StructureDefinition corruptedResource = mock(StructureDefinition.class);
        when(corruptedResource.getModifierExtension()).thenReturn(Arrays.asList(null, mock(Extension.class)));
        when(nullComponentCache.getAccessor(any(), eq(IExtensionAccessor.class))).thenThrow(new NullPointerException("modifier extension component must not be null"));
        final StructureDefinitionAccessorR5 corruptedAccessor = new StructureDefinitionAccessorR5(nullComponentCache, corruptedResource);
        assertThatThrownBy(corruptedAccessor::getModifierExtensions).isInstanceOf(NullPointerException.class);
        verify(nullComponentCache).getAccessor(isNull(), eq(IExtensionAccessor.class));
    }

    /**
     * Covers: null wrapped resource, null modifier extension list, null cache resolution result and
     * a missing cache reference - all must fail fast with a NullPointerException.
     */
    @Test
    void test_GetModifierExtensions_NullAndInvalidUnderlyingModelHandling() {
        // Case 1: the private 'structureDefinition' reference is null -> fail fast, never return null.
        final StructureDefinitionAccessorR5 withoutResource = new StructureDefinitionAccessorR5(cache, wrappedStructureDefinition);
        forceStructureDefinitionToNull(withoutResource);
        assertThatThrownBy(withoutResource::getModifierExtensions).isInstanceOf(NullPointerException.class);
        // Case 2: the wrapped model reports a null modifier extension collection.
        final IAccessorCache nullListCache = mock(IAccessorCache.class);
        final StructureDefinition nullListResource = mock(StructureDefinition.class);
        doReturn(null).when(nullListResource).getModifierExtension();
        final StructureDefinitionAccessorR5 nullListAccessor = new StructureDefinitionAccessorR5(nullListCache, nullListResource);
        assertThatThrownBy(nullListAccessor::getModifierExtensions).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(nullListCache);
        // Case 3: valid components, but the cache resolves the first one to null -> the Guava
        //         collector rejects null elements, so no list with a "hole" can escape.
        final Extension first = mock(Extension.class);
        final Extension second = mock(Extension.class);
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of(first, second));
        final IExtensionAccessor valid = mock(IExtensionAccessor.class);
        doReturn(null).when(cache).getAccessor(same(first), eq(IExtensionAccessor.class));
        when(cache.getAccessor(same(second), eq(IExtensionAccessor.class))).thenReturn(valid);
        assertThatThrownBy(accessor::getModifierExtensions).isInstanceOf(NullPointerException.class);
        // Case 4: no usable cache reference at all - the dependency is mandatory.
        final StructureDefinition withSingleModifier = mock(StructureDefinition.class);
        lenient().when(withSingleModifier.getModifierExtension()).thenReturn(List.of(mock(Extension.class)));
        assertThatThrownBy(() -> new StructureDefinitionAccessorR5(null, withSingleModifier).getModifierExtensions()).isInstanceOf(NullPointerException.class);
    }

    /**
     * Covers: identical component references, semantically identical components and a cache handing
     * out one shared accessor - in all cases the multiplicity of the model is mirrored.
     */
    @Test
    void test_GetModifierExtensions_DuplicateComponentsAreNotCollapsed() {
        // Case 1: the very same component instance is referenced twice.
        final Extension sharedComponent = mock(Extension.class);
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of(sharedComponent, sharedComponent));
        final IExtensionAccessor sharedWrapped = mock(IExtensionAccessor.class);
        when(cache.getAccessor(same(sharedComponent), eq(IExtensionAccessor.class))).thenReturn(sharedWrapped);
        final ImmutableList<IExtensionAccessor> sameReferenceResult = accessor.getModifierExtensions();
        assertThat(sameReferenceResult).hasSize(2).containsExactly(sharedWrapped, sharedWrapped);
        verify(cache, times(2)).getAccessor(same(sharedComponent), eq(IExtensionAccessor.class));
        // Case 2: two different instances carrying identical content are both retained.
        final Extension contentA = new Extension().setUrl("http://example.org/sd#mod");
        final Extension contentB = new Extension().setUrl("http://example.org/sd#mod");
        final StructureDefinition duplicatedContentResource = mock(StructureDefinition.class);
        when(duplicatedContentResource.getModifierExtension()).thenReturn(List.of(contentA, contentB));
        final IAccessorCache contentCache = mock(IAccessorCache.class);
        final IExtensionAccessor wrappedContentA = mock(IExtensionAccessor.class);
        final IExtensionAccessor wrappedContentB = mock(IExtensionAccessor.class);
        when(contentCache.getAccessor(same(contentA), eq(IExtensionAccessor.class))).thenReturn(wrappedContentA);
        when(contentCache.getAccessor(same(contentB), eq(IExtensionAccessor.class))).thenReturn(wrappedContentB);
        final StructureDefinitionAccessorR5 duplicatedContentAccessor = new StructureDefinitionAccessorR5(contentCache, duplicatedContentResource);
        final ImmutableList<IExtensionAccessor> duplicatedContentResult = duplicatedContentAccessor.getModifierExtensions();
        assertThat(duplicatedContentResult).hasSize(2).containsExactly(wrappedContentA, wrappedContentB);
        verify(contentCache, times(2)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        // Case 3: the cache returns one shared accessor for every component - duplicates are legal.
        final IAccessorCache singleAccessorCache = mock(IAccessorCache.class);
        final IExtensionAccessor singleAccessor = mock(IExtensionAccessor.class);
        when(singleAccessorCache.getAccessor(any(Extension.class), eq(IExtensionAccessor.class))).thenReturn(singleAccessor);
        final StructureDefinition threeComponentResource = mock(StructureDefinition.class);
        when(threeComponentResource.getModifierExtension()).thenReturn(List.of(mock(Extension.class), mock(Extension.class), mock(Extension.class)));
        final StructureDefinitionAccessorR5 threeComponentAccessor = new StructureDefinitionAccessorR5(singleAccessorCache, threeComponentResource);
        assertThat(threeComponentAccessor.getModifierExtensions()).hasSize(3).containsExactly(singleAccessor, singleAccessor, singleAccessor);
    }

    /**
     * Covers: scale (1000 modifier components), volume of plain extensions being irrelevant and a
     * "rich" resource without modifiers short-circuiting to an empty list.
     */
    @Test
    void test_GetModifierExtensions_LargeCollectionsAndMixedExtensionCounts() {
        // Case 1: 1000 modifier extensions - no truncation, no reordering, exactly one lookup each.
        final int cardinality = 1000;
        final List<Extension> components = new ArrayList<>(cardinality);
        final Map<Extension, IExtensionAccessor> registry = new IdentityHashMap<>();
        for (int i = 0; i < cardinality; i++) {
            final Extension component = new Extension().setUrl("http://example.org/sd#mod" + i);
            components.add(component);
            registry.put(component, mock(IExtensionAccessor.class));
        }
        final IAccessorCache scaleCache = registryBackedCache(registry);
        final StructureDefinition scaleResource = mock(StructureDefinition.class);
        when(scaleResource.getModifierExtension()).thenReturn(components);
        final StructureDefinitionAccessorR5 scaleAccessor = new StructureDefinitionAccessorR5(scaleCache, scaleResource);
        final ImmutableList<IExtensionAccessor> scaleResult = scaleAccessor.getModifierExtensions();
        assertThat(scaleResult).hasSize(cardinality);
        for (int i = 0; i < cardinality; i++) {
            assertThat(scaleResult.get(i)).isSameAs(registry.get(components.get(i)));
        }
        verify(scaleCache, times(cardinality)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        // Case 2: 5000 plain extensions + exactly one modifier extension.
        final StructureDefinition mixedResource = new StructureDefinition();
        for (int i = 0; i < 5000; i++) {
            mixedResource.addExtension(new Extension().setUrl("http://example.org/plain" + i));
        }
        final Extension onlyModifier = new Extension().setUrl("http://example.org/sd#mod");
        mixedResource.addModifierExtension(onlyModifier);
        final IAccessorCache mixedCache = mock(IAccessorCache.class);
        final IExtensionAccessor mixedWrapped = mock(IExtensionAccessor.class);
        when(mixedCache.getAccessor(same(onlyModifier), eq(IExtensionAccessor.class))).thenReturn(mixedWrapped);
        final StructureDefinitionAccessorR5 mixedAccessor = new StructureDefinitionAccessorR5(mixedCache, mixedResource);
        final ImmutableList<IExtensionAccessor> mixedResult = mixedAccessor.getModifierExtensions();
        assertThat(mixedResult).hasSize(1).containsExactly(mixedWrapped);
        verify(mixedCache, times(1)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        // Case 3: a fully populated (rich) resource without any modifier extension.
        final StructureDefinition richResource = new StructureDefinition();
        richResource.setUrl("http://example.org/StructureDefinition/rich");
        richResource.setName("Rich");
        richResource.setType("Patient");
        for (int i = 0; i < 100; i++) {
            richResource.addExtension(new Extension().setUrl("http://example.org/plain" + i));
        }
        final IAccessorCache richCache = mock(IAccessorCache.class);
        final StructureDefinitionAccessorR5 richAccessor = new StructureDefinitionAccessorR5(richCache, richResource);
        assertThat(richAccessor.getModifierExtensions()).isNotNull();
        assertThat(richAccessor.getModifierExtensions()).isEmpty();
        verifyNoInteractions(richCache);
    }

    /**
     * Covers: reading modifier extensions has no side effect on the sibling {@code getExtensions()}
     * view, the invocation order is irrelevant and the logical state of the accessor is untouched.
     */
    @Test
    void test_GetModifierExtensions_IsolationFromSiblingAccessorsAndEqualityContract() {
        // given - a resource carrying both plain and modifier extensions
        final Extension plain = mock(Extension.class);
        final Extension modifier = mock(Extension.class);
        lenient().when(wrappedStructureDefinition.getExtension()).thenReturn(List.of(plain));
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of(modifier));
        final IExtensionAccessor wrappedPlain = mock(IExtensionAccessor.class);
        final IExtensionAccessor wrappedModifier = mock(IExtensionAccessor.class);
        when(cache.getAccessor(same(plain), eq(IExtensionAccessor.class))).thenReturn(wrappedPlain);
        when(cache.getAccessor(same(modifier), eq(IExtensionAccessor.class))).thenReturn(wrappedModifier);
        // Case 1 + 2: interleaved invocation of both derived views stays stable.
        final ImmutableList<IExtensionAccessor> extensionsBefore = accessor.getExtensions();
        final ImmutableList<IExtensionAccessor> modifiers = accessor.getModifierExtensions();
        final ImmutableList<IExtensionAccessor> extensionsAfter = accessor.getExtensions();
        assertThat(extensionsBefore).containsExactly(wrappedPlain);
        assertThat(modifiers).containsExactly(wrappedModifier);
        assertThat(extensionsAfter).isEqualTo(extensionsBefore).doesNotContain(wrappedModifier);
        verify(cache, times(2)).getAccessor(same(plain), eq(IExtensionAccessor.class));
        verify(cache, times(1)).getAccessor(same(modifier), eq(IExtensionAccessor.class));
        // Case 3: computing modifier extensions leaves the logical state of the accessor untouched
        //         (relevant for the class level @EqualsAndHashCode(callSuper = true) contract).
        final int hashCodeBefore = accessor.hashCode();
        assertThat(accessor).isEqualTo(accessor);
        accessor.getModifierExtensions();
        assertThat(accessor.hashCode()).isEqualTo(hashCodeBefore);
        assertThat(accessor).isEqualTo(accessor);
        verify(wrappedStructureDefinition, never()).addModifierExtension(any(Extension.class));
        verify(wrappedStructureDefinition, never()).setModifierExtension(anyList());
    }

    /**
     * Covers: parallel reads of a shared model and tolerance towards concurrent model mutation -
     * every produced list must be a well formed, non-null immutable list.
     */
    @Test
    void test_GetModifierExtensions_ConcurrentInvocationSafety() throws Exception {
        // given - five modifier extensions resolved through a thread safe registry
        final List<Extension> components = IntStream.rangeClosed(1, 5).mapToObj(index -> new Extension().setUrl("http://example.org/sd#mod" + index)).collect(Collectors.toList());
        final Map<Extension, IExtensionAccessor> registry = Collections.synchronizedMap(new IdentityHashMap<>());
        for (Extension component : components) {
            registry.put(component, mock(IExtensionAccessor.class));
        }
        final IAccessorCache concurrentCache = registryBackedCache(registry);
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(components);
        final StructureDefinitionAccessorR5 concurrentAccessor = new StructureDefinitionAccessorR5(concurrentCache, wrappedStructureDefinition);
        final List<IExtensionAccessor> expected = components.stream().map(registry::get).collect(Collectors.toList());
        // Case 1: eight threads read the very same model concurrently.
        final int threadCount = 8;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            final Callable<ImmutableList<IExtensionAccessor>> readTask = concurrentAccessor::getModifierExtensions;
            final List<Future<ImmutableList<IExtensionAccessor>>> futures = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(readTask));
            }
            for (Future<ImmutableList<IExtensionAccessor>> future : futures) {
                assertThat(future.get(30, TimeUnit.SECONDS)).isNotNull().containsExactlyElementsOf(expected);
            }
        } finally {
            executor.shutdownNow();
        }
        // Case 2: a writer swaps the modifier extension list while readers evaluate it. Every result
        //         must reflect either the pre- or post-mutation state, never a torn mixture.
        final List<Extension> twoElements = List.of(components.get(0), components.get(1));
        final List<Extension> threeElements = List.of(components.get(0), components.get(1), components.get(2));
        final AtomicReference<List<Extension>> currentModel = new AtomicReference<>(twoElements);
        final StructureDefinition volatileResource = mock(StructureDefinition.class);
        when(volatileResource.getModifierExtension()).thenAnswer(invocation -> currentModel.get());
        final StructureDefinitionAccessorR5 volatileAccessor = new StructureDefinitionAccessorR5(concurrentCache, volatileResource);
        final ExecutorService stressExecutor = Executors.newFixedThreadPool(4);
        try {
            final CountDownLatch startSignal = new CountDownLatch(1);
            final List<Future<Void>> futures = new ArrayList<>();
            final Callable<Void> writerTask = () -> {
                startSignal.await();
                for (int i = 0; i < 2000; i++) {
                    currentModel.set(i % 2 == 0 ? threeElements : twoElements);
                }
                return null;
            };
            futures.add(stressExecutor.submit(writerTask));
            final Callable<Void> readerTask = () -> {
                startSignal.await();
                for (int i = 0; i < 200; i++) {
                    final ImmutableList<IExtensionAccessor> result = volatileAccessor.getModifierExtensions();
                    assertThat(result).isNotNull().doesNotContainNull();
                    assertThat(result.size()).isBetween(2, 3);
                }
                return null;
            };
            for (int i = 0; i < 3; i++) {
                futures.add(stressExecutor.submit(readerTask));
            }
            startSignal.countDown();
            for (Future<Void> future : futures) {
                future.get(30, TimeUnit.SECONDS);
            }
        } finally {
            stressExecutor.shutdownNow();
        }
    }

    /**
     * Covers: only top-level components are mapped (nested sub-extensions are not flattened),
     * document order is preserved and component metadata (id/url) does not influence the mapping.
     */
    @Test
    void test_GetModifierExtensions_NestedContentAndDeserializedModels() {
        // Case 1: two modifier components, each carrying nested child extensions.
        final Extension nestedFirst = new Extension();
        nestedFirst.setId("mod-1");
        nestedFirst.setUrl("http://example.org/sd#mod1");
        nestedFirst.addExtension(new Extension().setUrl("http://example.org/child1"));
        nestedFirst.addExtension(new Extension().setUrl("http://example.org/child2"));
        final Extension nestedSecond = new Extension();
        nestedSecond.setId("mod-2");
        nestedSecond.setUrl("http://example.org/sd#mod2");
        nestedSecond.addExtension(new Extension().setUrl("http://example.org/child3"));
        final StructureDefinition nestedResource = new StructureDefinition();
        nestedResource.addModifierExtension(nestedFirst);
        nestedResource.addModifierExtension(nestedSecond);
        final IAccessorCache nestedCache = mock(IAccessorCache.class);
        final IExtensionAccessor wrappedNestedFirst = mock(IExtensionAccessor.class);
        final IExtensionAccessor wrappedNestedSecond = mock(IExtensionAccessor.class);
        when(nestedCache.getAccessor(same(nestedFirst), eq(IExtensionAccessor.class))).thenReturn(wrappedNestedFirst);
        when(nestedCache.getAccessor(same(nestedSecond), eq(IExtensionAccessor.class))).thenReturn(wrappedNestedSecond);
        final StructureDefinitionAccessorR5 nestedAccessor = new StructureDefinitionAccessorR5(nestedCache, nestedResource);
        assertThat(nestedAccessor.getModifierExtensions()).hasSize(2).containsExactly(wrappedNestedFirst, wrappedNestedSecond);
        // Case 2: the accessor derives its result from the deserialized model.
        // NOTE: the resource below mirrors, element by element, a FHIR R5 StructureDefinition
        // document carrying a "modifierExtension" array. A real JSON round trip is deliberately
        // avoided to keep this unit test free of any FhirContext/parser bootstrap dependency.
        final StructureDefinition deserializedEquivalent = new StructureDefinition();
        deserializedEquivalent.setUrl("http://example.org/StructureDefinition/example-profile");
        deserializedEquivalent.setName("ExampleProfile");
        deserializedEquivalent.setType("Patient");
        final Extension documentEntryZebra = new Extension().setUrl("http://example.org/sd#zebra");
        final Extension documentEntryAlpha = new Extension().setUrl("http://example.org/sd#alpha");
        deserializedEquivalent.addModifierExtension(documentEntryZebra);
        deserializedEquivalent.addModifierExtension(documentEntryAlpha);
        final IAccessorCache documentCache = mock(IAccessorCache.class);
        final IExtensionAccessor wrappedZebra = mock(IExtensionAccessor.class);
        final IExtensionAccessor wrappedAlpha = mock(IExtensionAccessor.class);
        when(documentCache.getAccessor(same(documentEntryZebra), eq(IExtensionAccessor.class))).thenReturn(wrappedZebra);
        when(documentCache.getAccessor(same(documentEntryAlpha), eq(IExtensionAccessor.class))).thenReturn(wrappedAlpha);
        final StructureDefinitionAccessorR5 documentAccessor = new StructureDefinitionAccessorR5(documentCache, deserializedEquivalent);
        assertThat(documentAccessor.getModifierExtensions()).hasSize(2).containsExactly(wrappedZebra, wrappedAlpha);
        // Case 3: identifiers/metadata on the component neither filter nor transform the mapping.
        final Extension canonicalModifier = new Extension();
        canonicalModifier.setId("some-id-attribute");
        canonicalModifier.setUrl("http://hl7.org/fhir/StructureDefinition/variable");
        final StructureDefinition canonicalResource = new StructureDefinition();
        canonicalResource.addModifierExtension(canonicalModifier);
        final IAccessorCache canonicalCache = mock(IAccessorCache.class);
        final IExtensionAccessor wrappedCanonical = mock(IExtensionAccessor.class);
        when(canonicalCache.getAccessor(same(canonicalModifier), eq(IExtensionAccessor.class))).thenReturn(wrappedCanonical);
        final StructureDefinitionAccessorR5 canonicalAccessor = new StructureDefinitionAccessorR5(canonicalCache, canonicalResource);
        assertThat(canonicalAccessor.getModifierExtensions()).hasSize(1).containsExactly(wrappedCanonical);
    }

    /**
     * Covers: any IExtensionAccessor implementation (custom/mock, dynamic proxy) is accepted
     * polymorphically and the returned collection offers the full read-only List API.
     */
    @Test
    void test_GetModifierExtensions_AcceptsAnyExtensionAccessorImplementation() {
        // Case 1: a custom (non HAPI backed) implementation is honoured polymorphically.
        final Extension extension = mock(Extension.class);
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of(extension));
        final IExtensionAccessor customImplementation = mock(IExtensionAccessor.class, withSettings().name("MyCustomExtensionAccessor"));
        when(cache.getAccessor(same(extension), eq(IExtensionAccessor.class))).thenReturn(customImplementation);
        final ImmutableList<IExtensionAccessor> customResult = accessor.getModifierExtensions();
        assertThat(customResult).hasSize(1).containsExactly(customImplementation);
        assertThat(customResult.get(0)).isInstanceOf(IExtensionAccessor.class);
        // Case 2: a dynamically implemented accessor (java.lang.reflect.Proxy) is equally valid.
        final IExtensionAccessor dynamicImplementation = (IExtensionAccessor) Proxy.newProxyInstance(IExtensionAccessor.class.getClassLoader(), new Class<?>[] { IExtensionAccessor.class }, (proxyInstance, method, args) -> {
            switch(method.getName()) {
                case "toString":
                    return "DynamicExtensionAccessor";
                case "hashCode":
                    return System.identityHashCode(proxyInstance);
                case "equals":
                    return args != null && args.length > 0 && proxyInstance == args[0];
                default:
                    return null;
            }
        });
        final IAccessorCache proxyCache = mock(IAccessorCache.class);
        final StructureDefinition proxyResource = mock(StructureDefinition.class);
        when(proxyResource.getModifierExtension()).thenReturn(List.of(mock(Extension.class)));
        when(proxyCache.getAccessor(any(Extension.class), eq(IExtensionAccessor.class))).thenReturn(dynamicImplementation);
        final StructureDefinitionAccessorR5 proxyAccessor = new StructureDefinitionAccessorR5(proxyCache, proxyResource);
        final ImmutableList<IExtensionAccessor> proxyResult = proxyAccessor.getModifierExtensions();
        assertThat(proxyResult).hasSize(1).doesNotContainNull();
        assertThat(proxyResult.get(0)).isInstanceOf(IExtensionAccessor.class);
        assertThatThrownBy(() -> proxyResult.add(dynamicImplementation)).isInstanceOf(UnsupportedOperationException.class);
        // Case 3: the read-only API surface behaves like a regular List over the mapped accessors.
        final Extension firstComponent = mock(Extension.class);
        final Extension secondComponent = mock(Extension.class);
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of(firstComponent, secondComponent));
        final IExtensionAccessor firstAccessor = mock(IExtensionAccessor.class);
        final IExtensionAccessor secondAccessor = mock(IExtensionAccessor.class);
        when(cache.getAccessor(same(firstComponent), eq(IExtensionAccessor.class))).thenReturn(firstAccessor);
        when(cache.getAccessor(same(secondComponent), eq(IExtensionAccessor.class))).thenReturn(secondAccessor);
        final ImmutableList<IExtensionAccessor> readOnlyResult = accessor.getModifierExtensions();
        assertThat(readOnlyResult).hasSize(2).contains(secondAccessor).contains(firstAccessor);
        assertThat(readOnlyResult.indexOf(secondAccessor)).isEqualTo(1);
        assertThat(readOnlyResult.subList(0, 1)).containsExactly(firstAccessor);
        final List<IExtensionAccessor> iterated = new ArrayList<>();
        for (IExtensionAccessor element : readOnlyResult) {
            iterated.add(element);
        }
        assertThat(iterated).containsExactly(firstAccessor, secondAccessor);
        assertThatThrownBy(() -> readOnlyResult.removeIf(element -> true)).isInstanceOf(UnsupportedOperationException.class);
    }

    /**
     * Covers: because {@code IAccessorCache#getAccessor} is generic, a misbehaving cache can hand
     * back an arbitrary object - the compiler inserted checkcast must fail fast instead of leaking
     * a wrongly typed element into the ImmutableList.
     */
    @Test
    void test_GetModifierExtensions_ClassCastExceptionOnIncompatibleCacheReturnType() {
        // Case 1: the cache returns a plain String (unchecked assignment via type erasure).
        final Extension extension = mock(Extension.class);
        when(wrappedStructureDefinition.getModifierExtension()).thenReturn(List.of(extension));
        doReturn("NOT_AN_ACCESSOR").when(cache).getAccessor(same(extension), eq(IExtensionAccessor.class));
        assertThatThrownBy(accessor::getModifierExtensions).isInstanceOf(ClassCastException.class).hasMessageContaining("java.lang.String");
        // Case 2: a legitimate accessor of a different flavour is still rejected - the stream aborts
        //         on the very first component, so the cache is consulted exactly once.
        final StructureDefinition twoComponentResource = mock(StructureDefinition.class);
        when(twoComponentResource.getModifierExtension()).thenReturn(List.of(mock(Extension.class), mock(Extension.class)));
        final IAccessorCache foreignCache = mock(IAccessorCache.class);
        doReturn(new ForeignAccessor()).when(foreignCache).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        final StructureDefinitionAccessorR5 foreignAccessor = new StructureDefinitionAccessorR5(foreignCache, twoComponentResource);
        assertThatThrownBy(foreignAccessor::getModifierExtensions).isInstanceOf(ClassCastException.class);
        verify(foreignCache, times(1)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        // Case 3: a type whose simple name is textually identical to the expected interface but
        //         which is a different runtime type is rejected as well - the contract is enforced
        //         by class identity, not by class name.
        final Object sameNamedForeignType = Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] { DuplicateTypes.IExtensionAccessor.class }, (proxyInstance, method, args) -> null);
        final IAccessorCache duplicateNameCache = mock(IAccessorCache.class);
        final StructureDefinition duplicateNameResource = mock(StructureDefinition.class);
        when(duplicateNameResource.getModifierExtension()).thenReturn(List.of(mock(Extension.class)));
        doReturn(sameNamedForeignType).when(duplicateNameCache).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        final StructureDefinitionAccessorR5 duplicateNameAccessor = new StructureDefinitionAccessorR5(duplicateNameCache, duplicateNameResource);
        assertThatThrownBy(duplicateNameAccessor::getModifierExtensions).isInstanceOf(ClassCastException.class);
    }
}