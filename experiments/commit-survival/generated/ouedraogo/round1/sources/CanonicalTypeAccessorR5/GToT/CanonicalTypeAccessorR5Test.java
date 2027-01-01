
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR5;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import java.util.Optional;
import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CanonicalTypeAccessorR5}.
 *
 * <p>The class under test declares exactly two public members: the constructor
 * {@code CanonicalTypeAccessorR5(IAccessorCache, CanonicalType)} and
 * {@code Optional<String> getValue()}. Everything else is inherited from
 * {@code UriTypeAccessorR5} / {@code PrimitiveTypeAccessorR5} and is covered by
 * those classes' own test suites.</p>
 */
public class CanonicalTypeAccessorR5Test {

  private static final String CANONICAL_VALUE = "http://example.org/StructureDefinition/patient";

  /**
   * The cache is a pure collaborator of the accessor; the accessor under test is a real object.
   */
  private IAccessorCache cache;

  @Before
  public void setUp() {
    cache = Mockito.mock(IAccessorCache.class);
  }

  // ------------------------------------------------------------------ helpers

  private static CanonicalType canonicalType(String value) {
    CanonicalType type = new CanonicalType();
    type.setValue(value);
    return type;
  }

  private CanonicalTypeAccessorR5 accessorFor(CanonicalType type) {
    return new CanonicalTypeAccessorR5(cache, type);
  }

  private CanonicalTypeAccessorR5 accessorWithValue(String value) {
    return accessorFor(canonicalType(value));
  }

  // -------------------------------------------------------------- constructor

  @Test
  public void constructorStoresTheGivenCanonicalType() {
    CanonicalType type = new CanonicalType(CANONICAL_VALUE);

    CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(cache, type);

    assertNotNull("the accessor must be created", accessor);
    assertThat(accessor.getValue(), Matchers.equalTo(Optional.of(CANONICAL_VALUE)));
  }

  @Test
  public void constructorAcceptsCanonicalTypeWithoutValue() {
    CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(cache, new CanonicalType());

    assertNotNull(accessor);
    assertThat(accessor.getValue(), Matchers.equalTo(Optional.<String>empty()));
  }

  @Test
  public void constructorAcceptsCanonicalTypeBuiltFromNullValue() {
    CanonicalTypeAccessorR5 accessor = accessorFor(canonicalType(null));

    assertThat(accessor.getValue(), Matchers.equalTo(Optional.<String>empty()));
  }

  @Test
  public void constructorKeepsLiveReferenceToWrappedType() {
    CanonicalType type = new CanonicalType();
    CanonicalTypeAccessorR5 accessor = accessorFor(type);

    assertThat(accessor.getValue(), Matchers.equalTo(Optional.<String>empty()));

    type.setValue("Patient/1");

    assertThat(accessor.getValue(), Matchers.equalTo(Optional.of("Patient/1")));
  }

  @Test
  public void accessorImplementsTheWholeAccessorHierarchy() {
    CanonicalTypeAccessorR5 accessor = accessorWithValue(CANONICAL_VALUE);

    assertTrue(accessor instanceof ICanonicalTypeAccessor);
    assertTrue(accessor instanceof IUriTypeAccessor);
    assertTrue(accessor instanceof IPrimitiveTypeAccessor);
    assertTrue(accessor instanceof ITypeAccessor);
    assertTrue(accessor instanceof IElementAccessor);
    assertTrue(accessor instanceof IBaseAccessor);
    assertTrue(accessor instanceof Accessor);
  }

  // ----------------------------------------------------------------- getValue

  @Test
  public void getValueReturnsPresentOptionalWhenValueIsSet() {
    CanonicalTypeAccessorR5 accessor = accessorWithValue("ValueSet/lab-observations");

    Optional<String> value = accessor.getValue();

    assertTrue(value.isPresent());
    assertThat(value.get(), Matchers.equalTo("ValueSet/lab-observations"));
  }

  @Test
  public void getValueReturnsEmptyOptionalWhenTypeHasNoValue() {
    CanonicalTypeAccessorR5 accessor = accessorFor(new CanonicalType());

    assertThat(accessor.getValue(), Matchers.equalTo(Optional.<String>empty()));
  }

  @Test
  public void getValueReturnsEmptyOptionalForEmptyString() {
    // HAPI: PrimitiveType.hasValue() == (value != null && !value.isEmpty())
    CanonicalTypeAccessorR5 accessor = accessorWithValue("");

    assertThat(accessor.getValue(), Matchers.equalTo(Optional.<String>empty()));
  }

