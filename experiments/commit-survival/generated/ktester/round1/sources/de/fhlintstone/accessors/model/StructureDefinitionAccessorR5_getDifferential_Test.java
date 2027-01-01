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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.jupiter.api.DisplayName;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR5_getDifferential_Test {

    /**
     * The wrapped (external) resource.
     */
    private StructureDefinition wrappedStructureDefinition;

    /**
     * The dependency (accessor cache / factory) used by the target class.
     */
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private StructureDefinitionAccessorR5 accessor;

    /**
     * Test local, domain specific exception used to prove that cache failures keep their exact type.
     */
    private static final class AccessorResolutionException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        private AccessorResolutionException(final String message) {
            super(message);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: build the dependencies and the target instance once per test.
        this.wrappedStructureDefinition = mock(StructureDefinition.class);
        this.cache = mock(IAccessorCache.class);
        this.accessor = new StructureDefinitionAccessorR5(this.cache, this.wrappedStructureDefinition);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references so that no state leaks between tests.
        this.accessor = null;
        this.cache = null;
        this.wrappedStructureDefinition = null;
    }

    /**
     * Builds an additional accessor around the given model, re-using the shared cache mock.
     */
    private StructureDefinitionAccessorR5 accessorFor(final StructureDefinition structureDefinition) {
        return new StructureDefinitionAccessorR5(this.cache, structureDefinition);
    }

    /**
     * Forces the private {@code structureDefinition} field of the given accessor to the supplied value.
     */
    private static void forceWrappedModel(final StructureDefinitionAccessorR5 target, final StructureDefinition model) throws Exception {
        final Field field = StructureDefinitionAccessorR5.class.getDeclaredField("structureDefinition");
        field.setAccessible(true);
        field.set(target, model);
    }

    /**
     * Builds a concrete differential element carrying the given path.
     */
//     private static BackboneElement differentialElement(final String path) {
//         final ElementDefinition element = new ElementDefinition();
//         element.setPath(path);
//         return element;
//     }

    @Test
    void test_GetDifferential_WithoutDifferential() {
        // Given
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(false);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = this.accessor.getDifferential();
        // Then
        assertThat(result).isEmpty();
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetDifferential_WithDifferential() {
        // Given
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(expected);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = this.accessor.getDifferential();
        // Then
        assertThat(result).isPresent();
        assertThat(result).contains(expected);
        verify(this.cache).getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    void test_GetDifferential_DifferentialIsPassedToTheCacheUnchanged() {
        // Given
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(expected);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> first = this.accessor.getDifferential();
        final Optional<IStructureDefinitionDifferentialComponentAccessor> second = this.accessor.getDifferential();
        // Then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains(expected);
    }

    @Test
    @DisplayName("differential present -> Optional.of(<cached accessor>)")
    void test_GetDifferential_WithDifferential_ReturnsCachedAccessor() {
        // Given
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(expected);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = this.accessor.getDifferential();
        // Then: the TRUE branch is taken and the cached accessor is propagated unchanged
        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(expected);
        verify(this.cache).getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    @DisplayName("real model with one element -> identical differential forwarded to the cache")
    void test_GetDifferential_RealModelWithOneElement_ForwardsIdenticalDifferential() {
        // Given: a genuine HAPI R5 model carrying exactly one differential element
        final StructureDefinition structureDefinition = new StructureDefinition();
        final StructureDefinitionDifferentialComponent differential = new StructureDefinitionDifferentialComponent();
        differential.addElement(differentialElement("Patient.name"));
        structureDefinition.setDifferential(differential);
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.cache.getAccessor(same(differential), eq(IStructureDefinitionDifferentialComponentAccessor.class))).thenReturn(expected);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessorFor(structureDefinition).getDifferential();
        // Then: delegation to the cache, content untouched
        assertThat(result).contains(expected);
        assertThat(differential.getElement()).hasSize(1);
        verify(this.cache).getAccessor(same(differential), eq(IStructureDefinitionDifferentialComponentAccessor.class));
    }

    @Test
    @DisplayName("instantiated but empty differential is still considered present")
    void test_GetDifferential_InstantiatedButEmptyDifferential_IsStillPresent() {
        // Given: the differential object exists, but carries no elements at all
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setDifferential(new StructureDefinitionDifferentialComponent());
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.cache.getAccessor(any(StructureDefinitionDifferentialComponent.class), eq(IStructureDefinitionDifferentialComponentAccessor.class))).thenReturn(expected);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessorFor(structureDefinition).getDifferential();
        // Then: an empty differential is NOT treated as a missing differential
        assertThat(result).isPresent();
        assertThat(result).contains(expected);
    }

    @Test
    @DisplayName("richly populated differential behaves exactly like the minimal one")
    void test_GetDifferential_RichlyPopulatedDifferential_BehavesLikeMinimalOne() {
        // Given: three differential elements
        final StructureDefinition structureDefinition = new StructureDefinition();
        final StructureDefinitionDifferentialComponent differential = new StructureDefinitionDifferentialComponent().addElement(differentialElement("Patient.name")).addElement(differentialElement("Patient.gender")).addElement(differentialElement("Patient.birthDate"));
        structureDefinition.setDifferential(differential);
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.cache.getAccessor(same(differential), eq(IStructureDefinitionDifferentialComponentAccessor.class))).thenReturn(expected);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessorFor(structureDefinition).getDifferential();
        // Then: the branch decision depends only on presence, not on the amount of content
        assertThat(result).contains(expected);
        assertThat(differential.getElement()).hasSize(3);
        verify(this.cache, times(1)).getAccessor(same(differential), eq(IStructureDefinitionDifferentialComponentAccessor.class));
    }

    @Test
    @DisplayName("a copied differential of the wrapped model is forwarded, not the source one")
    void test_GetDifferential_ForwardsOwnCopiedDifferential() {
        // Given: the differential of the target stems from a deep copy of another resource
        final StructureDefinition source = new StructureDefinition();
        source.setDifferential(new StructureDefinitionDifferentialComponent().addElement(differentialElement("Patient.name")));
        final StructureDefinition target = new StructureDefinition();
        final StructureDefinitionDifferentialComponent copied = source.getDifferential().copy();
        target.setDifferential(copied);
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.cache.getAccessor(same(copied), eq(IStructureDefinitionDifferentialComponentAccessor.class))).thenReturn(expected);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessorFor(target).getDifferential();
        // Then: the locally owned differential instance is used
        assertThat(copied).isNotSameAs(source.getDifferential());
        assertThat(result).contains(expected);
        verify(this.cache).getAccessor(same(copied), eq(IStructureDefinitionDifferentialComponentAccessor.class));
    }

    @Test
    @DisplayName("no differential -> Optional.empty() and no cache lookup")
    void test_GetDifferential_WithoutDifferential_ReturnsEmptyOptional() {
        // Given
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(false);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = this.accessor.getDifferential();
        // Then
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("explicitly cleared differential short-circuits before the cache")
    void test_GetDifferential_ClearedDifferential_NeverTouchesTheCache() {
        // Given: differential set and afterwards removed again
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setDifferential(new StructureDefinitionDifferentialComponent());
        structureDefinition.setDifferential(null);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessorFor(structureDefinition).getDifferential();
        // Then
        assertThat(result).isEmpty();
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("repeated calls with a differential stay consistent and re-delegate every time")
    void test_GetDifferential_RepeatedCallsWithDifferential_AreConsistent() {
        // Given
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(expected);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> first = this.accessor.getDifferential();
        final Optional<IStructureDefinitionDifferentialComponentAccessor> second = this.accessor.getDifferential();
        // Then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains(expected);
        verify(this.cache, times(2)).getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    @DisplayName("repeated calls without a differential stay empty and side effect free")
    void test_GetDifferential_RepeatedCallsWithoutDifferential_StayEmpty() {
        // Given
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(false);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> first = this.accessor.getDifferential();
        final Optional<IStructureDefinitionDifferentialComponentAccessor> second = this.accessor.getDifferential();
        // Then
        assertThat(first).isEmpty();
        assertThat(second).isEmpty();
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("cache returning null surfaces as a fail-fast NullPointerException")
    void test_GetDifferential_CacheReturnsNull_ThrowsNullPointerException() {
        // Given
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(null);
        // When/Then: Optional.of(...) rejects null - no silent Optional.empty()
        assertThatThrownBy(this.accessor::getDifferential).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("IllegalStateException of the cache propagates unwrapped")
    void test_GetDifferential_CacheThrowsIllegalStateException_PropagatesUnwrapped() {
        // Given
        final IllegalStateException failure = new IllegalStateException("cache miss");
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenThrow(failure);
        // When/Then
        assertThatThrownBy(this.accessor::getDifferential).isSameAs(failure);
    }

    @Test
    @DisplayName("IllegalArgumentException of the cache propagates unwrapped")
    void test_GetDifferential_CacheThrowsIllegalArgumentException_PropagatesUnwrapped() {
        // Given
        final IllegalArgumentException failure = new IllegalArgumentException("unsupported accessor type");
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenThrow(failure);
        // When/Then
        assertThatThrownBy(this.accessor::getDifferential).isSameAs(failure);
    }

    @Test
    @DisplayName("domain specific cache exceptions keep their exact type and message")
    void test_GetDifferential_CustomCacheException_KeepsTypeAndMessage() {
        // Given
        final AccessorResolutionException failure = new AccessorResolutionException("cannot resolve differential");
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenThrow(failure);
        // When/Then
        assertThatThrownBy(this.accessor::getDifferential).isSameAs(failure).isInstanceOf(RuntimeException.class).hasMessage("cannot resolve differential");
    }

    @Test
    @DisplayName("java.lang.Error thrown by the cache is not caught nor recovered from")
    void test_GetDifferential_CacheThrowsError_PropagatesUnwrapped() {
        // Given
        final AssertionError failure = new AssertionError("cache invariant violated");
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenThrow(failure);
        // When/Then
        assertThatThrownBy(this.accessor::getDifferential).isSameAs(failure);
    }

    @Test
    @DisplayName("no memoization: every invocation re-delegates to the cache")
    void test_GetDifferential_NoMemoization_SecondCallSeesLaterCacheFailure() {
        // Given: the cache answers successfully once and fails afterwards
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(expected).thenThrow(new IllegalStateException("cache closed"));
        // When/Then
        assertThat(this.accessor.getDifferential()).contains(expected);
        assertThatThrownBy(this.accessor::getDifferential).isInstanceOf(IllegalStateException.class).hasMessage("cache closed");
        verify(this.cache, times(2)).getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    @DisplayName("missing cache dependency + differential present -> NullPointerException")
    void test_GetDifferential_MissingCacheDependency_WithDifferential_ThrowsNullPointerException() {
        // Given: the accessor is built without a cache dependency
        final StructureDefinitionAccessorR5 accessorWithoutCache = new StructureDefinitionAccessorR5(null, this.wrappedStructureDefinition);
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        // When/Then: the TRUE branch dereferences the missing cache
        assertThatThrownBy(accessorWithoutCache::getDifferential).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("missing cache dependency + no differential -> safe Optional.empty()")
    void test_GetDifferential_MissingCacheDependency_WithoutDifferential_ReturnsEmptyOptional() {
        // Given
        final StructureDefinitionAccessorR5 accessorWithoutCache = new StructureDefinitionAccessorR5(null, this.wrappedStructureDefinition);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(false);
        // When/Then: the FALSE branch never touches the cache dependency
        assertThat(accessorWithoutCache.getDifferential()).isEmpty();
    }

    @Test
    @SuppressWarnings("unchecked")
    @DisplayName("wrong typed cache result never escapes as a valid differential accessor")
    void test_GetDifferential_WrongTypedCacheResult_IsRejectedByTheErasedCast() {
        // Given: a misbehaving cache hands out an accessor of a completely different type
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenAnswer(invocation -> mock(IExtensionAccessor.class));
        // When/Then: the compiler inserted check-cast rejects the foreign object
        assertThatThrownBy(() -> {
            final Optional<IStructureDefinitionDifferentialComponentAccessor> result = StructureDefinitionAccessorR5_getDifferential_Test.this.accessor.getDifferential();
            // implicit check-cast
            final IStructureDefinitionDifferentialComponentAccessor unwrapped = result.get();
            assertThat(unwrapped).isNotNull();
        }).isInstanceOf(ClassCastException.class);
    }

    @Test
    @DisplayName("a snapshot is never used as a differential fallback")
    void test_GetDifferential_SnapshotIsNotUsedAsFallback() {
        // Given: a model that only owns a snapshot
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setSnapshot(new StructureDefinitionSnapshotComponent());
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessorFor(structureDefinition).getDifferential();
        // Then
        assertThat(result).isEmpty();
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("lone differential is reported correctly although nothing else is set")
    void test_GetDifferential_LoneDifferential_IsReportedCorrectly() {
        // Given
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setDifferential(new StructureDefinitionDifferentialComponent().addElement(differentialElement("Patient.name")));
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.cache.getAccessor(any(StructureDefinitionDifferentialComponent.class), eq(IStructureDefinitionDifferentialComponentAccessor.class))).thenReturn(expected);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessorFor(structureDefinition).getDifferential();
        // Then
        assertThat(result).contains(expected);
    }

    @Test
    @DisplayName("adding a differential after construction is picked up on the next call")
    void test_GetDifferential_AddingDifferentialAfterConstruction_IsPickedUp() {
        // Given: the model starts without a differential
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(false, true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(expected);
        // When: first call before, second call after the mutation
        final Optional<IStructureDefinitionDifferentialComponentAccessor> beforeMutation = this.accessor.getDifferential();
        final Optional<IStructureDefinitionDifferentialComponentAccessor> afterMutation = this.accessor.getDifferential();
        // Then: the current model state decides, nothing is frozen at construction time
        assertThat(beforeMutation).isEmpty();
        assertThat(afterMutation).contains(expected);
        verify(this.cache, times(1)).getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    @DisplayName("removing a differential switches the method back to the FALSE branch")
    void test_GetDifferential_RemovingDifferential_SwitchesToEmptyBranch() {
        // Given
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true, false);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(expected);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> beforeRemoval = this.accessor.getDifferential();
        final Optional<IStructureDefinitionDifferentialComponentAccessor> afterRemoval = this.accessor.getDifferential();
        // Then
        assertThat(beforeRemoval).contains(expected);
        assertThat(afterRemoval).isEmpty();
        verify(this.cache, times(1)).getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    @DisplayName("replacing the differential forwards the latest instance, never a stale one")
    void test_GetDifferential_ReplacedDifferential_ForwardsLatestInstance() {
        // Given
        final StructureDefinitionDifferentialComponent firstDifferential = mock(StructureDefinitionDifferentialComponent.class);
        final StructureDefinitionDifferentialComponent secondDifferential = mock(StructureDefinitionDifferentialComponent.class);
        final IStructureDefinitionDifferentialComponentAccessor firstAccessor = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        final IStructureDefinitionDifferentialComponentAccessor secondAccessor = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(firstDifferential, secondDifferential);
        when(this.cache.getAccessor(firstDifferential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(firstAccessor);
        when(this.cache.getAccessor(secondDifferential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(secondAccessor);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> beforeReplacement = this.accessor.getDifferential();
        final Optional<IStructureDefinitionDifferentialComponentAccessor> afterReplacement = this.accessor.getDifferential();
        // Then
        assertThat(beforeReplacement).contains(firstAccessor);
        assertThat(afterReplacement).contains(secondAccessor);
        verify(this.cache).getAccessor(firstDifferential, IStructureDefinitionDifferentialComponentAccessor.class);
        verify(this.cache).getAccessor(secondDifferential, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    @DisplayName("read-only contract: the wrapped FHIR model is not touched")
    void test_GetDifferential_DoesNotMutateTheWrappedModel() {
        // Given
        final StructureDefinition structureDefinition = new StructureDefinition();
        final StructureDefinitionDifferentialComponent differential = new StructureDefinitionDifferentialComponent().addElement(differentialElement("Patient.name")).addElement(differentialElement("Patient.gender"));
        structureDefinition.setDifferential(differential);
        final int elementCountBefore = differential.getElement().size();
        final int differentialHashBefore = differential.hashCode();
        final int modelHashBefore = structureDefinition.hashCode();
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.cache.getAccessor(same(differential), eq(IStructureDefinitionDifferentialComponentAccessor.class))).thenReturn(expected);
        // When
        final StructureDefinitionAccessorR5 target = accessorFor(structureDefinition);
        assertThat(target.getDifferential()).contains(expected);
        assertThat(target.getDifferential()).contains(expected);
        // Then: nothing is lazily initialized, normalized or replaced
        assertThat(structureDefinition.getDifferential()).isSameAs(differential);
        assertThat(differential.getElement()).hasSize(elementCountBefore);
        assertThat(differential.hashCode()).isEqualTo(differentialHashBefore);
        assertThat(structureDefinition.hashCode()).isEqualTo(modelHashBefore);
    }

    @Test
    @DisplayName("value semantics stay stable: getDifferential() introduces no hidden state")
    void test_GetDifferential_DoesNotIntroduceHiddenState() {
        // Given
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(expected);
        final int hashBefore = this.accessor.hashCode();
        // When
        this.accessor.getDifferential();
        this.accessor.getDifferential();
        // Then
        assertThat(this.accessor.hashCode()).isEqualTo(hashBefore);
    }

    @Test
    @DisplayName("interleaved calls of other getters cannot disturb the differential result")
    void test_GetDifferential_InterleavedWithOtherGetters_StaysStable() {
        // Given: a fully populated (real) model
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName("Patient Profile");
        structureDefinition.setUrl("http://example.org/StructureDefinition/patient-profile");
        structureDefinition.setType("Patient");
        final StructureDefinitionDifferentialComponent differential = new StructureDefinitionDifferentialComponent().addElement(differentialElement("Patient.name"));
        structureDefinition.setDifferential(differential);
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.cache.getAccessor(same(differential), eq(IStructureDefinitionDifferentialComponentAccessor.class))).thenReturn(expected);
        final StructureDefinitionAccessorR5 target = accessorFor(structureDefinition);
        // When
        assertThat(target.getName()).contains("Patient Profile");
        final Optional<IStructureDefinitionDifferentialComponentAccessor> first = target.getDifferential();
        assertThat(target.getUrl()).contains("http://example.org/StructureDefinition/patient-profile");
        final Optional<IStructureDefinitionDifferentialComponentAccessor> second = target.getDifferential();
        // Then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains(expected);
    }

    @Test
    @DisplayName("16 concurrent readers all receive the very same cached accessor")
    void test_GetDifferential_ConcurrentAccess_WithDifferential() throws Exception {
        // Given
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(expected);
        final int threadCount = 16;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch ready = new CountDownLatch(threadCount);
        final CountDownLatch startSignal = new CountDownLatch(1);
        final List<Future<Optional<IStructureDefinitionDifferentialComponentAccessor>>> futures = new ArrayList<>(threadCount);
        try {
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    startSignal.await();
                    return this.accessor.getDifferential();
                }));
            }
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            startSignal.countDown();
            // When/Then
            for (final Future<Optional<IStructureDefinitionDifferentialComponentAccessor>> future : futures) {
                assertThat(future.get(10, TimeUnit.SECONDS)).contains(expected);
            }
        } finally {
            executor.shutdownNow();
        }
        verify(this.cache, times(threadCount)).getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    @DisplayName("16 concurrent readers of the FALSE branch remain side effect free")
    void test_GetDifferential_ConcurrentAccess_WithoutDifferential() throws Exception {
        // Given
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(false);
        final int threadCount = 16;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch ready = new CountDownLatch(threadCount);
        final CountDownLatch startSignal = new CountDownLatch(1);
        final List<Future<Optional<IStructureDefinitionDifferentialComponentAccessor>>> futures = new ArrayList<>(threadCount);
        try {
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    startSignal.await();
                    return this.accessor.getDifferential();
                }));
            }
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            startSignal.countDown();
            for (final Future<Optional<IStructureDefinitionDifferentialComponentAccessor>> future : futures) {
                assertThat(future.get(10, TimeUnit.SECONDS)).isEmpty();
            }
        } finally {
            executor.shutdownNow();
        }
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("signature level protection of the public contract")
    void test_GetDifferential_MethodSignatureMatchesTheContract() throws Exception {
        // Given/When
        final Method method = StructureDefinitionAccessorR5.class.getMethod("getDifferential");
        // Then: public, no parameters, Optional<IStructureDefinitionDifferentialComponentAccessor>
        assertThat(Modifier.isPublic(method.getModifiers())).isTrue();
        assertThat(method.getParameterCount()).isZero();
        assertThat(method.getReturnType()).isEqualTo(Optional.class);
        final Type[] typeArguments = ((ParameterizedType) method.getGenericReturnType()).getActualTypeArguments();
        assertThat(typeArguments).hasSize(1);
        assertThat(typeArguments[0]).isEqualTo(IStructureDefinitionDifferentialComponentAccessor.class);
        // The implementation declares (and therefore overrides) the interface method itself
        assertThat(StructureDefinitionAccessorR5.class.getDeclaredMethod("getDifferential")).isSameAs(method);
        assertThat(IStructureDefinitionAccessor.class.getMethod("getDifferential").getReturnType()).isEqualTo(Optional.class);
    }

    @Test
    @DisplayName("happy path Optional supports standard functional chaining")
    void test_GetDifferential_OptionalSemanticsOnHappyPath() {
        // Given
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(expected);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = this.accessor.getDifferential();
        // Then
        assertThat(result).isNotNull();
        assertThat(result.get()).isInstanceOf(IStructureDefinitionDifferentialComponentAccessor.class);
        final boolean[] callbackExecuted = { false };
        result.map(value -> {
            callbackExecuted[0] = true;
            return value;
        });
        result.ifPresent(value -> callbackExecuted[0] = true);
        assertThat(callbackExecuted[0]).isTrue();
        assertThat(result.orElse(mock(IStructureDefinitionDifferentialComponentAccessor.class))).isSameAs(expected);
    }

    @Test
    @DisplayName("empty path Optional behaves textbook compliant")
    void test_GetDifferential_OptionalSemanticsOnEmptyPath() {
        // Given
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(false);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = this.accessor.getDifferential();
        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(Optional.empty());
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
        final boolean[] callbackExecuted = { false };
        result.map(value -> {
            callbackExecuted[0] = true;
            return value;
        });
        result.ifPresent(value -> callbackExecuted[0] = true);
        assertThat(callbackExecuted[0]).isFalse();
    }

    @Test
    @DisplayName("null wrapped model fails fast with a NullPointerException")
    void test_GetDifferential_NullWrappedModel_FailsFast() throws Exception {
        // Given: the private field holding the model is forced to null
        forceWrappedModel(this.accessor, null);
        // When/Then: no null guard exists, so the failure surfaces immediately
        assertThatThrownBy(this.accessor::getDifferential).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("failure of hasDifferential() propagates verbatim")
    void test_GetDifferential_HasDifferentialFailure_PropagatesVerbatim() {
        // Given
        final RuntimeException failure = new RuntimeException("corrupt model");
        final StructureDefinition failingModel = mock(StructureDefinition.class);
        when(failingModel.hasDifferential()).thenThrow(failure);
        final StructureDefinitionAccessorR5 target = new StructureDefinitionAccessorR5(this.cache, failingModel);
        // When/Then
        assertThatThrownBy(target::getDifferential).isSameAs(failure);
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("presence relies exclusively on hasDifferential(): a null differential is forwarded")
    void test_GetDifferential_InconsistentModel_ForwardsNullDifferentialToTheCache() {
        // Given: deliberately inconsistent model state
        final StructureDefinition inconsistentModel = mock(StructureDefinition.class);
        when(inconsistentModel.hasDifferential()).thenReturn(true);
        when(inconsistentModel.getDifferential()).thenReturn(null);
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.cache.getAccessor(isNull(), eq(IStructureDefinitionDifferentialComponentAccessor.class))).thenReturn(expected);
        final StructureDefinitionAccessorR5 target = new StructureDefinitionAccessorR5(this.cache, inconsistentModel);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = target.getDifferential();
        // Then: no secondary sanity check is performed inside the focal method
        assertThat(result).contains(expected);
        verify(this.cache).getAccessor(isNull(), eq(IStructureDefinitionDifferentialComponentAccessor.class));
    }

    @Test
    @DisplayName("the Optional is rebuilt from the current cache answer on every invocation")
    void test_GetDifferential_CacheReturnsDifferentAccessorsOnSubsequentCalls() {
        // Given: the cache "invalidates" and hands out another accessor afterwards
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        final IStructureDefinitionDifferentialComponentAccessor firstAccessor = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        final IStructureDefinitionDifferentialComponentAccessor secondAccessor = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(firstAccessor).thenReturn(secondAccessor);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> first = this.accessor.getDifferential();
        final Optional<IStructureDefinitionDifferentialComponentAccessor> second = this.accessor.getDifferential();
        // Then
        assertThat(first).contains(firstAccessor);
        assertThat(second).contains(secondAccessor);
    }

    @Test
    @DisplayName("dynamically generated proxy implementations flow through without a ClassCastException")
    void test_GetDifferential_ProxyBasedAccessor_PassesThroughUnchanged() {
        // Given
        final IStructureDefinitionDifferentialComponentAccessor proxy = (IStructureDefinitionDifferentialComponentAccessor) Proxy.newProxyInstance(IStructureDefinitionDifferentialComponentAccessor.class.getClassLoader(), new Class<?>[] { IStructureDefinitionDifferentialComponentAccessor.class }, (proxyInstance, method, arguments) -> null);
        final StructureDefinitionDifferentialComponent differential = mock(StructureDefinitionDifferentialComponent.class);
        when(this.wrappedStructureDefinition.hasDifferential()).thenReturn(true);
        when(this.wrappedStructureDefinition.getDifferential()).thenReturn(differential);
        when(this.cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(proxy);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = this.accessor.getDifferential();
        // Then: identity comparison only - proxies delegate equals()/hashCode() to the handler
        assertThat(result).isPresent();
        assertThat(result.get()).isInstanceOf(IStructureDefinitionDifferentialComponentAccessor.class);
        assertThat(result.get()).isSameAs(proxy);
    }

    @Test
    @DisplayName("two accessors sharing one differential instance perform one lookup each")
    void test_GetDifferential_SameDifferentialInstanceSharedBetweenTwoAccessors() {
        // Given: both resources reference the very same Differential instance
        final StructureDefinitionDifferentialComponent sharedDifferential = mock(StructureDefinitionDifferentialComponent.class);
        final StructureDefinition structureDefinitionA = mock(StructureDefinition.class);
        final StructureDefinition structureDefinitionB = mock(StructureDefinition.class);
        when(structureDefinitionA.hasDifferential()).thenReturn(true);
        when(structureDefinitionB.hasDifferential()).thenReturn(true);
        when(structureDefinitionA.getDifferential()).thenReturn(sharedDifferential);
        when(structureDefinitionB.getDifferential()).thenReturn(sharedDifferential);
        final IStructureDefinitionDifferentialComponentAccessor expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.cache.getAccessor(sharedDifferential, IStructureDefinitionDifferentialComponentAccessor.class)).thenReturn(expected);
        // When
        final Optional<IStructureDefinitionDifferentialComponentAccessor> resultA = accessorFor(structureDefinitionA).getDifferential();
        final Optional<IStructureDefinitionDifferentialComponentAccessor> resultB = accessorFor(structureDefinitionB).getDifferential();
        // Then: no deduplication across accessors
        assertThat(resultA).contains(expected);
        assertThat(resultB).contains(expected);
        verify(this.cache, times(2)).getAccessor(sharedDifferential, IStructureDefinitionDifferentialComponentAccessor.class);
    }

    @Test
    @DisplayName("alternating accessors do not leak state between each other")
    void test_GetDifferential_AlternatingAccessors_DoNotLeakState() {
        // Given
        final StructureDefinitionDifferentialComponent differentialA = new StructureDefinitionDifferentialComponent().addElement(differentialElement("Patient.name"));
        final StructureDefinitionDifferentialComponent differentialB = new StructureDefinitionDifferentialComponent().addElement(differentialElement("Observation.code"));
        final StructureDefinition withDifferentialA = new StructureDefinition();
        withDifferentialA.setDifferential(differentialA);
        final StructureDefinition withoutDifferential = new StructureDefinition();
        final StructureDefinition withDifferentialB = new StructureDefinition();
        withDifferentialB.setDifferential(differentialB);
        final IStructureDefinitionDifferentialComponentAccessor accessorA = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        final IStructureDefinitionDifferentialComponentAccessor accessorB = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(this.cache.getAccessor(same(differentialA), eq(IStructureDefinitionDifferentialComponentAccessor.class))).thenReturn(accessorA);
        when(this.cache.getAccessor(same(differentialB), eq(IStructureDefinitionDifferentialComponentAccessor.class))).thenReturn(accessorB);
        // When: with / without / with
        final Optional<IStructureDefinitionDifferentialComponentAccessor> first = accessorFor(withDifferentialA).getDifferential();
        final Optional<IStructureDefinitionDifferentialComponentAccessor> second = accessorFor(withoutDifferential).getDifferential();
        final Optional<IStructureDefinitionDifferentialComponentAccessor> third = accessorFor(withDifferentialB).getDifferential();
        // Then
        assertThat(first).contains(accessorA);
        assertThat(second).isEmpty();
        assertThat(third).contains(accessorB);
        verify(this.cache).getAccessor(same(differentialA), eq(IStructureDefinitionDifferentialComponentAccessor.class));
        verify(this.cache).getAccessor(same(differentialB), eq(IStructureDefinitionDifferentialComponentAccessor.class));
        verifyNoMoreInteractions(this.cache);
    }
}