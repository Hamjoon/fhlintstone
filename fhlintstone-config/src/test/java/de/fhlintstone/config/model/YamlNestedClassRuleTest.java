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
package de.fhlintstone.config.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import de.fhlintstone.config.api.StructureClassInstantiation;
import de.fhlintstone.config.edit.IMutableNestedClassRule;
import java.io.StringReader;
import java.util.Map;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.nodes.MappingNode;

@Tag("UnitTest")
class YamlNestedClassRuleTest {

    private static MappingNode compose(String yaml) {
        final var options = new LoaderOptions();
        options.setProcessComments(true);
        return (MappingNode) new Yaml(options).compose(new StringReader(yaml));
    }

    private static YamlConfiguration owner(Map<String, String> transientVariables) {
        final var root = compose(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                """);
        final var configEntry = root.getValue().get(0);
        return new YamlConfiguration(
                root,
                configEntry.getKeyNode(),
                (MappingNode) configEntry.getValueNode(),
                null,
                null,
                transientVariables);
    }

    @Test
    void test_ImplementsIMutableNestedClassRule() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        assertThat(new YamlNestedClassRule(element, owner(Map.of()))).isInstanceOf(IMutableNestedClassRule.class);
    }

    @Test
    void test_GetElementId_ReturnsSubstitutedValue() {
        final var element = compose(
                """
                elementId: ${prefix}.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of("prefix", "Patient")));
        assertThat(rule.getElementId()).isEqualTo("Patient.name");
    }

    @Test
    void test_SetElementId_ReplacesValue() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        rule.setElementId("Patient.link:duplicate");
        assertThat(rule.getElementId()).isEqualTo("Patient.link:duplicate");
    }

    @Test
    void test_SetClassName_ReplacesValue() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        rule.setClassName("NewName");
        assertThat(rule.getClassName()).isEqualTo("NewName");
    }

    @Test
    void test_SetSuperClass_ReplacesValue() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        rule.setSuperClass("org.hl7.fhir.r4.model.BackboneElement");
        assertThat(rule.getSuperClass()).isEqualTo("org.hl7.fhir.r4.model.BackboneElement");
    }

    @Test
    void test_GetInstantiation_WhenAbsent_DefaultsToDefault() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        assertThat(rule.getInstantiation()).isEqualTo(StructureClassInstantiation.DEFAULT);
    }

    @Test
    void test_SetInstantiation_ReplacesValue() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        rule.setInstantiation(StructureClassInstantiation.BUILDER);
        assertThat(rule.getInstantiation()).isEqualTo(StructureClassInstantiation.BUILDER);
        assertThat(rule.getRawValue("instantiation")).contains("builder");
    }

    @Test
    void test_GetInstantiation_WithInvalidValue_Throws() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                instantiation: sungular
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        assertThatIllegalArgumentException().isThrownBy(rule::getInstantiation);
    }

    @Test
    void test_GetSuperTypeName_WithPlainType_ReturnsClassName() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        assertThat(rule.getSuperTypeName()).contains(ClassName.bestGuess("org.hl7.fhir.r4.model.HumanName"));
    }

    @Test
    void test_GetSuperTypeName_WithParameterizedType_ReturnsParameterizedTypeName() {
        final var element = compose(
                """
                elementId: Patient.gender
                className: ExtendedGender
                superClass: "org.hl7.fhir.r4.model.Enumeration<org.hl7.fhir.r4.model.Enumerations.AdministrativeGender>"
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        final var expected = ParameterizedTypeName.get(
                ClassName.bestGuess("org.hl7.fhir.r4.model.Enumeration"),
                ClassName.bestGuess("org.hl7.fhir.r4.model.Enumerations.AdministrativeGender"));
        assertThat(rule.getSuperTypeName()).contains(expected);
    }

    @Test
    void test_GetSuperTypeName_WithInvalidValue_Throws() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: "not a valid java type name!"
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        assertThatIllegalStateException().isThrownBy(rule::getSuperTypeName);
    }

    @Test
    void test_GetFieldComment_WithUnknownField_Throws() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        assertThatIllegalArgumentException().isThrownBy(() -> rule.getFieldComment("bogus"));
    }

    @Test
    void test_SetAndGetFieldComment_OnSetField_RoundTrips() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        rule.setFieldComment("superClass", "the base type");
        assertThat(rule.getFieldComment("superClass")).contains("the base type");
    }

    @Test
    void test_ClearFieldComment_RemovesExistingComment() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        rule.setFieldComment("superClass", "the base type");
        rule.clearFieldComment("superClass");
        assertThat(rule.getFieldComment("superClass")).isEmpty();
    }

    @Test
    void test_ClearFieldComment_OnUnsetField_IsNoOp() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        rule.clearFieldComment("superClass");
        assertThat(rule.getFieldComment("superClass")).isEmpty();
    }

    @Test
    void test_ClearFieldComment_WithUnknownField_Throws() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        assertThatIllegalArgumentException().isThrownBy(() -> rule.clearFieldComment("bogus"));
    }

    @Test
    void test_GetComment_WhenNoCommentPresent_IsEmpty() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        assertThat(rule.getComment()).isEmpty();
    }

    @Test
    void test_GetComment_OnEmptyElement_IsEmpty() {
        final var element = compose("{}\n");
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        assertThat(rule.getComment()).isEmpty();
    }

    @Test
    void test_SetFieldComment_OnUnsetField_Throws() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        assertThatIllegalStateException().isThrownBy(() -> rule.setFieldComment("instantiation", "x"));
    }

    @Test
    void test_SetAndClearComment_RoundTripsThroughGetComment() {
        final var element = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        rule.setComment("a comment");
        assertThat(rule.getComment()).contains("a comment");
        rule.clearComment();
        assertThat(rule.getComment()).isEmpty();
    }

    @Test
    void test_GetElementId_WhenMissing_Throws() {
        final var element = compose(
                """
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlNestedClassRule(element, owner(Map.of()));
        assertThatIllegalStateException().isThrownBy(rule::getElementId);
    }

    @Test
    void test_EqualsContract() {
        final var redElement = compose(
                """
                elementId: Patient.name
                className: ExtendedName
                superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var blackElement = compose(
                """
                elementId: Patient.contact
                className: ExtendedContact
                superClass: org.hl7.fhir.r4.model.Patient.ContactComponent
                """);
        final var redOwner = owner(Map.of());
        final var blackOwner = owner(Map.of("x", "y"));
        EqualsVerifier.forClass(YamlNestedClassRule.class)
                .withPrefabValues(MappingNode.class, redElement, blackElement)
                .withPrefabValues(YamlConfiguration.class, redOwner, blackOwner)
                .verify();
    }
}
