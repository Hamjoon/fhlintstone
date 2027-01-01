/*
 * JUnit 4 test suite for de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5
 *
 * Notes on the test strategy (agreed by the review group):
 * - No mocking: the accessor is built with real FHIR R5 primitives and a `null`
 *   cache, because `Accessor(IAccessorCache)` only stores the reference and
 *   neither `isType(..)` nor `getStringifiedValue()` ever dereferences it.
 * - `StringifiedValue` only publishes `toString()`, therefore stringified
 *   results are asserted as "present" and "non-blank representation".
 * - Equality assertions are limited to reflexivity and inequality, because
 *   `@EqualsAndHashCode(callSuper = true)` delegates to a superclass whose
 *   equality semantics are not part of the published contract.
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;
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

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class PrimitiveTypeAccessorR5Test {

    /**
     * Neither tested method reads the cache, so an unused reference is sufficient
     * and keeps the test free of any mock of a library interface.
     */
    private static final IAccessorCache UNUSED_CACHE = null;

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static <T> PrimitiveTypeAccessorR5<T> accessorFor(PrimitiveType<T> type) {
        return new PrimitiveTypeAccessorR5<>(UNUSED_CACHE, type);
    }

    /** Asserts that a stringified value is produced and carries a representation. */
    private static void assertStringified(IPrimitiveTypeAccessor accessor) {
        Optional<StringifiedValue> result = accessor.getStringifiedValue();
        assertTrue("expected a stringified value", result.isPresent());
        StringifiedValue value = result.get();
        assertNotNull("stringified value must not be null", value);
        assertFalse("stringified representation must not be blank", value.toString().isEmpty());
    }

    // ------------------------------------------------------------------
    // construction / wiring
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsGivenPrimitiveTypeAndImplementsAccessorContracts() {
        PrimitiveTypeAccessorR5<StringType> accessor = accessorFor(new StringType("Patient"));

        assertNotNull(accessor);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);

        IPrimitiveTypeAccessor asInterface = accessor;
        assertTrue(asInterface.isType(PrimitiveDatatype.STRING));
    }

    // ------------------------------------------------------------------
    // isType(..)
    // ------------------------------------------------------------------

    @Test
    public void isTypeRecognisesItsOwnDatatypeOnly() {
        PrimitiveTypeAccessorR5<StringType> accessor = accessorFor(new StringType("code"));

        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertFalse(accessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse(accessor.isType(PrimitiveDatatype.CODE));
        assertFalse(accessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse(accessor.isType(PrimitiveDatatype.URI));
        assertFalse(accessor.isType(PrimitiveDatatype.URL));
    }

    @Test
    public void isTypeRecognisesEverySupportedR5PrimitiveDatatype() {
        assertTrue(accessorFor(new Base64BinaryType()).isType(PrimitiveDatatype.BASE64BINARY));
        assertTrue(accessorFor(new BooleanType()).isType(PrimitiveDatatype.BOOLEAN));
        assertTrue(accessorFor(new CanonicalType()).isType(PrimitiveDatatype.CANONICAL));
        assertTrue(accessorFor(new CodeType()).isType(PrimitiveDatatype.CODE));
        assertTrue(accessorFor(new DateType()).isType(PrimitiveDatatype.DATE));
        assertTrue(accessorFor(new DateTimeType()).isType(PrimitiveDatatype.DATETIME));
        assertTrue(accessorFor(new DecimalType()).isType(PrimitiveDatatype.DECIMAL));
        assertTrue(accessorFor(new IdType()).isType(PrimitiveDatatype.ID));
        assertTrue(accessorFor(new InstantType()).isType(PrimitiveDatatype.INSTANT));
        assertTrue(accessorFor(new Integer64Type()).isType(PrimitiveDatatype.INTEGER64));
        assertTrue(accessorFor(new IntegerType()).isType(PrimitiveDatatype.INTEGER));
        assertTrue(accessorFor(new MarkdownType()).isType(PrimitiveDatatype.MARKDOWN));
        assertTrue(accessorFor(new OidType()).isType(PrimitiveDatatype.OID));
        assertTrue(accessorFor(new PositiveIntType()).isType(PrimitiveDatatype.POSITIVEINT));
        assertTrue(accessorFor(new StringType()).isType(PrimitiveDatatype.STRING));
        assertTrue(accessorFor(new TimeType()).isType(PrimitiveDatatype.TIME));
        assertTrue(accessorFor(new UnsignedIntType()).isType(PrimitiveDatatype.UNSIGNEDINT));
        assertTrue(accessorFor(new UriType()).isType(PrimitiveDatatype.URI));
        assertTrue(accessorFor(new UrlType()).isType(PrimitiveDatatype.URL));
        assertTrue(accessorFor(new UuidType()).isType(PrimitiveDatatype.UUID));
    }

    @Test
    public void isTypeIsStableAcrossRepeatedInvocations() {
        PrimitiveTypeAccessorR5<StringType> accessor = accessorFor(new StringType("stable"));

        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertFalse(accessor.isType(PrimitiveDatatype.OID));
        assertFalse(accessor.isType(PrimitiveDatatype.OID));
    }

    // ------------------------------------------------------------------
    // getStringifiedValue() - happy paths
    // ------------------------------------------------------------------

    @Test
    public void getStringifiedValueReturnsValueForStringLikeDatatypes() {
        assertStringified(accessorFor(new StringType("Patient?name=Peter")));
        assertStringified(accessorFor(new CodeType("active")));
        assertStringified(accessorFor(new CanonicalType("StructureDefinition/patient")));
        assertStringified(accessorFor(new IdType("patient-1")));
        assertStringified(accessorFor(new MarkdownType("**bold**")));
        assertStringified(accessorFor(new OidType("1.2.276.0.7.236354")));
        assertStringified(accessorFor(new UrlType("https://example.org/fhir/Patient/1")));
        assertStringified(accessorFor(new UriType("urn:oid:1.2.3")));
        assertStringified(accessorFor(new UuidType("12345678-1234-1234-1234-123456789012")));
    }

    @Test
    public void getStringifiedValueReturnsValueForNumericAndBooleanDatatypes() {
        BooleanType booleanType = new BooleanType();
        booleanType.setValue(Boolean.TRUE);
        assertStringified(accessorFor(booleanType));

        DecimalType decimalType = new DecimalType();
        decimalType.setValue(new BigDecimal("1.5"));
        assertStringified(accessorFor(decimalType));

        IntegerType integerType = new IntegerType();
        integerType.setValue(42);
        assertStringified(accessorFor(integerType));

        Integer64Type integer64Type = new Integer64Type();
        integer64Type.setValue(9007199254740993L);
        assertStringified(accessorFor(integer64Type));

        PositiveIntType positiveIntType = new PositiveIntType();
        positiveIntType.setValue(7);
        assertStringified(accessorFor(positiveIntType));

        UnsignedIntType unsignedIntType = new UnsignedIntType();
        unsignedIntType.setValue(5);
        assertStringified(accessorFor(unsignedIntType));
    }

    // ------------------------------------------------------------------
    // getStringifiedValue() - boundary cases
    // ------------------------------------------------------------------

    @Test
    public void getStringifiedValueIsEmptyWhenWrappedPrimitiveTypeHasNoValue() {
        assertFalse(accessorFor(new StringType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new BooleanType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new DecimalType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new IntegerType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new CodeType()).getStringifiedValue().isPresent());

        assertEquals(Optional.empty(), accessorFor(new StringType("")).getStringifiedValue());
    }

    /**
     * The emptiness shortcut is evaluated *before* the datatype dispatch, therefore
     * datatypes without a stringification branch must not blow up when empty.
     */
    @Test
    public void emptyUnsupportedTypesShortCircuitInsteadOfThrowing() {
        assertFalse(accessorFor(new DateType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new DateTimeType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new InstantType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new TimeType()).getStringifiedValue().isPresent());
        assertFalse(accessorFor(new Base64BinaryType()).getStringifiedValue().isPresent());
    }

    // ------------------------------------------------------------------
    // getStringifiedValue() - error scenario
    // ------------------------------------------------------------------

    @Test
    public void getStringifiedValueThrowsUnsupportedTypeExceptionForDateType() {
        DateType dateType = new DateType();
        dateType.setValue(new GregorianCalendar(2025, Calendar.JANUARY, 2).getTime());

        PrimitiveTypeAccessorR5<DateType> accessor = accessorFor(dateType);

        // the accessor can identify the datatype ...
        assertTrue(accessor.isType(PrimitiveDatatype.DATE));
        // ... yet DATE has no branch in the R5 stringification switch
        // (identical behaviour applies to DATETIME, TIME, INSTANT and BASE64BINARY).
        try {
            accessor.getStringifiedValue();
            fail("Expected an UnsupportedTypeException because DATE is not supported by the R5 stringification switch.");
        } catch (UnsupportedTypeException expected) {
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------
    // value semantics contributed by @EqualsAndHashCode(callSuper = true)
    // ------------------------------------------------------------------

    @Test
    public void equalityIsReflexiveAndDistinguishesDifferentWrappedValues() {
        PrimitiveTypeAccessorR5<StringType> first = accessorFor(new StringType("same"));
        PrimitiveTypeAccessorR5<StringType> other = accessorFor(new StringType("other"));

        assertEquals(first, first);
        assertEquals(first.hashCode(), first.hashCode());
        assertNotEquals(first, other);
    }
}
