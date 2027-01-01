package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r5.model.Property;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertyAccessorR5}.
 *
 * The tests cover:
 *  • basic happy‑path behaviour for every public method,
 *  • edge‑cases such as empty value lists, unlimited cardinality,
 *  • error‑propagation when the accessor cache throws,
 *  • defensive checks for a {@code null} wrapped {@link Property}.
 *
 * No external mocking of library classes is performed – the only mock is the
 * {@link Property} instance (which belongs to the FHIR library, not to the
 * accessor framework).  A tiny concrete {@link IAccessorCache} implementation
 * is provided so that the tests use real objects rather than Mockito stubs for
 * the cache.
 */
public class PropertyAccessorR5Test {

    /** Simple {@link IBaseAccessor} implementation used by the dummy cache. */
    private static class DummyBaseAccessor implements IBaseAccessor {
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** Minimal {@link IAccessorCache} that always returns a {@link DummyBaseAccessor}. */
    private static class DummyCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return new DummyBaseAccessor();
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // The cache is asked only for IBaseAccessor in the production code.
            return (T) new DummyBaseAccessor();
        }
    }

    private DummyCache cache;

    @Before
    public void setUp() {
        cache = new DummyCache();
    }

    /* ---------------------------------------------------------------------- */
    /*  BASIC FUNCTIONALITY TESTS                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetName() {
        Property mockProp = mock(Property.class);
        when(mockProp.getName()).thenReturn("patientName");

        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, mockProp);
        assertEquals("patientName", accessor.getName());
        verify(mockProp).getName();
    }

    @Test
    public void testGetTypeCode() {
        Property mockProp = mock(Property.class);
        when(mockProp.getTypeCode()).thenReturn("String");

        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, mockProp);
        assertEquals("String", accessor.getTypeCode());
    }

    @Test
    public void testGetDefinition() {
        Property mockProp = mock(Property.class);
        when(mockProp.getDefinition()).thenReturn("The name of the patient.");

        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, mockProp);
        assertEquals("The name of the patient.", accessor.getDefinition());
    }

    @Test
    public void testGetMinCardinality() {
        Property mockProp = mock(Property.class);
        when(mockProp.getMinCardinality()).thenReturn(1);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, mockProp);
        assertEquals(1, accessor.getMinCardinality());
    }

    @Test
    public void testGetMaxCardinality() {
        Property mockProp = mock(Property.class);
        // -1 is used by the FHIR model to denote “unbounded”
        when(mockProp.getMaxCardinality()).thenReturn(-1);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, mockProp);
        assertEquals(-1, accessor.getMaxCardinality());
    }

    @Test
    public void testHasValues_true() {
        Property mockProp = mock(Property.class);
        when(mockProp.hasValues()).thenReturn(true);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, mockProp);
        assertTrue(accessor.hasValues());
    }

    @Test
    public void testHasValues_false() {
        Property mockProp = mock(Property.class);
        when(mockProp.hasValues()).thenReturn(false);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, mockProp);
        assertFalse(accessor.hasValues());
    }

    @Test
    public void testIsList_true() {
        Property mockProp = mock(Property.class);
        when(mockProp.isList()).thenReturn(true);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, mockProp);
        assertTrue(accessor.isList());
    }

    @Test
    public void testIsList_false() {
        Property mockProp = mock(Property.class);
        when(mockProp.isList()).thenReturn(false);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, mockProp);
        assertFalse(accessor.isList());
    }

    @Test
    public void testToString_delegates() {
        Property mockProp = mock(Property.class);
        when(mockProp.toString()).thenReturn("Property[name=foo]");

        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, mockProp);
        assertEquals("Property[name=foo]", accessor.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  VALUE LIST HANDLING                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetValues_emptyList() {
        Property mockProp = mock(Property.class);
        when(mockProp.getValues()).thenReturn(Collections.emptyList());

        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, mockProp);
        ImmutableList<IBaseAccessor> result = accessor.getValues();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetValues_multipleValues() {
        // Create two distinct dummy model objects that the Property would wrap.
        Object val1 = new Object();
        Object val2 = new Object();

        Property mockProp = mock(Property.class);
        when(mockProp.getValues()).thenReturn(List.of(val1, val2));

        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, mockProp);
        ImmutableList<IBaseAccessor> result = accessor.getValues();

        assertThat(result, hasSize(2));
        // The dummy cache always returns a fresh DummyBaseAccessor, so we can only
        // check the type, not identity.
        for (IBaseAccessor a : result) {
            assertThat(a, instanceOf(DummyBaseAccessor.class));
        }
    }

    @Test(expected = RuntimeException.class)
    public void testGetValues_cacheThrowsException() {
        // A cache that throws on the second value.
        class ExplodingCache implements IAccessorCache {
            @Override
            public IAccessor getAccessor(Object modelObject) {
                return new DummyBaseAccessor();
            }

            @Override
            @SuppressWarnings("unchecked")
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                if (modelObject == "boom") {
                    throw new RuntimeException("Cache failure");
                }
                return (T) new DummyBaseAccessor();
            }
        }

        Object val1 = "good";
        Object val2 = "boom";

        Property mockProp = mock(Property.class);
        when(mockProp.getValues()).thenReturn(List.of(val1, val2));

        PropertyAccessorR5 accessor = new PropertyAccessorR5(new ExplodingCache(), mockProp);
        // The call must propagate the RuntimeException.
        accessor.getValues();
    }

    /* ---------------------------------------------------------------------- */
    /*  DEFENSIVE PROGRAMMING / NULL HANDLING                                 */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullProperty_thenMethodCall() {
        // The constructor itself does not validate the argument, but any method
        // that dereferences the property will throw NPE.
        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, null);
        // Trigger dereference.
        accessor.getName();
    }

    @Test(expected = NullPointerException.class)
    public void testGetValues_nullValuesList() {
        Property mockProp = mock(Property.class);
        // Simulate a badly‑behaving Property that returns null instead of an empty list.
        when(mockProp.getValues()).thenReturn(null);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, mockProp);
        // This should result in NPE when the stream API attempts to iterate.
        accessor.getValues();
    }

    /* ---------------------------------------------------------------------- */
    /*  VERIFICATION OF TO_STRING CONSISTENCY                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToString_matchesUnderlyingPropertyToString() {
        Property mockProp = mock(Property.class);
        String expected = "Property[name=observation, type=Quantity]";
        when(mockProp.toString()).thenReturn(expected);

        PropertyAccessorR5 accessor = new PropertyAccessorR5(cache, mockProp);
        assertEquals(expected, accessor.toString());
    }
}
