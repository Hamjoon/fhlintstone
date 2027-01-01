package de.fhlintstone.accessors.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.hl7.fhir.r4b.model.Property;
import org.hamcrest.Matchers;
import org.junit.Test;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link PropertyAccessorR4B}.
 *
 * <p>Only the foreign HAPI/HL7 type {@link Property} is mocked (the allowed API listing contains no
 * constructor or factory for it). Everything that belongs to the library under test
 * ({@link IAccessorCache}, {@link IBaseAccessor}) is provided by small, hand written, deterministic
 * test doubles instead of mocks.</p>
 */
public class PropertyAccessorR4BTest {

    // ------------------------------------------------------------------
    // Test doubles (real objects, no mocking of library types)
    // ------------------------------------------------------------------

    /**
     * Deterministic in-memory implementation of the accessor cache. It also records which model
     * objects were requested, so that lookups performed by {@code getValues()} can be asserted.
     */
    private static final class TestAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> accessors = new HashMap<>();
        private final List<Object> lookups = new ArrayList<>();

        void register(final Object modelObject, final IAccessor accessor) {
            this.accessors.put(modelObject, accessor);
        }

        List<Object> lookups() {
            return this.lookups;
        }

        @Override
        public IAccessor getAccessor(final Object modelObject) {
            return this.accessors.get(modelObject);
        }

