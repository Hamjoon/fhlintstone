package de.fhlintstone.accessors.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringifiedValueTest {

    /**
     * Public methods of {@link StringifiedValue}
     *
     * <ul>
     *   <li>{@code PrimitiveDatatype getDatatype()}</li>
     *   <li>{@code String getValue()}</li>
     *   <li>{@code String getSetterMethod()}</li>
     *   <li>{@code boolean isLiteral()}</li>
     *   <li>{@code String toString()}</li>
     *   <li>{@code static StringifiedValueBuilder builder()}</li>
     * </ul>
     */

    @Test
    public void testBuilderCreatesObjectWithAllFields() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue("example")
                .withSetterMethod("setExample")
                .withLiteral(true)
                .build();

        assertEquals(PrimitiveDatatype.STRING, sv.getDatatype());
        assertEquals("example", sv.getValue());
        assertEquals("setExample", sv.getSetterMethod());
        assertTrue(sv.isLiteral());
    }

    @Test
    public void testBuilderDefaultLiteralIsFalseWhenNotSet() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue("42")
                .withSetterMethod("setNumber")
                .build(); // literal not set -> defaults to false

        assertEquals(PrimitiveDatatype.INTEGER, sv.getDatatype());
        assertEquals("42", sv.getValue());
        assertEquals("setNumber", sv.getSetterMethod());
        assertFalse(sv.isLiteral());
    }

    @Test
    public void testGettersReturnExactValues() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.BOOLEAN)
                .withValue("true")
                .withSetterMethod("setFlag")
                .withLiteral(false)
                .build();

        // each getter should return the value supplied to the builder
        assertEquals(PrimitiveDatatype.BOOLEAN, sv.getDatatype());
        assertEquals("true", sv.getValue());
        assertEquals("setFlag", sv.getSetterMethod());
        assertFalse(sv.isLiteral());
    }

    @Test
    public void testToStringWithAllFieldsSet() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.URI)
                .withValue("http://example.org")
                .withSetterMethod("setUri")
                .withLiteral(false)
                .build();

        String expected = "StringifiedValue [datatype=" + PrimitiveDatatype.URI + ", value=" + "http://example.org" + "]";
        assertEquals(expected, sv.toString());
    }

    @Test
    public void testToStringHandlesNullFieldsGracefully() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(null)
                .withValue(null)
                .withSetterMethod(null)
                .withLiteral(true)
                .build();

        String expected = "StringifiedValue [datatype=null, value=null]";
        assertEquals(expected, sv.toString());
    }

    @Test
    public void testIsLiteralTrueAndFalse() {
        StringifiedValue trueLiteral = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.DECIMAL)
                .withValue("3.14")
                .withSetterMethod("setPi")
                .withLiteral(true)
                .build();

        StringifiedValue falseLiteral = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.DECIMAL)
                .withValue("2.71")
                .withSetterMethod("setE")
                .withLiteral(false)
                .build();

        assertTrue(trueLiteral.isLiteral());
        assertFalse(falseLiteral.isLiteral());
    }

    @Test
    public void testBuilderPartialFields() {
        // Only set datatype and value, leave other fields null / default
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.CODE)
                .withValue("A123")
                .build();

        assertEquals(PrimitiveDatatype.CODE, sv.getDatatype());
        assertEquals("A123", sv.getValue());
        assertNull(sv.getSetterMethod()); // not set -> null
        assertFalse(sv.isLiteral());      // default boolean is false
    }

    @Test
    public void testBuilderAllowsEmptyStringValues() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue("")
                .withSetterMethod("")
                .withLiteral(false)
                .build();

        assertEquals("", sv.getValue());
        assertEquals("", sv.getSetterMethod());
        assertEquals(PrimitiveDatatype.STRING, sv.getDatatype());
        assertFalse(sv.isLiteral());
    }

    @Test
    public void testBuilderMultipleBuildsProduceIndependentInstances() {
        StringifiedValue first = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.URL)
                .withValue("http://first.org")
                .withSetterMethod("setFirst")
                .withLiteral(true)
                .build();

        StringifiedValue second = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.URL)
                .withValue("http://second.org")
                .withSetterMethod("setSecond")
                .withLiteral(false)
                .build();

        assertNotSame(first, second);
        assertNotEquals(first.getValue(), second.getValue());
        assertNotEquals(first.getSetterMethod(), second.getSetterMethod());
        assertNotEquals(first.isLiteral(), second.isLiteral());
    }
}
