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

import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link StringifiedValue}.
 *
 * <p>The class is a Lombok generated value object:
 * <ul>
 *   <li>{@code @Builder(setterPrefix = "with")} provides {@code StringifiedValue.builder()} and
 *       {@code withDatatype/withValue/withSetterMethod/withLiteral/build()};</li>
 *   <li>{@code @Getter} provides {@code getDatatype()}, {@code getValue()},
 *       {@code getSetterMethod()} and {@code isLiteral()};</li>
 *   <li>{@code @EqualsAndHashCode} provides field based {@code equals(Object)} and
 *       {@code hashCode()};</li>
 *   <li>{@code toString()} is hand written and renders only {@code datatype} and {@code value}.</li>
 * </ul>
 */
public class StringifiedValueTest {

    private static final String SETTER_METHOD = "setValue";

    // ----------------------------------------------------------------------------------------
    // helpers
    // ----------------------------------------------------------------------------------------

    private static StringifiedValue stringified(final PrimitiveDatatype datatype,
                                                final String value,
                                                final String setterMethod,
                                                final boolean literal) {
        return StringifiedValue.builder()
                .withDatatype(datatype)
                .withValue(value)
                .withSetterMethod(setterMethod)
                .withLiteral(literal)
                .build();
    }

    private static StringifiedValue completeValue() {
        return stringified(PrimitiveDatatype.STRING, "42", SETTER_METHOD, true);
    }

    // ----------------------------------------------------------------------------------------
    // builder() / withXxx() / build()
    // ----------------------------------------------------------------------------------------

    @Test
    public void builderShouldPopulateEveryProperty() {
        StringifiedValue underTest = completeValue();

        assertNotNull("build() must always return an instance", underTest);
        assertEquals(PrimitiveDatatype.STRING, underTest.getDatatype());
        assertEquals("42", underTest.getValue());
        assertEquals(SETTER_METHOD, underTest.getSetterMethod());
        assertTrue(underTest.isLiteral());
    }

    @Test
    public void builderShouldLeaveEverythingUnsetAndLiteralFalseByDefault() {
        StringifiedValue underTest = StringifiedValue.builder().build();

        assertNull(underTest.getDatatype());
        assertThat(underTest.getValue(), is(nullValue()));
        assertNull(underTest.getSetterMethod());
        // primitive boolean fields default to false in the generated builder
        assertFalse(underTest.isLiteral());
    }

    @Test
    public void builderShouldAllowPartialConfiguration() {
        StringifiedValue underTest = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue("42")
                .build();

        assertEquals(PrimitiveDatatype.INTEGER, underTest.getDatatype());
        assertEquals("42", underTest.getValue());
        assertNull("unset properties stay null", underTest.getSetterMethod());
        assertFalse(underTest.isLiteral());
    }

    @Test
    public void builderShouldKeepTheLastValueWrittenForAProperty() {
        StringifiedValue underTest = StringifiedValue.builder()
                .withValue("first")
                .withValue("second")
                .withLiteral(true)
                .withLiteral(false)
                .build();

        assertEquals("second", underTest.getValue());
        assertFalse(underTest.isLiteral());
    }

    @Test
    public void builderShouldAcceptExplicitNulls() {
        StringifiedValue underTest = StringifiedValue.builder()
                .withDatatype(null)
                .withValue(null)
                .withSetterMethod(null)
                .withLiteral(true)
                .build();

        assertNull(underTest.getDatatype());
        assertNull(underTest.getValue());
        assertNull(underTest.getSetterMethod());
        assertTrue(underTest.isLiteral());
    }

    @Test
    public void builderInvocationsShouldNotShareState() {
        StringifiedValue first = StringifiedValue.builder().withValue("a").build();
        StringifiedValue second = StringifiedValue.builder().withValue("b").build();

        assertEquals("a", first.getValue());
        assertEquals("b", second.getValue());
        assertNotEquals(first, second);
    }

    @Test
    public void gettersShouldReturnTheVeryInstancesThatWerePassedIn() {
        PrimitiveDatatype datatype = PrimitiveDatatype.URL;
        String value = new String("https://fhlintstone.de/patient/1");
        String setterMethod = new String("setValue");

        StringifiedValue underTest = stringified(datatype, value, setterMethod, false);

        assertSame("no defensive copy of the datatype", datatype, underTest.getDatatype());
        assertSame("no defensive copy of the value", value, underTest.getValue());
        assertSame("no defensive copy of the setter method", setterMethod, underTest.getSetterMethod());
    }

