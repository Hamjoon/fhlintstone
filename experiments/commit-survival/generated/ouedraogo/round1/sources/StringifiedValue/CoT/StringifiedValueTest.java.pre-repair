/*
 * Unit tests for de.fhlintstone.accessors.model.StringifiedValue
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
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
 * Comprehensive JUnit 4 test suite for {@link StringifiedValue}.
 *
 * The class under test is a Lombok generated immutable value object
 * (@Builder(setterPrefix = "with"), @Getter, @EqualsAndHashCode) with a
 * hand written toString() implementation.
 */
public class StringifiedValueTest {

    private static final String SETTER_METHOD = "setValue";
    private static final String PLAIN_VALUE = "42";

    /** Small fixture factory - the class has no public constructor. */
    private static StringifiedValue newValue(PrimitiveDatatype datatype,
                                             String value,
                                             String setterMethod,
                                             boolean literal) {
        return StringifiedValue.builder()
                .withDatatype(datatype)
                .withValue(value)
                .withSetterMethod(setterMethod)
                .withLiteral(literal)
                .build();
    }

    // ------------------------------------------------------------------
    // 1. Basic functionality
    // ------------------------------------------------------------------

    @Test
    public void builderPopulatesEveryProperty() {
        StringifiedValue cut = newValue(PrimitiveDatatype.INTEGER, PLAIN_VALUE, SETTER_METHOD, true);

        assertEquals(PrimitiveDatatype.INTEGER, cut.getDatatype());
        assertEquals(PLAIN_VALUE, cut.getValue());
        assertEquals(SETTER_METHOD, cut.getSetterMethod());
        assertTrue(cut.isLiteral());
    }

    @Test
    public void literalFlagCanBeFalse() {
        StringifiedValue cut = newValue(PrimitiveDatatype.STRING, "\"42\"", SETTER_METHOD, false);

        assertFalse(cut.isLiteral());
        assertEquals("\"42\"", cut.getValue());
    }

    @Test
    public void literalDefaultsToFalseWhenNeverSet() {
        StringifiedValue cut = StringifiedValue.builder()
                .withValue(PLAIN_VALUE)
                .build();

        assertFalse("primitive boolean must default to false", cut.isLiteral());
    }

    @Test
    public void gettersReturnTheVerySameReferences() {
        String value = new String("42");
        String setter = new String("setValue");
        StringifiedValue cut = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.DECIMAL)
                .withValue(value)
                .withSetterMethod(setter)
                .withLiteral(true)
                .build();

