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
package org.fhlintstone.demo;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.model.api.TemporalPrecisionEnum;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.diff.JsonDiff;
import com.ibm.icu.util.Calendar;
import java.util.Date;
import java.util.List;
import lombok.extern.slf4j.XSlf4j;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.HumanName.NameUse;
import org.hl7.fhir.r4.model.Identifier.IdentifierUse;
import org.hl7.fhir.r4.model.StringType;

/**
 * This class demonstrates how to use the generated types to render a FHIR resource into JSON format.
 * @see <a href="https://hapifhir.io/hapi-fhir/docs/model/custom_structures.html">HAPI documentation</a>
 */
@SuppressWarnings("java:S106") // This class uses System.out for demonstration purposes.
@XSlf4j
public class RenderDemo {

    private RenderDemo() {
        // do not instantiate
    }

    /**
     * Executes the demonstration (main entry point).
     */
    public static void run() {

        final var context = FhirContext.forR4();
        context.registerCustomType(ColorExtension.class);
        context.registerCustomType(SpecializedPatient.class);

        final var patient = buildPatient();

        final var renderedXML = context.newXmlParser().setPrettyPrint(true).encodeResourceToString(patient);
        logger.info("SpecializedPatient rendered as XML:\n{}", renderedXML);

        final var renderedJSON = context.newJsonParser().setPrettyPrint(true).encodeResourceToString(patient);
        logger.info("SpecializedPatient rendered as JSON:\n{}", renderedJSON);

        final var sampleResource = ResourceLoader.readResource("Patient-3ca1884d-d3f0-495d-8ac6-87c71f8fff7e.json");
        if (sampleResource.isPresent()) {
            showJsonDifferences(sampleResource.get(), renderedJSON);
        }
    }

    /**
     * Uses the generated classes to assemble a SpecializedPatient.
     *
     * @return the generated patient
     */
    private static SpecializedPatient buildPatient() {

        // NOTE: The following code demonstrates what is currently possible using the
        // generated classes. Some of the code is considerably less developer-friendly
        // that it would ideally be - we're still working on that.

        final var patient = new SpecializedPatient();
        patient.setId("3ca1884d-d3f0-495d-8ac6-87c71f8fff7e");
        final var identifier = patient.addIdentifier();
        identifier.setUse(IdentifierUse.OFFICIAL);
        identifier.setSystem("http://fhir.de/sid/gkv/kvid-10");
        identifier.setValue("T024791905");

        patient.setActive(true);

        final var name = patient.addName();
        name.setUse(NameUse.OFFICIAL);
        name.setText("Diplo Docus");
        name.setFamily("Docus");
        name.setGiven(List.of(new StringType("Diplo")));

        final var phone = patient.addTelecom();
        phone.setValue("+491631737743"); // https://digitalcourage.de/frank-geht-ran

        patient.setBirthDate(getDate(1980, 7, 6));
        patient.getBirthDateElement().setPrecision(TemporalPrecisionEnum.DAY);
        patient.setDeceased(new BooleanType(false));

        final var address = patient.addAddress();
        final var addressLine1 = address.addLineElement();
        addressLine1.setValue("1 Stone Road");
        final var street = new Extension(
                "http://fhlintstone.org/StructureDefinition/AddressLineStreetExtension", new StringType("Stone Road"));
        addressLine1.addExtension(street);
        final var houseNumber = new Extension(
                "http://fhlintstone.org/StructureDefinition/AddressLineHouseNumberExtension", new StringType("1"));
        addressLine1.addExtension(houseNumber);
        address.addLine("Lower Cave");
        address.setCity("Lost Place");
        address.setPostalCode("973156");
        address.setCountry("Land Before Our Time");

        final var preferredCommunication = patient.addCommunication();
        preferredCommunication.setPreferred(true);
        preferredCommunication.setLanguage(
                new CodeableConcept(new Coding("urn:ietf:bcp:47", "en-NZ", "English (New Zealand)")));

        final var phonetic = patient.getPhoneticFirstRep();
        phonetic.setValue(PhoneticAlphabet.S.toString());

        final var color = patient.getColor();
        color.setBasicColor(BasicColors.LIME.toCoding());
        color.setFullColor(NamedColors.LIME_GREEN.toCoding());
        color.getColorAbsentBooleanType().setValue(false);
        color.getValidity().setStart(getDate(1979, 1, 1), TemporalPrecisionEnum.DAY);
        color.getValidity().setEnd(getDate(2034, 12, 31), TemporalPrecisionEnum.DAY);
        return patient;
    }

    /**
     * Display the differences between two JSON structures.
     */
    private static void showJsonDifferences(final String originalResource, final String targetResource) {
        try {
            final var objectMapper = new ObjectMapper();
            final var sampleData = objectMapper.readTree(originalResource);
            final var outputData = objectMapper.readTree(targetResource);
            final var patch = JsonDiff.asJson(sampleData, outputData);
            logger.info(
                    "Comparison between SpecializedPatient rendered by Fhlintstone/HAPI and modeled via FSH/sushi:\n{}",
                    patch.toPrettyString());
        } catch (final JsonProcessingException e) {
            logger.error("Unable to compare JSON structures", e);
        }
    }

    /**
     * Utility method to generate a "legacy" {@link Date} (still used by the HAPI
     * structures),
     */
    private static Date getDate(final int year, final int month, final int day) {
        final var date = Calendar.getInstance();
        date.set(year, month, day, 0, 0, 0);
        return date.getTime();
    }
}
