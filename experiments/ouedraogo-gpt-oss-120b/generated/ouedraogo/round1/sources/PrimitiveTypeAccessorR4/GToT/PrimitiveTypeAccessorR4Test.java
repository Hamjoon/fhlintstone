package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hl7.fhir.r4.model.*;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class PrimitiveTypeAccessorR4Test {

    /** Simple dummy cache – the accessor under test never asks the cache for anything. */
    private static class DummyCache implements IAccessorCache {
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

    private final IAccessorCache dummyCache = new DummyCache();

    /** Helper to create the accessor for a given primitive type instance. */
    private <T> PrimitiveTypeAccessorR4<T> wrap(PrimitiveType<T> primitive) {
        return new PrimitiveTypeAccessorR4<>(dummyCache, primitive);
    }

    /** -----------------------------------------------------------------------
     *  1. Tests for isType(...)
     * ----------------------------------------------------------------------- */

    @Test
    public void testIsTypeMatchesCorrectPrimitive() {
        // map a few representative primitive types to their enum values
        Map<PrimitiveDatatype, PrimitiveType<?>> map = Map.of(
                PrimitiveDatatype.BOOLEAN, new BooleanType(true),
                PrimitiveDatatype.CANONICAL, new CanonicalType("http://example.org"),
                PrimitiveDatatype.CODE, new CodeType("my-code"),
                PrimitiveDatatype.DECIMAL, new DecimalType("12.34"),
                PrimitiveDatatype.STRING, new StringType("hello")
        );

        for (Map.Entry<PrimitiveDatatype, PrimitiveType<?>> e : map.entrySet()) {
            PrimitiveDatatype enumValue = e.getKey();
            PrimitiveType<?> instance = e.getValue();

            PrimitiveTypeAccessorR4<?> accessor = wrap(instance);

            // the accessor must report true for its own datatype
            assertTrue("isType should be true for " + enumValue,
                    accessor.isType(enumValue));

            // and false for a different datatype (pick STRING if not the same)
            PrimitiveDatatype other = (enumValue != PrimitiveDatatype.STRING)
                    ? PrimitiveDatatype.STRING
                    : PrimitiveDatatype.BOOLEAN;
            assertFalse("isType should be false for mismatching type",
                    accessor.isType(other));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsTypeWithUnsupportedEnumThrows() {
        // No enum constant that is not defined, but we can simulate the default branch
        // by passing null – the switch will trigger a NullPointerException before hitting default.
        // Instead we use reflection to create a bogus enum value.
        PrimitiveDatatype bogus = PrimitiveDatatype.valueOf("BASE64BINARY");
        // The accessor is built with a type that is *not* BASE64BINARY to force default handling.
        PrimitiveTypeAccessorR4<?> accessor = wrap(new BooleanType(true));
        accessor.isType(bogus); // should fall through to default and throw IllegalArgumentException
    }

    /** -----------------------------------------------------------------------
     *  2. Tests for getStringifiedValue()
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetStringifiedValueEmptyReturnsEmptyOptional() {
        // StringType with no value is considered empty
        PrimitiveTypeAccessorR4<String> accessor = wrap(new StringType());
        Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertFalse("Empty primitive should yield Optional.empty()", result.isPresent());
    }

    @Test
    public void testGetStringifiedValueSupportedTypesReturnValue() {
        // List of primitive types that are explicitly handled in the switch
        List<PrimitiveType<?>> supported = List.of(
                new BooleanType(false),
                new CanonicalType("http://example.org"),
                new CodeType("code123"),
                new DecimalType("3.1415"),
                new IdType("my-id"),
                new MarkdownType("**bold**"),
                new OidType("1.2.3"),
                new PositiveIntType(5),
                new UnsignedIntType(10),
                new UrlType("http://url.org"),
                new UuidType("550e8400-e29b-41d4-a716-446655440000"),
                new StringType("some text"),
                new IntegerType(42),
                new UriType("urn:example")
        );

        for (PrimitiveType<?> pt : supported) {
            PrimitiveTypeAccessorR4<?> accessor = wrap(pt);
            Optional<StringifiedValue> opt = accessor.getStringifiedValue();
            assertTrue("Supported type " + pt.getClass().getSimpleName() + " should return a value",
                    opt.isPresent());
            // the concrete content of StringifiedValue is not part of the public API;
            // we only verify that a non‑null instance is returned.
            assertNotNull(opt.get());
        }
    }

    @Test
    public void testGetStringifiedValueUnsupportedTypesThrowException() {
        // Types that are *not* covered by the getStringifiedValue switch
        List<PrimitiveType<?>> unsupported = List.of(
                new Base64BinaryType(),
                new DateType(),
                new DateTimeType(),
                new InstantType(),
                new TimeType()
        );

        for (PrimitiveType<?> pt : unsupported) {
            PrimitiveTypeAccessorR4<?> accessor = wrap(pt);
            try {
                accessor.getStringifiedValue();
                fail("Expected UnsupportedTypeException for type " + pt.getClass().getSimpleName());
            } catch (UnsupportedTypeException ex) {
                // expected – optionally verify the message contains the class name
                assertTrue(ex.getMessage().contains(pt.getClass().getSimpleName()));
            }
        }
    }

    /** -----------------------------------------------------------------------
     *  3. Additional edge‑case: null value inside a supported primitive
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetStringifiedValueWithNullUnderlyingValue() {
        // Some primitive types allow a null underlying value (e.g., BooleanType with null)
        BooleanType nullBool = new BooleanType();
        PrimitiveTypeAccessorR4<Boolean> accessor = wrap(nullBool);
        // The primitive reports empty, so we get Optional.empty()
        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertFalse("Null underlying value should be treated as empty", opt.isPresent());
    }
}