    @Test
    public void literalFlagShouldRoundTripBothStates() {
        assertTrue(stringified(PrimitiveDatatype.INTEGER64, "42", SETTER_METHOD, true).isLiteral());
        assertFalse(stringified(PrimitiveDatatype.INTEGER64, "42", SETTER_METHOD, false).isLiteral());
    }

    @Test
    public void gettersShouldPreserveEveryDatatypeTheyAreBuiltWith() {
        PrimitiveDatatype[] datatypes = {
                PrimitiveDatatype.BASE64BINARY,
                PrimitiveDatatype.BOOLEAN,
                PrimitiveDatatype.DATE,
                PrimitiveDatatype.DATETIME,
                PrimitiveDatatype.DECIMAL,
                PrimitiveDatatype.ID,
                PrimitiveDatatype.INTEGER,
                PrimitiveDatatype.INTEGER64,
                PrimitiveDatatype.OID,
                PrimitiveDatatype.STRING,
                PrimitiveDatatype.URI,
                PrimitiveDatatype.URL,
                PrimitiveDatatype.UUID
        };

        for (PrimitiveDatatype datatype : datatypes) {
            StringifiedValue underTest = stringified(datatype, "v", SETTER_METHOD, false);
            assertSame(datatype, underTest.getDatatype());
            assertEquals(datatype, underTest.getDatatype());
        }
    }

    // ----------------------------------------------------------------------------------------
    // toString()
    // ----------------------------------------------------------------------------------------

    @Test
    public void toStringShouldRenderDatatypeAndValue() {
        StringifiedValue underTest =
                stringified(PrimitiveDatatype.DATETIME, "2025-01-01T00:00:00Z", SETTER_METHOD, true);

        assertEquals("StringifiedValue [datatype=DATETIME, value=2025-01-01T00:00:00Z]",
                underTest.toString());
    }

    @Test
    public void toStringShouldRenderUnsetPropertiesAsNull() {
        StringifiedValue underTest = StringifiedValue.builder().build();

        assertEquals("StringifiedValue [datatype=null, value=null]", underTest.toString());
    }

    @Test
    public void toStringShouldIgnoreSetterMethodAndLiteralFlag() {
        StringifiedValue withLiteral = stringified(PrimitiveDatatype.ID, "id-1", "setId", true);
        StringifiedValue withoutLiteral = stringified(PrimitiveDatatype.ID, "id-1", "setId", false);

        assertThat(withLiteral.toString(), not(containsString("setId")));
        assertThat(withLiteral.toString(), not(containsString("literal")));
        assertThat(withLiteral.toString(), containsString("datatype=ID"));
        assertThat(withLiteral.toString(), containsString("value=id-1"));
        assertEquals("only datatype and value take part in toString()",
                withLiteral.toString(), withoutLiteral.toString());
    }

    @Test
    public void toStringShouldBeDerivedFromStateOnly() {
        StringifiedValue first = completeValue();
        StringifiedValue second = completeValue();

        assertEquals(first, second);
        assertEquals(first.toString(), second.toString());
        assertThat(first.toString(), is("StringifiedValue [datatype=STRING, value=42]"));
    }

    // ----------------------------------------------------------------------------------------
    // equals(Object)
    // ----------------------------------------------------------------------------------------

    @Test
    public void equalsShouldBeReflexive() {
        StringifiedValue underTest = completeValue();

        assertEquals(underTest, underTest);
        assertTrue(underTest.equals(underTest));
    }

    @Test
    public void equalsShouldBeSymmetric() {
        StringifiedValue first = completeValue();
        StringifiedValue second = completeValue();

        assertEquals(first, second);
        assertEquals(second, first);
        assertTrue(first.equals(second));
        assertTrue(second.equals(first));
    }

    @Test
    public void equalsShouldBeTransitive() {
        StringifiedValue first = completeValue();
        StringifiedValue second = completeValue();
        StringifiedValue third = completeValue();

        assertEquals(first, second);
        assertEquals(second, third);
        assertEquals(first, third);
    }

