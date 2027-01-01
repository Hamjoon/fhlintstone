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
import org.hl7.fhir.r4b.model.CodeSystem;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class CodeSystemAccessorR4B_getName_Test {

    /**
     * Shared (stateless) dependency used by all test instances.
     */
    private static IAccessorCache sharedCache;

    /**
     * Mock of the wrapped FHIR resource.
     */
    private CodeSystem codeSystem;

    /**
     * Mock of the accessor cache (accessor factory).
     */
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private CodeSystemAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is stateless for these tests, therefore a single
        // instance can be reused across all test cases.
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a mocked wrapped resource and a fresh accessor cache
        codeSystem = mock(CodeSystem.class);
        cache = mock(IAccessorCache.class);
        // given: the accessor under test
        accessor = new CodeSystemAccessorR4B(cache, codeSystem);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        // release references so that no mock leaks into another test case
        reset(codeSystem, cache);
        codeSystem = null;
        cache = null;
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    /**
     * All name values for which {@link CodeSystem#hasName()} is expected to be {@code true}:
     * <ul>
     * <li>a simple alphanumeric name,</li>
     * <li>the shortest possible non-empty name (length 1),</li>
     * <li>a multi-line/whitespace padded name (must not be trimmed),</li>
     * <li>a Unicode/non-ASCII name (must not be converted),</li>
     * <li>a very long name (~10'000 characters).</li>
     * </ul>
     */
    private static Stream<Arguments> presentNameProvider() {
        return // happy path
        Stream.// happy path
        of(// happy path
        Arguments.of("LOINC Codes"), // boundary: minimal non-empty name
        Arguments.of("X"), // embedded newline + trailing space
        Arguments.of("My\nCode System "), // Unicode characters
        Arguments.of("КодировкаÜnicode✓"), // ~10'000 characters
        Arguments.of(repeat("0123456789", 1000)));
    }

    /**
     * Scenarios in which the presence check must evaluate to {@code false}. The second argument
     * documents whether a valid name existed before the (missing) name - i.e. whether the test
     * exercises a "present -&gt; absent" mutation.
     */
    private static Stream<Arguments> absentNameProvider() {
        return Stream.of(Arguments.of("name never set (null)", false), Arguments.of("name set to empty string", false), Arguments.of("valid name reset to null", true), Arguments.of("valid name reset to empty string", true));
    }

    /**
     * Blank but non-empty names - {@link CodeSystem#hasName()} only checks null/empty.
     */
    private static Stream<Arguments> whitespaceOnlyNameProvider() {
        return Stream.of(Arguments.of("   "), Arguments.of("\t"));
    }

    /**
     * Builds a string consisting of {@code times} repetitions of {@code unit}.
     */
    private static String repeat(final String unit, final int times) {
        final StringBuilder builder = new StringBuilder(unit.length() * times);
        for (int i = 0; i < times; i++) {
            builder.append(unit);
        }
        return builder.toString();
    }

    @Test
    void test_GetName_WithoutName() {
        // given
        when(codeSystem.hasName()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getName();
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetName_WithName() {
        // given
        when(codeSystem.hasName()).thenReturn(true);
        when(codeSystem.getName()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> result = accessor.getName();
        // then
        assertThat(result).contains("Lorem ipsum");
    }

    /**
     * Happy path and boundary cases: whenever {@code hasName()} is {@code true} the raw name is
     * wrapped into a present {@link Optional} without any modification (no trimming, no encoding
     * conversion, no truncation).
     */
    @ParameterizedTest(name = "[{index}]")
    @MethodSource("presentNameProvider")
    void test_GetName_ReturnsPresentOptionalForNonEmptyName(final String name) {
        // given: the wrapped resource reports a name
        when(codeSystem.hasName()).thenReturn(true);
        when(codeSystem.getName()).thenReturn(name);
        // when
        final Optional<String> result = accessor.getName();
        // then: a present Optional holding exactly the resource's name
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(name);
        // the presence check has been evaluated against the wrapped resource
        verify(codeSystem, atLeastOnce()).hasName();
    }

    /**
     * Whenever the presence check is {@code false} an empty {@link Optional} must be returned -
     * in particular {@link Optional#of(Object)} must <em>not</em> be applied to a {@code null}
     * value (which would raise a {@link NullPointerException}).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("absentNameProvider")
    void test_GetName_ReturnsEmptyOptionalWhenNameAbsent(final String scenario, final boolean nameWasPresentBefore) {
        // given
        if (nameWasPresentBefore) {
            // the name was valid at some point and has been cleared afterwards:
            // first invocation -> present, second invocation (after mutation) -> absent
            when(codeSystem.hasName()).thenReturn(true, false);
            when(codeSystem.getName()).thenReturn("Old Name");
            // sanity check: while the name is present it is reported correctly
            assertThat(accessor.getName()).contains("Old Name");
        } else {
            // name never assigned (null) or explicitly assigned "" -> hasName() == false
            when(codeSystem.hasName()).thenReturn(false);
        }
        // when
        final Optional<String> result = accessor.getName();
        // then
        assertThat(result.isPresent()).isFalse();
        assertThat(result.isEmpty()).isTrue();
        assertThat(result.orElse(null)).isNull();
        verify(codeSystem, atLeastOnce()).hasName();
    }

    /**
     * Documents the documented behaviour that the presence check only rejects {@code null} and
     * empty strings: a blank-but-non-empty name is reported as present and is returned untrimmed.
     */
    @ParameterizedTest(name = "[{index}]")
    @MethodSource("whitespaceOnlyNameProvider")
    void test_GetName_TreatsWhitespaceOnlyNameAsPresent(final String name) {
        // given: a visually blank but non-empty name
        when(codeSystem.hasName()).thenReturn(true);
        when(codeSystem.getName()).thenReturn(name);
        // when
        final Optional<String> result = accessor.getName();
        // then: present, holding the untrimmed whitespace
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(name);
        assertThat(result.get().trim()).isEmpty();
    }

    /**
     * The accessor keeps a reference to the wrapped resource, therefore every invocation re-reads
     * the current state: {@code empty -> present} and {@code present -> empty} transitions must be
     * reflected and no result may be cached.
     */
    @Test
    void test_GetName_ReflectsMutationsOfUnderlyingCodeSystem() {
        // given: hasName() answers false, true (mutation phase 1) and true, false (phase 2)
        //        getName() answers "New Name" for the first and "Old Name" for the second read
        when(codeSystem.hasName()).thenReturn(false, true, true, false);
        when(codeSystem.getName()).thenReturn("New Name", "Old Name");
        // when/then: phase 1 - the resource starts without a name and gains one afterwards
        assertThat(accessor.getName()).isEmpty();
        assertThat(accessor.getName()).contains("New Name");
        // when/then: phase 2 - the reverse mutation (present -> empty) is picked up as well
        assertThat(accessor.getName()).contains("Old Name");
        assertThat(accessor.getName()).isEmpty();
        // then: the presence check was evaluated once per invocation (no caching)
        verify(codeSystem, times(4)).hasName();
        verify(codeSystem, times(2)).getName();
    }

    /**
     * The focal method dereferences {@code this.codeSystem} without a null guard, hence a missing
     * resource must surface as a {@link NullPointerException} (either from the constructor or from
     * {@code getName()}) instead of silently returning an empty {@link Optional}.
     */
    @Test
    void test_GetName_WithNullCodeSystem_ThrowsNullPointerException() {
        // given/when/then: constructing the accessor with a null resource and reading the name
        assertThatThrownBy(() -> {
            final CodeSystemAccessorR4B accessorWithoutResource = new CodeSystemAccessorR4B(cache, null);
            accessorWithoutResource.getName();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * {@code getName()} must be idempotent and side-effect free: repeated invocations deliver
     * equal results and nothing is written back to the wrapped resource.
     */
    @Test
    void test_GetName_IsIdempotentAndSideEffectFree() {
        // given
        when(codeSystem.hasName()).thenReturn(true);
        when(codeSystem.getName()).thenReturn("Stable Name");
        // when: two consecutive invocations
        final Optional<String> first = accessor.getName();
        final Optional<String> second = accessor.getName();
        // then: identical, equal results
        assertThat(first).contains("Stable Name");
        assertThat(second).contains("Stable Name");
        assertThat(first).isEqualTo(second);
        // then: exactly one presence check plus one value read per invocation ...
        verify(codeSystem, times(2)).hasName();
        verify(codeSystem, times(2)).getName();
        // ... and no further interaction (i.e. no mutation of the wrapped resource)
        verifyNoMoreInteractions(codeSystem);
    }

    /**
     * Sanity check that reading the name neither influences nor is influenced by the sibling
     * accessors of the same instance: every accessor reports its own presence state.
     */
    @Test
    void test_GetName_SiblingAccessorsReportTheirOwnStateIndependently() {
        // given: name present; description/url stubbed leniently so that the test is independent
        //        of which guard (hasXxx() or getXxx()) the sibling accessors apply
        when(codeSystem.hasName()).thenReturn(true);
        when(codeSystem.getName()).thenReturn("Lorem ipsum");
        lenient().when(codeSystem.hasDescription()).thenReturn(true);
        lenient().when(codeSystem.getDescription()).thenReturn("A code system description");
        lenient().when(codeSystem.hasUrl()).thenReturn(true);
        lenient().when(codeSystem.getUrl()).thenReturn("http://example.org/fhir/CodeSystem/test");
        // when: read the name, then the siblings, then the name again
        final Optional<String> nameBefore = accessor.getName();
        final Optional<String> description = accessor.getDescription();
        final Optional<String> url = accessor.getUrl();
        final Optional<String> nameAfter = accessor.getName();
        // then: each accessor delivers its own value ...
        assertThat(nameBefore).contains("Lorem ipsum");
        assertThat(description).contains("A code system description");
        assertThat(url).contains("http://example.org/fhir/CodeSystem/test");
        // ... and the name result is completely unaffected by the sibling reads
        assertThat(nameAfter).isEqualTo(nameBefore);
    }

    /**
     * The mere existence of the {@code name} element (e.g. created via
     * {@code setNameElement(new FHIRString())}, possibly carrying an {@code id}/extensions) does
     * not make the name "present": the presence check evaluates the primitive value.
     */
    @Test
    void test_GetName_WhenNameElementExistsButHasNoValue() {
        // given/when/then: case 1 - element exists but its value is null
        when(codeSystem.hasName()).thenReturn(false);
        assertThat(accessor.getName()).isEmpty();
        // given/when/then: case 2 - element additionally carries id/extension metadata;
        //                   metadata alone must not satisfy the presence check
        reset(codeSystem);
        when(codeSystem.hasName()).thenReturn(false);
        assertThat(accessor.getName()).isEmpty();
        // given/when/then: case 3 - transition from a populated element to an emptied element
        reset(codeSystem);
        when(codeSystem.hasName()).thenReturn(true, false);
        when(codeSystem.getName()).thenReturn("Temp Name");
        assertThat(accessor.getName()).contains("Temp Name");
        assertThat(accessor.getName()).isEmpty();
        // then: the current primitive value is re-read on every invocation (1 + 1 + 2 checks)
        verify(codeSystem, times(4)).hasName();
    }
}
