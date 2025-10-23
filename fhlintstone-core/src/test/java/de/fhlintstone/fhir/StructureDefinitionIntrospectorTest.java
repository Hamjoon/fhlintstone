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
package de.fhlintstone.fhir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.ITypeSpecification;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Optional;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Patient.PatientCommunicationComponent;
import org.hl7.fhir.r4.model.Reference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@Tag("UnitTest")
class StructureDefinitionIntrospectorTest {

    // note: getExtensionType(IStructureDefinitionAccessor) and
    // getClassAnnotation(IStructureDefinitionAccessor) are tested by
    // StructureDefinitionIntrospectorIT

    @Mock
    IAccessorProvider accessorProvider;

    @Mock
    IPackageRegistry packageRegistry;

    @Mock
    IFrameworkTypeLocator frameworkTypeLocator;

    MockitoSession mockito;

    StructureDefinitionIntrospector introspector;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.introspector = mock(
                StructureDefinitionIntrospector.class,
                withSettings()
                        .useConstructor(this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator)
                        .defaultAnswer(CALLS_REAL_METHODS));
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    // ======================================================================================================
    // ==
    // == getTypeSpecification(...)
    // ==
    // ======================================================================================================

    @Test
    void test_getTypeSpec_fromElement_withoutType() throws FhirException {
        final var element = mockElementDefinition(ImmutableList.of());
        final var typeSpecifications = this.introspector.getTypeSpecifications(element);
        assertThat(typeSpecifications).isEmpty();
    }

    @Test
    void test_getTypeSpec_fromElement_withSingleType_withTypeCodeOnly() throws FhirException, URISyntaxException {
        final var typeCode = "Coding";
        final var elementType = mockElementDefinitionType(typeCode);
        final var element = mockElementDefinition(ImmutableList.of(elementType));
        final var typeCodeURI = mockStructureDefinitionURI(typeCode);

        final var typeSpecifications = this.introspector.getTypeSpecifications(element);
        assertThat(typeSpecifications).singleElement().satisfies(typeSpecification -> {
            assertThat(typeSpecification.getTypeCode().code()).isEqualTo(typeCode);
            assertThat(typeSpecification.getTypeCode().canonical()).isEqualTo(typeCodeURI);
            assertThatTypeSpecificationHasNoProfiles(typeSpecification);
            assertThatTypeSpecificationHasNoTargetProfiles(typeSpecification);
        });
    }

    @Test
    void test_getTypeSpec_fromElement_withMultipleTypes_withTypeCodeOnly() throws FhirException, URISyntaxException {
        final String typeCode1 = "Coding";
        final String typeCode2 = "Boolean";
        final var elementType1 = mockElementDefinitionType(typeCode1);
        final var elementType2 = mockElementDefinitionType(typeCode2);
        final var element = mockElementDefinition(ImmutableList.of(elementType1, elementType2));
        final var typeCodeURI1 = mockStructureDefinitionURI(typeCode1);
        final var typeCodeURI2 = mockStructureDefinitionURI(typeCode2);

        final var typeSpecifications = this.introspector.getTypeSpecifications(element);
        assertThat(typeSpecifications)
                .hasSize(2)
                .anySatisfy(typeSpecification -> {
                    assertThat(typeSpecification.getTypeCode().code()).isEqualTo(typeCode1);
                    assertThat(typeSpecification.getTypeCode().canonical()).isEqualTo(typeCodeURI1);
                    assertThatTypeSpecificationHasNoProfiles(typeSpecification);
                    assertThatTypeSpecificationHasNoTargetProfiles(typeSpecification);
                })
                .anySatisfy(typeSpecification -> {
                    assertThat(typeSpecification.getTypeCode().code()).isEqualTo(typeCode2);
                    assertThat(typeSpecification.getTypeCode().canonical()).isEqualTo(typeCodeURI2);
                    assertThatTypeSpecificationHasNoProfiles(typeSpecification);
                    assertThatTypeSpecificationHasNoTargetProfiles(typeSpecification);
                });
    }

