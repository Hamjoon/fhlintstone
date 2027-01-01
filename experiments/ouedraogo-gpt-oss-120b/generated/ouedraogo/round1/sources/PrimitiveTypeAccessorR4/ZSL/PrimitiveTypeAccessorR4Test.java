package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.OidType;
import org.hl7.fhir.r4.model.PositiveIntType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UuidType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link PrimitiveTypeAccessorR4}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct mapping of {@link PrimitiveDatatype} values in {@code isType}</li>
 *   <li>Successful conversion of supported primitive types to {@link StringifiedValue}</li>
 *   <li>Behaviour when the wrapped primitive is empty</li>
 *   <li>Exception handling for unsupported primitive types (e.g. Base64Binary)</li>
 * </ul>
 *
 * A tiny {@link IAccessorCache} implementation is provided locally – it is not used by the
 * {@code PrimitiveTypeAccessorR4} logic but is required for construction.
 */
public class PrimitiveTypeAccessorR4Test {

    /** Minimal stub – the cache is not consulted by the class under test. */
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

    /* -------------------------------------------------
     *  isType() tests
     * ------------------------------------------------- */

    @Test
    public void testIsTypeMatchesBoolean() {
        BooleanType bool = new BooleanType(true);
        PrimitiveTypeAccessorR4<Boolean> accessor = new PrimitiveTypeAccessorR4<>(cache, bool);

        assertTrue("isType should recognise BOOLEAN", accessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse("isType must not mistakenly match STRING", accessor.isType(PrimitiveDatatype.STRING));
    }

    @Test
    public void testIsTypeMatchesAllSupportedTypes() {
        // Helper that creates accessor and checks the positive match for the supplied enum
        class Pair<T> {
            final PrimitiveType<T> primitive;
            final PrimitiveDatatype datatype;
            Pair(PrimitiveType<T> primitive, PrimitiveDatatype datatype) {
                this.primitive = primitive;
                this.datatype = datatype;
            }
        }

        Pair<?>[] pairs = new Pair[] {
                new Pair<>(new BooleanType(true), PrimitiveDatatype.BOOLEAN),
                new Pair<>(new CanonicalType("http://example.org"), PrimitiveDatatype.CANONICAL),
                new Pair<>(new CodeType("code"), PrimitiveDatatype.CODE),
                new Pair<>(new DateType("2022-01-01"), PrimitiveDatatype.DATE),
                new Pair<>(new DateTimeType("2022-01-01T12:00:00Z"), PrimitiveDatatype.DATETIME),
                new Pair<>(new DecimalType("12.34"), PrimitiveDatatype.DECIMAL),
                new Pair<>(new IdType("my-id"), PrimitiveDatatype.ID),
                new Pair<>(new InstantType("2022-01-01T12:00:00Z"), PrimitiveDatatype.INSTANT),
                new Pair<>(new IntegerType(42), PrimitiveDatatype.INTEGER),
                new Pair<>(new MarkdownType("**bold**"), PrimitiveDatatype.MARKDOWN),
                new Pair<>(new OidType("1.2.3"), PrimitiveDatatype.OID),
                new Pair<>(new PositiveIntType(5), PrimitiveDatatype.POSITIVEINT),
                new Pair<>(new StringType("hello"), PrimitiveDatatype.STRING),
                new Pair<>(new TimeType("12:34:56"), PrimitiveDatatype.TIME),
                new Pair<>(new UnsignedIntType(7), PrimitiveDatatype.UNSIGNEDINT),
                new Pair<>(new UriType("urn:example"), PrimitiveDatatype.URI),
                new Pair<>(new UrlType("http://example.org"), PrimitiveDatatype.URL),
                new Pair<>(new UuidType("550e8400-e29b-41d4-a716-446655440000"), PrimitiveDatatype.UUID)
        };

        for (Pair<?> p : pairs) {
            PrimitiveTypeAccessorR4<?> accessor = new PrimitiveTypeAccessorR4<>(cache, p.primitive);
            // positive check
            assertTrue(
                    "Expected isType to return true for " + p.datatype,
                    accessor.isType(p.datatype));
            // a negative check – use BOOLEAN unless the current is BOOLEAN
            PrimitiveDatatype other = (p.datatype == PrimitiveDatatype.BOOLEAN)
                    ? PrimitiveDatatype.STRING
                    : PrimitiveDatatype.BOOLEAN;
            assertFalse(
                    "Expected isType to return false for mismatched datatype " + other,
                    accessor.isType(other));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsTypeWithUnsupportedEnumThrows() {
        // The enum does not have a value that triggers the default branch,
        // therefore we use reflection to create a bogus enum constant.
        // This is safe for the test and validates the defensive path.
        PrimitiveDatatype bogus = PrimitiveDatatype.valueOf("BASE64BINARY"); // valid enum, but not handled in isType
        // Base64BinaryType is *not* part of the isType switch – it will fall into default and throw
        Base64BinaryType binary = new Base64BinaryType("AQID");
        PrimitiveTypeAccessorR4<?> accessor = new PrimitiveTypeAccessorR4<>(cache, binary);
        accessor.isType(bogus);
    }

    /* -------------------------------------------------
     *  getStringifiedValue() tests
     * ------------------------------------------------- */

    @Test
    public void testGetStringifiedValueWhenEmptyReturnsEmptyOptional() {
        // Most primitive types are empty when constructed with the no‑arg constructor.
        StringType emptyString = new StringType(); // no value set
        PrimitiveTypeAccessorR4<String> accessor = new PrimitiveTypeAccessorR4<>(cache, emptyString);

        Optional<StringifiedValue> result = accessor.getStringifiedValue();

        assertNotNull("Result must not be null", result);
        assertFalse("Empty primitive should yield Optional.empty()", result.isPresent());
    }

    @Test
    public void testGetStringifiedValueForBoolean() throws Exception {
        BooleanType bool = new BooleanType(false);
        PrimitiveTypeAccessorR4<Boolean> accessor = new PrimitiveTypeAccessorR4<>(cache, bool);

        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue("Expected a value for non‑empty Boolean", opt.isPresent());

        StringifiedValue sv = opt.get();
        String txt = sv.toString();

        assertThat(txt, Matchers.containsString("BOOLEAN"));
        assertThat(txt, Matchers.containsString("false"));
        assertThat(txt, Matchers.containsString("literal=true"));
    }

    @Test
    public void testGetStringifiedValueForInteger() throws Exception {
        IntegerType intType = new IntegerType(123);
        PrimitiveTypeAccessorR4<Integer> accessor = new PrimitiveTypeAccessorR4<>(cache, intType);

        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());

        StringifiedValue sv = opt.get();
        String txt = sv.toString();

        assertThat(txt, Matchers.containsString("INTEGER"));
        assertThat(txt, Matchers.containsString("123"));
        assertThat(txt, Matchers.containsString("literal=true"));
    }

    @Test
    public void testGetStringifiedValueForString() throws Exception {
        StringType str = new StringType("testValue");
        PrimitiveTypeAccessorR4<String> accessor = new PrimitiveTypeAccessorR4<>(cache, str);

        Optional<StringifiedValue> opt = accessor.getStringifiedValue();
        assertTrue(opt.isPresent());

        StringifiedValue sv = opt.get();
        String txt = sv.toString();

        assertThat(txt, Matchers.containsString("STRING"));
        assertThat(txt, Matchers.containsString("testValue"));
        // for STRING the builder marks literal = false
        assertThat(txt, Matchers.containsString("literal=false"));
    }

    @Test
    public void testGetStringifiedValueForUnsupportedTypeThrows() {
        Base64BinaryType binary = new Base64BinaryType("AQID"); // non‑empty
        PrimitiveTypeAccessorR4<byte[]> accessor = new PrimitiveTypeAccessorR4<>(cache, binary);

        try {
            accessor.getStringifiedValue();
            fail("Expected UnsupportedTypeException for Base64BinaryType");
        } catch (UnsupportedTypeException ex) {
            // expected – optionally verify the message contains the class name
            assertTrue(ex.getMessage().contains("Base64BinaryType"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /* -------------------------------------------------
     *  Additional sanity checks
     * ------------------------------------------------- */

    @Test
    public void testAccessorConstructionDoesNotThrow() {
        // Just ensure that the constructor chain works for a supported primitive.
        new PrimitiveTypeAccessorR4<>(cache, new UrlType("http://example.org"));
    }
}
