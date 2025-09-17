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
import ca.uhn.fhir.model.api.annotation.Child;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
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
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.PackageFileException;
import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.process.ContextProvider;
import de.fhlintstone.process.IContextProvider;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureClassInstantiation;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import java.io.File;
import java.net.URI;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.UriType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

class TypeInformationBuilderIT {

    static IContextProvider contextProvider;
    static IResourceUtilities resourceUtilities;
    static IAccessorProvider accessorProvider;
    static IFrameworkTypeLocator frameworkTypeLocator;
    static IPackageRegistry packageRegistry;

    IStructureDefinitionIntrospector structureDefinitionIntrospector;
    IGeneratedTypeNameRegistry generatedTypeNameRegistry;
    IElementTreeBuilder elementTreeBuilder;

    MockitoSession mockito;

    TypeInformationBuilder builder;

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
        this.elementTreeBuilder = new ElementTreeBuilder(accessorProvider, frameworkTypeLocator);
        this.builder = new TypeInformationBuilder(
                packageRegistry,
                accessorProvider,
                frameworkTypeLocator,
                this.generatedTypeNameRegistry,
                this.structureDefinitionIntrospector,
                this.elementTreeBuilder);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_CustomLogicalModel_MustTransferClassInformation()
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor("pkg0008", "test-model");
        assertThat(typeInformation.getClassAnnotation()).isEmpty();
        assertThat(typeInformation.getResourceURI())
                .isEqualTo(URI.create("http://fhlintstone.de/test/pkg0008/test-model"));
        assertThat(typeInformation.getVersionedResourceUrl())
                .isEqualTo(Optional.of("http://fhlintstone.de/test/pkg0008/test-model|0.1.0"));
        assertThat(typeInformation.isGenerated()).isTrue();
    }

    @Test
    void test_ProfileWithoutExtensions_MustTransferClassInformation()
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor("pkg0009", "test-patient");
        assertThat(typeInformation.getClassAnnotation()).get().isEqualTo(ClassAnnotation.RESOURCE);
        assertThat(typeInformation.getResourceURI())
                .isEqualTo(URI.create("http://fhlintstone.de/test/pkg0009/test-patient"));
        assertThat(typeInformation.getVersionedResourceUrl())
                .isEqualTo(Optional.of("http://fhlintstone.de/test/pkg0009/test-patient|0.1.0"));
        assertThat(typeInformation.isGenerated()).isTrue();
    }

    @Test
    void test_ProfileWithoutExtensions_MustNotGenerateAttributes()
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor("pkg0009", "test-patient");
        assertThat(typeInformation.getAttributes()).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({
        "pkg0008, test-model                , FieldOne   , string                                            , http://hl7.org/fhir/StructureDefinition/string          ",
        "pkg0008, test-model                , FieldTwo   , date                                              , http://hl7.org/fhir/StructureDefinition/date            ",
        "pkg0008, test-model                , FieldThree , integer                                           , http://hl7.org/fhir/StructureDefinition/integer         ",
        "pkg0008, test-model                , FieldFour  , boolean                                           , http://hl7.org/fhir/StructureDefinition/boolean         ",
        "pkg0008, test-model                , FieldFive  , BackboneElement                                   , http://hl7.org/fhir/StructureDefinition/BackboneElement ",
        "pkg0008, test-model                , FieldEight , http://fhlintstone.de/test/pkg0008/test-submodel  , http://fhlintstone.de/test/pkg0008/test-submodel        ",
        "pkg0010, test-patient              , stringExt  , string                                            , http://hl7.org/fhir/StructureDefinition/string          ",
        "pkg0010, test-patient              , dateExt    , date                                              , http://hl7.org/fhir/StructureDefinition/date            ",
        "pkg0010, test-patient              , integerExt , integer                                           , http://hl7.org/fhir/StructureDefinition/integer         ",
        "pkg0010, test-patient              , booleanExt , boolean                                           , http://hl7.org/fhir/StructureDefinition/boolean         ",
        "pkg0011, test-patient              , singleExt  , Extension                                         , http://hl7.org/fhir/StructureDefinition/Extension       ",
        "pkg0011, test-patient              , multipleExt, Extension                                         , http://hl7.org/fhir/StructureDefinition/Extension       ",
        "pkg0011, test-extension-single     , fieldOne   , string                                            , http://hl7.org/fhir/StructureDefinition/string          ",
        "pkg0011, test-extension-single     , fieldTwo   , date                                              , http://hl7.org/fhir/StructureDefinition/date            ",
        "pkg0011, test-extension-single     , fieldThree , integer                                           , http://hl7.org/fhir/StructureDefinition/integer         ",
        "pkg0011, test-extension-single     , fieldFour  , boolean                                           , http://hl7.org/fhir/StructureDefinition/boolean         ",
        "pkg0011, test-extension-multiple   , fieldFive  , Period                                            , http://hl7.org/fhir/StructureDefinition/Period          ",
        "pkg0011, test-extension-multiple   , fieldSix   , Coding                                            , http://hl7.org/fhir/StructureDefinition/Coding          ",
        "pkg0011, test-extension-multiple   , fieldSeven , CodeableConcept                                   , http://hl7.org/fhir/StructureDefinition/CodeableConcept ",
        "pkg0011, test-extension-multiple   , fieldEight , Quantity                                          , http://hl7.org/fhir/StructureDefinition/Quantity        ",
        "pkg0018, test-extension-complex    , choice     , Extension                                         , http://hl7.org/fhir/StructureDefinition/Extension       ",
        "pkg0022, test-patient              , levelOne   , Extension                                         , http://hl7.org/fhir/StructureDefinition/Extension       ",
        "pkg0022, test-extension-level-one  , stringField, string                                            , http://hl7.org/fhir/StructureDefinition/string          ",
        "pkg0022, test-extension-level-one  , levelTwo   , Extension                                         , http://hl7.org/fhir/StructureDefinition/Extension       ",
        "pkg0022, test-extension-level-two  , stringField, string                                            , http://hl7.org/fhir/StructureDefinition/string          ",
        "pkg0022, test-extension-level-two  , levelThree , Extension                                         , http://hl7.org/fhir/StructureDefinition/Extension       ",
        "pkg0022, test-extension-level-three, stringField, string                                            , http://hl7.org/fhir/StructureDefinition/string          ",
    })
    void test_SingleType_TypeCode(
            String packageName,
            String relativeType,
            String attributeName,
            String expectedTypeCode,
            String expectedTypeCodeURI)
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor(packageName, relativeType);
        assertThat(typeInformation.getAttributes())
                .filteredOn(a -> a.getFhirName().equals(attributeName))
                .singleElement()
                .satisfies(attribute -> {
                    assertThat(attribute.getTypes()).singleElement().satisfies(type -> {
                        assertThat(type.getTypeCode())
                                .as("type code of attribute %s", attributeName)
                                .isEqualTo(expectedTypeCode);
                        assertThat(type.getTypeCodeURI())
                                .as("type code of attribute %s", attributeName)
                                .hasToString(expectedTypeCodeURI);
                    });
                });
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "pkg0008, test-model                , FieldOne   , (none)                                                        , (none)                                                        ",
                "pkg0008, test-model                , FieldTwo   , (none)                                                        , (none)                                                        ",
                "pkg0008, test-model                , FieldThree , (none)                                                        , (none)                                                        ",
                "pkg0008, test-model                , FieldFour  , (none)                                                        , (none)                                                        ",
                "pkg0008, test-model                , FieldFive  , (none)                                                        , (none)                                                        ",
                "pkg0008, test-model                , FieldEight , (none)                                                        , (none)                                                        ",
                "pkg0010, test-patient              , stringExt  , (none)                                                        , (none)                                                        ",
                "pkg0010, test-patient              , dateExt    , (none)                                                        , (none)                                                        ",
                "pkg0010, test-patient              , integerExt , (none)                                                        , (none)                                                        ",
                "pkg0010, test-patient              , booleanExt , (none)                                                        , (none)                                                        ",
                "pkg0011, test-patient              , singleExt  , http://fhlintstone.de/test/pkg0011/test-extension-single     , http://fhlintstone.de/test/pkg0011/test-extension-single     ",
                "pkg0011, test-patient              , multipleExt, http://fhlintstone.de/test/pkg0011/test-extension-multiple   , http://fhlintstone.de/test/pkg0011/test-extension-multiple   ",
                "pkg0011, test-extension-single     , fieldOne   , (none)                                                        , (none)                                                        ",
                "pkg0011, test-extension-single     , fieldTwo   , (none)                                                        , (none)                                                        ",
                "pkg0011, test-extension-single     , fieldThree , (none)                                                        , (none)                                                        ",
                "pkg0011, test-extension-single     , fieldFour  , (none)                                                        , (none)                                                        ",
                "pkg0011, test-extension-multiple   , fieldFive  , (none)                                                        , (none)                                                        ",
                "pkg0011, test-extension-multiple   , fieldSix   , (none)                                                        , (none)                                                        ",
                "pkg0011, test-extension-multiple   , fieldSeven , (none)                                                        , (none)                                                        ",
                "pkg0011, test-extension-multiple   , fieldEight , (none)                                                        , (none)                                                        ",
                "pkg0022, test-patient              , levelOne   , http://fhlintstone.de/test/pkg0022/test-extension-level-one  , http://fhlintstone.de/test/pkg0022/test-extension-level-one  ",
                "pkg0022, test-extension-level-one  , stringField, (none)                                                        , (none)                                                        ",
                "pkg0022, test-extension-level-one  , levelTwo   , http://fhlintstone.de/test/pkg0022/test-extension-level-two  , http://fhlintstone.de/test/pkg0022/test-extension-level-two  ",
                "pkg0022, test-extension-level-two  , stringField, (none)                                                        , (none)                                                        ",
                "pkg0022, test-extension-level-two  , levelThree , http://fhlintstone.de/test/pkg0022/test-extension-level-three, http://fhlintstone.de/test/pkg0022/test-extension-level-three",
                "pkg0022, test-extension-level-three, stringField, (none)                                                        , (none)                                                        ",
            },
            nullValues = {"(none)"})
    void test_SingleType_SingleProfile(
            String packageName,
            String relativeType,
            String attributeName,
            String expectedProfile,
            String expectedProfileURI)
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor(packageName, relativeType);
        assertThat(typeInformation.getAttributes())
                .filteredOn(a -> a.getFhirName().equals(attributeName))
                .singleElement()
                .satisfies(attribute -> {
                    assertThat(attribute.getTypes()).singleElement().satisfies(type -> {
                        if (expectedProfile != null) {
                            assertThat(type.getProfiles())
                                    .as("type profiles of attribute %s", attributeName)
                                    .singleElement()
                                    .isEqualTo(expectedProfile);
                        } else {
                            assertThat(type.getProfiles())
                                    .as("type profils of attribute %s", attributeName)
                                    .isEmpty();
                        }
                        if (expectedProfileURI != null) {
                            assertThat(type.getProfileURIs())
                                    .as("type profile URI of attribute %s", attributeName)
                                    .singleElement()
                                    .hasToString(expectedProfileURI);
                        } else {
                            assertThat(type.getProfileURIs())
                                    .as("type profile URI of attribute %s", attributeName)
                                    .isEmpty();
                        }
                    });
                    assertThat(attribute.getModelTypes()).hasSize(1).allSatisfy(modelType -> {
                        if (expectedProfile != null) {
                            assertThat(modelType.getProfile())
                                    .as("model type profile of attribute %s", attributeName)
                                    .contains(expectedProfile);
                        } else {
                            assertThat(modelType.getProfile())
                                    .as("model type profile of attribute %s", attributeName)
                                    .isEmpty();
                        }
                        if (expectedProfileURI != null) {
                            assertThat(modelType.getProfileURI())
                                    .as("model type profile URI of attribute %s", attributeName)
                                    .hasValueSatisfying(uri -> assertThat(uri).hasToString(expectedProfileURI));
                        } else {
                            assertThat(modelType.getProfileURI())
                                    .as("model type profile URI of attribute %s", attributeName)
                                    .isEmpty();
                        }
                    });
                });
    }

    @ParameterizedTest
    @CsvSource({
        "pkg0008, test-model                , FieldOne   , false, org.hl7.fhir.r4.model.StringType      ",
        "pkg0008, test-model                , FieldTwo   , false, org.hl7.fhir.r4.model.DateType        ",
        "pkg0008, test-model                , FieldThree , false, org.hl7.fhir.r4.model.IntegerType     ",
        "pkg0008, test-model                , FieldFour  , false, org.hl7.fhir.r4.model.BooleanType     ",
        "pkg0008, test-model                , FieldFive  , true,  name.space.TestModel.FieldFiveType    ",
        "pkg0008, test-model                , FieldEight , true , name.space.TestSubModel               ",
        "pkg0010, test-patient              , stringExt  , false, org.hl7.fhir.r4.model.StringType      ",
        "pkg0010, test-patient              , dateExt    , false, org.hl7.fhir.r4.model.DateType        ",
        "pkg0010, test-patient              , integerExt , false, org.hl7.fhir.r4.model.IntegerType     ",
        "pkg0010, test-patient              , booleanExt , false, org.hl7.fhir.r4.model.BooleanType     ",
        "pkg0011, test-patient              , singleExt  , true , name.space.TestSingleExtension        ",
        "pkg0011, test-patient              , multipleExt, true , name.space.TestMultipleExtension      ",
        "pkg0011, test-extension-single     , fieldOne   , false, org.hl7.fhir.r4.model.StringType      ",
        "pkg0011, test-extension-single     , fieldTwo   , false, org.hl7.fhir.r4.model.DateType        ",
        "pkg0011, test-extension-single     , fieldThree , false, org.hl7.fhir.r4.model.IntegerType     ",
        "pkg0011, test-extension-single     , fieldFour  , false, org.hl7.fhir.r4.model.BooleanType     ",
        "pkg0011, test-extension-multiple   , fieldFive  , false, org.hl7.fhir.r4.model.Period          ",
        "pkg0011, test-extension-multiple   , fieldSix   , false, org.hl7.fhir.r4.model.Coding          ",
        "pkg0011, test-extension-multiple   , fieldSeven , false, org.hl7.fhir.r4.model.CodeableConcept ",
        "pkg0011, test-extension-multiple   , fieldEight , false, org.hl7.fhir.r4.model.Quantity        ",
        "pkg0022, test-patient              , levelOne   , true,  name.space.TestExtensionLevelOne      ",
        "pkg0022, test-extension-level-one  , stringField, false, org.hl7.fhir.r4.model.StringType      ",
        "pkg0022, test-extension-level-one  , levelTwo   , true,  name.space.TestExtensionLevelTwo      ",
        "pkg0022, test-extension-level-two  , stringField, false, org.hl7.fhir.r4.model.StringType      ",
        "pkg0022, test-extension-level-two  , levelThree , true,  name.space.TestExtensionLevelThree    ",
        "pkg0022, test-extension-level-three, stringField, false, org.hl7.fhir.r4.model.StringType      ",
    })
    @Disabled("will be moved to TypeInformationConverter")
    // FIXME move to TypeInformationConverter
    void test_SingleModelType_Type(
            String packageName, String relativeType, String attributeName, boolean expectPreferred, String expectedType)
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor(packageName, relativeType);
        assertThat(typeInformation.getAttributes())
                .filteredOn(a -> a.getFhirName().equals(attributeName))
                .singleElement()
                .satisfies(attribute -> {
                    assertThat(attribute.getModelTypes()).hasSize(1).allSatisfy(modelType -> {
                        if (expectPreferred) {
                            assertThat(modelType.getPreferredType())
                                    .as("preferred model type of attribute %s", attributeName)
                                    .hasValueSatisfying(type -> assertThat(type).hasToString(expectedType));
                            assertThat(modelType.getFrameworkType())
                                    .as("framework model type of attribute %s", attributeName)
                                    .isEmpty();
                        } else {
                            assertThat(modelType.getPreferredType())
                                    .as("preferred model type of attribute %s", attributeName)
                                    .isEmpty();
                            assertThat(modelType.getFrameworkType())
                                    .as("framework model type of attribute %s", attributeName)
                                    .hasValueSatisfying(type -> assertThat(type).hasToString(expectedType));
                        }
                        assertThat(modelType.getType())
                                .as("model type of attribute %s", attributeName)
                                .hasValueSatisfying(type -> assertThat(type).hasToString(expectedType));
                    });
                });
    }

    @ParameterizedTest
    @CsvSource({
        "pkg0018, test-patient          , simple , 3, string   , http://hl7.org/fhir/StructureDefinition/string  ",
        "pkg0018, test-patient          , simple , 3, dateTime , http://hl7.org/fhir/StructureDefinition/dateTime",
        "pkg0018, test-patient          , simple , 3, boolean  , http://hl7.org/fhir/StructureDefinition/boolean ",
        "pkg0018, test-extension-complex, data   , 3, string   , http://hl7.org/fhir/StructureDefinition/string  ",
        "pkg0018, test-extension-complex, data   , 3, dateTime , http://hl7.org/fhir/StructureDefinition/dateTime",
        "pkg0018, test-extension-complex, data   , 3, boolean  , http://hl7.org/fhir/StructureDefinition/boolean ",
    })
    void test_MultipleTypeCodes(
            String packageName,
            String relativeType,
            String attributeName,
            int expectedProfileCount,
            String expectedTypeCode,
            String expectedTypeCodeURI)
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor(packageName, relativeType);
        assertThat(typeInformation.getAttributes())
                .filteredOn(a -> a.getFhirName().equals(attributeName))
                .singleElement()
                .satisfies(attribute -> {
                    // this test passes each attribute multiple times - ideally exactly as many times as there are
                    // types (expectedTypeCount) so that every type is covered by one of the passes
                    assertThat(attribute.getTypes())
                            .hasSize(expectedProfileCount)
                            .anySatisfy(type -> {
                                assertThat(type.getTypeCode())
                                        .as("type code of attribute %s", attributeName)
                                        .isEqualTo(expectedTypeCode);
                                assertThat(type.getTypeCodeURI())
                                        .as("type code URIs of attribute %s", attributeName)
                                        .hasToString(expectedTypeCodeURI);
                            });
                });
    }

    @ParameterizedTest
    @CsvSource({
        "pkg0018, test-extension-complex, choice , 2, http://fhlintstone.de/test/pkg0018/test-sub-extension-string   , http://fhlintstone.de/test/pkg0018/test-sub-extension-string   ",
        "pkg0018, test-extension-complex, choice , 2, http://fhlintstone.de/test/pkg0018/test-sub-extension-datetime , http://fhlintstone.de/test/pkg0018/test-sub-extension-datetime ",
    })
    void test_MultipleProfiles(
            String packageName,
            String relativeType,
            String attributeName,
            int expectedProfileCount,
            String expectedProfile,
            String expectedProfileURI)
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor(packageName, relativeType);
        assertThat(typeInformation.getAttributes())
                .filteredOn(a -> a.getFhirName().equals(attributeName))
                .singleElement()
                .satisfies(attribute -> {
                    // this test passes each attribute multiple times - ideally exactly as many times as there are
                    // types (expectedProfileCount) so that every type is covered by one of the passes
                    assertThat(attribute.getTypes()).singleElement().satisfies(type -> {
                        assertThat(type.getProfiles())
                                .hasSize(expectedProfileCount)
                                .contains(expectedProfile);
                        assertThat(type.getProfileURIs())
                                .hasSize(expectedProfileCount)
                                .anySatisfy(uri -> assertThat(uri).hasToString(expectedProfileURI));
                    });
                });
    }

    @ParameterizedTest
    @CsvSource({
        "pkg0018, test-patient          , simple , 3, typeCode, string   , http://hl7.org/fhir/StructureDefinition/string   , false, org.hl7.fhir.r4.model.StringType   ",
        "pkg0018, test-patient          , simple , 3, typeCode, dateTime , http://hl7.org/fhir/StructureDefinition/dateTime , false, org.hl7.fhir.r4.model.DateTimeType ",
        "pkg0018, test-patient          , simple , 3, typeCode, boolean  , http://hl7.org/fhir/StructureDefinition/boolean  , false, org.hl7.fhir.r4.model.BooleanType  ",
        "pkg0018, test-extension-complex, data   , 3, typeCode, string   , http://hl7.org/fhir/StructureDefinition/string   , false, org.hl7.fhir.r4.model.StringType   ",
        "pkg0018, test-extension-complex, data   , 3, typeCode, dateTime , http://hl7.org/fhir/StructureDefinition/dateTime , false, org.hl7.fhir.r4.model.DateTimeType ",
        "pkg0018, test-extension-complex, data   , 3, typeCode, boolean  , http://hl7.org/fhir/StructureDefinition/boolean  , false, org.hl7.fhir.r4.model.BooleanType  ",
    })
    @Disabled("will be moved to TypeInformationConverter")
    // FIXME move to TypeInformationConverter
    void test_MultipleModelTypes(
            String packageName,
            String relativeType,
            String attributeName,
            int expectedTypeCount,
            String expectedSource,
            String expectedSourceValue,
            String expectedSourceURI,
            boolean expectPreferred,
            String expectedType)
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor(packageName, relativeType);
        assertThat(typeInformation.getAttributes())
                .filteredOn(a -> a.getFhirName().equals(attributeName))
                .singleElement()
                .satisfies(attribute -> {
                    // this test passes each attribute multiple times - ideally exactly as many times as there are model
                    // types (expectedTypeCount) so that every model type is covered by one of the passes
                    assertThat(attribute.getModelTypes())
                            .hasSize(expectedTypeCount)
                            .anySatisfy(modelType -> {
                                if (expectedSource.equals("profile")) {
                                    assertThat(modelType.getProfile())
                                            .as("model type profile of attribute %s", attributeName)
                                            .contains(expectedSourceValue);
                                    assertThat(modelType.getProfileURI())
                                            .as("model type profile URI of attribute %s", attributeName)
                                            .hasValueSatisfying(
                                                    uri -> assertThat(uri).hasToString(expectedSourceURI));
                                    assertThat(modelType.getTypeCode())
                                            .as("model type code of attribute %s", attributeName)
                                            .isEmpty();
                                    assertThat(modelType.getTypeCodeURI())
                                            .as("model type code URI of attribute %s", attributeName)
                                            .isEmpty();
                                } else if (expectedSource.equals("typeCode")) {
                                    assertThat(modelType.getProfile())
                                            .as("model type profile of attribute %s", attributeName)
                                            .isEmpty();
                                    assertThat(modelType.getProfileURI())
                                            .as("model type profile URI of attribute %s", attributeName)
                                            .isEmpty();
                                    assertThat(modelType.getTypeCode())
                                            .as("model type code of attribute %s", attributeName)
                                            .contains(expectedSourceValue);
                                    assertThat(modelType.getTypeCodeURI())
                                            .as("model type code URI of attribute %s", attributeName)
                                            .hasValueSatisfying(
                                                    uri -> assertThat(uri).hasToString(expectedSourceURI));
                                } else {
                                    throw new UnsupportedOperationException("Invalid source in test parameters");
                                }
                                if (expectPreferred) {
                                    assertThat(modelType.getPreferredType())
                                            .as("preferred model type of attribute %s", attributeName)
                                            .hasValueSatisfying(
                                                    type -> assertThat(type).hasToString(expectedType));
                                    assertThat(modelType.getFrameworkType())
                                            .as("framework model type of attribute %s", attributeName)
                                            .isEmpty();
                                } else {
                                    assertThat(modelType.getPreferredType())
                                            .as("preferred model type of attribute %s", attributeName)
                                            .isEmpty();
                                    assertThat(modelType.getFrameworkType())
                                            .as("framework model type of attribute %s", attributeName)
                                            .hasValueSatisfying(
                                                    type -> assertThat(type).hasToString(expectedType));
                                }
                                assertThat(modelType.getType())
                                        .as("model type of attribute %s", attributeName)
                                        .hasValueSatisfying(
                                                type -> assertThat(type).hasToString(expectedType));
                            });
                });
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "pkg0008, test-model             , FieldOne   , (none)                                     ",
                "pkg0008, test-model             , FieldTwo   , (none)                                     ",
                "pkg0008, test-model             , FieldThree , (none)                                     ",
                "pkg0008, test-model             , FieldFour  , (none)                                     ",
                "pkg0008, test-model             , FieldFive  , (none)                                     ",
                "pkg0008, test-model             , FieldEight , (none)                                     ",
                "pkg0010, test-patient           , stringExt  , (none)                                     ",
                "pkg0010, test-patient           , dateExt    , (none)                                     ",
                "pkg0010, test-patient           , integerExt , (none)                                     ",
                "pkg0010, test-patient           , booleanExt , (none)                                     ",
                "pkg0011, test-patient           , singleExt  , (none)                                     ",
                "pkg0011, test-patient           , multipleExt, (none)                                     ",
                "pkg0011, test-extension-single  , fieldOne   , (none)                                     ",
                "pkg0011, test-extension-single  , fieldTwo   , (none)                                     ",
                "pkg0011, test-extension-single  , fieldThree , (none)                                     ",
                "pkg0011, test-extension-single  , fieldFour  , (none)                                     ",
                "pkg0011, test-extension-multiple, fieldFive  , (none)                                     ",
                "pkg0011, test-extension-multiple, fieldSix   , (none)                                     ",
                "pkg0011, test-extension-multiple, fieldSeven , (none)                                     ",
                "pkg0011, test-extension-multiple, fieldEight , (none)                                     ",
                "pkg0017, test-extension         , letter     , http://fhlintstone.de/test/pkg0017/letters ",
            },
            nullValues = {"(none)"})
    void test_BindingValueSet(String packageName, String relativeType, String attributeName, String expectedValueSet)
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor(packageName, relativeType);
        assertThat(typeInformation.getAttributes())
                .filteredOn(a -> a.getFhirName().equals(attributeName))
                .singleElement()
                .satisfies(attribute -> {
                    if (expectedValueSet == null) {
                        assertThat(attribute.getBindingValueSet())
                                .as("ValueSet binding of attribute %s", attributeName)
                                .isEmpty();
                    } else {
                        assertThat(attribute.getBindingValueSet())
                                .as("ValueSet binding of attribute %s", attributeName)
                                .contains(expectedValueSet);
                    }
                });
    }

    @ParameterizedTest
    @CsvSource({
        "pkg0008, test-model             , FieldOne   , any number of strings                            ",
        "pkg0008, test-model             , FieldTwo   , an optional date                                 ",
        "pkg0008, test-model             , FieldThree , one or multiple integers                         ",
        "pkg0008, test-model             , FieldFour  , exactly one boolean                              ",
        "pkg0008, test-model             , FieldFive  , an optional structure                            ",
        "pkg0008, test-model             , FieldEight , with complex sub-structure                       ",
        "pkg0010, test-patient           , stringExt  , The formal definition of the String Extension.   ",
        "pkg0010, test-patient           , dateExt    , The formal definition of the Date Extension.     ",
        "pkg0010, test-patient           , integerExt , The formal definition of the Integer Extension.  ",
        "pkg0010, test-patient           , booleanExt , The formal definition of the Boolean Extension.  ",
        "pkg0011, test-patient           , singleExt  , The formal definition of the Single Extension.   ",
        "pkg0011, test-patient           , multipleExt, The formal definition of the Multiple Extension. ",
        "pkg0011, test-extension-single  , fieldOne   , The formal definition of fieldOne.               ",
        "pkg0011, test-extension-single  , fieldTwo   , The formal definition of fieldTwo.               ",
        "pkg0011, test-extension-single  , fieldThree , The formal definition of fieldThree.             ",
        "pkg0011, test-extension-single  , fieldFour  , The formal definition of fieldFour.              ",
        "pkg0011, test-extension-multiple, fieldFive  , The formal definition of fieldFive.              ",
        "pkg0011, test-extension-multiple, fieldSix   , The formal definition of fieldSix.               ",
        "pkg0011, test-extension-multiple, fieldSeven , The formal definition of fieldSeven.             ",
        "pkg0011, test-extension-multiple, fieldEight , The formal definition of fieldEight.             ",
    })
    void test_Definition(String packageName, String relativeType, String attributeName, String expectedDefinition)
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor(packageName, relativeType);
        assertThat(typeInformation.getAttributes())
                .filteredOn(a -> a.getFhirName().equals(attributeName))
                .singleElement()
                .satisfies(attribute -> {
                    assertThat(attribute.getDefinition())
                            .as("definition of attribute %s", attributeName)
                            .contains(expectedDefinition);
                });
    }

    @ParameterizedTest
    @CsvSource({
        "pkg0008, test-model                , FieldOne   , test-model.FieldOne             ",
        "pkg0008, test-model                , FieldTwo   , test-model.FieldTwo             ",
        "pkg0008, test-model                , FieldThree , test-model.FieldThree           ",
        "pkg0008, test-model                , FieldFour  , test-model.FieldFour            ",
        "pkg0008, test-model                , FieldFive  , test-model.FieldFive            ",
        "pkg0008, test-model                , FieldEight , test-model.FieldEight           ",
        "pkg0010, test-patient              , stringExt  , Patient.extension:stringExt     ",
        "pkg0010, test-patient              , dateExt    , Patient.extension:dateExt       ",
        "pkg0010, test-patient              , integerExt , Patient.extension:integerExt    ",
        "pkg0010, test-patient              , booleanExt , Patient.extension:booleanExt    ",
        "pkg0011, test-patient              , singleExt  , Patient.extension:singleExt     ",
        "pkg0011, test-patient              , multipleExt, Patient.extension:multipleExt   ",
        "pkg0011, test-extension-single     , fieldOne   , Extension.extension:fieldOne    ",
        "pkg0011, test-extension-single     , fieldTwo   , Extension.extension:fieldTwo    ",
        "pkg0011, test-extension-single     , fieldThree , Extension.extension:fieldThree  ",
        "pkg0011, test-extension-single     , fieldFour  , Extension.extension:fieldFour   ",
        "pkg0011, test-extension-multiple   , fieldFive  , Extension.extension:fieldFive   ",
        "pkg0011, test-extension-multiple   , fieldSix   , Extension.extension:fieldSix    ",
        "pkg0011, test-extension-multiple   , fieldSeven , Extension.extension:fieldSeven  ",
        "pkg0011, test-extension-multiple   , fieldEight , Extension.extension:fieldEight  ",
        "pkg0022, test-patient              , levelOne   , Patient.extension:levelOne      ",
        "pkg0022, test-extension-level-one  , stringField, Extension.extension:stringField ",
        "pkg0022, test-extension-level-one  , levelTwo   , Extension.extension:levelTwo    ",
        "pkg0022, test-extension-level-two  , stringField, Extension.extension:stringField ",
        "pkg0022, test-extension-level-two  , levelThree , Extension.extension:levelThree  ",
        "pkg0022, test-extension-level-three, stringField, Extension.extension:stringField ",
    })
    void test_ElementID(String packageName, String relativeType, String attributeName, String expectedElementID)
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor(packageName, relativeType);
        assertThat(typeInformation.getAttributes())
                .filteredOn(a -> a.getFhirName().equals(attributeName))
                .singleElement()
                .satisfies(attribute -> {
                    assertThat(attribute.getElementId())
                            .as("element ID of attribute %s", attributeName)
                            .isEqualTo(expectedElementID);
                });
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "pkg0008, test-model                , FieldOne   , (none)                                                        ",
                "pkg0008, test-model                , FieldTwo   , (none)                                                        ",
                "pkg0008, test-model                , FieldThree , (none)                                                        ",
                "pkg0008, test-model                , FieldFour  , (none)                                                        ",
                "pkg0008, test-model                , FieldFive  , (none)                                                        ",
                "pkg0008, test-model                , FieldEight , (none)                                                        ",
                "pkg0010, test-patient              , stringExt  , http://fhlintstone.de/test/pkg0010/test-extension-string      ",
                "pkg0010, test-patient              , dateExt    , http://fhlintstone.de/test/pkg0010/test-extension-date        ",
                "pkg0010, test-patient              , integerExt , http://fhlintstone.de/test/pkg0010/test-extension-integer     ",
                "pkg0010, test-patient              , booleanExt , http://fhlintstone.de/test/pkg0010/test-extension-boolean     ",
                "pkg0011, test-patient              , singleExt  , http://fhlintstone.de/test/pkg0011/test-extension-single      ",
                "pkg0011, test-patient              , multipleExt, http://fhlintstone.de/test/pkg0011/test-extension-multiple    ",
                "pkg0011, test-extension-single     , fieldOne   , fieldOne                                                      ",
                "pkg0011, test-extension-single     , fieldTwo   , fieldTwo                                                      ",
                "pkg0011, test-extension-single     , fieldThree , fieldThree                                                    ",
                "pkg0011, test-extension-single     , fieldFour  , fieldFour                                                     ",
                "pkg0011, test-extension-multiple   , fieldFive  , fieldFive                                                     ",
                "pkg0011, test-extension-multiple   , fieldSix   , fieldSix                                                      ",
                "pkg0011, test-extension-multiple   , fieldSeven , fieldSeven                                                    ",
                "pkg0011, test-extension-multiple   , fieldEight , fieldEight                                                    ",
                "pkg0022, test-patient              , levelOne   , http://fhlintstone.de/test/pkg0022/test-extension-level-one   ",
                "pkg0022, test-extension-level-one  , stringField, stringField                                                   ",
                "pkg0022, test-extension-level-one  , levelTwo   , http://fhlintstone.de/test/pkg0022/test-extension-level-two   ",
                "pkg0022, test-extension-level-two  , stringField, stringField                                                   ",
                "pkg0022, test-extension-level-two  , levelThree , http://fhlintstone.de/test/pkg0022/test-extension-level-three ",
                "pkg0022, test-extension-level-three, stringField, stringField                                                   ",
            },
            nullValues = {"(none)"})
    void test_ExtensionUrl(String packageName, String relativeType, String attributeName, String expectedExtensionUrl)
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor(packageName, relativeType);
        assertThat(typeInformation.getAttributes())
                .filteredOn(a -> a.getFhirName().equals(attributeName))
                .singleElement()
                .satisfies(attribute -> {
                    if (expectedExtensionUrl == null) {
                        assertThat(attribute.getExtensionUrl())
                                .as("Extension URL of attribute %s", attributeName)
                                .isEmpty();
                    } else {
                        assertThat(attribute.getExtensionUrl())
                                .as("Extension URL of attribute %s", attributeName)
                                .contains(expectedExtensionUrl);
                    }
                });
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "pkg0008, test-model             , FieldOne   , 0, * ",
                "pkg0008, test-model             , FieldTwo   , 0, 1 ",
                "pkg0008, test-model             , FieldThree , 1, * ",
                "pkg0008, test-model             , FieldFour  , 1, 1 ",
                "pkg0008, test-model             , FieldFive  , 0, 1 ",
                "pkg0008, test-model             , FieldEight , 0, * ",
                "pkg0010, test-patient           , stringExt  , 0, * ",
                "pkg0010, test-patient           , dateExt    , 0, 1 ",
                "pkg0010, test-patient           , integerExt , 1, * ",
                "pkg0010, test-patient           , booleanExt , 1, 1 ",
                "pkg0011, test-patient           , singleExt  , 0, 1 ",
                "pkg0011, test-patient           , multipleExt, 0, * ",
                "pkg0011, test-extension-single  , fieldOne   , 0, * ",
                "pkg0011, test-extension-single  , fieldTwo   , 0, 1 ",
                "pkg0011, test-extension-single  , fieldThree , 1, * ",
                "pkg0011, test-extension-single  , fieldFour  , 1, 1 ",
                "pkg0011, test-extension-multiple, fieldFive  , 0, * ",
                "pkg0011, test-extension-multiple, fieldSix   , 0, 1 ",
                "pkg0011, test-extension-multiple, fieldSeven , 1, * ",
                "pkg0011, test-extension-multiple, fieldEight , 1, 1 ",
            },
            nullValues = {"*"})
    void test_Cardinalities(
            String packageName, String relativeType, String attributeName, Integer expectedMin, Integer expectedMax)
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor(packageName, relativeType);
        assertThat(typeInformation.getAttributes())
                .filteredOn(a -> a.getFhirName().equals(attributeName))
                .singleElement()
                .satisfies(attribute -> {
                    assertThat(attribute.getMin())
                            .as("min occurrence of attribute %s", attributeName)
                            .isEqualTo(expectedMin);
                    if (expectedMax == null) {
                        assertThat(attribute.getMax())
                                .as("max occurrence of attribute %s", attributeName)
                                .isEqualTo(Child.MAX_UNLIMITED);
                    } else {
                        assertThat(attribute.getMax())
                                .as("max occurrence of attribute %s", attributeName)
                                .isEqualTo(expectedMax);
                    }
                });
    }

    @ParameterizedTest
    @CsvSource({
        "pkg0008, test-model             , FieldOne   , any number of strings      ",
        "pkg0008, test-model             , FieldTwo   , an optional date           ",
        "pkg0008, test-model             , FieldThree , one or multiple integers   ",
        "pkg0008, test-model             , FieldFour  , exactly one boolean        ",
        "pkg0008, test-model             , FieldFive  , an optional structure      ",
        "pkg0008, test-model             , FieldEight , with complex sub-structure ",
        "pkg0010, test-patient           , stringExt  , Short: String              ",
        "pkg0010, test-patient           , dateExt    , Short: Date                ",
        "pkg0010, test-patient           , integerExt , Short: Integer             ",
        "pkg0010, test-patient           , booleanExt , Short: Boolean             ",
        "pkg0011, test-patient           , singleExt  , Short: Single              ",
        "pkg0011, test-patient           , multipleExt, Short: Multiple            ",
        "pkg0011, test-extension-single  , fieldOne   , Field: One                 ",
        "pkg0011, test-extension-single  , fieldTwo   , Field: Two                 ",
        "pkg0011, test-extension-single  , fieldThree , Field: Three               ",
        "pkg0011, test-extension-single  , fieldFour  , Field: Four                ",
        "pkg0011, test-extension-multiple, fieldFive  , Field: Five                ",
        "pkg0011, test-extension-multiple, fieldSix   , Field: Six                 ",
        "pkg0011, test-extension-multiple, fieldSeven , Field: Seven               ",
        "pkg0011, test-extension-multiple, fieldEight , Field: Eight               ",
    })
    void test_ShortDefinition(
            String packageName, String relativeType, String attributeName, String expectedShortDefinition)
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor(packageName, relativeType);
        assertThat(typeInformation.getAttributes())
                .filteredOn(a -> a.getFhirName().equals(attributeName))
                .singleElement()
                .satisfies(attribute -> {
                    assertThat(attribute.getShortDefinition())
                            .as("short definition of attribute %s", attributeName)
                            .contains(expectedShortDefinition);
                });
    }

    @ParameterizedTest
    @CsvSource({
        "pkg0008, test-model                , FieldOne   , false, false ",
        "pkg0008, test-model                , FieldTwo   , false, false ",
        "pkg0008, test-model                , FieldThree , false, false ",
        "pkg0008, test-model                , FieldFour  , false, false ",
        "pkg0008, test-model                , FieldFive  , false, false ",
        "pkg0008, test-model                , FieldEight , false, false ",
        "pkg0010, test-patient              , stringExt  , true , false ",
        "pkg0010, test-patient              , dateExt    , true , false ",
        "pkg0010, test-patient              , integerExt , true , false ",
        "pkg0010, test-patient              , booleanExt , true , false ",
        "pkg0011, test-patient              , singleExt  , true , false ",
        "pkg0011, test-patient              , multipleExt, true , false ",
        "pkg0011, test-extension-single     , fieldOne   , true , false ",
        "pkg0011, test-extension-single     , fieldTwo   , true , false ",
        "pkg0011, test-extension-single     , fieldThree , true , false ",
        "pkg0011, test-extension-single     , fieldFour  , true , false ",
        "pkg0011, test-extension-multiple   , fieldFive  , true , false ",
        "pkg0011, test-extension-multiple   , fieldSix   , true , false ",
        "pkg0011, test-extension-multiple   , fieldSeven , true , false ",
        "pkg0011, test-extension-multiple   , fieldEight , true , false ",
        "pkg0022, test-patient              , levelOne   , true , false ",
        "pkg0022, test-extension-level-one  , stringField, true , false ",
        "pkg0022, test-extension-level-one  , levelTwo   , true , false ",
        "pkg0022, test-extension-level-two  , stringField, true , false ",
        "pkg0022, test-extension-level-two  , levelThree , true , false ",
        "pkg0022, test-extension-level-three, stringField, true , false ",
    })
    void test_ExtensionAndModifierFlag(
            String packageName,
            String relativeType,
            String attributeName,
            boolean expectedExtension,
            boolean expectedModifier)
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor(packageName, relativeType);
        assertThat(typeInformation.getAttributes())
                .filteredOn(a -> a.getFhirName().equals(attributeName))
                .singleElement()
                .satisfies(attribute -> {
                    assertThat(attribute.isExtension())
                            .as("extension flag of attribute %s", attributeName)
                            .isEqualTo(expectedExtension);
                    assertThat(attribute.isModifier())
                            .as("modifer flag of attribute %s", attributeName)
                            .isEqualTo(expectedModifier);
                });
    }

    @Test
    void test_InInheritanceHierarchy_MustAssignExtensionsToCorrectClass_CheckParent()
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor("pkg0019", "test-patient-parent");
        assertThat(typeInformation.getAttributes()).singleElement().satisfies(attribute -> {
            assertThat(attribute.getFhirName()).as("FHIR name of extension").isEqualTo("extParent");
        });
    }

    @Test
    void test_InInheritanceHierarchy_MustAssignExtensionsToCorrectClass_CheckChild()
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor("pkg0019", "test-patient-child");
        assertThat(typeInformation.getAttributes()).singleElement().satisfies(attribute -> {
            assertThat(attribute.getFhirName()).as("FHIR name of extension").isEqualTo("extChild");
        });
    }

    // ======================================================================================================
    // ==
    // == fixed values / patterns
    // ==
    // ======================================================================================================

    @Test
    void test_FixedPatternValues_SimpleValues() throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor("pkg0023", "test-patient");
        final var fixedValues = typeInformation.getFixedValues();
        assertThat(fixedValues)
                .filteredOn(v -> v.getElementId().equals("Patient.language"))
                .singleElement()
                .satisfies(fixedValue -> {
                    assertThat(fixedValue.getLocalName()).isEqualTo("language");
                    assertThat(fixedValue.isComplex()).isFalse();
                    assertThat(fixedValue.getType()).isEqualTo(ClassName.get(CodeType.class));
                    assertThat(fixedValue.getTypes())
                            .as("type information of fixed value for Patient.language")
                            .singleElement()
                            .satisfies(type -> {
                                assertThat(type.getTypeCode()).isEqualTo("code");
                                assertThat(type.getTypeCodeURI())
                                        .hasToString("http://hl7.org/fhir/StructureDefinition/code");
                                assertThat(type.getProfiles()).isEmpty();
                                assertThat(type.getProfileURIs()).isEmpty();
                                assertThat(type.getTargetProfiles()).isEmpty();
                                assertThat(type.getTargetProfileURIs()).isEmpty();
                            });
                    assertThat(fixedValue.getValue()).hasValueSatisfying(stringifiedValue -> {
                        assertThat(stringifiedValue.getDatatype()).isEqualTo(PrimitiveDatatype.CODE);
                        assertThat(stringifiedValue.getValue()).isEqualTo("en-NZ");
                        assertThat(stringifiedValue.isLiteral()).isFalse();
                    });
                    assertThat(fixedValue.getComponentValues()).isEmpty();
                });
        assertThat(fixedValues)
                .filteredOn(v -> v.getElementId().equals("Patient.active"))
                .singleElement()
                .satisfies(fixedValue -> {
                    assertThat(fixedValue.getLocalName()).isEqualTo("active");
                    assertThat(fixedValue.isComplex()).isFalse();
                    assertThat(fixedValue.getType()).isEqualTo(ClassName.get(BooleanType.class));
                    assertThat(fixedValue.getTypes())
                            .as("type information of fixed value for Patient.active")
                            .singleElement()
                            .satisfies(type -> {
                                assertThat(type.getTypeCode()).isEqualTo("boolean");
                                assertThat(type.getTypeCodeURI())
                                        .hasToString("http://hl7.org/fhir/StructureDefinition/boolean");
                                assertThat(type.getProfiles()).isEmpty();
                                assertThat(type.getProfileURIs()).isEmpty();
                                assertThat(type.getTargetProfiles()).isEmpty();
                                assertThat(type.getTargetProfileURIs()).isEmpty();
                            });
                    assertThat(fixedValue.getValue()).hasValueSatisfying(stringifiedValue -> {
                        assertThat(stringifiedValue.getDatatype()).isEqualTo(PrimitiveDatatype.BOOLEAN);
                        assertThat(stringifiedValue.getValue()).isEqualTo("true");
                        assertThat(stringifiedValue.isLiteral()).isTrue();
                    });
                    assertThat(fixedValue.getComponentValues()).isEmpty();
                });
        assertThat(fixedValues)
                .filteredOn(v -> v.getElementId().equals("Patient.multipleBirth[x]"))
                .singleElement()
                .satisfies(fixedValue -> {
                    assertThat(fixedValue.isComplex()).isFalse();
                    assertThat(fixedValue.getLocalName()).isEqualTo("multipleBirth[x]");
                    assertThat(fixedValue.getType()).isEqualTo(ClassName.get(IntegerType.class));
                    assertThat(fixedValue.getTypes())
                            .as("type information of fixed value for Patient.multipleBirth[x]")
                            .singleElement()
                            .satisfies(type -> {
                                assertThat(type.getTypeCode()).isEqualTo("integer");
                                assertThat(type.getTypeCodeURI())
                                        .hasToString("http://hl7.org/fhir/StructureDefinition/integer");
                                assertThat(type.getProfiles()).isEmpty();
                                assertThat(type.getProfileURIs()).isEmpty();
                                assertThat(type.getTargetProfiles()).isEmpty();
                                assertThat(type.getTargetProfileURIs()).isEmpty();
                            });
                    assertThat(fixedValue.getValue()).hasValueSatisfying(stringifiedValue -> {
                        assertThat(stringifiedValue.getDatatype()).isEqualTo(PrimitiveDatatype.INTEGER);
                        assertThat(stringifiedValue.getValue()).isEqualTo("0");
                        assertThat(stringifiedValue.isLiteral()).isTrue();
                    });
                    assertThat(fixedValue.getComponentValues()).isEmpty();
                });
    }

    @Test
    void test_FixedPatternValues_CodeableConcept_Patient() throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor("pkg0023", "test-patient");
        final var fixedValues = typeInformation.getFixedValues();
        final var codeableConceptValue = assertThat(fixedValues)
                .filteredOn(v -> v.getElementId().equals("Patient.maritalStatus"))
                .singleElement()
                .actual();
        assertThat(codeableConceptValue.getLocalName()).isEqualTo("maritalStatus");
        assertThat(codeableConceptValue.isComplex()).isTrue();
        assertThat(codeableConceptValue.getType()).isEqualTo(ClassName.get(CodeableConcept.class));
        assertThat(codeableConceptValue.getTypes())
                .as("type information of fixed value for Patient.maritalStatus")
                .singleElement()
                .satisfies(type -> {
                    assertThat(type.getTypeCode()).isEqualTo("CodeableConcept");
                    assertThat(type.getTypeCodeURI())
                            .hasToString("http://hl7.org/fhir/StructureDefinition/CodeableConcept");
                    assertThat(type.getProfiles()).isEmpty();
                    assertThat(type.getProfileURIs()).isEmpty();
                    assertThat(type.getTargetProfiles()).isEmpty();
                    assertThat(type.getTargetProfileURIs()).isEmpty();
                });
        assertThat(codeableConceptValue.getValue()).isEmpty();

        final var codingValue = assertThat(codeableConceptValue.getComponentValues())
                .filteredOn(v -> v.getElementId().equals("Patient.maritalStatus.coding"))
                .singleElement()
                .actual();
        assertThat(codingValue.getLocalName()).isEqualTo("coding");
        assertThat(codingValue.isComplex()).isTrue();
        assertThat(codingValue.getType()).isEqualTo(ClassName.get(Coding.class));
        assertThat(codingValue.getTypes())
                .as("type information of fixed value for Patient.maritalStatus.coding")
                .singleElement()
                .satisfies(type -> {
                    assertThat(type.getTypeCode()).isEqualTo("Coding");
                    assertThat(type.getTypeCodeURI()).hasToString("http://hl7.org/fhir/StructureDefinition/Coding");
                    assertThat(type.getProfiles()).isEmpty();
                    assertThat(type.getProfileURIs()).isEmpty();
                    assertThat(type.getTargetProfiles()).isEmpty();
                    assertThat(type.getTargetProfileURIs()).isEmpty();
                });
        assertThat(codingValue.getValue()).isEmpty();
        final var codingComponents =
                assertThat(codingValue.getComponentValues()).hasSize(3).actual();

        assertThat(codingComponents)
                .filteredOn(v -> v.getElementId().equals("Patient.maritalStatus.coding.code"))
                .singleElement()
                .satisfies(component -> {
                    assertThat(component.getLocalName()).isEqualTo("code");
                    assertThat(component.isComplex()).isFalse();
                    assertThat(component.getType()).isEqualTo(ClassName.get(CodeType.class));
                    assertThat(component.getTypes())
                            .as("type information of fixed value for Patient.maritalStatus.coding.code")
                            .singleElement()
                            .satisfies(type -> {
                                assertThat(type.getTypeCode()).isEqualTo("code");
                                assertThat(type.getTypeCodeURI())
                                        .hasToString("http://hl7.org/fhir/StructureDefinition/code");
                                assertThat(type.getProfiles()).isEmpty();
                                assertThat(type.getProfileURIs()).isEmpty();
                                assertThat(type.getTargetProfiles()).isEmpty();
                                assertThat(type.getTargetProfileURIs()).isEmpty();
                            });
                    assertThat(component.getValue()).hasValueSatisfying(stringifiedValue -> {
                        assertThat(stringifiedValue.getDatatype()).isEqualTo(PrimitiveDatatype.CODE);
                        assertThat(stringifiedValue.getValue()).isEqualTo("UNK");
                        assertThat(stringifiedValue.isLiteral()).isFalse();
                    });
                    assertThat(component.getComponentValues()).isEmpty();
                });

        assertThat(codingComponents)
                .filteredOn(v -> v.getElementId().equals("Patient.maritalStatus.coding.system"))
                .singleElement()
                .satisfies(component -> {
                    assertThat(component.getLocalName()).isEqualTo("system");
                    assertThat(component.isComplex()).isFalse();
                    assertThat(component.getType()).isEqualTo(ClassName.get(UriType.class));
                    assertThat(component.getTypes())
                            .as("type information of fixed value for Patient.maritalStatus.coding.system")
                            .singleElement()
                            .satisfies(type -> {
                                assertThat(type.getTypeCode()).isEqualTo("uri");
                                assertThat(type.getTypeCodeURI())
                                        .hasToString("http://hl7.org/fhir/StructureDefinition/uri");
                                assertThat(type.getProfiles()).isEmpty();
                                assertThat(type.getProfileURIs()).isEmpty();
                                assertThat(type.getTargetProfiles()).isEmpty();
                                assertThat(type.getTargetProfileURIs()).isEmpty();
                            });
                    assertThat(component.getValue()).hasValueSatisfying(stringifiedValue -> {
                        assertThat(stringifiedValue.getDatatype()).isEqualTo(PrimitiveDatatype.URI);
                        assertThat(stringifiedValue.getValue())
                                .isEqualTo("http://terminology.hl7.org/CodeSystem/v3-MaritalStatus");
                        assertThat(stringifiedValue.isLiteral()).isFalse();
                    });
                    assertThat(component.getComponentValues()).isEmpty();
                });

        assertThat(codingComponents)
                .filteredOn(v -> v.getElementId().equals("Patient.maritalStatus.coding.display"))
                .singleElement()
                .satisfies(component -> {
                    assertThat(component.getLocalName()).isEqualTo("display");
                    assertThat(component.isComplex()).isFalse();
                    assertThat(component.getType()).isEqualTo(ClassName.get(StringType.class));
                    assertThat(component.getTypes())
                            .as("type information of fixed value for Patient.maritalStatus.coding.display")
                            .singleElement()
                            .satisfies(type -> {
                                assertThat(type.getTypeCode()).isEqualTo("string");
                                assertThat(type.getTypeCodeURI())
                                        .hasToString("http://hl7.org/fhir/StructureDefinition/string");
                                assertThat(type.getProfiles()).isEmpty();
                                assertThat(type.getProfileURIs()).isEmpty();
                                assertThat(type.getTargetProfiles()).isEmpty();
                                assertThat(type.getTargetProfileURIs()).isEmpty();
                            });
                    assertThat(component.getValue()).hasValueSatisfying(stringifiedValue -> {
                        assertThat(stringifiedValue.getDatatype()).isEqualTo(PrimitiveDatatype.STRING);
                        assertThat(stringifiedValue.getValue()).isEqualTo("not recorded");
                        assertThat(stringifiedValue.isLiteral()).isFalse();
                    });
                    assertThat(component.getComponentValues()).isEmpty();
                });

        final var textValue = assertThat(codeableConceptValue.getComponentValues())
                .filteredOn(v -> v.getElementId().equals("Patient.maritalStatus.text"))
                .singleElement()
                .actual();

        assertThat(textValue.getLocalName()).isEqualTo("text");
        assertThat(textValue.isComplex()).isFalse();
        assertThat(textValue.getType()).isEqualTo(ClassName.get(StringType.class));
        assertThat(textValue.getTypes())
                .as("type information of fixed value for Patient.maritalStatus.text")
                .singleElement()
                .satisfies(type -> {
                    assertThat(type.getTypeCode()).isEqualTo("string");
                    assertThat(type.getTypeCodeURI()).hasToString("http://hl7.org/fhir/StructureDefinition/string");
                    assertThat(type.getProfiles()).isEmpty();
                    assertThat(type.getProfileURIs()).isEmpty();
                    assertThat(type.getTargetProfiles()).isEmpty();
                    assertThat(type.getTargetProfileURIs()).isEmpty();
                });
        assertThat(textValue.getValue()).hasValueSatisfying(stringifiedValue -> {
            assertThat(stringifiedValue.getDatatype()).isEqualTo(PrimitiveDatatype.STRING);
            assertThat(stringifiedValue.getValue()).isEqualTo("not recorded");
            assertThat(stringifiedValue.isLiteral()).isFalse();
        });
        assertThat(textValue.getComponentValues()).isEmpty();
    }

    @Test
    void test_FixedPatternValues_CodePatternValueInNestedClass()
            throws AmbiguousResourceURIException, GeneratorException {
        final var topLevelType = buildTypeInformationFor("pkg0023", "test-patient");
        final var nestedTypes = topLevelType.getNestedTypes();
        final var addressType = assertThat(nestedTypes).singleElement().actual();
        final var fixedValues = addressType.getFixedValues();
        assertThat(fixedValues)
                .filteredOn(v -> v.getElementId().equals("Patient.address.use"))
                .singleElement()
                .satisfies(fixedValue -> {
                    assertThat(fixedValue.getLocalName()).isEqualTo("use");
                    assertThat(fixedValue.isComplex()).isFalse();
                    assertThat(fixedValue.getType()).isEqualTo(ClassName.get(CodeType.class));
                    assertThat(fixedValue.getTypes())
                            .as("type information of fixed value for Patient.address.zse")
                            .singleElement()
                            .satisfies(type -> {
                                assertThat(type.getTypeCode()).isEqualTo("code");
                                assertThat(type.getTypeCodeURI())
                                        .hasToString("http://hl7.org/fhir/StructureDefinition/code");
                                assertThat(type.getProfiles()).isEmpty();
                                assertThat(type.getProfileURIs()).isEmpty();
                                assertThat(type.getTargetProfiles()).isEmpty();
                                assertThat(type.getTargetProfileURIs()).isEmpty();
                            });
                    assertThat(fixedValue.getValue()).hasValueSatisfying(stringifiedValue -> {
                        assertThat(stringifiedValue.getDatatype()).isEqualTo(PrimitiveDatatype.CODE);
                        assertThat(stringifiedValue.getValue()).isEqualTo("postal");
                        assertThat(stringifiedValue.isLiteral()).isFalse();
                    });
                    assertThat(fixedValue.getComponentValues()).isEmpty();
                });
    }

    @Test
    void test_FixedPatternValues_StringFixedValueInNestedClass()
            throws AmbiguousResourceURIException, GeneratorException {
        final var topLevelType = buildTypeInformationFor("pkg0023", "test-patient");
        final var nestedTypes = topLevelType.getNestedTypes();
        final var addressType = assertThat(nestedTypes).singleElement().actual();
        final var fixedValues = addressType.getFixedValues();
        assertThat(fixedValues)
                .filteredOn(v -> v.getElementId().equals("Patient.address.line"))
                .singleElement()
                .satisfies(fixedValue -> {
                    assertThat(fixedValue.getLocalName()).isEqualTo("line");
                    assertThat(fixedValue.isComplex()).isFalse();
                    assertThat(fixedValue.getType()).isEqualTo(ClassName.get(StringType.class));
                    assertThat(fixedValue.getTypes())
                            .as("type information of fixed value for Patient.address.line")
                            .singleElement()
                            .satisfies(type -> {
                                assertThat(type.getTypeCode()).isEqualTo("string");
                                assertThat(type.getTypeCodeURI())
                                        .hasToString("http://hl7.org/fhir/StructureDefinition/string");
                                assertThat(type.getProfiles()).isEmpty();
                                assertThat(type.getProfileURIs()).isEmpty();
                                assertThat(type.getTargetProfiles()).isEmpty();
                                assertThat(type.getTargetProfileURIs()).isEmpty();
                            });
                    assertThat(fixedValue.getValue()).hasValueSatisfying(stringifiedValue -> {
                        assertThat(stringifiedValue.getDatatype()).isEqualTo(PrimitiveDatatype.STRING);
                        assertThat(stringifiedValue.getValue()).isEqualTo("FooBar 42");
                        assertThat(stringifiedValue.isLiteral()).isFalse();
                    });
                    assertThat(fixedValue.getComponentValues()).isEmpty();
                });
    }

    @Test
    @Disabled("not yet implemented") // TODO #148 include extensions in fixed/pattern value generation
    void test_FixedPatternValues_FixedValuesInExtensoin() throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor("pkg0023", "test-extension-patient");
        final var fixedValues = typeInformation.getFixedValues();
        assertThat(fixedValues).hasSize(1);
        assertThat(fixedValues).singleElement().satisfies(fixedValue -> {
            assertThat(fixedValue.getElementId()).isEqualTo("Extension.extension:fixedStringField.value[x]");
            assertThat(fixedValue.isComplex()).isFalse();
            assertThat(fixedValue.getType()).isEqualTo(ClassName.get(StringType.class));
            assertThat(fixedValue.getTypes())
                    .as("type information of fixed value for Extension.extension:fixedStringField.value[x]")
                    .singleElement()
                    .satisfies(type -> {
                        assertThat(type.getTypeCode()).isEqualTo("string");
                        assertThat(type.getTypeCodeURI()).hasToString("http://hl7.org/fhir/StructureDefinition/string");
                        assertThat(type.getProfiles()).isEmpty();
                        assertThat(type.getProfileURIs()).isEmpty();
                        assertThat(type.getTargetProfiles()).isEmpty();
                        assertThat(type.getTargetProfileURIs()).isEmpty();
                    });
            assertThat(fixedValue.getValue()).hasValueSatisfying(stringifiedValue -> {
                assertThat(stringifiedValue.getDatatype()).isEqualTo(PrimitiveDatatype.STRING);
                assertThat(stringifiedValue.getValue()).isEqualTo("Fixed Value");
                assertThat(stringifiedValue.isLiteral()).isFalse();
            });
            assertThat(fixedValue.getComponentValues()).isEmpty();
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"fixed-identifier", "pattern-identifier"})
    void test_FixedPatternValues_CodeableConcept_Identifier(String typeName)
            throws AmbiguousResourceURIException, GeneratorException {
        final var typeInformation = buildTypeInformationFor("pkg0023", typeName);
        final var fixedValues = typeInformation.getFixedValues();
        final var codeableConceptValue = assertThat(fixedValues)
                .filteredOn(v -> v.getElementId().equals("Identifier.type"))
                .singleElement()
                .actual();
        assertThat(codeableConceptValue.getLocalName()).isEqualTo("type");
        assertThat(codeableConceptValue.isComplex()).isTrue();
        assertThat(codeableConceptValue.getType()).isEqualTo(ClassName.get(CodeableConcept.class));
        assertThat(codeableConceptValue.getTypes())
                .as("type information of fixed value for Identifier.type")
                .singleElement()
                .satisfies(type -> {
                    assertThat(type.getTypeCode()).isEqualTo("CodeableConcept");
                    assertThat(type.getTypeCodeURI())
                            .hasToString("http://hl7.org/fhir/StructureDefinition/CodeableConcept");
                    assertThat(type.getProfiles()).isEmpty();
                    assertThat(type.getProfileURIs()).isEmpty();
                    assertThat(type.getTargetProfiles()).isEmpty();
                    assertThat(type.getTargetProfileURIs()).isEmpty();
                });
        assertThat(codeableConceptValue.getValue()).isEmpty();

        final var codingValue = assertThat(codeableConceptValue.getComponentValues())
                .filteredOn(v -> v.getElementId().equals("Identifier.type.coding"))
                .singleElement()
                .actual();
        assertThat(codingValue.getLocalName()).isEqualTo("coding");
        assertThat(codingValue.isComplex()).isTrue();
        assertThat(codingValue.getType()).isEqualTo(ClassName.get(Coding.class));
        assertThat(codingValue.getTypes())
                .as("type information of fixed value for Identifier.type.coding")
                .singleElement()
                .satisfies(type -> {
                    assertThat(type.getTypeCode()).isEqualTo("Coding");
                    assertThat(type.getTypeCodeURI()).hasToString("http://hl7.org/fhir/StructureDefinition/Coding");
                    assertThat(type.getProfiles()).isEmpty();
                    assertThat(type.getProfileURIs()).isEmpty();
                    assertThat(type.getTargetProfiles()).isEmpty();
                    assertThat(type.getTargetProfileURIs()).isEmpty();
                });
        assertThat(codingValue.getValue()).isEmpty();
        final var codingComponents =
                assertThat(codingValue.getComponentValues()).hasSize(2).actual();

        assertThat(codingComponents)
                .filteredOn(v -> v.getElementId().equals("Identifier.type.coding.code"))
                .singleElement()
                .satisfies(component -> {
                    assertThat(component.getLocalName()).isEqualTo("code");
                    assertThat(component.isComplex()).isFalse();
                    assertThat(component.getType()).isEqualTo(ClassName.get(CodeType.class));
                    assertThat(component.getTypes())
                            .as("type information of fixed value for Identifier.type.coding.code")
                            .singleElement()
                            .satisfies(type -> {
                                assertThat(type.getTypeCode()).isEqualTo("code");
                                assertThat(type.getTypeCodeURI())
                                        .hasToString("http://hl7.org/fhir/StructureDefinition/code");
                                assertThat(type.getProfiles()).isEmpty();
                                assertThat(type.getProfileURIs()).isEmpty();
                                assertThat(type.getTargetProfiles()).isEmpty();
                                assertThat(type.getTargetProfileURIs()).isEmpty();
                            });
                    assertThat(component.getValue()).hasValueSatisfying(stringifiedValue -> {
                        assertThat(stringifiedValue.getDatatype()).isEqualTo(PrimitiveDatatype.CODE);
                        assertThat(stringifiedValue.getValue()).isEqualTo("MR");
                        assertThat(stringifiedValue.isLiteral()).isFalse();
                    });
                    assertThat(component.getComponentValues()).isEmpty();
                });

        assertThat(codingComponents)
                .filteredOn(v -> v.getElementId().equals("Identifier.type.coding.system"))
                .singleElement()
                .satisfies(component -> {
                    assertThat(component.getLocalName()).isEqualTo("system");
                    assertThat(component.isComplex()).isFalse();
                    assertThat(component.getType()).isEqualTo(ClassName.get(UriType.class));
                    assertThat(component.getTypes())
                            .as("type information of fixed value for Identifier.type.coding.system")
                            .singleElement()
                            .satisfies(type -> {
                                assertThat(type.getTypeCode()).isEqualTo("uri");
                                assertThat(type.getTypeCodeURI())
                                        .hasToString("http://hl7.org/fhir/StructureDefinition/uri");
                                assertThat(type.getProfiles()).isEmpty();
                                assertThat(type.getProfileURIs()).isEmpty();
                                assertThat(type.getTargetProfiles()).isEmpty();
                                assertThat(type.getTargetProfileURIs()).isEmpty();
                            });
                    assertThat(component.getValue()).hasValueSatisfying(stringifiedValue -> {
                        assertThat(stringifiedValue.getDatatype()).isEqualTo(PrimitiveDatatype.URI);
                        assertThat(stringifiedValue.getValue())
                                .isEqualTo("http://terminology.hl7.org/CodeSystem/v2-0203");
                        assertThat(stringifiedValue.isLiteral()).isFalse();
                    });
                    assertThat(component.getComponentValues()).isEmpty();
                });
    }

    @Test
    void test_NestedTypeGeneration_WithComplexExtensions() throws AmbiguousResourceURIException, GeneratorException {
        final var topLevelType = buildTypeInformationFor("pkg0020", "test-patient");
        final var nestedTypes = topLevelType.getNestedTypes();
        assertThat(nestedTypes).size().as("number of generated nested types").isEqualTo(2);
        assertThat(nestedTypes)
                .filteredOn(t -> t.getElementId().orElse("").equals("Patient.name"))
                .as("generated nested type for Patient.name")
                .singleElement()
                .satisfies(nestedNameType -> {
                    assertThat(nestedNameType.getResourceURI()).isEqualTo(topLevelType.getResourceURI());
                    assertThat(nestedNameType.getVersionedResourceUrl())
                            .isEqualTo(topLevelType.getVersionedResourceUrl());
                    assertThat(nestedNameType.isGenerated()).isTrue();
                    assertThat(nestedNameType.getDefinitionName()).isEqualTo("HumanName");
                    assertThat(nestedNameType.getDescription()).isEmpty();
                    assertThat(nestedNameType.getClassAnnotation()).contains(ClassAnnotation.DATATYPE);
                    assertThat(nestedNameType.getTopLevelConfiguration()).isPresent();
                    assertThat(nestedNameType.getNestedConfiguration()).isPresent();
                    assertThat(nestedNameType.getAttributes())
                            .as("attributes of nested type generated for Patient.name")
                            .singleElement()
                            .satisfies(attribute -> {
                                assertThat(attribute.getFhirName()).isEqualTo("nameExt");
                                assertThat(attribute.getElementId()).isEqualTo("Patient.name.extension:nameExt");
                                assertThat(attribute.getMin()).isZero();
                                assertThat(attribute.getMax()).isOne();
                                assertThat(attribute.getModelTypes())
                                        .singleElement(); // no further checks at the moment
                                assertThat(attribute.isExtension()).isTrue();
                                assertThat(attribute.isModifier()).isFalse();
                                assertThat(attribute.getExtensionUrl())
                                        .contains("http://fhlintstone.de/test/pkg0020/test-extension-name");
                            });
                    assertThat(nestedNameType.getNestedTypes())
                            .as("nested types of nested type generated for Patient.name")
                            .isEmpty();
                });

        assertThat(nestedTypes)
                .filteredOn(t -> t.getElementId().orElse("").equals("Patient.contact"))
                .as("generated nested type for Patient.contact")
                .singleElement()
                .satisfies(nestedContactType -> {
                    assertThat(nestedContactType.getResourceURI()).isEqualTo(topLevelType.getResourceURI());
                    assertThat(nestedContactType.getVersionedResourceUrl())
                            .isEqualTo(topLevelType.getVersionedResourceUrl());
                    assertThat(nestedContactType.isGenerated()).isTrue();
                    assertThat(nestedContactType.getDefinitionName()).isEqualTo("BackboneElement");
                    assertThat(nestedContactType.getDescription()).isEmpty();
                    assertThat(nestedContactType.getClassAnnotation()).contains(ClassAnnotation.BLOCK);
                    assertThat(nestedContactType.getTopLevelConfiguration()).isPresent();
                    assertThat(nestedContactType.getNestedConfiguration()).isPresent();
                    assertThat(nestedContactType.getAttributes())
                            .as("attributes of nested type generated for Patient.contact")
                            .singleElement()
                            .satisfies(attribute -> {
                                assertThat(attribute.getFhirName()).isEqualTo("contactExt");
                                assertThat(attribute.getElementId()).isEqualTo("Patient.contact.extension:contactExt");
                                assertThat(attribute.getMin()).isZero();
                                assertThat(attribute.getMax()).isOne();
                                assertThat(attribute.getModelTypes())
                                        .singleElement(); // no further checks at the moment
                                assertThat(attribute.isExtension()).isTrue();
                                assertThat(attribute.isModifier()).isFalse();
                                assertThat(attribute.getExtensionUrl())
                                        .contains("http://fhlintstone.de/test/pkg0020/test-extension-contact");
                            });
                    assertThat(nestedContactType.getNestedTypes())
                            .as("nested types of nested type generated for Patient.contact")
                            .isEmpty();
                });
    }

    @Test
    void test_NestedTypeGeneration_WithExtendedPrimitiveType()
            throws AmbiguousResourceURIException, GeneratorException {
        final var topLevelType = buildTypeInformationFor("pkg0020", "test-address");
        final var nestedTypes = topLevelType.getNestedTypes();
        assertThat(nestedTypes).size().as("number of generated nested types").isEqualTo(1);
        assertThat(nestedTypes)
                .filteredOn(t -> t.getElementId().orElse("").equals("Address.line"))
                .as("generated nested type for Address.line")
                .singleElement()
                .satisfies(nestedNameType -> {
                    assertThat(nestedNameType.getResourceURI()).isEqualTo(topLevelType.getResourceURI());
                    assertThat(nestedNameType.getVersionedResourceUrl())
                            .isEqualTo(topLevelType.getVersionedResourceUrl());
                    assertThat(nestedNameType.isGenerated()).isTrue();
                    assertThat(nestedNameType.getDefinitionName()).isEqualTo("string");
                    assertThat(nestedNameType.getDescription()).isEmpty();
                    assertThat(nestedNameType.getClassAnnotation()).contains(ClassAnnotation.DATATYPE);
                    assertThat(nestedNameType.getTopLevelConfiguration()).isPresent();
                    assertThat(nestedNameType.getNestedConfiguration()).isPresent();
                    assertThat(nestedNameType.getAttributes())
                            .as("attributes of nested type generated for Address.line")
                            .hasSize(2);
                    assertThat(nestedNameType.getAttributes())
                            .filteredOn(a -> a.getElementId().equals("Address.line.extension:streetName"))
                            .singleElement()
                            .satisfies(attribute -> {
                                assertThat(attribute.getFhirName()).isEqualTo("streetName");
                                assertThat(attribute.getMin()).isZero();
                                assertThat(attribute.getMax()).isOne();
                                assertThat(attribute.getModelTypes())
                                        .singleElement(); // no further checks at the moment
                                assertThat(attribute.isExtension()).isTrue();
                                assertThat(attribute.isModifier()).isFalse();
                                assertThat(attribute.getExtensionUrl())
                                        .contains("http://hl7.org/fhir/StructureDefinition/iso21090-ADXP-streetName");
                            });
                    assertThat(nestedNameType.getAttributes())
                            .filteredOn(a -> a.getElementId().equals("Address.line.extension:houseNumber"))
                            .singleElement()
                            .satisfies(attribute -> {
                                assertThat(attribute.getFhirName()).isEqualTo("houseNumber");
                                assertThat(attribute.getMin()).isZero();
                                assertThat(attribute.getMax()).isOne();
                                assertThat(attribute.getModelTypes())
                                        .singleElement(); // no further checks at the moment
                                assertThat(attribute.isExtension()).isTrue();
                                assertThat(attribute.isModifier()).isFalse();
                                assertThat(attribute.getExtensionUrl())
                                        .contains("http://hl7.org/fhir/StructureDefinition/iso21090-ADXP-houseNumber");
                            });
                    assertThat(nestedNameType.getNestedTypes())
                            .as("nested types of nested type generated for Address.line")
                            .isEmpty();
                });
    }

    @Test
    void test_NestedTypeGeneration_WithExtendedEnumeration() throws AmbiguousResourceURIException, GeneratorException {
        final var topLevelType = buildTypeInformationFor("pkg0025", "test-patient");
        final var nestedTypes = topLevelType.getNestedTypes();
        assertThat(nestedTypes).size().as("number of generated nested types").isEqualTo(1);
        assertThat(nestedTypes)
                .filteredOn(t -> t.getElementId().orElse("").equals("Patient.gender"))
                .as("generated nested type for Patient.gender")
                .singleElement()
                .satisfies(nestedNameType -> {
                    assertThat(nestedNameType.getResourceURI()).isEqualTo(topLevelType.getResourceURI());
                    assertThat(nestedNameType.getVersionedResourceUrl())
                            .isEqualTo(topLevelType.getVersionedResourceUrl());
                    assertThat(nestedNameType.isGenerated()).isTrue();
                    assertThat(nestedNameType.getDefinitionName()).isEqualTo("code");
                    assertThat(nestedNameType.getDescription()).isEmpty();
                    assertThat(nestedNameType.getClassAnnotation()).contains(ClassAnnotation.DATATYPE);
                    assertThat(nestedNameType.getTopLevelConfiguration()).isPresent();
                    assertThat(nestedNameType.getNestedConfiguration()).isPresent();
                    assertThat(nestedNameType.getAttributes())
                            .as("attributes of nested type generated for Patient.gender")
                            .singleElement()
                            .satisfies(attribute -> {
                                assertThat(attribute.getElementId()).isEqualTo("Patient.gender.extension:genderExt");
                                assertThat(attribute.getFhirName()).isEqualTo("genderExt");
                                assertThat(attribute.getMin()).isZero();
                                assertThat(attribute.getMax()).isOne();
                                assertThat(attribute.getModelTypes())
                                        .singleElement(); // no further checks at the moment
                                assertThat(attribute.isExtension()).isTrue();
                                assertThat(attribute.isModifier()).isFalse();
                                assertThat(attribute.getExtensionUrl())
                                        .contains(
                                                "http://fhlintstone.de/test/pkg0025/StructureDefinition/ExtensionGenderString");
                            });
                    assertThat(nestedNameType.getNestedTypes())
                            .as("nested types of nested type generated for Patient.gender")
                            .isEmpty();
                });
    }

    // ======================================================================================================
    // ==
    // == auxiliary stuff
    // ==
    // ======================================================================================================

    private ITypeInformation buildTypeInformationFor(final String packageName, String relativeType)
            throws AmbiguousResourceURIException, GeneratorException {
        Map<String, String> uriToClassNameMap;
        Optional<Consumer<StructureDefinitionClassConfiguration.StructureDefinitionClassConfigurationBuilder>>
                classConfigurator = Optional.empty();
        switch (packageName) {
            case "pkg0008":
                uriToClassNameMap = Map.of(
                        "http://fhlintstone.de/test/pkg0008/test-model",
                        "TestModel",
                        "http://fhlintstone.de/test/pkg0008/test-submodel",
                        "TestSubModel");
                if (relativeType.equals("test-model")) {
                    classConfigurator = Optional.of(classConfigBuilder -> {
                        classConfigBuilder.withNestedClass(NestedClassConfiguration.builder()
                                .withElementId("test-model.FieldFive")
                                .withClassName("FieldFiveType")
                                .withSuperClass("org.hl7.fhir.r4.model.BackboneElement")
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
                                .withNestedClass(NestedClassConfiguration.builder()
                                        .withElementId("Patient.name")
                                        .withClassName("ExtendedName")
                                        .withSuperClass("org.hl7.fhir.r4.model.HumanName")
                                        .withInstantiation(StructureClassInstantiation.DEFAULT)
                                        .build())
                                .withNestedClass(NestedClassConfiguration.builder()
                                        .withElementId("Patient.contact")
                                        .withClassName("ExtendedContact")
                                        .withSuperClass("org.hl7.fhir.r4.model.BackboneElement")
                                        .withInstantiation(StructureClassInstantiation.DEFAULT)
                                        .build());
                    });
                }
                if (relativeType.equals("test-address")) {
                    classConfigurator = Optional.of(classConfigBuilder -> {
                        classConfigBuilder.withNestedClass(NestedClassConfiguration.builder()
                                .withElementId("Address.line")
                                .withClassName("ExtendedLine")
                                .withSuperClass("org.hl7.fhir.r4.model.StringType")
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
                        classConfigBuilder.withNestedClass(NestedClassConfiguration.builder()
                                .withElementId("Patient.address")
                                .withClassName("ExtendedAddress")
                                .withSuperClass("org.hl7.fhir.r4.model.Address")
                                .withInstantiation(StructureClassInstantiation.DEFAULT)
                                .build());
                    });
                }
                break;
            case "pkg0025":
                uriToClassNameMap = Map.of("http://fhlintstone.de/test/pkg0025/test-patient", "TestPatient");
                if (relativeType.equals("test-patient")) {
                    classConfigurator = Optional.of(classConfigBuilder -> {
                        classConfigBuilder.withNestedClass(NestedClassConfiguration.builder()
                                .withElementId("Patient.gender")
                                .withClassName("ExtendedGender")
                                .withSuperClass(
                                        "org.hl7.fhir.r4.model.Enumeration<org.hl7.fhir.r4.model.Enumerations.AdministrativeGender>")
                                .withInstantiation(StructureClassInstantiation.DEFAULT)
                                .build());
                    });
                }
                break;
            default:
                throw new UnsupportedOperationException("Unknown package name");
        }
        return buildTypeInformationFor(
                "name.space",
                uriToClassNameMap,
                String.format("http://fhlintstone.de/test/%s/%s", packageName, relativeType),
                classConfigurator);
    }

    private ITypeInformation buildTypeInformationFor(
            String namespace,
            Map<String, String> uriToClassNameMap,
            String target,
            Optional<Consumer<StructureDefinitionClassConfiguration.StructureDefinitionClassConfigurationBuilder>>
                    classConfigurator)
            throws AmbiguousResourceURIException, GeneratorException {
        final var classConfigurations = new ArrayList<StructureDefinitionClassConfiguration>();
        for (final var entry : uriToClassNameMap.entrySet()) {
            final var structureDefinitionURI = URI.create(entry.getKey());
            final var classConfigurationBuilder = StructureDefinitionClassConfiguration.builder()
                    .withStructureDefinition(structureDefinitionURI)
                    .withInstantiation(StructureClassInstantiation.DEFAULT)
                    .withClassName(entry.getValue());
            if (classConfigurator.isPresent()) {
                classConfigurator.get().accept(classConfigurationBuilder);
            }
            classConfigurations.add(classConfigurationBuilder.build());
        }
        final var configuration = ProcessConfiguration.builder()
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
        return this.builder.buildTypeInformation(configuration, dependencyNode).orElseThrow();
    }
}