    @Test
    void test_getTypeSpec_fromElement_withSingleType_withMissingTypeCode() {
        final var elementType = mockElementDefinitionType();
        final var element = mockElementDefinition(ImmutableList.of(elementType));
        assertThatExceptionOfType(FhirException.class)
                .isThrownBy(() -> this.introspector.getTypeSpecifications(element));
    }

    @Test
    void test_getTypeSpec_fromElement_withSingleType_withInvalidTypeCode() throws URISyntaxException {
        final var typeCode = "Coding";
        final var elementType = mockElementDefinitionType(typeCode);
        final var element = mockElementDefinition(ImmutableList.of(elementType));
        mockInvalidStructureDefinitionURI(typeCode);
        assertThatExceptionOfType(FhirException.class)
                .isThrownBy(() -> this.introspector.getTypeSpecifications(element));
    }

    @Test
    void test_getTypeSpec_fromElement_withSingleType_withSingleProfile() throws URISyntaxException, FhirException {
        final var typeCode = "Coding";
        final var profile = "Profile";
        final var elementType = mockElementDefinitionTypeWithProfiles(typeCode, profile);
        final var element = mockElementDefinition(ImmutableList.of(elementType));
        final var typeCodeURI = mockStructureDefinitionURI(typeCode);
        final var profileURI = mockStructureDefinitionURI(profile);

        final var typeSpecifications = this.introspector.getTypeSpecifications(element);
        assertThat(typeSpecifications).singleElement().satisfies(typeSpecification -> {
            assertThat(typeSpecification.getTypeCode().code()).isEqualTo(typeCode);
            assertThat(typeSpecification.getTypeCode().canonical()).isEqualTo(typeCodeURI);
            assertThatTypeSpecificationHasProfiles(typeSpecification, profile, profileURI);
            assertThatTypeSpecificationHasNoTargetProfiles(typeSpecification);
        });
    }

    @Test
    void test_getTypeSpec_fromElement_withSingleType_withMultipleProfiles() throws URISyntaxException, FhirException {
        final var typeCode = "Coding";
        final var profile1 = "Profile1";
        final var profile2 = "Profile2";
        final var elementType = mockElementDefinitionTypeWithProfiles(typeCode, profile1, profile2);
        final var element = mockElementDefinition(ImmutableList.of(elementType));
        final var typeCodeURI = mockStructureDefinitionURI(typeCode);
        final var profileURI1 = mockStructureDefinitionURI(profile1);
        final var profileURI2 = mockStructureDefinitionURI(profile2);

        final var typeSpecifications = this.introspector.getTypeSpecifications(element);
        assertThat(typeSpecifications).singleElement().satisfies(typeSpecification -> {
            assertThat(typeSpecification.getTypeCode().code()).isEqualTo(typeCode);
            assertThat(typeSpecification.getTypeCode().canonical()).isEqualTo(typeCodeURI);
            assertThatTypeSpecificationHasProfiles(typeSpecification, profile1, profileURI1, profile2, profileURI2);
            assertThatTypeSpecificationHasNoTargetProfiles(typeSpecification);
        });
    }

