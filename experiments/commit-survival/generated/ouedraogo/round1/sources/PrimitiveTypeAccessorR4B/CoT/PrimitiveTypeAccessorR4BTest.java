package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.UnsupportedTypeException;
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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * JUnit 4 tests for {@link PrimitiveTypeAccessorR4B}.
 *
 * <p>The accessor never uses the {@code IAccessorCache} it is handed, therefore {@code null}
 * is passed to the constructor instead of mocking the library interface.</p>
 */
public class PrimitiveTypeAccessorR4BTest {

    // ----------------------------------------------------------------------------------------
    // helpers
    // ----------------------------------------------------------------------------------------

    /** Creates a strongly typed accessor for the given primitive type. */
    private static <T> PrimitiveTypeAccessorR4B<T> wrapTyped(PrimitiveType<T> type) {
        return new PrimitiveTypeAccessorR4B<>(null, type);
    }

    /** Creates an accessor for an arbitrary (wildcard) primitive type. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static IPrimitiveTypeAccessor wrap(PrimitiveType primitiveType) {
        return new PrimitiveTypeAccessorR4B(null, primitiveType);
    }

    /** Verifies that a stringified value is available and printable. */
    private static void assertStringifiedValuePresent(Optional<StringifiedValue> result) {
        assertThat(result, notNullValue());
        assertThat(result.isPresent(), is(true));
        StringifiedValue stringifiedValue = result.get();
        assertNotNull(stringifiedValue);
        assertThat(stringifiedValue.toString(), notNullValue());
        assertThat(stringifiedValue.toString().isEmpty(), is(false));
    }

    // ----------------------------------------------------------------------------------------
    // constructor / type hierarchy
    // ----------------------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorForPrimitiveType() {
        StringType stringType = new StringType();
        stringType.setValue("hello");

        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(null, stringType);

        assertNotNull(accessor);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue(accessor instanceof TypeAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
        assertTrue(accessor instanceof Accessor);
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
    }

    // ----------------------------------------------------------------------------------------
    // isType(...)
    // ----------------------------------------------------------------------------------------

    @Test
    public void testIsTypeReturnsTrueForAllSupportedDatatypes() {
        PrimitiveType<?>[] types = new PrimitiveType<?>[]{
                new Base64BinaryType(),
                new BooleanType(),
                new CanonicalType(),
                new CodeType(),
                new DateType(),
                new DateTimeType(),
                new DecimalType(),
                new IdType(),
                new InstantType(),
                new Integer64Type(),
                new IntegerType(),
                new MarkdownType(),
                new OidType(),
                new PositiveIntType(),
                new StringType(),
                new TimeType(),
                new UnsignedIntType(),
                new UriType(),
                new UrlType(),
                new UuidType()
        };
        PrimitiveDatatype[] datatypes = new PrimitiveDatatype[]{
                PrimitiveDatatype.BASE64BINARY,
                PrimitiveDatatype.BOOLEAN,
                PrimitiveDatatype.CANONICAL,
                PrimitiveDatatype.CODE,
                PrimitiveDatatype.DATE,
                PrimitiveDatatype.DATETIME,
                PrimitiveDatatype.DECIMAL,
                PrimitiveDatatype.ID,
                PrimitiveDatatype.INSTANT,
                PrimitiveDatatype.INTEGER64,
                PrimitiveDatatype.INTEGER,
                PrimitiveDatatype.MARKDOWN,
                PrimitiveDatatype.OID,
                PrimitiveDatatype.POSITIVEINT,
                PrimitiveDatatype.STRING,
                PrimitiveDatatype.TIME,
                PrimitiveDatatype.UNSIGNEDINT,
                PrimitiveDatatype.URI,
                PrimitiveDatatype.URL,
                PrimitiveDatatype.UUID
        };

        assertEquals(datatypes.length, types.length);
        for (int i = 0; i < types.length; i++) {
            IPrimitiveTypeAccessor accessor = wrap(types[i]);
            assertTrue("isType(" + datatypes[i] + ") must be true for "
                            + types[i].getClass().getSimpleName(),
                    accessor.isType(datatypes[i]));
        }
    }

