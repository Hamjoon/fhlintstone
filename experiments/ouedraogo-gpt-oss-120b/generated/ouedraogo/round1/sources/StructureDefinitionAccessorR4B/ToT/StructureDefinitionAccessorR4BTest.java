package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class StructureDefinitionAccessorR4BTest {

    /**
     * Very small stub implementation of {@link IAccessorCache}.  It returns a
     * concrete dummy accessor for each accessor type that the {@link StructureDefinitionAccessorR4B}
     * expects to receive.  No caching logic is required for the tests – the
     * implementation simply creates a new accessor each time.
     */
    private static class DummyAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType.equals(IStructureDefinitionSnapshotComponentAccessor.class)) {
                return (T) new DummySnapshotAccessor(this);
            }
            if (accessorType.equals(IStructureDefinitionDifferentialComponentAccessor.class)) {
                return (T) new DummyDifferentialAccessor(this);
            }
            if (accessorType.equals(IExtensionAccessor.class)) {
                return (T) new DummyExtensionAccessor(this);
            }
            // fallback – not used in the current test suite
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // not required for the tests
            throw new UnsupportedOperationException("Not needed for this test");
        }
    }

    /** Minimal concrete {@link Accessor} that implements {@link IExtensionAccessor}. */
    private static class DummyExtensionAccessor extends Accessor implements IExtensionAccessor {
        DummyExtensionAccessor(IAccessorCache cache) {
            super(cache);
        }
    }

    /** Minimal concrete {@link Accessor} that implements {@link IStructureDefinitionSnapshotComponentAccessor}. */
    private static class DummySnapshotAccessor extends Accessor implements IStructureDefinitionSnapshotComponentAccessor {
        DummySnapshotAccessor(IAccessorCache cache) {
            super(cache);
        }

        @Override
        public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.of();
        }
    }

    /** Minimal concrete {@link Accessor} that implements {@link IStructureDefinitionDifferentialComponentAccessor}. */
    private static class DummyDifferentialAccessor extends Accessor implements IStructureDefinitionDifferentialComponentAccessor {
        DummyDifferentialAccessor(IAccessorCache cache) {
            super(cache);
        }

        @Override
        public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.of();
        }
    }

    /** Helper to create a fresh accessor under test together with a dummy cache. */
    private static StructureDefinitionAccessorR4B createAccessor(StructureDefinition sd) {
        IAccessorCache cache = new DummyAccessorCache();
        return new StructureDefinitionAccessorR4B(cache, sd);
    }

    /* ---------------------------------------------------------------------- */
    /*                     Tests for simple scalar properties                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetName_present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName("TestName");
        StructureDefinitionAccessorR4B accessor = createAccessor(sd);

        Optional<String> result = accessor.getName();
        assertTrue("Name should be present", result.isPresent());
        assertEquals("TestName", result.get());
    }

    @Test
    public void testGetName_absent() {
        StructureDefinition sd = new StructureDefinition(); // no name set
        StructureDefinitionAccessorR4B accessor = createAccessor(sd);

        assertFalse("Name should be absent", accessor.getName().isPresent());
    }

    @Test
    public void testGetUrl_present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/fhir/StructureDefinition/Test");
        StructureDefinitionAccessorR4B accessor = createAccessor(sd);

        Optional<String> result = accessor.getUrl();
        assertTrue(result.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/Test", result.get());
    }

    @Test
    public void testGetUrl_absent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR4B accessor = createAccessor(sd);
        assertFalse(accessor.getUrl().isPresent());
    }

    @Test
    public void testGetDescription_present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setDescription("A test description");
        StructureDefinitionAccessorR4B accessor = createAccessor(sd);

        Optional<String> result = accessor.getDescription();
        assertTrue(result.isPresent());
        assertEquals("A test description", result.get());
    }

    @Test
    public void testGetDescription_absent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR4B accessor = createAccessor(sd);
        assertFalse(accessor.getDescription().isPresent());
    }

    @Test
    public void testGetType_present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setType("Observation");
        StructureDefinitionAccessorR4B accessor = createAccessor(sd);

        Optional<String> result = accessor.getType();
        assertTrue(result.isPresent());
        assertEquals("Observation", result.get());
    }

    @Test
    public void testGetType_absent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR4B accessor = createAccessor(sd);
        assertFalse(accessor.getType().isPresent());
    }

    @Test
    public void testGetBaseDefinition_present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/Base");
        StructureDefinitionAccessorR4B accessor = createAccessor(sd);

        Optional<String> result = accessor.getBaseDefinition();
        assertTrue(result.isPresent());
        assertEquals("http://hl7.org/fhir/StructureDefinition/Base", result.get());
    }

    @Test
    public void testGetBaseDefinition_absent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR4B accessor = createAccessor(sd);
        assertFalse(accessor.getBaseDefinition().isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*                     Tests for complex child components                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetSnapshot_present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent());
        StructureDefinitionAccessorR4B accessor = createAccessor(sd);

        Optional<IStructureDefinitionSnapshotComponentAccessor> opt = accessor.getSnapshot();
        assertTrue("Snapshot accessor should be present", opt.isPresent());
        assertTrue("Returned accessor must implement the correct interface",
                opt.get() instanceof IStructureDefinitionSnapshotComponentAccessor);
    }

    @Test
    public void testGetSnapshot_absent() {
        StructureDefinition sd = new StructureDefinition(); // no snapshot set
        StructureDefinitionAccessorR4B accessor = createAccessor(sd);
        assertFalse(accessor.getSnapshot().isPresent());
    }

    @Test
    public void testGetDifferential_present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent());
        StructureDefinitionAccessorR4B accessor = createAccessor(sd);

        Optional<IStructureDefinitionDifferentialComponentAccessor> opt = accessor.getDifferential();
        assertTrue(opt.isPresent());
        assertTrue(opt.get() instanceof IStructureDefinitionDifferentialComponentAccessor);
    }

    @Test
    public void testGetDifferential_absent() {
        StructureDefinition sd = new StructureDefinition(); // no differential set
        StructureDefinitionAccessorR4B accessor = createAccessor(sd);
        assertFalse(accessor.getDifferential().isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*                     Tests for extensions handling                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetExtensions_multiple() {
        StructureDefinition sd = new StructureDefinition();

        Extension ext1 = new Extension();
        ext1.setUrl("http://example.org/ext1");
        Extension ext2 = new Extension();
        ext2.setUrl("http://example.org/ext2");

        sd.addExtension(ext1);
        sd.addExtension(ext2);

        StructureDefinitionAccessorR4B accessor = createAccessor(sd);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertEquals("Should return exactly two extensions", 2, extensions.size());

        // Verify that each returned element is of the dummy accessor type
        for (IExtensionAccessor ea : extensions) {
            assertTrue(ea instanceof IExtensionAccessor);
            assertTrue(ea instanceof Accessor);
        }
    }

    @Test
    public void testGetExtensions_empty() {
        StructureDefinition sd = new StructureDefinition(); // no extensions added
        StructureDefinitionAccessorR4B accessor = createAccessor(sd);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertTrue("Extensions list should be empty when none are present", extensions.isEmpty());
    }

    @Test
    public void testGetModifierExtensions_multiple() {
        StructureDefinition sd = new StructureDefinition();

        Extension mod1 = new Extension();
        mod1.setUrl("http://example.org/mod1");
        Extension mod2 = new Extension();
        mod2.setUrl("http://example.org/mod2");

        sd.addModifierExtension(mod1);
        sd.addModifierExtension(mod2);

        StructureDefinitionAccessorR4B accessor = createAccessor(sd);

        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();
        assertEquals(2, modifierExtensions.size());

        for (IExtensionAccessor ea : modifierExtensions) {
            assertTrue(ea instanceof IExtensionAccessor);
        }
    }

    @Test
    public void testGetModifierExtensions_empty() {
        StructureDefinition sd = new StructureDefinition(); // no modifier extensions
        StructureDefinitionAccessorR4B accessor = createAccessor(sd);

        ImmutableList<IExtensionAccessor> mods = accessor.getModifierExtensions();
        assertTrue(mods.isEmpty());
    }
}
