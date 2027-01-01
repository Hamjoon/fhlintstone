package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Property;
import org.junit.Test;

import java.lang.reflect.Modifier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests for {@link PropertyAccessorR4}.
 *
 * <p>The accessor is a thin wrapper around {@link Property}, therefore the tests verify
 * (a) that every getter forwards to the wrapped model object and (b) the special behaviour of
 * {@link PropertyAccessorR4#getValues()} which resolves the child values through the
 * {@link IAccessorCache}.</p>
 *
 * <p>Note: {@link IAccessorCache} is an interface of the library under test and must not be
 * implemented or mocked here. Because the cache is only dereferenced inside the mapping lambda of
 * {@code getValues()}, a {@code null} cache is sufficient for every scenario whose property
 * carries no values.</p>
 */
public class PropertyAccessorR4Test {

  /**
   * Wraps the given model object into an accessor.
   *
   * @param property the FHIR Property to wrap, may be {@code null}
   * @return a new accessor
   */
  private static PropertyAccessorR4 wrap(Property property) {
    return new PropertyAccessorR4((IAccessorCache) null, property);
  }

  // -----------------------------------------------------------------------------------------
  // Basic functionality of the single public methods
  // -----------------------------------------------------------------------------------------

  @Test
  public void testConstructorWrapsTheGivenProperty() {
    Property property = new Property();
    PropertyAccessorR4 accessor = wrap(property);

    assertNotNull(accessor);
    // the very same model object is reachable through the delegating getters
    assertEquals(property.getName(), accessor.getName());
    assertEquals(property.getDefinition(), accessor.getDefinition());
    assertEquals(property.toString(), accessor.toString());
  }

  @Test
  public void testGetNameDelegatesToWrappedProperty() {
    Property property = new Property();
    PropertyAccessorR4 accessor = wrap(property);

    assertEquals(property.getName(), accessor.getName());
    // a brand new Property has no name yet
    assertThat(accessor.getName(), nullValue());
  }

  @Test
  public void testGetTypeCodeDelegatesToWrappedProperty() {
    Property property = new Property();
    PropertyAccessorR4 accessor = wrap(property);

    assertEquals(property.getTypeCode(), accessor.getTypeCode());
  }

  @Test
  public void testGetDefinitionDelegatesToWrappedProperty() {
    Property property = new Property();
    PropertyAccessorR4 accessor = wrap(property);

    assertEquals(property.getDefinition(), accessor.getDefinition());
    assertThat(accessor.getDefinition(), nullValue());
  }

  @Test
  public void testGetMinCardinalityDelegatesToWrappedProperty() {
    Property property = new Property();
    PropertyAccessorR4 accessor = wrap(property);

    assertEquals(property.getMinCardinality(), accessor.getMinCardinality());
  }

  @Test
  public void testGetMaxCardinalityDelegatesToWrappedProperty() {
    Property property = new Property();
    PropertyAccessorR4 accessor = wrap(property);

    assertEquals(property.getMaxCardinality(), accessor.getMaxCardinality());
  }

  @Test
  public void testHasValuesReflectsWrappedProperty() {
    Property property = new Property();
    PropertyAccessorR4 accessor = wrap(property);

    assertEquals(property.hasValues(), accessor.hasValues());
    // a freshly created Property carries no value[x]
    assertFalse(accessor.hasValues());
  }

  @Test
  public void testIsListReflectsWrappedProperty() {
    Property property = new Property();
    PropertyAccessorR4 accessor = wrap(property);

    assertEquals(property.isList(), accessor.isList());
    // a freshly created Property is not flagged as list
    assertFalse(accessor.isList());
  }

  @Test
  public void testGetValuesIsEmptyImmutableListWhenWrappedPropertyHasNoValues() {
    Property property = new Property();
    PropertyAccessorR4 accessor = wrap(property);

    ImmutableList<IBaseAccessor> values = accessor.getValues();

    assertNotNull(values);
    assertThat(values, notNullValue());
    assertThat(values.size(), equalTo(0));
    assertTrue("getValues() must return a Guava ImmutableList", values instanceof ImmutableList);
    assertEquals(property.getValues().size(), values.size());
  }

  @Test
  public void testToStringDelegatesToWrappedProperty() {
    Property property = new Property();
    PropertyAccessorR4 accessor = wrap(property);

    assertThat(accessor.toString(), notNullValue());
    assertEquals(property.toString(), accessor.toString());
  }

  // -----------------------------------------------------------------------------------------
  // Type / contract checks
  // -----------------------------------------------------------------------------------------

  @Test
  public void testAccessorImplementsExpectedInterfacesAndIsFinal() {
    PropertyAccessorR4 accessor = wrap(new Property());

    assertTrue(accessor instanceof Accessor);
    assertTrue(accessor instanceof IAccessor);
    assertTrue(accessor instanceof IPropertyAccessor);
    assertTrue("PropertyAccessorR4 has to be final",
            Modifier.isFinal(PropertyAccessorR4.class.getModifiers()));
  }

  @Test
  public void testGettersAreStableAcrossInvocations() {
    PropertyAccessorR4 accessor = wrap(new Property());

    assertEquals(accessor.getName(), accessor.getName());
    assertEquals(accessor.getTypeCode(), accessor.getTypeCode());
    assertEquals(accessor.getDefinition(), accessor.getDefinition());
    assertEquals(accessor.getMinCardinality(), accessor.getMinCardinality());
    assertEquals(accessor.getMaxCardinality(), accessor.getMaxCardinality());
    assertEquals(accessor.hasValues(), accessor.hasValues());
    assertEquals(accessor.isList(), accessor.isList());
    assertEquals(accessor.getValues(), accessor.getValues());
    assertEquals(accessor.toString(), accessor.toString());
  }

  @Test
  public void testTwoAccessorsCanBeCreatedForTheSameProperty() {
    Property property = new Property();
    PropertyAccessorR4 first = wrap(property);
    PropertyAccessorR4 second = wrap(property);

    assertEquals(first.getName(), second.getName());
    assertEquals(first.getTypeCode(), second.getTypeCode());
    assertEquals(first.getDefinition(), second.getDefinition());
    assertEquals(first.getMinCardinality(), second.getMinCardinality());
    assertEquals(first.getMaxCardinality(), second.getMaxCardinality());
    assertEquals(first.hasValues(), second.hasValues());
    assertEquals(first.isList(), second.isList());
    assertEquals(first.toString(), second.toString());
  }

  // -----------------------------------------------------------------------------------------
  // Object contract (Lombok @EqualsAndHashCode(callSuper = true))
  // -----------------------------------------------------------------------------------------

  @Test
  public void testEqualsIsReflexiveAndRejectsNullAndForeignObjects() {
    PropertyAccessorR4 accessor = wrap(new Property());

    assertEquals(accessor, accessor);
    assertEquals(accessor.hashCode(), accessor.hashCode());
    assertFalse(accessor.equals(null));
    assertFalse(accessor.equals(new Object()));
    assertFalse(accessor.equals("not an accessor"));
  }

  @Test
  public void testEqualsIsSymmetricForAccessorsWrappingTheSameProperty() {
    Property property = new Property();
    PropertyAccessorR4 first = wrap(property);
    PropertyAccessorR4 second = wrap(property);

    boolean forward = first.equals(second);
    boolean backward = second.equals(first);

    assertEquals("equals() must be symmetric", forward, backward);
    if (forward) {
      assertEquals(first.hashCode(), second.hashCode());
    }
  }

  // -----------------------------------------------------------------------------------------
  // Edge cases and exception handling
  // -----------------------------------------------------------------------------------------

  @Test
  public void testGetValuesResultCannotBeModified() {
    PropertyAccessorR4 accessor = wrap(new Property());

    try {
      accessor.getValues().add(null);
      fail("Expected an UnsupportedOperationException because getValues() must return an immutable list");
    } catch (UnsupportedOperationException expected) {
      // expected - ImmutableList rejects modifications
    }
  }

  @Test
  public void testEmptyPropertyDoesNotRequireAWorkingCache() {
    // the cache is only used inside the mapping lambda, hence an empty value list is
    // resolved without ever touching the (here: null) cache
    PropertyAccessorR4 accessor = new PropertyAccessorR4((IAccessorCache) null, new Property());

    ImmutableList<IBaseAccessor> values = accessor.getValues();

    assertNotNull(values);
    assertThat(values.size(), equalTo(0));
  }

  @Test
  public void testMissingPropertyLeadsToNullPointerExceptionOnGetName() {
    try {
      PropertyAccessorR4 accessor = new PropertyAccessorR4((IAccessorCache) null, null);
      accessor.getName();
      fail("Expected a NullPointerException because no Property has been wrapped");
    } catch (NullPointerException expected) {
      // expected - the accessor trusts its constructor arguments
    }
  }

  @Test
  public void testMissingPropertyLeadsToNullPointerExceptionOnHasValues() {
    try {
      PropertyAccessorR4 accessor = new PropertyAccessorR4((IAccessorCache) null, null);
      accessor.hasValues();
      fail("Expected a NullPointerException because no Property has been wrapped");
    } catch (NullPointerException expected) {
      // expected
    }
  }

  @Test
  public void testMissingPropertyLeadsToNullPointerExceptionOnGetValues() {
    try {
      PropertyAccessorR4 accessor = new PropertyAccessorR4((IAccessorCache) null, null);
      accessor.getValues();
      fail("Expected a NullPointerException because no Property has been wrapped");
    } catch (NullPointerException expected) {
      // expected
    }
  }

  @Test
  public void testMissingPropertyLeadsToNullPointerExceptionOnToString() {
    try {
      PropertyAccessorR4 accessor = new PropertyAccessorR4((IAccessorCache) null, null);
      accessor.toString();
      fail("Expected a NullPointerException because no Property has been wrapped");
    } catch (NullPointerException expected) {
      // expected
    }
  }
}
