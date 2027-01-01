package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class ElementDefinitionAccessorR4Test {

    /** -----------------------------------------------------------------------
     *  Helper / stub implementations
     *  --------------------------------------------------------------------- */

    /** Simple stub cache that returns objects from a map. */
    private static class StubAccessorCache implements IAccessorCache {
        private final Map<Object, Object> map = new HashMap<>();

        void put(Object modelObject, Object accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return (IAccessor) map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return (T) map.get(modelObject);
        }
    }

    /** Minimal ITypeAccessor implementation – all methods are no‑ops. */
    private static class DummyTypeAccessor implements ITypeAccessor {
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        @Override
        public String toString() {
            return "DummyTypeAccessor";
        }
    }

    /** Minimal IElementDefinitionBindingComponentAccessor implementation. */
    private static class DummyBindingAccessor implements IElementDefinitionBindingComponentAccessor {
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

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
        public String toString() {
            return "DummyBindingAccessor";
        }
    }

    /** Minimal IElementTypeRefComponentAccessor implementation. */
    private static class DummyElementTypeRefComponentAccessor implements IElementTypeRefComponentAccessor {
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        @Override
        public Optional<String> getCode() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getProfile() {
            return ImmutableList.of();
        }

        @Override
        public String toString() {
            return "DummyElementTypeRefComponentAccessor";
        }
    }

    /** -----------------------------------------------------------------------
     *  Public methods of ElementDefinitionAccessorR4 (extracted)
     *  --------------------------------------------------------------------- *
     *
     *  public ElementDefinitionAccessorR4(IAccessorCache cache,
     *                                     ElementDefinition elementDefinition)
     *
     *  public Optional<String> getId()
     *  public Optional<String> getPath()
     *  public Optional<Integer> getMin()
     *  public Optional<String> getMax()
     *  public Optional<String> getDefinition()
     *  public Optional<String> getShort()
     *  public Optional<ITypeAccessor> getFixed()
     *  public Optional<ITypeAccessor> getPattern()
     *  public Optional<IElementDefinitionBindingComponentAccessor> getBinding()
     *  public ImmutableList<IElementTypeRefComponentAccessor> getType()
     */

    /** -----------------------------------------------------------------------
     *  Constructor validation
     *  --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructor_nullCache_throwsNPE() {
        new ElementDefinitionAccessorR4(null, new ElementDefinition());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullElementDefinition_throwsNPE() {
        new ElementDefinitionAccessorR4(new StubAccessorCache(), null);
    }

    /** -----------------------------------------------------------------------
     *  Simple presence / absence tests for scalar fields
     *  --------------------------------------------------------------------- */

    @Test
    public void getId_present_returnsValue() {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("my-id");
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);

        Optional<String> result = accessor.getId();
        assertTrue(result.isPresent());
        assertEquals("my-id", result.get());
    }

    @Test
    public void getId_absent_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition(); // no id set
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);

        assertFalse(accessor.getId().isPresent());
    }

    @Test
    public void getPath_present_returnsValue() {
        ElementDefinition ed = new ElementDefinition();
        ed.setPath("Patient.name");
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);

        Optional<String> result = accessor.getPath();
        assertTrue(result.isPresent());
        assertEquals("Patient.name", result.get());
    }

    @Test
    public void getPath_absent_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);
        assertFalse(accessor.getPath().isPresent());
    }

    @Test
    public void getMin_present_returnsValue() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMin(1);
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);
        Optional<Integer> result = accessor.getMin();
        assertTrue(result.isPresent());
        assertEquals(Integer.valueOf(1), result.get());
    }

    @Test
    public void getMin_absent_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);
        assertFalse(accessor.getMin().isPresent());
    }

    @Test
    public void getMax_present_returnsValue() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMax("1");
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);
        Optional<String> result = accessor.getMax();
        assertTrue(result.isPresent());
        assertEquals("1", result.get());
    }

    @Test
    public void getMax_absent_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);
        assertFalse(accessor.getMax().isPresent());
    }

    @Test
    public void getDefinition_present_returnsValue() {
        ElementDefinition ed = new ElementDefinition();
        ed.setDefinition("Patient's name");
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);
        Optional<String> result = accessor.getDefinition();
        assertTrue(result.isPresent());
        assertEquals("Patient's name", result.get());
    }

    @Test
    public void getDefinition_absent_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);
        assertFalse(accessor.getDefinition().isPresent());
    }

    @Test
    public void getShort_present_returnsValue() {
        ElementDefinition ed = new ElementDefinition();
        ed.setShort("Name");
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);
        Optional<String> result = accessor.getShort();
        assertTrue(result.isPresent());
        assertEquals("Name", result.get());
    }

    @Test
    public void getShort_absent_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);
        assertFalse(accessor.getShort().isPresent());
    }

    /** -----------------------------------------------------------------------
     *  Tests for object‑returning accessors that rely on the cache
     *  --------------------------------------------------------------------- */

    @Test
    public void getFixed_present_returnsWrappedAccessor() {
        ElementDefinition ed = new ElementDefinition();
        // create a dummy fixed element (using a simple String as placeholder – any Object works)
        String fixedValue = "fixed";
        ed.setFixed(new org.hl7.fhir.r4.model.StringType(fixedValue));

        StubAccessorCache cache = new StubAccessorCache();
        DummyTypeAccessor dummy = new DummyTypeAccessor();
        cache.put(ed.getFixed(), dummy);

        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(cache, ed);
        Optional<ITypeAccessor> result = accessor.getFixed();

        assertTrue(result.isPresent());
        assertSame(dummy, result.get());
    }

    @Test
    public void getFixed_absent_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition(); // no fixed set
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);
        assertFalse(accessor.getFixed().isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void getFixed_cacheReturnsNull_throwsNPE() {
        ElementDefinition ed = new ElementDefinition();
        ed.setFixed(new org.hl7.fhir.r4.model.StringType("x"));

        // Cache deliberately does NOT contain a mapping for the fixed value → returns null
        StubAccessorCache cache = new StubAccessorCache();

        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(cache, ed);
        // This call will attempt Optional.of(null) and therefore throw NPE
        accessor.getFixed();
    }

    @Test
    public void getPattern_present_returnsWrappedAccessor() {
        ElementDefinition ed = new ElementDefinition();
        ed.setPattern(new org.hl7.fhir.r4.model.StringType("pattern"));

        StubAccessorCache cache = new StubAccessorCache();
        DummyTypeAccessor dummy = new DummyTypeAccessor();
        cache.put(ed.getPattern(), dummy);

        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(cache, ed);
        Optional<ITypeAccessor> result = accessor.getPattern();

        assertTrue(result.isPresent());
        assertSame(dummy, result.get());
    }

    @Test
    public void getPattern_absent_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition(); // no pattern
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);
        assertFalse(accessor.getPattern().isPresent());
    }

    @Test
    public void getBinding_present_returnsWrappedAccessor() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(ElementDefinition.BindingStrength.REQUIRED);
        ed.setBinding(binding);

        StubAccessorCache cache = new StubAccessorCache();
        DummyBindingAccessor dummy = new DummyBindingAccessor();
        cache.put(binding, dummy);

        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(cache, ed);
        Optional<IElementDefinitionBindingComponentAccessor> result = accessor.getBinding();

        assertTrue(result.isPresent());
        assertSame(dummy, result.get());
    }

    @Test
    public void getBinding_absent_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition(); // no binding
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);
        assertFalse(accessor.getBinding().isPresent());
    }

    /** -----------------------------------------------------------------------
     *  Tests for getType()
     *  --------------------------------------------------------------------- */

    @Test
    public void getType_multipleComponents_areMappedCorrectly() {
        ElementDefinition ed = new ElementDefinition();

        // first type component
        TypeRefComponent comp1 = ed.addType();
        comp1.setCode("string");

        // second type component
        TypeRefComponent comp2 = ed.addType();
        comp2.setCode("Reference");

        StubAccessorCache cache = new StubAccessorCache();
        DummyElementTypeRefComponentAccessor dummy1 = new DummyElementTypeRefComponentAccessor();
        DummyElementTypeRefComponentAccessor dummy2 = new DummyElementTypeRefComponentAccessor();

        cache.put(comp1, dummy1);
        cache.put(comp2, dummy2);

        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(cache, ed);
        ImmutableList<IElementTypeRefComponentAccessor> result = accessor.getType();

        assertEquals(2, result.size());
        assertSame(dummy1, result.get(0));
        assertSame(dummy2, result.get(1));
    }

    @Test
    public void getType_noComponents_returnsEmptyList() {
        ElementDefinition ed = new ElementDefinition(); // empty type list
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);
        ImmutableList<IElementTypeRefComponentAccessor> result = accessor.getType();
        assertTrue(result.isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  Edge‑case: ensure that Optional fields never return null
     *  --------------------------------------------------------------------- */

    @Test
    public void optionalMethods_neverReturnNullOptional() {
        ElementDefinition ed = new ElementDefinition(); // nothing set
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(new StubAccessorCache(), ed);

        assertNotNull(accessor.getId());
        assertNotNull(accessor.getPath());
        assertNotNull(accessor.getMin());
        assertNotNull(accessor.getMax());
        assertNotNull(accessor.getDefinition());
        assertNotNull(accessor.getShort());
        assertNotNull(accessor.getFixed());
        assertNotNull(accessor.getPattern());
        assertNotNull(accessor.getBinding());
    }
}
