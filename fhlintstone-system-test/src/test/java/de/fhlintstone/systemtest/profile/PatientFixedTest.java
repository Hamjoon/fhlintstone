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
package de.fhlintstone.systemtest.profile;

import static org.assertj.core.api.Assertions.assertThat;

import ca.uhn.fhir.model.api.annotation.Child;
import de.fhlintstone.systemtest.AttributeIndependentDomainResourceTester;
import de.fhlintstone.systemtest.MultipleComplexDomainResourceAttributeTester;
import java.util.List;
import lombok.extern.slf4j.XSlf4j;
import org.hl7.fhir.r4.model.Address.AddressType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@XSlf4j
@Tag("SystemTest")
class PatientFixedTest {

    @Test
    void testAttributeIndependent() {
        AttributeIndependentDomainResourceTester.<PatientFixed>builder()
                .withDomainResourceSupplier(PatientFixed::new)
                .withFhirType("PatientFixed")
                .build()
                .runTests();
    }

    @Test
    void testExtension() {
        MultipleComplexDomainResourceAttributeTester.<PatientFixed, ExtensionWithFixedValue>builder()
                .withAttributeName("fixedExt")
                .withAttributeTypeCode("Extension")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(Child.MAX_UNLIMITED)
                .withIsExtension(true)
                .withDomainResourceSupplier(PatientFixed::new)
                .withAttributeSupplier(ExtensionWithFixedValue::new)
                .withAttributeRedSupplier(
                        () -> new ExtensionWithFixedValue().setStringField(List.of(new StringType("red"))))
                .withAttributeBlueSupplier(
                        () -> new ExtensionWithFixedValue().setStringField(List.of(new StringType("blue"))))
                .withAddInitialMethod(PatientFixed::addFixedExt)
                .withAddWithValueMethod(PatientFixed::addFixedExt)
                .withGetMethod(PatientFixed::getFixedExt)
                .withGetFirstRepMethod(PatientFixed::getFixedExtFirstRep)
                .withHasMethod(PatientFixed::hasFixedExt)
                .withSetMethod(PatientFixed::setFixedExt)
                .build()
                .runTests();
    }

    @Test
    void testModifierExtension() {
        MultipleComplexDomainResourceAttributeTester.<PatientFixed, ModifierExtensionWithFixedValue>builder()
                .withAttributeName("modifierFixedExt")
                .withAttributeTypeCode("Extension")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(Child.MAX_UNLIMITED)
                .withIsExtension(true)
                .withIsModifierExtension(true)
                .withDomainResourceSupplier(PatientFixed::new)
                .withAttributeSupplier(ModifierExtensionWithFixedValue::new)
                .withAttributeRedSupplier(
                        () -> new ModifierExtensionWithFixedValue().setStringField(List.of(new StringType("red"))))
                .withAttributeBlueSupplier(
                        () -> new ModifierExtensionWithFixedValue().setStringField(List.of(new StringType("blue"))))
                .withAddInitialMethod(PatientFixed::addModifierFixedExt)
                .withAddWithValueMethod(PatientFixed::addModifierFixedExt)
                .withGetMethod(PatientFixed::getModifierFixedExt)
                .withGetFirstRepMethod(PatientFixed::getModifierFixedExtFirstRep)
                .withHasMethod(PatientFixed::hasModifierFixedExt)
                .withSetMethod(PatientFixed::setModifierFixedExt)
                .build()
                .runTests();
    }

    @Test
    void testFixedValues() {
        final var patient = PatientFixed.create();
        // * language = #en-NZ (exactly)
        assertThat(patient.getLanguage()).isEqualTo("en-NZ");
        // * active = true (exactly)
        assertThat(patient.getActive()).isTrue();
        // * multipleBirth[x] only integer
        assertThat(patient.getMultipleBirth()).isInstanceOf(IntegerType.class);
        // * multipleBirth[x] = 0 (exactly)
        assertThat(patient.getMultipleBirthIntegerType().getValue()).isEqualTo(0);
        // * maritalStatus.coding = http://terminology.hl7.org/CodeSystem/v3-MaritalStatus#UNK "not recorded"
        assertThat(patient.getMaritalStatus().getCoding()).singleElement().satisfies(coding -> {
            assertThat(coding.getSystem()).isEqualTo("http://terminology.hl7.org/CodeSystem/v3-MaritalStatus");
            assertThat(coding.getCode()).isEqualTo("UNK");
            assertThat(coding.getDisplay()).isEqualTo("not recorded");
        });
        // * maritalStatus.text = "not recorded"
        assertThat(patient.getMaritalStatus().getText()).isEqualTo("not recorded");
        assertThat(patient.getAddress()).singleElement().satisfies(address -> {
            // * address.type = http://hl7.org/fhir/address-type#postal "postal"
            assertThat(address.getType()).isEqualTo(AddressType.POSTAL);

            assertThat(address.getLine()).singleElement().satisfies(line -> {
                // * address.line = "FooBar 42" (exactly)
                assertThat(line.getValue()).isEqualTo("FooBar 42");
            });
        });
    }
}
