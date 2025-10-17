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
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.ITypeSpecification;
import de.fhlintstone.accessors.implementations.ITypeSpecification.TypeReference;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.extern.slf4j.XSlf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatcher;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@XSlf4j
class TypeMapperTest {

    @Mock
    IAccessorProvider accessorProvider;

    @Mock
    IFrameworkTypeLocator frameworkTypeLocator;

    @Mock
    IGeneratedTypeNameRegistry generatedTypeNameRegistry;

    MockitoSession mockito;

    ITypeMapper mapper;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.mapper = mock(
                TypeMapper.class,
                withSettings()
                        .useConstructor(
                                this.accessorProvider, this.frameworkTypeLocator, this.generatedTypeNameRegistry)
                        .defaultAnswer(CALLS_REAL_METHODS));
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    // ======================================================================================================
    // ==
    // == tests for determineAttributeTypes(ITypeInformation typeInformation, ITypeAttribute sourceAttribute)
    // ==
    // ======================================================================================================

    @Test
    void test_determineAttributeTypes_noTypes() {
        final var structureCanonical = createURI("http://structure");

        // GIVEN an attribute that carries an empty list of type specifications
        final ImmutableList<ITypeSpecification> typeSpecifications = ImmutableList.of();
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        // GIVEN that no class or nested class is configured for the attribute
        when(this.generatedTypeNameRegistry.getClassName(structureCanonical)).thenReturn(Optional.empty());
        when(this.generatedTypeNameRegistry.getNestedClassName(structureCanonical, "The.Element.ID"))
                .thenReturn(Optional.empty());

        // GIVEN that no framework type is available for the type
        when(this.frameworkTypeLocator.determineFrameworkTypes(typeSpecifications))
                .thenReturn(ImmutableList.of());

        // WHEN the attribute type is mapped
        final var typeInformation = mockTypeInformation(structureCanonical);
        final var mappedTypes = this.mapper.determineAttributeTypes(typeInformation, sourceAttribute);

        // THEN an empty list is expected
        assertThat(mappedTypes).isEmpty();
    }

    @Test
    void test_determineAttributeTypes_singleFrameworkType() {
        final var structureCanonical = createURI("http://structure");

        // GIVEN an attribute that carries a single type specification
        final var typeCode = mockTypeReference("TypeCode", createURI("http://type-code"));
        final var typeSpecifications = ImmutableList.of(mockTypeSpecification(typeCode));
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        // GIVEN that no class or nested class is configured for the attribute
        when(this.generatedTypeNameRegistry.getClassName(structureCanonical)).thenReturn(Optional.empty());
        when(this.generatedTypeNameRegistry.getNestedClassName(structureCanonical, "The.Element.ID"))
                .thenReturn(Optional.empty());

        // GIVEN a framework type that can be selected for the type specifications
        final var frameworkType = mock(IMappedType.class, "framework type");
        when(this.frameworkTypeLocator.determineFrameworkTypes(typeSpecifications))
                .thenReturn(ImmutableList.of(frameworkType));

        // WHEN the attribute type is mapped
        final var typeInformation = mockTypeInformation(structureCanonical);
        final var mappedTypes = this.mapper.determineAttributeTypes(typeInformation, sourceAttribute);

        // THEN the framework type is expected as the single result
        assertThat(mappedTypes).singleElement().isEqualTo(frameworkType);
    }

    @Test
    void test_determineAttributeTypes_multipleFrameworkTypes() {
        final var structureCanonical = createURI("http://structure");

        // GIVEN an attribute that carries a single type specification
        final var typeCode = mockTypeReference("TypeCode", createURI("http://type-code"));
        final var typeSpecifications = ImmutableList.of(mockTypeSpecification(typeCode));
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        // GIVEN that no class or nested class is configured for the attribute
        when(this.generatedTypeNameRegistry.getClassName(structureCanonical)).thenReturn(Optional.empty());
        when(this.generatedTypeNameRegistry.getNestedClassName(structureCanonical, "The.Element.ID"))
                .thenReturn(Optional.empty());

        // GIVEN two framework types that are available for the type specification
        final var frameworkType1 = mock(IMappedType.class, "framework type 1");
        final var frameworkType2 = mock(IMappedType.class, "framework type 2");
        when(this.frameworkTypeLocator.determineFrameworkTypes(typeSpecifications))
                .thenReturn(ImmutableList.of(frameworkType1, frameworkType2));

        // WHEN the attribute type is mapped
        final var typeInformation = mockTypeInformation(structureCanonical);
        final var mappedTypes = this.mapper.determineAttributeTypes(typeInformation, sourceAttribute);

        // THEN the two framework types are expected as result
        assertThat(mappedTypes).containsOnly(frameworkType1, frameworkType2);
    }