  @Test
  public void getValueReturnsEmptyOptionalWhenValueIsResetToNull() {
    CanonicalType type = new CanonicalType(CANONICAL_VALUE);
    CanonicalTypeAccessorR5 accessor = accessorFor(type);
    assertThat(accessor.getValue(), Matchers.equalTo(Optional.of(CANONICAL_VALUE)));

    type.setValue(null);

    assertThat(accessor.getValue(), Matchers.equalTo(Optional.<String>empty()));
  }

  @Test
  public void getValueDoesNotTrimOrNormaliseWhitespace() {
    CanonicalTypeAccessorR5 accessor = accessorWithValue("  StructureDefinition/patient  ");

    assertThat(accessor.getValue(),
        Matchers.equalTo(Optional.of("  StructureDefinition/patient  ")));
  }

  @Test
  public void getValuePreservesSpecialCharactersAndUnicode() {
    String value = "ValueSet/äöü#fragment?query=a&b=c%20x";
    CanonicalTypeAccessorR5 accessor = accessorWithValue(value);

    assertThat(accessor.getValue(), Matchers.equalTo(Optional.of(value)));
  }

  @Test
  public void getValueReflectsLaterValueChanges() {
    CanonicalType type = new CanonicalType("Questionnaire/1");
    CanonicalTypeAccessorR5 accessor = accessorFor(type);

    type.setValue("Questionnaire/2");
    assertThat(accessor.getValue(), Matchers.equalTo(Optional.of("Questionnaire/2")));

    type.setValue("");
    assertThat(accessor.getValue(), Matchers.equalTo(Optional.<String>empty()));
  }

  @Test
  public void getValueReturnsFreshOptionalOnEachCall() {
    CanonicalTypeAccessorR5 accessor = accessorWithValue(CANONICAL_VALUE);

    Optional<String> first = accessor.getValue();
    Optional<String> second = accessor.getValue();

    assertThat(first, Matchers.equalTo(second));
    assertNotSame("getValue() must hand out a new Optional each time", first, second);
  }

  @Test
  public void getValueDoesNotModifyTheWrappedType() {
    CanonicalType type = new CanonicalType(CANONICAL_VALUE);
    CanonicalTypeAccessorR5 accessor = accessorFor(type);

    accessor.getValue();
    accessor.getValue();

    assertTrue("the wrapped type must still carry its value", type.hasValue());
    assertThat(type.getValue(), Matchers.equalTo(CANONICAL_VALUE));
  }

  @Test
  public void getValuePresenceMatchesHasValueOfWrappedType() {
    String[] values = new String[] { null, "", " ", "Patient/1", "http://example.org/x#y" };

    for (String value : values) {
      CanonicalType type = canonicalType(value);
      CanonicalTypeAccessorR5 accessor = accessorFor(type);

      assertThat("mismatch for value '" + value + "'",
          accessor.getValue().isPresent(), Matchers.equalTo(type.hasValue()));
    }
  }

  @Test
  public void getValueAgreesForAccessorsWrappingTheSameType() {
    CanonicalType type = new CanonicalType(CANONICAL_VALUE);

    assertThat(accessorFor(type).getValue(), Matchers.equalTo(accessorFor(type).getValue()));
  }

  @Test
  public void getValueNeverThrowsForAwkwardValues() {
    String[] values = new String[] { null, "", " ", "\t\n", "a".concat(String.join("", new String[] {})) };

    for (String value : values) {
      CanonicalTypeAccessorR5 accessor = accessorWithValue(value);

      Optional<String> result = accessor.getValue(); // must not throw

      assertNotNull(result);
      if (value == null || value.isEmpty()) {
        assertThat(result, Matchers.equalTo(Optional.<String>empty()));
      } else {
        assertThat(result, Matchers.equalTo(Optional.of(value)));
      }
    }
  }

  // ------------------------------------------------- equals / hashCode contract

  @Test
  public void equalsAndHashCodeAreReflexiveAndRejectForeignObjects() {
    CanonicalTypeAccessorR5 accessor = accessorWithValue(CANONICAL_VALUE);

    assertEquals("equals must be reflexive", accessor, accessor);
    assertEquals("hashCode must be stable", accessor.hashCode(), accessor.hashCode());

    assertNotEquals(accessor, null);
    assertNotEquals(accessor, new Object());
    assertNotEquals(accessor, CANONICAL_VALUE);

    // NOTE: no assertion is made for two *distinct* accessors wrapping equal
    // CanonicalTypes: @EqualsAndHashCode(callSuper = true) delegates to
    // super.equals(...), which is Object.equals (identity) in the shown
    // hierarchy, so such instances are intentionally never equal.
  }
}
