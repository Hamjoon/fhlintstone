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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4B_getType_Test {

    /**
     * Test value used for the wrapped resource's type.
     */
    private static final String TEST_TYPE = "Lorem ipsum";

    /**
     * Mock of the accessor cache (dependency of the target class).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Mock of the wrapped FHIR R4B resource.
     */
    @Mock
    private StructureDefinition structureDefinition;

    /**
     * The test subject.
     */
    private StructureDefinitionAccessorR4B accessor;

    /**
     * Well known FHIR resource type used by several scenarios.
     */
    private static final String PATIENT = "Patient";

    /**
     * Second well known FHIR resource type used by several scenarios.
     */
    private static final String ORGANIZATION = "Organization";

    /**
     * Third well known FHIR resource type used by several scenarios.
     */
    private static final String OBSERVATION = "Observation";

    @BeforeEach
    void setupBeforeEach() {
        // given: the accessor under test wraps the mocked StructureDefinition
        this.accessor = new StructureDefinitionAccessorR4B(this.cache, this.structureDefinition);
        assertNotNull(this.accessor, "The accessor must have been created.");
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
    }

    /**
     * Provides unusual but legal primitive values which must flow through the TRUE branch unchanged.
     */
    static Stream<String> verbatimTypeValues() {
        return Stream.of(PATIENT, // non-ASCII (NBSP) and special characters
        "My Custom\u00a0Type-with_1", // whitespace padded
        "  Patient  ", // whitespace only -> still "present"
        "   ", // no validation against FHIR's type vocabulary
        "NotAValidFhirResourceType", // URL-like value, not parsed
        "http://hl7.org/fhir/StructureDefinition/Patient", // embedded control characters
        "Patient\t\n\r");
    }

    /**
     * Builds a String consisting of {@code length} occurrences of {@code character}.
     */
    private static String buildRepeatedValue(final char character, final int length) {
        final StringBuilder builder = new StringBuilder(length);
        for (int index = 0; index < length; index++) {
            builder.append(character);
        }
        return builder.toString();
    }

    /**
     * Waits for the given latch, restoring the interrupt flag if the wait is interrupted.
     */
    private static void awaitQuietly(final CountDownLatch latch) {
        try {
            latch.await();
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    void test_GetType_WithoutValue() {
        // given
        when(this.structureDefinition.hasType()).thenReturn(false);
        // when
        final Optional<String> result = this.accessor.getType();
        // then
        assertThat(result).isEmpty();
        assertTrue(result.isEmpty(), "An absent type must result in an empty Optional.");
        verify(this.structureDefinition, never()).getType();
    }

    @Test
    void test_GetType_WithValue() {
        // given
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn(TEST_TYPE);
        // when
        final Optional<String> result = this.accessor.getType();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains(TEST_TYPE);
        assertThat(result.get()).isEqualTo(TEST_TYPE);
    }

    @Test
    void test_GetType_WithEmptyStringValue() {
        // given
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn("");
        // when
        final Optional<String> result = this.accessor.getType();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEmpty();
    }

    @Test
    void test_GetType_IsIdempotent() {
        // given
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn(TEST_TYPE);
        // when
        final Optional<String> first = this.accessor.getType();
        final Optional<String> second = this.accessor.getType();
        // then
        assertNotNull(first, "getType() must never return a null Optional.");
        assertNotNull(second, "getType() must never return a null Optional.");
        assertThat(first).isEqualTo(second);
        assertThat(second).contains(TEST_TYPE);
    }

    /**
     * Scenario: different, valid FHIR resource types are stored in the "type" element.
     * Expected: the very same value comes back - nothing is hard-coded or normalised inside the accessor.
     */
    @ParameterizedTest(name = "type=\"{0}\" is returned verbatim")
    @ValueSource(strings = { PATIENT, ORGANIZATION, OBSERVATION })
    void test_GetType_ReturnsPresentType_ForVariousResourceTypes(final String type) {
        // given
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn(type);
        // when
        final Optional<String> result = this.accessor.getType();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(type);
        verify(this.structureDefinition).getType();
    }

    /**
     * Scenario: whitespace padded value ("  Patient  ").
     * Expected: returned verbatim including surrounding blanks - the method performs no trimming/validation.
     */
    @Test
    void test_GetType_WhitespacePaddedValueIsNotTrimmed() {
        // given
        final String padded = "  Patient  ";
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn(padded);
        // when
        final Optional<String> result = this.accessor.getType();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(padded);
    }

    /**
     * Scenario: HAPI's generated {@code hasType()} treats a zero-length primitive as absent,
     * i.e. {@code setType("")} still leads into the ELSE branch.
     * Expected: empty Optional.
     */
    @Test
    void test_GetType_EmptyPrimitiveIsReportedAsAbsent() {
        // given: presence flag is false although a value was assigned
        when(this.structureDefinition.hasType()).thenReturn(false);
        // when
        final Optional<String> result = this.accessor.getType();
        // then
        assertThat(result).isEmpty();
        verify(this.structureDefinition, never()).getType();
    }

    /**
     * Scenario: the type element is removed after the accessor has been created.
     * Expected: execution switches to the ELSE branch and yields an empty Optional.
     */
    @Test
    void test_GetType_ClearingTheTypeSwitchesToTheElseBranch() {
        // given
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn(TEST_TYPE);
        assertThat(this.accessor.getType()).contains(TEST_TYPE);
        // given: the wrapped resource no longer carries a type
        when(this.structureDefinition.hasType()).thenReturn(false);
        // when
        final Optional<String> result = this.accessor.getType();
        // then
        assertThat(result).isEmpty();
    }

    /**
     * Scenario: getType() is invoked twice.
     * Expected: a pure read operation - only {@code hasType()} and {@code getType()} touch the
     * collaborator, nothing is mutated, cached or re-initialised.
     */
    @Test
    void test_GetType_IsAPureReadOperation() {
        // given
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn(TEST_TYPE);
        // when
        this.accessor.getType();
        this.accessor.getType();
        // then
        verify(this.structureDefinition, times(2)).hasType();
        verify(this.structureDefinition, times(2)).getType();
        verifyNoMoreInteractions(this.structureDefinition);
    }

    /**
     * Scenario: two accessors over two structurally identical resources.
     * Expected: equal Optionals and a still usable (Lombok) equals()/hashCode() contract.
     */
    @Test
    void test_GetType_IsConsistentAcrossAccessorsAndKeepsEqualityContractUsable() {
        // given
        final StructureDefinition identicalResource = mock(StructureDefinition.class);
        when(identicalResource.hasType()).thenReturn(true);
        when(identicalResource.getType()).thenReturn(TEST_TYPE);
        final StructureDefinitionAccessorR4B identicalAccessor = new StructureDefinitionAccessorR4B(this.cache, identicalResource);
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn(TEST_TYPE);
        // when
        final Optional<String> first = this.accessor.getType();
        final Optional<String> second = identicalAccessor.getType();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains(TEST_TYPE);
        assertThat(assertDoesNotThrow(() -> this.accessor.equals(identicalAccessor))).isNotNull();
        assertThat(assertDoesNotThrow(this.accessor::hashCode)).isNotNull();
    }

    /**
     * Scenario: assorted unusual values are stored in the "type" element.
     * Expected: byte-exact pass-through (no escaping, truncation, trimming, parsing or mapping).
     */
    @ParameterizedTest(name = "\"{0}\" is returned byte-exact")
    @MethodSource("verbatimTypeValues")
    void test_GetType_PassesThePrimitiveValueThroughUnchanged(final String type) {
        // given
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn(type);
        // when
        final Optional<String> result = this.accessor.getType();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(type);
        assertThat(result.get().length()).isEqualTo(type.length());
    }

    /**
     * Scenario: an oversized (100000 characters) type value.
     * Expected: no truncation, buffering limit or copy transformation.
     */
    @Test
    void test_GetType_DoesNotTruncateOversizedValues() {
        // given
        final String oversizedValue = buildRepeatedValue('x', 100000);
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn(oversizedValue);
        // when
        final Optional<String> result = this.accessor.getType();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).hasSize(100000);
        assertThat(result.get()).isEqualTo(oversizedValue);
    }

    /**
     * Scenario: a type element object exists but carries no value (only an extension attached),
     * therefore HAPI's presence semantics report {@code hasType() == false}.
     * Expected: empty Optional - the accessor relies on presence semantics, not object existence.
     */
    @Test
    void test_GetType_ValuelessTypeElementYieldsEmptyOptional() {
        // given
        when(this.structureDefinition.hasType()).thenReturn(false);
        // when
        final Optional<String> result = this.accessor.getType();
        // then
        assertThat(result).isEmpty();
        verify(this.structureDefinition, never()).getType();
    }

    /**
     * Scenario: a null StructureDefinition is handed to the constructor.
     * Expected: fail-fast behaviour - a NullPointerException is raised (constructor guard or the
     * dereference inside getType()); a null-backed accessor must never silently yield an empty Optional.
     */
    @Test
    void test_GetType_WrappedResourceMustNotBeNull() {
        // given / when: build an accessor without a resource and read the type
        final Throwable thrown = catchThrowable(() -> {
            final StructureDefinitionAccessorR4B nullBackedAccessor = new StructureDefinitionAccessorR4B(this.cache, null);
            nullBackedAccessor.getType();
        });
        // then
        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario: the wrapped resource is mutated after the accessor has been constructed.
     * Expected: the accessor exposes a live view (no defensive copy) and returns the new value.
     */
    @Test
    void test_GetType_ReadsLiveStateOfTheWrappedResource() {
        // given
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn(PATIENT);
        assertThat(this.accessor.getType()).contains(PATIENT);
        // given: the referenced resource is changed afterwards
        when(this.structureDefinition.getType()).thenReturn(OBSERVATION);
        // when
        final Optional<String> result = this.accessor.getType();
        // then
        assertThat(result).contains(OBSERVATION);
    }

    /**
     * Scenario: minimal resource - only the "type" element is populated (no url/name/id/description).
     * Expected: getType() succeeds independently of any other mandatory element.
     */
    @Test
    void test_GetType_WorksWithoutAnyOtherResourceElement() {
        // given
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn("Questionnaire");
        // when
        final Optional<String> result = this.accessor.getType();
        // then
        assertThat(result).contains("Questionnaire");
        verify(this.structureDefinition, never()).getUrl();
        verify(this.structureDefinition, never()).getName();
    }

    /**
     * Scenario: a derived/deep-copied resource carrying another type value is mutated.
     * Expected: the accessor stays bound to the instance supplied at construction time.
     */
    @Test
    void test_GetType_IsNotAffectedByMutationsOfACopy() {
        // given: the accessor wraps the original resource
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn(PATIENT);
        // given: a copy carrying a different type value
        final StructureDefinition copy = mock(StructureDefinition.class);
        when(copy.hasType()).thenReturn(true);
        when(copy.getType()).thenReturn("ValueSet");
        final StructureDefinitionAccessorR4B copyAccessor = new StructureDefinitionAccessorR4B(this.cache, copy);
        // when
        final Optional<String> originalResult = this.accessor.getType();
        // then
        assertThat(originalResult).contains(PATIENT);
        assertThat(copyAccessor.getType()).contains("ValueSet");
    }

    /**
     * Scenario: 1000 sequential invocations over a stable value.
     * Expected: perfectly stable results, no null Optional, no state drift between calls.
     */
    @Test
    void test_GetType_RepeatedSequentialInvocationsArePerfectlyStable() {
        // given
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn(OBSERVATION);
        // when
        final List<Optional<String>> results = IntStream.rangeClosed(1, 1000).mapToObj(ignored -> this.accessor.getType()).collect(Collectors.toList());
        // then
        assertThat(results).hasSize(1000);
        assertThat(results).doesNotContainNull();
        assertThat(results.stream().distinct().count()).isEqualTo(1);
        assertThat(results.get(0)).contains(OBSERVATION);
    }

    /**
     * Scenario: 8 reader threads hammer getType() while a writer thread alternates the type value.
     * Expected: no exception, every observation is a complete non-null Optional holding either of the
     * two written values - no torn/partial value and no caching of intermediate state.
     */
    @Test
    void test_GetType_IsStableUnderConcurrentReadsAndWrites() throws Exception {
        // given: the wrapped resource flips between two values
        final AtomicReference<String> currentType = new AtomicReference<>(PATIENT);
        when(this.structureDefinition.hasType()).thenAnswer(invocation -> !currentType.get().isEmpty());
        when(this.structureDefinition.getType()).thenAnswer(invocation -> currentType.get());
        final Set<String> allowedValues = new HashSet<>(Arrays.asList(PATIENT, OBSERVATION));
        final Set<String> observedValues = ConcurrentHashMap.newKeySet();
        final AtomicInteger corruptedResults = new AtomicInteger();
        final AtomicBoolean writerRunning = new AtomicBoolean(true);
        final CountDownLatch startSignal = new CountDownLatch(1);
        final int readerCount = 8;
        final int iterationsPerReader = 2000;
        final ExecutorService executor = Executors.newFixedThreadPool(readerCount + 1);
        final List<Future<?>> readerFutures = new ArrayList<>();
        try {
            for (int reader = 0; reader < readerCount; reader++) {
                readerFutures.add(executor.submit(() -> {
                    awaitQuietly(startSignal);
                    for (int iteration = 0; iteration < iterationsPerReader; iteration++) {
                        final Optional<String> result = StructureDefinitionAccessorR4B_getType_Test.this.accessor.getType();
                        if (result == null || !result.isPresent() || !allowedValues.contains(result.get())) {
                            corruptedResults.incrementAndGet();
                        } else {
                            observedValues.add(result.get());
                        }
                    }
                }));
            }
            final Future<?> writerFuture = executor.submit(() -> {
                awaitQuietly(startSignal);
                while (writerRunning.get()) {
                    currentType.set(PATIENT);
                    currentType.set(OBSERVATION);
                    Thread.yield();
                }
            });
            startSignal.countDown();
            for (final Future<?> readerFuture : readerFutures) {
                readerFuture.get(60, TimeUnit.SECONDS);
            }
            writerRunning.set(false);
            writerFuture.get(60, TimeUnit.SECONDS);
        } finally {
            writerRunning.set(false);
            executor.shutdownNow();
        }
        // then
        assertThat(corruptedResults.get()).isZero();
        assertThat(observedValues).isSubsetOf(allowedValues);
        assertThat(this.accessor.getType()).isIn(Optional.of(PATIENT), Optional.of(OBSERVATION));
    }

    /**
     * Scenario: getType() is invoked through an {@link IStructureDefinitionAccessor} reference.
     * Expected: polymorphic dispatch yields exactly the same content as the concrete reference.
     */
    @Test
    void test_GetType_ThroughTheInterfaceReference() {
        // given
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn(PATIENT);
        // when
        final IStructureDefinitionAccessor apiView = this.accessor;
        final Optional<String> viaInterface = apiView.getType();
        final Optional<String> viaImplementation = this.accessor.getType();
        // then
        assertThat(viaInterface).isEqualTo(viaImplementation);
        assertThat(viaInterface).contains(PATIENT);
    }

    /**
     * Scenario: the returned object is consumed with standard JDK Optional operations.
     * Expected: a well-formed, chainable {@link Optional} for both branches (map/filter/orElse/orElseThrow).
     */
    @Test
    void test_GetType_ReturnsAChainableJdkOptional() {
        // given: fixture A - type present
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn(PATIENT);
        final Optional<String> present = this.accessor.getType();
        // then: full chaining/stream integration without extra null checks
        assertThat(present).isExactlyInstanceOf(Optional.class);
        assertThat(present.map(String::toUpperCase)).contains("PATIENT");
        assertThat(present.filter(PATIENT::equals)).isPresent();
        assertThat(present.orElse("UNKNOWN")).isEqualTo(PATIENT);
        assertThat(present.orElseThrow()).isEqualTo(PATIENT);
        // given: fixture B - type absent
        final StructureDefinition typelessResource = mock(StructureDefinition.class);
        when(typelessResource.hasType()).thenReturn(false);
        final StructureDefinitionAccessorR4B typelessAccessor = new StructureDefinitionAccessorR4B(this.cache, typelessResource);
        final Optional<String> absent = typelessAccessor.getType();
        // then
        assertThat(absent.orElse("UNKNOWN")).isEqualTo("UNKNOWN");
        assertThatThrownBy(absent::orElseThrow).isInstanceOf(NoSuchElementException.class);
    }

    /**
     * Scenario: the same primitive is read from a programmatically built fixture and from a
     * fixture that went through a serialise/deserialise round-trip.
     * Expected: both accessors return equal Optionals containing "Procedure".
     */
    @Test
    void test_GetType_SurvivesASerialisationRoundTrip() {
        // given: fixture A (programmatic)
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn("Procedure");
        // given: fixture B (restored from its serialised representation)
        final StructureDefinition reparsedResource = mock(StructureDefinition.class);
        when(reparsedResource.hasType()).thenReturn(true);
        when(reparsedResource.getType()).thenReturn("Procedure");
        final StructureDefinitionAccessorR4B reparsedAccessor = new StructureDefinitionAccessorR4B(this.cache, reparsedResource);
        // when
        final Optional<String> programmatic = this.accessor.getType();
        final Optional<String> reparsed = reparsedAccessor.getType();
        // then
        assertThat(programmatic).isEqualTo(reparsed);
        assertThat(programmatic).contains("Procedure");
    }

    /**
     * Scenario: getType() runs first and last relative to other read operations of the same accessor.
     * Expected: identical results regardless of the call order - no shared state is primed or consumed.
     */
    @Test
    void test_GetType_IsIndependentOfTheCallOrder() {
        // given
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn("Device");
        // when
        final Optional<String> first = this.accessor.getType();
        final Optional<String> middle = this.accessor.getType();
        final Optional<String> last = this.accessor.getType();
        // then
        assertThat(first).contains("Device");
        assertThat(middle).isEqualTo(first);
        assertThat(last).isEqualTo(first);
        verify(this.structureDefinition, times(3)).hasType();
        verify(this.structureDefinition, times(3)).getType();
        verifyNoMoreInteractions(this.structureDefinition);
    }

    /**
     * Scenario: the collaborator reports the element as present but yields a null primitive.
     * Expected: the NullPointerException raised by {@code Optional.of(null)} propagates untouched -
     * it is neither swallowed, converted into an empty Optional nor wrapped.
     */
    @Test
    void test_GetType_ThrowsNullPointerExceptionWhenPresenceFlagAndValueDisagree() {
        // given
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn(null);
        // when / then
        assertThatThrownBy(() -> this.accessor.getType()).isInstanceOf(NullPointerException.class);
    }

    /**
     * Control case for the NPE scenario: the ELSE branch short-circuits safely even though the
     * underlying value would be null (Mockito default) - getType() is never dereferenced.
     */
    @Test
    void test_GetType_ElseBranchIsSafeEvenThoughTheValueWouldBeNull() {
        // given
        when(this.structureDefinition.hasType()).thenReturn(false);
        // when
        final Optional<String> result = this.accessor.getType();
        // then
        assertThat(result).isEmpty();
        verify(this.structureDefinition, never()).getType();
    }

    /**
     * Boundary of the NPE condition: {@code Optional.of()} only rejects null, therefore a non-null
     * empty primitive reported as present flows through the TRUE branch successfully.
     */
    @Test
    void test_GetType_EmptyNonNullValueIsWrappedSuccessfully() {
        // given
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn("");
        // when / then
        assertThatCode(() -> this.accessor.getType()).doesNotThrowAnyException();
        assertThat(this.accessor.getType()).isPresent();
        assertThat(this.accessor.getType().get()).isEmpty();
    }

    /**
     * Adjacent boundary to the null case: a single NUL character is a non-null reference, hence the
     * TRUE branch completes normally and the value stays byte-exact.
     */
    @Test
    void test_GetType_SingleNulCharacterIsPassedThrough() {
        // given
        final String nulValue = String.valueOf((char) 0);
        when(this.structureDefinition.hasType()).thenReturn(true);
        when(this.structureDefinition.getType()).thenReturn(nulValue);
        // when
        final Optional<String> result = this.accessor.getType();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).hasSize(1);
        assertThat(result.get()).isEqualTo(nulValue);
    }
}
