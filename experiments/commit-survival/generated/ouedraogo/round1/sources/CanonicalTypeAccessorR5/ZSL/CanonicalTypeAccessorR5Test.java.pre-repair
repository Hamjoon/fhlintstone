/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Optional;

import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;

/**
 * Comprehensive tests for {@link CanonicalTypeAccessorR5}.
 *
 * <p>
 * The class under test only declares a constructor and the
 * {@link ICanonicalTypeAccessor#getValue()} implementation, all other behaviour is inherited from
 * {@link UriTypeAccessorR5} and its super classes, therefore those inherited contracts are covered
 * as well.
 * </p>
 */
public class CanonicalTypeAccessorR5Test {

  /** A relative reference, valid for a {@link CanonicalType}. */
  private static final String RELATIVE_CANONICAL = "Patient/123";

  /** An absolute URL, valid for a {@link CanonicalType}. */
  private static final String URL_CANONICAL = "http://example.org/fhir/ValueSet/patient-name";

  private IAccessorCache cache;

  private CanonicalType canonicalType;

  private CanonicalTypeAccessorR5 accessor;

  @Before
  public void setUp() {
    this.cache = Mockito.mock(IAccessorCache.class);
    this.canonicalType = new CanonicalType();
    this.canonicalType.setValue(RELATIVE_CANONICAL);
    this.accessor = new CanonicalTypeAccessorR5(this.cache, this.canonicalType);
  }

  // --------------------------------------------------------------------------
  // constructor
  // --------------------------------------------------------------------------

  @Test
  public void constructorCreatesNonNullAccessor() {
    assertNotNull(this.accessor);
  }

  @Test
  public void constructorWrapsGivenCanonicalType() {
    CanonicalType type = new CanonicalType();
    type.setValue(URL_CANONICAL);

    CanonicalTypeAccessorR5 accessorForType = new CanonicalTypeAccessorR5(this.cache, type);

    assertNotNull(accessorForType);
    assertThat(accessorForType.getValue(), is(Optional.of(URL_CANONICAL)));
  }

  @Test
  public void constructorAcceptsCanonicalTypeWithoutValue() {
    CanonicalType emptyType = new CanonicalType();

    CanonicalTypeAccessorR5 emptyAccessor = new CanonicalTypeAccessorR5(this.cache, emptyType);

    assertNotNull(emptyAccessor);
    assertThat(emptyAccessor.getValue().isPresent(), is(false));
  }

  @Test
  public void accessorIsInstanceOfAllExpectedTypes() {
    assertThat(this.accessor, is(instanceOf(CanonicalTypeAccessorR5.class)));
    assertThat(this.accessor, is(instanceOf(ICanonicalTypeAccessor.class)));
    assertThat(this.accessor, is(instanceOf(IUriTypeAccessor.class)));
    assertThat(this.accessor, is(instanceOf(IPrimitiveTypeAccessor.class)));
    assertThat(this.accessor, is(instanceOf(ITypeAccessor.class)));
    assertThat(this.accessor, is(instanceOf(IElementAccessor.class)));
    assertThat(this.accessor, is(instanceOf(IBaseAccessor.class)));
    assertThat(this.accessor, is(instanceOf(IAccessor.class)));
    assertThat(this.accessor, is(instanceOf(Accessor.class)));
    assertThat(this.accessor, is(instanceOf(UriTypeAccessorR5.class)));
    assertThat(this.accessor, is(instanceOf(PrimitiveTypeAccessorR5.class)));
    assertThat(this.accessor, is(instanceOf(TypeAccessorR5.class)));
    assertThat(this.accessor, is(instanceOf(ElementAccessorR5.class)));
    assertThat(this.accessor, is(instanceOf(BaseAccessorR5.class)));
  }

  @Test
  public void accessorClassIsPublicAndFinal() {
    int modifiers = CanonicalTypeAccessorR5.class.getModifiers();

    assertTrue("class must be public", Modifier.isPublic(modifiers));
    assertTrue("class must be final", Modifier.isFinal(modifiers));
  }

  // --------------------------------------------------------------------------
  // getValue()
  // --------------------------------------------------------------------------

  @Test
  public void getValueReturnsWrappedValueIfCanonicalTypeHasValue() {
    Optional<String> value = this.accessor.getValue();

    assertThat(value, is(notNullValue()));
    assertThat(value.isPresent(), is(true));
    assertThat(value.get(), is(RELATIVE_CANONICAL));
  }

