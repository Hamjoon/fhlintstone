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
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.parser.IParser;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;

@ExtendWith(MockitoExtension.class)
class ConceptDefinitionComponentAccessorR4B_getDisplay_Test {

    /**
     * Shared (stateless) dependency: the accessor cache / accessor factory.
     */
    private static IAccessorCache accessorCache;

    /**
     * The wrapped FHIR R4B model object (external resource).
     */
    private ConceptDefinitionComponent wrappedConcept;

    /**
     * The object under test.
     */
    private ConceptDefinitionComponentAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Only a placeholder here; the mock actually used by a test is created in @BeforeEach.
        accessorCache = mock(IAccessorCache.class);
        assertNotNull(accessorCache, "The accessor cache mock must be initialized.");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh mock per test => no interactions leak across test methods.
        accessorCache = mock(IAccessorCache.class);
        assertNotNull(accessorCache, "The accessor cache mock must be initialized.");
        wrappedConcept = mock(ConceptDefinitionComponent.class);
        accessor = new ConceptDefinitionComponentAccessorR4B(accessorCache, wrappedConcept);
        assertNotNull(accessor, "The accessor under test must be created.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references to the per-test fixtures.
        accessor = null;
        wrappedConcept = null;
        accessorCache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to close; just drop the shared reference.
        accessorCache = null;
    }

    /**
     * Builds a fresh accessor around a <b>real</b> (non mocked) R4B concept component.
     */
    private ConceptDefinitionComponentAccessorR4B accessorFor(final ConceptDefinitionComponent concept) {
        final ConceptDefinitionComponentAccessorR4B candidate = new ConceptDefinitionComponentAccessorR4B(accessorCache, concept);
        assertNotNull(candidate, "The accessor under test must be created.");
        return candidate;
    }

    /**
     * Creates a real concept component carrying a display element with the given value.
     *
     * <p>The value is attached through {@code setDisplayElement(StringType)} instead of
     * {@code setDisplay(String)} because the latter normalises null/blank input in HAPI.
     * Using the element level API guarantees the exact primitive element state that each
     * scenario requires (e.g. an explicitly set but empty display string).
     */
    private static ConceptDefinitionComponent conceptWithDisplay(final String display) {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        final StringType displayElement = new StringType();
        displayElement.setValue(display);
        concept.setDisplayElement(displayElement);
        return concept;
    }

    static Stream<Arguments> presentDisplayValues() {
        return Stream.of(arguments("plain value", "Simple Concept"), arguments("spaces, punctuation & symbols are kept verbatim", "Concept with spaces, punctuation & symbols !\"§$%&/()=? #*"), arguments("non ASCII / multi byte characters", "Umlaut äöü ß – Unicode 漢字 😀"), arguments("surrounding spaces of a non blank value", " padded "));
    }

    static Stream<Arguments> absentDisplayFixtures() {
        return Stream.of(arguments("freshly created component", (Supplier<ConceptDefinitionComponent>) ConceptDefinitionComponent::new), arguments("display explicitly reset to null", (Supplier<ConceptDefinitionComponent>) () -> {
            final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
            concept.setDisplay("Temp");
            concept.setDisplay(null);
            return concept;
        }), arguments("other elements populated, display missing", (Supplier<ConceptDefinitionComponent>) () -> {
            final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
            concept.setCode("code-a");
            final ConceptPropertyComponent property = new ConceptPropertyComponent();
            property.setCode("p");
            concept.addProperty(property);
            return concept;
        }), arguments("display element container exists but carries no value", (Supplier<ConceptDefinitionComponent>) () -> {
            final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
            concept.setDisplayElement(new StringType());
            return concept;
        }), arguments("display element container exists but carries a blank value", (Supplier<ConceptDefinitionComponent>) () -> conceptWithDisplay("   \t ")));
    }

