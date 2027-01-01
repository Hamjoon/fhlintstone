/*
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
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r4.model.Property;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Tests for {@link PropertyAccessorR4}.
 *
 * <p>The wrapped {@link Property} is a third party model object, therefore it is created as a
 * test double and only the accessors used by the class under test are stubbed. The accessor
 * cache is an interface of this library and hence neither mocked nor implemented here; it is
 * only dereferenced while mapping the values of the wrapped property, which none of the tests
 * below triggers, so no cache instance is required.</p>
 */
public class PropertyAccessorR4Test {

    /** Never dereferenced by the behaviour exercised in this test. */
    private static final IAccessorCache CACHE = null;

    private static final String NAME = "Patient.name.family";
    private static final String TYPE_CODE = "http://hl7.org/fhir/resource-types";
    private static final String DEFINITION = "The family name of the patient.";
    private static final int MIN_CARDINALITY = 0;
    private static final int MAX_CARDINALITY = 1;
    private static final String REPRESENTATION = "Property { name = Patient.name.family }";

    private static Property givenProperty() {
        return Mockito.mock(Property.class);
    }

    private static PropertyAccessorR4 givenAccessor(final Property property) {
        return new PropertyAccessorR4(CACHE, property);
    }

    // ---------------------------------------------------------------- constructor / contract

    @Test
    public void constructorWrapsTheGivenProperty() {
        final Property property = givenProperty();
        Mockito.when(property.getName()).thenReturn(NAME);

        final PropertyAccessorR4 accessor = givenAccessor(property);

        assertNotNull(accessor);
        assertEquals(NAME, accessor.getName());
        Mockito.verify(property).getName();
    }

    @Test
    public void accessorImplementsThePropertyAccessorContracts() {
        final PropertyAccessorR4 accessor = givenAccessor(givenProperty());

        assertThat(accessor, notNullValue());
        assertThat(accessor, Matchers.instanceOf(Accessor.class));
        assertThat(accessor, Matchers.instanceOf(IAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IPropertyAccessor.class));
    }

    // ------------------------------------------------------------------------ getName()

    @Test
    public void getNameDelegatesToTheWrappedProperty() {
        final Property property = givenProperty();
        Mockito.when(property.getName()).thenReturn(NAME);
        final PropertyAccessorR4 accessor = givenAccessor(property);

        assertEquals(NAME, accessor.getName());
        assertEquals(NAME, accessor.getName());

        Mockito.verify(property, Mockito.times(2)).getName();
    }

    @Test
    public void getNameReturnsNullWhenTheWrappedPropertyHasNoName() {
        final Property property = givenProperty();
        Mockito.when(property.getName()).thenReturn((String) null);

        assertNull(givenAccessor(property).getName());
    }

    // --------------------------------------------------------------------- getTypeCode()

    @Test
    public void getTypeCodeDelegatesToTheWrappedProperty() {
        final Property property = givenProperty();
        Mockito.when(property.getTypeCode()).thenReturn(TYPE_CODE);
        final PropertyAccessorR4 accessor = givenAccessor(property);

        assertEquals(TYPE_CODE, accessor.getTypeCode());
        Mockito.verify(property).getTypeCode();
    }

    @Test
    public void getTypeCodeReturnsNullWhenTheWrappedPropertyHasNoTypeCode() {
        final Property property = givenProperty();
        Mockito.when(property.getTypeCode()).thenReturn((String) null);

        assertNull(givenAccessor(property).getTypeCode());
    }

    // --------------------------------------------------------------------- getDefinition()

    @Test
    public void getDefinitionDelegatesToTheWrappedProperty() {
        final Property property = givenProperty();
        Mockito.when(property.getDefinition()).thenReturn(DEFINITION);
        final PropertyAccessorR4 accessor = givenAccessor(property);

        assertEquals(DEFINITION, accessor.getDefinition());
        Mockito.verify(property).getDefinition();
    }

    @Test
    public void getDefinitionReturnsNullWhenTheWrappedPropertyHasNoDefinition() {
        final Property property = givenProperty();
        Mockito.when(property.getDefinition()).thenReturn((String) null);

        assertNull(givenAccessor(property).getDefinition());
    }

    // ---------------------------------------------------------------- getMinCardinality()

    @Test
    public void getMinCardinalityDelegatesToTheWrappedProperty() {
        final Property property = givenProperty();
        Mockito.when(property.getMinCardinality()).thenReturn(MIN_CARDINALITY);
        final PropertyAccessorR4 accessor = givenAccessor(property);

        assertEquals(MIN_CARDINALITY, accessor.getMinCardinality());
        Mockito.verify(property).getMinCardinality();
    }

    // ----------------------------------------------------------------- getMaxCardinality()

