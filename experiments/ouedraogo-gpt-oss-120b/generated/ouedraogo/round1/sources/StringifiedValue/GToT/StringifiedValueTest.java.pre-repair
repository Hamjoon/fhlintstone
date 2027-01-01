package de.fhlintstone.accessors.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StringifiedValueTest {

    /* ----------------------------------------------------------------------
     * Basic getter tests – each field set via the builder and retrieved.
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetDatatype() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue("123")
                .withSetterMethod("setInt")
                .withLiteral(true)
                .build();

        assertEquals(PrimitiveDatatype.INTEGER, sv.getDatatype());
    }

    @Test
    public void testGetValue() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue("hello")
                .withSetterMethod("setString")
                .withLiteral(false)
                .build();

        assertEquals("hello", sv.getValue());
    }

    @Test
    public void testGetSetterMethod() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.BOOLEAN)
                .withValue("true")
                .withSetterMethod("setFlag")
                .withLiteral(true)
                .build();

        assertEquals("setFlag", sv.getSetterMethod());
    }

    @Test
    public void testIsLiteralTrue() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.DECIMAL)
                .withValue("3.14")
                .withSetterMethod("setDecimal")
                .withLiteral(true)
                .build();

        assertTrue(sv.isLiteral());
    }

    @Test
    public void testIsLiteralFalse() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.DECIMAL)
                .withValue("3.14")
                .withSetterMethod("setDecimal")
                .withLiteral(false)
                .build();

        assertFalse(sv.isLiteral());
    }

    /* ----------------------------------------------------------------------
     * toString() basic and edge‑case verification.
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringContainsFields() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.URI)
                .withValue("http://example.org")
                .withSetterMethod("setUri")
                .withLiteral(false)
                .build();

        String str = sv.toString();
        assertThat(str, containsString("datatype=" + PrimitiveDatatype.URI));
        assertThat(str, containsString("value=" + "http://example.org"));
    }

    @Test
    public void testToStringHandlesNullsGracefully() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(null)
                .withValue(null)
                .withSetterMethod(null)
                .withLiteral(false)
                .build();

        String str = sv.toString();
        // Expected pattern: "StringifiedValue [datatype=null, value=null]"
        assertThat(str, containsString("datatype=null"));
        assertThat(str, containsString("value=null"));
    }

    /* ----------------------------------------------------------------------
     * Builder edge‑case tests (null fields, default boolean).
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuilderWithAllNullsAndDefaultLiteral() {
        // literal not set → defaults to false
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(null)
                .withValue(null)
                .withSetterMethod(null)
                .build();

        assertNull(sv.getDatatype());
        assertNull(sv.getValue());
        assertNull(sv.getSetterMethod());
        assertFalse(sv.isLiteral()); // default primitive boolean value
    }

    @Test
    public void testBuilderCreatesDistinctInstances() {
        StringifiedValue sv1 = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue("1")
                .withSetterMethod("setInt")
                .withLiteral(true)
                .build();

        StringifiedValue sv2 = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue("1")
                .withSetterMethod("setInt")
                .withLiteral(true)
                .build();

        assertNotSame(sv1, sv2);
        assertEquals(sv1, sv2);
        assertEquals(sv1.hashCode(), sv2.hashCode());
    }

    @Test
    public void testEqualsAndHashCodeDifferentObjects() {
        StringifiedValue base = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue("foo")
                .withSetterMethod("setString")
                .withLiteral(false)
                .build();

        StringifiedValue diffDatatype = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.CODE)
                .withValue("foo")
                .withSetterMethod("setString")
                .withLiteral(false)
                .build();

        StringifiedValue diffValue = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue("bar")
                .withSetterMethod("setString")
                .withLiteral(false)
                .build();

        StringifiedValue diffSetter = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue("foo")
                .withSetterMethod("setOther")
                .withLiteral(false)
                .build();

        StringifiedValue diffLiteral = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue("foo")
                .withSetterMethod("setString")
                .withLiteral(true)
                .build();

        assertNotEquals(base, diffDatatype);
        assertNotEquals(base, diffValue);
        assertNotEquals(base, diffSetter);
        assertNotEquals(base, diffLiteral);
    }
}
