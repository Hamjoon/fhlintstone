package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.hl7.fhir.r4b.model.Base64BinaryType;
import org.hl7.fhir.r4b.model.BooleanType;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.CodeType;
import org.hl7.fhir.r4b.model.DateTimeType;
import org.hl7.fhir.r4b.model.DateType;
import org.hl7.fhir.r4b.model.DecimalType;
import org.hl7.fhir.r4b.model.IdType;
import org.hl7.fhir.r4b.model.InstantType;
import org.hl7.fhir.r4b.model.Integer64Type;
import org.hl7.fhir.r4b.model.IntegerType;
import org.hl7.fhir.r4b.model.MarkdownType;
import org.hl7.fhir.r4b.model.OidType;
import org.hl7.fhir.r4b.model.PositiveIntType;
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.TimeType;
import org.hl7.fhir.r4b.model.UnsignedIntType;
import org.hl7.fhir.r4b.model.UriType;
import org.hl7.fhir.r4b.model.UrlType;
import org.hl7.fhir.r4b.model.UuidType;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class PrimitiveTypeAccessorR4BTest {

    /** A very small stub implementation of {@link IAccessorCache}. The cache is not used by the
     *  code under test – it only needs to exist so that the superclass constructors succeed. */
    private static final IAccessorCache DUMMY_CACHE = new IAccessorCache() {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    };

    /**
     * Helper that creates a {@link PrimitiveTypeAccessorR4B} for a given {@link PrimitiveDatatype}
     * and the matching primitive instance.
     */
    private PrimitiveTypeAccessorR4B createAccessor(PrimitiveDatatype datatype, Object primitive) {
        // All FHIR primitive types extend PrimitiveType<T>. The generic type is irrelevant for the
        // test – we simply cast to PrimitiveType<?>.
        @SuppressWarnings("unchecked")
        PrimitiveType<?> pt = (PrimitiveType<?>) primitive;
        return new PrimitiveTypeAccessorR4B(DUMMY_CACHE, pt);
    }

    /**
     * Verify that {@link PrimitiveTypeAccessorR4B#isType(PrimitiveDatatype)} returns {@code true}
     * for the matching datatype and {@code false} for a non‑matching one.
     */
    @Test
    public void testIsTypeMapping() {
        // Build a map of each supported datatype to a concrete primitive instance that represents it.
        Map<PrimitiveDatatype, Object> map = new HashMap<>();
        map.put(PrimitiveDatatype.BASE64BINARY, new Base64BinaryType("AQID"));
        map.put(PrimitiveDatatype.BOOLEAN, new BooleanType(true));
        map.put(PrimitiveDatatype.CANONICAL, new CanonicalType("http://example.org"));
        map.put(PrimitiveDatatype.CODE, new CodeType("my-code"));
        map.put(PrimitiveDatatype.DATE, new DateType("2023-01-01"));
        map.put(PrimitiveDatatype.DATETIME, new DateTimeType("2023-01-01T12:00:00Z"));
        map.put(PrimitiveDatatype.DECIMAL, new DecimalType("12.34"));
        map.put(PrimitiveDatatype.ID, new IdType("my-id"));
        map.put(PrimitiveDatatype.INSTANT, new InstantType("2023-01-01T12:00:00Z"));
        map.put(PrimitiveDatatype.INTEGER64, new Integer64Type(1234567890123L));
        map.put(PrimitiveDatatype.INTEGER, new IntegerType(42));
        map.put(PrimitiveDatatype.MARKDOWN, new MarkdownType("**bold**"));
        map.put(PrimitiveDatatype.OID, new OidType("1.2.3.4"));
        map.put(PrimitiveDatatype.POSITIVEINT, new PositiveIntType(7));
        map.put(PrimitiveDatatype.STRING, new StringType("hello"));
        map.put(PrimitiveDatatype.TIME, new TimeType("12:34:56"));
        map.put(PrimitiveDatatype.UNSIGNEDINT, new UnsignedIntType(99));
        map.put(PrimitiveDatatype.URI, new UriType("urn:example"));
        map.put(PrimitiveDatatype.URL, new UrlType("http://example.com"));
        map.put(PrimitiveDatatype.UUID, new UuidType("550e8400-e29b-41d4-a716-446655440000"));

        // For each entry, the accessor must recognise its own datatype.
        for (Map.Entry<PrimitiveDatatype, Object> entry : map.entrySet()) {
            PrimitiveDatatype datatype = entry.getKey();
            Object primitive = entry.getValue();

            PrimitiveTypeAccessorR4B accessor = createAccessor(datatype, primitive);
            assertTrue("isType should be true for matching datatype " + datatype,
                    accessor.isType(datatype));

            // Pick a different datatype (the first one that is not the current) and verify false.
            PrimitiveDatatype other = map.keySet().stream()
                    .filter(d -> d != datatype)
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("Map is empty"));
            assertFalse("isType should be false for non‑matching datatype " + other,
                    accessor.isType(other));
        }
    }

    /**
     * Verify that {@link PrimitiveTypeAccessorR4B#getStringifiedValue()} returns an empty
     * {@link Optional} when the wrapped primitive has no value.
     */
    @Test
    public void testGetStringifiedValueEmpty() throws Exception {
        // StringType with no value – {@code isEmpty()} returns true.
        StringType emptyString = new StringType();
        PrimitiveTypeAccessorR4B accessor = createAccessor(PrimitiveDatatype.STRING, emptyString);

        Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertNotNull(result);
        assertFalse("Result must be empty for a primitive with no value", result.isPresent());
    }

    /**
     * Verify that {@link PrimitiveTypeAccessorR4B#getStringifiedValue()} returns a present
     * {@link StringifiedValue} whose {@code toString()} contains the original primitive value.
     * The test covers a representative subset of supported primitive types.
     */
    @Test
    public void testGetStringifiedValueSupportedTypes() throws Exception {
        // Boolean
        BooleanType bool = new BooleanType(true);
        PrimitiveTypeAccessorR4B boolAcc = createAccessor(PrimitiveDatatype.BOOLEAN, bool);
        Optional<StringifiedValue> boolRes = boolAcc.getStringifiedValue();
        assertTrue(boolRes.isPresent());
        assertThat(boolRes.get().toString(), org.hamcrest.Matchers.containsString("true"));

        // Integer
        IntegerType integer = new IntegerType(42);
        PrimitiveTypeAccessorR4B intAcc = createAccessor(PrimitiveDatatype.INTEGER, integer);
        Optional<StringifiedValue> intRes = intAcc.getStringifiedValue();
        assertTrue(intRes.isPresent());
        assertThat(intRes.get().toString(), org.hamcrest.Matchers.containsString("42"));

        // PositiveInt
        PositiveIntType posInt = new PositiveIntType(7);
        PrimitiveTypeAccessorR4B posAcc = createAccessor(PrimitiveDatatype.POSITIVEINT, posInt);
        Optional<StringifiedValue> posRes = posAcc.getStringifiedValue();
        assertTrue(posRes.isPresent());
        assertThat(posRes.get().toString(), org.hamcrest.Matchers.containsString("7"));

        // UnsignedInt
        UnsignedIntType uInt = new UnsignedIntType(99);
        PrimitiveTypeAccessorR4B uIntAcc = createAccessor(PrimitiveDatatype.UNSIGNEDINT, uInt);
        Optional<StringifiedValue> uIntRes = uIntAcc.getStringifiedValue();
        assertTrue(uIntRes.isPresent());
        assertThat(uIntRes.get().toString(), org.hamcrest.Matchers.containsString("99"));

        // Decimal
        DecimalType dec = new DecimalType("12.34");
        PrimitiveTypeAccessorR4B decAcc = createAccessor(PrimitiveDatatype.DECIMAL, dec);
        Optional<StringifiedValue> decRes = decAcc.getStringifiedValue();
        assertTrue(decRes.isPresent());
        assertThat(decRes.get().toString(), org.hamcrest.Matchers.containsString("12.34"));

        // String
        StringType str = new StringType("hello world");
        PrimitiveTypeAccessorR4B strAcc = createAccessor(PrimitiveDatatype.STRING, str);
        Optional<StringifiedValue> strRes = strAcc.getStringifiedValue();
        assertTrue(strRes.isPresent());
        assertThat(strRes.get().toString(), org.hamcrest.Matchers.containsString("hello world"));
    }

    /**
     * Verify that {@link PrimitiveTypeAccessorR4B#getStringifiedValue()} throws
     * {@link UnsupportedTypeException} for primitive types that are not handled by the
     * implementation (e.g., Base64Binary, Date, DateTime, Time, etc.).
     */
    @Test
    public void testGetStringifiedValueUnsupportedTypes() {
        // Base64Binary – not part of the switch that builds a StringifiedValue.
        Base64BinaryType b64 = new Base64BinaryType();
        b64.setValueAsString("AQID"); // make it non‑empty
        PrimitiveTypeAccessorR4B b64Acc = createAccessor(PrimitiveDatatype.BASE64BINARY, b64);
        assertThrows(UnsupportedTypeException.class, b64Acc::getStringifiedValue);

        // Date – also unsupported for string conversion.
        DateType date = new DateType("2023-01-01");
        PrimitiveTypeAccessorR4B dateAcc = createAccessor(PrimitiveDatatype.DATE, date);
        assertThrows(UnsupportedTypeException.class, dateAcc::getStringifiedValue);

        // DateTime
        DateTimeType dateTime = new DateTimeType("2023-01-01T12:00:00Z");
        PrimitiveTypeAccessorR4B dateTimeAcc = createAccessor(PrimitiveDatatype.DATETIME, dateTime);
        assertThrows(UnsupportedTypeException.class, dateTimeAcc::getStringifiedValue);

        // Time
        TimeType time = new TimeType("12:34:56");
        PrimitiveTypeAccessorR4B timeAcc = createAccessor(PrimitiveDatatype.TIME, time);
        assertThrows(UnsupportedTypeException.class, timeAcc::getStringifiedValue);
    }
}