    @Test
    void test_getTypeSpec_fromElement_withMultipleTypes_withMultipleProfiles()
            throws URISyntaxException, FhirException {
        final String typeCode1 = "Coding";
        final String typeCode2 = "Boolean";
        final var profile1 = "Profile1";
        final var profile2 = "Profile2";
        final var elementType1 = mockElementDefinitionTypeWithProfiles(typeCode1, profile1);
        final var elementType2 = mockElementDefinitionTypeWithProfiles(typeCode2, profile2);
        final var element = mockElementDefinition(ImmutableList.of(elementType1, elementType2));
        final var typeCodeURI1 = mockStructureDefinitionURI(typeCode1);
        final var typeCodeURI2 = mockStructureDefinitionURI(typeCode2);
        final var profileURI1 = mockStructureDefinitionURI(profile1);
        final var profileURI2 = mockStructureDefinitionURI(profile2);

        final var typeSpecifications = this.introspector.getTypeSpecifications(element);
        assertThat(typeSpecifications)
                .hasSize(2)
                .anySatisfy(typeSpecification -> {
                    assertThat(typeSpecification.getTypeCode().code()).isEqualTo(typeCode1);
                    assertThat(typeSpecification.getTypeCode().canonical()).isEqualTo(typeCodeURI1);
                    assertThatTypeSpecificationHasProfiles(typeSpecification, profile1, profileURI1);
                    assertThatTypeSpecificationHasNoTargetProfiles(typeSpecification);
                })
                .anySatisfy(typeSpecification -> {
                    assertThat(typeSpecification.getTypeCode().code()).isEqualTo(typeCode2);
                    assertThat(typeSpecification.getTypeCode().canonical()).isEqualTo(typeCodeURI2);
                    assertThatTypeSpecificationHasProfiles(typeSpecification, profile2, profileURI2);
                    assertThatTypeSpecificationHasNoTargetProfiles(typeSpecification);
                });
    }

    @Test
    void test_getTypeSpec_fromElement_withSingleType_withInvalidProfile() throws URISyntaxException {
        final var typeCode = "Coding";
        final var profile = "Profile";
        final var elementType = mockElementDefinitionTypeWithProfiles(typeCode, profile);
        final var element = mockElementDefinition(ImmutableList.of(elementType));
        mockStructureDefinitionURI(typeCode);
        mockStructureDefinitionURI(profile);
        mockInvalidStructureDefinitionURI(profile);
        assertThatExceptionOfType(FhirException.class)
                .isThrownBy(() -> this.introspector.getTypeSpecifications(element));
    }

    @Test
    void test_getTypeSpec_fromElement_withSingleType_withSingleTargetProfile()
            throws URISyntaxException, FhirException {
        final var typeCode = "Coding";
        final var profile = "TargetProfile";
        final var elementType = mockElementDefinitionTypeWithTargetProfiles(typeCode, profile);
        final var element = mockElementDefinition(ImmutableList.of(elementType));
        final var typeCodeURI = mockStructureDefinitionURI(typeCode);
        final var profileURI = mockStructureDefinitionURI(profile);

        final var typeSpecifications = this.introspector.getTypeSpecifications(element);
        assertThat(typeSpecifications).singleElement().satisfies(typeSpecification -> {
            assertThat(typeSpecification.getTypeCode().code()).isEqualTo(typeCode);
            assertThat(typeSpecification.getTypeCode().canonical()).isEqualTo(typeCodeURI);
            assertThatTypeSpecificationHasNoProfiles(typeSpecification);
            assertThatTypeSpecificationHasTargetProfiles(typeSpecification, profile, profileURI);
        });
    }

    @Test
    void test_getTypeSpec_fromElement_withSingleType_withMultipleTargetProfiles()
            throws URISyntaxException, FhirException {
        final var typeCode = "Coding";
        final var profile1 = "TargetProfile1";
        final var profile2 = "TargetProfile2";
        final var elementType = mockElementDefinitionTypeWithTargetProfiles(typeCode, profile1, profile2);
        final var element = mockElementDefinition(ImmutableList.of(elementType));
        final var typeCodeURI = mockStructureDefinitionURI(typeCode);
        final var profileURI1 = mockStructureDefinitionURI(profile1);
        final var profileURI2 = mockStructureDefinitionURI(profile2);

        final var typeSpecifications = this.introspector.getTypeSpecifications(element);
        assertThat(typeSpecifications).singleElement().satisfies(typeSpecification -> {
            assertThat(typeSpecification.getTypeCode().code()).isEqualTo(typeCode);
            assertThat(typeSpecification.getTypeCode().canonical()).isEqualTo(typeCodeURI);
            assertThatTypeSpecificationHasNoProfiles(typeSpecification);
            assertThatTypeSpecificationHasTargetProfiles(
                    typeSpecification, profile1, profileURI1, profile2, profileURI2);
        });
    }