        assertSame(PrimitiveDatatype.DECIMAL, cut.getDatatype());
        assertSame(value, cut.getValue());
        assertSame(setter, cut.getSetterMethod());
    }

    @Test
    public void toStringUsesTheDocumentedFormat() {
        StringifiedValue cut = newValue(PrimitiveDatatype.BOOLEAN, "true", SETTER_METHOD, true);

        assertEquals("StringifiedValue [datatype=BOOLEAN, value=true]", cut.toString());
    }

    @Test
    public void toStringExposesDatatypeAndValueOnly() {
        StringifiedValue cut = newValue(PrimitiveDatatype.CODE, "active", "setCode", true);
        String representation = cut.toString();

        assertThat(representation, containsString("datatype=CODE"));
        assertThat(representation, containsString("value=active"));
        assertThat(representation, not(containsString("setCode")));
        assertThat(representation, not(containsString("literal")));
        assertThat(representation, not(containsString("true")));
    }

    @Test
    public void equalInstancesShareAHASHCode() {
        StringifiedValue first = newValue(PrimitiveDatatype.URL, "http://x", SETTER_METHOD, false);
        StringifiedValue second = newValue(PrimitiveDatatype.URL, "http://x", SETTER_METHOD, false);

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first.hashCode(), first.hashCode());
    }

    // ------------------------------------------------------------------
    // 2. Builder behaviour
    // ------------------------------------------------------------------

    @Test
    public void builderSettersReturnTheSameBuilderInstance() {
        StringifiedValue.StringifiedValueBuilder builder = StringifiedValue.builder();

        assertSame(builder, builder.withDatatype(PrimitiveDatatype.ID));
        assertSame(builder, builder.withValue("id"));
        assertSame(builder, builder.withSetterMethod("setId"));
        assertSame(builder, builder.withLiteral(true));

        StringifiedValue cut = builder.build();
        assertNotNull(cut);
        assertEquals(PrimitiveDatatype.ID, cut.getDatatype());
        assertEquals("id", cut.getValue());
        assertEquals("setId", cut.getSetterMethod());
        assertTrue(cut.isLiteral());
    }

    @Test
    public void builderWithoutAnyCallProducesAnEmptyValueObject() {
        StringifiedValue cut = StringifiedValue.builder().build();

        assertNull(cut.getDatatype());
        assertNull(cut.getValue());
        assertNull(cut.getSetterMethod());
        assertFalse(cut.isLiteral());
    }

    @Test
    public void buildingTwiceFromTheSameBuilderYieldsEqualButDistinctObjects() {
        StringifiedValue.StringifiedValueBuilder builder = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.UUID)
                .withValue("d290ee16-27aa-4c99-9ba9-8d1a0c3ad6f5")
                .withSetterMethod("setId")
                .withLiteral(false);

        StringifiedValue first = builder.build();
        StringifiedValue second = builder.build();

        assertNotSame(first, second);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void laterBuilderChangesDoNotAffectAlreadyBuiltValues() {
        StringifiedValue.StringifiedValueBuilder builder = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue("first");

        StringifiedValue beforeChange = builder.build();
        builder.withValue("second");
        StringifiedValue afterChange = builder.build();

        assertEquals("first", beforeChange.getValue());
        assertEquals("second", afterChange.getValue());
        assertNotEquals(beforeChange, afterChange);
    }

    // ------------------------------------------------------------------
    // 3. toString() edge cases
    // ------------------------------------------------------------------

    @Test
    public void toStringRendersNullDatatypeAsTextNull() {
        StringifiedValue cut = StringifiedValue.builder().withValue(PLAIN_VALUE).build();

        assertEquals("StringifiedValue [datatype=null, value=42]", cut.toString());
    }

    @Test
    public void toStringRendersNullValueAsTextNull() {
        StringifiedValue cut = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.DATE)
                .build();

        assertEquals("StringifiedValue [datatype=DATE, value=null]", cut.toString());
    }

    @Test
    public void toStringWithEverythingNullDoesNotThrow() {
        StringifiedValue cut = StringifiedValue.builder().build();

        assertEquals("StringifiedValue [datatype=null, value=null]", cut.toString());
        assertNotNull(cut.toString());
    }

    @Test
    public void toStringAcceptsEmptyValue() {
        StringifiedValue cut = newValue(PrimitiveDatatype.STRING, "", SETTER_METHOD, false);

        assertEquals("StringifiedValue [datatype=STRING, value=]", cut.toString());
    }

    @Test
    public void toStringKeepsSpecialCharactersUnescaped() {
        String tricky = "]\" , \\ \n\t[ ";
        StringifiedValue cut = newValue(PrimitiveDatatype.MARKDOWN, tricky, "setMarkdown", false);

        assertEquals("StringifiedValue [datatype=MARKDOWN, value=" + tricky + "]", cut.toString());
    }

    @Test
    public void toStringKeepsWhitespaceOfTheValue() {
        StringifiedValue cut = newValue(PrimitiveDatatype.STRING, "  padded  ", SETTER_METHOD, false);

        assertEquals("StringifiedValue [datatype=STRING, value=  padded  ]", cut.toString());
    }

    @Test
    public void toStringHandlesUnicodeValue() {
        String unicode = "äöüß – 日本語 \uD83D\uDE00";
        StringifiedValue cut = newValue(PrimitiveDatatype.STRING, unicode, SETTER_METHOD, false);

        assertEquals("StringifiedValue [datatype=STRING, value=" + unicode + "]", cut.toString());
    }

    @Test
    public void toStringHandlesAVeryLongValue() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10000; i++) {
            sb.append('x');
        }
        String longValue = sb.toString();

        StringifiedValue cut = newValue(PrimitiveDatatype.MARKDOWN, longValue, SETTER_METHOD, false);

        assertEquals("StringifiedValue [datatype=MARKDOWN, value=" + longValue + "]", cut.toString());
        assertThat(cut.getValue(), is(equalTo(longValue)));
    }

    @Test
    public void toStringDistinguishesQuotedFromUnquotedRepresentation() {
        StringifiedValue literal = newValue(PrimitiveDatatype.INTEGER64, "42", SETTER_METHOD, true);
        StringifiedValue quoted = newValue(PrimitiveDatatype.INTEGER64, "\"42\"", SETTER_METHOD, false);

        assertEquals("StringifiedValue [datatype=INTEGER64, value=42]", literal.toString());
        assertEquals("StringifiedValue [datatype=INTEGER64, value=\"42\"]", quoted.toString());
        assertNotEquals(literal, quoted);
    }

    // ------------------------------------------------------------------
    // 4. equals() / hashCode() edge cases
    // ------------------------------------------------------------------

    @Test
    public void equalsIsReflexive() {
        StringifiedValue cut = newValue(PrimitiveDatatype.TIME, "12:00:00", SETTER_METHOD, false);

        assertEquals(cut, cut);
        assertEquals(cut.hashCode(), cut.hashCode());
    }

    @Test
    public void equalsIsNullSafe() {
        StringifiedValue cut = newValue(PrimitiveDatatype.TIME, "12:00:00", SETTER_METHOD, false);

        assertFalse(cut.equals(null));
        assertNotEquals(null, cut);
    }

    @Test
    public void equalsRejectsForeignTypes() {
        StringifiedValue cut = newValue(PrimitiveDatatype.TIME, "12:00:00", SETTER_METHOD, false);

        assertFalse(cut.equals(new Object()));
        assertFalse(cut.equals("StringifiedValue [datatype=TIME, value=12:00:00]"));
    }

    @Test
    public void equalsIsSymmetric() {
        StringifiedValue a = newValue(PrimitiveDatatype.OID, "1.2.3", SETTER_METHOD, true);
        StringifiedValue b = newValue(PrimitiveDatatype.OID, "1.2.3", SETTER_METHOD, true);

        assertEquals(a, b);
        assertEquals(b, a);
    }

    @Test
    public void equalsIsTransitive() {
        StringifiedValue a = newValue(PrimitiveDatatype.INSTANT, "2025-01-01T00:00:00Z", SETTER_METHOD, true);
        StringifiedValue b = newValue(PrimitiveDatatype.INSTANT, "2025-01-01T00:00:00Z", SETTER_METHOD, true);
        StringifiedValue c = newValue(PrimitiveDatatype.INSTANT, "2025-01-01T00:00:00Z", SETTER_METHOD, true);

        assertEquals(a, b);
        assertEquals(b, c);
        assertEquals(a, c);
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());
    }

    @Test
    public void differentValueBreaksEquality() {
        StringifiedValue a = newValue(PrimitiveDatatype.POSITIVEINT, "1", SETTER_METHOD, false);
        StringifiedValue b = newValue(PrimitiveDatatype.POSITIVEINT, "2", SETTER_METHOD, false);

        assertNotEquals(a, b);
        assertNotEquals(b, a);
    }

    @Test
    public void differentDatatypeBreaksEquality() {
        StringifiedValue a = newValue(PrimitiveDatatype.UNSIGNEDINT, "1", SETTER_METHOD, false);
        StringifiedValue b = newValue(PrimitiveDatatype.INTEGER, "1", SETTER_METHOD, false);

        assertNotEquals(a, b);
    }

    @Test
    public void differentSetterMethodBreaksEquality() {
        StringifiedValue a = newValue(PrimitiveDatatype.URI, "uri", "setUri", false);
        StringifiedValue b = newValue(PrimitiveDatatype.URI, "uri", "setValue", false);

        assertNotEquals(a, b);
    }

    @Test
    public void differentLiteralFlagBreaksEquality() {
        StringifiedValue literal = newValue(PrimitiveDatatype.DATETIME, "2025-01-01", SETTER_METHOD, true);
        StringifiedValue nonLiteral = newValue(PrimitiveDatatype.DATETIME, "2025-01-01", SETTER_METHOD, false);

        assertNotEquals(literal, nonLiteral);
        assertNotEquals(nonLiteral, literal);
    }

    @Test
    public void nullVsNonNullFieldBreaksEquality() {
        StringifiedValue withValue = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue("v")
                .build();
        StringifiedValue withoutValue = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .build();

        assertNotEquals(withValue, withoutValue);
        assertNotEquals(withoutValue, withValue);

        StringifiedValue withSetter = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue("v")
                .withSetterMethod("setValue")
                .build();
        StringifiedValue withoutSetter = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue("v")
                .build();

        assertNotEquals(withSetter, withoutSetter);
    }

    @Test
    public void everyPrimitiveDatatypeIsSupportedByTheBuilder() {
        PrimitiveDatatype[] datatypes = PrimitiveDatatype.values();
        assertTrue("the enum must expose constants", datatypes.length > 0);

        for (PrimitiveDatatype datatype : datatypes) {
            StringifiedValue cut = newValue(datatype, "v", SETTER_METHOD, false);

            assertEquals(datatype, cut.getDatatype());
            assertThat(cut.getDatatype(), not(nullValue()));
            assertNotNull(cut.toString());
            assertEquals("StringifiedValue [datatype=" + datatype.name() + ", value=v]", cut.toString());
        }
    }

    @Test
    public void everyPairOfDistinctDatatypesYieldsUnequalValues() {
        PrimitiveDatatype[] datatypes = PrimitiveDatatype.values();

        for (int i = 0; i < datatypes.length; i++) {
            for (int j = i + 1; j < datatypes.length; j++) {
                StringifiedValue a = newValue(datatypes[i], "same", SETTER_METHOD, false);
                StringifiedValue b = newValue(datatypes[j], "same", SETTER_METHOD, false);

                assertNotEquals("unexpected equality of " + datatypes[i] + " and " + datatypes[j], a, b);
                assertNotEquals(b, a);
            }
        }
    }

    @Test
    public void valueObjectIsUsableAsAMapKeyAfterRebuild() {
        StringifiedValue first = newValue(PrimitiveDatatype.CANONICAL, "1.0", SETTER_METHOD, false);
        StringifiedValue rebuilt = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.CANONICAL)
                .withValue("1.0")
                .withSetterMethod(SETTER_METHOD)
                .withLiteral(false)
                .build();

        assertEquals(first, rebuilt);
        assertEquals(first.hashCode(), rebuilt.hashCode());
    }
}
