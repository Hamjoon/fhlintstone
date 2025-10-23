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

import de.fhlintstone.systemtest.AttributeIndependentElementTester;
import de.fhlintstone.systemtest.SinglePrimitiveElementAttributeTester;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("SystemTest")
class ExtendedAddressTest {

    @Test
    void testAttributeIndependent() {
        AttributeIndependentElementTester.<ExtendedAddress>builder()
                .withElementSupplier(ExtendedAddress::new)
                .withFhirType("ExtendedAddress")
                .build()
                .runTests();
        AttributeIndependentElementTester.<ExtendedAddress.ExtendedLine>builder()
                .withElementSupplier(ExtendedAddress.ExtendedLine::new)
                .withFhirType("string")
                .withPrimitive(true)
                .build()
                .runTests();
    }

    @Test
    void testStreetName() {
        // * extension contains $iso21090-ADXP-streetName named streetName 0..1
        SinglePrimitiveElementAttributeTester.<ExtendedAddress.ExtendedLine, StringType, String>builder()
                .withAttributeName("streetName")
                .withAttributeTypeCode("string")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(1)
                .withIsExtension(true)
                .withElementSupplier(ExtendedAddress.ExtendedLine::new)
                .withAttributeSupplier(StringType::new)
                .withValueRed("red")
                .withValueBlue("blue")
                .withGetMethod(ExtendedAddress.ExtendedLine::getStreetName)
                .withHasMethod(ExtendedAddress.ExtendedLine::hasStreetName)
                .withSetMethod(ExtendedAddress.ExtendedLine::setStreetName)
                .withGetElementMethod(ExtendedAddress.ExtendedLine::getStreetNameElement)
                .withHasElementMethod(ExtendedAddress.ExtendedLine::hasStreetNameElement)
                .withSetElementMethod(ExtendedAddress.ExtendedLine::setStreetNameElement)
                .withAttributeGetMethod(StringType::getValue)
                .withAttributeSetMethod(StringType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testHouseNumber() {
        // * extension contains $iso21090-ADXP-houseNumber named houseNumber 0..1
        SinglePrimitiveElementAttributeTester.<ExtendedAddress.ExtendedLine, StringType, String>builder()
                .withAttributeName("houseNumber")
                .withAttributeTypeCode("string")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(1)
                .withIsExtension(true)
                .withElementSupplier(ExtendedAddress.ExtendedLine::new)
                .withAttributeSupplier(StringType::new)
                .withValueRed("red")
                .withValueBlue("blue")
                .withGetMethod(ExtendedAddress.ExtendedLine::getHouseNumber)
                .withHasMethod(ExtendedAddress.ExtendedLine::hasHouseNumber)
                .withSetMethod(ExtendedAddress.ExtendedLine::setHouseNumber)
                .withGetElementMethod(ExtendedAddress.ExtendedLine::getHouseNumberElement)
                .withHasElementMethod(ExtendedAddress.ExtendedLine::hasHouseNumberElement)
                .withSetElementMethod(ExtendedAddress.ExtendedLine::setHouseNumberElement)
                .withAttributeGetMethod(StringType::getValue)
                .withAttributeSetMethod(StringType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testHouseNumber2() {
        // * extension contains $iso21090-ADXP-houseNumber named houseNumber2 0..1
        SinglePrimitiveElementAttributeTester.<ExtendedAddress.ExtendedLine, StringType, String>builder()
                .withAttributeName("houseNumber2")
                .withAttributeTypeCode("string")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(1)
                .withIsExtension(true)
                .withElementSupplier(ExtendedAddress.ExtendedLine::new)
                .withAttributeSupplier(StringType::new)
                .withValueRed("red")
                .withValueBlue("blue")
                .withGetMethod(ExtendedAddress.ExtendedLine::getHouseNumber2)
                .withHasMethod(ExtendedAddress.ExtendedLine::hasHouseNumber2)
                .withSetMethod(ExtendedAddress.ExtendedLine::setHouseNumber2)
                .withGetElementMethod(ExtendedAddress.ExtendedLine::getHouseNumber2Element)
                .withHasElementMethod(ExtendedAddress.ExtendedLine::hasHouseNumber2Element)
                .withSetElementMethod(ExtendedAddress.ExtendedLine::setHouseNumber2Element)
                .withAttributeGetMethod(StringType::getValue)
                .withAttributeSetMethod(StringType::setValue)
                .build()
                .runTests();
    }
}
