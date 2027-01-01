package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Optional;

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
import org.hl7.fhir.r5.model.PrimitiveType;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.TimeType;
import org.hl7.fhir.r5.model.UnsignedIntType;
import org.hl7.fhir.r5.model.UriType;
import org.hl7.fhir.r5.model.UrlType;
import org.hl7.fhir.r5.model.UuidType;
import org.junit.Test;

import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import de.fhlintstone.accessors.model.StringifiedValue;

public class PrimitiveTypeAccessorR5Test {

    /**
     * Creates an accessor without a cache (the cache is only kept for lookup purposes
     * and is not touched while constructing the wrapper).
     */
    private static PrimitiveTypeAccessorR5<?> createAccessor(final PrimitiveType<?> type) {
        return new PrimitiveTypeAccessorR5<>(null, type);
    }

    /**
     * Verifies that {@code isType} returns {@literal true} for the expected datatype
     * and {@literal false} for every other supported datatype.
     */
    private static void assertDatatypeMatch(final PrimitiveType<?> type, final PrimitiveDatatype expected) {
        final PrimitiveTypeAccessorR5<?> accessor = createAccessor(type);
        for (final PrimitiveDatatype candidate : PrimitiveDatatype.values()) {
            assertEquals("isType(" + candidate + ") for " + type.getClass().getSimpleName(),
                    expected == candidate, accessor.isType(candidate));
        }
    }

    private static void assertUnsupportedForStringConversion(final PrimitiveType<?> type) {
        try {
            createAccessor(type).getStringifiedValue();
            fail("Expected an " + UnsupportedTypeException.class.getSimpleName()
                    + " for " + type.getClass().getSimpleName());
        } catch (final UnsupportedTypeException e) {
            // expected
            assertNotNull(e);
        }
    }

    private static void assertEmptyStringifiedValue(final PrimitiveType<?> type) {
        final Optional<StringifiedValue> result = createAccessor(type).getStringifiedValue();
        assertNotNull("Result must never be null", result);
        assertFalse("Empty primitive type must lead to an empty result for "
                + type.getClass().getSimpleName(), result.isPresent());
    }

    private static void assertStringValue(final PrimitiveType<?> type, final String expectedPart) {
        final Optional<StringifiedValue> result = createAccessor(type).getStringifiedValue();
        assertTrue("Result must be present for " + type.getClass().getSimpleName(), result.isPresent());
        final StringifiedValue value = result.get();
        assertNotNull(value);
        assertNotNull(value.toString());
        assertThat(value.toString(), containsString(expectedPart));
    }

    @Test
    public void testConstructorCreatesWrapper() {
        final StringType type = new StringType("foo");
        final PrimitiveTypeAccessorR5<StringType> accessor = new PrimitiveTypeAccessorR5<>(null, type);

        assertNotNull(accessor);
        assertTrue(accessor instanceof PrimitiveTypeAccessorR5);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
    }

    @Test
    public void testIsTypeBoolean() {
        assertDatatypeMatch(new BooleanType(Boolean.TRUE), PrimitiveDatatype.BOOLEAN);
    }

    @Test
    public void testIsTypeCanonical() {
        assertDatatypeMatch(new CanonicalType("https://example.org/CodeSystem/cs"), PrimitiveDatatype.CANONICAL);
    }

    @Test
    public void testIsTypeCode() {
        assertDatatypeMatch(new CodeType("active"), PrimitiveDatatype.CODE);
    }

    @Test
    public void testIsTypeDecimal() {
        assertDatatypeMatch(new DecimalType(1.5), PrimitiveDatatype.DECIMAL);
    }

    @Test
    public void testIsTypeId() {
        assertDatatypeMatch(new IdType("Patient-123"), PrimitiveDatatype.ID);
    }

    @Test
    public void testIsTypeInteger64() {
        assertDatatypeMatch(new Integer64Type(9000000000L), PrimitiveDatatype.INTEGER64);
    }

    @Test
    public void testIsTypeInteger() {
        assertDatatypeMatch(new IntegerType(42), PrimitiveDatatype.INTEGER);
    }

