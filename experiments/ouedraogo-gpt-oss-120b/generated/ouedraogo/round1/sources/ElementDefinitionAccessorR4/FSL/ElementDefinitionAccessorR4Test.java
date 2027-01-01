package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.*;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementDefinitionAccessorR4Test {

    /** Simple cache that always returns a dummy accessor that implements every accessor interface we need. */
    private static class DummyCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return (T) new DummyAccessor(modelObject);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return new DummyAccessor(modelObject);
        }
    }

    /** Minimal accessor that satisfies all accessor interfaces used by the tests. */
    private static class DummyAccessor implements
            IAccessor,
            ITypeAccessor,
            IElementDefinitionBindingComponentAccessor,
            IElementTypeRefComponentAccessor {

        private final Object modelObject;

        DummyAccessor(Object modelObject) {
            this.modelObject = modelObject;
        }

        // ----- IElementAccessor / IBaseAccessor methods (not used in the tests) -----
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        // ----- IElementDefinitionBindingComponentAccessor methods -----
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

        // ----- IElementTypeRefComponentAccessor methods -----
        @Override
        public Optional<String> getCode() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getProfile() {
            return ImmutableList.of();
        }
    }

    /** Helper to create a fresh accessor under test with a fresh cache. */
    private ElementDefinitionAccessorR4 createAccessor(ElementDefinition ed) {
        return new ElementDefinitionAccessorR4(new DummyCache(), ed);
    }

    @Test
    public void testGetId_presentAndAbsent() {
        // absent
        ElementDefinition edAbsent = new ElementDefinition();
        ElementDefinitionAccessorR4 accessorAbsent = createAccessor(edAbsent);
        assertFalse(accessorAbsent.getId().isPresent());

        // present
        ElementDefinition edPresent = new ElementDefinition();
        edPresent.setId("my-id");
        ElementDefinitionAccessorR4 accessorPresent = createAccessor(edPresent);
        assertTrue(accessorPresent.getId().isPresent());
        assertEquals("my-id", accessorPresent.getId().get());
    }

    @Test
    public void testGetPath_presentAndAbsent() {
        // absent
        ElementDefinition edAbsent = new ElementDefinition();
        assertFalse(createAccessor(edAbsent).getPath().isPresent());

        // present
        ElementDefinition ed = new ElementDefinition();
        ed.setPath("Patient.name");
        ElementDefinitionAccessorR4 accessor = createAccessor(ed);
        assertTrue(accessor.getPath().isPresent());
        assertEquals("Patient.name", accessor.getPath().get());
    }

    @Test
    public void testGetMin_presentAndAbsent() {
        // absent (min defaults to 0 but hasMin() returns false until explicitly set)
        ElementDefinition edAbsent = new ElementDefinition();
        assertFalse(createAccessor(edAbsent).getMin().isPresent());

        // present
        ElementDefinition ed = new ElementDefinition();
        ed.setMin(1);
        ElementDefinitionAccessorR4 accessor = createAccessor(ed);
        assertTrue(accessor.getMin().isPresent());
        assertEquals(Integer.valueOf(1), accessor.getMin().get());
    }

    @Test
    public void testGetMax_presentAndAbsent() {
        // absent
        ElementDefinition edAbsent = new ElementDefinition();
        assertFalse(createAccessor(edAbsent).getMax().isPresent());

        // present
        ElementDefinition ed = new ElementDefinition();
        ed.setMax("1");
        ElementDefinitionAccessorR4 accessor = createAccessor(ed);
        assertTrue(accessor.getMax().isPresent());
        assertEquals("1", accessor.getMax().get());
    }

    @Test
    public void testGetDefinition_presentAndAbsent() {
        // absent
        ElementDefinition edAbsent = new ElementDefinition();
        assertFalse(createAccessor(edAbsent).getDefinition().isPresent());

        // present
        ElementDefinition ed = new ElementDefinition();
        ed.setDefinition("A human's name");
        ElementDefinitionAccessorR4 accessor = createAccessor(ed);
        assertTrue(accessor.getDefinition().isPresent());
        assertEquals("A human's name", accessor.getDefinition().get());
    }

    @Test
    public void testGetShort_presentAndAbsent() {
        // absent
        ElementDefinition edAbsent = new ElementDefinition();
        assertFalse(createAccessor(edAbsent).getShort().isPresent());

        // present
        ElementDefinition ed = new ElementDefinition();
        ed.setShort("Name");
        ElementDefinitionAccessorR4 accessor = createAccessor(ed);
        assertTrue(accessor.getShort().isPresent());
        assertEquals("Name", accessor.getShort().get());
    }

    @Test
    public void testGetFixed_presentAndAbsent() {
        // absent
        ElementDefinition edAbsent = new ElementDefinition();
        assertFalse(createAccessor(edAbsent).getFixed().isPresent());

        // present
        ElementDefinition ed = new ElementDefinition();
        ed.setFixed(new StringType("fixedValue"));
        ElementDefinitionAccessorR4 accessor = createAccessor(ed);
        Optional<ITypeAccessor> opt = accessor.getFixed();
        assertTrue(opt.isPresent());
        // The dummy accessor is of type ITypeAccessor; we only verify presence.
        assertTrue(opt.get() instanceof ITypeAccessor);
    }

    @Test
    public void testGetPattern_presentAndAbsent() {
        // absent
        ElementDefinition edAbsent = new ElementDefinition();
        assertFalse(createAccessor(edAbsent).getPattern().isPresent());

        // present
        ElementDefinition ed = new ElementDefinition();
        ed.setPattern(new StringType("patternValue"));
        ElementDefinitionAccessorR4 accessor = createAccessor(ed);
        Optional<ITypeAccessor> opt = accessor.getPattern();
        assertTrue(opt.isPresent());
        assertTrue(opt.get() instanceof ITypeAccessor);
    }

    @Test
    public void testGetBinding_presentAndAbsent() {
        // absent
        ElementDefinition edAbsent = new ElementDefinition();
        assertFalse(createAccessor(edAbsent).getBinding().isPresent());

        // present
        ElementDefinition ed = new ElementDefinition();
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(ElementDefinition.BindingStrength.REQUIRED);
        ed.setBinding(binding);
        ElementDefinitionAccessorR4 accessor = createAccessor(ed);
        Optional<IElementDefinitionBindingComponentAccessor> opt = accessor.getBinding();
        assertTrue(opt.isPresent());
        assertTrue(opt.get() instanceof IElementDefinitionBindingComponentAccessor);
    }

    @Test
    public void testGetType_multipleComponents() {
        ElementDefinition ed = new ElementDefinition();
        // first type
        ElementDefinition.TypeRefComponent t1 = new ElementDefinition.TypeRefComponent();
        t1.setCode("string");
        ed.addType(t1);
        // second type
        ElementDefinition.TypeRefComponent t2 = new ElementDefinition.TypeRefComponent();
        t2.setCode("Reference");
        ed.addType(t2);

        ElementDefinitionAccessorR4 accessor = createAccessor(ed);
        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

        assertEquals(2, types.size());
        // Verify that each entry is an instance of the dummy accessor and not null
        for (IElementTypeRefComponentAccessor acc : types) {
            assertNotNull(acc);
            assertTrue(acc instanceof IElementTypeRefComponentAccessor);
        }
    }
}
