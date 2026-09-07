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

import de.fhlintstone.config.api.StructureClassInstantiation;
import de.fhlintstone.config.edit.IMutableStructureDefinitionRule;
import java.io.StringReader;
import java.net.URI;
import java.util.Map;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.SequenceNode;

@Tag("UnitTest")
class YamlStructureDefinitionRuleTest {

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

    private static final String MINIMAL_ELEMENT = "canonicalURI: http://foo.bar/sd\nclassName: TheClass\n";

    @Test
    void test_ImplementsIMutableStructureDefinitionRule() {
        final var element = compose(MINIMAL_ELEMENT);
        assertThat(new YamlStructureDefinitionRule(element, owner(Map.of())))
                .isInstanceOf(IMutableStructureDefinitionRule.class);
    }

    @Test
    void test_GetCanonicalURI_ReturnsParsedValue() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        assertThat(rule.getCanonicalURI()).isEqualTo(URI.create("http://foo.bar/sd"));
    }

    @Test
    void test_GetCanonicalURI_WhenMissing_Throws() {
        final var element = compose("""
                className: TheClass
                """);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        assertThatIllegalStateException().isThrownBy(rule::getCanonicalURI);
    }

    @Test
    void test_SetCanonicalURI_ReplacesValue() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        rule.setCanonicalURI(URI.create("http://boo.far/sd"));
        assertThat(rule.getCanonicalURI()).isEqualTo(URI.create("http://boo.far/sd"));
    }

    @Test
    void test_GetTargetNamespace_WhenAbsent_IsEmpty() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        assertThat(rule.getTargetNamespace()).isEmpty();
    }

    @Test
    void test_SetAndClearTargetNamespace() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        rule.setTargetNamespace("foo.bar");
        assertThat(rule.getTargetNamespace()).contains("foo.bar");
        rule.clearTargetNamespace();
        assertThat(rule.getTargetNamespace()).isEmpty();
    }

    @Test
    void test_SetClassName_ReplacesValue() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        rule.setClassName("NewClass");
        assertThat(rule.getClassName()).isEqualTo("NewClass");
    }

    @Test
    void test_GetInstantiation_WhenAbsent_DefaultsToDefault() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        assertThat(rule.getInstantiation()).isEqualTo(StructureClassInstantiation.DEFAULT);
    }

    @Test
    void test_SetInstantiation_ReplacesValue() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        rule.setInstantiation(StructureClassInstantiation.ABSTRACT);
        assertThat(rule.getInstantiation()).isEqualTo(StructureClassInstantiation.ABSTRACT);
        assertThat(rule.isAbstract()).isTrue();
    }

    @Test
    void test_UseVersion_WhenAbsent_DefaultsToFalse() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        assertThat(rule.useVersion()).isFalse();
    }

    @Test
    void test_SetUseVersion_ReplacesValue() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        rule.setUseVersion(true);
        assertThat(rule.useVersion()).isTrue();
    }

    @Test
    void test_GetNestedClasses_WhenAbsent_IsEmpty() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        assertThat(rule.getNestedClasses()).isEmpty();
    }

    @Test
    void test_GetNestedClasses_ReturnsConfiguredEntries() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/sd
                className: TheClass
                nestedClasses:
                  - elementId: Patient.name
                    className: ExtendedName
                    superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        assertThat(rule.getNestedClasses())
                .extracting(nested -> nested.getClassName())
                .containsExactly("ExtendedName");
    }

    @Test
    void test_AddNestedClass_AppendsNewEntry() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        final var added = rule.addNestedClass();
        added.setElementId("Patient.name");
        added.setClassName("ExtendedName");
        added.setSuperClass("org.hl7.fhir.r4.model.HumanName");
        assertThat(rule.getNestedClasses())
                .extracting(nested -> nested.getClassName())
                .containsExactly("ExtendedName");
    }

    @Test
    void test_RemoveNestedClass_RemovesMatchingEntry() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/sd
                className: TheClass
                nestedClasses:
                  - elementId: Patient.name
                    className: ExtendedName
                    superClass: org.hl7.fhir.r4.model.HumanName
                  - elementId: Patient.contact
                    className: ExtendedContact
                    superClass: org.hl7.fhir.r4.model.Patient.ContactComponent
                """);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        final var toRemove = rule.getNestedClasses().get(0);
        rule.removeNestedClass(toRemove);
        assertThat(rule.getNestedClasses())
                .extracting(nested -> nested.getClassName())
                .containsExactly("ExtendedContact");
    }

    @Test
    void test_ClearNestedClasses_RemovesAllEntries() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/sd
                className: TheClass
                nestedClasses:
                  - elementId: Patient.name
                    className: ExtendedName
                    superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        rule.clearNestedClasses();
        assertThat(rule.getNestedClasses()).isEmpty();
    }

    @Test
    void test_ToMutable_WithNestedClassFromThisGraph_ReturnsMutableHandle() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/sd
                className: TheClass
                nestedClasses:
                  - elementId: Patient.name
                    className: ExtendedName
                    superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        final var readOnly = rule.getNestedClasses().get(0);
        final var mutable = rule.toMutable(readOnly);
        mutable.setClassName("ChangedName");
        assertThat(rule.getNestedClasses())
                .extracting(nested -> nested.getClassName())
                .containsExactly("ChangedName");
    }

    @Test
    void test_ToMutable_WithForeignNestedClass_Throws() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/sd
                className: TheClass
                nestedClasses:
                  - elementId: Patient.name
                    className: ExtendedName
                    superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        final var foreignElement = compose(
                """
                canonicalURI: http://boo.far/sd
                className: OtherClass
                nestedClasses:
                  - elementId: Patient.name
                    className: ExtendedName
                    superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var foreignRule = new YamlStructureDefinitionRule(foreignElement, owner(Map.of()));
        final var foreign = foreignRule.getNestedClasses().get(0);
        assertThatIllegalArgumentException().isThrownBy(() -> rule.toMutable(foreign));
    }

    @Test
    void test_GetRawValue_WithNestedClasses_Throws() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        assertThatIllegalArgumentException().isThrownBy(() -> rule.getRawValue("nestedClasses"));
    }

    @Test
    void test_GetComment_WhenNoCommentPresent_IsEmpty() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        assertThat(rule.getComment()).isEmpty();
    }

    @Test
    void test_GetComment_OnEmptyElement_IsEmpty() {
        final var element = compose("{}\n");
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        assertThat(rule.getComment()).isEmpty();
    }

    @Test
    void test_SetAndClearComment_RoundTripsThroughGetComment() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        rule.setComment("a comment");
        assertThat(rule.getComment()).contains("a comment");
        rule.clearComment();
        assertThat(rule.getComment()).isEmpty();
    }

    @Test
    void test_GetComment_FallsBackToFirstChildKeyNode() {
        final var root = compose(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    # a structure definition comment
                    - canonicalURI: http://foo.bar/sd
                      className: TheClass
                """);
        final var configNode = (MappingNode) root.getValue().get(0).getValueNode();
        final var structureDefinitionsEntry = configNode.getValue().stream()
                .filter(tuple -> ((ScalarNode) tuple.getKeyNode()).getValue().equals("structureDefinitions"))
                .findFirst()
                .orElseThrow();
        final var sequenceNode = (SequenceNode) structureDefinitionsEntry.getValueNode();
        final var elementNode = (MappingNode) sequenceNode.getValue().get(0);
        final var rule = new YamlStructureDefinitionRule(elementNode, owner(Map.of()));
        assertThat(rule.getComment()).contains("a structure definition comment");
        assertThat(rule.getFieldComment("canonicalURI")).contains("a structure definition comment");
    }

    @Test
    void test_GetFieldComment_WithValidUnsetField_IsEmpty() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        assertThat(rule.getFieldComment("targetNamespace")).isEmpty();
    }

    @Test
    void test_GetFieldComment_WithUnknownField_Throws() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        assertThatIllegalArgumentException().isThrownBy(() -> rule.getFieldComment("bogus"));
    }

    @Test
    void test_SetFieldComment_OnSetField_RoundTripsThroughGetFieldComment() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        rule.setFieldComment("className", "the class name");
        assertThat(rule.getFieldComment("className")).contains("the class name");
    }

    @Test
    void test_SetFieldComment_OnUnsetField_Throws() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        assertThatIllegalStateException().isThrownBy(() -> rule.setFieldComment("targetNamespace", "x"));
    }

    @Test
    void test_ClearFieldComment_RemovesExistingComment() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        rule.setFieldComment("className", "the class name");
        rule.clearFieldComment("className");
        assertThat(rule.getFieldComment("className")).isEmpty();
    }

    @Test
    void test_ClearFieldComment_OnUnsetField_IsNoOp() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        rule.clearFieldComment("targetNamespace");
        assertThat(rule.getFieldComment("targetNamespace")).isEmpty();
    }

    @Test
    void test_ClearFieldComment_WithUnknownField_Throws() {
        final var element = compose(MINIMAL_ELEMENT);
        final var rule = new YamlStructureDefinitionRule(element, owner(Map.of()));
        assertThatIllegalArgumentException().isThrownBy(() -> rule.clearFieldComment("bogus"));
    }

    @Test
    void test_EqualsContract() {
        final var redElement = compose(MINIMAL_ELEMENT);
        final var blackElement = compose(
                """
                canonicalURI: http://boo.far/sd
                className: OtherClass
                """);
        final var redOwner = owner(Map.of());
        final var blackOwner = owner(Map.of("x", "y"));
        EqualsVerifier.forClass(YamlStructureDefinitionRule.class)
                .withPrefabValues(MappingNode.class, redElement, blackElement)
                .withPrefabValues(YamlConfiguration.class, redOwner, blackOwner)
                .verify();
    }
}
