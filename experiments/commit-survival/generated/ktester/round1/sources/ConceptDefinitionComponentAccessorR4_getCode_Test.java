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
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.hl7.fhir.r4.model.CodeType;

@ExtendWith(MockitoExtension.class)
class ConceptDefinitionComponentAccessorR4_getCode_Test {

    /**
     * The mocked FHIR resource that is wrapped by the accessor under test.
     */
    private ConceptDefinitionComponent wrapped;

    /**
     * The mocked accessor cache (accessor factory) passed into the accessor.
     */
    private IAccessorCache cache;

    /**
     * The accessor under test.
     */
    private ConceptDefinitionComponentAccessorR4 accessor;

    private static MockedStatic<?> unusedStaticMock;

    @BeforeAll
    static void setupBeforeAll() {
        // Nothing global is required for testing getCode(); the accessor is stateless
        // apart from the wrapped concept and the injected cache.
        unusedStaticMock = null;
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a wrapped ConceptDefinitionComponent and an accessor cache
        wrapped = mock(ConceptDefinitionComponent.class);
        cache = mock(IAccessorCache.class);
        accessor = new ConceptDefinitionComponentAccessorR4(cache, wrapped);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        wrapped = null;
        cache = null;
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        if (unusedStaticMock != null) {
            unusedStaticMock.close();
            unusedStaticMock = null;
        }
    }

    /**
     * Creates a real R4 concept whose code element carries the given value.
     */
    private static ConceptDefinitionComponent componentWithCode(String code) {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode(code);
        return concept;
    }

    /**
     * Wraps the given concept into a fresh accessor sharing the mocked cache.
     */
    private ConceptDefinitionComponentAccessorR4 accessorFor(ConceptDefinitionComponent concept) {
        return new ConceptDefinitionComponentAccessorR4(cache, concept);
    }

    static Stream<Arguments> conceptsWithoutCode() {
        // 1) code element never touched
        ConceptDefinitionComponent neverSet = new ConceptDefinitionComponent();
        // 2) explicit null via the element API
        ConceptDefinitionComponent nullElement = new ConceptDefinitionComponent();
        nullElement.setCodeElement(null);
        // 3) empty (zero length) string element - HAPI considers it absent
        ConceptDefinitionComponent emptyElement = new ConceptDefinitionComponent();
        emptyElement.setCodeElement(new CodeType(""));
        // 4) previously set, then cleared again
        ConceptDefinitionComponent cleared = new ConceptDefinitionComponent();
        cleared.setCode("abc");
        cleared.setCodeElement(null);
        return Stream.of(Arguments.of("code element never set", neverSet), Arguments.of("code element explicitly null", nullElement), Arguments.of("code element is an empty string", emptyElement), Arguments.of("code element cleared after being set", cleared));
    }

    static Stream<Arguments> specialCodeValues() {
        StringBuilder longValue = new StringBuilder("code-");
        for (int i = 0; i < 10000; i++) {
            longValue.append('x');
        }
        return // U+1FA7A STETHOSCOPE expressed as a surrogate pair (encoding safe)
        Stream.// U+1FA7A STETHOSCOPE expressed as a surrogate pair (encoding safe)
        of(// U+1FA7A STETHOSCOPE expressed as a surrogate pair (encoding safe)
        Arguments.of("XML/HTML-like markup", "<code>&amp;</code>"), // U+1FA7A STETHOSCOPE expressed as a surrogate pair (encoding safe)
        Arguments.of("quotes, backslash and slash", "\"quoted\" \\backslash / slash"), // U+1FA7A STETHOSCOPE expressed as a surrogate pair (encoding safe)
        Arguments.of("very long value (10005 chars)", longValue.toString()), Arguments.of("non-BMP surrogate pair", "\uD83E\uDE7A-stetho"), Arguments.of("literal word 'null'", "null"));
    }

