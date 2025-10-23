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

import static org.junit.jupiter.api.Assertions.fail;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.model.api.annotation.Child;
import de.fhlintstone.systemtest.AttributeIndependentElementTester;
import de.fhlintstone.systemtest.MultipleComplexElementAttributeTester;
import de.fhlintstone.systemtest.MultiplePrimitiveElementAttributeTester;
import de.fhlintstone.systemtest.SingleComplexElementAttributeTester;
import de.fhlintstone.systemtest.SinglePrimitiveElementAttributeTester;
import de.fhlintstone.systemtest.TestUtilities;
import java.io.IOException;
import java.text.ParseException;
import java.util.Date;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("SystemTest")
class LogicalModelTest {

    // ======================================================================================================
    // ==
    // == implementation behavior
    // ==
    // ======================================================================================================

    @Test
    void testAttributeIndependent() {
        AttributeIndependentElementTester.<LogicalModel>builder()
                .withElementSupplier(LogicalModel::new)
                .withFhirType("FhlintstoneLogicalModel")
                .build()
                .runTests();
        AttributeIndependentElementTester.<LogicalModel.FieldFiveType>builder()
                .withElementSupplier(LogicalModel.FieldFiveType::new)
                .build()
                .runTests();
    }

    @Test
    void testFieldOne() {
        // FieldOne 0..* string "any number of strings"
        MultiplePrimitiveElementAttributeTester.<LogicalModel, StringType, String>builder()
                .withAttributeName("FieldOne")
                .withAttributeTypeCode("string")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(Child.MAX_UNLIMITED)
                .withElementSupplier(LogicalModel::new)
                .withAttributeSupplier(StringType::new)
                .withValueRed("red")
                .withValueBlue("blue")
                .withAddInitialMethod(LogicalModel::addFieldOne)
                .withAddWithValueMethod(LogicalModel::addFieldOne)
                .withGetMethod(LogicalModel::getFieldOne)
                .withGetFirstRepMethod(LogicalModel::getFieldOneFirstRep)
                .withHasMethod(LogicalModel::hasFieldOne)
                .withSetMethod(LogicalModel::setFieldOne)
                .withAttributeGetMethod(StringType::getValue)
                .withAttributeSetMethod(StringType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testFieldTwo() {
        // FieldTwo 0..1 date "an optional date"
        SinglePrimitiveElementAttributeTester.<LogicalModel, DateType, Date>builder()
                .withAttributeName("FieldTwo")
                .withAttributeTypeCode("date")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(1)
                .withElementSupplier(LogicalModel::new)
                .withAttributeSupplier(DateType::new)
                .withValueRed(TestUtilities.getDate(1989, 11, 9))
                .withValueBlue(TestUtilities.getDate(1990, 10, 3))
                .withGetMethod(LogicalModel::getFieldTwo)
                .withHasMethod(LogicalModel::hasFieldTwo)
                .withSetMethod(LogicalModel::setFieldTwo)
                .withGetElementMethod(LogicalModel::getFieldTwoElement)
                .withHasElementMethod(LogicalModel::hasFieldTwoElement)
                .withSetElementMethod(LogicalModel::setFieldTwoElement)
                .withAttributeGetMethod(DateType::getValue)
                .withAttributeSetMethod(DateType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testFieldThree() {
        // FieldThree 1..* integer "one or multiple integers"
        MultiplePrimitiveElementAttributeTester.<LogicalModel, IntegerType, Integer>builder()
                .withAttributeName("FieldThree")
                .withAttributeTypeCode("integer")
                .withAttributeMinCardinality(1)
                .withAttributeMaxCardinality(Child.MAX_UNLIMITED)
                .withElementSupplier(LogicalModel::new)
                .withAttributeSupplier(IntegerType::new)
                .withValueRed(7)
                .withValueBlue(42)
                .withAddInitialMethod(LogicalModel::addFieldThree)
                .withAddWithValueMethod(LogicalModel::addFieldThree)
                .withGetMethod(LogicalModel::getFieldThree)
                .withGetFirstRepMethod(LogicalModel::getFieldThreeFirstRep)
                .withHasMethod(LogicalModel::hasFieldThree)
                .withSetMethod(LogicalModel::setFieldThree)
                .withAttributeGetMethod(IntegerType::getValue)
                .withAttributeSetMethod(IntegerType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testFieldFour() {
        // FieldFour 1..1 boolean "exactly one boolean"
        SinglePrimitiveElementAttributeTester.<LogicalModel, BooleanType, Boolean>builder()
                .withAttributeName("FieldFour")
                .withAttributeTypeCode("boolean")
                .withAttributeMinCardinality(1)
                .withAttributeMaxCardinality(1)
                .withElementSupplier(LogicalModel::new)
                .withAttributeSupplier(BooleanType::new)
                .withValueRed(true)
                .withValueBlue(false)
                .withGetMethod(LogicalModel::getFieldFour)
                .withHasMethod(LogicalModel::hasFieldFour)
                .withSetMethod(LogicalModel::setFieldFour)
                .withGetElementMethod(LogicalModel::getFieldFourElement)
                .withHasElementMethod(LogicalModel::hasFieldFourElement)
                .withSetElementMethod(LogicalModel::setFieldFourElement)
                .withAttributeGetMethod(BooleanType::getValue)
                .withAttributeSetMethod(BooleanType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testFieldFive() {
        // FieldFive 0..1 BackboneElement "an optional structure"
        //   FieldSix 0..1 date "with an an optional date"
        //   FieldSeven 0..* string "and any number of strings"
        SingleComplexElementAttributeTester.<LogicalModel, LogicalModel.FieldFiveType>builder()
                .withAttributeName("FieldFive")
                .withAttributeTypeCode("BackboneElement")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(1)
                .withElementSupplier(LogicalModel::new)
                .withAttributeSupplier(LogicalModel.FieldFiveType::new)
                .withAttributeRedSupplier(() -> new LogicalModel.FieldFiveType().addFieldSeven(new StringType("red")))
                .withAttributeBlueSupplier(() -> new LogicalModel.FieldFiveType().addFieldSeven(new StringType("blue")))
                .withGetMethod(LogicalModel::getFieldFive)
                .withHasMethod(LogicalModel::hasFieldFive)
                .withSetMethod(LogicalModel::setFieldFive)
                .build()
                .runTests();
    }

    @Test
    void testFieldSix() throws ParseException {
        // FieldSix 0..1 date "an optional date"
        SinglePrimitiveElementAttributeTester.<LogicalModel.FieldFiveType, DateType, Date>builder()
                .withAttributeName("FieldSix")
                .withAttributeTypeCode("date")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(1)
                .withElementSupplier(LogicalModel.FieldFiveType::new)
                .withAttributeSupplier(DateType::new)
                .withValueRed(TestUtilities.getDate(1989, 11, 9))
                .withValueBlue(TestUtilities.getDate(1990, 10, 3))
                .withGetMethod(LogicalModel.FieldFiveType::getFieldSix)
                .withHasMethod(LogicalModel.FieldFiveType::hasFieldSix)
                .withSetMethod(LogicalModel.FieldFiveType::setFieldSix)
                .withGetElementMethod(LogicalModel.FieldFiveType::getFieldSixElement)
                .withHasElementMethod(LogicalModel.FieldFiveType::hasFieldSixElement)
                .withSetElementMethod(LogicalModel.FieldFiveType::setFieldSixElement)
                .withAttributeGetMethod(DateType::getValue)
                .withAttributeSetMethod(DateType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testFieldSeven() {
        // FieldSeven 0..* string "any number of strings"
        MultiplePrimitiveElementAttributeTester.<LogicalModel.FieldFiveType, StringType, String>builder()
                .withAttributeName("FieldSeven")
                .withAttributeTypeCode("string")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(Child.MAX_UNLIMITED)
                .withElementSupplier(LogicalModel.FieldFiveType::new)
                .withAttributeSupplier(StringType::new)
                .withValueRed("red")
                .withValueBlue("blue")
                .withAddInitialMethod(LogicalModel.FieldFiveType::addFieldSeven)
                .withAddWithValueMethod(LogicalModel.FieldFiveType::addFieldSeven)
                .withGetMethod(LogicalModel.FieldFiveType::getFieldSeven)
                .withGetFirstRepMethod(LogicalModel.FieldFiveType::getFieldSevenFirstRep)
                .withHasMethod(LogicalModel.FieldFiveType::hasFieldSeven)
                .withSetMethod(LogicalModel.FieldFiveType::setFieldSeven)
                .withAttributeGetMethod(StringType::getValue)
                .withAttributeSetMethod(StringType::setValue)
                .build()
                .runTests();
    }

    @Test
    void testFieldEight() {
        // FieldEight 0..* FhlintstoneLogicalSubModel "with complex sub-structure"
        MultipleComplexElementAttributeTester.<LogicalModel, LogicalSubmodel>builder()
                .withAttributeName("FieldEight")
                .withAttributeTypeCode("http://fhlintstone.de/test/pkg0024/test-logical-submodel")
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(Child.MAX_UNLIMITED)
                .withElementSupplier(LogicalModel::new)
                .withAttributeSupplier(LogicalSubmodel::new)
                .withAttributeRedSupplier(() -> new LogicalSubmodel().addFieldNine(new StringType("red")))
                .withAttributeBlueSupplier(() -> new LogicalSubmodel().addFieldNine(new StringType("blue")))
                .withAddInitialMethod(LogicalModel::addFieldEight)
                .withAddWithValueMethod(LogicalModel::addFieldEight)
                .withGetMethod(LogicalModel::getFieldEight)
                .withGetFirstRepMethod(LogicalModel::getFieldEightFirstRep)
                .withHasMethod(LogicalModel::hasFieldEight)
                .withSetMethod(LogicalModel::setFieldEight)
                .build()
                .runTests();
    }

    // ======================================================================================================
    // ==
    // == parsing and rendering
    // ==
    // ======================================================================================================

    @Test
    @Disabled("see issue #153")
    void testParse() throws IOException {
        final var context = FhirContext.forR4();
        context.registerCustomType(LogicalModel.class);
        context.registerCustomType(LogicalModel.class);

        // TODO #153 LogicalModel is not an IBaseResource (yet)
        // final var sampleResourceContents = ResourceLoader.readResource("Binary-FhlintstoneLogicalModel-Test01.json");
        // final var model = context.newJsonParser().parseResource(LogicalModel.class, sampleResourceContents);

        fail("Not yet implemented, see #153");
    }

    @Test
    @Disabled("see issue #153")
    void testRender() {
        fail("Not yet implemented, see #153");
    }
}
