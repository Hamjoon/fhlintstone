package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.List;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Spliterator;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ConceptDefinitionComponentAccessorR4_getProperty_Test {

    /**
     * Plain data carriers (identity tokens) which are safe to share between tests.
     */
    private static ConceptPropertyComponent property1;

    private static ConceptPropertyComponent property2;

    private static ConceptPropertyComponent property3;

    /**
     * Per-test fixtures.
     */
    private ConceptDefinitionComponent wrapped;

    private IAccessorCache cache;

    private ConceptDefinitionComponentAccessorR4 fixture;

    /**
     * A property list whose traversal (the spliterator used by {@code stream()}) fails with a
     * pre-configured exception - simulates a hostile or concurrently modified HAPI model.
     */
    private static final class FailingPropertyList extends ArrayList<ConceptPropertyComponent> {

        private static final long serialVersionUID = 1L;

        private final RuntimeException failure;

        private FailingPropertyList(final RuntimeException failure) {
            this.failure = failure;
        }

        @Override
        public Spliterator<ConceptPropertyComponent> spliterator() {
            return new Spliterator<>() {

                @Override
                public boolean tryAdvance(final Consumer<? super ConceptPropertyComponent> action) {
                    throw failure;
                }

                @Override
                public Spliterator<ConceptPropertyComponent> trySplit() {
                    return null;
                }

                @Override
                public long estimateSize() {
                    return 0L;
                }

                @Override
                public int characteristics() {
                    return 0;
                }
            };
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        property1 = mock(ConceptPropertyComponent.class);
        property2 = mock(ConceptPropertyComponent.class);
        property3 = mock(ConceptPropertyComponent.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a wrapped FHIR component and a mocked accessor cache/factory
        wrapped = mock(ConceptDefinitionComponent.class);
        cache = mock(IAccessorCache.class);
        fixture = new ConceptDefinitionComponentAccessorR4(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // no external resources (files, sockets, ...) are held by the fixtures
        wrapped = null;
        cache = null;
        fixture = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        property1 = null;
        property2 = null;
        property3 = null;
    }

    /**
     * Creates a real (cheap) HAPI property component carrying the given code.
     */
    private static ConceptPropertyComponent newProperty(final String code) {
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode(code);
        return property;
    }

    /**
     * Forces the inherited accessor-cache reference of the class under test to the given value.
     *
     * <p>The cache is inherited from a super class and is not reachable through the public API,
     * therefore reflection is used to simulate a "broken"/disposed accessor state.
     */
    private static void setCacheField(final Object target, final IAccessorCache value) throws ReflectiveOperationException {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (IAccessorCache.class.isAssignableFrom(field.getType()) || "cache".equals(field.getName())) {
                    field.setAccessible(true);
                    field.set(target, value);
                    return;
                }
            }
        }
        throw new IllegalStateException("No accessor cache field found in " + target.getClass());
    }

    @Test
    void test_GetProperty_NoList() {
        // given: the wrapped component does not provide any property
        //        (an unstubbed mock returns an empty list for list-returning methods)
        // when
        final var result = fixture.getProperty();
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetProperty_EmptyList() {
        // given
        when(wrapped.getProperty()).thenReturn(List.of());
        // when
        final var result = fixture.getProperty();
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetProperty_ListWithContent() {
        // given
        when(wrapped.getProperty()).thenReturn(List.of(property1, property2, property3));
        final var wrappedProperty1 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty2 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty3 = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        when(cache.getAccessor(property2, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty2);
        when(cache.getAccessor(property3, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty3);
        // when
        final var result = fixture.getProperty();
        // then
        assertThat(result).containsExactly(wrappedProperty1, wrappedProperty2, wrappedProperty3);
    }

    @Test
    void test_GetProperty_ListWithSingleEntry() {
        // given
        when(wrapped.getProperty()).thenReturn(List.of(property2));
        final var wrappedProperty = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(property2, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty);
        // when
        final var result = fixture.getProperty();
        // then
        assertThat(result).containsExactly(wrappedProperty);
    }

    @Test
    void test_GetProperty_ReturnsImmutableList() {
        // given
        when(wrapped.getProperty()).thenReturn(List.of(property1));
        final var wrappedProperty = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = fixture.getProperty();
        // then
        assertThat(result).isInstanceOf(ImmutableList.class).containsExactly(wrappedProperty);
        assertThrows(UnsupportedOperationException.class, () -> result.add(wrappedProperty));
    }

    @Test
    void test_GetProperty_MapsDuplicatedComponentsWithoutDeduplication() {
        // given: two structurally identical (equal) property components
        final ConceptPropertyComponent duplicateA = newProperty("same");
        final ConceptPropertyComponent duplicateB = newProperty("same");
        assertThat(duplicateA).isEqualTo(duplicateB);
        when(wrapped.getProperty()).thenReturn(List.of(duplicateA, duplicateB));
        final var accessorA = mock(IConceptPropertyComponentAccessor.class);
        final var accessorB = mock(IConceptPropertyComponentAccessor.class);
        // one stubbing, two consecutive answers -> one accessor per source element
        when(cache.getAccessor(duplicateA, IConceptPropertyComponentAccessor.class)).thenReturn(accessorA, accessorB);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = fixture.getProperty();
        // then: no de-duplication takes place, the mapping is strictly 1:1
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(accessorA, accessorB);
    }

    @Test
    void test_GetProperty_RequestsThePropertyAccessorTypeFromTheCache() {
        // given
        when(wrapped.getProperty()).thenReturn(List.of(property1, property2, property3));
        final var wrappedProperty1 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty2 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty3 = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        when(cache.getAccessor(property2, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty2);
        when(cache.getAccessor(property3, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty3);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = fixture.getProperty();
        // then: every element has the requested accessor type and none is null
        assertThat(result).doesNotContainNull();
        assertThat(result).allSatisfy(element -> assertThat(element).isInstanceOf(IConceptPropertyComponentAccessor.class));
        // and: the cache is asked with IConceptPropertyComponentAccessor.class - nothing else happens
        verify(cache).getAccessor(property1, IConceptPropertyComponentAccessor.class);
        verify(cache).getAccessor(property2, IConceptPropertyComponentAccessor.class);
        verify(cache).getAccessor(property3, IConceptPropertyComponentAccessor.class);
        verifyNoMoreInteractions(cache);
    }

    @ParameterizedTest(name = "getProperty() maps {0} property component(s) one-to-one")
    @ValueSource(ints = { 0, 1, 2, 3, 5 })
    void test_GetProperty_MapsEveryComponentOneToOne(final int propertyCount) {
        // given
        final List<ConceptPropertyComponent> properties = new ArrayList<>(propertyCount);
        for (int i = 0; i < propertyCount; i++) {
            properties.add(newProperty("code-" + i));
        }
        when(wrapped.getProperty()).thenReturn(properties);
        for (ConceptPropertyComponent property : properties) {
            when(cache.getAccessor(property, IConceptPropertyComponentAccessor.class)).thenReturn(mock(IConceptPropertyComponentAccessor.class));
        }
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = fixture.getProperty();
        // then
        assertThat(result).isNotNull().hasSize(propertyCount).doesNotContainNull();
    }

    @Test
    void test_GetProperty_ReturnedListRejectsEveryMutatingOperation() {
        // given
        when(wrapped.getProperty()).thenReturn(List.of(property1, property2));
        final var wrappedProperty1 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty2 = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        when(cache.getAccessor(property2, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty2);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = fixture.getProperty();
        // then: a Guava ImmutableList rejects all structural modifications
        assertThrows(UnsupportedOperationException.class, () -> result.add(wrappedProperty1));
        assertThrows(UnsupportedOperationException.class, () -> result.set(0, wrappedProperty2));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(wrappedProperty1));
        assertThrows(UnsupportedOperationException.class, result::clear);
        assertThat(result).hasSize(2);
    }

    @Test
    void test_GetProperty_IsIdempotentAcrossInvocations() {
        // given
        when(wrapped.getProperty()).thenReturn(List.of(property1, property2));
        final var wrappedProperty1 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty2 = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        when(cache.getAccessor(property2, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty2);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> first = fixture.getProperty();
        final ImmutableList<IConceptPropertyComponentAccessor> second = fixture.getProperty();
        // then: repeated calls yield equivalent, equally ordered results
        assertThat(first).isEqualTo(second).hasSize(2).containsExactly(wrappedProperty1, wrappedProperty2);
    }

    @Test
    void test_GetProperty_DelegatesEveryElementToTheCache() {
        // given
        when(wrapped.getProperty()).thenReturn(List.of(property1, property2, property3));
        final var wrappedProperty1 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty2 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty3 = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        when(cache.getAccessor(property2, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty2);
        when(cache.getAccessor(property3, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty3);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = fixture.getProperty();
        // then: accessor resolution is delegated to the inherited cache (no inline instantiation)
        verify(cache).getAccessor(property1, IConceptPropertyComponentAccessor.class);
        verify(cache).getAccessor(property2, IConceptPropertyComponentAccessor.class);
        verify(cache).getAccessor(property3, IConceptPropertyComponentAccessor.class);
        verifyNoMoreInteractions(cache);
        assertThat(result).containsExactly(wrappedProperty1, wrappedProperty2, wrappedProperty3);
    }

    @Test
    void test_GetProperty_ThrowsNullPointerWhenCacheIsMissing() throws ReflectiveOperationException {
        // given: a non-empty property list ...
        when(wrapped.getProperty()).thenReturn(List.of(property1));
        // ... but a broken accessor (no cache) after successful construction
        setCacheField(fixture, null);
        // when / then: fails fast instead of returning a bogus list
        assertThrows(NullPointerException.class, () -> fixture.getProperty());
    }

    @Test
    void test_GetProperty_ThrowsNullPointerWhenPropertyCollectionIsNull() {
        // given: a model violating HAPI's non-null guarantee
        doReturn(null).when(wrapped).getProperty();
        // when / then: NPE at this.concept.getProperty().stream()
        assertThrows(NullPointerException.class, () -> fixture.getProperty());
    }

    @Test
    void test_GetProperty_KeepsSparseComponents() {
        // given: minimally populated (unstubbed) property components without code/display
        when(wrapped.getProperty()).thenReturn(List.of(property1, property2, property3));
        final var wrappedProperty1 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty2 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty3 = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        when(cache.getAccessor(property2, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty2);
        when(cache.getAccessor(property3, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty3);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = fixture.getProperty();
        // then: nothing is filtered out
        assertThat(result).hasSize(3).containsExactly(wrappedProperty1, wrappedProperty2, wrappedProperty3);
    }

    @Test
    void test_GetProperty_ResultIsAnIndependentSnapshotOnAdd() {
        // given: a mutable backing list with exactly one property
        final List<ConceptPropertyComponent> backing = new ArrayList<>(List.of(property1));
        when(wrapped.getProperty()).thenReturn(backing);
        final var wrappedProperty1 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty2 = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        when(cache.getAccessor(property2, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty2);
        // when: first snapshot ...
        final ImmutableList<IConceptPropertyComponentAccessor> snapshot = fixture.getProperty();
        // ... and the model grows afterwards
        backing.add(property2);
        final ImmutableList<IConceptPropertyComponentAccessor> refreshed = fixture.getProperty();
        // then: the old list is untouched, the new call reflects the current model
        assertThat(snapshot).hasSize(1).containsExactly(wrappedProperty1);
        assertThat(refreshed).hasSize(2).containsExactly(wrappedProperty1, wrappedProperty2);
    }

    @Test
    void test_GetProperty_ResultIsAnIndependentSnapshotOnRemove() {
        // given
        final List<ConceptPropertyComponent> backing = new ArrayList<>(List.of(property1, property2));
        when(wrapped.getProperty()).thenReturn(backing);
        final var wrappedProperty1 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty2 = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        when(cache.getAccessor(property2, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty2);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> snapshot = fixture.getProperty();
        backing.remove(property1);
        final ImmutableList<IConceptPropertyComponentAccessor> refreshed = fixture.getProperty();
        // then
        assertThat(snapshot).hasSize(1).containsExactly(wrappedProperty1);
        assertThat(refreshed).isEmpty();
    }

    @Test
    void test_GetProperty_DoesNotMutateTheSourceModel() {
        // given
        final List<ConceptPropertyComponent> backing = new ArrayList<>(List.of(property1, property2, property3));
        when(wrapped.getProperty()).thenReturn(backing);
        final var wrappedProperty1 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty2 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty3 = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        when(cache.getAccessor(property2, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty2);
        when(cache.getAccessor(property3, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty3);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = fixture.getProperty();
        // then: the method is read-only w.r.t. the HAPI model
        assertThat(backing).hasSize(3).containsExactly(property1, property2, property3);
        assertThat(result).hasSize(3);
    }

    @Test
    void test_GetProperty_MapsTheLiveComponentInstance() {
        // given: a property carrying code 'A'
        final ConceptPropertyComponent live = newProperty("A");
        when(wrapped.getProperty()).thenReturn(List.of(live));
        final var wrappedProperty = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(live, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = fixture.getProperty();
        // and the raw component is mutated afterwards
        live.setCode("B");
        // then: the very same (live) component instance was handed to the cache,
        //       i.e. the accessor wraps the original component instead of a deep copy
        verify(cache).getAccessor(live, IConceptPropertyComponentAccessor.class);
        assertThat(live.getCode()).isEqualTo("B");
        assertThat(result).containsExactly(wrappedProperty);
    }

    @Test
    void test_GetProperty_PropagatesCacheFailureVerbatim() {
        // given
        when(wrapped.getProperty()).thenReturn(List.of(property1));
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenThrow(new IllegalStateException("accessor not resolvable"));
        // when
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> fixture.getProperty());
        // then: neither swallowed nor wrapped
        assertThat(thrown).hasMessage("accessor not resolvable");
    }

    @Test
    void test_GetProperty_ThrowsWhenCacheResolvesNull() {
        // given: the cache exists but resolves the component to null
        when(wrapped.getProperty()).thenReturn(List.of(property1));
        doReturn(null).when(cache).getAccessor(property1, IConceptPropertyComponentAccessor.class);
        // when / then: the immutable collector rejects null mapping results
        assertThrows(NullPointerException.class, () -> fixture.getProperty());
    }

    @Test
    void test_GetProperty_HeapPollutionSurfacesAtTheConsumptionSite() {
        // given: the cache violates its typed contract and returns a String
        when(wrapped.getProperty()).thenReturn(List.of(property1));
        doReturn("not-an-accessor").when(cache).getAccessor(property1, IConceptPropertyComponentAccessor.class);
        // when: getProperty() itself completes (generics are erased at runtime)
        final ImmutableList<IConceptPropertyComponentAccessor> result = fixture.getProperty();
        assertThat(result).hasSize(1);
        // then: the failure surfaces when the caller reads the element as the accessor type
        assertThrows(ClassCastException.class, () -> {
            final Object raw = result.get(0);
            final IConceptPropertyComponentAccessor accessor = (IConceptPropertyComponentAccessor) raw;
            assertThat(accessor).isNotNull();
        });
    }

    @Test
    void test_GetProperty_ToleratesMissingCacheWhenNoPropertiesExist() throws ReflectiveOperationException {
        // given: control case - a broken cache is harmless for an empty property list
        when(wrapped.getProperty()).thenReturn(List.of());
        setCacheField(fixture, null);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = fixture.getProperty();
        // then: the stream is short-circuited, getCache() is never invoked
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    void test_GetProperty_ThrowsOnNullElementInSourceList() {
        // given: a corrupt model containing a null property
        when(wrapped.getProperty()).thenReturn(Arrays.asList(property1, null));
        // when / then: fails fast, never returns a list containing null
        assertThrows(NullPointerException.class, () -> fixture.getProperty());
    }

    @Test
    void test_GetProperty_PropagatesConcurrentModificationException() {
        // given: a model whose traversal detects a structural modification
        when(wrapped.getProperty()).thenReturn(new FailingPropertyList(new java.util.ConcurrentModificationException("model changed")));
        // when / then: the method holds no lock and forwards the failure untouched
        final var thrown = assertThrows(java.util.ConcurrentModificationException.class, () -> fixture.getProperty());
        assertThat(thrown).hasMessage("model changed");
    }

    @Test
    void test_GetProperty_SupportsReadOnlySourceList() {
        // given: a non-mutable backing list
        final List<ConceptPropertyComponent> readOnly = Collections.unmodifiableList(new ArrayList<>(List.of(property1, property2)));
        when(wrapped.getProperty()).thenReturn(readOnly);
        final var wrappedProperty1 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty2 = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        when(cache.getAccessor(property2, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty2);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = fixture.getProperty();
        // then: only reading happens, so a read-only source is fine
        assertThat(result).hasSize(2).containsExactly(wrappedProperty1, wrappedProperty2);
    }

    @Test
    void test_GetProperty_PropagatesUnsupportedOperationExceptionFromHostileTraversal() {
        // given: a collection refusing to be traversed at all
        when(wrapped.getProperty()).thenReturn(new FailingPropertyList(new UnsupportedOperationException("no traversal")));
        // when / then: the traversal failure is forwarded without translation
        final var thrown = assertThrows(UnsupportedOperationException.class, () -> fixture.getProperty());
        assertThat(thrown).hasMessage("no traversal");
    }

    @Test
    void test_GetProperty_PropagatesCacheClosedFailure() {
        // given: a disposed cache
        when(wrapped.getProperty()).thenReturn(List.of(property1));
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenThrow(new IllegalStateException("cache closed"));
        // when / then: no silent fallback/instantiation path exists
        final var thrown = assertThrows(IllegalStateException.class, () -> fixture.getProperty());
        assertThat(thrown).hasMessage("cache closed");
    }

    @Test
    void test_GetProperty_IsReentrancySafe() {
        // given: a cache that re-enters getProperty() while resolving the outer element
        when(wrapped.getProperty()).thenReturn(List.of(property1));
        final var wrappedProperty = mock(IConceptPropertyComponentAccessor.class);
        final AtomicBoolean reentered = new AtomicBoolean(false);
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenAnswer(invocation -> {
            if (reentered.compareAndSet(false, true)) {
                final ImmutableList<IConceptPropertyComponentAccessor> inner = fixture.getProperty();
                assertThat(inner).hasSize(1);
            }
            return wrappedProperty;
        });
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = fixture.getProperty();
        // then: the outer invocation still completes with the full content
        assertThat(reentered.get()).isTrue();
        assertThat(result).containsExactly(wrappedProperty);
    }

    @Test
    void test_GetProperty_SharedCacheKeepsAccessorsIsolated() {
        // given: two accessors over different concepts sharing one cache
        final ConceptDefinitionComponent conceptA = mock(ConceptDefinitionComponent.class);
        final ConceptDefinitionComponent conceptB = mock(ConceptDefinitionComponent.class);
        when(conceptA.getProperty()).thenReturn(List.of(property1, property2));
        when(conceptB.getProperty()).thenReturn(List.of(property3));
        final var accessorA = new ConceptDefinitionComponentAccessorR4(cache, conceptA);
        final var accessorB = new ConceptDefinitionComponentAccessorR4(cache, conceptB);
        final var accA1 = mock(IConceptPropertyComponentAccessor.class);
        final var accA2 = mock(IConceptPropertyComponentAccessor.class);
        final var accB1 = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenReturn(accA1);
        when(cache.getAccessor(property2, IConceptPropertyComponentAccessor.class)).thenReturn(accA2);
        when(cache.getAccessor(property3, IConceptPropertyComponentAccessor.class)).thenReturn(accB1);
        // when: interleaved invocations
        final ImmutableList<IConceptPropertyComponentAccessor> resultA1 = accessorA.getProperty();
        final ImmutableList<IConceptPropertyComponentAccessor> resultB = accessorB.getProperty();
        final ImmutableList<IConceptPropertyComponentAccessor> resultA2 = accessorA.getProperty();
        // then: no cross-talk between the two lists
        assertThat(resultA1).containsExactly(accA1, accA2);
        assertThat(resultB).containsExactly(accB1);
        assertThat(resultA2).containsExactly(accA1, accA2);
    }

    @Test
    void test_GetProperty_HandlesLargePropertyCollection() {
        // given: 1000 property components
        final int size = 1000;
        final List<ConceptPropertyComponent> properties = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            properties.add(newProperty("code-" + i));
        }
        when(wrapped.getProperty()).thenReturn(properties);
        final var sharedAccessor = mock(IConceptPropertyComponentAccessor.class);
        for (ConceptPropertyComponent property : properties) {
            when(cache.getAccessor(property, IConceptPropertyComponentAccessor.class)).thenReturn(sharedAccessor);
        }
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = fixture.getProperty();
        // then: the linear mapping stays stable and exception-free
        assertThat(result).hasSize(size).containsOnly(sharedAccessor);
    }
}