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
package de.fhlintstone.systemtest.model;

import ca.uhn.fhir.model.api.annotation.Child;
import de.fhlintstone.systemtest.AttributeIndependentElementTester;
import de.fhlintstone.systemtest.MultiplePrimitiveElementAttributeTester;
import de.fhlintstone.systemtest.SinglePrimitiveElementAttributeTester;
import de.fhlintstone.systemtest.TestUtilities;
import java.text.ParseException;
import java.util.Date;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("SystemTest")
class LogicalSubmodelTest {

    // ======================================================================================================
    // ==
    // == implementation behavior
    // ==
    // ======================================================================================================

    @Test
    void testAttributeIndependent() {
        AttributeIndependentElementTester.<LogicalSubmodel>builder()
                .withElementSupplier(LogicalSubmodel::new)
                .withFhirType("FhlintstoneLogicalSubModel")
                .build()
                .runTests();
    }

    @Test
    void testFieldNine() {
        // FieldNine 0..* string "any number of strings"
        MultiplePrimitiveElementAttributeTester.<LogicalSubmodel, StringType, String>builder()
                .withAttributeName("FieldNine")
                .withAttributeTypeCode("string")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(Child.MAX_UNLIMITED)
                .withElementSupplier(LogicalSubmodel::new)
                .withAttributeSupplier(StringType::new)
                .withValueRed("red")
                .withValueBlue("blue")
                .withAddInitialMethod(LogicalSubmodel::addFieldNine)
                .withAddWithValueMethod(LogicalSubmodel::addFieldNine)
                .withGetMethod(LogicalSubmodel::getFieldNine)
                .withGetFirstRepMethod(LogicalSubmodel::getFieldNineFirstRep)
                .withHasMethod(LogicalSubmodel::hasFieldNine)
                .withSetMethod(LogicalSubmodel::setFieldNine)
                .withAttributeGetMethod(StringType::getValue)
                .withAttributeSetMethod(StringType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testFieldTen() throws ParseException {
        // FieldTen 0..1 date "an optional date"
        SinglePrimitiveElementAttributeTester.<LogicalSubmodel, DateType, Date>builder()
                .withAttributeName("FieldTen")
                .withAttributeTypeCode("date")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(1)
                .withElementSupplier(LogicalSubmodel::new)
                .withAttributeSupplier(DateType::new)
                .withValueRed(TestUtilities.getDate(1989, 11, 9))
                .withValueBlue(TestUtilities.getDate(1990, 10, 3))
                .withGetMethod(LogicalSubmodel::getFieldTen)
                .withHasMethod(LogicalSubmodel::hasFieldTen)
                .withSetMethod(LogicalSubmodel::setFieldTen)
                .withGetElementMethod(LogicalSubmodel::getFieldTenElement)
                .withHasElementMethod(LogicalSubmodel::hasFieldTenElement)
                .withSetElementMethod(LogicalSubmodel::setFieldTenElement)
                .withAttributeGetMethod(DateType::getValue)
                .withAttributeSetMethod(DateType::setValue)
                .build()
                .runTests();
    }

    // ======================================================================================================
    // ==
    // == parsing and rendering
    // ==
    // ======================================================================================================

    // The submodel is not intended to be used as a top-level entity. Its serialization and deserialization
    // is tested in conjunction with the LogicalModel.

}
