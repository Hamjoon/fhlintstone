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
package de.fhlintstone.accessors.implementations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import ca.uhn.fhir.context.BaseRuntimeElementDefinition;
import ca.uhn.fhir.context.RuntimeResourceDefinition;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

class FrameworkTypeLocatorBaseTest {

    MockitoSession mockito;

    @Mock
    IContextProvider contextProvider;

    FrameworkTypeLocatorBase locator;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.locator = mock(
                FrameworkTypeLocatorBase.class,
                withSettings().useConstructor(this.contextProvider).defaultAnswer(CALLS_REAL_METHODS));
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    // ======================================================================================================
    // ==
    // == determineType(...)
    // ==
    // ======================================================================================================

    @Test
    void test_DetermineType_ForWiredType() {
        final var resourceString = "http://my.resource.uri";
        final var resourceURI = URI.create(resourceString);
        final var wiredTypeName = mock(TypeName.class);
        when(this.locator.getWiredImplementation(resourceString)).thenReturn(Optional.of(wiredTypeName));
        assertThat(this.locator.determineType(resourceURI)).contains(wiredTypeName);
    }

    @Test
    void test_DetermineType_ForFrameworkElementDefinition() {
        // we have to use "real" types here because ClassName.get() is used to determine the type name
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        final var elementDefinition = mock(BaseRuntimeElementDefinition.class);
        when(elementDefinition.getImplementingClass()).thenReturn(StructureDefinition.class);
        when(this.contextProvider.getElementDefinition("SomeElement")).thenReturn(Optional.of(elementDefinition));
        final var resourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/SomeElement");
        assertThat(this.locator.determineType(resourceURI)).contains(ClassName.get(StructureDefinition.class));
    }

    @Test
    void test_DetermineType_ForFrameworkResourceDefinition() {
        // we have to use "real" types here because ClassName.get() is used to determine the type name
        when(this.locator.getWiredImplementation(any())).thenReturn(Optional.empty());
        final var resourceDefinition = mock(RuntimeResourceDefinition.class);
        doReturn(Patient.class).when(resourceDefinition).getImplementingClass();
        when(this.contextProvider.getElementDefinition("SomeResource")).thenReturn(Optional.empty());
        when(this.contextProvider.getResourceDefinition("SomeResource")).thenReturn(Optional.of(resourceDefinition));
        final var resourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/SomeResource");
        assertThat(this.locator.determineType(resourceURI)).contains(ClassName.get(Patient.class));
    }

    // ======================================================================================================
    // ==
    // == determineModelTypes(...)
    // ==
    // ======================================================================================================

    @Test
    void test_DetermineModelTypes_MustHandleMissingTypeInformation() throws TypeLocatorException {
        final var element = mock(IElementDefinitionAccessor.class);
        when(element.getType()).thenReturn(ImmutableList.of());
        assertThat(this.locator.determineModelTypes(element)).isEmpty();
    }

    @Test
    void test_DetermineModelTypes_ForSingleType_WithProfile() throws TypeLocatorException {
        final var typeCodeURI = URI.create("http://hl7.org/fhir/StructureDefinition/TypeCodeName");
        final var resourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/ProfileName");
        final var resultType = mock(TypeName.class);
        when(this.locator.determineType(resourceURI)).thenReturn(Optional.of(resultType));

        final var type1 = mock(IElementTypeRefComponentAccessor.class);
        when(type1.getCode()).thenReturn(Optional.of("TypeCodeName"));
        final var profile = mock(ICanonicalTypeAccessor.class);
        when(profile.getValue()).thenReturn(Optional.of("ProfileName"));
        when(type1.getProfile()).thenReturn(ImmutableList.of(profile));

        final var element = mock(IElementDefinitionAccessor.class);
        when(element.getType()).thenReturn(ImmutableList.of(type1));

        final var types = this.locator.determineModelTypes(element);
        assertThat(types).singleElement().satisfies(type -> {
            assertThat(type.getProfile()).contains("ProfileName");
            assertThat(type.getProfileURI()).contains(resourceURI);
            assertThat(type.getTypeCode()).isEqualTo("TypeCodeName");
            assertThat(type.getTypeCodeURI()).isEqualTo(typeCodeURI);
            assertThat(type.getType()).isEqualTo(resultType);
        });
    }

