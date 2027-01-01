package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class StructureDefinitionAccessorR5Test {

    /** Simple stub cache that returns dummy accessors based on the requested type. */
    private static class StubAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // generic fallback – return a plain IAccessor implementation
            return new IAccessor() { };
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
                // return a dummy accessor that remembers the wrapped Extension
                return (T) new DummyExtensionAccessor((Extension) modelObject);
            }
            // fallback – plain accessor
            return (T) new IAccessor() { };
        }
    }

    /** Dummy implementation of the snapshot accessor – returns an empty element list. */
    private static class DummySnapshotAccessor implements IStructureDefinitionSnapshotComponentAccessor {
        @Override
        public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.of();
        }
    }

    /** Dummy implementation of the differential accessor – returns an empty element list. */
    private static class DummyDifferentialAccessor implements IStructureDefinitionDifferentialComponentAccessor {
        @Override
        public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.of();
        }
    }

    /** Dummy implementation of the extension accessor – stores the wrapped Extension for verification. */
    private static class DummyExtensionAccessor implements IExtensionAccessor {
        private final Extension wrapped;

        DummyExtensionAccessor(Extension wrapped) {
            this.wrapped = wrapped;
        }

        Extension getWrapped() {
            return wrapped;
        }
    }

    /** Helper to create a minimal StructureDefinition with the requested fields set. */
    private StructureDefinition createStructureDefinition(
            String name,
            String url,
            String description,
            String type,
            String baseDefinition,
            StructureDefinition.StructureDefinitionSnapshotComponent snapshot,
            StructureDefinition.StructureDefinitionDifferentialComponent differential,
            ImmutableList<Extension> extensions,
            ImmutableList<Extension> modifierExtensions) {

        StructureDefinition sd = new StructureDefinition();

        if (name != null) sd.setName(name);
        if (url != null) sd.setUrl(url);
        if (description != null) sd.setDescription(description);
        if (type != null) sd.setType(type);
        if (baseDefinition != null) sd.setBaseDefinition(baseDefinition);
        if (snapshot != null) sd.setSnapshot(snapshot);
        if (differential != null) sd.setDifferential(differential);

        if (extensions != null) {
            extensions.forEach(sd::addExtension);
        }
        if (modifierExtensions != null) {
            modifierExtensions.forEach(sd::addModifierExtension);
        }
        return sd;
    }

    @Test
    public void testGetName_presentAndAbsent() {
        IAccessorCache cache = new StubAccessorCache();

        StructureDefinition withName = createStructureDefinition("MyName", null, null, null, null,
                null, null, null, null);
        StructureDefinitionAccessorR5 accessorWith = new StructureDefinitionAccessorR5(cache, withName);
        assertTrue(accessorWith.getName().isPresent());
        assertEquals("MyName", accessorWith.getName().get());

        StructureDefinition withoutName = createStructureDefinition(null, null, null, null, null,
                null, null, null, null);
        StructureDefinitionAccessorR5 accessorWithout = new StructureDefinitionAccessorR5(cache, withoutName);
        assertFalse(accessorWithout.getName().isPresent());
    }

    @Test
    public void testGetUrl_presentAndAbsent() {
        IAccessorCache cache = new StubAccessorCache();

        StructureDefinition withUrl = createStructureDefinition(null, "http://example.org/StructureDefinition/foo",
                null, null, null, null, null, null, null);
        StructureDefinitionAccessorR5 accessor = new StructureDefinitionAccessorR5(cache, withUrl);
        assertTrue(accessor.getUrl().isPresent());
        assertEquals("http://example.org/StructureDefinition/foo", accessor.getUrl().get());

        StructureDefinition withoutUrl = createStructureDefinition(null, null, null, null, null,
                null, null, null, null);
        StructureDefinitionAccessorR5 accessor2 = new StructureDefinitionAccessorR5(cache, withoutUrl);
        assertFalse(accessor2.getUrl().isPresent());
    }

    @Test
    public void testGetDescription_presentAndAbsent() {
        IAccessorCache cache = new StubAccessorCache();

        StructureDefinition withDesc = createStructureDefinition(null, null, "A description",
                null, null, null, null, null, null);
        StructureDefinitionAccessorR5 accessor = new StructureDefinitionAccessorR5(cache, withDesc);
        assertTrue(accessor.getDescription().isPresent());
        assertEquals("A description", accessor.getDescription().get());

        StructureDefinition withoutDesc = createStructureDefinition(null, null, null,
                null, null, null, null, null, null);
        StructureDefinitionAccessorR5 accessor2 = new StructureDefinitionAccessorR5(cache, withoutDesc);
        assertFalse(accessor2.getDescription().isPresent());
    }

    @Test
    public void testGetType_presentAndAbsent() {
        IAccessorCache cache = new StubAccessorCache();

        StructureDefinition withType = createStructureDefinition(null, null, null, "Observation",
                null, null, null, null, null);
        StructureDefinitionAccessorR5 accessor = new StructureDefinitionAccessorR5(cache, withType);
        assertTrue(accessor.getType().isPresent());
        assertEquals("Observation", accessor.getType().get());

        StructureDefinition withoutType = createStructureDefinition(null, null, null, null,
                null, null, null, null, null);
        StructureDefinitionAccessorR5 accessor2 = new StructureDefinitionAccessorR5(cache, withoutType);
        assertFalse(accessor2.getType().isPresent());
    }

    @Test
    public void testGetBaseDefinition_presentAndAbsent() {
        IAccessorCache cache = new StubAccessorCache();

        StructureDefinition withBase = createStructureDefinition(null, null, null, null,
                "http://hl7.org/fhir/StructureDefinition/Base", null, null, null, null);
        StructureDefinitionAccessorR5 accessor = new StructureDefinitionAccessorR5(cache, withBase);
        assertTrue(accessor.getBaseDefinition().isPresent());
        assertEquals("http://hl7.org/fhir/StructureDefinition/Base", accessor.getBaseDefinition().get());

        StructureDefinition withoutBase = createStructureDefinition(null, null, null, null,
                null, null, null, null, null);
        StructureDefinitionAccessorR5 accessor2 = new StructureDefinitionAccessorR5(cache, withoutBase);
        assertFalse(accessor2.getBaseDefinition().isPresent());
    }

    @Test
    public void testGetSnapshot_presentAndAbsent() {
        IAccessorCache cache = new StubAccessorCache();

        // Build a snapshot component (can be empty – we only care that hasSnapshot() returns true)
        StructureDefinition.StructureDefinitionSnapshotComponent snapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();

        StructureDefinition withSnapshot = createStructureDefinition(null, null, null, null,
                null, snapshot, null, null, null);
        StructureDefinitionAccessorR5 accessor = new StructureDefinitionAccessorR5(cache, withSnapshot);
        Optional<IStructureDefinitionSnapshotComponentAccessor> opt = accessor.getSnapshot();
        assertTrue(opt.isPresent());
        assertTrue(opt.get() instanceof DummySnapshotAccessor);

        StructureDefinition withoutSnapshot = createStructureDefinition(null, null, null, null,
                null, null, null, null, null);
        StructureDefinitionAccessorR5 accessor2 = new StructureDefinitionAccessorR5(cache, withoutSnapshot);
        assertFalse(accessor2.getSnapshot().isPresent());
    }

    @Test
    public void testGetDifferential_presentAndAbsent() {
        IAccessorCache cache = new StubAccessorCache();

        StructureDefinition.StructureDefinitionDifferentialComponent diff = new StructureDefinition.StructureDefinitionDifferentialComponent();

        StructureDefinition withDiff = createStructureDefinition(null, null, null, null,
                null, null, diff, null, null);
        StructureDefinitionAccessorR5 accessor = new StructureDefinitionAccessorR5(cache, withDiff);
        Optional<IStructureDefinitionDifferentialComponentAccessor> opt = accessor.getDifferential();
        assertTrue(opt.isPresent());
        assertTrue(opt.get() instanceof DummyDifferentialAccessor);

        StructureDefinition withoutDiff = createStructureDefinition(null, null, null, null,
                null, null, null, null, null);
        StructureDefinitionAccessorR5 accessor2 = new StructureDefinitionAccessorR5(cache, withoutDiff);
        assertFalse(accessor2.getDifferential().isPresent());
    }

    @Test
    public void testGetExtensions_andModifierExtensions() {
        IAccessorCache cache = new StubAccessorCache();

        Extension ext1 = new Extension("http://example.org/ext1", "value1");
        Extension ext2 = new Extension("http://example.org/ext2", "value2");
        Extension modExt1 = new Extension("http://example.org/mod1", "modValue1");

        StructureDefinition sd = createStructureDefinition(null, null, null, null,
                null, null, null,
                ImmutableList.of(ext1, ext2),
                ImmutableList.of(modExt1));

        StructureDefinitionAccessorR5 accessor = new StructureDefinitionAccessorR5(cache, sd);

        // Verify normal extensions
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertEquals(2, extensions.size());
        // The stub cache returns a DummyExtensionAccessor for each Extension; we can verify that the wrapped
        // Extension instance is the same as the one we added.
        DummyExtensionAccessor dummy0 = (DummyExtensionAccessor) extensions.get(0);
        DummyExtensionAccessor dummy1 = (DummyExtensionAccessor) extensions.get(1);
        assertSame(ext1, dummy0.getWrapped());
        assertSame(ext2, dummy1.getWrapped());

        // Verify modifier extensions
        ImmutableList<IExtensionAccessor> modExtensions = accessor.getModifierExtensions();
        assertEquals(1, modExtensions.size());
        DummyExtensionAccessor dummyMod = (DummyExtensionAccessor) modExtensions.get(0);
        assertSame(modExt1, dummyMod.getWrapped());
    }

    @Test
    public void testGetExtensions_emptyLists() {
        IAccessorCache cache = new StubAccessorCache();

        StructureDefinition sd = createStructureDefinition(null, null, null, null,
                null, null, null,
                ImmutableList.of(),
                ImmutableList.of());

        StructureDefinitionAccessorR5 accessor = new StructureDefinitionAccessorR5(cache, sd);

        assertTrue(accessor.getExtensions().isEmpty());
        assertTrue(accessor.getModifierExtensions().isEmpty());
    }
}
