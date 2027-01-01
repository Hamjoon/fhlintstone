/*
 * Unit tests for {@link PropertyAccessorR4B}.
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Property;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link PropertyAccessorR4B}.
 */
public class PropertyAccessorR4BTest {

    private static final String NAME = "useContext";
    private static final String DEFINITION = "Where the activity took place";

    private TestAccessorCache cache;
    private Property property;
    private PropertyAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = new TestAccessorCache();
        property = new Property();
        property.setName(NAME);
        property.setDefinition(DEFINITION);
        accessor = new PropertyAccessorR4B(cache, property);
    }

    // ------------------------------------------------------------------
    // Construction
    // ------------------------------------------------------------------

    @Test
    public void testConstructorShouldCreateWorkingAccessor() {
        assertNotNull(accessor);
        assertThat(accessor, instanceOf(PropertyAccessorR4B.class));
        assertThat(accessor, instanceOf(Accessor.class));
        assertThat(accessor, instanceOf(IPropertyAccessor.class));

        IPropertyAccessor asInterface = accessor;
        assertEquals(NAME, asInterface.getName());
    }

    // ------------------------------------------------------------------
    // Delegating getters
    // ------------------------------------------------------------------

    @Test
    public void testGetNameShouldReturnNameOfWrappedProperty() {
        assertEquals(NAME, accessor.getName());
        assertEquals(property.getName(), accessor.getName());
    }

    @Test
    public void testGetNameShouldReturnNullForPropertyWithoutName() {
        Property bareProperty = new Property();
        PropertyAccessorR4B bareAccessor = new PropertyAccessorR4B(cache, bareProperty);

        assertNull(bareAccessor.getName());
        assertEquals(bareProperty.getName(), bareAccessor.getName());
    }

    @Test
    public void testGetTypeCodeShouldDelegateToWrappedProperty() {
        assertEquals(property.getTypeCode(), accessor.getTypeCode());
    }

    @Test
    public void testGetTypeCodeShouldBeStableForRepeatedCalls() {
        assertEquals(accessor.getTypeCode(), accessor.getTypeCode());
    }

    @Test
    public void testGetDefinitionShouldReturnDefinitionOfWrappedProperty() {
        assertEquals(DEFINITION, accessor.getDefinition());
        assertEquals(property.getDefinition(), accessor.getDefinition());
    }

    @Test
    public void testGetDefinitionShouldReturnNullForPropertyWithoutDefinition() {
        Property bareProperty = new Property();
        PropertyAccessorR4B bareAccessor = new PropertyAccessorR4B(cache, bareProperty);

        assertNull(bareAccessor.getDefinition());
        assertEquals(bareProperty.getDefinition(), bareAccessor.getDefinition());
    }

    @Test
    public void testGetMinCardinalityShouldDelegateToWrappedProperty() {
        assertEquals(property.getMinCardinality(), accessor.getMinCardinality());
        assertEquals(0, accessor.getMinCardinality());
    }

    @Test
    public void testGetMaxCardinalityShouldDelegateToWrappedProperty() {
        assertEquals(property.getMaxCardinality(), accessor.getMaxCardinality());
        assertTrue(accessor.getMaxCardinality() >= 1);
    }

    @Test
    public void testHasValuesShouldDelegateToWrappedProperty() {
        assertEquals(property.hasValues(), accessor.hasValues());
        assertFalse(accessor.hasValues());
    }

    @Test
    public void testIsListShouldDelegateToWrappedProperty() {
        assertEquals(property.isList(), accessor.isList());
    }

    @Test
    public void testToStringShouldDelegateToWrappedProperty() {
        String expected = property.toString();
        assertEquals(expected, accessor.toString());
        assertNotNull(accessor.toString());
    }

    // ------------------------------------------------------------------
    // Values / cache interaction
    // ------------------------------------------------------------------

    @Test
    public void testGetValuesShouldReturnEmptyListForPropertyWithoutValues() {
        Property bareProperty = new Property();
        PropertyAccessorR4B bareAccessor = new PropertyAccessorR4B(cache, bareProperty);

        ImmutableList<IBaseAccessor> values = bareAccessor.getValues();

        assertNotNull(values);
        assertTrue(values.isEmpty());
        assertEquals(0, values.size());
        assertEquals(bareProperty.getValues().size(), values.size());
    }

    @Test
    public void testGetValuesShouldNotAskCacheWhenPropertyHasNoValues() {
        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertTrue(values.isEmpty());
        assertEquals(0, cache.totalRequests());
        assertEquals(0, cache.typedRequests().size());
    }

    @Test
    public void testGetValuesShouldReturnImmutableList() {
        ImmutableList<IBaseAccessor> values = accessor.getValues();

        assertTrue(values instanceof ImmutableList);
        try {
            values.add(null);
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected: the returned list is immutable
        }
    }

    @Test
    public void testGetValuesShouldReturnConsistentResultOnRepeatedCalls() {
        ImmutableList<IBaseAccessor> first = accessor.getValues();
        ImmutableList<IBaseAccessor> second = accessor.getValues();

        assertEquals(first, second);
        assertEquals(first.size(), second.size());
    }

    // ------------------------------------------------------------------
    // Live view on the wrapped model
    // ------------------------------------------------------------------

    @Test
    public void testAccessorShouldReflectChangesAppliedToWrappedProperty() {
        property.setName("changed");
        property.setDefinition("changed definition");

        assertEquals("changed", accessor.getName());
        assertEquals("changed definition", accessor.getDefinition());
    }

    @Test
    public void testTwoAccessorsForSamePropertyShouldReturnSameResults() {
        PropertyAccessorR4B other = new PropertyAccessorR4B(cache, property);

        assertEquals(accessor.getName(), other.getName());
        assertEquals(accessor.getTypeCode(), other.getTypeCode());
        assertEquals(accessor.getDefinition(), other.getDefinition());
        assertEquals(accessor.getMinCardinality(), other.getMinCardinality());
        assertEquals(accessor.getMaxCardinality(), other.getMaxCardinality());
        assertEquals(accessor.hasValues(), other.hasValues());
        assertEquals(accessor.isList(), other.isList());
        assertEquals(accessor.getValues(), other.getValues());
        assertEquals(accessor.toString(), other.toString());
    }

    // ------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualsShouldBeReflexive() {
        assertEquals(accessor, accessor);
    }

    @Test
    public void testHashCodeShouldBeStable() {
        int first = accessor.hashCode();
        int second = accessor.hashCode();

        assertEquals(first, second);
    }

    @Test
    public void testEqualsShouldReturnFalseForNullOrForeignObject() {
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals(NAME));
    }

    // ------------------------------------------------------------------
    // Edge cases: null wrapped Property
    // ------------------------------------------------------------------

    @Test
    public void testGetNameShouldThrowWhenPropertyIsNull() {
        final PropertyAccessorR4B nullPropertyAccessor = new PropertyAccessorR4B(cache, null);

        expectThrows(NullPointerException.class, nullPropertyAccessor::getName);
    }

    @Test
    public void testGetTypeCodeShouldThrowWhenPropertyIsNull() {
        final PropertyAccessorR4B nullPropertyAccessor = new PropertyAccessorR4B(cache, null);

        expectThrows(NullPointerException.class, nullPropertyAccessor::getTypeCode);
    }

    @Test
    public void testGetDefinitionShouldThrowWhenPropertyIsNull() {
        final PropertyAccessorR4B nullPropertyAccessor = new PropertyAccessorR4B(cache, null);

        expectThrows(NullPointerException.class, nullPropertyAccessor::getDefinition);
    }

    @Test
    public void testGetMinCardinalityShouldThrowWhenPropertyIsNull() {
        final PropertyAccessorR4B nullPropertyAccessor = new PropertyAccessorR4B(cache, null);

        expectThrows(NullPointerException.class, nullPropertyAccessor::getMinCardinality);
    }

    @Test
    public void testGetMaxCardinalityShouldThrowWhenPropertyIsNull() {
        final PropertyAccessorR4B nullPropertyAccessor = new PropertyAccessorR4B(cache, null);

        expectThrows(NullPointerException.class, nullPropertyAccessor::getMaxCardinality);
    }

    @Test
    public void testGetValuesShouldThrowWhenPropertyIsNull() {
        final PropertyAccessorR4B nullPropertyAccessor = new PropertyAccessorR4B(cache, null);

        expectThrows(NullPointerException.class, nullPropertyAccessor::getValues);
    }

    @Test
    public void testHasValuesShouldThrowWhenPropertyIsNull() {
        final PropertyAccessorR4B nullPropertyAccessor = new PropertyAccessorR4B(cache, null);

        expectThrows(NullPointerException.class, nullPropertyAccessor::hasValues);
    }

    @Test
    public void testIsListShouldThrowWhenPropertyIsNull() {
        final PropertyAccessorR4B nullPropertyAccessor = new PropertyAccessorR4B(cache, null);

        expectThrows(NullPointerException.class, nullPropertyAccessor::isList);
    }

    @Test
    public void testToStringShouldThrowWhenPropertyIsNull() {
        final PropertyAccessorR4B nullPropertyAccessor = new PropertyAccessorR4B(cache, null);

        expectThrows(NullPointerException.class, nullPropertyAccessor::toString);
    }

    // ------------------------------------------------------------------
    // Helpers / test doubles
    // ------------------------------------------------------------------

    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static void expectThrows(final Class<? extends Throwable> expected,
                                     final ThrowingRunnable runnable) {
        try {
            runnable.run();
        } catch (final Throwable actual) {
            assertTrue("Expected " + expected.getName() + " but got " + actual,
                    expected.isInstance(actual));
            return;
        }
        fail("Expected " + expected.getName() + " to be thrown, but nothing was thrown");
    }

    /**
     * Minimal, recording {@link IAccessorCache} used to verify that the accessor only asks the
     * cache for values that really exist on the wrapped {@link Property}.
     */
    private static final class TestAccessorCache implements IAccessorCache {

        private final List<Object> requests = new ArrayList<>();
        private final List<Class<? extends IAccessor>> requestedTypes = new ArrayList<>();

        @Override
        public IAccessor getAccessor(final Object modelObject) {
            requests.add(modelObject);
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(final Object modelObject, final Class<T> accessorType) {
            requests.add(modelObject);
            requestedTypes.add(accessorType);
            return null;
        }

        private int totalRequests() {
            return requests.size();
        }

        private List<Class<? extends IAccessor>> typedRequests() {
            return requestedTypes;
        }
    }
}
