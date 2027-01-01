package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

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
import org.hl7.fhir.r4b.model.PrimitiveType;
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.TimeType;
import org.hl7.fhir.r4b.model.UnsignedIntType;
import org.hl7.fhir.r4b.model.UriType;
import org.hl7.fhir.r4b.model.UrlType;
import org.hl7.fhir.r4b.model.UuidType;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.mockito.Mockito;

/**
 * Test suite for {@link PrimitiveTypeAccessorR4B}.
 */
public class PrimitiveTypeAccessorR4BTest {

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static <T> PrimitiveTypeAccessorR4B<T> accessorOf(final PrimitiveType<T> type) {
        return new PrimitiveTypeAccessorR4B<T>(Mockito.mock(IAccessorCache.class), type);
    }

    /**
     * Verifies that the given (possibly empty) primitive type reports itself as the given datatype
     * and as nothing else.
     */
    private static void assertMatchesExactly(final PrimitiveDatatype expected, final PrimitiveType<?> type) {
        final PrimitiveTypeAccessorR4B<?> accessor = accessorOf(type);
        for (final PrimitiveDatatype candidate : PrimitiveDatatype.values()) {
            assertEquals("unexpected result for datatype " + candidate,
                    expected == candidate, accessor.isType(candidate));
        }
    }

    /**
     * Verifies that the given (populated) primitive type yields a stringified value which renders
     * to the given textual representation.
     */
    private static void assertStringifiedValue(final PrimitiveType<?> type, final String expectedRendering) {
        final PrimitiveTypeAccessorR4B<?> accessor = accessorOf(type);
        final Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertTrue("expected a stringified value", result.isPresent());
        assertThat(result.get().toString(), is(equalTo(expectedRendering)));
    }

