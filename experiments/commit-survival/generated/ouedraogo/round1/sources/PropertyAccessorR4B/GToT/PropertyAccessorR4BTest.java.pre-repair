package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r4b.model.Property;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Comprehensive JUnit 4 test suite for {@link PropertyAccessorR4B}.
 *
 * <p>The library exposes no concrete {@link IAccessorCache} / {@link IBaseAccessor}
 * implementation and no public construction API for the HAPI {@link Property} model,
 * therefore doubles are created with Mockito and are stubbed exclusively with members
 * that are visible in the tested class' source.</p>
 */
public class PropertyAccessorR4BTest {

    private Property property;
    private IAccessorCache cache;
    private PropertyAccessorR4B accessor;

    @Before
    public void setUp() {
        this.property = Mockito.mock(Property.class);
        this.cache = Mockito.mock(IAccessorCache.class);
        this.accessor = new PropertyAccessorR4B(this.cache, this.property);
    }

    // --------------------------------------------------------------------------------
    // Construction / type contract
    // --------------------------------------------------------------------------------

    @Test
    public void accessorIsAnIPropertyAccessorAndAnAccessor() {
        assertTrue(accessor instanceof IPropertyAccessor);
        assertTrue(accessor instanceof Accessor);
    }

    @Test
    public void constructorWrapsTheGivenPropertyAndIsImmediatelyUsable() {
        Mockito.when(property.getName()).thenReturn("family");

        PropertyAccessorR4B fresh = new PropertyAccessorR4B(cache, property);

        assertEquals("family", fresh.getName());
    }

    @Test
    public void constructorAcceptsANullPropertyAndDefersTheFailureToFirstUse() {
        PropertyAccessorR4B deferred = new PropertyAccessorR4B(cache, null);

        assertThrows(NullPointerException.class, deferred::getName);
        assertThrows(NullPointerException.class, deferred::getTypeCode);
        assertThrows(NullPointerException.class, deferred::getDefinition);
        assertThrows(NullPointerException.class, deferred::getMinCardinality);
        assertThrows(NullPointerException.class, deferred::getMaxCardinality);
        assertThrows(NullPointerException.class, deferred::getValues);
        assertThrows(NullPointerException.class, deferred::hasValues);
        assertThrows(NullPointerException.class, deferred::isList);
        assertThrows(NullPointerException.class, deferred::toString);
    }

    // --------------------------------------------------------------------------------
    // Simple delegation (happy path)
    // --------------------------------------------------------------------------------

    @Test
    public void getNameDelegatesToTheWrappedProperty() {
        Mockito.when(property.getName()).thenReturn("birthDate");

        assertEquals("birthDate", accessor.getName());
    }

    @Test
    public void getTypeCodeDelegatesToTheWrappedProperty() {
        Mockito.when(property.getTypeCode()).thenReturn("http://hl7.org/fhir/resource-types");

        assertEquals("http://hl7.org/fhir/resource-types", accessor.getTypeCode());
    }

    @Test
    public void getDefinitionDelegatesToTheWrappedProperty() {
        Mockito.when(property.getDefinition()).thenReturn("The date of birth of the patient.");

        assertEquals("The date of birth of the patient.", accessor.getDefinition());
    }

    @Test
    public void getMinCardinalityDelegatesToTheWrappedProperty() {
        Mockito.when(property.getMinCardinality()).thenReturn(1);

        assertEquals(1, accessor.getMinCardinality());
    }

    @Test
    public void getMaxCardinalityDelegatesToTheWrappedProperty() {
        Mockito.when(property.getMaxCardinality()).thenReturn(1);

        assertEquals(1, accessor.getMaxCardinality());
    }

