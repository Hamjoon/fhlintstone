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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.hamcrest.Matchers;
import org.hl7.fhir.r5.model.Property;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;

/**
 * Tests for {@link PropertyAccessorR5}.
 * <p>
 * The wrapped {@link Property} as well as the {@link IAccessorCache} used by the accessor are supplied as
 * collaborators. Since neither the cache nor the FHIR property can be built with meaningful content through
 * the public API surface available here, they are provided as test doubles so that the delegation behaviour
 * of every single accessor method can be verified.
 */
public class PropertyAccessorR5Test {

  /**
   * Creates a collaborator property that can be programmed per test case.
   *
   * @return a new property stand-in
   */
  private static Property newProperty() {
    return Mockito.mock(Property.class);
  }

  /**
   * Creates a collaborator cache that can be programmed per test case.
   *
   * @return a new cache stand-in
   */
  private static IAccessorCache newCache() {
    return Mockito.mock(IAccessorCache.class);
  }

  @Test
  public void testConstructorAcceptsCacheAndProperty() {
    IAccessorCache cache = newCache();
    Property property = newProperty();

    PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, property);

    assertNotNull(accessor);
  }

  @Test
  public void testImplementsExpectedTypes() {
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), newProperty());

    assertTrue(accessor instanceof IPropertyAccessor);
    assertTrue(accessor instanceof IAccessor);
    assertTrue(accessor instanceof Accessor);
  }

  @Test
  public void testGetNameReturnsNameOfWrappedProperty() {
    Property property = newProperty();
    Mockito.when(property.getName()).thenReturn("value[x]");
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    assertEquals("value[x]", accessor.getName());
    Mockito.verify(property).getName();
  }

  @Test
  public void testGetNameIsNullWhenWrappedPropertyHasNoName() {
    Property property = newProperty();
    Mockito.when(property.getName()).thenReturn(null);
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    assertNull(accessor.getName());
  }

  @Test
  public void testGetTypeCodeReturnsTypeCodeOfWrappedProperty() {
    Property property = newProperty();
    Mockito.when(property.getTypeCode()).thenReturn("string");
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    assertEquals("string", accessor.getTypeCode());
    Mockito.verify(property).getTypeCode();
  }

  @Test
  public void testGetTypeCodeIsNullWhenWrappedPropertyHasNoTypeCode() {
    Property property = newProperty();
    Mockito.when(property.getTypeCode()).thenReturn(null);
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    assertNull(accessor.getTypeCode());
  }

  @Test
  public void testGetDefinitionReturnsDefinitionOfWrappedProperty() {
    Property property = newProperty();
    Mockito.when(property.getDefinition()).thenReturn("http://hl7.org/fhir/StructureDefinition/xxx");
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    assertEquals("http://hl7.org/fhir/StructureDefinition/xxx", accessor.getDefinition());
    Mockito.verify(property).getDefinition();
  }

  @Test
  public void testGetDefinitionIsNullWhenWrappedPropertyHasNoDefinition() {
    Property property = newProperty();
    Mockito.when(property.getDefinition()).thenReturn(null);
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    assertNull(accessor.getDefinition());
  }

  @Test
  public void testGetMinCardinalityReturnsMinimumOfWrappedProperty() {
    Property property = newProperty();
    Mockito.when(property.getMinCardinality()).thenReturn(0);
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    assertEquals(0, accessor.getMinCardinality());
    Mockito.verify(property).getMinCardinality();
  }

  @Test
  public void testGetMinCardinalityIsZeroForUnsetProperty() {
    Property property = newProperty();
    Mockito.when(property.getMinCardinality()).thenReturn(0);
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    assertEquals(0, accessor.getMinCardinality());
  }

  @Test
  public void testGetMaxCardinalityReturnsMaximumOfWrappedProperty() {
    Property property = newProperty();
    Mockito.when(property.getMaxCardinality()).thenReturn(1);
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    assertEquals(1, accessor.getMaxCardinality());
    Mockito.verify(property).getMaxCardinality();
  }

  @Test
  public void testGetMaxCardinalityHandlesMany() {
    Property property = newProperty();
    Mockito.when(property.getMaxCardinality()).thenReturn(-1);
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    assertEquals(-1, accessor.getMaxCardinality());
  }

  @Test
  public void testHasValuesIsTrueWhenWrappedPropertyHasValues() {
    Property property = newProperty();
    Mockito.when(property.hasValues()).thenReturn(true);
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    assertTrue(accessor.hasValues());
    Mockito.verify(property).hasValues();
  }

  @Test
  public void testHasValuesIsFalseWhenWrappedPropertyHasNoValues() {
    Property property = newProperty();
    Mockito.when(property.hasValues()).thenReturn(false);
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    assertFalse(accessor.hasValues());
    Mockito.verify(property).hasValues();
  }

  @Test
  public void testIsListIsTrueWhenWrappedPropertyIsAList() {
    Property property = newProperty();
    Mockito.when(property.isList()).thenReturn(true);
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    assertTrue(accessor.isList());
    Mockito.verify(property).isList();
  }

  @Test
  public void testIsListIsFalseWhenWrappedPropertyIsNoList() {
    Property property = newProperty();
    Mockito.when(property.isList()).thenReturn(false);
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    assertFalse(accessor.isList());
    Mockito.verify(property).isList();
  }

  @Test
  public void testGetValuesIsEmptyWhenWrappedPropertyHasNoValues() {
    Property property = newProperty();
    Mockito.doReturn(Collections.emptyList()).when(property).getValues();
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    ImmutableList<IBaseAccessor> values = accessor.getValues();

    assertNotNull(values);
    assertTrue(values.isEmpty());
  }

  @Test
  public void testGetValuesMapsSingleValueThroughTheCache() {
    IAccessorCache cache = newCache();
    Property property = newProperty();
    Property value = newProperty();
    IBaseAccessor expected = Mockito.mock(IBaseAccessor.class);

    Mockito.doReturn(Collections.singletonList(value)).when(property).getValues();
    Mockito.when(cache.getAccessor(Mockito.same(value), Mockito.eq(IBaseAccessor.class))).thenReturn(expected);

    PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, property);

    ImmutableList<IBaseAccessor> values = accessor.getValues();

    assertEquals(1, values.size());
    assertSame(expected, values.get(0));
    Mockito.verify(cache).getAccessor(value, IBaseAccessor.class);
  }

  @Test
  public void testGetValuesMapsEveryValueThroughTheCachePreservingOrder() {
    IAccessorCache cache = newCache();
    Property property = newProperty();
    Property first = newProperty();
    Property second = newProperty();
    Property third = newProperty();
    IBaseAccessor firstAccessor = Mockito.mock(IBaseAccessor.class);
    IBaseAccessor secondAccessor = Mockito.mock(IBaseAccessor.class);
    IBaseAccessor thirdAccessor = Mockito.mock(IBaseAccessor.class);

    Mockito.doReturn(Arrays.asList(first, second, third)).when(property).getValues();
    Mockito.when(cache.getAccessor(Mockito.same(first), Mockito.eq(IBaseAccessor.class))).thenReturn(firstAccessor);
    Mockito.when(cache.getAccessor(Mockito.same(second), Mockito.eq(IBaseAccessor.class))).thenReturn(secondAccessor);
    Mockito.when(cache.getAccessor(Mockito.same(third), Mockito.eq(IBaseAccessor.class))).thenReturn(thirdAccessor);

    PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, property);

    ImmutableList<IBaseAccessor> values = accessor.getValues();

    assertEquals(3, values.size());
    assertSame(firstAccessor, values.get(0));
    assertSame(secondAccessor, values.get(1));
    assertSame(thirdAccessor, values.get(2));
    assertThat(values, Matchers.contains(firstAccessor, secondAccessor, thirdAccessor));
  }

  @Test
  public void testGetValuesResultIsAnImmutableList() {
    Property property = newProperty();
    Mockito.doReturn(Collections.emptyList()).when(property).getValues();
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    ImmutableList<IBaseAccessor> values = accessor.getValues();

    assertTrue(values instanceof ImmutableList<?>);
  }

  @Test
  public void testToStringDelegatesToWrappedProperty() {
    Property property = newProperty();
    Mockito.when(property.toString()).thenReturn("Property{code=value}");
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), property);

    assertEquals("Property{code=value}", accessor.toString());
  }

  @Test
  public void testEqualsIsReflexiveAndRejectsForeignObjects() {
    PropertyAccessorR5 accessor = new PropertyAccessorR5(newCache(), newProperty());

    assertEquals(accessor, accessor);
    assertFalse(accessor.equals(null));
    assertFalse(accessor.equals(new Object()));
  }
}