    @Test
    void test_getTypeSpec_fromElement_withMultipleTypes_withMultipleTargetProfiles()
            throws URISyntaxException, FhirException {
        final String typeCode1 = "Coding";
        final String typeCode2 = "Boolean";
        final var profile1 = "TargetProfile1";
        final var profile2 = "TargetProfile2";
        final var elementType1 = mockElementDefinitionTypeWithTargetProfiles(typeCode1, profile1);
        final var elementType2 = mockElementDefinitionTypeWithTargetProfiles(typeCode2, profile2);
        final var element = mockElementDefinition(ImmutableList.of(elementType1, elementType2));
        final var typeCodeURI1 = mockStructureDefinitionURI(typeCode1);
        final var typeCodeURI2 = mockStructureDefinitionURI(typeCode2);
        final var profileURI1 = mockStructureDefinitionURI(profile1);
        final var profileURI2 = mockStructureDefinitionURI(profile2);

        final var typeSpecifications = this.introspector.getTypeSpecifications(element);
        assertThat(typeSpecifications)
                .hasSize(2)
                .anySatisfy(typeSpecification -> {
                    assertThat(typeSpecification.getTypeCode().code()).isEqualTo(typeCode1);
                    assertThat(typeSpecification.getTypeCode().canonical()).isEqualTo(typeCodeURI1);
                    assertThatTypeSpecificationHasNoProfiles(typeSpecification);
                    assertThatTypeSpecificationHasTargetProfiles(typeSpecification, profile1, profileURI1);
                })
                .anySatisfy(typeSpecification -> {
                    assertThat(typeSpecification.getTypeCode().code()).isEqualTo(typeCode2);
                    assertThat(typeSpecification.getTypeCode().canonical()).isEqualTo(typeCodeURI2);
                    assertThatTypeSpecificationHasNoProfiles(typeSpecification);
                    assertThatTypeSpecificationHasTargetProfiles(typeSpecification, profile2, profileURI2);
                });
    }

    @Test
    void test_getTypeSpec_fromElement_withSingleType_withInvalidTargetProfile() throws URISyntaxException {
        final var typeCode = "Coding";
        final var profile = "TargetProfile";
        final var elementType = mockElementDefinitionTypeWithTargetProfiles(typeCode, profile);
        final var element = mockElementDefinition(ImmutableList.of(elementType));
        mockStructureDefinitionURI(typeCode);
        mockStructureDefinitionURI(profile);
        mockInvalidStructureDefinitionURI(profile);
        assertThatExceptionOfType(FhirException.class)
                .isThrownBy(() -> this.introspector.getTypeSpecifications(element));
    }

    @Test
    void test_getTypeSpec_fromProperty_validTypeCode() throws URISyntaxException, FhirException {
        final var typeCode = "Coding";
        final var property = mock(IPropertyAccessor.class);
        when(property.getTypeCode()).thenReturn(typeCode);
        final var typeCodeURI = mockStructureDefinitionURI(typeCode);

        final var typeSpecifications = this.introspector.getTypeSpecifications(property);
        assertThat(typeSpecifications).singleElement().satisfies(typeSpecification -> {
            assertThat(typeSpecification.getTypeCode().code()).isEqualTo(typeCode);
            assertThat(typeSpecification.getTypeCode().canonical()).isEqualTo(typeCodeURI);
            assertThatTypeSpecificationHasNoProfiles(typeSpecification);
            assertThatTypeSpecificationHasNoTargetProfiles(typeSpecification);
        });
    }

    @Test
    void test_getTypeSpec_fromProperty_invalidTypeCode() throws URISyntaxException {
        final var typeCode = "Coding";
        final var property = mock(IPropertyAccessor.class);
        when(property.getTypeCode()).thenReturn(typeCode);
        mockInvalidStructureDefinitionURI(typeCode);
        assertThatExceptionOfType(FhirException.class)
                .isThrownBy(() -> this.introspector.getTypeSpecifications(property));
    }