    @Test
    public void testIsTypeMarkdown() {
        assertDatatypeMatch(new MarkdownType("# heading"), PrimitiveDatatype.MARKDOWN);
    }

    @Test
    public void testIsTypeOid() {
        assertDatatypeMatch(new OidType("1.2.840.113543"), PrimitiveDatatype.OID);
    }

    @Test
    public void testIsTypePositiveInt() {
        assertDatatypeMatch(new PositiveIntType(7), PrimitiveDatatype.POSITIVEINT);
    }

    @Test
    public void testIsTypeString() {
        assertDatatypeMatch(new StringType("hello"), PrimitiveDatatype.STRING);
    }

    @Test
    public void testIsTypeUnsignedInt() {
        assertDatatypeMatch(new UnsignedIntType(8), PrimitiveDatatype.UNSIGNEDINT);
    }

    @Test
    public void testIsTypeUri() {
        assertDatatypeMatch(new UriType("http://example.org/fhir"), PrimitiveDatatype.URI);
    }

    @Test
    public void testIsTypeUrl() {
        assertDatatypeMatch(new UrlType("http://example.org/fhir/Patient/1"), PrimitiveDatatype.URL);
    }

    @Test
    public void testIsTypeUuid() {
        assertDatatypeMatch(new UuidType("12345678-1234-1234-1234-123456789abc"), PrimitiveDatatype.UUID);
    }

    @Test
    public void testIsTypeBase64Binary() {
        assertDatatypeMatch(new Base64BinaryType(new byte[] {1, 2, 3}), PrimitiveDatatype.BASE64BINARY);
    }

    @Test
    public void testIsTypeDistinguishesSimilarTypes() {
        final PrimitiveTypeAccessorR5<IntegerType> integerAccessor =
                new PrimitiveTypeAccessorR5<>(null, new IntegerType(1));
        final PrimitiveTypeAccessorR5<Integer64Type> integer64Accessor =
                new PrimitiveTypeAccessorR5<>(null, new Integer64Type(1L));
        final PrimitiveTypeAccessorR5<UriType> uriAccessor = new PrimitiveTypeAccessorR5<>(null, new UriType("x"));
        final PrimitiveTypeAccessorR5<UrlType> urlAccessor = new PrimitiveTypeAccessorR5<>(null, new UrlType("x"));
        final PrimitiveTypeAccessorR5<CanonicalType> canonicalAccessor =
                new PrimitiveTypeAccessorR5<>(null, new CanonicalType("x"));
        final PrimitiveTypeAccessorR5<StringType> stringAccessor =
                new PrimitiveTypeAccessorR5<>(null, new StringType("x"));
        final PrimitiveTypeAccessorR5<CodeType> codeAccessor = new PrimitiveTypeAccessorR5<>(null, new CodeType("x"));
        final PrimitiveTypeAccessorR5<IdType> idAccessor = new PrimitiveTypeAccessorR5<>(null, new IdType("x"));
        final PrimitiveTypeAccessorR5<MarkdownType> markdownAccessor =
                new PrimitiveTypeAccessorR5<>(null, new MarkdownType("x"));

        assertFalse(integerAccessor.isType(PrimitiveDatatype.INTEGER64));
        assertTrue(integer64Accessor.isType(PrimitiveDatatype.INTEGER64));
        assertFalse(integer64Accessor.isType(PrimitiveDatatype.INTEGER));

        assertTrue(uriAccessor.isType(PrimitiveDatatype.URI));
        assertFalse(uriAccessor.isType(PrimitiveDatatype.URL));
        assertTrue(urlAccessor.isType(PrimitiveDatatype.URL));
        assertFalse(urlAccessor.isType(PrimitiveDatatype.URI));

        assertTrue(canonicalAccessor.isType(PrimitiveDatatype.CANONICAL));
        assertFalse(canonicalAccessor.isType(PrimitiveDatatype.URI));

        assertTrue(stringAccessor.isType(PrimitiveDatatype.STRING));
        assertFalse(stringAccessor.isType(PrimitiveDatatype.CODE));
        assertFalse(stringAccessor.isType(PrimitiveDatatype.ID));
        assertFalse(stringAccessor.isType(PrimitiveDatatype.MARKDOWN));

        assertTrue(codeAccessor.isType(PrimitiveDatatype.CODE));
        assertTrue(idAccessor.isType(PrimitiveDatatype.ID));
        assertTrue(markdownAccessor.isType(PrimitiveDatatype.MARKDOWN));
    }

