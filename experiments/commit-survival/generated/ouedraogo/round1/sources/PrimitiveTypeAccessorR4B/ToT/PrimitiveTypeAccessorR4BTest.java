/*
 * Test cases for de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.model.StringifiedValue;
import java.math.BigDecimal;
import java.util.Optional;
import org.hl7.fhir.r4b.model.Base64BinaryType;
import org.hl7.fhir.r4b.model.BooleanType;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.CodeType;
import org.hl7.fhir.r4b.model.DateType;
import org.hl7.fhir.r4b.model.DateTimeType;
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
import org.mockito.Mockito;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests for {@link PrimitiveTypeAccessorR4B}.
 * <p>
 * Only real FHIR R4B model objects are used; the single collaborator ({@link IAccessorCache})
 * is mocked, because it is not part of the behaviour under test.
 */
public class PrimitiveTypeAccessorR4BTest {

    private final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

    // ----------------------------------------------------------------- helpers

    private <T> PrimitiveTypeAccessorR4B<T> accessorFor(PrimitiveType<T> type) {
        return new PrimitiveTypeAccessorR4B<>(cache, type);
    }

    /**
     * Asserts that a stringified value is delivered for the given (non empty) primitive type.
     * The content itself is not part of the API surface under test, therefore only the
     * {@link Optional} contract and the existence of a rendering are verified.
     */
    private void assertStringifiedValueIsProvided(PrimitiveType<?> type) {
        Optional<StringifiedValue> value = accessorFor(type).getStringifiedValue();

        assertNotNull("getStringifiedValue() must never return null", value);
        assertTrue("a StringifiedValue must be provided for " + type.getClass().getSimpleName(),
                value.isPresent());
        assertFalse("the delivered StringifiedValue must have a representation",
                value.get().toString().isEmpty());
    }

    // ------------------------------------------------- construction / wiring

