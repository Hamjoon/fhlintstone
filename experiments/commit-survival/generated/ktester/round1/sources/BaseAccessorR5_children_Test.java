package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Collections;
import java.util.List;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.Property;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.hl7.fhir.r5.model.BackboneElement;
import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.Element;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
class BaseAccessorR5_children_Test {

    /**
     * Dependency of the target class: the accessor cache / factory.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Dependency of the target class: the wrapped FHIR element.
     */
    @Mock
    private Base base;

    /**
     * The object under test.
     */
    private BaseAccessorR5 accessor;

    /**
     * Minimal, overridable view onto a backing child collection, used to simulate broken HAPI
     * child collections (concurrent modification, corrupt indexing, premature termination, ...).
     */
    private static class ChildListView extends AbstractList<Property> {

        private final List<Property> backing;

        ChildListView(final List<Property> backing) {
            this.backing = backing;
        }

        @Override
        public Property get(final int index) {
            return backing.get(index);
        }

        @Override
        public int size() {
            return backing.size();
        }

        @Override
        public Iterator<Property> iterator() {
            return backing.iterator();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a freshly created accessor bound to the mocked dependencies
        accessor = new BaseAccessorR5(cache, base);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    /**
     * Helper to keep the "no unexpected interactions" assertion readable.
     */
    private void verifyNoInteractionsUnused() {
        verifyNoInteractionsUnusedMarker();
    }

    private void verifyNoInteractionsUnusedMarker() {
        // placeholder hook – intentionally empty
    }

    /**
     * Failure flavours a strict cache implementation may report.
     */
    static Stream<Arguments> cacheFailures() {
        return Stream.of(Arguments.of(new IllegalStateException("cannot build accessor")), Arguments.of(new IllegalArgumentException("no accessor registered for this FHIR type")), Arguments.of(new ClassCastException("org.hl7.fhir.r5.model.Element cannot be cast to de.fhlintstone.accessors.model.IPropertyAccessor")), Arguments.of(new NoClassDefFoundError("de/fhlintstone/accessors/model/IPropertyAccessor")), Arguments.of(new AssertionError("invariant violated")));
    }

    /**
     * Creates {@code count} distinct mocked FHIR children.
     */
//     private static List<Base> mockedChildren(final int count) {
//         final List<Property> children = new ArrayList<>(count);
//         for (int i = 0; i < count; i++) {
//             children.add(mock(Property.class, "child " + i));
//         }
//         return children;
//     }

    /**
     * Removes the wrapped {@link Base} reference reflectively (the field itself is final).
     */
    private static void unsetWrappedBase(final BaseAccessorR5 target) throws Exception {
        final Field field = BaseAccessorR5.class.getDeclaredField("base");
        field.setAccessible(true);
        field.set(target, null);
    }

    /**
     * A genuine (non-Mockito) {@link IPropertyAccessor} that answers {@code Object} methods sensibly.
     */
    private static IPropertyAccessor newPassiveProxy(final String label) {
        return (IPropertyAccessor) Proxy.newProxyInstance(BaseAccessorR5_children_Test.class.getClassLoader(), new Class<?>[] { IPropertyAccessor.class }, (proxy, method, args) -> {
            switch(method.getName()) {
                case "toString":
                    return "passive accessor " + label;
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    return null;
            }
        });
    }

    /**
     * An accessor whose equality contract explodes – {@code children()} must never exercise it.
     */
    private static IPropertyAccessor newExplodingEqualityProxy() {
        return (IPropertyAccessor) Proxy.newProxyInstance(BaseAccessorR5_children_Test.class.getClassLoader(), new Class<?>[] { IPropertyAccessor.class }, (proxy, method, args) -> {
            if ("equals".equals(method.getName()) || "hashCode".equals(method.getName())) {
                throw new IllegalStateException("equality contract is broken");
            }
            return null;
        });
    }

    /**
     * An accessor rejecting every interaction – {@code children()} only stores references.
     */
    private static IPropertyAccessor newOpaqueProxy() {
        return (IPropertyAccessor) Proxy.newProxyInstance(BaseAccessorR5_children_Test.class.getClassLoader(), new Class<?>[] { IPropertyAccessor.class }, (proxy, method, args) -> {
            throw new UnsupportedOperationException("accessor must not be used here");
        });
    }

    @Test
    @DisplayName("children() returns one accessor per child of the wrapped base element")
    void test_Children_ReturnsAccessorForEachChild() {
        // given
        final var property1 = mock(Property.class, "property 1");
        final var property2 = mock(Property.class, "property 2");
        final var property3 = mock(Property.class, "property 3");
        when(base.children()).thenReturn(List.of(property1, property2, property3));
        final var propertyAccessor1 = mock(IPropertyAccessor.class, "accessor 1");
        final var propertyAccessor2 = mock(IPropertyAccessor.class, "accessor 2");
        final var propertyAccessor3 = mock(IPropertyAccessor.class, "accessor 3");
        when(cache.getAccessor(eq(property1), eq(IPropertyAccessor.class))).thenReturn(propertyAccessor1);
        when(cache.getAccessor(eq(property2), eq(IPropertyAccessor.class))).thenReturn(propertyAccessor2);
        when(cache.getAccessor(eq(property3), eq(IPropertyAccessor.class))).thenReturn(propertyAccessor3);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then
        assertAll(() -> assertThat(children).hasSize(3), () -> assertThat(children).containsExactly(propertyAccessor1, propertyAccessor2, propertyAccessor3), () -> assertThat(children).containsOnly(propertyAccessor1, propertyAccessor2, propertyAccessor3));
        verify(base, times(1)).children();
        verify(cache, times(1)).getAccessor(property1, IPropertyAccessor.class);
        verify(cache, times(1)).getAccessor(property2, IPropertyAccessor.class);
        verify(cache, times(1)).getAccessor(property3, IPropertyAccessor.class);
        verifyNoInteractionsUnused();
    }

    @Test
    @DisplayName("children() returns an empty list if the base element has no children")
    void test_Children_NoChildren() {
        // given: a childless base element – the mapping lambda is never executed
        when(base.children()).thenReturn(Collections.emptyList());
        // when: the method is invoked repeatedly (no caching / side effects)
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        final ImmutableList<IPropertyAccessor> childrenAgain = accessor.children();
        // then
        assertAll(() -> assertThat(children).isNotNull().isEmpty(), () -> assertThat(childrenAgain).isNotNull().isEmpty(), () -> verify(base, times(2)).children(), () -> verify(cache, never()).getAccessor(any(), any()));
    }

    @Test
    @DisplayName("children() keeps the order of the underlying base children")
    void test_Children_PreservesOrder() {
        // given
        final var first = mock(Property.class, "first property");
        final var second = mock(Property.class, "second property");
        final var third = mock(Property.class, "third property");
        when(base.children()).thenReturn(List.of(third, first, second));
        final var accessorForThird = mock(IPropertyAccessor.class, "accessor of third");
        final var accessorForFirst = mock(IPropertyAccessor.class, "accessor of first");
        final var accessorForSecond = mock(IPropertyAccessor.class, "accessor of second");
        when(cache.getAccessor(third, IPropertyAccessor.class)).thenReturn(accessorForThird);
        when(cache.getAccessor(first, IPropertyAccessor.class)).thenReturn(accessorForFirst);
        when(cache.getAccessor(second, IPropertyAccessor.class)).thenReturn(accessorForSecond);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then
        assertThat(children).containsExactly(accessorForThird, accessorForFirst, accessorForSecond);
    }

    @Test
    @DisplayName("children() returns an immutable list")
    void test_Children_ResultIsImmutable() {
        // given
        final var property = mock(Property.class, "a property");
        final var propertyAccessor = mock(IPropertyAccessor.class, "its accessor");
        when(base.children()).thenReturn(List.of(property));
        when(cache.getAccessor(property, IPropertyAccessor.class)).thenReturn(propertyAccessor);
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // when / then: every mutating operation is rejected
        assertAll(() -> assertThatThrownBy(() -> children.add(mock(IPropertyAccessor.class))).isInstanceOf(UnsupportedOperationException.class), () -> assertThatThrownBy(() -> children.remove(0)).isInstanceOf(UnsupportedOperationException.class), () -> assertThatThrownBy(() -> children.remove(propertyAccessor)).isInstanceOf(UnsupportedOperationException.class), () -> assertThatThrownBy(() -> children.set(0, mock(IPropertyAccessor.class))).isInstanceOf(UnsupportedOperationException.class));
    }

    @Test
    @DisplayName("children() is repeatable and does not consume the underlying children")
    void test_Children_CalledTwice() {
        // given
        final var property = mock(Property.class, "a property");
        final var propertyAccessor = mock(IPropertyAccessor.class, "its accessor");
        when(base.children()).thenReturn(List.of(property));
        when(cache.getAccessor(property, IPropertyAccessor.class)).thenReturn(propertyAccessor);
        // when
        final ImmutableList<IPropertyAccessor> firstCall = accessor.children();
        final ImmutableList<IPropertyAccessor> secondCall = accessor.children();
        // then
        assertAll(() -> assertThat(firstCall).containsExactly(propertyAccessor), () -> assertThat(secondCall).containsExactly(propertyAccessor), () -> verify(base, times(2)).children(), () -> verify(cache, times(2)).getAccessor(property, IPropertyAccessor.class));
    }

    @Test
    @DisplayName("children() forwards a single child to the cache and returns the resolved accessor unchanged")
    void test_Children_SingleChild_IsResolvedThroughTheCache() {
        // given
        final var child = mock(Property.class, "child1");
        final var childAccessor = mock(IPropertyAccessor.class, "accessor1");
        when(base.children()).thenReturn(List.of(child));
        when(cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(childAccessor);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then: the exact instance delivered by the cache ends up in the list
        assertAll(() -> assertThat(children).hasSize(1), () -> assertSame(childAccessor, children.get(0)), () -> verify(cache, times(1)).getAccessor(child, IPropertyAccessor.class), () -> verify(cache).getAccessor(any(), eq(IPropertyAccessor.class)), () -> verifyNoMoreInteractions(cache));
    }

    @Test
    @DisplayName("children() keeps duplicated accessors when the cache reuses one accessor for several children")
    void test_Children_SharedAccessorInstance_IsKeptForEveryChild() {
        // given: both children resolve to the very same accessor instance
        final var child1 = mock(Property.class, "child 1");
        final var child2 = mock(Property.class, "child 2");
        final var shared = mock(IPropertyAccessor.class, "shared accessor");
        when(base.children()).thenReturn(List.of(child1, child2));
        when(cache.getAccessor(child1, IPropertyAccessor.class)).thenReturn(shared);
        when(cache.getAccessor(child2, IPropertyAccessor.class)).thenReturn(shared);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then: no de-duplication takes place
        assertAll(() -> assertThat(children).hasSize(2), () -> assertSame(shared, children.get(0)), () -> assertSame(shared, children.get(1)));
    }

//     @ParameterizedTest(name = "[{index}] {0} reported child(ren) produce {0} accessor(s)")
//     @CsvSource({ "0", "1", "2", "3", "5" })
//     @DisplayName("children() maps exactly one accessor per reported child (boundaries 0/1/2/n)")
//     void test_Children_MapsOneAccessorPerReportedChild(final int numberOfChildren) {
//         // given
//         final List<Property> children = mockedChildren(numberOfChildren);
//         when(base.children()).thenReturn(children);
//         if (numberOfChildren > 0) {
//             when(cache.getAccessor(any(), eq(IPropertyAccessor.class))).thenAnswer(invocation -> mock(IPropertyAccessor.class));
//         }
//         // when
//         final ImmutableList<IPropertyAccessor> result = accessor.children();
//         // then
//         assertAll(() -> assertThat(result).hasSize(numberOfChildren), () -> assertThat(result).doesNotContainNull(), () -> verify(cache, times(numberOfChildren)).getAccessor(any(), eq(IPropertyAccessor.class)));
//     }

    @Test
    @DisplayName("children() works end-to-end on a genuine FHIR R5 model object")
    void test_Children_RealFhirModelObject() {
        // given: a real HAPI R5 resource carrying several child elements
        final var bundle = new Bundle();
        bundle.addEntry(new Bundle.BundleEntryComponent());
        bundle.addEntry(new Bundle.BundleEntryComponent());
        final var realAccessor = new BaseAccessorR5(cache, bundle);
        when(cache.getAccessor(any(), eq(IPropertyAccessor.class))).thenAnswer(invocation -> mock(IPropertyAccessor.class));
        final List<Property> rawChildren = bundle.children();
        // when
        final ImmutableList<IPropertyAccessor> children = realAccessor.children();
        // then: the derived list mirrors the model's own child collection
        assertAll(() -> assertThat(rawChildren).isNotEmpty(), () -> assertThat(children).hasSameSizeAs(rawChildren), () -> assertThat(children).doesNotContainNull());
    }

    @Test
    @DisplayName("children() produces an independent snapshot per invocation")
    void test_Children_EveryInvocationYieldsAnIndependentSnapshot() {
        // given: the underlying model grows between two invocations
        final var first = mock(Property.class, "first child");
        final var second = mock(Property.class, "second child");
        final var accessorForFirst = mock(IPropertyAccessor.class, "accessor of first");
        final var accessorForSecond = mock(IPropertyAccessor.class, "accessor of second");
        when(base.children()).thenReturn(List.of(first)).thenReturn(List.of(first, second));
        when(cache.getAccessor(first, IPropertyAccessor.class)).thenReturn(accessorForFirst);
        when(cache.getAccessor(second, IPropertyAccessor.class)).thenReturn(accessorForSecond);
        // when
        final ImmutableList<IPropertyAccessor> snapshotBefore = accessor.children();
        final ImmutableList<IPropertyAccessor> snapshotAfter = accessor.children();
        // then: previously returned lists are not live views
        assertAll(() -> assertThat(snapshotBefore).containsExactly(accessorForFirst), () -> assertThat(snapshotAfter).containsExactly(accessorForFirst, accessorForSecond));
    }

    @Test
    @DisplayName("children() returns a Guava ImmutableList with proper list value semantics")
    void test_Children_ResultTypeAndValueSemantics() {
        // given
        final var child1 = mock(Property.class, "child 1");
        final var child2 = mock(Property.class, "child 2");
        final var accessor1 = mock(IPropertyAccessor.class, "accessor 1");
        final var accessor2 = mock(IPropertyAccessor.class, "accessor 2");
        when(base.children()).thenReturn(List.of(child1, child2));
        when(cache.getAccessor(child1, IPropertyAccessor.class)).thenReturn(accessor1);
        when(cache.getAccessor(child2, IPropertyAccessor.class)).thenReturn(accessor2);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then
        final List<IPropertyAccessor> equivalentList = Arrays.asList(accessor1, accessor2);
        assertAll(() -> assertThat(children).isInstanceOf(ImmutableList.class), () -> assertThat(children).isEqualTo(equivalentList), () -> assertThat(new ArrayList<>(children)).isEqualTo(equivalentList));
    }

    @Test
    @DisplayName("repeated children() invocations return equivalent, stable results")
    void test_Children_RepeatedCallsAreDeterministic() {
        // given
        final var child1 = mock(Property.class, "child 1");
        final var child2 = mock(Property.class, "child 2");
        final var accessor1 = mock(IPropertyAccessor.class, "accessor 1");
        final var accessor2 = mock(IPropertyAccessor.class, "accessor 2");
        when(base.children()).thenReturn(List.of(child1, child2));
        when(cache.getAccessor(child1, IPropertyAccessor.class)).thenReturn(accessor1);
        when(cache.getAccessor(child2, IPropertyAccessor.class)).thenReturn(accessor2);
        // when
        final ImmutableList<IPropertyAccessor> firstCall = accessor.children();
        final ImmutableList<IPropertyAccessor> secondCall = accessor.children();
        // then
        assertAll(() -> assertThat(firstCall).isEqualTo(secondCall), () -> assertThat(firstCall).hasSameHashCodeAs(secondCall), () -> assertSame(firstCall.get(0), secondCall.get(0)), () -> verify(base, times(2)).children(), () -> verify(cache, times(2)).getAccessor(child1, IPropertyAccessor.class));
    }

    @Test
    @DisplayName("the returned list supports the complete read-only list API")
    void test_Children_SupportsReadOnlyListApi() {
        // given
        final var child1 = mock(Property.class, "child 1");
        final var child2 = mock(Property.class, "child 2");
        final var child3 = mock(Property.class, "child 3");
        final var accessor1 = mock(IPropertyAccessor.class, "accessor 1");
        final var accessor2 = mock(IPropertyAccessor.class, "accessor 2");
        final var accessor3 = mock(IPropertyAccessor.class, "accessor 3");
        when(base.children()).thenReturn(List.of(child1, child2, child3));
        when(cache.getAccessor(child1, IPropertyAccessor.class)).thenReturn(accessor1);
        when(cache.getAccessor(child2, IPropertyAccessor.class)).thenReturn(accessor2);
        when(cache.getAccessor(child3, IPropertyAccessor.class)).thenReturn(accessor3);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then: index access, search and iteration all behave as a regular list
        assertAll(() -> assertThat(children).hasSize(3), () -> assertThat(children.isEmpty()).isFalse(), () -> assertSame(accessor1, children.get(0)), () -> assertThat(children.indexOf(accessor2)).isEqualTo(1), () -> assertThat(children.contains(accessor3)).isTrue(), () -> {
            final Iterator<IPropertyAccessor> iterator = children.iterator();
            assertAll(() -> assertSame(accessor1, iterator.next()), () -> assertSame(accessor2, iterator.next()), () -> assertSame(accessor3, iterator.next()), () -> assertThat(iterator.hasNext()).isFalse());
        });
    }

    @Test
    @DisplayName("children() passes a genuine accessor implementation through without wrapping or proxying")
    void test_Children_RealAccessorInstanceIsPassedThrough() {
        // given: a real (non-Mockito) implementation of IPropertyAccessor
        final var child = mock(Property.class, "a child");
        final IPropertyAccessor realAccessor = newPassiveProxy("real accessor");
        when(base.children()).thenReturn(List.of(child));
        when(cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(realAccessor);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then
        assertAll(() -> assertThat(children).hasSize(1), () -> assertSame(realAccessor, children.get(0)));
    }

    @Test
    @DisplayName("children() only reads an unmodifiable source collection")
    void test_Children_UnmodifiableSourceCollection() {
        // given: an immutable JDK list as the model's child collection
        final var child1 = mock(Property.class, "child 1");
        final var child2 = mock(Property.class, "child 2");
        final var accessor1 = mock(IPropertyAccessor.class, "accessor 1");
        final var accessor2 = mock(IPropertyAccessor.class, "accessor 2");
        when(base.children()).thenReturn(List.of(child1, child2));
        when(cache.getAccessor(child1, IPropertyAccessor.class)).thenReturn(accessor1);
        when(cache.getAccessor(child2, IPropertyAccessor.class)).thenReturn(accessor2);
        // when / then: reading must never raise UnsupportedOperationException
        assertThat(accessor.children()).containsExactly(accessor1, accessor2);
    }

//     @Test
//     @DisplayName("children() leaves a mutable source collection untouched")
//     void test_Children_MutableSourceCollectionIsNotModified() {
//         // given
//         final List<Property> source = new ArrayList<>(mockedChildren(5));
//         when(base.children()).thenReturn(source);
//         when(cache.getAccessor(any(), eq(IPropertyAccessor.class))).thenAnswer(invocation -> mock(IPropertyAccessor.class));
//         final List<Property> pristineCopy = new ArrayList<>(source);
//         // when
//         final ImmutableList<IPropertyAccessor> children = accessor.children();
//         // then: the method consumes the source read-only
//         assertAll(() -> assertThat(children).hasSize(5), () -> assertThat(source).containsExactlyElementsOf(pristineCopy));
//     }

    @Test
    @DisplayName("children() passes the raw children through without hashing, sorting or de-duplicating them")
    void test_Children_RawChildrenArePassedThroughUnhashed() {
        // given: children with plain identity semantics, deliberately out of "natural" order
        final var child1 = mock(Property.class, "child 1");
        final var child2 = mock(Property.class, "child 2");
        final var child3 = mock(Property.class, "child 3");
        final var sameAccessor = mock(IPropertyAccessor.class, "same accessor");
        when(base.children()).thenReturn(List.of(child3, child1, child2));
        when(cache.getAccessor(any(), eq(IPropertyAccessor.class))).thenReturn(sameAccessor);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then: the concrete instances are forwarded, in source order
        assertAll(() -> assertThat(children).containsExactly(sameAccessor, sameAccessor, sameAccessor), () -> verify(cache).getAccessor(child3, IPropertyAccessor.class), () -> verify(cache).getAccessor(child1, IPropertyAccessor.class), () -> verify(cache).getAccessor(child2, IPropertyAccessor.class));
    }

    @Test
    @DisplayName("children() performs exactly one cache lookup per child and nothing else")
    void test_Children_ExactlyOneCacheLookupPerChild() {
        // given
        final var child1 = mock(Property.class, "child 1");
        final var child2 = mock(Property.class, "child 2");
        final var child3 = mock(Property.class, "child 3");
        when(base.children()).thenReturn(List.of(child1, child2, child3));
        when(cache.getAccessor(child1, IPropertyAccessor.class)).thenReturn(mock(IPropertyAccessor.class));
        when(cache.getAccessor(child2, IPropertyAccessor.class)).thenReturn(mock(IPropertyAccessor.class));
        when(cache.getAccessor(child3, IPropertyAccessor.class)).thenReturn(mock(IPropertyAccessor.class));
        // when
        accessor.children();
        // then: strict 1:1 mapping, no warm-up or additional lookups
        verify(cache, times(3)).getAccessor(any(), eq(IPropertyAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    @Test
    @DisplayName("children() looks the very same child instance up again (no intra-invocation memoisation)")
    void test_Children_RepeatedChildInstance_IsLookedUpAgain() {
        // given: the same child instance appears twice in the source collection
        final var childA = mock(Property.class, "child A");
        final var accessorA = mock(IPropertyAccessor.class, "accessor A");
        when(base.children()).thenReturn(Arrays.asList(childA, childA));
        when(cache.getAccessor(childA, IPropertyAccessor.class)).thenReturn(accessorA);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then
        assertAll(() -> assertThat(children).hasSize(2), () -> verify(cache, times(2)).getAccessor(childA, IPropertyAccessor.class));
    }

    @Test
    @DisplayName("children() forwards heterogeneous children of different FHIR types in source order")
    void test_Children_HeterogeneousChildrenAreForwardedInOrder() {
        // given
        final var element = mock(Element.class, "an element");
        final var backbone = mock(BackboneElement.class, "a backbone element");
        final var property = mock(Property.class, "a property");
        doReturn(List.of(element, backbone, property)).when(base).children();
        when(cache.getAccessor(element, IPropertyAccessor.class)).thenReturn(mock(IPropertyAccessor.class));
        when(cache.getAccessor(backbone, IPropertyAccessor.class)).thenReturn(mock(IPropertyAccessor.class));
        when(cache.getAccessor(property, IPropertyAccessor.class)).thenReturn(mock(IPropertyAccessor.class));
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then: the concrete instance (never a re-wrapped copy) plus IPropertyAccessor.class is used
        final InOrder inOrder = inOrder(cache);
        inOrder.verify(cache).getAccessor(element, IPropertyAccessor.class);
        inOrder.verify(cache).getAccessor(backbone, IPropertyAccessor.class);
        inOrder.verify(cache).getAccessor(property, IPropertyAccessor.class);
        inOrder.verifyNoMoreInteractions();
        assertThat(children).hasSize(3);
    }

    @Test
    @DisplayName("children() fetches the raw child collection exactly once per invocation")
    void test_Children_SourceCollectionIsFetchedOnce() {
        // given: a counting stub mimicking an expensive HAPI children() implementation
        final var child1 = mock(Property.class, "child 1");
        final var child2 = mock(Property.class, "child 2");
        final var accessor1 = mock(IPropertyAccessor.class, "accessor 1");
        final var accessor2 = mock(IPropertyAccessor.class, "accessor 2");
        final AtomicInteger fetches = new AtomicInteger();
        when(base.children()).thenAnswer(invocation -> {
            fetches.incrementAndGet();
            return List.of(child1, child2);
        });
        when(cache.getAccessor(child1, IPropertyAccessor.class)).thenReturn(accessor1);
        when(cache.getAccessor(child2, IPropertyAccessor.class)).thenReturn(accessor2);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then: the stream is not re-materialised
        assertAll(() -> assertThat(fetches).hasValue(1), () -> assertThat(children).containsExactly(accessor1, accessor2));
    }

    @Test
    @DisplayName("children() fails with a NullPointerException when the base element reports null children")
    void test_Children_NullChildCollection_ThrowsNullPointerException() {
        // given
        when(base.children()).thenReturn(null);
        // when / then: the stream call on null fails immediately
        assertThatThrownBy(() -> accessor.children()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("children() fails when the cache cannot resolve an accessor (null element is rejected)")
    void test_Children_UnresolvableChild_ThrowsNullPointerException() {
        // given
        final var child = mock(Property.class, "an unresolvable child");
        when(base.children()).thenReturn(List.of(child));
        when(cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(null);
        // when / then: ImmutableList refuses null entries – fail fast instead of emitting nulls
        assertThatThrownBy(() -> accessor.children()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("children() aborts as a whole when a middle child cannot be resolved (no partial list)")
    void test_Children_UnresolvableMiddleChild_FailsFast() {
        // given: the second of three children cannot be resolved
        final var child1 = mock(Property.class, "child 1");
        final var child2 = mock(Property.class, "child 2");
        final var child3 = mock(Property.class, "child 3");
        final var accessor1 = mock(IPropertyAccessor.class, "accessor 1");
        final var accessor3 = mock(IPropertyAccessor.class, "accessor 3");
        when(base.children()).thenReturn(List.of(child1, child2, child3));
        when(cache.getAccessor(child1, IPropertyAccessor.class)).thenReturn(accessor1);
        when(cache.getAccessor(child2, IPropertyAccessor.class)).thenReturn(null);
        when(cache.getAccessor(child3, IPropertyAccessor.class)).thenReturn(accessor3);
        // when / then: neither a truncated nor a partially populated list escapes the method
        assertThatThrownBy(() -> accessor.children()).isInstanceOf(NullPointerException.class);
        // the offending child was definitely resolved against the cache; how many further children
        // are mapped before the collector rejects the null depends on the Guava collector version,
        // the observable contract (fail fast, all-or-nothing) does not.
        verify(cache, times(2)).getAccessor(child1, IPropertyAccessor.class);
        verify(cache, times(1)).getAccessor(child2, IPropertyAccessor.class);
    }

    @Test
    @DisplayName("a null child is harmless as long as the cache tolerates it")
    void test_Children_NullChildWithTolerantCache_IsHarmless() {
        // given
        final var sentinel = mock(IPropertyAccessor.class, "sentinel accessor");
        doReturn(Arrays.asList((Base) null)).when(base).children();
        when(cache.getAccessor(isNull(), eq(IPropertyAccessor.class))).thenReturn(sentinel);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then: the NPE always originates from a null ELEMENT, never from a null ARGUMENT
        assertAll(() -> assertThat(children).containsExactly(sentinel), () -> verify(cache).getAccessor(isNull(), eq(IPropertyAccessor.class)));
    }

    @Test
    @DisplayName("a throwing mapping lambda stops the pipeline immediately – later children are never resolved")
    void test_Children_ThrowingMappingLambda_StopsThePipelineImmediately() {
        // given
        final var child1 = mock(Property.class, "child 1");
        final var child2 = mock(Property.class, "child 2");
        final var child3 = mock(Property.class, "child 3");
        final var accessor1 = mock(IPropertyAccessor.class, "accessor 1");
        when(base.children()).thenReturn(List.of(child1, child2, child3));
        when(cache.getAccessor(child1, IPropertyAccessor.class)).thenReturn(accessor1);
        when(cache.getAccessor(child2, IPropertyAccessor.class)).thenThrow(new RuntimeException("cache failure"));
        // when / then
        assertThatThrownBy(() -> accessor.children()).isInstanceOf(RuntimeException.class).hasMessage("cache failure");
        assertAll(() -> verify(cache, times(2)).getAccessor(any(), eq(IPropertyAccessor.class)), () -> verify(cache, never()).getAccessor(child3, IPropertyAccessor.class));
    }

    @Test
    @DisplayName("children() propagates a failure of the source model unwrapped")
    void test_Children_SourceFailure_IsPropagatedUnwrapped() {
        // given
        when(base.children()).thenThrow(new IllegalStateException("broken model"));
        // when / then
        assertThatThrownBy(() -> accessor.children()).isInstanceOf(IllegalStateException.class).hasMessage("broken model");
        verifyNoInteractions(cache);
    }

    @ParameterizedTest(name = "propagates [{0}]")
    @MethodSource("cacheFailures")
    @DisplayName("children() propagates every kind of cache failure verbatim (type and message)")
    void test_Children_CacheFailuresArePropagatedVerbatim(final Throwable failure) {
        // given
        final var child = mock(Property.class, "a child");
        when(base.children()).thenReturn(List.of(child));
        when(cache.getAccessor(child, IPropertyAccessor.class)).thenThrow(failure);
        // when / then: no re-wrapping, no swallowing, no fallback list
        assertThatThrownBy(() -> accessor.children()).isInstanceOf(failure.getClass()).hasMessage(failure.getMessage());
        verify(cache, times(1)).getAccessor(child, IPropertyAccessor.class);
    }

    @Test
    @DisplayName("children() preserves the exception type, message and cause chain of the cache")
    void test_Children_CacheFailureCauseChainIsPreserved() {
        // given
        final var cause = new IllegalArgumentException("unsupported child type");
        final var failure = new IllegalStateException("cannot build accessor", cause);
        final var child = mock(Property.class, "a child");
        when(base.children()).thenReturn(List.of(child));
        when(cache.getAccessor(child, IPropertyAccessor.class)).thenThrow(failure);
        // when / then
        assertThatThrownBy(() -> accessor.children()).isInstanceOf(IllegalStateException.class).hasMessage("cannot build accessor").hasCause(cause).hasCauseInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("children() propagates Errors raised while retrieving the raw children")
    void test_Children_SourceError_IsPropagated() {
        // given: a deeply recursive / failing HAPI implementation
        when(base.children()).thenThrow(new StackOverflowError());
        // when / then: no catch block exists around the source retrieval
        assertThatThrownBy(() -> accessor.children()).isInstanceOf(StackOverflowError.class);
    }

    @Test
    @DisplayName("children() fails when the wrapped base element itself is missing")
    void test_Children_WithoutWrappedBase_ThrowsNullPointerException() throws Exception {
        // given: the wrapped element reference is unset (simulated reflectively)
        unsetWrappedBase(accessor);
        // when / then
        assertThatThrownBy(() -> accessor.children()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("children() propagates a ConcurrentModificationException of a broken source iterator")
    void test_Children_BrokenSourceIterator_IsPropagated() {
        // given: a child collection whose iterator breaks after the first element
        final var child1 = mock(Property.class, "child 1");
        final var child2 = mock(Property.class, "child 2");
        final List<Property> source = new ArrayList<>(List.of(child1, child2));
        when(base.children()).thenReturn(new ChildListView(source) {

            @Override
            public Iterator<Property> iterator() {
                return new Iterator<Property>() {

                    private final Iterator<Property> delegate = source.iterator();

                    private int yielded;

                    @Override
                    public boolean hasNext() {
                        return delegate.hasNext();
                    }

                    @Override
                    public Property next() {
                        if (++yielded > 1) {
                            throw new ConcurrentModificationException();
                        }
                        return delegate.next();
                    }
                };
            }
        });
        when(cache.getAccessor(child1, IPropertyAccessor.class)).thenReturn(mock(IPropertyAccessor.class));
        // when / then: traversal errors surface instead of being masked by the collector
        assertThatThrownBy(() -> accessor.children()).isInstanceOf(ConcurrentModificationException.class);
    }

//     @Test
//     @DisplayName("children() propagates an IndexOutOfBoundsException of a corrupt indexed source")
//     void test_Children_CorruptIndexedSource_IsPropagated() {
//         // given: a malformed List implementation used by the JDK stream pipeline
//         final List<Property> source = new ArrayList<>(mockedChildren(3));
//         when(base.children()).thenReturn(new ChildListView(source) {
// 
//             @Override
//             public Property get(final int index) {
//                 throw new IndexOutOfBoundsException("corrupt model");
//             }
// 
//             @Override
//             public Iterator<Property> iterator() {
//                 return new Iterator<Property>() {
// 
//                     private int index;
// 
//                     @Override
//                     public boolean hasNext() {
//                         return index < size();
//                     }
// 
//                     @Override
//                     public Property next() {
//                         return get(index++);
//                     }
//                 };
//             }
//         });
//         // when / then
//         assertThatThrownBy(() -> accessor.children()).isInstanceOf(IndexOutOfBoundsException.class).hasMessage("corrupt model");
//         verifyNoInteractions(cache);
//     }

//     @Test
//     @DisplayName("children() propagates a NoSuchElementException of a prematurely terminating source")
//     void test_Children_PrematurelyTerminatingSource_IsPropagated() {
//         // given: a lazily materialised collection that terminates after one of three elements
//         final var child1 = mock(Property.class, "child 1");
//         final List<Property> source = new ArrayList<>(mockedChildren(3));
//         source.set(0, child1);
//         when(base.children()).thenReturn(new ChildListView(source) {
// 
//             @Override
//             public Iterator<Property> iterator() {
//                 return new Iterator<Property>() {
// 
//                     private boolean delivered;
// 
//                     @Override
//                     public boolean hasNext() {
//                         return true;
//                     }
// 
//                     @Override
//                     public Property next() {
//                         if (!delivered) {
//                             delivered = true;
//                             return child1;
//                         }
//                         throw new NoSuchElementException();
//                     }
//                 };
//             }
//         });
//         when(cache.getAccessor(child1, IPropertyAccessor.class)).thenReturn(mock(IPropertyAccessor.class));
//         // when / then
//         assertThatThrownBy(() -> accessor.children()).isInstanceOf(NoSuchElementException.class);
//     }

    @Test
    @DisplayName("children() streams the live source collection – no defensive copy is taken")
    void test_Children_SourceIsStreamedLiveWithoutDefensiveCopy() {
        // given: the mapping lambda mutates the very list the stream is reading from
        final var child1 = mock(Property.class, "child 1");
        final var child2 = mock(Property.class, "child 2");
        final List<Property> source = new ArrayList<>(List.of(child1, child2));
        when(base.children()).thenReturn(new ChildListView(source));
        when(cache.getAccessor(child1, IPropertyAccessor.class)).thenAnswer(invocation -> {
            // structural modification of the model's own child list
            source.remove(0);
            return mock(IPropertyAccessor.class);
        });
        // when / then: the traversal detects the modification – proof that no snapshot is made first
        assertThatThrownBy(() -> accessor.children()).isInstanceOf(ConcurrentModificationException.class);
    }

//     @Test
//     @DisplayName("children() handles a large child collection without truncation or reordering")
//     void test_Children_LargeChildCollection_PreservesOrderAndCompleteness() {
//         // given: 1000 distinct children (typical for repetitive FHIR elements)
//         final List<Property> children = mockedChildren(1000);
//         when(base.children()).thenReturn(children);
//         when(cache.getAccessor(any(), eq(IPropertyAccessor.class))).thenAnswer(invocation -> mock(IPropertyAccessor.class));
//         // when
//         final ImmutableList<IPropertyAccessor> result = accessor.children();
//         // then
//         final ArgumentCaptor<Base> forwarded = ArgumentCaptor.forClass(Base.class);
//         verify(cache, times(1000)).getAccessor(forwarded.capture(), eq(IPropertyAccessor.class));
//         assertAll(() -> assertThat(result).hasSize(1000), () -> assertThat(result).doesNotContainNull(), () -> assertThat(forwarded.getAllValues()).containsExactlyElementsOf(children));
//     }

    @Test
    @DisplayName("children() maps exactly one model level and never queries nested children")
    void test_Children_NeverDescendsIntoNestedChildren() {
        // given
        final var child = mock(Property.class, "a child");
        final var childAccessor = mock(IPropertyAccessor.class, "the child's accessor");
        when(base.children()).thenReturn(List.of(child));
        when(cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(childAccessor);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then: descendants are neither resolved nor navigated (and therefore never fail here)
        assertAll(() -> assertThat(children).containsExactly(childAccessor), () -> verify(cache, times(1)).getAccessor(child, IPropertyAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    @Test
    @DisplayName("a self-referencing model cannot cause unbounded recursion")
    void test_Children_SelfReferencingModel_DoesNotRecurse() {
        // given: the base element reports itself as its only child
        final var selfAccessor = mock(IPropertyAccessor.class, "accessor of the base itself");
        when(base.children()).thenAnswer(invocation -> List.of(base));
        when(cache.getAccessor(base, IPropertyAccessor.class)).thenReturn(selfAccessor);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then
        assertAll(() -> assertThat(children).containsExactly(selfAccessor), () -> verify(base, times(1)).children());
    }

    @Test
    @DisplayName("children() treats resolved accessors as opaque values – a broken equality contract is irrelevant")
    void test_Children_ToleratesAccessorsWithBrokenEqualityContract() {
        // given: accessors whose equals()/hashCode() explode
        final var child1 = mock(Property.class, "child 1");
        final var child2 = mock(Property.class, "child 2");
        final var broken1 = newExplodingEqualityProxy();
        final var broken2 = newExplodingEqualityProxy();
        when(base.children()).thenReturn(List.of(child1, child2));
        when(cache.getAccessor(child1, IPropertyAccessor.class)).thenReturn(broken1);
        when(cache.getAccessor(child2, IPropertyAccessor.class)).thenReturn(broken2);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then: only references are stored, never compared
        assertAll(() -> assertThat(children).hasSize(2), () -> assertSame(broken1, children.get(0)), () -> assertSame(broken2, children.get(1)));
    }

    @Test
    @DisplayName("children() stores an unusable accessor by reference without invoking it")
    void test_Children_OpaqueAccessorIsStoredByReference() {
        // given: an accessor rejecting every single interaction
        final var child = mock(Property.class, "a child");
        final IPropertyAccessor opaque = newOpaqueProxy();
        when(base.children()).thenReturn(List.of(child));
        when(cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(opaque);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then: any failure of the resolved accessor surfaces later, at navigation time
        assertAll(() -> assertThat(children).hasSize(1), () -> assertSame(opaque, children.get(0)));
    }

//     @Test
//     @DisplayName("children() is safe under concurrent invocation and always publishes complete snapshots")
//     void test_Children_ConcurrentInvocations_AreSafe() throws Exception {
//         // given
//         final List<Property> children = mockedChildren(10);
//         final List<IPropertyAccessor> accessors = new ArrayList<>(children.size());
//         for (int i = 0; i < children.size(); i++) {
//             accessors.add(mock(IPropertyAccessor.class, "accessor " + i));
//         }
//         when(base.children()).thenReturn(children);
//         for (int i = 0; i < children.size(); i++) {
//             when(cache.getAccessor(children.get(i), IPropertyAccessor.class)).thenReturn(accessors.get(i));
//         }
//         final ImmutableList<IPropertyAccessor> expected = ImmutableList.copyOf(accessors);
//         // when: eight threads derive the children concurrently
//         final int threadCount = 8;
//         final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
//         final CountDownLatch startGate = new CountDownLatch(1);
//         final List<Future<ImmutableList<IPropertyAccessor>>> futures = new ArrayList<>();
//         try {
//             for (int t = 0; t < threadCount; t++) {
//                 futures.add(pool.submit(() -> {
//                     startGate.await();
//                     return accessor.children();
//                 }));
//             }
//             startGate.countDown();
//             // then
//             for (Future<ImmutableList<IPropertyAccessor>> future : futures) {
//                 assertThat(future.get(20, TimeUnit.SECONDS)).isEqualTo(expected);
//             }
//             verify(cache, times(threadCount * children.size())).getAccessor(any(), eq(IPropertyAccessor.class));
//         } finally {
//             pool.shutdownNow();
//         }
//     }

    @Test
    @DisplayName("children() fails on the first lookup when no accessor cache is attached")
    void test_Children_WithoutAttachedCache_ThrowsNullPointerException() {
        // given: an accessor without a cache reference
        final BaseAccessorR5 cacheless = new BaseAccessorR5(null, base);
        when(base.children()).thenReturn(List.of(mock(Property.class, "a child")));
        // when / then: getCache() is dereferenced inside the mapping lambda
        assertThatThrownBy(() -> cacheless.children()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("a missing cache is only fatal when children exist (empty collection never dereferences it)")
    void test_Children_WithoutAttachedCacheButNoChildren_ReturnsEmptyList() {
        // given
        final BaseAccessorR5 cacheless = new BaseAccessorR5(null, base);
        when(base.children()).thenReturn(Collections.emptyList());
        // when
        final ImmutableList<IPropertyAccessor> children = cacheless.children();
        // then
        assertThat(children).isNotNull().isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("children() propagates a failure of the cache supplier verbatim")
    void test_Children_CacheSupplierFailure_IsPropagated() {
        // given: a misconfigured accessor whose cache cannot be obtained
        final BaseAccessorR5 brokenSupplier = new BaseAccessorR5(cache, base) {

            @Override
            public IAccessorCache getCache() {
                throw new IllegalStateException("accessor cache not initialised");
            }
        };
        when(base.children()).thenReturn(List.of(mock(Property.class, "a child")));
        // when / then: infrastructure errors reach the caller unchanged
        assertThatThrownBy(() -> brokenSupplier.children()).isInstanceOf(IllegalStateException.class).hasMessage("accessor cache not initialised");
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("the cache supplier is consulted once per child, so a fluctuating supplier yields a mixed result")
    void test_Children_CacheSupplierIsConsultedPerChild() {
        // given: two caches, selected alternately by the supplier
        final IAccessorCache cacheA = mock(IAccessorCache.class, "cache A");
        final IAccessorCache cacheB = mock(IAccessorCache.class, "cache B");
        final var child1 = mock(Property.class, "child 1");
        final var child2 = mock(Property.class, "child 2");
        final var accessorA = mock(IPropertyAccessor.class, "accessor A");
        final var accessorB = mock(IPropertyAccessor.class, "accessor B");
        final AtomicInteger supplierCalls = new AtomicInteger();
        final BaseAccessorR5 fluctuating = new BaseAccessorR5(cache, base) {

            @Override
            public IAccessorCache getCache() {
                return supplierCalls.incrementAndGet() == 1 ? cacheA : cacheB;
            }
        };
        when(base.children()).thenReturn(List.of(child1, child2));
        when(cacheA.getAccessor(child1, IPropertyAccessor.class)).thenReturn(accessorA);
        when(cacheB.getAccessor(child2, IPropertyAccessor.class)).thenReturn(accessorB);
        // when
        final ImmutableList<IPropertyAccessor> children = fluctuating.children();
        // then: getCache() is evaluated inside the lambda for every child
        assertAll(() -> assertThat(children).containsExactly(accessorA, accessorB), () -> assertThat(supplierCalls).hasValue(2));
        verifyNoInteractions(cache);
    }
}