package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Property;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link PropertyAccessorR4}.
 *
 * <p>Strategy:
 * <ul>
 *   <li>The collaborators of this library ({@link IAccessorCache}, {@link IBaseAccessor}) are provided by
 *       small test local fakes that simply implement the interfaces - they are never mocked.</li>
 *   <li>The wrapped third party model object {@link Property} is stubbed, so every test can pin down exactly
 *       what the FHIR element reports.</li>
 * </ul>
 */
public class PropertyAccessorR4Test {

    private static final String PROPERTY_NAME = "Observation.value[x]";
    private static final String TYPE_CODE = "code";
    private static final String DEFINITION = "The value of the observation.";
    private static final String PROPERTY_REPRESENTATION = "Property{name=" + PROPERTY_NAME + "}";

    private FakeAccessorCache cache;
    private Property property;
    private PropertyAccessorR4 accessor;

    @Before
    public void setUp() {
        cache = new FakeAccessorCache();
        property = Mockito.mock(Property.class);
        accessor = new PropertyAccessorR4(cache, property);
    }

    // ==================================================================================
    // Constructor
    // ==================================================================================

    @Test
    public void constructorShouldKeepTheWrappedPropertyAndTheGivenCache() {
        // the property is used by every delegating method ...
        Mockito.when(property.getName()).thenReturn(PROPERTY_NAME);
        assertEquals(PROPERTY_NAME, accessor.getName());

        // ... and the cache handed to the constructor is the one used to resolve child accessors
        Property child = Mockito.mock(Property.class);
        IBaseAccessor childAccessor = new FakeBaseAccessor();
        cache.register(child, childAccessor);
        Mockito.doReturn(Collections.singletonList(child)).when(property).getValues();

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertEquals(1, values.size());
        assertSame(childAccessor, values.get(0));
    }

    // ==================================================================================
    // Basic (happy path) tests - one per public method
    // ==================================================================================

    @Test
    public void getNameShouldReturnTheNameOfTheWrappedProperty() {
        Mockito.when(property.getName()).thenReturn(PROPERTY_NAME);

        assertThat(accessor.getName(), Matchers.is(PROPERTY_NAME));

        Mockito.verify(property).getName();
    }

    @Test
    public void getTypeCodeShouldReturnTheTypeCodeOfTheWrappedProperty() {
        Mockito.when(property.getTypeCode()).thenReturn(TYPE_CODE);

        assertThat(accessor.getTypeCode(), Matchers.is(TYPE_CODE));

        Mockito.verify(property).getTypeCode();
    }

    @Test
    public void getDefinitionShouldReturnTheDefinitionOfTheWrappedProperty() {
        Mockito.when(property.getDefinition()).thenReturn(DEFINITION);

        assertThat(accessor.getDefinition(), Matchers.is(DEFINITION));

        Mockito.verify(property).getDefinition();
    }

    @Test
    public void getMinCardinalityShouldReturnTheMinimumCardinalityOfTheWrappedProperty() {
        Mockito.when(property.getMinCardinality()).thenReturn(1);

        assertEquals(1, accessor.getMinCardinality());

        Mockito.verify(property).getMinCardinality();
    }

    @Test
    public void getMaxCardinalityShouldReturnTheMaximumCardinalityOfTheWrappedProperty() {
        Mockito.when(property.getMaxCardinality()).thenReturn(1);

        assertEquals(1, accessor.getMaxCardinality());

        Mockito.verify(property).getMaxCardinality();
    }

    @Test
    public void getValuesShouldMapEveryModelValueToItsAccessor() {
        Property first = Mockito.mock(Property.class);
        Property second = Mockito.mock(Property.class);
        IBaseAccessor firstAccessor = new FakeBaseAccessor();
        IBaseAccessor secondAccessor = new FakeBaseAccessor();
        cache.register(first, firstAccessor).register(second, secondAccessor);
        Mockito.doReturn(Arrays.asList(first, second)).when(property).getValues();

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertThat(values, Matchers.hasSize(2));
        assertThat(values, Matchers.contains(firstAccessor, secondAccessor));
        assertEquals(Arrays.asList(first, second), cache.getRequestedObjects());
        // the typed overload must be used, the plain one must not
        assertEquals(0, cache.getUntypedRequestCount());
    }

    @Test
    public void hasValuesShouldReflectTheWrappedProperty() {
        Mockito.when(property.hasValues()).thenReturn(true);

        assertTrue(accessor.hasValues());

        Mockito.verify(property).hasValues();
    }

    @Test
    public void isListShouldReflectTheWrappedProperty() {
        Mockito.when(property.isList()).thenReturn(false);

        assertFalse(accessor.isList());

        Mockito.verify(property).isList();
    }

    @Test
    public void toStringShouldReturnTheRepresentationOfTheWrappedProperty() {
        Mockito.when(property.toString()).thenReturn(PROPERTY_REPRESENTATION);

        assertEquals(PROPERTY_REPRESENTATION, accessor.toString());
    }

    // ==================================================================================
    // Edge cases
    // ==================================================================================

    @Test
    public void optionalStringsShouldBeNullWhenTheWrappedPropertyDoesNotDefineThem() {
        assertNull(accessor.getName());
        assertNull(accessor.getTypeCode());
        assertNull(accessor.getDefinition());
    }

