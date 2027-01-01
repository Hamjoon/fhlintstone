package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringifiedValueTest {

    /** Helper to create a fully‑populated instance using the Lombok builder. */
    private StringifiedValue createSample() {
        return StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.STRING)
                .withValue("example")
                .withSetterMethod("setExample")
                .withLiteral(true)
                .build();
    }

    @Test
    public void builderCreatesObjectWithAllFieldsSet() {
        StringifiedValue sv = createSample();

        assertEquals(PrimitiveDatatype.STRING, sv.getDatatype());
        assertEquals("example", sv.getValue());
        assertEquals("setExample", sv.getSetterMethod());
        assertTrue(sv.isLiteral());
    }

    @Test
    public void builderAllowsPartialConstruction_defaultValues() {
        // Only set the mandatory fields (none are mandatory for the builder)
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue("42")
                .build();

        assertEquals(PrimitiveDatatype.INTEGER, sv.getDatatype());
        assertEquals("42", sv.getValue());
        // unset optional fields should be null / false
        assertNull(sv.getSetterMethod());
        assertFalse(sv.isLiteral());
    }

    @Test
    public void gettersReturnExactlyWhatWasProvided() {
        StringifiedValue sv = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.BOOLEAN)
                .withValue("true")
                .withSetterMethod("setFlag")
                .withLiteral(false)
                .build();

        assertSame(PrimitiveDatatype.BOOLEAN, sv.getDatatype());
        assertEquals("true", sv.getValue());
        assertEquals("setFlag", sv.getSetterMethod());
        assertFalse(sv.isLiteral());
    }

    @Test
    public void toStringContainsDatatypeAndValue() {
        StringifiedValue sv = createSample();

        String result = sv.toString();

        // Expected format: StringifiedValue [datatype=STRING, value=example]
        assertThat(result, startsWith("StringifiedValue [datatype="));
        assertThat(result, containsString("datatype=STRING"));
        assertThat(result, containsString("value=example"));
        assertThat(result, endsWith("]"));
    }

    @Test
    public void equalsAndHashCode_reflexiveAndConsistent() {
        StringifiedValue sv1 = createSample();
        StringifiedValue sv2 = createSample();

        // Reflexive
        assertEquals(sv1, sv1);
        // Symmetric & transitive via duplicate instance
        assertEquals(sv1, sv2);
        assertEquals(sv2, sv1);
        // Hash codes must match for equal objects
        assertEquals(sv1.hashCode(), sv2.hashCode());

        // Consistency
        assertEquals(sv1, sv2);
        assertEquals(sv1, sv2);
    }

    @Test
    public void equals_isFalseWhenAnyFieldDiffers() {
        StringifiedValue base = createSample();

        // Different datatype
        StringifiedValue diffDatatype = StringifiedValue.builder()
                .withDatatype(PrimitiveDatatype.INTEGER)
                .withValue(base.getValue())
                .withSetterMethod(base.getSetterMethod())
                .withLiteral(base.isLiteral())
                .build();
        assertNotEquals(base, diffDatatype);

        // Different value
        StringifiedValue diffValue = StringifiedValue.builder()
                .withDatatype(base.getDatatype())
                .withValue("different")
                .withSetterMethod(base.getSetterMethod())
                .withLiteral(base.isLiteral())
                .build();
        assertNotEquals(base, diffValue);

        // Different setterMethod
        StringifiedValue diffSetter = StringifiedValue.builder()
                .withDatatype(base.getDatatype())
                .withValue(base.getValue())
                .withSetterMethod("otherMethod")
                .withLiteral(base.isLiteral())
                .build();
        assertNotEquals(base, diffSetter);

        // Different literal flag
        StringifiedValue diffLiteral = StringifiedValue.builder()
                .withDatatype(base.getDatatype())
                .withValue(base.getValue())
                .withSetterMethod(base.getSetterMethod())
                .withLiteral(!base.isLiteral())
                .build();
        assertNotEquals(base, diffLiteral);
    }

    @Test
    public void equals_handlesNullAndDifferentClass() {
        StringifiedValue sv = createSample();

        assertNotEquals(sv, null);
        assertNotEquals(sv, "some string");
    }

    @Test
    public void hashCode_isStableAcrossMultipleCalls() {
        StringifiedValue sv = createSample();
        int first = sv.hashCode();
        int second = sv.hashCode();
        int third = sv.hashCode();

        assertEquals(first, second);
        assertEquals(second, third);
    }

    @Test
    public void builderAcceptsNullValues() {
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

        // toString should still handle nulls gracefully
        String str = sv.toString();
        assertThat(str, containsString("datatype=null"));
        assertThat(str, containsString("value=null"));
    }
}