    @Test
    public void constructorWrapsTheGivenPrimitiveType() {
        StringType type = new StringType();
        type.setValue("patient");

        PrimitiveTypeAccessorR4B<String> accessor = accessorFor(type);

        assertNotNull("the accessor must be created", accessor);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof Accessor);
    }

    // ------------------------------------------------------------- isType(..)

    @Test
    public void isTypeRecognisesBooleanType() {
        BooleanType type = new BooleanType();
        type.setValue(Boolean.TRUE);

        PrimitiveTypeAccessorR4B<Boolean> accessor = accessorFor(type);

        assertTrue(accessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse(accessor.isType(PrimitiveDatatype.STRING));
        assertFalse(accessor.isType(PrimitiveDatatype.DECIMAL));
    }

    @Test
    public void isTypeRecognisesStringTypeAndNoOtherDatatype() {
        StringType type = new StringType();
        type.setValue("hello world");

        PrimitiveTypeAccessorR4B<String> accessor = accessorFor(type);

        for (PrimitiveDatatype datatype : PrimitiveDatatype.values()) {
            if (datatype == PrimitiveDatatype.STRING) {
                assertTrue("STRING must be recognised for a StringType", accessor.isType(datatype));
            } else {
                assertFalse("no other datatype must be recognised for a StringType, but "
                        + datatype + " was reported", accessor.isType(datatype));
            }
        }
    }

    @Test
    public void isTypeRecognisesStringLikeDatatypes() {
        CodeType code = new CodeType();
        code.setValue("active");
        assertTrue(accessorFor(code).isType(PrimitiveDatatype.CODE));

        MarkdownType markdown = new MarkdownType();
        markdown.setValue("**important**");
        assertTrue(accessorFor(markdown).isType(PrimitiveDatatype.MARKDOWN));

        CanonicalType canonical = new CanonicalType();
        canonical.setValue("http://example.org/StructureDefinition/patient");
        assertTrue(accessorFor(canonical).isType(PrimitiveDatatype.CANONICAL));

        OidType oid = new OidType();
        oid.setValue("1.2.276.0.76.1234");
        assertTrue(accessorFor(oid).isType(PrimitiveDatatype.OID));

        UrlType url = new UrlType();
        url.setValue("http://example.org/fhir");
        assertTrue(accessorFor(url).isType(PrimitiveDatatype.URL));

        UuidType uuid = new UuidType();
        uuid.setValue("12345678-b5c4-4c32-a2f7-1a2b3c4d5e6f");
        assertTrue(accessorFor(uuid).isType(PrimitiveDatatype.UUID));

        UriType uri = new UriType();
        uri.setValue("http://example.org/fhir/Patient/1");
        assertTrue(accessorFor(uri).isType(PrimitiveDatatype.URI));

        IdType id = new IdType();
        id.setValue("example-id");
        assertTrue(accessorFor(id).isType(PrimitiveDatatype.ID));
    }

    @Test
    public void isTypeRecognisesNumericDatatypes() {
        DecimalType decimal = new DecimalType();
        decimal.setValue(new BigDecimal("1.23"));
        assertTrue(accessorFor(decimal).isType(PrimitiveDatatype.DECIMAL));

        IntegerType integer = new IntegerType();
        integer.setValue(42);
        assertTrue(accessorFor(integer).isType(PrimitiveDatatype.INTEGER));

        PositiveIntType positiveInt = new PositiveIntType();
        positiveInt.setValue(7);
        assertTrue(accessorFor(positiveInt).isType(PrimitiveDatatype.POSITIVEINT));

        UnsignedIntType unsignedInt = new UnsignedIntType();
        unsignedInt.setValue(8);
        assertTrue(accessorFor(unsignedInt).isType(PrimitiveDatatype.UNSIGNEDINT));

        // only the datatype detection is verified here, the value representation of
        // integer64 is not part of the API surface under test
        assertTrue(accessorFor(new Integer64Type()).isType(PrimitiveDatatype.INTEGER64));
    }

    @Test
    public void isTypeRecognisesDateAndBinaryDatatypes() {
        assertTrue(accessorFor(new DateType()).isType(PrimitiveDatatype.DATE));
        assertTrue(accessorFor(new DateTimeType()).isType(PrimitiveDatatype.DATETIME));
        assertTrue(accessorFor(new InstantType()).isType(PrimitiveDatatype.INSTANT));
        assertTrue(accessorFor(new TimeType()).isType(PrimitiveDatatype.TIME));
        assertTrue(accessorFor(new Base64BinaryType()).isType(PrimitiveDatatype.BASE64BINARY));
    }

    // ------------------------------------------------ getStringifiedValue(..)

    @Test
    public void getStringifiedValueIsEmptyForPrimitiveTypeWithoutValue() {
        Optional<StringifiedValue> value = accessorFor(new StringType()).getStringifiedValue();

        assertNotNull("getStringifiedValue() must never return null", value);
        assertFalse("no StringifiedValue must be delivered for an empty primitive type",
                value.isPresent());
    }

    @Test
    public void getStringifiedValueIsProvidedForStringLikeDatatypes() {
        StringType string = new StringType();
        string.setValue("hello");
        assertStringifiedValueIsProvided(string);

        CodeType code = new CodeType();
        code.setValue("active");
        assertStringifiedValueIsProvided(code);

        MarkdownType markdown = new MarkdownType();
        markdown.setValue("**important**");
        assertStringifiedValueIsProvided(markdown);

        CanonicalType canonical = new CanonicalType();
        canonical.setValue("http://example.org/StructureDefinition/patient");
        assertStringifiedValueIsProvided(canonical);

        OidType oid = new OidType();
        oid.setValue("1.2.276.0.76.1234");
        assertStringifiedValueIsProvided(oid);

        UrlType url = new UrlType();
        url.setValue("http://example.org/fhir");
        assertStringifiedValueIsProvided(url);

        UuidType uuid = new UuidType();
        uuid.setValue("12345678-b5c4-4c32-a2f7-1a2b3c4d5e6f");
        assertStringifiedValueIsProvided(uuid);

        UriType uri = new UriType();
        uri.setValue("http://example.org/fhir/Patient/1");
        assertStringifiedValueIsProvided(uri);

        IdType id = new IdType();
        id.setValue("example-id");
        assertStringifiedValueIsProvided(id);
    }

    @Test
    public void getStringifiedValueIsProvidedForBooleanDatatype() {
        BooleanType type = new BooleanType();
        type.setValue(Boolean.FALSE);

        assertStringifiedValueIsProvided(type);
    }

    @Test
    public void getStringifiedValueIsProvidedForNumericDatatypes() {
        DecimalType decimal = new DecimalType();
        decimal.setValue(new BigDecimal("1.23"));
        assertStringifiedValueIsProvided(decimal);

        IntegerType integer = new IntegerType();
        integer.setValue(42);
        assertStringifiedValueIsProvided(integer);

        PositiveIntType positiveInt = new PositiveIntType();
        positiveInt.setValue(7);
        assertStringifiedValueIsProvided(positiveInt);

        UnsignedIntType unsignedInt = new UnsignedIntType();
        unsignedInt.setValue(8);
        assertStringifiedValueIsProvided(unsignedInt);
    }

    @Test
    public void getStringifiedValueThrowsForDatatypesWithoutStringConversion() {
        DateType date = new DateType();
        date.setValue("2024-01-01");
        try {
            accessorFor(date).getStringifiedValue();
            fail("an UnsupportedTypeException must be thrown for the FHIR date datatype");
        } catch (UnsupportedTypeException expected) {
            // expected - DateType is not part of the string conversion switch
        }

        DateTimeType dateTime = new DateTimeType();
        dateTime.setValue("2024-01-01T10:15:30.000+01:00");
        try {
            accessorFor(dateTime).getStringifiedValue();
            fail("an UnsupportedTypeException must be thrown for the FHIR dateTime datatype");
        } catch (UnsupportedTypeException expected) {
            // expected - DateTimeType is not part of the string conversion switch
        }
    }

    @Test
    public void getStringifiedValueIsEmptyBeforeTypeCheckForUnsupportedDatatype() {
        // the empty shortcut is evaluated before the datatype switch, therefore an empty
        // and unsupported primitive type yields an empty Optional instead of an exception
        Optional<StringifiedValue> value = accessorFor(new DateType()).getStringifiedValue();

        assertNotNull("getStringifiedValue() must never return null", value);
        assertFalse("no StringifiedValue must be delivered for an empty primitive type",
                value.isPresent());
    }
}
