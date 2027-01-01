package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hl7.fhir.r5.model.Base64BinaryType;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.CodeType;
import org.hl7.fhir.r5.model.DateTimeType;
import org.hl7.fhir.r5.model.DateType;
import org.hl7.fhir.r5.model.DecimalType;
import org.hl7.fhir.r5.model.IdType;
import org.hl7.fhir.r5.model.InstantType;
import org.hl7.fhir.r5.model.Integer64Type;
import org.hl7.fhir.r5.model.IntegerType;
import org.hl7.fhir.r5.model.MarkdownType;
import org.hl7.fhir.r5.model.OidType;
import org.hl7.fhir.r5.model.PositiveIntType;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.TimeType;
import org.hl7.fhir.r5.model.UnsignedIntType;
import org.hl7.fhir.r5.model.UriType;
import org.hl7.fhir.r5.model.UrlType;
import org.hl7.fhir.r5.model.UuidType;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

public class PrimitiveTypeAccessorR5Test {

    /** Helper to create a PrimitiveTypeAccessorR5 with a mocked cache. */
    private PrimitiveTypeAccessorR5 createAccessor(org.hl7.fhir.r5.model.PrimitiveType<?> primitive) {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        return new PrimitiveTypeAccessorR5(cache, primitive);
    }

    /** Test that isType returns true for the exact matching primitive datatype. */
    @Test
    public void testIsTypeMatchesExact() {
        // Build a list of (primitive instance, expected datatype)
        List<Object[]> data = new ArrayList<>();
        data.add(new Object[]{new Base64BinaryType(), PrimitiveDatatype.BASE64BINARY});
        data.add(new Object[]{new BooleanType(true), PrimitiveDatatype.BOOLEAN});
        data.add(new Object[]{new CanonicalType("http://example.org"), PrimitiveDatatype.CANONICAL});
        data.add(new Object[]{new CodeType("code"), PrimitiveDatatype.CODE});
        data.add(new Object[]{new DateType("2023-01-01"), PrimitiveDatatype.DATE});
        data.add(new Object[]{new DateTimeType("2023-01-01T12:00:00Z"), PrimitiveDatatype.DATETIME});
        data.add(new Object[]{new DecimalType("12.34"), PrimitiveDatatype.DECIMAL});
        data.add(new Object[]{new IdType("my-id"), PrimitiveDatatype.ID});
        data.add(new Object[]{new InstantType("2023-01-01T12:00:00Z"), PrimitiveDatatype.INSTANT});
        data.add(new Object[]{new Integer64Type(1234567890123L), PrimitiveDatatype.INTEGER64});
        data.add(new Object[]{new IntegerType(42), PrimitiveDatatype.INTEGER});
        data.add(new Object[]{new MarkdownType("**bold**"), PrimitiveDatatype.MARKDOWN});
        data.add(new Object[]{new OidType("1.2.3.4"), PrimitiveDatatype.OID});
        data.add(new Object[]{new PositiveIntType(7), PrimitiveDatatype.POSITIVEINT});
        data.add(new Object[]{new StringType("hello"), PrimitiveDatatype.STRING});
        data.add(new Object[]{new TimeType("12:34:56"), PrimitiveDatatype.TIME});
        data.add(new Object[]{new UnsignedIntType(99), PrimitiveDatatype.UNSIGNEDINT});
        data.add(new Object[]{new UriType("http://example.org"), PrimitiveDatatype.URI});
        data.add(new Object[]{new UrlType("http://example.org/url"), PrimitiveDatatype.URL});
        data.add(new Object[]{new UuidType("urn:uuid:1234"), PrimitiveDatatype.UUID});

        for (Object[] entry : data) {
            org.hl7.fhir.r5.model.PrimitiveType<?> primitive = (org.hl7.fhir.r5.model.PrimitiveType<?>) entry[0];
            PrimitiveDatatype expected = (PrimitiveDatatype) entry[1];
            PrimitiveTypeAccessorR5 accessor = createAccessor(primitive);
            assertTrue("Primitive " + primitive.getClass().getSimpleName() + " should be recognised as " + expected,
                    accessor.isType(expected));

            // Verify that all other datatypes return false
            for (PrimitiveDatatype other : PrimitiveDatatype.values()) {
                if (other != expected) {
                    assertFalse("Primitive " + primitive.getClass().getSimpleName() + " should NOT be recognised as " + other,
                            accessor.isType(other));
                }
            }
        }
    }

