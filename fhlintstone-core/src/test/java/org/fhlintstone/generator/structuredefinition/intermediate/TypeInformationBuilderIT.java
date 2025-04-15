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
package org.fhlintstone.generator.structuredefinition.intermediate;

import static org.assertj.core.api.Assertions.assertThat;

import ca.uhn.fhir.context.FhirVersionEnum;
import ca.uhn.fhir.model.api.annotation.Child;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import java.io.File;
import java.net.URI;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import org.fhlintstone.accessors.AccessorProvider;
import org.fhlintstone.accessors.IAccessorProvider;
import org.fhlintstone.fhir.ClassAnnotation;
import org.fhlintstone.fhir.IStructureDefinitionIntrospector;
import org.fhlintstone.fhir.StructureDefinitionIntrospector;
import org.fhlintstone.fhir.dependencies.DependencyNode;
import org.fhlintstone.fhir.elements.ElementTreeBuilder;
import org.fhlintstone.fhir.elements.IElementTreeBuilder;
import org.fhlintstone.generator.GeneratedTypeNameRegistry;
import org.fhlintstone.generator.GeneratorException;
import org.fhlintstone.generator.IGeneratedTypeNameRegistry;
import org.fhlintstone.packages.AmbiguousResourceURIException;
import org.fhlintstone.packages.FhirResourceType;
import org.fhlintstone.packages.IPackageRegistry;
import org.fhlintstone.packages.PackageFileException;
import org.fhlintstone.packages.PackageRegistry;
import org.fhlintstone.process.ContextProvider;
import org.fhlintstone.process.IContextProvider;
import org.fhlintstone.process.config.ProcessConfiguration;
import org.fhlintstone.process.config.StructureClassInstantiation;
import org.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import org.fhlintstone.utilities.IResourceUtilities;
import org.fhlintstone.utilities.ResourceUtilities;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Period;
import org.hl7.fhir.r4.model.Quantity;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.Type;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

class TypeInformationBuilderIT {

    IContextProvider contextProvider;
    IResourceUtilities resourceUtilities;
    IAccessorProvider accessorProvider;
    IPackageRegistry packageRegistry;
    IStructureDefinitionIntrospector structureDefinitionIntrospector;
    IGeneratedTypeNameRegistry generatedTypeNameRegistry;
    IElementTreeBuilder elementTreeBuilder;

    MockitoSession mockito;

    TypeInformationBuilder builder;