    @Test
    public void testIsTypeReturnsFalseForUnrelatedDatatypes() {
        StringType stringType = new StringType();
        stringType.setValue("some text");
        IPrimitiveTypeAccessor stringAccessor = wrap(stringType);

        assertFalse(stringAccessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse(stringAccessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse(stringAccessor.isType(PrimitiveDatatype.DECIMAL));
        assertFalse(stringAccessor.isType(PrimitiveDatatype.BASE64BINARY));
        assertFalse(stringAccessor.isType(PrimitiveDatatype.UUID));

        BooleanType booleanType = new BooleanType();
        booleanType.setValue(Boolean.TRUE);
        IPrimitiveTypeAccessor booleanAccessor = wrap(booleanType);

        assertFalse(booleanAccessor.isType(PrimitiveDatatype.STRING));
        assertFalse(booleanAccessor.isType(PrimitiveDatatype.INTEGER));
        assertTrue(booleanAccessor.isType(PrimitiveDatatype.BOOLEAN));

        IntegerType integerType = new IntegerType();
        integerType.setValue(42);
        IPrimitiveTypeAccessor integerAccessor = wrap(integerType);

        assertFalse(integerAccessor.isType(PrimitiveDatatype.STRING));
        assertFalse(integerAccessor.isType(PrimitiveDatatype.BOOLEAN));
        assertTrue(integerAccessor.isType(PrimitiveDatatype.INTEGER));
    }

    @Test
    public void testIsTypeIsStableAcrossRepeatedCalls() {
        StringType stringType = new StringType();
        stringType.setValue("stable");
        IPrimitiveTypeAccessor accessor = wrap(stringType);

        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertFalse(accessor.isType(PrimitiveDatatype.CODE));
        assertFalse(accessor.isType(PrimitiveDatatype.CODE));
    }

    @Test
    public void testIsTypeWithNullDatatypeThrowsRuntimeException() {
        IPrimitiveTypeAccessor accessor = wrap(new StringType());
        try {
            accessor.isType(null);
            fail("Expected an exception when passing null as datatype");
        } catch (RuntimeException e) {
            assertTrue("Unexpected exception type: " + e.getClass().getName(),
                    e instanceof NullPointerException || e instanceof IllegalArgumentException);
        }
    }

    // ----------------------------------------------------------------------------------------
    // getStringifiedValue()
    // ----------------------------------------------------------------------------------------

    @Test
    public void testGetStringifiedValueForStringType() {
        StringType type = new StringType();
        type.setValue("Hello World");

        Optional<StringifiedValue> result = wrapTyped(type).getStringifiedValue();

        assertStringifiedValuePresent(result);
    }

    @Test
    public void testGetStringifiedValueForBooleanType() {
        BooleanType type = new BooleanType();
        type.setValue(Boolean.TRUE);

        assertStringifiedValuePresent(wrapTyped(type).getStringifiedValue());
    }

    @Test
    public void testGetStringifiedValueForFalseBooleanType() {
        BooleanType type = new BooleanType();
        type.setValue(Boolean.FALSE);

        assertStringifiedValuePresent(wrapTyped(type).getStringifiedValue());
    }

    @Test
    public void testGetStringifiedValueForDecimalType() {
        DecimalType type = new DecimalType();
        type.setValue(new BigDecimal("3.1415"));

        assertStringifiedValuePresent(wrapTyped(type).getStringifiedValue());
    }

    @Test
    public void testGetStringifiedValueForIntegerLikeTypes() {
        IntegerType integerType = new IntegerType();
        integerType.setValue(42);
        assertStringifiedValuePresent(wrapTyped(integerType).getStringifiedValue());

        Integer64Type integer64Type = new Integer64Type();
        integer64Type.setValue(9007199254740993L);
        assertStringifiedValuePresent(wrapTyped(integer64Type).getStringifiedValue());

        PositiveIntType positiveIntType = new PositiveIntType();
        positiveIntType.setValue(17);
        assertStringifiedValuePresent(wrapTyped(positiveIntType).getStringifiedValue());

        UnsignedIntType unsignedIntType = new UnsignedIntType();
        unsignedIntType.setValue(23);
        assertStringifiedValuePresent(wrapTyped(unsignedIntType).getStringifiedValue());
    }

    @Test
    public void testGetStringifiedValueForStringBasedDatatypes() {
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue("https://example.org/fhir/StructureDefinition/patient");
        assertStringifiedValuePresent(wrapTyped(canonicalType).getStringifiedValue());

        CodeType codeType = new CodeType();
        codeType.setValue("active");
        assertStringifiedValuePresent(wrapTyped(codeType).getStringifiedValue());

        IdType idType = new IdType();
        idType.setValue("example");
        assertStringifiedValuePresent(wrapTyped(idType).getStringifiedValue());

        MarkdownType markdownType = new MarkdownType();
        markdownType.setValue("**bold** text");
        assertStringifiedValuePresent(wrapTyped(markdownType).getStringifiedValue());

        OidType oidType = new OidType();
        oidType.setValue("1.2.840.113556.1.800.6720.2111.100.1.100");
        assertStringifiedValuePresent(wrapTyped(oidType).getStringifiedValue());

        UriType uriType = new UriType();
        uriType.setValue("Patient/1");
        assertStringifiedValuePresent(wrapTyped(uriType).getStringifiedValue());

        UrlType urlType = new UrlType();
        urlType.setValue("https://example.org/fhir/Patient/1");
        assertStringifiedValuePresent(wrapTyped(urlType).getStringifiedValue());

        UuidType uuidType = new UuidType();
        uuidType.setValue("550e8400-e29b-41d4-a716-446655440000");
        assertStringifiedValuePresent(wrapTyped(uuidType).getStringifiedValue());
    }

    @Test
    public void testGetStringifiedValueHandlesNumericBoundaryValues() {
        IntegerType minInteger = new IntegerType();
        minInteger.setValue(Integer.MIN_VALUE);
        assertStringifiedValuePresent(wrapTyped(minInteger).getStringifiedValue());

        IntegerType maxInteger = new IntegerType();
        maxInteger.setValue(Integer.MAX_VALUE);
        assertStringifiedValuePresent(wrapTyped(maxInteger).getStringifiedValue());

        Integer64Type maxLong = new Integer64Type();
        maxLong.setValue(Long.MAX_VALUE);
        assertStringifiedValuePresent(wrapTyped(maxLong).getStringifiedValue());

        Integer64Type minLong = new Integer64Type();
        minLong.setValue(Long.MIN_VALUE);
        assertStringifiedValuePresent(wrapTyped(minLong).getStringifiedValue());

        PositiveIntType one = new PositiveIntType();
        one.setValue(1);
        assertStringifiedValuePresent(wrapTyped(one).getStringifiedValue());

        UnsignedIntType zero = new UnsignedIntType();
        zero.setValue(0);
        assertStringifiedValuePresent(wrapTyped(zero).getStringifiedValue());

        DecimalType zeroDecimal = new DecimalType();
        zeroDecimal.setValue(BigDecimal.ZERO);
        assertStringifiedValuePresent(wrapTyped(zeroDecimal).getStringifiedValue());

        DecimalType negativeDecimal = new DecimalType();
        negativeDecimal.setValue(new BigDecimal("-0.0001"));
        assertStringifiedValuePresent(wrapTyped(negativeDecimal).getStringifiedValue());
    }

    @Test
    public void testGetStringifiedValueReturnsEmptyResultForEmptyPrimitiveType() {
        StringType emptyType = new StringType();

        assertTrue(emptyType.isEmpty());
        Optional<StringifiedValue> result = wrapTyped(emptyType).getStringifiedValue();

        assertThat(result, notNullValue());
        assertThat(result.isPresent(), is(false));
        assertThat(result.orElse(null), nullValue());
    }

    @Test
    public void testGetStringifiedValueReturnsEmptyResultForAllEmptyTypes() {
        PrimitiveType<?>[] emptyTypes = new PrimitiveType<?>[]{
                new Base64BinaryType(),
                new BooleanType(),
                new CanonicalType(),
                new CodeType(),
                new DateType(),
                new DateTimeType(),
                new DecimalType(),
                new IdType(),
                new InstantType(),
                new Integer64Type(),
                new IntegerType(),
                new MarkdownType(),
                new OidType(),
                new PositiveIntType(),
                new StringType(),
                new TimeType(),
                new UnsignedIntType(),
                new UriType(),
                new UrlType(),
                new UuidType()
        };

        for (PrimitiveType<?> type : emptyTypes) {
            assertTrue(type.getClass().getSimpleName() + " must be empty", type.isEmpty());
            assertFalse("An empty " + type.getClass().getSimpleName()
                    + " must not deliver a stringified value",
                    wrap(type).getStringifiedValue().isPresent());
        }
    }

    @Test
    public void testGetStringifiedValueThrowsUnsupportedTypeExceptionForBase64Binary() {
        Base64BinaryType type = new Base64BinaryType();
        type.setValue(new byte[]{1, 2, 3});

        try {
            wrap(type).getStringifiedValue();
            fail("Expected an UnsupportedTypeException for BASE64BINARY");
        } catch (UnsupportedTypeException e) {
            assertNotNull(e);
            assertTrue(e instanceof RuntimeException);
            assertThat(e.getMessage(), notNullValue());
        }
    }

    @Test
    public void testGetStringifiedValueDoesNotModifyUnderlyingPrimitiveType() {
        StringType type = new StringType();
        type.setValue("unchanged");

        wrapTyped(type).getStringifiedValue();

        assertThat(type.getValue(), is("unchanged"));
        assertFalse(type.isEmpty());
    }

    @Test
    public void testRepeatedGetStringifiedValueCallsDeliverConsistentResults() {
        StringType type = new StringType();
        type.setValue("repeatable");
        PrimitiveTypeAccessorR4B<String> accessor = wrapTyped(type);

        Optional<StringifiedValue> first = accessor.getStringifiedValue();
        Optional<StringifiedValue> second = accessor.getStringifiedValue();

        assertStringifiedValuePresent(first);
        assertStringifiedValuePresent(second);
        assertThat(second.isPresent(), is(first.isPresent()));
    }

    @Test
    public void testAccessorsForDifferentTypesAreIndependent() {
        StringType stringType = new StringType();
        stringType.setValue("text");
        IntegerType integerType = new IntegerType();
        integerType.setValue(7);

        IPrimitiveTypeAccessor stringAccessor = wrap(stringType);
        IPrimitiveTypeAccessor integerAccessor = wrap(integerType);

        assertTrue(stringAccessor.isType(PrimitiveDatatype.STRING));
        assertFalse(stringAccessor.isType(PrimitiveDatatype.INTEGER));
        assertTrue(integerAccessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse(integerAccessor.isType(PrimitiveDatatype.STRING));

        assertStringifiedValuePresent(stringAccessor.getStringifiedValue());
        assertStringifiedValuePresent(integerAccessor.getStringifiedValue());
    }

    // ----------------------------------------------------------------------------------------
    // equals / hashCode (generated through @EqualsAndHashCode(callSuper = true))
    // ----------------------------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeContract() {
        StringType type = new StringType();
        type.setValue("equal");
        PrimitiveTypeAccessorR4B<String> accessor = new PrimitiveTypeAccessorR4B<>(null, type);

        assertTrue(accessor.equals(accessor));
        assertThat(accessor.hashCode(), is(accessor.hashCode()));
        assertThat(accessor.equals(null), is(false));
        assertThat(accessor.equals("some foreign object"), is(false));

        StringType otherType = new StringType();
        otherType.setValue("different");
        PrimitiveTypeAccessorR4B<String> otherAccessor = new PrimitiveTypeAccessorR4B<>(null, otherType);

        assertThat(accessor.equals(otherAccessor), is(false));
        assertThat(otherAccessor.equals(accessor), is(false));

        BooleanType booleanType = new BooleanType();
        booleanType.setValue(Boolean.TRUE);
        PrimitiveTypeAccessorR4B<Boolean> booleanAccessor = new PrimitiveTypeAccessorR4B<>(null, booleanType);
        assertThat(accessor.equals(booleanAccessor), is(false));
    }

    private static void assertEquals(int expected, int actual) {
        org.junit.Assert.assertEquals(expected, actual);
    }
}
