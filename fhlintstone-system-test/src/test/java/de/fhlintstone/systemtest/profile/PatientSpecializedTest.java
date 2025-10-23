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
import ca.uhn.fhir.model.api.TemporalPrecisionEnum;
import ca.uhn.fhir.model.api.annotation.Child;
import de.fhlintstone.systemtest.AttributeIndependentDomainResourceTester;
import de.fhlintstone.systemtest.MultipleComplexDomainResourceAttributeTester;
import de.fhlintstone.systemtest.SingleComplexDomainResourceAttributeTester;
import de.fhlintstone.systemtest.TestUtilities;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import lombok.extern.slf4j.XSlf4j;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.HumanName.NameUse;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.Period;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONCompare;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.xmlunit.builder.DiffBuilder;
import org.xmlunit.builder.Input;

@XSlf4j
@Tag("SystemTest")
class PatientSpecializedTest {

    @Test
    void testAttributeIndependent() {
        AttributeIndependentDomainResourceTester.<PatientSpecialized>builder()
                .withDomainResourceSupplier(PatientSpecialized::new)
                .withFhirType("PatientSpecialized")
                .build()
                .runTests();
    }

    @Test
    void testLevelOneExt() {
        // * extension contains ExtensionSpecializedPatientLevelOne named levelOneExt 0..1
        SingleComplexDomainResourceAttributeTester.<PatientSpecialized, ExtensionLevelOne>builder()
                .withAttributeName("levelOneExt")
                .withAttributeTypeCode("Extension")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(1)
                .withIsExtension(true)
                .withDomainResourceSupplier(PatientSpecialized::new)
                .withAttributeSupplier(ExtensionLevelOne::new)
                .withAttributeRedSupplier(() -> new ExtensionLevelOne().setStringField("red"))
                .withAttributeBlueSupplier(() -> new ExtensionLevelOne().setStringField("blue"))
                .withGetMethod(PatientSpecialized::getLevelOneExt)
                .withHasMethod(PatientSpecialized::hasLevelOneExt)
                .withSetMethod(PatientSpecialized::setLevelOneExt)
                .build()
                .runTests();
    }

    @Test
    void testChoiceExt() {
        // * extension contains ExtensionWithChoiceField named choiceExt 0..*
        MultipleComplexDomainResourceAttributeTester.<PatientSpecialized, ExtensionWithChoiceField>builder()
                .withAttributeName("choiceExt")
                .withAttributeTypeCode("Extension")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(Child.MAX_UNLIMITED)
                .withIsExtension(true)
                .withDomainResourceSupplier(PatientSpecialized::new)
                .withAttributeSupplier(ExtensionWithChoiceField::new)
                .withAttributeRedSupplier(() -> new ExtensionWithChoiceField().setData(new StringType("red")))
                .withAttributeBlueSupplier(() -> new ExtensionWithChoiceField().setData(new StringType("blue")))
                .withAddInitialMethod(PatientSpecialized::addChoiceExt)
                .withAddWithValueMethod(PatientSpecialized::addChoiceExt)
                .withGetMethod(PatientSpecialized::getChoiceExt)
                .withGetFirstRepMethod(PatientSpecialized::getChoiceExtFirstRep)
                .withHasMethod(PatientSpecialized::hasChoiceExt)
                .withSetMethod(PatientSpecialized::setChoiceExt)
                .build()
                .runTests();
    }

    @Test
    void testParseFromJSON() {
        final var context = FhirContext.forR4();
        context.registerCustomType(ExtendedAddress.class);
        context.registerCustomType(ExtensionLevelOne.class);
        context.registerCustomType(ExtensionLevelTwo.class);
        context.registerCustomType(ExtensionLevelThree.class);
        context.registerCustomType(PatientSpecialized.class);
        // TODO #161 support profiles of anonymous nested types
        // context.registerCustomType(PatientSpecialized.ExtendedName.class);
        // TODO #162 support using generated nested classes in the parsing process
        context.registerCustomType(PatientSpecialized.ExtendedContact.class);

        final var sampleResourceContents = TestUtilities.readResource("Patient-SamplePatientSpecialized01.json");
        final var patient = context.newJsonParser().parseResource(PatientSpecialized.class, sampleResourceContents);

        checkParsedPatient(patient);
    }