    @Test
    void test_DetermineModelTypes_ForSingleType_WithProfile_WithPreferredType() throws TypeLocatorException {
        final var typeCodeURI = URI.create("http://hl7.org/fhir/StructureDefinition/TypeCodeName");
        final var resourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/ProfileName");
        final var mappedType = mock(TypeName.class);
        when(this.locator.determineType(resourceURI)).thenReturn(Optional.of(mappedType));

        final var type1 = mock(IElementTypeRefComponentAccessor.class);
        when(type1.getCode()).thenReturn(Optional.of("TypeCodeName"));
        final var profile = mock(ICanonicalTypeAccessor.class);
        when(profile.getValue()).thenReturn(Optional.of("ProfileName"));
        when(type1.getProfile()).thenReturn(ImmutableList.of(profile));

        final var element = mock(IElementDefinitionAccessor.class);
        when(element.getType()).thenReturn(ImmutableList.of(type1));

        final var preferredType = mock(TypeName.class);
        final var types = this.locator.determineModelTypes(element, uri -> {
            if (uri.equals(resourceURI)) {
                return Optional.of(preferredType);
            } else {
                return Optional.empty();
            }
        });
        assertThat(types).singleElement().satisfies(type -> {
            assertThat(type.getProfile()).contains("ProfileName");
            assertThat(type.getProfileURI()).contains(resourceURI);
            assertThat(type.getTypeCode()).isEqualTo("TypeCodeName");
            assertThat(type.getTypeCodeURI()).isEqualTo(typeCodeURI);
            assertThat(type.getType()).isEqualTo(preferredType);
        });
    }

    @Test
    void test_DetermineModelTypes_ForMissingProfile() throws TypeLocatorException {
        final var resourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/ProfileName");
        when(this.locator.determineType(resourceURI)).thenReturn(Optional.empty());

        final var type1 = mock(IElementTypeRefComponentAccessor.class);
        when(type1.getCode()).thenReturn(Optional.of("TypeCodeName"));
        final var profile = mock(ICanonicalTypeAccessor.class);
        when(profile.getValue()).thenReturn(Optional.of("ProfileName"));
        when(type1.getProfile()).thenReturn(ImmutableList.of(profile));

        final var element = mock(IElementDefinitionAccessor.class);
        when(element.getType()).thenReturn(ImmutableList.of(type1));

        final var types = this.locator.determineModelTypes(element, uri -> {
            return Optional.empty();
        });
        assertThat(types).isEmpty();
    }

    @Test
    void test_DetermineModelTypes_ForSingleType_WithTypeCode() throws TypeLocatorException {
        final var typeCodeURI = URI.create("http://hl7.org/fhir/StructureDefinition/TypeCodeName");
        final var resultType = mock(TypeName.class);
        when(this.locator.determineType(typeCodeURI)).thenReturn(Optional.of(resultType));

        final var type1 = mock(IElementTypeRefComponentAccessor.class);
        when(type1.getCode()).thenReturn(Optional.of("TypeCodeName"));
        when(type1.getProfile()).thenReturn(ImmutableList.of());

        final var element = mock(IElementDefinitionAccessor.class);
        when(element.getType()).thenReturn(ImmutableList.of(type1));

        final var types = this.locator.determineModelTypes(element);
        assertThat(types).singleElement().satisfies(type -> {
            assertThat(type.getProfile()).isEmpty();
            assertThat(type.getProfileURI()).isEmpty();
            assertThat(type.getTypeCode()).isEqualTo("TypeCodeName");
            assertThat(type.getTypeCodeURI()).isEqualTo(typeCodeURI);
            assertThat(type.getType()).isEqualTo(resultType);
        });
    }

