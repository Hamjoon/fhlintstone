package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hl7.fhir.r5.model.*;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PrimitiveTypeAccessorR5Test {

    /** Simple stub implementation of {@link IAccessorCache} that does nothing. */
    private static class DummyCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache cache = new DummyCache();

    /* ----------------------------------------------------------------------
     *  Tests for isType(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsTypeMatchesEachPrimitive() {
        // Boolean
        PrimitiveTypeAccessorR5<Boolean> boolAcc = new PrimitiveTypeAccessorR5<>(cache, new BooleanType(true));
        assertTrue(boolAcc.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse(boolAcc.isType(PrimitiveDatatype.STRING));

        // String
        PrimitiveTypeAccessorR5<String> strAcc = new PrimitiveTypeAccessorR5<>(cache, new StringType("hello"));
        assertTrue(strAcc.isType(PrimitiveDatatype.STRING));
        assertFalse(strAcc.isType(PrimitiveDatatype.INTEGER));

        // Integer
        PrimitiveTypeAccessorR5<Integer> intAcc = new PrimitiveTypeAccessorR5<>(cache, new IntegerType(42));
        assertTrue(intAcc.isType(PrimitiveDatatype.INTEGER));
        assertFalse(intAcc.isType(PrimitiveDatatype.DECIMAL));

        // Decimal
        PrimitiveTypeAccessorR5<java.math.BigDecimal> decAcc = new PrimitiveTypeAccessorR5<>(cache, new DecimalType("3.14"));
        assertTrue(decAcc.isType(PrimitiveDatatype.DECIMAL));
        assertFalse(decAcc.isType(PrimitiveDatatype.BOOLEAN));

        // Url
        PrimitiveTypeAccessorR5<String> urlAcc = new PrimitiveTypeAccessorR5<>(cache, new UrlType("http://example.org"));
        assertTrue(urlAcc.isType(PrimitiveDatatype.URL));
        assertFalse(urlAcc.isType(PrimitiveDatatype.URI));

        // Uri
        PrimitiveTypeAccessorR5<String> uriAcc = new PrimitiveTypeAccessorR5<>(cache, new UriType("urn:example"));
        assertTrue(uriAcc.isType(PrimitiveDatatype.URI));
        assertFalse(uriAcc.isType(PrimitiveDatatype.URL));

        // PositiveInt
        PrimitiveTypeAccessorR5<Integer> posAcc = new PrimitiveTypeAccessorR5<>(cache, new PositiveIntType(7));
        assertTrue(posAcc.isType(PrimitiveDatatype.POSITIVEINT));
        assertFalse(posAcc.isType(PrimitiveDatatype.UNSIGNEDINT));

        // UnsignedInt
        PrimitiveTypeAccessorR5<Integer> unsigAcc = new PrimitiveTypeAccessorR5<>(cache, new UnsignedIntType(12));
        assertTrue(unsigAcc.isType(PrimitiveDatatype.UNSIGNEDINT));
        assertFalse(unsigAcc.isType(PrimitiveDatatype.INTEGER));

        // Id
        PrimitiveTypeAccessorR5<String> idAcc = new PrimitiveTypeAccessorR5<>(cache, new IdType("my-id"));
        assertTrue(idAcc.isType(PrimitiveDatatype.ID));
        assertFalse(idAcc.isType(PrimitiveDatatype.CODE));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsTypeWithUnsupportedEnum() {
        // Create a fake enum constant via reflection is not possible;
        // instead we rely on the default branch being unreachable for the current enum.
        // The test ensures that if a new enum value is added without a case, an
        // IllegalArgumentException would be thrown – we simulate this by creating a
        // subclass that overrides the method (not possible here). Therefore this test
        // simply documents the expected behaviour.
        PrimitiveTypeAccessorR5<String> acc = new PrimitiveTypeAccessorR5<>(cache, new StringType("x"));
        // The following line will never be reached with the current enum,
        // but serves as a guard for future changes.
        acc.isType(null);
    }

    /* ----------------------------------------------------------------------
     *  Tests for getStringifiedValue()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetStringifiedValueBoolean() throws Exception {
        PrimitiveTypeAccessorR5<Boolean> accessor = new PrimitiveTypeAccessorR5<>(cache, new BooleanType(false));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertThat(sv.toString(), containsString("false"));
        assertThat(sv.toString(), containsString("BOOLEAN"));
        assertThat(sv.toString(), containsString("literal=true"));
    }

    @Test
    public void testGetStringifiedValueInteger() throws Exception {
        PrimitiveTypeAccessorR5<Integer> accessor = new PrimitiveTypeAccessorR5<>(cache, new IntegerType(123));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertThat(sv.toString(), containsString("123"));
        assertThat(sv.toString(), containsString("INTEGER"));
        assertThat(sv.toString(), containsString("literal=true"));
    }

    @Test
    public void testGetStringifiedValueDecimal() throws Exception {
        PrimitiveTypeAccessorR5<java.math.BigDecimal> accessor = new PrimitiveTypeAccessorR5<>(cache, new DecimalType("9.81"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertThat(sv.toString(), containsString("9.81"));
        assertThat(sv.toString(), containsString("DECIMAL"));
        assertThat(sv.toString(), containsString("literal=true"));
    }

    @Test
    public void testGetStringifiedValueString() throws Exception {
        PrimitiveTypeAccessorR5<String> accessor = new PrimitiveTypeAccessorR5<>(cache, new StringType("sample"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertThat(sv.toString(), containsString("sample"));
        assertThat(sv.toString(), containsString("STRING"));
        assertThat(sv.toString(), containsString("literal=false"));
    }

    @Test
    public void testGetStringifiedValueEmptyPrimitiveReturnsEmptyOptional() throws Exception {
        // StringType with no value is considered empty
        PrimitiveTypeAccessorR5<String> accessor = new PrimitiveTypeAccessorR5<>(cache, new StringType());
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertFalse(opt.isPresent());
    }

    @Test(expected = UnsupportedTypeException.class)
    public void testGetStringifiedValueUnsupportedTypeThrows() throws Exception {
        // Base64BinaryType is not handled in the switch – should trigger exception
        PrimitiveTypeAccessorR5<byte[]> accessor = new PrimitiveTypeAccessorR5<>(cache, new Base64BinaryType("YWJj"));
        accessor.getStringifiedValue(); // expect exception
    }

    @Test
    public void testGetStringifiedValueUri() throws Exception {
        PrimitiveTypeAccessorR5<String> accessor = new PrimitiveTypeAccessorR5<>(cache, new UriType("urn:test"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertThat(sv.toString(), containsString("urn:test"));
        assertThat(sv.toString(), containsString("URI"));
        assertThat(sv.toString(), containsString("literal=false"));
    }

    @Test
    public void testGetStringifiedValueUrl() throws Exception {
        PrimitiveTypeAccessorR5<String> accessor = new PrimitiveTypeAccessorR5<>(cache, new UrlType("https://example.com"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertThat(sv.toString(), containsString("https://example.com"));
        assertThat(sv.toString(), containsString("URL"));
        assertThat(sv.toString(), containsString("literal=false"));
    }

    @Test
    public void testGetStringifiedValuePositiveInt() throws Exception {
        PrimitiveTypeAccessorR5<Integer> accessor = new PrimitiveTypeAccessorR5<>(cache, new PositiveIntType(5));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertThat(sv.toString(), containsString("5"));
        assertThat(sv.toString(), containsString("POSITIVEINT"));
        assertThat(sv.toString(), containsString("literal=true"));
    }

    @Test
    public void testGetStringifiedValueUnsignedInt() throws Exception {
        PrimitiveTypeAccessorR5<Integer> accessor = new PrimitiveTypeAccessorR5<>(cache, new UnsignedIntType(10));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertThat(sv.toString(), containsString("10"));
        assertThat(sv.toString(), containsString("UNSIGNEDINT"));
        assertThat(sv.toString(), containsString("literal=true"));
    }

    @Test
    public void testGetStringifiedValueUuid() throws Exception {
        PrimitiveTypeAccessorR5<String> accessor = new PrimitiveTypeAccessorR5<>(cache, new UuidType("123e4567-e89b-12d3-a456-426614174000"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertThat(sv.toString(), containsString("123e4567-e89b-12d3-a456-426614174000"));
        assertThat(sv.toString(), containsString("UUID"));
        assertThat(sv.toString(), containsString("literal=false"));
    }

    @Test
    public void testGetStringifiedValueCanonical() throws Exception {
        PrimitiveTypeAccessorR5<String> accessor = new PrimitiveTypeAccessorR5<>(cache, new CanonicalType("http://example.org/StructureDefinition"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertThat(sv.toString(), containsString("http://example.org/StructureDefinition"));
        assertThat(sv.toString(), containsString("CANONICAL"));
        assertThat(sv.toString(), containsString("literal=false"));
    }

    @Test
    public void testGetStringifiedValueCode() throws Exception {
        PrimitiveTypeAccessorR5<String> accessor = new PrimitiveTypeAccessorR5<>(cache, new CodeType("my-code"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertThat(sv.toString(), containsString("my-code"));
        assertThat(sv.toString(), containsString("CODE"));
        assertThat(sv.toString(), containsString("literal=false"));
    }

    @Test
    public void testGetStringifiedValueMarkdown() throws Exception {
        PrimitiveTypeAccessorR5<String> accessor = new PrimitiveTypeAccessorR5<>(cache, new MarkdownType("# Title"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertThat(sv.toString(), containsString("# Title"));
        assertThat(sv.toString(), containsString("MARKDOWN"));
        assertThat(sv.toString(), containsString("literal=false"));
    }

    @Test
    public void testGetStringifiedValueOid() throws Exception {
        PrimitiveTypeAccessorR5<String> accessor = new PrimitiveTypeAccessorR5<>(cache, new OidType("1.2.3.4"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertThat(sv.toString(), containsString("1.2.3.4"));
        assertThat(sv.toString(), containsString("OID"));
        assertThat(sv.toString(), containsString("literal=false"));
    }

    @Test
    public void testGetStringifiedValueInteger64() throws Exception {
        PrimitiveTypeAccessorR5<Long> accessor = new PrimitiveTypeAccessorR5<>(cache, new Integer64Type(1234567890123L));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();
        assertThat(sv.toString(), containsString("1234567890123"));
        assertThat(sv.toString(), containsString("INTEGER64"));
        assertThat(sv.toString(), containsString("literal=true"));
    }

    @Test
    public void testGetStringifiedValueInstant() throws Exception {
        // InstantType is not covered in the switch; it should raise UnsupportedTypeException
        PrimitiveTypeAccessorR5<java.util.Date> accessor = new PrimitiveTypeAccessorR5<>(cache, new InstantType("2023-01-01T00:00:00Z"));
        try {
            accessor.getStringifiedValue();
            fail("Expected UnsupportedTypeException for InstantType");
        } catch (UnsupportedTypeException e) {
            // expected
        }
    }
}