    @Test
    public void getValuesMapsEveryFhirValueThroughTheCacheInOriginalOrder() {
        Property firstValue = Mockito.mock(Property.class);
        Property secondValue = Mockito.mock(Property.class);
        Mockito.when(property.getValues()).thenReturn(ImmutableList.of(firstValue, secondValue));

        IBaseAccessor firstAccessor = Mockito.mock(IBaseAccessor.class);
        IBaseAccessor secondAccessor = Mockito.mock(IBaseAccessor.class);
        Mockito.when(cache.getAccessor(firstValue, IBaseAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondValue, IBaseAccessor.class)).thenReturn(secondAccessor);

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertThat(values, Matchers.contains(firstAccessor, secondAccessor));
        Mockito.verify(cache).getAccessor(firstValue, IBaseAccessor.class);
        Mockito.verify(cache).getAccessor(secondValue, IBaseAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void hasValuesDelegatesToTheWrappedProperty() {
        Mockito.when(property.hasValues()).thenReturn(true);

        assertTrue(accessor.hasValues());
    }

    @Test
    public void isListDelegatesToTheWrappedProperty() {
        Mockito.when(property.isList()).thenReturn(true);

        assertTrue(accessor.isList());
    }

    @Test
    public void toStringDelegatesToTheWrappedProperty() {
        Mockito.doReturn("Property[name=gender]").when(property).toString();

        assertEquals("Property[name=gender]", accessor.toString());
    }

    // --------------------------------------------------------------------------------
    // Edge cases: absent optional data
    // --------------------------------------------------------------------------------

    @Test
    public void getNameReturnsNullWhenThePropertyCarriesNoName() {
        Mockito.when(property.getName()).thenReturn(null);

        assertNull(accessor.getName());
    }

    @Test
    public void getTypeCodeReturnsNullWhenThePropertyCarriesNoTypeCode() {
        Mockito.when(property.getTypeCode()).thenReturn(null);

        assertNull(accessor.getTypeCode());
    }

    @Test
    public void getDefinitionReturnsNullWhenThePropertyCarriesNoDefinition() {
        Mockito.when(property.getDefinition()).thenReturn(null);

        assertNull(accessor.getDefinition());
    }

    // --------------------------------------------------------------------------------
    // Edge cases: cardinality boundaries
    // --------------------------------------------------------------------------------

    @Test
    public void getMinCardinalitySupportsTheZeroLowerBound() {
        Mockito.when(property.getMinCardinality()).thenReturn(0);

        assertEquals(0, accessor.getMinCardinality());
    }

    @Test
    public void getMaxCardinalitySupportsLargeUpperBounds() {
        Mockito.when(property.getMaxCardinality()).thenReturn(Integer.MAX_VALUE);

        assertEquals(Integer.MAX_VALUE, accessor.getMaxCardinality());
    }

    // --------------------------------------------------------------------------------
    // Edge cases: boolean flags
    // --------------------------------------------------------------------------------

    @Test
    public void hasValuesIsFalseWhenThePropertyCarriesNoValues() {
        Mockito.when(property.hasValues()).thenReturn(false);

        assertFalse(accessor.hasValues());
    }

    @Test
    public void isListIsFalseForScalarProperties() {
        Mockito.when(property.isList()).thenReturn(false);

        assertFalse(accessor.isList());
    }

    // --------------------------------------------------------------------------------
    // Edge cases: collection handling in getValues()
    // --------------------------------------------------------------------------------

    @Test
    public void getValuesReturnsAnEmptyImmutableListWhenThereAreNoValues() {
        Mockito.when(property.getValues()).thenReturn(ImmutableList.<Property>of());

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertNotNull(values);
        assertThat(values, Matchers.hasSize(0));
        assertTrue(values.isEmpty());
        assertThrows(UnsupportedOperationException.class,
                () -> values.add(Mockito.mock(IBaseAccessor.class)));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void getValuesResolvesASingleValue() {
        Property onlyValue = Mockito.mock(Property.class);
        IBaseAccessor onlyAccessor = Mockito.mock(IBaseAccessor.class);
        Mockito.when(property.getValues()).thenReturn(ImmutableList.of(onlyValue));
        Mockito.when(cache.getAccessor(onlyValue, IBaseAccessor.class)).thenReturn(onlyAccessor);

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertThat(values, Matchers.hasSize(1));
        assertSame(onlyAccessor, values.get(0));
    }

    @Test
    public void getValuesKeepsNullPlaceholdersWhenTheCacheCannotResolveAValue() {
        Property unknownValue = Mockito.mock(Property.class);
        Mockito.when(property.getValues()).thenReturn(ImmutableList.of(unknownValue));
        Mockito.when(cache.getAccessor(unknownValue, IBaseAccessor.class)).thenReturn(null);

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertThat(values, Matchers.hasSize(1));
        assertNull(values.get(0));
    }

    @Test
    public void getValuesPropagatesANullPointerExceptionWhenThePropertyExposesNoValueList() {
        Mockito.when(property.getValues()).thenReturn(null);

        assertThrows(NullPointerException.class, () -> accessor.getValues());
    }

    // --------------------------------------------------------------------------------
    // Behavioural guarantees: read-only, live view, independence
    // --------------------------------------------------------------------------------

    @Test
    public void getNameOnlyReadsTheNameOfTheWrappedProperty() {
        Mockito.when(property.getName()).thenReturn("given");

        assertEquals("given", accessor.getName());

        Mockito.verify(property).getName();
        Mockito.verifyNoMoreInteractions(property);
    }

    @Test
    public void accessorIsALiveViewOnTheWrappedProperty() {
        Mockito.when(property.getName()).thenReturn("before");
        assertEquals("before", accessor.getName());

        Mockito.when(property.getName()).thenReturn("after");
        assertEquals("after", accessor.getName());
    }

    @Test
    public void repeatedCallsAreStableAndTwoAccessorsAreIndependent() {
        Mockito.when(property.getName()).thenReturn("active");
        Property otherProperty = Mockito.mock(Property.class);
        PropertyAccessorR4B other = new PropertyAccessorR4B(cache, otherProperty);

        assertEquals("active", accessor.getName());
        assertEquals("active", accessor.getName());

        assertNotSame(accessor, other);
        assertNull(other.getName());
        assertFalse(other.hasValues());
        assertFalse(other.isList());
    }
}