    @Test
    public void testGetStringifiedValueEmptyTypes() {
        assertEmptyStringifiedValue(new StringType());
        assertEmptyStringifiedValue(new BooleanType());
        assertEmptyStringifiedValue(new DecimalType());
        assertEmptyStringifiedValue(new IntegerType());
        assertEmptyStringifiedValue(new Integer64Type());
        assertEmptyStringifiedValue(new PositiveIntType());
        assertEmptyStringifiedValue(new UnsignedIntType());
        assertEmptyStringifiedValue(new UriType());
        assertEmptyStringifiedValue(new UrlType());
        assertEmptyStringifiedValue(new CodeType());
        assertEmptyStringifiedValue(new MarkdownType());
        assertEmptyStringifiedValue(new CanonicalType());
        assertEmptyStringifiedValue(new IdType());
        assertEmptyStringifiedValue(new OidType());
        assertEmptyStringifiedValue(new UuidType());
        // unsupported datatypes are short-circuited as long as they are empty
        assertEmptyStringifiedValue(new DateType());
        assertEmptyStringifiedValue(new DateTimeType());
        assertEmptyStringifiedValue(new InstantType());
        assertEmptyStringifiedValue(new TimeType());
    }

    @Test
    public void testGetStringifiedValueBoolean() {
        assertStringValue(new BooleanType(Boolean.TRUE), "true");
        assertStringValue(new BooleanType(Boolean.FALSE), "false");
    }

    @Test
    public void testGetStringifiedValueNumericTypes() {
        assertStringValue(new DecimalType(1.5), "1.5");
        assertStringValue(new IntegerType(42), "42");
        assertStringValue(new Integer64Type(9000000000L), "9000000000");
        assertStringValue(new PositiveIntType(7), "7");
        assertStringValue(new UnsignedIntType(8), "8");
    }

    @Test
    public void testGetStringifiedValueStringLikeTypes() {
        assertStringValue(new StringType("hello world"), "hello world");
        assertStringValue(new CodeType("active"), "active");
        assertStringValue(new MarkdownType("# heading"), "# heading");
        assertStringValue(new CanonicalType("https://example.org/CodeSystem/cs"), "https://example.org/CodeSystem/cs");
        assertStringValue(new IdType("Patient-123"), "Patient-123");
        assertStringValue(new OidType("1.2.840.113543"), "1.2.840.113543");
        assertStringValue(new UriType("http://example.org/fhir"), "http://example.org/fhir");
        assertStringValue(new UrlType("http://example.org/fhir/Patient/1"), "http://example.org/fhir/Patient/1");
        assertStringValue(new UuidType("12345678-1234-1234-1234-123456789abc"),
                "12345678-1234-1234-1234-123456789abc");
    }

    @Test
    public void testGetStringifiedValueUsesSetValueAsSetterMethod() {
        final Optional<StringifiedValue> result =
                createAccessor(new StringType("foo")).getStringifiedValue();
        assertTrue(result.isPresent());
        assertThat(result.get().toString(), containsString("setValue"));
    }

    @Test
    public void testGetStringifiedValueUnsupportedTypes() {
        assertUnsupportedForStringConversion(new Base64BinaryType(new byte[] {1, 2, 3}));
    }

    @Test
    public void testGetStringifiedValueConsistentWithIsType() {
        final PrimitiveTypeAccessorR5<StringType> accessor =
                new PrimitiveTypeAccessorR5<>(null, new StringType("bar"));
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertTrue(accessor.getStringifiedValue().isPresent());

        final PrimitiveTypeAccessorR5<Base64BinaryType> binaryAccessor =
                new PrimitiveTypeAccessorR5<>(null, new Base64BinaryType(new byte[] {1, 2, 3}));
        assertTrue(binaryAccessor.isType(PrimitiveDatatype.BASE64BINARY));
        assertUnsupportedForStringConversion(binaryAccessor.getWrappedTypeForTest());
    }