    @BeforeEach
    public void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.contextProvider = new ContextProvider();
        this.contextProvider.setFhirVersion(FhirVersionEnum.R4);
        this.resourceUtilities = new ResourceUtilities();
        this.accessorProvider = new AccessorProvider(this.contextProvider);
        this.packageRegistry = new PackageRegistry(this.contextProvider, this.resourceUtilities);
        this.structureDefinitionIntrospector =
                new StructureDefinitionIntrospector(this.accessorProvider, this.packageRegistry);
        this.generatedTypeNameRegistry = new GeneratedTypeNameRegistry();
        this.elementTreeBuilder = new ElementTreeBuilder();
        this.builder = new TypeInformationBuilder(
                this.packageRegistry,
                this.accessorProvider,
                this.generatedTypeNameRegistry,
                this.structureDefinitionIntrospector,
                this.elementTreeBuilder);
    }

    @AfterEach
    public void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_CustomLogicalModel_MustTransferClassInformation()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0008.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0008/test-model",
                        "TestModel",
                        "http://fhlintstone.org/test/pkg0008/test-submodel",
                        "TestSubModel"),
                "http://fhlintstone.org/test/pkg0008/test-model");
        assertThat(typeInformation).get().satisfies(info -> {
            assertThat(info.getClassAnnotation()).isEmpty();
            assertThat(info.getParentTypeName()).get().isEqualTo(ClassName.get(Element.class));
            assertThat(info.getResourceURI()).isEqualTo(URI.create("http://fhlintstone.org/test/pkg0008/test-model"));
            assertThat(info.getTypeName()).isEqualTo(ClassName.get("name.space", "TestModel"));
            assertThat(info.isGenerated()).isTrue();
        });
    }

    @Test
    void test_CustomLogicalModel_MustGenerateAttribute_ForFieldOne()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0008.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0008/test-model",
                        "TestModel",
                        "http://fhlintstone.org/test/pkg0008/test-submodel",
                        "TestSubModel"),
                "http://fhlintstone.org/test/pkg0008/test-model");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("fieldOne"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of FieldOne")
                            .isEqualTo(TypeName.get(StringType.class));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of FieldOne")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("any number of strings");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("test-model.FieldOne");
                    assertThat(attribute.getExtensionUrl()).isEmpty();
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of FieldOne")
                            .isEqualTo("FieldOne");
                    assertThat(attribute.getMin()).as("min of FieldOne").isZero();
                    assertThat(attribute.getMax()).as("max of FieldOne").isEqualTo(Child.MAX_UNLIMITED);
                    assertThat(attribute.getModelTypes())
                            .as("model types of FieldOne")
                            .containsOnly(TypeName.get(StringType.class));
                    assertThat(attribute.getShortDefinition()).contains("any number of strings");
                    assertThat(attribute.isExtension())
                            .as("extension of FieldOne")
                            .isFalse();
                    assertThat(attribute.isModifier())
                            .as("modifier of FieldOne")
                            .isFalse();
                });
    }

    @Test
    void test_CustomLogicalModel_MustGenerateAttribute_ForFieldTwo()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0008.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0008/test-model",
                        "TestModel",
                        "http://fhlintstone.org/test/pkg0008/test-submodel",
                        "TestSubModel"),
                "http://fhlintstone.org/test/pkg0008/test-model");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("fieldTwo"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of FieldTwo")
                            .isEqualTo(TypeName.get(DateType.class));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of FieldTwo")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("an optional date");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("test-model.FieldTwo");
                    assertThat(attribute.getExtensionUrl()).isEmpty();
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of FieldTwo")
                            .isEqualTo("FieldTwo");
                    assertThat(attribute.getMin()).as("min of FieldTwo").isZero();
                    assertThat(attribute.getMax()).as("max of FieldTwo").isOne();
                    assertThat(attribute.getModelTypes())
                            .as("model types of FieldTwo")
                            .containsOnly(TypeName.get(DateType.class));
                    assertThat(attribute.getShortDefinition()).contains("an optional date");
                    assertThat(attribute.isExtension())
                            .as("extension of FieldTwo")
                            .isFalse();
                    assertThat(attribute.isModifier())
                            .as("modifier of FieldTwo")
                            .isFalse();
                });
    }

    @Test
    void test_CustomLogicalModel_MustGenerateAttribute_ForFieldThree()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0008.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0008/test-model",
                        "TestModel",
                        "http://fhlintstone.org/test/pkg0008/test-submodel",
                        "TestSubModel"),
                "http://fhlintstone.org/test/pkg0008/test-model");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("fieldThree"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of FieldThree")
                            .isEqualTo(TypeName.get(IntegerType.class));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of FieldThree")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("one or multiple integers");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("test-model.FieldThree");
                    assertThat(attribute.getExtensionUrl()).isEmpty();
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of FieldThree")
                            .isEqualTo("FieldThree");
                    assertThat(attribute.getMin()).as("min of FieldThree").isOne();
                    assertThat(attribute.getMax()).as("max of FieldThree").isEqualTo(Child.MAX_UNLIMITED);
                    assertThat(attribute.getModelTypes())
                            .as("model types of FieldThree")
                            .containsOnly(TypeName.get(IntegerType.class));
                    assertThat(attribute.getShortDefinition()).contains("one or multiple integers");
                    assertThat(attribute.isExtension())
                            .as("extension of FieldThree")
                            .isFalse();
                    assertThat(attribute.isModifier())
                            .as("modifier of FieldThree")
                            .isFalse();
                });
    }

    // TODO #43 support local anonymous types: TestModel already contains test data

    @Test
    void test_CustomLogicalModel_MustGenerateAttribute_ForFieldFour()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0008.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0008/test-model",
                        "TestModel",
                        "http://fhlintstone.org/test/pkg0008/test-submodel",
                        "TestSubModel"),
                "http://fhlintstone.org/test/pkg0008/test-model");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("fieldFour"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of FieldFour")
                            .isEqualTo(TypeName.get(BooleanType.class));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of FieldFour")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("exactly one boolean");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("test-model.FieldFour");
                    assertThat(attribute.getExtensionUrl()).isEmpty();
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of FieldFour")
                            .isEqualTo("FieldFour");
                    assertThat(attribute.getMin()).as("min of FieldFour").isOne();
                    assertThat(attribute.getMax()).as("max of FieldFour").isOne();
                    assertThat(attribute.getModelTypes())
                            .as("model types of FieldFour")
                            .containsOnly(TypeName.get(BooleanType.class));
                    assertThat(attribute.getShortDefinition()).contains("exactly one boolean");
                    assertThat(attribute.isExtension())
                            .as("extension of FieldFour")
                            .isFalse();
                    assertThat(attribute.isModifier())
                            .as("modifier of FieldFour")
                            .isFalse();
                });
    }

    @Test
    void test_CustomLogicalModel_MustGenerateAttribute_ForFieldEight()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0008.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0008/test-model",
                        "TestModel",
                        "http://fhlintstone.org/test/pkg0008/test-submodel",
                        "TestSubModel"),
                "http://fhlintstone.org/test/pkg0008/test-model");
        final var subModelType = ClassName.get("name.space", "TestSubModel");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("fieldEight"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of FieldEight")
                            .isEqualTo(subModelType);
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of FieldEight")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("with complex sub-structure");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("test-model.FieldEight");
                    assertThat(attribute.getExtensionUrl()).isEmpty();
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of FieldEight")
                            .isEqualTo("FieldEight");
                    assertThat(attribute.getMin()).as("min of FieldEight").isZero();
                    assertThat(attribute.getMax()).as("max of FieldEight").isEqualTo(Child.MAX_UNLIMITED);
                    assertThat(attribute.getModelTypes())
                            .as("model types of FieldEight")
                            .containsOnly(subModelType);
                    assertThat(attribute.getShortDefinition()).contains("with complex sub-structure");
                    assertThat(attribute.isExtension())
                            .as("extension of FieldEight")
                            .isFalse();
                    assertThat(attribute.isModifier())
                            .as("modifier of FieldEight")
                            .isFalse();
                });
    }

    @Test
    void test_ProfileWithoutExtensions_MustTransferClassInformation()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0009.tgz");
        final var typeInformation = buildTypeInformationFor(
                "http://fhlintstone.org/test/pkg0009/test-patient", "name.space", "TestPatient");
        assertThat(typeInformation).get().satisfies(info -> {
            assertThat(info.getClassAnnotation()).get().isEqualTo(ClassAnnotation.RESOURCE);
            assertThat(info.getParentTypeName()).get().isEqualTo(ClassName.get(Patient.class));
            assertThat(info.getResourceURI()).isEqualTo(URI.create("http://fhlintstone.org/test/pkg0009/test-patient"));
            assertThat(info.getTypeName()).isEqualTo(ClassName.get("name.space", "TestPatient"));
            assertThat(info.isGenerated()).isTrue();
        });
    }

    @Test
    void test_ProfileWithoutExtensions_MustNotGenerateAttributes()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0009.tgz");
        final var typeInformation = buildTypeInformationFor(
                "http://fhlintstone.org/test/pkg0009/test-patient", "name.space", "TestPatient");
        assertThat(typeInformation).get().satisfies(info -> {
            assertThat(info.getAttributes()).isEmpty();
        });
    }

    @Test
    void test_ProfileWithSimpleExtensions_MustGenerateAttributes_ForStringExtension()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0010.tgz");
        final var typeInformation = buildTypeInformationFor(
                "http://fhlintstone.org/test/pkg0010/test-patient", "name.space", "TestPatient");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("stringExt"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of stringExt")
                            .isEqualTo(TypeName.get(StringType.class));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of stringExt")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("The formal definition of the String Extension.");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("Patient.extension:stringExt");
                    assertThat(attribute.getExtensionUrl())
                            .as("extension URL of stringExt")
                            .contains("http://fhlintstone.org/test/pkg0010/test-extension-string");
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of stringExt")
                            .isEqualTo("stringExt");
                    assertThat(attribute.getMin()).as("min of stringExt").isZero();
                    assertThat(attribute.getMax()).as("max of stringExt").isEqualTo(Child.MAX_UNLIMITED);
                    assertThat(attribute.getModelTypes())
                            .as("model types of stringExt")
                            .containsOnly(TypeName.get(StringType.class));
                    assertThat(attribute.getShortDefinition()).contains("Short: String");
                    assertThat(attribute.isExtension())
                            .as("extension of stringExt")
                            .isTrue();
                    assertThat(attribute.isModifier())
                            .as("modifier of stringExt")
                            .isFalse();
                });
    }

    @Test
    void test_ProfileWithSimpleExtensions_MustGenerateAttributes_ForDateExtension()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0010.tgz");
        final var typeInformation = buildTypeInformationFor(
                "http://fhlintstone.org/test/pkg0010/test-patient", "name.space", "TestPatient");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("dateExt"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of dateExt")
                            .isEqualTo(TypeName.get(DateType.class));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of dateExt")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("The formal definition of the Date Extension.");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("Patient.extension:dateExt");
                    assertThat(attribute.getExtensionUrl())
                            .as("extension URL of dateExt")
                            .contains("http://fhlintstone.org/test/pkg0010/test-extension-date");
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of dateExt")
                            .isEqualTo("dateExt");
                    assertThat(attribute.getMin()).as("min of dateExt").isZero();
                    assertThat(attribute.getMax()).as("max of dateExt").isEqualTo(1);
                    assertThat(attribute.getModelTypes())
                            .as("model types of dateExt")
                            .containsOnly(TypeName.get(DateType.class));
                    assertThat(attribute.getShortDefinition()).contains("Short: Date");
                    assertThat(attribute.isExtension())
                            .as("extension of dateExt")
                            .isTrue();
                    assertThat(attribute.isModifier()).as("modifier of dateExt").isFalse();
                });
    }

    @Test
    void test_ProfileWithSimpleExtensions_MustGenerateAttributes_ForIntegerExtension()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0010.tgz");
        final var typeInformation = buildTypeInformationFor(
                "http://fhlintstone.org/test/pkg0010/test-patient", "name.space", "TestPatient");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("integerExt"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of integerExt")
                            .isEqualTo(TypeName.get(IntegerType.class));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of integerExt")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("The formal definition of the Integer Extension.");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("Patient.extension:integerExt");
                    assertThat(attribute.getExtensionUrl())
                            .as("extension URL of integerExt")
                            .contains("http://fhlintstone.org/test/pkg0010/test-extension-integer");
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of integerExt")
                            .isEqualTo("integerExt");
                    assertThat(attribute.getMin()).as("min of integerExt").isOne();
                    assertThat(attribute.getMax()).as("max of integerExt").isEqualTo(Child.MAX_UNLIMITED);
                    assertThat(attribute.getModelTypes())
                            .as("model types of integerExt")
                            .containsOnly(TypeName.get(IntegerType.class));
                    assertThat(attribute.getShortDefinition()).contains("Short: Integer");
                    assertThat(attribute.isExtension())
                            .as("extension of integerExt")
                            .isTrue();
                    assertThat(attribute.isModifier())
                            .as("modifier of integerExt")
                            .isFalse();
                });
    }

    @Test
    void test_ProfileWithSimpleExtensions_MustGenerateAttributes_ForBooleanExtension()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0010.tgz");
        final var typeInformation = buildTypeInformationFor(
                "http://fhlintstone.org/test/pkg0010/test-patient", "name.space", "TestPatient");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("booleanExt"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of booleanExt")
                            .isEqualTo(TypeName.get(BooleanType.class));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of booleanExt")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("The formal definition of the Boolean Extension.");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("Patient.extension:booleanExt");
                    assertThat(attribute.getExtensionUrl())
                            .as("extension URL of booleanExt")
                            .contains("http://fhlintstone.org/test/pkg0010/test-extension-boolean");
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of booleanExt")
                            .isEqualTo("booleanExt");
                    assertThat(attribute.getMin()).as("min of booleanExt").isOne();
                    assertThat(attribute.getMax()).as("max of booleanExt").isOne();
                    assertThat(attribute.getModelTypes())
                            .as("model types of booleanExt")
                            .containsOnly(TypeName.get(BooleanType.class));
                    assertThat(attribute.getShortDefinition()).contains("Short: Boolean");
                    assertThat(attribute.isExtension())
                            .as("extension of booleanExt")
                            .isTrue();
                    assertThat(attribute.isModifier())
                            .as("modifier of booleanExt")
                            .isFalse();
                });
    }

    @Test
    void test_ProfileWithComplexExtensions_MustGenerateAttributes_ForSingleExtension()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0011.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0011/test-patient",
                        "TestPatient",
                        "http://fhlintstone.org/test/pkg0011/test-extension-single",
                        "TestSingleExtension",
                        "http://fhlintstone.org/test/pkg0011/test-extension-multiple",
                        "TestMultipleExtension"),
                "http://fhlintstone.org/test/pkg0011/test-patient");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("singleExt"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of singleExt")
                            .isEqualTo(ClassName.get("name.space", "TestSingleExtension"));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of singleExt")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("The formal definition of the Single Extension.");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("Patient.extension:singleExt");
                    assertThat(attribute.getExtensionUrl())
                            .as("extension URL of singleExt")
                            .contains("http://fhlintstone.org/test/pkg0011/test-extension-single");
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of singleExt")
                            .isEqualTo("singleExt");
                    assertThat(attribute.getMin()).as("min of singleExt").isZero();
                    assertThat(attribute.getMax()).as("max of singleExt").isOne();
                    assertThat(attribute.getModelTypes())
                            .as("model types of singleExt")
                            .containsOnly(ClassName.get("name.space", "TestSingleExtension"));
                    assertThat(attribute.getShortDefinition()).contains("Short: Single");
                    assertThat(attribute.isExtension())
                            .as("extension of singleExt")
                            .isTrue();
                    assertThat(attribute.isModifier())
                            .as("modifier of singleExt")
                            .isFalse();
                });
    }

    @Test
    void test_ProfileWithComplexExtensions_MustGenerateAttributes_ForMultipleExtension()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0011.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0011/test-patient",
                        "TestPatient",
                        "http://fhlintstone.org/test/pkg0011/test-extension-single",
                        "TestSingleExtension",
                        "http://fhlintstone.org/test/pkg0011/test-extension-multiple",
                        "TestMultipleExtension"),
                "http://fhlintstone.org/test/pkg0011/test-patient");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("multipleExt"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of multipleExt")
                            .isEqualTo(ClassName.get("name.space", "TestMultipleExtension"));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of multipleExt")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("The formal definition of the Multiple Extension.");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("Patient.extension:multipleExt");
                    assertThat(attribute.getExtensionUrl())
                            .as("extension URL of multipleExt")
                            .contains("http://fhlintstone.org/test/pkg0011/test-extension-multiple");
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of multipleExt")
                            .isEqualTo("multipleExt");
                    assertThat(attribute.getMin()).as("min of multipleExt").isZero();
                    assertThat(attribute.getMax()).as("max of multipleExt").isEqualTo(Child.MAX_UNLIMITED);
                    assertThat(attribute.getModelTypes())
                            .as("model types of multipleExt")
                            .containsOnly(ClassName.get("name.space", "TestMultipleExtension"));
                    assertThat(attribute.getShortDefinition()).contains("Short: Multiple");
                    assertThat(attribute.isExtension())
                            .as("extension of multipleExt")
                            .isTrue();
                    assertThat(attribute.isModifier())
                            .as("modifier of multipleExt")
                            .isFalse();
                });
    }

    @Test
    void test_ProfileWithComplexExtensions_MustGenerateExtensionAttributes_ForStringField()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0011.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0011/test-patient",
                        "TestPatient",
                        "http://fhlintstone.org/test/pkg0011/test-extension-single",
                        "TestSingleExtension",
                        "http://fhlintstone.org/test/pkg0011/test-extension-multiple",
                        "TestMultipleExtension"),
                "http://fhlintstone.org/test/pkg0011/test-extension-single");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("fieldOne"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of singleExt")
                            .isEqualTo(ClassName.get(StringType.class));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of fieldOne")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("The formal definition of fieldOne.");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("Extension.extension:fieldOne");
                    assertThat(attribute.getExtensionUrl())
                            .as("extension URL of fieldOne")
                            .contains("fieldOne");
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of fieldOne")
                            .isEqualTo("fieldOne");
                    assertThat(attribute.getMin()).as("min of fieldOne").isZero();
                    assertThat(attribute.getMax()).as("max of fieldOne").isEqualTo(Child.MAX_UNLIMITED);
                    assertThat(attribute.getModelTypes())
                            .as("model types of fieldOne")
                            .containsOnly(ClassName.get(StringType.class));
                    assertThat(attribute.getShortDefinition()).contains("Field: One");
                    assertThat(attribute.isExtension())
                            .as("extension of fieldOne")
                            .isTrue();
                    assertThat(attribute.isModifier())
                            .as("modifier of fieldOne")
                            .isFalse();
                });
    }

    @Test
    void test_ProfileWithComplexExtensions_MustGenerateExtensionAttributes_ForDateField()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0011.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0011/test-patient",
                        "TestPatient",
                        "http://fhlintstone.org/test/pkg0011/test-extension-single",
                        "TestSingleExtension",
                        "http://fhlintstone.org/test/pkg0011/test-extension-multiple",
                        "TestMultipleExtension"),
                "http://fhlintstone.org/test/pkg0011/test-extension-single");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("fieldTwo"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of singleExt")
                            .isEqualTo(ClassName.get(DateType.class));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of fieldTwo")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("The formal definition of fieldTwo.");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("Extension.extension:fieldTwo");
                    assertThat(attribute.getExtensionUrl())
                            .as("extension URL of fieldTwo")
                            .contains("fieldTwo");
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of fieldTwo")
                            .isEqualTo("fieldTwo");
                    assertThat(attribute.getMin()).as("min of fieldTwo").isZero();
                    assertThat(attribute.getMax()).as("max of fieldTwo").isOne();
                    assertThat(attribute.getModelTypes())
                            .as("model types of fieldTwo")
                            .containsOnly(ClassName.get(DateType.class));
                    assertThat(attribute.getShortDefinition()).contains("Field: Two");
                    assertThat(attribute.isExtension())
                            .as("extension of fieldTwo")
                            .isTrue();
                    assertThat(attribute.isModifier())
                            .as("modifier of fieldTwo")
                            .isFalse();
                });
    }

    @Test
    void test_ProfileWithComplexExtensions_MustGenerateExtensionAttributes_ForIntegerField()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0011.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0011/test-patient",
                        "TestPatient",
                        "http://fhlintstone.org/test/pkg0011/test-extension-single",
                        "TestSingleExtension",
                        "http://fhlintstone.org/test/pkg0011/test-extension-multiple",
                        "TestMultipleExtension"),
                "http://fhlintstone.org/test/pkg0011/test-extension-single");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("fieldThree"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of singleExt")
                            .isEqualTo(ClassName.get(IntegerType.class));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of fieldThree")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("The formal definition of fieldThree.");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("Extension.extension:fieldThree");
                    assertThat(attribute.getExtensionUrl())
                            .as("extension URL of fieldThree")
                            .contains("fieldThree");
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of fieldThree")
                            .isEqualTo("fieldThree");
                    assertThat(attribute.getMin()).as("min of fieldThree").isOne();
                    assertThat(attribute.getMax()).as("max of fieldThree").isEqualTo(Child.MAX_UNLIMITED);
                    assertThat(attribute.getModelTypes())
                            .as("model types of fieldThree")
                            .containsOnly(ClassName.get(IntegerType.class));
                    assertThat(attribute.getShortDefinition()).contains("Field: Three");
                    assertThat(attribute.isExtension())
                            .as("extension of fieldThree")
                            .isTrue();
                    assertThat(attribute.isModifier())
                            .as("modifier of fieldThree")
                            .isFalse();
                });
    }

    @Test
    void test_ProfileWithComplexExtensions_MustGenerateExtensionAttributes_ForBooleanField()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0011.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0011/test-patient",
                        "TestPatient",
                        "http://fhlintstone.org/test/pkg0011/test-extension-single",
                        "TestSingleExtension",
                        "http://fhlintstone.org/test/pkg0011/test-extension-multiple",
                        "TestMultipleExtension"),
                "http://fhlintstone.org/test/pkg0011/test-extension-single");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("fieldFour"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of singleExt")
                            .isEqualTo(ClassName.get(BooleanType.class));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of fieldFour")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("The formal definition of fieldFour.");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("Extension.extension:fieldFour");
                    assertThat(attribute.getExtensionUrl())
                            .as("extension URL of fieldFour")
                            .contains("fieldFour");
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of fieldFour")
                            .isEqualTo("fieldFour");
                    assertThat(attribute.getMin()).as("min of fieldFour").isOne();
                    assertThat(attribute.getMax()).as("max of fieldFour").isOne();
                    assertThat(attribute.getModelTypes())
                            .as("model types of fieldFour")
                            .containsOnly(ClassName.get(BooleanType.class));
                    assertThat(attribute.getShortDefinition()).contains("Field: Four");
                    assertThat(attribute.isExtension())
                            .as("extension of fieldFour")
                            .isTrue();
                    assertThat(attribute.isModifier())
                            .as("modifier of fieldFour")
                            .isFalse();
                });
    }

    @Test
    void test_ProfileWithComplexExtensions_MustGenerateExtensionAttributes_ForPeriodField()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0011.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0011/test-patient",
                        "TestPatient",
                        "http://fhlintstone.org/test/pkg0011/test-extension-single",
                        "TestSingleExtension",
                        "http://fhlintstone.org/test/pkg0011/test-extension-multiple",
                        "TestMultipleExtension"),
                "http://fhlintstone.org/test/pkg0011/test-extension-multiple");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("fieldFive"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of singleExt")
                            .isEqualTo(ClassName.get(Period.class));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of fieldFive")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("The formal definition of fieldFive.");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("Extension.extension:fieldFive");
                    assertThat(attribute.getExtensionUrl())
                            .as("extension URL of fieldFive")
                            .contains("fieldFive");
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of fieldFive")
                            .isEqualTo("fieldFive");
                    assertThat(attribute.getMin()).as("min of fieldFive").isZero();
                    assertThat(attribute.getMax()).as("max of fieldFive").isEqualTo(Child.MAX_UNLIMITED);
                    assertThat(attribute.getModelTypes())
                            .as("model types of fieldFive")
                            .containsOnly(ClassName.get(Period.class));
                    assertThat(attribute.getShortDefinition()).contains("Field: Five");
                    assertThat(attribute.isExtension())
                            .as("extension of fieldFive")
                            .isTrue();
                    assertThat(attribute.isModifier())
                            .as("modifier of fieldFive")
                            .isFalse();
                });
    }

    @Test
    void test_ProfileWithComplexExtensions_MustGenerateExtensionAttributes_ForCodingField()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0011.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0011/test-patient",
                        "TestPatient",
                        "http://fhlintstone.org/test/pkg0011/test-extension-single",
                        "TestSingleExtension",
                        "http://fhlintstone.org/test/pkg0011/test-extension-multiple",
                        "TestMultipleExtension"),
                "http://fhlintstone.org/test/pkg0011/test-extension-multiple");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("fieldSix"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of singleExt")
                            .isEqualTo(ClassName.get(Coding.class));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of fieldSix")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("The formal definition of fieldSix.");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("Extension.extension:fieldSix");
                    assertThat(attribute.getExtensionUrl())
                            .as("extension URL of fieldSix")
                            .contains("fieldSix");
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of fieldSix")
                            .isEqualTo("fieldSix");
                    assertThat(attribute.getMin()).as("min of fieldSix").isZero();
                    assertThat(attribute.getMax()).as("max of fieldSix").isOne();
                    assertThat(attribute.getModelTypes())
                            .as("model types of fieldSix")
                            .containsOnly(ClassName.get(Coding.class));
                    assertThat(attribute.getShortDefinition()).contains("Field: Six");
                    assertThat(attribute.isExtension())
                            .as("extension of fieldSix")
                            .isTrue();
                    assertThat(attribute.isModifier())
                            .as("modifier of fieldSix")
                            .isFalse();
                });
    }

    @Test
    void test_ProfileWithComplexExtensions_MustGenerateExtensionAttributes_ForCodeableConceptField()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0011.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0011/test-patient",
                        "TestPatient",
                        "http://fhlintstone.org/test/pkg0011/test-extension-single",
                        "TestSingleExtension",
                        "http://fhlintstone.org/test/pkg0011/test-extension-multiple",
                        "TestMultipleExtension"),
                "http://fhlintstone.org/test/pkg0011/test-extension-multiple");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("fieldSeven"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of singleExt")
                            .isEqualTo(ClassName.get(CodeableConcept.class));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of fieldSeven")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("The formal definition of fieldSeven.");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("Extension.extension:fieldSeven");
                    assertThat(attribute.getExtensionUrl())
                            .as("extension URL of fieldSeven")
                            .contains("fieldSeven");
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of fieldSeven")
                            .isEqualTo("fieldSeven");
                    assertThat(attribute.getMin()).as("min of fieldSeven").isOne();
                    assertThat(attribute.getMax()).as("max of fieldSeven").isEqualTo(Child.MAX_UNLIMITED);
                    assertThat(attribute.getModelTypes())
                            .as("model types of fieldSeven")
                            .containsOnly(ClassName.get(CodeableConcept.class));
                    assertThat(attribute.getShortDefinition()).contains("Field: Seven");
                    assertThat(attribute.isExtension())
                            .as("extension of fieldSeven")
                            .isTrue();
                    assertThat(attribute.isModifier())
                            .as("modifier of fieldSeven")
                            .isFalse();
                });
    }

    @Test
    void test_ProfileWithComplexExtensions_MustGenerateExtensionAttributes_ForQuantityField()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0011.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0011/test-patient",
                        "TestPatient",
                        "http://fhlintstone.org/test/pkg0011/test-extension-single",
                        "TestSingleExtension",
                        "http://fhlintstone.org/test/pkg0011/test-extension-multiple",
                        "TestMultipleExtension"),
                "http://fhlintstone.org/test/pkg0011/test-extension-multiple");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("fieldEight"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of singleExt")
                            .isEqualTo(ClassName.get(Quantity.class));
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of fieldEight")
                            .isEmpty();
                    assertThat(attribute.getDefinition()).contains("The formal definition of fieldEight.");
                    assertThat(attribute.getElement()).isNotNull();
                    assertThat(attribute.getElementId()).isEqualTo("Extension.extension:fieldEight");
                    assertThat(attribute.getExtensionUrl())
                            .as("extension URL of fieldEight")
                            .contains("fieldEight");
                    assertThat(attribute.getFhirName())
                            .as("FHIR name of fieldEight")
                            .isEqualTo("fieldEight");
                    assertThat(attribute.getMin()).as("min of fieldEight").isOne();
                    assertThat(attribute.getMax()).as("max of fieldEight").isOne();
                    assertThat(attribute.getModelTypes())
                            .as("model types of fieldEight")
                            .containsOnly(ClassName.get(Quantity.class));
                    assertThat(attribute.getShortDefinition()).contains("Field: Eight");
                    assertThat(attribute.isExtension())
                            .as("extension of fieldEight")
                            .isTrue();
                    assertThat(attribute.isModifier())
                            .as("modifier of fieldEight")
                            .isFalse();
                });
    }

    @Test
    void test_ProfileWithValueSetBinding_MustGenerateAttribute_WithValueSetReference()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0017.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of("http://fhlintstone.org/test/pkg0017/test-extension", "TestExtension"),
                "http://fhlintstone.org/test/pkg0017/test-extension");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("letter"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getBindingValueSet())
                            .as("binding of letter")
                            .contains("http://fhlintstone.org/test/pkg0017/letters");
                });
    }

    @Test
    void test_ProfileWithValueSetBinding_MustChangeAttributeName_WhenIsJavaKeyword()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0017.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of("http://fhlintstone.org/test/pkg0017/test-extension", "TestExtension"),
                "http://fhlintstone.org/test/pkg0017/test-extension");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("_class"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getFhirName()).as("FHIR name of class").isEqualTo("class");
                });
    }

    @Test
    void test_ProfileWithMultiTypeElement_MustSelectTypes_ForSimpleExtension()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0018.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0018/test-patient",
                        "TestPatient",
                        "http://fhlintstone.org/test/pkg0018/test-extension-complex",
                        "TestExtensionComplex"),
                "http://fhlintstone.org/test/pkg0018/test-patient");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("simple"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of simple extension")
                            .isEqualTo(ClassName.get(Type.class));
                    assertThat(attribute.getModelTypes())
                            .as("model types of fieldEight")
                            .containsOnly(
                                    ClassName.get(StringType.class),
                                    ClassName.get(DateTimeType.class),
                                    ClassName.get(BooleanType.class));
                });
    }

    @Test
    void test_ProfileWithMultiTypeElement_MustSelectTypes_ForComplexExtension()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0018.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0018/test-patient",
                        "TestPatient",
                        "http://fhlintstone.org/test/pkg0018/test-extension-complex",
                        "TestExtensionComplex"),
                "http://fhlintstone.org/test/pkg0018/test-extension-complex");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes)
                .filteredOn(a -> a.getJavaName().equals("data"))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of simple extension")
                            .isEqualTo(ClassName.get(Type.class));
                    assertThat(attribute.getModelTypes())
                            .as("model types of fieldEight")
                            .containsOnly(
                                    ClassName.get(StringType.class),
                                    ClassName.get(DateTimeType.class),
                                    ClassName.get(BooleanType.class));
                });
    }

    @Test
    void test_InInheritanceHierarchy_MustAssignExtensionsToCorrectClass_CheckParent()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0019.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0019/test-patient-parent",
                        "TestPatientParent",
                        "http://fhlintstone.org/test/pkg0019/test-patient-child",
                        "TestExtensionChild"),
                "http://fhlintstone.org/test/pkg0019/test-patient-parent");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes).hasSize(1).allSatisfy(attribute -> {
            assertThat(attribute.getJavaName()).as("Java name of extension").isEqualTo("extParent");
            assertThat(attribute.getFhirName()).as("FHIR name of extension").isEqualTo("extParent");
        });
    }

    @Test
    void test_InInheritanceHierarchy_MustAssignExtensionsToCorrectClass_CheckChild()
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0019.tgz");
        final var typeInformation = buildTypeInformationFor(
                "name.space",
                Map.of(
                        "http://fhlintstone.org/test/pkg0019/test-patient-parent",
                        "TestPatientParent",
                        "http://fhlintstone.org/test/pkg0019/test-patient-child",
                        "TestExtensionChild"),
                "http://fhlintstone.org/test/pkg0019/test-patient-child");
        final var attributes = typeInformation.orElseThrow().getAttributes();
        assertThat(attributes).hasSize(1).allSatisfy(attribute -> {
            assertThat(attribute.getJavaName()).as("Java name of extension").isEqualTo("extChild");
            assertThat(attribute.getFhirName()).as("FHIR name of extension").isEqualTo("extChild");
        });
    }

    private Optional<ITypeInformation> buildTypeInformationFor(String uri, String namespace, String className)
            throws AmbiguousResourceURIException, GeneratorException {
        return buildTypeInformationFor(namespace, Map.of(uri, className), uri);
    }

    private Optional<ITypeInformation> buildTypeInformationFor(
            String namespace, Map<String, String> uriToClassNameMap, String target)
            throws AmbiguousResourceURIException, GeneratorException {
        final var classConfigurations = new ArrayList<StructureDefinitionClassConfiguration>();
        for (final var entry : uriToClassNameMap.entrySet()) {
            final var structureDefinitionURI = URI.create(entry.getKey());
            final var classConfiguration = StructureDefinitionClassConfiguration.builder()
                    .withStructureDefinition(structureDefinitionURI)
                    .withInstantiation(StructureClassInstantiation.DEFAULT)
                    .withClassName(entry.getValue())
                    .build();
            classConfigurations.add(classConfiguration);
        }
        final var configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withDefaultNamespace(Optional.of(namespace))
                .withStructureDefinitionClasses(classConfigurations)
                .build();
        this.generatedTypeNameRegistry.setConfiguration(configuration);

        final var targetURI = URI.create(target);
        final var targetResource =
                this.packageRegistry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, targetURI);
        final var dependencyNode = DependencyNode.builder()
                .withResourceURI(targetURI)
                .withResourceType(Optional.of(FhirResourceType.STRUCTURE_DEFINITION))
                .withResource(targetResource)
                .build();
        return this.builder.buildTypeInformation(configuration, dependencyNode);
    }

    private void registerFile(String fileName) throws PackageFileException {
        this.packageRegistry.register(new File(String.format("target/maven-shared-archive-resources/%s", fileName)));
    }
}