    @Test
    void testParseFromXML() {
        final var context = FhirContext.forR4();
        context.registerCustomType(ExtendedAddress.class);
        context.registerCustomType(ExtensionLevelOne.class);
        context.registerCustomType(ExtensionLevelTwo.class);
        context.registerCustomType(ExtensionLevelThree.class);
        context.registerCustomType(PatientSpecialized.class);
        // TODO #161 support profiles of anonymous nested types
        // context.registerCustomType(PatientSpecialized.ExtendedName.class);
        // TODO #162 support using generated nested classes in the parsing process
        context.registerCustomType(PatientSpecialized.ExtendedContact.class);

        final var sampleResourceContents = TestUtilities.readResource("Patient-SamplePatientSpecialized01.xml");
        final var patient = context.newXmlParser().parseResource(PatientSpecialized.class, sampleResourceContents);

        checkParsedPatient(patient);
    }

    private void checkParsedPatient(final PatientSpecialized patient) {

        // * active = true
        assertThat(patient.getActive()).isTrue();

        // * name[+]
        assertThat(patient.getName()).singleElement().isInstanceOfSatisfying(HumanName.class, name -> {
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
        });

        // * address[+]
        assertThat(patient.getAddress())
                .singleElement()
                // TODO #162 we have to work with the default type for the time being
                //                 .isInstanceOfSatisfying(ExtendedAddress.class, address -> {
                .isInstanceOfSatisfying(Address.class, address -> {
                    assertThat(address.getLine())
                            .singleElement()
                            // TODO #162 we have to work with the default type for the time being
                            // .isInstanceOfSatisfying(ExtendedAddress.ExtendedLine.class, line -> {
                            .isInstanceOfSatisfying(StringType.class, line -> {
                                //   * line[+] = "Sample Street 42a"
                                assertThat(line.getValue()).isEqualTo("Sample Street 42a");
                                // TODO #162 we have to work with the default type for the time being
                                //     * extension[streetName].valueString  = "Sample Street"
                                // assertThat(line.getStreetName()).isEqualTo("Sample Street");
                                // TODO #162 we have to work with the default type for the time being
                                //     * extension[houseNumber].valueString = "42a"
                                // assertThat(line.getHouseNumber()).isEqualTo("42a");
                                // TODO #162 we have to work with the default type for the time being
                                //     * extension[houseNumber2].valueString = "44"
                                // assertThat(line.getHouseNumber2()).isEqualTo("44");
                            });
                    //   * city = "Smalltown"
                    assertThat(address.getCity()).isEqualTo("Smalltown");
                    //   * postalCode = "12345"
                    assertThat(address.getPostalCode()).isEqualTo("12345");
                    //   * country = "NZ"
                    assertThat(address.getCountry()).isEqualTo("NZ");
                });

        // * extension[integersExt][+].valueInteger = 42
        assertThat(patient.getIntegersExt()).singleElement().satisfies(integerExt -> assertThat(integerExt.getValue())
                .isEqualTo(42));

        // * extension[booleanExt].valueBoolean = true
        assertThat(patient.getBooleanExt()).isTrue();

        // * extension[levelOneExt]
        assertThat(patient.getLevelOneExt()).satisfies(levelOneExt -> {
            //   * extension[stringField].valueString = "Level One String"
            assertThat(levelOneExt.getStringField()).isEqualTo("Level One String");
            //   * extension[levelTwo][+] (2x)
            final var levelTwoExtensions =
                    assertThat(levelOneExt.getLevelTwo()).hasSize(2).actual();
            //   * extension[levelTwo][+] (1st entry)
            assertThat(levelTwoExtensions.get(0)).satisfies(levelTwo -> {
                //     * extension[stringField].valueString = "Level Two A String"
                assertThat(levelTwo.getStringField()).isEqualTo("Level Two A String");

                //     * extension[levelThree][+] (2x)
                final var levelThreeExtensions =
                        assertThat(levelTwo.getLevelThree()).hasSize(2).actual();
                //     * extension[levelThree][+] (1st entry)
                assertThat(levelThreeExtensions.get(0)).satisfies(levelThree -> {
                    //       * extension[stringField].valueString = "Level Three A1 String"
                    assertThat(levelThree.getStringField()).isEqualTo("Level Three A1 String");
                });
                //     * extension[levelThree][+] (2nd entry)
                assertThat(levelThreeExtensions.get(1)).satisfies(levelThree -> {
                    //       * extension[stringField].valueString = "Level Three A1 String"
                    assertThat(levelThree.getStringField()).isEqualTo("Level Three A2 String");
                });
            });
            //   * extension[levelTwo][+] (2nd entry)
            assertThat(levelTwoExtensions.get(1)).satisfies(levelTwo -> {
                //     * extension[stringField].valueString = "Level Two B String"
                assertThat(levelTwo.getStringField()).isEqualTo("Level Two B String");

                //     * extension[levelThree][+] (2x)
                final var levelThreeExtensions =
                        assertThat(levelTwo.getLevelThree()).hasSize(2).actual();
                //     * extension[levelThree][+] (1st entry)
                assertThat(levelThreeExtensions.get(0)).satisfies(levelThree -> {
                    //       * extension[stringField].valueString = "Level Three A1 String"
                    assertThat(levelThree.getStringField()).isEqualTo("Level Three B1 String");
                });
                //     * extension[levelThree][+] (2nd entry)
                assertThat(levelThreeExtensions.get(1)).satisfies(levelThree -> {
                    //       * extension[stringField].valueString = "Level Three A1 String"
                    assertThat(levelThree.getStringField()).isEqualTo("Level Three B2 String");
                });
            });
        });

        // * extension[choiceExt][+] (3x)
        final var choiceExtensions =
                assertThat(patient.getChoiceExt()).hasSize(3).actual();

        // * extension[choiceExt][+] (1st entry)
        assertThat(choiceExtensions.get(0)).satisfies(stringEntry -> {
            //   * extension[data].valueString = "some string"
            assertThat(stringEntry.getDataStringType())
                    .satisfies(value -> assertThat(value.getValue()).isEqualTo("some string"));
            //   * extension[validity].valuePeriod
            assertThat(stringEntry.getValidity()).satisfies(validity -> {
                //     * start = "2020-01-01"
                assertThat(validity.getStart()).isEqualTo(TestUtilities.getDate(2020, 1, 1));
                //     * end   = "2020-12-31"
                assertThat(validity.getEnd()).isEqualTo(TestUtilities.getDate(2020, 12, 31));
            });
        });
        // * extension[choiceExt][+] (2nd entry)
        assertThat(choiceExtensions.get(1)).satisfies(dateTimeEntry -> {
            //   * extension[data].valueDateTime = "1980-02-03T05:06:07+08:00"
            assertThat(dateTimeEntry.getDataDateTimeType()).satisfies(value -> assertThat(value.getValue())
                    .isEqualTo(Date.from(
                            Instant.from(DateTimeFormatter.ISO_DATE_TIME.parse("1980-02-03T05:06:07+01:00")))));
            //   * extension[validity].valuePeriod
            assertThat(dateTimeEntry.getValidity()).satisfies(validity -> {
                //     * start = "2021-01-01"
                assertThat(validity.getStart()).isEqualTo(TestUtilities.getDate(2021, 1, 1));
                //     * end   = "2021-12-31"
                assertThat(validity.getEnd()).isEqualTo(TestUtilities.getDate(2021, 12, 31));
            });
        });
        // * extension[choiceExt][+] (3rd entry)
        assertThat(choiceExtensions.get(2)).satisfies(booleanEntry -> {
            //   * extension[data].valueBoolean = true
            assertThat(booleanEntry.getDataBooleanType())
                    .satisfies(value -> assertThat(value.getValue()).isTrue());
            //   * extension[validity].valuePeriod
            assertThat(booleanEntry.getValidity()).satisfies(validity -> {
                //     * start = "2022-01-01"
                assertThat(validity.getStart()).isEqualTo(TestUtilities.getDate(2022, 1, 1));
                //     * end   = "2022-12-31"
                assertThat(validity.getEnd()).isEqualTo(TestUtilities.getDate(2022, 12, 31));
            });
        });
    }