    @Test
    void test_determineAttributeTypes_singleTopLevelType_withTypeCodeOnly() {
        final var structureCanonical = createURI("http://structure");

        // GIVEN an attribute that carries a single type specification with a type code only
        final var typeCodeURI = createURI("http://type-code");
        final var typeName = "TypeCode";
        final var typeSpecifications =
                ImmutableList.of(mockTypeSpecification(mockTypeReference(typeName, typeCodeURI)));
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        // GIVEN a top-level type is configured for the attribute type code
        final var typeCodeType = mock(ClassName.class, "type assigned via type code");
        when(this.generatedTypeNameRegistry.getClassName(typeCodeURI)).thenReturn(Optional.of(typeCodeType));

        // GIVEN a different class is configured for the structure (to ensure the classes aren't mixed up)
        final var structureType = mock(ClassName.class, "structure type");
        when(this.generatedTypeNameRegistry.getClassName(structureCanonical)).thenReturn(Optional.of(structureType));

        // GIVEN that no nested class is configured for the element
        when(this.generatedTypeNameRegistry.getNestedClassName(structureCanonical, "The.Element.ID"))
                .thenReturn(Optional.empty());

        // GIVEN that no framework types are available for the type specifications
        when(this.frameworkTypeLocator.determineFrameworkTypes(typeSpecifications))
                .thenReturn(ImmutableList.of());

        // WHEN the attribute type is mapped
        final var typeInformation = mockTypeInformation(structureCanonical);
        final var mappedTypes = this.mapper.determineAttributeTypes(typeInformation, sourceAttribute);

        // THEN the single result must contain the correct information
        assertThat(mappedTypes).singleElement().satisfies(mappedType -> {
            assertThat(mappedType.getTypeCode()).isEqualTo(typeName);
            assertThat(mappedType.getTypeCodeURI()).isEqualTo(typeCodeURI);
            assertThat(mappedType.getProfile()).isEmpty();
            assertThat(mappedType.getProfileURI()).isEmpty();
            assertThat(mappedType.getType()).isEqualTo(typeCodeType);
        });
    }

    @Test
    void test_determineAttributeTypes_singleTopLevelType_withProfile() {
        final var structureCanonical = createURI("http://structure");

        // GIVEN an attribute that carries a single type specification with a type code and a profile
        final var typeCodeURI = createURI("http://type-code");
        final var typeName = "TypeCode";
        final var profileURI = createURI("http://profile");
        final var profileName = "Profile";
        final var typeSpecifications = ImmutableList.of(mockTypeSpecification(
                mockTypeReference(typeName, typeCodeURI), mockTypeReference(profileName, profileURI)));
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        // GIVEN a top-level type is configured for the profile
        final var profileType = mock(ClassName.class, "type assigned via profile");
        when(this.generatedTypeNameRegistry.getClassName(profileURI)).thenReturn(Optional.of(profileType));

        // GIVEN a different class is configured for the type code (to ensure the classes aren't mixed up)
        final var typeCodeType = mock(ClassName.class, "type assigned via type code");
        when(this.generatedTypeNameRegistry.getClassName(typeCodeURI)).thenReturn(Optional.of(typeCodeType));

        // GIVEN a different class is configured for the structure (to ensure the classes aren't mixed up)
        final var structureType = mock(ClassName.class, "structure type");
        when(this.generatedTypeNameRegistry.getClassName(structureCanonical)).thenReturn(Optional.of(structureType));

        // GIVEN no nested class is configured for the element
        when(this.generatedTypeNameRegistry.getNestedClassName(structureCanonical, "The.Element.ID"))
                .thenReturn(Optional.empty());

        // GIVEN no framework types are available for the type specifications
        when(this.frameworkTypeLocator.determineFrameworkTypes(typeSpecifications))
                .thenReturn(ImmutableList.of());

        // WHEN the attribute type is mapped
        final var typeInformation = mockTypeInformation(structureCanonical);
        final var mappedTypes = this.mapper.determineAttributeTypes(typeInformation, sourceAttribute);

        // THEN the single result must contain the correct information
        assertThat(mappedTypes).singleElement().satisfies(mappedType -> {
            assertThat(mappedType.getTypeCode()).isEqualTo("TypeCode");
            assertThat(mappedType.getTypeCodeURI()).isEqualTo(typeCodeURI);
            assertThat(mappedType.getProfile()).contains(profileName);
            assertThat(mappedType.getProfileURI()).contains(profileURI);
            assertThat(mappedType.getType()).isEqualTo(profileType);
        });
    }

    @Test
    void test_determineAttributeTypes_singleNestedType_withTypeCodeOnly() {
        final var structureCanonical = createURI("http://structure");

        // GIVEN an attribute that carries a single type specification with a type code only
        final var typeCodeURI = createURI("http://type-code");
        final var typeName = "TypeCode";
        final var typeSpecifications =
                ImmutableList.of(mockTypeSpecification(mockTypeReference(typeName, typeCodeURI)));
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        // GIVEN a nested type is configured for the element
        final var nestedType = mock(ClassName.class, "nested type");
        when(this.generatedTypeNameRegistry.getNestedClassName(structureCanonical, "The.Element.ID"))
                .thenReturn(Optional.of(nestedType));

        // GIVEN a different class is configured for the structure (to ensure the classes aren't mixed up)
        final var structureType = mock(ClassName.class, "structure type");
        when(this.generatedTypeNameRegistry.getClassName(structureCanonical)).thenReturn(Optional.of(structureType));

        // GIVEN no framework types are available for the type specifications
        when(this.frameworkTypeLocator.determineFrameworkTypes(typeSpecifications))
                .thenReturn(ImmutableList.of());

        // WHEN the attribute type is mapped
        final var typeInformation = mockTypeInformation(structureCanonical);
        final var mappedTypes = this.mapper.determineAttributeTypes(typeInformation, sourceAttribute);

        // THEN the single result must contain the correct information
        assertThat(mappedTypes).singleElement().satisfies(mappedType -> {
            assertThat(mappedType.getTypeCode()).isEqualTo("TypeCode");
            assertThat(mappedType.getTypeCodeURI()).isEqualTo(typeCodeURI);
            assertThat(mappedType.getProfile()).isEmpty();
            assertThat(mappedType.getProfileURI()).isEmpty();
            assertThat(mappedType.getType()).isEqualTo(nestedType);
        });
    }

