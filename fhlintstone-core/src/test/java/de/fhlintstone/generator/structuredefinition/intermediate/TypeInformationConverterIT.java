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
package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.assertj.core.api.Assertions.assertThat;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.config.api.IStructureDefinitionRule;
import de.fhlintstone.config.api.StructureClassInstantiation;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.fhir.IStructureDefinitionIntrospector;
import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.fhir.StructureDefinitionIntrospector;
import de.fhlintstone.fhir.dependencies.DependencyNode;
import de.fhlintstone.fhir.elements.ElementTreeBuilder;
import de.fhlintstone.fhir.elements.IElementTreeBuilder;
import de.fhlintstone.generator.GeneratedTypeNameRegistry;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.generator.structuredefinition.code.ITopLevelClass;
import de.fhlintstone.generator.structuredefinition.intermediate.MockConfigurationSupport.TestConfiguration;
import de.fhlintstone.generator.structuredefinition.intermediate.MockConfigurationSupport.TestNestedClassRule;
import de.fhlintstone.generator.structuredefinition.intermediate.MockConfigurationSupport.TestStructureDefinitionRule;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.PackageFileException;
import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.process.ContextProvider;
import de.fhlintstone.process.IContextProvider;
import java.io.File;
import java.net.URI;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.Enumeration;
import org.hl7.fhir.r4.model.Enumerations.AdministrativeGender;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@Tag("IntegrationTest")
@Disabled
class TypeInformationConverterIT {

    static IContextProvider contextProvider;
    static IResourceUtilities resourceUtilities;
    static IAccessorProvider accessorProvider;
    static IFrameworkTypeLocator frameworkTypeLocator;
    static IPackageRegistry packageRegistry;

    IStructureDefinitionIntrospector structureDefinitionIntrospector;
    IGeneratedTypeNameRegistry generatedTypeNameRegistry;
    ITypeMapper typeMapper;
    IElementTreeBuilder elementTreeBuilder;
    ITypeInformationStore typeInformationStore;
    ITypeInformationBuilder typeInformationBuilder;

    MockitoSession mockito;

    TypeInformationConverter converter;

