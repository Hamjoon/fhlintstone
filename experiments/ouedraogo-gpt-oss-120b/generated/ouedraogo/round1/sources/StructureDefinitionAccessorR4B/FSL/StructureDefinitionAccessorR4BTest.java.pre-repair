package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class StructureDefinitionAccessorR4BTest {

    /** Simple stub implementation of {@link IAccessorCache}.  
     *  It returns tiny concrete accessor objects for the few accessor types used
     *  by {@link StructureDefinitionAccessorR4B}. */
    private static class StubAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test.
            throw new UnsupportedOperationException("Not needed for this test");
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

        /** Minimal snapshot accessor – returns an empty immutable list. */
        private static class DummySnapshotAccessor implements IStructureDefinitionSnapshotComponentAccessor {
            @Override
            public ImmutableList<IElementDefinitionAccessor> getElement() {
                return ImmutableList.of();
            }
        }

        /** Minimal differential accessor – returns an empty immutable list. */
        private static class DummyDifferentialAccessor implements IStructureDefinitionDifferentialComponentAccessor {
            @Override
            public ImmutableList<IElementDefinitionAccessor> getElement() {
                return ImmutableList.of();
            }
        }

        /** Minimal extension accessor – does not expose any behaviour needed for the tests. */
        private static class DummyExtensionAccessor implements IExtensionAccessor {
        }
    }

    /** Helper that creates a fully‑populated {@link StructureDefinition} for the positive tests. */
    private StructureDefinition createPopulatedStructureDefinition() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName("TestName");
        sd.setUrl("http://example.org/StructureDefinition/Test");
        sd.setDescription("A test structure definition");
        sd.setType("TestType");
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/Base");

        // Snapshot component
        StructureDefinition.StructureDefinitionSnapshotComponent snapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();
        sd.setSnapshot(snapshot);

        // Differential component
        StructureDefinition.StructureDefinitionDifferentialComponent diff = new StructureDefinition.StructureDefinitionDifferentialComponent();
        sd.setDifferential(diff);

        // Regular extensions
        sd.addExtension(new Extension("http://example.org/ext1", new StringType("value1")));
        sd.addExtension(new Extension("http://example.org/ext2", new StringType("value2")));

        // Modifier extensions
        sd.addModifierExtension(new Extension("http://example.org/modExt1", new StringType("modValue1")));

        return sd;
    }

    @Test
    public void testGetName_presentAndAbsent() {
        StubAccessorCache cache = new StubAccessorCache();

        // present
        StructureDefinition sd = new StructureDefinition();
        sd.setName("MyName");
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(cache, sd);
        Optional<String> name = accessor.getName();
        assertTrue(name.isPresent());
        assertEquals("MyName", name.get());

        // absent
        StructureDefinition sdNoName = new StructureDefinition();
        StructureDefinitionAccessorR4B accessorNoName = new StructureDefinitionAccessorR4B(cache, sdNoName);
        assertFalse(accessorNoName.getName().isPresent());
    }

    @Test
    public void testGetUrl_presentAndAbsent() {
        StubAccessorCache cache = new StubAccessorCache();

        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/url");
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(cache, sd);
        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("http://example.org/url", url.get());

        StructureDefinition sdNoUrl = new StructureDefinition();
        StructureDefinitionAccessorR4B accessorNoUrl = new StructureDefinitionAccessorR4B(cache, sdNoUrl);
        assertFalse(accessorNoUrl.getUrl().isPresent());
    }

    @Test
    public void testGetDescription_presentAndAbsent() {
        StubAccessorCache cache = new StubAccessorCache();

        StructureDefinition sd = new StructureDefinition();
        sd.setDescription("Just a description");
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(cache, sd);
        Optional<String> desc = accessor.getDescription();
        assertTrue(desc.isPresent());
        assertEquals("Just a description", desc.get());

        StructureDefinition sdNoDesc = new StructureDefinition();
        StructureDefinitionAccessorR4B accessorNoDesc = new StructureDefinitionAccessorR4B(cache, sdNoDesc);
        assertFalse(accessorNoDesc.getDescription().isPresent());
    }

    @Test
    public void testGetType_presentAndAbsent() {
        StubAccessorCache cache = new StubAccessorCache();

        StructureDefinition sd = new StructureDefinition();
        sd.setType("Patient");
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(cache, sd);
        Optional<String> type = accessor.getType();
        assertTrue(type.isPresent());
        assertEquals("Patient", type.get());

        StructureDefinition sdNoType = new StructureDefinition();
        StructureDefinitionAccessorR4B accessorNoType = new StructureDefinitionAccessorR4B(cache, sdNoType);
        assertFalse(accessorNoType.getType().isPresent());
    }

    @Test
    public void testGetBaseDefinition_presentAndAbsent() {
        StubAccessorCache cache = new StubAccessorCache();

        StructureDefinition sd = new StructureDefinition();
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/Base");
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(cache, sd);
        Optional<String> base = accessor.getBaseDefinition();
        assertTrue(base.isPresent());
        assertEquals("http://hl7.org/fhir/StructureDefinition/Base", base.get());

        StructureDefinition sdNoBase = new StructureDefinition();
        StructureDefinitionAccessorR4B accessorNoBase = new StructureDefinitionAccessorR4B(cache, sdNoBase);
        assertFalse(accessorNoBase.getBaseDefinition().isPresent());
    }

    @Test
    public void testGetSnapshot_presentAndAbsent() {
        StubAccessorCache cache = new StubAccessorCache();

        // present
        StructureDefinition sd = new StructureDefinition();
        StructureDefinition.StructureDefinitionSnapshotComponent snapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();
        sd.setSnapshot(snapshot);
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(cache, sd);
        Optional<IStructureDefinitionSnapshotComponentAccessor> optSnap = accessor.getSnapshot();
        assertTrue(optSnap.isPresent());
        assertTrue(optSnap.get() instanceof StubAccessorCache.DummySnapshotAccessor);

        // absent
        StructureDefinition sdNoSnap = new StructureDefinition();
        StructureDefinitionAccessorR4B accessorNoSnap = new StructureDefinitionAccessorR4B(cache, sdNoSnap);
        assertFalse(accessorNoSnap.getSnapshot().isPresent());
    }

    @Test
    public void testGetDifferential_presentAndAbsent() {
        StubAccessorCache cache = new StubAccessorCache();

        // present
        StructureDefinition sd = new StructureDefinition();
        StructureDefinition.StructureDefinitionDifferentialComponent diff = new StructureDefinition.StructureDefinitionDifferentialComponent();
        sd.setDifferential(diff);
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(cache, sd);
        Optional<IStructureDefinitionDifferentialComponentAccessor> optDiff = accessor.getDifferential();
        assertTrue(optDiff.isPresent());
        assertTrue(optDiff.get() instanceof StubAccessorCache.DummyDifferentialAccessor);

        // absent
        StructureDefinition sdNoDiff = new StructureDefinition();
        StructureDefinitionAccessorR4B accessorNoDiff = new StructureDefinitionAccessorR4B(cache, sdNoDiff);
        assertFalse(accessorNoDiff.getDifferential().isPresent());
    }

    @Test
    public void testGetExtensions_andModifierExtensions() {
        StubAccessorCache cache = new StubAccessorCache();

        StructureDefinition sd = new StructureDefinition();
        // two normal extensions
        sd.addExtension(new Extension("http://example.org/extA", new StringType("A")));
        sd.addExtension(new Extension("http://example.org/extB", new StringType("B")));
        // one modifier extension
        sd.addModifierExtension(new Extension("http://example.org/modExtX", new StringType("X")));

        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(cache, sd);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertEquals(2, extensions.size());
        for (IExtensionAccessor extAcc : extensions) {
            assertTrue(extAcc instanceof StubAccessorCache.DummyExtensionAccessor);
        }

        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();
        assertEquals(1, modifierExtensions.size());
        assertTrue(modifierExtensions.get(0) instanceof StubAccessorCache.DummyExtensionAccessor);
    }

    @Test
    public void testCombinedScenario_allFieldsSet() {
        StubAccessorCache cache = new StubAccessorCache();
        StructureDefinition sd = createPopulatedStructureDefinition();

        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(cache, sd);

        // Verify all simple optionals are present and correct
        assertEquals(Optional.of("TestName"), accessor.getName());
        assertEquals(Optional.of("http://example.org/StructureDefinition/Test"), accessor.getUrl());
        assertEquals(Optional.of("A test structure definition"), accessor.getDescription());
        assertEquals(Optional.of("TestType"), accessor.getType());
        assertEquals(Optional.of("http://hl7.org/fhir/StructureDefinition/Base"), accessor.getBaseDefinition());

        // Snapshot & Differential presence
        assertTrue(accessor.getSnapshot().isPresent());
        assertTrue(accessor.getDifferential().isPresent());

        // Extensions
        assertEquals(2, accessor.getExtensions().size());
        assertEquals(1, accessor.getModifierExtensions().size());
    }
}
