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
import static org.junit.jupiter.api.Assertions.fail;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.model.api.annotation.Child;
import de.fhlintstone.systemtest.AttributeIndependentDomainResourceTester;
import de.fhlintstone.systemtest.AttributeIndependentElementTester;
import de.fhlintstone.systemtest.MultiplePrimitiveDomainResourceAttributeTester;
import de.fhlintstone.systemtest.SinglePrimitiveDomainResourceAttributeTester;
import de.fhlintstone.systemtest.SinglePrimitiveElementAttributeTester;
import de.fhlintstone.systemtest.TestUtilities;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import lombok.extern.slf4j.XSlf4j;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.Enumerations.AdministrativeGender;
import org.hl7.fhir.r4.model.Enumerations.AdministrativeGenderEnumFactory;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.HumanName.NameUse;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONCompare;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.xmlunit.builder.DiffBuilder;
import org.xmlunit.builder.Input;

@XSlf4j
@Tag("SystemTest")
class PatientGeneralTest {

    @Test
    void testAttributeIndependent() {
        AttributeIndependentDomainResourceTester.<PatientGeneral>builder()
                .withDomainResourceSupplier(PatientGeneral::new)
                .withFhirType("PatientGeneral")
                .build()
                .runTests();
        // TODO #161 support profiles of anonymous nested types
        //        AttributeIndependentElementTester.<PatientGeneral.ExtendedName>builder()
        //                .withElementSupplier(PatientGeneral.ExtendedName::new)
        //                .build()
        //                .runTests();
        AttributeIndependentElementTester.<PatientGeneral.ExtendedContact>builder()
                .withElementSupplier(PatientGeneral.ExtendedContact::new)
                .build()
                .runTests();
        AttributeIndependentElementTester.<PatientGeneral.ExtendedGender>builder()
                .withElementSupplier(PatientGeneral.ExtendedGender::new)
                .withPrimitive(true)
                .build()
                .runTests();
        AttributeIndependentElementTester.<PatientGeneral.ExtendedManagingOrganization>builder()
                .withElementSupplier(PatientGeneral.ExtendedManagingOrganization::new)
                .build()
                .runTests();
    }

