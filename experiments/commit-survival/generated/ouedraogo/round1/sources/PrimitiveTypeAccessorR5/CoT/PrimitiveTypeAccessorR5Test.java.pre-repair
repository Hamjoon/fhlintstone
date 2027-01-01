package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;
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
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * JUnit 4 tests for {@link PrimitiveTypeAccessorR5}.
 */
public class PrimitiveTypeAccessorR5Test {

  private IAccessorCache cache;

  @Before
  public void setUp() {
    cache = Mockito.mock(IAccessorCache.class);
  }

  // ------------------------------------------------------------------ helpers

  private <T> PrimitiveTypeAccessorR5<T> accessorFor(PrimitiveType<T> type) {
    return new PrimitiveTypeAccessorR5<T>(cache, type);
  }

  private static boolean isPresent(Optional<StringifiedValue> value) {
    return value != null && value.isPresent();
  }

  private <T> void assertIsType(PrimitiveType<T> type, PrimitiveDatatype expected) {
    PrimitiveTypeAccessorR5<T> accessor = accessorFor(type);
    assertTrue("expected datatype " + expected + " for " + type.getClass().getSimpleName(),
        accessor.isType(expected));
  }

  private <T> void assertConsistentWithStringifiedValue(PrimitiveType<T> type)
      throws UnsupportedTypeException {
    PrimitiveTypeAccessorR5<T> accessor = accessorFor(type);
    Optional<StringifiedValue> result = accessor.getStringifiedValue();

    assertNotNull("getStringifiedValue() must never return null", result);
    if (type.isEmpty()) {
      assertFalse("an empty primitive type must return an empty Optional", result.isPresent());
    }
  }

  /**
   * Verifies the behaviour documented for datatypes which are not handled by the switch:
   * an empty type short circuits to an empty Optional, a populated one raises an
   * {@link UnsupportedTypeException}.
   */
  private <T> void assertUnsupportedTypeHandling(PrimitiveType<T> type) {
    PrimitiveTypeAccessorR5<T> accessor = accessorFor(type);
    try {
      Optional<StringifiedValue> result = accessor.getStringifiedValue();
      assertNotNull(result);
      if (type.isEmpty()) {
        assertFalse("an empty primitive type must short circuit to an empty Optional",
            result.isPresent());
      } else {
        fail("Expected an UnsupportedTypeException for " + type.getClass().getSimpleName());
      }
    } catch (UnsupportedTypeException expected) {
      assertNotNull(expected);
    }
  }

  // ------------------------------------------------------------- constructor

  @Test
  public void testConstructorCreatesAccessorForPrimitiveType() {
    StringType type = new StringType("test");
    PrimitiveTypeAccessorR5<StringType> accessor = accessorFor(type);

    assertNotNull(accessor);
    assertTrue(accessor instanceof IPrimitiveTypeAccessor);
    assertTrue(accessor instanceof ITypeAccessor);
    assertTrue(accessor instanceof IElementAccessor);
    assertTrue(accessor instanceof IBaseAccessor);
  }

  @Test
  public void testConstructorWorksWithoutAPopulatedType() {
    PrimitiveTypeAccessorR5<StringType> accessor = accessorFor(new StringType());
    assertNotNull(accessor);
  }

  // ---------------------------------------------------------------- isType()

  @Test
  public void testIsTypeReturnsTrueForMatchingDatatypes() {
    assertIsType(new Base64BinaryType(), PrimitiveDatatype.BASE64BINARY);
    assertIsType(new BooleanType(Boolean.TRUE), PrimitiveDatatype.BOOLEAN);
    assertIsType(new CanonicalType("canonical"), PrimitiveDatatype.CANONICAL);
    assertIsType(new CodeType("code"), PrimitiveDatatype.CODE);
    assertIsType(new DateType(), PrimitiveDatatype.DATE);
    assertIsType(new DateTimeType(), PrimitiveDatatype.DATETIME);
    assertIsType(new DecimalType(), PrimitiveDatatype.DECIMAL);
    assertIsType(new IdType("an-id"), PrimitiveDatatype.ID);
    assertIsType(new InstantType(), PrimitiveDatatype.INSTANT);
    assertIsType(new Integer64Type(1L), PrimitiveDatatype.INTEGER64);
    assertIsType(new IntegerType(1), PrimitiveDatatype.INTEGER);
    assertIsType(new MarkdownType("markdown"), PrimitiveDatatype.MARKDOWN);
    assertIsType(new OidType("1.2.3.4"), PrimitiveDatatype.OID);
    assertIsType(new PositiveIntType(1), PrimitiveDatatype.POSITIVEINT);
    assertIsType(new StringType("string"), PrimitiveDatatype.STRING);
    assertIsType(new TimeType(), PrimitiveDatatype.TIME);
    assertIsType(new UnsignedIntType(1), PrimitiveDatatype.UNSIGNEDINT);
    assertIsType(new UriType("urn:oid:1.2.3"), PrimitiveDatatype.URI);
    assertIsType(new UrlType("https://example.org/fhir"), PrimitiveDatatype.URL);
    assertIsType(new UuidType("123e4567-e89b-12d3-a456-426614174000"), PrimitiveDatatype.UUID);
  }

