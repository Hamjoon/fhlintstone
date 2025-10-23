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
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;

import de.fhlintstone.systemtest.AttributeIndependentElementTester;
import de.fhlintstone.systemtest.SingleComplexElementAttributeTester;
import de.fhlintstone.systemtest.TestUtilities;
import java.util.List;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.Period;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.Type;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("SystemTest")
class ExtensionWithChoiceFieldTest {

    @Test
    void testAttributeIndependent() {
        AttributeIndependentElementTester.<ExtensionWithChoiceField>builder()
                .withElementSupplier(ExtensionWithChoiceField::new)
                .withFhirType("ExtensionWithChoiceField")
                .build()
                .runTests();
    }

    @Test
    void testData() {
        // * extension contains data 0..1
        // * extension[data]
        //   * value[x] 1..1
        //   * value[x] only string or dateTime or boolean
        SingleComplexElementAttributeTester.<ExtensionWithChoiceField, StringType>builder()
                .withAttributeName("data")
                .withAttributeTypeCodes(List.of("dateTime", "string", "boolean"))
                .withPropertyTypeCodes(List.of("dateTime", "string", "boolean"))
                .withPropertyNames(List.of("data", "data[x]", "dataDateTime", "dataString", "dataBoolean"))
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(1)
                .withIsExtension(true)
                .withElementSupplier(ExtensionWithChoiceField::new)
                .withAttributeSupplier(StringType::new)
                .withAttributeRedSupplier(() -> new StringType("red"))
                .withAttributeBlueSupplier(() -> new StringType("blue"))
                .withGetMethod(ExtensionWithChoiceField::getDataStringType)
                .withHasMethod(ExtensionWithChoiceField::hasDataStringType)
                .withSetMethod(ExtensionWithChoiceField::setData)
                .build()
                .runTests();
        SingleComplexElementAttributeTester.<ExtensionWithChoiceField, DateTimeType>builder()
                .withAttributeName("data")
                .withAttributeTypeCodes(List.of("dateTime", "string", "boolean"))
                .withPropertyTypeCodes(List.of("dateTime", "string", "boolean"))
                .withPropertyNames(List.of("data", "data[x]", "dataDateTime", "dataString", "dataBoolean"))
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(1)
                .withIsExtension(true)
                .withElementSupplier(ExtensionWithChoiceField::new)
                .withAttributeSupplier(DateTimeType::new)
                .withAttributeRedSupplier(() -> new DateTimeType(TestUtilities.getDate(2021, 1, 1)))
                .withAttributeBlueSupplier(() -> new DateTimeType(TestUtilities.getDate(2022, 2, 2)))
                .withGetMethod(ExtensionWithChoiceField::getDataDateTimeType)
                .withHasMethod(ExtensionWithChoiceField::hasDataDateTimeType)
                .withSetMethod(ExtensionWithChoiceField::setData)
                .build()
                .runTests();
        SingleComplexElementAttributeTester.<ExtensionWithChoiceField, BooleanType>builder()
                .withAttributeName("data")
                .withAttributeTypeCodes(List.of("dateTime", "string", "boolean"))
                .withPropertyTypeCodes(List.of("dateTime", "string", "boolean"))
                .withPropertyNames(List.of("data", "data[x]", "dataDateTime", "dataString", "dataBoolean"))
                .withAttributeMinCardinality(0)
                .withAttributeMaxCardinality(1)
                .withIsExtension(true)
                .withElementSupplier(ExtensionWithChoiceField::new)
                .withAttributeSupplier(BooleanType::new)
                .withAttributeRedSupplier(() -> new BooleanType(true))
                .withAttributeBlueSupplier(() -> new BooleanType(false))
                .withGetMethod(ExtensionWithChoiceField::getDataBooleanType)
                .withHasMethod(ExtensionWithChoiceField::hasDataBooleanType)
                .withSetMethod(ExtensionWithChoiceField::setData)
                .build()
                .runTests();
    }

    @Test
    void test_HasData_GetData_AutoCreation() {
        final var extensionWithoutContent = new ExtensionWithChoiceField();
        assertThat(extensionWithoutContent.hasData()).isFalse();

        final var extensionWithDateTimeContent = new ExtensionWithChoiceField();
        assertThat(extensionWithDateTimeContent.getDataDateTimeType())
                .isNotNull()
                .actual()
                .setValue(TestUtilities.getDate(2021, 1, 1));
        assertThat(extensionWithDateTimeContent.hasData()).isTrue();

        final var extensionWithStringContent = new ExtensionWithChoiceField();
        assertThat(extensionWithStringContent.getDataStringType())
                .isNotNull()
                .actual()
                .setValue("foobar");
        assertThat(extensionWithStringContent.hasData()).isTrue();

        final var extensionWithBooleanContent = new ExtensionWithChoiceField();
        // test the auto-creation
        assertThat(extensionWithBooleanContent.getDataBooleanType())
                .isNotNull()
                .actual()
                .setValue(true);
        assertThat(extensionWithBooleanContent.hasData()).isTrue();
    }

    @Test
    void test_SetData_GetData_TypeHandling() {
        final var extensionWithDateTimeContent = new ExtensionWithChoiceField();
        extensionWithDateTimeContent.setData((Type) mock(DateTimeType.class));
        assertThatExceptionOfType(FHIRException.class).isThrownBy(extensionWithDateTimeContent::getDataStringType);
        assertThatExceptionOfType(FHIRException.class).isThrownBy(extensionWithDateTimeContent::getDataBooleanType);

        final var extensionWithStringContent = new ExtensionWithChoiceField();
        extensionWithStringContent.setData((Type) mock(StringType.class));
        assertThatExceptionOfType(FHIRException.class).isThrownBy(extensionWithStringContent::getDataDateTimeType);
        assertThatExceptionOfType(FHIRException.class).isThrownBy(extensionWithStringContent::getDataBooleanType);

        final var extensionWithBooleanContent = new ExtensionWithChoiceField();
        extensionWithBooleanContent.setData((Type) mock(BooleanType.class));
        assertThatExceptionOfType(FHIRException.class).isThrownBy(extensionWithBooleanContent::getDataDateTimeType);
        assertThatExceptionOfType(FHIRException.class).isThrownBy(extensionWithBooleanContent::getDataStringType);

        final var extensionWithInvalidContent = new ExtensionWithChoiceField();
        assertThatExceptionOfType(FHIRException.class)
                .isThrownBy(() -> extensionWithInvalidContent.setData(mock(Base64BinaryType.class)));
    }

    @Test
    void testValidity() {
        // * extension contains validity 1..1
        // * extension[validity]
        //   * value[x] only Period
        SingleComplexElementAttributeTester.<ExtensionWithChoiceField, Period>builder()
                .withAttributeName("validity")
                .withAttributeTypeCode("Period")
                .withAttributeMinCardinality(1)
                .withAttributeMaxCardinality(1)
                .withIsExtension(true)
                .withElementSupplier(ExtensionWithChoiceField::new)
                .withAttributeSupplier(Period::new)
                .withAttributeRedSupplier(() -> new Period().setStart(TestUtilities.getDate(2021, 1, 1)))
                .withAttributeBlueSupplier(() -> new Period().setStart(TestUtilities.getDate(2022, 2, 2)))
                .withGetMethod(ExtensionWithChoiceField::getValidity)
                .withHasMethod(ExtensionWithChoiceField::hasValidity)
                .withSetMethod(ExtensionWithChoiceField::setValidity)
                .build()
                .runTests();
    }
}
