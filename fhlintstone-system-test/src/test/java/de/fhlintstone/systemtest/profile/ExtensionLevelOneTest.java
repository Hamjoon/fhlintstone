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

import ca.uhn.fhir.model.api.annotation.Child;
import de.fhlintstone.systemtest.AttributeIndependentElementTester;
import de.fhlintstone.systemtest.MultipleComplexElementAttributeTester;
import de.fhlintstone.systemtest.MultiplePrimitiveElementAttributeTester;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.api.Test;

class ExtensionLevelOneTest {

    @Test
    void testAttributeIndependent() {
        AttributeIndependentElementTester.<ExtensionLevelOne>builder()
                .withElementSupplier(ExtensionLevelOne::new)
                .withFhirType("ExtensionSpecializedPatientLevelOne")
                .build()
                .runTests();
    }

    @Test
    void testStringField() {
        // * extension contains stringField 0..*
        // * extension[stringField]
        //   * value[x] only string
        MultiplePrimitiveElementAttributeTester.<ExtensionLevelOne, StringType, String>builder()
                .withAttributeName("stringField")
                .withAttributeTypeCode("string")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(Child.MAX_UNLIMITED)
                .withElementSupplier(ExtensionLevelOne::new)
                .withAttributeSupplier(StringType::new)
                .withValueRed("red")
                .withValueBlue("blue")
                .withAddInitialMethod(ExtensionLevelOne::addStringField)
                .withAddWithValueMethod(ExtensionLevelOne::addStringField)
                .withGetMethod(ExtensionLevelOne::getStringField)
                .withGetFirstRepMethod(ExtensionLevelOne::getStringFieldFirstRep)
                .withHasMethod(ExtensionLevelOne::hasStringField)
                .withSetMethod(ExtensionLevelOne::setStringField)
                .withAttributeGetMethod(StringType::getValue)
                .withAttributeSetMethod(StringType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testLevelTwo() {
        // * extension contains ExtensionSpecializedPatientLevelTwo named levelTwo 0..*
        MultipleComplexElementAttributeTester.<ExtensionLevelOne, ExtensionLevelTwo>builder()
                .withAttributeName("levelTwo")
                .withAttributeTypeCode("Extension")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(Child.MAX_UNLIMITED)
                .withElementSupplier(ExtensionLevelOne::new)
                .withAttributeSupplier(ExtensionLevelTwo::new)
                .withAttributeRedSupplier(() -> new ExtensionLevelTwo().addStringField(new StringType("red")))
                .withAttributeBlueSupplier(() -> new ExtensionLevelTwo().addStringField(new StringType("blue")))
                .withAddInitialMethod(ExtensionLevelOne::addLevelTwo)
                .withAddWithValueMethod(ExtensionLevelOne::addLevelTwo)
                .withGetMethod(ExtensionLevelOne::getLevelTwo)
                .withGetFirstRepMethod(ExtensionLevelOne::getLevelTwoFirstRep)
                .withHasMethod(ExtensionLevelOne::hasLevelTwo)
                .withSetMethod(ExtensionLevelOne::setLevelTwo)
                .build()
                .runTests();
    }
}
