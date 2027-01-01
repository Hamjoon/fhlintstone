package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class StructureDefinitionAccessorR4Test {

    /** Simple stub implementation of {@link IAccessorCache}.  
     *  It creates minimal concrete accessors for the three accessor types that
     *  {@link StructureDefinitionAccessorR4} may request. */
    private static class StubAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            throw new UnsupportedOperationException("Not used in these tests");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IStructureDefinitionSnapshotComponentAccessor.class) {
                return (T) new IStructureDefinitionSnapshotComponentAccessor() {
                    @Override
                    public ImmutableList<IElementDefinitionAccessor> getElement() {
                        return ImmutableList.of();
                    }
                };
            }
            if (accessorType == IStructureDefinitionDifferentialComponentAccessor.class) {
                return (T) new IStructureDefinitionDifferentialComponentAccessor() {
                    @Override
                    public ImmutableList<IElementDefinitionAccessor> getElement() {
                        return ImmutableList.of();
                    }
                };
            }
            if (accessorType == IExtensionAccessor.class) {
                return (T) new IExtensionAccessor() {
                    // No methods to implement beyond those inherited from ITypeAccessor,
                    // which are irrelevant for the current tests.
                };
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    private StubAccessorCache cache;

    @Before
    public void setUp() {
        cache = new StubAccessorCache();
    }

    /** Helper to create a fresh {@link StructureDefinition} with no optional fields set. */
    private StructureDefinition emptyStructureDefinition() {
        return new StructureDefinition();
    }

    @Test
    public void testGetName_present() {
        StructureDefinition sd = emptyStructureDefinition();
        sd.setName("Patient");
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        Optional<String> name = accessor.getName();
        assertTrue("Name should be present", name.isPresent());
        assertEquals("Patient", name.get());
    }

    @Test
    public void testGetName_absent() {
        StructureDefinition sd = emptyStructureDefinition(); // no name set
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        Optional<String> name = accessor.getName();
        assertFalse("Name should be empty when not set", name.isPresent());
    }

    @Test
    public void testGetUrl_present() {
        StructureDefinition sd = emptyStructureDefinition();
        sd.setUrl("http://hl7.org/fhir/StructureDefinition/Patient");
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("http://hl7.org/fhir/StructureDefinition/Patient", url.get());
    }

    @Test
    public void testGetUrl_absent() {
        StructureDefinition sd = emptyStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        assertFalse(accessor.getUrl().isPresent());
    }

    @Test
    public void testGetDescription_present() {
        StructureDefinition sd = emptyStructureDefinition();
        sd.setDescription("A patient resource");
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        Optional<String> desc = accessor.getDescription();
        assertTrue(desc.isPresent());
        assertEquals("A patient resource", desc.get());
    }

    @Test
    public void testGetDescription_absent() {
        StructureDefinition sd = emptyStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        assertFalse(accessor.getDescription().isPresent());
    }

    @Test
    public void testGetType_present() {
        StructureDefinition sd = emptyStructureDefinition();
        sd.setType("Patient");
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        Optional<String> type = accessor.getType();
        assertTrue(type.isPresent());
        assertEquals("Patient", type.get());
    }

    @Test
    public void testGetType_absent() {
        StructureDefinition sd = emptyStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        assertFalse(accessor.getType().isPresent());
    }

    @Test
    public void testGetBaseDefinition_present() {
        StructureDefinition sd = emptyStructureDefinition();
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        Optional<String> base = accessor.getBaseDefinition();
        assertTrue(base.isPresent());
        assertEquals("http://hl7.org/fhir/StructureDefinition/DomainResource", base.get());
    }

    @Test
    public void testGetBaseDefinition_absent() {
        StructureDefinition sd = emptyStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        assertFalse(accessor.getBaseDefinition().isPresent());
    }

    @Test
    public void testGetSnapshot_present() {
        StructureDefinition sd = emptyStructureDefinition();
        // Create and attach a snapshot component
        StructureDefinition.StructureDefinitionSnapshotComponent snapshot =
                new StructureDefinition.StructureDefinitionSnapshotComponent();
        sd.setSnapshot(snapshot);

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        Optional<IStructureDefinitionSnapshotComponentAccessor> opt = accessor.getSnapshot();
        assertTrue("Snapshot accessor should be present", opt.isPresent());
        // Verify that the returned accessor is the one produced by the stub cache
        assertTrue(opt.get() instanceof IStructureDefinitionSnapshotComponentAccessor);
    }

    @Test
    public void testGetSnapshot_absent() {
        StructureDefinition sd = emptyStructureDefinition(); // no snapshot set
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        assertFalse(accessor.getSnapshot().isPresent());
    }

    @Test
    public void testGetDifferential_present() {
        StructureDefinition sd = emptyStructureDefinition();
        // Create and attach a differential component
        StructureDefinition.StructureDefinitionDifferentialComponent diff =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        sd.setDifferential(diff);

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        Optional<IStructureDefinitionDifferentialComponentAccessor> opt = accessor.getDifferential();
        assertTrue(opt.isPresent());
        assertTrue(opt.get() instanceof IStructureDefinitionDifferentialComponentAccessor);
    }

    @Test
    public void testGetDifferential_absent() {
        StructureDefinition sd = emptyStructureDefinition(); // no differential set
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        assertFalse(accessor.getDifferential().isPresent());
    }

    @Test
    public void testGetExtensions_multiple() {
        StructureDefinition sd = emptyStructureDefinition();

        // Add two extensions
        Extension ext1 = new Extension();
        ext1.setUrl("http://example.org/ext1");
        sd.addExtension(ext1);

        Extension ext2 = new Extension();
        ext2.setUrl("http://example.org/ext2");
        sd.addExtension(ext2);

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertEquals(2, extensions.size());

        // Both elements must be instances of IExtensionAccessor (produced by the stub cache)
        for (IExtensionAccessor ea : extensions) {
            assertNotNull(ea);
        }
    }

    @Test
    public void testGetExtensions_empty() {
        StructureDefinition sd = emptyStructureDefinition(); // no extensions
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertTrue("Extensions list should be empty when none are defined", extensions.isEmpty());
    }

    @Test
    public void testGetModifierExtensions_multiple() {
        StructureDefinition sd = emptyStructureDefinition();

        // Add two modifier extensions
        Extension mod1 = new Extension();
        mod1.setUrl("http://example.org/mod1");
        sd.addModifierExtension(mod1);

        Extension mod2 = new Extension();
        mod2.setUrl("http://example.org/mod2");
        sd.addModifierExtension(mod2);

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        ImmutableList<IExtensionAccessor> modifiers = accessor.getModifierExtensions();
        assertEquals(2, modifiers.size());

        for (IExtensionAccessor ea : modifiers) {
            assertNotNull(ea);
        }
    }

    @Test
    public void testGetModifierExtensions_empty() {
        StructureDefinition sd = emptyStructureDefinition(); // no modifier extensions
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        ImmutableList<IExtensionAccessor> modifiers = accessor.getModifierExtensions();
        assertTrue(modifiers.isEmpty());
    }
}