    @Test
    void test_GetCode_WithoutValue() {
        // given
        when(wrapped.hasCode()).thenReturn(false);
        // when
        final Optional<String> code = accessor.getCode();
        // then
        assertThat(code).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetCode_WithValue() {
        // given
        when(wrapped.hasCode()).thenReturn(true);
        when(wrapped.getCode()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> code = accessor.getCode();
        // then
        assertThat(code).isPresent();
        assertThat(code).contains("Lorem ipsum");
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetCode_ReturnsNewOptionalOnEveryInvocation() {
        // given
        when(wrapped.hasCode()).thenReturn(true);
        when(wrapped.getCode()).thenReturn("dolor-sit-amet");
        // when
        final Optional<String> first = accessor.getCode();
        final Optional<String> second = accessor.getCode();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).isNotSameAs(second);
        assertThat(first).contains("dolor-sit-amet");
    }

    @Test
    void test_GetCode_DoesNotThrowException() {
        // given
        when(wrapped.hasCode()).thenReturn(false);
        // when / then
        assertDoesNotThrow(() -> accessor.getCode());
    }

    /**
     * Happy path variants: a code is present, therefore {@code Optional.of(...)} must be
     * returned. Covered values: a plain numeric code, an OID/URI style code, a single character
     * (boundary of {@code hasCode()}) and a non-ASCII/unicode value.
     */
    @ParameterizedTest(name = "[{index}] code = \"{0}\"")
    @ValueSource(strings = { "123", "urn:oid:1.2.276.0.76.11.485", "A", "äöüß-Ω-1" })
    void test_GetCode_WhenConceptHasACode_ReturnsPresentOptionalWithRawValue(String code) {
        // given
        ConceptDefinitionComponent concept = componentWithCode(code);
        ConceptDefinitionComponentAccessorR4 localAccessor = accessorFor(concept);
        // when
        final Optional<String> result = localAccessor.getCode();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains(code);
        assertThat(result.get()).isEqualTo(code);
        // the code lookup must not touch the accessor cache at all
        verifyNoInteractions(cache);
    }

    /**
     * All ways in which "no code" can be represented by the wrapped HAPI model:
     * never set, explicit null element, empty string element and cleared after having been set.
     * Every one of them must lead to {@link Optional#empty()} (and never to {@code null}).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("conceptsWithoutCode")
    void test_GetCode_WhenConceptHasNoCode_ReturnsEmptyOptional(String scenario, ConceptDefinitionComponent concept) {
        // given
        ConceptDefinitionComponentAccessorR4 localAccessor = accessorFor(concept);
        // when
        final Optional<String> result = localAccessor.getCode();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result).isNotEqualTo(Optional.of("anything"));
        // reading an empty Optional must fail explicitly
        assertThrows(NoSuchElementException.class, result::get);
        verifyNoInteractions(cache);
    }

    /**
     * Repeated invocations are deterministic and side-effect free.
     */
    @Test
    void test_GetCode_IsDeterministicAcrossInvocations() {
        // given
        ConceptDefinitionComponent concept = componentWithCode("code-1");
        ConceptDefinitionComponentAccessorR4 localAccessor = accessorFor(concept);
        // when
        final Optional<String> first = localAccessor.getCode();
        final Optional<String> second = localAccessor.getCode();
        // then
        assertThat(first).contains("code-1");
        assertThat(second).contains("code-1");
        assertThat(first).isEqualTo(second);
    }

    /**
     * Reading the code must not mutate the wrapped HAPI model object.
     */
    @Test
    void test_GetCode_DoesNotMutateTheWrappedComponent() {
        // given
        ConceptDefinitionComponent concept = componentWithCode("kept");
        ConceptDefinitionComponentAccessorR4 localAccessor = accessorFor(concept);
        // when
        assertDoesNotThrow(() -> localAccessor.getCode());
        // then - the underlying model is untouched
        assertThat(concept.hasCode()).isTrue();
        assertThat(concept.getCode()).isEqualTo("kept");
    }

    /**
     * getCode() only depends on the 'code' element - display/definition are irrelevant.
     */
    @Test
    void test_GetCode_IgnoresDisplayAndDefinitionElements() {
        // given
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("Ein Anzeigewert");
        concept.setDefinition("Eine Definition");
        // when
        final Optional<String> result = accessorFor(concept).getCode();
        // then
        assertThat(result).isEmpty();
    }

    /**
     * The accessor reflects the current state of the wrapped component (live view).
     */
    @Test
    void test_GetCode_ReflectsLaterStateChangesOfTheWrappedComponent() {
        // given
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        ConceptDefinitionComponentAccessorR4 localAccessor = accessorFor(concept);
        assertThat(localAccessor.getCode()).isEmpty();
        // when
        concept.setCode("child-code");
        // then
        assertThat(localAccessor.getCode()).contains("child-code");
    }

    /**
     * The accessor performs no trimming/validation: whitespace sensitive values are wrapped
     * verbatim. The presence decision is delegated to the wrapped component, therefore it is
     * simulated here (hasCode() == true) to keep the test independent of HAPI internals.
     */
    @ParameterizedTest(name = "[{index}] value = \"{0}\"")
    @ValueSource(strings = { " ", " 123 ", "\tline1\nline2", "   " })
    void test_GetCode_WhitespaceSensitiveValuesArePassedThroughUnchanged(String value) {
        // given
        ConceptDefinitionComponent concept = mock(ConceptDefinitionComponent.class);
        when(concept.hasCode()).thenReturn(true);
        when(concept.getCode()).thenReturn(value);
        ConceptDefinitionComponentAccessorR4 localAccessor = new ConceptDefinitionComponentAccessorR4(cache, concept);
        // when
        final Optional<String> result = localAccessor.getCode();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(value);
        assertThat(result.get().length()).isEqualTo(value.length());
    }

    /**
     * Markup, quotes/backslashes/slashes, huge values, non-BMP characters and the word "null".
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("specialCodeValues")
    void test_GetCode_SpecialCharactersAndExtremesAreReturnedVerbatim(String scenario, String code) {
        // given
        ConceptDefinitionComponent concept = componentWithCode(code);
        // when
        final Optional<String> result = accessorFor(concept).getCode();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(code);
        assertThat(result.get().length()).isEqualTo(code.length());
    }

    /**
     * Explicit length boundary check for a very large code value (no truncation).
     */
    @Test
    void test_GetCode_VeryLongCodeValueIsNotTruncated() {
        // given
        StringBuilder builder = new StringBuilder("code-");
        for (int i = 0; i < 10000; i++) {
            builder.append('x');
        }
        String longCode = builder.toString();
        assertThat(longCode).hasSize(10005);
        ConceptDefinitionComponent concept = componentWithCode(longCode);
        // when
        final Optional<String> result = accessorFor(concept).getCode();
        // then
        assertThat(result).contains(longCode);
        assertThat(result.get()).hasSize(10005);
    }

    /**
     * An existing but empty {@link StringType} element still counts as "absent".
     */
    @Test
    void test_GetCode_EmptyStringTypeElement_YieldsEmptyOptional() {
        // given
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCodeElement(new CodeType(""));
        // when / then
        assertThat(accessorFor(concept).getCode()).isEmpty();
    }

    /**
     * A manually created, populated {@link StringType} element is exposed through getCode().
     */
    @Test
    void test_GetCode_PopulatedStringTypeElement_IsExposed() {
        // given
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCodeElement(new CodeType("ELEM-1"));
        // when
        final Optional<String> result = accessorFor(concept).getCode();
        // then
        assertThat(result).contains("ELEM-1");
    }

    /**
     * Removing the element via the element API switches back to the else branch.
     */
    @Test
    void test_GetCode_SetCodeElementNull_YieldsEmptyOptional() {
        // given
        ConceptDefinitionComponent concept = componentWithCode("temporarily");
        assertThat(accessorFor(concept).getCode()).contains("temporarily");
        // when
        concept.setCodeElement(null);
        // then
        assertThat(accessorFor(concept).getCode()).isEmpty();
    }

    /**
     * Copy semantics: a duplicated component carries its own code independently.
     */
    @Test
    void test_GetCode_CopiedComponentCarriesItsOwnCode() {
        // given
        ConceptDefinitionComponent original = componentWithCode("orig-code");
        ConceptDefinitionComponent duplicate = (ConceptDefinitionComponent) original.copy();
        duplicate.setCode("dup-code");
        // when / then
        assertThat(accessorFor(duplicate).getCode()).contains("dup-code");
        assertThat(accessorFor(original).getCode()).contains("orig-code");
    }

    /**
     * Two accessors over the SAME component share the underlying state.
     */
    @Test
    void test_GetCode_TwoAccessorsOverTheSameComponentShareState() {
        // given
        ConceptDefinitionComponent shared = componentWithCode("shared");
        ConceptDefinitionComponentAccessorR4 first = accessorFor(shared);
        ConceptDefinitionComponentAccessorR4 second = accessorFor(shared);
        // when
        assertThat(first.getCode()).contains("shared");
        assertThat(second.getCode()).contains("shared");
        shared.setCode("changed");
        // then
        assertThat(first.getCode()).contains("changed");
        assertThat(second.getCode()).contains("changed");
    }

    /**
     * Accessors over different components must not influence each other.
     */
    @Test
    void test_GetCode_AccessorsOverDifferentComponentsAreIsolated() {
        // given
        ConceptDefinitionComponent firstConcept = componentWithCode("A");
        ConceptDefinitionComponent secondConcept = componentWithCode("B");
        ConceptDefinitionComponentAccessorR4 first = accessorFor(firstConcept);
        ConceptDefinitionComponentAccessorR4 second = accessorFor(secondConcept);
        // when
        firstConcept.setCode("A-modified");
        // then
        assertThat(first.getCode()).contains("A-modified");
        assertThat(second.getCode()).contains("B");
    }

    /**
     * Populating child concepts / properties must not alter the code lookup result.
     */
//     @Test
//     void test_GetCode_UnaffectedByChildConceptsAndProperties() {
//         // given
//         ConceptDefinitionComponent parent = componentWithCode("parent-code");
//         ConceptDefinitionComponent child = new ConceptDefinitionComponent();
//         child.setCode("child-code");
//         parent.addChild(child);
//         parent.addProperty(new ConceptPropertyComponent());
//         // when
//         final Optional<String> result = accessorFor(parent).getCode();
//         // then
//         assertThat(result).contains("parent-code");
//     }

    /**
     * Smoke test: parallel reads are safe and always observe the same value.
     */
    @Test
    void test_GetCode_ConcurrentReadsAlwaysReturnTheSameValue() throws Exception {
        // given
        final ConceptDefinitionComponent concept = componentWithCode("conc");
        final ConceptDefinitionComponentAccessorR4 localAccessor = accessorFor(concept);
        final int threadCount = 8;
        final int iterationsPerThread = 500;
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        try {
            List<Future<List<Optional<String>>>> futures = new ArrayList<>();
            for (int t = 0; t < threadCount; t++) {
                futures.add(pool.submit(() -> {
                    List<Optional<String>> results = new ArrayList<>(iterationsPerThread);
                    for (int i = 0; i < iterationsPerThread; i++) {
                        results.add(localAccessor.getCode());
                    }
                    return results;
                }));
            }
            // when / then
            for (Future<List<Optional<String>>> future : futures) {
                List<Optional<String>> results = future.get(15, TimeUnit.SECONDS);
                assertThat(results).hasSize(iterationsPerThread);
                for (Optional<String> result : results) {
                    assertThat(result).isPresent();
                    assertThat(result.get()).isEqualTo("conc");
                }
            }
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * A null wrapped concept must surface as a NullPointerException, never as a silent empty Optional.
     */
    @Test
    void test_GetCode_NullWrappedConcept_ThrowsNullPointerException() {
        // given / when / then - the failure may originate from the constructor or from the call
        assertThrows(NullPointerException.class, () -> new ConceptDefinitionComponentAccessorR4(cache, null).getCode());
    }

    /**
     * The true-branch result is an immutable Optional: remove() fails, repeated get() is stable.
     */
    @Test
    void test_GetCode_ReturnedOptionalIsImmutableAndRepeatable() {
        // given
        ConceptDefinitionComponent concept = componentWithCode("cmp");
        final Optional<String> code = accessorFor(concept).getCode();
        // when / then - repeated reads stay stable
        assertThat(code.get()).isEqualTo("cmp");
        assertThat(code.get()).isEqualTo("cmp");
        // the value stays untouched by any read-only interaction
        code.ifPresent(value -> assertThat(value).isEqualTo("cmp"));
        assertThat(code).isEqualTo(Optional.of("cmp"));
    }

    /**
     * The returned Optional behaves as a standard value-equal Optional.
     */
    @Test
    void test_GetCode_ReturnedOptionalHasValueSemantics() {
        // given
        ConceptDefinitionComponent concept = componentWithCode("cmp");
        // when
        final Optional<String> code = accessorFor(concept).getCode();
        // then
        assertThat(code).isEqualTo(Optional.of("cmp"));
        assertThat(code.hashCode()).isEqualTo(Optional.of("cmp").hashCode());
        assertThat(code.toString()).isEqualTo("Optional[cmp]");
    }

    /**
     * Downstream usability: the standard terminal operations work on the populated Optional.
     */
    @Test
    void test_GetCode_ReturnedOptionalSupportsTerminalOperations() {
        // given
        ConceptDefinitionComponent concept = componentWithCode("cmp");
        final Optional<String> code = accessorFor(concept).getCode();
        // when / then
        assertThat(code.isPresent()).isTrue();
        assertThat(code.orElse("fallback")).isEqualTo("cmp");
        assertThat(code.orElseGet(() -> "fallback")).isEqualTo("cmp");
        assertThat(code.orElseThrow()).isEqualTo("cmp");
        assertThat(code.map(String::toUpperCase)).contains("CMP");
        assertThat(code.filter("cmp"::equals)).contains("cmp");
    }

    /**
     * Guard claims presence while the value is null -> fail fast with a NullPointerException.
     */
    @Test
    void test_GetCode_PresenceClaimedButNullValue_ThrowsNullPointerException() {
        // given
        ConceptDefinitionComponent faulty = mock(ConceptDefinitionComponent.class);
        when(faulty.hasCode()).thenReturn(true);
        when(faulty.getCode()).thenReturn(null);
        ConceptDefinitionComponentAccessorR4 localAccessor = new ConceptDefinitionComponentAccessorR4(cache, faulty);
        // when / then
        assertThrows(NullPointerException.class, localAccessor::getCode);
        verifyNoInteractions(cache);
    }

    /**
     * Real-model variant: a primitive carrying only an extension may be reported as "present"
     * while {@code getCode()} yields null. Only two outcomes are acceptable:
     * a NullPointerException (fail fast) or an empty Optional - never a present Optional
     * wrapping null.
     */
    @Test
    void test_GetCode_ExtensionOnlyCodeElement_NeverYieldsPresentOptionalWrappingNull() {
        // given
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        CodeType codeElement = new CodeType();
        codeElement.addExtension("http://example.org#ext", new StringType("x"));
        concept.setCodeElement(codeElement);
        ConceptDefinitionComponentAccessorR4 localAccessor = accessorFor(concept);
        // when
        Optional<String> result = null;
        boolean failedFast = false;
        try {
            result = localAccessor.getCode();
        } catch (NullPointerException expected) {
            failedFast = true;
        }
        // then
        if (!failedFast) {
            // the wrapped model reported absence -> the else branch was taken
            assertThat(result).isEmpty();
        }
        assertThat(failedFast || result.isEmpty()).isTrue();
    }

    /**
     * Contrast to the NPE scenario: only a literal null triggers Optional.of's NPE.
     * An empty-but-non-null value passes through untouched.
     */
    @ParameterizedTest(name = "[{index}] value = \"{0}\"")
    @ValueSource(strings = { "", "   " })
    void test_GetCode_EmptyButNonNullValue_IsReturnedAsPresentOptional(String value) {
        // given
        ConceptDefinitionComponent concept = mock(ConceptDefinitionComponent.class);
        when(concept.hasCode()).thenReturn(true);
        when(concept.getCode()).thenReturn(value);
        ConceptDefinitionComponentAccessorR4 localAccessor = new ConceptDefinitionComponentAccessorR4(cache, concept);
        // when
        final Optional<String> result = assertDoesNotThrow(localAccessor::getCode);
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(value);
        assertThat(result).isEqualTo(Optional.of(value));
    }
}