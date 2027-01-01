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
package de.fhlintstone.generator.valueset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.FilterOperator;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.generator.GeneratorException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class FilterCalculator_getMatchingConcepts_Test {

    /**
     * Url of the value set that is used inside all tests.
     */
    private static final String VALUE_SET_URL = "my-value-set";

    /**
     * Name of the property that is filtered on.
     */
    private static final String FILTER_PROPERTY = "my-wanted-property";

    /**
     * Value that is used for the filter comparison.
     */
    private static final String FILTER_VALUE = "my-wanted-value";

    /*
     * Dependencies / collaborators of the focal method
     */
    @Mock
    private IConceptSetFilterComponentAccessor filterAccessor;

    @Mock
    private ICodeSystemAccessor codeSystemAccessor;

    /*
     * The object under test (has a no arg constructor only)
     */
    private FilterCalculator filterCalculator;

    /**
     * Setup that is executed before every single test:
     * creates a fresh instance of the class under test and provides the given phase
     * (filter accessor + code system accessor) for the focal method call.
     */
    @BeforeEach
    void setupBeforeEach() {
        this.filterCalculator = new FilterCalculator();
        // GIVEN: a default (lenient) behaviour of the mocked collaborators
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.EQUAL));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of(FILTER_PROPERTY));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of(FILTER_VALUE));
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(mockConceptDefinitionComponent("concept-default", ImmutableList.of(), ImmutableList.of())));
    }

    /**
     * Cleanup after every single test: drop all stubbings of the mocks so that no
     * state leaks into the next test case.
     */
    @AfterEach
    void teardownAfterEach() {
        reset(this.filterAccessor, this.codeSystemAccessor);
        this.filterCalculator = null;
    }

    /**
     * Cleanup after all tests have been executed.
     */
    @AfterAll
    static void teardownAfterAll() {
        Mockito.framework().clearInlineMocks();
    }

    /*
     *   HELPER METHODS FOR THE GIVEN PHASE
     */
    private IConceptDefinitionComponentAccessor mockConceptDefinitionComponent(String code, ImmutableList<IConceptDefinitionComponentAccessor> children, ImmutableList<IConceptPropertyComponentAccessor> properties) {
        final var conceptDefinitionComponent = mock(IConceptDefinitionComponentAccessor.class);
        when(conceptDefinitionComponent.getCode()).thenReturn(Optional.of(code));
        when(conceptDefinitionComponent.getChildConcept()).thenReturn(children);
        when(conceptDefinitionComponent.getProperty()).thenReturn(properties);
        return conceptDefinitionComponent;
    }

    private IConceptPropertyComponentAccessor mockConceptPropertyComponent(String code, String value) {
        final var stringifiedValue = mock(StringifiedValue.class);
        when(stringifiedValue.getValue()).thenReturn(value);
        final var valueType = mock(IPrimitiveTypeAccessor.class);
        when(valueType.isType(PrimitiveDatatype.STRING)).thenReturn(true);
        when(valueType.isType(PrimitiveDatatype.INTEGER)).thenReturn(false);
        when(valueType.getStringifiedValue()).thenReturn(Optional.of(stringifiedValue));
        final var conceptPropertyComponent = mock(IConceptPropertyComponentAccessor.class);
        when(conceptPropertyComponent.getCode()).thenReturn(Optional.of(code));
        when(conceptPropertyComponent.getValue()).thenReturn(Optional.of(valueType));
        return conceptPropertyComponent;
    }

    /**
     * Provides all invalid filter combinations that must be rejected by the validation
     * block of the focal method.
     */
    static Stream<Arguments> invalidFilterProvider() {
        return Stream.of(Arguments.of("missing operator", Optional.empty(), Optional.of("#concept"), Optional.of("code-1"), "http://example.org/fhir/ValueSet/test-vs"), Arguments.of("missing property", Optional.of(FilterOperator.EQUAL), Optional.empty(), Optional.of("code-1"), "http://example.org/fhir/ValueSet/test-vs"), Arguments.of("missing value", Optional.of(FilterOperator.ISA), Optional.of("#concept"), Optional.empty(), "http://example.org/fhir/ValueSet/test-vs"), Arguments.of("all parts missing", Optional.empty(), Optional.empty(), Optional.empty(), "http://example.org/fhir/ValueSet/all-empty"));
    }

    /**
     * Convenience helper that creates a concept without any properties.
     */
    private IConceptDefinitionComponentAccessor mockConcept(String code, ImmutableList<IConceptDefinitionComponentAccessor> children) {
        return mockConceptDefinitionComponent(code, children, ImmutableList.of());
    }

    /**
     * Extracts all (optional) codes of the given concepts for readable assertions.
     */
    private List<String> codesOf(ImmutableList<IConceptDefinitionComponentAccessor> concepts) {
        return concepts.stream().map(concept -> concept.getCode().orElse("<no-code>")).toList();
    }

    /**
     * Test the equal filter for a matching property value of type string.
     * Should return all concepts that contain a matching property code and value.
     */
    @Test
    void test_GetMatchingConcepts_EqualFilter_ReturnsMatchingConcepts() throws GeneratorException {
        // GIVEN
        final var wantedProperty = mockConceptPropertyComponent(FILTER_PROPERTY, FILTER_VALUE);
        final var unrelatedProperty1 = mockConceptPropertyComponent(FILTER_PROPERTY, "unrelated");
        final var unrelatedProperty2 = mockConceptPropertyComponent("unrelated", "unrelated");
        final var concept1 = mockConceptDefinitionComponent("concept-1", ImmutableList.of(), ImmutableList.of(wantedProperty));
        final var concept2 = mockConceptDefinitionComponent("concept-2", ImmutableList.of(), ImmutableList.of(unrelatedProperty1));
        final var concept3 = mockConceptDefinitionComponent("concept-3", ImmutableList.of(), ImmutableList.of(unrelatedProperty2));
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept1, concept2, concept3));
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor);
        // THEN
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getCode()).contains("concept-1");
    }

    /**
     * Test the exists filter with a valid boolean value.
     */
    @Test
    void test_GetMatchingConcepts_ExistsFilter_ReturnsMatchingConcepts() throws GeneratorException {
        // GIVEN
        final var wantedProperty = mockConceptPropertyComponent(FILTER_PROPERTY, "true");
        final var concept1 = mockConceptDefinitionComponent("concept-1", ImmutableList.of(), ImmutableList.of(wantedProperty));
        final var concept2 = mockConceptDefinitionComponent("concept-2", ImmutableList.of(), ImmutableList.of());
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept1, concept2));
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.EXISTS));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of(FILTER_PROPERTY));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("true"));
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor);
        // THEN
        assertThat(result).isNotNull();
        assertThat(result).extracting(IConceptDefinitionComponentAccessor::getCode).containsExactly(Optional.of("concept-1"));
    }

    /**
     * A filter without a defined operator must lead to a {@link GeneratorException}.
     */
    @Test
    void test_GetMatchingConcepts_MissingOperator_ThrowsGeneratorException() {
        // GIVEN
        when(this.filterAccessor.getOp()).thenReturn(Optional.empty());
        // WHEN / THEN
        assertThatThrownBy(() -> this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor)).isInstanceOf(GeneratorException.class);
    }

    /**
     * A filter without a defined property must lead to a {@link GeneratorException}.
     */
    @Test
    void test_GetMatchingConcepts_MissingProperty_ThrowsGeneratorException() {
        // GIVEN
        when(this.filterAccessor.getProperty()).thenReturn(Optional.empty());
        // WHEN / THEN
        assertThatThrownBy(() -> this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor)).isInstanceOf(GeneratorException.class);
    }

    /**
     * A filter without a value must lead to a {@link GeneratorException}.
     */
    @Test
    void test_GetMatchingConcepts_MissingValue_ThrowsGeneratorException() {
        // GIVEN
        when(this.filterAccessor.getValue()).thenReturn(Optional.empty());
        // WHEN / THEN
        assertThatThrownBy(() -> this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor)).isInstanceOf(GeneratorException.class);
    }

    /**
     * An invalid value for the exists filter must lead to a {@link GeneratorException}.
     */
    @Test
    void test_GetMatchingConcepts_InvalidExistsValue_ThrowsGeneratorException() {
        // GIVEN
        final var concept1 = mockConceptDefinitionComponent("concept-1", ImmutableList.of(), ImmutableList.of(mockConceptPropertyComponent(FILTER_PROPERTY, "true")));
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept1));
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.EXISTS));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of(FILTER_PROPERTY));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("invalid"));
        // WHEN / THEN
        assertThatThrownBy(() -> this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor)).isInstanceOf(GeneratorException.class);
    }

    /**
     * Covers the switch case {@link FilterOperator#ISA}: all concepts that are
     * subtypes of the given parent concept must be returned, unrelated concepts not.
     */
    @Test
    void test_GetMatchingConcepts_IsAFilter_ReturnsSubTypes() throws GeneratorException {
        // GIVEN: parent-code -> child -> grand-child, plus an unrelated concept
        final var grandChild = mockConcept("grand-child", ImmutableList.of());
        final var child = mockConcept("child", ImmutableList.of(grandChild));
        final var parent = mockConcept("parent-code", ImmutableList.of(child));
        final var unrelated = mockConcept("unrelated-code", ImmutableList.of());
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(parent, unrelated));
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.ISA));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("#concept<parent-code"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("parent-code"));
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor);
        // THEN
        assertThat(result).isNotNull();
        assertThat(codesOf(result)).contains("child");
        assertThat(codesOf(result)).doesNotContain("unrelated-code");
    }

    /**
     * Covers the switch case {@link FilterOperator#DESCENDENTOF}: all descendants of the
     * given parent concept (excluding the parent itself) must be returned.
     */
    @Test
    void test_GetMatchingConcepts_DescendentOfFilter_ReturnsDescendantsWithoutParent() throws GeneratorException {
        // GIVEN
        final var grandChild = mockConcept("grand-child", ImmutableList.of());
        final var child = mockConcept("child", ImmutableList.of(grandChild));
        final var parent = mockConcept("parent-code", ImmutableList.of(child));
        final var unrelated = mockConcept("unrelated-code", ImmutableList.of());
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(parent, unrelated));
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.DESCENDENTOF));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("#concept<parent-code"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("parent-code"));
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor);
        // THEN
        assertThat(result).isNotNull();
        assertThat(codesOf(result)).contains("child");
        assertThat(codesOf(result)).doesNotContain("parent-code");
        assertThat(codesOf(result)).doesNotContain("unrelated-code");
    }

    /**
     * Covers the switch case {@link FilterOperator#ISNOTA}: concepts that are not a
     * sub-type of the given parent must be returned.
     */
    @Test
    void test_GetMatchingConcepts_IsNotAFilter_ReturnsConceptsOutsideOfHierarchy() throws GeneratorException {
        // GIVEN
        final var childOfOtherParent = mockConcept("child-of-other-parent", ImmutableList.of());
        final var otherParent = mockConcept("other-parent-code", ImmutableList.of(childOfOtherParent));
        final var unrelated = mockConcept("unrelated-code", ImmutableList.of());
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(otherParent, unrelated));
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.ISNOTA));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("#concept<other-parent-code"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("other-parent-code"));
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor);
        // THEN
        assertThat(result).isNotNull();
        assertThat(codesOf(result)).contains("unrelated-code");
        assertThat(codesOf(result)).doesNotContain("child-of-other-parent");
    }

    /**
     * Covers the switch case {@link FilterOperator#REGEX} with a syntactically valid pattern.
     */
    @Test
    void test_GetMatchingConcepts_RegexFilter_ReturnsMatchingCodes() throws GeneratorException {
        // GIVEN
        final var matching = mockConcept("ABC#01", ImmutableList.of());
        final var notMatching = mockConcept("XYZ#02", ImmutableList.of());
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(matching, notMatching));
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.REGEX));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("$this"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("AB.*#01"));
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor);
        // THEN
        assertThat(result).isNotNull();
        assertThat(codesOf(result)).contains("ABC#01");
        assertThat(codesOf(result)).doesNotContain("XYZ#02");
    }

    /**
     * Covers the switch case {@link FilterOperator#IN}: the filter value is a space
     * separated list of codes.
     */
    @Test
    void test_GetMatchingConcepts_InFilter_ReturnsListedCodes() throws GeneratorException {
        // GIVEN
        final var concept1 = mockConcept("code-1", ImmutableList.of());
        final var concept2 = mockConcept("code-2", ImmutableList.of());
        final var concept3 = mockConcept("code-3", ImmutableList.of());
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept1, concept2, concept3));
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.IN));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("$this"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("code-1 code-3"));
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor);
        // THEN
        assertThat(result).isNotNull();
        assertThat(codesOf(result)).contains("code-1", "code-3");
        assertThat(codesOf(result)).doesNotContain("code-2");
    }

    /**
     * Covers the switch case {@link FilterOperator#NOTIN}: all codes that are not part
     * of the given list must be returned.
     */
    @Test
    void test_GetMatchingConcepts_NotInFilter_ReturnsAllOtherCodes() throws GeneratorException {
        // GIVEN
        final var concept1 = mockConcept("code-1", ImmutableList.of());
        final var concept2 = mockConcept("code-2", ImmutableList.of());
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept1, concept2));
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.NOTIN));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("$this"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("code-1"));
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor);
        // THEN
        assertThat(result).isNotNull();
        assertThat(codesOf(result)).contains("code-2");
        assertThat(codesOf(result)).doesNotContain("code-1");
    }

    /**
     * Covers the switch case {@link FilterOperator#GENERALIZES}: the more specific
     * (child) concepts of the given code must be returned.
     */
    @Test
    void test_GetMatchingConcepts_GeneralizesFilter_ReturnsMoreSpecificConcepts() throws GeneratorException {
        // GIVEN
        final var child = mockConcept("child-code", ImmutableList.of());
        final var parent = mockConcept("parent-code", ImmutableList.of(child));
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(parent));
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.GENERALIZES));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("#concept<parent-code"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("parent-code"));
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor);
        // THEN
        assertThat(result).isNotNull();
        assertThat(codesOf(result)).contains("child-code");
    }

    /**
     * Covers the switch case {@link FilterOperator#CHILDOF}: only the direct children of
     * the given code must be returned (no deeper descendants).
     */
    @Test
    void test_GetMatchingConcepts_ChildOfFilter_ReturnsOnlyDirectChildren() throws GeneratorException {
        // GIVEN
        final var grandChild = mockConcept("grand-child", ImmutableList.of());
        final var directChild = mockConcept("direct-child", ImmutableList.of(grandChild));
        final var parent = mockConcept("parent-code", ImmutableList.of(directChild));
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(parent));
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.CHILDOF));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("#concept<parent-code"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("parent-code"));
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor);
        // THEN
        assertThat(result).isNotNull();
        assertThat(codesOf(result)).contains("direct-child");
        assertThat(codesOf(result)).doesNotContain("grand-child");
    }

    /**
     * Covers the switch case {@link FilterOperator#DESCENDENTLEAF}: only descendant
     * concepts without any child concept must be returned.
     */
    @Test
    void test_GetMatchingConcepts_DescendentLeafFilter_ReturnsOnlyLeafConcepts() throws GeneratorException {
        // GIVEN
        final var leaf = mockConcept("leaf", ImmutableList.of());
        final var deeperLeaf = mockConcept("deeper-leaf", ImmutableList.of());
        final var intermediate = mockConcept("intermediate", ImmutableList.of(deeperLeaf));
        final var parent = mockConcept("parent-code", ImmutableList.of(leaf, intermediate));
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(parent));
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.DESCENDENTLEAF));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("#concept<parent-code"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("parent-code"));
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor);
        // THEN
        assertThat(result).isNotNull();
        assertThat(codesOf(result)).contains("leaf");
        assertThat(codesOf(result)).doesNotContain("intermediate");
    }

    /**
     * A concept only filter (is-a family) must reject a filter property that does not
     * address a concept - the underlying calculator raises a {@link GeneratorException}
     * which has to be propagated by the focal method.
     */
    @Test
    void test_GetMatchingConcepts_ConceptOnlyFilterWithNonConceptProperty_ThrowsGeneratorException() {
        // GIVEN
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.ISA));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("$this"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("parent-code"));
        // WHEN / THEN
        assertThatThrownBy(() -> this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor)).isInstanceOf(GeneratorException.class);
    }

    /**
     * All combinations of missing filter parts (operator / property / value) must be
     * rejected by the validation block of the focal method. Additionally the code system
     * must never be accessed, because the exception is thrown before the concept
     * hierarchy is flattened.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidFilterProvider")
    void test_GetMatchingConcepts_InvalidFilterCombinations_ThrowGeneratorException(String scenario, Optional<FilterOperator> operator, Optional<String> property, Optional<String> value, String valueSetUrl) {
        // GIVEN: a completely unused code system accessor to prove that it is never touched
        final ICodeSystemAccessor unusedCodeSystemAccessor = mock(ICodeSystemAccessor.class);
        when(this.filterAccessor.getOp()).thenReturn(operator);
        when(this.filterAccessor.getProperty()).thenReturn(property);
        when(this.filterAccessor.getValue()).thenReturn(value);
        // WHEN / THEN
        assertThatThrownBy(() -> this.filterCalculator.getMatchingConcepts(valueSetUrl, this.filterAccessor, unusedCodeSystemAccessor)).isInstanceOf(GeneratorException.class).hasMessageContaining("is invalid").hasMessageContaining(valueSetUrl);
        // ... and no concept flattening / filtering has been performed
        Mockito.verifyNoInteractions(unusedCodeSystemAccessor);
    }

    /**
     * Boundary case: a {@code null} value set url is only used for error messages, therefore
     * it must not trigger the "invalid filter" validation. The dispatched calculator is
     * invoked normally.
     */
    @Test
    void test_GetMatchingConcepts_NullValueSetUrl_DoesNotTriggerValidationException() {
        // GIVEN
        final var concept = mockConcept("abc", ImmutableList.of());
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept));
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.REGEX));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("$this"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("[a-z]+"));
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = Assertions.assertDoesNotThrow(() -> this.filterCalculator.getMatchingConcepts(null, this.filterAccessor, this.codeSystemAccessor));
        // THEN
        assertThat(result).isNotNull();
    }

    /**
     * An invalid regular expression leads to a {@link GeneratorException} inside the regex
     * calculator - the exception must be propagated instead of being swallowed.
     */
    @Test
    void test_GetMatchingConcepts_InvalidRegex_PropagatesGeneratorException() {
        // GIVEN
        final var concept = mockConcept("code-1", ImmutableList.of());
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept));
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.REGEX));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("$this"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("invalid[regex("));
        // WHEN / THEN
        assertThatThrownBy(() -> this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor)).isInstanceOf(GeneratorException.class);
    }

    /**
     * A hierarchical code system is flattened before filtering, therefore nested concepts
     * are visible for every filter calculator.
     */
    @Test
    void test_GetMatchingConcepts_HierarchicalCodeSystem_IsFlattenedBeforeFiltering() throws GeneratorException {
        // GIVEN: root-code -> middle-code -> deep-code (deep-code carries the wanted property)
        final var deepConcept = mockConceptDefinitionComponent("deep-code", ImmutableList.of(), ImmutableList.of(mockConceptPropertyComponent(FILTER_PROPERTY, "deep-value")));
        final var middleConcept = mockConceptDefinitionComponent("middle-code", ImmutableList.of(deepConcept), ImmutableList.of());
        final var rootConcept = mockConceptDefinitionComponent("root-code", ImmutableList.of(middleConcept), ImmutableList.of());
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(rootConcept));
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.EQUAL));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of(FILTER_PROPERTY));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("deep-value"));
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor);
        // THEN: the nested concept has been found thanks to the flattening
        assertThat(result).isNotNull();
        assertThat(codesOf(result)).contains("deep-code");
    }

    /**
     * If no concept matches the filter, an empty (but not null) immutable list is returned.
     */
    @Test
    void test_GetMatchingConcepts_NoMatchingConcept_ReturnsEmptyList() throws GeneratorException {
        // GIVEN
        final var concept = mockConceptDefinitionComponent("code-1", ImmutableList.of(), ImmutableList.of(mockConceptPropertyComponent(FILTER_PROPERTY, FILTER_VALUE)));
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept));
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.EQUAL));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of(FILTER_PROPERTY));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("non-existing-value"));
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor);
        // THEN
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    /**
     * Boundary case: an empty code system still passes the validation block and produces
     * an empty result list.
     */
    @Test
    void test_GetMatchingConcepts_EmptyCodeSystem_ReturnsEmptyList() throws GeneratorException {
        // GIVEN
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of());
        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.ISA));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("#concept<parent-code"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("parent-code"));
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor);
        // THEN
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    /**
     * Verifies that the focal method reads operator, property and value exactly once from
     * the filter accessor and that the code system concepts are queried exactly once
     * (the flattening result is reused for the dispatched calculator).
     */
    @Test
    void test_GetMatchingConcepts_VerifiesCollaboratorInteractions() throws GeneratorException {
        // GIVEN
        final var concept = mockConceptDefinitionComponent("concept-1", ImmutableList.of(), ImmutableList.of(mockConceptPropertyComponent(FILTER_PROPERTY, FILTER_VALUE)));
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept));
        // remove all stubbing related invocations so that only the real interactions count
        Mockito.clearInvocations(this.filterAccessor, this.codeSystemAccessor);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.filterCalculator.getMatchingConcepts(VALUE_SET_URL, this.filterAccessor, this.codeSystemAccessor);
        // THEN
        assertThat(result).isNotNull();
        Mockito.verify(this.filterAccessor, Mockito.times(1)).getOp();
        Mockito.verify(this.filterAccessor, Mockito.times(1)).getProperty();
        Mockito.verify(this.filterAccessor, Mockito.times(1)).getValue();
        Mockito.verify(this.codeSystemAccessor, Mockito.times(1)).getConcept();
    }
}
