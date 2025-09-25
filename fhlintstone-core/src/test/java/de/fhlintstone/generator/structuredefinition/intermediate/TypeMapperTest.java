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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.ITypeSpecification;
import de.fhlintstone.accessors.implementations.ITypeSpecification.TypeReference;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

class TypeMapperTest {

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
        this.mapper = new TypeMapper(this.frameworkTypeLocator, this.generatedTypeNameRegistry);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    // ======================================================================================================
    // ==
    // == tests for determineAttributeTypes
    // ==
    // ======================================================================================================

    @Test
    void test_determineAttributeTypes_noTypes() {
        final var topLevelCanonical = mock(URI.class, "canonical URI of top-level type");
        final var typeInformation = mockTypeInformation(topLevelCanonical);

        final ImmutableList<ITypeSpecification> typeSpecifications = ImmutableList.of();
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        when(this.generatedTypeNameRegistry.getClassName(topLevelCanonical)).thenReturn(Optional.empty());
        when(this.generatedTypeNameRegistry.getNestedClassName(topLevelCanonical, "The.Element.ID"))
                .thenReturn(Optional.empty());

        when(this.frameworkTypeLocator.determineFrameworkTypes(typeSpecifications))
                .thenReturn(ImmutableList.of());

        final var mappedTypes = this.mapper.determineAttributeTypes(typeInformation, sourceAttribute);
        assertThat(mappedTypes).isEmpty();
    }

    @Test
    void test_determineAttributeTypes_singleFrameworkType() {
        final var topLevelCanonical = mock(URI.class, "canonical URI of top-level type");
        final var typeInformation = mockTypeInformation(topLevelCanonical);

        final ImmutableList<ITypeSpecification> typeSpecifications = ImmutableList.of();
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        when(this.generatedTypeNameRegistry.getClassName(topLevelCanonical)).thenReturn(Optional.empty());
        when(this.generatedTypeNameRegistry.getNestedClassName(topLevelCanonical, "The.Element.ID"))
                .thenReturn(Optional.empty());

        final var frameworkType = mock(IMappedType.class);
        when(this.frameworkTypeLocator.determineFrameworkTypes(typeSpecifications))
                .thenReturn(ImmutableList.of(frameworkType));

        final var mappedTypes = this.mapper.determineAttributeTypes(typeInformation, sourceAttribute);
        assertThat(mappedTypes).singleElement().isEqualTo(frameworkType);
    }

    @Test
    void test_determineAttributeTypes_multipleFrameworkTypes() {
        final var topLevelCanonical = mock(URI.class, "canonical URI of top-level type");
        final var typeInformation = mockTypeInformation(topLevelCanonical);

        final ImmutableList<ITypeSpecification> typeSpecifications = ImmutableList.of();
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        when(this.generatedTypeNameRegistry.getClassName(topLevelCanonical)).thenReturn(Optional.empty());
        when(this.generatedTypeNameRegistry.getNestedClassName(topLevelCanonical, "The.Element.ID"))
                .thenReturn(Optional.empty());

        final var frameworkType1 = mock(IMappedType.class);
        final var frameworkType2 = mock(IMappedType.class);
        when(this.frameworkTypeLocator.determineFrameworkTypes(typeSpecifications))
                .thenReturn(ImmutableList.of(frameworkType1, frameworkType2));

        final var mappedTypes = this.mapper.determineAttributeTypes(typeInformation, sourceAttribute);
        assertThat(mappedTypes).containsOnly(frameworkType1, frameworkType2);
    }

