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
import lombok.extern.slf4j.XSlf4j;

/**
 * This class demonstrates how to use the generated types to parse a FHIR
 * resource.
 *
 * @see <a href=
 *      "https://hapifhir.io/hapi-fhir/docs/model/custom_structures.html">HAPI
 *      documentation</a>
 */
@XSlf4j
public class ParserDemo {

    private ParserDemo() {
        // do not instantiate
    }

    /**
     * Executes the demonstration (main entry point).
     */
    public static void run() {

        final var context = FhirContext.forR4();
        context.registerCustomType(ColorExtension.class);
        context.registerCustomType(SpecializedPatient.class);

        final var sampleResource = ResourceLoader.readResource("Patient-3ca1884d-d3f0-495d-8ac6-87c71f8fff7e.json");
        if (sampleResource.isPresent()) {
            final var patient = context.newJsonParser().parseResource(SpecializedPatient.class, sampleResource.get());

            logger.info(
                    "Resource is a SpecializedPatient with ID {} named {}",
                    patient.getId(),
                    patient.getNameFirstRep().getText());
            logger.info(
                    "The assigned phonetic letters are {}",
                    patient.getPhonetic().stream().map(l -> l.getValue()).toList());
            logger.info("The color preference data is:");
            final var color = patient.getColor();
            if (color.hasBasicColor()) {
                logger.info(
                        "  Basic color: {} ({})",
                        color.getBasicColor().getCode(),
                        color.getBasicColor().getDisplay());
            }
            if (color.hasFullColor()) {
                logger.info(
                        "  Full color: {} ({})",
                        color.getFullColor().getCode(),
                        color.getFullColor().getDisplay());
            }
            if (color.hasColorAbsentCoding()) {
                logger.info(
                        "  Color is absent because: {} ({}).",
                        color.getColorAbsentCoding().getCode(),
                        color.getColorAbsentCoding().getDisplay());
            } else if (color.hasColorAbsentBooleanType()
                    && color.getColorAbsentBooleanType().booleanValue()) {
                logger.info("  Color is absent without a reason being specified");
            }
            if (color.hasValidity()) {
                final var validity = color.getValidity();
                logger.info("  Data is valid from {} to {}.", validity.getStart(), validity.getEnd());
            }
        }
    }
}