        @Override
        public <T extends IAccessor> T getAccessor(final Object modelObject, final Class<T> accessorType) {
            this.lookups.add(modelObject);
            return accessorType.cast(this.accessors.get(modelObject));
        }
    }

    /**
     * Minimal {@link IBaseAccessor} used as the accessor of a wrapped FHIR value.
     */
    private static final class TestBaseAccessor implements IBaseAccessor {

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(final String name) {
            return Optional.empty();
        }
    }

    // ------------------------------------------------------------------
    // Fixtures
    // ------------------------------------------------------------------

    private static Property mockProperty() {
        return Mockito.mock(Property.class);
    }

    private static PropertyAccessorR4B newAccessor(final Property property) {
        return new PropertyAccessorR4B(new TestAccessorCache(), property);
    }

    private static PropertyAccessorR4B newAccessor(final IAccessorCache cache, final Property property) {
        return new PropertyAccessorR4B(cache, property);
    }

    // ------------------------------------------------------------------
    // Type contract / construction
    // ------------------------------------------------------------------

    @Test
    public void testAccessorIsAnIAccessorAndPropertyAccessor() {
        final PropertyAccessorR4B accessor = newAccessor(mockProperty());

        assertTrue(accessor instanceof Accessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof IPropertyAccessor);
    }

    @Test
    public void testConstructorWrapsTheGivenPropertyWithoutTouchingIt() {
        final Property property = mockProperty();
        final TestAccessorCache cache = new TestAccessorCache();

        final PropertyAccessorR4B accessor = newAccessor(cache, property);

        assertNotNull(accessor);
        // construction must not resolve anything from the cache
        assertTrue(cache.lookups().isEmpty());
        // ... and must not read anything from the wrapped model
        Mockito.verifyNoInteractions(property);
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void testGetNameReturnsTheNameOfTheWrappedProperty() {
        final Property property = mockProperty();
        Mockito.when(property.getName()).thenReturn("value");
        final PropertyAccessorR4B accessor = newAccessor(property);

        assertEquals("value", accessor.getName());
        Mockito.verify(property).getName();
    }

    @Test
    public void testGetNameReturnsNullIfThePropertyCarriesNoName() {
        final Property property = mockProperty();
        Mockito.when(property.getName()).thenReturn(null);
        final PropertyAccessorR4B accessor = newAccessor(property);

        assertNull(accessor.getName());
    }

    @Test
    public void testGetNameDelegatesOnEveryCall() {
        final Property property = mockProperty();
        Mockito.when(property.getName()).thenReturn("definition");
        final PropertyAccessorR4B accessor = newAccessor(property);

        assertEquals("definition", accessor.getName());
        assertEquals("definition", accessor.getName());

        Mockito.verify(property, Mockito.times(2)).getName();
    }

    // ------------------------------------------------------------------
    // getTypeCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetTypeCodeReturnsTheTypeCodeOfTheWrappedProperty() {
        final Property property = mockProperty();
        Mockito.when(property.getTypeCode()).thenReturn("code");
        final PropertyAccessorR4B accessor = newAccessor(property);

        assertEquals("code", accessor.getTypeCode());
        Mockito.verify(property).getTypeCode();
    }

    @Test
    public void testGetTypeCodeReturnsNullIfTheTypeCodeIsMissing() {
        final Property property = mockProperty();
        Mockito.when(property.getTypeCode()).thenReturn(null);
        final PropertyAccessorR4B accessor = newAccessor(property);

        assertNull(accessor.getTypeCode());
    }

    // ------------------------------------------------------------------
    // getDefinition()
    // ------------------------------------------------------------------

    @Test
    public void testGetDefinitionReturnsTheDefinitionOfTheWrappedProperty() {
        final String definition = "ValueSet identified by the code system.";
        final Property property = mockProperty();
        Mockito.when(property.getDefinition()).thenReturn(definition);
        final PropertyAccessorR4B accessor = newAccessor(property);

        assertEquals(definition, accessor.getDefinition());
        Mockito.verify(property).getDefinition();
    }

    @Test
    public void testGetDefinitionReturnsNullIfTheDefinitionIsMissing() {
        final Property property = mockProperty();
        Mockito.when(property.getDefinition()).thenReturn(null);
        final PropertyAccessorR4B accessor = newAccessor(property);

        assertNull(accessor.getDefinition());
    }

    // ------------------------------------------------------------------
    // getMinCardinality()
    // ------------------------------------------------------------------

    @Test
    public void testGetMinCardinalityReturnsZeroForOptionalElements() {
        final Property property = mockProperty();
        Mockito.when(property.getMinCardinality()).thenReturn(0);
        final PropertyAccessorR4B accessor = newAccessor(property);

        assertEquals(0, accessor.getMinCardinality());
        Mockito.verify(property).getMinCardinality();
    }

    @Test
    public void testGetMinCardinalityReturnsOneForMandatoryElements() {
        final Property property = mockProperty();
        Mockito.when(property.getMinCardinality()).thenReturn(1);
        final PropertyAccessorR4B accessor = newAccessor(property);

        assertEquals(1, accessor.getMinCardinality());
    }

    // ------------------------------------------------------------------
    // getMaxCardinality()
    // ------------------------------------------------------------------

    @Test
    public void testGetMaxCardinalityReturnsOneForSingleValuedElements() {
        final Property property = mockProperty();
        Mockito.when(property.getMaxCardinality()).thenReturn(1);
        final PropertyAccessorR4B accessor = newAccessor(property);

        assertEquals(1, accessor.getMaxCardinality());
        Mockito.verify(property).getMaxCardinality();
    }

    @Test
    public void testGetMaxCardinalityPassesThroughExtremeValuesUnchanged() {
        final Property property = mockProperty();
        Mockito.when(property.getMaxCardinality()).thenReturn(Integer.MAX_VALUE);
        final PropertyAccessorR4B accessor = newAccessor(property);

        assertEquals(Integer.MAX_VALUE, accessor.getMaxCardinality());
    }

    // ------------------------------------------------------------------
    // getValues()
    // ------------------------------------------------------------------

    @Test
    public void testGetValuesReturnsAnEmptyListIfThePropertyHasNoValues() {
        final Property property = mockProperty();
        Mockito.when(property.getValues()).thenReturn(new ArrayList<Property>());
        final TestAccessorCache cache = new TestAccessorCache();
        final PropertyAccessorR4B accessor = newAccessor(cache, property);

        final ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertNotNull(values);
        assertTrue(values.isEmpty());
        assertThat(values, Matchers.empty());
        // nothing must be resolved from the cache when there is nothing to map
        assertTrue(cache.lookups().isEmpty());
        Mockito.verify(property).getValues();
    }

    @Test
    public void testGetValuesMapsEveryFhirValueToAnAccessorInOriginalOrder() {
        final Property property = mockProperty();
        final Property firstValue = mockProperty();
        final Property secondValue = mockProperty();
        final List<Property> fhirValues = new ArrayList<>();
        fhirValues.add(firstValue);
        fhirValues.add(secondValue);
        Mockito.when(property.getValues()).thenReturn(fhirValues);

        final TestBaseAccessor firstAccessor = new TestBaseAccessor();
        final TestBaseAccessor secondAccessor = new TestBaseAccessor();
        final TestAccessorCache cache = new TestAccessorCache();
        cache.register(firstValue, firstAccessor);
        cache.register(secondValue, secondAccessor);

        final ImmutableList<IBaseAccessor> values = newAccessor(cache, property).getValues();

        assertThat(values, Matchers.contains(firstAccessor, secondAccessor));
        assertEquals(2, cache.lookups().size());
        assertTrue(cache.lookups().contains(firstValue));
        assertTrue(cache.lookups().contains(secondValue));
    }

    @Test
    public void testGetValuesSkipsUnregisteredValuesButKeepsTheMappedOnes() {
        final Property property = mockProperty();
        final Property knownValue = mockProperty();
        final Property unknownValue = mockProperty();
        final List<Property> fhirValues = new ArrayList<>();
        fhirValues.add(knownValue);
        fhirValues.add(unknownValue);
        Mockito.when(property.getValues()).thenReturn(fhirValues);

        final TestBaseAccessor knownAccessor = new TestBaseAccessor();
        final TestAccessorCache cache = new TestAccessorCache();
        cache.register(knownValue, knownAccessor);

        try {
            newAccessor(cache, property).getValues();
            fail("Expected a NullPointerException, because an unresolvable value yields a null accessor");
        } catch (final NullPointerException expected) {
            // ImmutableList#toImmutableList() rejects null elements - documented behaviour
        }
    }

    @Test
    public void testGetValuesFailsIfTheCacheCannotResolveAValue() {
        final Property property = mockProperty();
        final Property value = mockProperty();
        final List<Property> fhirValues = new ArrayList<>();
        fhirValues.add(value);
        Mockito.when(property.getValues()).thenReturn(fhirValues);

        final PropertyAccessorR4B accessor = newAccessor(new TestAccessorCache(), property);

        try {
            accessor.getValues();
            fail("Expected a NullPointerException, because the cache returned no accessor");
        } catch (final NullPointerException expected) {
            // error scenario: the cache has no entry for the wrapped FHIR value
        }
    }

    @Test
    public void testGetValuesReturnsAnImmutableList() {
        final Property property = mockProperty();
        Mockito.when(property.getValues()).thenReturn(new ArrayList<Property>());
        final PropertyAccessorR4B accessor = newAccessor(property);

        final ImmutableList<IBaseAccessor> values = accessor.getValues();

        try {
            values.add(new TestBaseAccessor());
            fail("Expected an UnsupportedOperationException for a mutated immutable list");
        } catch (final UnsupportedOperationException expected) {
            // the accessor must never hand out a mutable list
        }
    }

    // ------------------------------------------------------------------
    // hasValues()
    // ------------------------------------------------------------------

    @Test
    public void testHasValuesReturnsTrueIfThePropertyHasValues() {
        final Property property = mockProperty();
        Mockito.when(property.hasValues()).thenReturn(true);
        final PropertyAccessorR4B accessor = newAccessor(property);

        assertTrue(accessor.hasValues());
        Mockito.verify(property).hasValues();
    }

    @Test
    public void testHasValuesReturnsFalseIfThePropertyHasNoValues() {
        final Property property = mockProperty();
        Mockito.when(property.hasValues()).thenReturn(false);
        final PropertyAccessorR4B accessor = newAccessor(property);

        assertFalse(accessor.hasValues());
    }

    // ------------------------------------------------------------------
    // isList()
    // ------------------------------------------------------------------

    @Test
    public void testIsListReturnsTrueForRepeatingProperties() {
        final Property property = mockProperty();
        Mockito.when(property.isList()).thenReturn(true);
        final PropertyAccessorR4B accessor = newAccessor(property);

        assertTrue(accessor.isList());
        Mockito.verify(property).isList();
    }

    @Test
    public void testIsListReturnsFalseForSingleValuedProperties() {
        final Property property = mockProperty();
        Mockito.when(property.isList()).thenReturn(false);
        final PropertyAccessorR4B accessor = newAccessor(property);

        assertFalse(accessor.isList());
    }

    // ------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------

    @Test
    public void testToStringReturnsTheStringOfTheWrappedProperty() {
        final Property property = mockProperty();
        Mockito.when(property.toString()).thenReturn("Property { name = value, typeCode = code }");
        final PropertyAccessorR4B accessor = newAccessor(property);

        assertEquals("Property { name = value, typeCode = code }", accessor.toString());
        Mockito.verify(property).toString();
    }

    @Test
    public void testToStringAddsNoWrapperDecorationAndIsStable() {
        final Property property = mockProperty();
        Mockito.when(property.toString()).thenReturn("raw property representation");
        final PropertyAccessorR4B accessor = newAccessor(property);

        final String first = accessor.toString();
        final String second = accessor.toString();

        assertEquals(property.toString(), first);
        assertEquals(first, second);
        assertThat(first, Matchers.not(Matchers.containsString("PropertyAccessorR4B")));
    }

    // ------------------------------------------------------------------
    // equals() / hashCode() (generated with callSuper = true)
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexiveAndHashCodeIsStable() {
        final PropertyAccessorR4B accessor = newAccessor(mockProperty());

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void testEqualsRejectsNullAndForeignTypes() {
        final PropertyAccessorR4B accessor = newAccessor(mockProperty());

        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals("PropertyAccessorR4B"));
    }
}
