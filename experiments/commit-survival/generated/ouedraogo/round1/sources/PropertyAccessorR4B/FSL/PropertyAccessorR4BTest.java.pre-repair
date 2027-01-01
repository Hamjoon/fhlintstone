/*
 * Tests for {@link PropertyAccessorR4B}.
 *
 * The accessor is a thin wrapper around the HAPI R4B {@link Property} model object,
 * therefore every test builds a real {@code Property} instance and verifies that the
 * accessor forwards the information of the wrapped model object.
 *
 * Note: {@code IAccessorCache} is an interface of the library under test and must not be
 * mocked/subclassed here, so {@code null} is handed over. None of the exercised code paths
 * touches the cache (the wrapped properties carry no values), so this is safe.
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import org.junit.Test;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import org.hl7.fhir.r4b.model.Property;

public class PropertyAccessorR4BTest {

    /**
     * Creates an accessor without a cache - the cache is only needed for {@code getValues()}
     * on properties that actually contain values.
     */
    private static PropertyAccessorR4B accessorFor(final Property property) {
        return new PropertyAccessorR4B((IAccessorCache) null, property);
    }

    @Test
    public void testImplementsPropertyAccessor() {
        PropertyAccessorR4B accessor = accessorFor(new Property());
        assertTrue(accessor instanceof IPropertyAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertThat(accessor, instanceOf(IPropertyAccessor.class));
    }

    @Test
    public void testGetName() {
        Property property = new Property();
        property.setName("birthDate");

        PropertyAccessorR4B accessor = accessorFor(property);

        assertEquals("birthDate", accessor.getName());
        assertThat(((IPropertyAccessor) accessor).getName(), Matchers.equalTo("birthDate"));
    }

    @Test
    public void testGetNameIsNullIfPropertyHasNoName() {
        Property property = new Property();
        PropertyAccessorR4B accessor = accessorFor(property);

        assertNull(accessor.getName());
        assertThat(accessor.getName(), nullValue());
        assertThat(accessor.getName(), equalTo(property.getName()));
    }

    @Test
    public void testGetTypeCodeDelegatesToWrappedProperty() {
        Property property = new Property();
        PropertyAccessorR4B accessor = accessorFor(property);

        assertThat(accessor.getTypeCode(), equalTo(property.getTypeCode()));
    }

    @Test
    public void testGetDefinition() {
        Property property = new Property();
        property.setDefinition("The date of birth for the individual.");

        PropertyAccessorR4B accessor = accessorFor(property);

        assertEquals("The date of birth for the individual.", accessor.getDefinition());
        assertThat(((IPropertyAccessor) accessor).getDefinition(),
                Matchers.equalTo("The date of birth for the individual."));
    }

    @Test
    public void testGetDefinitionIsNullIfPropertyHasNoDefinition() {
        Property property = new Property();
        PropertyAccessorR4B accessor = accessorFor(property);

        assertNull(accessor.getDefinition());
        assertThat(accessor.getDefinition(), equalTo(property.getDefinition()));
    }

    @Test
    public void testGetMinCardinalityDelegatesToWrappedProperty() {
        Property property = new Property();
        PropertyAccessorR4B accessor = accessorFor(property);

        assertThat(accessor.getMinCardinality(), equalTo(property.getMinCardinality()));
    }

    @Test
    public void testGetMaxCardinalityDelegatesToWrappedProperty() {
        Property property = new Property();
        PropertyAccessorR4B accessor = accessorFor(property);

        assertThat(accessor.getMaxCardinality(), equalTo(property.getMaxCardinality()));
    }

    @Test
    public void testGetValuesIsEmptyIfPropertyHasNoValues() {
        Property property = new Property();
        PropertyAccessorR4B accessor = accessorFor(property);

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertNotNull(values);
        assertTrue(values.isEmpty());
        assertEquals(0, values.size());
        assertThat(values, Matchers.<IBaseAccessor>empty());
    }

    @Test
    public void testGetValuesReturnsImmutableList() {
        Property property = new Property();
        PropertyAccessorR4B accessor = accessorFor(property);

        assertTrue(accessor.getValues() instanceof ImmutableList);
    }

    @Test
    public void testHasValues() {
        Property property = new Property();
        PropertyAccessorR4B accessor = accessorFor(property);

        assertFalse(accessor.hasValues());
        assertThat(accessor.hasValues(), equalTo(property.hasValues()));
    }

    @Test
    public void testIsListDelegatesToWrappedProperty() {
        Property property = new Property();
        PropertyAccessorR4B accessor = accessorFor(property);

        assertThat(accessor.isList(), equalTo(property.isList()));
    }

    @Test
    public void testToStringDelegatesToWrappedProperty() {
        Property property = new Property();
        property.setName("family");
        property.setDefinition("A family name of the member.");

        PropertyAccessorR4B accessor = accessorFor(property);

        assertNotNull(accessor.toString());
        assertEquals(property.toString(), accessor.toString());
        assertThat(accessor.toString(), Matchers.equalTo(property.toString()));
    }

    @Test
    public void testAccessorReflectsChangesOfWrappedProperty() {
        Property property = new Property();
        PropertyAccessorR4B accessor = accessorFor(property);

        assertNull(accessor.getName());
        assertFalse(accessor.hasValues());

        property.setName("given");
        property.setDefinition("A given name.");

        assertEquals("given", accessor.getName());
        assertEquals("A given name.", accessor.getDefinition());
        assertEquals(property.toString(), accessor.toString());
    }

    @Test
    public void testAccessorsOnSamePropertyAreConsistent() {
        Property property = new Property();
        property.setName("valueCodeableConcept");

        PropertyAccessorR4B first = accessorFor(property);
        PropertyAccessorR4B second = accessorFor(property);

        assertEquals(first.getName(), second.getName());
        assertEquals(first.getTypeCode(), second.getTypeCode());
        assertEquals(first.getDefinition(), second.getDefinition());
        assertEquals(first.getMinCardinality(), second.getMinCardinality());
        assertEquals(first.getMaxCardinality(), second.getMaxCardinality());
        assertEquals(first.hasValues(), second.hasValues());
        assertEquals(first.isList(), second.isList());
        assertEquals(first.getValues(), second.getValues());
        assertEquals(first.toString(), second.toString());
    }
}