    @Test
    void test_determineAttributeTypes_singleNestedType_withProfile() {
        final var structureCanonical = createURI("http://structure");

        // GIVEN an attribute that carries a single type specification with a type code and a profile
        final var typeCodeURI = createURI("http://type-code");
        final var typeName = "TypeCode";
        final var profileURI = createURI("http://profile");
        final var profileName = "Profile";
        final var typeSpecifications = ImmutableList.of(mockTypeSpecification(
                mockTypeReference(typeName, typeCodeURI), mockTypeReference(profileName, profileURI)));
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        // GIVEN a nested type is configured for the element
        final var nestedType = mock(ClassName.class, "nested type");
        when(this.generatedTypeNameRegistry.getNestedClassName(structureCanonical, "The.Element.ID"))
                .thenReturn(Optional.of(nestedType));

        // GIVEN a different class is configured for the structure (to ensure the classes aren't mixed up)
        final var structureType = mock(ClassName.class, "structure type");
        when(this.generatedTypeNameRegistry.getClassName(structureCanonical)).thenReturn(Optional.of(structureType));

        // GIVEN no framework types are available for the type specifications
        when(this.frameworkTypeLocator.determineFrameworkTypes(typeSpecifications))
                .thenReturn(ImmutableList.of());

        // WHEN the attribute type is mapped
        final var typeInformation = mockTypeInformation(structureCanonical);
        final var mappedTypes = this.mapper.determineAttributeTypes(typeInformation, sourceAttribute);

        // THEN the single result must contain the correct information
        assertThat(mappedTypes).singleElement().satisfies(mappedType -> {
            assertThat(mappedType.getTypeCode()).isEqualTo("TypeCode");
            assertThat(mappedType.getTypeCodeURI()).isEqualTo(typeCodeURI);
            assertThat(mappedType.getProfile()).contains(profileName);
            assertThat(mappedType.getProfileURI()).contains(profileURI);
            assertThat(mappedType.getType()).isEqualTo(nestedType);
        });
    }

    // ======================================================================================================
    // ==
    // == tests for determineSuperclass(ITypeInformation typeInformation)
    // ==
    // ======================================================================================================

    @Test
    void test_determineSuperclass_singleFrameworkType_forResource() throws GeneratorException {

        // GIVEN a resource that refers to a base definition
        final var typeInformation = mockTypeInformation(createURI("http://structure"));
        final var baseCanonical = createURI("http://base");
        when(typeInformation.getBaseDefinition()).thenReturn(baseCanonical);
        when(typeInformation.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.RESOURCE));

        // GIVEN that no generated type is configured for the base definition
        when(this.generatedTypeNameRegistry.getClassName(baseCanonical)).thenReturn(Optional.empty());

        // GIVEN a framework type that is available for the base definition
        final var frameworkType = mock(IMappedType.class, "framework type");
        stubFrameworkType(baseCanonical, frameworkType);

        // WHEN the superclass is determined
        final var actualSuperclass = this.mapper.determineSuperclass(typeInformation);

        // THEN the framework type must be returned
        assertThat(actualSuperclass).isEqualTo(frameworkType);

