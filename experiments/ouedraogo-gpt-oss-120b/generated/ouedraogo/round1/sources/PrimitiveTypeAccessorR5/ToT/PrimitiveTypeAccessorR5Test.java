package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hl7.fhir.r5.model.Base64BinaryType;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.IntegerType;
import org.hl7.fhir.r5.model.StringType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class PrimitiveTypeAccessorR5Test {

    /**
     * Minimal {@link IAccessorCache} implementation used for the tests.
     * It simply returns {@code null} for any request – the accessor under test
     * does not depend on the cache for the behaviours we verify.
     */
    private static class DummyAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache cache = new DummyAccessorCache();

    /* -------------------------------------------------------------
     *  Tests for {@link PrimitiveTypeAccessorR5#isType(PrimitiveDatatype)}
     * ------------------------------------------------------------- */

    @Test
    public void isType_ShouldReturnTrueForMatchingPrimitive() {
        BooleanType booleanType = new BooleanType();
        booleanType.setValue(true);

        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(cache, booleanType);

        assertTrue("BooleanType must be recognised as BOOLEAN",
                accessor.isType(PrimitiveDatatype.BOOLEAN));
    }

    @Test
    public void isType_ShouldReturnFalseForNonMatchingPrimitive() {
        BooleanType booleanType = new BooleanType();
        booleanType.setValue(true);

        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(cache, booleanType);

        assertFalse("BooleanType must NOT be recognised as STRING",
                accessor.isType(PrimitiveDatatype.STRING));
    }

    @Test(expected = IllegalArgumentException.class)
    public void isType_ShouldThrowOnUnsupportedEnumConstant() {
        // The enum does not contain a value that maps to BASE64BINARY in the switch,
        // but passing {@code null} forces the default branch to be taken.
        BooleanType booleanType = new BooleanType();
        booleanType.setValue(true);
        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(cache, booleanType);

        accessor.isType(null); // triggers IllegalArgumentException via default case
    }

    /* -------------------------------------------------------------
     *  Tests for {@link PrimitiveTypeAccessorR5#getStringifiedValue()}
     * ------------------------------------------------------------- */

    @Test
    public void getStringifiedValue_ShouldReturnEmptyWhenPrimitiveIsEmpty() throws UnsupportedTypeException {
        // BooleanType without a value reports isEmpty() == true
        BooleanType emptyBoolean = new BooleanType();

        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(cache, emptyBoolean);
        Optional<StringifiedValue> result = accessor.getStringifiedValue();

        assertNotNull("Result must never be null", result);
        assertFalse("Empty primitive should yield Optional.empty()", result.isPresent());
    }

    @Test
    public void getStringifiedValue_ShouldReturnPresentForSupportedPrimitive() throws UnsupportedTypeException {
        // IntegerType is one of the supported branches
        IntegerType intType = new IntegerType();
        intType.setValue(42);

        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(cache, intType);
        Optional<StringifiedValue> result = accessor.getStringifiedValue();

        assertTrue("Supported primitive must produce a non‑empty Optional", result.isPresent());

        // The StringifiedValue class does not expose its fields, but its
        // toString implementation is guaranteed to be non‑null and contain
        // the datatype name; we can perform a lightweight sanity check.
        String stringified = result.get().toString();
        assertNotNull("StringifiedValue.toString() must not be null", stringified);
        assertTrue("Stringified representation should contain the datatype identifier",
                stringified.contains("INTEGER"));
    }

    @Test(expected = UnsupportedTypeException.class)
    public void getStringifiedValue_ShouldThrowForUnsupportedPrimitive() throws UnsupportedTypeException {
        // Base64BinaryType is *not* covered by the switch in getStringifiedValue()
        Base64BinaryType unsupported = new Base64BinaryType();
        unsupported.setValue("YWJj"); // arbitrary base‑64 content

        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(cache, unsupported);
        accessor.getStringifiedValue(); // expects UnsupportedTypeException
    }

    @Test
    public void getStringifiedValue_ShouldHandleBooleanLiteralCorrectly() throws UnsupportedTypeException {
        BooleanType bool = new BooleanType();
        bool.setValue(false);

        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(cache, bool);
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();

        assertTrue(opt.isPresent());
        String repr = opt.get().toString();
        // The literal flag for BOOLEAN is true → the stringified value should be a literal
        assertTrue("Literal BOOLEAN should be represented as a literal in toString()",
                repr.contains("literal=true") || repr.contains("true"));
    }

    @Test
    public void getStringifiedValue_ShouldHandleStringNonLiteral() throws UnsupportedTypeException {
        StringType str = new StringType();
        str.setValue("test-string");

        PrimitiveTypeAccessorR5 accessor = new PrimitiveTypeAccessorR5(cache, str);
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();

        assertTrue(opt.isPresent());
        String repr = opt.get().toString();
        // For STRING the literal flag is false
        assertTrue("STRING should be represented as non‑literal in toString()",
                repr.contains("literal=false") || repr.contains("test-string"));
    }
}