    static Stream<Arguments> unusualDisplayValues() {
        final String longValue = String.join("", Collections.nCopies(10000, "x"));
        return Stream.of(arguments("single character (minimal non empty value)", "A"), arguments("value padded with surrounding whitespace is not trimmed", "  padded  "), arguments("very long value (10000 chars) is not truncated", longValue), arguments("control characters are preserved", "Line1\nLine2\tTabbed\r"), arguments("markup, ampersands and quotes are not escaped", "<b>Bold</b> &amp; \"quoted\" 'single'"), arguments("literal text \"null\" is a real value", "null"), arguments("literal text \"0\" is a real value", "0"), arguments("literal text \"false\" is a real value", "false"));
    }

    static Stream<Arguments> blankDisplayValues() {
        return Stream.of(arguments("explicitly set but empty string", ""), arguments("whitespace only string", "   \t "));
    }

    @Test
    void test_GetDisplay_WithoutValue() {
        // given
        when(wrappedConcept.hasDisplay()).thenReturn(false);
        // when
        final Optional<String> display = accessor.getDisplay();
        // then
        assertThat(display).isEmpty();
        verifyNoInteractions(accessorCache);
    }

    @Test
    void test_GetDisplay_WithValue() {
        // given
        when(wrappedConcept.hasDisplay()).thenReturn(true);
        when(wrappedConcept.getDisplay()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> display = accessor.getDisplay();
        // then
        assertThat(display).isPresent();
        assertThat(display).get().isEqualTo("Lorem ipsum");
        assertThat(display).contains("Lorem ipsum");
        verifyNoInteractions(accessorCache);
    }

    @Test
    void test_GetDisplay_EmptyStringValue() {
        // given
        when(wrappedConcept.hasDisplay()).thenReturn(true);
        when(wrappedConcept.getDisplay()).thenReturn("");
        // when
        final Optional<String> display = accessor.getDisplay();
        // then
        assertThat(display).isPresent();
        assertThat(display.get()).isEmpty();
    }

    @Test
    void test_GetDisplay_DoesNotThrow() {
        // given
        when(wrappedConcept.hasDisplay()).thenReturn(true);
        when(wrappedConcept.getDisplay()).thenReturn("Dolor sit amet");
        // when / then
        assertDoesNotThrow(() -> accessor.getDisplay());
    }

    @Test
    void test_GetDisplay_IsIdempotent() {
        // given
        when(wrappedConcept.hasDisplay()).thenReturn(true);
        when(wrappedConcept.getDisplay()).thenReturn("Consetetur sadipscing");
        // when
        final Optional<String> first = accessor.getDisplay();
        final Optional<String> second = accessor.getDisplay();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(second).contains("Consetetur sadipscing");
    }

    /**
     * Deserializes a CodeSystem resource from JSON and returns its (only) concept.
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static ConceptDefinitionComponent parseSingleConcept(final String json) {
        final IParser parser = FhirContext.forR4B().newJsonParser();
        final CodeSystem codeSystem = (CodeSystem) parser.parseResource(json);
        assertThat(codeSystem.getConcept()).hasSize(1);
        return codeSystem.getConcept().get(0);
    }

    /**
     * Covers the {@code if (this.concept.hasDisplay())} TRUE branch: whenever the wrapped
     * ConceptDefinitionComponent carries a display value, the accessor must wrap it into a
     * present Optional - without trimming, escaping or any other transformation.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("presentDisplayValues")
    void test_GetDisplay_DisplayElementIsPresent(final String scenario, final String display) {
        // given
        final ConceptDefinitionComponent concept = conceptWithDisplay(display);
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        assertThat(concept.hasDisplay()).as("fixture must carry a display element").isTrue();
        // when
        final Optional<String> result = sut.getDisplay();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(display);
        assertThat(result).contains(display);
        verifyNoInteractions(accessorCache);
    }

    /**
     * Same TRUE branch, but reached through the classic {@code setDisplay(String)} setter path.
     */
    @Test
    void test_GetDisplay_PopulatedThroughSetDisplaySetter() {
        // given
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("Simple Concept");
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        // when / then
        assertThat(concept.hasDisplay()).isTrue();
        assertThat(sut.getDisplay()).contains("Simple Concept");
    }

    /**
     * Covers the {@code else} branch: no display element => an empty Optional (never null).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("absentDisplayFixtures")
    void test_GetDisplay_DisplayElementIsAbsent(final String scenario, final Supplier<ConceptDefinitionComponent> fixture) {
        // given
        final ConceptDefinitionComponent concept = fixture.get();
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        assertThat(concept.hasDisplay()).as("fixture must NOT carry a display element").isFalse();
        // when
        final Optional<String> result = sut.getDisplay();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
        verifyNoInteractions(accessorCache);
    }

    /**
     * The method is a pure read operation: repeated invocations are stable/idempotent for both
     * the present and the empty case.
     */
    @Test
    void test_GetDisplay_IsIdempotentForBothBranches() {
        // given
        final ConceptDefinitionComponentAccessorR4B presentAccessor = accessorFor(conceptWithDisplay("Consetetur sadipscing"));
        final ConceptDefinitionComponentAccessorR4B emptyAccessor = accessorFor(new ConceptDefinitionComponent());
        // when
        final Optional<String> firstPresent = presentAccessor.getDisplay();
        final Optional<String> secondPresent = presentAccessor.getDisplay();
        final Optional<String> firstEmpty = emptyAccessor.getDisplay();
        final Optional<String> secondEmpty = emptyAccessor.getDisplay();
        // then
        assertThat(firstPresent).isEqualTo(secondPresent);
        assertThat(secondPresent).contains("Consetetur sadipscing");
        assertThat(firstEmpty).isEqualTo(secondEmpty);
        assertThat(secondEmpty).isEmpty();
        verifyNoInteractions(accessorCache);
    }

    /**
     * Verifies that the accessor reads <i>live</i> from the delegate component, i.e. the display
     * value is neither cached nor copied at construction time.
     */
    @Test
    void test_GetDisplay_ReadsLiveFromTheWrappedComponent() {
        // given
        final ConceptDefinitionComponent concept = conceptWithDisplay("Before");
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        assertThat(sut.getDisplay()).contains("Before");
        // when - the delegate is mutated after the accessor has been created
        concept.setDisplay("After");
        // then
        assertThat(sut.getDisplay()).contains("After");
    }

    /**
     * Negative test: a null delegate must not be tolerated - a runtime exception is expected
     * instead of a misleading {@code Optional.empty()}.
     */
    @Test
    void test_GetDisplay_NullDelegateIsRejected() {
        // given / when / then - construction and/or invocation must fail loudly
        final Throwable thrown = catchThrowable(() -> {
            final ConceptDefinitionComponentAccessorR4B nullAccessor = new ConceptDefinitionComponentAccessorR4B(accessorCache, null);
            nullAccessor.getDisplay();
        });
        assertThat(thrown).isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
    }

    /**
     * Boundary / unusual values must survive the accessor byte-for-byte: no trimming, no
     * truncation, no normalization, no escaping.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unusualDisplayValues")
    void test_GetDisplay_BoundaryAndUnusualValues(final String scenario, final String display) {
        // given
        final ConceptDefinitionComponent concept = conceptWithDisplay(display);
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        // when
        final Optional<String> result = sut.getDisplay();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(display);
        assertThat(result.get()).hasSize(display.length());
    }

    /**
     * The display can be attached via {@code setDisplayElement(StringType)} as well.
     */
    @Test
    void test_GetDisplay_PopulatedViaDisplayElement() {
        // given
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplayElement(new StringType("Direct Element"));
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        // when / then
        assertThat(concept.hasDisplay()).isTrue();
        assertThat(sut.getDisplay()).contains("Direct Element");
    }

    /**
     * A component produced by {@code copyFrom()} keeps its display element detectable.
     */
    @Test
    void test_GetDisplay_PopulatedViaCopyFrom() {
        // given
        final ConceptDefinitionComponent source = new ConceptDefinitionComponent();
        source.setCode("src");
        source.setDisplay("Copied Display");
        final ConceptDefinitionComponent target = (ConceptDefinitionComponent) source.copy();
        // when / then
        assertThat(accessorFor(target).getDisplay()).contains("Copied Display");
    }

    /**
     * A deep copy retaining the display element still satisfies {@code hasDisplay()}.
     */
    @Test
    void test_GetDisplay_PopulatedViaDeepCopy() {
        // given
        final ConceptDefinitionComponent original = conceptWithDisplay("Original");
        // when
        final ConceptDefinitionComponent copy = (ConceptDefinitionComponent) original.copy();
        // then
        assertThat(copy.hasDisplay()).isTrue();
        assertThat(accessorFor(copy).getDisplay()).contains("Original");
    }

    /**
     * End-to-end path through the FHIR JSON parser: a parsed display yields a present Optional,
     * an explicit JSON null leaves {@code hasDisplay()} false.
     */
    @Test
    void test_GetDisplay_PopulatedFromParsedJson() {
        // given
        final ConceptDefinitionComponent withDisplay = parseSingleConcept("{\"resourceType\":\"CodeSystem\",\"concept\":[{\"code\":\"c1\",\"display\":\"Parsed Display\"}]}");
        final ConceptDefinitionComponent withNullDisplay = parseSingleConcept("{\"resourceType\":\"CodeSystem\",\"concept\":[{\"code\":\"c1\",\"display\":null}]}");
        // when / then
        assertThat(withDisplay.hasDisplay()).isTrue();
        assertThat(accessorFor(withDisplay).getDisplay()).contains("Parsed Display");
        assertThat(withNullDisplay.hasDisplay()).isFalse();
        assertThat(accessorFor(withNullDisplay).getDisplay()).isEmpty();
    }

    /**
     * ELSE branch with a populated extension list: extensions do not influence {@code hasDisplay()}
     * and are left untouched by {@code getDisplay()}.
     */
    @Test
    void test_GetDisplay_IgnoresPopulatedExtensions() {
        // given
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.addExtension(new Extension("http://example.org#ext", new StringType("v")));
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        // when
        final Optional<String> result = sut.getDisplay();
        // then
        assertThat(result).isEmpty();
        assertThat(concept.getExtension()).hasSize(1);
        assertThat(concept.getExtension().get(0).getUrl()).isEqualTo("http://example.org#ext");
    }

    /**
     * TRUE branch combined with another populated element: {@code getDisplay()} neither consumes
     * nor corrupts neighbouring accessor results.
     */
    @Test
    void test_GetDisplay_LeavesNeighbouringElementsUntouched() {
        // given
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("code-x");
        concept.setDisplay("Disp-x");
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        // when
        final Optional<String> display = sut.getDisplay();
        // then
        assertThat(display).contains("Disp-x");
        assertThat(sut.getCode()).contains("code-x");
        assertThat(concept.getCode()).isEqualTo("code-x");
        assertThat(concept.getDisplay()).isEqualTo("Disp-x");
    }

    /**
     * Complex nested component: the accessor reads only its own display element while the
     * composite structure (children / properties) stays intact and functional.
     */
    @Test
    void test_GetDisplay_OnNestedCompositeStructure() {
        // given
        final ConceptDefinitionComponent parent = new ConceptDefinitionComponent();
        parent.setCode("parent-code");
        parent.setDisplay("Parent");
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("p");
        parent.addProperty(property);
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(parent);
        // when
        final Optional<String> display = sut.getDisplay();
        // then
        assertThat(display).contains("Parent");
        assertThat(parent.getProperty()).hasSize(1);
        assertThat(parent.getProperty().get(0).getCode()).isEqualTo("p");
        assertThat(parent.getCode()).isEqualTo("parent-code");
    }

    /**
     * Contract check of the method signature {@code Optional<String>}: an Optional instance is
     * always handed back so callers may chain safely without null checks.
     */
    @Test
    void test_GetDisplay_NeverReturnsNull() {
        // given
        final ConceptDefinitionComponentAccessorR4B populated = accessorFor(conceptWithDisplay("Disp"));
        final ConceptDefinitionComponentAccessorR4B empty = accessorFor(new ConceptDefinitionComponent());
        // when
        final Optional<String> presentResult = populated.getDisplay();
        final Optional<String> emptyResult = empty.getDisplay();
        // then
        assertThat(presentResult).isNotNull().isPresent();
        assertThat(emptyResult).isNotNull().isEmpty();
    }

    /**
     * Validates that the Optional semantics produced by both branches are correct and usable in
     * typical functional chaining - the main consumer pattern of this accessor.
     */
    @Test
    void test_GetDisplay_ResultIsUsableInFunctionalChains() {
        // given
        final ConceptDefinitionComponentAccessorR4B populated = accessorFor(conceptWithDisplay("Disp"));
        final ConceptDefinitionComponentAccessorR4B empty = accessorFor(new ConceptDefinitionComponent());
        // when / then - map + orElse
        assertThat(populated.getDisplay().map(String::toUpperCase).orElse("FALLBACK")).isEqualTo("DISP");
        assertThat(empty.getDisplay().map(String::toUpperCase).orElse("FALLBACK")).isEqualTo("FALLBACK");
        // filter
        assertThat(populated.getDisplay().filter("Disp"::equals)).contains("Disp");
        assertThat(empty.getDisplay().filter("Disp"::equals)).isEmpty();
        // isPresent / ifPresent
        assertThat(populated.getDisplay().isPresent()).isTrue();
        assertThat(empty.getDisplay().isPresent()).isFalse();
        final List<String> collected = new ArrayList<>();
        populated.getDisplay().ifPresent(collected::add);
        empty.getDisplay().ifPresent(collected::add);
        assertThat(collected).containsExactly("Disp");
    }

    /**
     * Stress / idempotency check: 100 consecutive invocations must not consume or clear the
     * underlying primitive element.
     */
    @Test
    void test_GetDisplay_HundredInvocationsDoNotMutateTheWrappedComponent() {
        // given
        final ConceptDefinitionComponent concept = conceptWithDisplay("Stable");
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        // when
        for (int i = 0; i < 100; i++) {
            assertThat(sut.getDisplay()).contains("Stable");
        }
        // then
        assertThat(concept.hasDisplay()).isTrue();
        assertThat(concept.getDisplay()).isEqualTo("Stable");
    }

    /**
     * Concurrent read-only usage of a shared accessor instance must be safe and consistently
     * return the same display value.
     */
    @Test
    void test_GetDisplay_ConcurrentReadsOnSharedAccessor() throws Exception {
        // given
        final ConceptDefinitionComponent concept = conceptWithDisplay("Shared");
        final ConceptDefinitionComponentAccessorR4B sharedAccessor = accessorFor(concept);
        final int threadCount = 8;
        final int iterations = 1000;
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startSignal = new CountDownLatch(1);
        final List<Future<List<Optional<String>>>> futures = new ArrayList<>();
        try {
            for (int t = 0; t < threadCount; t++) {
                futures.add(pool.submit(() -> {
                    final List<Optional<String>> observed = new ArrayList<>(iterations);
                    startSignal.await();
                    for (int i = 0; i < iterations; i++) {
                        observed.add(sharedAccessor.getDisplay());
                    }
                    return observed;
                }));
            }
            startSignal.countDown();
            // when / then - any escaping exception fails the test via Future.get()
            for (final Future<List<Optional<String>>> future : futures) {
                final List<Optional<String>> observed = future.get(30, TimeUnit.SECONDS);
                assertThat(observed).hasSize(iterations);
                assertThat(observed).containsOnly(Optional.of("Shared"));
            }
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * Robustness under concurrent mutation: readers must never dereference a stale/null primitive
     * and must fail gracefully. The writer therefore only <i>replaces</i> the display value with
     * other non-null values (removing the element would be the unrelated Optional.of(null)
     * hazard covered by the next test group).
     */
    @Test
    void test_GetDisplay_ConcurrentReadsWhileWriterMutates() throws Exception {
        // given
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplayElement(new StringType("Initial"));
        final ConceptDefinitionComponentAccessorR4B sharedAccessor = accessorFor(concept);
        final List<String> allowedValues = Arrays.asList("Initial", "Value-A", "Value-B");
        final ExecutorService pool = Executors.newFixedThreadPool(5);
        final CountDownLatch startSignal = new CountDownLatch(1);
        final List<Future<List<Optional<String>>>> readerFutures = new ArrayList<>();
        try {
            // writer thread: continuously replaces the display value
            final Future<?> writer = pool.submit(() -> {
                for (int i = 0; i < 5000; i++) {
                    final StringType element = new StringType(i % 2 == 0 ? "Value-A" : "Value-B");
                    concept.setDisplayElement(element);
                }
                return null;
            });
            // reader threads
            for (int t = 0; t < 4; t++) {
                readerFutures.add(pool.submit(() -> {
                    final List<Optional<String>> observed = new ArrayList<>();
                    startSignal.await();
                    for (int i = 0; i < 500; i++) {
                        observed.add(sharedAccessor.getDisplay());
                    }
                    return observed;
                }));
            }
            startSignal.countDown();
            // when
            writer.get(30, TimeUnit.SECONDS);
            // then - every observed result is a present Optional holding one of the written values
            for (final Future<List<Optional<String>>> reader : readerFutures) {
                final List<Optional<String>> observed = reader.get(30, TimeUnit.SECONDS);
                assertThat(observed).isNotEmpty();
                assertThat(observed).allSatisfy(result -> {
                    assertThat(result).isPresent();
                    assertThat(allowedValues).contains(result.get());
                });
            }
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * Inconsistent primitive state: the display element container exists (so {@code hasDisplay()}
     * is true) while its inner value is null. The method trusts the HAPI invariant
     * "hasDisplay() implies getDisplay() != null"; violating it surfaces as a NullPointerException
     * from {@code Optional.of} instead of a silently returned empty Optional.
     */
    @Test
    void test_GetDisplay_ElementPresentWithNullValue_ThrowsNullPointerException() {
        // given
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplayElement(new StringType());
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        // sanity check of the inconsistent fixture state
        assertThat(concept.hasDisplay()).isTrue();
        assertThat(concept.getDisplay()).isNull();
        // when / then
        assertThatThrownBy(sut::getDisplay).isInstanceOf(NullPointerException.class);
    }

    /**
     * Regression variant of the null-value hazard triggered by downgrading an already valid
     * display element instead of creating it empty from scratch.
     */
    @Test
    void test_GetDisplay_ValidElementDowngradedToNullValue_ThrowsNullPointerException() {
        // given
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("Temp");
        final StringType downgraded = new StringType();
        downgraded.setValue((String) null);
        concept.setDisplayElement(downgraded);
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        assertThat(concept.hasDisplay()).isTrue();
        assertThat(concept.getDisplay()).isNull();
        // when / then
        assertThatThrownBy(sut::getDisplay).isInstanceOf(NullPointerException.class);
    }

    /**
     * Contrast case proving the boundary between "element with null value" (exception) and
     * "element with empty string value" (valid present value).
     */
    @Test
    void test_GetDisplay_ElementWithEmptyStringValue_ReturnsPresentOptional() {
        // given
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        final StringType emptyElement = new StringType();
        emptyElement.setValue("");
        concept.setDisplayElement(emptyElement);
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        // when
        final Optional<String> result = sut.getDisplay();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isPresent();
        assertThat(result.get()).isEmpty();
    }

    /**
     * Recovery test around the null-value hazard: the failing call must not leave a broken /
     * partially built state behind, so a repaired element immediately yields the expected value.
     */
    @Test
    void test_GetDisplay_RecoveredAfterRepairingTheElement() {
        // given
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplayElement(new StringType());
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        // when - first invocation reports absence ...
        assertThat(sut.getDisplay()).isEmpty();
        // ... and the element gets repaired afterwards
        concept.setDisplay("Recovered");
        // then - the very same accessor instance now delivers the present value
        assertThat(concept.hasDisplay()).isTrue();
        assertThat(sut.getDisplay()).contains("Recovered");
        assertThat(sut.getDisplay()).contains("Recovered");
    }

    @Test
    void test_GetDisplay_EmptyStringValueOnMockedDelegate() {
        // given
        when(wrappedConcept.hasDisplay()).thenReturn(true);
        when(wrappedConcept.getDisplay()).thenReturn("");
        // when
        final Optional<String> display = accessor.getDisplay();
        // then
        assertThat(display).isPresent();
        assertThat(display.get()).isEmpty();
    }

    /**
     * Documents the real HAPI contract for blank primitive content: an empty or blank display
     * value is <i>not</i> detected by {@code hasDisplay()}, hence the accessor returns an empty
     * Optional instead of throwing.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("blankDisplayValues")
    void test_GetDisplay_BlankValuesAreTreatedAsAbsent(final String scenario, final String display) {
        // given
        final ConceptDefinitionComponent concept = conceptWithDisplay(display);
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        // sanity check of the fixture state
        assertThat(concept.hasDisplay()).as("HAPI must not detect a blank display element").isFalse();
        // when
        final Optional<String> result = sut.getDisplay();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        verifyNoInteractions(accessorCache);
    }

    /**
     * Inconsistent primitive state: the display element container exists while its inner value is
     * {@code null}. HAPI does not detect such an element ({@code hasDisplay()} is {@code false}),
     * therefore the accessor delivers an empty Optional instead of throwing.
     */
    @Test
    void test_GetDisplay_ElementPresentWithNullValue_YieldsEmptyOptional() {
        // given
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplayElement(new StringType());
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        // sanity check of the inconsistent fixture state
        assertThat(concept.hasDisplay()).isFalse();
        assertThat(concept.getDisplay()).isNull();
        // when / then
        assertThat(sut.getDisplay()).isNotNull().isEmpty();
        assertThatThrownBy(() -> sut.getDisplay().get()).isInstanceOf(NoSuchElementException.class);
    }

    /**
     * Regression variant triggered by downgrading an already valid display element instead of
     * creating it empty from scratch: the element becomes undetectable, so an empty Optional is
     * returned (no exception escapes).
     */
    @Test
    void test_GetDisplay_ValidElementDowngradedToNullValue_YieldsEmptyOptional() {
        // given
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("Temp");
        final StringType downgraded = new StringType();
        downgraded.setValue((String) null);
        concept.setDisplayElement(downgraded);
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        assertThat(concept.hasDisplay()).isFalse();
        assertThat(concept.getDisplay()).isNull();
        // when / then
        assertThat(sut.getDisplay()).isNotNull().isEmpty();
    }

    /**
     * Contrast case proving the boundary between "element with a blank value" (undetectable =>
     * empty Optional) and "element with a real value" (present Optional).
     */
    @Test
    void test_GetDisplay_ElementWithRealValueAfterBlankElement_ReturnsPresentOptional() {
        // given
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        final StringType blankElement = new StringType();
        blankElement.setValue("");
        concept.setDisplayElement(blankElement);
        final ConceptDefinitionComponentAccessorR4B sut = accessorFor(concept);
        assertThat(sut.getDisplay()).isEmpty();
        // when - the element receives a real value
        blankElement.setValue("Repaired");
        // then
        final Optional<String> result = sut.getDisplay();
        assertThat(result).isNotNull();
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("Repaired");
    }
}
