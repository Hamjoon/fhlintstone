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
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class ElementDefinitionAccessorR4B_getPath_Test {

    /**
     * Shared dependency of the target class (accessor cache / accessor factory).
     */
    private static IAccessorCache cache;

    /**
     * The wrapped (dependent) object handed over to the target class.
     */
    private ElementDefinition wrapped;

    /**
     * The test subject.
     */
    private ElementDefinitionAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a collaborator that must not be touched by getPath(),
        // therefore a plain mock is sufficient here.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        wrapped = mock(ElementDefinition.class);
        accessor = new ElementDefinitionAccessorR4B(cache, wrapped);
        assertNotNull(accessor, "The accessor under test must have been created.");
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
     * Builds a fresh test subject around a <em>real</em> {@link ElementDefinition} instance.
     *
     * @param elementDefinition the model object the accessor shall delegate to
     * @return the accessor under test
     */
    private ElementDefinitionAccessorR4B accessorFor(final ElementDefinition elementDefinition) {
        wrapped = elementDefinition;
        accessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        assertNotNull(accessor, "The accessor under test must have been created.");
        return accessor;
    }

    /**
     * Small helper to build long path values without depending on {@code String#repeat}.
     */
    private static String repeat(final char character, final int count) {
        final StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(character);
        }
        return builder.toString();
    }

    /**
     * Present branch ({@code hasPath() == true}): the wrapped value must be returned verbatim
     * inside a present {@link Optional}.
     */
    static Stream<Arguments> presentPathCases() {
        return Stream.of(Arguments.of("simple relative path", new ElementDefinition().setPath("Patient.name"), "Patient.name"), Arguments.of("deeply nested FHIRPath-like value", new ElementDefinition().setPath("Bundle.entry.resource.ofType(Patient).telecom"), "Bundle.entry.resource.ofType(Patient).telecom"), Arguments.of("path assigned through a FHIRPrimitive wrapper", new ElementDefinition().setPath("Observation.value[x]"), "Observation.value[x]"), Arguments.of("non-ASCII / unicode path", new ElementDefinition().setPath("Praktiker.name.gr\u00f6\u00dfe"), "Praktiker.name.gr\u00f6\u00dfe"));
    }

    /**
     * Absent branch ({@code hasPath() == false}): an empty {@link Optional} must be returned –
     * never {@code null} and never an exception.
     */
    static Stream<Arguments> absentPathCases() {
        return Stream.of(Arguments.of("freshly created ElementDefinition", new ElementDefinition()), Arguments.of("path explicitly set to null", new ElementDefinition().setPath((String) null)), Arguments.of("empty FHIRPrimitive wrapper", new ElementDefinition().setPath("")), Arguments.of("empty string path", new ElementDefinition().setPath("")), Arguments.of("whitespace-only path is treated as absent", new ElementDefinition().setPath(" ")), Arguments.of("tab-only path is treated as absent", new ElementDefinition().setPath("\t")), Arguments.of("path cleared after having been set", new ElementDefinition().setPath("Patient.name").setPath((String) null)));
    }

    static Stream<Arguments> repeatedInvocationCases() {
        return Stream.of(Arguments.of("path present", new ElementDefinition().setPath("Questionnaire.item.answerOption.value[x]"), Optional.of("Questionnaire.item.answerOption.value[x]")), Arguments.of("path never set", new ElementDefinition(), Optional.<String>empty()));
    }

    static Stream<Arguments> specialValueCases() {
        final String fhirPathExpression = "Patient.telecom.where(system='email').value";
        final String withLineBreak = "Patient.name\n.given";
        final String withSurroundingWhitespace = "  Patient.birthDate  ";
        final String veryLongPath = "Patient." + repeat('x', 10000);
        return Stream.of(Arguments.of("FHIRPath expression with quotes, parentheses and dots", new ElementDefinition().setPath(fhirPathExpression), fhirPathExpression), Arguments.of("leading dot", new ElementDefinition().setPath(".name"), ".name"), Arguments.of("only punctuation characters", new ElementDefinition().setPath("..."), "..."), Arguments.of("embedded line break", new ElementDefinition().setPath(withLineBreak), withLineBreak), Arguments.of("surrounding whitespace", new ElementDefinition().setPath(withSurroundingWhitespace), withSurroundingWhitespace), Arguments.of("minimum length (single character)", new ElementDefinition().setPath("a"), "a"), Arguments.of("numeric looking value", new ElementDefinition().setPath("0"), "0"), Arguments.of("very long value", new ElementDefinition().setPath(veryLongPath), veryLongPath));
    }

    static Stream<Arguments> primitiveWrapperCases() {
        return Stream.of(Arguments.of("wrapper with empty value", new ElementDefinition().setPath(""), Optional.<String>empty()), Arguments.of("wrapper with tab character is treated as absent", new ElementDefinition().setPath("\t"), Optional.<String>empty()), Arguments.of("wrapper with a normal value", new ElementDefinition().setPath("Patient.name"), Optional.of("Patient.name")));
    }

    @Test
    void test_GetPath_WithoutValue() {
        // given
        when(wrapped.hasPath()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getPath();
        // then
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetPath_WithValue() {
        // given
        when(wrapped.hasPath()).thenReturn(true);
        when(wrapped.getPath()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> result = accessor.getPath();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("Lorem ipsum");
        assertThat(result).contains("Lorem ipsum");
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetPath_WithEmptyString() {
        // given
        when(wrapped.hasPath()).thenReturn(true);
        when(wrapped.getPath()).thenReturn("");
        // when
        final Optional<String> result = accessor.getPath();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains("");
    }

    @Test
    void test_GetPath_IsIdempotent() {
        // given
        when(wrapped.hasPath()).thenReturn(true);
        when(wrapped.getPath()).thenReturn("Patient.name");
        // when
        final Optional<String> first = accessor.getPath();
        final Optional<String> second = accessor.getPath();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(second).contains("Patient.name");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("presentPathCases")
    void test_GetPath_WhenPathIsPresent_ReturnsPresentOptional(final String scenario, final ElementDefinition elementDefinition, final String expectedPath) {
        // given
        final ElementDefinitionAccessorR4B subject = accessorFor(elementDefinition);
        // when
        final Optional<String> result = subject.getPath();
        // then
        assertThat(result).as("scenario '%s'", scenario).isNotNull().isPresent().contains(expectedPath);
        assertThat(result.get()).hasSize(expectedPath.length());
        verifyNoInteractions(cache);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("absentPathCases")
    void test_GetPath_WhenPathIsAbsent_ReturnsEmptyOptional(final String scenario, final ElementDefinition elementDefinition) {
        // given
        final ElementDefinitionAccessorR4B subject = accessorFor(elementDefinition);
        // when
        final Optional<String> result = subject.getPath();
        // then
        assertThat(result).as("scenario '%s'", scenario).isNotNull().isEmpty();
        assertThat(result.isPresent()).isFalse();
        verifyNoInteractions(cache);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("repeatedInvocationCases")
    void test_GetPath_OnRepeatedInvocation_ReturnsConsistentResult(final String scenario, final ElementDefinition elementDefinition, final Optional<String> expected) {
        // given
        final ElementDefinitionAccessorR4B subject = accessorFor(elementDefinition);
        // when
        final Optional<String> first = subject.getPath();
        final Optional<String> second = subject.getPath();
        // then
        assertThat(first).as("first call ('%s')", scenario).isEqualTo(expected);
        assertThat(second).as("second call ('%s')", scenario).isEqualTo(expected);
        assertThat(first).isEqualTo(second);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("specialValueCases")
    void test_GetPath_WithSpecialCharactersOrBoundaryLengths_ReturnsValueVerbatim(final String scenario, final ElementDefinition elementDefinition, final String expectedPath) {
        // given
        final ElementDefinitionAccessorR4B subject = accessorFor(elementDefinition);
        // when
        final Optional<String> result = subject.getPath();
        // then
        assertThat(result).as("scenario '%s'", scenario).isPresent();
        assertThat(result.get()).isEqualTo(expectedPath);
        // no trimming / escaping / normalisation must happen
        assertThat(result.get()).hasSize(expectedPath.length());
    }

    @Test
    void test_GetPath_WithVeryLongPathValue_ReturnsFullValueWithoutTruncation() {
        // given
        final String path = "Patient." + repeat('x', 10000);
        final ElementDefinitionAccessorR4B subject = accessorFor(new ElementDefinition().setPath(path));
        // when
        final Optional<String> result = subject.getPath();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).hasSize(path.length()).isEqualTo(path);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("primitiveWrapperCases")
    void test_GetPath_WithFHIRPrimitiveWrapper_BehavesAccordingToPrimitiveValue(final String scenario, final ElementDefinition elementDefinition, final Optional<String> expected) {
        // given
        final ElementDefinitionAccessorR4B subject = accessorFor(elementDefinition);
        // when
        final Optional<String> result = subject.getPath();
        // then
        assertThat(result).as("scenario '%s'", scenario).isEqualTo(expected);
    }

    @Test
    void test_GetPath_WhenPrimitiveValueIsClearedAfterwards_ReturnsEmptyOptional() {
        // given – the path is set and then cleared again, i.e. the *current* state of the model
        final ElementDefinition elementDefinition = new ElementDefinition().setPath("Patient.name");
        elementDefinition.setPath((String) null);
        final ElementDefinitionAccessorR4B subject = accessorFor(elementDefinition);
        // when
        final Optional<String> result = subject.getPath();
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetPath_AfterPathValueChanged_ReturnsNewValueInsteadOfStaleOne() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition().setPath("Observation.status");
        final ElementDefinitionAccessorR4B subject = accessorFor(elementDefinition);
        // when
        final Optional<String> beforeChange = subject.getPath();
        elementDefinition.setPath("Observation.code");
        final Optional<String> afterChange = subject.getPath();
        // then – the live model state is read on every invocation
        assertThat(beforeChange).contains("Observation.status");
        assertThat(afterChange).contains("Observation.code");
    }

    @Test
    void test_GetPath_AfterClearingPath_TransitionsFromPresentToEmpty() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition().setPath("Patient.active");
        final ElementDefinitionAccessorR4B subject = accessorFor(elementDefinition);
        // when
        final Optional<String> beforeClearing = subject.getPath();
        elementDefinition.setPath((String) null);
        final Optional<String> afterClearing = subject.getPath();
        // then
        assertThat(beforeClearing).contains("Patient.active");
        assertThat(afterClearing).isEmpty();
    }

    @Test
    void test_GetPath_AfterSettingPathOnPreviouslyEmptyElement_TransitionsFromEmptyToPresent() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        final ElementDefinitionAccessorR4B subject = accessorFor(elementDefinition);
        // when
        final Optional<String> beforeSetting = subject.getPath();
        elementDefinition.setPath("Patient.id");
        final Optional<String> afterSetting = subject.getPath();
        // then – an empty result is not cached
        assertThat(beforeSetting).isEmpty();
        assertThat(afterSetting).contains("Patient.id");
    }

    @Test
    void test_GetPath_WithElementDefinitionCreatedViaCopyConstructor() {
        // given
        final ElementDefinition source = new ElementDefinition().setPath("Patient.name.family");
        final ElementDefinition copy = new ElementDefinition();
        copy.copyValues(source);
        // when
        final Optional<String> result = accessorFor(copy).getPath();
        // then – no dependency on the identity of the original instance
        assertThat(result).contains("Patient.name.family");
    }

    @Test
    void test_GetPath_WithValuesCopiedIntoEmptyElementDefinition() {
        // given
        final ElementDefinition source = new ElementDefinition().setPath("Observation.value[x]");
        final ElementDefinition target = new ElementDefinition();
        target.copyValues(source);
        // when
        final Optional<String> result = accessorFor(target).getPath();
        // then
        assertThat(result).contains("Observation.value[x]");
    }

    @Test
    void test_GetPath_WithPathlessSourceCopiedOntoPopulatedTarget_ReturnsEmpty() {
        // given
        final ElementDefinition source = new ElementDefinition();
        final ElementDefinition target = new ElementDefinition().setPath("Questionnaire.item.text");
        target.copyValues(source);
        // when
        final Optional<String> result = accessorFor(target).getPath();
        // then – the post-copy state (path removed) is reflected
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetPath_WithParsedStyleSnapshotElementCarryingAPath() {
        // given – equivalent to the snapshot element {"id":"Patient.active","path":"Patient.active",...}
        final ElementDefinition parsedElement = new ElementDefinition();
        parsedElement.setId("Patient.active");
        parsedElement.setPath("Patient.active");
        parsedElement.setMin(0);
        parsedElement.setMax("1");
        // when
        final Optional<String> result = accessorFor(parsedElement).getPath();
        // then
        assertThat(result).contains("Patient.active");
    }

    @Test
    void test_GetPath_WithParsedStyleSnapshotElementWithoutPath() {
        // given – equivalent to a parsed element that omits the "path" property completely
        final ElementDefinition parsedElement = new ElementDefinition();
        parsedElement.setId("Patient");
        parsedElement.setMin(0);
        parsedElement.setMax("*");
        // when
        final Optional<String> result = accessorFor(parsedElement).getPath();
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetPath_NeverReturnsNull() {
        // given
        final ElementDefinitionAccessorR4B withPath = accessorFor(new ElementDefinition().setPath("Patient.deceased"));
        final ElementDefinitionAccessorR4B withoutPath = accessorFor(new ElementDefinition());
        // when
        final Optional<String> presentResult = withPath.getPath();
        final Optional<String> emptyResult = withoutPath.getPath();
        // then – callers may chain without a null check
        assertThat(presentResult).isNotNull().isPresent().contains("Patient.deceased");
        assertThat(emptyResult).isNotNull().isEmpty();
    }

    @Test
    void test_GetPath_ReturnsEqualButDistinctOptionalInstances() {
        // given
        final ElementDefinitionAccessorR4B subject = accessorFor(new ElementDefinition().setPath("CarePlan.activity.detail.status"));
        // when
        final Optional<String> first = subject.getPath();
        final Optional<String> second = subject.getPath();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).isNotSameAs(second);
    }

    @Test
    void test_GetPath_WithPopulatedSiblingPropertiesButNoPath_ReturnsEmpty() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient-active");
        elementDefinition.setShort("Administrative Gender");
        elementDefinition.setDefinition("http://hl7.org/fhir/StructureDefinition/Patient#active");
        // when
        final Optional<String> result = accessorFor(elementDefinition).getPath();
        // then – only the path primitive matters
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetPath_WithPathAndAdditionalPopulatedProperties_ReturnsPath() {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.gender");
        elementDefinition.setMin(0);
        elementDefinition.setMax("1");
        elementDefinition.setId("Patient-gender");
        // when
        final Optional<String> result = accessorFor(elementDefinition).getPath();
        // then
        assertThat(result).contains("Patient.gender");
    }

    @Test
    void test_GetPath_WithNullElementDefinition_FailsFastWithNullPointerException() {
        // given / when / then – no silent Optional.empty() fallback, no null return
        assertThatThrownBy(() -> new ElementDefinitionAccessorR4B(cache, null).getPath()).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_GetPath_WhenHasPathThrowsIllegalStateException_PropagatesUnmodified() {
        // given
        final IllegalStateException failure = new IllegalStateException("corrupt path primitive");
        when(wrapped.hasPath()).thenThrow(failure);
        // when / then – the exception is neither swallowed nor wrapped
        assertThatThrownBy(() -> accessor.getPath()).isSameAs(failure).isInstanceOf(IllegalStateException.class).hasMessage("corrupt path primitive");
    }

    @Test
    void test_GetPath_WhenHasPathThrowsNullPointerException_PropagatesOriginalCause() {
        // given
        final NullPointerException failure = new NullPointerException();
        when(wrapped.hasPath()).thenThrow(failure);
        // when / then
        assertThatThrownBy(() -> accessor.getPath()).isSameAs(failure).isInstanceOf(NullPointerException.class);
        verify(wrapped).hasPath();
    }

    @Test
    void test_GetPath_WhenHasPathThrowsAssertionError_PropagatesError() {
        // given – Errors must not be absorbed by a broad catch block
        final AssertionError failure = new AssertionError("model invariant violated");
        when(wrapped.hasPath()).thenThrow(failure);
        // when / then
        assertThatThrownBy(() -> accessor.getPath()).isSameAs(failure).isInstanceOf(AssertionError.class);
    }

    @Test
    void test_GetPath_WhenHasPathReportsPresenceButValueIsNull_ThrowsNullPointerException() {
        // given – inconsistent model: hasPath() == true but getPath() == null
        when(wrapped.hasPath()).thenReturn(true);
        when(wrapped.getPath()).thenReturn(null);
        // when / then – Optional.of(...) rejects null; no tolerant Optional.empty() behaviour
        assertThatThrownBy(() -> accessor.getPath()).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_GetPath_WhenHasPathReportsPresenceWithEmptyString_ReturnsPresentOptional() {
        // given – the accessor trusts hasPath() exclusively
        when(wrapped.hasPath()).thenReturn(true);
        when(wrapped.getPath()).thenReturn("");
        // when
        final Optional<String> result = accessor.getPath();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("");
    }

    @Test
    void test_GetPath_WhenHasPathReportsAbsence_DoesNotReadTheValueAtAll() {
        // given
        when(wrapped.hasPath()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getPath();
        // then – the else branch never calls getPath()
        assertThat(result).isEmpty();
        verify(wrapped, never()).getPath();
    }

    @Test
    void test_GetPath_AfterTransientFailure_SubsequentCallSucceeds() {
        // given – the first delegation fails, the second one succeeds
        when(wrapped.hasPath()).thenThrow(new RuntimeException("transient")).thenReturn(true);
        when(wrapped.getPath()).thenReturn("Observation.code");
        // when / then – the first invocation propagates the failure ...
        assertThatThrownBy(() -> accessor.getPath()).isInstanceOf(RuntimeException.class).hasMessage("transient");
        // ... while a subsequent invocation succeeds, i.e. no failure state is memoised
        final Optional<String> result = accessor.getPath();
        assertThat(result).contains("Observation.code");
    }

    @Test
    void test_GetPath_WithIndependentElementDefinitionCarryingAPath() {
        // given – a completely independent model instance, unrelated to any other object
        final ElementDefinition elementDefinition = new ElementDefinition().setPath("Patient.name.family");
        // when
        final Optional<String> result = accessorFor(elementDefinition).getPath();
        // then – no dependency on the identity of any other instance
        assertThat(result).contains("Patient.name.family");
    }

    @Test
    void test_GetPath_WithElementDefinitionWhoseValuesWereCopiedFromAnotherInstance() {
        // given
        final ElementDefinition source = new ElementDefinition().setPath("Observation.value[x]");
        final ElementDefinition target = new ElementDefinition();
        target.copyValues(source);
        // when
        final Optional<String> result = accessorFor(target).getPath();
        // then – the accessor mirrors the *current* state of the wrapped model,
        // independent of how that state came to be (here: via copyValues(...))
        assertThat(result.isPresent()).isEqualTo(target.hasPath());
        result.ifPresent(path -> assertThat(path).isEqualTo(target.getPath()));
    }

    @Test
    void test_GetPath_WithPopulatedTargetAndPathlessSource_ReturnsCurrentModelState() {
        // given
        final ElementDefinition source = new ElementDefinition();
        final ElementDefinition target = new ElementDefinition().setPath("Questionnaire.item.text");
        target.copyValues(source);
        // when
        final Optional<String> result = accessorFor(target).getPath();
        // then – whatever the post-copy state of the model is, the accessor reflects it faithfully
        assertThat(result.isPresent()).isEqualTo(target.hasPath());
        result.ifPresent(path -> assertThat(path).isEqualTo(target.getPath()));
    }
}
