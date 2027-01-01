package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StructureDefinitionAccessorR5Test {

    /** Simple stub implementation of {@link IAccessorCache}.  
     *  It returns a generic {@code Object} cast to the requested accessor type.  
     *  This is sufficient for the tests because the accessor objects themselves are not inspected. */
    private static class StubAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current tests
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // Return a dummy object that is cast to the requested accessor type.
            return (T) new Object();
        }
    }

    /** Helper to create a fresh accessor with a fresh cache for each test. */
    private StructureDefinitionAccessorR5 createAccessor(StructureDefinition sd) {
        return new StructureDefinitionAccessorR5(new StubAccessorCache(), sd);
    }

    /* ----------  getName() tests ---------- */

    @Test
    public void testGetName_Present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName("TestName");
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        Optional<String> name = accessor.getName();
        assertTrue("Name should be present", name.isPresent());
        assertEquals("TestName", name.get());
    }

    @Test
    public void testGetName_Absent() {
        StructureDefinition sd = new StructureDefinition(); // no name set
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        Optional<String> name = accessor.getName();
        assertFalse("Name should be absent", name.isPresent());
    }

    /* ----------  getUrl() tests ---------- */

    @Test
    public void testGetUrl_Present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/fhir/StructureDefinition/Test");
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/Test", url.get());
    }

    @Test
    public void testGetUrl_Absent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        assertFalse(accessor.getUrl().isPresent());
    }

    /* ----------  getDescription() tests ---------- */

    @Test
    public void testGetDescription_Present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setDescription("A test description");
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        Optional<String> desc = accessor.getDescription();
        assertTrue(desc.isPresent());
        assertEquals("A test description", desc.get());
    }

    @Test
    public void testGetDescription_Absent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        assertFalse(accessor.getDescription().isPresent());
    }

    /* ----------  getType() tests ---------- */

    @Test
    public void testGetType_Present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setType("Observation");
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        Optional<String> type = accessor.getType();
        assertTrue(type.isPresent());
        assertEquals("Observation", type.get());
    }

    @Test
    public void testGetType_Absent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        assertFalse(accessor.getType().isPresent());
    }

    /* ----------  getBaseDefinition() tests ---------- */

    @Test
    public void testGetBaseDefinition_Present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        Optional<String> base = accessor.getBaseDefinition();
        assertTrue(base.isPresent());
        assertEquals("http://hl7.org/fhir/StructureDefinition/DomainResource", base.get());
    }

    @Test
    public void testGetBaseDefinition_Absent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        assertFalse(accessor.getBaseDefinition().isPresent());
    }

    /* ----------  getSnapshot() tests ---------- */

    @Test
    public void testGetSnapshot_Present() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinition.StructureDefinitionSnapshotComponent snapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();
        sd.setSnapshot(snapshot);
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        Optional<IStructureDefinitionSnapshotComponentAccessor> opt = accessor.getSnapshot();
        assertTrue("Snapshot should be present", opt.isPresent());
        // The actual accessor instance is a dummy object; we only verify that it is non‑null.
        assertNotNull(opt.get());
    }

    @Test
    public void testGetSnapshot_Absent() {
        StructureDefinition sd = new StructureDefinition(); // no snapshot set
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        assertFalse(accessor.getSnapshot().isPresent());
    }

    /* ----------  getDifferential() tests ---------- */

    @Test
    public void testGetDifferential_Present() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinition.StructureDefinitionDifferentialComponent diff = new StructureDefinition.StructureDefinitionDifferentialComponent();
        sd.setDifferential(diff);
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        Optional<IStructureDefinitionDifferentialComponentAccessor> opt = accessor.getDifferential();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get());
    }

    @Test
    public void testGetDifferential_Absent() {
        StructureDefinition sd = new StructureDefinition(); // no differential
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        assertFalse(accessor.getDifferential().isPresent());
    }

    /* ----------  getExtensions() tests ---------- */

    @Test
    public void testGetExtensions_Multiple() {
        StructureDefinition sd = new StructureDefinition();

        Extension ext1 = new Extension();
        ext1.setUrl("http://example.org/ext1");
        sd.addExtension(ext1);

        Extension ext2 = new Extension();
        ext2.setUrl("http://example.org/ext2");
        sd.addExtension(ext2);

        StructureDefinitionAccessorR5 accessor = createAccessor(sd);
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertThat(extensions, hasSize(2));
        // Verify that each element is of the expected (stub) type
        for (IExtensionAccessor e : extensions) {
            assertNotNull(e);
        }
    }

    @Test
    public void testGetExtensions_Empty() {
        StructureDefinition sd = new StructureDefinition(); // no extensions
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertThat(extensions, hasSize(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetExtensions_Immutable() {
        StructureDefinition sd = new StructureDefinition();
        sd.addExtension(new Extension().setUrl("http://example.org/ext"));
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        // Attempt to modify the list should throw UnsupportedOperationException
        extensions.add(null);
    }

    /* ----------  getModifierExtensions() tests ---------- */

    @Test
    public void testGetModifierExtensions_Multiple() {
        StructureDefinition sd = new StructureDefinition();

        Extension mod1 = new Extension();
        mod1.setUrl("http://example.org/mod1");
        sd.addModifierExtension(mod1);

        Extension mod2 = new Extension();
        mod2.setUrl("http://example.org/mod2");
        sd.addModifierExtension(mod2);

        StructureDefinitionAccessorR5 accessor = createAccessor(sd);
        ImmutableList<IExtensionAccessor> mods = accessor.getModifierExtensions();

        assertThat(mods, hasSize(2));
        for (IExtensionAccessor m : mods) {
            assertNotNull(m);
        }
    }

    @Test
    public void testGetModifierExtensions_Empty() {
        StructureDefinition sd = new StructureDefinition(); // no modifier extensions
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);
        ImmutableList<IExtensionAccessor> mods = accessor.getModifierExtensions();

        assertThat(mods, hasSize(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetModifierExtensions_Immutable() {
        StructureDefinition sd = new StructureDefinition();
        sd.addModifierExtension(new Extension().setUrl("http://example.org/mod"));
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);
        ImmutableList<IExtensionAccessor> mods = accessor.getModifierExtensions();

        // Should throw because the list is immutable
        mods.add(null);
    }

    /* ----------  Constructor edge cases ---------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCache() {
        StructureDefinition sd = new StructureDefinition();
        // Passing null cache – the superclass will try to store it and later NPE when accessed.
        new StructureDefinitionAccessorR5(null, sd);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullStructureDefinition() {
        IAccessorCache cache = new StubAccessorCache();
        // Passing null StructureDefinition – any method call will trigger NPE.
        new StructureDefinitionAccessorR5(cache, null);
    }
}
