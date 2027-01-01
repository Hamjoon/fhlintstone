import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.Spliterator;
import java.util.Spliterators;
import org.hl7.fhir.r5.model.ElementDefinition;
// import org.hl7.fhir.r5.model.TypeRefComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
// import static org.assertj.core.api.Assertions.assumeTrue;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR5_getType_Test {

    /**
     * Shared dependency (accessor cache / factory) used by the target class.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped model object.
     */
    private ElementDefinition wrapped;

    /**
     * The object under test.
     */
//     private ElementDefinitionAccessorR5 accessor;

//     private static final class GuardedIterator implements Iterator<TypeRefComponent> {

//         private final Iterator<TypeRefComponent> delegate;

        private final int deliverableElements;

        private int delivered;

//         private GuardedIterator(final Iterator<TypeRefComponent> delegate, final int deliverableElements) {
            this.delegate = delegate;
            this.deliverableElements = deliverableElements;
        }

        @Override
        public boolean hasNext() {
            return delegate.hasNext();
        }

//         @Override
//         public TypeRefComponent next() {
//             if ((++delivered) > deliverableElements) {
//                 throw new ConcurrentModificationException("type list modified while it was streamed");
//             }
//             return delegate.next();
//         }
    }

    /**
     * A read-only view onto a type-component list that simulates the fail-fast behaviour of
     * {@link ArrayList}: the iterator/spliterator raises a {@link ConcurrentModificationException}
     * after a configurable number of successfully delivered elements.
     */
//     private static final class FailFastTypeList extends AbstractList<TypeRefComponent> {

        private static final long serialVersionUID = 1L;

//         private final List<TypeRefComponent> delegate;

        private final int deliverableElements;

//         private FailFastTypeList(final List<TypeRefComponent> delegate, final int deliverableElements) {
            this.delegate = delegate;
            this.deliverableElements = deliverableElements;
        }

//         private static FailFastTypeList of(final List<TypeRefComponent> delegate, final int deliverableElements) {
//             return new FailFastTypeList(delegate, deliverableElements);
//         }

//         @Override
//         public TypeRefComponent get(final int index) {
//             return delegate.get(index);
//         }

        @Override
        public int size() {
            return delegate.size();
        }

//         @Override
//         public Iterator<TypeRefComponent> iterator() {
//             return new GuardedIterator(delegate.iterator(), deliverableElements);
//         }

//         @Override
//         public Spliterator<TypeRefComponent> spliterator() {
//             return Spliterators.spliterator(iterator(), size(), (Spliterator.ORDERED | Spliterator.SIZED) | Spliterator.SUBSIZED);
//         }

//         private static final class GuardedIterator implements Iterator<TypeRefComponent> {

//             private final Iterator<TypeRefComponent> delegate;

            private final int deliverableElements;

            private int delivered;

//             private GuardedIterator(final Iterator<TypeRefComponent> delegate, final int deliverableElements) {
                this.delegate = delegate;
                this.deliverableElements = deliverableElements;
            }

            @Override
            public boolean hasNext() {
                return delegate.hasNext();
            }

//             @Override
//             public TypeRefComponent next() {
//                 if ((++delivered) > deliverableElements) {
//                     throw new ConcurrentModificationException("type list modified while it was streamed");
//                 }
//                 return delegate.next();
//             }
        }
    }

//     private static final class GuardedIterator implements Iterator<TypeRefComponent> {

        private final Iterator<TypeRefComponent> delegate;

        private final int deliverableElements;

        private int delivered;

        private GuardedIterator(final Iterator<TypeRefComponent> delegate, final int deliverableElements) {
            this.delegate = delegate;
            this.deliverableElements = deliverableElements;
        }

        @Override
        public boolean hasNext() {
            return delegate.hasNext();
        }

        @Override
        public TypeRefComponent next() {
            if ((++delivered) > deliverableElements) {
                throw new ConcurrentModificationException("type list modified while it was streamed");
            }
            return delegate.next();
        }
    }