    @Test
    void testDateExt() {
        // * extension contains ExtensionPatientDate named dateExt 0..1
        SinglePrimitiveDomainResourceAttributeTester.<PatientGeneral, DateTimeType, Date>builder()
                .withAttributeName("dateExt")
                .withAttributeTypeCode("dateTime")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(1)
                .withIsExtension(true)
                .withDomainResourceSupplier(PatientGeneral::new)
                .withAttributeSupplier(DateTimeType::new)
                .withValueRed(TestUtilities.getDate(1989, 11, 9))
                .withValueBlue(TestUtilities.getDate(1990, 10, 3))
                .withGetMethod(PatientGeneral::getDateExt)
                .withHasMethod(PatientGeneral::hasDateExt)
                .withSetMethod(PatientGeneral::setDateExt)
                .withGetElementMethod(PatientGeneral::getDateExtElement)
                .withHasElementMethod(PatientGeneral::hasDateExtElement)
                .withSetElementMethod(PatientGeneral::setDateExtElement)
                .withAttributeGetMethod(DateTimeType::getValue)
                .withAttributeSetMethod(DateTimeType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testStringExt() {
        // * extension contains ExtensionPatientString named stringsExt  0..*
        MultiplePrimitiveDomainResourceAttributeTester.<PatientGeneral, StringType, String>builder()
                .withAttributeName("stringsExt")
                .withAttributeTypeCode("string")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(Child.MAX_UNLIMITED)
                .withIsExtension(true)
                .withDomainResourceSupplier(PatientGeneral::new)
                .withAttributeSupplier(StringType::new)
                .withValueRed("red")
                .withValueBlue("blue")
                .withAddInitialMethod(PatientGeneral::addStringsExt)
                .withAddWithValueMethod(PatientGeneral::addStringsExt)
                .withGetMethod(PatientGeneral::getStringsExt)
                .withGetFirstRepMethod(PatientGeneral::getStringsExtFirstRep)
                .withHasMethod(PatientGeneral::hasStringsExt)
                .withSetMethod(PatientGeneral::setStringsExt)
                .withAttributeGetMethod(StringType::getValue)
                .withAttributeSetMethod(StringType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testIntegerExt() {
        // * extension contains ExtensionPatientInteger named integersExt 1..*
        MultiplePrimitiveDomainResourceAttributeTester.<PatientGeneral, IntegerType, Integer>builder()
                .withAttributeName("integersExt")
                .withAttributeTypeCode("integer")
                .withAttributeMinCardinality(1)
                .withAttributeMaxCardinality(Child.MAX_UNLIMITED)
                .withIsExtension(true)
                .withDomainResourceSupplier(PatientGeneral::new)
                .withAttributeSupplier(IntegerType::new)
                .withValueRed(Integer.valueOf(1))
                .withValueBlue(Integer.valueOf(42))
                .withAddInitialMethod(PatientGeneral::addIntegersExt)
                .withAddWithValueMethod(PatientGeneral::addIntegersExt)
                .withGetMethod(PatientGeneral::getIntegersExt)
                .withGetFirstRepMethod(PatientGeneral::getIntegersExtFirstRep)
                .withHasMethod(PatientGeneral::hasIntegersExt)
                .withSetMethod(PatientGeneral::setIntegersExt)
                .withAttributeGetMethod(IntegerType::getValue)
                .withAttributeSetMethod(IntegerType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testBooleanExt() {
        // * extension contains ExtensionPatientBoolean named booleanExt 1..1
        SinglePrimitiveDomainResourceAttributeTester.<PatientGeneral, BooleanType, Boolean>builder()
                .withAttributeName("booleanExt")
                .withAttributeTypeCode("boolean")
                .withAttributeMinCardinality(1)
                .withAttributeMaxCardinality(1)
                .withIsExtension(true)
                .withDomainResourceSupplier(PatientGeneral::new)
                .withAttributeSupplier(BooleanType::new)
                .withValueRed(Boolean.TRUE)
                .withValueBlue(Boolean.FALSE)
                .withGetMethod(PatientGeneral::getBooleanExt)
                .withHasMethod(PatientGeneral::hasBooleanExt)
                .withSetMethod(PatientGeneral::setBooleanExt)
                .withGetElementMethod(PatientGeneral::getBooleanExtElement)
                .withHasElementMethod(PatientGeneral::hasBooleanExtElement)
                .withSetElementMethod(PatientGeneral::setBooleanExtElement)
                .withAttributeGetMethod(BooleanType::getValue)
                .withAttributeSetMethod(BooleanType::setValue)
                .build()
                .runTests();
    }

    @Test
    @Disabled("disabled until top-level classes for anonymous nested types are supported")
    void testNameStringExt() {
        // * name.extension contains ExtensionHumanNameString named stringExt 0..1
        // TODO #161 disabled until top-level classes for anonymous nested types are supported
        //		SinglePrimitiveElementAttributeTester.<PatientGeneral.ExtendedName, StringType, String>builder()
        //			.withAttributeName("stringExt")
        //			.withAttributeTypeCode("string")
        //			.withAttributeMinCardinality(0)
        //			.withAttributeMaxCardinality(1)
        //      .withIsExtension(true)
        //			.withElementSupplier(PatientGeneral.ExtendedName::new)
        //			.withAttributeSupplier(StringType::new)
        //			.withValueRed("red")
        //			.withValueBlue("blue")
        //			.withGetMethod(PatientGeneral.ExtendedName::getStringExt)
        //			.withHasMethod(PatientGeneral.ExtendedName::hasStringExt)
        //			.withSetMethod(PatientGeneral.ExtendedName::setStringExt)
        //			.withGetElementMethod(PatientGeneral.ExtendedName::getStringExtElement)
        //			.withHasElementMethod(PatientGeneral.ExtendedName::hasStringExtElement)
        //			.withSetElementMethod(PatientGeneral.ExtendedName::setStringExtElement)
        //			.withAttributeGetMethod(StringType::getValue)
        //			.withAttributeSetMethod(StringType::setValue)
        //			.build()
        //			.runTests();
    }

    @Test
    void testContactIntegerExt() {
        // * contact.extension contains ExtensionContactInteger named integerExt 0..1
        SinglePrimitiveElementAttributeTester.<PatientGeneral.ExtendedContact, IntegerType, Integer>builder()
                .withAttributeName("integerExt")
                .withAttributeTypeCode("integer")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(1)
                .withIsExtension(true)
                .withElementSupplier(PatientGeneral.ExtendedContact::new)
                .withAttributeSupplier(IntegerType::new)
                .withValueRed(Integer.valueOf(1))
                .withValueBlue(Integer.valueOf(42))
                .withGetMethod(PatientGeneral.ExtendedContact::getIntegerExt)
                .withHasMethod(PatientGeneral.ExtendedContact::hasIntegerExt)
                .withSetMethod(PatientGeneral.ExtendedContact::setIntegerExt)
                .withGetElementMethod(PatientGeneral.ExtendedContact::getIntegerExtElement)
                .withHasElementMethod(PatientGeneral.ExtendedContact::hasIntegerExtElement)
                .withSetElementMethod(PatientGeneral.ExtendedContact::setIntegerExtElement)
                .withAttributeGetMethod(IntegerType::getValue)
                .withAttributeSetMethod(IntegerType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testManagingOrganizationIntegerExt() {
        // * managingOrganization.extension contains ExtensionManagingOrganization named integerExt 0..1
        SinglePrimitiveElementAttributeTester
                .<PatientGeneral.ExtendedManagingOrganization, IntegerType, Integer>builder()
                .withAttributeName("integerExt")
                .withAttributeTypeCode("integer")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(1)
                .withIsExtension(true)
                .withElementSupplier(PatientGeneral.ExtendedManagingOrganization::new)
                .withAttributeSupplier(IntegerType::new)
                .withValueRed(Integer.valueOf(1))
                .withValueBlue(Integer.valueOf(42))
                .withGetMethod(PatientGeneral.ExtendedManagingOrganization::getIntegerExt)
                .withHasMethod(PatientGeneral.ExtendedManagingOrganization::hasIntegerExt)
                .withSetMethod(PatientGeneral.ExtendedManagingOrganization::setIntegerExt)
                .withGetElementMethod(PatientGeneral.ExtendedManagingOrganization::getIntegerExtElement)
                .withHasElementMethod(PatientGeneral.ExtendedManagingOrganization::hasIntegerExtElement)
                .withSetElementMethod(PatientGeneral.ExtendedManagingOrganization::setIntegerExtElement)
                .withAttributeGetMethod(IntegerType::getValue)
                .withAttributeSetMethod(IntegerType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testParseFromJSON() {
        final var context = FhirContext.forR4();
        context.registerCustomType(PatientGeneral.class);
        // TODO #161 support profiles of anonymous nested types
        // context.registerCustomType(PatientGeneral.ExtendedName.class);
        // TODO #162 support using generated nested classes in the parsing process
        // context.registerCustomType(PatientGeneral.ExtendedGender.class);
        // context.registerCustomType(PatientGeneral.ExtendedContact.class);

        final var sampleResourceContents = TestUtilities.readResource("Patient-SamplePatientGeneral01.json");
        final var patient = context.newJsonParser().parseResource(PatientGeneral.class, sampleResourceContents);

        checkParsedPatient(patient);
    }

    @Test
    void testParseFromXML() {
        final var context = FhirContext.forR4();
        context.registerCustomType(PatientGeneral.class);
        // TODO #161 support profiles of anonymous nested types
        // context.registerCustomType(PatientGeneral.ExtendedName.class);
        // TODO #162 support using generated nested classes in the parsing process
        // context.registerCustomType(PatientGeneral.ExtendedGender.class);
        // context.registerCustomType(PatientGeneral.ExtendedContact.class);

        final var sampleResourceContents = TestUtilities.readResource("Patient-SamplePatientGeneral01.xml");
        final var patient = context.newXmlParser().parseResource(PatientGeneral.class, sampleResourceContents);

        checkParsedPatient(patient);
    }

    private void checkParsedPatient(final PatientGeneral patient) {
        // * active = true
        assertThat(patient.getActive()).isTrue();

        // * name[+]
        assertThat(patient.getName())
                .singleElement()
                // TODO #161 we have to work with HumanName for the time being
                // .isInstanceOfSatisfying(PatientGeneral.ExtendedName.class, name -> {
                .isInstanceOfSatisfying(HumanName.class, name -> {
                    //   * use = #official "Official"
                    assertThat(name.getUse()).isEqualTo(NameUse.OFFICIAL);
                    assertThat(name.getUse().getDisplay()).isEqualTo("Official");
                    //   * text = "John Doe"
                    assertThat(name.getText()).isEqualTo("John Doe");
                    //   * family = "Doe"
                    assertThat(name.getFamily()).isEqualTo("Doe");
                    //   * given = "John"
                    assertThat(name.getGiven()).singleElement().satisfies(givenName -> assertThat(givenName.getValue())
                            .isEqualTo("John"));
                    //   * extension[stringExt].valueString = "String on Name"
                    // TODO #161 we have to work with HumanName for the time being, so we do not have a generated
                    // attribute for the extension
                    // assertThat(name.getStringExt()).isEqualTo("String on Name");
                });

        // * gender = #male
        assertThat(patient.getGender()).isEqualTo(AdministrativeGender.MALE);

        //   * extension[genderExt].valueString = "GenderExtString"
        // TODO #162 we have to work with the default type for the time being
        // assertThat(patient.getGenderElement()).isInstanceOfSatisfying(PatientGeneral.ExtendedGender.class, gender ->
        // {
        //     assertThat(gender.hasGenderExt()).isTrue();
        //     assertThat(gender.getGenderExt()).isEqualTo("GenderExtString");
        // });

        // * contact[+]
        assertThat(patient.getContact())
                .singleElement()
                // TODO #162 we have to work with the default type for the time being
                // .isInstanceOfSatisfying(PatientGeneral.ExtendedContact.class, contact -> {
                .isInstanceOfSatisfying(Patient.ContactComponent.class, contact -> {
                    //   * relationship.coding = http://terminology.hl7.org/CodeSystem/v2-0131#C "Emergency Contact"
                    assertThat(contact.getRelationship()).singleElement().satisfies(relationship -> {
                        assertThat(relationship.getCoding()).singleElement().satisfies(coding -> {
                            assertThat(coding.getSystem()).isEqualTo("http://terminology.hl7.org/CodeSystem/v2-0131");
                            assertThat(coding.getCode()).isEqualTo("C");
                            assertThat(coding.getDisplay()).isEqualTo("Emergency Contact");
                        });
                    });
                    //   * name
                    assertThat(contact.getName()).satisfies(name -> {
                        //           * use = #official "Official"
                        assertThat(name.getUse()).isEqualTo(NameUse.OFFICIAL);
                        assertThat(name.getUse().getDisplay()).isEqualTo("Official");
                        //           * text = "Jane Doe"
                        assertThat(name.getText()).isEqualTo("Jane Doe");
                        //           * family = "Doe"
                        assertThat(name.getFamily()).isEqualTo("Doe");
                        //           * given = "Jane"
                        assertThat(name.getGiven()).singleElement().satisfies(givenName -> assertThat(
                                        givenName.getValue())
                                .isEqualTo("Jane"));
                    });
                    //   * extension[integerExt].valueInteger = 7
                    // TODO #162 we have to work with the default type for the time being
                    // assertThat(contact.getIntegerExt()).isEqualTo(7);
                });

        assertThat(patient.getDateExt())
                .isEqualTo(Date.from(Instant.from(DateTimeFormatter.ISO_DATE_TIME.parse("2024-01-02T03:04:05+06:00"))));

        // * extension[stringsExt][+].valueString = "String 1"
        // * extension[stringsExt][+].valueString = "String 2"
        // * extension[stringsExt][+].valueString = "String 3"
        assertThat(patient.getStringsExt())
                .usingRecursiveFieldByFieldElementComparator()
                .containsExactly(new StringType("String 1"), new StringType("String 2"), new StringType("String 3"));

        // * extension[integersExt][+].valueInteger = 1
        // * extension[integersExt][+].valueInteger = 2
        // * extension[integersExt][+].valueInteger = 42
        assertThat(patient.getIntegersExt())
                .usingRecursiveFieldByFieldElementComparator()
                .containsExactly(new IntegerType(1), new IntegerType(2), new IntegerType(42));

        // * extension[booleanExt].valueBoolean = true
        assertThat(patient.hasBooleanExt()).isTrue();
        assertThat(patient.getBooleanExt()).isTrue();

        // * managingOrganization
        assertThat(patient.getManagingOrganization())
                // TODO #162 we have to work with the default type for the time being
                // .isInstanceOfSatisfying(PatientGeneral.ExtendedManagingOrganization.class, orgReference -> {
                .isInstanceOfSatisfying(Reference.class, orgReference -> {
                    // TODO #162 check extension once parsing (see above) works
                    //   * extension[integerExt].valueInteger = 21

                    //   * reference = "urn:uid:8db0281e-c542-4895-af78-27cf0665030f"
                    assertThat(orgReference.getReference()).isEqualTo("urn:uid:8db0281e-c542-4895-af78-27cf0665030f");

                    //   * type = "Organization"
                    assertThat(orgReference.getType()).isEqualTo("Organization");

                    //   * display = "Some Organization"
                    assertThat(orgReference.getDisplay()).isEqualTo("Some Organization");
                });
    }

    @Test
    void testRenderToJSON() {
        final var context = FhirContext.forR4();
        final var expectedPatient = TestUtilities.readResource("Patient-SamplePatientGeneral01.json");
        final var patient = preparePatientForRendering();
        final var jsonParser = context.newJsonParser().setPrettyPrint(true);
        final var renderedPatient = jsonParser.encodeResourceToString(patient);
        final var compareResult =
                JSONCompare.compareJSON(expectedPatient, renderedPatient, JSONCompareMode.NON_EXTENSIBLE);
        if (compareResult.failed()) {
            logger.info("Expected:\n{}", expectedPatient);
            logger.info("Rendered:\n{}", renderedPatient);
            fail(compareResult.getMessage());
        }
    }

    @Test
    void testRenderToXML() {
        final var context = FhirContext.forR4();
        final var expectedPatient = TestUtilities.readResource("Patient-SamplePatientGeneral01.xml");
        final var patient = preparePatientForRendering();
        final var xmlParser = context.newXmlParser().setPrettyPrint(true);
        final var renderedPatient = xmlParser.encodeResourceToString(patient);
        final var diff = DiffBuilder.compare(Input.fromString(expectedPatient))
                .withTest(Input.fromString(renderedPatient))
                .ignoreWhitespace()
                .build();
        if (diff.hasDifferences()) {
            logger.info("Expected:\n{}", expectedPatient);
            logger.info("Rendered:\n{}", renderedPatient);
            fail(diff.toString());
        }
    }

    private PatientGeneral preparePatientForRendering() {
        final var patient = new PatientGeneral();
        patient.setId("SamplePatientGeneral01");

        // * active = true
        patient.setActive(true);

        // * name[+]
        //   * use = #official "Official"
        //   * text = "John Doe"
        //   * family = "Doe"
        //   * given = "John"
        //   * extension[stringExt].valueString = "String on Name"
        // TODO #161 disabled until top-level classes for anonymous nested types are supported
        // final var name = new PatientGeneral.ExtendedName();
        final var name = new HumanName();
        name.setUse(NameUse.OFFICIAL).setText("John Doe").setFamily("Doe").setGiven(List.of(new StringType("John")));
        // TODO #161 disabled until top-level classes for anonymous nested types are supported
        // name.setStringExt("String on Name");
        patient.addName(name);

        // * gender = #male
        //   * extension[genderExt].valueString = "GenderExtString"
        final var gender = new PatientGeneral.ExtendedGender(new AdministrativeGenderEnumFactory());
        gender.setValue(AdministrativeGender.MALE);
        gender.setGenderExt("GenderExtString");
        patient.setGenderElement(gender);

        // * contact[+]
        //   * relationship.coding = http://terminology.hl7.org/CodeSystem/v2-0131#C "Emergency Contact"
        //   * name
        //     * use = #official "Official"
        //     * text = "Jane Doe"
        //     * family = "Doe"
        //     * given = "Jane"
        //   * extension[integerExt].valueInteger = 7
        final var contact = new PatientGeneral.ExtendedContact();
        contact.addRelationship(new CodeableConcept(
                new Coding("http://terminology.hl7.org/CodeSystem/v2-0131", "C", "Emergency Contact")));
        contact.setName(new HumanName()
                .setUse(NameUse.OFFICIAL)
                .setText("Jane Doe")
                .setFamily("Doe")
                .setGiven(List.of(new StringType("Jane"))));
        contact.setIntegerExt(7);
        patient.addContact(contact);

        // * extension[dateExt].valueDateTime = "2024-01-02T03:04:05+06:00"
        patient.setDateExt(Date.from(Instant.from(DateTimeFormatter.ISO_DATE_TIME.parse("2024-01-02T03:04:05+06:00"))));
        patient.getDateExtElement().setTimeZone(TimeZone.getTimeZone("GMT+06:00"));

        // * extension[stringsExt][+].valueString = "String 1"
        // * extension[stringsExt][+].valueString = "String 2"
        // * extension[stringsExt][+].valueString = "String 3"
        patient.setStringsExt(
                List.of(new StringType("String 1"), new StringType("String 2"), new StringType("String 3")));

        // * extension[integersExt][+].valueInteger = 1
        // * extension[integersExt][+].valueInteger = 2
        // * extension[integersExt][+].valueInteger = 42
        patient.setIntegersExt(List.of(new IntegerType(1), new IntegerType(2), new IntegerType(42)));

        // * extension[booleanExt].valueBoolean = true
        patient.setBooleanExt(true);

        // * managingOrganization
        final var managingOrganization = new PatientGeneral.ExtendedManagingOrganization();
        patient.setManagingOrganization(managingOrganization);

        //   * extension[integerExt].valueInteger = 21
        managingOrganization.setIntegerExt(21);

        //   * reference = "urn:uid:8db0281e-c542-4895-af78-27cf0665030f"
        managingOrganization.setReference("urn:uid:8db0281e-c542-4895-af78-27cf0665030f");

        //   * type = "Organization"
        managingOrganization.setType("Organization");

        //   * display = "Some Organization"
        managingOrganization.setDisplay("Some Organization");

        return patient;
    }
}
