package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringifiedValueTest {

    private static StringifiedValue newValue(final PrimitiveDatatype datatype,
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

    // ------------------------------------------------------------------
    // Builder / getters
    // ------------------------------------------------------------------

    @Test
    public void testBuilderSetsAllProperties() {
        final StringifiedValue cut = newValue(PrimitiveDatatype.DECIMAL, "42", "setValue", true);

        assertThat(cut.getDatatype(), Matchers.is(PrimitiveDatatype.DECIMAL));
        assertThat(cut.getValue(), Matchers.is("42"));
        assertThat(cut.getSetterMethod(), Matchers.is("setValue"));
        assertThat(cut.isLiteral(), Matchers.is(true));
    }

    @Test
    public void testBuilderWithLiteralFalse() {
        final StringifiedValue cut = newValue(PrimitiveDatatype.STRING, "\"text\"", "setText", false);

        assertThat(cut.getDatatype(), Matchers.is(PrimitiveDatatype.STRING));
        assertThat(cut.getValue(), Matchers.is("\"text\""));
        assertThat(cut.getSetterMethod(), Matchers.is("setText"));
        assertThat(cut.isLiteral(), Matchers.is(false));
    }

    @Test
    public void testBuilderDefaultsWhenNothingIsSet() {
        final StringifiedValue cut = StringifiedValue.builder().build();

        assertThat(cut.getDatatype(), Matchers.nullValue());
        assertThat(cut.getValue(), Matchers.nullValue());
        assertThat(cut.getSetterMethod(), Matchers.nullValue());
        assertThat(cut.isLiteral(), Matchers.is(false));
    }

    @Test
    public void testBuilderAllowsPartialConfiguration() {
        final StringifiedValue cut = StringifiedValue.builder()
                .withValue("only-value")
                .build();

        assertThat(cut.getValue(), Matchers.is("only-value"));
        assertThat(cut.getDatatype(), Matchers.nullValue());
        assertThat(cut.getSetterMethod(), Matchers.nullValue());
        assertThat(cut.isLiteral(), Matchers.is(false));
    }

    @Test
    public void testBuilderChainingKeepsLastValue() {
        final StringifiedValue cut = StringifiedValue.builder()
                .withValue("first")
                .withValue("second")
                .withDatatype(PrimitiveDatatype.INTEGER64)
                .withValue("third")
                .withSetterMethod("setXsiType")
                .withLiteral(true)
                .withLiteral(false)
                .build();

        assertThat(cut.getDatatype(), Matchers.is(PrimitiveDatatype.INTEGER64));
        assertThat(cut.getValue(), Matchers.is("third"));
        assertThat(cut.getSetterMethod(), Matchers.is("setXsiType"));
        assertThat(cut.isLiteral(), Matchers.is(false));
    }

    @Test
    public void testBuilderSupportsNullValues() {
        final StringifiedValue cut = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.URI)
                .withValue(null)
                .withSetterMethod(null)
                .withLiteral(true)
                .build();

        assertThat(cut.getDatatype(), Matchers.is(PrimitiveDatatype.URI));
        assertThat(cut.getValue(), Matchers.nullValue());
        assertThat(cut.getSetterMethod(), Matchers.nullValue());
        assertThat(cut.isLiteral(), Matchers.is(true));
    }

    @Test
    public void testBuilderSupportsEmptyStrings() {
        final StringifiedValue cut = newValue(PrimitiveDatatype.ID, "", "", true);

        assertThat(cut.getValue(), Matchers.is(""));
        assertThat(cut.getSetterMethod(), Matchers.is(""));
        assertThat(cut.isLiteral(), Matchers.is(true));
    }

    @Test
    public void testEveryDatatypeCanBeUsed() {
        for (final PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            final StringifiedValue cut = newValue(datatype, "v", "set" + datatype.name(), false);
            assertThat(cut.getDatatype(), Matchers.is(datatype));
        }
        assertThat(PrimitiveDatatype.values().length, Matchers.greaterThan(0));
    }

    @Test
    public void testEachBuildCallCreatesIndependentInstances() {
        final StringifiedValue first = StringifiedValue.builder().withValue("a").build();
        final StringifiedValue second = StringifiedValue.builder().withValue("b").build();

        assertThat(first.getValue(), Matchers.is("a"));
        assertThat(second.getValue(), Matchers.is("b"));
        assertThat(first, Matchers.not(Matchers.sameInstance(second)));
        assertThat(first, Matchers.not(Matchers.equalTo(second)));
    }

    // ------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualityIsReflexive() {
        final StringifiedValue cut = newValue(PrimitiveDatatype.DATE, "2025-01-01", "setValue", true);

        assertThat(cut, Matchers.equalTo(cut));
        assertThat(cut.equals(cut), Matchers.is(true));
    }

    @Test
    public void testEqualObjectsAreEqualAndHaveSameHashCode() {
        final StringifiedValue one = newValue(PrimitiveDatatype.URL, "http://example.org", "setValueUrl", false);
        final StringifiedValue two = newValue(PrimitiveDatatype.URL, "http://example.org", "setValueUrl", false);

        assertThat(one, Matchers.equalTo(two));
        assertThat(two, Matchers.equalTo(one));
        assertThat(one.hashCode(), Matchers.is(two.hashCode()));
    }

    @Test
    public void testNotEqualToNull() {
        final StringifiedValue cut = newValue(PrimitiveDatatype.BOOLEAN, "true", "setValueBoolean", true);

        assertThat(cut.equals(null), Matchers.is(false));
    }

    @Test
    public void testNotEqualToOtherType() {
        final StringifiedValue cut = newValue(PrimitiveDatatype.CODE, "active", "setValueCode", true);

        assertThat(cut.equals("active"), Matchers.is(false));
        assertThat(cut.equals(new Object()), Matchers.is(false));
    }

    @Test
    public void testDifferentDatatypeMeansNotEqual() {
        final StringifiedValue one = newValue(PrimitiveDatatype.STRING, "x", "setValue", true);
        final StringifiedValue two = newValue(PrimitiveDatatype.MARKDOWN, "x", "setValue", true);

        assertThat(one, Matchers.not(Matchers.equalTo(two)));
    }

    @Test
    public void testDifferentValueMeansNotEqual() {
        final StringifiedValue one = newValue(PrimitiveDatatype.STRING, "x", "setValue", true);
        final StringifiedValue two = newValue(PrimitiveDatatype.STRING, "y", "setValue", true);

        assertThat(one, Matchers.not(Matchers.equalTo(two)));
    }

    @Test
    public void testDifferentSetterMethodMeansNotEqual() {
        final StringifiedValue one = newValue(PrimitiveDatatype.OID, "1.2.3", "setValueOid", false);
        final StringifiedValue two = newValue(PrimitiveDatatype.OID, "1.2.3", "addValueOid", false);

        assertThat(one, Matchers.not(Matchers.equalTo(two)));
    }

    @Test
    public void testDifferentLiteralFlagMeansNotEqual() {
        final StringifiedValue literal = newValue(PrimitiveDatatype.POSITIVEINT, "7", "setValuePositiveInt", true);
        final StringifiedValue string = newValue(PrimitiveDatatype.POSITIVEINT, "7", "setValuePositiveInt", false);

        assertThat(literal, Matchers.not(Matchers.equalTo(string)));
        assertThat(string, Matchers.not(Matchers.equalTo(literal)));
    }

    @Test
    public void testNullVsEmptyValueAreNotEqual() {
        final StringifiedValue withNull = newValue(PrimitiveDatatype.CANONICAL, null, "setValueCanonical", true);
        final StringifiedValue withEmpty = newValue(PrimitiveDatatype.CANONICAL, "", "setValueCanonical", true);

        assertThat(withNull, Matchers.not(Matchers.equalTo(withEmpty)));
    }

    @Test
    public void testEqualityHandlesNullFields() {
        final StringifiedValue empty = StringifiedValue.builder().build();
        final StringifiedValue emptyAgain = StringifiedValue.builder().build();
        final StringifiedValue withValue = StringifiedValue.builder().withValue("v").build();

        assertThat(empty, Matchers.equalTo(emptyAgain));
        assertThat(empty.hashCode(), Matchers.is(emptyAgain.hashCode()));
        assertThat(empty, Matchers.not(Matchers.equalTo(withValue)));
    }

    // ------------------------------------------------------------------
    // toString
    // ------------------------------------------------------------------

    @Test
    public void testToStringContainsDatatypeAndValue() {
        final StringifiedValue cut = newValue(PrimitiveDatatype.DATETIME, "2025-03-04T05:06:07Z", "setValueDateTime", true);

        assertThat(cut.toString(), Matchers.is("StringifiedValue [datatype=DATETIME, value=2025-03-04T05:06:07Z]"));
    }

    @Test
    public void testToStringUsesDatatypeName() {
        final StringifiedValue cut = newValue(PrimitiveDatatype.UUID, "d290f1ee-6c54-4b01-90e6-d701748f0851", "setValueUuid", false);

        assertThat(cut.toString(),
                Matchers.is("StringifiedValue [datatype=" + PrimitiveDatatype.UUID + ", value=d290f1ee-6c54-4b01-90e6-d701748f0851]"));
    }

    @Test
    public void testToStringIgnoresSetterMethodAndLiteralFlag() {
        final StringifiedValue literal = newValue(PrimitiveDatatype.TIME, "12:00:00", "setValueTime", true);
        final StringifiedValue quoted = newValue(PrimitiveDatatype.TIME, "12:00:00", "setValueTime", false);

        assertThat(literal.toString(), Matchers.is(quoted.toString()));
    }

    @Test
    public void testToStringWithEmptyValue() {
        final StringifiedValue cut = newValue(PrimitiveDatatype.BASE64BINARY, "", "setValueBase64Binary", true);

        assertThat(cut.toString(), Matchers.is("StringifiedValue [datatype=BASE64BINARY, value=]"));
    }

    @Test
    public void testToStringWithNullFields() {
        final StringifiedValue cut = StringifiedValue.builder().build();

        assertThat(cut.toString(), Matchers.is("StringifiedValue [datatype=null, value=null]"));
    }

    @Test
    public void testToStringWithOnlyValue() {
        final StringifiedValue cut = StringifiedValue.builder().withValue("plain").build();

        assertThat(cut.toString(), Matchers.is("StringifiedValue [datatype=null, value=plain]"));
    }

    @Test
    public void testToStringIsStableForEqualInstances() {
        final StringifiedValue one = newValue(PrimitiveDatatype.INTEGER, "42", "setValueInteger", true);
        final StringifiedValue two = newValue(PrimitiveDatatype.INTEGER, "42", "setValueInteger", true);

        assertThat(one, Matchers.equalTo(two));
        assertThat(one.toString(), Matchers.is(two.toString()));
    }
}