    @Test
    void test_getTypeSpec_fromBase_validTypeCode() throws URISyntaxException, FhirException {
        final var typeCode = "Coding";
        final var base = mock(IBaseAccessor.class);
        when(base.getFhirType()).thenReturn(Optional.of(typeCode));
        final var typeCodeURI = mockStructureDefinitionURI(typeCode);

        final var typeSpecifications = this.introspector.getTypeSpecifications(base);
        assertThat(typeSpecifications).singleElement().satisfies(typeSpecification -> {
            assertThat(typeSpecification.getTypeCode().code()).isEqualTo(typeCode);
            assertThat(typeSpecification.getTypeCode().canonical()).isEqualTo(typeCodeURI);
            assertThatTypeSpecificationHasNoProfiles(typeSpecification);
            assertThatTypeSpecificationHasNoTargetProfiles(typeSpecification);
        });
    }

    @Test
    void test_getTypeSpec_fromBase_MissingTypeCode() throws FhirException {
        final var base = mock(IBaseAccessor.class);
        when(base.getFhirType()).thenReturn(Optional.empty());

        final var typeSpecifications = this.introspector.getTypeSpecifications(base);
        assertThat(typeSpecifications).isEmpty();
    }

    @Test
    void test_getTypeSpec_fromBase_invalidTypeCode() throws URISyntaxException {
        final var typeCode = "Coding";
        final var base = mock(IBaseAccessor.class);
        when(base.getFhirType()).thenReturn(Optional.of(typeCode));
        mockInvalidStructureDefinitionURI(typeCode);

        assertThatExceptionOfType(FhirException.class).isThrownBy(() -> this.introspector.getTypeSpecifications(base));
    }

    @Test
    void test_getElemTypeSpec_forWrongAccessorType() throws FhirException {
        // GIVEN an accessor that is NOT an IStructureDefinitionAccessor
        final var accessor = mock(IBaseAccessor.class);

        // WHEN the type specifications are determined
        final var result = this.introspector.getElementTypeSpecifications(accessor, "Element.ID");

        // THEN an empty list must be returned
        assertThat(result).isEmpty();
    }

    @Test
    void test_getElemTypeSpec_forMissingSnapshot() throws FhirException {
        // GIVEN an accessor that is a IStructureDefinitionAccessor
        final var accessor = mock(IStructureDefinitionAccessor.class);

        // GIVEN that the accessor does NOT return a snapshot
        when(accessor.getSnapshot()).thenReturn(Optional.empty());

        // WHEN the type specifications are determined
        final var result = this.introspector.getElementTypeSpecifications(accessor, "Element.ID");

        // THEN an empty list must be returned
        assertThat(result).isEmpty();
    }

    @Test
    void test_getElemTypeSpec_forMissingElement() throws FhirException {
        // GIVEN a snapshot without any elements
        final var snapshot = mock(IStructureDefinitionSnapshotComponentAccessor.class);
        when(snapshot.getElement()).thenReturn(ImmutableList.of());

        // GIVEN an accessor that is a IStructureDefinitionAccessor
        final var accessor = mock(IStructureDefinitionAccessor.class);

        // GIVEN that the accessor does return the snapshot
        when(accessor.getSnapshot()).thenReturn(Optional.of(snapshot));

        // WHEN the type specifications are determined
        final var result = this.introspector.getElementTypeSpecifications(accessor, "Element.ID");

        // THEN an empty list must be returned
        assertThat(result).isEmpty();
    }