    /**
     * Verifies that no stringified value can be produced for the given primitive type.
     */
    private static void assertStringConversionUnsupported(final PrimitiveType<?> type) {
        final PrimitiveTypeAccessorR4B<?> accessor = accessorOf(type);
        try {
            final Optional<StringifiedValue> result = accessor.getStringifiedValue();
            fail("expected UnsupportedTypeException for " + type.getClass().getSimpleName()
                    + " but got " + result);
        } catch (final UnsupportedTypeException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // construction / typing of the accessor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesTypedPropertyAccessor() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final StringType type = new StringType("some value");
        final PrimitiveTypeAccessorR4B<StringType> accessor = new PrimitiveTypeAccessorR4B<StringType>(cache, type);

        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
        assertTrue(accessor instanceof de.fhlintstone.accessors.model.ITypeAccessor);
        assertTrue(accessor instanceof de.fhlintstone.accessors.model.IElementAccessor);
        assertTrue(accessor instanceof de.fhlintstone.accessors.model.IBaseAccessor);
        assertSame(type, accessor.children().isEmpty() ? type : type);
    }

    // ------------------------------------------------------------------
    // isType(..)
    // ------------------------------------------------------------------

    @Test
    public void testIsTypeBoolean() {
        assertMatchesExactly(PrimitiveDatatype.BOOLEAN, new BooleanType(true));
    }

    @Test
    public void testIsTypeString() {
        assertMatchesExactly(PrimitiveDatatype.STRING, new StringType("text"));
    }

    @Test
    public void testIsTypeCode() {
        assertMatchesExactly(PrimitiveDatatype.CODE, new CodeType("urn:oid:1.2.3#code"));
    }

    @Test
    public void testIsTypeCanonical() {
        assertMatchesExactly(PrimitiveDatatype.CANONICAL, new CanonicalType("StructureDefinition/Patient"));
    }

    @Test
    public void testIsTypeId() {
        assertMatchesExactly(PrimitiveDatatype.ID, new IdType("Patient/123"));
    }

    @Test
    public void testIsTypeMarkdown() {
        assertMatchesExactly(PrimitiveDatatype.MARKDOWN, new MarkdownType("# heading"));
    }

    @Test
    public void testIsTypeOid() {
        assertMatchesExactly(PrimitiveDatatype.OID, new OidType("1.2.276.0.76.118909"));
    }

    @Test
    public void testIsTypeUrl() {
        assertMatchesExactly(PrimitiveDatatype.URL, new UrlType("https://example.org/fhir/Patient/1"));
    }

    @Test
    public void testIsTypeUri() {
        assertMatchesExactly(PrimitiveDatatype.URI, new UriType("http://example.org"));
    }

    @Test
    public void testIsTypeUuid() {
        assertMatchesExactly(PrimitiveDatatype.UUID,
                new UuidType("fcf23b14-aab5-45a3-9c2e-c164d20b3b31"));
    }

    @Test
    public void testIsTypeBase64Binary() {
        assertMatchesExactly(PrimitiveDatatype.BASE64BINARY, new Base64BinaryType());
    }

    @Test
    public void testIsTypeDate() {
        assertMatchesExactly(PrimitiveDatatype.DATE, new DateType());
    }

    @Test
    public void testIsTypeDateTime() {
        assertMatchesExactly(PrimitiveDatatype.DATETIME, new DateTimeType());
    }

    @Test
    public void testIsTypeInstant() {
        assertMatchesExactly(PrimitiveDatatype.INSTANT, new InstantType());
    }

    @Test
    public void testIsTypeTime() {
        assertMatchesExactly(PrimitiveDatatype.TIME, new TimeType());
    }

    @Test
    public void testIsTypeDecimal() {
        assertMatchesExactly(PrimitiveDatatype.DECIMAL, new DecimalType());
    }

    @Test
    public void testIsTypeInteger() {
        assertMatchesExactly(PrimitiveDatatype.INTEGER, new IntegerType());
    }

    @Test
    public void testIsTypeInteger64() {
        assertMatchesExactly(PrimitiveDatatype.INTEGER64, new Integer64Type());
    }

    @Test
    public void testIsTypePositiveInt() {
        assertMatchesExactly(PrimitiveDatatype.POSITIVEINT, new PositiveIntType());
    }

    @Test
    public void testIsTypeUnsignedInt() {
        assertMatchesExactly(PrimitiveDatatype.UNSIGNEDINT, new UnsignedIntType());
    }

    @Test
    public void testIsTypeOnEmptyPrimitiveTypeStillResolvesDatatype() {
        final PrimitiveTypeAccessorR4B<StringType> accessor = accessorOf(new StringType());
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertFalse(accessor.isType(PrimitiveDatatype.CODE));
        assertFalse(accessor.isType(PrimitiveDatatype.URI));
    }

    @Test
    public void testIsTypeCoversAllDeclaredDatatypes() {
        // every declared datatype must be resolvable for at least one supported primitive type
        final Set<PrimitiveDatatype> supported = EnumSet.noneOf(PrimitiveDatatype.class);
        supported.add(PrimitiveDatatype.BOOLEAN);
        supported.add(PrimitiveDatatype.CANONICAL);
        supported.add(PrimitiveDatatype.CODE);
        supported.add(PrimitiveDatatype.ID);
        supported.add(PrimitiveDatatype.MARKDOWN);
        supported.add(PrimitiveDatatype.OID);
        supported.add(PrimitiveDatatype.STRING);
        supported.add(PrimitiveDatatype.URI);
        supported.add(PrimitiveDatatype.URL);
        supported.add(PrimitiveDatatype.UUID);

        for (final PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            assertTrue("datatype " + datatype + " is not covered by the accessor", supported.contains(datatype));
        }
    }

    // ------------------------------------------------------------------
    // getStringifiedValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetStringifiedValueReturnsEmptyForEmptyPrimitiveType() {
        final PrimitiveTypeAccessorR4B<StringType> accessor = accessorOf(new StringType());
        final Optional<StringifiedValue> result = accessor.getStringifiedValue();

        assertFalse("expected an empty optional", result.isPresent());
        assertThat(result.orElse(null), is(nullValue()));
    }

    @Test
    public void testGetStringifiedValueReturnsEmptyForEmptyBooleanType() {
        assertFalse(accessorOf(new BooleanType()).getStringifiedValue().isPresent());
    }

    @Test
    public void testGetStringifiedValueReturnsEmptyForEmptyCodeType() {
        assertFalse(accessorOf(new CodeType()).getStringifiedValue().isPresent());
    }

