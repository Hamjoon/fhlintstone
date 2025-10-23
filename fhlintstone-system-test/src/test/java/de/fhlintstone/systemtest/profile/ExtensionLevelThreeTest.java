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
class ExtensionLevelThreeTest {

    @Test
    void testAttributeIndependent() {
        AttributeIndependentElementTester.<ExtensionLevelThree>builder()
                .withElementSupplier(ExtensionLevelThree::new)
                .withFhirType("ExtensionSpecializedPatientLevelThree")
                .build()
                .runTests();
    }

    @Test
    void testFieldOne() {
        // * extension contains stringField 0..*
        // * extension[stringField]
        //   * value[x] only string
        SinglePrimitiveElementAttributeTester.<ExtensionLevelThree, StringType, String>builder()
                .withAttributeName("stringField")
                .withAttributeTypeCode("string")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(1)
                .withIsExtension(true)
                .withElementSupplier(ExtensionLevelThree::new)
                .withAttributeSupplier(StringType::new)
                .withValueRed("red")
                .withValueBlue("blue")
                .withGetMethod(ExtensionLevelThree::getStringField)
                .withHasMethod(ExtensionLevelThree::hasStringField)
                .withSetMethod(ExtensionLevelThree::setStringField)
                .withGetElementMethod(ExtensionLevelThree::getStringFieldElement)
                .withHasElementMethod(ExtensionLevelThree::hasStringFieldElement)
                .withSetElementMethod(ExtensionLevelThree::setStringFieldElement)
                .withAttributeGetMethod(StringType::getValue)
                .withAttributeSetMethod(StringType::setValue)
                .build()
                .runTests();
    }
}