    @Test
    void test_getElemTypeSpec_forExistingElement() throws FhirException {
        // GIVEN an element with a known ID
        final String elementID = "Element.ID";
        final var element = mock(IElementDefinitionAccessor.class);
        when(element.getId()).thenReturn(Optional.of(elementID));

        // GIVEN a snapshot with the matching element
        final var snapshot = mock(IStructureDefinitionSnapshotComponentAccessor.class);
        when(snapshot.getElement()).thenReturn(ImmutableList.of(element));

        // GIVEN an accessor that is a IStructureDefinitionAccessor
        final var accessor = mock(IStructureDefinitionAccessor.class);

        // GIVEN that the accessor does return the snapshot
        when(accessor.getSnapshot()).thenReturn(Optional.of(snapshot));

        // GIVEN that the introspector can determine a set of type specifications
        final var typeSpec = mock(ITypeSpecification.class);
        doReturn(ImmutableList.of(typeSpec)).when(this.introspector).getTypeSpecifications(element);

        // WHEN the type specifications are determined
        final var result = this.introspector.getElementTypeSpecifications(accessor, elementID);

        // THEN the expected list must be returned
        assertThat(result).containsOnly(typeSpec);
    }

    private IElementDefinitionAccessor mockElementDefinition(
            ImmutableList<IElementTypeRefComponentAccessor> elementTypes) {
        final var element = mock(IElementDefinitionAccessor.class);
        when(element.getType()).thenReturn(elementTypes);
        return element;
    }