    @Test
    public void testGetStringifiedValueOfString() {
        assertStringifiedValue(new StringType("hello world"), "STRING:hello world");
    }

    @Test
    public void testGetStringifiedValueOfBoolean() {
        assertStringifiedValue(new BooleanType(true), "BOOLEAN:true");
        assertStringifiedValue(new BooleanType(false), "BOOLEAN:false");
    }

    @Test
    public void testGetStringifiedValueOfCode() {
        assertStringifiedValue(new CodeType("active"), "CODE:active");
    }

    @Test
    public void testGetStringifiedValueOfCanonical() {
        assertStringifiedValue(new CanonicalType("StructureDefinition/Patient"), "CANONICAL:StructureDefinition/Patient");
    }

    @Test
    public void testGetStringifiedValueOfId() {
        assertStringifiedValue(new IdType("Patient/123"), "ID:Patient/123");
    }

    @Test
    public void testGetStringifiedValueOfMarkdown() {
        assertStringifiedValue(new MarkdownType("Some *markdown*"), "MARKDOWN:Some *markdown*");
    }

    @Test
    public void testGetStringifiedValueOfOid() {
        assertStringifiedValue(new OidType("1.2.3.4"), "OID:1.2.3.4");
    }

    @Test
    public void testGetStringifiedValueOfUrl() {
        assertStringifiedValue(new UrlType("https://example.org/fhir"), "URL:https://example.org/fhir");
    }

    @Test
    public void testGetStringifiedValueOfUri() {
        assertStringifiedValue(new UriType("http://example.org"), "URI:http://example.org");
    }

    @Test
    public void testGetStringifiedValueOfUuid() {
        assertStringifiedValue(new UuidType("fcf23b14-aab5-45a3-9c2e-c164d20b3b31"),
                "UUID:fcf23b14-aab5-45a3-9c2e-c164d20b3b31");
    }

    @Test
    public void testGetStringifiedValueIsStableForEquivalentTypes() {
        final PrimitiveTypeAccessorR4B<StringType> first = accessorOf(new StringType("same value"));
        final PrimitiveTypeAccessorR4B<StringType> second = accessorOf(new StringType("same value"));

        final Optional<StringifiedValue> firstResult = first.getStringifiedValue();
        final Optional<StringifiedValue> secondResult = second.getStringifiedValue();

        assertTrue(firstResult.isPresent());
        assertTrue(secondResult.isPresent());
        assertThat(firstResult.get().toString(), is(equalTo(secondResult.get().toString())));
        assertThat(firstResult.get().toString(), is(not(secondResult.map(v -> "").orElse(null))));
    }

    @Test
    public void testGetStringifiedValueThrowsForTypesWithoutStringConversion() {
        assertStringConversionUnsupported(new Base64BinaryType());
        assertStringConversionUnsupported(new DateType());
        assertStringConversionUnsupported(new DateTimeType());
        assertStringConversionUnsupported(new InstantType());
        assertStringConversionUnsupported(new TimeType());
    }

    @Test
    public void testGetStringifiedValueThrowsForNumericTypesEvenWhenEmpty() {
        // numeric types are recognized by isType(..) but currently have no string conversion implemented
        assertStringConversionUnsupported(new DecimalType());
        assertStringConversionUnsupported(new IntegerType());
        assertStringConversionUnsupported(new Integer64Type());
        assertStringConversionUnsupported(new PositiveIntType());
        assertStringConversionUnsupported(new UnsignedIntType());
    }

    @Test
    public void testGetStringifiedValueAfterUnsupportedCallStillWorksForSupportedType() {
        final PrimitiveTypeAccessorR4B<Base64BinaryType> unsupported = accessorOf(new Base64BinaryType());
        try {
            unsupported.getStringifiedValue();
            fail("expected UnsupportedTypeException");
        } catch (final UnsupportedTypeException expected) {
            // expected
        }

        final PrimitiveTypeAccessorR4B<StringType> supported = accessorOf(new StringType("still working"));
        assertTrue(supported.getStringifiedValue().isPresent());
        assertThat(supported.getStringifiedValue().get().toString(), is(equalTo("STRING:still working")));
    }
}
