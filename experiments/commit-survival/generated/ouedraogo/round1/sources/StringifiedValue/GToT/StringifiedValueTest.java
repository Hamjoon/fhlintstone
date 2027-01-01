
/*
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
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StringifiedValue}.
 *
 * <p>The class is a Lombok generated value holder:
 * <ul>
 *   <li>{@code @Builder(setterPrefix = "with")} supplies {@code builder()},
 *       {@code withDatatype(..)}, {@code withValue(..)}, {@code withSetterMethod(..)},
 *       {@code withLiteral(..)} and {@code build()};</li>
 *   <li>{@code @Getter} supplies {@code getDatatype()}, {@code getValue()},
 *       {@code getSetterMethod()} and {@code isLiteral()};</li>
 *   <li>{@code @EqualsAndHashCode} supplies {@code equals(..)} / {@code hashCode(..)}
 *       over all four non static fields;</li>
 *   <li>{@code toString()} is hand written.</li>
 * </ul>
 *
 * <p>No mocking is used: every object under test is a real instance created through the
 * generated builder, and {@link PrimitiveDatatype} is an enum whose constants are used
 * directly.
 */
public class StringifiedValueTest {

    /* ------------------------------------------------------------------ */
    /* helpers                                                             */
    /* ------------------------------------------------------------------ */

