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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StructureDefinitionAccessorR4Test {

    /** Simple cache implementation that returns stub accessors for the types we need. */
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in this test suite.
            throw new UnsupportedOperationException("Not needed");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IStructureDefinitionSnapshotComponentAccessor.class) {
                return (T) new DummySnapshotAccessor(this);
            }
            if (accessorType == IStructureDefinitionDifferentialComponentAccessor.class) {
                return (T) new DummyDifferentialAccessor(this);
            }
            if (accessorType == IExtensionAccessor.class) {
                return (T) new DummyExtensionAccessor(this);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /** Minimal stub for a snapshot accessor. */
    private static class DummySnapshotAccessor extends Accessor implements IStructureDefinitionSnapshotComponentAccessor {

        DummySnapshotAccessor(IAccessorCache cache) {
            super(cache);
        }

        @Override
        public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.of();
        }
    }

    /** Minimal stub for a differential accessor. */
    private static class DummyDifferentialAccessor extends Accessor implements IStructureDefinitionDifferentialComponentAccessor {

        DummyDifferentialAccessor(IAccessorCache cache) {
            super(cache);
        }

        @Override
        public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.of();
        }
    }

    /** Minimal stub for an extension accessor. */
    private static class DummyExtensionAccessor extends Accessor implements IExtensionAccessor {

        DummyExtensionAccessor(IAccessorCache cache) {
            super(cache);
        }
    }

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = new SimpleAccessorCache();
    }

    /** Helper to create a fresh StructureDefinitionAccessorR4 with a new underlying StructureDefinition. */
    private StructureDefinitionAccessorR4 createAccessor(StructureDefinition sd) {
        return new StructureDefinitionAccessorR4(cache, sd);
    }

    @Test
    public void testGetName_presentAndAbsent() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName("TestName");
        StructureDefinitionAccessorR4 accessor = createAccessor(sd);

        Optional<String> name = accessor.getName();
        assertTrue(name.isPresent());
        assertEquals("TestName", name.get());

        // remove name
        sd.setName(null);
        Optional<String> emptyName = accessor.getName();
        assertFalse(emptyName.isPresent());
    }

    @Test
    public void testGetUrl_presentAndAbsent() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/fhir/StructureDefinition/MyDef");
        StructureDefinitionAccessorR4 accessor = createAccessor(sd);

        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/MyDef", url.get());

        sd.setUrl(null);
        assertFalse(accessor.getUrl().isPresent());
    }

    @Test
    public void testGetDescription_presentAndAbsent() {
        StructureDefinition sd = new StructureDefinition();
        sd.setDescription("A sample description");
        StructureDefinitionAccessorR4 accessor = createAccessor(sd);

        Optional<String> desc = accessor.getDescription();
        assertTrue(desc.isPresent());
        assertEquals("A sample description", desc.get());

        sd.setDescription(null);
        assertFalse(accessor.getDescription().isPresent());
    }

    @Test
    public void testGetType_presentAndAbsent() {
        StructureDefinition sd = new StructureDefinition();
        sd.setType("Observation");
        StructureDefinitionAccessorR4 accessor = createAccessor(sd);

        Optional<String> type = accessor.getType();
        assertTrue(type.isPresent());
        assertEquals("Observation", type.get());

        sd.setType(null);
        assertFalse(accessor.getType().isPresent());
    }

    @Test
    public void testGetBaseDefinition_presentAndAbsent() {
        StructureDefinition sd = new StructureDefinition();
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");
        StructureDefinitionAccessorR4 accessor = createAccessor(sd);

        Optional<String> base = accessor.getBaseDefinition();
        assertTrue(base.isPresent());
        assertEquals("http://hl7.org/fhir/StructureDefinition/DomainResource", base.get());

        sd.setBaseDefinition(null);
        assertFalse(accessor.getBaseDefinition().isPresent());
    }

    @Test
    public void testGetSnapshot_presentAndAbsent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinition.StructureDefinitionSnapshotComponent snapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();
        sd.setSnapshot(snapshot);
        StructureDefinitionAccessorR4 accessor = createAccessor(sd);

        Optional<IStructureDefinitionSnapshotComponentAccessor> optSnap = accessor.getSnapshot();
        assertTrue(optSnap.isPresent());
        assertThat(optSnap.get(), instanceOf(DummySnapshotAccessor.class));

        // Remove snapshot
        sd.setSnapshot(null);
        assertFalse(accessor.getSnapshot().isPresent());
    }

    @Test
    public void testGetDifferential_presentAndAbsent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinition.StructureDefinitionDifferentialComponent diff = new StructureDefinition.StructureDefinitionDifferentialComponent();
        sd.setDifferential(diff);
        StructureDefinitionAccessorR4 accessor = createAccessor(sd);

        Optional<IStructureDefinitionDifferentialComponentAccessor> optDiff = accessor.getDifferential();
        assertTrue(optDiff.isPresent());
        assertThat(optDiff.get(), instanceOf(DummyDifferentialAccessor.class));

        // Remove differential
        sd.setDifferential(null);
        assertFalse(accessor.getDifferential().isPresent());
    }

    @Test
    public void testGetExtensions_andModifierExtensions() {
        StructureDefinition sd = new StructureDefinition();

        // Add two normal extensions
        Extension ext1 = new Extension();
        ext1.setUrl("http://example.org/ext1");
        Extension ext2 = new Extension();
        ext2.setUrl("http://example.org/ext2");
        sd.addExtension(ext1);
        sd.addExtension(ext2);

        // Add one modifier extension
        Extension modExt = new Extension();
        modExt.setUrl("http://example.org/modExt");
        sd.addModifierExtension(modExt);

        StructureDefinitionAccessorR4 accessor = createAccessor(sd);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertThat(extensions, hasSize(2));
        for (IExtensionAccessor ea : extensions) {
            assertThat(ea, instanceOf(DummyExtensionAccessor.class));
        }

        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();
        assertThat(modifierExtensions, hasSize(1));
        assertThat(modifierExtensions.get(0), instanceOf(DummyExtensionAccessor.class));
    }

    @Test
    public void testInheritanceAndCacheReference() {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("sd1");
        StructureDefinitionAccessorR4 accessor = createAccessor(sd);

        // The accessor should expose the id via the inherited ResourceAccessorR4#getId()
        Optional<String> id = accessor.getId();
        assertTrue(id.isPresent());
        assertEquals("sd1", id.get());

        // toString should be delegated to BaseAccessorR4 (which ultimately calls Object.toString())
        // Ensure it does not throw and returns a non‑null string.
        assertNotNull(accessor.toString());
    }
}