  @Test
  public void testIsTypeReturnsFalseForNonMatchingDatatypes() {
    assertFalse(accessorFor(new StringType("string")).isType(PrimitiveDatatype.INTEGER));
    assertFalse(accessorFor(new IntegerType(1)).isType(PrimitiveDatatype.STRING));
    assertFalse(accessorFor(new BooleanType(Boolean.TRUE)).isType(PrimitiveDatatype.CODE));
    assertFalse(accessorFor(new CodeType("code")).isType(PrimitiveDatatype.URL));
    assertFalse(accessorFor(new UriType("urn:oid:1.2.3")).isType(PrimitiveDatatype.URL));
    assertFalse(accessorFor(new UrlType("https://example.org")).isType(PrimitiveDatatype.URI));
    assertFalse(accessorFor(new CanonicalType("canonical")).isType(PrimitiveDatatype.ID));
    assertFalse(accessorFor(new MarkdownType("markdown")).isType(PrimitiveDatatype.STRING));
    assertFalse(accessorFor(new OidType("1.2.3.4")).isType(PrimitiveDatatype.UUID));
  }

  @Test
  public void testIsTypeIsIndependentOfPopulatedValue() {
    PrimitiveTypeAccessorR5<StringType> empty = accessorFor(new StringType());
    PrimitiveTypeAccessorR5<StringType> populated = accessorFor(new StringType("abc"));

    assertTrue(empty.isType(PrimitiveDatatype.STRING));
    assertTrue(populated.isType(PrimitiveDatatype.STRING));
    assertEquals(empty.isType(PrimitiveDatatype.STRING), populated.isType(PrimitiveDatatype.STRING));
  }

  @Test
  public void testIsTypeWithNullDatatypeThrowsException() {
    PrimitiveTypeAccessorR5<StringType> accessor = accessorFor(new StringType("string"));
    try {
      accessor.isType(null);
      fail("Expected an exception when switching over a null PrimitiveDatatype");
    } catch (NullPointerException expected) {
      // switching over a null enum reference raises a NullPointerException
      assertNotNull(expected);
    }
  }

  // -------------------------------------------------- getStringifiedValue()

  @Test
  public void testGetStringifiedValueIsEmptyForPrimitiveTypeWithoutValue()
      throws UnsupportedTypeException {
    PrimitiveTypeAccessorR5<StringType> accessor = accessorFor(new StringType());
    Optional<StringifiedValue> result = accessor.getStringifiedValue();

    assertNotNull(result);
    assertFalse(result.isPresent());
  }

  @Test
  public void testGetStringifiedValueForPopulatedPrimitives() throws UnsupportedTypeException {
    assertTrue(isPresent(accessorFor(new StringType("value")).getStringifiedValue()));
    assertTrue(isPresent(accessorFor(new BooleanType(Boolean.TRUE)).getStringifiedValue()));
    assertTrue(isPresent(accessorFor(new BooleanType(Boolean.FALSE)).getStringifiedValue()));
    assertTrue(isPresent(accessorFor(new CanonicalType("Canonical")).getStringifiedValue()));
    assertTrue(isPresent(accessorFor(new CodeType("code")).getStringifiedValue()));
    assertTrue(isPresent(accessorFor(new IdType("an-id")).getStringifiedValue()));
    assertTrue(isPresent(accessorFor(new MarkdownType("**markdown**")).getStringifiedValue()));
    assertTrue(isPresent(accessorFor(new OidType("1.2.3.4")).getStringifiedValue()));
    assertTrue(isPresent(accessorFor(new PositiveIntType(1)).getStringifiedValue()));
    assertTrue(isPresent(accessorFor(new UnsignedIntType(1)).getStringifiedValue()));
    assertTrue(isPresent(accessorFor(new UrlType("https://example.org")).getStringifiedValue()));
    assertTrue(
        isPresent(accessorFor(new UuidType("123e4567-e89b-12d3-a456-426614174000"))
            .getStringifiedValue()));
    assertTrue(isPresent(accessorFor(new IntegerType(42)).getStringifiedValue()));
    assertTrue(isPresent(accessorFor(new IntegerType(0)).getStringifiedValue()));
    assertTrue(isPresent(accessorFor(new Integer64Type(Long.MAX_VALUE)).getStringifiedValue()));
    assertTrue(isPresent(accessorFor(new UriType("urn:oid:1.2.3")).getStringifiedValue()));
  }

