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
import de.fhlintstone.systemtest.AttributeIndependentElementTester;
import de.fhlintstone.systemtest.MultiplePrimitiveElementAttributeTester;
import de.fhlintstone.systemtest.SinglePrimitiveElementAttributeTester;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("SystemTest")
class ExtensionWithFixedValueTest {

    @Test
    void testAttributeIndependent() {
        AttributeIndependentElementTester.<ExtensionWithFixedValue>builder()
                .withElementSupplier(ExtensionWithFixedValue::new)
                .withFhirType("ExtensionWithFixedValue")
                .build()
                .runTests();
    }

    @Test
    void testStringField() {
        // * extension contains stringField 0..*
        // * extension[stringField]
        //   * value[x] only string
        MultiplePrimitiveElementAttributeTester.<ExtensionWithFixedValue, StringType, String>builder()
                .withAttributeName("stringField")
                .withAttributeTypeCode("string")
                .withAttributeMinCardinality(0)
                .withIsExtension(true)
                .withAttributeMaxCardinality(Child.MAX_UNLIMITED)
                .withElementSupplier(ExtensionWithFixedValue::new)
                .withAttributeSupplier(StringType::new)
                .withValueRed("red")
                .withValueBlue("blue")
                .withAddInitialMethod(ExtensionWithFixedValue::addStringField)
                .withAddWithValueMethod(ExtensionWithFixedValue::addStringField)
                .withGetMethod(ExtensionWithFixedValue::getStringField)
                .withGetFirstRepMethod(ExtensionWithFixedValue::getStringFieldFirstRep)
                .withHasMethod(ExtensionWithFixedValue::hasStringField)
                .withSetMethod(ExtensionWithFixedValue::setStringField)
                .withAttributeGetMethod(StringType::getValue)
                .withAttributeSetMethod(StringType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testFixedStringField() {
        // * extension contains fixedStringField 1..1
        // * extension[fixedStringField]
        //   * value[x] only string
        //   * valueString = "Fixed Value" (exactly)
        SinglePrimitiveElementAttributeTester.<ExtensionWithFixedValue, StringType, String>builder()
                .withAttributeName("fixedStringField")
                .withAttributeTypeCode("string")
                .withAttributeMinCardinality(1)
                .withAttributeMaxCardinality(1)
                .withIsExtension(true)
                .withElementSupplier(ExtensionWithFixedValue::new)
                .withAttributeSupplier(StringType::new)
                .withValueRed("red")
                .withValueBlue("blue")
                .withGetMethod(ExtensionWithFixedValue::getFixedStringField)
                .withHasMethod(ExtensionWithFixedValue::hasFixedStringField)
                .withSetMethod(ExtensionWithFixedValue::setFixedStringField)
                .withGetElementMethod(ExtensionWithFixedValue::getFixedStringFieldElement)
                .withHasElementMethod(ExtensionWithFixedValue::hasFixedStringFieldElement)
                .withSetElementMethod(ExtensionWithFixedValue::setFixedStringFieldElement)
                .withAttributeGetMethod(StringType::getValue)
                .withAttributeSetMethod(StringType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testFixedValues() {
        final var extension = ExtensionWithFixedValue.create();
        // * extension[fixedStringField]
        //   * valueString = "Fixed Value" (exactly)
        assertThat(extension.getFixedStringField()).isEqualTo("Fixed Value");
    }
}
