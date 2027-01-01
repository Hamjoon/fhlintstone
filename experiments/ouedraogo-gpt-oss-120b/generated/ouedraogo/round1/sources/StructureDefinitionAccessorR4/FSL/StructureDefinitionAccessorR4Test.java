package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;


import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class StructureDefinitionAccessorR4Test {

    /** Simple stub implementation of IAccessorCache that returns dummy accessor objects
     *  for the types used by StructureDefinitionAccessorR4. */
    private static class DummyAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the code under test
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IStructureDefinitionSnapshotComponentAccessor.class) {
                return (T) new DummySnapshotAccessor();
            }
            if (accessorType == IStructureDefinitionDifferentialComponentAccessor.class) {
                return (T) new DummyDifferentialAccessor();
            }
            if (accessorType == IExtensionAccessor.class) {
                return (T) new DummyExtensionAccessor();
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /** Minimal dummy implementation of the snapshot accessor interface. */
    private static class DummySnapshotAccessor implements IStructureDefinitionSnapshotComponentAccessor {
        @Override
        public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.of();
        }
    }

    /** Minimal dummy implementation of the differential accessor interface. */
    private static class DummyDifferentialAccessor implements IStructureDefinitionDifferentialComponentAccessor {
        @Override
        public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.of();
        }
    }

    /** Minimal dummy implementation of the extension accessor interface. */
    private static class DummyExtensionAccessor implements IExtensionAccessor {
        // No additional methods to implement for the test
    }

    private final IAccessorCache cache = new DummyAccessorCache();

    /* ----------------------------------------------------------------------
     *  Tests for simple scalar optional properties (name, url, description, type,
     *  baseDefinition)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetName_presentAndAbsent() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName("MyStructure");

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        Optional<String> name = accessor.getName();

        assertTrue("Name should be present when set", name.isPresent());
        assertEquals("MyStructure", name.get());

        // absent case
        StructureDefinition sdNoName = new StructureDefinition();
        StructureDefinitionAccessorR4 accessorNoName = new StructureDefinitionAccessorR4(cache, sdNoName);
        assertFalse("Name should be empty when not set", accessorNoName.getName().isPresent());
    }

    @Test
    public void testGetUrl_presentAndAbsent() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/StructureDefinition/Test");

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        Optional<String> url = accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals("http://example.org/StructureDefinition/Test", url.get());

        StructureDefinition sdNoUrl = new StructureDefinition();
        StructureDefinitionAccessorR4 accessorNoUrl = new StructureDefinitionAccessorR4(cache, sdNoUrl);
        assertFalse(accessorNoUrl.getUrl().isPresent());
    }

    @Test
    public void testGetDescription_presentAndAbsent() {
        StructureDefinition sd = new StructureDefinition();
        sd.setDescription("A test description");

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        Optional<String> desc = accessor.getDescription();

        assertTrue(desc.isPresent());
        assertEquals("A test description", desc.get());

        StructureDefinition sdNoDesc = new StructureDefinition();
        StructureDefinitionAccessorR4 accessorNoDesc = new StructureDefinitionAccessorR4(cache, sdNoDesc);
        assertFalse(accessorNoDesc.getDescription().isPresent());
    }

    @Test
    public void testGetType_presentAndAbsent() {
        StructureDefinition sd = new StructureDefinition();
        sd.setType("Observation");

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        Optional<String> type = accessor.getType();

        assertTrue(type.isPresent());
        assertEquals("Observation", type.get());

        StructureDefinition sdNoType = new StructureDefinition();
        StructureDefinitionAccessorR4 accessorNoType = new StructureDefinitionAccessorR4(cache, sdNoType);
        assertFalse(accessorNoType.getType().isPresent());
    }

    @Test
    public void testGetBaseDefinition_presentAndAbsent() {
        StructureDefinition sd = new StructureDefinition();
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        Optional<String> base = accessor.getBaseDefinition();

        assertTrue(base.isPresent());
        assertEquals("http://hl7.org/fhir/StructureDefinition/DomainResource", base.get());

        StructureDefinition sdNoBase = new StructureDefinition();
        StructureDefinitionAccessorR4 accessorNoBase = new StructureDefinitionAccessorR4(cache, sdNoBase);
        assertFalse(accessorNoBase.getBaseDefinition().isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Tests for snapshot and differential components
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetSnapshot_presentAndAbsent() {
        // present case
        StructureDefinition sd = new StructureDefinition();
        sd.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent());

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot = accessor.getSnapshot();

        assertTrue("Snapshot should be present when set", snapshot.isPresent());
        assertTrue("Returned accessor should be our dummy implementation",
                snapshot.get() instanceof DummySnapshotAccessor);

        // absent case
        StructureDefinition sdNoSnap = new StructureDefinition();
        StructureDefinitionAccessorR4 accessorNoSnap = new StructureDefinitionAccessorR4(cache, sdNoSnap);
        assertFalse("Snapshot should be empty when not set", accessorNoSnap.getSnapshot().isPresent());
    }

    @Test
    public void testGetDifferential_presentAndAbsent() {
        // present case
        StructureDefinition sd = new StructureDefinition();
        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent());

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);
        Optional<IStructureDefinitionDifferentialComponentAccessor> diff = accessor.getDifferential();

        assertTrue(diff.isPresent());
        assertTrue(diff.get() instanceof DummyDifferentialAccessor);

        // absent case
        StructureDefinition sdNoDiff = new StructureDefinition();
        StructureDefinitionAccessorR4 accessorNoDiff = new StructureDefinitionAccessorR4(cache, sdNoDiff);
        assertFalse(accessorNoDiff.getDifferential().isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Tests for extensions and modifier extensions
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetExtensions_andModifierExtensions() {
        Extension ext1 = new Extension();
        ext1.setUrl("http://example.org/ext1");
        Extension ext2 = new Extension();
        ext2.setUrl("http://example.org/ext2");

        StructureDefinition sd = new StructureDefinition();
        sd.addExtension(ext1);
        sd.addModifierExtension(ext2);

        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        assertEquals("Exactly one regular extension expected", 1, extensions.size());
        assertEquals("Exactly one modifier extension expected", 1, modifierExtensions.size());

        // both should be instances of our dummy accessor
        assertTrue(extensions.get(0) instanceof DummyExtensionAccessor);
        assertTrue(modifierExtensions.get(0) instanceof DummyExtensionAccessor);
    }

    @Test
    public void testGetExtensions_emptyLists() {
        StructureDefinition sd = new StructureDefinition(); // no extensions added
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        assertTrue("Extensions list should be empty when none are added", accessor.getExtensions().isEmpty());
        assertTrue("Modifier extensions list should be empty when none are added",
                accessor.getModifierExtensions().isEmpty());
    }
}
