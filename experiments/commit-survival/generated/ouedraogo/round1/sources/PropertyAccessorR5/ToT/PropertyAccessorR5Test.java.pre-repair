package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r5.model.Property;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyAccessorR5}.
 *
 * <p>The class under test is a thin wrapper: every accessor method delegates to the wrapped
 * {@link Property}, except {@link PropertyAccessorR5#getValues()}, which additionally resolves
 * every child property through the accessor cache.</p>
 *
 * <p>Note on fixtures: neither {@link IAccessorCache} nor {@link IBaseAccessor} has any concrete
 * implementation or factory reachable from the public API, and the {@link Property} model class is
 * only usable through the getters exercised by the class under test. Therefore the collaborators
 * are created with Mockito and the interactions with them are verified explicitly.</p>
 */
public class PropertyAccessorR5Test {

    private static final String NAME = "Patient.name.family";
    private static final String TYPE_CODE = "Reference";
    private static final String DEFINITION = "The family name of a patient.";

    private IAccessorCache cache;
    private Property property;
    private PropertyAccessorR5 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.property = Mockito.mock(Property.class);
        this.accessor = new PropertyAccessorR5(this.cache, this.property);
    }

    // ------------------------------------------------------------------
    // Construction / published type contract
    // ------------------------------------------------------------------

    @Test
    public void testConstructorPublishesTheExpectedTypes() {
        assertNotNull(this.accessor);
        assertTrue("must implement IAccessor", this.accessor instanceof IAccessor);
        assertTrue("must extend Accessor", this.accessor instanceof Accessor);
        assertTrue("must implement IPropertyAccessor", this.accessor instanceof IPropertyAccessor);
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameReturnsNameOfWrappedProperty() {
        Mockito.when(this.property.getName()).thenReturn(NAME);

        assertThat(this.accessor.getName(), is(NAME));

        Mockito.verify(this.property).getName();
    }

    @Test
    public void testGetNamePropagatesNullWhenPropertyCarriesNoName() {
        Mockito.when(this.property.getName()).thenReturn(null);

        assertNull(this.accessor.getName());
    }

    // ------------------------------------------------------------------
    // getTypeCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetTypeCodeReturnsTypeCodeOfWrappedProperty() {
        Mockito.when(this.property.getTypeCode()).thenReturn(TYPE_CODE);

        assertThat(this.accessor.getTypeCode(), is(TYPE_CODE));

        Mockito.verify(this.property).getTypeCode();
    }

    @Test
    public void testGetTypeCodePropagatesNullWhenPropertyCarriesNoType() {
        Mockito.when(this.property.getTypeCode()).thenReturn(null);

        assertNull(this.accessor.getTypeCode());
    }

    // ------------------------------------------------------------------
    // getDefinition()
    // ------------------------------------------------------------------

    @Test
    public void testGetDefinitionReturnsDefinitionOfWrappedProperty() {
        Mockito.when(this.property.getDefinition()).thenReturn(DEFINITION);

        assertThat(this.accessor.getDefinition(), is(DEFINITION));

        Mockito.verify(this.property).getDefinition();
    }

    @Test
    public void testGetDefinitionPropagatesNullWhenPropertyIsUndocumented() {
        Mockito.when(this.property.getDefinition()).thenReturn(null);

        assertNull(this.accessor.getDefinition());
    }

    // ------------------------------------------------------------------
    // getMinCardinality() / getMaxCardinality()
    // ------------------------------------------------------------------

    @Test
    public void testGetMinCardinalityReturnsOptionalLowerBound() {
        Mockito.when(this.property.getMinCardinality()).thenReturn(0);

        assertThat(this.accessor.getMinCardinality(), is(0));

        Mockito.verify(this.property).getMinCardinality();
    }

    @Test
    public void testGetMinCardinalityReturnsMandatoryLowerBound() {
        Mockito.when(this.property.getMinCardinality()).thenReturn(1);

        assertThat(this.accessor.getMinCardinality(), is(1));
    }

    @Test
    public void testGetMaxCardinalityReturnsUpperBound() {
        Mockito.when(this.property.getMaxCardinality()).thenReturn(1);

        assertThat(this.accessor.getMaxCardinality(), is(1));

        Mockito.verify(this.property).getMaxCardinality();
    }

    @Test
    public void testGetMaxCardinalitySupportsWideRanges() {
        Mockito.when(this.property.getMaxCardinality()).thenReturn(42);

        assertThat(this.accessor.getMaxCardinality(), is(42));
    }

    // ------------------------------------------------------------------
    // getValues()
    // ------------------------------------------------------------------

    @Test
    public void testGetValuesIsEmptyAndTouchesNoCacheWhenPropertyHasNoValues() {
        Mockito.when(this.property.getValues()).thenReturn(Collections.<Property>emptyList());

        final ImmutableList<IBaseAccessor> values = this.accessor.getValues();

        assertThat(values, is(notNullValue()));
        assertThat(values, is(empty()));
        assertTrue("contract demands an ImmutableList", values instanceof ImmutableList);

        Mockito.verify(this.property).getValues();
        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IBaseAccessor.class));
    }

    @Test
    public void testGetValuesResolvesEveryChildPropertyThroughTheCacheInOrder() {
        final Property childOne = Mockito.mock(Property.class);
        final Property childTwo = Mockito.mock(Property.class);
        final IBaseAccessor resolvedOne = Mockito.mock(IBaseAccessor.class);
        final IBaseAccessor resolvedTwo = Mockito.mock(IBaseAccessor.class);

        Mockito.when(this.property.getValues()).thenReturn(Arrays.asList(childOne, childTwo));
        Mockito.when(this.cache.getAccessor(childOne, IBaseAccessor.class)).thenReturn(resolvedOne);
        Mockito.when(this.cache.getAccessor(childTwo, IBaseAccessor.class)).thenReturn(resolvedTwo);

        final ImmutableList<IBaseAccessor> values = this.accessor.getValues();

        assertThat(values, contains(resolvedOne, resolvedTwo));
        assertEquals(2, values.size());
        assertTrue("contract demands an ImmutableList", values instanceof ImmutableList);

        Mockito.verify(this.cache).getAccessor(childOne, IBaseAccessor.class);
        Mockito.verify(this.cache).getAccessor(childTwo, IBaseAccessor.class);
        Mockito.verify(this.cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IBaseAccessor.class));
    }

    @Test
    public void testGetValuesResolvesASingleChildProperty() {
        final Property onlyChild = Mockito.mock(Property.class);
        final IBaseAccessor resolved = Mockito.mock(IBaseAccessor.class);

        Mockito.when(this.property.getValues()).thenReturn(Collections.singletonList(onlyChild));
        Mockito.when(this.cache.getAccessor(onlyChild, IBaseAccessor.class)).thenReturn(resolved);

        final ImmutableList<IBaseAccessor> values = this.accessor.getValues();

        assertThat(values, contains(resolved));
    }

    @Test
    public void testGetValuesFailsWhenWrappedPropertyReportsNoValueList() {
        Mockito.when(this.property.getValues()).thenReturn(null);

        try {
            this.accessor.getValues();
            fail("Expected a NullPointerException because the wrapped Property returned no value list.");
        } catch (final NullPointerException expected) {
            // documented behaviour: the stream pipeline dereferences the returned list
        }
    }

    // ------------------------------------------------------------------
    // hasValues()
    // ------------------------------------------------------------------

    @Test
    public void testHasValuesIsTrueWhenPropertyHasValues() {
        Mockito.when(this.property.hasValues()).thenReturn(true);

        assertTrue(this.accessor.hasValues());

        Mockito.verify(this.property).hasValues();
    }

    @Test
    public void testHasValuesIsFalseWhenPropertyHasNoValues() {
        Mockito.when(this.property.hasValues()).thenReturn(false);

        assertFalse(this.accessor.hasValues());
    }

    // ------------------------------------------------------------------
    // isList()
    // ------------------------------------------------------------------

    @Test
    public void testIsListIsTrueForRepeatingProperty() {
        Mockito.when(this.property.isList()).thenReturn(true);

        assertTrue(this.accessor.isList());

        Mockito.verify(this.property).isList();
    }

    @Test
    public void testIsListIsFalseForSingleValuedProperty() {
        Mockito.when(this.property.isList()).thenReturn(false);

        assertFalse(this.accessor.isList());
    }

    // ------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------

    @Test
    public void testToStringRendersExactlyWhatTheWrappedPropertyRenders() {
        assertThat(this.accessor.toString(), is(this.property.toString()));
        assertNotNull(this.accessor.toString());
    }

    // ------------------------------------------------------------------
    // Error scenario: accessor built without a wrapped Property
    // ------------------------------------------------------------------

    @Test
    public void testEveryDelegatingMemberFailsWhenNoPropertyWasProvided() {
        final PropertyAccessorR5 empty = new PropertyAccessorR5(this.cache, null);

        assertFailsWithNullPointerException("getName", () -> empty.getName());
        assertFailsWithNullPointerException("getTypeCode", () -> empty.getTypeCode());
        assertFailsWithNullPointerException("getDefinition", () -> empty.getDefinition());
        assertFailsWithNullPointerException("getMinCardinality", () -> empty.getMinCardinality());
        assertFailsWithNullPointerException("getMaxCardinality", () -> empty.getMaxCardinality());
        assertFailsWithNullPointerException("getValues", () -> empty.getValues());
        assertFailsWithNullPointerException("hasValues", () -> empty.hasValues());
        assertFailsWithNullPointerException("isList", () -> empty.isList());
        assertFailsWithNullPointerException("toString", () -> empty.toString());
    }

    // ------------------------------------------------------------------
    // Value semantics contributed by @EqualsAndHashCode(callSuper = true)
    // ------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeAreReflexiveAndStable() {
        assertEquals(this.accessor, this.accessor);
        assertEquals(this.accessor, this.accessor);
        assertEquals(this.accessor.hashCode(), this.accessor.hashCode());
    }

    // ------------------------------------------------------------------
    // Helper
    // ------------------------------------------------------------------

    private static void assertFailsWithNullPointerException(final String member,
                                                           final Runnable operation) {
        try {
            operation.run();
            fail("Expected a NullPointerException while calling " + member + "() "
                    + "on an accessor without a wrapped Property.");
        } catch (final NullPointerException expected) {
            // expected
        }
    }
}
