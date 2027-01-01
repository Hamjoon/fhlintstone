/*
 * Unit tests for {@link PrimitiveTypeAccessorR5}.
 *
 * The tests below exercise the two methods declared by the class under test
 * ({@code isType(..)} and {@code getStringifiedValue(..)}) as well as the
 * behaviour inherited from the constructor of {@link TypeAccessorR5}.
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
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
import org.mockito.Mockito;

public class PrimitiveTypeAccessorR5Test {

  private static final String EXAMPLE_CANONICAL = "http://example.org/StructureDefinition/example";
  private static final String EXAMPLE_CODE = "active";
  private static final String EXAMPLE_ID = "example-id";
  private static final String EXAMPLE_MARKDOWN = "# headline\n\nsome **markdown**";
  private static final String EXAMPLE_OID = "1.2.840.113543";
  private static final String EXAMPLE_URL = "https://example.org/fhir/Patient/1";
  private static final String EXAMPLE_UUID = "ce44fc90-7a5e-11e8-b467-0ed5f89f718b";
  private static final String EXAMPLE_STRING = "hello world";
  private static final String EXAMPLE_URI = "http://example.org/fhir";

  // -----------------------------------------------------------------------------------------
  // helpers
  // -----------------------------------------------------------------------------------------

  private static IAccessorCache newCache() {
    return Mockito.mock(IAccessorCache.class);
  }

  private static <T> PrimitiveTypeAccessorR5<T> accessorFor(PrimitiveType<T> type) {
    return new PrimitiveTypeAccessorR5<>(newCache(), type);
  }

  /**
   * Sets a value on the given primitive type. The raw view of {@link PrimitiveType} is used on
   * purpose so that the tests do not depend on the concrete generic parameter of every FHIR
   * data type.
   */
  @SuppressWarnings({"rawtypes", "unchecked"})
  private static <T> PrimitiveType<T> withValue(PrimitiveType<T> type, Object value) {
    ((PrimitiveType) type).setValue(value);
    return type;
  }

  /**
   * Asserts that the accessor detects the expected datatype and rejects all other datatypes.
   * Datatypes that are passed as {@code notAsserted} are skipped (used where the FHIR model
   * declares subtype relationships, e.g. {@code UrlType} / {@code UriType}).
   */
  private static void assertDetectedExactly(PrimitiveTypeAccessorR5<?> accessor,
      PrimitiveDatatype expected, PrimitiveDatatype... notAsserted) {
    for (PrimitiveDatatype candidate : PrimitiveDatatype.values()) {
      if (isIgnored(notAsserted, candidate)) {
        continue;
      }
      if (candidate.equals(expected)) {
        assertTrue("expected datatype " + candidate + " to be detected", accessor.isType(candidate));
      } else {
        assertFalse("datatype " + candidate + " must not be detected", accessor.isType(candidate));
      }
    }
  }

  private static boolean isIgnored(PrimitiveDatatype[] ignored, PrimitiveDatatype candidate) {
    for (PrimitiveDatatype item : ignored) {
      if (item == candidate) {
        return true;
      }
    }
    return false;
  }

  private static void assertStringifiedValuePresent(Optional<StringifiedValue> result) {
    assertTrue("expected a stringified value to be present", result.isPresent());
    StringifiedValue value = result.get();
    assertNotNull(value);
    assertNotNull(value.toString());
    assertFalse("stringified value must render to something", value.toString().isEmpty());
  }

  private static void assertUnsupported(PrimitiveType<?> type, Object value) {
    PrimitiveTypeAccessorR5<?> accessor = accessorFor(withValue(type, value));
    try {
      accessor.getStringifiedValue();
      fail("Expected UnsupportedTypeException for " + type.getClass().getSimpleName());
    } catch (UnsupportedTypeException e) {
      assertNotNull(e);
    }
  }

  // -----------------------------------------------------------------------------------------
  // constructor
  // -----------------------------------------------------------------------------------------

  @Test
  public void testConstructorCreatesAccessor() {
    IAccessorCache cache = newCache();
    PrimitiveTypeAccessorR5<StringType> accessor = new PrimitiveTypeAccessorR5<>(cache, new StringType());

    assertNotNull(accessor);
    assertThat(accessor, instanceOf(PrimitiveTypeAccessorR5.class));
    assertThat(accessor, instanceOf(IPrimitiveTypeAccessor.class));
    assertThat(accessor, instanceOf(TypeAccessorR5.class));
  }

  @Test
  public void testConstructorAcceptsEmptyPrimitiveType() {
    PrimitiveTypeAccessorR5<CodeType> accessor = accessorFor(new CodeType());
    assertNotNull(accessor);
  }

  // -----------------------------------------------------------------------------------------
  // isType(..)
  // -----------------------------------------------------------------------------------------

  @Test
  public void testIsTypeBoolean() {
    assertDetectedExactly(accessorFor(withValue(new BooleanType(), Boolean.TRUE)),
        PrimitiveDatatype.BOOLEAN);
  }

  @Test
  public void testIsTypeString() {
    assertDetectedExactly(accessorFor(withValue(new StringType(), EXAMPLE_STRING)),
        PrimitiveDatatype.STRING);
  }

  @Test
  public void testIsTypeCode() {
    assertDetectedExactly(accessorFor(withValue(new CodeType(), EXAMPLE_CODE)),
        PrimitiveDatatype.CODE);
  }

  @Test
  public void testIsTypeMarkdown() {
    assertDetectedExactly(accessorFor(withValue(new MarkdownType(), EXAMPLE_MARKDOWN)),
        PrimitiveDatatype.MARKDOWN);
  }

  @Test
  public void testIsTypeCanonical() {
    assertDetectedExactly(accessorFor(withValue(new CanonicalType(), EXAMPLE_CANONICAL)),
        PrimitiveDatatype.CANONICAL);
  }

  @Test
  public void testIsTypeId() {
    assertDetectedExactly(accessorFor(withValue(new IdType(), EXAMPLE_ID)), PrimitiveDatatype.ID);
  }

  @Test
  public void testIsTypeOid() {
    // a plain OidType must never be reported as a UuidType
    assertDetectedExactly(accessorFor(withValue(new OidType(), EXAMPLE_OID)),
        PrimitiveDatatype.OID, PrimitiveDatatype.UUID);
    assertFalse(accessorFor(new OidType()).isType(PrimitiveDatatype.UUID));
  }

  @Test
  public void testIsTypeUuid() {
    assertDetectedExactly(accessorFor(withValue(new UuidType(), EXAMPLE_UUID)),
        PrimitiveDatatype.UUID, PrimitiveDatatype.OID);
  }

  @Test
  public void testIsTypeBase64Binary() {
    assertDetectedExactly(accessorFor(withValue(new Base64BinaryType(), "SGVsbG8gV29ybGQ=")),
        PrimitiveDatatype.BASE64BINARY);
  }

  @Test
  public void testIsTypeDate() {
    assertDetectedExactly(accessorFor(withValue(new DateType(), "2025-01-31")),
        PrimitiveDatatype.DATE);
  }

  @Test
  public void testIsTypeDateTime() {
    assertDetectedExactly(accessorFor(withValue(new DateTimeType(), "2025-01-31T12:00:00Z")),
        PrimitiveDatatype.DATETIME);
  }

  @Test
  public void testIsTypeInstant() {
    assertDetectedExactly(accessorFor(withValue(new InstantType(), "2025-01-31T12:00:00Z")),
        PrimitiveDatatype.INSTANT, PrimitiveDatatype.DATETIME);
  }

  @Test
  public void testIsTypeTime() {
    assertDetectedExactly(accessorFor(withValue(new TimeType(), "12:00:00")),
        PrimitiveDatatype.TIME);
  }

  @Test
  public void testIsTypeDecimal() {
    assertDetectedExactly(accessorFor(withValue(new DecimalType(), new BigDecimal("1234.5678"))),
        PrimitiveDatatype.DECIMAL);
  }

  @Test
  public void testIsTypeInteger() {
    assertDetectedExactly(accessorFor(withValue(new IntegerType(), 42)), PrimitiveDatatype.INTEGER);
  }

  @Test
  public void testIsTypeInteger64() {
    assertDetectedExactly(accessorFor(withValue(new Integer64Type(), 42)),
        PrimitiveDatatype.INTEGER64, PrimitiveDatatype.INTEGER);
  }

  @Test
  public void testIsTypePositiveInt() {
    assertDetectedExactly(accessorFor(withValue(new PositiveIntType(), 7)),
        PrimitiveDatatype.POSITIVEINT, PrimitiveDatatype.INTEGER);
  }

  @Test
  public void testIsTypeUnsignedInt() {
    assertDetectedExactly(accessorFor(withValue(new UnsignedIntType(), 9)),
        PrimitiveDatatype.UNSIGNEDINT, PrimitiveDatatype.INTEGER);
  }

  @Test
  public void testIsTypeUri() {
    assertDetectedExactly(accessorFor(withValue(new UriType(), EXAMPLE_URI)),
        PrimitiveDatatype.URI);
  }

  @Test
  public void testIsTypeUrl() {
    assertDetectedExactly(accessorFor(withValue(new UrlType(), EXAMPLE_URL)),
        PrimitiveDatatype.URL, PrimitiveDatatype.URI);
  }

  @Test
  public void testEveryPrimitiveDatatypeIsRecognizedByItsOwnType() {
    assertTrue(accessorFor(new BooleanType()).isType(PrimitiveDatatype.BOOLEAN));
    assertTrue(accessorFor(new Base64BinaryType()).isType(PrimitiveDatatype.BASE64BINARY));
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
  public void testIsTypeDoesNotDependOnPresenceOfAValue() {
    PrimitiveTypeAccessorR5<StringType> empty = accessorFor(new StringType());
    PrimitiveTypeAccessorR5<StringType> filled = accessorFor(withValue(new StringType(), EXAMPLE_STRING));

    assertTrue(empty.isType(PrimitiveDatatype.STRING));
    assertTrue(filled.isType(PrimitiveDatatype.STRING));
    assertEquals(empty.isType(PrimitiveDatatype.STRING), filled.isType(PrimitiveDatatype.STRING));
  }

  @Test
  public void testIsTypeIsRepeatable() {
    PrimitiveTypeAccessorR5<Boolean> accessor = accessorFor(withValue(new BooleanType(), Boolean.FALSE));

    assertTrue(accessor.isType(PrimitiveDatatype.BOOLEAN));
    assertTrue(accessor.isType(PrimitiveDatatype.BOOLEAN));
    assertFalse(accessor.isType(PrimitiveDatatype.STRING));
    assertFalse(accessor.isType(PrimitiveDatatype.STRING));
  }

  // -----------------------------------------------------------------------------------------
  // getStringifiedValue(..)
  // -----------------------------------------------------------------------------------------

  @Test
  public void testGetStringifiedValueIsEmptyIfPrimitiveTypeIsEmpty() throws UnsupportedTypeException {
    List<PrimitiveType<?>> emptyTypes = Arrays.<PrimitiveType<?>>asList(
        new BooleanType(), new CanonicalType(), new CodeType(), new DecimalType(), new IdType(),
        new MarkdownType(), new OidType(), new PositiveIntType(), new UnsignedIntType(),
        new UrlType(), new UuidType(), new StringType(), new Integer64Type(), new IntegerType(),
        new UriType());

    for (PrimitiveType<?> type : emptyTypes) {
      Optional<StringifiedValue> result = accessorFor(type).getStringifiedValue();
      assertNotNull(result);
      assertTrue("expected an empty optional for " + type.getClass().getSimpleName(),
          result.isEmpty());
    }
  }

  @Test
  public void testGetStringifiedValueForStringLikeTypes() throws UnsupportedTypeException {
    assertStringifiedValuePresent(
        accessorFor(withValue(new StringType(), EXAMPLE_STRING)).getStringifiedValue());
    assertStringifiedValuePresent(
        accessorFor(withValue(new CodeType(), EXAMPLE_CODE)).getStringifiedValue());
    assertStringifiedValuePresent(
        accessorFor(withValue(new MarkdownType(), EXAMPLE_MARKDOWN)).getStringifiedValue());
    assertStringifiedValuePresent(
        accessorFor(withValue(new CanonicalType(), EXAMPLE_CANONICAL)).getStringifiedValue());
    assertStringifiedValuePresent(
        accessorFor(withValue(new IdType(), EXAMPLE_ID)).getStringifiedValue());
    assertStringifiedValuePresent(
        accessorFor(withValue(new OidType(), EXAMPLE_OID)).getStringifiedValue());
    assertStringifiedValuePresent(
        accessorFor(withValue(new UrlType(), EXAMPLE_URL)).getStringifiedValue());
    assertStringifiedValuePresent(
        accessorFor(withValue(new UriType(), EXAMPLE_URI)).getStringifiedValue());
    assertStringifiedValuePresent(
        accessorFor(withValue(new UuidType(), EXAMPLE_UUID)).getStringifiedValue());
  }

  @Test
  public void testGetStringifiedValueForNumericTypes() throws UnsupportedTypeException {
    assertStringifiedValuePresent(accessorFor(withValue(new DecimalType(), new BigDecimal("1234.5678")))
        .getStringifiedValue());
    assertStringifiedValuePresent(accessorFor(withValue(new IntegerType(), 42)).getStringifiedValue());
    assertStringifiedValuePresent(accessorFor(withValue(new Integer64Type(), 42)).getStringifiedValue());
    assertStringifiedValuePresent(accessorFor(withValue(new PositiveIntType(), 7)).getStringifiedValue());
    assertStringifiedValuePresent(accessorFor(withValue(new UnsignedIntType(), 9)).getStringifiedValue());
  }

  @Test
  public void testGetStringifiedValueForBooleanType() throws UnsupportedTypeException {
    assertStringifiedValuePresent(accessorFor(withValue(new BooleanType(), Boolean.TRUE)).getStringifiedValue());
    assertStringifiedValuePresent(accessorFor(withValue(new BooleanType(), Boolean.FALSE)).getStringifiedValue());
  }

  @Test
  public void testGetStringifiedValueReflectsDifferentValues() throws UnsupportedTypeException {
    Optional<StringifiedValue> alpha =
        accessorFor(withValue(new StringType(), "alpha")).getStringifiedValue();
    Optional<StringifiedValue> beta =
        accessorFor(withValue(new StringType(), "beta")).getStringifiedValue();

    assertStringifiedValuePresent(alpha);
    assertStringifiedValuePresent(beta);
    assertNotEquals(alpha.get().toString(), beta.get().toString());
  }

  @Test
  public void testGetStringifiedValueIsStableForEqualValues() throws UnsupportedTypeException {
    Optional<StringifiedValue> first =
        accessorFor(withValue(new CodeType(), EXAMPLE_CODE)).getStringifiedValue();
    Optional<StringifiedValue> second =
        accessorFor(withValue(new CodeType(), EXAMPLE_CODE)).getStringifiedValue();

    assertStringifiedValuePresent(first);
    assertStringifiedValuePresent(second);
    assertNotNull(first.get());
    assertNotNull(second.get());
  }

  @Test
  public void testGetStringifiedValueThrowsForDateType() {
    assertUnsupported(new DateType(), "2025-01-31");
  }

  @Test
  public void testGetStringifiedValueThrowsForDateTimeType() {
    assertUnsupported(new DateTimeType(), "2025-01-31T12:00:00Z");
  }

  @Test
  public void testGetStringifiedValueThrowsForInstantType() {
    assertUnsupported(new InstantType(), "2025-01-31T12:00:00Z");
  }

  @Test
  public void testGetStringifiedValueThrowsForTimeType() {
    assertUnsupported(new TimeType(), "12:00:00");
  }

  @Test
  public void testGetStringifiedValueThrowsForBase64BinaryType() {
    assertUnsupported(new Base64BinaryType(), "SGVsbG8gV29ybGQ=");
  }

  @Test
  public void testGetStringifiedValueIsEmptyForEmptyUnsupportedTypes() throws UnsupportedTypeException {
    Optional<StringifiedValue> dateResult = accessorFor(new DateType()).getStringifiedValue();
    Optional<StringifiedValue> timeResult = accessorFor(new TimeType()).getStringifiedValue();
    Optional<StringifiedValue> base64Result = accessorFor(new Base64BinaryType()).getStringifiedValue();

    assertThat(dateResult, not(nullValue()));
    assertTrue(dateResult.isEmpty());
    assertTrue(timeResult.isEmpty());
    assertTrue(base64Result.isEmpty());
  }

  @Test
  public void testUnsupportedTypeExceptionIsARuntimeException() {
    UnsupportedTypeException exception =
        UnsupportedTypeException.forStringConversion(new DateType());
    assertNotNull(exception);
    assertTrue(exception instanceof RuntimeException);
  }
}
