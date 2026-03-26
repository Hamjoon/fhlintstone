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
class ModifierExtensionWithFixedValueTest {

    @Test
    void testAttributeIndependent() {
        AttributeIndependentElementTester.<ModifierExtensionWithFixedValue>builder()
                .withElementSupplier(ModifierExtensionWithFixedValue::new)
                .withFhirType("ModifierExtensionWithFixedValue")
                .build()
                .runTests();
    }

    @Test
    void testStringField() {
        MultiplePrimitiveElementAttributeTester.<ModifierExtensionWithFixedValue, StringType, String>builder()
                .withAttributeName("stringField")
                .withAttributeTypeCode("string")
                .withAttributeMinCardinality(0)
                .withIsExtension(true)
                .withAttributeMaxCardinality(Child.MAX_UNLIMITED)
                .withElementSupplier(ModifierExtensionWithFixedValue::new)
                .withAttributeSupplier(StringType::new)
                .withValueRed("red")
                .withValueBlue("blue")
                .withAddInitialMethod(ModifierExtensionWithFixedValue::addStringField)
                .withAddWithValueMethod(ModifierExtensionWithFixedValue::addStringField)
                .withGetMethod(ModifierExtensionWithFixedValue::getStringField)
                .withGetFirstRepMethod(ModifierExtensionWithFixedValue::getStringFieldFirstRep)
                .withHasMethod(ModifierExtensionWithFixedValue::hasStringField)
                .withSetMethod(ModifierExtensionWithFixedValue::setStringField)
                .withAttributeGetMethod(StringType::getValue)
                .withAttributeSetMethod(StringType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testFixedStringField() {
        SinglePrimitiveElementAttributeTester.<ModifierExtensionWithFixedValue, StringType, String>builder()
                .withAttributeName("fixedStringField")
                .withAttributeTypeCode("string")
                .withAttributeMinCardinality(1)
                .withAttributeMaxCardinality(1)
                .withIsExtension(true)
                .withElementSupplier(ModifierExtensionWithFixedValue::new)
                .withAttributeSupplier(StringType::new)
                .withValueRed("red")
                .withValueBlue("blue")
                .withGetMethod(ModifierExtensionWithFixedValue::getFixedStringField)
                .withHasMethod(ModifierExtensionWithFixedValue::hasFixedStringField)
                .withSetMethod(ModifierExtensionWithFixedValue::setFixedStringField)
                .withGetElementMethod(ModifierExtensionWithFixedValue::getFixedStringFieldElement)
                .withHasElementMethod(ModifierExtensionWithFixedValue::hasFixedStringFieldElement)
                .withSetElementMethod(ModifierExtensionWithFixedValue::setFixedStringFieldElement)
                .withAttributeGetMethod(StringType::getValue)
                .withAttributeSetMethod(StringType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testFixedValues() {
        final var extension = ModifierExtensionWithFixedValue.create();
        assertThat(extension.getFixedStringField()).isEqualTo("Fixed Modifier Value");
    }
}
