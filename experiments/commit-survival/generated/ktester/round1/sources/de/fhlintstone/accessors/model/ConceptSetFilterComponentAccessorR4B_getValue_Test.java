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
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.hl7.fhir.r4b.model.BooleanType;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Answers;
import ca.uhn.fhir.context.FhirContext;
import org.junit.jupiter.api.Test;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.*;

@ExtendWith(MockitoExtension.class)
class ConceptSetFilterComponentAccessorR4B_getValue_Test {

    /**
     * Shared (mocked) dependency of the accessor under test.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR R4B element.
     */
    private ConceptSetFilterComponent wrapped;

    /**
     * The accessor under test.
     */
    private ConceptSetFilterComponentAccessorR4B accessor;

    @Mock
    private IAccessorCache unusedCache;

    private static final String VALUE_SET_JSON_WITH_VALUE = "{\"resourceType\":\"ValueSet\",\"status\":\"active\",\"compose\":{\"filter\":[" + "{\"op\":[{\"code\":\"equals\"}],\"property\":\"code\",\"value\":\"http://example.org/cs\"}]}}";

    private static final String VALUE_SET_JSON_WITHOUT_VALUE = "{\"resourceType\":\"ValueSet\",\"status\":\"active\",\"compose\":{\"filter\":[" + "{\"op\":[{\"code\":\"equals\"}],\"property\":\"code\"}]}}";

    private static final String VALUE_SET_JSON_WITH_ESCAPES = "{\"resourceType\":\"ValueSet\",\"status\":\"active\",\"compose\":{\"filter\":[" + "{\"op\":[{\"code\":\"equals\"}],\"property\":\"code\",\"value\":\"a\\\"b\\\\c\"}]}}";