    @Test
    public void equalsShouldCompareContentRatherThanIdentity() {
        StringifiedValue left =
                stringified(PrimitiveDatatype.CODE, new String("active"), SETTER_METHOD, true);
        StringifiedValue right =
                stringified(PrimitiveDatatype.CODE, new String("active"), new String(SETTER_METHOD), true);

        assertEquals(left, right);
    }

    @Test
    public void equalsShouldRejectNull() {
        StringifiedValue underTest = completeValue();

        assertFalse(underTest.equals(null));
        assertNotEquals(null, underTest);
        assertNotEquals(underTest, null);
    }

    @Test
    public void equalsShouldRejectForeignTypes() {
        StringifiedValue underTest = completeValue();

        assertFalse(underTest.equals(new Object()));
        assertFalse(underTest.equals(underTest.toString()));
        assertNotEquals(underTest, "StringifiedValue [datatype=STRING, value=42]");
        assertNotEquals(underTest, PrimitiveDatatype.STRING);
    }

    @Test
    public void equalsShouldDetectDifferingDatatype() {
        StringifiedValue left = stringified(PrimitiveDatatype.STRING, "42", SETTER_METHOD, true);
        StringifiedValue right = stringified(PrimitiveDatatype.CODE, "42", SETTER_METHOD, true);

        assertNotEquals(left, right);
        assertNotEquals(right, left);
    }

    @Test
    public void equalsShouldDetectDifferingValue() {
        StringifiedValue left = stringified(PrimitiveDatatype.INTEGER, "42", SETTER_METHOD, true);
        StringifiedValue right = stringified(PrimitiveDatatype.INTEGER, "43", SETTER_METHOD, true);

        assertNotEquals(left, right);
    }

    @Test
    public void equalsShouldDetectDifferingSetterMethod() {
        StringifiedValue left = stringified(PrimitiveDatatype.STRING, "42", "setValue", true);
        StringifiedValue right = stringified(PrimitiveDatatype.STRING, "42", "withValue", true);

        assertNotEquals(left, right);
    }

    @Test
    public void equalsShouldDetectDifferingLiteralFlag() {
        StringifiedValue literal = stringified(PrimitiveDatatype.INTEGER, "42", SETTER_METHOD, true);
        StringifiedValue quoted = stringified(PrimitiveDatatype.INTEGER, "42", SETTER_METHOD, false);

        assertNotEquals(literal, quoted);
        assertNotEquals(quoted, literal);
    }

    @Test
    public void equalsShouldDistinguishNullFromNonNullProperty() {
        StringifiedValue withValue = stringified(PrimitiveDatatype.STRING, "42", SETTER_METHOD, true);
        StringifiedValue withoutValue = stringified(PrimitiveDatatype.STRING, null, SETTER_METHOD, true);

        assertNotEquals(withValue, withoutValue);
        assertNotEquals(withoutValue, withValue);
    }

    @Test
    public void twoEmptyInstancesShouldBeEqual() {
        StringifiedValue first = StringifiedValue.builder().build();
        StringifiedValue second = StringifiedValue.builder().build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    // ----------------------------------------------------------------------------------------
    // hashCode()
    // ----------------------------------------------------------------------------------------

    @Test
    public void hashCodeShouldBeConsistentAcrossInvocations() {
        StringifiedValue underTest = completeValue();

        assertEquals(underTest.hashCode(), underTest.hashCode());
    }

    @Test
    public void hashCodeShouldBeEqualForEqualObjects() {
        assertEquals(completeValue().hashCode(), completeValue().hashCode());
        assertEquals(
                stringified(PrimitiveDatatype.URL, "https://fhlintstone.de", SETTER_METHOD, false).hashCode(),
                stringified(PrimitiveDatatype.URL, "https://fhlintstone.de", SETTER_METHOD, false).hashCode());
    }

    @Test
    public void hashCodeShouldNotFailForAnEmptyInstance() {
        StringifiedValue underTest = StringifiedValue.builder().build();

        assertNotNull(Integer.valueOf(underTest.hashCode()));
        assertEquals(underTest.hashCode(), StringifiedValue.builder().build().hashCode());
    }
}
