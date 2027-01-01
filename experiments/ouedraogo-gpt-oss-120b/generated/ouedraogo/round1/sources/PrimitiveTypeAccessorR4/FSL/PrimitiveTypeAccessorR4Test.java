package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hl7.fhir.r4.model.*;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PrimitiveTypeAccessorR4Test {

    /** Simple stub implementation of {@link IAccessorCache} – it is never consulted by the
     *  PrimitiveTypeAccessorR4 logic we are testing. */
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

    private final IAccessorCache dummyCache = new DummyCache();

    /* ----------------------------------------------------------------------
     *  isType(..) – positive and negative cases for each enum constant
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsTypeMatchesBoolean() {
        PrimitiveTypeAccessorR4<Boolean> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new BooleanType(true));
        assertTrue(accessor.isType(PrimitiveDatatype.BOOLEAN));
        // a few other checks to ensure false for unrelated types
        assertFalse(accessor.isType(PrimitiveDatatype.STRING));
        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER));
    }

    @Test
    public void testIsTypeMatchesString() {
        PrimitiveTypeAccessorR4<String> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new StringType("hello"));
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertFalse(accessor.isType(PrimitiveDatatype.BOOLEAN));
    }

    @Test
    public void testIsTypeMatchesInteger() {
        PrimitiveTypeAccessorR4<Integer> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new IntegerType(42));
        assertTrue(accessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse(accessor.isType(PrimitiveDatatype.POSITIVEINT));
    }

    @Test
    public void testIsTypeMatchesPositiveInt() {
        PrimitiveTypeAccessorR4<Integer> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new PositiveIntType(7));
        assertTrue(accessor.isType(PrimitiveDatatype.POSITIVEINT));
        assertFalse(accessor.isType(PrimitiveDatatype.UNSIGNEDINT));
    }

    @Test
    public void testIsTypeMatchesUnsignedInt() {
        PrimitiveTypeAccessorR4<Integer> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new UnsignedIntType(9));
        assertTrue(accessor.isType(PrimitiveDatatype.UNSIGNEDINT));
        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER));
    }

    @Test
    public void testIsTypeMatchesUri() {
        PrimitiveTypeAccessorR4<String> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new UriType("http://example.org"));
        assertTrue(accessor.isType(PrimitiveDatatype.URI));
        assertFalse(accessor.isType(PrimitiveDatatype.URL));
    }

    @Test
    public void testIsTypeMatchesUrl() {
        PrimitiveTypeAccessorR4<String> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new UrlType("http://example.org"));
        assertTrue(accessor.isType(PrimitiveDatatype.URL));
        assertFalse(accessor.isType(PrimitiveDatatype.URI));
    }

    @Test
    public void testIsTypeMatchesUuid() {
        PrimitiveTypeAccessorR4<String> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new UuidType("urn:uuid:1234"));
        assertTrue(accessor.isType(PrimitiveDatatype.UUID));
        assertFalse(accessor.isType(PrimitiveDatatype.URI));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsTypeUnsupportedEnumThrows() {
        // PrimitiveDatatype.INTEGER64 exists in the enum but is not handled by the switch.
        PrimitiveTypeAccessorR4<Boolean> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new BooleanType(true));
        accessor.isType(PrimitiveDatatype.INTEGER64);
    }

    /* ----------------------------------------------------------------------
     *  getStringifiedValue(..) – empty primitive returns Optional.empty()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetStringifiedValueEmptyPrimitive() throws UnsupportedTypeException {
        // BooleanType with no value is considered empty.
        PrimitiveTypeAccessorR4<Boolean> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new BooleanType());
        Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  getStringifiedValue(..) – supported primitive types
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetStringifiedValueBoolean() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4<Boolean> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new BooleanType(false));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();

        // The builder always uses the setter method "setValue"
        assertThat(sv.toString(), containsString("setValue"));
        // Boolean literal values are marked as literal = true, therefore the value string appears verbatim.
        assertThat(sv.toString(), containsString("false"));
        // datatype identifier must be present
        assertThat(sv.toString(), containsString("BOOLEAN"));
    }

    @Test
    public void testGetStringifiedValueString() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4<String> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new StringType("some text"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();

        assertThat(sv.toString(), containsString("some text"));
        assertThat(sv.toString(), containsString("STRING"));
    }

    @Test
    public void testGetStringifiedValueDecimal() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4<java.math.BigDecimal> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new DecimalType("123.45"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();

        assertThat(sv.toString(), containsString("123.45"));
        assertThat(sv.toString(), containsString("DECIMAL"));
    }

    @Test
    public void testGetStringifiedValueInteger() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4<Integer> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new IntegerType(256));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();

        assertThat(sv.toString(), containsString("256"));
        assertThat(sv.toString(), containsString("INTEGER"));
    }

    @Test
    public void testGetStringifiedValueCanonical() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4<String> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new CanonicalType("http://example.org/StructureDefinition"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();

        assertThat(sv.toString(), containsString("http://example.org/StructureDefinition"));
        assertThat(sv.toString(), containsString("CANONICAL"));
    }

    @Test
    public void testGetStringifiedValueCode() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4<String> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new CodeType("my-code"));
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());
        StringifiedValue sv = opt.get();

        assertThat(sv.toString(), containsString("my-code"));
        assertThat(sv.toString(), containsString("CODE"));
    }

    /* ----------------------------------------------------------------------
     *  getStringifiedValue(..) – unsupported primitive type (Base64BinaryType)
     * ---------------------------------------------------------------------- */

    @Test(expected = UnsupportedTypeException.class)
    public void testGetStringifiedValueUnsupportedThrows() throws UnsupportedTypeException {
        PrimitiveTypeAccessorR4<byte[]> accessor = new PrimitiveTypeAccessorR4<>(dummyCache, new Base64BinaryType("AQID"));
        // This call must throw UnsupportedTypeException because Base64BinaryType is not handled in the switch.
        accessor.getStringifiedValue();
    }
}
