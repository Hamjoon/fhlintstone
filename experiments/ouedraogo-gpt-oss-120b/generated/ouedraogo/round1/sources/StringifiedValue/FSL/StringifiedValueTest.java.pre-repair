package de.fhlintstone.accessors.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringifiedValueTest {

    @Test
    public void builderCreatesObjectWithAllFields() {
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
    public void builderAllowsNullFieldsAndFalseLiteral() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(null)
                .withValue(null)
                .withSetterMethod(null)
                .withLiteral(false)
                .build();

        assertNull(sv.getDatatype());
        assertNull(sv.getValue());
        assertNull(sv.getSetterMethod());
        assertFalse(sv.isLiteral());
    }

    @Test
    public void toStringContainsDatatypeAndValueOnly() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue("42")
                .withSetterMethod("setNumber")
                .withLiteral(false)
                .build();

        String str = sv.toString();

        // Expected format: StringifiedValue [datatype=INTEGER, value=42]
        assertThat(str, startsWith("StringifiedValue [datatype="));
        assertThat(str, containsString("datatype=INTEGER"));
        assertThat(str, containsString("value=42"));
        // Ensure no other fields are present
        assertThat(str, not(containsString("setterMethod")));
        assertThat(str, not(containsString("literal")));
    }

    @Test
    public void equalsAndHashCodeForIdenticalObjects() {
        StringifiedValue sv1 = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.BOOLEAN)
                .withValue("true")
                .withSetterMethod("setFlag")
                .withLiteral(true)
                .build();

        StringifiedValue sv2 = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.BOOLEAN)
                .withValue("true")
                .withSetterMethod("setFlag")
                .withLiteral(true)
                .build();

        assertEquals(sv1, sv2);
        assertEquals(sv1.hashCode(), sv2.hashCode());
    }

    @Test
    public void equalsIsReflexiveSymmetricAndTransitive() {
        StringifiedValue a = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.URI)
                .withValue("http://example.org")
                .withSetterMethod("setUri")
                .withLiteral(false)
                .build();

        StringifiedValue b = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.URI)
                .withValue("http://example.org")
                .withSetterMethod("setUri")
                .withLiteral(false)
                .build();

        StringifiedValue c = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.URI)
                .withValue("http://example.org")
                .withSetterMethod("setUri")
                .withLiteral(false)
                .build();

        // reflexive
        assertEquals(a, a);
        // symmetric
        assertTrue(a.equals(b) && b.equals(a));
        // transitive
        assertTrue(a.equals(b) && b.equals(c) && a.equals(c));
    }

    @Test
    public void notEqualWhenAnyFieldDiffers() {
        StringifiedValue base = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.DECIMAL)
                .withValue("3.14")
                .withSetterMethod("setPi")
                .withLiteral(true)
                .build();

        // Different datatype
        StringifiedValue diffDatatype = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue("3.14")
                .withSetterMethod("setPi")
                .withLiteral(true)
                .build();
        assertNotEquals(base, diffDatatype);

        // Different value
        StringifiedValue diffValue = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.DECIMAL)
                .withValue("2.71")
                .withSetterMethod("setPi")
                .withLiteral(true)
                .build();
        assertNotEquals(base, diffValue);

        // Different setterMethod
        StringifiedValue diffSetter = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.DECIMAL)
                .withValue("3.14")
                .withSetterMethod("setEuler")
                .withLiteral(true)
                .build();
        assertNotEquals(base, diffSetter);

        // Different literal flag
        StringifiedValue diffLiteral = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.DECIMAL)
                .withValue("3.14")
                .withSetterMethod("setPi")
                .withLiteral(false)
                .build();
        assertNotEquals(base, diffLiteral);
    }

    @Test
    public void equalsHandlesNullsGracefully() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.TIME)
                .withValue("12:34:56")
                .withSetterMethod(null)
                .withLiteral(false)
                .build();

        assertNotEquals(sv, null);
        assertNotEquals(sv, "some string");
    }

    @Test
    public void hashCodeConsistentAcrossInvocations() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.URL)
                .withValue("https://example.com")
                .withSetterMethod("setUrl")
                .withLiteral(false)
                .build();

        int first = sv.hashCode();
        int second = sv.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void builderCanReuseInstanceWithDifferentValues() {
        StringifiedValue.Builder builder = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue("first")
                .withSetterMethod("setFirst")
                .withLiteral(true);

        StringifiedValue first = builder.build();

        // modify builder fields before building second instance
        StringifiedValue second = builder
                .withValue("second")
                .withSetterMethod("setSecond")
                .withLiteral(false)
                .build();

        assertEquals("first", first.getValue());
        assertEquals("setFirst", first.getSetterMethod());
        assertTrue(first.isLiteral());

        assertEquals("second", second.getValue());
        assertEquals("setSecond", second.getSetterMethod());
        assertFalse(second.isLiteral());

        // Ensure they are not equal
        assertNotEquals(first, second);
    }
}