    @Test
    public void getMaxCardinalityDelegatesToTheWrappedProperty() {
        final Property property = givenProperty();
        Mockito.when(property.getMaxCardinality()).thenReturn(MAX_CARDINALITY);
        final PropertyAccessorR4 accessor = givenAccessor(property);

        assertEquals(MAX_CARDINALITY, accessor.getMaxCardinality());
        Mockito.verify(property).getMaxCardinality();
    }

    @Test
    public void minAndMaxCardinalityAreReportedIndependently() {
        final Property property = givenProperty();
        Mockito.when(property.getMinCardinality()).thenReturn(0);
        Mockito.when(property.getMaxCardinality()).thenReturn(4);

        final PropertyAccessorR4 accessor = givenAccessor(property);

        assertEquals(0, accessor.getMinCardinality());
        assertEquals(4, accessor.getMaxCardinality());
    }

    // ------------------------------------------------------------------------ getValues()

    @Test
    public void getValuesReturnsAnEmptyListWhenTheWrappedPropertyHasNoValues() {
        final Property property = givenProperty();
        Mockito.doReturn(ImmutableList.of()).when(property).getValues();
        Mockito.when(property.hasValues()).thenReturn(false);

        final PropertyAccessorR4 accessor = givenAccessor(property);

        final ImmutableList<IBaseAccessor> values = accessor.getValues();
        assertThat(values, notNullValue());
        assertThat(values, Matchers.<IBaseAccessor>empty());
        assertFalse(accessor.hasValues());
    }

    @Test
    public void getValuesReturnsAnImmutableList() {
        final Property property = givenProperty();
        Mockito.doReturn(ImmutableList.of()).when(property).getValues();

        final ImmutableList<IBaseAccessor> values = givenAccessor(property).getValues();

        try {
            values.add(null);
            fail("Expected an immutable list of values");
        } catch (final UnsupportedOperationException expected) {
            // the returned list must not be modifiable
        }
    }

    // ------------------------------------------------------------------------ hasValues()

    @Test
    public void hasValuesReturnsTrueWhenTheWrappedPropertyHasValues() {
        final Property property = givenProperty();
        Mockito.when(property.hasValues()).thenReturn(true);

        assertTrue(givenAccessor(property).hasValues());
        Mockito.verify(property).hasValues();
    }

    @Test
    public void hasValuesReturnsFalseWhenTheWrappedPropertyHasNoValues() {
        final Property property = givenProperty();
        Mockito.when(property.hasValues()).thenReturn(false);

        assertFalse(givenAccessor(property).hasValues());
    }

    // --------------------------------------------------------------------------- isList()

    @Test
    public void isListReturnsTrueWhenTheWrappedPropertyIsAList() {
        final Property property = givenProperty();
        Mockito.when(property.isList()).thenReturn(true);

        assertTrue(givenAccessor(property).isList());
        Mockito.verify(property).isList();
    }

    @Test
    public void isListReturnsFalseWhenTheWrappedPropertyIsNotAList() {
        final Property property = givenProperty();
        Mockito.when(property.isList()).thenReturn(false);

        assertFalse(givenAccessor(property).isList());
    }

    // -------------------------------------------------------------------------- toString()

    @Test
    public void toStringReturnsTheRepresentationOfTheWrappedProperty() {
        final Property property = givenProperty();
        Mockito.when(property.toString()).thenReturn(REPRESENTATION);

        final PropertyAccessorR4 accessor = givenAccessor(property);

        assertEquals(REPRESENTATION, accessor.toString());
        Mockito.verify(property, Mockito.atLeastOnce()).toString();
    }

    // ------------------------------------------------------------- error propagation

    @Test
    public void getNamePropagatesFailuresOfTheWrappedProperty() {
        final Property property = givenProperty();
        Mockito.when(property.getName()).thenThrow(new IllegalStateException("broken property"));

        final PropertyAccessorR4 accessor = givenAccessor(property);

        try {
            accessor.getName();
            fail("Expected the failure of the wrapped property to be propagated");
        } catch (final IllegalStateException e) {
            assertEquals("broken property", e.getMessage());
        }
    }

    @Test
    public void getValuesPropagatesFailuresOfTheWrappedProperty() {
        final Property property = givenProperty();
        Mockito.doThrow(new IllegalStateException("broken property")).when(property).getValues();

        final PropertyAccessorR4 accessor = givenAccessor(property);

        try {
            accessor.getValues();
            fail("Expected the failure of the wrapped property to be propagated");
        } catch (final IllegalStateException e) {
            assertEquals("broken property", e.getMessage());
        }
    }

    // ---------------------------------------------------------- equals()/hashCode() contract

    @Test
    public void equalsIsReflexiveAndRejectsNullAndForeignObjects() {
        final PropertyAccessorR4 accessor = givenAccessor(givenProperty());

        assertEquals(accessor, accessor);
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }
}
