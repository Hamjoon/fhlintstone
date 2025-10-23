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
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@Tag("UnitTest")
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
    // == makeAbsoluteStructureDefinitionReference(...)
    // ==
    // ======================================================================================================

    @ParameterizedTest
    @CsvSource({
        "http://hl7.org/fhir/StructureDefinition/SomeElement,       http://hl7.org/fhir/StructureDefinition/SomeElement",
        "http://hl7.org/fhir/StructureDefinition/SomeElement|1.2.3, http://hl7.org/fhir/StructureDefinition/SomeElement",
        "SomeElement,                                               http://hl7.org/fhir/StructureDefinition/SomeElement"
    })
    void test_MakeAbsoluteStructureDefinitionReference(String input, String expectedOutput) throws URISyntaxException {
        final var expectedURI = URI.create(expectedOutput);
        assertThat(this.locator.makeAbsoluteStructureDefinitionReference(input)).isEqualTo(expectedURI);
    }

    // ======================================================================================================
    // ==
    // == makeAbsoluteValueSetReference(...)
    // ==
    // ======================================================================================================

    @ParameterizedTest
    @CsvSource({
        "http://hl7.org/fhir/ValueSet/SomeValues,       http://hl7.org/fhir/ValueSet/SomeValues",
        "http://hl7.org/fhir/ValueSet/SomeValues|1.2.3, http://hl7.org/fhir/ValueSet/SomeValues",
        "SomeValues,                                    http://hl7.org/fhir/ValueSet/SomeValues"
    })
    void test_MakeAbsoluteValueSetReference(String input, String expectedOutput) throws URISyntaxException {
        final var expectedURI = URI.create("http://hl7.org/fhir/ValueSet/SomeValues");
        assertThat(this.locator.makeAbsoluteValueSetReference("http://hl7.org/fhir/ValueSet/SomeValues"))
                .isEqualTo(expectedURI);
    }

    // ======================================================================================================
    // ==
    // == determineConstructors(TypeName frameworkType) for generic types
    // ==
    // ======================================================================================================

    // These tests are cheating a bit - the types used are not actually HAPI FHIR Framework types, but rather
    // release-independent HAPI types that serve the purpose just as well...

    @Test
    void test_DetermineConstructors_SingleParameter() {
        final var constructors =
                this.locator.determineConstructors(ClassName.get(org.hl7.fhir.utilities.CSVReader.class));
        // public CSVReader(InputStream in)
        assertThat(constructors).singleElement().as("constructor").satisfies(constructor -> {
            assertThat(constructor.parameters())
                    .singleElement()
                    .as("constructor parameter")
                    .satisfies(parameter -> {
                        assertThat(parameter.name()).isEqualTo("arg0");
                        assertThat(parameter.type()).isEqualTo(ClassName.get(java.io.InputStream.class));
                    });
            assertThat(constructor.deprecated()).isFalse();
        });
    }

    @Test
    void test_DetermineConstructors_MultipleParameters() {
        final var constructors =
                this.locator.determineConstructors(ClassName.get(org.hl7.fhir.utilities.ElementDecoration.class));
        // public ElementDecoration(DecorationType type, String link, String text)
        assertThat(constructors).singleElement().as("constructor").satisfies(constructor -> {
            final var parameters = constructor.parameters();
            assertThat(parameters).hasSize(3);
            assertThat(parameters.get(0)).as("constructor parameter 1").satisfies(parameter -> {
                assertThat(parameter.name()).isEqualTo("arg0");
                assertThat(parameter.type())
                        .isEqualTo(ClassName.get(org.hl7.fhir.utilities.ElementDecoration.DecorationType.class));
            });
            assertThat(parameters.get(1)).as("constructor parameter 2").satisfies(parameter -> {
                assertThat(parameter.name()).isEqualTo("arg1");
                assertThat(parameter.type()).isEqualTo(ClassName.get(java.lang.String.class));
            });
            assertThat(parameters.get(2)).as("constructor parameter 3").satisfies(parameter -> {
                assertThat(parameter.name()).isEqualTo("arg2");
                assertThat(parameter.type()).isEqualTo(ClassName.get(java.lang.String.class));
            });
            assertThat(constructor.deprecated()).isFalse();
        });
    }

    @Test
    void test_DetermineConstructors_MultipleConstructors() {
        final var constructors = this.locator.determineConstructors(
                ClassName.get(org.hl7.fhir.utilities.CommaSeparatedStringBuilder.class));
        assertThat(constructors).hasSize(3);

        // public CommaSeparatedStringBuilder()
        assertThat(constructors).anySatisfy(constructor -> {
            assertThat(constructor.parameters()).isEmpty();
            assertThat(constructor.deprecated()).isFalse();
        });

        // public CommaSeparatedStringBuilder(String sep)
        assertThat(constructors).anySatisfy(constructor -> {
            final var parameters = constructor.parameters();
            assertThat(parameters).hasSize(1);
            assertThat(parameters.get(0)).as("constructor parameter 1").satisfies(parameter -> {
                assertThat(parameter.name()).isEqualTo("arg0");
                assertThat(parameter.type()).isEqualTo(ClassName.get(java.lang.String.class));
            });
            assertThat(constructor.deprecated()).isFalse();
        });

        // public CommaSeparatedStringBuilder(String sep, String lastSep)
        assertThat(constructors).anySatisfy(constructor -> {
            final var parameters = constructor.parameters();
            assertThat(parameters).hasSize(2);
            assertThat(parameters.get(0)).as("constructor parameter 1").satisfies(parameter -> {
                assertThat(parameter.name()).isEqualTo("arg0");
                assertThat(parameter.type()).isEqualTo(ClassName.get(java.lang.String.class));
            });
            assertThat(parameters.get(1)).as("constructor parameter 2").satisfies(parameter -> {
                assertThat(parameter.name()).isEqualTo("arg1");
                assertThat(parameter.type()).isEqualTo(ClassName.get(java.lang.String.class));
            });
            assertThat(constructor.deprecated()).isFalse();
        });
    }

    @Test
    void test_DetermineConstructors_GenericType() {
        final var constructors = this.locator.determineConstructors(
                ParameterizedTypeName.get(org.hl7.fhir.utilities.Table.class, java.lang.String.class));
        assertThat(constructors).singleElement().as("constructor").satisfies(constructor -> {
            final var parameters = constructor.parameters();
            assertThat(parameters).hasSize(2);
            assertThat(parameters.get(0)).as("constructor parameter 1").satisfies(parameter -> {
                assertThat(parameter.name()).isEqualTo("arg0");
                assertThat(parameter.type()).isEqualTo(TypeName.INT);
            });
            assertThat(parameters.get(1)).as("constructor parameter 2").satisfies(parameter -> {
                assertThat(parameter.name()).isEqualTo("arg1");
                assertThat(parameter.type()).isEqualTo(TypeName.INT);
            });
            assertThat(constructor.deprecated()).isFalse();
        });
    }
}
