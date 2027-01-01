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
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.List;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import com.google.common.collect.ImmutableList;

@ExtendWith(MockitoExtension.class)
class ConceptDefinitionComponentAccessorR4B_getChildConcept_Test {

    /**
     * Dependency of the target class (accessor cache / factory).
     */
    private static Class<IAccessorCache> cacheType;

    /**
     * The wrapped (mocked) FHIR R4B model object.
     */
    private ConceptDefinitionComponent wrappedConcept;

    /**
     * Child concepts of the wrapped concept.
     */
    private ConceptDefinitionComponent childConcept1;

    private ConceptDefinitionComponent childConcept2;

    private ConceptDefinitionComponent childConcept3;

    /**
     * Accessors returned by the cache for the child concepts.
     */
    private IConceptDefinitionComponentAccessor wrappedChildConcept1;

    private IConceptDefinitionComponentAccessor wrappedChildConcept2;

    private IConceptDefinitionComponentAccessor wrappedChildConcept3;

    /**
     * The cache used by the target class.
     */
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private ConceptDefinitionComponentAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Only expensive, reusable resources would be created here.
        // All collaborators of the focal method are recreated per test case,
        // therefore nothing has to be prepared globally.
        cacheType = IAccessorCache.class;
    }

    @BeforeEach
    void setupBeforeEach() {
        // given
        this.cache = mock(cacheType);
        this.wrappedConcept = mock(ConceptDefinitionComponent.class);
        this.childConcept1 = mock(ConceptDefinitionComponent.class);
        this.childConcept2 = mock(ConceptDefinitionComponent.class);
        this.childConcept3 = mock(ConceptDefinitionComponent.class);
        this.wrappedChildConcept1 = mock(IConceptDefinitionComponentAccessor.class);
        this.wrappedChildConcept2 = mock(IConceptDefinitionComponentAccessor.class);
        this.wrappedChildConcept3 = mock(IConceptDefinitionComponentAccessor.class);
        this.accessor = new ConceptDefinitionComponentAccessorR4B(this.cache, this.wrappedConcept);
        assertNotNull(this.accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
        this.cache = null;
        this.wrappedConcept = null;
        this.childConcept1 = null;
        this.childConcept2 = null;
        this.childConcept3 = null;
        this.wrappedChildConcept1 = null;
        this.wrappedChildConcept2 = null;
        this.wrappedChildConcept3 = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cacheType = null;
    }

    private static Stream<Arguments> cacheInfrastructureFailures() {
        return Stream.of(Arguments.of("IllegalStateException from an uninitialised cache", new IllegalStateException("Accessor cache not initialised")), Arguments.of("UnsupportedOperationException from a read-only cache", new UnsupportedOperationException("read-only cache")), Arguments.of("AssertionError (an Error, not an Exception) from a broken cache invariant", new AssertionError("cache invariant violated")));
    }

    @Test
    void test_GetChildConcept_EmptyList() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of());
        // when
        final var result = assertDoesNotThrow(() -> this.accessor.getChildConcept());
        // then
        assertThat(result).isEmpty();
        verify(this.wrappedConcept).getConcept();
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetChildConcept_SingleElement() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        // when
        final var result = assertDoesNotThrow(() -> this.accessor.getChildConcept());
        // then
        assertThat(result).containsExactly(this.wrappedChildConcept1);
        verify(this.cache).getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    void test_GetChildConcept_ListWithContent() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1, this.childConcept2, this.childConcept3));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        when(this.cache.getAccessor(this.childConcept2, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept2);
        when(this.cache.getAccessor(this.childConcept3, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept3);
        // when
        final var result = assertDoesNotThrow(() -> this.accessor.getChildConcept());
        // then
        assertThat(result).containsExactly(this.wrappedChildConcept1, this.wrappedChildConcept2, this.wrappedChildConcept3);
        assertThat(result).hasSize(3);
    }

    @Test
    void test_GetChildConcept_PreservesOrderOfWrappedConcepts() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept3, this.childConcept1, this.childConcept2));
        when(this.cache.getAccessor(this.childConcept3, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept3);
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        when(this.cache.getAccessor(this.childConcept2, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept2);
        // when
        final var result = this.accessor.getChildConcept();
        // then
        assertThat(result).containsExactly(this.wrappedChildConcept3, this.wrappedChildConcept1, this.wrappedChildConcept2);
    }

    @Test
    void test_GetChildConcept_ReturnsImmutableResult() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        // when
        final var result = this.accessor.getChildConcept();
        // then
        assertThat(result).isInstanceOf(java.util.List.class);
        // the returned list is immutable, therefore every mutating operation fails loudly
        assertThatThrownBy(() -> result.add(this.wrappedChildConcept2)).isInstanceOf(UnsupportedOperationException.class);
        // and nothing has been changed by the failed mutation attempt
        assertThat(result).containsExactly(this.wrappedChildConcept1);
    }

    @Test
    void test_GetChildConcept_DoesNotTouchOtherAccessors() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        // when
        this.accessor.getChildConcept();
        // then
        verify(this.cache).getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class);
        verifyNoInteractions(this.wrappedChildConcept2, this.wrappedChildConcept3);
    }

    /**
     * Scenario: the wrapped {@link ConceptDefinitionComponent} carries no nested concept at all.
     * Expected: an empty, non-null immutable list and absolutely no cache interaction.
     */
    @Test
    void testGetChildConceptReturnsAnEmptyImmutableListWhenThereAreNoChildren() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of());
        // when
        final var result = assertDoesNotThrow(() -> this.accessor.getChildConcept());
        // then
        assertThat(result).isNotNull().isEmpty();
        verify(this.wrappedConcept).getConcept();
        verifyNoInteractions(this.cache);
    }

    /**
     * Scenario: exactly one child concept exists.
     * Expected: exactly one accessor is requested from the cache and is returned.
     */
    @Test
    void testGetChildConceptMapsASingleChildConcept() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        // when
        final var result = assertDoesNotThrow(() -> this.accessor.getChildConcept());
        // then
        assertThat(result).hasSize(1).containsExactly(this.wrappedChildConcept1);
        verify(this.cache).getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class);
        verifyNoMoreInteractions(this.cache);
    }

    /**
     * Scenario: three child concepts exist.
     * Expected: a one-to-one mapping in declaration order, every element non-null and of the requested type.
     */
    @Test
    void testGetChildConceptMapsEveryChildConceptInDeclarationOrder() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1, this.childConcept2, this.childConcept3));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        when(this.cache.getAccessor(this.childConcept2, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept2);
        when(this.cache.getAccessor(this.childConcept3, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept3);
        // when
        final var result = this.accessor.getChildConcept();
        // then
        assertThat(result).hasSize(3);
        assertThat(result).containsExactly(this.wrappedChildConcept1, this.wrappedChildConcept2, this.wrappedChildConcept3);
        assertThat(result.get(0)).isSameAs(this.wrappedChildConcept1);
        assertThat(result.get(1)).isSameAs(this.wrappedChildConcept2);
        assertThat(result.get(2)).isSameAs(this.wrappedChildConcept3);
    }

    /**
     * Type-safety scenario: the generic target class {@code IConceptDefinitionComponentAccessor} is honoured
     * for every mapped component.
     */
    @Test
    void testGetChildConceptAlwaysRequestsTheDeclaredAccessorType() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1, this.childConcept2));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        when(this.cache.getAccessor(this.childConcept2, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept2);
        // when
        final var result = this.accessor.getChildConcept();
        // then
        assertThat(result).allSatisfy(component -> {
            assertThat(component).isNotNull().isInstanceOf(IConceptDefinitionComponentAccessor.class);
        });
        verify(this.cache).getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class);
        verify(this.cache).getAccessor(this.childConcept2, IConceptDefinitionComponentAccessor.class);
        verifyNoMoreInteractions(this.cache);
    }

    /**
     * The result must be a real {@link ImmutableList}: every mutating operation has to fail loudly.
     */
    @Test
    void testGetChildConceptReturnsATrulyImmutableList() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getChildConcept();
        // then
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThatThrownBy(() -> result.add(this.wrappedChildConcept2)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(0)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.set(0, this.wrappedChildConcept2)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.clear()).isInstanceOf(UnsupportedOperationException.class);
        // nothing has been changed by the failed mutation attempts
        assertThat(result).containsExactly(this.wrappedChildConcept1);
    }

    /**
     * Idempotency scenario: two consecutive invocations deliver equal results and do not touch anything
     * besides reading the backing list.
     */
    @Test
    void testGetChildConceptIsRepeatableAndStateless() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1, this.childConcept2));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        when(this.cache.getAccessor(this.childConcept2, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept2);
        // when
        final var first = this.accessor.getChildConcept();
        final var second = this.accessor.getChildConcept();
        // then
        assertThat(second).isEqualTo(first).hasSize(2).containsExactly(this.wrappedChildConcept1, this.wrappedChildConcept2);
        verify(this.wrappedConcept, times(2)).getConcept();
        verifyNoMoreInteractions(this.wrappedConcept);
    }

    /**
     * Cache-delegation scenario: the very instances supplied by the cache are reused (identity equality),
     * i.e. the accessor never creates wrappers on its own.
     */
    @Test
    void testGetChildConceptReusesTheAccessorsSuppliedByTheCache() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        // when
        final var first = this.accessor.getChildConcept();
        final var second = this.accessor.getChildConcept();
        // then
        assertThat(second.get(0)).isSameAs(this.wrappedChildConcept1).isSameAs(first.get(0));
        verify(this.cache, times(2)).getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class);
        verifyNoInteractions(this.wrappedChildConcept2, this.wrappedChildConcept3);
    }

    /**
     * Recursion boundary: terminal nodes (leaves) simply return an empty list.
     */
    @Test
    void testGetChildConceptOfALeafConceptIsEmpty() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        when(this.wrappedChildConcept1.getChildConcept()).thenReturn(ImmutableList.of());
        // when
        final var leaf = this.accessor.getChildConcept().get(0);
        // then
        assertThat(assertDoesNotThrow(leaf::getChildConcept)).isNotNull().isEmpty();
    }

    /**
     * Defensive scenario: the backing model reports a {@code null} internal concept list.
     * The focal method has no null-guard, therefore a {@link NullPointerException} escapes.
     */
    @Test
    void testGetChildConceptFailsWhenTheBackingConceptListIsNull() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(null);
        // when / then
        assertThatThrownBy(() -> this.accessor.getChildConcept()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(this.cache);
    }

    /**
     * Duplicate scenario: duplicated child components are *not* de-duplicated by
     * {@code collect(ImmutableList.toImmutableList())}.
     */
    @Test
    void testGetChildConceptKeepsDuplicateElements() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1, this.childConcept1));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        // when
        final var result = this.accessor.getChildConcept();
        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isSameAs(this.wrappedChildConcept1);
        assertThat(result.get(1)).isSameAs(this.wrappedChildConcept1);
        verify(this.cache, times(2)).getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class);
    }

    /**
     * Infrastructure failures of the cache abstraction (uninitialised cache, read-only cache, broken
     * invariant) are propagated verbatim - the focal method neither catches nor wraps them and never
     * returns a partially built list.
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("cacheInfrastructureFailures")
    void testGetChildConceptPropagatesCacheInfrastructureFailures(String label, final Throwable failure) {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenThrow(failure);
        // when / then
        assertThatThrownBy(() -> this.accessor.getChildConcept()).isSameAs(failure);
        verify(this.cache).getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class);
    }

    /**
     * Mid-stream failure: the second component cannot be mapped, therefore the third one is never looked up
     * and no list escapes to the caller.
     */
    @Test
    void testGetChildConceptStopsWhenAMiddleComponentCannotBeMapped() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1, this.childConcept2, this.childConcept3));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        when(this.cache.getAccessor(this.childConcept2, IConceptDefinitionComponentAccessor.class)).thenThrow(new IllegalArgumentException("component not registered"));
        // when / then
        assertThatThrownBy(() -> this.accessor.getChildConcept()).isInstanceOf(IllegalArgumentException.class).hasMessage("component not registered");
        verify(this.cache, times(1)).getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class);
        verify(this.cache, times(1)).getAccessor(this.childConcept2, IConceptDefinitionComponentAccessor.class);
        verify(this.cache, never()).getAccessor(this.childConcept3, IConceptDefinitionComponentAccessor.class);
    }

    /**
     * First-element failure: the sequential stream short-circuits eagerly, so no wasted lookups happen.
     */
    @Test
    void testGetChildConceptFailsImmediatelyOnTheFirstComponent() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1, this.childConcept2));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenThrow(new IllegalArgumentException("lookup failed"));
        // when / then
        assertThatThrownBy(() -> this.accessor.getChildConcept()).isInstanceOf(IllegalArgumentException.class);
        verify(this.cache).getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class);
        verify(this.cache, never()).getAccessor(this.childConcept2, IConceptDefinitionComponentAccessor.class);
    }

    /**
     * Cause-chain scenario: the focal method adds no exception translation, hence the original cause stays
     * reachable for diagnostics.
     */
    @Test
    void testGetChildConceptPreservesTheCauseChainOfAFailingLookup() {
        // given
        final IOException ioException = new IOException("io error");
        final RuntimeException failure = new RuntimeException("lookup failed", ioException);
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenThrow(failure);
        // when / then
        assertThatThrownBy(() -> this.accessor.getChildConcept()).isSameAs(failure).hasMessage("lookup failed").hasCause(ioException);
    }

    /**
     * Two children without code/display: the mapping still produces accessors and the delegated
     * {@link Optional} getters degrade gracefully (no {@code NoSuchElementException}).
     */
    @Test
    void testGetChildConceptForChildrenWithoutCodeOrDisplay() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1, this.childConcept2));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        when(this.cache.getAccessor(this.childConcept2, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept2);
        when(this.wrappedChildConcept1.getCode()).thenReturn(Optional.empty());
        when(this.wrappedChildConcept1.getDisplay()).thenReturn(Optional.empty());
        when(this.wrappedChildConcept2.getCode()).thenReturn(Optional.empty());
        when(this.wrappedChildConcept2.getDisplay()).thenReturn(Optional.empty());
        // when
        final var result = this.accessor.getChildConcept();
        // then
        assertThat(result).hasSize(2).doesNotContainNull();
        assertDoesNotThrow(() -> result.forEach(child -> {
            assertThat(child.getCode()).isEmpty();
            assertThat(child.getDisplay()).isEmpty();
        }));
    }

    /**
     * Boundary scenario: blank/whitespace values. The mapping step performs no trimming or normalisation -
     * the accessor layer surfaces the backing values verbatim.
     */
    @Test
    void testGetChildConceptDoesNotNormaliseBlankValues() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        when(this.wrappedChildConcept1.getCode()).thenReturn(Optional.of(""));
        when(this.wrappedChildConcept1.getDisplay()).thenReturn(Optional.of("   "));
        // when
        final var result = this.accessor.getChildConcept();
        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCode()).contains("");
        assertThat(result.get(0).getDisplay()).contains("   ");
    }

    /**
     * Null-guard absence: a {@code null} backing model must fail loudly (either already in the constructor
     * or when dereferencing {@code this.concept}); it must never silently yield {@code null} or an empty list.
     */
    @Test
    void testGetChildConceptWhenWrappedConceptReferenceIsNull() {
        // given
        ConceptDefinitionComponentAccessorR4B nullBackedAccessor = null;
        Throwable constructionFailure = null;
        try {
            nullBackedAccessor = new ConceptDefinitionComponentAccessorR4B(this.cache, null);
        } catch (final Throwable throwable) {
            constructionFailure = throwable;
        }
        // when / then
        if (constructionFailure != null) {
            // the constructor already refuses a null model
            assertThat(constructionFailure).isInstanceOf(RuntimeException.class);
            verifyNoInteractions(this.cache);
        } else {
            assertThatThrownBy(nullBackedAccessor::getChildConcept).isInstanceOf(NullPointerException.class);
            verifyNoInteractions(this.cache);
        }
    }

    /**
     * Guava's {@code ImmutableList.toImmutableList()} collector rejects {@code null} elements, therefore a
     * cache handing out {@code null} accessors fails fast - independent of the list size.
     */
    @Test
    void testGetChildConceptRejectsNullMappedElements() {
        // given: single child, cache returns null
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn((IConceptDefinitionComponentAccessor) null);
        // when / then
        assertThatThrownBy(() -> this.accessor.getChildConcept()).isInstanceOf(NullPointerException.class);
        // given: two children - the very first lookup already yields null, therefore the pipeline aborts
        // before the second component is resolved. No additional stubbing is required here, because an
        // unstubbed cache call returns null by default (which would lead to the very same outcome).
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1, this.childConcept2));
        // when / then: identical behaviour for the multi-element case
        assertThatThrownBy(() -> this.accessor.getChildConcept()).isInstanceOf(NullPointerException.class);
    }

    /**
     * A misbehaving cache that ignores the requested target type must lead to a loud
     * {@link ClassCastException} (implicit checkcast inside the mapping lambda) instead of a mistyped list.
     */
    @Test
    void testGetChildConceptRejectsIncompatibleCacheResults() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(List.of(this.childConcept1));
        doAnswer(invocation -> new Object()).when(this.cache).getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class);
        // when / then
        assertThatThrownBy(() -> this.accessor.getChildConcept()).isInstanceOf(ClassCastException.class);
    }

    /**
     * A {@code null} element inside the FHIR child list is not filtered out by the pipeline; the failure is
     * raised by the cache resolution and propagates to the caller.
     */
    @Test
    void testGetChildConceptWhenTheSourceListContainsNull() {
        // given: the null element is streamed first, therefore the failure originates from it
        final List<ConceptDefinitionComponent> corrupted = new ArrayList<>();
        corrupted.add(null);
        corrupted.add(this.childConcept1);
        when(this.wrappedConcept.getConcept()).thenReturn(corrupted);
        when(this.cache.getAccessor((ConceptDefinitionComponent) null, IConceptDefinitionComponentAccessor.class)).thenThrow(new IllegalArgumentException("null component is not resolvable"));
        // when / then
        assertThatThrownBy(() -> this.accessor.getChildConcept()).isInstanceOf(IllegalArgumentException.class);
        verify(this.cache, never()).getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class);
    }

    /**
     * A foreign (non conforming) object inside the source list must not end up in the returned list; the
     * cache refuses it and the exception propagates.
     */
    @Test
    void testGetChildConceptWhenTheSourceListContainsAForeignElement() {
        // given: the foreign element is streamed first, the conforming component is never resolved
        final Object foreign = "not-a-concept";
        when(this.wrappedConcept.getConcept()).thenReturn(corruptedList(foreign, this.childConcept1));
        when(this.cache.getAccessor(any(), eq(IConceptDefinitionComponentAccessor.class))).thenThrow(new IllegalArgumentException("unsupported element type: " + foreign.getClass()));
        // when / then
        assertThatThrownBy(() -> this.accessor.getChildConcept()).isInstanceOf(IllegalArgumentException.class);
        verify(this.cache, never()).getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class);
    }

    /**
     * Live-view behaviour: the accessor holds a reference to the backing model, therefore children added
     * after the accessor has been created become visible without any refresh call.
     */
    @Test
    void testGetChildConceptExposesLateAdditionsToTheBackingModel() {
        // given
        final ConceptDefinitionComponent realConcept = new ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR4B liveAccessor = new ConceptDefinitionComponentAccessorR4B(this.cache, realConcept);
        when(this.cache.getAccessor(any(ConceptDefinitionComponent.class), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(this.wrappedChildConcept1);
        // when: no children yet
        assertThat(liveAccessor.getChildConcept()).isEmpty();
        // and: children are added *after* the accessor has been created
        realConcept.addConcept(new ConceptDefinitionComponent().setCode("late-1"));
        realConcept.addConcept(new ConceptDefinitionComponent().setCode("late-2"));
        final var result = liveAccessor.getChildConcept();
        // then
        assertThat(result).hasSize(2).containsExactly(this.wrappedChildConcept1, this.wrappedChildConcept1);
        verify(this.cache, times(2)).getAccessor(any(ConceptDefinitionComponent.class), eq(IConceptDefinitionComponentAccessor.class));
    }

    /**
     * Thread-safety probe: HAPI exposes its internal (mutable) list, so mutating the backing model while the
     * accessor streams it is not guaranteed to work. The test documents the observed behaviour instead of
     * demanding stability: either the pipeline blows up or it delivers a snapshot free of {@code null} holes.
     */
    @Test
    void testGetChildConceptUnderConcurrentModification() throws InterruptedException {
        // given
        final ConceptDefinitionComponent realConcept = new ConceptDefinitionComponent();
        for (int i = 0; i < 100; i++) {
            realConcept.addConcept(new ConceptDefinitionComponent().setCode("code-" + i));
        }
        final ConceptDefinitionComponentAccessorR4B realAccessor = new ConceptDefinitionComponentAccessorR4B(this.cache, realConcept);
        when(this.cache.getAccessor(any(ConceptDefinitionComponent.class), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(this.wrappedChildConcept1);
        // when: the backing model is mutated concurrently
        final AtomicReference<ImmutableList<IConceptDefinitionComponentAccessor>> resultRef = new AtomicReference<>();
        final AtomicReference<Throwable> failureRef = new AtomicReference<>();
        final Thread mutator = new Thread(() -> realConcept.getConcept().clear());
        mutator.start();
        try {
            resultRef.set(realAccessor.getChildConcept());
        } catch (final Throwable throwable) {
            failureRef.set(throwable);
        }
        mutator.join(Duration.ofSeconds(5).toMillis());
        // then: document the observed (non thread-safe) behaviour
        if (failureRef.get() != null) {
            assertThat(failureRef.get()).isNotNull();
        } else {
            assertThat(resultRef.get()).isNotNull().doesNotContainNull();
        }
    }

    /**
     * Cycle safety at the focal-method level: a self-referencing node terminates after one level.
     * (A naive recursive traversal of the returned accessors would raise a StackOverflowError downstream.)
     */
    @Test
    void testGetChildConceptWithASelfReferencingConcept() {
        // given
        final ConceptDefinitionComponent realConcept = new ConceptDefinitionComponent();
        realConcept.addConcept(realConcept);
        final ConceptDefinitionComponentAccessorR4B selfReferencing = new ConceptDefinitionComponentAccessorR4B(this.cache, realConcept);
        when(this.cache.getAccessor(realConcept, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        // when
        final var result = assertTimeoutPreemptively(Duration.ofSeconds(5), () -> selfReferencing.getChildConcept());
        // then
        assertThat(result).hasSize(1).containsExactly(this.wrappedChildConcept1);
    }

    /**
     * Mutual cycle (A &lt;-&gt; B): every single-level call returns exactly one accessor and terminates,
     * because the cache reuses instances instead of building endless wrapper chains.
     */
    @Test
    void testGetChildConceptWithMutuallyReferencingConcepts() {
        // given
        final ConceptDefinitionComponent conceptA = new ConceptDefinitionComponent();
        final ConceptDefinitionComponent conceptB = new ConceptDefinitionComponent();
        conceptA.addConcept(conceptB);
        conceptB.addConcept(conceptA);
        final ConceptDefinitionComponentAccessorR4B accessorA = new ConceptDefinitionComponentAccessorR4B(this.cache, conceptA);
        final ConceptDefinitionComponentAccessorR4B accessorB = new ConceptDefinitionComponentAccessorR4B(this.cache, conceptB);
        // the cache maps the *child* components onto accessors: accessorA wraps conceptA whose only child is
        // conceptB (and vice versa), therefore the registrations are exchanged accordingly
        when(this.cache.getAccessor(conceptB, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        when(this.cache.getAccessor(conceptA, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept2);
        // when / then: alternating single-level traversals stay bounded
        for (int i = 0; i < 3; i++) {
            assertThat(assertTimeoutPreemptively(Duration.ofSeconds(5), accessorA::getChildConcept)).hasSize(1).containsExactly(this.wrappedChildConcept1);
            assertThat(assertTimeoutPreemptively(Duration.ofSeconds(5), accessorB::getChildConcept)).hasSize(1).containsExactly(this.wrappedChildConcept2);
        }
    }

    /**
     * The failure originates *before* the mapping step: the cache must never be consulted.
     */
    @Test
    void testGetChildConceptWhenReadingTheBackingConceptListFails() {
        // given
        final RuntimeException failure = new RuntimeException("corrupted terminology resource");
        when(this.wrappedConcept.getConcept()).thenThrow(failure);
        // when / then
        assertThatThrownBy(() -> this.accessor.getChildConcept()).isSameAs(failure);
        verifyNoInteractions(this.cache);
    }

    /**
     * An unmodifiable backing list is fully supported: the focal method only reads the source collection.
     */
    @Test
    void testGetChildConceptWithAnUnmodifiableBackingList() {
        // given
        when(this.wrappedConcept.getConcept()).thenReturn(Collections.unmodifiableList(List.of(this.childConcept1, this.childConcept2)));
        when(this.cache.getAccessor(this.childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept1);
        when(this.cache.getAccessor(this.childConcept2, IConceptDefinitionComponentAccessor.class)).thenReturn(this.wrappedChildConcept2);
        // when
        final var result = assertDoesNotThrow(() -> this.accessor.getChildConcept());
        // then
        assertThat(result).hasSize(2).containsExactly(this.wrappedChildConcept1, this.wrappedChildConcept2);
    }

    /**
     * Volume boundary: 10 000 child concepts are mapped linearly, preserving the source order, without
     * producing {@code null} elements or exhausting memory.
     */
    @Test
    void testGetChildConceptScalesToALargeNumberOfChildren() {
        // given
        final int childCount = 10_000;
        final ConceptDefinitionComponent realConcept = new ConceptDefinitionComponent();
        for (int i = 0; i < childCount; i++) {
            realConcept.addConcept(new ConceptDefinitionComponent().setCode("code-" + i));
        }
        final ConceptDefinitionComponentAccessorR4B largeAccessor = new ConceptDefinitionComponentAccessorR4B(this.cache, realConcept);
        when(this.cache.getAccessor(any(ConceptDefinitionComponent.class), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(this.wrappedChildConcept1);
        // when
        final var result = assertDoesNotThrow(largeAccessor::getChildConcept);
        // then
        assertThat(result).hasSize(childCount);
        assertThat(result).allSatisfy(element -> assertThat(element).isSameAs(this.wrappedChildConcept1));
        // and: the source order is preserved for every single component
        final ArgumentCaptor<ConceptDefinitionComponent> captor = ArgumentCaptor.forClass(ConceptDefinitionComponent.class);
        verify(this.cache, times(childCount)).getAccessor(captor.capture(), eq(IConceptDefinitionComponentAccessor.class));
        assertThat(captor.getAllValues()).containsExactlyElementsOf(realConcept.getConcept());
    }

    /**
     * Smuggles arbitrary objects past the compiler into a collection that is typed as
     * {@code List<ConceptDefinitionComponent>}. Raw types are used deliberately: the fixtures below have to
     * feed the accessor with elements that its generic signature forbids.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static List<ConceptDefinitionComponent> corruptedList(final Object... elements) {
        final List list = new ArrayList();
        Collections.addAll(list, elements);
        return (List) list;
    }
}
