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

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.EnumFactory;
import org.hl7.fhir.r4.model.Enumeration;
import org.hl7.fhir.r4.model.Enumerations;
import org.hl7.fhir.r4.model.Patient;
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
class FrameworkTypeLocatorR4Test {

    MockitoSession mockito;

    @Mock
    IContextProvider contextProvider;

    FrameworkTypeLocatorR4 locator;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.locator = new FrameworkTypeLocatorR4(this.contextProvider);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_IsDerivedFromPrimitiveType_DirectSubclass() {
        assertThat(this.locator.isDerivedFromPrimitiveType(ClassName.get(BooleanType.class)))
                .isTrue();
    }

    @Test
    void test_IsDerivedFromPrimitiveType_NestedSubclass() {
        assertThat(this.locator.isDerivedFromPrimitiveType(ClassName.get(CodeType.class)))
                .isTrue();
    }

    @Test
    void test_IsDerivedFromPrimitiveType_NonSubclass() {
        assertThat(this.locator.isDerivedFromPrimitiveType(ClassName.get(Patient.class)))
                .isFalse();
    }

    @Test
    void test_IsDerivedFromPrimitiveType_ParameterizedEnumeration() {
        assertThat(this.locator.isDerivedFromPrimitiveType(ParameterizedTypeName.get(
                        ClassName.get(Enumeration.class), ClassName.get(Enumerations.AdministrativeGender.class))))
                .isTrue();
    }

    @ParameterizedTest
    @CsvSource({
        "org.hl7.fhir.r4.model.Patient, true",
        "org.hl7.fhir.r4.model.Element, true",
        "java.lang.String, false",
        "foo.bar.Baz, false"
    })
    void test_IsFrameworkType_ForSimpleClass(String className, boolean isFramework) {
        assertThat(this.locator.isFrameworkType(ClassName.bestGuess(className))).isEqualTo(isFramework);
    }

    @ParameterizedTest
    @CsvSource({
        "org.hl7.fhir.r4.model.Enumeration, org.hl7.fhir.r4.model.Enumerations.BindingStrength, true",
        "org.hl7.fhir.r4.model.Enumeration, my.custom.Type, false",
        "java.util.Set, org.hl7.fhir.r4.model.Enumerations.BindingStrength, false",
        "java.util.List, foo.bar.Baz, false"
    })
    void test_IsFrameworkType_ForParameterizedClass(String rawName, String paramName, boolean isFramework) {
        assertThat(this.locator.isFrameworkType(
                        ParameterizedTypeName.get(ClassName.bestGuess(rawName), ClassName.bestGuess(paramName))))
                .isEqualTo(isFramework);
    }

    // ======================================================================================================
    // ==
    // == determineConstructors(TypeName frameworkType)
    // ==
    // ======================================================================================================

    @Test
    void test_DetermineConstructors_Enumeration() {
        final var enumType = ClassName.get(Enumerations.AdministrativeGender.class);
        final var enumerationType =
                ParameterizedTypeName.get(Enumeration.class, Enumerations.AdministrativeGender.class);
        final var factoryType = ParameterizedTypeName.get(EnumFactory.class, Enumerations.AdministrativeGender.class);
        final var constructors = this.locator.determineConstructors(enumerationType);
        assertThat(constructors).as("constructors").hasSize(5);

        // @Deprecated
        // public Enumeration()
        assertThat(constructors).anySatisfy(constructor -> {
            assertThat(constructor.parameters()).isEmpty();
            assertThat(constructor.deprecated()).isTrue();
        });

        // public Enumeration(EnumFactory<T> theEnumFactory)
        assertThat(constructors).anySatisfy(constructor -> {
            final var parameters = constructor.parameters();
            assertThat(parameters).hasSize(1);
            assertThat(parameters.get(0)).as("constructor parameter 1").satisfies(parameter -> {
                assertThat(parameter.name()).isEqualTo("theEnumFactory");
                assertThat(parameter.type()).isEqualTo(factoryType);
            });
            assertThat(constructor.deprecated()).isFalse();
        });

        // public Enumeration(EnumFactory<T> theEnumFactory, String theValue)
        assertThat(constructors).anySatisfy(constructor -> {
            final var parameters = constructor.parameters();
            assertThat(parameters).hasSize(2);
            assertThat(parameters.get(0)).as("constructor parameter 1").satisfies(parameter -> {
                assertThat(parameter.name()).isEqualTo("theEnumFactory");
                assertThat(parameter.type()).isEqualTo(factoryType);
            });
            assertThat(parameters.get(1)).as("constructor parameter 2").satisfies(parameter -> {
                assertThat(parameter.name()).isEqualTo("theValue");
                assertThat(parameter.type()).isEqualTo(ClassName.get(String.class));
            });
            assertThat(constructor.deprecated()).isFalse();
        });

        // public Enumeration(EnumFactory<T> theEnumFactory, T theValue)
        assertThat(constructors).anySatisfy(constructor -> {
            final var parameters = constructor.parameters();
            assertThat(parameters).hasSize(2);
            assertThat(parameters.get(0)).as("constructor parameter 1").satisfies(parameter -> {
                assertThat(parameter.name()).isEqualTo("theEnumFactory");
                assertThat(parameter.type()).isEqualTo(factoryType);
            });
            assertThat(parameters.get(1)).as("constructor parameter 2").satisfies(parameter -> {
                assertThat(parameter.name()).isEqualTo("theValue");
                assertThat(parameter.type()).isEqualTo(enumType);
            });
            assertThat(constructor.deprecated()).isFalse();
        });

        // public Enumeration(EnumFactory<T> theEnumFactory, T theValue, Element source)
        assertThat(constructors).anySatisfy(constructor -> {
            final var parameters = constructor.parameters();
            assertThat(parameters).hasSize(3);
            assertThat(parameters.get(0)).as("constructor parameter 1").satisfies(parameter -> {
                assertThat(parameter.name()).isEqualTo("theEnumFactory");
                assertThat(parameter.type()).isEqualTo(factoryType);
            });
            assertThat(parameters.get(1)).as("constructor parameter 2").satisfies(parameter -> {
                assertThat(parameter.name()).isEqualTo("theValue");
                assertThat(parameter.type()).isEqualTo(enumType);
            });
            assertThat(parameters.get(2)).as("constructor parameter 3").satisfies(parameter -> {
                assertThat(parameter.name()).isEqualTo("source");
                assertThat(parameter.type()).isEqualTo(ClassName.get(Element.class));
            });
            assertThat(constructor.deprecated()).isFalse();
        });
    }

    @Test
    void test_DetermineConstructors_PatientContactComponent() {
        // this actually tests functionality in the base class, but since it involves a R4 target type, it is contained
        // in this test

        final var sourceType = ClassName.get(Patient.ContactComponent.class);
        final var constructors = this.locator.determineConstructors(sourceType);
        assertThat(constructors).as("constructors").hasSize(1);

        // public ContactComponent()
        assertThat(constructors).anySatisfy(constructor -> {
            assertThat(constructor.parameters()).isEmpty();
            assertThat(constructor.deprecated()).isFalse();
        });
    }
}
