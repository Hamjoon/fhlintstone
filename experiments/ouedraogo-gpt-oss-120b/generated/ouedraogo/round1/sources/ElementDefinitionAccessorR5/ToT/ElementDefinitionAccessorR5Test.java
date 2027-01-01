package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.hl7.fhir.r5.model.*;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ElementDefinitionAccessorR5Test {

    /** Simple in‑memory cache used only for the tests. */
    private static class SimpleCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        void register(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor a = map.get(modelObject);
            if (a == null) {
                return null;
            }
            return accessorType.cast(a);
        }
    }

    /** Minimal stub for ITypeAccessor – only the methods required by the super‑interfaces are implemented. */
    private static class DummyTypeAccessor implements ITypeAccessor {
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** Minimal stub for IElementDefinitionBindingComponentAccessor. */
    private static class DummyBindingAccessor implements IElementDefinitionBindingComponentAccessor {
        @Override
        public Optional<Boolean> isRequired() {
            return Optional.empty();
        }

        @Override
        public Optional<BindingStrength> getStrength() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getValueSet() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** Minimal stub for IElementTypeRefComponentAccessor. */
    private static class DummyTypeRefAccessor implements IElementTypeRefComponentAccessor {
        @Override
        public Optional<String> getCode() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getProfile() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    private SimpleCache cache;

    @Before
    public void setUp() {
        cache = new SimpleCache();
    }

    /* -----------------------------------------------------------------------
     *  Tests for simple scalar Optional getters (id, path, min, max, definition,
     *  short).  Each getter is exercised twice: once when the underlying
     *  ElementDefinition contains the value, and once when it does not.
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetId_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("my-id");

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertTrue(accessor.getId().isPresent());
        assertEquals("my-id", accessor.getId().get());

        // absent case
        ElementDefinition ed2 = new ElementDefinition(); // no id set
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertFalse(accessor2.getId().isPresent());
    }

    @Test
    public void testGetPath_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setPath("Patient.name");

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertTrue(accessor.getPath().isPresent());
        assertEquals("Patient.name", accessor.getPath().get());

        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertFalse(accessor2.getPath().isPresent());
    }

    @Test
    public void testGetMin_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMin(1);

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertTrue(accessor.getMin().isPresent());
        assertEquals(Integer.valueOf(1), accessor.getMin().get());

        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertFalse(accessor2.getMin().isPresent());
    }

    @Test
    public void testGetMax_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMax("1");

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertTrue(accessor.getMax().isPresent());
        assertEquals("1", accessor.getMax().get());

        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertFalse(accessor2.getMax().isPresent());
    }

    @Test
    public void testGetDefinition_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setDefinition("The patient’s name.");

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertTrue(accessor.getDefinition().isPresent());
        assertEquals("The patient’s name.", accessor.getDefinition().get());

        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertFalse(accessor2.getDefinition().isPresent());
    }

    @Test
    public void testGetShort_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setShort("Name");

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertTrue(accessor.getShort().isPresent());
        assertEquals("Name", accessor.getShort().get());

        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertFalse(accessor2.getShort().isPresent());
    }

    /* -----------------------------------------------------------------------
     *  Tests for complex Optional getters that involve the cache (fixed,
     *  pattern, binding).  The cache is pre‑populated with dummy accessors so
     *  that we can verify the returned Optional contains the exact instance
     *  we registered.
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetFixed_presentAndAbsent() {
        // Fixed value – use a simple StringType as the underlying FHIR model object
        StringType fixed = new StringType("fixedValue");
        ElementDefinition ed = new ElementDefinition();
        ed.setFixed(fixed);

        DummyTypeAccessor dummy = new DummyTypeAccessor();
        cache.register(fixed, dummy);

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        Optional<ITypeAccessor> opt = accessor.getFixed();
        assertTrue(opt.isPresent());
        assertSame(dummy, opt.get());

        // absent case
        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertFalse(accessor2.getFixed().isPresent());
    }

    @Test
    public void testGetPattern_presentAndAbsent() {
        BooleanType pattern = new BooleanType(true);
        ElementDefinition ed = new ElementDefinition();
        ed.setPattern(pattern);

        DummyTypeAccessor dummy = new DummyTypeAccessor();
        cache.register(pattern, dummy);

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        Optional<ITypeAccessor> opt = accessor.getPattern();
        assertTrue(opt.isPresent());
        assertSame(dummy, opt.get());

        // absent case
        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertFalse(accessor2.getPattern().isPresent());
    }

    @Test
    public void testGetBinding_presentAndAbsent() {
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/ValueSet");

        ElementDefinition ed = new ElementDefinition();
        ed.setBinding(binding);

        DummyBindingAccessor dummy = new DummyBindingAccessor();
        cache.register(binding, dummy);

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        Optional<IElementDefinitionBindingComponentAccessor> opt = accessor.getBinding();
        assertTrue(opt.isPresent());
        assertSame(dummy, opt.get());

        // absent case
        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertFalse(accessor2.getBinding().isPresent());
    }

    /* -----------------------------------------------------------------------
     *  Test for the list‑returning getter getType().
     *  The method must return an ImmutableList whose elements are the accessors
     *  supplied by the cache for each TypeRefComponent in the underlying model.
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetType_multipleComponents() {
        // Create two type reference components
        ElementDefinition.TypeRefComponent type1 = new ElementDefinition.TypeRefComponent();
        type1.setCode("string");
        ElementDefinition.TypeRefComponent type2 = new ElementDefinition.TypeRefComponent();
        type2.setCode("Reference");

        ElementDefinition ed = new ElementDefinition();
        ed.addType(type1);
        ed.addType(type2);

        DummyTypeRefAccessor accessor1 = new DummyTypeRefAccessor();
        DummyTypeRefAccessor accessor2 = new DummyTypeRefAccessor();

        cache.register(type1, accessor1);
        cache.register(type2, accessor2);

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        ImmutableList<IElementTypeRefComponentAccessor> list = accessor.getType();

        assertEquals(2, list.size());
        // order must match the order of the components in the model
        assertSame(accessor1, list.get(0));
        assertSame(accessor2, list.get(1));
    }

    /* -----------------------------------------------------------------------
     *  Defensive test: when the cache returns null for a present complex field,
     *  the accessor should still throw NPE (as per the implementation) – we
     *  verify that this behaviour is consistent.  This is an error‑scenario
     *  test.
     * ----------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetFixed_cacheReturnsNull_throwsNPE() {
        StringType fixed = new StringType("boom");
        ElementDefinition ed = new ElementDefinition();
        ed.setFixed(fixed);
        // deliberately do NOT register the fixed value in the cache

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        // The following call will invoke Optional.of(null) → NPE
        accessor.getFixed();
    }
}
