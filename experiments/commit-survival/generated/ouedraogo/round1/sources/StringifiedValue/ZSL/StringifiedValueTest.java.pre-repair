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
package de.fhlintstone.accessors.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link StringifiedValue}.
 */
public class StringifiedValueTest {

    private static final String VALUE = "42";
    private static final String SETTER_METHOD = "setValue";

    // ------------------------------------------------------------------
    // Builder / construction
    // ------------------------------------------------------------------

    @Test
    public void testBuilderCreatesFullyInitializedInstance() {
        StringifiedValue cut = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue(VALUE)
                .withSetterMethod(SETTER_METHOD)
                .withLiteral(true)
                .build();

        assertNotNull(cut);
        assertSame(PrimitiveDatatype.INTEGER, cut.getDatatype());
        assertEquals(VALUE, cut.getValue());
        assertEquals(SETTER_METHOD, cut.getSetterMethod());
        assertTrue(cut.isLiteral());
    }

    @Test
    public void testBuilderWithoutArgumentsLeavesDefaults() {
        StringifiedValue cut = StringifiedValue.builder().build();

        assertNotNull(cut);
        assertNull(cut.getDatatype());
        assertNull(cut.getValue());
        assertNull(cut.getSetterMethod());
        assertFalse("literal must default to false", cut.isLiteral());
    }

    @Test
    public void testBuilderReturnsNewInstanceOnEveryBuildCall() {
        StringifiedValue first = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue(VALUE)
                .withSetterMethod(SETTER_METHOD)
                .withLiteral(false)
                .build();
        StringifiedValue second = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue(VALUE)
                .withSetterMethod(SETTER_METHOD)
                .withLiteral(false)
                .build();

        assertNotSame(first, second);
        assertEquals(first, second);
    }

    @Test
    public void testBuilderSetterMethodsReturnUsableBuilder() {
        StringifiedValue cut = StringifiedValue.builder()
                .withLiteral(true)
                .withSetterMethod("getValueAsString")
                .withValue("hello \"world\"")
                .withDatatype(PrimitiveDatatype.CODE)
                .build();

        assertTrue(cut.isLiteral());
        assertEquals("getValueAsString", cut.getSetterMethod());
        assertEquals("hello \"world\"", cut.getValue());
        assertSame(PrimitiveDatatype.CODE, cut.getDatatype());
    }

    @Test
    public void testBuilderAllowsOverwritingPreviouslySetProperty() {
        StringifiedValue cut = StringifiedValue.builder()
                .withValue("first")
                .withValue("second")
                .withLiteral(true)
                .withLiteral(false)
                .build();

        assertEquals("second", cut.getValue());
        assertFalse(cut.isLiteral());
    }

    @Test
    public void testBuilderAcceptsExplicitlyNullProperties() {
        StringifiedValue cut = StringifiedValue.builder()
                .withDatatype(null)
                .withValue(null)
                .withSetterMethod(null)
                .withLiteral(false)
                .build();

        assertNull(cut.getDatatype());
        assertNull(cut.getValue());
        assertNull(cut.getSetterMethod());
        assertFalse(cut.isLiteral());
    }

    // ------------------------------------------------------------------
    // Getters
    // ------------------------------------------------------------------

    @Test
    public void testGetterReturnsExactlyTheBuiltValue() {
        StringifiedValue cut = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.DATETIME)
                .withValue("2025-01-01T00:00:00Z")
                .withSetterMethod("setValidFrom")
                .withLiteral(true)
                .build();