  @Test
  public void getValueReturnsValueOfUrlStyleCanonical() {
    CanonicalType urlType = new CanonicalType();
    urlType.setValue(URL_CANONICAL);
    CanonicalTypeAccessorR5 urlAccessor = new CanonicalTypeAccessorR5(this.cache, urlType);

    assertThat(urlAccessor.getValue(), is(Optional.of(URL_CANONICAL)));
  }

  @Test
  public void getValueReturnsEmptyOptionalIfCanonicalTypeHasNoValue() {
    CanonicalType emptyType = new CanonicalType();
    CanonicalTypeAccessorR5 emptyAccessor = new CanonicalTypeAccessorR5(this.cache, emptyType);

    Optional<String> value = emptyAccessor.getValue();

    assertThat(value, is(notNullValue()));
    assertThat(value.isPresent(), is(false));
    assertThat(value, is(Optional.empty()));
  }

  @Test
  public void getValueReturnsEmptyOptionalAfterValueWasRemoved() {
    CanonicalType type = new CanonicalType();
    type.setValue(RELATIVE_CANONICAL);
    CanonicalTypeAccessorR5 typeAccessor = new CanonicalTypeAccessorR5(this.cache, type);
    assertThat(typeAccessor.getValue().isPresent(), is(true));

    type.setValue(null);

    assertThat(typeAccessor.getValue(), is(Optional.empty()));
  }

  @Test
  public void getValueReflectsLaterChangesOfWrappedCanonicalType() {
    CanonicalType type = new CanonicalType();
    CanonicalTypeAccessorR5 typeAccessor = new CanonicalTypeAccessorR5(this.cache, type);
    assertThat(typeAccessor.getValue(), is(Optional.empty()));

    type.setValue(URL_CANONICAL);

    assertThat(typeAccessor.getValue(), is(Optional.of(URL_CANONICAL)));
  }

  @Test
  public void getValueReturnsConsistentResultsOnRepeatedCalls() {
    Optional<String> first = this.accessor.getValue();
    Optional<String> second = this.accessor.getValue();

    assertThat(first, is(second));
    assertThat(first.get(), is(RELATIVE_CANONICAL));
  }

  // --------------------------------------------------------------------------
  // inherited behaviour
  // --------------------------------------------------------------------------

  @Test
  public void getStringifiedValueDoesNotThrowForCanonicalTypeWithValue() throws UnsupportedTypeException {
    Optional<StringifiedValue> stringifiedValue = this.accessor.getStringifiedValue();

    assertThat(stringifiedValue, is(notNullValue()));
  }

  @Test
  public void getStringifiedValueDoesNotThrowForEmptyCanonicalType() throws UnsupportedTypeException {
    CanonicalTypeAccessorR5 emptyAccessor = new CanonicalTypeAccessorR5(this.cache, new CanonicalType());

    Optional<StringifiedValue> stringifiedValue = emptyAccessor.getStringifiedValue();

    assertThat(stringifiedValue, is(notNullValue()));
  }

  @Test
  public void childrenReturnsNonNullList() {
    List<IPropertyAccessor> children = this.accessor.children();

    assertThat(children, is(notNullValue()));
  }

  @Test
  public void getChildByNameReturnsNonNullOptionalForUnknownChild() {
    Optional<IPropertyAccessor> child = this.accessor.getChildByName("thisElementDoesNotExist");

    assertThat(child, is(notNullValue()));
    assertThat(child.isPresent(), is(false));
  }

  @Test
  public void toStringReturnsNonNullRepresentation() {
    assertThat(this.accessor.toString(), is(notNullValue()));
  }

  // --------------------------------------------------------------------------
  // equals()/hashCode() (generated by Lombok)
  // --------------------------------------------------------------------------

  @Test
  public void equalsIsReflexive() {
    assertEquals(this.accessor, this.accessor);
    assertTrue(this.accessor.equals(this.accessor));
  }

  @Test
  public void equalsReturnsFalseForNull() {
    assertNotEquals(this.accessor, null);
    assertTrue(!this.accessor.equals(null));
  }

  @Test
  public void equalsReturnsFalseForForeignObject() {
    assertNotEquals(this.accessor, new Object());
    assertNotEquals(this.accessor, RELATIVE_CANONICAL);
    assertNotEquals(this.accessor, this.canonicalType);
  }

  @Test
  public void hashCodeIsStable() {
    int first = this.accessor.hashCode();
    int second = this.accessor.hashCode();

    assertEquals(first, second);
  }

  @Test
  public void equalInstancesHaveEqualHashCodes() {
    assertEquals(this.accessor.hashCode(), this.accessor.hashCode());
  }
}
