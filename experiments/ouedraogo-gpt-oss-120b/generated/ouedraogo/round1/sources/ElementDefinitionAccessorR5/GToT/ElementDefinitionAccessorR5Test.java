package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;


import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r5.model.*;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementDefinitionAccessorR5Test {

    /** Simple stub cache that returns dummy accessors for the required accessor types. */
    private static class SimpleAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null; // not used in the tests
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == ITypeAccessor.class) {
                return (T) new DummyTypeAccessor();
            } else if (accessorType == IElementDefinitionBindingComponentAccessor.class) {
                return (T) new DummyBindingAccessor();
            } else if (accessorType == IElementTypeRefComponentAccessor.class) {
                return (T) new DummyElementTypeRefAccessor();
            }
            return null;
        }
    }

    /** Minimal implementation of ITypeAccessor – only the methods required by the interfaces are supplied. */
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

    /** Minimal implementation of IElementDefinitionBindingComponentAccessor. */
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

    /** Minimal implementation of IElementTypeRefComponentAccessor. */
    private static class DummyElementTypeRefAccessor implements IElementTypeRefComponentAccessor {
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

    private final IAccessorCache cache = new SimpleAccessorCache();

    /* ----------------------------------------------------------------------
     *  Tests for simple scalar getters (id, path, min, max, definition, short)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetId_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("my-id");
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        Optional<String> id = accessor.getId();
        assertTrue(id.isPresent());
        assertEquals("my-id", id.get());
    }

    @Test
    public void testGetId_absent() {
        ElementDefinition ed = new ElementDefinition(); // no id set
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertFalse(accessor.getId().isPresent());
    }

    @Test
    public void testGetPath_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setPath("Patient.name");
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertEquals(Optional.of("Patient.name"), accessor.getPath());
    }

    @Test
    public void testGetPath_absent() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertFalse(accessor.getPath().isPresent());
    }

    @Test
    public void testGetMin_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMin(1);
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertEquals(Optional.of(1), accessor.getMin());
    }

    @Test
    public void testGetMin_absent() {
        ElementDefinition ed = new ElementDefinition(); // min defaults to 0 but hasMin() is false until set
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertFalse(accessor.getMin().isPresent());
    }

    @Test
    public void testGetMax_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMax("1");
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertEquals(Optional.of("1"), accessor.getMax());
    }

    @Test
    public void testGetMax_absent() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertFalse(accessor.getMax().isPresent());
    }

    @Test
    public void testGetDefinition_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setDefinition("A human's name");
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertEquals(Optional.of("A human's name"), accessor.getDefinition());
    }

    @Test
    public void testGetDefinition_absent() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertFalse(accessor.getDefinition().isPresent());
    }

    @Test
    public void testGetShort_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setShort("Name");
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertEquals(Optional.of("Name"), accessor.getShort());
    }

    @Test
    public void testGetShort_absent() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertFalse(accessor.getShort().isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Tests for complex getters that rely on IAccessorCache (fixed, pattern,
     *  binding, type)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetFixed_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setFixed(new StringType("fixedValue"));
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        Optional<ITypeAccessor> fixed = accessor.getFixed();
        assertTrue(fixed.isPresent());
        assertTrue(fixed.get() instanceof DummyTypeAccessor);
    }

    @Test
    public void testGetFixed_absent() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertFalse(accessor.getFixed().isPresent());
    }

    @Test
    public void testGetPattern_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setPattern(new StringType("patternValue"));
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        Optional<ITypeAccessor> pattern = accessor.getPattern();
        assertTrue(pattern.isPresent());
        assertTrue(pattern.get() instanceof DummyTypeAccessor);
    }

    @Test
    public void testGetPattern_absent() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertFalse(accessor.getPattern().isPresent());
    }

    @Test
    public void testGetBinding_present() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(ElementDefinition.BindingStrength.REQUIRED);
        ed.setBinding(binding);
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        Optional<IElementDefinitionBindingComponentAccessor> opt = accessor.getBinding();
        assertTrue(opt.isPresent());
        assertTrue(opt.get() instanceof DummyBindingAccessor);
    }

    @Test
    public void testGetBinding_absent() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertFalse(accessor.getBinding().isPresent());
    }

    @Test
    public void testGetType_empty() {
        ElementDefinition ed = new ElementDefinition(); // no type components added
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();
        assertNotNull(types);
        assertTrue(types.isEmpty());
    }

    @Test
    public void testGetType_nonEmpty() {
        ElementDefinition ed = new ElementDefinition();
        // Add a single type reference component
        ElementDefinition.TypeRefComponent tr = ed.addType();
        tr.setCode("string");
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();
        assertEquals(1, types.size());
        assertTrue(types.get(0) instanceof DummyElementTypeRefAccessor);
    }

    /* ----------------------------------------------------------------------
     *  Constructor edge‑case tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullCache() {
        // The superclass does not guard against null, but a NPE will be thrown when
        // the accessor later tries to use the cache. We validate that the constructor
        // itself does not accept a null cache.
        new ElementDefinitionAccessorR5(null, new ElementDefinition());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullElementDefinition() {
        new ElementDefinitionAccessorR5(cache, null);
    }
}