    @Test
    void test_determineAttributeTypes_singleTopLevelType_withTypeCodeOnly() {
        final var topLevelCanonical = mock(URI.class, "canonical URI of top-level type");
        final var typeInformation = mockTypeInformation(topLevelCanonical);

        final var typeCodeURI = mock(URI.class);
        final var typeName = "TypeCode";
        final var typeCode = mockTypeReference(typeName, typeCodeURI);

        final var typeSpecification = mockTypeSpecification(typeCode);

        final var typeSpecifications = ImmutableList.of(typeSpecification);
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        final var topLevelType = mock(ClassName.class, "top-level type");
        final var typeCodeType = mock(ClassName.class, "type assigned via type code");

        when(this.generatedTypeNameRegistry.getClassName(topLevelCanonical)).thenReturn(Optional.of(topLevelType));
        when(this.generatedTypeNameRegistry.getClassName(typeCodeURI)).thenReturn(Optional.of(typeCodeType));
        when(this.generatedTypeNameRegistry.getNestedClassName(topLevelCanonical, "The.Element.ID"))
                .thenReturn(Optional.empty());

        when(this.frameworkTypeLocator.determineFrameworkTypes(typeSpecifications))
                .thenReturn(ImmutableList.of());

        final var mappedTypes = this.mapper.determineAttributeTypes(typeInformation, sourceAttribute);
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
        final var topLevelCanonical = mock(URI.class, "canonical URI of top-level type");
        final var typeInformation = mockTypeInformation(topLevelCanonical);

        final var typeCodeURI = mock(URI.class);
        final var typeName = "TypeCode";
        final var typeCode = mockTypeReference(typeName, typeCodeURI);

        final var profileURI = mock(URI.class);
        final var profileName = "Profile";
        final var profileCode = mockTypeReference(profileName, profileURI);

        final var typeSpecification = mockTypeSpecification(typeCode, profileCode);

        final var typeSpecifications = ImmutableList.of(typeSpecification);
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        final var topLevelType = mock(ClassName.class, "top-level type");
        final var typeCodeType = mock(ClassName.class, "type assigned via type code");
        final var profileType = mock(ClassName.class, "type assigned via profile");

        when(this.generatedTypeNameRegistry.getClassName(topLevelCanonical)).thenReturn(Optional.of(topLevelType));
        when(this.generatedTypeNameRegistry.getClassName(typeCodeURI)).thenReturn(Optional.of(typeCodeType));
        when(this.generatedTypeNameRegistry.getClassName(profileURI)).thenReturn(Optional.of(profileType));
        when(this.generatedTypeNameRegistry.getNestedClassName(topLevelCanonical, "The.Element.ID"))
                .thenReturn(Optional.empty());

        when(this.frameworkTypeLocator.determineFrameworkTypes(typeSpecifications))
                .thenReturn(ImmutableList.of());

        final var mappedTypes = this.mapper.determineAttributeTypes(typeInformation, sourceAttribute);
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
        final var topLevelCanonical = mock(URI.class, "canonical URI of top-level type");
        final var typeInformation = mockTypeInformation(topLevelCanonical);

        final var typeCodeURI = mock(URI.class);
        final var typeName = "TypeCode";
        final var typeCode = mockTypeReference(typeName, typeCodeURI);

        final var typeSpecification = mockTypeSpecification(typeCode);

        final var typeSpecifications = ImmutableList.of(typeSpecification);
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        final var nestedType = mock(ClassName.class);

        when(this.generatedTypeNameRegistry.getClassName(topLevelCanonical)).thenReturn(Optional.empty());
        when(this.generatedTypeNameRegistry.getNestedClassName(topLevelCanonical, "The.Element.ID"))
                .thenReturn(Optional.of(nestedType));

        when(this.frameworkTypeLocator.determineFrameworkTypes(typeSpecifications))
                .thenReturn(ImmutableList.of());

        final var mappedTypes = this.mapper.determineAttributeTypes(typeInformation, sourceAttribute);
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
        final var topLevelCanonical = mock(URI.class, "canonical URI of top-level type");
        final var typeInformation = mockTypeInformation(topLevelCanonical);

        final var typeCodeURI = mock(URI.class);
        final var typeName = "TypeCode";
        final var typeCode = mockTypeReference(typeName, typeCodeURI);

        final var profileURI = mock(URI.class);
        final var profileName = "Profile";
        final var profileCode = mockTypeReference(profileName, profileURI);

        final var typeSpecification = mockTypeSpecification(typeCode, profileCode);

        final var typeSpecifications = ImmutableList.of(typeSpecification);
        final var sourceAttribute = mockSourceAttribute("The.Element.ID", typeSpecifications);

        final var nestedType = mock(ClassName.class);

        when(this.generatedTypeNameRegistry.getClassName(topLevelCanonical)).thenReturn(Optional.empty());
        when(this.generatedTypeNameRegistry.getNestedClassName(topLevelCanonical, "The.Element.ID"))
                .thenReturn(Optional.of(nestedType));

        when(this.frameworkTypeLocator.determineFrameworkTypes(typeSpecifications))
                .thenReturn(ImmutableList.of());

        final var mappedTypes = this.mapper.determineAttributeTypes(typeInformation, sourceAttribute);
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
    // == tests for determineSuperclass
    // ==
    // ======================================================================================================

    @Test
    void test_determineSuperclass_singleFrameworkType_forResource() throws GeneratorException {
        final var baseCanonical = mock(URI.class, "canonical URI of base type");
        when(baseCanonical.toString()).thenReturn("base URI as string");
        final var typeInformation = mockTypeInformation(mock(URI.class, "canonical URI of top-level type"));
        when(typeInformation.getBaseDefinition()).thenReturn(baseCanonical);
        when(typeInformation.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.RESOURCE));

        when(this.generatedTypeNameRegistry.getClassName(baseCanonical)).thenReturn(Optional.empty());

        final var frameworkType = mock(IMappedType.class);
        when(this.frameworkTypeLocator.determineFrameworkTypes(any(ITypeSpecification.class)))
                .thenReturn(ImmutableList.of(frameworkType));

        final var mappedType = this.mapper.determineSuperclass(typeInformation);
        assertThat(mappedType).isEqualTo(frameworkType);

        final ArgumentCaptor<ITypeSpecification> typeSpecificationCaptor =
                ArgumentCaptor.forClass(ITypeSpecification.class);
        verify(this.frameworkTypeLocator).determineFrameworkTypes(typeSpecificationCaptor.capture());

        final var actualTypeSpecification = typeSpecificationCaptor.getValue();
        assertThat(actualTypeSpecification.getTypeCode().code()).isEqualTo("base URI as string");
        assertThat(actualTypeSpecification.getTypeCode().canonical()).isEqualTo(baseCanonical);
        assertThat(actualTypeSpecification.hasProfiles()).isFalse();
        assertThat(actualTypeSpecification.hasTargetProfiles()).isFalse();
    }

