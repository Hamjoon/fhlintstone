package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionSnapshotComponent;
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
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4B_getSnapshot_Test {

    /**
     * The wrapped (external) resource which is accessed by the class under test.
     */
    private StructureDefinition structureDefinition;

    /**
     * Dependency of the class under test (accessor cache / accessor factory).
     */
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private StructureDefinitionAccessorR4B accessor;

    @Mock
    private StructureDefinitionSnapshotComponent snapshotComponent;

    @Mock
    private IStructureDefinitionSnapshotComponentAccessor snapshotComponentAccessor;

    @BeforeEach
    void setupBeforeEach() {
        // given: the wrapped StructureDefinition and the accessor cache (dependencies)
        structureDefinition = mock(StructureDefinition.class);
        cache = mock(IAccessorCache.class);
        // and: the object under test
        accessor = new StructureDefinitionAccessorR4B(cache, structureDefinition);
    }

    @AfterEach
    void teardownAfterEach() {
        // release references so that no state leaks between the single tests
        accessor = null;
        cache = null;
        structureDefinition = null;
    }

    /**
     * Failure modes an {@link IAccessorCache} may report while building the snapshot accessor.
     */
    static Stream<RuntimeException> cacheLookupFailures() {
        return Stream.of(new IllegalArgumentException("unsupported FHIR type: StructureDefinition.SnapshotComponent"), new UnsupportedOperationException("read-only cache"));
    }

    /**
     * Stubs the complete 'snapshot present' path: flag == true, component readable, cache delivers an accessor.
     */
    private void givenSnapshotIsPresent() {
        when(structureDefinition.hasSnapshot()).thenReturn(true);
        when(structureDefinition.getSnapshot()).thenReturn(snapshotComponent);
        when(cache.getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class)).thenReturn(snapshotComponentAccessor);
    }

    /**
     * Creates an object under test which has no cache collaborator attached. Both implementation variants
     * (rejected during construction vs. tolerated until first use) are supported.
     */
    private StructureDefinitionAccessorR4B createAccessorWithoutCache() throws Exception {
        try {
            return new StructureDefinitionAccessorR4B(null, structureDefinition);
        } catch (RuntimeException constructionRejected) {
            // emulate a detached accessor after successful construction
            final StructureDefinitionAccessorR4B detached = new StructureDefinitionAccessorR4B(cache, structureDefinition);
            detachCache(detached);
            return detached;
        }
    }

    /**
     * Removes the {@link IAccessorCache} reference from the accessor hierarchy (reflection, private field).
     */
    private static void detachCache(final Object target) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (IAccessorCache.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    field.set(target, null);
                    return;
                }
            }
        }
        throw new IllegalStateException("No IAccessorCache field found in the accessor hierarchy.");
    }

    /**
     * Forces the private {@code structureDefinition} field of the object under test (simulates a corrupted instance).
     */
    private static void setWrappedStructureDefinition(final StructureDefinitionAccessorR4B target, final StructureDefinition value) throws Exception {
        final Field field = StructureDefinitionAccessorR4B.class.getDeclaredField("structureDefinition");
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    @DisplayName("getSnapshot() returns an empty Optional if the wrapped StructureDefinition has no snapshot")
    void test_GetSnapshot_WithoutSnapshot() {
        // given
        when(structureDefinition.hasSnapshot()).thenReturn(false);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then
        assertThat(result).isEmpty();
        verify(structureDefinition, never()).getSnapshot();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSnapshot() returns the wrapped snapshot component accessor if a snapshot is present")
    void test_GetSnapshot_WithSnapshot() {
        // given
        when(structureDefinition.hasSnapshot()).thenReturn(true);
        when(structureDefinition.getSnapshot()).thenReturn(snapshotComponent);
        when(cache.getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class)).thenReturn(snapshotComponentAccessor);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains(snapshotComponentAccessor);
        verify(cache).getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class);
    }

    @Test
    @DisplayName("getSnapshot() delegates the snapshot component to the accessor cache")
    void test_GetSnapshot_DelegatesToCache() {
        // given
        when(structureDefinition.hasSnapshot()).thenReturn(true);
        when(structureDefinition.getSnapshot()).thenReturn(snapshotComponent);
        when(cache.getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class)).thenReturn(snapshotComponentAccessor);
        // when
        accessor.getSnapshot();
        // then
        verify(structureDefinition).hasSnapshot();
        verify(structureDefinition).getSnapshot();
        verify(cache).getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class);
    }

    @Test
    @DisplayName("getSnapshot() short-circuits: no cache lookup happens when no snapshot is present")
    void test_GetSnapshot_WithoutSnapshot_NeverTouchesTheCache() {
        // given
        when(structureDefinition.hasSnapshot()).thenReturn(false);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then: the 'else' branch is taken, therefore no accessor lookup (and no NPE) can occur
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        verify(cache, never()).getAccessor(any(), eq(IStructureDefinitionSnapshotComponentAccessor.class));
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSnapshot() keeps returning Optional.empty() for repeated invocations without a snapshot")
    void test_GetSnapshot_WithoutSnapshot_RepeatedInvocationsStayEmpty() {
        // given
        when(structureDefinition.hasSnapshot()).thenReturn(false);
        // when / then: idempotency of the empty branch
        assertThat(accessor.getSnapshot()).isEmpty();
        assertThat(accessor.getSnapshot()).isEmpty();
        assertThat(accessor.getSnapshot()).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSnapshot() looks the accessor up with the very snapshot component instance and type token")
    void test_GetSnapshot_CacheLookupUsesExactSnapshotComponentAndTypeToken() {
        // given
        givenSnapshotIsPresent();
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then: the returned value is the very instance delivered by the cache (reference equality)
        assertThat(result).isPresent();
        assertThat(result.get()).isNotNull();
        assertThat(result.get()).isSameAs(snapshotComponentAccessor);
        verify(cache).getAccessor(same(snapshotComponent), eq(IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    @DisplayName("getSnapshot() is idempotent: repeated calls consistently return a present Optional")
    void test_GetSnapshot_RepeatedInvocationsWithSnapshotAreConsistent() {
        // given
        givenSnapshotIsPresent();
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> first = accessor.getSnapshot();
        final Optional<IStructureDefinitionSnapshotComponentAccessor> second = accessor.getSnapshot();
        // then
        assertThat(first).contains(snapshotComponentAccessor);
        assertThat(second).contains(snapshotComponentAccessor);
        verify(cache, times(2)).getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class);
    }

    @Test
    @DisplayName("getSnapshot() returns a present Optional although the snapshot component carries no elements")
    void test_GetSnapshot_EmptySnapshotComponentIsStillPresent() {
        // given: boundary case - the flag is true although the component holds no elements
        when(structureDefinition.hasSnapshot()).thenReturn(true);
        when(structureDefinition.getSnapshot()).thenReturn(snapshotComponent);
        when(cache.getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class)).thenReturn(snapshotComponentAccessor);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then: the branch decision relies solely on hasSnapshot(), never on the content
        assertThat(result).isPresent();
        assertThat(result).contains(snapshotComponentAccessor);
    }

    @Test
    @DisplayName("getSnapshot() is a read-only operation on the wrapped FHIR model")
    void test_GetSnapshot_DoesNotMutateTheWrappedStructureDefinition() {
        // given
        givenSnapshotIsPresent();
        // when
        accessor.getSnapshot();
        // then: only the two reads (flag + component) are performed - nothing is written/lazily initialised
        verify(structureDefinition).hasSnapshot();
        verify(structureDefinition).getSnapshot();
        verifyNoMoreInteractions(structureDefinition);
    }

    @Test
    @DisplayName("getSnapshot() returns Optional.empty() when only a differential is present")
    void test_GetSnapshot_OnlyDifferentialPresent_ReturnsEmpty() {
        // given: a differential exists, but no snapshot (hasSnapshot() == false)
        when(structureDefinition.hasSnapshot()).thenReturn(false);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then: the differential does not influence the snapshot branch
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSnapshot() selects the snapshot branch when a differential AND a snapshot are present")
    void test_GetSnapshot_DifferentialAndSnapshotPresent_SelectsSnapshotBranch() {
        // given
        givenSnapshotIsPresent();
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then: the differential is completely ignored
        assertThat(result).isPresent();
        assertThat(result).contains(snapshotComponentAccessor);
    }

    @ParameterizedTest(name = "hasSnapshot() == {0}")
    @ValueSource(booleans = { true, false })
    @DisplayName("getSnapshot().isPresent() always mirrors StructureDefinition.hasSnapshot()")
    void test_GetSnapshot_PresenceMirrorsTheHapiFlag(final boolean hasSnapshot) {
        // given
        when(structureDefinition.hasSnapshot()).thenReturn(hasSnapshot);
        if (hasSnapshot) {
            when(structureDefinition.getSnapshot()).thenReturn(snapshotComponent);
            when(cache.getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class)).thenReturn(snapshotComponentAccessor);
        }
        // when
        final boolean present = accessor.getSnapshot().isPresent();
        // then: the method is a pure projection of the FHIR flag (no hard coded assumptions)
        assertThat(present).isEqualTo(hasSnapshot);
    }

    @Test
    @DisplayName("getSnapshot() throws a NullPointerException when the cache returns null (Optional.of rejects null)")
    void test_GetSnapshot_CacheReturnsNull_ThrowsNullPointer() {
        // given
        when(structureDefinition.hasSnapshot()).thenReturn(true);
        when(structureDefinition.getSnapshot()).thenReturn(snapshotComponent);
        when(cache.getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class)).thenReturn(null);
        // when / then: Optional.ofNullable is NOT used, therefore a null lookup result blows up
        assertThatThrownBy(accessor::getSnapshot).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getSnapshot() propagates a RuntimeException of the cache unwrapped")
    void test_GetSnapshot_CacheThrowsRuntimeException_PropagatesUnwrapped() {
        // given
        when(structureDefinition.hasSnapshot()).thenReturn(true);
        when(structureDefinition.getSnapshot()).thenReturn(snapshotComponent);
        when(cache.getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class)).thenThrow(new IllegalStateException("cache miss"));
        // when / then: no try/catch, no translation into Optional.empty()
        assertThatThrownBy(accessor::getSnapshot).isInstanceOf(IllegalStateException.class).hasMessage("cache miss");
    }

    @ParameterizedTest(name = "cache lookup fails with {0}")
    @MethodSource("cacheLookupFailures")
    @DisplayName("getSnapshot() delegates cache rejections verbatim (no fallback to Optional.empty())")
    void test_GetSnapshot_CacheRejectsTheSnapshotComponent_PropagatesTheOriginalException(final RuntimeException failure) {
        // given
        when(structureDefinition.hasSnapshot()).thenReturn(true);
        when(structureDefinition.getSnapshot()).thenReturn(snapshotComponent);
        when(cache.getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class)).thenThrow(failure);
        // when / then
        assertThatThrownBy(accessor::getSnapshot).isSameAs(failure).hasMessage(failure.getMessage());
    }

    @Test
    @DisplayName("getSnapshot() performs no type validation on the accessor delivered by the cache")
    void test_GetSnapshot_CacheReturnsWrongTypedAccessor_NoInstanceofValidation() {
        // given: a cache which (misconfigured) hands back a totally different accessor type
        final IStructureDefinitionDifferentialComponentAccessor wrongTypedAccessor = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(structureDefinition.hasSnapshot()).thenReturn(true);
        when(structureDefinition.getSnapshot()).thenReturn(snapshotComponent);
        doReturn(wrongTypedAccessor).when(cache).getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class);
        // when: getSnapshot() trusts the cache; the ClassCastException surfaces at the consumption site
        final Throwable failure = catchThrowable(() -> {
            final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
            assertThat(result).isPresent();
            assertThat(result.get()).isSameAs(wrongTypedAccessor);
        });
        // then
        assertThat(failure).isInstanceOf(ClassCastException.class);
    }

    @Test
    @DisplayName("getSnapshot() performs no memoization - every call delegates to the cache")
    void test_GetSnapshot_EveryCallDelegatesToTheCache() {
        // given
        givenSnapshotIsPresent();
        // when
        accessor.getSnapshot();
        accessor.getSnapshot();
        accessor.getSnapshot();
        // then: caching behaviour comes exclusively from the injected IAccessorCache
        verify(cache, times(3)).getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class);
    }

    @Test
    @DisplayName("getSnapshot() does not latch transient cache failures")
    void test_GetSnapshot_TransientCacheFailureIsRecoveredOnNextCall() {
        // given
        when(structureDefinition.hasSnapshot()).thenReturn(true);
        when(structureDefinition.getSnapshot()).thenReturn(snapshotComponent);
        when(cache.getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class)).thenThrow(new IllegalStateException("transient cache miss")).thenReturn(snapshotComponentAccessor);
        // when / then: the first call fails ...
        assertThatThrownBy(accessor::getSnapshot).isInstanceOf(IllegalStateException.class).hasMessage("transient cache miss");
        // ... but the failure is not cached as a negative result
        assertThat(accessor.getSnapshot()).contains(snapshotComponentAccessor);
    }

    @Test
    @DisplayName("getSnapshot() leaves the wrapped FHIR model untouched even if the cache lookup fails")
    void test_GetSnapshot_FailedLookupLeavesTheWrappedModelUntouched() {
        // given
        when(structureDefinition.hasSnapshot()).thenReturn(true);
        when(structureDefinition.getSnapshot()).thenReturn(snapshotComponent);
        when(cache.getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class)).thenThrow(new IllegalStateException("broken cache"));
        // when
        assertThatThrownBy(accessor::getSnapshot).isInstanceOf(IllegalStateException.class);
        // then: no partial initialisation was written into the StructureDefinition
        verify(structureDefinition).hasSnapshot();
        verify(structureDefinition).getSnapshot();
        verifyNoMoreInteractions(structureDefinition);
    }

    @Test
    @DisplayName("getSnapshot() of two accessors wrapping different resources returns their own accessors")
    void test_GetSnapshot_TwoAccessorsWrappingDifferentResources_AreIsolated() {
        // given
        final StructureDefinition otherDefinition = mock(StructureDefinition.class);
        final StructureDefinitionSnapshotComponent otherSnapshot = mock(StructureDefinitionSnapshotComponent.class);
        final IStructureDefinitionSnapshotComponentAccessor otherSnapshotAccessor = mock(IStructureDefinitionSnapshotComponentAccessor.class);
        final StructureDefinitionAccessorR4B otherWrapper = new StructureDefinitionAccessorR4B(cache, otherDefinition);
        when(structureDefinition.hasSnapshot()).thenReturn(true);
        when(structureDefinition.getSnapshot()).thenReturn(snapshotComponent);
        when(cache.getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class)).thenReturn(snapshotComponentAccessor);
        when(otherDefinition.hasSnapshot()).thenReturn(true);
        when(otherDefinition.getSnapshot()).thenReturn(otherSnapshot);
        when(cache.getAccessor(otherSnapshot, IStructureDefinitionSnapshotComponentAccessor.class)).thenReturn(otherSnapshotAccessor);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> mine = accessor.getSnapshot();
        final Optional<IStructureDefinitionSnapshotComponentAccessor> theirs = otherWrapper.getSnapshot();
        // then: no cross instance contamination
        assertThat(mine).contains(snapshotComponentAccessor);
        assertThat(theirs).contains(otherSnapshotAccessor);
        assertThat(mine.get()).isNotSameAs(theirs.get());
    }

    @Test
    @DisplayName("getSnapshot() of two wrappers around the same resource shares the cached accessor")
    void test_GetSnapshot_TwoWrappersAroundTheSameResource_ShareTheCachedAccessor() {
        // given
        givenSnapshotIsPresent();
        final StructureDefinitionAccessorR4B twinWrapper = new StructureDefinitionAccessorR4B(cache, structureDefinition);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> first = accessor.getSnapshot();
        final Optional<IStructureDefinitionSnapshotComponentAccessor> second = twinWrapper.getSnapshot();
        // then: the cache is keyed by the FHIR object, not by the wrapper
        assertThat(twinWrapper).isEqualTo(accessor);
        assertThat(second).isEqualTo(first);
        assertThat(second.get()).isSameAs(first.get());
    }

    @Test
    @DisplayName("getSnapshot() results diverge as soon as the wrapped resource changes its snapshot state")
    void test_GetSnapshot_ProjectionDivergesAfterTheWrappedResourceChanged() {
        // given: one wrapper with a snapshot ...
        givenSnapshotIsPresent();
        // ... and one wrapper around a resource without a snapshot
        final StructureDefinition withoutSnapshot = mock(StructureDefinition.class);
        when(withoutSnapshot.hasSnapshot()).thenReturn(false);
        final StructureDefinitionAccessorR4B divergingWrapper = new StructureDefinitionAccessorR4B(cache, withoutSnapshot);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> withSnapshot = accessor.getSnapshot();
        final Optional<IStructureDefinitionSnapshotComponentAccessor> without = divergingWrapper.getSnapshot();
        // then: the projections mirror the (structural) state of the wrapped resources
        assertThat(withSnapshot).contains(snapshotComponentAccessor);
        assertThat(without).isEmpty();
        assertThat(withSnapshot).isNotEqualTo(without);
    }

    @Test
    @DisplayName("getSnapshot() reads the live model: a snapshot added later is picked up")
    void test_GetSnapshot_SnapshotAddedLaterIsPickedUp() {
        // given: first call - no snapshot; second call - snapshot has been added meanwhile
        when(structureDefinition.hasSnapshot()).thenReturn(false, true);
        when(structureDefinition.getSnapshot()).thenReturn(snapshotComponent);
        when(cache.getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class)).thenReturn(snapshotComponentAccessor);
        // when / then
        assertThat(accessor.getSnapshot()).isEmpty();
        assertThat(accessor.getSnapshot()).contains(snapshotComponentAccessor);
    }

    @Test
    @DisplayName("getSnapshot() reads the live model: a removed snapshot yields Optional.empty() again")
    void test_GetSnapshot_SnapshotRemovedLaterYieldsEmptyAgain() {
        // given
        when(structureDefinition.hasSnapshot()).thenReturn(true, false);
        when(structureDefinition.getSnapshot()).thenReturn(snapshotComponent);
        when(cache.getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class)).thenReturn(snapshotComponentAccessor);
        // when / then
        assertThat(accessor.getSnapshot()).contains(snapshotComponentAccessor);
        assertThat(accessor.getSnapshot()).isEmpty();
    }

    @Test
    @DisplayName("getSnapshot() is repeatable under concurrent invocation and always returns the cached accessor")
    void test_GetSnapshot_ConcurrentInvocationAlwaysReturnsTheSameCachedAccessor() throws Exception {
        // given
        givenSnapshotIsPresent();
        final int threadCount = 4;
        final int iterationsPerThread = 50;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            final List<Callable<Optional<IStructureDefinitionSnapshotComponentAccessor>>> tasks = new ArrayList<>();
            for (int i = 0; i < threadCount * iterationsPerThread; i++) {
                tasks.add(accessor::getSnapshot);
            }
            // when
            final List<Future<Optional<IStructureDefinitionSnapshotComponentAccessor>>> futures = executor.invokeAll(tasks);
            // then: no torn state, no exception, always the same cache backed instance
            for (final Future<Optional<IStructureDefinitionSnapshotComponentAccessor>> future : futures) {
                assertThat(future.get()).contains(snapshotComponentAccessor);
            }
        } finally {
            executor.shutdownNow();
        }
        verify(cache, times(threadCount * iterationsPerThread)).getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class);
    }

    @Test
    @DisplayName("An accessor without a wrapped StructureDefinition is unusable (fails fast)")
    void test_Construction_WithNullStructureDefinition_NeverYieldsAUsableAccessor() {
        // given: construction with a null resource - either rejected immediately ...
        final Throwable constructionFailure = catchThrowable(() -> new StructureDefinitionAccessorR4B(cache, null));
        // then ... or the resulting instance fails on the very first access (NPE on hasSnapshot())
        if (constructionFailure != null) {
            assertThat(constructionFailure).isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
        } else {
            final StructureDefinitionAccessorR4B unusable = new StructureDefinitionAccessorR4B(cache, null);
            assertThatThrownBy(unusable::getSnapshot).isInstanceOf(NullPointerException.class);
            verifyNoInteractions(cache);
        }
    }

    @Test
    @DisplayName("getSnapshot() only needs the snapshot - missing url/name/type/differential are irrelevant")
    void test_GetSnapshot_MinimallyPopulatedStructureDefinitionWithOnlyASnapshot() {
        // given: the wrapped resource carries nothing but a snapshot component
        givenSnapshotIsPresent();
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains(snapshotComponentAccessor);
    }

    @Test
    @DisplayName("getSnapshot() throws a NullPointerException when a snapshot is present but no cache is attached")
    void test_GetSnapshot_SnapshotPresent_ButCacheMissing_ThrowsNullPointer() throws Exception {
        // given: only the branch predicate and the component read are stubbed (the cache is gone)
        when(structureDefinition.hasSnapshot()).thenReturn(true);
        when(structureDefinition.getSnapshot()).thenReturn(snapshotComponent);
        final StructureDefinitionAccessorR4B detachedAccessor = createAccessorWithoutCache();
        // when / then: the null cache is dereferenced - Optional.empty() is never produced
        assertThatThrownBy(detachedAccessor::getSnapshot).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getSnapshot() returns Optional.empty() without touching a missing cache when no snapshot exists")
    void test_GetSnapshot_NoSnapshot_ButCacheMissing_ReturnsEmpty() throws Exception {
        // given
        when(structureDefinition.hasSnapshot()).thenReturn(false);
        final StructureDefinitionAccessorR4B detachedAccessor = createAccessorWithoutCache();
        // when / then: the 'else' branch never dereferences the cache, therefore no NPE
        assertThat(detachedAccessor.getSnapshot()).isEmpty();
    }

    @Test
    @DisplayName("getSnapshot() resolves the cache on every invocation - removing it breaks subsequent calls")
    void test_GetSnapshot_CacheRemovedBetweenInvocations_SecondCallFails() throws Exception {
        // given
        givenSnapshotIsPresent();
        assertThat(accessor.getSnapshot()).contains(snapshotComponentAccessor);
        // when: the collaborator disappears after the accessor was already usable
        detachCache(accessor);
        // then
        assertThatThrownBy(accessor::getSnapshot).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getSnapshot() throws a NullPointerException before any cache interaction if the wrapped resource is null")
    void test_GetSnapshot_WrappedResourceIsNull_ThrowsNullPointerOnTheFirstStatement() throws Exception {
        // given: a corrupted accessor whose private field was nulled via reflection
        setWrappedStructureDefinition(accessor, null);
        // when / then: the failure happens on the branch predicate, not on the cache lookup
        assertThatThrownBy(accessor::getSnapshot).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSnapshot() propagates an exception raised while evaluating hasSnapshot()")
    void test_GetSnapshot_HasSnapshotThrows_PropagatesAndCacheStaysUntouched() {
        // given
        when(structureDefinition.hasSnapshot()).thenThrow(new RuntimeException("corrupt FHIR model"));
        // when / then
        assertThatThrownBy(accessor::getSnapshot).isInstanceOf(RuntimeException.class).hasMessage("corrupt FHIR model");
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSnapshot() propagates an exception raised while reading the snapshot component")
    void test_GetSnapshot_SnapshotGetterThrows_PropagatesUnwrapped() {
        // given
        when(structureDefinition.hasSnapshot()).thenReturn(true);
        when(structureDefinition.getSnapshot()).thenThrow(new IllegalStateException("snapshot not readable"));
        // when / then: the second dereference is part of the failure surface, no partial Optional
        assertThatThrownBy(accessor::getSnapshot).isInstanceOf(IllegalStateException.class).hasMessage("snapshot not readable");
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getSnapshot() hands a null snapshot component to the cache without any null-guard (lenient cache)")
    void test_GetSnapshot_InconsistentModel_FlagTrueButSnapshotNull_LenientCache() {
        // given: inconsistent FHIR object - flag says 'has snapshot', getter returns null
        when(structureDefinition.hasSnapshot()).thenReturn(true);
        when(structureDefinition.getSnapshot()).thenReturn(null);
        when(cache.getAccessor(isNull(), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenReturn(null);
        // when / then: Optional.of(null) rejects the null result
        assertThatThrownBy(accessor::getSnapshot).isInstanceOf(NullPointerException.class);
        // and: the cache was queried with a null key and the snapshot type token
        verify(cache).getAccessor(isNull(), eq(IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    @DisplayName("getSnapshot() propagates a cache validation error for a null snapshot component")
    void test_GetSnapshot_InconsistentModel_StrictCachePropagatesIllegalArgument() {
        // given
        when(structureDefinition.hasSnapshot()).thenReturn(true);
        when(structureDefinition.getSnapshot()).thenReturn(null);
        when(cache.getAccessor(isNull(), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenThrow(new IllegalArgumentException("key must not be null"));
        // when / then
        assertThatThrownBy(accessor::getSnapshot).isInstanceOf(IllegalArgumentException.class).hasMessage("key must not be null");
        verify(cache).getAccessor(isNull(), eq(IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    @DisplayName("getSnapshot() returns a structurally valid but broken accessor without eager validation")
    void test_GetSnapshot_BrokenAccessorInstanceIsReturnedWithoutEagerValidation() {
        // given: a proxy which explodes on every method invocation
        final IStructureDefinitionSnapshotComponentAccessor brokenAccessor = (IStructureDefinitionSnapshotComponentAccessor) Proxy.newProxyInstance(IStructureDefinitionSnapshotComponentAccessor.class.getClassLoader(), new Class<?>[] { IStructureDefinitionSnapshotComponentAccessor.class }, (proxy, method, arguments) -> {
            throw new IllegalStateException("broken proxy");
        });
        when(structureDefinition.hasSnapshot()).thenReturn(true);
        when(structureDefinition.getSnapshot()).thenReturn(snapshotComponent);
        when(cache.getAccessor(snapshotComponent, IStructureDefinitionSnapshotComponentAccessor.class)).thenReturn(brokenAccessor);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then: creation time succeeds ...
        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(brokenAccessor);
        // ... the failure is deferred to the moment the caller uses the accessor
        assertThatThrownBy(brokenAccessor::hashCode).isInstanceOf(IllegalStateException.class);
    }
}
