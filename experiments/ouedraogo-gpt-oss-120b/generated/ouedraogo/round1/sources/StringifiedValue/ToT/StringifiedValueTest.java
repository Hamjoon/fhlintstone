package de.fhlintstone.accessors.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringifiedValueTest {

    /**
     * Typical use case – build a fully populated instance and verify that all
     * generated getters return the supplied values and that {@code toString()}
     * contains the expected fragments.
     */
    @Test
    public void builderCreatesFullyPopulatedInstance() {
        // arrange
        PrimitiveDatatype datatype = PrimitiveDatatype.STRING;
        String value = "example";
        String setterMethod = "setExample";
        boolean literal = true;

        // act
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(datatype)
                .withValue(value)
                .withSetterMethod(setterMethod)
                .withLiteral(literal)
                .build();

        // assert – getters
        assertThat(sv.getDatatype(), is(datatype));
        assertThat(sv.getValue(), is(value));
        assertThat(sv.getSetterMethod(), is(setterMethod));
        assertThat(sv.isLiteral(), is(literal));

        // assert – toString format
        String asString = sv.toString();
        assertThat(asString, startsWith("StringifiedValue [datatype="));
        assertThat(asString, containsString(datatype.toString()));
        assertThat(asString, containsString(value));
        assertThat(asString, endsWith("]"));
    }

    /**
     * Edge case – all optional fields are {@code null} (builder does not enforce
     * non‑null values). The object should still be created, getters should
     * return {@code null} (or {@code false} for the primitive flag) and
     * {@code toString()} must gracefully handle the {@code null} values.
     */
    @Test
    public void builderAllowsNullFields() {
        // act
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(null)
                .withValue(null)
                .withSetterMethod(null)
                .withLiteral(false)
                .build();

        // assert – getters return null / false
        assertNull(sv.getDatatype());
        assertNull(sv.getValue());
        assertNull(sv.getSetterMethod());
        assertFalse(sv.isLiteral());

        // assert – toString does not throw NPE and contains the literal "null"
        String asString = sv.toString();
        assertThat(asString, containsString("datatype=null"));
        assertThat(asString, containsString("value=null"));
    }

    /**
     * Equality contract – two instances built with identical field values must be
     * equal and have identical hash codes. Changing any single field must break
     * equality.
     */
    @Test
    public void equalsAndHashCodeBehaviour() {
        // base instance
        StringifiedValue base = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue("42")
                .withSetterMethod("setNumber")
                .withLiteral(true)
                .build();

        // identical copy
        StringifiedValue copy = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue("42")
                .withSetterMethod("setNumber")
                .withLiteral(true)
                .build();

        // different instances – each field differs once
        StringifiedValue diffDatatype = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.DECIMAL)
                .withValue("42")
                .withSetterMethod("setNumber")
                .withLiteral(true)
                .build();

        StringifiedValue diffValue = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue("43")
                .withSetterMethod("setNumber")
                .withLiteral(true)
                .build();

        StringifiedValue diffSetter = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue("42")
                .withSetterMethod("setOther")
                .withLiteral(true)
                .build();

        StringifiedValue diffLiteral = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue("42")
                .withSetterMethod("setNumber")
                .withLiteral(false)
                .build();

        // equality checks
        assertEquals(base, copy);
        assertEquals(base.hashCode(), copy.hashCode());

        assertNotEquals(base, diffDatatype);
        assertNotEquals(base, diffValue);
        assertNotEquals(base, diffSetter);
        assertNotEquals(base, diffLiteral);
    }

    /**
     * Verify that the generated {@code isLiteral()} accessor follows Java bean
     * naming conventions for boolean fields (i.e., {@code isLiteral()} rather than
     * {@code getLiteral()}).
     */
    @Test
    public void booleanGetterNaming() {
        StringifiedValue trueLiteral = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.BOOLEAN)
                .withValue("true")
                .withSetterMethod("setFlag")
                .withLiteral(true)
                .build();

        StringifiedValue falseLiteral = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.BOOLEAN)
                .withValue("false")
                .withSetterMethod("setFlag")
                .withLiteral(false)
                .build();

        assertTrue(trueLiteral.isLiteral());
        assertFalse(falseLiteral.isLiteral());
    }
}