        assertSame(PrimitiveDatatype.DATETIME, cut.getDatatype());
        assertEquals("2025-01-01T00:00:00Z", cut.getValue());
        assertEquals("setValidFrom", cut.getSetterMethod());
        assertTrue(cut.isLiteral());
    }

    @Test
    public void testGetterWorksForAllPrimitiveDatatypes() {
        for (PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            StringifiedValue cut = StringifiedValue.builder()
                    .withDatatype(datatype)
                    .withValue(datatype.name())
                    .withSetterMethod("set" + datatype.name())
                    .withLiteral(true)
                    .build();

            assertSame(datatype, cut.getDatatype());
            assertEquals(datatype.name(), cut.getValue());
            assertEquals("set" + datatype.name(), cut.getSetterMethod());
            assertTrue(cut.isLiteral());
        }
    }

    @Test
    public void testEmptyStringsArePreserved() {
        StringifiedValue cut = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue("")
                .withSetterMethod("")
                .withLiteral(false)
                .build();

        assertEquals("", cut.getValue());
        assertEquals("", cut.getSetterMethod());
    }

    // ------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        StringifiedValue cut = createDefault();

        assertEquals(cut, cut);
    }

    @Test
    public void testEqualsIsNullReturnsFalse() {
        StringifiedValue cut = createDefault();

        assertNotEquals(null, cut);
        assertFalse(cut.equals(null));
    }

    @Test
    public void testEqualsWithOtherTypeReturnsFalse() {
        StringifiedValue cut = createDefault();

        assertFalse(cut.equals(new Object()));
        assertFalse(cut.equals(VALUE));
    }

    @Test
    public void testTwoInstancesWithSamePropertiesAreEqual() {
        StringifiedValue left = createDefault();
        StringifiedValue right = createDefault();

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left.hashCode(), right.hashCode());
    }

    @Test
    public void testEqualityIsTransitive() {
        StringifiedValue first = createDefault();
        StringifiedValue second = createDefault();
        StringifiedValue third = createDefault();

        assertEquals(first, second);
        assertEquals(second, third);
        assertEquals(first, third);
    }

    @Test
    public void testDifferentValueMakesInstancesUnequal() {
        StringifiedValue left = createDefault();
        StringifiedValue right = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue("43")
                .withSetterMethod(SETTER_METHOD)
                .withLiteral(true)
                .build();

        assertNotEquals(left, right);
    }

    @Test
    public void testNullValueVersusNonNullValueMakesInstancesUnequal() {
        StringifiedValue withValue = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue(VALUE)
                .withSetterMethod(SETTER_METHOD)
                .withLiteral(true)
                .build();
        StringifiedValue withoutValue = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withSetterMethod(SETTER_METHOD)
                .withLiteral(true)
                .build();

        assertNotEquals(withValue, withoutValue);
        assertNotEquals(withoutValue, withValue);
    }

    @Test
    public void testDifferentDatatypeMakesInstancesUnequal() {
        StringifiedValue left = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue(VALUE)
                .withSetterMethod(SETTER_METHOD)
                .withLiteral(true)
                .build();
        StringifiedValue right = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER64)
                .withValue(VALUE)
                .withSetterMethod(SETTER_METHOD)
                .withLiteral(true)
                .build();

        assertNotEquals(left, right);
    }

    @Test
    public void testDifferentSetterMethodMakesInstancesUnequal() {
        StringifiedValue left = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue(VALUE)
                .withSetterMethod("setValue")
                .withLiteral(true)
                .build();
        StringifiedValue right = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue(VALUE)
                .withSetterMethod("setValueAsString")
                .withLiteral(true)
                .build();

        assertNotEquals(left, right);
    }

    @Test
    public void testDifferentLiteralFlagMakesInstancesUnequal() {
        StringifiedValue literal = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue(VALUE)
                .withSetterMethod(SETTER_METHOD)
                .withLiteral(true)
                .build();
        StringifiedValue notLiteral = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue(VALUE)
                .withSetterMethod(SETTER_METHOD)
                .withLiteral(false)
                .build();

        assertNotEquals(literal, notLiteral);
        assertNotEquals(notLiteral, literal);
    }

    @Test
    public void testHashCodeIsStableAcrossCalls() {
        StringifiedValue cut = createDefault();

        int firstHash = cut.hashCode();
        int secondHash = cut.hashCode();

        assertEquals(firstHash, secondHash);
    }

    @Test
    public void testEqualInstancesBuiltFromTheirOwnGettersAreEqual() {
        StringifiedValue original = createDefault();
        StringifiedValue rebuilt = StringifiedValue.builder()
                .withDatatype(original.getDatatype())
                .withValue(original.getValue())
                .withSetterMethod(original.getSetterMethod())
                .withLiteral(original.isLiteral())
                .build();

        assertEquals(original, rebuilt);
        assertEquals(original.hashCode(), rebuilt.hashCode());
    }

    // ------------------------------------------------------------------
    // toString
    // ------------------------------------------------------------------

    @Test
    public void testToStringContainsDatatypeAndValue() {
        StringifiedValue cut = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue(VALUE)
                .withSetterMethod(SETTER_METHOD)
                .withLiteral(true)
                .build();

        assertEquals("StringifiedValue [datatype=INTEGER, value=42]", cut.toString());
    }

    @Test
    public void testToStringIgnoresSetterMethodAndLiteralFlag() {
        StringifiedValue literal = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue(VALUE)
                .withSetterMethod("setAlpha")
                .withLiteral(true)
                .build();
        StringifiedValue nonLiteral = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue(VALUE)
                .withSetterMethod("setBeta")
                .withLiteral(false)
                .build();

        assertEquals(literal.toString(), nonLiteral.toString());
    }

    @Test
    public void testToStringWithNullDatatypeAndValue() {
        StringifiedValue cut = StringifiedValue.builder().build();

        assertEquals("StringifiedValue [datatype=null, value=null]", cut.toString());
    }

    @Test
    public void testToStringWithOnlyValue() {
        StringifiedValue cut = StringifiedValue.builder()
                .withValue("abc")
                .withLiteral(true)
                .build();

        assertEquals("StringifiedValue [datatype=null, value=abc]", cut.toString());
    }

    @Test
    public void testToStringStartsWithClassSimpleNameAndEndsWithBracket() {
        StringifiedValue cut = createDefault();
        String text = cut.toString();

        assertTrue(text.startsWith(StringifiedValue.class.getSimpleName()));
        assertTrue(text.endsWith("]"));
        assertTrue(text.contains("datatype="));
        assertTrue(text.contains("value="));
    }

    @Test
    public void testToStringForEveryDatatype() {
        for (PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            StringifiedValue cut = StringifiedValue.builder()
                    .withDatatype(datatype)
                    .withValue("v")
                    .build();

            assertEquals("StringifiedValue [datatype=" + datatype.name() + ", value=v]",
                    cut.toString());
        }
    }

    // ------------------------------------------------------------------
    // Helper
    // ------------------------------------------------------------------

    private StringifiedValue createDefault() {
        return StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue(VALUE)
                .withSetterMethod(SETTER_METHOD)
                .withLiteral(true)
                .build();
    }
}
