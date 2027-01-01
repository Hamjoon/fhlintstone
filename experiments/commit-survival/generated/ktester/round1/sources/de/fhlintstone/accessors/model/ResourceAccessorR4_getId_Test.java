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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Resource;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4.model.Encounter;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Practitioner;

@ExtendWith(MockitoExtension.class)
class ResourceAccessorR4_getId_Test {

    /**
     * Identifier that is used by the wrapped resource in the positive test case.
     */
    private static final String LOREM_IPSUM = "Lorem ipsum";

    /**
     * Dependency of the class under test (accessor cache / factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The wrapped FHIR resource (collaborator of the class under test).
     */
    @Mock
    private Resource resource;

    /**
     * Instance under test.
     */
    private ResourceAccessorR4 accessor;

    /**
     * Number of iterations used by the concurrency stress test.
     */
    private static final int CONCURRENCY_ITERATIONS = 10_000;

    /**
     * Id value toggled by the writer thread of the concurrency stress test.
     */
    private static final String LIVE_ID = "live";

    /**
     * Resource implementation that always claims to carry a fixed id (polymorphic dispatch fixture).
     */
    private static class AlwaysIdentifiedResource extends Patient {

        private static final long serialVersionUID = 1L;

        @Override
        public boolean hasId() {
            return true;
        }

        @Override
        public String getId() {
            return "custom-9";
        }
    }

    /**
     * Resource implementation that refuses to expose ids at all (failure-path fixture).
     */
    private static class ReadOnlyResource extends Patient {

        private static final long serialVersionUID = 1L;

        @Override
        public boolean hasId() {
            throw new UnsupportedOperationException("read-only resource");
        }
    }

    /**
     * Resource implementation that calls back into the accessor - documents the missing recursion guard.
     */
    private static class ReentrantResource extends Patient {

        private static final long serialVersionUID = 1L;

        private final transient AtomicReference<ResourceAccessorR4> accessorRef = new AtomicReference<>();

        void bind(final ResourceAccessorR4 accessorToCall) {
            this.accessorRef.set(accessorToCall);
        }

        @Override
        public String getId() {
            final ResourceAccessorR4 bound = this.accessorRef.get();
            return (bound == null) ? null : bound.getId().orElse(null);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a mocked cache and a mocked (wrapped) resource ...
        assertNotNull(cache);
        assertNotNull(resource);
        // ... which are combined into the instance under test.
        accessor = new ResourceAccessorR4(cache, resource);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the references of the current test and reset the mocks so that
        // no stubbing leaks into another test.
        accessor = null;
        reset(resource, cache);
    }

    static Stream<Arguments> resourcesHavingAnId() {
        return // valid FHIR id characters must survive untouched
        Stream.// valid FHIR id characters must survive untouched
        of(// valid FHIR id characters must survive untouched
        Arguments.of(patientWithId("patient-123"), "patient-123"), // valid FHIR id characters must survive untouched
        Arguments.of(observationWithId("obs-0000000001"), "obs-0000000001"), // a fully qualified (type prefixed) id is returned unchanged
        Arguments.of(patientWithId("a-b_c.1:2#3"), "a-b_c.1:2#3"), Arguments.of(patientWithId("Patient/42"), "Patient/42"));
    }

    static Stream<Arguments> resourcesWithoutAnId() {
        // id never assigned (null)
        final Patient withoutId = new Patient();
        // HAPI treats an empty-string id as "no id" (hasId() == false)
        final Observation withEmptyId = observationWithId("");
        // id assigned and then explicitly reset to null
        final Patient cleared = patientWithId("temporary");
        cleared.setId((String) null);
        return Stream.of(Arguments.of(withoutId, "id was never set"), Arguments.of(withEmptyId, "id was set to the empty string"), Arguments.of(cleared, "id was explicitly reset to null"));
    }

    static Stream<Arguments> boundaryIdValues() {
        return // single blank space is NOT "missing"
        Stream.// single blank space is NOT "missing"
        of(// spaces and tab characters
        Arguments.of(" "), // FHIR R4 maximum logical id length
        Arguments.of("  \t "), // exceeds the FHIR maximum length
        Arguments.of(repeat('a', 64)), // multi-byte / unicode characters
        Arguments.of(repeat('x', 100)), // "falsy looking" numeric id
        Arguments.of("patient-äöü-漢字- "), Arguments.of("0"));
    }