    @BeforeAll
    static void loadPackages() throws PackageFileException {
        // loading the packages takes a really long time, so this is only done once for the entire test class
        contextProvider = new ContextProvider();
        contextProvider.setFhirVersion(FhirVersionEnum.R4);
        resourceUtilities = new ResourceUtilities();
        packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);
        accessorProvider = new AccessorProvider(contextProvider, packageRegistry);
        frameworkTypeLocator = new LocatorSelector(contextProvider);
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0008.tgz");
        registerFile("test-data-pkg0009.tgz");
        registerFile("test-data-pkg0010.tgz");
        registerFile("test-data-pkg0011.tgz");
        registerFile("test-data-pkg0017.tgz");
        registerFile("test-data-pkg0018.tgz");
        registerFile("test-data-pkg0019.tgz");
        registerFile("test-data-pkg0020.tgz");
        registerFile("test-data-pkg0021.tgz");
        registerFile("test-data-pkg0022.tgz");
        registerFile("test-data-pkg0023.tgz");
        registerFile("test-data-pkg0025.tgz");
    }

    private static void registerFile(String fileName) throws PackageFileException {
        packageRegistry.register(new File(String.format("target/maven-shared-archive-resources/%s", fileName)));
    }

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.structureDefinitionIntrospector =
                new StructureDefinitionIntrospector(accessorProvider, packageRegistry, frameworkTypeLocator);
        this.generatedTypeNameRegistry = new GeneratedTypeNameRegistry();
        this.elementTreeBuilder =
                new ElementTreeBuilder(accessorProvider, this.structureDefinitionIntrospector, frameworkTypeLocator);
        this.typeInformationStore = new TypeInformationStore(this.generatedTypeNameRegistry);
        this.typeInformationBuilder = new TypeInformationBuilder(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                this.structureDefinitionIntrospector,
                this.typeInformationStore,
                this.elementTreeBuilder);
        this.typeMapper = new TypeMapper(
                frameworkTypeLocator,
                this.generatedTypeNameRegistry,
                this.typeInformationStore,
                this.structureDefinitionIntrospector);
        this.converter =
                new TypeInformationConverter(frameworkTypeLocator, this.generatedTypeNameRegistry, this.typeMapper);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_CustomLogicalModel_MustTransferClassInformation() throws GeneratorException {
        final var topLevelClass = buildClassFor("pkg0008", "test-model");
        assertThat(topLevelClass.getClassAnnotation()).isEmpty();
        assertThat(topLevelClass.getSuperclassName()).isEqualTo(ClassName.get(Element.class));
        assertThat(topLevelClass.getClassName()).isEqualTo(ClassName.get("name.space", "TestModel"));
    }

    @Test
    void test_ProfileWithoutExtensions_MustTransferClassInformation() throws GeneratorException {
        final var topLevelClass = buildClassFor("pkg0009", "test-patient");
        assertThat(topLevelClass.getClassAnnotation()).get().isEqualTo(ClassAnnotation.RESOURCE);
        assertThat(topLevelClass.getSuperclassName()).isEqualTo(ClassName.get(Patient.class));
        assertThat(topLevelClass.getClassName()).isEqualTo(ClassName.get("name.space", "TestPatient"));
    }

    @ParameterizedTest
    @CsvSource({
        "pkg0008, test-model                , FieldOne   , org.hl7.fhir.r4.model.StringType     , true ",
        "pkg0008, test-model                , FieldTwo   , org.hl7.fhir.r4.model.DateType       , true ",
        "pkg0008, test-model                , FieldThree , org.hl7.fhir.r4.model.IntegerType    , true ",
        "pkg0008, test-model                , FieldFour  , org.hl7.fhir.r4.model.BooleanType    , true ",
        "pkg0008, test-model                , FieldFive  , name.space.TestModel.FieldFiveType   , false",
        "pkg0008, test-model                , FieldEight , name.space.TestSubModel              , false",
        "pkg0010, test-patient              , stringExt  , org.hl7.fhir.r4.model.StringType     , true ",
        "pkg0010, test-patient              , dateExt    , org.hl7.fhir.r4.model.DateType       , true ",
        "pkg0010, test-patient              , integerExt , org.hl7.fhir.r4.model.IntegerType    , true ",
        "pkg0010, test-patient              , booleanExt , org.hl7.fhir.r4.model.BooleanType    , true ",
        "pkg0011, test-patient              , singleExt  , name.space.TestSingleExtension       , false",
        "pkg0011, test-patient              , multipleExt, name.space.TestMultipleExtension     , false",
        "pkg0011, test-extension-single     , fieldOne   , org.hl7.fhir.r4.model.StringType     , true ",
        "pkg0011, test-extension-single     , fieldTwo   , org.hl7.fhir.r4.model.DateType       , true ",
        "pkg0011, test-extension-single     , fieldThree , org.hl7.fhir.r4.model.IntegerType    , true ",
        "pkg0011, test-extension-single     , fieldFour  , org.hl7.fhir.r4.model.BooleanType    , true ",
        "pkg0011, test-extension-multiple   , fieldFive  , org.hl7.fhir.r4.model.Period         , false",
        "pkg0011, test-extension-multiple   , fieldSix   , org.hl7.fhir.r4.model.Coding         , false",
        "pkg0011, test-extension-multiple   , fieldSeven , org.hl7.fhir.r4.model.CodeableConcept, false",
        "pkg0011, test-extension-multiple   , fieldEight , org.hl7.fhir.r4.model.Quantity       , false",
        "pkg0018, test-patient              , simple     , org.hl7.fhir.r4.model.Type           , false",
        "pkg0018, test-extension-complex    , data       , org.hl7.fhir.r4.model.Type           , false",
        "pkg0022, test-patient              , levelOne   , name.space.TestExtensionLevelOne     , false",
        "pkg0022, test-extension-level-one  , stringField, org.hl7.fhir.r4.model.StringType     , true ",
        "pkg0022, test-extension-level-one  , levelTwo   , name.space.TestExtensionLevelTwo     , false",
        "pkg0022, test-extension-level-two  , stringField, org.hl7.fhir.r4.model.StringType     , true ",
        "pkg0022, test-extension-level-two  , levelThree , name.space.TestExtensionLevelThree   , false",
        "pkg0022, test-extension-level-three, stringField, org.hl7.fhir.r4.model.StringType     , true ",
    })
    void test_AttributeType_SingleType(
            String packageName,
            String relativeType,
            String attributeName,
            String expectedType,
            boolean expectedDerivedFromPT)
            throws GeneratorException {
        final var topLevelClass = buildClassFor(packageName, relativeType);
        assertThat(topLevelClass.getAttributes())
                .filteredOn(a -> a.getFhirName().equals(attributeName))
                .hasSize(1)
                .allSatisfy(attribute -> {
                    assertThat(attribute.getAttributeType())
                            .as("type of attribute %s", attributeName)
                            .hasToString(expectedType);
                    assertThat(attribute.isDerivedFromPrimitiveType())
                            .as("attribute %s derived from PrimitiveType", attributeName)
                            .isEqualTo(expectedDerivedFromPT);
                });
    }

    @ParameterizedTest
    @CsvSource({
        "pkg0018, test-patient          , simple , 3 , string   , http://hl7.org/fhir/StructureDefinition/string   , org.hl7.fhir.r4.model.StringType   ",
        "pkg0018, test-patient          , simple , 3 , dateTime , http://hl7.org/fhir/StructureDefinition/dateTime , org.hl7.fhir.r4.model.DateTimeType ",
        "pkg0018, test-patient          , simple , 3 , boolean  , http://hl7.org/fhir/StructureDefinition/boolean  , org.hl7.fhir.r4.model.BooleanType  ",
        "pkg0018, test-extension-complex, data   , 3 , string   , http://hl7.org/fhir/StructureDefinition/string   , org.hl7.fhir.r4.model.StringType   ",
        "pkg0018, test-extension-complex, data   , 3 , dateTime , http://hl7.org/fhir/StructureDefinition/dateTime , org.hl7.fhir.r4.model.DateTimeType ",
        "pkg0018, test-extension-complex, data   , 3 , boolean  , http://hl7.org/fhir/StructureDefinition/boolean  , org.hl7.fhir.r4.model.BooleanType  ",
    })
    void test_MappedAttributeType_MultipleTypes(
            String packageName,
            String relativeType,
            String attributeName,
            int expectedTypeCount,
            String expectedTypeCode,
            String expectedTypeCodeURI,
            String expectedType)
            throws GeneratorException {
        final var topLevelClass = buildClassFor(packageName, relativeType);
        assertThat(topLevelClass.getAttributes())
                .filteredOn(a -> a.getFhirName().equals(attributeName))
                .singleElement()
                .satisfies(attribute -> {
                    // this test passes each attribute multiple times - ideally exactly as many times as there are model
                    // types (expectedTypeCount) so that every model type is covered by one of the passes
                    assertThat(attribute.getMappedTypes())
                            .hasSize(expectedTypeCount)
                            .anySatisfy(mappedType -> {
                                assertThat(mappedType.getTypeCode())
                                        .as("model type code of attribute %s", attributeName)
                                        .contains(expectedTypeCode);
                                assertThat(mappedType.getTypeCodeURI())
                                        .as("model type code URI of attribute %s", attributeName)
                                        .hasToString(expectedTypeCodeURI);
                                assertThat(mappedType.getType())
                                        .as("model type of attribute %s", attributeName)
                                        .hasToString(expectedType);
                            });
                });
    }

    // ======================================================================================================
    // ==
    // == nested classes
    // ==
    // ======================================================================================================

    @Test
    void test_NestedTypeGeneration_UseTypeInParentClass() throws GeneratorException {
        final var topLevelClass = buildClassFor("pkg0008", "test-model");
        final var nestedTypeAttribute = assertThat(topLevelClass.getAttributes())
                .filteredOn(a -> a.getElementId().equals("test-model.FieldFive"))
                .singleElement()
                .actual();
        assertThat(nestedTypeAttribute.getAttributeType())
                .isEqualTo(ClassName.bestGuess("name.space.TestModel.FieldFiveType"));
    }

    @Test
    void test_NestedTypeGeneration_WithComplexExtensions() throws GeneratorException {
        final var topLevelClass = buildClassFor("pkg0020", "test-patient");
        final var nestedTypes = topLevelClass.getNestedClasses();
        assertThat(nestedTypes).size().as("number of generated nested types").isEqualTo(2);
        assertThat(nestedTypes)
                .filteredOn(t -> t.getElementId().equals("Patient.name"))
                .as("generated nested type for Patient.name")
                .singleElement()
                .satisfies(nestedNameType -> {
                    assertThat(nestedNameType.getClassName())
                            .isEqualTo(ClassName.get("name.space", "TestPatient", "ExtendedName"));
                    assertThat(nestedNameType.getClassAnnotation()).contains(ClassAnnotation.DATATYPE);
                    assertThat(nestedNameType.getSuperclassName()).isEqualTo(ClassName.get(HumanName.class));
                    assertThat(nestedNameType.isDerivedFromPrimitiveType()).isFalse();
                    assertThat(nestedNameType.getAttributes())
                            .as("attributes of nested type generated for Patient.name")
                            .singleElement()
                            .satisfies(attribute -> {
                                assertThat(attribute.getFhirName()).isEqualTo("nameExt");
                                assertThat(attribute.getElementId()).isEqualTo("Patient.name.extension:nameExt");
                                assertThat(attribute.getMin()).isZero();
                                assertThat(attribute.getMax()).isOne();
                                assertThat(attribute.getMappedTypes())
                                        .singleElement(); // no further checks at the moment
                                assertThat(attribute.isExtension()).isTrue();
                                assertThat(attribute.getExtensionUrl())
                                        .contains("http://fhlintstone.de/test/pkg0020/test-extension-name");
                                assertThat(attribute.isDerivedFromPrimitiveType())
                                        .isTrue();
                            });
                });

        assertThat(nestedTypes)
                .filteredOn(t -> t.getElementId().equals("Patient.contact"))
                .as("generated nested type for Patient.contact")
                .singleElement()
                .satisfies(nestedContactType -> {
                    assertThat(nestedContactType.getClassName())
                            .isEqualTo(ClassName.get("name.space", "TestPatient", "ExtendedContact"));
                    assertThat(nestedContactType.getClassAnnotation()).contains(ClassAnnotation.BLOCK);
                    assertThat(nestedContactType.getSuperclassName()).isEqualTo(ClassName.get(BackboneElement.class));
                    assertThat(nestedContactType.isDerivedFromPrimitiveType()).isFalse();
                    assertThat(nestedContactType.getAttributes())
                            .as("attributes of nested type generated for Patient.contact")
                            .singleElement()
                            .satisfies(attribute -> {
                                assertThat(attribute.getFhirName()).isEqualTo("contactExt");
                                assertThat(attribute.getElementId()).isEqualTo("Patient.contact.extension:contactExt");
                                assertThat(attribute.getMin()).isZero();
                                assertThat(attribute.getMax()).isOne();
                                assertThat(attribute.getMappedTypes())
                                        .singleElement(); // no further checks at the moment
                                assertThat(attribute.isExtension()).isTrue();
                                assertThat(attribute.getExtensionUrl())
                                        .contains("http://fhlintstone.de/test/pkg0020/test-extension-contact");
                                assertThat(attribute.isDerivedFromPrimitiveType())
                                        .isTrue();
                            });
                });
    }

    @Test
    void test_NestedTypeGeneration_WithExtendedPrimitiveType() throws GeneratorException {
        final var topLevelClass = buildClassFor("pkg0020", "test-address");
        final var nestedTypes = topLevelClass.getNestedClasses();
        assertThat(nestedTypes).size().as("number of generated nested types").isEqualTo(1);
        assertThat(nestedTypes)
                .filteredOn(t -> t.getElementId().equals("Address.line"))
                .as("generated nested type for Address.line")
                .singleElement()
                .satisfies(nestedLineType -> {
                    assertThat(nestedLineType.getClassName())
                            .isEqualTo(ClassName.get("name.space", "TestAddress", "ExtendedLine"));
                    assertThat(nestedLineType.getClassAnnotation()).contains(ClassAnnotation.DATATYPE);
                    assertThat(nestedLineType.getSuperclassName()).isEqualTo(ClassName.get(StringType.class));
                    assertThat(nestedLineType.isDerivedFromPrimitiveType()).isTrue();

                    assertThat(nestedLineType.getAttributes())
                            .as("attributes of nested type generated for Address.line")
                            .hasSize(2);
                    assertThat(nestedLineType.getAttributes())
                            .filteredOn(a -> a.getElementId().equals("Address.line.extension:streetName"))
                            .singleElement()
                            .satisfies(attribute -> {
                                assertThat(attribute.getFhirName()).isEqualTo("streetName");
                                assertThat(attribute.getMin()).isZero();
                                assertThat(attribute.getMax()).isOne();
                                assertThat(attribute.getMappedTypes())
                                        .singleElement(); // no further checks at the moment
                                assertThat(attribute.isExtension()).isTrue();
                                assertThat(attribute.getExtensionUrl())
                                        .contains("http://hl7.org/fhir/StructureDefinition/iso21090-ADXP-streetName");
                                assertThat(attribute.isDerivedFromPrimitiveType())
                                        .isTrue();
                            });
                    assertThat(nestedLineType.getAttributes())
                            .filteredOn(a -> a.getElementId().equals("Address.line.extension:houseNumber"))
                            .singleElement()
                            .satisfies(attribute -> {
                                assertThat(attribute.getFhirName()).isEqualTo("houseNumber");
                                assertThat(attribute.getMin()).isZero();
                                assertThat(attribute.getMax()).isOne();
                                assertThat(attribute.getMappedTypes())
                                        .singleElement(); // no further checks at the moment
                                assertThat(attribute.isExtension()).isTrue();
                                assertThat(attribute.getExtensionUrl())
                                        .contains("http://hl7.org/fhir/StructureDefinition/iso21090-ADXP-houseNumber");
                                assertThat(attribute.isDerivedFromPrimitiveType())
                                        .isTrue();
                            });
                });
    }

    @Test
    void test_NestedTypeGeneration_WithExtendedEnumeration() throws GeneratorException {
        final var topLevelClass = buildClassFor("pkg0025", "test-patient");
        final var nestedTypes = topLevelClass.getNestedClasses();
        assertThat(nestedTypes).size().as("number of generated nested types").isEqualTo(1);
        assertThat(nestedTypes)
                .filteredOn(t -> t.getElementId().equals("Patient.gender"))
                .as("generated nested type for Patient.gender")
                .singleElement()
                .satisfies(nestedGenderType -> {
                    assertThat(nestedGenderType.getClassName())
                            .isEqualTo(ClassName.get("name.space", "TestPatient", "ExtendedGender"));
                    assertThat(nestedGenderType.getClassAnnotation()).contains(ClassAnnotation.DATATYPE);
                    assertThat(nestedGenderType.getSuperclassName())
                            .isEqualTo(ParameterizedTypeName.get(Enumeration.class, AdministrativeGender.class));
                    assertThat(nestedGenderType.isDerivedFromPrimitiveType()).isTrue();
                    assertThat(nestedGenderType.getAttributes())
                            .as("attributes of nested type generated for Patient.gender")
                            .hasSize(1);
                    assertThat(nestedGenderType.getAttributes())
                            .filteredOn(a -> a.getElementId().equals("Patient.gender.extension:genderExt"))
                            .singleElement()
                            .satisfies(attribute -> {
                                assertThat(attribute.getFhirName()).isEqualTo("genderExt");
                                assertThat(attribute.getMin()).isZero();
                                assertThat(attribute.getMax()).isOne();
                                assertThat(attribute.getMappedTypes())
                                        .singleElement(); // no further checks at the moment
                                assertThat(attribute.isExtension()).isTrue();
                                assertThat(attribute.getExtensionUrl())
                                        .contains(
                                                "http://fhlintstone.de/test/pkg0025/StructureDefinition/ExtensionGenderString");
                                assertThat(attribute.isDerivedFromPrimitiveType())
                                        .isTrue();
                            });
                });
    }

    // ======================================================================================================
    // ==
    // == auxiliary stuff
    // ==
    // ======================================================================================================

    private ITopLevelClass buildClassFor(final String packageName, String relativeType) throws GeneratorException {
        Map<String, String> uriToClassNameMap;
        Optional<Consumer<TestStructureDefinitionRule.Builder>> classConfigurator = Optional.empty();
        switch (packageName) {
            case "pkg0008":
                uriToClassNameMap = Map.of(
                        "http://fhlintstone.de/test/pkg0008/test-model",
                        "TestModel",
                        "http://fhlintstone.de/test/pkg0008/test-submodel",
                        "TestSubModel");
                if (relativeType.equals("test-model")) {
                    classConfigurator = Optional.of(classConfigBuilder -> {
                        classConfigBuilder.withNestedClass(TestNestedClassRule.builder()
                                .withElementId("test-model.FieldFive")
                                .withClassName("FieldFiveType")
                                .withSuperTypeName(ClassName.bestGuess("org.hl7.fhir.r4.model.BackboneElement"))
                                .withInstantiation(StructureClassInstantiation.DEFAULT)
                                .build());
                    });
                }
                break;
            case "pkg0009":
                uriToClassNameMap = Map.of("http://fhlintstone.de/test/pkg0009/test-patient", "TestPatient");
                break;
            case "pkg0010":
                uriToClassNameMap = Map.of("http://fhlintstone.de/test/pkg0010/test-patient", "TestPatient");
                break;
            case "pkg0011":
                uriToClassNameMap = Map.of(
                        "http://fhlintstone.de/test/pkg0011/test-patient",
                        "TestPatient",
                        "http://fhlintstone.de/test/pkg0011/test-extension-single",
                        "TestSingleExtension",
                        "http://fhlintstone.de/test/pkg0011/test-extension-multiple",
                        "TestMultipleExtension");
                break;
            case "pkg0017":
                uriToClassNameMap = Map.of("http://fhlintstone.de/test/pkg0017/test-extension", "TestExtension");
                break;
            case "pkg0018":
                uriToClassNameMap = Map.of(
                        "http://fhlintstone.de/test/pkg0018/test-patient",
                        "TestPatient",
                        "http://fhlintstone.de/test/pkg0018/test-extension-complex",
                        "TestExtensionComplex");
                break;
            case "pkg0019":
                uriToClassNameMap = Map.of(
                        "http://fhlintstone.de/test/pkg0019/test-patient-parent",
                        "TestPatientParent",
                        "http://fhlintstone.de/test/pkg0019/test-patient-child",
                        "TestExtensionChild");
                break;
            case "pkg0020":
                uriToClassNameMap = Map.of(
                        "http://fhlintstone.de/test/pkg0020/test-patient",
                        "TestPatient",
                        "http://fhlintstone.de/test/pkg0020/test-address",
                        "TestAddress");
                if (relativeType.equals("test-patient")) {
                    classConfigurator = Optional.of(classConfigBuilder -> {
                        classConfigBuilder
                                .withNestedClass(TestNestedClassRule.builder()
                                        .withElementId("Patient.name")
                                        .withClassName("ExtendedName")
                                        .withSuperTypeName(ClassName.bestGuess("org.hl7.fhir.r4.model.HumanName"))
                                        .withInstantiation(StructureClassInstantiation.DEFAULT)
                                        .build())
                                .withNestedClass(TestNestedClassRule.builder()
                                        .withElementId("Patient.contact")
                                        .withClassName("ExtendedContact")
                                        .withSuperTypeName(ClassName.bestGuess("org.hl7.fhir.r4.model.BackboneElement"))
                                        .withInstantiation(StructureClassInstantiation.DEFAULT)
                                        .build());
                    });
                }
                if (relativeType.equals("test-address")) {
                    classConfigurator = Optional.of(classConfigBuilder -> {
                        classConfigBuilder.withNestedClass(TestNestedClassRule.builder()
                                .withElementId("Address.line")
                                .withClassName("ExtendedLine")
                                .withSuperTypeName(ClassName.bestGuess("org.hl7.fhir.r4.model.StringType"))
                                .withInstantiation(StructureClassInstantiation.DEFAULT)
                                .build());
                    });
                }
                break;
            case "pkg0021":
                uriToClassNameMap = Map.of(
                        "http://fhlintstone.de/test/pkg0021/test-patient",
                        "TestPatient",
                        "http://fhlintstone.de/test/pkg0021/test-extension-complex",
                        "TestComplexExtension");
                break;
            case "pkg0022":
                uriToClassNameMap = Map.of(
                        "http://fhlintstone.de/test/pkg0022/test-patient",
                        "TestPatient",
                        "http://fhlintstone.de/test/pkg0022/test-extension-level-one",
                        "TestExtensionLevelOne",
                        "http://fhlintstone.de/test/pkg0022/test-extension-level-two",
                        "TestExtensionLevelTwo",
                        "http://fhlintstone.de/test/pkg0022/test-extension-level-three",
                        "TestExtensionLevelThree");
                break;
            case "pkg0023":
                uriToClassNameMap = Map.of(
                        "http://fhlintstone.de/test/pkg0023/test-patient",
                        "TestPatient",
                        "http://fhlintstone.de/test/pkg0023/test-extension-patient",
                        "TestExtensionPatient",
                        "http://fhlintstone.de/test/pkg0023/fixed-identifier",
                        "FixedIdentifier",
                        "http://fhlintstone.de/test/pkg0023/pattern-identifier",
                        "PatternIdentifier");
                if (relativeType.equals("test-patient")) {
                    classConfigurator = Optional.of(classConfigBuilder -> {
                        classConfigBuilder.withNestedClass(TestNestedClassRule.builder()
                                .withElementId("Patient.address")
                                .withClassName("ExtendedAddress")
                                .withSuperTypeName(ClassName.bestGuess("org.hl7.fhir.r4.model.Address"))
                                .withInstantiation(StructureClassInstantiation.DEFAULT)
                                .build());
                    });
                }
                break;
            case "pkg0025":
                uriToClassNameMap = Map.of("http://fhlintstone.de/test/pkg0025/test-patient", "TestPatient");
                if (relativeType.equals("test-patient")) {
                    classConfigurator = Optional.of(classConfigBuilder -> {
                        classConfigBuilder.withNestedClass(TestNestedClassRule.builder()
                                .withElementId("Patient.gender")
                                .withClassName("ExtendedGender")
                                .withSuperTypeName(ParameterizedTypeName.get(
                                        ClassName.bestGuess("org.hl7.fhir.r4.model.Enumeration"),
                                        ClassName.bestGuess("org.hl7.fhir.r4.model.Enumerations.AdministrativeGender")))
                                .withInstantiation(StructureClassInstantiation.DEFAULT)
                                .build());
                    });
                }
                break;
            default:
                throw new UnsupportedOperationException("Unknown package name");
        }
        return buildClassFor(
                "name.space",
                uriToClassNameMap,
                String.format("http://fhlintstone.de/test/%s/%s", packageName, relativeType),
                classConfigurator);
    }

    private ITopLevelClass buildClassFor(
            String namespace,
            Map<String, String> uriToClassNameMap,
            String target,
            Optional<Consumer<TestStructureDefinitionRule.Builder>> classConfigurator)
            throws GeneratorException {
        final var classConfigurations = new ArrayList<IStructureDefinitionRule>();
        for (final var entry : uriToClassNameMap.entrySet()) {
            final var structureDefinitionURI = URI.create(entry.getKey());
            final var classConfigurationBuilder = TestStructureDefinitionRule.builder()
                    .withStructureDefinition(structureDefinitionURI)
                    .withInstantiation(StructureClassInstantiation.DEFAULT)
                    .withClassName(entry.getValue());
            if (classConfigurator.isPresent()) {
                classConfigurator.get().accept(classConfigurationBuilder);
            }
            classConfigurations.add(classConfigurationBuilder.build());
        }
        final var configuration = TestConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withDefaultNamespace(Optional.of(namespace))
                .withStructureDefinitionClasses(classConfigurations)
                .build();
        this.generatedTypeNameRegistry.setConfiguration(configuration);

        final var targetURI = URI.create(target);
        final var targetResource = packageRegistry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, targetURI);
        final var dependencyNode = DependencyNode.builder()
                .withResourceURI(targetURI)
                .withResourceType(Optional.of(FhirResourceType.STRUCTURE_DEFINITION))
                .withResource(targetResource)
                .build();
        final var typeInformation = this.typeInformationBuilder
                .buildTypeInformation(configuration, dependencyNode)
                .orElseThrow();
        return this.converter.buildGeneratorModel(configuration, typeInformation);
    }
}
