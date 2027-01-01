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
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import java.util.NoSuchElementException;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ca.uhn.fhir.context.FhirContext;

@ExtendWith(MockitoExtension.class)
class ValueSetAccessorR4_getDescription_Test {

    /**
     * Test fixture description used by the wrapped {@link ValueSet}.
     */
    private static final String DESCRIPTION = "Lorem ipsum";

    // given: the dependencies / external resources of the focal class
    @Mock
    private IAccessorCache cache;

    @Mock
    private ValueSet wrapped;

    // the object under test
    private ValueSetAccessorR4 accessor;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        mocks = MockitoAnnotations.openMocks(this);
        // given: the accessor wrapping the mocked resource
        accessor = new ValueSetAccessorR4(cache, wrapped);
        assertNotNull(accessor, "The accessor must have been created.");
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
        accessor = null;
        wrapped = null;
        cache = null;
    }

    /**
     * Creates an accessor around a real (non-mocked) {@link ValueSet} instance. Used by all
     * scenarios that rely on the genuine behaviour of the HAPI resource (presence semantics,
     * copying, JSON parsing, ...).
     *
     * @param valueSet the resource to wrap - never {@literal null}
     * @return a freshly created accessor - never {@literal null}
     */
    private ValueSetAccessorR4 accessorFor(final ValueSet valueSet) {
        assertNotNull(valueSet, "The wrapped ValueSet must not be null.");
        final ValueSetAccessorR4 result = new ValueSetAccessorR4(cache, valueSet);
        assertNotNull(result, "The accessor must have been created.");
        return result;
    }

    /**
     * Deserializes a {@link ValueSet} from its JSON representation.
     *
     * @param json the serialized FHIR resource
     * @return the parsed resource
     */
    private static ValueSet parseValueSet(final String json) {
        return FhirContext.forR4().newJsonParser().parseResource(ValueSet.class, json);
    }

    /**
     * Test data for {@link #test_GetDescription_PresentDescriptionIsReturnedVerbatim(String, String)}.
     */
    static Stream<Arguments> presentDescriptionScenarios() {
        return Stream.of(Arguments.of("simple test value set", "A simple test value set"), Arguments.of("domain specific description", "Codes for admission purposes"), Arguments.of("special chars, unicode and control characters", "Special chars: \u00e4\u00f6\u00fc \u00df <>&\"'/ \n"), Arguments.of("whitespace only description", " "), Arguments.of("single character description", "x"));
    }

    /**
     * Test data for {@link #test_GetDescription_AbsentDescriptionYieldsEmptyOptional(String, UnaryOperator)}.
     */
    static Stream<Arguments> absentDescriptionScenarios() {
        return Stream.of(Arguments.of("never touched", (UnaryOperator<ValueSet>) vs -> vs), Arguments.of("explicit null assignment", (UnaryOperator<ValueSet>) vs -> vs.setDescription(null)), Arguments.of("empty string", (UnaryOperator<ValueSet>) vs -> vs.setDescription("")), Arguments.of("overwritten with empty string", (UnaryOperator<ValueSet>) vs -> vs.setDescription("temporary").setDescription("")), Arguments.of("reset to null", (UnaryOperator<ValueSet>) vs -> vs.setDescription("temporary").setDescription(null)));
    }

    /**
     * Test data for {@link #test_GetDescription_ContentIsPreservedExactly(String, String)}.
     */
    static Stream<Arguments> contentPreservationScenarios() {
        return Stream.of(Arguments.of("multi-line content with tabulator", "Line one\n    Line two\ttabbed"), Arguments.of("supplementary unicode characters (surrogate pair)", "\uD83E\uDEBA Clinical findings \u2014 ICU"), Arguments.of("leading and trailing padding", "   Leading and trailing padding around real words   "));
    }

    @Test
    void test_GetDescription_WithoutValue() {
        // given
        when(wrapped.hasDescription()).thenReturn(false);
        // when
        final Optional<String> actual = accessor.getDescription();
        // then
        assertNotNull(actual);
        assertTrue(actual.isEmpty());
        assertFalse(actual.isPresent());
        // the value must not be read when it is not present
        verify(wrapped).hasDescription();
        verify(wrapped, never()).getDescription();
    }

    @Test
    void test_GetDescription_WithValue() {
        // given
        when(wrapped.hasDescription()).thenReturn(true);
        when(wrapped.getDescription()).thenReturn(DESCRIPTION);
        // when
        final Optional<String> actual = accessor.getDescription();
        // then
        assertNotNull(actual);
        assertTrue(actual.isPresent());
        assertEquals(DESCRIPTION, actual.get());
        assertEquals(DESCRIPTION, actual.orElse(null));
        // the accessor must delegate to the wrapped resource
        verify(wrapped).hasDescription();
        verify(wrapped).getDescription();
    }

    /**
     * Parameterized positive branch: every non-empty description of the underlying resource must
     * be propagated verbatim (no trimming, no transformation) inside a present {@link Optional}.
     * Covers plain texts, domain specific texts, HTML/XML special characters together with
     * unicode letters and line breaks, a whitespace-only description (which HAPI still considers
     * "present") and a single character description.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("presentDescriptionScenarios")
    void test_GetDescription_PresentDescriptionIsReturnedVerbatim(final String scenario, final String description) {
        // given: a real resource carrying the description under test
        final ValueSet valueSet = new ValueSet().setDescription(description);
        final ValueSetAccessorR4 sut = accessorFor(valueSet);
        // sanity check of the fixture itself
        assertTrue(valueSet.hasDescription(), "Fixture error: '" + scenario + "' must be reported as present by the resource.");
        // when
        final Optional<String> actual = sut.getDescription();
        // then
        assertNotNull(actual, "getDescription() must never return null.");
        assertTrue(actual.isPresent(), "The Optional must be present for scenario '" + scenario + "'.");
        assertEquals(description, actual.get(), "The description must be returned character-for-character.");
        assertEquals(description.length(), actual.get().length(), "No trimming or collapsing may occur.");
        assertEquals(description, actual.orElse(null));
    }

    /**
     * Parameterized negative branch: all flavours of "no description" must map to an empty
     * {@link Optional} - untouched resource, explicit {@literal null}, empty string and the
     * state transitions where a previously populated description is cleared again.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("absentDescriptionScenarios")
    void test_GetDescription_AbsentDescriptionYieldsEmptyOptional(final String scenario, final UnaryOperator<ValueSet> builder) {
        // given
        final ValueSet valueSet = builder.apply(new ValueSet());
        final ValueSetAccessorR4 sut = accessorFor(valueSet);
        assertFalse(valueSet.hasDescription(), "Fixture error: '" + scenario + "' must not be reported as present.");
        // when
        final Optional<String> actual = sut.getDescription();
        // then
        assertNotNull(actual, "getDescription() must never return null.");
        assertTrue(actual.isEmpty(), "The Optional must be empty for scenario '" + scenario + "'.");
        assertNull(actual.orElse(null), "orElse(null) must yield null.");
        assertEquals("fallback", actual.orElseGet(() -> "fallback"), "orElseGet must yield the fallback.");
        assertThrows(NoSuchElementException.class, actual::get, "Reading the value of an empty Optional must throw NoSuchElementException.");
    }

    /**
     * Repeated invocations on a populated resource are stable: the very first and every further
     * call return the same present {@link Optional} (stateless, idempotent behaviour).
     */
    @Test
    void test_GetDescription_RepeatedCallsOnPopulatedResourceAreStable() {
        // given
        final ValueSet valueSet = new ValueSet().setDescription("x");
        final ValueSetAccessorR4 sut = accessorFor(valueSet);
        // when / then: first call
        final Optional<String> first = sut.getDescription();
        assertTrue(first.isPresent());
        assertEquals("x", first.get());
        // when / then: second consecutive call delivers the identical result
        final Optional<String> second = sut.getDescription();
        assertTrue(second.isPresent());
        assertEquals("x", second.get());
        // the accessor and the resource must not have been mutated
        assertTrue(valueSet.hasDescription());
        assertEquals("x", valueSet.getDescription());
    }

    /**
     * Live-view verification: the accessor delegates to the wrapped mutable resource, therefore a
     * description assigned <em>after</em> construction is still visible.
     */
    @Test
    void test_GetDescription_DescriptionBoundAfterConstructionIsVisible() {
        // given: an accessor around an initially empty resource
        final ValueSet valueSet = new ValueSet();
        final ValueSetAccessorR4 sut = accessorFor(valueSet);
        assertTrue(sut.getDescription().isEmpty(), "Initially no description may be present.");
        // when: the description is bound after the accessor has been constructed
        valueSet.setDescription("bound after construction");
        // then
        final Optional<String> actual = sut.getDescription();
        assertTrue(actual.isPresent());
        assertEquals("bound after construction", actual.get());
    }

    /**
     * No memoization: consecutive invocations reflect the current content of the underlying
     * resource instead of a cached first observation.
     */
    @Test
    void test_GetDescription_NoMemoizationReflectsCurrentContent() {
        // given
        final ValueSet valueSet = new ValueSet().setDescription("first");
        final ValueSetAccessorR4 sut = accessorFor(valueSet);
        // when / then: first read
        assertEquals(Optional.of("first"), sut.getDescription());
        // when: the content changes
        valueSet.setDescription("second");
        // then: the second read reflects the new content
        assertEquals(Optional.of("second"), sut.getDescription());
    }

    /**
     * Idempotence and absence of side effects: three consecutive reads neither change the
     * accessor nor mutate the wrapped resource.
     */
    @Test
    void test_GetDescription_IdempotentAndWithoutSideEffects() {
        // given
        final ValueSet valueSet = new ValueSet().setDescription("stable description");
        final ValueSetAccessorR4 sut = accessorFor(valueSet);
        // when: three calls in a row
        final Optional<String> firstCall = sut.getDescription();
        final Optional<String> secondCall = sut.getDescription();
        final Optional<String> thirdCall = sut.getDescription();
        // then
        assertEquals(Optional.of("stable description"), firstCall);
        assertEquals(Optional.of("stable description"), secondCall);
        assertEquals(Optional.of("stable description"), thirdCall);
        // the resource is untouched
        assertTrue(valueSet.hasDescription());
        assertEquals("stable description", valueSet.getDescription());
    }

    /**
     * Negative-path side-effect check: reading a missing description twice must not lazily create
     * or populate the description element of the underlying resource.
     */
    @Test
    void test_GetDescription_MissingDescriptionTwiceDoesNotCreateElement() {
        // given
        final ValueSet valueSet = new ValueSet();
        final ValueSetAccessorR4 sut = accessorFor(valueSet);
        // when
        final Optional<String> firstCall = sut.getDescription();
        final Optional<String> secondCall = sut.getDescription();
        // then
        assertTrue(firstCall.isEmpty());
        assertTrue(secondCall.isEmpty());
        assertFalse(valueSet.hasDescription(), "Reading must not create a description element.");
    }

    /**
     * Field isolation: the presence of other metadata elements (url, name, version) must not
     * influence the description lookup.
     */
    @Test
    void test_GetDescription_UnaffectedByOtherMetadataElements() {
        // given
        final ValueSet valueSet = new ValueSet().setUrl("http://example.org/fhir/ValueSet/lab").setName("Lab Values").setVersion("1.0.0");
        final ValueSetAccessorR4 sut = accessorFor(valueSet);
        // when
        final Optional<String> description = sut.getDescription();
        // then
        assertTrue(description.isEmpty(), "No description was set, therefore the Optional must be empty.");
        assertEquals(Optional.of("Lab Values"), sut.getName());
        assertEquals(Optional.of("http://example.org/fhir/ValueSet/lab"), sut.getUrl());
    }

    /**
     * Reverse isolation: a description-only resource yields a present {@link Optional} for
     * {@code getDescription()} while the sibling accessors stay empty.
     */
    @Test
    void test_GetDescription_DescriptionOnlyResource() {
        // given
        final ValueSet valueSet = new ValueSet().setDescription("Only a description is set");
        final ValueSetAccessorR4 sut = accessorFor(valueSet);
        // when
        final Optional<String> description = sut.getDescription();
        // then
        assertTrue(description.isPresent());
        assertEquals("Only a description is set", description.get());
        assertTrue(sut.getName().isEmpty());
        assertTrue(sut.getUrl().isEmpty());
    }

    /**
     * Call-order independence: invoking another accessor before {@code getDescription()} must not
     * affect its result.
     */
    @Test
    void test_GetDescription_CallOrderIndependence() {
        // given
        final ValueSet valueSet = new ValueSet().setDescription("With compose").setCompose(new ValueSet.ValueSetComposeComponent());
        final ValueSetAccessorR4 sut = accessorFor(valueSet);
        // when: another accessor is called first
        final Optional<IValueSetComposeComponentAccessor> compose = sut.getCompose();
        assertNotNull(compose);
        assertTrue(compose.isPresent(), "A compose component has been set and must be exposed.");
        // then: the description lookup afterwards is unaffected
        final Optional<String> description = sut.getDescription();
        assertNotNull(description);
        assertTrue(description.isPresent());
        assertEquals("With compose", description.get());
    }

    /**
     * Integration-style case: a description decoded from a serialized FHIR resource must be
     * exposed through the accessor.
     */
    @Test
    void test_GetDescription_FromParsedJsonResource() {
        // given
        final ValueSet valueSet = parseValueSet("{\"resourceType\":\"ValueSet\"," + "\"url\":\"http://example.org/VS\"," + "\"description\":\"Parsed description\"}");
        final ValueSetAccessorR4 sut = accessorFor(valueSet);
        // when
        final Optional<String> actual = sut.getDescription();
        // then
        assertTrue(actual.isPresent());
        assertEquals("Parsed description", actual.get());
    }

    /**
     * A deserialized resource lacking the {@code description} element must produce an empty
     * {@link Optional} (else branch).
     */
    @Test
    void test_GetDescription_FromParsedJsonResourceWithoutDescription() {
        // given
        final ValueSet valueSet = parseValueSet("{\"resourceType\":\"ValueSet\"," + "\"url\":\"http://example.org/VS\"}");
        final ValueSetAccessorR4 sut = accessorFor(valueSet);
        // when
        final Optional<String> actual = sut.getDescription();
        // then
        assertNotNull(actual);
        assertTrue(actual.isEmpty());
        assertFalse(valueSet.hasDescription());
    }

    /**
     * Serialized empty description: the parser stores an empty primitive which is reported as not
     * present, therefore an empty {@link Optional} is expected.
     */
    @Test
    void test_GetDescription_FromParsedJsonResourceWithEmptyDescription() {
        // given
        final ValueSet valueSet = parseValueSet("{\"resourceType\":\"ValueSet\"," + "\"url\":\"http://example.org/VS\"," + "\"description\":\"\"}");
        final ValueSetAccessorR4 sut = accessorFor(valueSet);
        // when
        final Optional<String> actual = sut.getDescription();
        // then
        assertNotNull(actual);
        assertTrue(actual.isEmpty());
    }

    /**
     * Copy/clone scenario: the accessor must read the description from a structurally identical
     * but distinct {@link ValueSet} instance.
     */
    @Test
    void test_GetDescription_FromCopiedValueSet() {
        // given
        final ValueSet original = new ValueSet().setDescription("Copied description");
        final ValueSet copy = original.copy();
        final ValueSetAccessorR4 sut = accessorFor(copy);
        // when
        final Optional<String> actual = sut.getDescription();
        // then
        assertTrue(actual.isPresent());
        assertEquals("Copied description", actual.get());
        // the source resource is untouched by the read operation
        assertEquals("Copied description", original.getDescription());
    }

    /**
     * Large-input boundary: a very long description (50 000 characters) must be returned
     * completely - without truncation and without any performance related failure.
     */
    @Test
    void test_GetDescription_VeryLongDescriptionIsReturnedCompletely() {
        // given: build a deterministic string of exactly 50 000 characters
        final int length = 50_000;
        final StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append((char) ('a' + (i % 26)));
        }
        final String longDescription = builder.toString();
        assertEquals(length, longDescription.length());
        final ValueSet valueSet = new ValueSet().setDescription(longDescription);
        final ValueSetAccessorR4 sut = accessorFor(valueSet);
        // when
        final Optional<String> actual = sut.getDescription();
        // then
        assertTrue(actual.isPresent());
        assertEquals(length, actual.get().length(), "The description must not be truncated.");
        assertEquals(longDescription, actual.get());
    }

    /**
     * Content preservation for special payloads: embedded line breaks/tabs, supplementary
     * (surrogate-pair) unicode characters and meaningful leading/trailing padding must all be
     * transported unchanged through the {@link Optional}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("contentPreservationScenarios")
    void test_GetDescription_ContentIsPreservedExactly(final String scenario, final String description) {
        // given
        final ValueSet valueSet = new ValueSet().setDescription(description);
        final ValueSetAccessorR4 sut = accessorFor(valueSet);
        // when
        final Optional<String> actual = sut.getDescription();
        // then
        assertTrue(actual.isPresent(), "Scenario '" + scenario + "' must yield a present Optional.");
        assertEquals(description, actual.get(), "Scenario '" + scenario + "' must be preserved verbatim.");
        assertEquals(description.length(), actual.get().length(), "No normalization may occur.");
    }
}
