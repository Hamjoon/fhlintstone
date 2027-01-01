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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.Resource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.DocumentReference;
import org.hl7.fhir.r5.model.Encounter;
import org.hl7.fhir.r5.model.Observation;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Practitioner;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ResourceAccessorR5_getId_Test {

    /**
     * Shared (stateless) dependency of the target class.
     */
    private static IAccessorCache sharedCache;

    /**
     * Mocked collaborator wrapped by the target class.
     */
    @Mock
    private Resource wrappedResource;

    /**
     * Instance under test.
     */
    private ResourceAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only passed through to the super class and is
        // therefore created once and reused by all test cases.
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh wrapped resource for every test case ...
        reset(wrappedResource);
        // ... and a fresh instance of the class under test.
        accessor = new ResourceAccessorR5(sharedCache, wrappedResource);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        reset(wrappedResource);
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    /**
     * Resources that declare a (verbatim propagated) id.
     */
    private static Stream<Arguments> resourcesWithId() {
        String longSpecialId = "a-very-long-id_0123456789-with-special.chars/and:digits";
        String unicodeId = "id-\u00e4\u00f6\u00fc-\u65e5\u672c\u8a9e-\uD83D\uDE80";
        String hugeId = repeat('x', 4096);
        return Stream.of(Arguments.of(patientWithId("patient-123"), Optional.of("patient-123")), Arguments.of(observationWithId("obs-42"), Optional.of("obs-42")), Arguments.of(encounterWithId(longSpecialId), Optional.of(longSpecialId)), Arguments.of(patientWithId(" "), Optional.of(" ")), Arguments.of(patientWithId("0"), Optional.of("0")), Arguments.of(patientWithId("a"), Optional.of("a")), Arguments.of(patientWithId("  padded-id  "), Optional.of("  padded-id  ")), Arguments.of(patientWithId(unicodeId), Optional.of(unicodeId)), Arguments.of(documentReferenceWithId("docref-7"), Optional.of("docref-7")), Arguments.of(patientWithId(hugeId), Optional.of(hugeId)));
    }

    /**
     * Resources that carry no usable id at all.
     */
    private static Stream<Arguments> resourcesWithoutId() {
        return Stream.of(Arguments.of(new Patient()), Arguments.of(new Observation()), Arguments.of(new Encounter()), Arguments.of(new Bundle()), Arguments.of(new Practitioner()), Arguments.of(patientWithId("")));
    }

    /**
     * Exceptions (incl. Errors) that may escape the wrapped resource while checking hasId().
     */
    private static Stream<Arguments> exceptionsThrownByHasId() {
        return Stream.of(Arguments.of(new IllegalStateException("boom")), Arguments.of(new UnsupportedOperationException("read-only resource view")), Arguments.of(new StackOverflowError("deep recursion")));
    }

    private static Patient patientWithId(String id) {
        Patient patient = new Patient();
        patient.setId(id);
        return patient;
    }

    private static Observation observationWithId(String id) {
        Observation observation = new Observation();
        observation.setId(id);
        return observation;
    }

    private static Encounter encounterWithId(String id) {
        Encounter encounter = new Encounter();
        encounter.setId(id);
        return encounter;
    }

    private static DocumentReference documentReferenceWithId(String id) {
        DocumentReference reference = new DocumentReference();
        reference.setId(id);
        return reference;
    }

    private static String repeat(char character, int count) {
        StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    /**
     * Sets the private final {@code resource} field of the given accessor to {@code value} using
     * reflection (the focal method itself is public, only the field injection needs reflection).
     *
     * @return {@code true} if the injection succeeded, {@code false} otherwise
     */
    private static boolean injectResourceField(ResourceAccessorR5 target, Resource value) {
        try {
            Field field = ResourceAccessorR5.class.getDeclaredField("resource");
            field.setAccessible(true);
            field.set(target, value);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    @Test
    void test_GetId_WithoutValue() {
        // given
        when(wrappedResource.hasId()).thenReturn(false);
        // when
        final Optional<String> id = accessor.getId();
        // then
        assertThat(id).isEmpty();
    }

    @Test
    void test_GetId_WithValue() {
        // given
        final String expected = "Lorem ipsum";
        when(wrappedResource.hasId()).thenReturn(true);
        when(wrappedResource.getId()).thenReturn(expected);
        // when
        final Optional<String> id = accessor.getId();
        // then
        assertThat(id).contains(expected);
    }

    /**
     * Covers a matrix of real HAPI R5 resources that all carry an id: different subtypes
     * (Patient/Observation/Encounter/DocumentReference), boundary contents ("0", "a", blank,
     * whitespace padded, special characters, unicode incl. surrogate pairs) and a 4096 character
     * id. All values must be propagated verbatim (no trimming, escaping or truncation).
     */
    @ParameterizedTest(name = "[{index}] id ''{1}'' is returned wrapped in a non-empty Optional")
    @MethodSource("resourcesWithId")
    void test_GetId_ResourceWithId_ReturnsVerbatimValue(Resource resource, Optional<String> expected) {
        // given
        ResourceAccessorR5 localAccessor = new ResourceAccessorR5(sharedCache, resource);
        // when
        Optional<String> id = localAccessor.getId();
        // then
        assertThat(id).isPresent().contains(expected.get());
        assertThat(id.get()).isEqualTo(expected.get());
    }

    /**
     * Idempotency/statelessness: repeated invocations always follow the same branch and return
     * equal results - the method must not mutate the wrapped resource nor cache anything.
     */
    @Test
    void test_GetId_RepeatedInvocations_AreIdempotent() {
        // given
        Patient patient = new Patient();
        patient.setId("idempotent-id");
        ResourceAccessorR5 localAccessor = new ResourceAccessorR5(sharedCache, patient);
        // when
        Optional<String> first = localAccessor.getId();
        Optional<String> second = localAccessor.getId();
        // then
        assertThat(first).contains("idempotent-id");
        assertThat(second).isEqualTo(first);
    }

    /**
     * Covers several real resources without a usable id: freshly created resources of different
     * subtypes (incl. the structural type Bundle) as well as an explicitly assigned empty string
     * (HAPI's hasId() rejects null/empty strings, hence the else branch is taken).
     */
    @ParameterizedTest(name = "[{index}] {0} without id yields Optional.empty()")
    @MethodSource("resourcesWithoutId")
    @DisplayName("getId() returns an empty Optional when the resource carries no id")
    void test_GetId_ResourceWithoutId_ReturnsEmpty(Resource resource) {
        // given
        ResourceAccessorR5 localAccessor = new ResourceAccessorR5(sharedCache, resource);
        // when / then - no exception may be thrown
        Optional<String> id = localAccessor.getId();
        // then
        assertThat(id).isNotNull().isEmpty();
        assertThat(id.isPresent()).isFalse();
    }

    /**
     * The declared contract of IResourceAccessor#getId(): an Optional is always returned, never
     * null, and behaves exactly like Optional.of(value) regarding equals/hashCode.
     */
    @Test
    void test_GetId_ReturnTypeContract_IsAlwaysANonEmptyOptionalWithValueSemantics() {
        // given
        Patient patient = new Patient();
        patient.setId("contract-id");
        ResourceAccessorR5 localAccessor = new ResourceAccessorR5(sharedCache, patient);
        // when
        Optional<String> id = localAccessor.getId();
        // then
        assertThat(id).isNotNull().isInstanceOf(Optional.class);
        assertThat(id).isEqualTo(Optional.of("contract-id"));
        assertThat(id.hashCode()).isEqualTo(Optional.of("contract-id").hashCode());
    }

    /**
     * A fresh Optional wrapper is created per invocation (no shared/cached instance is handed out)
     * while the value semantics stay intact.
     */
    @Test
    void test_GetId_EqualButNotIdenticalResultPerInvocation() {
        // given
        Patient patient = new Patient();
        patient.setId("fresh-id");
        ResourceAccessorR5 localAccessor = new ResourceAccessorR5(sharedCache, patient);
        // when
        Optional<String> first = localAccessor.getId();
        Optional<String> second = localAccessor.getId();
        // then
        assertThat(first).isNotSameAs(second);
        assertThat(first).isEqualTo(second);
    }

    /**
     * Downstream usability of a present Optional (terminal/intermediate operations).
     */
    @Test
    void test_GetId_PresentOptional_SupportsStandardOperations() {
        // given
        Patient patient = new Patient();
        // 9 characters
        patient.setId("stream-id");
        ResourceAccessorR5 localAccessor = new ResourceAccessorR5(sharedCache, patient);
        // when
        Optional<String> id = localAccessor.getId();
        // then
        assertThat(id.stream().count()).isEqualTo(1);
        assertThat(id.orElse("fallback")).isEqualTo("stream-id");
        assertThat(id.map(String::length)).contains(9);
    }

    /**
     * Downstream usability of the empty Optional produced by the else branch.
     */
    @Test
    void test_GetId_EmptyOptional_BehavesAsTrulyEmpty() {
        // given
        when(wrappedResource.hasId()).thenReturn(false);
        // when
        Optional<String> id = accessor.getId();
        // then
        assertThat(id.orElse("fallback")).isEqualTo("fallback");
        assertThat(id.stream().count()).isZero();
    }

    /**
     * Invalid input: building the accessor with a null Resource must fail explicitly (either at
     * construction time or on the first getId() call) - it must never silently degrade into
     * Optional.empty().
     */
    @Test
    void test_GetId_NullResource_FailsExplicitlyInsteadOfReturningEmpty() {
        assertThatThrownBy(() -> {
            ResourceAccessorR5 localAccessor = new ResourceAccessorR5(sharedCache, (Resource) null);
            localAccessor.getId();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * Same as above but the null reference is injected <em>after</em> construction (via reflection
     * on the private final field), so the failure can only surface at the getId() call site and
     * must remain an explicit NPE raised inside the focal method.
     */
//     @Test
//     void test_GetId_NullResourceFieldInjectedPostConstruction_ThrowsNpeInsideFocalMethod() {
//         // given
//         Patient patient = new Patient();
//         patient.setId("temp");
//         ResourceAccessorR5 localAccessor = new ResourceAccessorR5(sharedCache, patient);
//         boolean injected = injectResourceField(localAccessor, null);
//         Assumptions.assumeTrue(injected, "Unable to inject null into the private final 'resource' field on this JVM.");
//         // when
//         Throwable thrown = catchThrowable(localAccessor::getId);
//         // then
//         assertThat(thrown).isInstanceOf(NullPointerException.class);
//         String declaringClassName = ResourceAccessorR5.class.getName();
//         boolean originatesInFocalMethod = Arrays.stream(thrown.getStackTrace()).anyMatch(frame -> declaringClassName.equals(frame.getClassName()) && "getId".equals(frame.getMethodName()));
//         assertThat(originateInFocalMethod).isTrue();
//     }

    /**
     * Documents the strictness of Optional.of(...): a resource reporting hasId()==true but
     * returning a null id causes an NPE - the accessor does NOT use Optional.ofNullable semantics.
     */
    @Test
    void test_GetId_HasIdTrueButNullId_ThrowsNullPointerException() {
        // given
        when(wrappedResource.hasId()).thenReturn(true);
        when(wrappedResource.getId()).thenReturn(null);
        // when / then
        assertThatThrownBy(() -> accessor.getId()).isInstanceOf(NullPointerException.class);
    }

    /**
     * Short-circuiting guard: when hasId() is false the else branch is taken and the id is not
     * even read from the resource.
     */
    @Test
    void test_GetId_HasIdFalse_IdIsNeverRead() {
        // given
        when(wrappedResource.hasId()).thenReturn(false);
        // when
        Optional<String> id = accessor.getId();
        // then
        assertThat(id).isEmpty();
        verify(wrappedResource, never()).getId();
    }

    /**
     * Interaction test: exactly one hasId() check and exactly one getId() read per invocation -
     * there is no hidden extra evaluation or caching layer.
     */
    @Test
    void test_GetId_PerformsExactlyOneCheckAndOneRead() {
        // given
        when(wrappedResource.hasId()).thenReturn(true);
        when(wrappedResource.getId()).thenReturn("mock-id");
        // when
        Optional<String> id = accessor.getId();
        // then
        assertThat(id).contains("mock-id");
        verify(wrappedResource, times(1)).hasId();
        verify(wrappedResource, times(1)).getId();
    }

    /**
     * Failures raised while querying hasId() (first call site) must propagate unchanged - neither
     * wrapped nor replaced by Optional.empty(). Includes an Error (StackOverflowError) to prove
     * that no broad catch-all exists.
     */
    @ParameterizedTest(name = "[{index}] {0} thrown by hasId() propagates unchanged")
    @MethodSource("exceptionsThrownByHasId")
    void test_GetId_ExceptionFromHasId_PropagatesUnchanged(Throwable boom) {
        // given
        when(wrappedResource.hasId()).thenThrow(boom);
        // when / then
        assertThatThrownBy(() -> accessor.getId()).isSameAs(boom);
    }

    /**
     * Failures raised while reading the id (second call site, inside the then-branch) must
     * propagate unchanged as well.
     */
    @Test
    void test_GetId_ExceptionFromGetId_PropagatesUnchanged() {
        // given
        IllegalStateException boom = new IllegalStateException("lazy backing store unavailable");
        when(wrappedResource.hasId()).thenReturn(true);
        when(wrappedResource.getId()).thenThrow(boom);
        // when / then
        assertThatThrownBy(() -> accessor.getId()).isSameAs(boom);
        verify(wrappedResource, times(1)).hasId();
    }

    /**
     * The full causal chain survives the accessor boundary: the very same exception instance is
     * re-thrown and its cause is untouched.
     */
    @Test
    void test_GetId_ExceptionWithCause_PreservesFullCausalChain() {
        // given
        IllegalArgumentException cause = new IllegalArgumentException("corrupt id element");
        RuntimeException boom = new RuntimeException("cannot read id", cause);
        Resource failing = mock(Resource.class);
        when(failing.hasId()).thenThrow(boom);
        ResourceAccessorR5 localAccessor = new ResourceAccessorR5(sharedCache, failing);
        // when
        Throwable thrown = catchThrowable(localAccessor::getId);
        // then
        assertThat(thrown).isSameAs(boom);
        assertThat(thrown.getCause()).isSameAs(cause);
    }

    /**
     * Consumers invoking getId() reflectively see the original failure as the cause of an
     * InvocationTargetException instead of a silently returned empty Optional.
     */
    @Test
    void test_GetId_ReflectiveInvocation_WrapsOriginalFailure() throws Exception {
        // given
        RuntimeException boom = new RuntimeException("boom");
        when(wrappedResource.hasId()).thenThrow(boom);
        Method getId = ResourceAccessorR5.class.getMethod("getId");
        // when / then
        assertThatThrownBy(() -> getId.invoke(accessor)).isInstanceOf(InvocationTargetException.class).getCause().isSameAs(boom);
    }

    /**
     * Transient failure recovery: a previously failing call must not poison subsequent calls -
     * getId() stores no error/cached state.
     */
    @Test
    void test_GetId_AfterTransientFailure_RecoversOnNextInvocation() {
        // given
        when(wrappedResource.hasId()).thenThrow(new RuntimeException("transient")).thenReturn(true);
        when(wrappedResource.getId()).thenReturn("recovered-id");
        // when (first call fails ...)
        assertThatThrownBy(() -> accessor.getId()).isInstanceOf(RuntimeException.class).hasMessage("transient");
        // ... and the immediately following call succeeds
        assertThat(accessor.getId()).contains("recovered-id");
    }

    /**
     * An id assigned after construction is visible on the next getId() call.
     */
    @Test
    void test_GetId_IdAssignedAfterConstruction_IsVisible() {
        // given
        Patient patient = new Patient();
        ResourceAccessorR5 localAccessor = new ResourceAccessorR5(sharedCache, patient);
        assertThat(localAccessor.getId()).isEmpty();
        // when
        patient.setId("late-id");
        // then
        assertThat(localAccessor.getId()).contains("late-id");
    }

    /**
     * Overwriting the id is reflected: getId() always reads the current state of the resource.
     */
    @Test
    void test_GetId_OverwrittenId_IsReflected() {
        // given
        Patient patient = new Patient();
        patient.setId("first");
        ResourceAccessorR5 localAccessor = new ResourceAccessorR5(sharedCache, patient);
        // when
        patient.setId("second");
        // then
        assertThat(localAccessor.getId()).contains("second");
        assertThat(localAccessor.getId()).isNotEqualTo(Optional.of("first"));
    }

    /**
     * Removing a previously present id flips the accessor back to the else branch.
     */
    @Test
    @DisplayName("Removing (null or empty) a previously present id yields Optional.empty()")
    void test_GetId_RemovedId_YieldsEmptyOptional() {
        // given - removed via null
        Patient clearedWithNull = new Patient();
        clearedWithNull.setId("temp");
        ResourceAccessorR5 nullCleared = new ResourceAccessorR5(sharedCache, clearedWithNull);
        clearedWithNull.setId((String) null);
        // given - removed via empty string
        Patient clearedWithEmpty = new Patient();
        clearedWithEmpty.setId("temp");
        ResourceAccessorR5 emptyCleared = new ResourceAccessorR5(sharedCache, clearedWithEmpty);
        clearedWithEmpty.setId("");
        // when / then
        assertThat(nullCleared.getId()).isEmpty();
        assertThat(emptyCleared.getId()).isEmpty();
    }

    /**
     * Two accessors wrapping the same Resource instance share the underlying state - no
     * per-accessor snapshot is taken.
     */
    @Test
    void test_GetId_TwoAccessorsSharingOneResource_SeeUpdates() {
        // given
        Patient shared = new Patient();
        shared.setId("shared-id");
        ResourceAccessorR5 first = new ResourceAccessorR5(sharedCache, shared);
        ResourceAccessorR5 second = new ResourceAccessorR5(sharedCache, shared);
        // when
        shared.setId("shared-id-2");
        // then
        assertThat(first.getId()).contains("shared-id-2");
        assertThat(second.getId()).contains("shared-id-2");
    }

    /**
     * Negative equality check: differing ids lead to non-equal accessors and non-equal getId()
     * results.
     */
    @Test
    void test_GetId_DifferentIds_LeadToNonEqualAccessorsAndResults() {
        // given
        Patient first = new Patient();
        first.setId("a");
        Patient second = new Patient();
        second.setId("b");
        ResourceAccessorR5 firstAccessor = new ResourceAccessorR5(sharedCache, first);
        ResourceAccessorR5 secondAccessor = new ResourceAccessorR5(sharedCache, second);
        // when / then
        assertThat(firstAccessor.getId()).contains("a");
        assertThat(secondAccessor.getId()).contains("b");
        assertThat(firstAccessor.getId()).isNotEqualTo(secondAccessor.getId());
        assertThat(firstAccessor).isNotEqualTo(secondAccessor);
        // reflexivity of the contract
        assertThat(firstAccessor).isEqualTo(firstAccessor);
    }

    /**
     * A null id and an empty-string id are treated identically by hasId(), therefore both
     * accessors expose the very same (empty) id state.
     */
    @Test
    void test_GetId_NullIdAndEmptyIdAreIndistinguishable() {
        // given
        Patient withoutId = new Patient();
        Patient withEmptyId = new Patient();
        withEmptyId.setId("");
        ResourceAccessorR5 withoutIdAccessor = new ResourceAccessorR5(sharedCache, withoutId);
        ResourceAccessorR5 withEmptyIdAccessor = new ResourceAccessorR5(sharedCache, withEmptyId);
        // when
        Optional<String> first = withoutIdAccessor.getId();
        Optional<String> second = withEmptyIdAccessor.getId();
        // then
        assertThat(first).isEmpty();
        assertThat(second).isEmpty();
        assertThat(first).isEqualTo(second);
    }

    /**
     * Deterministic single-threaded reproduction of the race between hasId() and getId(): if the
     * id disappears between the check and the read, the strict Optional.of(...) surfaces an NPE
     * instead of degrading into Optional.empty().
     */
    @Test
    void test_GetId_RaceBetweenHasIdAndGetId_SurfacesAsNullPointerException() {
        // given
        AtomicReference<String> holder = new AtomicReference<>("race-id");
        Resource racing = mock(Resource.class);
        when(racing.hasId()).thenAnswer(invocation -> {
            // id vanishes right after the presence check
            holder.set(null);
            return true;
        });
        when(racing.getId()).thenAnswer(invocation -> holder.get());
        ResourceAccessorR5 localAccessor = new ResourceAccessorR5(sharedCache, racing);
        // when / then
        assertThatThrownBy(localAccessor::getId).isInstanceOf(NullPointerException.class);
    }
}