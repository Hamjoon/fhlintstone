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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4b.model.Bundle;
import org.hl7.fhir.r4b.model.Resource;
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
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.withSettings;
import java.io.IOException;
import java.lang.reflect.Field;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.hl7.fhir.r4b.model.Encounter;
import org.hl7.fhir.r4b.model.Observation;
import org.hl7.fhir.r4b.model.Patient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ResourceAccessorR4B_getId_Test {

    /**
     * Shared (static) dependency of the target class.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR resource handed over to the target class.
     */
    @Mock
    private Resource resource;

    /**
     * The instance under test.
     */
    private ResourceAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // GIVEN the accessor cache (accessor factory) required by the constructor
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN a fresh accessor wrapping the mocked resource
        accessor = new ResourceAccessorR4B(cache, resource);
    }

    @AfterEach
    void teardownAfterEach() {
        // release the reference to the instance under test
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // release the shared dependency
        cache = null;
    }

    /**
     * Injects (or clears) the private {@code resource} field of the accessor via reflection.
     * Used to simulate broken / half-initialised accessors without touching production code.
     */
    private static void setResourceField(final ResourceAccessorR4B target, final Resource value) {
        try {
            final Field field = ResourceAccessorR4B.class.getDeclaredField("resource");
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("unable to inject the wrapped resource", e);
        }
    }

    /**
     * Builds an accessor whose wrapped resource reference is {@code null}.
     */
    private static ResourceAccessorR4B accessorWithNullResource() {
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, new Patient());
        setResourceField(target, null);
        return target;
    }

    private static void awaitQuietly(final CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static Stream<Arguments> r4bResourceTypes() {
        return Stream.of(Arguments.of("Patient", (Supplier<Resource>) Patient::new, "pat-1", true), Arguments.of("Bundle", (Supplier<Resource>) Bundle::new, "bundle-42", true), Arguments.of("Observation", (Supplier<Resource>) Observation::new, "obs-9", true), Arguments.of("Encounter", (Supplier<Resource>) Encounter::new, null, false));
    }

    @Test
    void test_GetId_WithoutValue() {
        // GIVEN a resource without an id
        when(resource.hasId()).thenReturn(false);
        // WHEN the id is requested
        final Optional<String> id = accessor.getId();
        // THEN no id is reported
        assertThat(id).isEmpty();
    }

    @Test
    void test_GetId_WithValue() {
        // GIVEN a resource carrying an id
        final String expectedId = "Lorem ipsum";
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenReturn(expectedId);
        // WHEN the id is requested
        final Optional<String> id = accessor.getId();
        // THEN the id of the wrapped resource is returned
        assertThat(id).isPresent().contains(expectedId);
    }

    @Test
    void test_GetId_WithRealResourceInstance() {
        // GIVEN a real (non mocked) FHIR resource that carries an id
        final Resource real = new Bundle().setId("red");
        final ResourceAccessorR4B realAccessor = new ResourceAccessorR4B(cache, real);
        // WHEN the id is requested
        final Optional<String> id = realAccessor.getId();
        // THEN the identifier of the real resource is returned
        assertThat(id).contains("red");
    }

    @Test
    void test_GetId_WithRealResourceInstanceWithoutId() {
        // GIVEN a real (non mocked) FHIR resource without an id
        final Resource real = new Bundle();
        final ResourceAccessorR4B realAccessor = new ResourceAccessorR4B(cache, real);
        // WHEN the id is requested
        final Optional<String> id = realAccessor.getId();
        // THEN no identifier is available
        assertThat(id).isEmpty();
    }

    @ParameterizedTest(name = "id \"\"{0}\"\" is reported verbatim")
    @ValueSource(strings = { "example", "Patient/123", "a1B2c3D4e5F6g7H8i9J0", "urn:oid:1.2.276.0.72345" })
    @DisplayName("TRUE branch: the raw id of a concrete R4B resource is wrapped into a present Optional")
    void test_GetId_TrueBranch_PreservesIdVerbatim(final String id) {
        // GIVEN a concrete R4B resource whose id was set explicitly
        final Patient patient = new Patient();
        patient.setId(id);
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        // WHEN the id is requested
        final Optional<String> result = target.getId();
        // THEN the presence flag is set and the payload equals the stored id exactly
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(id);
    }

    @Test
    @DisplayName("FALSE branch: a freshly created resource without any id yields Optional.empty()")
    void test_GetId_FalseBranch_FreshResourceWithoutId() {
        // GIVEN a resource on which setId() was never called
        final Resource real = new Patient();
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, real);
        // WHEN the id is requested
        final Optional<String> id = target.getId();
        // THEN the else branch returns an empty Optional (never null)
        assertThat(id).isNotEqualTo(null);
        assertThat(id.isPresent()).isFalse();
        assertThat(id.orElse(null)).isNull();
    }

    @Test
    @DisplayName("FALSE branch: an explicitly cleared (null) id is treated as 'no id'")
    void test_GetId_FalseBranch_ExplicitlyClearedId() {
        // GIVEN a resource whose id was assigned and then removed again
        final Patient patient = new Patient();
        patient.setId("temporarily");
        patient.setId((String) null);
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        // WHEN the id is requested
        final Optional<String> id = target.getId();
        // THEN absence is reported
        assertThat(id).isEmpty();
    }

    @Test
    @DisplayName("FALSE branch boundary: an empty-string id is reported as absence")
    void test_GetId_FalseBranch_EmptyStringId() {
        // GIVEN a resource carrying an empty id
        final Patient patient = new Patient();
        patient.setId("");
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        // WHEN the id is requested
        final Optional<String> id = target.getId();
        // THEN the presence probe drives the else branch -> Optional.empty()
        assertThat(id).isEmpty();
    }

    @Test
    @DisplayName("FALSE branch: a blank payload is ignored once the presence probe reports absence")
    void test_GetId_FalseBranch_BlankPayloadIsNeverConsulted() {
        // GIVEN a contradictory stub: hasId() == false although getId() would deliver a blank value
        lenient().when(resource.hasId()).thenReturn(false);
        lenient().when(resource.getId()).thenReturn(" ");
        // WHEN the id is requested
        final Optional<String> id = accessor.getId();
        // THEN the value is silently ignored and the value getter is never consulted
        assertThat(id).isEmpty();
        verify(resource, never()).getId();
    }

    @Test
    @DisplayName("Idempotency: repeated invocations return equal results")
    void test_GetId_IsIdempotent() {
        // GIVEN a resource with a stable id
        final Patient patient = new Patient();
        patient.setId("stable-id");
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        // WHEN the id is requested twice
        final Optional<String> first = target.getId();
        final Optional<String> second = target.getId();
        // THEN the method is side-effect free
        assertThat(first).isEqualTo(second).contains("stable-id");
    }

    @Test
    @DisplayName("Dynamic state change: the accessor delegates to the live resource")
    void test_GetId_ReflectsLateIdAssignment() {
        // GIVEN a resource without an id
        final Patient patient = new Patient();
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        assertThat(target.getId()).isEmpty();
        // WHEN an id is assigned afterwards
        patient.setId("late-id");
        // THEN the new value is observed immediately (no stale/cached verdict)
        assertThat(target.getId()).contains("late-id");
    }

    @Test
    @DisplayName("Defensive case: a null resource reference makes getId() fail with a NullPointerException")
    void test_GetId_WithNullResourceReferenceThrows() {
        // GIVEN an accessor whose wrapped resource reference is absent
        final ResourceAccessorR4B broken = accessorWithNullResource();
        // WHEN / THEN the presence probe dereferences null
        assertThatThrownBy(broken::getId).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Cross-check: two accessors around one resource agree on the id")
    void test_GetId_AgreementOfAccessorsSharingAResource() {
        // GIVEN one resource shared by two accessors
        final Patient shared = new Patient();
        shared.setId("shared-id");
        final ResourceAccessorR4B one = new ResourceAccessorR4B(cache, shared);
        final ResourceAccessorR4B two = new ResourceAccessorR4B(cache, shared);
        // WHEN both ids are requested
        final Optional<String> first = one.getId();
        final Optional<String> second = two.getId();
        // THEN both report the same value ...
        assertThat(first).isEqualTo(second).contains("shared-id");
        // ... and the equals/hashCode contract stays consistent (equal objects share a hashCode).
        // NOTE: the generated equals() delegates to the superclass (callSuper = true), therefore
        //       equality of two *distinct* accessor instances additionally depends on the inherited
        //       contract - only the documented invariant is asserted here.
        assertThat(one).isEqualTo(one);
        assertThat(one.hashCode()).isEqualTo(one.hashCode());
        if (one.equals(two)) {
            assertThat(one.hashCode()).isEqualTo(two.hashCode());
        }
    }

    @ParameterizedTest(name = "boundary id \"{0}\" survives unchanged")
    @ValueSource(strings = { "0", ".", "-", "  padded-id  " })
    @DisplayName("Boundary ids are passed through without falsiness/truthiness or trim interpretation")
    void test_GetId_BoundaryValuesArePassedThrough(final String id) {
        // GIVEN a resource carrying a boundary value as id
        final Patient patient = new Patient();
        patient.setId(id);
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        // WHEN the id is requested
        final Optional<String> result = target.getId();
        // THEN the exact string is returned (no trim, no interpretation)
        assertThat(result).isPresent().contains(id);
        assertThat(result.get()).isEqualTo(id);
        assertThat(result.get()).hasSize(id.length());
    }

    @Test
    @DisplayName("Unicode and supplementary-plane (surrogate pair) ids survive unchanged")
    void test_GetId_WithUnicodeAndEmojiId() {
        // GIVEN a resource with a multi-byte / surrogate-pair id
        final String exotic = "\u00e4\u00f6\u00fc-\u65e5\u672c\u8a9e-\uD83D\uDE80";
        final Patient patient = new Patient();
        patient.setId(exotic);
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        // WHEN the id is requested
        final Optional<String> result = target.getId();
        // THEN nothing is re-encoded, transliterated or corrupted
        assertThat(result).contains(exotic);
        assertThat(result.get()).isEqualTo(exotic);
    }

    @Test
    @DisplayName("Control characters (tab / newline) are preserved exactly")
    void test_GetId_WithControlCharacters() {
        // GIVEN a resource whose id contains control characters
        final String raw = "id\t\nwith-control-chars";
        final Patient patient = new Patient();
        patient.setId(raw);
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        // WHEN the id is requested
        final Optional<String> result = target.getId();
        // THEN the raw string travels through untouched
        assertThat(result).contains(raw);
    }

    @Test
    @DisplayName("Very long ids (10k characters) are neither truncated nor chunked")
    void test_GetId_WithVeryLongId() {
        // GIVEN a resource with a 10,000 character id
        final StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            builder.append("abcdefghij");
        }
        final String longId = builder.toString();
        final Patient patient = new Patient();
        patient.setId(longId);
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        // WHEN the id is requested
        final Optional<String> result = target.getId();
        // THEN the complete value is delivered
        assertThat(result).isPresent();
        assertThat(result.get()).hasSize(10000).isEqualTo(longId);
    }

    @ParameterizedTest(name = "{0}: id = {2}")
    @MethodSource("r4bResourceTypes")
    @DisplayName("The accessor is generic over all DomainResource-derived types")
    void test_GetId_PolymorphicAcrossResourceTypes(final String typeName, final Supplier<Resource> factory, final String id, final boolean carriesId) {
        // GIVEN a concrete resource type (optionally carrying an id)
        final Resource instance = factory.get();
        if (carriesId) {
            instance.setId(id);
        }
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, instance);
        // WHEN the id is requested through the common Resource interface
        final Optional<String> result = target.getId();
        // THEN the corresponding branch is taken for every model class
        if (carriesId) {
            assertThat(result).contains(id);
        } else {
            assertThat(result).isEmpty();
        }
    }

    @Test
    @DisplayName("Reverse transition: removing a valid id immediately reports absence")
    void test_GetId_TransitionFromPresentToAbsent() {
        // GIVEN a resource with a valid id
        final Patient patient = new Patient();
        patient.setId("temp");
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        assertThat(target.getId()).contains("temp");
        // WHEN the id is removed
        patient.setId((String) null);
        // THEN absence is reported right away (no stale value)
        assertThat(target.getId()).isEmpty();
    }

    @Test
    @DisplayName("Overwrite: only the most recently assigned id wins")
    void test_GetId_LatestAssignmentWins() {
        // GIVEN a resource whose id is overwritten before the first read
        final Patient patient = new Patient();
        patient.setId("first");
        patient.setId("second");
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        // WHEN the id is requested
        final Optional<String> result = target.getId();
        // THEN the latest value is exposed
        assertThat(result).contains("second");
    }

    @Test
    @DisplayName("Two accessors around the same Resource observe each other's mutations")
    void test_GetId_SharedResourceMutationsAreVisible() {
        // GIVEN two accessors constructed around the very same Resource instance
        final Patient shared = new Patient();
        shared.setId("shared");
        final ResourceAccessorR4B one = new ResourceAccessorR4B(cache, shared);
        final ResourceAccessorR4B two = new ResourceAccessorR4B(cache, shared);
        assertThat(one.getId()).contains("shared");
        assertThat(two.getId()).contains("shared");
        // WHEN the shared resource is mutated
        shared.setId("updated");
        // THEN both accessors observe the new value (live reference, no snapshot)
        assertThat(one.getId()).contains("updated");
        assertThat(two.getId()).contains("updated");
    }

    @Test
    @DisplayName("Reset with an empty string drives the branch selection dynamically")
    void test_GetId_ResetWithEmptyString() {
        // GIVEN a resource with a valid id
        final Patient patient = new Patient();
        patient.setId("valid");
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        // WHEN the id is reset to an empty string
        patient.setId("");
        // THEN the presence probe flips to false and absence is reported
        assertThat(target.getId()).isEmpty();
    }

    @Test
    @DisplayName("Structural equality of the returned container")
    void test_GetId_ReturnedContainerMatchesExpectedOptional() {
        // GIVEN a resource with a known id
        final Patient patient = new Patient();
        patient.setId("example");
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        // WHEN the id is requested
        final Optional<String> result = target.getId();
        // THEN the whole container matches the expected Optional
        assertThat(result).isEqualTo(Optional.of("example"));
    }

    @Test
    @DisplayName("Purity: the underlying resource state is not mutated by getId()")
    void test_GetId_DoesNotMutateTheWrappedResource() {
        // GIVEN a resource with a known id
        final Patient patient = new Patient();
        patient.setId("example");
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        // WHEN the id is requested
        target.getId();
        // THEN the resource is untouched
        assertThat(patient.hasId()).isTrue();
        assertThat(patient.getId()).isEqualTo("example");
    }

    @Test
    @DisplayName("A new Optional instance is produced on every call (no cached instance)")
    void test_GetId_ProducesANewInstancePerCall() {
        // GIVEN a resource with a stable id
        final Patient patient = new Patient();
        patient.setId("stable-id");
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        // WHEN the id is requested twice
        final Optional<String> first = target.getId();
        final Optional<String> second = target.getId();
        // THEN different instances carry the same semantic value
        assertThat(first).isNotSameAs(second);
        assertThat(first).isEqualTo(second);
    }

    @Test
    @DisplayName("Contract guarantee: the returned Optional is never null in either branch")
    void test_GetId_NeverReturnsNull() {
        // GIVEN a resource without an id ...
        final ResourceAccessorR4B withoutId = new ResourceAccessorR4B(cache, new Patient());
        // ... and one with an id
        final Patient withId = new Patient();
        withId.setId("present");
        final ResourceAccessorR4B present = new ResourceAccessorR4B(cache, withId);
        // WHEN both ids are requested
        final Optional<String> empty = withoutId.getId();
        final Optional<String> value = present.getId();
        // THEN callers may safely dereference the result in both branches
        assertThat(empty).isNotNull().isEmpty();
        assertThat(value).isNotNull().isPresent();
    }

    @Test
    @DisplayName("Type and identity of the payload: the very same String instance is exposed")
    void test_GetId_ExposesTheIdenticalStringInstance() {
        // GIVEN a resource carrying a specific String instance
        final String rawId = "example";
        final Patient patient = new Patient();
        patient.setId(rawId);
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        // WHEN the id is requested
        final Optional<String> result = target.getId();
        // THEN the payload is the identical String instance held by the resource
        assertThat(result.get().getClass()).isEqualTo(String.class);
        assertThat(result.get()).isSameAs(patient.getId());
    }

    @Test
    @DisplayName("Accessors wrapping resources with different ids are unequal")
    void test_GetId_AccessorsWithDifferentIdsAreUnequal() {
        // GIVEN two resources with different ids
        final Patient a = new Patient();
        a.setId("id-a");
        final Patient b = new Patient();
        b.setId("id-b");
        final ResourceAccessorR4B accessorA = new ResourceAccessorR4B(cache, a);
        final ResourceAccessorR4B accessorB = new ResourceAccessorR4B(cache, b);
        // WHEN the ids are requested
        final Optional<String> idA = accessorA.getId();
        final Optional<String> idB = accessorB.getId();
        // THEN the results differ accordingly and the accessors are not equal
        assertThat(idA).contains("id-a");
        assertThat(idB).contains("id-b");
        assertThat(idA).isNotEqualTo(idB);
        assertThat(accessorA).isNotEqualTo(accessorB);
    }

    @Test
    @DisplayName("An accessor with an id and one without an id are not equal")
    void test_GetId_AccessorWithIdIsNotEqualToAccessorWithoutId() {
        // GIVEN one resource with an id and one without
        final Patient withId = new Patient();
        withId.setId("id-a");
        final ResourceAccessorR4B present = new ResourceAccessorR4B(cache, withId);
        final ResourceAccessorR4B absent = new ResourceAccessorR4B(cache, new Patient());
        // WHEN the ids are requested
        final Optional<String> first = present.getId();
        final Optional<String> second = absent.getId();
        // THEN the containers differ and the accessors are unequal
        assertThat(first).contains("id-a");
        assertThat(second).isEmpty();
        assertThat(present).isNotEqualTo(absent);
    }

    @Test
    @DisplayName("Foreign objects and null never compare equal, getId() remains unaffected")
    void test_GetId_EqualityTypeSafety() {
        // GIVEN an accessor with a valid id
        final Patient patient = new Patient();
        patient.setId("example");
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        // THEN null and foreign objects are never equal ...
        assertThat(target.equals(null)).isFalse();
        assertThat(target.equals(new Object())).isFalse();
        assertThat(target).isNotEqualTo(null);
        assertThat(target).isNotEqualTo(new Object());
        // ... while getId() keeps working
        assertThat(target.getId()).contains("example");
    }

    @Test
    @DisplayName("Inconsistent stub: hasId() == true with getId() == null aborts with a NullPointerException")
    void test_GetId_InconsistentStub_PresentFlagWithoutValue() {
        // GIVEN a resource claiming an id that cannot be delivered
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenReturn(null);
        // WHEN / THEN the method trusts hasId() and Optional.of(null) throws
        assertThatThrownBy(() -> accessor.getId()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("FALSE branch ignores a contradictory getId() stub completely")
    void test_GetId_FalseBranch_IgnoresContradictoryValue() {
        // GIVEN hasId() == false while getId() would return a value
        when(resource.hasId()).thenReturn(false);
        lenient().when(resource.getId()).thenReturn("ignored");
        // WHEN the id is requested
        final Optional<String> id = accessor.getId();
        // THEN the value is never read and absence is reported
        assertThat(id).isEmpty();
        verify(resource, never()).getId();
    }

    @Test
    @DisplayName("Interaction pattern: one presence probe followed by at most one value read")
    void test_GetId_CollaborationPattern() {
        // GIVEN a resource reporting an id
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenReturn("probe-id");
        // WHEN the id is requested
        final Optional<String> id = accessor.getId();
        // THEN exactly one presence probe and one value read happened
        assertThat(id).contains("probe-id");
        verify(resource, times(1)).hasId();
        verify(resource, times(1)).getId();
        verify(resource, times(1)).hasId();
    }

    @Test
    @DisplayName("Thread-safety smoke test: 8 threads x 1000 reads of an immutable id")
    void test_GetId_ConcurrentReadsAreConsistent() throws Exception {
        // GIVEN an accessor around a resource whose id never changes
        final Patient stable = new Patient();
        stable.setId("concurrent-id");
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, stable);
        final int threads = 8;
        final int iterations = 1000;
        final ExecutorService pool = Executors.newFixedThreadPool(threads);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<List<Optional<String>>>> futures = new ArrayList<>();
        try {
            // WHEN many threads read the id concurrently
            for (int t = 0; t < threads; t++) {
                futures.add(pool.submit(() -> {
                    awaitQuietly(startGate);
                    final List<Optional<String>> seen = new ArrayList<>(iterations);
                    for (int i = 0; i < iterations; i++) {
                        seen.add(target.getId());
                    }
                    return seen;
                }));
            }
            startGate.countDown();
            // THEN every single read delivers the stable id without any exception
            for (Future<List<Optional<String>>> future : futures) {
                for (Optional<String> result : future.get(60, TimeUnit.SECONDS)) {
                    assertThat(result).isNotNull().contains("concurrent-id");
                }
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("A failing presence probe surfaces as IllegalStateException (no try/catch, no masking)")
    void test_GetId_HasIdFailurePropagatesIllegalState() {
        // GIVEN a resource whose presence probe explodes
        when(resource.hasId()).thenThrow(new IllegalStateException("corrupted resource"));
        // WHEN / THEN the exception leaves getId() unchanged
        assertThatThrownBy(() -> accessor.getId()).isInstanceOf(IllegalStateException.class).hasMessage("corrupted resource");
    }

    @Test
    @DisplayName("An externally raised NullPointerException keeps its original message")
    void test_GetId_HasIdFailurePropagatesNullPointerWithMessage() {
        // GIVEN a resource raising a descriptive NPE
        when(resource.hasId()).thenThrow(new NullPointerException("null element found in resource"));
        // WHEN / THEN type and message are propagated verbatim
        assertThatThrownBy(() -> accessor.getId()).isInstanceOf(NullPointerException.class).hasMessage("null element found in resource");
    }

    @Test
    @DisplayName("Read-only resource: fail-fast with UnsupportedOperationException and no fallback read")
    void test_GetId_UnsupportedOperationFailsFastWithoutReadingId() {
        // GIVEN a resource rejecting the presence probe
        when(resource.hasId()).thenThrow(new UnsupportedOperationException("read-only resource"));
        // WHEN / THEN the operation fails fast ...
        assertThatThrownBy(() -> accessor.getId()).isInstanceOf(UnsupportedOperationException.class).hasMessage("read-only resource");
        // ... and the id is never consulted afterwards
        verify(resource, never()).getId();
    }

    @Test
    @DisplayName("JVM Errors from the presence probe are propagated unwrapped")
    void test_GetId_ErrorFromPresenceProbeIsNotCaught() {
        // GIVEN a resource raising an Error
        when(resource.hasId()).thenThrow(new StackOverflowError());
        // WHEN / THEN the Error travels straight through (the method never catches Throwable)
        assertThatThrownBy(() -> accessor.getId()).isInstanceOf(StackOverflowError.class);
    }

    @Test
    @DisplayName("Sneaky checked exceptions escape getId() untouched")
    void test_GetId_SneakyCheckedExceptionPropagates() {
        // GIVEN a resource sneakily throwing an undeclared checked exception
        doAnswer(invocation -> {
            throw new IOException("io failure");
        }).when(resource).hasId();
        // WHEN / THEN the IOException propagates and no Optional is produced
        assertThatThrownBy(() -> accessor.getId()).isInstanceOf(IOException.class).hasMessage("io failure");
    }

    @Test
    @DisplayName("Degradation over time: late failures of the presence probe are not hidden")
    void test_GetId_StatefulResourceDegradesOverTime() {
        // GIVEN a presence probe that works three times and then fails
        when(resource.hasId()).thenReturn(false, false, false).thenThrow(new IllegalStateException("degraded"));
        // WHEN the id is requested repeatedly
        assertThat(accessor.getId()).isEmpty();
        assertThat(accessor.getId()).isEmpty();
        assertThat(accessor.getId()).isEmpty();
        // THEN the fourth call surfaces the failure (no retry loop / cached verdict)
        assertThatThrownBy(() -> accessor.getId()).isInstanceOf(IllegalStateException.class).hasMessage("degraded");
    }

    @Test
    @DisplayName("A failing value read in the TRUE branch is not guarded")
    void test_GetId_IdReadFailurePropagates() {
        // GIVEN a resource that reports an id but cannot deliver it
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenThrow(new IllegalStateException("id unavailable"));
        // WHEN / THEN the failure bubbles up instead of degrading into Optional.empty()
        assertThatThrownBy(() -> accessor.getId()).isInstanceOf(IllegalStateException.class).hasMessage("id unavailable");
    }

    @Test
    @DisplayName("The cause chain of a collaborator failure is preserved identically")
    void test_GetId_PreservesCauseChain() {
        // GIVEN a wrapped collaborator failure
        final SQLException root = new SQLException("db down");
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenThrow(new RuntimeException(root));
        // WHEN the id is requested
        final Throwable thrown = catchThrowable(() -> accessor.getId());
        // THEN the wrapper and the very same cause instance are delivered
        assertThat(thrown).isInstanceOf(RuntimeException.class);
        assertThat(thrown.getCause()).isSameAs(root);
    }

    @Test
    @DisplayName("AssertionErrors raised inside the resource model bubble up as Errors")
    void test_GetId_AssertionErrorFromIdReadPropagates() {
        // GIVEN a resource violating an invariant
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenThrow(new AssertionError("invariant violated"));
        // WHEN / THEN the AssertionError is not degraded into Optional.empty()
        assertThatThrownBy(() -> accessor.getId()).isInstanceOf(AssertionError.class).hasMessage("invariant violated");
    }

    @Test
    @DisplayName("Fail-fast per invocation: a transient failure leaves no poisoned state behind")
    void test_GetId_TransientFailureDoesNotPoisonSubsequentCalls() {
        // GIVEN a value read failing once and succeeding afterwards
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenThrow(new NullPointerException()).thenReturn("recovered-id");
        // WHEN the id is requested twice
        assertThatThrownBy(() -> accessor.getId()).isInstanceOf(NullPointerException.class);
        // THEN the second call recovers cleanly
        assertThat(accessor.getId()).contains("recovered-id");
    }

    @Test
    @DisplayName("Reflectively cleared resource field: the field is re-read on every invocation")
    void test_GetId_FieldNulledAfterValidInvocation() {
        // GIVEN a fully initialised accessor
        final Patient patient = new Patient();
        patient.setId("example");
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, patient);
        assertThat(target.getId()).contains("example");
        // WHEN the private field is nulled behind the accessor's back
        setResourceField(target, null);
        // THEN the next invocation dereferences null at this.resource.hasId()
        assertThatThrownBy(target::getId).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Framework-created instance (constructor bypassed) fails only on getId()")
    void test_GetId_OnInstanceCreatedWithoutConstructorExecution() {
        // GIVEN an accessor allocated by a framework (Objenesis-style, constructor never executed)
        final ResourceAccessorR4B halfInitialised = mock(ResourceAccessorR4B.class, withSettings().defaultAnswer(CALLS_REAL_METHODS));
        // THEN the object itself exists and tolerates Object-contract calls ...
        assertThat(halfInitialised).isNotNull();
        assertThat(halfInitialised.hashCode()).isEqualTo(halfInitialised.hashCode());
        assertThat(halfInitialised.equals(halfInitialised)).isTrue();
        // ... while reading the id dereferences the missing resource
        assertThatThrownBy(halfInitialised::getId).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Present-but-empty payload IS wrapped: no emptiness re-validation happens")
    void test_GetId_WrapsEmptyStringWhenPresenceProbeIsTrue() {
        // GIVEN a stub claiming an id whose payload is the empty string
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenReturn("");
        // WHEN the id is requested
        final Optional<String> id = accessor.getId();
        // THEN the container is present although the payload is empty
        assertThat(id).isPresent();
        assertThat(id.get()).isEmpty();
    }

    @Test
    @DisplayName("Blank payload is not rejected by any isBlank()/trim() logic")
    void test_GetId_WrapsWhitespacePayloadUntrimmed() {
        // GIVEN a stub delivering a whitespace-only payload
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenReturn("   ");
        // WHEN the id is requested
        final Optional<String> id = accessor.getId();
        // THEN the value is present, untrimmed and of length 3
        assertThat(id).isPresent().contains("   ");
        assertThat(id.get()).hasSize(3);
    }

    @Test
    @DisplayName("Drifting payload: each call reflects current state, a drifting null aborts")
    void test_GetId_DriftingPayloadSequence() {
        // GIVEN a stub whose payload drifts from "a" to "b" to null
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenReturn("a", "b").thenReturn(null);
        // WHEN the id is requested three times
        assertThat(accessor.getId()).contains("a");
        assertThat(accessor.getId()).contains("b");
        // THEN the drifting null triggers the fail-fast contract of Optional.of(...)
        assertThatThrownBy(() -> accessor.getId()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Branch flip: the if-condition is re-evaluated on every invocation")
    void test_GetId_BranchFlipIsReEvaluated() {
        // GIVEN a presence probe flipping from true to false
        when(resource.hasId()).thenReturn(true, true, false);
        when(resource.getId()).thenReturn("x");
        // WHEN the id is requested three times
        assertThat(accessor.getId()).contains("x");
        assertThat(accessor.getId()).contains("x");
        // THEN the flipped probe switches to the else branch (no sticky decision)
        assertThat(accessor.getId()).isEmpty();
    }

    @Test
    @DisplayName("Genuine partially initialised resource: the real hasId() tolerates it")
    void test_GetId_WithSpyOfPartiallyInitialisedResource() {
        // GIVEN a spied (but otherwise genuine) resource whose id element was never initialised
        final Patient spyResource = spy(new Patient());
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, spyResource);
        // WHEN / THEN the FALSE branch works and no exception escapes the real implementation
        assertThat(target.getId()).isEmpty();
        verify(spyResource, never()).setId(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    @DisplayName("Stress test: unsynchronised hasId()/getId() against concurrent mutation")
    void test_GetId_UnderConcurrentMutationNeverYieldsNullContainer() throws Exception {
        // GIVEN a shared resource mutated by a writer thread
        final String raceId = "race-id";
        final Patient shared = new Patient();
        shared.setId(raceId);
        final ResourceAccessorR4B target = new ResourceAccessorR4B(cache, shared);
        final int readerCount = 4;
        final int readsPerReader = 2000;
        final ExecutorService pool = Executors.newFixedThreadPool(readerCount + 1);
        final CountDownLatch startGate = new CountDownLatch(1);
        final CountDownLatch readersDone = new CountDownLatch(readerCount);
        final AtomicBoolean stopWriter = new AtomicBoolean(false);
        final List<Throwable> unexpected = Collections.synchronizedList(new ArrayList<>());
        try {
            // GIVEN a writer toggling the id between "race-id" and null
            pool.execute(() -> {
                awaitQuietly(startGate);
                while (!stopWriter.get()) {
                    shared.setId(raceId);
                    shared.setId((String) null);
                }
            });
            // WHEN readers hammer getId() concurrently
            for (int r = 0; r < readerCount; r++) {
                pool.execute(() -> {
                    awaitQuietly(startGate);
                    try {
                        for (int i = 0; i < readsPerReader; i++) {
                            try {
                                final Optional<String> result = target.getId();
                                if (result == null) {
                                    unexpected.add(new AssertionError("null container returned"));
                                } else if (!result.isPresent() && !raceId.equals(result.get())) {
                                    unexpected.add(new AssertionError("corrupt id: " + result));
                                }
                            } catch (NullPointerException documentedRace) {
                                // documented TOCTOU window - tolerated by design
                            } catch (Throwable t) {
                                unexpected.add(t);
                            }
                        }
                    } finally {
                        readersDone.countDown();
                    }
                });
            }
            startGate.countDown();
            assertThat(readersDone.await(60, TimeUnit.SECONDS)).isTrue();
            // THEN no null container, no corrupt value and no unexpected exception occurred
            assertThat(unexpected).isEmpty();
        } finally {
            stopWriter.set(true);
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("Deterministic TOCTOU simulation: probe sees an id, value read sees none")
    void test_GetId_DeterministicCheckThenActRace() {
        // GIVEN a stub reproducing the interleaving deterministically (hasId() == true, getId() == null)
        when(resource.hasId()).thenReturn(true);
        when(resource.getId()).thenReturn(null);
        // WHEN / THEN the inherent TOCTOU weakness produces a NullPointerException
        assertThatThrownBy(() -> accessor.getId()).isInstanceOf(NullPointerException.class);
    }
}
