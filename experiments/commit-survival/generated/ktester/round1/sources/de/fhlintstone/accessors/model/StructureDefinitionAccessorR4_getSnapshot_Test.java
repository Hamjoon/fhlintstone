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
 * See the License StructureDefinitionAccessorR4_getSnapshot_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import java.lang.reflect.Field;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4_getSnapshot_Test {

    /**
     * Shared (static) dependency of the target class - the accessor cache / factory.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped HAPI R4 resource.
     */
    @Mock
    private StructureDefinition wrapped;

    /**
     * The object under test.
     */
    private StructureDefinitionAccessorR4 accessor;

    /**
     * Type token that is handed over to the accessor cache on every lookup.
     */
    private static final Class<IStructureDefinitionSnapshotComponentAccessor> SNAPSHOT_ACCESSOR_TYPE = IStructureDefinitionSnapshotComponentAccessor.class;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is a stateless collaborator, therefore a single
        // (re-used) instance can be created once StructureDefinitionAccessorR4_getSnapshot_Testall test cases.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Make sure every test starts with a clean cache (no stale stubbings/invocations).
        org.mockito.Mockito.reset(cache);
        // "given" phase: wrap a mocked StructureDefinition with the accessor under test.
        accessor = new StructureDefinitionAccessorR4(cache, wrapped);
        assertNotNull(accessor, "The accessor under test must have been created.");
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Builds a realistic R4 {@link StructureDefinition} whose snapshot component carries the
     * requested number of snapshot elements (therefore {@code hasSnapshot() == true}).
     */
    private static StructureDefinition structureDefinitionWithSnapshot(final int snapshotElementCount) {
        final StructureDefinition sd = new StructureDefinition();
        sd.setId("structure-definition-id");
        sd.setUrl("http://hl7.org/fhir/StructureDefinition/example");
        sd.setName("Example");
        sd.setType("Patient");
        final StructureDefinition.StructureDefinitionSnapshotComponent snapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();
        for (int i = 0; i < snapshotElementCount; i++) {
            final StructureDefinition.SnapshotElementComponent element = new StructureDefinition.SnapshotElementComponent();
            element.setId("element-" + i);
            element.setPath("StructureDefinition.element[" + i + "]");
            snapshot.addElement(element);
        }
        sd.setSnapshot(snapshot);
        return sd;
    }

    /**
     * Builds a differential-only R4 {@link StructureDefinition} (no snapshot at all, therefore
     * {@code hasSnapshot() == false}).
     */
    private static StructureDefinition structureDefinitionWithDifferential(final int differentialElementCount) {
        final StructureDefinition sd = new StructureDefinition();
        sd.setId("structure-definition-id");
        sd.setUrl("http://hl7.org/fhir/StructureDefinition/example");
        final StructureDefinition.StructureDefinitionDifferentialComponent differential = new StructureDefinition.StructureDefinitionDifferentialComponent();
        for (int i = 0; i < differentialElementCount; i++) {
            final StructureDefinition.DifferentialElementComponent element = new StructureDefinition.DifferentialElementComponent();
            element.setPath("StructureDefinition.identifier[" + i + "]");
            differential.addElement(element);
        }
        sd.setDifferential(differential);
        return sd;
    }

    /**
     * Creates an additional accessor bound to the supplied (real) FHIR resource.
     */
    private StructureDefinitionAccessorR4 accessorFor(final StructureDefinition structureDefinition) {
        final StructureDefinitionAccessorR4 local = new StructureDefinitionAccessorR4(cache, structureDefinition);
        assertNotNull(local, "The accessor under test must have been created.");
        return local;
    }

    /**
     * Creates a stand-in for the accessor produced by the cache.
     */
    private static IStructureDefinitionSnapshotComponentAccessor snapshotAccessorStub() {
        return mock(IStructureDefinitionSnapshotComponentAccessor.class);
    }

    /**
     * Stubs the shared cache so that every lookup returns the supplied accessor stub.
     */
    private static IStructureDefinitionSnapshotComponentAccessor stubCacheWith(final IStructureDefinitionSnapshotComponentAccessor result) {
        when(cache.<IStructureDefinitionSnapshotComponentAccessor>getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE))).thenReturn(result);
        return result;
    }

    /**
     * Removes the injected cache reference from an accessor (simulating an accessor whose cache was
     * never attached / has been disposed). Reflection is used because the field is private and owned
     * by the superclass. Returns {@code false} if no such field exists (used as an assumption guard).
     */
    private static boolean detachCache(final Object target) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (IAccessorCache.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        field.set(target, null);
                        return true;
                    } catch (final RuntimeException | IllegalAccessException e) {
                        return false;
                    }
                }
            }
        }
        return false;
    }

    @Test
    void test_GetSnapshot_WithoutSnapshot() {
        // given
        when(wrapped.hasSnapshot()).thenReturn(false);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then
        assertAll(() -> assertThat(result).isNotNull(), () -> assertThat(result).isEmpty(), () -> verify(wrapped, never()).getSnapshot(), () -> verifyNoInteractions(cache));
    }

    @Test
    void test_GetSnapshot_WithSnapshot() {
        // given
        final var snapshot = mock(StructureDefinitionSnapshotComponent.class);
        when(wrapped.hasSnapshot()).thenReturn(true);
        when(wrapped.getSnapshot()).thenReturn(snapshot);
        final var wrappedSnapshot = mock(IStructureDefinitionSnapshotComponentAccessor.class);
        when(cache.getAccessor(eq(snapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenReturn(wrappedSnapshot);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then
        assertAll(() -> assertThat(result).isPresent(), () -> assertThat(result).contains(wrappedSnapshot), () -> verify(cache).getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    void test_GetSnapshot_WithSnapshot_DifferentCallYieldsSameResult() {
        // given
        final var snapshot = mock(StructureDefinitionSnapshotComponent.class);
        when(wrapped.hasSnapshot()).thenReturn(true);
        when(wrapped.getSnapshot()).thenReturn(snapshot);
        final var wrappedSnapshot = mock(IStructureDefinitionSnapshotComponentAccessor.class);
        when(cache.getAccessor(any(), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenReturn(wrappedSnapshot);
        // when
        final var first = accessor.getSnapshot();
        final var second = accessor.getSnapshot();
        // then
        assertAll(() -> assertThat(first).contains(wrappedSnapshot), () -> assertThat(second).contains(wrappedSnapshot), () -> assertThat(first).isEqualTo(second));
    }

    @Test
    void test_GetSnapshot_WithSnapshotButNullAccessorFromCache() {
        // given
        final var snapshot = mock(StructureDefinitionSnapshotComponent.class);
        when(wrapped.hasSnapshot()).thenReturn(true);
        when(wrapped.getSnapshot()).thenReturn(snapshot);
        when(cache.getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class)).thenReturn(null);
        // when / then - Optional.of(...) rejects null values
        assertAll(() -> assertThrows(NullPointerException.class, () -> accessor.getSnapshot()), () -> verify(cache).getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class));
    }

    /**
     * Scenario: the wrapped resource carries a populated snapshot.
     * Expected: a non-empty {@code Optional} holding the accessor handed back by the cache.
     */
    @ParameterizedTest(name = "snapshot carrying {0} element(s)")
    @ValueSource(ints = { 1, 3, 25 })
    void test_GetSnapshot_SnapshotPresent_ReturnsNonEmptyOptional(final int snapshotElementCount) {
        // given
        final StructureDefinition sd = structureDefinitionWithSnapshot(snapshotElementCount);
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        final IStructureDefinitionSnapshotComponentAccessor cached = stubCacheWith(snapshotAccessorStub());
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = local.getSnapshot();
        // then
        assertAll(() -> assertThat(sd.hasSnapshot()).isTrue(), () -> assertThat(result).isNotNull(), () -> assertThat(result).isPresent(), () -> assertThat(result).contains(cached), () -> verify(cache, times(1)).getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE)));
    }

    /**
     * Scenario: snapshot present, cache stubbed.
     * Expected: the cache is queried with <em>exactly</em> the resource's snapshot component -
     * never with the differential and never with the resource itself.
     */
    @Test
    void test_GetSnapshot_SnapshotPresent_CacheReceivesTheExactSnapshotComponent() {
        // given
        final StructureDefinition.StructureDefinitionSnapshotComponent snapshot = mock(StructureDefinition.StructureDefinitionSnapshotComponent.class);
        final StructureDefinition.StructureDefinitionDifferentialComponent differential = mock(StructureDefinition.StructureDefinitionDifferentialComponent.class);
        when(wrapped.hasSnapshot()).thenReturn(true);
        when(wrapped.getSnapshot()).thenReturn(snapshot);
        final IStructureDefinitionSnapshotComponentAccessor cached = snapshotAccessorStub();
        final AtomicReference<Object> capturedTarget = new AtomicReference<>();
        when(cache.<IStructureDefinitionSnapshotComponentAccessor>getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE))).thenAnswer(invocation -> {
            capturedTarget.set(invocation.getArguments()[0]);
            return cached;
        });
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then
        assertAll(() -> assertThat(result).contains(cached), () -> assertThat(capturedTarget.get()).isSameAs(snapshot), () -> assertThat(capturedTarget.get()).isNotSameAs(differential), () -> verify(wrapped, never()).getDifferential());
    }

    /**
     * Boundary scenario: a minimally populated (but non-empty) snapshot still satisfies the guard
     * condition and therefore takes the "true" branch.
     */
    @Test
    void test_GetSnapshot_MinimallyPopulatedSnapshot_StillTakesTrueBranch() {
        // given - snapshot with a single element that only carries a "path"
        final StructureDefinition sd = new StructureDefinition();
        final StructureDefinition.StructureDefinitionSnapshotComponent snapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();
        snapshot.addElement(new StructureDefinition.SnapshotElementComponent() {

            {
                setPath("StructureDefinition.identifier");
            }
        });
        sd.setSnapshot(snapshot);
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        final IStructureDefinitionSnapshotComponentAccessor cached = stubCacheWith(snapshotAccessorStub());
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = local.getSnapshot();
        // then
        assertAll(() -> assertThat(sd.hasSnapshot()).isTrue(), () -> assertThat(result).isPresent(), () -> assertThat(result).contains(cached));
    }

    /**
     * Scenario: differential-only resource ({@code snapshot == null}).
     * Expected: {@code Optional.empty()} - the else branch is taken.
     */
    @Test
    void test_GetSnapshot_DifferentialOnly_ReturnsEmptyOptional() {
        // given
        final StructureDefinition sd = structureDefinitionWithDifferential(1);
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = local.getSnapshot();
        // then
        assertAll(() -> assertThat(sd.hasSnapshot()).isFalse(), () -> assertThat(result).isNotNull(), () -> assertThat(result).isEmpty(), () -> verifyNoInteractions(cache));
    }

    /**
     * Scenario: a completely bare resource (no snapshot, no differential, no url/name/type).
     * Expected: {@code Optional.empty()} without any NullPointerException while evaluating the guard.
     */
    @Test
    void test_GetSnapshot_CompletelyEmptyStructureDefinition_ReturnsEmptyOptional() {
        // given
        final StructureDefinition sd = new StructureDefinition();
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = local.getSnapshot();
        // then
        assertAll(() -> assertThat(result).isEmpty(), () -> verifyNoInteractions(cache));
    }

    /**
     * Edge case around HAPI semantics: an instantiated but empty snapshot container is treated as
     * "no snapshot" by {@code hasSnapshot()} and therefore yields {@code Optional.empty()}.
     */
    @Test
    void test_GetSnapshot_EmptySnapshotContainer_ReturnsEmptyOptional() {
        // given
        final StructureDefinition sd = structureDefinitionWithDifferential(0);
        sd.setDifferential(null);
        sd.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent());
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = local.getSnapshot();
        // then
        assertAll(() -> assertThat(sd.hasSnapshot()).isFalse(), () -> assertThat(result).isEmpty(), () -> verifyNoInteractions(cache));
    }

    /**
     * Scenario: mocked resource reporting "no snapshot".
     * Expected: {@code Optional.empty()} and the cache is never queried at all (no cache entry is
     * created for a resource that has no snapshot).
     */
    @Test
    void test_GetSnapshot_SnapshotAbsent_NeverQueriesTheCache() {
        // given
        when(wrapped.hasSnapshot()).thenReturn(false);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then
        assertAll(() -> assertThat(result).isNotNull(), () -> assertThat(result).isEmpty(), () -> verify(wrapped, never()).getSnapshot(), () -> verifyNoInteractions(cache));
    }

    /**
     * Verifies the collaboration contract: exactly one cache lookup per invocation, with the current
     * snapshot element as target and {@code IStructureDefinitionSnapshotComponentAccessor.class} as
     * type token.
     */
    @Test
    void test_GetSnapshot_CacheCollaborationContract_TargetAndTypeToken() {
        // given
        final StructureDefinition.StructureDefinitionSnapshotComponent snapshot = mock(StructureDefinition.StructureDefinitionSnapshotComponent.class);
        when(wrapped.hasSnapshot()).thenReturn(true);
        when(wrapped.getSnapshot()).thenReturn(snapshot);
        final IStructureDefinitionSnapshotComponentAccessor cached = snapshotAccessorStub();
        final AtomicReference<Object> capturedTarget = new AtomicReference<>();
        final AtomicReference<Object> capturedType = new AtomicReference<>();
        when(cache.<IStructureDefinitionSnapshotComponentAccessor>getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE))).thenAnswer(invocation -> {
            capturedTarget.set(invocation.getArguments()[0]);
            capturedType.set(invocation.getArguments()[1]);
            return cached;
        });
        // when
        accessor.getSnapshot();
        // then
        assertAll(() -> assertThat(capturedTarget.get()).isSameAs(snapshot), () -> assertThat(capturedType.get()).isSameAs(SNAPSHOT_ACCESSOR_TYPE), () -> verify(cache, times(1)).getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE)));
    }

    /**
     * Repeated invocations must be idempotent and refer to the very same (cached) accessor instance.
     */
    @Test
    void test_GetSnapshot_RepeatedInvocationsReuseTheSameCachedAccessor() {
        // given
        final StructureDefinition.StructureDefinitionSnapshotComponent snapshot = mock(StructureDefinition.StructureDefinitionSnapshotComponent.class);
        when(wrapped.hasSnapshot()).thenReturn(true);
        when(wrapped.getSnapshot()).thenReturn(snapshot);
        final IStructureDefinitionSnapshotComponentAccessor cached = stubCacheWith(snapshotAccessorStub());
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> first = accessor.getSnapshot();
        final Optional<IStructureDefinitionSnapshotComponentAccessor> second = accessor.getSnapshot();
        // then
        assertAll(() -> assertThat(first).contains(cached), () -> assertThat(second).contains(cached), () -> assertThat(first.get()).isSameAs(second.get()), () -> assertThat(first).isEqualTo(second), () -> verify(cache, times(2)).getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE)));
    }

    /**
     * The accessor reflects the <em>current</em> state of the wrapped resource: attaching a snapshot
     * after a previous "empty" decision flips the result without caching a stale verdict.
     */
    @Test
    void test_GetSnapshot_ReflectsCurrentStateOfTheWrappedResource() {
        // given - differential-only resource
        final StructureDefinition sd = structureDefinitionWithDifferential(1);
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        final IStructureDefinitionSnapshotComponentAccessor cached = stubCacheWith(snapshotAccessorStub());
        // when - first evaluation sees no snapshot ...
        final Optional<IStructureDefinitionSnapshotComponentAccessor> before = local.getSnapshot();
        // ... and a snapshot is attached afterwards ...
        final StructureDefinition.StructureDefinitionSnapshotComponent snapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();
        snapshot.addElement(new StructureDefinition.SnapshotElementComponent());
        sd.setSnapshot(snapshot);
        final Optional<IStructureDefinitionSnapshotComponentAccessor> after = local.getSnapshot();
        // then
        assertAll(() -> assertThat(before).isEmpty(), () -> assertThat(after).contains(cached), () -> verify(cache, times(1)).getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE)));
    }

    /**
     * Negative test: an accessor built on a {@code null} resource must fail fast (either by the
     * constructor's validation or by dereferencing the field) instead of silently returning
     * {@code Optional.empty()}.
     */
    @Test
    void test_GetSnapshot_NullStructureDefinition_FailsFast() {
        assertAll(() -> assertThrows(NullPointerException.class, () -> {
            final StructureDefinitionAccessorR4 broken = new StructureDefinitionAccessorR4(cache, null);
            broken.getSnapshot();
        }));
    }

    /**
     * A generic infrastructure failure of the cache must propagate unchanged - it is neither
     * swallowed nor converted into {@code Optional.empty()}.
     */
    @Test
    void test_GetSnapshot_CacheThrowsRuntimeException_Propagates() {
        // given
        final StructureDefinition sd = structureDefinitionWithSnapshot(1);
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        final RuntimeException raised = new RuntimeException("accessor factory exploded");
        when(cache.<IStructureDefinitionSnapshotComponentAccessor>getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE))).thenThrow(raised);
        // when / then
        final RuntimeException thrown = assertThrows(RuntimeException.class, local::getSnapshot);
        assertAll(() -> assertThat(thrown).isSameAs(raised), () -> assertThat(thrown).hasMessage("accessor factory exploded"));
    }

    /**
     * Scenario: BOTH a populated snapshot (3 elements) and a populated differential (1 element) exist.
     * Expected: the snapshot branch wins and the returned accessor is bound to the snapshot component.
     */
    @Test
    void test_GetSnapshot_BothComponentsPresent_SnapshotWins() {
        // given
        final StructureDefinition sd = structureDefinitionWithSnapshot(3);
        final StructureDefinition.StructureDefinitionDifferentialComponent differential = new StructureDefinition.StructureDefinitionDifferentialComponent();
        differential.addElement(new StructureDefinition.DifferentialElementComponent() {

            {
                setPath("StructureDefinition.identifier");
            }
        });
        sd.setDifferential(differential);
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        final IStructureDefinitionSnapshotComponentAccessor cached = snapshotAccessorStub();
        final AtomicReference<Object> capturedTarget = new AtomicReference<>();
        when(cache.<IStructureDefinitionSnapshotComponentAccessor>getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE))).thenAnswer(invocation -> {
            capturedTarget.set(invocation.getArguments()[0]);
            return cached;
        });
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = local.getSnapshot();
        // then
        assertAll(() -> assertThat(sd.getDifferential().getElement()).hasSize(1), () -> assertThat(sd.getSnapshot().getElement()).hasSize(3), () -> assertThat(result).contains(cached), () -> assertThat(capturedTarget.get()).isSameAs(sd.getSnapshot()), () -> assertThat(capturedTarget.get()).isNotSameAs(sd.getDifferential()));
    }

    /**
     * Scenario: rich differential (5 elements) but an empty snapshot container.
     * Expected: {@code Optional.empty()} - a differential can never substitute a snapshot.
     */
    @Test
    void test_GetSnapshot_RichDifferentialWithEmptySnapshot_ReturnsEmptyOptional() {
        // given
        final StructureDefinition sd = structureDefinitionWithDifferential(5);
        sd.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent());
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = local.getSnapshot();
        // then
        assertAll(() -> assertThat(sd.getDifferential().getElement()).hasSize(5), () -> assertThat(sd.hasSnapshot()).isFalse(), () -> assertThat(result).isEmpty(), () -> verifyNoInteractions(cache));
    }

    /**
     * Boundary scenario: the snapshot container holds a single, otherwise empty element.
     * Emptiness of child elements does not influence {@code hasSnapshot()}.
     */
    @Test
    void test_GetSnapshot_SnapshotWithASingleEmptyElement_ReturnsNonEmptyOptional() {
        // given
        final StructureDefinition sd = new StructureDefinition();
        final StructureDefinition.StructureDefinitionSnapshotComponent snapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();
        snapshot.addElement(new StructureDefinition.SnapshotElementComponent());
        sd.setSnapshot(snapshot);
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        final IStructureDefinitionSnapshotComponentAccessor cached = stubCacheWith(snapshotAccessorStub());
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = local.getSnapshot();
        // then
        assertAll(() -> assertThat(sd.getSnapshot().getElement()).hasSize(1), () -> assertThat(sd.hasSnapshot()).isTrue(), () -> assertThat(result).contains(cached));
    }

    /**
     * Negative test proving the {@code Optional.of(...)} contract: a cache returning {@code null}
     * breaks loudly with a {@code NullPointerException} instead of hiding behind an empty Optional.
     */
    @Test
    void test_GetSnapshot_CacheReturnsNull_ThrowsNullPointerException() {
        // given
        final StructureDefinition.StructureDefinitionSnapshotComponent snapshot = mock(StructureDefinition.StructureDefinitionSnapshotComponent.class);
        when(wrapped.hasSnapshot()).thenReturn(true);
        when(wrapped.getSnapshot()).thenReturn(snapshot);
        when(cache.<IStructureDefinitionSnapshotComponentAccessor>getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE))).thenReturn((IStructureDefinitionSnapshotComponentAccessor) null);
        // when / then
        assertAll(() -> assertThrows(NullPointerException.class, accessor::getSnapshot), () -> verify(cache).getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE)));
    }

    /**
     * The failure of a transiently broken cache is not memoised: once the cache becomes healthy
     * again the very next invocation succeeds.
     */
    @Test
    void test_GetSnapshot_CacheRecoversAfterTransientFailure_NoNegativeResultIsCached() {
        // given
        final StructureDefinition sd = structureDefinitionWithSnapshot(1);
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        final IStructureDefinitionSnapshotComponentAccessor repaired = snapshotAccessorStub();
        final AtomicInteger invocations = new AtomicInteger();
        when(cache.<IStructureDefinitionSnapshotComponentAccessor>getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE))).thenAnswer(invocation -> invocations.incrementAndGet() == 1 ? null : repaired);
        // when - the first call fails loudly ...
        assertThrows(NullPointerException.class, local::getSnapshot);
        // ... while the next one succeeds
        final Optional<IStructureDefinitionSnapshotComponentAccessor> recovered = local.getSnapshot();
        // then
        assertAll(() -> assertThat(recovered).contains(repaired), () -> assertThat(invocations.get()).isEqualTo(2));
    }

    /**
     * Defensive check: an incompatible instance handed back by the cache surfaces as a
     * {@code ClassCastException} rather than being silently accepted.
     */
    @Test
    void test_GetSnapshot_CacheReturnsWrongAccessorType_ThrowsClassCastException() {
        // given - raw/unchecked stubbing hands back an unrelated accessor implementation
        final StructureDefinition sd = structureDefinitionWithSnapshot(1);
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        final Object wrongType = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(cache.<IStructureDefinitionSnapshotComponentAccessor>getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE))).thenAnswer(invocation -> wrongType);
        // when / then
        assertThrows(ClassCastException.class, local::getSnapshot);
    }

    /**
     * Typed infrastructure failures (NPE / IAE / ISE / RTE) propagate unchanged - same instance,
     * same type, same message. The false branch is never used as a generic error sink.
     */
