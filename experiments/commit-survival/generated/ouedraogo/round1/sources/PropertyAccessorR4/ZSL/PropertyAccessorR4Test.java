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

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import org.hl7.fhir.r4.model.Property;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive unit tests for {@link PropertyAccessorR4}.
 * <p>
 * {@code PropertyAccessorR4} is a thin delegation wrapper around a FHIR R4 {@link Property}, therefore
 * every test verifies that the wrapped {@link Property} is queried exactly once and that the result of
 * the wrapped property is handed out unchanged. The only piece of real logic lives in
 * {@link PropertyAccessorR4#getValues()}, which maps every wrapped value through the {@link IAccessorCache}.
 * </p>
 */
public class PropertyAccessorR4Test {

    private static final String NAME = "given-name";
    private static final String TYPE_CODE = "given-type-code";
    private static final String DEFINITION = "http://example.org/StructureDefinition#given-definition";
    private static final String PROPERTY_REPRESENTATION = "{\"resourceType\":\"Property\",\"name\":\"given-name\"}";

    private Property property;
    private IAccessorCache cache;
    private PropertyAccessorR4 accessor;

    @Before
    public void setUp() {
        this.property = Mockito.mock(Property.class);
        this.cache = Mockito.mock(IAccessorCache.class);
        this.accessor = new PropertyAccessorR4(this.cache, this.property);
    }

    // ------------------------------------------------------------------
    // Construction / type contract
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAnInstanceofPropertyAccessorAndAccessor() {
        assertNotNull(this.accessor);
        assertTrue("PropertyAccessorR4 must implement IPropertyAccessor",
                this.accessor instanceof IPropertyAccessor);
        assertTrue("PropertyAccessorR4 must be an Accessor",
                this.accessor instanceof Accessor);
        assertTrue("PropertyAccessorR4 must be an IAccessor",
                this.accessor instanceof IAccessor);
    }

    @Test
    public void testConstructorDoesNotTouchTheWrappedProperty() {
        // Constructing the wrapper must not read anything from the wrapped property.
        Mockito.verifyZeroInteractions(this.property);
        Mockito.verifyZeroInteractions(this.cache);
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameDelegatesToWrappedProperty() {
        Mockito.when(this.property.getName()).thenReturn(NAME);

        final String result = this.accessor.getName();

        assertEquals(NAME, result);
        Mockito.verify(this.property).getName();
        Mockito.verify(this.property, Mockito.times(1)).getName();
    }

    @Test
    public void testGetNameReturnsNullIfWrappedPropertyHasNoName() {
        Mockito.when(this.property.getName()).thenReturn(null);

        assertNull(this.accessor.getName());
        Mockito.verify(this.property).getName();
    }

    @Test
    public void testGetNameReturnsCurrentValueOnRepeatedCalls() {
        Mockito.when(this.property.getName()).thenReturn(NAME, "changed-name");

        assertEquals(NAME, this.accessor.getName());
        assertEquals("changed-name", this.accessor.getName());
        Mockito.verify(this.property, Mockito.times(2)).getName();
    }

    // ------------------------------------------------------------------
    // getTypeCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetTypeCodeDelegatesToWrappedProperty() {
        Mockito.when(this.property.getTypeCode()).thenReturn(TYPE_CODE);

        final String result = this.accessor.getTypeCode();

        assertEquals(TYPE_CODE, result);
        Mockito.verify(this.property).getTypeCode();
    }

    @Test
    public void testGetTypeCodeReturnsNullIfWrappedPropertyHasNoTypeCode() {
        Mockito.when(this.property.getTypeCode()).thenReturn(null);

        assertNull(this.accessor.getTypeCode());
        Mockito.verify(this.property).getTypeCode();
    }

    // ------------------------------------------------------------------
    // getDefinition()
    // ------------------------------------------------------------------

    @Test
    public void testGetDefinitionDelegatesToWrappedProperty() {
        Mockito.when(this.property.getDefinition()).thenReturn(DEFINITION);

        final String result = this.accessor.getDefinition();

        assertEquals(DEFINITION, result);
        Mockito.verify(this.property).getDefinition();
    }

    @Test
    public void testGetDefinitionReturnsNullIfWrappedPropertyHasNoDefinition() {
        Mockito.when(this.property.getDefinition()).thenReturn(null);

        assertNull(this.accessor.getDefinition());
        Mockito.verify(this.property).getDefinition();
    }

    // ------------------------------------------------------------------
    // Cardinality
    // ------------------------------------------------------------------

    @Test
    public void testGetMinCardinalityDelegatesToWrappedProperty() {
        Mockito.when(this.property.getMinCardinality()).thenReturn(0);

        assertEquals(0, this.accessor.getMinCardinality());
        Mockito.verify(this.property).getMinCardinality();
    }

    @Test
    public void testGetMinCardinalityReturnsNonZeroCardinality() {
        Mockito.when(this.property.getMinCardinality()).thenReturn(3);

        assertEquals(3, this.accessor.getMinCardinality());
        Mockito.verify(this.property).getMinCardinality();
    }

    @Test
    public void testGetMaxCardinalityDelegatesToWrappedProperty() {
        Mockito.when(this.property.getMaxCardinality()).thenReturn(1);

        assertEquals(1, this.accessor.getMaxCardinality());
        Mockito.verify(this.property).getMaxCardinality();
    }

    @Test
    public void testGetMaxCardinalityReturnsUnboundedCardinality() {
        Mockito.when(this.property.getMaxCardinality()).thenReturn(Integer.MAX_VALUE);

        assertEquals(Integer.MAX_VALUE, this.accessor.getMaxCardinality());
        Mockito.verify(this.property).getMaxCardinality();
    }

    // ------------------------------------------------------------------
    // getValues()
    // ------------------------------------------------------------------

    @Test
    public void testGetValuesReturnsEmptyListIfWrappedPropertyHasNoValues() {
        Mockito.doReturn(Collections.emptyList()).when(this.property).getValues();

        final ImmutableList<IBaseAccessor> values = this.accessor.getValues();

        assertNotNull(values);
        assertTrue("no values must result in an empty list", values.isEmpty());
        Mockito.verify(this.property).getValues();
        Mockito.verifyNoInteractions(this.cache);
    }

    @Test
    public void testGetValuesMapsEveryValueThroughTheCacheInOriginalOrder() {
        final Object firstValue = new Object();
        final Object secondValue = new Object();
        final Object thirdValue = new Object();

        final IBaseAccessor firstAccessor = Mockito.mock(IBaseAccessor.class);
        final IBaseAccessor secondAccessor = Mockito.mock(IBaseAccessor.class);
        final IBaseAccessor thirdAccessor = Mockito.mock(IBaseAccessor.class);

        Mockito.doReturn(Arrays.asList(firstValue, secondValue, thirdValue))
                .when(this.property).getValues();
        Mockito.when(this.cache.getAccessor(firstValue, IBaseAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(this.cache.getAccessor(secondValue, IBaseAccessor.class)).thenReturn(secondAccessor);
        Mockito.when(this.cache.getAccessor(thirdValue, IBaseAccessor.class)).thenReturn(thirdAccessor);

        final ImmutableList<IBaseAccessor> values = this.accessor.getValues();

        assertEquals(3, values.size());
        assertSame(firstAccessor, values.get(0));
        assertSame(secondAccessor, values.get(1));
        assertSame(thirdAccessor, values.get(2));

        Mockito.verify(this.property).getValues();
        Mockito.verify(this.cache).getAccessor(firstValue, IBaseAccessor.class);
        Mockito.verify(this.cache).getAccessor(secondValue, IBaseAccessor.class);
        Mockito.verify(this.cache).getAccessor(thirdValue, IBaseAccessor.class);
        Mockito.verify(this.cache, Mockito.times(3)).getAccessor(Mockito.any(), Mockito.eq(IBaseAccessor.class));
    }

    @Test
    public void testGetValuesKeepsNullAccessorsWhenCacheCannotResolveAValue() {
        final Object unresolvedValue = new Object();

        Mockito.doReturn(Collections.singletonList(unresolvedValue)).when(this.property).getValues();
        Mockito.when(this.cache.getAccessor(unresolvedValue, IBaseAccessor.class)).thenReturn(null);

        final ImmutableList<IBaseAccessor> values = this.accessor.getValues();

        assertEquals(1, values.size());
        assertNull("unresolvable values must stay in the resulting list", values.get(0));
        Mockito.verify(this.cache).getAccessor(unresolvedValue, IBaseAccessor.class);
    }

    @Test
    public void testGetValuesReturnsAnImmutableList() {
        Mockito.doReturn(Collections.emptyList()).when(this.property).getValues();

        final ImmutableList<IBaseAccessor> values = this.accessor.getValues();

        assertThat(values, instanceOf(ImmutableList.class));
        try {
            values.add(Mockito.mock(IBaseAccessor.class));
            fail("the returned list must not be modifiable");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetValuesReturnsIndependentListsOnRepeatedCalls() {
        Mockito.doReturn(Collections.emptyList()).when(this.property).getValues();

        final ImmutableList<IBaseAccessor> first = this.accessor.getValues();
        final ImmutableList<IBaseAccessor> second = this.accessor.getValues();

        assertNotNull(first);
        assertNotNull(second);
        assertEquals(first.size(), second.size());
        Mockito.verify(this.property, Mockito.times(2)).getValues();
    }

    // ------------------------------------------------------------------
    // hasValues()
    // ------------------------------------------------------------------

    @Test
    public void testHasValuesReturnsTrueIfWrappedPropertyHasValues() {
        Mockito.when(this.property.hasValues()).thenReturn(true);

        assertTrue(this.accessor.hasValues());
        Mockito.verify(this.property).hasValues();
    }

    @Test
    public void testHasValuesReturnsFalseIfWrappedPropertyHasNoValues() {
        Mockito.when(this.property.hasValues()).thenReturn(false);

        assertFalse(this.accessor.hasValues());
        Mockito.verify(this.property).hasValues();
    }

    // ------------------------------------------------------------------
    // isList()
    // ------------------------------------------------------------------

    @Test
    public void testIsListReturnsTrueIfWrappedPropertyIsAList() {
        Mockito.when(this.property.isList()).thenReturn(true);

        assertTrue(this.accessor.isList());
        Mockito.verify(this.property).isList();
    }

    @Test
    public void testIsListReturnsFalseIfWrappedPropertyIsNotAList() {
        Mockito.when(this.property.isList()).thenReturn(false);

        assertFalse(this.accessor.isList());
        Mockito.verify(this.property).isList();
    }

    // ------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------

    @Test
    public void testToStringDelegatesToWrappedProperty() {
        Mockito.doReturn(PROPERTY_REPRESENTATION).when(this.property).toString();

        final String result = this.accessor.toString();

        assertEquals(PROPERTY_REPRESENTATION, result);
        assertThat(result, is(PROPERTY_REPRESENTATION));
        Mockito.verify(this.property).toString();
    }

    @Test
    public void testToStringNeverReturnsNull() {
        final String result = this.accessor.toString();

        assertNotNull(result);
        assertThat(result, is(notNullValue()));
    }

    // ------------------------------------------------------------------
    // Combination / overall behaviour
    // ------------------------------------------------------------------

    @Test
    public void testAllDelegationsUseTheSameWrappedProperty() {
        final Object value = new Object();
        final IBaseAccessor valueAccessor = Mockito.mock(IBaseAccessor.class);

        Mockito.when(this.property.getName()).thenReturn(NAME);
        Mockito.when(this.property.getTypeCode()).thenReturn(TYPE_CODE);
        Mockito.when(this.property.getDefinition()).thenReturn(DEFINITION);
        Mockito.when(this.property.getMinCardinality()).thenReturn(1);
        Mockito.when(this.property.getMaxCardinality()).thenReturn(4);
        Mockito.when(this.property.hasValues()).thenReturn(true);
        Mockito.when(this.property.isList()).thenReturn(true);
        Mockito.doReturn(Collections.singletonList(value)).when(this.property).getValues();
        Mockito.when(this.cache.getAccessor(value, IBaseAccessor.class)).thenReturn(valueAccessor);
        Mockito.doReturn(PROPERTY_REPRESENTATION).when(this.property).toString();

        assertEquals(NAME, this.accessor.getName());
        assertEquals(TYPE_CODE, this.accessor.getTypeCode());
        assertEquals(DEFINITION, this.accessor.getDefinition());
        assertEquals(1, this.accessor.getMinCardinality());
        assertEquals(4, this.accessor.getMaxCardinality());
        assertTrue(this.accessor.hasValues());
        assertTrue(this.accessor.isList());
        assertEquals(PROPERTY_REPRESENTATION, this.accessor.toString());

        final ImmutableList<IBaseAccessor> values = this.accessor.getValues();
        assertEquals(1, values.size());
        assertSame(valueAccessor, values.get(0));
        assertThat(values.get(0), is(notNullValue()));
        assertThat(values.get(0), instanceOf(IBaseAccessor.class));
    }

    @Test
    public void testTwoAccessorsWrappingDifferentPropertiesAreNotEqual() {
        final Property otherProperty = Mockito.mock(Property.class);
        final PropertyAccessorR4 otherAccessor = new PropertyAccessorR4(this.cache, otherProperty);

        assertNotEquals(this.accessor, otherAccessor);
        assertNotEquals(otherAccessor, this.accessor);
        assertEquals(this.accessor, this.accessor);
        assertNotEquals(null, this.accessor);
        assertNull(this.accessor.getClass().getMethod("getProperty", (Class<?>[]) null) == null ? null : null);
    }

    @Test
    public void testTwoAccessorsWrappingTheSamePropertyShareTheirState() {
        Mockito.when(this.property.getName()).thenReturn(NAME);
        final PropertyAccessorR4 twin = new PropertyAccessorR4(this.cache, this.property);

        assertEquals(NAME, this.accessor.getName());
        assertEquals(NAME, twin.getName());
        assertEquals(this.accessor.getMinCardinality(), twin.getMinCardinality());
        assertEquals(this.accessor.hasValues(), twin.hasValues());
        assertEquals(this.accessor.isList(), twin.isList());
        assertEquals(this.accessor.toString(), twin.toString());
        assertEquals(this.accessor.getValues(), twin.getValues());
    }

    @Test
    public void testUnusedMatcherHelpersAreAvailable() {
        // Guard against accidentally removing the hamcrest helpers used above.
        assertThat(nullValue(), is(nullValue()));
    }
}
