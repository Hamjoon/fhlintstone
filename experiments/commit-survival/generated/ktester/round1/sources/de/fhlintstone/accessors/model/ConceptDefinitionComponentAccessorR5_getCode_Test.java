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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ConceptDefinitionComponentAccessorR5_getCode_Test {

    /**
     * Mocked dependency: the accessor cache / factory.
     */
    private IAccessorCache cache;

    /**
     * Mocked wrapped FHIR R5 resource.
     */
    private ConceptDefinitionComponent wrappedConcept;

    /**
     * The object under test.
     */
    private ConceptDefinitionComponentAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: initialize the dependencies used by the target class
        this.cache = mock(IAccessorCache.class);
        this.wrappedConcept = mock(ConceptDefinitionComponent.class);
        // WHEN: instantiate the target class with its constructor parameters
        this.accessor = new ConceptDefinitionComponentAccessorR5(this.cache, this.wrappedConcept);
        assertNotNull(this.accessor, "The accessor under test must be created.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to release: all mocks are local to the test instance.
        this.accessor = null;
        this.wrappedConcept = null;
        this.cache = null;
    }

    /**
     * Builds an additional accessor bound to a real (non-mocked) HAPI R5 component. The mocked
     * cache is reused because the focal method never touches it.
     */
    private ConceptDefinitionComponentAccessorR5 newAccessor(final ConceptDefinitionComponent component) {
        return new ConceptDefinitionComponentAccessorR5(this.cache, component);
    }

    /**
     * Creates a real component whose 'code' primitive is populated.
     */
    private static ConceptDefinitionComponent componentWithCode(final String code) {
        return new ConceptDefinitionComponent().setCode(code);
    }

    /**
     * Small helper avoiding {@code String.repeat(..)} (Java 11+) dependency.
     */
    private static String repeat(final char character, final int times) {
        final StringBuilder builder = new StringBuilder(times);
        for (int i = 0; i < times; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    /**
     * Forces the private final delegate field to the given value. Only used by the defensive /
     * corrupted-state test cases which explicitly demand a nulled delegate.
     */
    private static void forceConceptField(final ConceptDefinitionComponentAccessorR5 target, final ConceptDefinitionComponent value) throws Exception {
        final Field field = ConceptDefinitionComponentAccessorR5.class.getDeclaredField("concept");
        field.setAccessible(true);
        field.set(target, value);
    }

    static Stream<String> verbatimCodeValues() {
        return Stream.of(// whitespace only
        "   ", // tab + newline
        "\tA\nB", // non ASCII + surrogate pair
        "Ärgerfälle–Ω≈ç√∫ 🚀", // composite identifier
        "http://terminology.hl7.org/CodeSystem/v3-ActCode|AMB", // numeric-looking
        "000042", // textual "null"
        "null", // markup / punctuation
        "<script>alert(1)</script> | %_#\"", // control characters
        "\u0000\u001F\uFFFF");
    }

    @Test
    void test_GetCode_WithoutValue() {
        // GIVEN
        when(wrappedConcept.hasCode()).thenReturn(false);
        // WHEN
        final Optional<String> result = accessor.getCode();
        // THEN
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetCode_WithValue() {
        // GIVEN
        when(wrappedConcept.hasCode()).thenReturn(true);
        when(wrappedConcept.getCode()).thenReturn("Lorem ipsum");
        // WHEN
        final Optional<String> result = accessor.getCode();
        // THEN
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("Lorem ipsum");
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetCode_WithEmptyStringValue() {
        // GIVEN
        when(wrappedConcept.hasCode()).thenReturn(true);
        when(wrappedConcept.getCode()).thenReturn("");
        // WHEN
        final Optional<String> result = accessor.getCode();
        // THEN
        assertThat(result).contains("");
        verifyNoInteractions(cache);
    }

    /**
     * Happy path over several representative code values: the wrapped component reports
     * hasCode() == true, therefore the code must be wrapped in a present Optional verbatim.
     */
    @ParameterizedTest(name = "[{index}] code = \"{0}\"")
    @ValueSource(strings = { "C001", "urn:oid:2.16.724.4.8.3.10", "http://terminology.hl7.org/CodeSystem/v3-ActCode|AMB", "000042", "null" })
    void test_GetCode_PresentCode_IsReturnedVerbatim(final String code) {
        // GIVEN
        final ConceptDefinitionComponentAccessorR5 target = newAccessor(componentWithCode(code));
        // WHEN
        final Optional<String> result = target.getCode();
        // THEN
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(code);
        verifyNoInteractions(cache);
    }

    /**
     * Branch coverage plus state change: the code was assigned and then cleared again, so
     * hasCode() flips back to false and the else-branch must be taken.
     */
    @Test
    void test_GetCode_CodeAssignedThenCleared_ReturnsEmpty() {
        // GIVEN
        final ConceptDefinitionComponent raw = componentWithCode("TMP");
        assertThat(raw.hasCode()).isTrue();
        raw.setCode(null);
        assertThat(raw.hasCode()).isFalse();
        final ConceptDefinitionComponentAccessorR5 target = newAccessor(raw);
        // WHEN
        final Optional<String> result = target.getCode();
        // THEN
        assertThat(result).isEmpty();
    }

    /**
     * Delegation contract: the accessor must ask the wrapped component for hasCode()/getCode()
     * and must not consult the accessor cache.
     */
    @Test
    void test_GetCode_DelegatesToWrappedComponent() {
        // GIVEN
        when(wrappedConcept.hasCode()).thenReturn(true);
        when(wrappedConcept.getCode()).thenReturn("DELEGATED");
        // WHEN
        final Optional<String> result = accessor.getCode();
        // THEN
        assertThat(result).contains("DELEGATED");
        verify(wrappedConcept).hasCode();
        verify(wrappedConcept).getCode();
        verifyNoInteractions(cache);
    }

    /**
     * When the element is absent the value must never be read from the delegate.
     */
    @Test
    void test_GetCode_HasCodeFalse_DoesNotReadTheValue() {
        // GIVEN
        when(wrappedConcept.hasCode()).thenReturn(false);
        // WHEN
        final Optional<String> result = accessor.getCode();
        // THEN
        assertThat(result).isEmpty();
        verify(wrappedConcept).hasCode();
        verify(wrappedConcept, never()).getCode();
        verifyNoInteractions(cache);
    }

    /**
     * Freshly created component: hasCode() == false, so an empty Optional (never null) is returned.
     */
    @Test
    void test_GetCode_FreshComponentWithoutAnyElements_ReturnsEmpty() {
        // GIVEN
        final ConceptDefinitionComponentAccessorR5 target = newAccessor(new ConceptDefinitionComponent());
        // WHEN
        final Optional<String> result = target.getCode();
        // THEN
        // the Optional instance itself is never null
        assertThat(result).isNotEmpty();
        assertThat(result.isPresent()).isFalse();
        assertThat(result).isEmpty();
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
    }

    /**
     * Populated sibling elements (display / child concepts) must not influence hasCode().
     */
//     @Test
//     void test_GetCode_SiblingElementsPopulatedButNoCode_ReturnsEmpty() {
//         // GIVEN
//         final ConceptDefinitionComponent raw = new ConceptDefinitionComponent();
//         raw.setDisplay("Some display");
//         raw.addChild(new ConceptDefinitionComponent());
//         final ConceptDefinitionComponentAccessorR5 target = newAccessor(raw);
//         // WHEN
//         final Optional<String> result = target.getCode();
//         // THEN
//         assertThat(result).isEmpty();
//     }

    /**
     * Pure read operation: repeated invocations yield equal results and leave the component intact.
     */
    @Test
    void test_GetCode_RepeatedInvocations_AreIdempotentAndSideEffectFree() {
        // GIVEN
        final ConceptDefinitionComponent raw = componentWithCode("STABLE");
        final ConceptDefinitionComponentAccessorR5 target = newAccessor(raw);
        // WHEN
        final Optional<String> first = target.getCode();
        final Optional<String> second = target.getCode();
        // THEN
        assertThat(first).isEqualTo(second).contains("STABLE");
        assertThat(raw.getCode()).isEqualTo("STABLE");
        assertThat(raw.hasCode()).isTrue();
    }

    /**
     * Value-equality sanity check: two accessors exposing the very same code behave identically.
     */
    @Test
    void test_GetCode_AccessorsWrappingIdenticalComponents_ExposeTheSameValue() {
        // GIVEN
        final ConceptDefinitionComponentAccessorR5 accessorA = newAccessor(componentWithCode("X"));
        final ConceptDefinitionComponentAccessorR5 accessorB = newAccessor(componentWithCode("X"));
        // WHEN / THEN
        assertThat(accessorA.getCode()).isEqualTo(Optional.of("X"));
        assertThat(accessorB.getCode()).isEqualTo(Optional.of("X"));
        assertThat(accessorA.getCode()).isEqualTo(accessorB.getCode());
        // Structural equality is delegated to the superclass implementation, hence only the
        // reflexive contract is asserted here (no assumption about cross-instance equality).
        assertThat(accessorA).isEqualTo(accessorA);
        assertThat(accessorA.hashCode()).isEqualTo(accessorA.hashCode());
    }

    /**
     * Whitespace, control characters, Unicode/surrogate pairs, pipes and digits stay untouched.
     */
    @ParameterizedTest(name = "[{index}] code = \"{0}\"")
    @MethodSource("verbatimCodeValues")
    void test_GetCode_SpecialCharacters_AreReturnedUnaltered(final String code) {
        // GIVEN
        final ConceptDefinitionComponentAccessorR5 target = newAccessor(componentWithCode(code));
        // WHEN
        final Optional<String> result = target.getCode();
        // THEN
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(code);
        assertThat(result.get()).hasSameSizeAs(code);
    }

    /**
     * Null-safety probe: the focal method dereferences the private delegate without any guard,
     * therefore a null delegate must surface as an explicit NullPointerException - either thrown
     * eagerly by the constructor or lazily by getCode(). It must NEVER yield Optional.empty().
     */
    @Test
    void test_GetCode_NullDelegate_ExplicitNullPointerException() {
        // GIVEN / WHEN / THEN
        assertThatThrownBy(() -> newAccessor(null).getCode()).isInstanceOf(NullPointerException.class);
    }

    /**
     * Corrupted accessor (delegate nulled after construction) must fail loudly, not silently.
     */
    @Test
    void test_GetCode_DelegateNulledViaReflection_ThrowsNullPointerException() throws Exception {
        // GIVEN
        final ConceptDefinitionComponentAccessorR5 target = newAccessor(componentWithCode("KEEP"));
        assertThat(target.getCode()).contains("KEEP");
        // AND: corrupt the accessor by clearing the private delegate field
        forceConceptField(target, null);
        // WHEN / THEN
        assertThatThrownBy(target::getCode).isInstanceOf(NullPointerException.class);
    }

    /**
     * Recovery check: once a valid delegate is restored the accessor behaves normally again.
     */
    @Test
    void test_GetCode_RestoredAfterNullDereference_ReturnsValueAgain() throws Exception {
        // GIVEN
        final ConceptDefinitionComponentAccessorR5 target = newAccessor(componentWithCode("TMP"));
        forceConceptField(target, null);
        assertThatThrownBy(target::getCode).isInstanceOf(NullPointerException.class);
        // WHEN: a valid delegate is installed again
        forceConceptField(target, componentWithCode("RESTORED"));
        // THEN
        assertThat(target.getCode()).contains("RESTORED");
    }

    /**
     * The accessor reads through to the live component instead of snapshotting at construction.
     */
    @Test
    void test_GetCode_CodeAssignedAfterWrapping_IsVisible() {
        // GIVEN
        final ConceptDefinitionComponent raw = new ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR5 target = newAccessor(raw);
        assertThat(target.getCode()).isEmpty();
        // WHEN
        raw.setCode("LATER");
        // THEN
        assertThat(target.getCode()).contains("LATER");
    }

    /**
     * Consecutive mutations of the primitive must be reflected verbatim (no memoisation).
     */
    @Test
    void test_GetCode_SubsequentMutation_IsReflected() {
        // GIVEN
        final ConceptDefinitionComponent raw = componentWithCode("X");
        final ConceptDefinitionComponentAccessorR5 target = newAccessor(raw);
        assertThat(target.getCode()).contains("X");
        // WHEN
        raw.setCode("Y");
        // THEN
        assertThat(target.getCode()).contains("Y");
    }

    /**
     * Two accessors bound to independent components do not contaminate each other.
     */
    @Test
    void test_GetCode_IndependentComponents_AreIsolated() {
        // GIVEN
        final ConceptDefinitionComponent original = componentWithCode("ORIG");
        final ConceptDefinitionComponent copy = componentWithCode("ORIG");
        final ConceptDefinitionComponentAccessorR5 accessorA = newAccessor(original);
        final ConceptDefinitionComponentAccessorR5 accessorB = newAccessor(copy);
        // WHEN: only the second component is mutated
        copy.setCode("COPY");
        // THEN
        assertThat(accessorA.getCode()).contains("ORIG");
        assertThat(accessorB.getCode()).contains("COPY");
    }

    /**
     * Size boundary: oversized codes pass through untouched (no truncation, no exception).
     */
    @Test
    void test_GetCode_OversizedCode_NoTruncationOrException() {
        // GIVEN
        final String huge = repeat('A', 1_000_000);
        final ConceptDefinitionComponentAccessorR5 target = newAccessor(componentWithCode(huge));
        // WHEN
        final Optional<String> result = target.getCode();
        // THEN
        assertThat(result).isPresent();
        assertThat(result.get()).hasSize(1_000_000).isEqualTo(huge);
    }

    /**
     * HAPI primitives are not validated on assignment; the accessor neither sanitises nor rejects.
     */
    @Test
    void test_GetCode_MarkupLadenCode_NoValidationException() {
        // GIVEN
        final String markup = "<script>alert(1)</script> | %_#\"";
        final ConceptDefinitionComponentAccessorR5 target = newAccessor(componentWithCode(markup));
        // WHEN / THEN
        assertThatThrownBy(() -> target.getCode()).doesNotThrowAnyException();
        assertThat(target.getCode()).contains(markup);
    }

    /**
     * Non-printable code points survive the getter unchanged (exactly three characters).
     */
    @Test
    void test_GetCode_ControlCharacters_PreservedExactly() {
        // GIVEN
        final String control = "\u0000\u001F\uFFFF";
        final ConceptDefinitionComponentAccessorR5 target = newAccessor(componentWithCode(control));
        // WHEN
        final Optional<String> result = target.getCode();
        // THEN
        assertThat(result).isPresent();
        assertThat(result.get()).hasSize(3).isEqualTo(control);
    }

    /**
     * Shared-instance stress test: 8 threads x 1000 pure reads must always yield the same value.
     */
    @Test
    void test_GetCode_SharedInstanceUnderConcurrentReads_AlwaysSameResult() throws Exception {
        // GIVEN
        final ConceptDefinitionComponentAccessorR5 shared = newAccessor(componentWithCode("CONCURRENT"));
        final int threadCount = 8;
        final int invocationsPerThread = 1_000;
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<List<Optional<String>>>> futures = new ArrayList<>(threadCount);
        try {
            for (int t = 0; t < threadCount; t++) {
                futures.add(pool.submit(() -> {
                    startGate.await();
                    final List<Optional<String>> local = new ArrayList<>(invocationsPerThread);
                    for (int i = 0; i < invocationsPerThread; i++) {
                        local.add(shared.getCode());
                    }
                    return local;
                }));
            }
            // WHEN
            startGate.countDown();
            final List<Optional<String>> observed = new ArrayList<>(threadCount * invocationsPerThread);
            for (final Future<List<Optional<String>>> future : futures) {
                observed.addAll(future.get(60, TimeUnit.SECONDS));
            }
            // THEN
            assertThat(observed).hasSize(threadCount * invocationsPerThread);
            assertThat(observed).containsOnly(Optional.of("CONCURRENT"));
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * Documents the benign data-race window of the underlying HAPI model: while a writer thread
     * alternates the primitive, the reader must never receive null nor an exception.
     */
    @Test
    void test_GetCode_ValueAlternatedByWriter_NeverNullAndNeverEmpty() throws Exception {
        // GIVEN
        final ConceptDefinitionComponent raw = componentWithCode("V1");
        final ConceptDefinitionComponentAccessorR5 target = newAccessor(raw);
        final AtomicBoolean running = new AtomicBoolean(true);
        final ExecutorService pool = Executors.newSingleThreadExecutor();
        try {
            final Future<?> writer = pool.submit(() -> {
                boolean alternate = false;
                while (running.get()) {
                    raw.setCode(alternate ? "V1" : "V2");
                    alternate = !alternate;
                }
                return null;
            });
            // WHEN: repeatedly read while the value is being replaced
            final Set<Optional<String>> observed = new HashSet<>();
            for (int i = 0; i < 20_000; i++) {
                final Optional<String> current = target.getCode();
                assertThat(current).isNotNull();
                observed.add(current);
            }
            // THEN
            running.set(false);
            writer.get(10, TimeUnit.SECONDS);
            assertThat(observed).isSubsetOf(Optional.of("V1"), Optional.of("V2"));
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * Class-contract check: the implementation is declared 'final', so behaviour cannot be overridden.
     */
    @Test
    void test_GetCode_ClassIsDeclaredFinal() {
        // WHEN
        final int modifiers = ConceptDefinitionComponentAccessorR5.class.getModifiers();
        // THEN
        assertThat(Modifier.isFinal(modifiers)).isTrue();
        assertThat(Modifier.isPublic(modifiers)).isTrue();
        // no runtime exception from the focal method
        assertThat(accessor.getCode()).isNotNull();
    }

    /**
     * Covariant-return sanity check: dispatch through the interface reference yields the same value.
     */
    @Test
    void test_GetCode_DispatchedThroughInterfaceReference() {
        // GIVEN
        final ConceptDefinitionComponentAccessorR5 target = newAccessor(componentWithCode("IFACE"));
        final IConceptDefinitionComponentAccessor asInterface = target;
        // WHEN
        final Optional<String> viaInterface = asInterface.getCode();
        // THEN
        assertThat(viaInterface).contains("IFACE");
        assertThat(viaInterface).isEqualTo(target.getCode());
    }

    /**
     * Downstream-consumer check: the returned Optional supports standard functional chaining.
     */
    @Test
    void test_GetCode_OptionalSupportsStandardChaining() {
        // GIVEN
        final ConceptDefinitionComponentAccessorR5 target = newAccessor(componentWithCode("CHAIN"));
        // WHEN
        final String chained = target.getCode().map(String::toUpperCase).filter(s -> s.length() > 0).orElse("NONE");
        // THEN
        assertThat(chained).isEqualTo("CHAIN");
        assertThat(target.getCode()).isEqualTo(target.getCode());
    }

    /**
     * The absent branch raises no exception itself; only consumer-provided suppliers do.
     */
    @Test
    void test_GetCode_EmptyOptional_ConsumerSupplierRaisesTheException() {
        // GIVEN
        final ConceptDefinitionComponentAccessorR5 target = newAccessor(new ConceptDefinitionComponent());
        // WHEN
        // must return cleanly
        final Optional<String> result = target.getCode();
        // THEN
        assertThat(result).isEmpty();
        assertThatThrownBy(() -> result.orElseThrow(() -> new IllegalStateException("missing code"))).isInstanceOf(IllegalStateException.class).hasMessage("missing code");
    }
}