
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Optional;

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
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UuidType;
import org.junit.Test;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.mockito.Mockito;

/**
 * Tests for {@link PrimitiveTypeAccessorR4}.
 */
public class PrimitiveTypeAccessorR4Test {

    /**
     * Helper that builds an accessor around a real FHIR R4 primitive type.
     */
    private static <T> PrimitiveTypeAccessorR4<T> accessorFor(final PrimitiveType<T> type) {
        return new PrimitiveTypeAccessorR4<T>(Mockito.mock(IAccessorCache.class), type);
    }

    private static void assertNoValue(final Optional<StringifiedValue> value) {
        assertThat("expected an empty Optional", value.isPresent(), is(false));
    }

    private static void assertValue(final Optional<StringifiedValue> value) {
        assertTrue("expected a stringified value", value.isPresent());
        final StringifiedValue stringifiedValue = value.get();
        assertThat(stringifiedValue, is(notNullValue()));
        assertThat(stringifiedValue.toString(), is(notNullValue()));
    }

    @Test
    public void testConstructorBuildsExpectedTypeHierarchy() {
        final PrimitiveTypeAccessorR4<String> accessor = accessorFor(new StringType("foo"));

        assertThat(accessor, is(instanceOf(IPrimitiveTypeAccessor.class)));
        assertThat(accessor, is(instanceOf(ITypeAccessor.class)));
        assertThat(accessor, is(instanceOf(IElementAccessor.class)));
        assertThat(accessor, is(instanceOf(IBaseAccessor.class)));
        assertThat(accessor, is(instanceOf(TypeAccessorR4.class)));
        assertThat(accessor, is(instanceOf(ElementAccessorR4.class)));
        assertThat(accessor, is(instanceOf(BaseAccessorR4.class)));
        assertThat(accessor, is(instanceOf(Accessor.class)));
    }

    @Test
    public void testIsTypeReturnsTrueForMatchingDatatypes() {
        assertTrue(accessorFor(new Base64BinaryType()).isType(PrimitiveDatatype.BASE64BINARY));
        assertTrue(accessorFor(new BooleanType(true)).isType(PrimitiveDatatype.BOOLEAN));
        assertTrue(accessorFor(new CanonicalType("canonical")).isType(PrimitiveDatatype.CANONICAL));
        assertTrue(accessorFor(new CodeType("code")).isType(PrimitiveDatatype.CODE));
        assertTrue(accessorFor(new DateType("2020-01-01")).isType(PrimitiveDatatype.DATE));
        assertTrue(accessorFor(new DateTimeType("2020-01-01T00:00:00Z")).isType(PrimitiveDatatype.DATETIME));
        assertTrue(accessorFor(new DecimalType("3.14")).isType(PrimitiveDatatype.DECIMAL));
        assertTrue(accessorFor(new IdType("identifier")).isType(PrimitiveDatatype.ID));
        assertTrue(accessorFor(new InstantType()).isType(PrimitiveDatatype.INSTANT));
        assertTrue(accessorFor(new IntegerType(42)).isType(PrimitiveDatatype.INTEGER));
        assertTrue(accessorFor(new MarkdownType("# markdown")).isType(PrimitiveDatatype.MARKDOWN));
        assertTrue(accessorFor(new OidType("1.2.3.4")).isType(PrimitiveDatatype.OID));
        assertTrue(accessorFor(new PositiveIntType()).isType(PrimitiveDatatype.POSITIVEINT));
        assertTrue(accessorFor(new StringType("string")).isType(PrimitiveDatatype.STRING));
        assertTrue(accessorFor(new TimeType()).isType(PrimitiveDatatype.TIME));
        assertTrue(accessorFor(new UnsignedIntType()).isType(PrimitiveDatatype.UNSIGNEDINT));
        assertTrue(accessorFor(new UriType("uri")).isType(PrimitiveDatatype.URI));
        assertTrue(accessorFor(new UrlType("https://example.com")).isType(PrimitiveDatatype.URL));
        assertTrue(accessorFor(new UuidType()).isType(PrimitiveDatatype.UUID));
    }

    @Test
    public void testIsTypeReturnsFalseForAllOtherDatatypes() {
        final PrimitiveTypeAccessorR4<String> stringAccessor = accessorFor(new StringType("string"));
        final PrimitiveTypeAccessorR4<Integer> integerAccessor = accessorFor(new IntegerType(7));

        for (final PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            if (datatype == PrimitiveDatatype.STRING || datatype == PrimitiveDatatype.INTEGER64) {
                continue;
            }
            assertFalse(datatype.name(), stringAccessor.isType(datatype));
        }

        for (final PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            if (datatype == PrimitiveDatatype.INTEGER || datatype == PrimitiveDatatype.INTEGER64) {
                continue;
            }
            assertFalse(datatype.name(), integerAccessor.isType(datatype));
        }
    }