    /**
     * Creates a {@link Patient} carrying the given id.
     */
    private static Patient patientWithId(final String id) {
        final Patient patient = new Patient();
        patient.setId(id);
        return patient;
    }

    /**
     * Creates an {@link Observation} carrying the given id.
     */
    private static Observation observationWithId(final String id) {
        final Observation observation = new Observation();
        observation.setId(id);
        return observation;
    }

    /**
     * Builds a string consisting of {@code count} occurrences of {@code character}.
     */
    private static String repeat(final char character, final int count) {
        final StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    /**
     * Reads the private {@code resource} delegate of the accessor via reflection (test only!).
     */
    private static Object readInternalResource(final ResourceAccessorR4 target) throws Exception {
        final Field field = ResourceAccessorR4.class.getDeclaredField("resource");
        field.setAccessible(true);
        return field.get(target);
    }

    /**
     * Writes (corrupts) the private {@code resource} delegate of the accessor via reflection (test only!).
     */
    private static void writeInternalResource(final ResourceAccessorR4 target, final Object value) throws Exception {
        final Field field = ResourceAccessorR4.class.getDeclaredField("resource");
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Allocates a {@link ResourceAccessorR4} without running any constructor (fully reflective, so no
     * compile-time dependency on internal JDK APIs). Returns {@code null} when the JVM forbids it.
     */
    private static ResourceAccessorR4 allocateWithoutConstructor() {
        try {
            final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            final Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            final Object unsafe = theUnsafe.get(null);
            final Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return (ResourceAccessorR4) allocateInstance.invoke(unsafe, ResourceAccessorR4.class);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Waits for the given latch, restoring the interrupt status when interrupted.
     */
    private static void awaitQuietly(final CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    void test_GetId_WithoutValue() {
        // given
        when(resource.hasId()).thenReturn(false);
        // when
        final Optional<String> id = accessor.getId();
        // then
        assertNotNull(id);
        assertTrue(id.isEmpty());
        assertEquals(Optional.empty(), id);
    }

    @Test
    void test_GetId_WithValue() {
        // given
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenReturn(LOREM_IPSUM);
        // when
        final Optional<String> id = accessor.getId();
        // then
        assertNotNull(id);
        assertTrue(id.isPresent());
        assertEquals(Optional.of(LOREM_IPSUM), id);
        assertEquals(LOREM_IPSUM, id.get());
    }

    @Test
    void test_GetId_WithRealResource_HavingId() {
        // given
        final Resource realResource = new Bundle().setId("red");
        final ResourceAccessorR4 realAccessor = new ResourceAccessorR4(cache, realResource);
        // when
        final Optional<String> id = realAccessor.getId();
        // then
        assertEquals(Optional.of("red"), id);
    }

    @Test
    void test_GetId_WithRealResource_WithoutId() {
        // given
        final Resource realResource = new Bundle();
        final ResourceAccessorR4 realAccessor = new ResourceAccessorR4(mock(IAccessorCache.class), realResource);
        // when
        final Optional<String> id = realAccessor.getId();
        // then
        assertEquals(Optional.empty(), id);
    }

    /**
     * Scenario: the wrapped resource carries a non-empty id, therefore the <em>true</em> branch is taken and
     * the id is returned verbatim inside a present {@link Optional}. Several concrete resource subtypes and
     * id spellings are exercised to prove that the value is read from the wrapped resource (not hard-coded).
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("resourcesHavingAnId")
    void test_GetId_ResourceHasId_ReturnsPresentOptional(final Resource wrapped, final String description) {
        // given
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, wrapped);
        // when
        final Optional<String> id = localAccessor.getId();
        // then
        assertNotNull(id);
        assertTrue(id.isPresent(), "Optional must be present when the wrapped resource has an id");
        assertEquals(description, id.get());
        assertEquals(Optional.of(description), id);
    }

    /**
     * Scenario: the wrapped resource exposes no id (null id, empty-string id or explicitly cleared id),
     * therefore the <em>else</em> branch is taken and an empty {@link Optional} is returned - never {@code null}.
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("resourcesWithoutAnId")
    void test_GetId_ResourceHasNoId_ReturnsEmptyOptional(final Resource wrapped, final String description) {
        // given
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, wrapped);
        // when
        final Optional<String> id = localAccessor.getId();
        // then
        assertNotNull(id, "getId() must never return null");
        assertTrue(id.isEmpty(), description);
        assertEquals(Optional.empty(), id);
        assertThrows(NoSuchElementException.class, id::get);
    }

    /**
     * Scenario: repeated invocations are idempotent/stateless and deliver identical results.
     */
    @Test
    void test_GetId_RepeatedCalls_AreIdempotent() {
        // given
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, patientWithId("repeat-1"));
        // when
        final Optional<String> first = localAccessor.getId();
        final Optional<String> second = localAccessor.getId();
        // then
        assertEquals(first, second);
        assertTrue(first.isPresent());
        assertEquals(Optional.of("repeat-1"), first);
        assertEquals(Optional.of("repeat-1"), second);
    }

    /**
     * Scenario: an id assigned <em>after</em> construction is picked up by the next invocation.
     */
    @Test
    void test_GetId_IdAssignedAfterwards_IsReflectedOnNextCall() {
        // given
        final Patient patient = new Patient();
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, patient);
        // when / then: before the id exists ...
        assertEquals(Optional.empty(), localAccessor.getId());
        // ... and afterwards the accessor reflects the new state
        patient.setId("late-id");
        assertEquals(Optional.of("late-id"), localAccessor.getId());
    }

    /**
     * Scenario: boundary id values are returned byte-for-byte. The accessor performs no trimming, no blank
     * check, no length validation and no encoding normalisation - presence is decided solely by
     * {@link Resource#hasId()}.
     */
    @ParameterizedTest(name = "[{index}] id='{0}' (length {1})")
    @MethodSource("boundaryIdValues")
    void test_GetId_BoundaryIdValues_AreReturnedVerbatim(final String rawId) {
        // given
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, patientWithId(rawId));
        // when
        final Optional<String> id = localAccessor.getId();
        // then
        assertTrue(id.isPresent(), "a non-null, non-empty id must take the true branch");
        assertEquals(rawId, id.get());
        assertEquals(rawId.length(), id.get().length(), "no truncation may happen");
    }

    /**
     * Scenario: a {@code null} wrapped resource is illegal. The failure has to be visible (NPE) and must
     * never be masked as an absent id. Whether the constructor rejects it eagerly or {@code getId()} fails
     * lazily is irrelevant - both are accepted outcomes.
     */
    @Test
    void test_GetId_NullWrappedResource_FailsLoudlyInsteadOfReturningEmpty() {
        // given / when / then
        assertThrows(Exception.class, () -> {
            final ResourceAccessorR4 broken = new ResourceAccessorR4(cache, null);
            broken.getId();
        }, "a null delegate must raise a visible failure, not Optional.empty()");
    }

    /**
     * Scenario: contract violation - the resource claims to have an id ({@code hasId() == true}) but returns
     * {@code null}. {@link Optional#of(Object)} fails fast instead of producing a present-but-null Optional.
     */
    @Test
    void test_GetId_HasIdTrueButIdNull_OptionalOfFailsFast() {
        // given
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> accessor.getId());
    }

    /**
     * Scenario: the decision is driven exclusively by {@code hasId()}; a non-null {@code getId()} result is
     * ignored when the guard reports "no id" and the else branch short-circuits.
     */
    @Test
    void test_GetId_HasIdFalse_IgnoresNonNullIdOfTheResource() {
        // given
        when(resource.hasId()).thenReturn(false);
        lenient().when(resource.getId()).thenReturn("ghost-id");
        // when
        final Optional<String> id = accessor.getId();
        // then
        assertEquals(Optional.empty(), id);
        verify(resource, never()).getId();
    }

    /**
     * Scenario: delegation proof - {@code getId()} forwards exactly once to the wrapped resource and wraps
     * the returned value in {@link Optional#of(Object)}.
     */
    @Test
    void test_GetId_DelegatesExactlyOnceToTheWrappedResource() {
        // given
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenReturn("mocked-1");
        // when
        final Optional<String> id = accessor.getId();
        // then
        assertEquals(Optional.of("mocked-1"), id);
        // exactly once
        verify(resource).getId();
        // the guard is evaluated once as well
        verify(resource).hasId();
    }

    /**
     * Scenario: container-type resource (Bundle) takes the true branch - subtype independent.
     */
    @Test
    void test_GetId_BundleWithId_ReturnsPresentOptional() {
        // given
        final Resource bundle = new Bundle();
        bundle.setId("bundle-7");
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, bundle);
        // when
        final Optional<String> id = localAccessor.getId();
        // then
        assertEquals(Optional.of("bundle-7"), id);
    }

