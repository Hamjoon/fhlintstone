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
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ca.uhn.fhir.model.api.annotation.Child;
import ca.uhn.fhir.model.api.annotation.Extension;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.ITypeSpecification;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.config.api.StructureClassInstantiation;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4.model.BackboneElement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@Tag("UnitTest")
class TypeInformationConverterTest {

    @Mock
    ProcessConfiguration processConfiguration;

    @Mock(answer = Answers.CALLS_REAL_METHODS)
    StructureDefinitionClassConfiguration classConfiguration;

    @Mock
    ITypeInformation typeInformation;

    @Mock
    IFrameworkTypeLocator frameworkTypeLocator;

    @Mock
    IGeneratedTypeNameRegistry generatedTypeNameRegistry;

    @Mock
    ITypeMapper typeMapper;

    MockitoSession mockito;

    private TypeInformationConverter converter;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        when(this.typeInformation.getTopLevelConfiguration()).thenReturn(Optional.of(this.classConfiguration));
        this.converter = new TypeInformationConverter(
                this.frameworkTypeLocator, this.generatedTypeNameRegistry, this.typeMapper);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_MustTransferClassHeaderInformation() throws GeneratorException {
        final var outputPath = "the/path";
        when(this.processConfiguration.getOutputPath()).thenReturn(outputPath);

        final var uri = "http://foo.bar";
        final var resourceURI = URI.create(uri);
        when(this.typeInformation.getCanonicalURI()).thenReturn(resourceURI);
        when(this.typeInformation.getVersionedCanonicalURI()).thenReturn(uri);

        final var base = "http://foo.base";
        final var baseURI = URI.create(base);
        when(this.typeInformation.getBaseDefinition()).thenReturn(baseURI);

        final var definitionName = "TheDefinition";
        when(this.typeInformation.getDefinitionName()).thenReturn(definitionName);

        final var className = mock(ClassName.class);
        when(this.generatedTypeNameRegistry.getClassName(resourceURI)).thenReturn(Optional.of(className));

        final var parentClassName = mock(ClassName.class);
        final var mappedParentClassName = mockMappedType("BaseTypeCode", parentClassName);
        when(this.typeMapper.determineSuperclass(this.typeInformation)).thenReturn(mappedParentClassName);

        final var frameworkClassName = ClassName.get(Extension.class); // must be a class resolvable for reflection
        final var mappedFrameworkSuperclass = mockMappedType("FrameworkTypeCode", frameworkClassName);
        when(this.typeMapper.determineFrameworkSuperclass(this.typeInformation)).thenReturn(mappedFrameworkSuperclass);
        when(this.frameworkTypeLocator.determineConstructors(frameworkClassName))
                .thenReturn(ImmutableList.of());

        when(this.typeInformation.isGenerated()).thenReturn(true);
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getOutputPath()).isEqualTo(outputPath);
        assertThat(classData.getClassName()).isEqualTo(className);
        assertThat(classData.getSuperclassName()).isEqualTo(parentClassName);
        assertThat(classData.getStructureDefinitionURL()).isEqualTo(uri);
        assertThat(classData.getStructureDefinitionName()).isEqualTo(definitionName);
        assertThat(classData.isAbstractClass()).isFalse();
    }

    @Test
    void test_MustTransferConstructor() throws GeneratorException {
        when(this.processConfiguration.getOutputPath()).thenReturn("the/path");

        final String uri = "http://foo.bar";
        final var resourceURI = URI.create(uri);
        when(this.typeInformation.getCanonicalURI()).thenReturn(resourceURI);
        when(this.typeInformation.getVersionedCanonicalURI()).thenReturn(uri);

        when(this.typeInformation.getBaseDefinition()).thenReturn(URI.create("http://foo.base"));
        when(this.typeInformation.getDefinitionName()).thenReturn("TheDefinition");
        when(this.generatedTypeNameRegistry.getClassName(resourceURI)).thenReturn(Optional.of(mock(ClassName.class)));

        final var parentClassName = mock(ClassName.class);
        final var mappedParentClassName = mockMappedType("BaseTypeCode", parentClassName);
        when(this.typeMapper.determineSuperclass(this.typeInformation)).thenReturn(mappedParentClassName);

        final var frameworkClassName = ClassName.get(Extension.class); // must be a class resolvable for reflection
        final var mappedFrameworkSuperclass = mockMappedType("FrameworkTypeCode", frameworkClassName);
        when(this.typeMapper.determineFrameworkSuperclass(this.typeInformation)).thenReturn(mappedFrameworkSuperclass);

        final var frameworkConstructorParameterType = mock(TypeName.class, "param type");
        final var frameworkConstructorParameter = mock(IFrameworkTypeLocator.ConstructorParameter.class);
        when(frameworkConstructorParameter.name()).thenReturn("paramName");
        when(frameworkConstructorParameter.type()).thenReturn(frameworkConstructorParameterType);
        final var frameworkConstructor = mock(IFrameworkTypeLocator.Constructor.class);
        when(frameworkConstructor.deprecated()).thenReturn(false);
        when(frameworkConstructor.parameters()).thenReturn(ImmutableList.of(frameworkConstructorParameter));

        when(this.frameworkTypeLocator.determineConstructors(frameworkClassName))
                .thenReturn(ImmutableList.of(frameworkConstructor));

        when(this.typeInformation.isGenerated()).thenReturn(true);
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getConstructors()).singleElement().satisfies(actualConstructor -> {
            assertThat(actualConstructor.isDeprecated()).isFalse();
            assertThat(actualConstructor.getParameters()).singleElement().satisfies(actualParameter -> {
                assertThat(actualParameter.name()).isEqualTo("paramName");
                assertThat(actualParameter.type()).isEqualTo(frameworkConstructorParameterType);
            });
        });
    }

    @Test
    void test_MustFlagClassAsAbstract() throws GeneratorException {
        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());
        when(this.classConfiguration.getInstantiation()).thenReturn(StructureClassInstantiation.ABSTRACT);

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.isAbstractClass()).isTrue();
    }

    @Test
    void test_MustTransferClassAnnotation() throws GeneratorException {
        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.RESOURCE));

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getClassAnnotation()).contains(ClassAnnotation.RESOURCE);
    }

    @ParameterizedTest
    @CsvSource({"true, http://foo.bar|1.0.0", "false, http://foo.bar"})
    void test_MustTransferVersionedUrl(boolean useVersion, String expectedResourceUrl) throws GeneratorException {
        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");

        final var uri = "http://foo.bar";
        final var versionedResourceUrl = "http://foo.bar|1.0.0";
        final var resourceURI = URI.create(uri);

        when(this.typeInformation.getCanonicalURI()).thenReturn(resourceURI);
        when(this.typeInformation.getVersionedCanonicalURI()).thenReturn(versionedResourceUrl);
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        when(this.classConfiguration.useVersion()).thenReturn(useVersion);

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getStructureDefinitionURL()).isEqualTo(expectedResourceUrl);
    }

    @Test
    void test_MustCreateAttribute_NonRepeating() throws GeneratorException {
        final var attributeType = mock(TypeName.class);
        final var typeAttribute = mock(ITypeAttribute.class);
        when(typeAttribute.getFhirName()).thenReturn("fhirName");
        when(typeAttribute.getMax()).thenReturn(1);

        final var modelType = mockMappedType("TheTypeCode", attributeType);
        when(this.typeMapper.determineAttributeTypes(this.typeInformation, typeAttribute))
                .thenReturn(ImmutableList.of(modelType));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(typeAttribute));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);

        assertThat(classData.getAttributes())
                .filteredOn(at -> at.getName().equals("fhirName"))
                .hasSize(1)
                .allSatisfy(classAttribute -> {
                    assertThat(classAttribute.getAttributeType()).isEqualTo(attributeType);
                    assertThat(classAttribute.isRepeating()).isFalse();
                    assertThat(classAttribute.getActualType()).isEqualTo(attributeType);
                    assertThat(classAttribute.getCreationType()).isEqualTo(attributeType);
                    assertThat(classAttribute.getAccessorGenerationMode())
                            .isEqualTo(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT);
                });
    }

    @ParameterizedTest
    @CsvSource({
        "defaultCase, defaultCase",
        "contains Whitespace, containsWhitespace",
        "forbidden:Character, forbiddenCharacter",
        "nonÄSCÍÌCharacter, nonSCCharacter",
        "FirstUpper, firstUpper",
        "name-with-dashes, nameWithDashes",
        "class, _class"
    })
    void test_MustCreateAttribute_ConvertingAttributeName(String fhirName, String attributeName)
            throws GeneratorException {
        final var attributeType = mock(TypeName.class);
        final var typeAttribute = mock(ITypeAttribute.class);
        when(typeAttribute.getFhirName()).thenReturn(fhirName);
        when(typeAttribute.getMax()).thenReturn(1);

        final var modelType = mockMappedType("TheTypeCode", attributeType);
        when(this.typeMapper.determineAttributeTypes(this.typeInformation, typeAttribute))
                .thenReturn(ImmutableList.of(modelType));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(typeAttribute));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);

        assertThat(classData.getAttributes()).hasSize(1).allSatisfy(classAttribute -> {
            assertThat(classAttribute.getName()).isEqualTo(attributeName);
        });
    }

    @Test
    void test_MustCreateAttribute_Repeating() throws GeneratorException {
        final var attributeType = mock(TypeName.class);
        final var typeAttribute = mock(ITypeAttribute.class);
        when(typeAttribute.getFhirName()).thenReturn("fhirName");
        when(typeAttribute.getMax()).thenReturn(42);

        final var modelType = mockMappedType("TheTypeCode", attributeType);
        when(this.typeMapper.determineAttributeTypes(this.typeInformation, typeAttribute))
                .thenReturn(ImmutableList.of(modelType));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(typeAttribute));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);

        final var listType = ParameterizedTypeName.get(ClassName.get(List.class), attributeType);
        final var arrayListType = ParameterizedTypeName.get(ClassName.get(ArrayList.class), attributeType);

        assertThat(classData.getAttributes())
                .filteredOn(at -> at.getName().equals("fhirName"))
                .hasSize(1)
                .allSatisfy(classAttribute -> {
                    assertThat(classAttribute.getAttributeType()).isEqualTo(attributeType);
                    assertThat(classAttribute.isRepeating()).isTrue();
                    assertThat(classAttribute.getActualType()).isEqualTo(listType);
                    assertThat(classAttribute.getCreationType()).isEqualTo(arrayListType);
                    assertThat(classAttribute.getAccessorGenerationMode())
                            .isEqualTo(AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT);
                });
    }

    @Test
    void test_MustTransferAttributeDescription() throws GeneratorException {
        final var attributeType = mock(TypeName.class);
        final var typeAttribute = mock(ITypeAttribute.class);
        when(typeAttribute.getFhirName()).thenReturn("fhirName");
        when(typeAttribute.getDefinition()).thenReturn(Optional.of("defText"));
        when(typeAttribute.getShortDefinition()).thenReturn(Optional.of("shortText"));

        final var modelType = mockMappedType("TheTypeCode", attributeType);
        when(this.typeMapper.determineAttributeTypes(this.typeInformation, typeAttribute))
                .thenReturn(ImmutableList.of(modelType));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(typeAttribute));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getAttributes())
                .filteredOn(a -> a.getName().equals("fhirName"))
                .hasSize(1)
                .allSatisfy(classAttribute -> {
                    assertThat(classAttribute.getDescription()).hasValueSatisfying(s -> s.contains("defText"));
                    assertThat(classAttribute.getDescription()).hasValueSatisfying(s -> s.contains("shortText"));
                });
    }

    @Test
    void test_MustTransferAttributeDefinition() throws GeneratorException {
        final var attributeType = mock(TypeName.class);
        final var typeAttribute = mock(ITypeAttribute.class);
        when(typeAttribute.getFhirName()).thenReturn("fhirName");
        when(typeAttribute.getDefinition()).thenReturn(Optional.of("defText"));

        final var modelType = mockMappedType("TheTypeCode", attributeType);
        when(this.typeMapper.determineAttributeTypes(this.typeInformation, typeAttribute))
                .thenReturn(ImmutableList.of(modelType));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(typeAttribute));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getAttributes())
                .filteredOn(a -> a.getName().equals("fhirName"))
                .hasSize(1)
                .allSatisfy(classAttribute -> {
                    assertThat(classAttribute.getDefinition()).contains("defText");
                });
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void test_MustTransferDerivedFromPrimitiveType(boolean isDerived) throws GeneratorException {
        final var attributeType = mock(TypeName.class);
        final var typeAttribute = mock(ITypeAttribute.class);
        when(typeAttribute.getFhirName()).thenReturn("fhirName");

        final var modelType = mockMappedType("TheTypeCode", attributeType);
        when(this.typeMapper.determineAttributeTypes(this.typeInformation, typeAttribute))
                .thenReturn(ImmutableList.of(modelType));
        when(this.typeMapper.isDerivedFromPrimitiveType(this.typeInformation, typeAttribute))
                .thenReturn(isDerived);

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(typeAttribute));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getAttributes())
                .filteredOn(a -> a.getName().equals("fhirName"))
                .hasSize(1)
                .allSatisfy(classAttribute -> {
                    assertThat(classAttribute.isDerivedFromPrimitiveType()).isEqualTo(isDerived);
                });
    }

    @Test
    void test_MustTransferAttributeFhirNameAndElementId() throws GeneratorException {
        final var attributeType = mock(TypeName.class);
        final var typeAttribute = mock(ITypeAttribute.class);
        when(typeAttribute.getFhirName()).thenReturn("fhirName");
        when(typeAttribute.getElementId()).thenReturn("elementId");

        final var modelType = mockMappedType("TheTypeCode", attributeType);
        when(this.typeMapper.determineAttributeTypes(this.typeInformation, typeAttribute))
                .thenReturn(ImmutableList.of(modelType));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(typeAttribute));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getAttributes())
                .filteredOn(a -> a.getName().equals("fhirName"))
                .hasSize(1)
                .allSatisfy(classAttribute -> {
                    assertThat(classAttribute.getFhirName()).isEqualTo("fhirName");
                    assertThat(classAttribute.getElementId()).isEqualTo("elementId");
                });
    }

    @Test
    void test_MustTransferCardinalities() throws GeneratorException {
        final var attributeType = mock(TypeName.class);
        final var typeAttribute = mock(ITypeAttribute.class);
        when(typeAttribute.getFhirName()).thenReturn("fhirName");
        when(typeAttribute.getElementId()).thenReturn("elementId");
        when(typeAttribute.getMin()).thenReturn(1);
        when(typeAttribute.getMax()).thenReturn(42);

        final var modelType = mockMappedType("TheTypeCode", attributeType);
        when(this.typeMapper.determineAttributeTypes(this.typeInformation, typeAttribute))
                .thenReturn(ImmutableList.of(modelType));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(typeAttribute));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getAttributes())
                .filteredOn(a -> a.getName().equals("fhirName"))
                .hasSize(1)
                .allSatisfy(classAttribute -> {
                    assertThat(classAttribute.getMin()).isEqualTo(1);
                    assertThat(classAttribute.getMax()).isEqualTo(42);
                });
    }

    @Test
    void test_MustTransferExtensionUrl() throws GeneratorException {
        final var attributeType = mock(TypeName.class);
        final var typeAttribute = mock(ITypeAttribute.class);
        when(typeAttribute.getFhirName()).thenReturn("fhirName");
        when(typeAttribute.isExtension()).thenReturn(true);
        when(typeAttribute.getExtensionUrl()).thenReturn(Optional.of("FooBar"));

        final var modelType = mockMappedType("TheTypeCode", attributeType);
        when(this.typeMapper.determineAttributeTypes(this.typeInformation, typeAttribute))
                .thenReturn(ImmutableList.of(modelType));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(typeAttribute));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getAttributes())
                .filteredOn(classAttribute -> classAttribute.getName().equals("fhirName"))
                .hasSize(1)
                .allSatisfy(classAttribute -> {
                    assertThat(classAttribute.getAnnotations())
                            .filteredOn(classAnnotation ->
                                    classAnnotation.getAnnotation().equals(ClassName.get(Extension.class)))
                            .hasSize(1)
                            .allSatisfy(classAnnotation -> {
                                final var params = classAnnotation.getParameters();
                                assertThat(params).containsEntry("url", "FooBar");
                            });
                });
    }

    @Test
    void test_MustCreateAttribute_WithMultipleTypes() throws GeneratorException {
        final var genericType = mock(TypeName.class);
        when(this.frameworkTypeLocator.getGenericType()).thenReturn(genericType);

        final var typeAttribute = mock(ITypeAttribute.class);
        when(typeAttribute.getFhirName()).thenReturn("fhirName");
        when(typeAttribute.getMax()).thenReturn(1);

        final var modelType1 = mock(TypeName.class, "model type 1");
        final var modelType2 = mock(TypeName.class, "model type 2");
        final var modelType3 = mock(TypeName.class, "model type 3");
        final var mappedModelType1 = mockMappedType("TheTypeCode1", modelType1);
        final var mappedModelType2 = mockMappedType("TheTypeCode2", modelType2);
        final var mappedModelType3 = mockMappedType("TheTypeCode3", modelType3);
        when(mappedModelType1.getType()).thenReturn(modelType1);
        when(mappedModelType2.getType()).thenReturn(modelType2);
        when(mappedModelType3.getType()).thenReturn(modelType3);

        when(this.typeMapper.determineAttributeTypes(this.typeInformation, typeAttribute))
                .thenReturn(ImmutableList.of(mappedModelType1, mappedModelType2, mappedModelType3));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(typeAttribute));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getAttributes())
                .filteredOn(at -> at.getName().equals("fhirName"))
                .hasSize(1)
                .allSatisfy(classAttribute -> {
                    assertThat(classAttribute.getAttributeType()).isEqualTo(genericType);
                    assertThat(classAttribute.getActualType()).isEqualTo(genericType);
                    assertThat(classAttribute.getCreationType()).isEqualTo(genericType);
                    assertThat(classAttribute.getAccessorGenerationMode())
                            .isEqualTo(AccessorGenerationMode.MULTI_TYPE_NON_REPEATING);
                    assertThat(classAttribute.getAnnotations())
                            .filteredOn(as -> as.getAnnotation().equals(ClassName.get(Child.class)))
                            .hasSize(1)
                            .allSatisfy(annotation -> {
                                assertThat(annotation.getParameters())
                                        .containsKey("type")
                                        .extractingByKey("type")
                                        .isInstanceOf(TypeName.class.arrayType());
                                final var types =
                                        (Object[]) annotation.getParameters().get("type");
                                assertThat(types).containsOnly(modelType1, modelType2, modelType3);
                            });
                });
    }

    @Test
    void test_MustTransferMultipleAttribute() throws GeneratorException {
        final var attributeType = mock(TypeName.class);
        final var typeAttribute = mock(ITypeAttribute.class);
        when(typeAttribute.getFhirName()).thenReturn("fhirName");
        when(typeAttribute.getMax()).thenReturn(42);

        final var modelType = mockMappedType("TheTypeCode", attributeType);
        when(this.typeMapper.determineAttributeTypes(this.typeInformation, typeAttribute))
                .thenReturn(ImmutableList.of(modelType));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(typeAttribute));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getAttributes())
                .filteredOn(at -> at.getName().equals("fhirName"))
                .hasSize(1)
                .allSatisfy(classAttribute -> {
                    assertThat(classAttribute.isRepeating()).isTrue();
                });
    }

    @Test
    void test_MustRecognizeUnlimitedAttribute() throws GeneratorException {
        final var attributeType = mock(TypeName.class);
        final var typeAttribute = mock(ITypeAttribute.class);
        when(typeAttribute.getFhirName()).thenReturn("fhirName");
        when(typeAttribute.getMax()).thenReturn(Child.MAX_UNLIMITED);

        final var modelType = mockMappedType("TheTypeCode", attributeType);
        when(this.typeMapper.determineAttributeTypes(this.typeInformation, typeAttribute))
                .thenReturn(ImmutableList.of(modelType));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(typeAttribute));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getAttributes())
                .filteredOn(at -> at.getName().equals("fhirName"))
                .hasSize(1)
                .allSatisfy(classAttribute -> {
                    assertThat(classAttribute.getAttributeType()).isEqualTo(attributeType);
                    assertThat(classAttribute.isRepeating()).isTrue();
                });
    }

    @Test
    void test_MustSetPropertyType_ForSingleType() throws GeneratorException {
        final var attributeType = mock(TypeName.class);
        final var typeAttribute = mock(ITypeAttribute.class);
        when(typeAttribute.getFhirName()).thenReturn("fhirName");
        when(typeAttribute.getMax()).thenReturn(1);

        final var modelType = mockMappedType("TheTypeCode", attributeType);
        when(this.typeMapper.determineAttributeTypes(this.typeInformation, typeAttribute))
                .thenReturn(ImmutableList.of(modelType));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(typeAttribute));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getAttributes())
                .filteredOn(at -> at.getName().equals("fhirName"))
                .hasSize(1)
                .allSatisfy(classAttribute -> {
                    assertThat(classAttribute.getPropertyTypes()).containsOnly("TheTypeCode");
                });
    }

    @Test
    void test_MustSetPropertyType_ForMultipleTypes() throws GeneratorException {
        final var typeAttribute = mock(ITypeAttribute.class);
        when(typeAttribute.getFhirName()).thenReturn("fhirName");
        when(typeAttribute.getMax()).thenReturn(1);

        final var attributeType1 = mock(TypeName.class);
        final var attributeType2 = mock(TypeName.class);
        final var modelType1 = mockMappedType("TheFirstTypeCode", attributeType1);
        final var modelType2 = mockMappedType("TheSecondTypeCode", attributeType2);
        when(this.typeMapper.determineAttributeTypes(this.typeInformation, typeAttribute))
                .thenReturn(ImmutableList.of(modelType1, modelType2));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of(typeAttribute));
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getAttributes())
                .filteredOn(at -> at.getName().equals("fhirName"))
                .hasSize(1)
                .allSatisfy(classAttribute -> {
                    assertThat(classAttribute.getPropertyTypes()).containsOnly("TheFirstTypeCode", "TheSecondTypeCode");
                });
    }

    @Test
    void test_MustTransferFixedValue_ForSimpleValue_NoTypeCode() throws GeneratorException {
        final var targetValue = mock(StringifiedValue.class);
        when(targetValue.getValue()).thenReturn("the value");
        when(targetValue.isLiteral()).thenReturn(true);

        final var simpleFixedValue = mock(ITypeFixedValue.class);
        when(simpleFixedValue.isComplex()).thenReturn(false);
        when(simpleFixedValue.getElementId()).thenReturn("Parent.elementId");
        when(simpleFixedValue.getElementPath()).thenReturn("Parent.elementId");
        when(simpleFixedValue.getLocalName()).thenReturn("elementId");
        when(simpleFixedValue.getTypes()).thenReturn(ImmutableList.of());
        when(simpleFixedValue.getValue()).thenReturn(Optional.of(targetValue));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of(simpleFixedValue));
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        assertThatExceptionOfType(GeneratorException.class)
                .isThrownBy(() -> this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation));
    }

    @Test
    void test_MustTransferFixedValue_ForSimpleValue_SingleTypeCode() throws GeneratorException {
        final var targetValue = mock(StringifiedValue.class);
        when(targetValue.getValue()).thenReturn("the value");
        when(targetValue.isLiteral()).thenReturn(true);

        final var typeCodeURI = mock(URI.class);
        final var fixedValueType = mockTypeSpecification(typeCodeURI);

        final var simpleFixedValue = mock(ITypeFixedValue.class);
        when(simpleFixedValue.isComplex()).thenReturn(false);
        when(simpleFixedValue.getElementId()).thenReturn("Parent.elementId");
        when(simpleFixedValue.getElementPath()).thenReturn("Parent.elementId");
        when(simpleFixedValue.getLocalName()).thenReturn("elementId");
        when(simpleFixedValue.getTypes()).thenReturn(ImmutableList.of(fixedValueType));
        when(simpleFixedValue.getValue()).thenReturn(Optional.of(targetValue));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of(simpleFixedValue));
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var propertyType = mock(TypeName.class);
        when(this.frameworkTypeLocator.determineType(typeCodeURI)).thenReturn(Optional.of(propertyType));

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getFixedValueRules()).hasSize(1).allSatisfy(rule -> {
            assertThat(rule.getPath()).isEqualTo("Parent.elementId");
            assertThat(rule.getPropertyName()).isEqualTo("elementId");
            assertThat(rule.getPrefix()).isEmpty();
            assertThat(rule.getPropertyType()).isEqualTo(propertyType);
            assertThat(rule.getValue()).contains("the value");
            assertThat(rule.isLiteral()).isTrue();
            assertThat(rule.getProperties()).isEmpty();
        });
    }

    @Test
    void test_MustTransferFixedValue_ForSimpleValue_MultipleTypeCodes() throws GeneratorException {
        final var targetValue = mock(StringifiedValue.class);
        when(targetValue.getValue()).thenReturn("the value");
        when(targetValue.isLiteral()).thenReturn(true);

        final var typeCodeURI1 = mock(URI.class);
        final var fixedValueType1 = mockTypeSpecification(typeCodeURI1);

        final var typeCodeURI2 = mock(URI.class);
        final var fixedValueType2 = mockTypeSpecification(typeCodeURI2);

        final var simpleFixedValue = mock(ITypeFixedValue.class);
        when(simpleFixedValue.isComplex()).thenReturn(false);
        when(simpleFixedValue.getElementId()).thenReturn("Parent.elementId");
        when(simpleFixedValue.getElementPath()).thenReturn("Parent.elementId");
        when(simpleFixedValue.getLocalName()).thenReturn("elementId");
        when(simpleFixedValue.getTypes()).thenReturn(ImmutableList.of(fixedValueType1, fixedValueType2));
        when(simpleFixedValue.getValue()).thenReturn(Optional.of(targetValue));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of(simpleFixedValue));
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        assertThatExceptionOfType(GeneratorException.class)
                .isThrownBy(() -> this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation));
    }

    @Test
    void test_MustTransferFixedValue_ForComplexValue() throws GeneratorException {
        final var component1Value = mock(StringifiedValue.class);
        when(component1Value.getValue()).thenReturn("the value");
        when(component1Value.isLiteral()).thenReturn(false);

        final var component1TypeCodeURI = mock(URI.class);
        final var component1FixedValueType = mockTypeSpecification(component1TypeCodeURI);

        final var component1PropertyType = mock(TypeName.class);
        when(this.frameworkTypeLocator.determineType(component1TypeCodeURI))
                .thenReturn(Optional.of(component1PropertyType));

        final var component1FixedValue = mock(ITypeFixedValue.class);
        when(component1FixedValue.isComplex()).thenReturn(false);
        when(component1FixedValue.getElementId()).thenReturn("Parent.elementId.stringElement");
        when(component1FixedValue.getElementPath()).thenReturn("Parent.elementId.stringElement");
        when(component1FixedValue.getLocalName()).thenReturn("stringElement");
        when(component1FixedValue.getTypes()).thenReturn(ImmutableList.of(component1FixedValueType));
        when(component1FixedValue.getValue()).thenReturn(Optional.of(component1Value));

        final var component2Value = mock(StringifiedValue.class);
        when(component2Value.getValue()).thenReturn("42");
        when(component2Value.isLiteral()).thenReturn(true);

        final var component2TypeCodeURI = mock(URI.class);
        final var component2FixedValueType = mockTypeSpecification(component2TypeCodeURI);

        final var component2PropertyType = mock(TypeName.class);
        when(this.frameworkTypeLocator.determineType(component2TypeCodeURI))
                .thenReturn(Optional.of(component2PropertyType));

        final var component2FixedValue = mock(ITypeFixedValue.class);
        when(component2FixedValue.isComplex()).thenReturn(false);
        when(component2FixedValue.getElementId()).thenReturn("Parent.elementId.integerElement");
        when(component2FixedValue.getElementPath()).thenReturn("Parent.elementId.integerElement");
        when(component2FixedValue.getLocalName()).thenReturn("integerElement");
        when(component2FixedValue.getTypes()).thenReturn(ImmutableList.of(component2FixedValueType));
        when(component2FixedValue.getValue()).thenReturn(Optional.of(component2Value));

        final var complexTypeCodeURI = mock(URI.class);
        final var complexFixedValueType = mockTypeSpecification(complexTypeCodeURI);

        final var complexPropertyType = mock(TypeName.class);
        when(this.frameworkTypeLocator.determineType(complexTypeCodeURI)).thenReturn(Optional.of(complexPropertyType));

        final var complexFixedValue = mock(ITypeFixedValue.class);
        when(complexFixedValue.isComplex()).thenReturn(true);
        when(complexFixedValue.getElementId()).thenReturn("Parent.elementId");
        when(complexFixedValue.getElementPath()).thenReturn("Parent.elementId");
        when(complexFixedValue.getLocalName()).thenReturn("elementId");
        when(complexFixedValue.getTypes()).thenReturn(ImmutableList.of(complexFixedValueType));
        when(complexFixedValue.getComponentValues())
                .thenReturn(ImmutableList.of(component1FixedValue, component2FixedValue));

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of(complexFixedValue));
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of());

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getFixedValueRules()).hasSize(1).allSatisfy(rule -> {
            assertThat(rule.getPath()).isEqualTo("Parent.elementId");
            assertThat(rule.getPropertyName()).isEqualTo("elementId");
            assertThat(rule.getPrefix()).isEmpty();
            assertThat(rule.getPropertyType()).isEqualTo(complexPropertyType);
            assertThat(rule.getValue()).isEmpty();
            assertThat(rule.getProperties()).hasSize(2);
        });
        final var subRules = classData.getFixedValueRules().get(0).getProperties();
        assertThat(subRules)
                .filteredOn(r -> r.getPath().equals("Parent.elementId.stringElement"))
                .hasSize(1)
                .allSatisfy(subRule -> {
                    assertThat(subRule.getPropertyName()).isEqualTo("stringElement");
                    assertThat(subRule.getPrefix()).contains("elementId");
                    assertThat(subRule.getPropertyType()).isEqualTo(component1PropertyType);
                    assertThat(subRule.getValue()).contains("the value");
                    assertThat(subRule.isLiteral()).isFalse();
                    assertThat(subRule.getProperties()).isEmpty();
                });
        assertThat(subRules)
                .filteredOn(r -> r.getPath().equals("Parent.elementId.integerElement"))
                .hasSize(1)
                .allSatisfy(subRule -> {
                    assertThat(subRule.getPropertyName()).isEqualTo("integerElement");
                    assertThat(subRule.getPrefix()).contains("elementId");
                    assertThat(subRule.getPropertyType()).isEqualTo(component2PropertyType);
                    assertThat(subRule.getValue()).contains("42");
                    assertThat(subRule.isLiteral()).isTrue();
                    assertThat(subRule.getProperties()).isEmpty();
                });
    }

    @Test
    void test_MustTransferNestedType() throws GeneratorException {
        final String uri = "http://foo.bar";
        final var resourceURI = URI.create(uri);
        final var attributeType = mock(TypeName.class);
        final var typeAttribute = mock(ITypeAttribute.class);
        final String elementId = "The.Element.Id";
        when(typeAttribute.getElementId()).thenReturn(elementId);
        when(typeAttribute.getFhirName()).thenReturn("fhirName");
        when(typeAttribute.getMax()).thenReturn(1);

        final var nestedType = mock(ITypeInformation.class);
        when(nestedType.getCanonicalURI()).thenReturn(resourceURI);
        when(nestedType.getVersionedCanonicalURI()).thenReturn(uri);

        when(nestedType.getDefinitionName()).thenReturn("TheDefinition");
        final var nestedConfiguration = mock(NestedClassConfiguration.class, Mockito.CALLS_REAL_METHODS);
        when(nestedConfiguration.getInstantiation()).thenReturn(StructureClassInstantiation.DEFAULT);
        when(nestedConfiguration.getSuperClass()).thenReturn("the.package.NestedSuperclass");

        when(nestedType.getNestedConfiguration()).thenReturn(Optional.of(nestedConfiguration));
        when(nestedType.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.BLOCK));
        final var nestedTypeClassName = mock(ClassName.class, "nestedTypeClassName");
        when(this.generatedTypeNameRegistry.getNestedClassName(resourceURI, elementId))
                .thenReturn(Optional.of(nestedTypeClassName));
        final var nestedTypeBaseURI = URI.create("http://nested.base");
        when(nestedType.getBaseDefinition()).thenReturn(nestedTypeBaseURI);
        final var nestedTypeSuperclass = ClassName.bestGuess("the.package.NestedSuperclass");
        when(this.generatedTypeNameRegistry.getClassName(nestedTypeBaseURI))
                .thenReturn(Optional.of(nestedTypeSuperclass));
        when(this.generatedTypeNameRegistry.getNestedSuperclassName(resourceURI, elementId))
                .thenReturn(Optional.of(nestedTypeSuperclass));
        when(nestedType.getElementId()).thenReturn(Optional.of(elementId));
        when(nestedType.getAttributes()).thenReturn(ImmutableList.of(typeAttribute));
        when(nestedType.getFixedValues()).thenReturn(ImmutableList.of());
        when(nestedType.getTopLevelConfiguration()).thenReturn(Optional.of(this.classConfiguration));
        final var parentTypeSpecification = mockTypeSpecification(URI.create("http://nested.parent.type"));
        final var parentTypeSpecifications = ImmutableList.of(parentTypeSpecification);
        when(nestedType.getTypeSpecifications()).thenReturn(parentTypeSpecifications);

        final var modelType = mockMappedType("TheTypeCode", attributeType);
        when(this.typeMapper.determineAttributeTypes(nestedType, typeAttribute))
                .thenReturn(ImmutableList.of(modelType));

        final var frameworkClassName =
                ClassName.get(BackboneElement.class); // must be a class resolvable for reflection
        final var mappedFrameworkSuperclass = mockMappedType("FrameworkTypeCode", frameworkClassName);
        when(this.typeMapper.determineFrameworkSuperclasses(this.typeInformation, typeAttribute))
                .thenReturn(ImmutableList.of(mappedFrameworkSuperclass));
        when(this.typeMapper.determineFrameworkSuperclass(nestedType)).thenReturn(mappedFrameworkSuperclass);
        when(this.frameworkTypeLocator.determineConstructors(frameworkClassName))
                .thenReturn(ImmutableList.of());

        mockDefaultClassHeader();
        mockSupertype("BaseTypeCode");
        when(this.typeInformation.getAttributes()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getFixedValues()).thenReturn(ImmutableList.of());
        when(this.typeInformation.getNestedTypes()).thenReturn(ImmutableList.of(nestedType));

        final var classData = this.converter.buildGeneratorModel(this.processConfiguration, this.typeInformation);
        assertThat(classData.getNestedClasses()).singleElement().satisfies(nestedClass -> {
            assertThat(nestedClass.getElementId()).contains(elementId);
            assertThat(nestedClass.getClassName()).isEqualTo(nestedTypeClassName);
            assertThat(nestedClass.getSuperclassName()).isEqualTo(nestedTypeSuperclass);
            assertThat(nestedClass.isAbstractClass()).isFalse();
            assertThat(nestedClass.getClassAnnotation()).contains(ClassAnnotation.BLOCK);
            assertThat(nestedClass.getAttributes())
                    .filteredOn(at -> at.getName().equals("fhirName"))
                    .hasSize(1)
                    .allSatisfy(classAttribute -> {
                        assertThat(classAttribute.getAttributeType()).isEqualTo(attributeType);
                        assertThat(classAttribute.isRepeating()).isFalse();
                        assertThat(classAttribute.getActualType()).isEqualTo(attributeType);
                        assertThat(classAttribute.getCreationType()).isEqualTo(attributeType);
                        assertThat(classAttribute.getAccessorGenerationMode())
                                .isEqualTo(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT);
                    });
        });
    }

    private void mockDefaultClassHeader() throws GeneratorException {
        final String uri = "http://foo.bar";
        final var resourceURI = URI.create(uri);
        when(this.typeInformation.getCanonicalURI()).thenReturn(resourceURI);
        when(this.typeInformation.getVersionedCanonicalURI()).thenReturn(uri);

        final var baseURI = URI.create("http://foo.base");
        when(this.typeInformation.getBaseDefinition()).thenReturn(baseURI);

        final var className = mock(ClassName.class);
        when(this.generatedTypeNameRegistry.getClassName(resourceURI)).thenReturn(Optional.of(className));
        when(this.processConfiguration.getOutputPath()).thenReturn("the/path");
        when(this.typeInformation.isGenerated()).thenReturn(true);
        when(this.typeInformation.getDefinitionName()).thenReturn("TheDefinition");

        final var parentClassName = mock(ClassName.class);
        when(this.generatedTypeNameRegistry.getClassName(baseURI)).thenReturn(Optional.of(parentClassName));

        final var frameworkClassName = ClassName.get(Extension.class); // must be a class resolvable for reflection
        final var mappedFrameworkSuperclass = mockMappedType("FrameworkTypeCode", frameworkClassName);
        when(this.typeMapper.determineFrameworkSuperclass(this.typeInformation)).thenReturn(mappedFrameworkSuperclass);

        when(this.frameworkTypeLocator.determineConstructors(frameworkClassName))
                .thenReturn(ImmutableList.of());
    }

    private void mockSupertype(String baseTypeCode) throws GeneratorException {
        final var supertype = mock(TypeName.class);
        final var mappedSupertype = mockMappedType(baseTypeCode, supertype);
        when(this.typeMapper.determineSuperclass(this.typeInformation)).thenReturn(mappedSupertype);
    }

    private IMappedType mockMappedType(final String typeCode, final TypeName attributeType) {
        final var modelType = mock(IMappedType.class);
        when(modelType.getTypeCode()).thenReturn(typeCode);
        when(modelType.getTypeCodeURI()).thenReturn(mock(URI.class, String.format("%sURI", typeCode)));
        when(modelType.getType()).thenReturn(attributeType);
        return modelType;
    }

    private ITypeSpecification mockTypeSpecification(final URI typeCodeURI) {
        final var typeCode = mock(ITypeSpecification.TypeReference.class);
        when(typeCode.canonical()).thenReturn(typeCodeURI);
        final var fixedValueType = mock(ITypeSpecification.class);
        when(fixedValueType.getTypeCode()).thenReturn(typeCode);
        return fixedValueType;
    }
}