    @Test
    void test_determineSuperclass_singleFrameworkType_forDatatype() throws GeneratorException {
        final var baseCanonical = mock(URI.class, "canonical URI of base type");
        when(baseCanonical.toString()).thenReturn("base URI as string");
        final var typeInformation = mockTypeInformation(mock(URI.class, "canonical URI of top-level type"));
        when(typeInformation.getBaseDefinition()).thenReturn(baseCanonical);
        when(typeInformation.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.DATATYPE));

        when(this.generatedTypeNameRegistry.getClassName(baseCanonical)).thenReturn(Optional.empty());

        final var frameworkType = mock(IMappedType.class);
        when(this.frameworkTypeLocator.determineFrameworkTypes(any(ITypeSpecification.class)))
                .thenReturn(ImmutableList.of(frameworkType));

        final var mappedType = this.mapper.determineSuperclass(typeInformation);
        assertThat(mappedType).isEqualTo(frameworkType);

        final ArgumentCaptor<ITypeSpecification> typeSpecificationCaptor =
                ArgumentCaptor.forClass(ITypeSpecification.class);
        verify(this.frameworkTypeLocator).determineFrameworkTypes(typeSpecificationCaptor.capture());

        final var actualTypeSpecification = typeSpecificationCaptor.getValue();
        assertThat(actualTypeSpecification.getTypeCode().code()).isEqualTo("base URI as string");
        assertThat(actualTypeSpecification.getTypeCode().canonical()).isEqualTo(baseCanonical);
        assertThat(actualTypeSpecification.hasProfiles()).isFalse();
        assertThat(actualTypeSpecification.hasTargetProfiles()).isFalse();
    }

    @Test
    void test_determineSuperclass_singleFrameworkType_forBlock() throws GeneratorException {
        final var baseCanonical = mock(URI.class, "canonical URI of base type");
        when(baseCanonical.toString()).thenReturn("base URI as string");
        final var typeInformation = mockTypeInformation(mock(URI.class, "canonical URI of top-level type"));
        when(typeInformation.getBaseDefinition()).thenReturn(baseCanonical);
        when(typeInformation.getClassAnnotation()).thenReturn(Optional.of(ClassAnnotation.BLOCK));

        when(this.generatedTypeNameRegistry.getClassName(baseCanonical)).thenReturn(Optional.empty());

        final var backboneElementType = mock(TypeName.class);
        when(this.frameworkTypeLocator.getBackboneElementType()).thenReturn(backboneElementType);

        final var mappedType = this.mapper.determineSuperclass(typeInformation);
        assertThat(mappedType.getTypeCode()).isEqualTo("base URI as string");
        assertThat(mappedType.getTypeCodeURI()).isEqualTo(baseCanonical);
        assertThat(mappedType.getProfile()).isEmpty();
        assertThat(mappedType.getProfileURI()).isEmpty();
        assertThat(mappedType.getType()).isEqualTo(backboneElementType);
    }

    @Test
    void test_determineSuperclass_singleTopLevelType() throws GeneratorException {
        final var baseCanonical = mock(URI.class, "canonical URI of base type");
        when(baseCanonical.toString()).thenReturn("base URI as string");
        final var typeInformation = mockTypeInformation(mock(URI.class, "canonical URI of top-level type"));
        when(typeInformation.getBaseDefinition()).thenReturn(baseCanonical);

        final var topLevelClassName = mock(ClassName.class);
        when(this.generatedTypeNameRegistry.getClassName(baseCanonical)).thenReturn(Optional.of(topLevelClassName));

        when(this.frameworkTypeLocator.determineFrameworkTypes(anyCollection())).thenReturn(ImmutableList.of());

        final var mappedType = this.mapper.determineSuperclass(typeInformation);
        assertThat(mappedType.getTypeCode()).isEqualTo("base URI as string");
        assertThat(mappedType.getTypeCodeURI()).isEqualTo(baseCanonical);
        assertThat(mappedType.getProfile()).isEmpty();
        assertThat(mappedType.getProfileURI()).isEmpty();
        assertThat(mappedType.getType()).isEqualTo(topLevelClassName);
    }

    // ======================================================================================================
    // ==
    // == auxiliary stuff
    // ==
    // ======================================================================================================

    private ITypeAttribute mockSourceAttribute(
            final String elementId, final ImmutableList<ITypeSpecification> typeSpecifications) {
        final var sourceAttribute = mock(ITypeAttribute.class);
        when(sourceAttribute.getElementId()).thenReturn(elementId);
        when(sourceAttribute.getTypes()).thenReturn(typeSpecifications);
        return sourceAttribute;
    }

    private ITypeInformation mockTypeInformation(final URI topLevelCanonical) {
        final var typeInformation = mock(ITypeInformation.class);
        when(typeInformation.getResourceURI()).thenReturn(topLevelCanonical);
        return typeInformation;
    }

    private TypeReference mockTypeReference(String code, final URI canonical) {
        final var typeCode = mock(ITypeSpecification.TypeReference.class);
        when(typeCode.code()).thenReturn(code);
        when(typeCode.canonical()).thenReturn(canonical);
        return typeCode;
    }

    private ITypeSpecification mockTypeSpecification(final TypeReference typeCode) {
        final var typeSpecification = mock(ITypeSpecification.class);
        when(typeSpecification.getTypeCode()).thenReturn(typeCode);
        when(typeSpecification.getProfiles()).thenReturn(ImmutableList.of());
        return typeSpecification;
    }

    private ITypeSpecification mockTypeSpecification(final TypeReference typeCode, TypeReference... profiles) {
        final var typeSpecification = mock(ITypeSpecification.class);
        when(typeSpecification.getTypeCode()).thenReturn(typeCode);
        when(typeSpecification.getProfiles()).thenReturn(ImmutableList.copyOf(profiles));
        return typeSpecification;
    }
}
