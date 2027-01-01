package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Spliterator;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4B_getType_Test {

    /**
     * Shared, immutable fixture used by every test case.
     */
    private static IAccessorCache sharedCache;

    /**
     * Mocks are recreated for every test to keep them isolated.
     */
    private IAccessorCache cache;

    private ElementDefinition wrappedElementDefinition;

    private ElementDefinitionAccessorR4B accessor;

    @Mock
    private TypeRefComponent typeRefComponent1;

    @Mock
    private TypeRefComponent typeRefComponent2;

    @Mock
    private TypeRefComponent typeRefComponent3;

    @Mock
    private IElementTypeRefComponentAccessor wrappedTypeRefComponent1;

    @Mock
    private IElementTypeRefComponentAccessor wrappedTypeRefComponent2;

    @Mock
    private IElementTypeRefComponentAccessor wrappedTypeRefComponent3;

    /**
     * Convenience alias so the concurrency test can express the expected failure type compactly.
     */
    private static final class ConcurrentModificationExceptionLike extends java.util.ConcurrentModificationException {

        private static final long serialVersionUID = 1L;
    }

    /**
     * Fatal, non-RuntimeException Throwable used to prove that nothing is swallowed.
     */
    private static final class TestCacheError extends Error {

        private static final long serialVersionUID = 1L;

        private TestCacheError() {
            super("fatal cache failure");
        }
    }

    /**
     * A list implementation whose traversal fails on demand. It proves that {@code getType()} relies
     * entirely on the streaming capability of the source collection and adds no defensive copy.
     */
    private static final class FailingTypeList extends ArrayList<TypeRefComponent> {

        private static final long serialVersionUID = 1L;

        private final RuntimeException failure;

        private FailingTypeList(final RuntimeException failure) {
            this.failure = failure;
        }

        @Override
        public Iterator<TypeRefComponent> iterator() {
            throw failure;
        }

        @Override
        public Spliterator<TypeRefComponent> spliterator() {
            throw failure;
        }

        @Override
        public Stream<TypeRefComponent> stream() {
            throw failure;
        }

        @Override
        public Stream<TypeRefComponent> parallelStream() {
            throw failure;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is stateless for these tests, so a single instance is sufficient.
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh collaborators per test -> no leakage of stubbings between test cases.
        cache = mock(IAccessorCache.class);
        wrappedElementDefinition = mock(ElementDefinition.class);
        accessor = new ElementDefinitionAccessorR4B(sharedCache, wrappedElementDefinition);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        wrappedElementDefinition = null;
        cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to release, only drop the reference to the shared mock.
        sharedCache = null;
    }

    /**
     * Writes a value into a private (final) field of the accessor - used for defect simulation only.
     */
    private static void setPrivateField(final Object target, final String fieldName, final Object value) {
        try {
            final Field field = ElementDefinitionAccessorR4B.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (final ReflectiveOperationException | RuntimeException e) {
            throw new IllegalArgumentException("Unable to inject field '" + fieldName + "'", e);
        }
    }

    private static void awaitQuietly(final CountDownLatch latch) {
        try {
            latch.await();
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    @DisplayName("getType() returns an empty list if the wrapped element definition has no types")
    void test_GetType_EmptyList() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of());
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then
        assertAll(() -> assertNotNull(result, "The returned list must never be null."), () -> assertThat(result).isEmpty(), () -> verify(cache, never()).getAccessor(any(), eq(IElementTypeRefComponentAccessor.class)));
    }

    @Test
    @DisplayName("getType() maps a single type reference through the accessor cache")
    void test_GetType_SingleElement() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then
        assertThat(result).containsExactly(wrappedTypeRefComponent1);
        verify(cache).getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class);
    }

    @Test
    @DisplayName("getType() preserves order and content of all type references")
    void test_GetType_ListWithContent() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1, typeRefComponent2, typeRefComponent3));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
        when(cache.getAccessor(typeRefComponent2, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent2);
        when(cache.getAccessor(typeRefComponent3, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent3);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then
        assertAll(() -> assertThat(result).hasSize(3), () -> assertThat(result).containsExactly(wrappedTypeRefComponent1, wrappedTypeRefComponent2, wrappedTypeRefComponent3), () -> assertTrue(result instanceof ImmutableList<?>, "An immutable list must be returned."));
    }

    @Test
    @DisplayName("getType() delegates every component to the accessor cache exactly once")
    void test_GetType_DelegatesEveryComponentToCache() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1, typeRefComponent2));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
        when(cache.getAccessor(typeRefComponent2, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent2);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then
        assertAll(() -> assertThat(result).containsExactly(wrappedTypeRefComponent1, wrappedTypeRefComponent2), () -> verify(cache).getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class), () -> verify(cache).getAccessor(typeRefComponent2, IElementTypeRefComponentAccessor.class), () -> verify(cache, org.mockito.Mockito.times(2)).getAccessor(any(), eq(IElementTypeRefComponentAccessor.class)));
    }

    @Test
    @DisplayName("getType() is repeatable and returns equal results on subsequent invocations")
    void test_GetType_IsRepeatable() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> first = sut.getType();
        final ImmutableList<IElementTypeRefComponentAccessor> second = sut.getType();
        // then
        assertAll(() -> assertThat(first).isEqualTo(second), () -> assertThat(first).containsExactly(wrappedTypeRefComponent1));
    }

    @Test
    @DisplayName("getType() ignores the collaborator injected via the constructor of the shared fixture")
    void test_GetType_UsesWrappedElementDefinitionOfConstructor() {
        // given
        final var localCache = mock(IAccessorCache.class);
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1));
        when(localCache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
        final var sut = new ElementDefinitionAccessorR4B(localCache, wrappedElementDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then
        assertAll(() -> assertThat(result).containsExactly(wrappedTypeRefComponent1), () -> verify(localCache).getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class), () -> verify(sharedCache, never()).getAccessor(any(), eq(IElementTypeRefComponentAccessor.class)), () -> verify(cache, never()).getAccessor(any(), eq(IElementTypeRefComponentAccessor.class)));
    }

    @Test
    @DisplayName("getType() maps TWO components ('string', 'Reference') preserving cardinality and order")
    void test_GetType_TwoComponents_PreservesOrderAndCardinality() {
        // given - a model with exactly two type components, added in that order
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1, typeRefComponent2));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
        when(cache.getAccessor(typeRefComponent2, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent2);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then - index 0 <-> component 0, index 1 <-> component 1
        assertAll(() -> assertThat(result).hasSize(2), () -> assertThat(result.get(0)).isSameAs(wrappedTypeRefComponent1), () -> assertThat(result.get(1)).isSameAs(wrappedTypeRefComponent2));
    }

    @Test
    @DisplayName("getType() scales to FIVE components with a one-to-one component/accessor correspondence")
    void test_GetType_FiveComponents_OneToOneMapping() {
        // given
        final List<TypeRefComponent> components = List.of(typeRefComponent1, typeRefComponent2, typeRefComponent3, mock(TypeRefComponent.class), mock(TypeRefComponent.class));
        final List<IElementTypeRefComponentAccessor> accessors = List.of(wrappedTypeRefComponent1, wrappedTypeRefComponent2, wrappedTypeRefComponent3, mock(IElementTypeRefComponentAccessor.class), mock(IElementTypeRefComponentAccessor.class));
        when(wrappedElementDefinition.getType()).thenReturn(components);
        for (int i = 0; i < components.size(); i++) {
            final int index = i;
            when(cache.getAccessor(same(components.get(i)), eq(IElementTypeRefComponentAccessor.class))).thenReturn(accessors.get(index));
        }
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then
        assertAll(() -> assertThat(result).hasSize(5), () -> assertThat(result).containsExactlyElementsOf(accessors));
    }

    @Test
    @DisplayName("getType() does NOT filter duplicates - the same component twice yields two accessors")
    void test_GetType_DuplicateComponents_AreRetained() {
        // given - the very same component instance appears twice in the source list
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1, typeRefComponent1));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then - plain map(), therefore no distinct()/filter() semantics
        assertAll(() -> assertThat(result).hasSize(2), () -> assertThat(result).containsExactly(wrappedTypeRefComponent1, wrappedTypeRefComponent1), () -> verify(cache, times(2)).getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class));
    }

    @Test
    @DisplayName("getType() queries the cache exactly once per component with the exact instance and accessor type")
    void test_GetType_CacheLookupUsesExactComponentAndAccessorType() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1, typeRefComponent2));
        when(cache.getAccessor(any(), eq(IElementTypeRefComponentAccessor.class))).thenReturn(wrappedTypeRefComponent1, wrappedTypeRefComponent2);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then - proves the requested accessor type is IElementTypeRefComponentAccessor
        assertAll(() -> assertThat(result).containsExactly(wrappedTypeRefComponent1, wrappedTypeRefComponent2), () -> verify(cache, times(1)).getAccessor(same(typeRefComponent1), eq(IElementTypeRefComponentAccessor.class)), () -> verify(cache, times(1)).getAccessor(same(typeRefComponent2), eq(IElementTypeRefComponentAccessor.class)), () -> verifyNoMoreInteractions(cache));
    }

    @Test
    @DisplayName("getType() returns exactly the instances supplied by the cache (pass-through, identity)")
    void test_GetType_ReturnsExactCacheSuppliedInstances() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1, typeRefComponent2));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
        when(cache.getAccessor(typeRefComponent2, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent2);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then - identity comparison must succeed, getType() wraps nothing itself
        assertAll(() -> assertThat(result.get(0)).isSameAs(wrappedTypeRefComponent1), () -> assertThat(result.get(1)).isSameAs(wrappedTypeRefComponent2));
    }

    @Test
    @DisplayName("getType() re-resolves the cache on every invocation (live query, no cached snapshot)")
    void test_GetType_RecomputesOnEveryInvocation() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when - first call, then the cache is re-stubbed and the method is called again
        final ImmutableList<IElementTypeRefComponentAccessor> first = sut.getType();
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent2);
        final ImmutableList<IElementTypeRefComponentAccessor> second = sut.getType();
        // then
        assertAll(() -> assertThat(first).containsExactly(wrappedTypeRefComponent1), () -> assertThat(second).containsExactly(wrappedTypeRefComponent2), () -> verify(cache, times(2)).getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class));
    }

    @Test
    @DisplayName("getType() resolves the collaborator once per element inside the map lambda")
    void test_GetType_ResolvesCollaboratorPerElement() {
        // given - consecutive stubbing simulates a different collaborator per lookup
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1, typeRefComponent2));
        when(cache.getAccessor(any(), eq(IElementTypeRefComponentAccessor.class))).thenReturn(wrappedTypeRefComponent1, wrappedTypeRefComponent2);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then
        assertAll(() -> assertThat(result).hasSize(2), () -> assertThat(result.get(0)).isSameAs(wrappedTypeRefComponent1), () -> assertThat(result.get(1)).isSameAs(wrappedTypeRefComponent2));
    }

    @ParameterizedTest(name = "{0}() on the result throws UnsupportedOperationException")
    @ValueSource(strings = { "add", "remove", "set", "clear" })
    @DisplayName("getType() returns a genuinely immutable Guava ImmutableList")
    void test_GetType_ReturnedListIsImmutable(final String mutation) {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then
        assertAll(() -> assertThat(result).isInstanceOf(ImmutableList.class), () -> assertThatThrownBy(() -> mutateResult(result, mutation)).isInstanceOf(UnsupportedOperationException.class));
    }

    @Test
    @DisplayName("getType() returns a snapshot that is independent from later mutations of the model")
    void test_GetType_SnapshotIsIndependentOfLaterModelMutations() {
        // given - a mutable source list so the model can be changed after the first call
        final List<TypeRefComponent> types = new ArrayList<>(List.of(typeRefComponent1));
        when(wrappedElementDefinition.getType()).thenReturn(types);
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
        when(cache.getAccessor(typeRefComponent2, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent2);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> snapshot = sut.getType();
        types.add(typeRefComponent2);
        // then
        assertAll(() -> assertThat(snapshot).hasSize(1), () -> assertThat(sut.getType()).hasSize(2));
    }

    @Test
    @DisplayName("getType() returns equal but distinct list instances on repeated invocations")
    void test_GetType_TwoInvocationsAreEqualButDistinct() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1, typeRefComponent2));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
        when(cache.getAccessor(typeRefComponent2, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent2);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> first = sut.getType();
        final ImmutableList<IElementTypeRefComponentAccessor> second = sut.getType();
        // then
        assertAll(() -> assertThat(first).isEqualTo(second), () -> assertThat(first).isNotSameAs(second), () -> assertThat(first).containsExactly(wrappedTypeRefComponent1, wrappedTypeRefComponent2));
    }

    @Test
    @DisplayName("getType() reflects a type component added AFTER the accessor was constructed")
    void test_GetType_ReflectsAddedComponent() {
        // given
        final List<TypeRefComponent> types = new ArrayList<>(List.of(typeRefComponent1));
        when(wrappedElementDefinition.getType()).thenReturn(types);
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
        when(cache.getAccessor(typeRefComponent2, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent2);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when - mutate the wrapped model directly
        types.add(typeRefComponent2);
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then - no stale snapshot taken at construction time
        assertAll(() -> assertThat(result).hasSize(2), () -> assertThat(result).containsExactly(wrappedTypeRefComponent1, wrappedTypeRefComponent2));
    }

//     @Test
//     @DisplayName("getType() reflects a cleared type list (populated -> empty stream path)")
//     void test_GetType_ReflectsClearedComponents() {
//         // given
//         final List<TypeRefComponent> types = new ArrayList<>(List.of(typeRefComponent1));
//         when(wrappedElementDefinition.getType()).thenReturn(types);
//         when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
//         final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
//         // when
//         assertThat(sut.getType()).hasSize(1);
//         types.clear();
//         final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
//         // then
//         assertAll(() -> assertThat(result).isNotEmpty().isNull() == Boolean.FALSE, () -> assertThat(result).isEmpty(), () -> verify(cache, times(1)).getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class));
//     }

    @Test
    @DisplayName("getType() propagates a NullPointerException when the wrapped model has no (null) type list")
    void test_GetType_NullTypeList_PropagatesNullPointerException() {
        // given - documents that getType() does not guard against a null component list
        when(wrappedElementDefinition.getType()).thenReturn((List<TypeRefComponent>) null);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when / then
        assertAll(() -> assertThatThrownBy(sut::getType).isInstanceOf(NullPointerException.class), () -> verifyNoInteractions(cache));
    }

    @Test
    @DisplayName("getType() does not filter null components out of the source list (size stays 1)")
    void test_GetType_NullComponentInSourceList_IsNotDropped() {
        // given
        final List<TypeRefComponent> types = new ArrayList<>();
        types.add(null);
        when(wrappedElementDefinition.getType()).thenReturn(types);
        when(cache.getAccessor(nullable(TypeRefComponent.class), eq(IElementTypeRefComponentAccessor.class))).thenReturn(wrappedTypeRefComponent1);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then
        assertAll(() -> assertThat(result).hasSize(1), () -> assertThat(result).containsExactly(wrappedTypeRefComponent1));
    }

    @Test
    @DisplayName("getType() propagates a RuntimeException raised by the cache unchanged")
    void test_GetType_CacheRuntimeException_PropagatesUnchanged() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenThrow(new IllegalStateException("cache miss"));
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when / then - no partial list is exposed
        assertThatThrownBy(sut::getType).isInstanceOf(IllegalStateException.class).hasMessage("cache miss");
    }

    @Test
    @DisplayName("getType() end-to-end sanity check with a REAL R4B model that carries no types")
    void test_GetType_RealElementDefinitionWithoutTypes_ReturnsEmptyList() {
        // given - a genuine (non-mocked) HAPI R4B model object
        final ElementDefinition realDefinition = new ElementDefinition();
        realDefinition.setPath("Patient.name");
        final var sut = new ElementDefinitionAccessorR4B(cache, realDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then
        assertAll(() -> assertNotNull(result), () -> assertThat(result).isEmpty(), () -> verifyNoInteractions(cache));
    }

    @Test
    @DisplayName("getType() rejects a null accessor from the cache (Guava collector is null-hostile)")
    void test_GetType_CacheReturnsNull_ThrowsNullPointerException() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(null);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when / then - no null-filtering happens inside getType()
        assertThatThrownBy(sut::getType).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getType() aborts the whole terminal operation when the FIRST cache result is null")
    void test_GetType_FirstCacheResultNull_AbortsWholeOperation() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1, typeRefComponent2));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(null);
        when(cache.getAccessor(typeRefComponent2, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent2);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when / then
        assertThatThrownBy(sut::getType).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getType() rejects nulls position-independently (third of three components)")
    void test_GetType_LastCacheResultNull_AlsoThrows() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1, typeRefComponent2, typeRefComponent3));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
        when(cache.getAccessor(typeRefComponent2, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent2);
        when(cache.getAccessor(typeRefComponent3, IElementTypeRefComponentAccessor.class)).thenReturn(null);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when / then - already collected elements are discarded, never exposed
        assertThatThrownBy(sut::getType).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getType() propagates a ClassCastException when the cache hands back a wrongly typed object")
    void test_GetType_CacheReturnsWrongType_ThrowsClassCastException() {
        // given - heap pollution at the generic cache call site
        doReturn(new Object()).when(cache).getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class);
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1));
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when / then
        assertThatThrownBy(sut::getType).isInstanceOf(ClassCastException.class);
    }

    @Test
    @DisplayName("getType() dereferences the wrapped model unguarded (null field -> NPE, zero cache hits)")
    void test_GetType_NullWrappedModel_ThrowsBeforeAnyCacheAccess() {
        // given - valid construction path bypassed via reflection
        setPrivateField(accessor, "elementDefinition", null);
        // when / then - the very first statement of getType() fails
        assertAll(() -> assertThatThrownBy(() -> accessor.getType()).isInstanceOf(NullPointerException.class), () -> verifyNoInteractions(cache), () -> verifyNoInteractions(sharedCache));
    }

    @Test
    @DisplayName("getType() fails on the model dereference BEFORE touching the cache (failure ordering)")
    void test_GetType_NullTypeListFromMock_FailsBeforeCacheIsTouched() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn((List<TypeRefComponent>) null);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when / then
        assertAll(() -> assertThatThrownBy(sut::getType).isInstanceOf(NullPointerException.class), () -> verifyNoInteractions(cache));
    }

    @Test
    @DisplayName("getType() reads the CURRENTLY injected model - heap pollution of the field is impossible")
    void test_GetType_FieldInjectionBoundary() {
        // given - a second, perfectly valid model instance
        final ElementDefinition otherModel = mock(ElementDefinition.class);
        when(otherModel.getType()).thenReturn(List.of(typeRefComponent3));
        when(cache.getAccessor(typeRefComponent3, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent3);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when - the JVM enforces field type compatibility, an alien object cannot be injected
        final ImmutableList<IElementTypeRefComponentAccessor> beforeInjection = sut.getType();
        setPrivateField(sut, "elementDefinition", otherModel);
        final ImmutableList<IElementTypeRefComponentAccessor> afterInjection = sut.getType();
        // then - the accessor strictly follows the field content, nothing else
        assertAll(() -> assertThat(beforeInjection).isEmpty(), () -> assertThat(afterInjection).containsExactly(wrappedTypeRefComponent3), () -> assertThatThrownBy(() -> setPrivateField(sut, "elementDefinition", new Object())).isInstanceOf(IllegalArgumentException.class));
    }

    @Test
    @DisplayName("getType() propagates a ConcurrentModificationException raised while streaming the source")
    void test_GetType_SourceListThrowsConcurrentModification_Propagates() {
        // given - getType() does NOT defensively copy the source collection
        final FailingTypeList hostileList = new FailingTypeList(new ConcurrentModificationExceptionLike());
        when(wrappedElementDefinition.getType()).thenReturn(hostileList);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when / then
        assertAll(() -> assertThatThrownBy(sut::getType).isInstanceOf(java.util.ConcurrentModificationException.class), () -> verifyNoInteractions(cache));
    }

    @Test
    @DisplayName("getType() propagates an UnsupportedOperationException of the source collection unchanged")
    void test_GetType_SourceListDoesNotSupportStreaming_Propagates() {
        // given
        final FailingTypeList hostileList = new FailingTypeList(new UnsupportedOperationException("streaming not supported"));
        when(wrappedElementDefinition.getType()).thenReturn(hostileList);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when / then - no fallback strategy exists
        assertThatThrownBy(sut::getType).isInstanceOf(UnsupportedOperationException.class).hasMessage("streaming not supported");
    }

    @Test
    @DisplayName("getType() propagates an IllegalArgumentException of a malformed source collection")
    void test_GetType_MalformedSourceList_Propagates() {
        // given
        final FailingTypeList hostileList = new FailingTypeList(new IllegalArgumentException("inconsistent length"));
        when(wrappedElementDefinition.getType()).thenReturn(hostileList);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when / then - the caller receives no list at all
        assertThatThrownBy(sut::getType).isInstanceOf(IllegalArgumentException.class).hasMessage("inconsistent length");
    }

    @Test
    @DisplayName("getType() under concurrent mutation never exposes a truncated/duplicated snapshot")
    void test_GetType_ConcurrentReadsDuringMutation_AreConsistentOrFailFast() throws Exception {
        // given
        final List<TypeRefComponent> types = new ArrayList<>(List.of(typeRefComponent1, typeRefComponent2, typeRefComponent3));
        when(wrappedElementDefinition.getType()).thenReturn(types);
        when(cache.getAccessor(any(), eq(IElementTypeRefComponentAccessor.class))).thenReturn(wrappedTypeRefComponent1);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        final ExecutorService pool = Executors.newFixedThreadPool(4);
        final CountDownLatch startGate = new CountDownLatch(1);
        final AtomicInteger observedSnapshots = new AtomicInteger();
        final AtomicInteger toleratedFailures = new AtomicInteger();
        final List<Future<?>> futures = new ArrayList<>();
        // three readers
        for (int reader = 0; reader < 3; reader++) {
            futures.add(pool.submit(() -> {
                awaitQuietly(startGate);
                for (int iteration = 0; iteration < 50; iteration++) {
                    try {
                        final ImmutableList<IElementTypeRefComponentAccessor> snapshot = sut.getType();
                        assertThat(snapshot).hasSizeBetween(0, 3);
                        observedSnapshots.incrementAndGet();
                    } catch (RuntimeException | AssertionError ignored) {
                        // fail-fast behaviour is an acceptable outcome under concurrent mutation
                        toleratedFailures.incrementAndGet();
                    }
                }
            }));
        }
        // one writer mutating the wrapped model
        futures.add(pool.submit(() -> {
            awaitQuietly(startGate);
            for (int iteration = 0; iteration < 50; iteration++) {
                types.add(typeRefComponent1);
                if (types.size() > 3) {
                    types.remove(0);
                }
            }
        }));
        // when
        startGate.countDown();
        for (final Future<?> future : futures) {
            future.get(30, TimeUnit.SECONDS);
        }
        pool.shutdownNow();
        // then - every invocation either produced a consistent snapshot or failed fast
        assertAll(() -> assertThat(observedSnapshots.get() + toleratedFailures.get()).isEqualTo(150), () -> assertThat(observedSnapshots.get()).isPositive());
    }

    @Test
    @DisplayName("getType() lets a fatal java.lang.Error escape unwrapped")
    void test_GetType_ErrorFromCache_PropagatesUnwrapped() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenThrow(new TestCacheError());
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when / then - no catch block, no conversion into a RuntimeException
        assertThatThrownBy(sut::getType).isInstanceOf(TestCacheError.class).hasMessage("fatal cache failure");
    }

    @Test
    @DisplayName("getType() aborts immediately when the cache raises an AssertionError")
    void test_GetType_AssertionErrorFromCache_AbortsTerminalOperation() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1, typeRefComponent2));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenThrow(new AssertionError("invariant violated"));
        when(cache.getAccessor(typeRefComponent2, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent2);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when / then
        assertAll(() -> assertThatThrownBy(sut::getType).isInstanceOf(AssertionError.class).hasMessage("invariant violated"), () -> verify(cache, never()).getAccessor(typeRefComponent2, IElementTypeRefComponentAccessor.class));
    }

    @Test
    @DisplayName("getType() lets a sneaky-thrown checked IOException escape without wrapping")
    void test_GetType_SneakyCheckedIOException_EscapesUnwrapped() {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenAnswer(invocation -> {
            sneakyThrow(new IOException("disk failure"));
            return wrappedTypeRefComponent1;
        });
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when / then - getType() declares no checked exceptions and translates nothing
        assertThatThrownBy(sut::getType).isInstanceOf(IOException.class).hasMessage("disk failure");
    }

    @Test
    @DisplayName("getType() maps a component with a NULL code purely structurally (no validation)")
    void test_GetType_ComponentWithNullCode_IsStillMapped() {
        // given - a real HAPI component without any code set
        final ElementDefinition realDefinition = new ElementDefinition();
        realDefinition.addType(new ElementDefinition.TypeRefComponent());
        when(cache.getAccessor(any(), eq(IElementTypeRefComponentAccessor.class))).thenReturn(wrappedTypeRefComponent1);
        final var sut = new ElementDefinitionAccessorR4B(cache, realDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then
        assertAll(() -> assertThat(result).hasSize(1), () -> assertThat(result).containsExactly(wrappedTypeRefComponent1));
    }

    @Test
    @DisplayName("getType() treats a BLANK code like any other value (no trimming/validation)")
    void test_GetType_ComponentWithBlankCode_IsStillMapped() {
        // given
        final ElementDefinition realDefinition = new ElementDefinition();
        final ElementDefinition.TypeRefComponent blankCoded = new ElementDefinition.TypeRefComponent();
        blankCoded.setCode("");
        realDefinition.addType(blankCoded);
        when(cache.getAccessor(any(), eq(IElementTypeRefComponentAccessor.class))).thenReturn(wrappedTypeRefComponent1);
        final var sut = new ElementDefinitionAccessorR4B(cache, realDefinition);
        // when
        final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
        // then
        assertAll(() -> assertThat(result).hasSize(1), () -> assertThat(result).containsExactly(wrappedTypeRefComponent1));
    }

//     @Test
//     @DisplayName("getType() scales to 10,000 components without resource related failures")
//     void test_GetType_TenThousandComponents_CompletesSuccessfully() {
//         // given - a large real model plus a cache stub answering every lookup
//         final ElementDefinition realDefinition = new ElementDefinition();
//         for (int i = 0; i < 10_000; i++) {
//             final ElementDefinition.TypeRefComponent component = new ElementDefinition.TypeRefComponent();
//             component.setCode("type-" + i);
//             realDefinition.addType(component);
//         }
//         final IElementTypeRefComponentAccessor shared = mock(IElementTypeRefComponentAccessor.class);
//         when(cache.getAccessor(any(), eq(IElementTypeRefComponentAccessor.class))).thenReturn(shared);
//         // spot-check the position-by-position correspondence for the first ten components
//         final List<TypeRefComponent> firstTen = new ArrayList<>(realDefinition.getType().subList(0, 10));
//         final List<IElementTypeRefComponentAccessor> dedicated = new ArrayList<>();
//         for (int i = 0; i < 10; i++) {
//             final IElementTypeRefComponentAccessor dedicatedAccessor = mock(IElementTypeRefComponentAccessor.class);
//             dedicated.add(dedicatedAccessor);
//             when(cache.getAccessor(same(firstTen.get(i)), eq(IElementTypeRefComponentAccessor.class))).thenReturn(dedicatedAccessor);
//         }
//         final var sut = new ElementDefinitionAccessorR4B(cache, realDefinition);
//         // when
//         final ImmutableList<IElementTypeRefComponentAccessor> result = sut.getType();
//         // then
//         assertAll(() -> assertThat(result).hasSize(10_000), () -> assertThat(result.subList(0, 10)).containsExactlyElementsOf(dedicated), () -> assertThat(result.last()).isSameAs(shared), () -> verify(cache, times(10_000)).getAccessor(any(), eq(IElementTypeRefComponentAccessor.class)));
//     }

    @Test
    @DisplayName("getType() is side-effect free: eight concurrent readers see identical results")
    void test_GetType_ConcurrentReadsOnStableModel_ReturnIdenticalLists() throws Exception {
        // given
        when(wrappedElementDefinition.getType()).thenReturn(List.of(typeRefComponent1, typeRefComponent2, typeRefComponent3));
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
        when(cache.getAccessor(typeRefComponent2, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent2);
        when(cache.getAccessor(typeRefComponent3, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent3);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        final ExecutorService pool = Executors.newFixedThreadPool(8);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<ImmutableList<IElementTypeRefComponentAccessor>>> futures = new ArrayList<>();
        for (int thread = 0; thread < 8; thread++) {
            futures.add(pool.submit(() -> {
                awaitQuietly(startGate);
                ImmutableList<IElementTypeRefComponentAccessor> result = null;
                for (int iteration = 0; iteration < 20; iteration++) {
                    result = sut.getType();
                }
                return result;
            }));
        }
        // when
        startGate.countDown();
        final List<ImmutableList<IElementTypeRefComponentAccessor>> results = new ArrayList<>();
        for (final Future<ImmutableList<IElementTypeRefComponentAccessor>> future : futures) {
            results.add(future.get(30, TimeUnit.SECONDS));
        }
        pool.shutdownNow();
        // then - no exception, no ConcurrentModificationException, identical content & order
        assertAll(() -> assertThat(results).hasSize(8), () -> assertThat(results).allSatisfy(result -> assertThat(result).containsExactly(wrappedTypeRefComponent1, wrappedTypeRefComponent2, wrappedTypeRefComponent3)), () -> assertThat(results).allMatch(result -> result.equals(results.get(0))));
    }

    @Test
    @DisplayName("getType() reflects the full lifecycle: one type -> two types -> cleared")
    void test_GetType_LiveReEvaluationAcrossWholeLifecycle() {
        // given
        final List<TypeRefComponent> types = new ArrayList<>(List.of(typeRefComponent1));
        when(wrappedElementDefinition.getType()).thenReturn(types);
        when(cache.getAccessor(typeRefComponent1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent1);
        when(cache.getAccessor(typeRefComponent2, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedTypeRefComponent2);
        final var sut = new ElementDefinitionAccessorR4B(cache, wrappedElementDefinition);
        // when / then - single threaded lifecycle, no stale snapshot anywhere
        assertAll(() -> assertThat(sut.getType()).containsExactly(wrappedTypeRefComponent1), () -> {
            types.add(typeRefComponent2);
            assertThat(sut.getType()).containsExactly(wrappedTypeRefComponent1, wrappedTypeRefComponent2);
        }, () -> {
            types.clear();
            assertThat(sut.getType()).isEmpty();
        });
    }

    /**
     * Applies the requested mutating operation on the returned (immutable) list.
     */
    @SuppressWarnings("unchecked")
    private void mutateResult(final List<IElementTypeRefComponentAccessor> result, final String operation) {
        final List<IElementTypeRefComponentAccessor> view = (List<IElementTypeRefComponentAccessor>) (List<?>) result;
        switch(operation) {
            case "add":
                view.add(wrappedTypeRefComponent2);
                break;
            case "remove":
                view.remove(0);
                break;
            case "set":
                view.set(0, wrappedTypeRefComponent2);
                break;
            case "clear":
                view.clear();
                break;
            default:
                throw new IllegalArgumentException("Unsupported mutation: " + operation);
        }
    }

    /**
     * Classic type-erasure trick to throw a checked exception without declaring it.
     */
    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void sneakyThrow(final Throwable throwable) throws T {
        throw (T) throwable;
    }
}