    /**
     * Small helper type holder used by {@link #testGetStringifiedValueConsistentWithIsType()}
     * to avoid unchecked casts in the test above.
     */
    private static final class TestSupport {
        private TestSupport() {
        }
    }
}

The last test method references a helper that does not exist on the class under test, so here is the corrected, complete version:

###Test START##
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Optional;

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
import org.hl7.fhir.r5.model.PrimitiveType;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.TimeType;
import org.hl7.fhir.r5.model.UnsignedIntType;
import org.hl7.fhir.r5.model.UriType;
import org.hl7.fhir.r5.model.UrlType;
import org.hl7.fhir.r5.model.UuidType;
import org.junit.Test;

import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import de.fhlintstone.accessors.model.StringifiedValue;

public class PrimitiveTypeAccessorR5Test {

    private static PrimitiveTypeAccessorR5<?> createAccessor(final PrimitiveType<?> type) {
        return new PrimitiveTypeAccessorR5<>(null, type);
    }

    private static void assertDatatypeMatch(final PrimitiveType<?> type, final PrimitiveDatatype expected) {
        final PrimitiveTypeAccessorR5<?> accessor = createAccessor(type);
        for (final PrimitiveDatatype candidate : PrimitiveDatatype.values()) {
            assertEquals("isType(" + candidate + ") for " + type.getClass().getSimpleName(),
                    expected == candidate, accessor.isType(candidate));
        }
    }

    private static void assertUnsupportedForStringConversion(final PrimitiveType<?> type) {
        try {
            createAccessor(type).getStringifiedValue();
            fail("Expected an " + UnsupportedTypeException.class.getSimpleName()
                    + " for " + type.getClass().getSimpleName());
        } catch (final UnsupportedTypeException e) {
            assertNotNull(e);
        }
    }

    private static void assertEmptyStringifiedValue(final PrimitiveType<?> type) {
        final Optional<StringifiedValue> result = createAccessor(type).getStringifiedValue();
        assertNotNull("Result must never be null", result);
        assertFalse("Empty primitive type must lead to an empty result for "
                + type.getClass().getSimpleName(), result.isPresent());
    }

    private static void assertStringValue(final PrimitiveType<?> type, final String expectedPart) {
        final Optional<StringifiedValue> result = createAccessor(type).getStringifiedValue();
        assertTrue("Result must be present for " + type.getClass().getSimpleName(), result.isPresent());
        final StringifiedValue value = result.get();
        assertNotNull(value);
        assertNotNull(value.toString());
        assertThat(value.toString(), containsString(expectedPart));
    }

    @Test
    public void testConstructorCreatesWrapper() {
        final StringType type = new StringType("foo");
        final PrimitiveTypeAccessorR5<StringType> accessor = new PrimitiveTypeAccessorR5<>(null, type);

        assertNotNull(accessor);
        assertTrue(accessor instanceof PrimitiveTypeAccessorR5);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
    }

    @Test
    public void testIsTypeBoolean() {
        assertDatatypeMatch(new BooleanType(Boolean.TRUE), PrimitiveDatatype.BOOLEAN);
    }

    @Test
    public void testIsTypeCanonical() {
        assertDatatypeMatch(new CanonicalType("https://example.org/CodeSystem/cs"), PrimitiveDatatype.CANONICAL);
    }

    @Test
    public void testIsTypeCode() {
        assertDatatypeMatch(new CodeType("active"), PrimitiveDatatype.CODE);
    }

    @Test
    public void testIsTypeDecimal() {
        assertDatatypeMatch(new DecimalType(1.5), PrimitiveDatatype.DECIMAL);
    }

    @Test
    public void testIsTypeId() {
        assertDatatypeMatch(new IdType("Patient-123"), PrimitiveDatatype.ID);
    }

    @Test
    public void testIsTypeInteger64() {
        assertDatatypeMatch(new Integer64Type(9000000000L), PrimitiveDatatype.INTEGER64);
    }

    @Test
    public void testIsTypeInteger() {
        assertDatatypeMatch(new IntegerType(42), PrimitiveDatatype.INTEGER);
    }

    @Test
    public void testIsTypeMarkdown() {
        assertDatatypeMatch(new MarkdownType("# heading"), PrimitiveDatatype.MARKDOWN);
    }

