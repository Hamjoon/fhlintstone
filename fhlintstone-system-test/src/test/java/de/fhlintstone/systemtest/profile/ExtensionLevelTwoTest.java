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

class ExtensionLevelTwoTest {

    @Test
    void testAttributeIndependent() {
        AttributeIndependentElementTester.<ExtensionLevelTwo>builder()
                .withElementSupplier(ExtensionLevelTwo::new)
                .withFhirType("ExtensionSpecializedPatientLevelTwo")
                .build()
                .runTests();
    }

    @Test
    void testStringField() {
        // * extension contains stringField 0..*
        // * extension[stringField]
        //   * value[x] only string
        MultiplePrimitiveElementAttributeTester.<ExtensionLevelTwo, StringType, String>builder()
                .withAttributeName("stringField")
                .withAttributeTypeCode("string")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(Child.MAX_UNLIMITED)
                .withElementSupplier(ExtensionLevelTwo::new)
                .withAttributeSupplier(StringType::new)
                .withValueRed("red")
                .withValueBlue("blue")
                .withAddInitialMethod(ExtensionLevelTwo::addStringField)
                .withAddWithValueMethod(ExtensionLevelTwo::addStringField)
                .withGetMethod(ExtensionLevelTwo::getStringField)
                .withGetFirstRepMethod(ExtensionLevelTwo::getStringFieldFirstRep)
                .withHasMethod(ExtensionLevelTwo::hasStringField)
                .withSetMethod(ExtensionLevelTwo::setStringField)
                .withAttributeGetMethod(StringType::getValue)
                .withAttributeSetMethod(StringType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testLevelThree() {
        // * extension contains ExtensionSpecializedPatientLevelThree named levelThree 0..*
        MultipleComplexElementAttributeTester.<ExtensionLevelTwo, ExtensionLevelThree>builder()
                .withAttributeName("levelThree")
                .withAttributeTypeCode("Extension")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(Child.MAX_UNLIMITED)
                .withElementSupplier(ExtensionLevelTwo::new)
                .withAttributeSupplier(ExtensionLevelThree::new)
                .withAttributeRedSupplier(() -> new ExtensionLevelThree().addStringField(new StringType("red")))
                .withAttributeBlueSupplier(() -> new ExtensionLevelThree().addStringField(new StringType("blue")))
                .withAddInitialMethod(ExtensionLevelTwo::addLevelThree)
                .withAddWithValueMethod(ExtensionLevelTwo::addLevelThree)
                .withGetMethod(ExtensionLevelTwo::getLevelThree)
                .withGetFirstRepMethod(ExtensionLevelTwo::getLevelThreeFirstRep)
                .withHasMethod(ExtensionLevelTwo::hasLevelThree)
                .withSetMethod(ExtensionLevelTwo::setLevelThree)
                .build()
                .runTests();
    }
}