  @Test
  public void testGetStringifiedValueIsConsistentWithEmptiness() throws UnsupportedTypeException {
    assertConsistentWithStringifiedValue(new DecimalType());
    assertConsistentWithStringifiedValue(new StringType());
    assertConsistentWithStringifiedValue(new StringType("abc"));
    assertConsistentWithStringifiedValue(new BooleanType(Boolean.FALSE));
    assertConsistentWithStringifiedValue(new IntegerType(0));
    assertConsistentWithStringifiedValue(new Integer64Type(0L));
    assertConsistentWithStringifiedValue(new CodeType("code"));
  }

  @Test
  public void testGetStringifiedValueForUnsupportedDatatypes() {
    assertUnsupportedTypeHandling(new Base64BinaryType());
    assertUnsupportedTypeHandling(new DateType());
    assertUnsupportedTypeHandling(new DateTimeType());
    assertUnsupportedTypeHandling(new InstantType());
    assertUnsupportedTypeHandling(new TimeType());
  }

  @Test
  public void testGetStringifiedValueIsRepeatable() throws UnsupportedTypeException {
    PrimitiveTypeAccessorR5<StringType> accessor = accessorFor(new StringType("abc"));

    Optional<StringifiedValue> first = accessor.getStringifiedValue();
    Optional<StringifiedValue> second = accessor.getStringifiedValue();

    assertTrue(first.isPresent());
    assertTrue(second.isPresent());
    assertEquals(first.get().toString(), second.get().toString());
  }

  @Test
  public void testGetStringifiedValueDiffersForDifferentValues() throws UnsupportedTypeException {
    String first = accessorFor(new StringType("abc")).getStringifiedValue().get().toString();
    String second = accessorFor(new StringType("xyz")).getStringifiedValue().get().toString();

    assertNotNull(first);
    assertNotNull(second);
    assertNotEquals(first, second);
  }

  @Test
  public void testTwoAccessorsWrappingTheSameTypeProduceTheSameValue()
      throws UnsupportedTypeException {
    StringType type = new StringType("shared");
    PrimitiveTypeAccessorR5<StringType> first = accessorFor(type);
    PrimitiveTypeAccessorR5<StringType> second = accessorFor(type);

    assertEquals(first.getStringifiedValue().isPresent(), second.getStringifiedValue().isPresent());
    assertEquals(first.getStringifiedValue().get().toString(),
        second.getStringifiedValue().get().toString());
  }

  // ------------------------------------------------------ exception plumbing

  @Test
  public void testUnsupportedTypeExceptionIsARuntimeException() {
    UnsupportedTypeException exception =
        UnsupportedTypeException.forStringConversion(new StringType("abc"));

    assertNotNull(exception);
    assertTrue(exception instanceof RuntimeException);

    UnsupportedTypeException objectTypeException =
        UnsupportedTypeException.forObjectType(new Object());
    assertNotNull(objectTypeException);
    assertTrue(objectTypeException instanceof RuntimeException);
  }

  // ---------------------------------------------- equals()/hashCode() basics

  @Test
  public void testEqualsAndHashCodeContract() {
    PrimitiveTypeAccessorR5<StringType> accessor = accessorFor(new StringType("abc"));

    assertEquals(accessor, accessor);
    assertEquals(accessor.hashCode(), accessor.hashCode());
    assertNotEquals(accessor, null);
    assertNotEquals(accessor, new Object());
  }
}