    @Test
    public void testIsTypeOid() {
        assertDatatypeMatch(new OidType("1.2.840.113543"), PrimitiveDatatype.OID);
    }

    @Test
    public void testIsTypePositiveInt() {
        assertDatatypeMatch(new PositiveIntType(7), PrimitiveDatatype.POSITIVEINT);
    }

    @Test
    public void testIsTypeString() {
        assertDatatypeMatch(new StringType("hello"), PrimitiveDatatype.STRING);
    }

    @Test
    public void testIsTypeUnsignedInt() {
        assertDatatypeMatch(new UnsignedIntType(8), PrimitiveDatatype.UNSIGNEDINT);
    }

    @Test
    public void testIsTypeUri() {
        assertDatatypeMatch(new UriType("http://example.org/fhir"), PrimitiveDatatype.URI);
    }

    @Test
    public void testIsTypeUrl() {
        assertDatatypeMatch(new UrlType("http://example.org/fhir/Patient/1"), PrimitiveDatatype.URL);
    }

    @Test
    public void testIsTypeUuid() {
        assertDatatypeMatch(new UuidType("12345678-1234-1234-1234-123456789abc"), PrimitiveDatatype.UUID);
    }

    @Test
    public void testIsTypeBase64Binary() {
        assertDatatypeMatch(new Base64BinaryType(new byte[] {1, 2, 3}), PrimitiveDatatype.BASE64BINARY);
    }

    @Test
    public void testIsTypeDistinguishesSimilarTypes() {
        final PrimitiveTypeAccessorR5<IntegerType> integerAccessor =
                new PrimitiveTypeAccessorR5<>(null, new IntegerType(1));
        final PrimitiveTypeAccessorR5<Integer64Type> integer64Accessor =
                new PrimitiveTypeAccessorR5<>(null, new Integer64Type(1L));
        final PrimitiveTypeAccessorR5<UriType> uriAccessor = new PrimitiveTypeAccessorR5<>(null, new UriType("x"));
        final PrimitiveTypeAccessorR5<UrlType> urlAccessor = new PrimitiveTypeAccessorR5<>(null, new UrlType("x"));
        final PrimitiveTypeAccessorR5<CanonicalType> canonicalAccessor =
                new PrimitiveTypeAccessorR5<>(null, new CanonicalType("x"));
        final PrimitiveTypeAccessorR5<StringType> stringAccessor =
                new PrimitiveTypeAccessorR5<>(null, new StringType("x"));
        final PrimitiveTypeAccessorR5<CodeType> codeAccessor = new PrimitiveTypeAccessorR5<>(null, new CodeType("x"));
        final PrimitiveTypeAccessorR5<IdType> idAccessor = new PrimitiveTypeAccessorR5<>(null, new IdType("x"));
        final PrimitiveTypeAccessorR5<MarkdownType> markdownAccessor =
                new PrimitiveTypeAccessorR5<>(null, new MarkdownType("x"));

        assertFalse(integerAccessor.isType(PrimitiveDatatype.INTEGER64));
        assertTrue(integer64Accessor.isType(PrimitiveDatatype.INTEGER64));
        assertFalse(integer64Accessor.isType(PrimitiveDatatype.INTEGER));

        assertTrue(uriAccessor.isType(PrimitiveDatatype.URI));
        assertFalse(uriAccessor.isType(PrimitiveDatatype.URL));
        assertTrue(urlAccessor.isType(PrimitiveDatatype.URL));
        assertFalse(urlAccessor.isType(PrimitiveDatatype.URI));

        assertTrue(canonicalAccessor.isType(PrimitiveDatatype.CANONICAL));
        assertFalse(canonicalAccessor.isType(PrimitiveDatatype.URI));

        assertTrue(stringAccessor.isType(PrimitiveDatatype.STRING));
        assertFalse(stringAccessor.isType(PrimitiveDatatype.CODE));
        assertFalse(stringAccessor.isType(PrimitiveDatatype.ID));
        assertFalse(stringAccessor.isType(PrimitiveDatatype.MARKDOWN));

        assertTrue(codeAccessor.isType(PrimitiveDatatype.CODE));
        assertTrue(idAccessor.isType(PrimitiveDatatype.ID));
        assertTrue(markdownAccessor.isType(PrimitiveDatatype.MARKDOWN));
    }

