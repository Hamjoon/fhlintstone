package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;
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

    /** Simple fake cache that returns pre‑created accessor dummies based on the requested type. */
    private static class FakeAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in this test suite.
            throw new UnsupportedOperationException("Not needed");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IStructureDefinitionSnapshotComponentAccessor.class) {
                return (T) new FakeSnapshotAccessor();
            }
            if (accessorType == IStructureDefinitionDifferentialComponentAccessor.class) {
                return (T) new FakeDifferentialAccessor();
            }
            if (accessorType == IExtensionAccessor.class) {
                return (T) new FakeExtensionAccessor((Extension) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /** Minimal snapshot accessor – returns an empty element list. */
    private static class FakeSnapshotAccessor extends Accessor
            implements IStructureDefinitionSnapshotComponentAccessor {

        FakeSnapshotAccessor() {
            super(null);
        }

        @Override
        public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.of();
        }
    }

    /** Minimal differential accessor – returns an empty element list. */
    private static class FakeDifferentialAccessor extends Accessor
            implements IStructureDefinitionDifferentialComponentAccessor {

        FakeDifferentialAccessor() {
            super(null);
        }

        @Override
        public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.of();
        }
    }

    /** Minimal extension accessor – just wraps the underlying Extension so we can inspect it. */
    private static class FakeExtensionAccessor extends Accessor implements IExtensionAccessor {

        private final Extension delegate;

        FakeExtensionAccessor(Extension delegate) {
            super(null);
            this.delegate = delegate;
        }

        public Extension getDelegate() {
            return delegate;
        }
    }

    private IAccessorCache cache;
    private StructureDefinition sd;

    @Before
    public void setUp() {
        cache = new FakeAccessorCache();
        sd = new StructureDefinition();
    }

    /* ----------------------------------------------------------------------
     *  Tests for the simple Optional<String> getters
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetName_present() {
        sd.setName("MyStructure");
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        Optional<String> name = accessor.getName();
        assertTrue(name.isPresent());
        assertEquals("MyStructure", name.get());
    }

    @Test
    public void testGetName_absent() {
        // do NOT set a name
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        assertFalse(accessor.getName().isPresent());
    }

    @Test
    public void testGetUrl_present() {
        sd.setUrl("http://example.org/fhir/StructureDefinition/MyStructure");
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/MyStructure", url.get());
    }

    @Test
    public void testGetUrl_absent() {
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        assertFalse(accessor.getUrl().isPresent());
    }

    @Test
    public void testGetDescription_present() {
        sd.setDescription("A test description");
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        Optional<String> desc = accessor.getDescription();
        assertTrue(desc.isPresent());
        assertEquals("A test description", desc.get());
    }

    @Test
    public void testGetDescription_absent() {
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        assertFalse(accessor.getDescription().isPresent());
    }

    @Test
    public void testGetType_present() {
        sd.setType("Patient");
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        Optional<String> type = accessor.getType();
        assertTrue(type.isPresent());
        assertEquals("Patient", type.get());
    }

    @Test
    public void testGetType_absent() {
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        assertFalse(accessor.getType().isPresent());
    }

    @Test
    public void testGetBaseDefinition_present() {
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        Optional<String> base = accessor.getBaseDefinition();
        assertTrue(base.isPresent());
        assertEquals("http://hl7.org/fhir/StructureDefinition/DomainResource", base.get());
    }

    @Test
    public void testGetBaseDefinition_absent() {
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        assertFalse(accessor.getBaseDefinition().isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Tests for snapshot and differential (accessor cache interaction)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetSnapshot_present() {
        // Build a non‑empty snapshot component (the content itself is irrelevant for this test)
        StructureDefinition.StructureDefinitionSnapshotComponent snapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();
        sd.setSnapshot(snapshot);

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        Optional<IStructureDefinitionSnapshotComponentAccessor> opt = accessor.getSnapshot();

        assertTrue(opt.isPresent());
        assertTrue(opt.get() instanceof FakeSnapshotAccessor);
    }

    @Test
    public void testGetSnapshot_absent() {
        // No snapshot set on the StructureDefinition
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        assertFalse(accessor.getSnapshot().isPresent());
    }

    @Test
    public void testGetDifferential_present() {
        StructureDefinition.StructureDefinitionDifferentialComponent diff = new StructureDefinition.StructureDefinitionDifferentialComponent();
        sd.setDifferential(diff);

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        Optional<IStructureDefinitionDifferentialComponentAccessor> opt = accessor.getDifferential();

        assertTrue(opt.isPresent());
        assertTrue(opt.get() instanceof FakeDifferentialAccessor);
    }

    @Test
    public void testGetDifferential_absent() {
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        assertFalse(accessor.getDifferential().isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Tests for extensions and modifier extensions
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetExtensions_empty() {
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertNotNull(extensions);
        assertTrue(extensions.isEmpty());
    }

    @Test
    public void testGetExtensions_nonEmpty() {
        // create two dummy extensions
        Extension ext1 = new Extension("http://example.org/fhir/StructureDefinition/ext1", (String) null);
        Extension ext2 = new Extension("http://example.org/fhir/StructureDefinition/ext2", (String) null);
        sd.addExtension(ext1);
        sd.addExtension(ext2);

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertEquals(2, extensions.size());
        // Verify that the returned accessors are our fakes and wrap the original objects
        FakeExtensionAccessor fa1 = (FakeExtensionAccessor) extensions.get(0);
        FakeExtensionAccessor fa2 = (FakeExtensionAccessor) extensions.get(1);
        assertSame(ext1, fa1.getDelegate());
        assertSame(ext2, fa2.getDelegate());
    }

    @Test
    public void testGetModifierExtensions_empty() {
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        ImmutableList<IExtensionAccessor> mods = accessor.getModifierExtensions();
        assertNotNull(mods);
        assertTrue(mods.isEmpty());
    }

    @Test
    public void testGetModifierExtensions_nonEmpty() {
        // create two dummy modifier extensions
        Extension mod1 = new Extension("http://example.org/fhir/StructureDefinition/mod1", (String) null);
        Extension mod2 = new Extension("http://example.org/fhir/StructureDefinition/mod2", (String) null);
        sd.addModifierExtension(mod1);
        sd.addModifierExtension(mod2);

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        ImmutableList<IExtensionAccessor> mods = accessor.getModifierExtensions();

        assertEquals(2, mods.size());
        FakeExtensionAccessor fa1 = (FakeExtensionAccessor) mods.get(0);
        FakeExtensionAccessor fa2 = (FakeExtensionAccessor) mods.get(1);
        assertSame(mod1, fa1.getDelegate());
        assertSame(mod2, fa2.getDelegate());
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case: constructor arguments null
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullCache_throwsNPE() {
        // The class does not guard against a null cache; a NPE will be thrown later when
        // a method that uses the cache is called. Here we trigger it via getSnapshot().
        new StructureDefinitionAccessorR4(null, sd).getSnapshot();
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullStructureDefinition_throwsNPE() {
        // Passing a null StructureDefinition leads to NPE when any accessor method accesses it.
        new StructureDefinitionAccessorR4(cache, null).getName();
    }
}