    /** Test that getStringifiedValue returns Optional.empty() when the primitive has no value set. */
    @Test
    public void testGetStringifiedValueEmpty() throws UnsupportedTypeException {
        BooleanType emptyBool = new BooleanType(); // no value -> empty
        PrimitiveTypeAccessorR5 accessor = createAccessor(emptyBool);
        Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertNotNull(result);
        assertFalse("Expected empty Optional for an empty primitive", result.isPresent());
    }

    /** Test that getStringifiedValue returns a present Optional for each supported primitive type. */
    @Test
    public void testGetStringifiedValueSupportedTypes() throws UnsupportedTypeException {
        List<org.hl7.fhir.r5.model.PrimitiveType<?>> supported = List.of(
                new BooleanType(true),
                new CanonicalType("http://example.org/canonical"),
                new CodeType("my-code"),
                new DecimalType("123.45"),
                new IdType("my-id"),
                new MarkdownType("*markdown*"),
                new OidType("1.2.3.4"),
                new PositiveIntType(5),
                new UnsignedIntType(10),
                new UrlType("http://example.org/url"),
                new UuidType("urn:uuid:1234"),
                new StringType("some string"),
                new Integer64Type(9876543210L),
                new IntegerType(42),
                new UriType("http://example.org/uri")
        );

        for (org.hl7.fhir.r5.model.PrimitiveType<?> primitive : supported) {
            PrimitiveTypeAccessorR5 accessor = createAccessor(primitive);
            Optional<StringifiedValue> opt = accessor.getStringifiedValue();
            assertTrue("Expected present Optional for " + primitive.getClass().getSimpleName(), opt.isPresent());

            // The actual StringifiedValue implementation is not part of the public API,
            // but we can at least verify that toString() does not return null.
            StringifiedValue sv = opt.get();
            assertNotNull("StringifiedValue should not be null", sv);
            assertNotNull("StringifiedValue.toString() should not be null", sv.toString());
        }
    }

    /** Test that getStringifiedValue throws UnsupportedTypeException for primitives not handled in the switch. */
    @Test(expected = UnsupportedTypeException.class)
    public void testGetStringifiedValueUnsupportedThrows() throws UnsupportedTypeException {
        // Choose a primitive type that is NOT covered in the getStringifiedValue switch (e.g., DateType)
        DateType date = new DateType("2023-01-01");
        PrimitiveTypeAccessorR5 accessor = createAccessor(date);
        accessor.getStringifiedValue(); // should throw
    }

    /** Additional check that other unsupported primitives also trigger the exception. */
    @Test
    public void testMultipleUnsupportedPrimitivesThrow() {
        org.hl7.fhir.r5.model.PrimitiveType<?>[] unsupported = new org.hl7.fhir.r5.model.PrimitiveType[]{
                new Base64BinaryType(),
                new DateTimeType("2023-01-01T12:00:00Z"),
                new TimeType("12:34:56")
        };

        for (org.hl7.fhir.r5.model.PrimitiveType<?> primitive : unsupported) {
            PrimitiveTypeAccessorR5 accessor = createAccessor(primitive);
            try {
                accessor.getStringifiedValue();
                fail("Expected UnsupportedTypeException for " + primitive.getClass().getSimpleName());
            } catch (UnsupportedTypeException e) {
                // expected
            }
        }
    }
}