    private URI mockStructureDefinitionURI(String typeCode) throws URISyntaxException {
        final var typeCodeURI = mock(URI.class);
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode))
                .thenReturn(typeCodeURI);
        return typeCodeURI;
    }

    private void mockInvalidStructureDefinitionURI(String typeCode) throws URISyntaxException {
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode))
                .thenThrow(URISyntaxException.class);
    }

    private IElementTypeRefComponentAccessor mockElementDefinitionType() {
        final var elementType = mock(IElementTypeRefComponentAccessor.class);
        when(elementType.getCode()).thenReturn(Optional.empty());
        when(elementType.getProfile()).thenReturn(ImmutableList.of());
        when(elementType.getTargetProfile()).thenReturn(ImmutableList.of());
        return elementType;
    }

    private IElementTypeRefComponentAccessor mockElementDefinitionType(String typeCode) {
        final var elementType = mock(IElementTypeRefComponentAccessor.class);
        when(elementType.getCode()).thenReturn(Optional.of(typeCode));
        when(elementType.getProfile()).thenReturn(ImmutableList.of());
        when(elementType.getTargetProfile()).thenReturn(ImmutableList.of());
        return elementType;
    }

    private IElementTypeRefComponentAccessor mockElementDefinitionTypeWithProfiles(
            String typeCode, String... profiles) {
        final ImmutableList<ICanonicalTypeAccessor> accessors = Arrays.stream(profiles)
                .map(p -> {
                    final var accessor = mock(ICanonicalTypeAccessor.class, p);
                    when(accessor.getValue()).thenReturn(Optional.of(p));
                    return accessor;
                })
                .collect(ImmutableList.toImmutableList());
        final var elementType = mock(IElementTypeRefComponentAccessor.class);
        when(elementType.getCode()).thenReturn(Optional.of(typeCode));
        when(elementType.getProfile()).thenReturn(accessors);
        when(elementType.getTargetProfile()).thenReturn(ImmutableList.of());
        return elementType;
    }

    private IElementTypeRefComponentAccessor mockElementDefinitionTypeWithTargetProfiles(
            String typeCode, String... profiles) {
        final ImmutableList<ICanonicalTypeAccessor> accessors = Arrays.stream(profiles)
                .map(p -> {
                    final var accessor = mock(ICanonicalTypeAccessor.class, p);
                    when(accessor.getValue()).thenReturn(Optional.of(p));
                    return accessor;
                })
                .collect(ImmutableList.toImmutableList());
        final var elementType = mock(IElementTypeRefComponentAccessor.class);
        when(elementType.getCode()).thenReturn(Optional.of(typeCode));
        when(elementType.getProfile()).thenReturn(ImmutableList.of());
        when(elementType.getTargetProfile()).thenReturn(accessors);
        return elementType;
    }

    private void assertThatTypeSpecificationHasNoProfiles(ITypeSpecification typeSpecification) {
        assertThat(typeSpecification.hasProfiles())
                .as("result of hasProfiles()")
                .isFalse();
        assertThat(typeSpecification.getProfiles()).isEmpty();
    }

    private void assertThatTypeSpecificationHasProfiles(ITypeSpecification typeSpecification, Object... params) {
        assertThat(typeSpecification.hasProfiles())
                .as("result of hasProfiles()")
                .isTrue();
        final var expectedProfiles = Arrays.stream(params)
                .filter(String.class::isInstance)
                .map(p -> (String) p)
                .toList();
        final var actualProfiles =
                typeSpecification.getProfiles().stream().map(p -> p.code()).toList();
        assertThat(actualProfiles).containsExactlyInAnyOrderElementsOf(expectedProfiles);
        final var expectedURIs = Arrays.stream(params)
                .filter(URI.class::isInstance)
                .map(p -> (URI) p)
                .toList();
        final var actualURIs =
                typeSpecification.getProfiles().stream().map(p -> p.canonical()).toList();
        assertThat(actualURIs).containsExactlyInAnyOrderElementsOf(expectedURIs);
    }

    private void assertThatTypeSpecificationHasNoTargetProfiles(ITypeSpecification typeSpecification) {
        assertThat(typeSpecification.hasTargetProfiles())
                .as("result of hasTargetProfiles()")
                .isFalse();
        assertThat(typeSpecification.getTargetProfiles()).isEmpty();
    }

    private void assertThatTypeSpecificationHasTargetProfiles(ITypeSpecification typeSpecification, Object... params) {
        assertThat(typeSpecification.hasTargetProfiles())
                .as("result of hasTargetProfiles()")
                .isTrue();
        final var expectedProfiles = Arrays.stream(params)
                .filter(String.class::isInstance)
                .map(p -> (String) p)
                .toList();
        final var actualProfiles = typeSpecification.getTargetProfiles().stream()
                .map(p -> p.code())
                .toList();
        assertThat(actualProfiles).containsExactlyInAnyOrderElementsOf(expectedProfiles);
        final var expectedURIs = Arrays.stream(params)
                .filter(URI.class::isInstance)
                .map(p -> (URI) p)
                .toList();
        final var actualURIs = typeSpecification.getTargetProfiles().stream()
                .map(p -> p.canonical())
                .toList();
        assertThat(actualURIs).containsExactlyInAnyOrderElementsOf(expectedURIs);
    }

    // ======================================================================================================
    // ==
    // == getClassAnnotationForFrameworkType(...)
    // ==
    // ======================================================================================================

    @Test
    void test_determineClassAnnotationForFrameworkType_ForPatient() {
        final var annotation = this.introspector.getClassAnnotationForFrameworkType(ClassName.get(Patient.class));
        assertThat(annotation).contains(ClassAnnotation.RESOURCE);
    }

    @Test
    void test_determineClassAnnotationForFrameworkType_ForReference() {
        final var annotation = this.introspector.getClassAnnotationForFrameworkType(ClassName.get(Reference.class));
        assertThat(annotation).contains(ClassAnnotation.DATATYPE);
    }

    @Test
    void test_determineClassAnnotationForFrameworkType_ForAddress() {
        final var annotation = this.introspector.getClassAnnotationForFrameworkType(ClassName.get(Address.class));
        assertThat(annotation).contains(ClassAnnotation.DATATYPE);
    }

    @Test
    void test_determineClassAnnotationForFrameworkType_ForPatientCommunicationComponent() {
        final var annotation = this.introspector.getClassAnnotationForFrameworkType(
                ClassName.get(PatientCommunicationComponent.class));
        assertThat(annotation).contains(ClassAnnotation.BLOCK);
    }

    @Test
    void test_determineClassAnnotationForFrameworkType_ForOtherType() {
        final var annotation = this.introspector.getClassAnnotationForFrameworkType(ClassName.get(Base.class));
        assertThat(annotation).isEmpty();
    }
}
