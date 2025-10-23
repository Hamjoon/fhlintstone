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
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.FilterOperator;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.generator.GeneratorException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

/**
 * Unit test for processing of ValueSet code system filters
 * @see <a href="https://www.hl7.org/fhir/codesystem.html#filters">https://www.hl7.org/fhir/codesystem.html#filters</a>
 * @see <a href="https://www.hl7.org/fhir/valueset-filter-operator.html">https://www.hl7.org/fhir/valueset-filter-operator.html</a>
 */
@Tag("UnitTest")
class FilterCalculatorTest {

    @Mock
    IConceptSetFilterComponentAccessor filterAccessor;

    @Mock
    ICodeSystemAccessor codeSystemAccessor;

    MockitoSession mockito;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    /*
     *   HAPPY TESTS
     */
    /**
     * Test the equal filter for a matching property value of type string
     * Should return all concepts that contain a matching property code and value
     */
    @Test
    void test_GetMatchingConcepts_EqualFilter() throws GeneratorException {
        final var propertyName = "my-wanted-property";
        final var propertyValue = "my-wanted-value";

        final var wantedProperty = mockConceptPropertyComponent(propertyName, propertyValue);
        final var unrelatedProperty1 = mockConceptPropertyComponent(propertyName, "unrelated");
        final var unrelatedProperty2 = mockConceptPropertyComponent("unrelated", "unrelated");

        final var concept1 =
                mockConceptDefinitionComponent("concept-1", ImmutableList.of(), ImmutableList.of(wantedProperty));
        final var concept2 =
                mockConceptDefinitionComponent("concept-2", ImmutableList.of(), ImmutableList.of(unrelatedProperty1));
        final var concept3 =
                mockConceptDefinitionComponent("concept-3", ImmutableList.of(), ImmutableList.of(unrelatedProperty2));

        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept1, concept2, concept3));

        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.EQUAL));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of(propertyName));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of(propertyValue));

        final var filterCalculator = new FilterCalculator();
        final var result =
                filterCalculator.getMatchingConcepts("my-value-set", this.filterAccessor, this.codeSystemAccessor);

        assertThat(result).hasSize(1).hasSameElementsAs(List.of(concept1));
    }

    /**
     * Test the is-a filter.
     * Should return the concept for the given code and all concept's transitive children.
     */
    @Test
    void test_GetMatchingConcepts_IsAFilter() throws GeneratorException {
        final var parentCode = "parent";

        final var grandchildConcept =
                mockConceptDefinitionComponent("grandchild", ImmutableList.of(), ImmutableList.of());
        final var childConcept =
                mockConceptDefinitionComponent("child", ImmutableList.of(grandchildConcept), ImmutableList.of());
        final var parentConcept =
                mockConceptDefinitionComponent(parentCode, ImmutableList.of(childConcept), ImmutableList.of());
        final var unrelatedConcept =
                mockConceptDefinitionComponent("unrelated", ImmutableList.of(), ImmutableList.of());

        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(parentConcept, unrelatedConcept));

        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.ISA));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("concept"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of(parentCode));

        final var filterCalculator = new FilterCalculator();
        final var result =
                filterCalculator.getMatchingConcepts("my-value-set", this.filterAccessor, this.codeSystemAccessor);

        assertThat(result).hasSize(3).hasSameElementsAs(List.of(parentConcept, childConcept, grandchildConcept));
    }

    /**
     * Test the descendent-of filter.
     * Should return the filtered all concept's transitive children for the given code excluding the parent concept itself.
     */
    @Test
    void test_GetMatchingConcepts_DescendentOfFilter() throws GeneratorException {
        final var parentCode = "parent";

        final var grandchildConcept =
                mockConceptDefinitionComponent("grandchild", ImmutableList.of(), ImmutableList.of());
        final var childConcept =
                mockConceptDefinitionComponent("child", ImmutableList.of(grandchildConcept), ImmutableList.of());
        final var parentConcept =
                mockConceptDefinitionComponent(parentCode, ImmutableList.of(childConcept), ImmutableList.of());
        final var unrelatedConcept =
                mockConceptDefinitionComponent("unrelated", ImmutableList.of(), ImmutableList.of());

        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(parentConcept, unrelatedConcept));

        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.DESCENDENTOF));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("concept"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of(parentCode));

        final var filterCalculator = new FilterCalculator();
        final var result =
                filterCalculator.getMatchingConcepts("my-value-set", this.filterAccessor, this.codeSystemAccessor);

        assertThat(result).hasSize(2).hasSameElementsAs(List.of(childConcept, grandchildConcept));
    }

    /**
     * Test the is-not-a filter.
     * Should return all concepts that are not the concept for the given code and all concept's transitive children.
     */
    @Test
    void test_GetMatchingConcepts_IsNotAFilter() throws GeneratorException {
        final var parentCode = "parent";

        final var grandchildConcept =
                mockConceptDefinitionComponent("grandchild", ImmutableList.of(), ImmutableList.of());
        final var childConcept =
                mockConceptDefinitionComponent("child", ImmutableList.of(grandchildConcept), ImmutableList.of());
        final var parentConcept =
                mockConceptDefinitionComponent(parentCode, ImmutableList.of(childConcept), ImmutableList.of());
        final var unrelatedConcept =
                mockConceptDefinitionComponent("unrelated", ImmutableList.of(), ImmutableList.of());

        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(parentConcept, unrelatedConcept));

        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.ISNOTA));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("concept"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of(parentCode));

        final var filterCalculator = new FilterCalculator();
        final var result =
                filterCalculator.getMatchingConcepts("my-value-set", this.filterAccessor, this.codeSystemAccessor);

        assertThat(result).hasSize(1).hasSameElementsAs(List.of(unrelatedConcept));
    }

    /**
     * Test the regex filter for a matching property value of type string
     * Should return all concepts that contain a matching property code and value
     */
    @Test
    void test_GetMatchingConcepts_RegexFilter_Property() throws GeneratorException {
        final var propertyName = "my-wanted-property";

        final var wantedProperty = mockConceptPropertyComponent(propertyName, "my-wanted-value");
        final var unrelatedProperty1 = mockConceptPropertyComponent(propertyName, "unrelated");
        final var unrelatedProperty2 = mockConceptPropertyComponent("unrelated", "unrelated");

        final var concept1 =
                mockConceptDefinitionComponent("concept-1", ImmutableList.of(), ImmutableList.of(wantedProperty));
        final var concept2 =
                mockConceptDefinitionComponent("concept-2", ImmutableList.of(), ImmutableList.of(unrelatedProperty1));
        final var concept3 =
                mockConceptDefinitionComponent("concept-3", ImmutableList.of(), ImmutableList.of(unrelatedProperty2));

        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept1, concept2, concept3));

        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.REGEX));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of(propertyName));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("^my-.*$"));

        final var filterCalculator = new FilterCalculator();
        final var result =
                filterCalculator.getMatchingConcepts("my-value-set", this.filterAccessor, this.codeSystemAccessor);

        assertThat(result).hasSize(1).hasSameElementsAs(List.of(concept1));
    }

    /**
     * Test the regex filter for a matching property value of type string
     * Should return all concepts that contain a matching property code and value
     */
    @Test
    void test_GetMatchingConcepts_RegexFilter_Code() throws GeneratorException {
        final var concept1 = mockConceptDefinitionComponent("concept-1", ImmutableList.of(), ImmutableList.of());
        final var concept2 = mockConceptDefinitionComponent("concept-2", ImmutableList.of(), ImmutableList.of());
        final var concept3 = mockConceptDefinitionComponent("concept-3", ImmutableList.of(), ImmutableList.of());

        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept1, concept2, concept3));

        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.REGEX));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("code"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("^concept-[12]$"));

        final var filterCalculator = new FilterCalculator();
        final var result =
                filterCalculator.getMatchingConcepts("my-value-set", this.filterAccessor, this.codeSystemAccessor);

        assertThat(result).hasSize(2).hasSameElementsAs(List.of(concept1, concept2));
    }

    /**
     * Test the in filter for a matching property value of type string
     * Should return all concepts that contain a matching property code and value in the list
     */
    @Test
    void test_GetMatchingConcepts_InFilter() throws GeneratorException {
        final var propertyName = "my-wanted-property";

        final var wantedProperty1 = mockConceptPropertyComponent(propertyName, "value1");
        final var wantedProperty2 = mockConceptPropertyComponent(propertyName, "value2");
        final var unrelatedProperty1 = mockConceptPropertyComponent(propertyName, "value4");
        final var unrelatedProperty2 = mockConceptPropertyComponent("unrelated", "unrelated");

        final var concept1 =
                mockConceptDefinitionComponent("concept-1", ImmutableList.of(), ImmutableList.of(wantedProperty1));
        final var concept2 =
                mockConceptDefinitionComponent("concept-2", ImmutableList.of(), ImmutableList.of(wantedProperty2));
        final var concept3 =
                mockConceptDefinitionComponent("concept-3", ImmutableList.of(), ImmutableList.of(unrelatedProperty1));
        final var concept4 =
                mockConceptDefinitionComponent("concept-4", ImmutableList.of(), ImmutableList.of(unrelatedProperty2));

        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept1, concept2, concept3, concept4));

        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.IN));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of(propertyName));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of(" value1, value2, value3 "));

        final var filterCalculator = new FilterCalculator();
        final var result =
                filterCalculator.getMatchingConcepts("my-value-set", this.filterAccessor, this.codeSystemAccessor);

        assertThat(result).hasSize(2).hasSameElementsAs(List.of(concept1, concept2));
    }

    /**
     * Test the not-in filter for a matching property value of type string
     * Should return all concepts except these who contain a matching property code and value in the list
     */
    @Test
    void test_GetMatchingConcepts_NotInFilter() throws GeneratorException {
        final var propertyName = "my-wanted-property";

        final var wantedProperty1 = mockConceptPropertyComponent(propertyName, "value1");
        final var wantedProperty2 = mockConceptPropertyComponent(propertyName, "value2");
        final var unrelatedProperty1 = mockConceptPropertyComponent(propertyName, "value4");
        final var unrelatedProperty2 = mockConceptPropertyComponent("unrelated", "value2");

        final var concept1 =
                mockConceptDefinitionComponent("concept-1", ImmutableList.of(), ImmutableList.of(wantedProperty1));
        final var concept2 =
                mockConceptDefinitionComponent("concept-2", ImmutableList.of(), ImmutableList.of(wantedProperty2));
        final var concept3 =
                mockConceptDefinitionComponent("concept-3", ImmutableList.of(), ImmutableList.of(unrelatedProperty1));
        final var concept4 =
                mockConceptDefinitionComponent("concept-4", ImmutableList.of(), ImmutableList.of(unrelatedProperty2));

        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept1, concept2, concept3, concept4));

        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.NOTIN));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of(propertyName));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of(" value2, value4 "));

        final var filterCalculator = new FilterCalculator();
        final var result =
                filterCalculator.getMatchingConcepts("my-value-set", this.filterAccessor, this.codeSystemAccessor);

        assertThat(result).hasSize(2).hasSameElementsAs(List.of(concept1, concept4));
    }

    /**
     * Test the generalizes filter.
     * Should return all transitive parent concepts of the concept for the given code.
     */
    @Test
    void test_GetMatchingConcepts_GeneralizesFilter() throws GeneratorException {
        final var grandchildCode = "grandchild";

        final var grandchildConcept =
                mockConceptDefinitionComponent(grandchildCode, ImmutableList.of(), ImmutableList.of());
        final var childConcept =
                mockConceptDefinitionComponent("child", ImmutableList.of(grandchildConcept), ImmutableList.of());
        final var parentConcept =
                mockConceptDefinitionComponent("parent", ImmutableList.of(childConcept), ImmutableList.of());
        final var unrelatedConcept =
                mockConceptDefinitionComponent("unrelated", ImmutableList.of(), ImmutableList.of());

        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(parentConcept, unrelatedConcept));

        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.GENERALIZES));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("concept"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of(grandchildCode));

        final var filterCalculator = new FilterCalculator();
        final var result =
                filterCalculator.getMatchingConcepts("my-value-set", this.filterAccessor, this.codeSystemAccessor);

        assertThat(result).hasSize(3).hasSameElementsAs(List.of(parentConcept, childConcept, grandchildConcept));
    }

    /**
     * Test the exists filter for 'true'.
     * Should return all concepts that contain the wanted property
     */
    @Test
    void test_GetMatchingConcepts_ExistsFilter_True() throws GeneratorException {
        final var propertyName = "my-wanted-property";

        final var wantedProperty = mockConceptPropertyComponent(propertyName, "unused");
        final var unrelatedProperty = mockConceptPropertyComponent("unrelated", "unused");

        final var concept1 =
                mockConceptDefinitionComponent("concept-1", ImmutableList.of(), ImmutableList.of(wantedProperty));
        final var concept2 =
                mockConceptDefinitionComponent("concept-2", ImmutableList.of(), ImmutableList.of(wantedProperty));
        final var concept3 =
                mockConceptDefinitionComponent("concept-3", ImmutableList.of(), ImmutableList.of(unrelatedProperty));
        final var concept4 =
                mockConceptDefinitionComponent("concept-4", ImmutableList.of(), ImmutableList.of(unrelatedProperty));

        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept1, concept2, concept3, concept4));

        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.EXISTS));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of(propertyName));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("true"));

        final var filterCalculator = new FilterCalculator();
        final var result =
                filterCalculator.getMatchingConcepts("my-value-set", this.filterAccessor, this.codeSystemAccessor);

        assertThat(result).hasSize(2).hasSameElementsAs(List.of(concept1, concept2));
    }

    /**
     * Test the exists filter for 'false'.
     * Should return all concepts that don't contain the wanted property
     */
    @Test
    void test_GetMatchingConcepts_ExistsFilter_False() throws GeneratorException {
        final var propertyName = "my-unwanted-property";

        final var unwantedProperty = mockConceptPropertyComponent(propertyName, "unused");
        final var unrelatedProperty = mockConceptPropertyComponent("unrelated", "unused");

        final var concept1 =
                mockConceptDefinitionComponent("concept-1", ImmutableList.of(), ImmutableList.of(unwantedProperty));
        final var concept2 =
                mockConceptDefinitionComponent("concept-2", ImmutableList.of(), ImmutableList.of(unwantedProperty));
        final var concept3 =
                mockConceptDefinitionComponent("concept-3", ImmutableList.of(), ImmutableList.of(unrelatedProperty));
        final var concept4 =
                mockConceptDefinitionComponent("concept-4", ImmutableList.of(), ImmutableList.of(unrelatedProperty));

        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept1, concept2, concept3, concept4));

        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.EXISTS));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of(propertyName));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("false"));

        final var filterCalculator = new FilterCalculator();
        final var result =
                filterCalculator.getMatchingConcepts("my-value-set", this.filterAccessor, this.codeSystemAccessor);

        assertThat(result).hasSize(2).hasSameElementsAs(List.of(concept3, concept4));
    }

    /**
     * Test the child-of filter.
     * Should return all concepts that are direct children of the concept for the given code.
     */
    @Test
    void test_GetMatchingConcepts_ChildOfFilter() throws GeneratorException {
        final var parentCode = "parent";

        final var grandchildConcept =
                mockConceptDefinitionComponent("grandchild", ImmutableList.of(), ImmutableList.of());
        final var childConcept =
                mockConceptDefinitionComponent("child", ImmutableList.of(grandchildConcept), ImmutableList.of());
        final var parentConcept =
                mockConceptDefinitionComponent(parentCode, ImmutableList.of(childConcept), ImmutableList.of());
        final var unrelatedConcept =
                mockConceptDefinitionComponent("unrelated", ImmutableList.of(), ImmutableList.of());

        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(parentConcept, unrelatedConcept));

        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.CHILDOF));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("concept"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of(parentCode));

        final var filterCalculator = new FilterCalculator();
        final var result =
                filterCalculator.getMatchingConcepts("my-value-set", this.filterAccessor, this.codeSystemAccessor);

        assertThat(result).hasSize(1).hasSameElementsAs(List.of(childConcept));
    }

    /**
     * Test the descendent-leaf filter.
     * Should return all concepts that are leaf children (i.e. children that don't have children on their own)
     * of the concept for the given code.
     */
    @Test
    void test_GetMatchingConcepts_DescendentLeafFilter() throws GeneratorException {
        final var parentCode = "parent";

        final var grandchildConcept =
                mockConceptDefinitionComponent("grandchild", ImmutableList.of(), ImmutableList.of());
        final var childConcept =
                mockConceptDefinitionComponent("child", ImmutableList.of(grandchildConcept), ImmutableList.of());
        final var parentConcept =
                mockConceptDefinitionComponent(parentCode, ImmutableList.of(childConcept), ImmutableList.of());
        final var unrelatedConcept =
                mockConceptDefinitionComponent("unrelated", ImmutableList.of(), ImmutableList.of());

        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(parentConcept, unrelatedConcept));

        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.DESCENDENTLEAF));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("concept"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of(parentCode));

        final var filterCalculator = new FilterCalculator();
        final var result =
                filterCalculator.getMatchingConcepts("my-value-set", this.filterAccessor, this.codeSystemAccessor);

        assertThat(result).hasSize(1).hasSameElementsAs(List.of(grandchildConcept));
    }

    /*
     *  UNHAPPY TESTS
     */
    @Test
    void test_GetMatchingConcepts_EmptyFilter() {
        when(this.filterAccessor.getOp()).thenReturn(Optional.empty());
        when(this.filterAccessor.getProperty()).thenReturn(Optional.empty());
        when(this.filterAccessor.getValue()).thenReturn(Optional.empty());

        final var filterCalculator = new FilterCalculator();
        assertThatThrownBy(() -> filterCalculator.getMatchingConcepts(
                        "my-value-set", this.filterAccessor, this.codeSystemAccessor))
                .isInstanceOf(GeneratorException.class)
                .hasMessage("Filter filterAccessor on ValueSet my-value-set is invalid");
    }

    @ParameterizedTest
    @EnumSource(
            value = FilterOperator.class,
            names = {"ISA", "DESCENDENTOF", "ISNOTA", "GENERALIZES", "CHILDOF", "DESCENDENTLEAF"})
    void test_GetMatchingConcepts_NotAConcept_WhenOnlyConceptAllowed(FilterOperator filterOperator) {
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of());

        when(this.filterAccessor.getOp()).thenReturn(Optional.of(filterOperator));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("my-property"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("parent"));

        final var filterCalculator = new FilterCalculator();
        assertThatThrownBy(() -> filterCalculator.getMatchingConcepts(
                        "my-value-set", this.filterAccessor, this.codeSystemAccessor))
                .isInstanceOf(GeneratorException.class)
                .hasMessage(String.format(
                        "ValueSet my-value-set: %s filter are only allowed for property 'concept', but provided 'my-property'",
                        filterOperator));
    }

    @Test
    void test_GetMatchingConcepts_RegexFilter_InvalidRegex() {
        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of());

        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.REGEX));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of("code"));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("\\"));

        final var filterCalculator = new FilterCalculator();
        assertThatThrownBy(() -> filterCalculator.getMatchingConcepts(
                        "my-value-set", this.filterAccessor, this.codeSystemAccessor))
                .isInstanceOf(GeneratorException.class)
                .hasMessage(
                        "ValueSet my-value-set: The provided value \\ for the regex filter on code is not a valid regex");
    }

    @Test
    void test_GetMatchingConcepts_ExistsFilter_InvalidValue() {
        final var propertyName = "my-wanted-property";

        final var wantedProperty = mockConceptPropertyComponent(propertyName, "unused");
        final var unrelatedProperty = mockConceptPropertyComponent("unrelated", "unused");

        final var concept1 =
                mockConceptDefinitionComponent("concept-1", ImmutableList.of(), ImmutableList.of(wantedProperty));
        final var concept2 =
                mockConceptDefinitionComponent("concept-2", ImmutableList.of(), ImmutableList.of(wantedProperty));
        final var concept3 =
                mockConceptDefinitionComponent("concept-3", ImmutableList.of(), ImmutableList.of(unrelatedProperty));
        final var concept4 =
                mockConceptDefinitionComponent("concept-4", ImmutableList.of(), ImmutableList.of(unrelatedProperty));

        when(this.codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept1, concept2, concept3, concept4));

        when(this.filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.EXISTS));
        when(this.filterAccessor.getProperty()).thenReturn(Optional.of(propertyName));
        when(this.filterAccessor.getValue()).thenReturn(Optional.of("invalid"));

        final var filterCalculator = new FilterCalculator();
        assertThatThrownBy(() -> filterCalculator.getMatchingConcepts(
                        "my-value-set", this.filterAccessor, this.codeSystemAccessor))
                .isInstanceOf(GeneratorException.class)
                .hasMessage(
                        "ValueSet my-value-set: The provided value for the exists filter on my-wanted-property must be 'true' or 'false', was 'invalid'");
    }

    private IConceptDefinitionComponentAccessor mockConceptDefinitionComponent(
            String code,
            ImmutableList<IConceptDefinitionComponentAccessor> children,
            ImmutableList<IConceptPropertyComponentAccessor> properties) {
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
}