    private static StringifiedValue.StringifiedValueBuilder populatedBuilder() {
        return StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER64)
                .withValue("9223372036854775807")
                .withSetterMethod("setValue")
                .withLiteral(true);
    }

    private static StringifiedValue populatedValue() {
        return populatedBuilder().build();
    }

    /* ================================================================== */
    /* 1. builder()                                                        */
    /* ================================================================== */

    @Test
    public void builderReturnsAFreshBuilderOnEveryCall() {
        StringifiedValue.StringifiedValueBuilder first = StringifiedValue.builder();
        StringifiedValue.StringifiedValueBuilder second = StringifiedValue.builder();

        assertNotNull("builder() must never return null", first);
        assertNotNull(second);
        assertNotSame("each builder() call must yield an independent builder", first, second);
    }

    /* ================================================================== */
    /* 2-6. withX(..) / build() and 7-10. the getters                      */
    /* ================================================================== */

    @Test
    public void builderPopulatesEveryPropertyAndTheGettersReturnThem() {
        StringifiedValue value = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER64)
                .withValue("9223372036854775807")
                .withSetterMethod("setValue")
                .withLiteral(true)
                .build();

        assertEquals(PrimitiveDatatype.INTEGER64, value.getDatatype());
        assertEquals("9223372036854775807", value.getValue());
        assertEquals("setValue", value.getSetterMethod());
        assertTrue(value.isLiteral());
    }

    @Test
    public void builderWithoutAnyCallYieldsNullsAndAFalseLiteralFlag() {
        StringifiedValue value = StringifiedValue.builder().build();

        assertNull("datatype must default to null", value.getDatatype());
        assertNull("value must default to null", value.getValue());
        assertNull("setterMethod must default to null", value.getSetterMethod());
        assertFalse("primitive boolean literal must default to false", value.isLiteral());
    }

    @Test
    public void isLiteralReportsTheFlagExactlyAsItWasSet() {
        StringifiedValue literal = populatedBuilder().withLiteral(true).build();
        StringifiedValue nonLiteral = populatedBuilder().withLiteral(false).build();

        assertTrue(literal.isLiteral());
        assertFalse(nonLiteral.isLiteral());
    }

    @Test
    public void everyPrimitiveDatatypeRoundTripsThroughTheBuilder() {
        for (PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            StringifiedValue value = StringifiedValue.builder()
                    .withDatatype(datatype)
                    .withValue(datatype.name())
                    .withSetterMethod("set" + datatype.name())
                    .withLiteral(false)
                    .build();

            assertSame(datatype, value.getDatatype());
            assertEquals(datatype.name(), value.getValue());
            assertEquals("set" + datatype.name(), value.getSetterMethod());
            assertThat(value.toString(),
                    Matchers.startsWith("StringifiedValue [datatype=" + datatype.name() + ", value="));
        }
        assertEquals(20, PrimitiveDatatype.values().length);
    }

    @Test
    public void gettersReturnTheVerySameInstanceTheyWereBuiltWith() {
        PrimitiveDatatype datatype = PrimitiveDatatype.URI;
        String rawValue = "https://fhlintstone.de/patient/1";
        String rawSetter = "setValue";

        StringifiedValue value = StringifiedValue.builder()
                .withDatatype(datatype)
                .withValue(rawValue)
                .withSetterMethod(rawSetter)
                .withLiteral(false)
                .build();

        assertSame("no defensive copy of the datatype", datatype, value.getDatatype());
        assertSame("no defensive copy of the value", rawValue, value.getValue());
        assertSame("no defensive copy of the setterMethod", rawSetter, value.getSetterMethod());

        // repeated calls are stable
        assertSame(value.getValue(), value.getValue());
        assertEquals(value.getDatatype(), value.getDatatype());
    }

    /* ================================================================== */
    /* 11. toString()                                                      */
    /* ================================================================== */

    @Test
    public void toStringPrintsDatatypeAndValueOnly() {
        StringifiedValue value = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue("hello")
                .withSetterMethod("setValue")
                .withLiteral(false)
                .build();

        assertEquals("StringifiedValue [datatype=STRING, value=hello]", value.toString());
        assertThat(value.toString(), Matchers.containsString("datatype=STRING"));
        assertThat(value.toString(), Matchers.containsString("value=hello"));
    }

    @Test
    public void toStringNeverLeaksTheSetterMethodOrTheLiteralFlag() {
        StringifiedValue value = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.DECIMAL)
                .withValue("3.14")
                .withSetterMethod("setSomeVeryDistinctiveSetterName")
                .withLiteral(true)
                .build();

        String rendered = value.toString();

        assertThat(rendered, Matchers.not(Matchers.containsString("setSomeVeryDistinctiveSetterName")));
        assertThat(rendered, Matchers.not(Matchers.containsString("setterMethod")));
        assertThat(rendered, Matchers.not(Matchers.containsString("literal")));
        assertThat(rendered, Matchers.not(Matchers.containsString("true")));
    }

    /* ================================================================== */
    /* 12. equals(..) / hashCode(..)                                       */
    /* ================================================================== */

    @Test
    public void equalPropertyValuesProduceEqualObjectsAndHashCodes() {
        StringifiedValue first = populatedValue();
        StringifiedValue second = populatedValue();

        assertNotSame("two builds must produce distinct instances", first, second);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void equalsIsReflexiveSymmetricAndTransitive() {
        StringifiedValue a = populatedValue();
        StringifiedValue b = populatedValue();
        StringifiedValue c = populatedValue();

        assertEquals(a, a);                                   // reflexive
        assertEquals(a, b);                                    // symmetric
        assertEquals(b, a);
        assertEquals(a, c);                                    // transitive
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());
    }

    @Test
    public void everyPropertyParticipatesInEqualsAndHashCode() {
        StringifiedValue base = populatedValue();

        StringifiedValue otherDatatype = populatedBuilder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .build();
        StringifiedValue otherValue = populatedBuilder()
                .withValue("7")
                .build();
        StringifiedValue otherSetterMethod = populatedBuilder()
                .withSetterMethod("withValue")
                .build();
        StringifiedValue otherLiteral = populatedBuilder()
                .withLiteral(false)
                .build();

        assertNotEquals("datatype must be part of equals", base, otherDatatype);
        assertNotEquals("value must be part of equals", base, otherValue);
        assertNotEquals("setterMethod must be part of equals", base, otherSetterMethod);
        assertNotEquals("literal must be part of equals", base, otherLiteral);
    }

    @Test
    public void literalFlagAloneIsEnoughToBreakEquality() {
        StringifiedValue literal = populatedBuilder().withLiteral(true).build();
        StringifiedValue nonLiteral = populatedBuilder().withLiteral(false).build();

        assertTrue(literal.isLiteral());
        assertFalse(nonLiteral.isLiteral());
        assertNotEquals(literal, nonLiteral);
        assertNotEquals(nonLiteral, literal);
    }

    @Test
    public void equalsRejectsNullAndForeignObjects() {
        StringifiedValue value = populatedValue();

        assertFalse("must not equal null", value.equals(null));
        assertFalse("must not equal a foreign type",
                value.equals("StringifiedValue [datatype=INTEGER64, value=9223372036854775807]"));
        assertNotEquals(value, null);
    }

    @Test
    public void hashCodeIsStableAcrossInvocations() {
        StringifiedValue value = populatedValue();

        int first = value.hashCode();
        int second = value.hashCode();
        int third = value.hashCode();

        assertEquals(first, second);
        assertEquals(second, third);
        assertThat(value.hashCode(), Matchers.not(Matchers.equalTo(populatedBuilder().withValue("1").build().hashCode())));
    }

    /* ================================================================== */
    /* Edge cases & "error" scenarios                                      */
    /* ================================================================== */

    @Test
    public void nullDatatypeValueAndSetterMethodAreAcceptedWithoutException() {
        StringifiedValue value;
        try {
            value = StringifiedValue.builder()
                    .withDatatype(null)
                    .withValue(null)
                    .withSetterMethod(null)
                    .withLiteral(false)
                    .build();
        } catch (RuntimeException unexpected) {
            fail("the class performs no validation, building with nulls must not fail: " + unexpected);
            return;
        }

        assertNull(value.getDatatype());
        assertNull(value.getValue());
        assertNull(value.getSetterMethod());
        assertFalse(value.isLiteral());
    }

    @Test
    public void toStringRendersNullPropertiesAsTheLiteralTextNull() {
        StringifiedValue value = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue(null)
                .build();

        assertEquals("StringifiedValue [datatype=STRING, value=null]", value.toString());

        StringifiedValue completelyEmpty = StringifiedValue.builder().build();
        assertEquals("StringifiedValue [datatype=null, value=null]", completelyEmpty.toString());
    }

    @Test
    public void emptyAndBlankStringsAreStoredVerbatim() {
        StringifiedValue value = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue("")
                .withSetterMethod("   ")
                .withLiteral(false)
                .build();

        assertEquals("", value.getValue());
        assertEquals("   ", value.getSetterMethod());
        assertEquals("StringifiedValue [datatype=STRING, value=]", value.toString());
    }

    @Test
    public void valuesWithSpecialCharactersSurviveToStringUnescaped() {
        String tricky = "a\"b\nc\td\\eé";
        StringifiedValue value = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.MARKDOWN)
                .withValue(tricky)
                .withSetterMethod("setValue")
                .withLiteral(false)
                .build();

        assertEquals(tricky, value.getValue());
        assertEquals("StringifiedValue [datatype=MARKDOWN, value=" + tricky + "]", value.toString());
    }

    @Test
    public void builderSettersOverwritePreviouslySetValues() {
        StringifiedValue.StringifiedValueBuilder builder = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.BOOLEAN)
                .withValue("true")
                .withSetterMethod("setValue");

        builder.withValue("false");
        builder.withDatatype(PrimitiveDatatype.STRING);

        StringifiedValue value = builder.build();

        assertEquals("false", value.getValue());
        assertEquals(PrimitiveDatatype.STRING, value.getDatatype());
        assertEquals("setValue", value.getSetterMethod());
        assertFalse(value.isLiteral());
    }

    @Test
    public void separateBuildersDoNotShareState() {
        StringifiedValue.StringifiedValueBuilder first = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.ID)
                .withValue("one");
        StringifiedValue.StringifiedValueBuilder second = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.OID)
                .withValue("two");

        assertEquals("one", first.build().getValue());
        assertEquals("two", second.build().getValue());
        assertEquals(PrimitiveDatatype.ID, first.build().getDatatype());
        assertEquals(PrimitiveDatatype.OID, second.build().getDatatype());
    }

    @Test
    public void buildCanBeCalledRepeatedlyAndReturnsIndependentEqualSnapshots() {
        StringifiedValue.StringifiedValueBuilder builder = populatedBuilder();

        StringifiedValue first = builder.build();
        StringifiedValue second = builder.build();

        assertNotSame(first, second);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void mutatingTheBuilderAfterBuildDoesNotAffectTheBuiltValue() {
        StringifiedValue.StringifiedValueBuilder builder = populatedBuilder();

        StringifiedValue built = builder.build();
        builder.withValue("mutated").withLiteral(false).withSetterMethod(null);

        assertEquals("9223372036854775807", built.getValue());
        assertTrue(built.isLiteral());
        assertEquals("setValue", built.getSetterMethod());
    }

    @Test
    public void twoCompletelyEmptyValuesAreEqual() {
        StringifiedValue first = StringifiedValue.builder().build();
        StringifiedValue second = StringifiedValue.builder().build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first.toString(), second.toString());
    }
}

