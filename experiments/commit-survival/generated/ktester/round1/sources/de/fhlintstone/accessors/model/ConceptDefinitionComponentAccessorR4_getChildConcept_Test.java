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
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import java.lang.reflect.Field;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ConceptDefinitionComponentAccessorR4_getChildConcept_Test {

    /**
     * Shared (static) dependency: the accessor cache / factory.
     */
    private static IAccessorCache sharedCache;

    /**
     * Instance dependencies used by the test cases.
     */
    private IAccessorCache cache;

    private ConceptDefinitionComponent wrapped;

    private ConceptDefinitionComponentAccessorR4 accessor;

    /**
     * A list whose iterator structurally modifies the backing list <em>while</em> iterating.
     * It is used to prove that {@code getChildConcept()} streams the live model list (no defensive
     * copy, no synchronisation), hence a concurrent structural modification must surface as a
     * {@link ConcurrentModificationException} instead of a silently truncated result.
     */
    private static final class SelfModifyingConceptList extends AbstractList<ConceptDefinitionComponent> {

        private final List<ConceptDefinitionComponent> backing = new ArrayList<>();

        private boolean modified;

        SelfModifyingConceptList(final Collection<ConceptDefinitionComponent> initial) {
            backing.addAll(initial);
        }

        @Override
        public ConceptDefinitionComponent get(final int index) {
            return backing.get(index);
        }

        @Override
        public int size() {
            return backing.size();
        }

        @Override
        public Iterator<ConceptDefinitionComponent> iterator() {
            final Iterator<ConceptDefinitionComponent> delegate = backing.iterator();
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    return delegate.hasNext();
                }

                @Override
                public ConceptDefinitionComponent next() {
                    final ConceptDefinitionComponent next = delegate.next();
                    if (!modified) {
                        modified = true;
                        // structural modification in the middle of the iteration
                        backing.add(new ConceptDefinitionComponent());
                    }
                    return next;
                }
            };
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Create the heavyweight/shared fixture once for all tests of this class.
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh, isolated fixtures for every test case (keeps tests independent).
        cache = mock(IAccessorCache.class);
        wrapped = mock(ConceptDefinitionComponent.class);
        accessor = new ConceptDefinitionComponentAccessorR4(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to close/release; drop references so nothing leaks between tests.
        accessor = null;
        wrapped = null;
        cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    /**
     * Creates a plain (non mocked) child concept carrying the given code/display.
     */
    private static ConceptDefinitionComponent childConcept(final String code, final String display) {
        final ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        child.setCode(code);
        if (display != null) {
            child.setDisplay(display);
        }
        return child;
    }

    /**
     * Creates a parent component whose child concepts carry the given codes (in order).
     */
    private static ConceptDefinitionComponent parentWithChildren(final String... codes) {
        final ConceptDefinitionComponent parent = new ConceptDefinitionComponent();
        for (final String code : codes) {
            parent.addConcept(childConcept(code, null));
        }
        return parent;
    }

    /**
     * Makes the mocked cache behave like a "real" cache: every requested component is wrapped into a
     * genuine {@link ConceptDefinitionComponentAccessorR4}.
     */
    private void stubCacheWithRealAccessors() {
        when(cache.getAccessor(any(), same(IConceptDefinitionComponentAccessor.class))).thenAnswer(invocation -> new ConceptDefinitionComponentAccessorR4(cache, invocation.getArgument(0)));
    }

    /**
     * Forces the private {@code concept} field of the accessor (reflection is required because the
     * normal constructor path validates/rejects a null component).
     */
    private static void setWrappedComponent(final ConceptDefinitionComponentAccessorR4 target, final ConceptDefinitionComponent value) throws Exception {
        final Field field = ConceptDefinitionComponentAccessorR4.class.getDeclaredField("concept");
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Sets the inherited accessor-cache reference (looked up in the whole class hierarchy) to {@code value}.
     */
    private static void setCacheReference(final Object target, final IAccessorCache value) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (IAccessorCache.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    field.set(target, value);
                    return;
                }
            }
        }
        throw new IllegalStateException("No IAccessorCache field found in the accessor class hierarchy");
    }

    // ---------------------------------------------------------------------
    @Test
    @DisplayName("getChildConcept() returns an empty result if there are no child concepts")
    void test_GetChildConcept_NoList() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of());
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then
        assertThat(result).isNotNull().isEmpty();
        assertThat(result).isInstanceOf(ImmutableList.class);
        verify(cache, never()).getAccessor(same(wrapped), same(IConceptDefinitionComponentAccessor.class));
    }

    // ---------------------------------------------------------------------
    @Test
    @DisplayName("getChildConcept() returns an empty result for an empty list of child concepts")
    void test_GetChildConcept_EmptyList() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of());
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    // ---------------------------------------------------------------------
    @Test
    @DisplayName("getChildConcept() wraps a single child concept using the cache")
    void test_GetChildConcept_SingleElement() {
        // given
        final ConceptDefinitionComponent childConcept = mock(ConceptDefinitionComponent.class);
        final IConceptDefinitionComponentAccessor wrappedChildConcept = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(childConcept));
        when(cache.getAccessor(childConcept, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedChildConcept);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then
        assertThat(result).containsExactly(wrappedChildConcept);
        verify(cache).getAccessor(childConcept, IConceptDefinitionComponentAccessor.class);
    }

    // ---------------------------------------------------------------------
    @Test
    @DisplayName("getChildConcept() preserves the order of the wrapped child concepts")
    void test_GetChildConcept_ListWithContent() {
        // given
        final ConceptDefinitionComponent childConcept1 = mock(ConceptDefinitionComponent.class);
        final ConceptDefinitionComponent childConcept2 = mock(ConceptDefinitionComponent.class);
        final ConceptDefinitionComponent childConcept3 = mock(ConceptDefinitionComponent.class);
        final IConceptDefinitionComponentAccessor wrappedChildConcept1 = mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor wrappedChildConcept2 = mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor wrappedChildConcept3 = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(childConcept1, childConcept2, childConcept3));
        when(cache.getAccessor(childConcept1, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedChildConcept1);
        when(cache.getAccessor(childConcept2, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedChildConcept2);
        when(cache.getAccessor(childConcept3, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedChildConcept3);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then
        assertThat(result).containsExactly(wrappedChildConcept1, wrappedChildConcept2, wrappedChildConcept3);
        assertThat(result).hasSize(3);
    }

    // ---------------------------------------------------------------------
    @Test
    @DisplayName("getChildConcept() returns an immutable list with consistent content")
    void test_GetChildConcept_IsImmutableAndConsistent() {
        // given
        final ConceptDefinitionComponent childConcept = mock(ConceptDefinitionComponent.class);
        final IConceptDefinitionComponentAccessor wrappedChildConcept = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(childConcept));
        when(cache.getAccessor(childConcept, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedChildConcept);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> first = accessor.getChildConcept();
        final ImmutableList<IConceptDefinitionComponentAccessor> second = accessor.getChildConcept();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).containsExactly(wrappedChildConcept);
    }

    @Test
    @DisplayName("getChildConcept() returns an empty list for a real component whose concept list was never populated")
    void test_GetChildConcept_RealComponentWithoutChildren() {
        // given: a freshly created FHIR component - HAPI never returns null for a repeated element
        final ConceptDefinitionComponent realParent = new ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR4 realAccessor = new ConceptDefinitionComponentAccessorR4(cache, realParent);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = realAccessor.getChildConcept();
        // then: zero-element stream/map/collect path, no cache interaction at all
        assertThat(result).isNotNull().isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getChildConcept() maps a partially populated child concept (code only, no display/version)")
    void test_GetChildConcept_SinglePartiallyPopulatedChild() {
        // given: a child that only defines a code - all other optional HL7 fields stay absent
        final ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        child.setCode("child-code");
        final IConceptDefinitionComponentAccessor childAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(child));
        when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class)).thenReturn(childAccessor);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then: no field access causes an error, the child is mapped exactly once
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isNotNull().isSameAs(childAccessor);
    }

    @Test
    @DisplayName("getChildConcept() delegates to the very same child component")
    void test_GetChildConcept_SingleChildDelegatesToOriginalComponent() {
        // given
        final ConceptDefinitionComponent child = childConcept("child-code", "Child Display");
        final ConceptDefinitionComponentAccessorR4 childAccessor = new ConceptDefinitionComponentAccessorR4(cache, child);
        when(wrapped.getConcept()).thenReturn(List.of(child));
        when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class)).thenReturn(childAccessor);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then: the mapped accessor exposes the original child data
        assertThat(result).containsExactly(childAccessor);
        assertThat(result.get(0)).isInstanceOf(ConceptDefinitionComponentAccessorR4.class);
        assertThat(((ConceptDefinitionComponentAccessorR4) result.get(0)).getCode()).isEqualTo(Optional.of("child-code"));
    }

    @Test
    @DisplayName("getChildConcept() maps two children sharing the same display but different codes individually")
    void test_GetChildConcept_TwoChildrenWithSameDisplayDifferentCodes() {
        // given
        final ConceptDefinitionComponent first = childConcept("a", "Same Display");
        final ConceptDefinitionComponent second = childConcept("b", "Same Display");
        final IConceptDefinitionComponentAccessor firstAccessor = mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor secondAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(first, second));
        when(cache.getAccessor(first, IConceptDefinitionComponentAccessor.class)).thenReturn(firstAccessor);
        when(cache.getAccessor(second, IConceptDefinitionComponentAccessor.class)).thenReturn(secondAccessor);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then: nothing is collapsed or duplicated
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(firstAccessor, secondAccessor);
        verify(cache).getAccessor(first, IConceptDefinitionComponentAccessor.class);
        verify(cache).getAccessor(second, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    @DisplayName("getChildConcept() rejects any modification attempt on the returned collection")
    void test_GetChildConcept_ResultIsUnmodifiable() {
        // given
        final ConceptDefinitionComponent child = childConcept("c1", null);
        final IConceptDefinitionComponentAccessor childAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(child));
        when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class)).thenReturn(childAccessor);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then: ImmutableList.toImmutableList() guarantees immutability
        assertThatThrownBy(() -> result.add(mock(IConceptDefinitionComponentAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(0)).isInstanceOf(UnsupportedOperationException.class);
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("getChildConcept() returns a Guava ImmutableList (and therefore a java.util.List)")
    void test_GetChildConcept_ResultTypeIsGuavaImmutableList() {
        // given
        final ConceptDefinitionComponent child = childConcept("c1", null);
        when(wrapped.getConcept()).thenReturn(List.of(child));
        stubCacheWithRealAccessors();
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThat(result).isInstanceOf(List.class);
    }

    @Test
    @DisplayName("getChildConcept() asks the cache once per child component for the correct accessor type")
    void test_GetChildConcept_CacheLookupOncePerChild() {
        // given
        final ConceptDefinitionComponent child1 = childConcept("c1", null);
        final ConceptDefinitionComponent child2 = childConcept("c2", null);
        final ConceptDefinitionComponent child3 = childConcept("c3", null);
        when(wrapped.getConcept()).thenReturn(List.of(child1, child2, child3));
        stubCacheWithRealAccessors();
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then: exactly one lookup per child, with the exact component instance and target interface
        assertThat(result).hasSize(3).doesNotContainNull();
        assertThat(result).allMatch(element -> element instanceof IConceptDefinitionComponentAccessor);
        verify(cache, times(1)).getAccessor(child1, IConceptDefinitionComponentAccessor.class);
        verify(cache, times(1)).getAccessor(child2, IConceptDefinitionComponentAccessor.class);
        verify(cache, times(1)).getAccessor(child3, IConceptDefinitionComponentAccessor.class);
        verify(cache, times(3)).getAccessor(any(), same(IConceptDefinitionComponentAccessor.class));
    }

    @ParameterizedTest(name = "childCount = {0}")
    @ValueSource(ints = { 0, 1, 2, 5, 1000 })
    @DisplayName("getChildConcept() maps exactly one accessor per child concept (cardinality boundary)")
    void test_GetChildConcept_CardinalityMatchesChildCount(final int childCount) {
        // given: a concept with 0 ... 1000 child concepts (typical for large terminology systems)
        final List<ConceptDefinitionComponent> children = IntStream.range(0, childCount).mapToObj(index -> childConcept("code-" + index, "display-" + index)).collect(Collectors.toList());
        when(wrapped.getConcept()).thenReturn(children);
        if (childCount > 0) {
            stubCacheWithRealAccessors();
        }
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then: nothing is dropped, truncated or capped
        assertThat(result).hasSize(childCount);
        assertThat(result).doesNotContainNull();
        verify(cache, times(childCount)).getAccessor(any(), same(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    @DisplayName("getChildConcept() supports a two-level hierarchy resolved lazily through the cache")
    void test_GetChildConcept_NestedHierarchyTwoLevels() {
        // given: parent -> child -> two grandchildren
        final ConceptDefinitionComponent grandChild1 = childConcept("g1", null);
        final ConceptDefinitionComponent grandChild2 = childConcept("g2", null);
        final ConceptDefinitionComponent child = childConcept("child", null);
        child.addConcept(grandChild1);
        child.addConcept(grandChild2);
        when(wrapped.getConcept()).thenReturn(List.of(child));
        final ConceptDefinitionComponentAccessorR4 childAccessor = new ConceptDefinitionComponentAccessorR4(cache, child);
        when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class)).thenReturn(childAccessor);
        when(cache.getAccessor(grandChild1, IConceptDefinitionComponentAccessor.class)).thenReturn(new ConceptDefinitionComponentAccessorR4(cache, grandChild1));
        when(cache.getAccessor(grandChild2, IConceptDefinitionComponentAccessor.class)).thenReturn(new ConceptDefinitionComponentAccessorR4(cache, grandChild2));
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        // then: mapping is recursively usable (each level resolves its own children via the cache)
        assertThat(children).hasSize(1);
        assertThat(children.get(0)).isInstanceOf(ConceptDefinitionComponentAccessorR4.class);
        final ImmutableList<IConceptDefinitionComponentAccessor> grandChildren = ((ConceptDefinitionComponentAccessorR4) children.get(0)).getChildConcept();
        assertThat(grandChildren).hasSize(2);
    }

    @Test
    @DisplayName("getChildConcept() supports a deep (50 level) hierarchy without stack overflow")
    void test_GetChildConcept_DeepHierarchyOfFiftyLevels() {
        // given: a chain of 50 nested components below the mocked parent
        final int depth = 50;
        final List<ConceptDefinitionComponent> chain = new ArrayList<>();
        ConceptDefinitionComponent previous = null;
        for (int level = 0; level < depth; level++) {
            final ConceptDefinitionComponent current = childConcept("level-" + level, null);
            if (previous != null) {
                previous.addConcept(current);
            }
            previous = current;
            chain.add(current);
        }
        when(wrapped.getConcept()).thenReturn(List.of(chain.get(0)));
        stubCacheWithRealAccessors();
        // when/then: walking down the chain works for every level
        IConceptDefinitionComponentAccessor current = accessor;
        for (int level = 0; level < depth; level++) {
            final ImmutableList<IConceptDefinitionComponentAccessor> children = current.getChildConcept();
            assertThat(children).hasSize(1);
            current = children.get(0);
        }
        // the deepest level has no children at all
        assertThat(current.getChildConcept()).isEmpty();
    }

    @Test
    @DisplayName("getChildConcept() fails fast with an NPE when the wrapped component is null")
    void test_GetChildConcept_NullWrappedComponent() throws Exception {
        // given: bypass constructor validation and force the private field to null
        setWrappedComponent(accessor, null);
        // when/then: the method dereferences this.concept immediately -> NPE, never a silent empty list
        assertThatThrownBy(() -> accessor.getChildConcept()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getChildConcept() throws an NPE when the cache cannot resolve one child (null result)")
    void test_GetChildConcept_CacheReturnsNullForSingleChild() {
        // given
        final ConceptDefinitionComponent child = childConcept("c1", null);
        final IConceptDefinitionComponentAccessor resolved = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(child));
        when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class)).thenReturn(null);
        // when/then: Guava rejects null elements - no partially populated list escapes
        assertThatThrownBy(() -> accessor.getChildConcept()).isInstanceOf(NullPointerException.class);
        verify(cache).getAccessor(child, IConceptDefinitionComponentAccessor.class);
        assertThat(resolved).isNotNull();
    }

    @Test
    @DisplayName("getChildConcept() propagates an IllegalStateException from the cache verbatim")
    void test_GetChildConcept_CacheThrowsIllegalState() {
        // given
        final ConceptDefinitionComponent child = childConcept("c1", null);
        when(wrapped.getConcept()).thenReturn(List.of(child));
        when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class)).thenThrow(new IllegalStateException("cache miss"));
        // when/then: no wrapping, no translation, no partial result
        assertThatThrownBy(() -> accessor.getChildConcept()).isInstanceOf(IllegalStateException.class).hasMessage("cache miss");
    }

    @Test
    @DisplayName("getChildConcept() never produces a list containing null when the source holds a null element")
    void test_GetChildConcept_NullElementInSourceList() {
        // given: HAPI allows adding null elements to a repeated element list
        final List<ConceptDefinitionComponent> source = new ArrayList<>();
        source.add(null);
        when(wrapped.getConcept()).thenReturn(source);
        // when/then: either the cache blows up on the null component or the collector rejects the null
        assertThatThrownBy(() -> accessor.getChildConcept()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getChildConcept() retains structurally duplicate child concepts (no de-duplication)")
    void test_GetChildConcept_DuplicateChildConceptsAreRetained() {
        // given: two distinct components with identical code/display
        final ConceptDefinitionComponent first = childConcept("dup", "Same");
        final ConceptDefinitionComponent second = childConcept("dup", "Same");
        final IConceptDefinitionComponentAccessor firstAccessor = mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor secondAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(first, second));
        when(cache.getAccessor(first, IConceptDefinitionComponentAccessor.class)).thenReturn(firstAccessor);
        when(cache.getAccessor(second, IConceptDefinitionComponentAccessor.class)).thenReturn(secondAccessor);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then: behaves like a plain list copy, not like a Set
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(firstAccessor, secondAccessor);
    }

    @Test
    @DisplayName("getChildConcept() treats blank codes/displays as ordinary values")
    void test_GetChildConcept_BlankCodeAndDisplay() {
        // given
        final ConceptDefinitionComponent blank = new ConceptDefinitionComponent();
        blank.setCode("");
        blank.setDisplay("");
        final IConceptDefinitionComponentAccessor blankAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(blank));
        when(cache.getAccessor(blank, IConceptDefinitionComponentAccessor.class)).thenReturn(blankAccessor);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then: the child is not skipped
        assertThat(result).hasSize(1).containsExactly(blankAccessor);
    }

    @Test
    @DisplayName("getChildConcept() passes non-ASCII / special character child definitions through untouched")
    void test_GetChildConcept_SpecialCharactersArePassedThrough() {
        // given
        final String code = "urn:oid:1.2.276.0.76#special";
        final String display = "Umlaut ä ö ü / 日本語 / emoji \uD83E\uDEBA";
        final ConceptDefinitionComponent special = childConcept(code, display);
        final IConceptDefinitionComponentAccessor specialAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(special));
        when(cache.getAccessor(special, IConceptDefinitionComponentAccessor.class)).thenReturn(specialAccessor);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then: byte-for-byte identical payload, no trimming/encoding logic applied
        assertThat(result).hasSize(1).containsExactly(specialAccessor);
        assertThat(special.getCode()).isEqualTo(code);
        assertThat(special.getDisplay()).isEqualTo(display);
        verify(cache).getAccessor(same(special), same(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    @DisplayName("getChildConcept() keeps repeated references to the very same component instance")
    void test_GetChildConcept_SameComponentInstanceTwice() {
        // given: the same object reference added twice (positional mapping, no de-duplication)
        final ConceptDefinitionComponent duplicated = childConcept("dup-ref", null);
        final List<ConceptDefinitionComponent> source = new ArrayList<>();
        source.add(duplicated);
        source.add(duplicated);
        final IConceptDefinitionComponentAccessor accessorForDuplicated = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(source);
        when(cache.getAccessor(duplicated, IConceptDefinitionComponentAccessor.class)).thenReturn(accessorForDuplicated);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(accessorForDuplicated, accessorForDuplicated);
        verify(cache, times(2)).getAccessor(duplicated, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    @DisplayName("getChildConcept() returns a snapshot; later additions are only visible on the next call")
    void test_GetChildConcept_SnapshotSemantics() {
        // given
        final List<ConceptDefinitionComponent> source = new ArrayList<>();
        source.add(childConcept("first-child", null));
        when(wrapped.getConcept()).thenReturn(source);
        stubCacheWithRealAccessors();
        // when: call, mutate the source, call again
        final ImmutableList<IConceptDefinitionComponentAccessor> first = accessor.getChildConcept();
        source.add(childConcept("second-child", null));
        final ImmutableList<IConceptDefinitionComponentAccessor> second = accessor.getChildConcept();
        // then: the first list is an immutable snapshot, the second reflects the new state
        assertThat(first).hasSize(1);
        assertThat(second).hasSize(2);
    }

    @Test
    @DisplayName("clearing the source concept list does not retroactively empty an already returned list")
    void test_GetChildConcept_SnapshotSurvivesSourceClear() {
        // given
        final List<ConceptDefinitionComponent> source = new ArrayList<>();
        source.add(childConcept("first-child", null));
        when(wrapped.getConcept()).thenReturn(source);
        stubCacheWithRealAccessors();
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> snapshot = accessor.getChildConcept();
        source.clear();
        // then: no shared-mutable-state aliasing between model and returned collection
        assertThat(snapshot).hasSize(1);
        assertThat(snapshot.get(0)).isNotNull();
    }

    @Test
    @DisplayName("getChildConcept() is read-only: the wrapped component and its list stay untouched")
    void test_GetChildConcept_DoesNotModifyWrappedComponent() {
        // given
        final ConceptDefinitionComponent child1 = childConcept("c1", "First");
        final ConceptDefinitionComponent child2 = childConcept("c2", "Second");
        final List<ConceptDefinitionComponent> source = new ArrayList<>(List.of(child1, child2));
        when(wrapped.getConcept()).thenReturn(source);
        stubCacheWithRealAccessors();
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then: same size, same instances, same order and the source list is still mutable
        assertThat(result).hasSize(2);
        assertThat(wrapped.getConcept()).hasSize(2);
        assertThat(wrapped.getConcept().get(0)).isSameAs(child1);
        assertThat(wrapped.getConcept().get(1)).isSameAs(child2);
        source.add(childConcept("c3", "Third"));
        assertThat(wrapped.getConcept()).hasSize(3);
    }

    @Test
    @DisplayName("two consecutive calls return distinct but equal list instances")
    void test_GetChildConcept_EachCallReturnsNewEqualList() {
        // given
        final ConceptDefinitionComponent child = childConcept("c1", null);
        final IConceptDefinitionComponentAccessor childAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(child));
        when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class)).thenReturn(childAccessor);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> first = accessor.getChildConcept();
        final ImmutableList<IConceptDefinitionComponentAccessor> second = accessor.getChildConcept();
        // then: identity differs (collect() builds a new list), content is equal
        assertThat(second).isNotSameAs(first);
        assertThat(second).isEqualTo(first);
    }

    @Test
    @DisplayName("the returned list never contains the receiver itself (no self reference)")
    void test_GetChildConcept_ResultDoesNotContainTheReceiver() {
        // given
        final ConceptDefinitionComponent child = childConcept("c1", null);
        when(wrapped.getConcept()).thenReturn(List.of(child));
        stubCacheWithRealAccessors();
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then: guards against infinite traversal loops for consumers walking the tree
        assertThat(result).hasSize(1);
        assertThat(result).doesNotContain(accessor);
    }

    @Test
    @DisplayName("resolving child concepts does not change the receiver's identity-relevant state")
    void test_GetChildConcept_HashCodeStableAcrossInvocation() {
        // given
        final ConceptDefinitionComponent child = childConcept("c1", null);
        final IConceptDefinitionComponentAccessor childAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(child));
        when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class)).thenReturn(childAccessor);
        // when
        final int hashBefore = accessor.hashCode();
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        final int hashAfter = accessor.hashCode();
        // then
        assertThat(hashAfter).isEqualTo(hashBefore);
        assertThat(result).isNotEmpty();
        assertThat(result.get(0)).isNotNull().isInstanceOf(IConceptDefinitionComponentAccessor.class);
        assertThat(accessor).isEqualTo(accessor);
    }

    @Test
    @DisplayName("accessors differing in their child concept sets (including order) are not equal")
    void test_GetChildConcept_AccessorsWithDifferentChildrenAreNotEqual() {
        // given
        final ConceptDefinitionComponentAccessorR4 accessorAb = new ConceptDefinitionComponentAccessorR4(cache, parentWithChildren("a", "b"));
        final ConceptDefinitionComponentAccessorR4 accessorAc = new ConceptDefinitionComponentAccessorR4(cache, parentWithChildren("a", "c"));
        final ConceptDefinitionComponentAccessorR4 accessorBa = new ConceptDefinitionComponentAccessorR4(cache, parentWithChildren("b", "a"));
        // when/then: negative contract of @EqualsAndHashCode(callSuper = true)
        assertThat(accessorAb).isNotEqualTo(accessorAc);
        assertThat(accessorAb).isNotEqualTo(accessorBa);
        assertThat(accessorAb.hashCode()).isEqualTo(accessorAb.hashCode());
    }

    @Test
    @DisplayName("getChildConcept() fails with an NPE when the cache reference is null and children exist")
    void test_GetChildConcept_NullCacheWithChildren() throws Exception {
        // given
        final ConceptDefinitionComponent child = childConcept("c1", null);
        when(wrapped.getConcept()).thenReturn(List.of(child));
        setCacheReference(accessor, null);
        // when/then: getCache() is dereferenced inside the map lambda -> fail fast
        assertThatThrownBy(() -> accessor.getChildConcept()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getChildConcept() tolerates a null cache when there are no children (lazy resolution)")
    void test_GetChildConcept_NullCacheWithoutChildren() throws Exception {
        // given
        when(wrapped.getConcept()).thenReturn(List.of());
        setCacheReference(accessor, null);
        // when: the map lambda is never executed, so the null cache is harmless
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then
        assertThat(result).isNotNull().isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getChildConcept() raises an NPE when the source concept list itself is null")
    void test_GetChildConcept_NullSourceList() {
        // given: a stubbed component returning null instead of the (normally initialised) list
        when(wrapped.getConcept()).thenReturn((List<ConceptDefinitionComponent>) null);
        // when/then: .stream() is called directly on the returned list -> explicit NPE
        assertThatThrownBy(() -> accessor.getChildConcept()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getChildConcept() works with an unmodifiable source list and leaves it unmodifiable")
    void test_GetChildConcept_UnmodifiableSourceList() {
        // given
        final ConceptDefinitionComponent u1 = childConcept("u1", null);
        final ConceptDefinitionComponent u2 = childConcept("u2", null);
        final List<ConceptDefinitionComponent> readOnly = Collections.unmodifiableList(new ArrayList<>(List.of(u1, u2)));
        final IConceptDefinitionComponentAccessor a1 = mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor a2 = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(readOnly);
        when(cache.getAccessor(u1, IConceptDefinitionComponentAccessor.class)).thenReturn(a1);
        when(cache.getAccessor(u2, IConceptDefinitionComponentAccessor.class)).thenReturn(a2);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then: only iteration happens, no UnsupportedOperationException leaks out
        assertThat(result).hasSize(2).containsExactly(a1, a2);
        assertThatThrownBy(() -> readOnly.add(u1)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("getChildConcept() is independent of the concrete List implementation of the source")
    void test_GetChildConcept_LinkedListSource() {
        // given
        final ConceptDefinitionComponent l1 = childConcept("l1", null);
        final ConceptDefinitionComponent l2 = childConcept("l2", null);
        final ConceptDefinitionComponent l3 = childConcept("l3", null);
        final LinkedList<ConceptDefinitionComponent> linked = new LinkedList<>(List.of(l1, l2, l3));
        final IConceptDefinitionComponentAccessor a1 = mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor a2 = mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor a3 = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(linked);
        when(cache.getAccessor(l1, IConceptDefinitionComponentAccessor.class)).thenReturn(a1);
        when(cache.getAccessor(l2, IConceptDefinitionComponentAccessor.class)).thenReturn(a2);
        when(cache.getAccessor(l3, IConceptDefinitionComponentAccessor.class)).thenReturn(a3);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then: cardinality and ordering are unchanged
        assertThat(result).hasSize(3).containsExactly(a1, a2, a3);
    }

    @Test
    @DisplayName("getChildConcept() trusts the cache: a wrongly typed result surfaces as ClassCastException")
    void test_GetChildConcept_WrongTypedCacheResult() {
        // given: the cache hands back an object that does not implement the requested interface
        final ConceptDefinitionComponent child = childConcept("c1", null);
        when(wrapped.getConcept()).thenReturn(List.of(child));
        doReturn(new Object()).when(cache).getAccessor(same(child), same(IConceptDefinitionComponentAccessor.class));
        // when: the collect step itself succeeds (generic type erasure)
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then: the failure appears at the point of interface use, not inside the accessor
        assertThat(result).hasSize(1);
        assertThatThrownBy(() -> {
            final IConceptDefinitionComponentAccessor unusable = result.get(0);
            assertThat(unusable).isNotNull();
        }).isInstanceOf(ClassCastException.class);
    }

    @Test
    @DisplayName("getChildConcept() mirrors an identity-collapsing cache (cardinality driven by the source)")
    void test_GetChildConcept_IdentityCollapsingCache() {
        // given
        final ConceptDefinitionComponent a = childConcept("a", null);
        final ConceptDefinitionComponent b = childConcept("b", null);
        final ConceptDefinitionComponent c = childConcept("c", null);
        final IConceptDefinitionComponentAccessor collapsed = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(a, b, c));
        when(cache.getAccessor(any(), same(IConceptDefinitionComponentAccessor.class))).thenReturn(collapsed);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then
        assertThat(result).hasSize(3);
        assertThat(result.get(0)).isSameAs(result.get(2));
    }

    @Test
    @DisplayName("getChildConcept() passes a mismatched cache result through unvalidated")
    void test_GetChildConcept_MismatchedCacheResult() {
        // given: the cache returns an accessor wrapping a DIFFERENT component
        final ConceptDefinitionComponent requested = childConcept("real-code", null);
        final ConceptDefinitionComponent different = childConcept("wrong-code", null);
        final ConceptDefinitionComponentAccessorR4 mismatched = new ConceptDefinitionComponentAccessorR4(cache, different);
        when(wrapped.getConcept()).thenReturn(List.of(requested));
        when(cache.getAccessor(requested, IConceptDefinitionComponentAccessor.class)).thenReturn(mismatched);
        // when
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then: no consistency check between request and result is performed
        assertThat(result).hasSize(1).containsExactly(mismatched);
        assertThat(result.get(0)).isSameAs(mismatched);
    }

    @Test
    @DisplayName("getChildConcept() propagates an IllegalArgumentException from the cache unchanged")
    void test_GetChildConcept_IllegalArgumentExceptionPropagates() {
        // given
        final ConceptDefinitionComponent child = childConcept("c1", null);
        when(wrapped.getConcept()).thenReturn(List.of(child));
        when(cache.getAccessor(child, IConceptDefinitionComponentAccessor.class)).thenThrow(new IllegalArgumentException("unsupported base type"));
        // when/then
        assertThatThrownBy(() -> accessor.getChildConcept()).isInstanceOf(IllegalArgumentException.class).hasMessage("unsupported base type");
    }

    @Test
    @DisplayName("a failure on the FIRST element aborts the whole pipeline (no truncated list)")
    void test_GetChildConcept_UnsupportedOperationExceptionOnFirstChild() {
        // given
        final ConceptDefinitionComponent first = childConcept("c1", null);
        final ConceptDefinitionComponent second = childConcept("c2", null);
        when(wrapped.getConcept()).thenReturn(List.of(first, second));
        when(cache.getAccessor(first, IConceptDefinitionComponentAccessor.class)).thenThrow(new UnsupportedOperationException("nope"));
        // when/then
        assertThatThrownBy(() -> accessor.getChildConcept()).isInstanceOf(UnsupportedOperationException.class).hasMessage("nope");
        verify(cache, never()).getAccessor(second, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    @DisplayName("getChildConcept() propagates Errors (e.g. StackOverflowError) instead of swallowing them")
    void test_GetChildConcept_ErrorPropagates() {
        // given: simulates a cyclic/fatal cache resolution problem
        final ConceptDefinitionComponent child = childConcept("c1", null);
        when(wrapped.getConcept()).thenReturn(List.of(child));
        doThrow(new StackOverflowError("cyclic cache resolution")).when(cache).getAccessor(same(child), same(IConceptDefinitionComponentAccessor.class));
        // when/then: the stream pipeline does not catch Throwable/Error
        assertThatThrownBy(() -> accessor.getChildConcept()).isInstanceOf(StackOverflowError.class).hasMessage("cyclic cache resolution");
    }

    @Test
    @DisplayName("a structural modification during iteration surfaces as ConcurrentModificationException")
    void test_GetChildConcept_SourceModifiedDuringIteration() {
        // given: the live model list is modified while the stream iterates over it
        final SelfModifyingConceptList source = new SelfModifyingConceptList(List.of(childConcept("c1", null), childConcept("c2", null)));
        when(wrapped.getConcept()).thenReturn(source);
        stubCacheWithRealAccessors();
        // when/then: fail-fast behaviour, no silently truncated/duplicated result
        assertThatThrownBy(() -> accessor.getChildConcept()).isInstanceOf(ConcurrentModificationException.class);
    }

    @Test
    @DisplayName("parallel read-only invocations never corrupt shared state")
    void test_GetChildConcept_ConcurrentReadOnlyInvocations() throws Exception {
        // given: an unchanged concept with five children and a pre-configured cache
        final List<ConceptDefinitionComponent> children = IntStream.range(0, 5).mapToObj(index -> childConcept("c" + index, null)).collect(Collectors.toList());
        when(wrapped.getConcept()).thenReturn(children);
        stubCacheWithRealAccessors();
        final int threadCount = 8;
        final int invocationsPerThread = 200;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            final List<Callable<Integer>> tasks = new ArrayList<>();
            for (int thread = 0; thread < threadCount; thread++) {
                tasks.add(() -> {
                    int observedElements = 0;
                    for (int invocation = 0; invocation < invocationsPerThread; invocation++) {
                        observedElements += accessor.getChildConcept().size();
                    }
                    return observedElements;
                });
            }
            // when
            final List<Future<Integer>> futures = executor.invokeAll(tasks);
            // then: every single invocation saw exactly five children, no exception was thrown
            for (final Future<Integer> future : futures) {
                assertThat(future.get()).isEqualTo(invocationsPerThread * 5);
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("getChildConcept() recovers after a transient cache failure (no memoised state)")
    void test_GetChildConcept_RecoversAfterTransientCacheFailure() {
        // given
        final ConceptDefinitionComponent child1 = childConcept("c1", null);
        final ConceptDefinitionComponent child2 = childConcept("c2", null);
        final IConceptDefinitionComponentAccessor a1 = mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor a2 = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(child1, child2));
        when(cache.getAccessor(child1, IConceptDefinitionComponentAccessor.class)).thenThrow(new RuntimeException("transient cache failure")).thenReturn(a1);
        when(cache.getAccessor(child2, IConceptDefinitionComponentAccessor.class)).thenReturn(a2);
        // when: first invocation fails ...
        assertThatThrownBy(() -> accessor.getChildConcept()).isInstanceOf(RuntimeException.class).hasMessage("transient cache failure");
        // ... and the second invocation succeeds with the full result
        final ImmutableList<IConceptDefinitionComponentAccessor> recovered = accessor.getChildConcept();
        // then
        assertThat(recovered).hasSize(2).containsExactly(a1, a2);
    }

    @Test
    @DisplayName("an aborted mapping leaves the wrapped FHIR component completely untouched")
    void test_GetChildConcept_FailedMappingLeavesSourceUntouched() {
        // given
        final ConceptDefinitionComponent child1 = childConcept("c1", null);
        final ConceptDefinitionComponent child2 = childConcept("c2", null);
        final List<ConceptDefinitionComponent> source = new ArrayList<>(List.of(child1, child2));
        when(wrapped.getConcept()).thenReturn(source);
        when(cache.getAccessor(child1, IConceptDefinitionComponentAccessor.class)).thenReturn(mock(IConceptDefinitionComponentAccessor.class));
        when(cache.getAccessor(child2, IConceptDefinitionComponentAccessor.class)).thenThrow(new IllegalStateException("cache miss"));
        // when
        assertThatThrownBy(() -> accessor.getChildConcept()).isInstanceOf(IllegalStateException.class);
        // then: no removal of the successfully mapped prefix, no replacement of the backing list
        assertThat(wrapped.getConcept()).isSameAs(source);
        assertThat(wrapped.getConcept()).hasSize(2);
        assertThat(wrapped.getConcept().get(0)).isSameAs(child1);
        assertThat(wrapped.getConcept().get(1)).isSameAs(child2);
    }

    @Test
    @DisplayName("getChildConcept() maps exactly one level and therefore cannot blow the stack on cycles")
    void test_GetChildConcept_ShallowMappingWithCycle() {
        // given: parent -> child C, and C resolves its own children back to the parent (cycle)
        final ConceptDefinitionComponent childC = childConcept("c", null);
        childC.addConcept(wrapped);
        when(wrapped.getConcept()).thenReturn(List.of(childC));
        final ConceptDefinitionComponentAccessorR4 childAccessor = new ConceptDefinitionComponentAccessorR4(cache, childC);
        when(cache.getAccessor(childC, IConceptDefinitionComponentAccessor.class)).thenReturn(childAccessor);
        when(cache.getAccessor(wrapped, IConceptDefinitionComponentAccessor.class)).thenReturn(accessor);
        // when: a single (shallow) call on the parent
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // then: one level only, no recursion, no StackOverflowError
        assertThat(result).hasSize(1).containsExactly(childAccessor);
        // resolving the next level terminates as well - the method never traverses recursively
        assertThat(childAccessor.getChildConcept()).hasSize(1);
    }
}