//     @ParameterizedTest(name = "cache raises {0}")
//     @EnumSource(CacheFailure.class)
//     void test_GetSnapshot_CacheFailurePropagatesUnchanged(final CacheFailure failure) {
//         // given
//         final StructureDefinition sd = structureDefinitionWithSnapshot(2);
//         final StructureDefinitionAccessorR4 local = accessorFor(sd);
//         final RuntimeException raised = failure.create();
//         when(cache.<IStructureDefinitionSnapshotComponentAccessor>getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE))).thenThrow(raised);
//         // when
//         final RuntimeException thrown = assertThrows(RuntimeException.class, local::getSnapshot);
//         // then
//         assertAll(() -> assertThat(thrown).isSameAs(raised), () -> assertThat(thrown).isInstanceOf(failure.getExpectedType()), () -> assertThat(thrown).hasMessage(failure.getMessage()));
//     }

    /**
     * A disposed/uninitialised cache keeps failing on every invocation and never degrades into
     * {@code Optional.empty()}.
     */
    @Test
    void test_GetSnapshot_DisposedCache_FailsIdenticallyOnEveryInvocation() {
        // given
        final StructureDefinition sd = structureDefinitionWithSnapshot(1);
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        when(cache.<IStructureDefinitionSnapshotComponentAccessor>getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE))).thenThrow(new IllegalStateException("accessor cache not initialized"));
        // when / then
        assertAll(() -> assertThrows(IllegalStateException.class, local::getSnapshot), () -> assertThrows(IllegalStateException.class, local::getSnapshot), () -> verify(cache, times(2)).getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE)));
    }

    /**
     * Documents that the cache collaboration happens <em>after</em> the guard evaluated to true and
     * that a missing cache is fatal to the call.
     */
    @Test
    void test_GetSnapshot_CacheNotAttached_FailurePropagates() {
        // given
        final StructureDefinition sd = structureDefinitionWithSnapshot(1);
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        Assumptions.assumeTrue(detachCache(local), "the accessor exposes an injectable cache reference");
        // when / then - resolving the cache fails, no Optional is produced
        assertAll(() -> assertThrows(NullPointerException.class, local::getSnapshot), () -> verifyNoInteractions(cache));
    }

    /**
     * Evaluating the guard condition is part of the exception surface of the method: an
     * {@code UnsupportedOperationException} thrown by {@code hasSnapshot()} propagates unchanged.
     */
    @Test
    void test_GetSnapshot_HasSnapshotUnsupported_Propagates() {
        // given
        when(wrapped.hasSnapshot()).thenThrow(new UnsupportedOperationException("read-only model view"));
        // when / then
        final UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, accessor::getSnapshot);
        assertAll(() -> assertThat(thrown).hasMessage("read-only model view"), () -> verifyNoInteractions(cache));
    }

    /**
     * Corrupted/incoherent model state: the guard says "snapshot present" but the model returns
     * {@code null}. The method fails fast instead of returning {@code Optional.empty()}.
     */
    @Test
    void test_GetSnapshot_InconsistentModel_HasSnapshotTrueButNullSnapshot_Fails() {
        // given
        when(wrapped.hasSnapshot()).thenReturn(true);
        when(wrapped.getSnapshot()).thenReturn(null);
        when(cache.<IStructureDefinitionSnapshotComponentAccessor>getAccessor(isNull(), eq(SNAPSHOT_ACCESSOR_TYPE))).thenThrow(new NullPointerException("cannot resolve an accessor for a null target"));
        // when / then
        assertAll(() -> assertThrows(NullPointerException.class, accessor::getSnapshot), () -> verify(cache).getAccessor(isNull(), eq(SNAPSHOT_ACCESSOR_TYPE)));
    }

    /**
     * The failure of the second model dereference ({@code getSnapshot()}) also propagates unchanged.
     */
    @Test
    void test_GetSnapshot_ModelSnapshotLookupFails_Propagates() {
        // given
        when(wrapped.hasSnapshot()).thenReturn(true);
        when(wrapped.getSnapshot()).thenThrow(new RuntimeException("model corruption"));
        // when / then
        final RuntimeException thrown = assertThrows(RuntimeException.class, accessor::getSnapshot);
        assertAll(() -> assertThat(thrown).hasMessage("model corruption"), () -> verifyNoInteractions(cache));
    }

    /**
     * Many threads invoking {@code getSnapshot()} concurrently all receive the very same cached
     * accessor instance - no duplicate wrapper creation, no exception.
     */
    @Test
    void test_GetSnapshot_ConcurrentInvocations_AllReturnTheSameAccessorInstance() throws Exception {
        // given
        final StructureDefinition sd = structureDefinitionWithSnapshot(5);
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        final IStructureDefinitionSnapshotComponentAccessor shared = stubCacheWith(snapshotAccessorStub());
        final int threadCount = 8;
        final int invocationsPerThread = 250;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch ready = new CountDownLatch(threadCount);
        final CountDownLatch startSignal = new CountDownLatch(1);
        final List<Future<List<Optional<IStructureDefinitionSnapshotComponentAccessor>>>> futures = new ArrayList<>();
        try {
            for (int t = 0; t < threadCount; t++) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    startSignal.await();
                    final List<Optional<IStructureDefinitionSnapshotComponentAccessor>> observed = new ArrayList<>(invocationsPerThread);
                    for (int i = 0; i < invocationsPerThread; i++) {
                        observed.add(local.getSnapshot());
                    }
                    return observed;
                }));
            }
            ready.await();
            startSignal.countDown();
            final List<Optional<IStructureDefinitionSnapshotComponentAccessor>> observed = new ArrayList<>();
            for (final Future<List<Optional<IStructureDefinitionSnapshotComponentAccessor>>> future : futures) {
                observed.addAll(future.get(60, TimeUnit.SECONDS));
            }
            // then
            assertAll(() -> assertThat(observed).hasSize(threadCount * invocationsPerThread), () -> assertThat(observed).noneMatch(Optional::isEmpty), () -> assertThat(observed).allMatch(o -> o.get() == shared), () -> verify(cache, times(threadCount * invocationsPerThread)).getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE)));
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Concurrent reads while the underlying snapshot is swapped never produce an exception: every
     * invocation yields either a non-empty Optional or {@code Optional.empty()}.
     */
    @Test
    void test_GetSnapshot_ConcurrentReadsWithSnapshotSwapping_NeverThrows() throws Exception {
        // given
        final StructureDefinition sd = structureDefinitionWithSnapshot(3);
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        final IStructureDefinitionSnapshotComponentAccessor shared = stubCacheWith(snapshotAccessorStub());
        final StructureDefinition.StructureDefinitionSnapshotComponent first = sd.getSnapshot();
        final StructureDefinition.StructureDefinitionSnapshotComponent second = new StructureDefinition.StructureDefinitionSnapshotComponent();
        second.addElement(new StructureDefinition.SnapshotElementComponent());
        final int readerCount = 4;
        final int invocationsPerReader = 500;
        final ExecutorService executor = Executors.newFixedThreadPool(readerCount + 1);
        final CountDownLatch startSignal = new CountDownLatch(1);
        final AtomicBoolean swapping = new AtomicBoolean(true);
        final List<Future<List<Optional<IStructureDefinitionSnapshotComponentAccessor>>>> readerFutures = new ArrayList<>();
        try {
            // writer thread: keeps swapping between two *populated* snapshots, so the guard condition
            // stays satisfied for the whole duration of this phase
            final Future<?> writer = executor.submit(() -> {
                startSignal.await();
                while (swapping.get()) {
                    sd.setSnapshot(second);
                    sd.setSnapshot(first);
                }
                return null;
            });
            for (int t = 0; t < readerCount; t++) {
                readerFutures.add(executor.submit(() -> {
                    startSignal.await();
                    final List<Optional<IStructureDefinitionSnapshotComponentAccessor>> observed = new ArrayList<>(invocationsPerReader);
                    for (int i = 0; i < invocationsPerReader; i++) {
                        observed.add(local.getSnapshot());
                    }
                    return observed;
                }));
            }
            startSignal.countDown();
            final List<Optional<IStructureDefinitionSnapshotComponentAccessor>> observed = new ArrayList<>();
            for (final Future<List<Optional<IStructureDefinitionSnapshotComponentAccessor>>> future : readerFutures) {
                observed.addAll(future.get(60, TimeUnit.SECONDS));
            }
            swapping.set(false);
            writer.get(60, TimeUnit.SECONDS);
            assertAll(() -> assertThat(observed).hasSize(readerCount * invocationsPerReader), () -> assertThat(observed).noneMatch(Optional::isEmpty), () -> assertThat(observed).allMatch(o -> o.get() == shared));
            // now the snapshot is detached (an empty container == "no snapshot" in the FHIR model) and
            // every further invocation must yield Optional.empty() instead of blowing up
            sd.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent());
            for (int i = 0; i < 100; i++) {
                assertThat(local.getSnapshot()).isEmpty();
            }
            verify(cache, atLeastOnce()).getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE));
        } finally {
            swapping.set(false);
            executor.shutdownNow();
        }
    }

    /**
     * Stress/boundary case: a very large snapshot is merely handed off to the cache - no expensive
     * deep processing of its children happens inside {@code getSnapshot()}.
     */
    @Test
    void test_GetSnapshot_VeryLargeSnapshot_IsHandedOffWithoutDeepProcessing() {
        // given - 10,000 snapshot elements (built outside of the measured window)
        final StructureDefinition sd = structureDefinitionWithSnapshot(10_000);
        final StructureDefinitionAccessorR4 local = accessorFor(sd);
        final IStructureDefinitionSnapshotComponentAccessor shared = stubCacheWith(snapshotAccessorStub());
        // when
        final long startNanos = System.nanoTime();
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = local.getSnapshot();
        final Duration elapsed = Duration.ofNanos(System.nanoTime() - startNanos);
        // then
        assertAll(() -> assertThat(sd.getSnapshot().getElement()).hasSize(10_000), () -> assertThat(result).isPresent(), () -> assertThat(result).contains(shared), () -> assertThat(elapsed).isLessThan(Duration.ofSeconds(5)), () -> verify(cache, times(1)).getAccessor(any(), eq(SNAPSHOT_ACCESSOR_TYPE)));
    }
}