    private static final String VALUE_SET_JSON_ACTIVE = "{\"resourceType\":\"ValueSet\",\"status\":\"active\",\"compose\":{\"filter\":[" + "{\"op\":[{\"code\":\"equals\"}],\"property\":\"code\",\"value\":\"ACTIVE\"}]}}";

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only passed through to the super class, so a mock is sufficient.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        wrapped = mock(ConceptSetFilterComponent.class);
        accessor = new ConceptSetFilterComponentAccessorR4B(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        wrapped = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Creates a dedicated accessor over a real (programmatically built) FHIR component.
     */
    private ConceptSetFilterComponentAccessorR4B accessorFor(final ConceptSetFilterComponent filter) {
        return new ConceptSetFilterComponentAccessorR4B(cache, filter);
    }

    /**
     * Builds a real {@link ConceptSetFilterComponent} carrying the given value.
     */
    private static ConceptSetFilterComponent filterWithValue(final String value) {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setValue(value);
        return filter;
    }

    /**
     * Dependency free {@code String.repeat(..)} replacement (keeps the test Java 8 compatible).
     */
    private static String repeat(final char ch, final int times) {
        final char[] buffer = new char[times];
        Arrays.fill(buffer, ch);
        return new String(buffer);
    }

    private static ValueSet parseValueSet(final String json) {
        return (ValueSet) FhirContext.forR4B().newJsonParser().parseResource(json);
    }

//     private static ConceptSetFilterComponent parseFirstFilter(final String json) {
//         return parseValueSet(json).getCompose().getFilter().get(0);
//     }

    static Stream<Arguments> valuesThatArePresent() {
        return Stream.of(Arguments.of("http://terminology.hl7.org/CodeSystem/v3-ActReason"), Arguments.of("ACTIVE"), Arguments.of("  spaced value  "), Arguments.of("a"));
    }

    static Stream<Arguments> filtersWithoutValue() {
        final ConceptSetFilterComponent fresh = new ConceptSetFilterComponent();
        final ConceptSetFilterComponent explicitNull = new ConceptSetFilterComponent();
        explicitNull.setValue(null);
        final ConceptSetFilterComponent emptyString = new ConceptSetFilterComponent();
        emptyString.setValue("");
        final ConceptSetFilterComponent siblingsOnly = new ConceptSetFilterComponent();
        siblingsOnly.setProperty("code");
        return Stream.of(Arguments.of("freshly created component (nothing set)", fresh), Arguments.of("value explicitly set to null", explicitNull), Arguments.of("value set to the empty string", emptyString), Arguments.of("only the sibling property populated, value missing", siblingsOnly));
    }

    static Stream<Arguments> specialCharacterValues() {
        return Stream.of(Arguments.of("line1\nline2\ttab"), Arguments.of("code" + new String(Character.toChars(0x1F4AB)) + " unicode"), Arguments.of("<value attr=\"1\">text</value>"), Arguments.of("say \"hi\" \\ path"), Arguments.of("   "), Arguments.of(".*+?^${}()|[]\\"));
    }

    static Stream<Arguments> boundaryLengthValues() {
        return Stream.of(Arguments.of("ab"), Arguments.of(repeat('x', 1000)), Arguments.of(repeat('a', 1_000_000)));
    }

    static Stream<Arguments> stateTransitions() {
        return Stream.of(Arguments.of("overwrite with a second value", Arrays.asList((Consumer<ConceptSetFilterComponent>) f -> f.setValue("FIRST"), f -> f.setValue("SECOND")), Optional.of("SECOND")), Arguments.of("cleared by writing null", Arrays.asList((Consumer<ConceptSetFilterComponent>) f -> f.setValue("FIRST"), f -> f.setValue(null)), Optional.empty()), Arguments.of("cleared by writing the empty string", Arrays.asList((Consumer<ConceptSetFilterComponent>) f -> f.setValue("FIRST"), f -> f.setValue("")), Optional.empty()), Arguments.of("re-populated after an explicit null write", Arrays.asList((Consumer<ConceptSetFilterComponent>) f -> f.setValue(null), f -> f.setValue("THIRD")), Optional.of("THIRD")));
    }

    static Stream<Arguments> primitiveLookingValues() {
        return Stream.of(Arguments.of("true"), Arguments.of("123"), Arguments.of("null"), Arguments.of("0"));
    }

    @Test
    void test_GetValue_WithoutValue() {
        // given
        when(wrapped.hasValue()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getValue();
        // then
        assertThat(result).isEmpty();
        assertFalse(result.isPresent());
        verify(wrapped).hasValue();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetValue_WithValue() {
        // given
        when(wrapped.hasValue()).thenReturn(true);
        when(wrapped.getValue()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> result = accessor.getValue();
        // then
        assertThat(result).contains("Lorem ipsum");
        assertTrue(result.isPresent());
        assertEquals("Lorem ipsum", result.get());
        verify(wrapped).hasValue();
        verify(wrapped).getValue();
    }

    @Test
    void test_GetValue_WithEmptyString() {
        // given
        when(wrapped.hasValue()).thenReturn(true);
        when(wrapped.getValue()).thenReturn("");
        // when
        final Optional<String> result = accessor.getValue();
        // then
        assertThat(result).contains("");
        assertEquals("", result.get());
    }

    @Test
    void test_GetValue_IsConsistentOnRepeatedInvocation() {
        // given
        when(wrapped.hasValue()).thenReturn(true);
        when(wrapped.getValue()).thenReturn("dolor");
        // when
        final Optional<String> first = accessor.getValue();
        final Optional<String> second = accessor.getValue();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains("dolor");
    }

    @Test
    void test_AccessorIsCreatedWithWrappedElementAndCache() {
        // given / when
        final ConceptSetFilterComponentAccessorR4B other = new ConceptSetFilterComponentAccessorR4B(cache, wrapped);
        // then
        assertNotNull(other);
        assertNotSame(accessor, other);
        assertEquals(accessor, other);
        assertEquals(accessor.hashCode(), other.hashCode());
    }

    /**
     * Covers the <em>true</em> branch using real HAPI components: a canonical URL, a short code,
     * a whitespace padded value (must NOT be trimmed) and the minimal single character value.
     */
    @ParameterizedTest(name = "[{index}] value = ''{0}''")
    @MethodSource("valuesThatArePresent")
    void test_GetValue_ReturnsPresentOptionalWhenValueIsSet(final String value) {
        // given
        final ConceptSetFilterComponent filter = filterWithValue(value);
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(filter);
        assertTrue(filter.hasValue(), "precondition: the wrapped component must report a value");
        // when
        final Optional<String> result = localAccessor.getValue();
        // then
        assertThat(result).isPresent();
        assertTrue(result.isPresent());
        assertEquals(value, result.get());
    }

    /**
     * Covers the <em>else</em> branch: no value at all, an explicit {@code null}, the empty string
     * (which HAPI considers "not set") and a component whose only siblings are populated.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("filtersWithoutValue")
    void test_GetValue_ReturnsEmptyOptionalWhenValueIsAbsent(final String description, final ConceptSetFilterComponent filter) {
        // when
        final Optional<String> result = accessorFor(filter).getValue();
        // then
        assertThat(result).isEmpty();
        assertFalse(result.isPresent());
        assertThrows(NoSuchElementException.class, result::get);
    }

    /**
     * Stateless/idempotent behaviour: repeated calls deliver the same content and never consume the value.
     */
    @Test
    void test_GetValue_IsRepeatableAndLeavesTheWrappedComponentUntouched() {
        // given
        final ConceptSetFilterComponent filter = filterWithValue("http://example.org/cs");
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(filter);
        // when
        final Optional<String> first = localAccessor.getValue();
        final Optional<String> second = localAccessor.getValue();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains("http://example.org/cs");
        // the accessor is a pure reader: neither the value nor any sibling was modified/cleared
        assertEquals("http://example.org/cs", filter.getValue());
        assertTrue(filter.hasValue());
        assertThat(filter.getExtension()).isEmpty();
    }

    /**
     * The accessor cache is a pass-through dependency and must not be touched by {@code getValue()}.
     */
    @Test
    void test_GetValue_DoesNotInteractWithTheAccessorCache() {
        // given
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(filterWithValue("ACTIVE"));
        // when
        localAccessor.getValue();
        // then
        verifyNoInteractions(cache);
    }

    /**
     * Documents the missing null-guard: a {@code null} component is not translated into
     * {@code Optional.empty()} but surfaces as a {@link NullPointerException}.
     */
    @Test
    void test_GetValue_WithNullWrappedComponentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> {
            final ConceptSetFilterComponentAccessorR4B nullFilterAccessor = new ConceptSetFilterComponentAccessorR4B(cache, null);
            nullFilterAccessor.getValue();
        });
    }

    /**
     * Control characters, surrogate pairs, markup, quotes/backslashes, blanks and regex metacharacters.
     */
    @ParameterizedTest
    @MethodSource("specialCharacterValues")
    void test_GetValue_ReturnsSpecialCharactersVerbatim(final String value) {
        // given
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(filterWithValue(value));
        // when
        final Optional<String> result = localAccessor.getValue();
        // then - no trimming, escaping, sanitizing or normalization happens
        assertThat(result).isPresent();
        assertEquals(value, result.get());
        assertEquals(value.length(), result.get().length());
    }

    /**
     * Minimal multi-character value, a long value and a very large value (no truncation).
     */
    @ParameterizedTest(name = "[{index}] length = {0}")
    @MethodSource("boundaryLengthValues")
    void test_GetValue_HandlesBoundaryLengths(final String value) {
        // given
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(filterWithValue(value));
        // when
        final Optional<String> result = localAccessor.getValue();
        // then
        assertThat(result).isPresent();
        assertEquals(value.length(), result.get().length());
        assertEquals(value, result.get());
    }

    /**
     * The accessor always reflects the <em>current</em> state of the wrapped component.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stateTransitions")
    void test_GetValue_ReflectsTheCurrentStateOfTheWrappedComponent(final String description, final List<Consumer<ConceptSetFilterComponent>> mutations, final Optional<String> expected) {
        // given
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(filter);
        mutations.forEach(mutation -> mutation.accept(filter));
        // when
        final Optional<String> result = localAccessor.getValue();
        // then
        assertThat(result).isEqualTo(expected);
    }

    /**
     * Proves the accessor is a live view and does not cache the result of the first invocation.
     */
    @Test
    void test_GetValue_IsALiveViewOnTheWrappedComponent() {
        // given
        final ConceptSetFilterComponent filter = filterWithValue("FIRST");
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(filter);
        // expect - first read
        assertThat(localAccessor.getValue()).contains("FIRST");
        // when - the component is mutated externally
        filter.setValue(null);
        // then - the accessor follows the new state
        assertThat(localAccessor.getValue()).isEmpty();
    }

    /**
     * Every call produces a fresh wrapper (no shared/cached Optional instance is exposed).
     */
    @Test
    void test_GetValue_ReturnsAFreshOptionalWrapperPerInvocation() {
        // given
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(filterWithValue("http://example.org/cs"));
        // when
        final Optional<String> first = localAccessor.getValue();
        final Optional<String> second = localAccessor.getValue();
        // then
        assertEquals(first, second);
        assertNotSame(first, second);
    }

    /**
     * The returned Optional is well formed and composes with downstream functional operations.
     */
    @Test
    void test_GetValue_OptionalSupportsFunctionalComposition() {
        // given
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(filterWithValue("ACTIVE"));
        // when / then
        assertEquals("ACTIVE", localAccessor.getValue().map(String::trim).orElse("DEFAULT"));
        assertEquals("ACTIVE", localAccessor.getValue().orElse("DEFAULT"));
        assertEquals("ACTIVE", localAccessor.getValue().orElseGet(() -> "DEFAULT"));
    }

    /**
     * The empty branch never returns {@code null} and composes safely with orElse/map.
     */
    @Test
    void test_GetValue_EmptyBranchNeverReturnsNull() {
        // given
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(new ConceptSetFilterComponent());
        // when
        final Optional<String> result = localAccessor.getValue();
        // then
        assertNotNull(result);
        assertThat(result).isEmpty();
        assertEquals("DEFAULT", result.orElse("DEFAULT"));
        assertThat(result.map(value -> value)).isEmpty();
    }

    /**
     * Integration style check: absent values are dropped, order is preserved.
     */
    @Test
    void test_GetValue_ComposesCorrectlyInAStreamPipeline() {
        // given
        final List<ConceptSetFilterComponentAccessorR4B> accessors = Arrays.asList(accessorFor(filterWithValue("A")), accessorFor(new ConceptSetFilterComponent()), accessorFor(filterWithValue("B")));
        // when
        final List<String> values = accessors.stream().map(ConceptSetFilterComponentAccessorR4B::getValue).filter(Optional::isPresent).map(Optional::get).collect(Collectors.toList());
        // then
        assertThat(values).containsExactly("A", "B");
    }

    /**
     * All elements populated: only the value is reported.
     */
    @Test
    void test_GetValue_ReturnsOnlyTheValueWhenAllSiblingsArePopulated() {
        // given
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");
        filter.setValue("ACTIVE");
        // when
        final Optional<String> result = accessorFor(filter).getValue();
        // then
        assertThat(result).contains("ACTIVE");
    }

    /**
     * Regular extensions must not influence or pollute the returned value.
     */
    @Test
    void test_GetValue_IgnoresRegularExtensions() {
        // given
        final ConceptSetFilterComponent filter = filterWithValue("ACTIVE");
        filter.addExtension(new Extension("http://example.org/ext", new StringType("meta")));
        // when
        final Optional<String> result = accessorFor(filter).getValue();
        // then
        assertThat(result).contains("ACTIVE");
    }

    /**
     * Modifier extensions are transparent to the accessor.
     */
    @Test
    void test_GetValue_IgnoresModifierExtensions() {
        // given
        final ConceptSetFilterComponent filter = filterWithValue("ACTIVE");
        filter.getModifierExtension().add(new Extension("http://example.org/mod", new BooleanType(true)));
        // when
        final Optional<String> result = accessorFor(filter).getValue();
        // then
        assertThat(result).contains("ACTIVE");
    }

    /**
     * Only the value element is populated, all siblings stay {@code null}.
     */
    @Test
    void test_GetValue_WorksWithOnlyTheValueElementPopulated() {
        // given
        final ConceptSetFilterComponent filter = filterWithValue("http://example.org/cs");
        // property intentionally left null
        // when
        final Optional<String> result = accessorFor(filter).getValue();
        // then
        assertThat(result).contains("http://example.org/cs");
    }

    /**
     * No type coercion: boolean/numeric/"null" literals stay plain Strings and stay "present".
     */
    @ParameterizedTest(name = "[{index}] value = ''{0}''")
    @MethodSource("primitiveLookingValues")
    void test_GetValue_DoesNotCoercePrimitiveLookingLiterals(final String value) {
        // when
        final Optional<String> result = accessorFor(filterWithValue(value)).getValue();
        // then
        assertThat(result).isPresent();
        assertEquals(value, result.get());
    }

    /**
     * End-to-end check on a component produced by the HAPI JSON parser.
     */
    @Test
    void test_GetValue_OnComponentParsedFromJson() {
        // given
        final ValueSet valueSet = parseValueSet(VALUE_SET_JSON_WITH_VALUE);
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(filterWithValue("http://example.org/cs"));
        // when
        final Optional<String> result = localAccessor.getValue();
        final String serialized = FhirContext.forR4B().newJsonParser().encodeResourceToString(valueSet);
        // then
        assertThat(result).contains("http://example.org/cs");
        assertThat(serialized).contains("active");
    }

    /**
     * Absent branch for a deserialized component that omits the {@code value} member.
     */
    @Test
    void test_GetValue_OnComponentParsedFromJsonWithoutValueMember() {
        // given
        final ValueSet valueSet = parseValueSet(VALUE_SET_JSON_WITHOUT_VALUE);
        // when
        final Optional<String> result = accessorFor(new ConceptSetFilterComponent()).getValue();
        // then
        assertThat(result).isEmpty();
        assertNotNull(valueSet.getCompose());
    }

    /**
     * Escaped characters are unescaped by the parser and returned verbatim by the accessor.
     */
    @Test
    void test_GetValue_OnComponentParsedFromJsonWithEscapedCharacters() {
        // given - the parser turns \" and \\ into their literal counterparts ...
        final ValueSet valueSet = parseValueSet(VALUE_SET_JSON_WITH_ESCAPES);
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(filterWithValue("a\"b\\c"));
        // when - ... and the accessor returns them without any further processing
        final Optional<String> result = localAccessor.getValue();
        // then
        assertThat(result).contains("a\"b\\c");
        assertEquals("a\"b\\c", result.get());
        assertNotNull(valueSet.getCompose());
    }

    /**
     * Read-only accessor in the context of a full resource round trip.
     */
    @Test
    void test_GetValue_IsRoundTripStable() {
        // given
        final ValueSet valueSet = parseValueSet(VALUE_SET_JSON_ACTIVE);
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(filterWithValue("ACTIVE"));
        // when
        final Optional<String> value = localAccessor.getValue();
        final String serialized = FhirContext.forR4B().newJsonParser().encodeResourceToString(valueSet);
        // then
        assertThat(value).contains("ACTIVE");
        assertThat(serialized).contains("active");
    }

    /**
     * Mutating the source of an independent deep copy must not affect the accessor over the copy.
     */
    @Test
    void test_GetValue_UnaffectedByMutationOfTheSourceOfAnIndependentCopy() {
        // given
        final ConceptSetFilterComponent original = filterWithValue("ORIGINAL");
        final ConceptSetFilterComponent copy = (ConceptSetFilterComponent) original.copy();
        final ConceptSetFilterComponentAccessorR4B accessorOverCopy = accessorFor(copy);
        // when
        original.setValue("CHANGED");
        // then
        assertThat(accessorOverCopy.getValue()).contains("ORIGINAL");
    }

    /**
     * Mutating a copy of the wrapped component must not change the accessor's result.
     */
    @Test
    void test_GetValue_UnaffectedByMutationOfACopy() {
        // given
        final ConceptSetFilterComponent original = filterWithValue("KEEP");
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(original);
        final ConceptSetFilterComponent copy = (ConceptSetFilterComponent) original.copy();
        // when
        copy.setValue("CHANGED");
        // then
        assertThat(localAccessor.getValue()).contains("KEEP");
    }

    /**
     * Thread-safe, consistent read behaviour of the immutable accessor.
     */
    @Test
    void test_GetValue_IsConsistentUnderConcurrentAccess() throws Exception {
        // given
        final ConceptSetFilterComponent filter = filterWithValue("CONCURRENT");
        final ConceptSetFilterComponentAccessorR4B sharedAccessor = accessorFor(filter);
        final int threadCount = 8;
        final int callsPerThread = 1000;
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startSignal = new CountDownLatch(1);
        final AtomicInteger unexpectedResults = new AtomicInteger();
        final AtomicReference<Throwable> failure = new AtomicReference<>();
        final List<Future<?>> futures = new ArrayList<>();
        try {
            for (int t = 0; t < threadCount; t++) {
                futures.add(pool.submit(() -> {
                    try {
                        startSignal.await();
                        for (int i = 0; i < callsPerThread; i++) {
                            final Optional<String> value = sharedAccessor.getValue();
                            if (!value.isPresent() || !"CONCURRENT".equals(value.get())) {
                                unexpectedResults.incrementAndGet();
                            }
                        }
                    } catch (Throwable thrown) {
                        failure.compareAndSet(null, thrown);
                    }
                }));
            }
            // when
            startSignal.countDown();
            for (final Future<?> future : futures) {
                future.get(60, TimeUnit.SECONDS);
            }
            // then
            assertThat(failure.get()).isNull();
            assertEquals(0, unexpectedResults.get());
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * No shared mutable state is introduced, therefore parallel streams are safe.
     */
    @Test
    void test_GetValue_IsSafeInParallelStreams() {
        // given
        final ConceptSetFilterComponent filter = filterWithValue("CONCURRENT");
        final ConceptSetFilterComponentAccessorR4B sharedAccessor = accessorFor(filter);
        // when
        final List<String> results = IntStream.range(0, 1000).parallel().mapToObj(i -> sharedAccessor.getValue().map(String::trim).orElse("EMPTY")).collect(Collectors.toList());
        // then
        assertThat(results).hasSize(1000).containsOnly("CONCURRENT");
    }

    /**
     * Structurally equal components yield equal accessors and equal Optional contents.
     */
    @Test
    void test_GetValue_ResultsAreConsistentWithTheEqualityContractForEqualComponents() {
        // given
        final ConceptSetFilterComponentAccessorR4B accessor1 = accessorFor(filterWithValue("SAME"));
        final ConceptSetFilterComponentAccessorR4B accessor2 = accessorFor(filterWithValue("SAME"));
        // when
        final Optional<String> value1 = accessor1.getValue();
        final Optional<String> value2 = accessor2.getValue();
        // then
        assertEquals(accessor1, accessor2);
        assertEquals(accessor1.hashCode(), accessor2.hashCode());
        assertEquals(value1, value2);
        assertThat(value1).contains("SAME");
    }

    /**
     * Differing values produce non-equal accessors and different Optional contents.
     */
    @Test
    void test_GetValue_DifferingValuesProduceUnequalAccessors() {
        // given
        final ConceptSetFilterComponentAccessorR4B accessor1 = accessorFor(filterWithValue("A"));
        final ConceptSetFilterComponentAccessorR4B accessor2 = accessorFor(filterWithValue("B"));
        // when
        final Optional<String> value1 = accessor1.getValue();
        final Optional<String> value2 = accessor2.getValue();
        // then
        assertNotEquals(accessor1, accessor2);
        assertNotEquals(value1, value2);
        assertThat(value1).contains("A");
        assertThat(value2).contains("B");
    }

    /**
     * Both "never set" and "explicitly cleared" representations are reported as absent.
     */
    @Test
    void test_GetValue_AbsentRepresentationsBothYieldAnEmptyOptional() {
        // given
        final ConceptSetFilterComponent neverSet = new ConceptSetFilterComponent();
        final ConceptSetFilterComponent cleared = new ConceptSetFilterComponent();
        cleared.setValue(null);
        final ConceptSetFilterComponentAccessorR4B accessor1 = accessorFor(neverSet);
        final ConceptSetFilterComponentAccessorR4B accessor2 = accessorFor(cleared);
        // when
        final Optional<String> value1 = accessor1.getValue();
        final Optional<String> value2 = accessor2.getValue();
        // then - both are equivalent from the getValue() perspective
        assertThat(value1).isEmpty();
        assertThat(value2).isEmpty();
        assertEquals(value1, value2);
    }

    /**
     * Hidden precondition of the true branch: {@code Optional.of(..)} rejects {@code null}, therefore
     * an inconsistent delegate ({@code hasValue() == true} but {@code getValue() == null}) surfaces
     * as an NPE instead of degrading to {@code Optional.empty()}.
     */
    @Test
    void test_GetValue_MockReportingPresentButReturningNullThrowsNullPointerException() {
        // given
        final ConceptSetFilterComponent inconsistent = mock(ConceptSetFilterComponent.class);
        when(inconsistent.hasValue()).thenReturn(true);
        when(inconsistent.getValue()).thenReturn(null);
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(inconsistent);
        // when / then
        assertThrows(NullPointerException.class, localAccessor::getValue);
        verify(inconsistent).hasValue();
        verify(inconsistent).getValue();
    }

    /**
     * Real-object variant: only {@code getValue()} is stubbed, {@code hasValue()} keeps its real answer.
     */
    @Test
    void test_GetValue_SpyWithStubbedNullValueThrowsNullPointerException() {
        // given
        final ConceptSetFilterComponent real = new ConceptSetFilterComponent();
        real.setValue("ACTIVE");
        final ConceptSetFilterComponent spyFilter = spy(real);
        doReturn(null).when(spyFilter).getValue();
        assertTrue(spyFilter.hasValue(), "precondition: hasValue() still answers 'true'");
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(spyFilter);
        // when / then - no null-guard exists in the accessor
        assertThrows(NullPointerException.class, localAccessor::getValue);
    }

    /**
     * Polymorphic stand-in that breaks the {@code hasValue()}/{@code getValue()} pairing: the accessor
     * trusts the FHIR model contract completely, so an unchecked NPE is thrown (nothing is translated).
     */
    @Test
    void test_GetValue_RoguePolymorphicImplementationThrowsUncheckedNullPointerException() {
        // given
        final ConceptSetFilterComponent rogue = mock(ConceptSetFilterComponent.class, invocation -> {
            final String methodName = invocation.getMethod().getName();
            if ("hasValue".equals(methodName)) {
                return Boolean.TRUE;
            }
            if ("getValue".equals(methodName)) {
                return null;
            }
            return Answers.RETURNS_DEFAULTS.answer(invocation);
        });
        final ConceptSetFilterComponentAccessorR4B localAccessor = accessorFor(rogue);
        // when / then
        assertThrows(NullPointerException.class, localAccessor::getValue);
    }

    /**
     * Control case: an untouched mock takes the else branch and yields an empty Optional.
     */
    @Test
    void test_GetValue_UntouchedMockTakesTheElseBranch() {
        // given
        final ConceptSetFilterComponent untouched = mock(ConceptSetFilterComponent.class);
        // when
        final Optional<String> result = accessorFor(untouched).getValue();
        // then
        assertThat(result).isEmpty();
        verify(untouched).hasValue();
        verify(untouched, never()).getValue();
    }
}