    @Test
    public void testGetStringifiedValueEmptyTypes() {
        assertEmptyStringifiedValue(new StringType());
        assertEmptyStringifiedValue(new BooleanType());
        assertEmptyStringifiedValue(new DecimalType());
        assertEmptyStringifiedValue(new IntegerType());
        assertEmptyStringifiedValue(new Integer64Type());
        assertEmptyStringifiedValue(new PositiveIntType());
        assertEmptyStringifiedValue(new UnsignedIntType());
        assertEmptyStringifiedValue(new UriType());
        assertEmptyStringifiedValue(new UrlType());
        assertEmptyStringifiedValue(new CodeType());
        assertEmptyStringifiedValue(new MarkdownType());
        assertEmptyStringifiedValue(new CanonicalType());
        assertEmptyStringifiedValue(new IdType());
        assertEmptyStringifiedValue(new OidType());
        assertEmptyStringifiedValue(new UuidType());
        // unsupported datatypes are short-circuited as long as they are empty
        assertEmptyStringifiedValue(new DateType());
        assertEmptyStringifiedValue(new DateTimeType());
        assertEmptyStringifiedValue(new InstantType());
        assertEmptyStringifiedValue(new TimeType());
    }

    @Test
    public void testGetStringifiedValueBoolean() {
        assertStringValue(new BooleanType(Boolean.TRUE), "true");
        assertStringValue(new BooleanType(Boolean.FALSE), "false");
    }

    @Test
    public void testGetStringifiedValueNumericTypes() {
        assertStringValue(new DecimalType(1.5), "1.5");
        assertStringValue(new IntegerType(42), "42");
        assertStringValue(new Integer64Type(9000000000L), "9000000000");
        assertStringValue(new PositiveIntType(7), "7");
        assertStringValue(new UnsignedIntType(8), "8");
    }

    @Test
    public void testGetStringifiedValueStringLikeTypes() {
        assertStringValue(new StringType("hello world"), "hello world");
        assertStringValue(new CodeType("active"), "active");
        assertStringValue(new MarkdownType("# heading"), "# heading");
        assertStringValue(new CanonicalType("https://example.org/CodeSystem/cs"), "https://example.org/CodeSystem/cs");
        assertStringValue(new IdType("Patient-123"), "Patient-123");
        assertStringValue(new OidType("1.2.840.113543"), "1.2.840.113543");
        assertStringValue(new UriType("http://example.org/fhir"), "http://example.org/fhir");
        assertStringValue(new UrlType("http://example.org/fhir/Patient/1"), "http://example.org/fhir/Patient/1");
        assertStringValue(new UuidType("12345678-1234-1234-1234-123456789abc"),
                "12345678-1234-1234-1234-123456789abc");
    }

    @Test
    public void testGetStringifiedValueUsesSetValueAsSetterMethod() {
        final Optional<StringifiedValue> result = createAccessor(new StringType("foo")).getStringifiedValue();
        assertTrue(result.isPresent());
        assertThat(result.get().toString(), containsString("setValue"));
    }

    @Test
    public void testGetStringifiedValueUnsupportedTypes() {
        assertUnsupportedForStringConversion(new Base64BinaryType(new byte[] {1, 2, 3}));
    }

    @Test
    public void testIsTypeAndStringifiedValueAreConsistent() {
        final PrimitiveTypeAccessorR5<StringType> accessor =
                new PrimitiveTypeAccessorR5<>(null, new StringType("bar"));
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertTrue(accessor.getStringifiedValue().isPresent());

        final PrimitiveTypeAccessorR5<Base64BinaryType> binaryAccessor =
                new PrimitiveTypeAccessorR5<>(null, new Base64BinaryType(new byte[] {1, 2, 3}));
        assertTrue(binaryAccessor.isType(PrimitiveDatatype.BASE64BINARY));
        assertUnsupportedForStringConversion(new Base64BinaryType(new byte[] {1, 2, 3}));
    }
}