    /**
     * Scenario: a third concrete subtype (Encounter) without id takes the else branch.
     */
    @Test
    void test_GetId_EncounterWithoutId_ReturnsEmptyOptional() {
        // given
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, new Encounter());
        // when
        final Optional<String> id = localAccessor.getId();
        // then
        assertEquals(Optional.empty(), id);
    }

    /**
     * Scenario: user defined Resource implementations are honoured through virtual dispatch.
     */
    @Test
    void test_GetId_CustomResourceSubtype_UsesPolymorphicDispatch() {
        // given
        final Resource custom = new AlwaysIdentifiedResource();
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, custom);
        // when
        final Optional<String> id = localAccessor.getId();
        // then
        assertEquals(Optional.of("custom-9"), id);
    }

    /**
     * Scenario: the accessor reads the id from the exact instance handed over at construction time - even
     * when that instance is a deep copy of another resource. Mutating the original afterwards has no effect.
     */
    @Test
    void test_GetId_CopiedResource_ReadsIdFromTheWrappedInstance() {
        // given
        final Practitioner original = new Practitioner();
        original.setId("pract-1");
        final Resource copy = original.copy();
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, copy);
        // when
        final Optional<String> id = localAccessor.getId();
        // then
        assertEquals(Optional.of("pract-1"), id);
        // changing the original must not influence the wrapped copy
        original.setId("changed-original");
        assertEquals(Optional.of("pract-1"), localAccessor.getId());
    }

    /**
     * Scenario: present-to-present transition - the latest id wins, nothing is cached.
     */
    @Test
    void test_GetId_PresentToPresentTransition_ReflectsTheLatestId() {
        // given
        final Patient patient = patientWithId("first");
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, patient);
        assertEquals(Optional.of("first"), localAccessor.getId());
        // when
        patient.setId("second");
        // then
        assertEquals(Optional.of("second"), localAccessor.getId());
    }

    /**
     * Scenario: present-to-absent transition triggered by clearing the id to the empty string.
     */
    @Test
    void test_GetId_PresentToAbsentTransition_ClearingTheIdYieldsEmpty() {
        // given
        final Patient patient = patientWithId("temp");
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, patient);
        assertEquals(Optional.of("temp"), localAccessor.getId());
        // when
        patient.setId("");
        // then
        assertEquals(Optional.empty(), localAccessor.getId());
    }

    /**
     * Scenario: side-effect freedom - getId() is a read-only operation.
     */
    @Test
    void test_GetId_DoesNotMutateTheWrappedResource() {
        // given
        final Patient patient = patientWithId("immutable-check");
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, patient);
        // when
        final Optional<String> id = localAccessor.getId();
        // then
        assertEquals(Optional.of("immutable-check"), id);
        assertEquals("immutable-check", patient.getId());
        assertTrue(patient.hasId());
        assertEquals(Optional.of("immutable-check"), localAccessor.getId());
    }

    /**
     * Scenario: aliasing - two accessors over one resource observe the shared state.
     */
    @Test
    void test_GetId_TwoAccessorsSharingOneResource_ObserveSharedState() {
        // given
        final Patient shared = new Patient();
        final ResourceAccessorR4 accessorA = new ResourceAccessorR4(cache, shared);
        final ResourceAccessorR4 accessorB = new ResourceAccessorR4(cache, shared);
        assertEquals(Optional.empty(), accessorA.getId());
        assertEquals(Optional.empty(), accessorB.getId());
        // when
        shared.setId("shared");
        // then
        assertEquals(Optional.of("shared"), accessorA.getId());
        assertEquals(Optional.of("shared"), accessorB.getId());
    }

    /**
     * Scenario: distinct resources yield distinct Optional results (supports equals/hashCode semantics).
     */
    @Test
    void test_GetId_DistinctResources_YieldDistinctOptionals() {
        // given
        final ResourceAccessorR4 accessorA = new ResourceAccessorR4(cache, patientWithId("distinct-1"));
        final ResourceAccessorR4 accessorB = new ResourceAccessorR4(cache, patientWithId("distinct-2"));
        // when
        final Optional<String> a = accessorA.getId();
        final Optional<String> b = accessorB.getId();
        // then
        assertEquals(Optional.of("distinct-1"), a);
        assertEquals(Optional.of("distinct-2"), b);
        assertNotEquals(a, b);
    }

    /**
     * Scenario: an exception from the guard condition bubbles up unchanged (same instance, same message).
     */
    @Test
    void test_GetId_GuardThrowsIllegalState_PropagatesUnchanged() {
        // given
        final IllegalStateException corrupted = new IllegalStateException("corrupted resource");
        when(resource.hasId()).thenThrow(corrupted);
        // when
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> accessor.getId());
        // then
        assertSame(corrupted, thrown);
        assertEquals("corrupted resource", thrown.getMessage());
    }

    /**
     * Scenario: a checked HAPI exception escapes untouched. Because {@code Resource#hasId()} declares no
     * throws clause, the exception is injected with an {@link org.mockito.stubbing.Answer} (sneaky throw).
     */
    @Test
    void test_GetId_GuardThrowsCheckedFhirException_PropagatesVerbatim() {
        // given
        doAnswer(invocation -> {
            throw new FHIRException("parse failure");
        }).when(resource).hasId();
        // when
        final FHIRException thrown = assertThrows(FHIRException.class, () -> accessor.getId());
        // then
        assertEquals("parse failure", thrown.getMessage());
    }

    /**
     * Scenario: fatal errors are not over-caught and are not converted into an empty Optional.
     */
    @Test
    void test_GetId_GuardThrowsAssertionError_PropagatesUnwrapped() {
        // given
        final AssertionError invariantViolated = new AssertionError("invariant violated");
        doAnswer(invocation -> {
            throw invariantViolated;
        }).when(resource).hasId();
        // when
        final AssertionError thrown = assertThrows(AssertionError.class, () -> accessor.getId());
        // then
        assertSame(invariantViolated, thrown);
    }

    /**
     * Scenario: failure inside the true-branch body surfaces to the caller.
     */
    @Test
    void test_GetId_IdLookupThrows_RuntimeExceptionPropagates() {
        // given
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenThrow(new RuntimeException("id lookup failed"));
        // when
        final RuntimeException thrown = assertThrows(RuntimeException.class, () -> accessor.getId());
        // then
        assertEquals("id lookup failed", thrown.getMessage());
    }

    /**
     * Scenario: short-circuit combined with an exception trap - the poisonous getter is never evaluated.
     */
    @Test
    void test_GetId_GuardFalse_PoisonousIdGetterIsNeverEvaluated() {
        // given
        when(resource.hasId()).thenReturn(false);
        lenient().when(resource.getId()).thenThrow(new RuntimeException("should never be called"));
        // when
        final Optional<String> id = accessor.getId();
        // then
        assertEquals(Optional.empty(), id);
        verify(resource, never()).getId();
    }

    /**
     * Scenario: a legitimate (non-mock) resource implementation that cannot expose ids fails visibly.
     */
    @Test
    void test_GetId_ResourceRejectingIdRead_PropagatesUnsupportedOperation() {
        // given
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, new ReadOnlyResource());
        // when / then
        final UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> localAccessor.getId());
        assertEquals("read-only resource", thrown.getMessage());
    }

    /**
     * Scenario: re-entrancy hazard - {@code getId()} has no recursion guard, therefore a cyclic resource
     * implementation leads to a {@link StackOverflowError} which is neither caught nor converted.
     */
    @Test
    void test_GetId_ReentrantResource_NoRecursionGuard_LeadsToStackOverflow() {
        // given
        final ReentrantResource reentrant = new ReentrantResource();
        // guard condition evaluates to true
        reentrant.setId("boom");
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, reentrant);
        // resource calls back into the accessor
        reentrant.bind(localAccessor);
        // when / then
        assertThrows(StackOverflowError.class, () -> localAccessor.getId());
    }

    /**
     * Scenario: the accessor was constructed correctly but its internal state is corrupted afterwards.
     * {@code getId()} dereferences the field on every call, hence a {@link NullPointerException} is raised
     * instead of a silent {@code Optional.empty()}.
     */
    @Test
    void test_GetId_InternalResourceNulledAfterConstruction_ThrowsNullPointer() throws Exception {
        // given
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, patientWithId("ok-1"));
        assertEquals(Optional.of("ok-1"), localAccessor.getId());
        // ... and the delegate is removed behind the accessor's back
        writeInternalResource(localAccessor, null);
        assertNull(readInternalResource(localAccessor));
        // when / then
        assertThrows(NullPointerException.class, () -> localAccessor.getId());
    }

    /**
     * Scenario: frameworks that instantiate objects reflectively (DI containers, deserializers) can produce
     * an accessor whose delegate was never initialised - {@code getId()} must fail loudly. If the JVM refuses
     * such an allocation the test is skipped and documents that no silent path exists.
     */
    @Test
    void test_GetId_InstanceAllocatedWithoutConstructor_ThrowsNullPointer() throws Exception {
        // given
        final ResourceAccessorR4 allocated = allocateWithoutConstructor();
        Assumptions.assumeTrue(allocated != null, "this JVM does not allow allocating instances without invoking a constructor");
        assertNull(readInternalResource(allocated), "the delegate must be null for a bypassed constructor");
        // when / then
        assertThrows(NullPointerException.class, () -> allocated.getId());
    }

    /**
     * Scenario: serialization round trip. Either the accessor is not serialisable at all (preferred outcome,
     * an explicit {@link NotSerializableException}) or a restored accessor with a missing delegate raises an
     * explicit failure - never a pretend "no id".
     */
    @Test
    void test_GetId_SerializationRoundTrip_MissingDelegateSurfacesFailure() throws Exception {
        // given
        final ResourceAccessorR4 original = new ResourceAccessorR4(cache, patientWithId("ser-1"));
        assertEquals(Optional.of("ser-1"), original.getId());
        final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(buffer)) {
            out.writeObject(original);
        } catch (NotSerializableException notSerializable) {
            // Explicit failure at write time - nothing else has to be verified.
            return;
        }
        // if the round trip succeeded, simulate a restored instance with a lost delegate
        final ResourceAccessorR4 restored;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(buffer.toByteArray()))) {
            restored = (ResourceAccessorR4) in.readObject();
        }
        writeInternalResource(restored, null);
        // when / then
        assertThrows(Exception.class, () -> restored.getId());
    }

    /**
     * Scenario: deterministic simulation of the race window - the guard reports "has id" but the id
     * disappears before it is read, forcing the {@link Optional#of(Object)} fast-fail path.
     */
    @Test
    void test_GetId_IdVanishesBetweenGuardAndRead_ThrowsNullPointer() {
        // given
        final Patient patient = new Patient();
        patient.setId("race-1");
        final Resource racingResource = spy(patient);
        doReturn(true).when(racingResource).hasId();
        doAnswer(invocation -> {
            // the id disappears inside the read
            racingResource.setId((String) null);
            return null;
        }).when(racingResource).getId();
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, racingResource);
        // when / then
        assertThrows(NullPointerException.class, () -> localAccessor.getId());
    }

    /**
     * Scenario: concurrency stress test documenting that {@code getId()} is not atomic/synchronised. Every
     * observed outcome is one of: empty Optional, {@code Optional.of("live")} or a NullPointerException
     * originating from {@code Optional.of(null)} - an Optional never carries a {@code null} value.
     */
    @Test
    void test_GetId_ConcurrentMutation_NeverProducesOptionalCarryingNull() throws Exception {
        // given
        final Patient shared = new Patient();
        final ResourceAccessorR4 localAccessor = new ResourceAccessorR4(cache, shared);
        final List<Optional<String>> results = Collections.synchronizedList(new ArrayList<>());
        final List<Throwable> failures = Collections.synchronizedList(new ArrayList<>());
        final CountDownLatch startSignal = new CountDownLatch(1);
        final ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            final Future<?> writer = pool.submit(() -> {
                awaitQuietly(startSignal);
                for (int i = 0; i < CONCURRENCY_ITERATIONS; i++) {
                    shared.setId((i % 2 == 0) ? LIVE_ID : null);
                }
                return null;
            });
            final Future<?> reader = pool.submit(() -> {
                awaitQuietly(startSignal);
                for (int i = 0; i < CONCURRENCY_ITERATIONS; i++) {
                    try {
                        results.add(localAccessor.getId());
                    } catch (Throwable t) {
                        failures.add(t);
                    }
                }
                return null;
            });
            startSignal.countDown();
            writer.get(60, TimeUnit.SECONDS);
            reader.get(60, TimeUnit.SECONDS);
        } finally {
            pool.shutdownNow();
        }
        // then: only legal outcomes are tolerated
        assertFalse(results.isEmpty(), "the reading thread must have produced results");
        for (final Optional<String> result : results) {
            assertTrue(result.isEmpty() || (result.isPresent() && LIVE_ID.equals(result.get())), "unexpected Optional content: " + result);
        }
        for (final Throwable failure : failures) {
            assertTrue(failure instanceof NullPointerException, "unexpected exception type: " + failure.getClass().getName());
        }
    }

    /**
     * Scenario: contract-violation boundary - an empty string delivered by a lying mock still produces a
     * <em>present</em> Optional, proving that no emptiness re-check is applied to the returned value.
     */
    @Test
    void test_GetId_MockReturnsEmptyStringDespiteHasIdTrue_OptionalIsStillPresent() {
        // given
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenReturn("");
        // when
        final Optional<String> id = accessor.getId();
        // then
        assertTrue(id.isPresent());
        assertEquals(Optional.of(""), id);
        assertTrue(id.get().isEmpty());
    }

    /**
     * Scenario: no caching - both the guard and the id getter are re-evaluated exactly once per call.
     */
    @Test
    void test_GetId_ConsecutiveStubbedValues_AreReEvaluatedOnEveryCall() {
        // given
        when(resource.hasId()).thenReturn(true, true);
        when(resource.getId()).thenReturn("seq-1", "seq-2");
        // when
        final Optional<String> first = accessor.getId();
        final Optional<String> second = accessor.getId();
        // then
        assertEquals(Optional.of("seq-1"), first);
        assertEquals(Optional.of("seq-2"), second);
        verify(resource, times(2)).hasId();
        verify(resource, times(2)).getId();
    }

    /**
     * Scenario: repeated-call short-circuit - the else branch is taken consistently and the getter is idle.
     */
    @Test
    void test_GetId_RepeatedlyFalse_ShortCircuitsWithoutTouchingTheIdGetter() {
        // given
        when(resource.hasId()).thenReturn(false, false);
        lenient().when(resource.getId()).thenReturn("ghost-a", "ghost-b");
        // when
        final Optional<String> first = accessor.getId();
        final Optional<String> second = accessor.getId();
        // then
        assertEquals(Optional.empty(), first);
        assertEquals(Optional.empty(), second);
        verify(resource, times(2)).hasId();
        verify(resource, never()).getId();
    }

    /**
     * Scenario: control characters are returned byte-for-byte (no sanitising/escaping/normalisation).
     */
    @Test
    void test_GetId_ControlCharactersOnly_AreReturnedByteForByte() {
        // given
        final String controlCharacters = " \r\n";
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenReturn(controlCharacters);
        // when
        final Optional<String> id = accessor.getId();
        // then
        assertTrue(id.isPresent());
        assertEquals(controlCharacters, id.get());
        assertEquals(controlCharacters.length(), id.get().length());
    }
}