    @Test
    public void getMinCardinalityShouldSupportTheLowerBound() {
        Mockito.when(property.getMinCardinality()).thenReturn(0);

        assertEquals(0, accessor.getMinCardinality());
    }

    @Test
    public void getMaxCardinalityShouldSupportAnUnboundedMaximum() {
        Mockito.when(property.getMaxCardinality()).thenReturn(Integer.MAX_VALUE);

        assertEquals(Integer.MAX_VALUE, accessor.getMaxCardinality());
    }

    @Test
    public void getValuesShouldReturnAnEmptyListWhenThePropertyHasNoValues() {
        Mockito.doReturn(Collections.emptyList()).when(property).getValues();

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertTrue(values.isEmpty());
        assertEquals(0, cache.getRequestCount());
    }

    @Test
    public void getValuesShouldKeepOrderAndDuplicates() {
        Property value = Mockito.mock(Property.class);
        IBaseAccessor valueAccessor = new FakeBaseAccessor();
        cache.register(value, valueAccessor);
        Mockito.doReturn(Arrays.asList(value, value, value)).when(property).getValues();

        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertThat(values, Matchers.contains(valueAccessor, valueAccessor, valueAccessor));
        assertEquals(3, cache.getRequestCount());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void getValuesShouldReturnAnImmutableList() {
        Mockito.doReturn(Collections.emptyList()).when(property).getValues();

        accessor.getValues().add(new FakeBaseAccessor());
    }

    @Test
    public void getValuesShouldReturnADifferentListInstanceOnEveryCall() {
        Mockito.doReturn(Collections.emptyList()).when(property).getValues();

        assertNotSame(accessor.getValues(), accessor.getValues());
    }

    @Test
    public void hasValuesShouldBeFalseWhenThePropertyCarriesNoValues() {
        Mockito.when(property.hasValues()).thenReturn(false);
        Mockito.doReturn(Collections.emptyList()).when(property).getValues();

        assertFalse(accessor.hasValues());
        assertTrue(accessor.getValues().isEmpty());
    }

    @Test
    public void isListShouldBeTrueForRepeatedProperties() {
        Mockito.when(property.isList()).thenReturn(true);

        assertTrue(accessor.isList());
    }

    @Test
    public void toStringShouldPropagateAMissingRepresentation() {
        Mockito.when(property.toString()).thenReturn(null);

        assertNull(accessor.toString());
    }

    // ==================================================================================
    // Error scenarios
    // ==================================================================================

    @Test
    public void everyDelegatingMethodShouldThrowANullPointerExceptionForANullProperty() {
        PropertyAccessorR4 broken = new PropertyAccessorR4(cache, null);

        assertTrue(expectThrows(broken::getName) instanceof NullPointerException);
        assertTrue(expectThrows(broken::getTypeCode) instanceof NullPointerException);
        assertTrue(expectThrows(broken::getDefinition) instanceof NullPointerException);
        assertTrue(expectThrows(broken::getMinCardinality) instanceof NullPointerException);
        assertTrue(expectThrows(broken::getMaxCardinality) instanceof NullPointerException);
        assertTrue(expectThrows(broken::getValues) instanceof NullPointerException);
        assertTrue(expectThrows(broken::hasValues) instanceof NullPointerException);
        assertTrue(expectThrows(broken::isList) instanceof NullPointerException);
        assertTrue(expectThrows(broken::toString) instanceof NullPointerException);
    }

    // ==================================================================================
    // Generated value based contract (@EqualsAndHashCode(callSuper = true))
    // ==================================================================================

    @Test
    public void equalsShouldBeReflexiveAndHashCodeShouldBeStable() {
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void equalsShouldRejectNullAndForeignObjects() {
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
    }

    // ==================================================================================
    // Helpers
    // ==================================================================================

    /**
     * Runs the given operation and returns whatever it threw, or fails the test when nothing was thrown.
     */
    private static Throwable expectThrows(Runnable operation) {
        try {
            operation.run();
        } catch (Throwable thrown) {
            return thrown;
        }
        fail("Expected the operation to throw, but it completed normally.");
        return null;
    }

    /**
     * Minimal {@link IAccessorCache} that hands out pre-registered accessors and records every lookup.
     */
    private static final class FakeAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> accessors = new HashMap<>();
        private final List<Object> typedRequests = new ArrayList<>();
        private final List<Object> untypedRequests = new ArrayList<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            untypedRequests.add(modelObject);
            return accessors.get(modelObject);
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            typedRequests.add(modelObject);
            return accessorType.cast(accessors.get(modelObject));
        }

        FakeAccessorCache register(Object modelObject, IAccessor accessor) {
            accessors.put(modelObject, accessor);
            return this;
        }

        List<Object> getRequestedObjects() {
            return Collections.unmodifiableList(typedRequests);
        }

        int getRequestCount() {
            return typedRequests.size() + untypedRequests.size();
        }

        int getUntypedRequestCount() {
            return untypedRequests.size();
        }
    }

    /**
     * Minimal {@link IBaseAccessor}; the accessor under test only ever passes instances around.
     */
    private static final class FakeBaseAccessor implements IBaseAccessor {

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }
}