    @Test
    public void testIsTypeDistinguishesSubclassRelatedTypes() {
        final PrimitiveTypeAccessorR4<String> urlAccessor = accessorFor(new UrlType("https://example.com"));
        assertFalse(urlAccessor.isType(PrimitiveDatatype.URI));
        assertFalse(urlAccessor.isType(PrimitiveDatatype.STRING));

        final PrimitiveTypeAccessorR4<String> uriAccessor = accessorFor(new UriType("uri"));
        assertFalse(uriAccessor.isType(PrimitiveDatatype.URL));
        assertFalse(uriAccessor.isType(PrimitiveDatatype.CANONICAL));

        final PrimitiveTypeAccessorR4<Integer> decimalAccessor = accessorFor(new DecimalType("1.5"));
        assertFalse(decimalAccessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse(decimalAccessor.isType(PrimitiveDatatype.POSITIVEINT));
        assertFalse(decimalAccessor.isType(PrimitiveDatatype.UNSIGNEDINT));
    }

    @Test
    public void testIsTypeThrowsIllegalArgumentForUnsupportedDatatype() {
        final PrimitiveTypeAccessorR4<String> accessor = accessorFor(new StringType("string"));

        try {
            accessor.isType(PrimitiveDatatype.INTEGER64);
            fail("an IllegalArgumentException was expected");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("INTEGER64"));
        }
    }

    @Test
    public void testGetStringifiedValueIsEmptyIfPrimitiveTypeIsEmpty() {
        assertNoValue(accessorFor(new StringType()).getStringifiedValue());
        assertNoValue(accessorFor(new BooleanType()).getStringifiedValue());
        assertNoValue(accessorFor(new IntegerType()).getStringifiedValue());
        assertNoValue(accessorFor(new DecimalType()).getStringifiedValue());
        assertNoValue(accessorFor(new CanonicalType()).getStringifiedValue());
        assertNoValue(accessorFor(new CodeType()).getStringifiedValue());
        assertNoValue(accessorFor(new IdType()).getStringifiedValue());
        assertNoValue(accessorFor(new MarkdownType()).getStringifiedValue());
        assertNoValue(accessorFor(new OidType()).getStringifiedValue());
        assertNoValue(accessorFor(new PositiveIntType()).getStringifiedValue());
        assertNoValue(accessorFor(new UnsignedIntType()).getStringifiedValue());
        assertNoValue(accessorFor(new UriType()).getStringifiedValue());
        assertNoValue(accessorFor(new UrlType()).getStringifiedValue());
        assertNoValue(accessorFor(new UuidType()).getStringifiedValue());
    }

    @Test
    public void testGetStringifiedValueForBooleanType() {
        assertValue(accessorFor(new BooleanType(true)).getStringifiedValue());
        assertValue(accessorFor(new BooleanType(false)).getStringifiedValue());
    }

    @Test
    public void testGetStringifiedValueForNumericTypes() {
        assertValue(accessorFor(new IntegerType(42)).getStringifiedValue());
        assertValue(accessorFor(new IntegerType(-42)).getStringifiedValue());
        assertValue(accessorFor(new DecimalType("3.14")).getStringifiedValue());
        assertValue(accessorFor(new DecimalType("0")).getStringifiedValue());
    }

    @Test
    public void testGetStringifiedValueForStringLikeTypes() {
        assertValue(accessorFor(new StringType("hello world")).getStringifiedValue());
        assertValue(accessorFor(new CanonicalType("http://example.org/StructureDefinition/x")).getStringifiedValue());
        assertValue(accessorFor(new CodeType("active")).getStringifiedValue());
        assertValue(accessorFor(new IdType("element-id")).getStringifiedValue());
        assertValue(accessorFor(new MarkdownType("**bold**")).getStringifiedValue());
        assertValue(accessorFor(new OidType("1.2.276.0.7.1")).getStringifiedValue());
        assertValue(accessorFor(new UriType("http://example.org")).getStringifiedValue());
        assertValue(accessorFor(new UrlType("https://example.org/fhir")).getStringifiedValue());
    }

    @Test
    public void testGetStringifiedValueThrowsUnsupportedTypeExceptionForDateTypes() {
        try {
            accessorFor(new DateType("2020-01-01")).getStringifiedValue();
            fail("an UnsupportedTypeException was expected");
        } catch (final UnsupportedTypeException e) {
            assertThat(e, is(instanceOf(UnsupportedTypeException.class)));
        }

        try {
            accessorFor(new DateTimeType("2020-01-01T12:00:00Z")).getStringifiedValue();
            fail("an UnsupportedTypeException was expected");
        } catch (final UnsupportedTypeException e) {
            assertThat(e, is(instanceOf(UnsupportedTypeException.class)));
        }
    }

    @Test
    public void testGetStringifiedValueThrowsUnsupportedTypeExceptionForBase64Binary() {
        final Base64BinaryType base64BinaryType = new Base64BinaryType();
        base64BinaryType.setValue(new byte[] { 1, 2, 3 });

        try {
            accessorFor(base64BinaryType).getStringifiedValue();
            fail("an UnsupportedTypeException was expected");
        } catch (final UnsupportedTypeException e) {
            assertThat(e, is(instanceOf(UnsupportedTypeException.class)));
        }
    }

    @Test
    public void testGetStringifiedValueIsEmptyForUnsupportedTypesWithoutValue() {
        assertNoValue(accessorFor(new DateType()).getStringifiedValue());
        assertNoValue(accessorFor(new DateTimeType()).getStringifiedValue());
        assertNoValue(accessorFor(new InstantType()).getStringifiedValue());
        assertNoValue(accessorFor(new TimeType()).getStringifiedValue());
        assertNoValue(accessorFor(new Base64BinaryType()).getStringifiedValue());
    }

    @Test
    public void testIsTypeAndGetStringifiedValueAreRepeatable() {
        final PrimitiveTypeAccessorR4<String> accessor = accessorFor(new StringType("once"));

        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertValue(accessor.getStringifiedValue());

        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertValue(accessor.getStringifiedValue());

        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER));
    }
}