    @Test
    void testRenderToJSON() {
        final var context = FhirContext.forR4();
        final var expectedPatient = TestUtilities.readResource("Patient-SamplePatientSpecialized01.json");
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
        final var expectedPatient = TestUtilities.readResource("Patient-SamplePatientSpecialized01.xml");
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

    private PatientSpecialized preparePatientForRendering() {
        final var patient = new PatientSpecialized();
        patient.setId("SamplePatientSpecialized01");

        // * active = true
        patient.setActive(true);
        // * name[+]
        //   * use = #official "Official"
        //   * text = "John Doe"
        //   * family = "Doe"
        //   * given = "John"
        final var name = new HumanName();
        name.setUse(NameUse.OFFICIAL).setText("John Doe").setFamily("Doe").setGiven(List.of(new StringType("John")));
        patient.addName(name);

        // * address[+]
        final var address = new ExtendedAddress();
        patient.addAddress(address);

        //   * line[+] = "Sample Street 42a"
        //     * extension[streetName].valueString  = "Sample Street"
        //     * extension[houseNumber].valueString = "42a"
        final var line = new ExtendedAddress.ExtendedLine();
        line.setValue("Sample Street 42a");
        line.setStreetName("Sample Street");
        line.setHouseNumber("42a");
        line.setHouseNumber2("44");
        address.getLine().add(line);

        //   * city = "Smalltown"
        address.setCity("Smalltown");

        //   * postalCode = "12345"
        address.setPostalCode("12345");

        //   * country = "NZ"
        address.setCountry("NZ");

        // * extension[integersExt][+].valueInteger = 42
        patient.setIntegersExt(List.of(new IntegerType(42)));

        // * extension[booleanExt].valueBoolean = true
        patient.setBooleanExt(true);

        // * extension[levelOneExt]
        final var levelOneExt = new ExtensionLevelOne();
        patient.setLevelOneExt(levelOneExt);

        //   * extension[stringField].valueString = "Level One String"
        levelOneExt.setStringField("Level One String");

        //   * extension[levelTwo][+]
        final var levelTwoExtA = new ExtensionLevelTwo();
        levelOneExt.addLevelTwo(levelTwoExtA);

        //     * extension[stringField].valueString = "Level Two A String"
        levelTwoExtA.setStringField("Level Two A String");

        //     * extension[levelThree][+]
        //       * extension[stringField].valueString = "Level Three A1 String"
        levelTwoExtA.addLevelThree().setStringField("Level Three A1 String");

        //     * extension[levelThree][+]
        //       * extension[stringField].valueString = "Level Three A2 String"
        levelTwoExtA.addLevelThree().setStringField("Level Three A2 String");

        //   * extension[levelTwo][+]
        final var levelTwoExtB = new ExtensionLevelTwo();
        levelOneExt.addLevelTwo(levelTwoExtB);

        //     * extension[stringField].valueString = "Level Two B String"
        levelTwoExtB.setStringField("Level Two B String");

        //     * extension[levelThree][+]
        //       * extension[stringField].valueString = "Level Three B1 String"
        levelTwoExtB.addLevelThree().setStringField("Level Three B1 String");

        //     * extension[levelThree][+]
        //       * extension[stringField].valueString = "Level Three B2 String"
        levelTwoExtB.addLevelThree().setStringField("Level Three B2 String");

        // * extension[choiceExt][+]
        final var choiceExtA = patient.addChoiceExt();

        //   * extension[data].valueString = "some string"
        choiceExtA.setData(new StringType("some string"));

        //   * extension[validity].valuePeriod
        //     * start = "2020-01-01"
        //     * end   = "2020-12-31"
        choiceExtA.setValidity(new Period()
                .setStart(TestUtilities.getDate(2020, 1, 1), TemporalPrecisionEnum.DAY)
                .setEnd(TestUtilities.getDate(2020, 12, 31), TemporalPrecisionEnum.DAY));

        // * extension[choiceExt][+]
        final var choiceExtB = patient.addChoiceExt();

        //   * extension[data].valueDateTime = "1980-02-03T05:06:07+08:00"
        choiceExtB.setData(new DateTimeType(
                Date.from(Instant.from(DateTimeFormatter.ISO_DATE_TIME.parse("1980-02-03T05:06:07+01:00")))));

        //   * extension[validity].valuePeriod
        //     * start = "2021-01-01"
        //     * end   = "2021-12-31"
        choiceExtB.setValidity(new Period()
                .setStart(TestUtilities.getDate(2021, 1, 1), TemporalPrecisionEnum.DAY)
                .setEnd(TestUtilities.getDate(2021, 12, 31), TemporalPrecisionEnum.DAY));

        // * extension[choiceExt][+]
        final var choiceExtC = patient.addChoiceExt();

        //   * extension[data].valueBoolean = true
        choiceExtC.setData(new BooleanType(true));

        //   * extension[validity].valuePeriod
        //     * start = "2022-01-01"
        //     * end   = "2022-12-31"
        choiceExtC.setValidity(new Period()
                .setStart(TestUtilities.getDate(2022, 1, 1), TemporalPrecisionEnum.DAY)
                .setEnd(TestUtilities.getDate(2022, 12, 31), TemporalPrecisionEnum.DAY));

        return patient;
    }
}