    @Test
    void test_DetermineModelTypes_ForSingleType_WithTypeCode_WithPreferredType() throws TypeLocatorException {
        final var typeCodeURI = URI.create("http://hl7.org/fhir/StructureDefinition/TypeCodeName");
        final var mappedType = mock(TypeName.class);
        when(this.locator.determineType(typeCodeURI)).thenReturn(Optional.of(mappedType));

        final var type1 = mock(IElementTypeRefComponentAccessor.class);
        when(type1.getCode()).thenReturn(Optional.of("TypeCodeName"));
        when(type1.getProfile()).thenReturn(ImmutableList.of());

        final var element = mock(IElementDefinitionAccessor.class);
        when(element.getType()).thenReturn(ImmutableList.of(type1));

        final var preferredType = mock(TypeName.class);
        final var types = this.locator.determineModelTypes(element, uri -> {
            if (uri.equals(typeCodeURI)) {
                return Optional.of(preferredType);
            } else {
                return Optional.empty();
            }
        });
        assertThat(types).singleElement().satisfies(type -> {
            assertThat(type.getProfile()).isEmpty();
            assertThat(type.getProfileURI()).isEmpty();
            assertThat(type.getTypeCode()).isEqualTo("TypeCodeName");
            assertThat(type.getTypeCodeURI()).isEqualTo(typeCodeURI);
            assertThat(type.getType()).isEqualTo(preferredType);
        });
    }

    @Test
    void test_DetermineModelTypes_ForSingleType_ForMissingTypeCode() throws TypeLocatorException {
        final var typeCodeURI = URI.create("http://hl7.org/fhir/StructureDefinition/TypeCodeName");
        when(this.locator.determineType(typeCodeURI)).thenReturn(Optional.empty());

        final var type1 = mock(IElementTypeRefComponentAccessor.class);
        when(type1.getCode()).thenReturn(Optional.of("TypeCodeName"));
        when(type1.getProfile()).thenReturn(ImmutableList.of());

        final var element = mock(IElementDefinitionAccessor.class);
        when(element.getType()).thenReturn(ImmutableList.of(type1));

        final var types = this.locator.determineModelTypes(element, uri -> {
            return Optional.empty();
        });
        assertThat(types).isEmpty();
    }

    // ======================================================================================================
    // ==
    // == makeAbsoluteStructureDefinitionReference(...)
    // ==
    // ======================================================================================================

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_ForFullURL() throws URISyntaxException {
        final var expectedURI = URI.create("http://hl7.org/fhir/StructureDefinition/SomeElement");
        assertThat(this.locator.makeAbsoluteStructureDefinitionReference(
                        "http://hl7.org/fhir/StructureDefinition/SomeElement"))
                .isEqualTo(expectedURI);
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_ForFullURLWithVersion() throws URISyntaxException {
        final var expectedURI = URI.create("http://hl7.org/fhir/StructureDefinition/SomeElement");
        assertThat(this.locator.makeAbsoluteStructureDefinitionReference(
                        "http://hl7.org/fhir/StructureDefinition/SomeElement|1.2.3"))
                .isEqualTo(expectedURI);
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_ForNameOnly() throws URISyntaxException {
        final var expectedURI = URI.create("http://hl7.org/fhir/StructureDefinition/SomeElement");
        assertThat(this.locator.makeAbsoluteStructureDefinitionReference("SomeElement"))
                .isEqualTo(expectedURI);
    }

    // ======================================================================================================
    // ==
    // == makeAbsoluteValueSetReference(...)
    // ==
    // ======================================================================================================

    @Test
    void test_MakeAbsoluteValueSetReference_ForFullURI() throws URISyntaxException {
        final var expectedURI = URI.create("http://hl7.org/fhir/ValueSet/SomeValues");
        assertThat(this.locator.makeAbsoluteValueSetReference("http://hl7.org/fhir/ValueSet/SomeValues"))
                .isEqualTo(expectedURI);
    }

    @Test
    void test_MakeAbsoluteValueSetReference_ForFullURIWithVersion() throws URISyntaxException {
        final var expectedURI = URI.create("http://hl7.org/fhir/ValueSet/SomeValues");
        assertThat(this.locator.makeAbsoluteValueSetReference("http://hl7.org/fhir/ValueSet/SomeValues|1.2.3"))
                .isEqualTo(expectedURI);
    }

    @Test
    void test_MakeAbsoluteValueSetReference_ForNameOnly() throws URISyntaxException {
        final var expectedURI = URI.create("http://hl7.org/fhir/ValueSet/SomeValues");
        assertThat(this.locator.makeAbsoluteValueSetReference("SomeValues")).isEqualTo(expectedURI);
    }
}