        // THEN the framework type locator must have been called with the correct arguments
        final ArgumentCaptor<ITypeSpecification> typeSpecificationCaptor =
                ArgumentCaptor.forClass(ITypeSpecification.class);
        verify(this.frameworkTypeLocator).determineFrameworkTypes(typeSpecificationCaptor.capture());
        final var actualTypeSpecification = typeSpecificationCaptor.getValue();
        assertThat(actualTypeSpecification.getTypeCode().code()).isEqualTo("http://base");
        assertThat(actualTypeSpecification.getTypeCode().canonical()).isEqualTo(baseCanonical);
        assertThat(actualTypeSpecification.hasProfiles()).isFalse();
        assertThat(actualTypeSpecification.hasTargetProfiles()).isFalse();
    }

    @Test
    void test_determineSuperclass_singleFrameworkType_forDatatype() throws GeneratorException {

        // GIVEN a datatype that refers to a base definition
        final var typeInformation = mockTypeInformation(createURI("http://structure"));
        final var baseCanonical = createURI("http://base");
        when(typeInformation.getBaseDefinition()).thenReturn(baseCanonical);
        when(typeInformation.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.DATATYPE));

        // GIVEN that no generated type is configured for the base definition
        when(this.generatedTypeNameRegistry.getClassName(baseCanonical)).thenReturn(Optional.empty());

        // GIVEN a framework type that is available for the base definition
        final var frameworkType = mock(IMappedType.class, "framework type");
        stubFrameworkType(baseCanonical, frameworkType);

        // WHEN the superclass is determined
        final var actualSuperclass = this.mapper.determineSuperclass(typeInformation);

        // THEN the framework type must be returned
        assertThat(actualSuperclass).isEqualTo(frameworkType);

        // THEN the framework type locator must have been called with the correct arguments
        final ArgumentCaptor<ITypeSpecification> typeSpecificationCaptor =
                ArgumentCaptor.forClass(ITypeSpecification.class);
        verify(this.frameworkTypeLocator).determineFrameworkTypes(typeSpecificationCaptor.capture());
        final var actualTypeSpecification = typeSpecificationCaptor.getValue();
        assertThat(actualTypeSpecification.getTypeCode().code()).isEqualTo("http://base");
        assertThat(actualTypeSpecification.getTypeCode().canonical()).isEqualTo(baseCanonical);
        assertThat(actualTypeSpecification.hasProfiles()).isFalse();
        assertThat(actualTypeSpecification.hasTargetProfiles()).isFalse();
    }

    @Test
    void test_determineSuperclass_singleFrameworkType_forBlock() throws GeneratorException {

        // GIVEN a block type that refers to a base definition
        final var typeInformation = mockTypeInformation(createURI("http://structure"));
        final var baseCanonical = createURI("http://base");
        when(typeInformation.getBaseDefinition()).thenReturn(baseCanonical);
        when(typeInformation.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.BLOCK));

        // GIVEN that no generated type is configured for the base definition
        when(this.generatedTypeNameRegistry.getClassName(baseCanonical)).thenReturn(Optional.empty());

        // GIVEN a defined type is available to represent a BackboneElement
        final var backboneElementType = mock(TypeName.class);
        when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(backboneElementType);

        // WHEN the superclass is determined
        final var mappedType = this.mapper.determineSuperclass(typeInformation);

        // THEN the result must refer to the BackboneElement type
        assertThat(mappedType.getTypeCode()).isEqualTo("http://base");
        assertThat(mappedType.getTypeCodeURI()).isEqualTo(baseCanonical);
        assertThat(mappedType.getProfile()).isEmpty();
        assertThat(mappedType.getProfileURI()).isEmpty();
        assertThat(mappedType.getType()).isEqualTo(backboneElementType);
    }

    @Test
    void test_determineSuperclass_singleTopLevelType() throws GeneratorException {

        // GIVEN a structure that refers to a base definition
        final var typeInformation = mockTypeInformation(createURI("http://structure"));
        final var baseCanonical = createURI("http://base");
        when(typeInformation.getBaseDefinition()).thenReturn(baseCanonical);

        // GIVEN that a generated type is configured for the base definition
        final var baseClassName = mock(ClassName.class);
        when(this.generatedTypeNameRegistry.getClassName(baseCanonical)).thenReturn(Optional.of(baseClassName));

        // GIVEN that no framework type is available for either the structure or its base definition
        when(this.frameworkTypeLocator.determineFrameworkTypes(anyCollection())).thenReturn(ImmutableList.of());

        // WHEN the superclass is determined
        final var mappedType = this.mapper.determineSuperclass(typeInformation);

        // THEN the result must refer to the generated class
        assertThat(mappedType.getTypeCode()).isEqualTo("http://base");
        assertThat(mappedType.getTypeCodeURI()).isEqualTo(baseCanonical);
        assertThat(mappedType.getProfile()).isEmpty();
        assertThat(mappedType.getProfileURI()).isEmpty();
        assertThat(mappedType.getType()).isEqualTo(baseClassName);
    }

    // ======================================================================================================
    // ==
    // == tests for determineFrameworkSuperclass(ITypeInformation typeInformation)
    // ==
    // ======================================================================================================

    @Test
    void test_determineFrameworkSuperclassForType_frameworkType() throws GeneratorException {

        // GIVEN a canonical that directly resolves to a framework type
        final var typeCanonical = createURI("http://target");
        final var frameworkType = mock(IMappedType.class, "framework type");
        stubFrameworkType(typeCanonical, frameworkType);

        // GIVEN a type information for the target type
        final var typeInformation = mockTypeInformation(typeCanonical);

        // WHEN the framework superclass is determined
        final var superclass = this.mapper.determineFrameworkSuperclass(typeInformation);

        // THEN it must match the supplied type
        assertThat(superclass).isEqualTo(frameworkType);
    }

    @Test
    void test_determineFrameworkSuperclassForType_directSupertype() throws GeneratorException {
        final var frameworkType = mock(IMappedType.class, "framework type");

        // GIVEN a base canonical that resolves to a framework type
        final String baseURI = "http://base";
        final var baseCanonical = createURI(baseURI);
        stubFrameworkType(baseCanonical, frameworkType);

        // GIVEN a target type (identified by its canonical) that does not resolve to a framework type
        final var targetCanonical = createURI("http://target");
        stubNonFrameworkType(targetCanonical);

        // GIVEN a generated class name for the target type
        when(this.generatedTypeNameRegistry.getClassName(targetCanonical))
                .thenReturn(Optional.of(mock(ClassName.class, "class name of type")));

        // GIVEN a StructureDefinition accessor for the target type that returns the base canonical as base definition
        final var targetAccessor = mock(IStructureDefinitionAccessor.class, "accessor for type");
        when(targetAccessor.getBaseDefinition()).thenReturn(Optional.of(baseURI));
        when(this.accessorProvider.provideStructureDefinitionAccessor(targetCanonical))
                .thenReturn(targetAccessor);

        // GIVEN a type information for the target type that returns the base canonical as base definition
        final var targetTypeInformation = mockTypeInformation(targetCanonical);
        when(targetTypeInformation.getBaseDefinition()).thenReturn(baseCanonical);

        // WHEN the framework superclass is determined
        final var superclass = this.mapper.determineFrameworkSuperclass(targetTypeInformation);

        // THEN it must match the supplied type
        assertThat(superclass).isEqualTo(frameworkType);
    }

    @Test
    void test_determineFrameworkSuperclassForType_indirectSupertype() throws GeneratorException {
        final var frameworkType = mock(IMappedType.class, "framework type");

        // GIVEN a base canonical that resolves to a framework type
        final String baseURI = "http://base";
        final var baseCanonical = createURI(baseURI);
        stubFrameworkType(baseCanonical, frameworkType);

        // GIVEN an intermediate supertype that does not resolve to a framework type
        final var supertypeCanonical = createURI("http://super");
        stubNonFrameworkType(supertypeCanonical);

        // GIVEN a generated class name for the intermediate supertype
        when(this.generatedTypeNameRegistry.getClassName(supertypeCanonical))
                .thenReturn(Optional.of(mock(ClassName.class, "class name of supertype")));

        // GIVEN a StructureDefinition accessor for the intermediate supertype that returns the base canonical as base
        // definition
        final var supertypeAccessor = mock(IStructureDefinitionAccessor.class, "accessor for supertype");
        when(supertypeAccessor.getBaseDefinition()).thenReturn(Optional.of(baseURI));
        when(this.accessorProvider.provideStructureDefinitionAccessor(supertypeCanonical))
                .thenReturn(supertypeAccessor);

        // GIVEN a target type (identified by its canonical) that does not resolve to a framework type
        final var targetCanonical = createURI("http://target");
        stubNonFrameworkType(targetCanonical);

        // GIVEN a generated class name for the target type
        when(this.generatedTypeNameRegistry.getClassName(targetCanonical))
                .thenReturn(Optional.of(mock(ClassName.class, "class name of type")));

        // GIVEN a StructureDefinition accessor for the target type that returns the supertype canonical as base
        // definition
        final var targetAccessor = mock(IStructureDefinitionAccessor.class, "accessor for type");
        when(targetAccessor.getBaseDefinition()).thenReturn(Optional.of("http://super"));
        when(this.accessorProvider.provideStructureDefinitionAccessor(targetCanonical))
                .thenReturn(targetAccessor);

        // GIVEN a type information for the target type that returns the supertype canonical as base definition
        final var targetTypeInformation = mockTypeInformation(targetCanonical);
        when(targetTypeInformation.getBaseDefinition()).thenReturn(supertypeCanonical);

        // WHEN the framework superclass is determined
        final var superclass = this.mapper.determineFrameworkSuperclass(targetTypeInformation);

        // THEN it must match the supplied type
        assertThat(superclass).isEqualTo(frameworkType);
    }

    // ======================================================================================================
    // ==
    // == tests for determineFrameworkSuperclass(ITypeInformation typeInformation, ITypeAttribute sourceAttribute)
    // ==
    // ======================================================================================================

    @Test
    void test_determineFrameworkSuperclassForAttribute_configuredNestedClassWithTypeCode() throws GeneratorException {
        // GIVEN a representation of a parent StructureDefinition
        final var structureCanonical = createURI("http://structure");
        final var typeInformation = mockTypeInformation(structureCanonical);

        // GIVEN an attribute that carries a single type specification with a type code only
        final var typeCodeURI = createURI("http://type-code");
        final var typeName = "TypeCode";
        final var typeSpecifications =
                ImmutableList.of(mockTypeSpecification(mockTypeReference(typeName, typeCodeURI)));
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        // GIVEN a nested type and supertype is configured for the element
        final var nestedType = mock(ClassName.class, "nested type");
        when(this.generatedTypeNameRegistry.getNestedClassName(structureCanonical, "The.Element.ID"))
                .thenReturn(Optional.of(nestedType));
        final var nestedSupertype = mock(ClassName.class, "nested supertype");
        when(this.generatedTypeNameRegistry.getNestedSuperclassName(structureCanonical, "The.Element.ID"))
                .thenReturn(Optional.of(nestedSupertype));

        // WHEN the framework superclasses are determined
        final var superclasses = this.mapper.determineFrameworkSuperclass(typeInformation, sourceAttribute);

        // THEN they must only contain the configured type
        assertThat(superclasses).singleElement().satisfies(mappedType -> {
            assertThat(mappedType.getTypeCode()).isEqualTo(typeName);
            assertThat(mappedType.getTypeCodeURI()).isEqualTo(typeCodeURI);
            assertThat(mappedType.getProfile()).isEmpty();
            assertThat(mappedType.getProfileURI()).isEmpty();
            assertThat(mappedType.getType()).isEqualTo(nestedSupertype);
        });
    }

    @Test
    void test_determineFrameworkSuperclassForAttribute_configuredNestedClassWithProfile() throws GeneratorException {

        // GIVEN a representation of a parent StructureDefinition
        final var structureCanonical = createURI("http://structure");
        final var typeInformation = mockTypeInformation(structureCanonical);

        // GIVEN an attribute that carries a single type specification with a type code and a profile
        final var typeCodeURI = createURI("http://type-code");
        final var typeName = "TypeCode";
        final var profileURI = createURI("http://profile");
        final var profileName = "Profile";
        final var typeSpecifications = ImmutableList.of(mockTypeSpecification(
                mockTypeReference(typeName, typeCodeURI), mockTypeReference(profileName, profileURI)));
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        // GIVEN a nested type and supertype is configured for the element
        final var nestedType = mock(ClassName.class, "nested type");
        when(this.generatedTypeNameRegistry.getNestedClassName(structureCanonical, "The.Element.ID"))
                .thenReturn(Optional.of(nestedType));
        final var nestedSupertype = mock(ClassName.class, "nested supertype");
        when(this.generatedTypeNameRegistry.getNestedSuperclassName(structureCanonical, "The.Element.ID"))
                .thenReturn(Optional.of(nestedSupertype));

        // WHEN the framework superclasses are determined
        final var superclasses = this.mapper.determineFrameworkSuperclass(typeInformation, sourceAttribute);

        // THEN they must only contain the configured type
        assertThat(superclasses).singleElement().satisfies(mappedType -> {
            assertThat(mappedType.getTypeCode()).isEqualTo(typeName);
            assertThat(mappedType.getTypeCodeURI()).isEqualTo(typeCodeURI);
            assertThat(mappedType.getProfile()).contains(profileName);
            assertThat(mappedType.getProfileURI()).contains(profileURI);
            assertThat(mappedType.getType()).isEqualTo(nestedSupertype);
        });
    }

    @Test
    void test_determineFrameworkSuperclassForAttribute_frameworkType() throws GeneratorException {
        final var frameworkType = mock(IMappedType.class, "framework type");

        // GIVEN a representation of a parent StructureDefinition
        final var structureCanonical = createURI("http://structure");
        final var typeInformation = mockTypeInformation(structureCanonical);

        // GIVEN a canonical that directly resolves to a framework type
        final var typeCanonical = createURI("http://target");
        stubFrameworkType(typeCanonical, frameworkType);

        // GIVEN an attribute that carries a single type specification with only a type code that refers to the
        // framework type
        final var typeName = "TypeCode";
        final var typeSpecifications =
                ImmutableList.of(mockTypeSpecification(mockTypeReference(typeName, typeCanonical)));
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        // GIVEN that no class or nested class is configured for the attribute
        when(this.generatedTypeNameRegistry.getClassName(typeCanonical)).thenReturn(Optional.empty());
        when(this.generatedTypeNameRegistry.getNestedClassName(structureCanonical, "The.Element.ID"))
                .thenReturn(Optional.empty());
        when(this.generatedTypeNameRegistry.getNestedSuperclassName(structureCanonical, "The.Element.ID"))
                .thenReturn(Optional.empty());

        // WHEN the framework superclasses are determined
        final var superclasses = this.mapper.determineFrameworkSuperclass(typeInformation, sourceAttribute);

        // THEN they must only contain the configured type
        assertThat(superclasses).singleElement().isEqualTo(frameworkType);
    }

    @Test
    void test_determineFrameworkSuperclassForAttribute_directSupertype() throws GeneratorException {
        final var frameworkType = mock(IMappedType.class, "framework type");

        // GIVEN a representation of a parent StructureDefinition
        final var structureCanonical = createURI("http://structure");
        final var typeInformation = mockTypeInformation(structureCanonical);

        // GIVEN a base canonical that resolves to a framework type
        final String baseURI = "http://base";
        final var baseCanonical = createURI(baseURI);
        stubFrameworkType(baseCanonical, frameworkType);

        // GIVEN a target type (identified by its canonical) that does not resolve to a framework type
        final var targetCanonical = createURI("http://target");
        stubNonFrameworkType(targetCanonical);

        // GIVEN a generated class name for the target type
        when(this.generatedTypeNameRegistry.getClassName(targetCanonical))
                .thenReturn(Optional.of(mock(ClassName.class, "class name of type")));

        // GIVEN a StructureDefinition accessor for the target type that returns the base canonical as base definition
        final var targetAccessor = mock(IStructureDefinitionAccessor.class, "accessor for type");
        when(targetAccessor.getBaseDefinition()).thenReturn(Optional.of(baseURI));
        when(this.accessorProvider.provideStructureDefinitionAccessor(targetCanonical))
                .thenReturn(targetAccessor);

        // GIVEN an attribute that carries a single type specification with a type code only that refers to the
        // framework type
        final var typeName = "TypeCode";
        final var typeSpecifications =
                ImmutableList.of(mockTypeSpecification(mockTypeReference(typeName, targetCanonical)));
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        // GIVEN that no class or nested class is configured for the attribute
        when(this.generatedTypeNameRegistry.getNestedClassName(structureCanonical, "The.Element.ID"))
                .thenReturn(Optional.empty());
        when(this.generatedTypeNameRegistry.getNestedSuperclassName(structureCanonical, "The.Element.ID"))
                .thenReturn(Optional.empty());

        // WHEN the framework superclasses are determined
        final var superclasses = this.mapper.determineFrameworkSuperclass(typeInformation, sourceAttribute);

        // THEN they must only contain the configured type
        assertThat(superclasses).singleElement().isEqualTo(frameworkType);
    }

    @Test
    void test_determineFrameworkSuperclassForAttribute_indirectSupertype() throws GeneratorException {
        final var frameworkType = mock(IMappedType.class, "framework type");

        // GIVEN a representation of a parent StructureDefinition
        final var structureCanonical = createURI("http://structure");
        final var typeInformation = mockTypeInformation(structureCanonical);

        // GIVEN a base canonical that resolves to a framework type
        final String baseURI = "http://base";
        final var baseCanonical = createURI(baseURI);
        stubFrameworkType(baseCanonical, frameworkType);

        // GIVEN an intermediate supertype that does not resolve to a framework type
        final var supertypeCanonical = createURI("http://super");
        stubNonFrameworkType(supertypeCanonical);

        // GIVEN a generated class name for the intermediate supertype
        when(this.generatedTypeNameRegistry.getClassName(supertypeCanonical))
                .thenReturn(Optional.of(mock(ClassName.class, "class name of supertype")));

        // GIVEN a StructureDefinition accessor for the intermediate supertype that returns the base canonical as base
        // definition
        final var supertypeAccessor = mock(IStructureDefinitionAccessor.class, "accessor for supertype");
        when(supertypeAccessor.getBaseDefinition()).thenReturn(Optional.of(baseURI));
        when(this.accessorProvider.provideStructureDefinitionAccessor(supertypeCanonical))
                .thenReturn(supertypeAccessor);

        // GIVEN a target type (identified by its canonical) that does not resolve to a framework type
        final var targetCanonical = createURI("http://target");
        stubNonFrameworkType(targetCanonical);

        // GIVEN a generated class name for the target type
        when(this.generatedTypeNameRegistry.getClassName(targetCanonical))
                .thenReturn(Optional.of(mock(ClassName.class, "class name of type")));

        // GIVEN a StructureDefinition accessor for the target type that returns the supertype canonical as base
        // definition
        final var targetAccessor = mock(IStructureDefinitionAccessor.class, "accessor for type");
        when(targetAccessor.getBaseDefinition()).thenReturn(Optional.of("http://super"));
        when(this.accessorProvider.provideStructureDefinitionAccessor(targetCanonical))
                .thenReturn(targetAccessor);

        // GIVEN an attribute that carries a single type specification with a type code only that refers to the
        // framework type
        final var typeName = "TypeCode";
        final var typeProfile = "TypeProfile";
        final var typeSpecifications = ImmutableList.of(mockTypeSpecification(
                mockTypeReference(typeName, targetCanonical), mockTypeReference(typeProfile, targetCanonical)));
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        // WHEN the framework superclasses are determined
        final var superclasses = this.mapper.determineFrameworkSuperclass(typeInformation, sourceAttribute);

        // THEN they must only contain the configured type
        assertThat(superclasses).singleElement().isEqualTo(frameworkType);
    }

    // ======================================================================================================
    // ==
    // == tests for isDerivedFromPrimitiveType(ITypeInformation)
    // ==
    // ======================================================================================================

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void test_isDerivedFromPrimitiveType_ForTypeInformation(boolean isDerived) throws GeneratorException {
        // GIVEN an arbitrary type information instance
        final var typeCanonical = createURI("http://type");
        final var typeInformation = mockTypeInformation(typeCanonical);

        // GIVEN a mapped type with an accessible type name
        final var typeName = mock(TypeName.class, "type name");
        final var mappedType = mock(IMappedType.class, "mapped type");
        when(mappedType.getType()).thenReturn(typeName);

        // GIVEN that resolving the framework superclass returns the mapped type
        doReturn(mappedType).when(this.mapper).determineFrameworkSuperclass(typeInformation);

        // GIVEN that checking the type name yields the appropriate response
        when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(typeName)).thenReturn(isDerived);

        // WHEN the type information ancestry is checked
        final boolean derivedFromPrimitiveType = this.mapper.isDerivedFromPrimitiveType(typeInformation);

        // THEN the result must match the expected value
        assertThat(derivedFromPrimitiveType).isEqualTo(isDerived);
    }

    // ======================================================================================================
    // ==
    // == tests for isDerivedFromPrimitiveType(ITypeInformation, ITypeAttribute)
    // ==
    // ======================================================================================================

    @Test
    void test_isDerivedFromPrimitiveType_ForTypeAttribute_WithoutFrameworkSupertype() throws GeneratorException {
        // GIVEN an arbitrary type information instance
        final var typeCanonical = createURI("http://type");
        final var typeInformation = mockTypeInformation(typeCanonical);

        // GIVEN an arbitrary attribute
        final var typeSpecifications =
                ImmutableList.of(mockTypeSpecification(mockTypeReference("TypeCode", createURI("http://type-code"))));
        final var typeAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        // GIVEN that resolving the attribute does not return a mapped type
        doReturn(ImmutableList.of()).when(this.mapper).determineFrameworkSuperclass(typeInformation, typeAttribute);

        // WHEN the type information ancestry is checked
        final boolean derivedFromPrimitiveType = this.mapper.isDerivedFromPrimitiveType(typeInformation, typeAttribute);

        // THEN the result must be false
        assertThat(derivedFromPrimitiveType).isFalse();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void test_isDerivedFromPrimitiveType_ForTypeAttribute_WithSingleFrameworkSupertype(boolean isDerived)
            throws GeneratorException {
        // GIVEN an arbitrary type information instance
        final var typeCanonical = createURI("http://type");
        final var typeInformation = mockTypeInformation(typeCanonical);

        // GIVEN a mapped type with an accessible type name
        final var typeName = mock(TypeName.class, "type name");
        final var mappedType = mock(IMappedType.class, "mapped type");
        when(mappedType.getType()).thenReturn(typeName);

        // GIVEN an arbitrary attribute
        final var typeSpecifications =
                ImmutableList.of(mockTypeSpecification(mockTypeReference("TypeCode", createURI("http://type-code"))));
        final var typeAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        // GIVEN that resolving the attribute only returns the mapped type
        doReturn(ImmutableList.of(mappedType))
                .when(this.mapper)
                .determineFrameworkSuperclass(typeInformation, typeAttribute);

        // GIVEN that checking the type name yields the appropriate response
        when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(typeName)).thenReturn(isDerived);

        // WHEN the type information ancestry is checked
        final boolean derivedFromPrimitiveType = this.mapper.isDerivedFromPrimitiveType(typeInformation, typeAttribute);

        // THEN the result must match the expected value
        assertThat(derivedFromPrimitiveType).isEqualTo(isDerived);
    }

    @Test
    void test_isDerivedFromPrimitiveType_ForTypeAttribute_WithMultipleFrameworkSupertypes() throws GeneratorException {
        // GIVEN an arbitrary type information instance
        final var typeCanonical = createURI("http://type");
        final var typeInformation = mockTypeInformation(typeCanonical);

        // GIVEN two mapped types with accessible type names
        final var typeName1 = mock(TypeName.class, "type name 1");
        final var mappedType1 = mock(IMappedType.class, "mapped type 1");
        when(mappedType1.getType()).thenReturn(typeName1);
        final var typeName2 = mock(TypeName.class, "type name 2");
        final var mappedType2 = mock(IMappedType.class, "mapped type 2");
        when(mappedType2.getType()).thenReturn(typeName2);

        // GIVEN an arbitrary attribute
        final var typeSpecifications =
                ImmutableList.of(mockTypeSpecification(mockTypeReference("TypeCode", createURI("http://type-code"))));
        final var typeAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        // GIVEN that resolving the attribute returns the mapped types
        doReturn(ImmutableList.of(mappedType1, mappedType2))
                .when(this.mapper)
                .determineFrameworkSuperclass(typeInformation, typeAttribute);

        // GIVEN that checking the type name yields differing response
        when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(typeName1)).thenReturn(true);
        when(this.frameworkTypeLocator.isDerivedFromPrimitiveType(typeName2)).thenReturn(false);

        // WHEN the type information ancestry is checked
        final boolean derivedFromPrimitiveType = this.mapper.isDerivedFromPrimitiveType(typeInformation, typeAttribute);

        // THEN the result must be false
        assertThat(derivedFromPrimitiveType).isFalse();
    }

    // ======================================================================================================
    // ==
    // == auxiliary stuff
    // ==
    // ======================================================================================================

    private ITypeAttribute mockSourceAttribute(
            final String elementId, final ImmutableList<ITypeSpecification> typeSpecifications) {
        final var sourceAttribute = mock(ITypeAttribute.class, String.format("attribute for element ID %s", elementId));
        when(sourceAttribute.getElementId()).thenReturn(elementId);
        when(sourceAttribute.getTypes()).thenReturn(typeSpecifications);
        return sourceAttribute;
    }

    private ITypeInformation mockTypeInformation(final URI canonical) {
        final var typeInformation =
                mock(ITypeInformation.class, String.format("type information for %s", canonical.toString()));
        when(typeInformation.getCanonicalURI()).thenReturn(canonical);
        when(typeInformation.getVersionedCanonicalURI()).thenReturn(canonical.toString());
        return typeInformation;
    }

    private TypeReference mockTypeReference(String code, final URI canonical) {
        final var typeCode = mock(
                ITypeSpecification.TypeReference.class,
                String.format("type reference for %s / %s", code, canonical.toString()));
        when(typeCode.code()).thenReturn(code);
        when(typeCode.canonical()).thenReturn(canonical);
        return typeCode;
    }

    private ITypeSpecification mockTypeSpecification(final TypeReference typeCode) {
        final var typeSpecification =
                mock(ITypeSpecification.class, String.format("type code for %s", typeCode.toString()));
        when(typeSpecification.getTypeCode()).thenReturn(typeCode);
        when(typeSpecification.getProfiles()).thenReturn(ImmutableList.of());
        when(typeSpecification.hasProfiles()).thenReturn(false);
        return typeSpecification;
    }

    private ITypeSpecification mockTypeSpecification(final TypeReference typeCode, TypeReference... profiles) {
        final var typeSpecification = mock(
                ITypeSpecification.class,
                String.format(
                        "type specification for type code %s with %d profiles", typeCode.toString(), profiles.length));
        when(typeSpecification.getTypeCode()).thenReturn(typeCode);
        when(typeSpecification.getProfiles()).thenReturn(ImmutableList.copyOf(profiles));
        when(typeSpecification.hasProfiles()).thenReturn(true);
        return typeSpecification;
    }

    private URI createURI(String uri) {
        final var result = URI.create(uri);
        try {
            when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(uri))
                    .thenReturn(result);
        } catch (final URISyntaxException e) {
            fail(e.getMessage());
        }
        return result;
    }

    private void stubNonFrameworkType(URI typeCodeURI) {
        when(this.frameworkTypeLocator.determineFrameworkTypes(argThat(new SingleTypeCodeURIMatcher(typeCodeURI))))
                .thenReturn(ImmutableList.of());
        when(this.frameworkTypeLocator.determineFrameworkTypes(argThat(new CollectionTypeCodeURIMatcher(typeCodeURI))))
                .thenReturn(ImmutableList.of());
    }

    private void stubFrameworkType(URI typeCodeURI, IMappedType... mappedTypes) {
        when(this.frameworkTypeLocator.determineFrameworkTypes(argThat(new SingleTypeCodeURIMatcher(typeCodeURI))))
                .thenReturn(ImmutableList.copyOf(mappedTypes));
        when(this.frameworkTypeLocator.determineFrameworkTypes(argThat(new CollectionTypeCodeURIMatcher(typeCodeURI))))
                .thenReturn(ImmutableList.copyOf(mappedTypes));
    }

    @XSlf4j
    private static class SingleTypeCodeURIMatcher implements ArgumentMatcher<ITypeSpecification> {

        private final URI desiredURI;

        /**
         * Constructor.
         * @param desiredURI the URI to match
         */
        public SingleTypeCodeURIMatcher(URI desiredURI) {
            super();
            this.desiredURI = desiredURI;
        }

        @Override
        public boolean matches(ITypeSpecification argument) {
            if (argument == null) {
                logger.info("filter {}, argument null", this.desiredURI);
                return false;
            } else {
                final var typeCode = argument.getTypeCode().canonical();
                logger.debug("filter {}, argument {}", this.desiredURI, typeCode);
                return typeCode.equals(this.desiredURI);
            }
        }
    }

    @XSlf4j
    private static class CollectionTypeCodeURIMatcher
            implements ArgumentMatcher<ImmutableCollection<ITypeSpecification>> {

        private final URI desiredURI;

        /**
         * Constructor.
         * @param desiredURI the URI to match
         */
        public CollectionTypeCodeURIMatcher(URI desiredURI) {
            super();
            this.desiredURI = desiredURI;
        }

        @Override
        public boolean matches(ImmutableCollection<ITypeSpecification> argument) {
            if (argument == null) {
                logger.info("filter {}, arguments null", this.desiredURI);
                return false;
            } else {
                final var typeCodes = argument.stream()
                        .map(spec -> spec.getTypeCode().canonical())
                        .collect(Collectors.toSet());
                logger.debug("filter {}, arguments {}", this.desiredURI, typeCodes);
                return typeCodes.contains(this.desiredURI);
            }
        }
    }
}