//     private static final class GuardedIterator implements Iterator<TypeRefComponent> {

        private final Iterator<TypeRefComponent> delegate;

        private final int deliverableElements;

        private int delivered;

        private GuardedIterator(final Iterator<TypeRefComponent> delegate, final int deliverableElements) {
            this.delegate = delegate;
            this.deliverableElements = deliverableElements;
        }

        @Override
        public boolean hasNext() {
            return delegate.hasNext();
        }

        @Override
        public TypeRefComponent next() {
            if ((++delivered) > deliverableElements) {
                throw new ConcurrentModificationException("type list modified while it was streamed");
            }
            return delegate.next();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is a collaborator of the target class and is mocked,
        // because it is only a factory for further accessors.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        wrapped = mock(ElementDefinition.class);
//         accessor = new ElementDefinitionAccessorR5(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // Remove every recorded interaction/stubbing so that no state leaks into
        // the next test case.
        reset(cache);
        wrapped = null;
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Creates the requested number of distinct (unstubbed) FHIR type components.
     */
//     private static List<TypeRefComponent> newTypeComponents(final int count) {
//         final var components = new ArrayList<TypeRefComponent>(count);
//         for (int i = 0; i < count; i++) {
//             components.add(mock(TypeRefComponent.class));
//         }
//         return components;
//     }

    /**
     * Creates the requested number of distinct accessor mocks.
     */
//     private static List<IElementTypeRefComponentAccessor> newTypeAccessors(final int count) {
//         final var accessors = new ArrayList<IElementTypeRefComponentAccessor>(count);
//         for (int i = 0; i < count; i++) {
//             accessors.add(mock(IElementTypeRefComponentAccessor.class));
//         }
//         return accessors;
//     }

    /**
     * Stubs the cache so that every component resolves to the matching accessor of the given list.
     */
//     private static void stubCacheFor(final List<TypeRefComponent> components, final List<IElementTypeRefComponentAccessor> accessors) {
//         for (int i = 0; i < components.size(); i++) {
//             when(cache.getAccessor(components.get(i), IElementTypeRefComponentAccessor.class)).thenReturn(accessors.get(i));
//         }
//     }

    /**
     * Replaces a private (possibly {@code final}) instance field of the given type somewhere in the
     * class hierarchy of {@code target}. Used to simulate unwired collaborators (null model / null
     * cache) without touching private members directly from the test logic.
     *
     * @return {@code true} if the field could be located and written, {@code false} otherwise.
     */
    private static boolean replaceField(final Object target, final Class<?> fieldType, final Object newValue) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || (!fieldType.isAssignableFrom(field.getType()))) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(target, newValue);
                    return true;
                } catch (ReflectiveOperationException | RuntimeException ex) {
                    return false;
                }
            }
        }
        return false;
    }

    @Test
    @DisplayName("getType() returns an empty list if the wrapped ElementDefinition has no type components")
    void test_GetType_WithoutValue() {
        when(wrapped.getType()).thenReturn(List.of());
        final var result = accessor.getType();
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getType() returns an empty list if the wrapped ElementDefinition provides an empty list")
    void test_GetType_EmptyList() {
        when(wrapped.getType()).thenReturn(List.of());
        final var result = accessor.getType();
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        verify(wrapped, times(1)).getType();
    }

//     @Test
//     @DisplayName("getType() maps every type component onto its accessor preserving the order")
//     void test_GetType_ListWithContent() {
//         final var value1 = mock(TypeRefComponent.class);
//         final var value2 = mock(TypeRefComponent.class);
//         final var value3 = mock(TypeRefComponent.class);
//         when(wrapped.getType()).thenReturn(List.of(value1, value2, value3));
//         final var wrappedValue1 = mock(IElementTypeRefComponentAccessor.class);
//         final var wrappedValue2 = mock(IElementTypeRefComponentAccessor.class);
//         final var wrappedValue3 = mock(IElementTypeRefComponentAccessor.class);
//         when(cache.getAccessor(value1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedValue1);
//         when(cache.getAccessor(value2, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedValue2);
//         when(cache.getAccessor(value3, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedValue3);
//         final var result = accessor.getType();
//         assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
//         verify(cache).getAccessor(value1, IElementTypeRefComponentAccessor.class);
//         verify(cache).getAccessor(value2, IElementTypeRefComponentAccessor.class);
//         verify(cache).getAccessor(value3, IElementTypeRefComponentAccessor.class);
//     }

//     @Test
//     @DisplayName("getType() returns a single accessor if only one type component exists")
//     void test_GetType_SingleEntry() {
//         final var value = mock(TypeRefComponent.class);
//         when(wrapped.getType()).thenReturn(List.of(value));
//         final var wrappedValue = mock(IElementTypeRefComponentAccessor.class);
//         when(cache.getAccessor(value, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedValue);
//         final var result = accessor.getType();
//         assertThat(result).hasSize(1);
//         assertThat(result).containsExactly(wrappedValue);
//     }

//     @Test
//     @DisplayName("getType() always returns an immutable list")
//     void test_GetType_IsImmutable() {
//         final var value = mock(TypeRefComponent.class);
//         when(wrapped.getType()).thenReturn(List.of(value));
//         final var wrappedValue = mock(IElementTypeRefComponentAccessor.class);
//         when(cache.getAccessor(value, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedValue);
//         final ImmutableList<IElementTypeRefComponentAccessor> result = accessor.getType();
//         assertThat(result).isInstanceOf(ImmutableList.class);
//         assertThatThrownBy(() -> result.add(mock(IElementTypeRefComponentAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
//     }

//     @ParameterizedTest(name = "[{index}] {0} type components")
//     @ValueSource(ints = { 2, 3 })
//     @DisplayName("getType() preserves the source order and looks up the cache exactly once per component")
//     void test_GetType_MultipleComponents_PreserveOrderAndLookupCount(final int componentCount) {
//         // Arrange: 'componentCount' distinct components plus the accessors expected for them.
//         final var components = newTypeComponents(componentCount);
//         final var accessors = newTypeAccessors(componentCount);
//         when(wrapped.getType()).thenReturn(components);
//         stubCacheFor(components, accessors);
//         // Act
//         final var result = accessor.getType();
//         // Assert: positional, one-to-one mapping without filtering or reordering.
//         assertThat(result).hasSize(componentCount);
//         assertThat(result).containsExactlyElementsOf(accessors);
//         verify(cache, times(componentCount)).getAccessor(any(), eq(IElementTypeRefComponentAccessor.class));
//         verifyNoMoreInteractions(cache);
//     }

//     @Test
//     @DisplayName("getType() keeps structurally identical components instead of de-duplicating them")
//     void test_GetType_StructurallyIdenticalComponents_AreNotDeDuplicated() {
//         // Two different component instances carrying the very same code ('code').
//         final var first = mock(TypeRefComponent.class);
//         final var second = mock(TypeRefComponent.class);
//         when(first.getCode()).thenReturn("code");
//         when(second.getCode()).thenReturn("code");
//         when(wrapped.getType()).thenReturn(List.of(first, second));
//         final var firstAccessor = mock(IElementTypeRefComponentAccessor.class);
//         final var secondAccessor = mock(IElementTypeRefComponentAccessor.class);
//         when(cache.getAccessor(first, IElementTypeRefComponentAccessor.class)).thenReturn(firstAccessor);
//         when(cache.getAccessor(second, IElementTypeRefComponentAccessor.class)).thenReturn(secondAccessor);
//         final var result = accessor.getType();
//         // Documents the structural identity of the source components (consumes the stubs above).
//         assertThat(first.getCode()).isEqualTo(second.getCode());
//         assertThat(result).hasSize(2);
//         assertThat(result).containsExactly(firstAccessor, secondAccessor);
//         verify(cache).getAccessor(first, IElementTypeRefComponentAccessor.class);
//         verify(cache).getAccessor(second, IElementTypeRefComponentAccessor.class);
//     }

//     @Test
//     @DisplayName("getType() maps the very same component instance twice without identity filtering")
//     void test_GetType_IdenticalComponentInstanceTwice_IsMappedTwice() {
//         final var shared = mock(TypeRefComponent.class);
//         when(wrapped.getType()).thenReturn(List.of(shared, shared));
//         final var resolved = mock(IElementTypeRefComponentAccessor.class);
//         when(cache.getAccessor(shared, IElementTypeRefComponentAccessor.class)).thenReturn(resolved);
//         final var result = accessor.getType();
//         assertThat(result).hasSize(2);
//         assertThat(result).containsExactly(resolved, resolved);
//         verify(cache, times(2)).getAccessor(same(shared), eq(IElementTypeRefComponentAccessor.class));
//     }

//     @Test
//     @DisplayName("getType() rejects every mutation attempt and returns a stable result on repeated calls")
//     void test_GetType_ResultRejectsEveryMutationAttemptAndIsStable() {
//         final var component = mock(TypeRefComponent.class);
//         when(wrapped.getType()).thenReturn(List.of(component));
//         final var resolved = mock(IElementTypeRefComponentAccessor.class);
//         when(cache.getAccessor(component, IElementTypeRefComponentAccessor.class)).thenReturn(resolved);
//         final ImmutableList<IElementTypeRefComponentAccessor> result = accessor.getType();
//         final var other = mock(IElementTypeRefComponentAccessor.class);
//         assertThatThrownBy(() -> result.add(other)).isInstanceOf(UnsupportedOperationException.class);
//         assertThatThrownBy(() -> result.remove(resolved)).isInstanceOf(UnsupportedOperationException.class);
//         assertThatThrownBy(() -> result.set(0, other)).isInstanceOf(UnsupportedOperationException.class);
//         // The collector copies eagerly, therefore repeated calls yield equal lists.
//         assertThat(((Object) (accessor.getType()))).isEqualTo(result);
//         assertThat(((Object) (accessor.getType()))).hasSameHashCodeAs(result);
//     }

//     @Test
//     @DisplayName("getType() reads the wrapped model lazily on every invocation")
//     void test_GetType_ReflectsLiveAdditionOfComponents() {
//         // Arrange: a mutable backing list is handed to the mocked model.
//         final var first = mock(TypeRefComponent.class);
//         final var second = mock(TypeRefComponent.class);
//         final var modelTypes = new ArrayList<TypeRefComponent>();
//         modelTypes.add(first);
//         when(wrapped.getType()).thenReturn(modelTypes);
//         final var firstAccessor = mock(IElementTypeRefComponentAccessor.class);
//         final var secondAccessor = mock(IElementTypeRefComponentAccessor.class);
//         when(cache.getAccessor(first, IElementTypeRefComponentAccessor.class)).thenReturn(firstAccessor);
//         when(cache.getAccessor(second, IElementTypeRefComponentAccessor.class)).thenReturn(secondAccessor);
//         // Act: first call sees a single component ...
//         assertThat(accessor.getType()).containsExactly(firstAccessor);
//         // ... the model is mutated afterwards ...
//         modelTypes.add(second);
//         // ... and the second call reflects the new state (appended last).
//         assertThat(accessor.getType()).containsExactly(firstAccessor, secondAccessor);
//         verify(cache, times(2)).getAccessor(first, IElementTypeRefComponentAccessor.class);
//         verify(cache).getAccessor(second, IElementTypeRefComponentAccessor.class);
//     }

//     @Test
//     @DisplayName("getType() returns an empty list after all type components were removed")
//     void test_GetType_ReturnsEmptyListAfterAllComponentsAreRemoved() {
//         final var component = mock(TypeRefComponent.class);
//         final var modelTypes = new ArrayList<TypeRefComponent>(List.of(component));
//         when(wrapped.getType()).thenReturn(modelTypes);
//         final var resolved = mock(IElementTypeRefComponentAccessor.class);
//         when(cache.getAccessor(component, IElementTypeRefComponentAccessor.class)).thenReturn(resolved);
//         assertThat(accessor.getType()).containsExactly(resolved);
//         modelTypes.clear();
//         assertThat(accessor.getType()).isNotNull().isEmpty();
//         verify(cache, times(1)).getAccessor(component, IElementTypeRefComponentAccessor.class);
//     }

//     @Test
//     @DisplayName("getType() returns a detached snapshot that is unaffected by later model changes")
//     void test_GetType_PreviouslyReturnedResultIsADetachedSnapshot() {
//         final var first = mock(TypeRefComponent.class);
//         final var second = mock(TypeRefComponent.class);
//         final var modelTypes = new ArrayList<TypeRefComponent>(List.of(first));
//         when(wrapped.getType()).thenReturn(modelTypes);
//         final var firstAccessor = mock(IElementTypeRefComponentAccessor.class);
//         final var secondAccessor = mock(IElementTypeRefComponentAccessor.class);
//         when(cache.getAccessor(first, IElementTypeRefComponentAccessor.class)).thenReturn(firstAccessor);
//         when(cache.getAccessor(second, IElementTypeRefComponentAccessor.class)).thenReturn(secondAccessor);
//         final var snapshot = accessor.getType();
//         assertThat(snapshot).hasSize(1);
//         modelTypes.add(second);
//         // old snapshot stays intact
//         assertThat(snapshot).containsExactly(firstAccessor);
//         assertThat(accessor.getType()).containsExactly(firstAccessor, secondAccessor);
//     }

//     @Test
//     @DisplayName("getType() passes the exact component instance and the requested accessor interface to the cache")
//     void test_GetType_PassesExactComponentInstanceAndRequestedInterface() {
//         final var component = mock(TypeRefComponent.class);
//         when(wrapped.getType()).thenReturn(List.of(component));
//         final var resolved = mock(IElementTypeRefComponentAccessor.class);
//         when(cache.getAccessor(component, IElementTypeRefComponentAccessor.class)).thenReturn(resolved);
//         final var result = accessor.getType();
//         assertThat(result).containsExactly(resolved);
//         // The concrete instance (not a copy, an index or a code string) is forwarded ...
//         verify(cache).getAccessor(same(component), eq(IElementTypeRefComponentAccessor.class));
//         // ... and nothing else is requested from the cache.
//         verifyNoMoreInteractions(cache);
//     }

//     @Test
//     @DisplayName("getType() maps every component regardless of its content (null code included)")
//     void test_GetType_MapsComponentsRegardlessOfTheirContent() {
//         // code == null (nothing stubbed)
//         final var uncoded = mock(TypeRefComponent.class);
//         final var coded = mock(TypeRefComponent.class);
//         when(coded.getCode()).thenReturn("string");
//         when(wrapped.getType()).thenReturn(List.of(uncoded, coded));
//         final var uncodedAccessor = mock(IElementTypeRefComponentAccessor.class);
//         final var codedAccessor = mock(IElementTypeRefComponentAccessor.class);
//         when(cache.getAccessor(uncoded, IElementTypeRefComponentAccessor.class)).thenReturn(uncodedAccessor);
//         when(cache.getAccessor(coded, IElementTypeRefComponentAccessor.class)).thenReturn(codedAccessor);
//         final var result = accessor.getType();
//         assertThat(uncoded.getCode()).isNull();
//         assertThat(coded.getCode()).isEqualTo("string");
//         assertThat(result).hasSize(2);
//         assertThat(result).containsExactly(uncodedAccessor, codedAccessor);
//     }

//     @Test
//     @DisplayName("getType() is side-effect free with respect to sibling accessors")
//     void test_GetType_DoesNotInteractWithSiblingAccessors() {
//         final var component = mock(TypeRefComponent.class);
//         when(wrapped.getType()).thenReturn(List.of(component));
//         when(cache.getAccessor(component, IElementTypeRefComponentAccessor.class)).thenReturn(mock(IElementTypeRefComponentAccessor.class));
//         accessor.getType();
//         // Only the type collection of the model is read ...
//         verify(wrapped, times(1)).getType();
//         verifyNoMoreInteractions(wrapped);
//         // ... and only the type-component lookups hit the cache.
//         verify(cache, times(1)).getAccessor(any(), eq(IElementTypeRefComponentAccessor.class));
//         verifyNoMoreInteractions(cache);
//     }

    @Test
    @DisplayName("getType() throws a NullPointerException when the wrapped ElementDefinition is absent")
    void test_GetType_NullWrappedModel_ThrowsNullPointerException() {
        assumeTrue(replaceField(accessor, ElementDefinition.class, null), "the wrapped model reference is not reachable by reflection");
        assertThatThrownBy(() -> accessor.getType()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getType() throws a NullPointerException when the model reports a null type collection")
    void test_GetType_NullTypeCollection_ThrowsNullPointerExceptionBeforeCacheLookup() {
        when(wrapped.getType()).thenReturn(null);
        final var thrown = catchThrowable(() -> accessor.getType());
        assertThat(thrown).isInstanceOf(NullPointerException.class);
        // The failure happens while the stream is created, i.e. before any cache interaction.
        assertThat(Arrays.stream(thrown.getStackTrace())).anyMatch(frame -> frame.getClassName().endsWith("ElementDefinitionAccessorR5") && "getType".equals(frame.getMethodName()));
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getType() dereferences the type collection before the accessor cache (deterministic root cause)")
    void test_GetType_NullTypeCollectionAndNullCacheReference_FailsAtStreamCreation() {
        when(wrapped.getType()).thenReturn(null);
        assumeTrue(replaceField(accessor, IAccessorCache.class, null), "the inherited accessor-cache reference is not reachable by reflection");
        assertThatThrownBy(() -> accessor.getType()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getType() fails with a NullPointerException when the cache supplies a null accessor")
    void test_GetType_CacheReturnsNull_ThrowsNullPointerException() {
        final var component = mock(TypeRefComponent.class);
        when(wrapped.getType()).thenReturn(List.of(component));
        when(cache.getAccessor(component, IElementTypeRefComponentAccessor.class)).thenReturn(null);
        // Guava's ImmutableList collector rejects null elements - no list with a null hole is returned.
        assertThatThrownBy(() -> accessor.getType()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getType() discards intermediate results when the cache supplies a null accessor")
    void test_GetType_CacheReturnsNullForSecondComponent_NoPartialListEscapes() {
        final var components = newTypeComponents(2);
        when(wrapped.getType()).thenReturn(components);
        when(cache.getAccessor(components.get(0), IElementTypeRefComponentAccessor.class)).thenReturn(mock(IElementTypeRefComponentAccessor.class));
        when(cache.getAccessor(components.get(1), IElementTypeRefComponentAccessor.class)).thenReturn(null);
        assertThatThrownBy(() -> accessor.getType()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getType() does not throw for an empty collection even if the cache would return null")
    void test_GetType_EmptyCollectionWithNullReturningCache_DoesNotThrow() {
        when(wrapped.getType()).thenReturn(List.of());
        // The mapping lambda is never executed, hence the null-accessor defect stays latent.
        assertThat(accessor.getType()).isNotNull().isEmpty();
        verifyNoInteractions(cache);
    }

    @ParameterizedTest(name = "type components = {0}")
    @ValueSource(ints = { 0, 1, 3 })
    @DisplayName("getType() with a missing accessor-cache reference fails lazily on the first component")
    void test_GetType_NullCacheReference_FailsLazily(final int componentCount) {
        assumeTrue(replaceField(accessor, IAccessorCache.class, null), "the inherited accessor-cache reference is not reachable by reflection");
        final var components = newTypeComponents(componentCount);
        when(wrapped.getType()).thenReturn(components);
        if (components.isEmpty()) {
            // Stream.map is lazy: without components the null cache is never dereferenced.
            assertThat(accessor.getType()).isNotNull().isEmpty();
            verifyNoInteractions(cache);
        } else {
            assertThatThrownBy(() -> accessor.getType()).isInstanceOf(NullPointerException.class);
        }
    }

    @Test
    @DisplayName("getType() throws a ClassCastException when the cache returns a foreign object")
    void test_GetType_CacheReturnsForeignObject_ThrowsClassCastException() {
        final var component = mock(TypeRefComponent.class);
        when(wrapped.getType()).thenReturn(List.of(component));
        doReturn("not-an-accessor").when(cache).getAccessor(component, IElementTypeRefComponentAccessor.class);
        assertThatThrownBy(() -> accessor.getType()).isInstanceOf(ClassCastException.class);
    }

    @Test
    @DisplayName("getType() throws a ClassCastException when the cache returns a sibling accessor interface")
    void test_GetType_CacheReturnsSiblingAccessor_ThrowsClassCastException() {
        final var component = mock(TypeRefComponent.class);
        when(wrapped.getType()).thenReturn(List.of(component));
        doReturn(mock(IElementDefinitionBindingComponentAccessor.class)).when(cache).getAccessor(component, IElementTypeRefComponentAccessor.class);
        assertThatThrownBy(() -> accessor.getType()).isInstanceOf(ClassCastException.class);
    }

    @Test
    @DisplayName("getType() forwards a null component to the cache and propagates its rejection")
    void test_GetType_NullComponentRejectedByCache_PropagatesException() {
        final var valid = mock(TypeRefComponent.class);
        final var components = new ArrayList<TypeRefComponent>(Arrays.<TypeRefComponent>asList(null, valid));
        when(wrapped.getType()).thenReturn(components);
        doThrow(new IllegalArgumentException("component must not be null")).when(cache).getAccessor(isNull(), eq(IElementTypeRefComponentAccessor.class));
        when(cache.getAccessor(valid, IElementTypeRefComponentAccessor.class)).thenReturn(mock(IElementTypeRefComponentAccessor.class));
        assertThatThrownBy(() -> accessor.getType()).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("component must not be null");
    }

    @Test
    @DisplayName("getType() propagates an UnsupportedOperationException raised for an unsupported component")
    void test_GetType_UnsupportedComponent_PropagatesUnsupportedOperationException() {
        final var component = mock(TypeRefComponent.class);
        when(wrapped.getType()).thenReturn(List.of(component));
        doThrow(new UnsupportedOperationException("unsupported component type")).when(cache).getAccessor(component, IElementTypeRefComponentAccessor.class);
        assertThatThrownBy(() -> accessor.getType()).isInstanceOf(UnsupportedOperationException.class).hasMessage("unsupported component type");
    }

    @Test
    @DisplayName("getType() neither filters nor normalises a null component tolerated by the cache")
    void test_GetType_NullComponentToleratedByCache_IsNotFiltered() {
        final var valid = mock(TypeRefComponent.class);
        final var components = new ArrayList<TypeRefComponent>(Arrays.<TypeRefComponent>asList(null, valid));
        when(wrapped.getType()).thenReturn(components);
        final var nullComponentAccessor = mock(IElementTypeRefComponentAccessor.class);
        final var validAccessor = mock(IElementTypeRefComponentAccessor.class);
        when(cache.getAccessor(isNull(), eq(IElementTypeRefComponentAccessor.class))).thenReturn(nullComponentAccessor);
        when(cache.getAccessor(valid, IElementTypeRefComponentAccessor.class)).thenReturn(validAccessor);
        final var result = accessor.getType();
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(nullComponentAccessor, validAccessor);
    }

    @Test
    @DisplayName("getType() propagates a ConcurrentModificationException instead of a truncated list")
    void test_GetType_ConcurrentModificationDuringStreaming_ThrowsConcurrentModificationException() {
        final var components = newTypeComponents(3);
        when(wrapped.getType()).thenReturn(FailFastTypeList.of(components, 1));
        when(cache.getAccessor(components.get(0), IElementTypeRefComponentAccessor.class)).thenReturn(mock(IElementTypeRefComponentAccessor.class));
        assertThatThrownBy(() -> accessor.getType()).isInstanceOf(ConcurrentModificationException.class);
        verify(cache, times(1)).getAccessor(any(), eq(IElementTypeRefComponentAccessor.class));
    }

    @Test
    @DisplayName("getType() never silently returns a shorter-than-expected list on fail-fast iterators")
    void test_GetType_FailFastIterator_NeverReturnsATruncatedList() {
        final var components = newTypeComponents(3);
        when(wrapped.getType()).thenReturn(FailFastTypeList.of(components, 0));
        assertThatThrownBy(() -> accessor.getType()).isInstanceOf(RuntimeException.class);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getType() propagates an IllegalStateException raised by the model unchanged")
    void test_GetType_ModelGetterThrowsIllegalState_PropagatesUnchanged() {
        final var expected = new IllegalStateException("model corrupted");
        when(wrapped.getType()).thenThrow(expected);
        assertThatThrownBy(() -> accessor.getType()).isSameAs(expected);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getType() propagates a NullPointerException raised by the model getter verbatim")
    void test_GetType_ModelGetterThrowsNullPointer_Propagates() {
        when(wrapped.getType()).thenThrow(new NullPointerException("missing type collection"));
        assertThatThrownBy(() -> accessor.getType()).isInstanceOf(NullPointerException.class).hasMessageContaining("missing type collection");
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getType() remains usable after an invocation failed due to a missing type collection")
    void test_GetType_RecoversAfterNullTypeCollectionFailure() {
        // First invocation fails ...
        when(wrapped.getType()).thenReturn(null);
        assertThatThrownBy(() -> accessor.getType()).isInstanceOf(NullPointerException.class);
        // ... the wiring is repaired ...
        final var component = mock(TypeRefComponent.class);
        when(wrapped.getType()).thenReturn(List.of(component));
        final var resolved = mock(IElementTypeRefComponentAccessor.class);
        when(cache.getAccessor(component, IElementTypeRefComponentAccessor.class)).thenReturn(resolved);
        // ... and the retry succeeds without memoised broken state.
        assertThat(accessor.getType()).containsExactly(resolved);
        verify(cache, times(1)).getAccessor(component, IElementTypeRefComponentAccessor.class);
    }

    @Test
    @DisplayName("getType() leaves the wrapped model untouched on failure and succeeds after repairing the cache")
    void test_GetType_FailedInvocationLeavesModelUntouchedAndRetrySucceeds() {
        final var components = newTypeComponents(2);
        final var untouched = new ArrayList<TypeRefComponent>(components);
        when(wrapped.getType()).thenReturn(components);
        final var firstAccessor = mock(IElementTypeRefComponentAccessor.class);
        final var secondAccessor = mock(IElementTypeRefComponentAccessor.class);
        when(cache.getAccessor(components.get(0), IElementTypeRefComponentAccessor.class)).thenReturn(firstAccessor);
        doThrow(new IllegalStateException("cache unavailable")).when(cache).getAccessor(components.get(1), IElementTypeRefComponentAccessor.class);
        assertThatThrownBy(() -> accessor.getType()).isInstanceOf(IllegalStateException.class);
        // Side-effect freedom: the FHIR model is unmodified by the aborted stream.
        assertThat(components).containsExactlyElementsOf(untouched);
        // Repair the cache and retry.
        doReturn(secondAccessor).when(cache).getAccessor(components.get(1), IElementTypeRefComponentAccessor.class);
        assertThat(accessor.getType()).containsExactly(firstAccessor, secondAccessor);
    }

    @Test
    @DisplayName("getType() returns a non-null Guava ImmutableList instance")
    void test_GetType_ReturnsGuavaImmutableListInstance() {
        final var component = mock(TypeRefComponent.class);
        when(wrapped.getType()).thenReturn(List.of(component));
        when(cache.getAccessor(component, IElementTypeRefComponentAccessor.class)).thenReturn(mock(IElementTypeRefComponentAccessor.class));
        final ImmutableList<IElementTypeRefComponentAccessor> result = accessor.getType();
        assertThat(result).isNotNull();
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThat(result).isInstanceOf(List.class);
    }

    @Test
    @DisplayName("getType() returns equal lists on repeated invocations with a stable cache")
    void test_GetType_RepeatedInvocationsReturnEqualLists() {
        final var components = newTypeComponents(2);
        final var accessors = newTypeAccessors(2);
        when(wrapped.getType()).thenReturn(components);
        stubCacheFor(components, accessors);
        final var first = accessor.getType();
        final var second = accessor.getType();
        assertThat(first).isEqualTo(second);
        assertThat(first).hasSameSizeAs(second);
        assertThat(first).containsExactlyElementsOf(accessors);
    }

    @Test
    @DisplayName("getType() forwards freshly created cache instances without memoising them")
    void test_GetType_ForwardsFreshCacheInstancesWithoutMemoization() {
        final var component = mock(TypeRefComponent.class);
        when(wrapped.getType()).thenReturn(List.of(component));
        when(cache.getAccessor(component, IElementTypeRefComponentAccessor.class)).thenAnswer(invocation -> mock(IElementTypeRefComponentAccessor.class));
        final var first = accessor.getType();
        final var second = accessor.getType();
        assertThat(first).hasSize(1);
        assertThat(second).hasSize(1);
        assertThat(first.get(0)).isNotSameAs(second.get(0));
        assertThat(first).isNotEqualTo(second);
        verify(cache, times(2)).getAccessor(component, IElementTypeRefComponentAccessor.class);
    }

    @Test
    @DisplayName("getType() scales to 100 type components without truncation or reordering")
    void test_GetType_HundredComponents_OneToOneMappingInOrder() {
        final var components = newTypeComponents(100);
        when(wrapped.getType()).thenReturn(components);
        when(cache.getAccessor(any(), eq(IElementTypeRefComponentAccessor.class))).thenAnswer(invocation -> mock(IElementTypeRefComponentAccessor.class));
        final var result = accessor.getType();
        assertThat(result).hasSize(100);
        assertThat(result).doesNotContainNull();
        verify(cache, times(100)).getAccessor(any(), eq(IElementTypeRefComponentAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    @Test
    @DisplayName("getType() discovers a single component added programmatically to the model list")
    void test_GetType_MinimalNonEmptyBoundary_DiscoveredThroughMutableList() {
        final var components = new ArrayList<TypeRefComponent>();
        components.add(mock(TypeRefComponent.class));
        when(wrapped.getType()).thenReturn(components);
        final var resolved = mock(IElementTypeRefComponentAccessor.class);
        when(cache.getAccessor(components.get(0), IElementTypeRefComponentAccessor.class)).thenReturn(resolved);
        final var result = accessor.getType();
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(resolved);
        verify(cache, times(1)).getAccessor(any(), eq(IElementTypeRefComponentAccessor.class));
    }
}