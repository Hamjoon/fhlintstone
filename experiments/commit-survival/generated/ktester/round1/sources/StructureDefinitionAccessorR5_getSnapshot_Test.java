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
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import ca.uhn.fhir.context.FhirContext;
import de.fhlintstone.accessors.IAccessorCache;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR5_getSnapshot_Test {

    /**
     * The wrapped (mocked) FHIR model object.
     */
    private static StructureDefinition wrapped;

    /**
     * The dependency (accessor cache / factory).
     */
    private static IAccessorCache cache;

    /**
     * The object under test.
     */
    private static StructureDefinitionAccessorR5 accessor;

    /**
     * The mocked snapshot component of the wrapped resource.
     */
    private static StructureDefinitionSnapshotComponent snapshot;

    /**
     * The mocked accessor that is expected to be handed out by the cache.
     */
    private static IStructureDefinitionSnapshotComponentAccessor snapshotAccessor;

    /**
     * Optional helper for verifying interactions with statically created mocks.
     */
    private MockedStatic<?> unusedStaticMock;

    /**
     * Realistic R5 StructureDefinition document carrying a 'snapshot' section.
     */
    private static final String SD_JSON_WITH_SNAPSHOT = "{" + "  \"resourceType\": \"StructureDefinition\"," + "  \"url\": \"http://hl7.org/fhir/StructureDefinition/example-patient\"," + "  \"name\": \"ExamplePatient\"," + "  \"status\": \"active\"," + "  \"kind\": \"complex-type\"," + "  \"abstract\": false," + "  \"type\": \"Patient\"," + "  \"baseDefinition\": \"http://hl7.org/fhir/StructureDefinition/Patient\"," + "  \"differential\": { \"element\": [ { \"id\": \"ExamplePatient\", \"path\": \"ExamplePatient\" } ] }," + "  \"snapshot\": { \"element\": [ { \"id\": \"ExamplePatient\", \"path\": \"ExamplePatient\" } ] }" + "}";

    /**
     * Realistic R5 StructureDefinition document carrying ONLY a 'differential' section.
     */
    private static final String SD_JSON_WITHOUT_SNAPSHOT = "{" + "  \"resourceType\": \"StructureDefinition\"," + "  \"url\": \"http://hl7.org/fhir/StructureDefinition/example-patient-diff\"," + "  \"name\": \"ExamplePatientDiff\"," + "  \"status\": \"active\"," + "  \"kind\": \"complex-type\"," + "  \"abstract\": false," + "  \"type\": \"Patient\"," + "  \"baseDefinition\": \"http://hl7.org/fhir/StructureDefinition/Patient\"," + "  \"differential\": { \"element\": [ { \"id\": \"ExamplePatientDiff\", \"path\": \"ExamplePatientDiff\" } ] }" + "}";

    @BeforeEach
    void setupBeforeEach() {
        // given: a wrapped StructureDefinition and an accessor cache
        wrapped = mock(StructureDefinition.class);
        cache = mock(IAccessorCache.class);
        snapshot = mock(StructureDefinitionSnapshotComponent.class);
        snapshotAccessor = mock(IStructureDefinitionSnapshotComponentAccessor.class);
        // given: the object under test
        accessor = new StructureDefinitionAccessorR5(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        wrapped = null;
        cache = null;
        snapshot = null;
        snapshotAccessor = null;
        accessor = null;
        if (unusedStaticMock != null) {
            unusedStaticMock.close();
            unusedStaticMock = null;
        }
    }

    /**
     * Makes the wrapped resource report an existing snapshot component.
     */
    private void givenResourceWithSnapshot() {
        doReturn(true).when(wrapped).hasSnapshot();
        doReturn(snapshot).when(wrapped).getSnapshot();
    }

    /**
     * Makes the wrapped resource report the absence of a snapshot component.
     */
    private void givenResourceWithoutSnapshot() {
        doReturn(false).when(wrapped).hasSnapshot();
    }

    /**
     * Stubs the cache so that the snapshot component resolves to {@link #snapshotAccessor}.
     */
    private void givenCacheReturnsSnapshotAccessor() {
        when(cache.getAccessor(eq(snapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenReturn(snapshotAccessor);
    }

    /**
     * Small helper isolating the invocation of the method under test.
     */
    private Optional<IStructureDefinitionSnapshotComponentAccessor> assertDoesNotThrowOnGetSnapshot() {
        return org.junit.jupiter.api.Assertions.assertDoesNotThrow(accessor::getSnapshot);
    }

    @Test
    @DisplayName("getSnapshot() returns an empty Optional if the wrapped resource has no snapshot")
    void test_GetSnapshot_WithoutSnapshot() {
        // given
        when(wrapped.hasSnapshot()).thenReturn(false);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then
        assertAll(() -> assertNotNull(result, "The result must never be null."), () -> assertTrue(result.isEmpty(), "An empty Optional is expected."), () -> verify(wrapped).hasSnapshot(), () -> verify(wrapped, never()).getSnapshot(), () -> verifyNoInteractions(cache));
    }

    @Test
    @DisplayName("getSnapshot() returns the cached accessor if the wrapped resource has a snapshot")
    void test_GetSnapshot_WithSnapshot() {
        // given
        when(wrapped.hasSnapshot()).thenReturn(true);
        when(wrapped.getSnapshot()).thenReturn(snapshot);
        when(cache.getAccessor(eq(snapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenReturn(snapshotAccessor);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then
        assertAll(() -> assertNotNull(result, "The result must never be null."), () -> assertThat(result).contains(snapshotAccessor), () -> verify(wrapped).hasSnapshot(), () -> verify(wrapped).getSnapshot(), () -> verify(cache).getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    @DisplayName("getSnapshot() forwards the very same snapshot component to the cache")
    void test_GetSnapshot_DelegatesSnapshotToCache() {
        // given
        final StructureDefinitionSnapshotComponent otherSnapshot = mock(StructureDefinitionSnapshotComponent.class);
        final IStructureDefinitionSnapshotComponentAccessor otherAccessor = mock(IStructureDefinitionSnapshotComponentAccessor.class);
        doReturn(true).when(wrapped).hasSnapshot();
        doReturn(otherSnapshot).when(wrapped).getSnapshot();
        when(cache.getAccessor(otherSnapshot, IStructureDefinitionSnapshotComponentAccessor.class)).thenReturn(otherAccessor);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> first = accessor.getSnapshot();
        final Optional<IStructureDefinitionSnapshotComponentAccessor> second = accessor.getSnapshot();
        // then
        assertAll(() -> assertThat(first).contains(otherAccessor), () -> assertThat(second).isEqualTo(first), () -> verify(cache, times(2)).getAccessor(otherSnapshot, IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    @DisplayName("getSnapshot() queries the cache exactly once with the raw snapshot instance and the exact view type")
    void test_GetSnapshot_DelegationContract() {
        // given
        givenResourceWithSnapshot();
        givenCacheReturnsSnapshotAccessor();
        // when
        accessor.getSnapshot();
        // then: the raw HAPI snapshot object is passed unchanged together with the precise view type token
        final ArgumentCaptor<Object> sourceCaptor = ArgumentCaptor.forClass(Object.class);
        assertAll(() -> verify(cache, times(1)).getAccessor(sourceCaptor.capture(), eq(IStructureDefinitionSnapshotComponentAccessor.class)), () -> assertThat(sourceCaptor.getValue()).isSameAs(snapshot), () -> assertThat(IStructureDefinitionSnapshotComponentAccessor.class).isInterface().isNotEqualTo(Object.class));
    }

    @Test
    @DisplayName("getSnapshot() fails fast with a NullPointerException when the cache answers with null")
    void test_GetSnapshot_CacheReturnsNull_ThrowsNullPointerException() {
        // given: the resource HAS a snapshot but the cache knows no accessor for it
        givenResourceWithSnapshot();
        when(cache.getAccessor(eq(snapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenReturn(null);
        // when / then: Optional.of(...) rejects null -> fail fast, no Optional.empty() fallback
        assertThrows(NullPointerException.class, accessor::getSnapshot);
        verify(cache).getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class);
    }

    @Test
    @DisplayName("getSnapshot() never consults the accessor cache when no snapshot exists")
    void test_GetSnapshot_WithoutSnapshot_NeverConsultsCache() {
        // given
        givenResourceWithoutSnapshot();
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then
        assertAll(() -> assertThat(result).isEmpty(), () -> verify(cache, never()).getAccessor(any(), any()), () -> verifyNoInteractions(cache));
    }

    @Test
    @DisplayName("getSnapshot() returns an empty Optional for a differential-only resource without dereferencing null")
    void test_GetSnapshot_DifferentialOnlyResource_ReturnsEmptyOptional() {
        // given: a resource that carries a differential only - the snapshot element stays null
        givenResourceWithoutSnapshot();
        doReturn(null).when(wrapped).getSnapshot();
        // when / then: no NullPointerException, just an empty Optional
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = assertDoesNotThrowOnGetSnapshot();
        assertAll(() -> assertNotNull(result), () -> assertThat(result).isEmpty(), () -> verifyNoInteractions(cache));
    }

    @Test
    @DisplayName("getSnapshot() is side-effect free: the wrapped resource is neither mutated nor over-read")
    void test_GetSnapshot_IsSideEffectFree() {
        // given
        givenResourceWithSnapshot();
        givenCacheReturnsSnapshotAccessor();
        // when
        accessor.getSnapshot();
        // then: only presence detection and snapshot retrieval happened on the wrapped resource
        assertAll(() -> verify(wrapped, times(1)).hasSnapshot(), () -> verify(wrapped, times(1)).getSnapshot(), () -> verifyNoMoreInteractions(wrapped));
    }

    @Test
    @DisplayName("getSnapshot() is independent from the resolution of the other component accessors")
    void test_GetSnapshot_DoesNotAffectOtherAccessors() {
        // given
        givenResourceWithSnapshot();
        givenCacheReturnsSnapshotAccessor();
        // when: read the snapshot, then touch another component accessor, then read the snapshot again
        final Optional<IStructureDefinitionSnapshotComponentAccessor> before = accessor.getSnapshot();
        accessor.getDifferential();
        final Optional<IStructureDefinitionSnapshotComponentAccessor> after = accessor.getSnapshot();
        // then
        assertAll(() -> assertThat(before).containsSame(snapshotAccessor), () -> assertThat(after).containsSame(snapshotAccessor), () -> verify(cache, times(2)).getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    @DisplayName("the wrapped StructureDefinition participates in the equality semantics of the accessor")
    void test_GetSnapshot_AccessorEqualitySemantics() {
        // given: two accessors sharing the very same wrapped resource ...
        final StructureDefinitionAccessorR5 sameResourceAccessor = new StructureDefinitionAccessorR5(cache, wrapped);
        // ... and one wrapping a completely different resource
        final StructureDefinitionAccessorR5 otherResourceAccessor = new StructureDefinitionAccessorR5(cache, mock(StructureDefinition.class));
        // when / then
        assertAll(() -> assertThat(accessor).isEqualTo(sameResourceAccessor), () -> assertThat(accessor.hashCode()).isEqualTo(sameResourceAccessor.hashCode()), () -> assertNotEquals(accessor, otherResourceAccessor));
    }

    @Test
    @DisplayName("an existing but EMPTY snapshot element is still considered present and never inspected")
    void test_GetSnapshot_EmptySnapshotElement_IsStillPresent() {
        // given: the snapshot component exists but carries no information at all
        givenResourceWithSnapshot();
        givenCacheReturnsSnapshotAccessor();
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then: presence is decided by hasSnapshot() only - the content is never touched
        assertAll(() -> assertThat(result).containsSame(snapshotAccessor), () -> verifyNoInteractions(snapshot));
    }

    @Test
    @DisplayName("the amount of snapshot content does not influence the number of cache lookups")
    void test_GetSnapshot_ContentSizeIrrelevant_SingleCacheLookup() {
        // given: a (potentially huge) snapshot component - its content is opaque for the method under test
        givenResourceWithSnapshot();
        givenCacheReturnsSnapshotAccessor();
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then: exactly one delegation, no iteration, no copying
        assertAll(() -> assertThat(result).containsSame(snapshotAccessor), () -> verify(cache, times(1)).getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class), () -> verifyNoInteractions(snapshot));
    }

    @Test
    @DisplayName("getSnapshot() works on a structurally incomplete resource carrying only a snapshot")
    void test_GetSnapshot_OnlySnapshotSet_NoValidationPerformed() {
        // given: nothing else is stubbed - url/name/type/differential/extensions are all 'absent'
        givenResourceWithSnapshot();
        givenCacheReturnsSnapshotAccessor();
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then: no validation, no invariant exception, no null dereference
        assertAll(() -> assertThat(result).containsSame(snapshotAccessor), () -> verify(wrapped, times(1)).hasSnapshot(), () -> verify(wrapped, times(1)).getSnapshot(), () -> verifyNoMoreInteractions(wrapped));
    }

    @Test
    @DisplayName("exceptions raised by the cache are propagated unchanged")
    void test_GetSnapshot_CacheThrowsIllegalState_Propagated() {
        // given
        givenResourceWithSnapshot();
        when(cache.getAccessor(eq(snapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenThrow(new IllegalStateException("no accessor registered"));
        // when / then: no try/catch handling inside getSnapshot()
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, accessor::getSnapshot);
        assertAll(() -> assertThat(thrown).hasMessage("no accessor registered"), () -> verify(cache).getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    @DisplayName("getSnapshot() trusts the cache and hands back its result verbatim")
    void test_GetSnapshot_ReturnsCacheResultVerbatim() {
        // given: an accessor created for a DIFFERENT resource - the method performs no verification
        final IStructureDefinitionSnapshotComponentAccessor foreignAccessor = mock(IStructureDefinitionSnapshotComponentAccessor.class);
        givenResourceWithSnapshot();
        when(cache.getAccessor(eq(snapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenReturn(foreignAccessor);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then
        assertAll(() -> assertThat(result).isPresent(), () -> assertThat(result.get()).isSameAs(foreignAccessor));
    }

    @Test
    @DisplayName("getSnapshot() requests exactly the snapshot component view type from the cache")
    void test_GetSnapshot_RequestsExactViewType() {
        // given
        givenResourceWithSnapshot();
        givenCacheReturnsSnapshotAccessor();
        // when
        accessor.getSnapshot();
        // then: the view type token is the snapshot component accessor - not Object, not a supertype
        final ArgumentCaptor<Object> sourceCaptor = ArgumentCaptor.forClass(Object.class);
        verify(cache).getAccessor(sourceCaptor.capture(), eq(IStructureDefinitionSnapshotComponentAccessor.class));
        assertAll(() -> assertThat(sourceCaptor.getValue()).isSameAs(wrapped.getSnapshot()), () -> assertThat(IStructureDefinitionSnapshotComponentAccessor.class).isNotEqualTo(Object.class).isNotEqualTo(IStructureDefinitionSnapshotComponentAccessor.class.getSuperclass()));
    }

    @Test
    @DisplayName("presence is evaluated on EVERY invocation - no defensive copy at construction time")
    void test_GetSnapshot_EvaluatesPresenceOnEveryInvocation() {
        // given: the resource gains its snapshot AFTER the accessor has been constructed
        when(wrapped.hasSnapshot()).thenReturn(false, true);
        doReturn(snapshot).when(wrapped).getSnapshot();
        givenCacheReturnsSnapshotAccessor();
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> beforeMutation = accessor.getSnapshot();
        final Optional<IStructureDefinitionSnapshotComponentAccessor> afterMutation = accessor.getSnapshot();
        // then
        assertAll(() -> assertThat(beforeMutation).isEmpty(), () -> assertThat(afterMutation).containsSame(snapshotAccessor));
    }

    @Test
    @DisplayName("the CURRENT snapshot instance - not a stale one - is forwarded to the cache")
    void test_GetSnapshot_ForwardsCurrentSnapshotInstance() {
        // given
        final StructureDefinitionSnapshotComponent firstSnapshot = mock(StructureDefinitionSnapshotComponent.class);
        final StructureDefinitionSnapshotComponent secondSnapshot = mock(StructureDefinitionSnapshotComponent.class);
        final IStructureDefinitionSnapshotComponentAccessor firstAccessor = mock(IStructureDefinitionSnapshotComponentAccessor.class);
        final IStructureDefinitionSnapshotComponentAccessor secondAccessor = mock(IStructureDefinitionSnapshotComponentAccessor.class);
        doReturn(true).when(wrapped).hasSnapshot();
        doReturn(firstSnapshot).when(wrapped).getSnapshot();
        when(cache.getAccessor(eq(firstSnapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenReturn(firstAccessor);
        // when: the resource is updated in place between the two invocations
        final Optional<IStructureDefinitionSnapshotComponentAccessor> first = accessor.getSnapshot();
        doReturn(secondSnapshot).when(wrapped).getSnapshot();
        when(cache.getAccessor(eq(secondSnapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenReturn(secondAccessor);
        final Optional<IStructureDefinitionSnapshotComponentAccessor> second = accessor.getSnapshot();
        // then
        assertAll(() -> assertThat(first).containsSame(firstAccessor), () -> assertThat(second).containsSame(secondAccessor), () -> verify(cache).getAccessor(same(firstSnapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class)), () -> verify(cache).getAccessor(same(secondSnapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class)));
    }

    @Test
    @DisplayName("accessors sharing a cache resolve their OWN snapshot without cross-talk")
    void test_GetSnapshot_SharedCache_TwoInstances_NoCrossTalk() {
        // given
        final StructureDefinition otherResource = mock(StructureDefinition.class);
        final StructureDefinitionSnapshotComponent otherSnapshot = mock(StructureDefinitionSnapshotComponent.class);
        final IStructureDefinitionSnapshotComponentAccessor otherAccessor = mock(IStructureDefinitionSnapshotComponentAccessor.class);
        final StructureDefinitionAccessorR5 otherUnderTest = new StructureDefinitionAccessorR5(cache, otherResource);
        givenResourceWithSnapshot();
        givenCacheReturnsSnapshotAccessor();
        doReturn(true).when(otherResource).hasSnapshot();
        doReturn(otherSnapshot).when(otherResource).getSnapshot();
        when(cache.getAccessor(eq(otherSnapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenReturn(otherAccessor);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> mine = accessor.getSnapshot();
        final Optional<IStructureDefinitionSnapshotComponentAccessor> theirs = otherUnderTest.getSnapshot();
        // then
        assertAll(() -> assertThat(mine).containsSame(snapshotAccessor), () -> assertThat(theirs).containsSame(otherAccessor), () -> assertThat(mine.get()).isNotSameAs(theirs.get()), () -> verify(cache, times(2)).getAccessor(any(), eq(IStructureDefinitionSnapshotComponentAccessor.class)));
    }

    @Test
    @DisplayName("concurrent invocations all return the same accessor without races")
    void test_GetSnapshot_ConcurrentInvocations_ReturnSameAccessor() throws InterruptedException {
        // given
        givenResourceWithSnapshot();
        givenCacheReturnsSnapshotAccessor();
        final int threadCount = 8;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final CountDownLatch endGate = new CountDownLatch(threadCount);
        final List<Optional<IStructureDefinitionSnapshotComponentAccessor>> results = Collections.synchronizedList(new ArrayList<>());
        final List<Throwable> failures = Collections.synchronizedList(new ArrayList<>());
        try {
            for (int i = 0; i < threadCount; i++) {
                executor.execute(() -> {
                    try {
                        startGate.await();
                        results.add(accessor.getSnapshot());
                    } catch (Throwable t) {
                        failures.add(t);
                    } finally {
                        endGate.countDown();
                    }
                });
            }
            startGate.countDown();
            assertTrue(endGate.await(15, TimeUnit.SECONDS), "All threads must terminate in time.");
        } finally {
            executor.shutdownNow();
        }
        // then
        assertAll(() -> assertThat(failures).isEmpty(), () -> assertThat(results).hasSize(threadCount), () -> assertThat(results).allMatch(Optional::isPresent), () -> assertThat(results).allMatch(o -> o.get() == snapshotAccessor));
    }

    @Test
    @DisplayName("getSnapshot() resolves the snapshot of a genuinely parsed R5 StructureDefinition")
    void test_GetSnapshot_RealParsedResourceWithSnapshot() {
        // given: a real, deserialized FHIR resource instead of a hand-built/mock object
        final StructureDefinition parsed = (StructureDefinition) FhirContext.forR5().newJsonParser().parseResource(SD_JSON_WITH_SNAPSHOT);
        final StructureDefinitionAccessorR5 realAccessor = new StructureDefinitionAccessorR5(cache, parsed);
        when(cache.getAccessor(any(), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenReturn(snapshotAccessor);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = realAccessor.getSnapshot();
        // then
        assertAll(() -> assertThat(parsed.hasSnapshot()).isTrue(), () -> assertThat(result).containsSame(snapshotAccessor));
    }

    @Test
    @DisplayName("getSnapshot() returns an empty Optional for a parsed resource lacking a 'snapshot' key")
    void test_GetSnapshot_RealParsedResourceWithoutSnapshot() {
        // given
        final StructureDefinition parsed = (StructureDefinition) FhirContext.forR5().newJsonParser().parseResource(SD_JSON_WITHOUT_SNAPSHOT);
        final StructureDefinitionAccessorR5 realAccessor = new StructureDefinitionAccessorR5(cache, parsed);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = realAccessor.getSnapshot();
        // then: absence of the serialized 'snapshot' maps onto the empty branch
        assertAll(() -> assertThat(parsed.hasSnapshot()).isFalse(), () -> assertThat(result).isEmpty(), () -> verifyNoInteractions(cache));
    }

    @Test
    @DisplayName("a null StructureDefinition fails fast with a NullPointerException")
    void test_GetSnapshot_NullStructureDefinition_ThrowsNullPointerException() {
        // given: presence detection is delegated without any null guard
        lenient().when(wrapped.hasSnapshot()).thenReturn(true);
        // when / then: either the constructor or the first invocation rejects the null resource
        assertAll(() -> assertThrows(NullPointerException.class, () -> {
            final StructureDefinitionAccessorR5 nullResourceAccessor = new StructureDefinitionAccessorR5(cache, null);
            nullResourceAccessor.getSnapshot();
        }), () -> verifyNoInteractions(cache));
    }

    @Test
    @DisplayName("an exception raised by hasSnapshot() is propagated unchanged")
    void test_GetSnapshot_HasSnapshotThrows_Propagated() {
        // given: the presence detection itself blows up
        doThrow(new RuntimeException("corrupt resource")).when(wrapped).hasSnapshot();
        // when / then
        final RuntimeException thrown = assertThrows(RuntimeException.class, accessor::getSnapshot);
        assertAll(() -> assertThat(thrown).hasMessage("corrupt resource"), () -> verify(cache, never()).getAccessor(any(), any()), () -> verifyNoInteractions(cache));
    }

    @Test
    @DisplayName("an inconsistent resource (snapshot present == true, snapshot == null) is forwarded as-is")
    void test_GetSnapshot_InconsistentResource_NullSnapshotForwardedToCache() {
        // given
        doReturn(true).when(wrapped).hasSnapshot();
        doReturn(null).when(wrapped).getSnapshot();
        when(cache.getAccessor(isNull(), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenReturn(snapshotAccessor);
        // when
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then: no defensive null check - the cache owns the null-handling responsibility
        assertAll(() -> assertThat(result).containsSame(snapshotAccessor), () -> verify(cache).getAccessor(isNull(), eq(IStructureDefinitionSnapshotComponentAccessor.class)));
    }

    @Test
    @DisplayName("a missing cache reference leads to a NullPointerException at the receiver of getAccessor(...)")
    void test_GetSnapshot_MissingCache_ThrowsNullPointerException() {
        // given: the cache OBJECT itself is unavailable
        lenient().when(wrapped.hasSnapshot()).thenReturn(true);
        lenient().doReturn(snapshot).when(wrapped).getSnapshot();
        // when / then: NPE originates from the null receiver, not from Optional.of(null)
        assertThrows(NullPointerException.class, () -> {
            final StructureDefinitionAccessorR5 noCacheAccessor = new StructureDefinitionAccessorR5(null, wrapped);
            noCacheAccessor.getSnapshot();
        });
    }

    @Test
    @DisplayName("even Errors raised by the cache escape getSnapshot() verbatim")
    void test_GetSnapshot_CacheThrowsError_Propagated() {
        // given
        givenResourceWithSnapshot();
        when(cache.getAccessor(eq(snapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenThrow(new AssertionError("fatal cache corruption"));
        // when / then: no broad 'catch (Throwable)' handling exists
        final AssertionError thrown = assertThrows(AssertionError.class, accessor::getSnapshot);
        assertAll(() -> assertThat(thrown).hasMessage("fatal cache corruption"), () -> verify(cache).getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    @DisplayName("a foreign (wrongly typed) cache answer surfaces as a ClassCastException")
    void test_GetSnapshot_CacheReturnsForeignObject_ThrowsClassCastException() {
        // given: the cache answers with a plain Object - erasure defers the failure to the checkcast site
        givenResourceWithSnapshot();
        doReturn(new Object()).when(cache).getAccessor(eq(snapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class));
        // when / then: no wrongly typed Optional ever reaches the caller
        assertThrows(ClassCastException.class, accessor::getSnapshot);
    }

    @Test
    @DisplayName("a mis-wired differential accessor is rejected by the implicit cast, not leaked")
    void test_GetSnapshot_CacheReturnsDifferentialAccessor_ThrowsClassCastException() {
        // given
        final IStructureDefinitionDifferentialComponentAccessor differentialAccessor = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        givenResourceWithSnapshot();
        doReturn(differentialAccessor).when(cache).getAccessor(eq(snapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class));
        // when / then
        assertThrows(ClassCastException.class, accessor::getSnapshot);
    }

    @Test
    @DisplayName("a broken but correctly typed accessor is wrapped without being touched (lazy evaluation)")
    void test_GetSnapshot_BrokenButTypedAccessor_IsReturnedUntouched() {
        // given: a proxy that explodes on EVERY method invocation
        final IStructureDefinitionSnapshotComponentAccessor explodingProxy = (IStructureDefinitionSnapshotComponentAccessor) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] { IStructureDefinitionSnapshotComponentAccessor.class }, (proxy, method, args) -> {
            throw new UnsupportedOperationException("broken accessor: " + method.getName());
        });
        givenResourceWithSnapshot();
        when(cache.getAccessor(eq(snapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenReturn(explodingProxy);
        // when: getSnapshot() only resolves and wraps - it never interacts with the returned accessor
        final Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();
        // then
        assertAll(() -> assertThat(result).containsSame(explodingProxy), () -> verifyNoInteractions(snapshot));
    }

    @Test
    @DisplayName("a transient cache failure does not poison the accessor - the next call recovers")
    void test_GetSnapshot_TransientCacheFailure_AccessorRemainsUsable() {
        // given
        givenResourceWithSnapshot();
        when(cache.getAccessor(eq(snapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenThrow(new IllegalStateException("transient failure")).thenReturn(snapshotAccessor);
        // when / then
        assertAll(() -> assertThrows(IllegalStateException.class, accessor::getSnapshot), () -> assertThat(accessor.getSnapshot()).containsSame(snapshotAccessor), () -> verify(cache, times(2)).getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    @DisplayName("after a fail-fast NPE the accessor stays usable and its identity semantics are intact")
    void test_GetSnapshot_AfterNullCacheResult_AccessorRemainsUsable() {
        // given
        givenResourceWithSnapshot();
        when(cache.getAccessor(eq(snapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenReturn(null).thenReturn(snapshotAccessor);
        // when / then
        final StructureDefinitionAccessorR5 copy = new StructureDefinitionAccessorR5(cache, wrapped);
        assertAll(() -> assertThrows(NullPointerException.class, accessor::getSnapshot), () -> assertThat(accessor.getSnapshot()).containsSame(snapshotAccessor), () -> assertThat(accessor).isEqualTo(copy), () -> assertThat(accessor.hashCode()).isEqualTo(copy.hashCode()));
    }

    @ParameterizedTest(name = "persistent cache failure stays deterministic over {0} invocation(s)")
    @ValueSource(ints = { 1, 2, 3, 5 })
    @DisplayName("repeated invocations under persistent cache failure behave deterministically")
    void test_GetSnapshot_PersistentCacheFailure_IsDeterministic(final int invocations) {
        // given
        final IllegalStateException failure = new IllegalStateException("always failing");
        givenResourceWithSnapshot();
        when(cache.getAccessor(eq(snapshot), eq(IStructureDefinitionSnapshotComponentAccessor.class))).thenThrow(failure);
        // when / then: same exception instance every time, exactly one lookup per invocation
        for (int i = 0; i < invocations; i++) {
            assertThrows(IllegalStateException.class, accessor::getSnapshot);
        }
        assertAll(() -> verify(cache, times(invocations)).getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class), () -> verify(wrapped, times(invocations)).hasSnapshot(), () -> verify(wrapped, times(invocations)).getSnapshot(), () -> verifyNoMoreInteractions(wrapped));
    }
}