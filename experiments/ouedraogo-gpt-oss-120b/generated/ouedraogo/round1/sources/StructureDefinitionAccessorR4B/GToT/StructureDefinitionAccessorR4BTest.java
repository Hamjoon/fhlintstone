package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class StructureDefinitionAccessorR4BTest {

    /* ----------------------------------------------------------------------
     * Simple stub implementations used by the tests.
     * ---------------------------------------------------------------------- */

    /** Minimal implementation of IStructureDefinitionSnapshotComponentAccessor. */
    private static class SimpleSnapshotAccessor implements IStructureDefinitionSnapshotComponentAccessor {
        @Override
        public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.of();
        }
    }

    /** Minimal implementation of IStructureDefinitionDifferentialComponentAccessor. */
    private static class SimpleDifferentialAccessor implements IStructureDefinitionDifferentialComponentAccessor {
        @Override
        public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.of();
        }
    }

    /** Minimal implementation of IExtensionAccessor. */
    private static class SimpleExtensionAccessor implements IExtensionAccessor {
        // No behaviour needed for the current tests.
    }

    /**
     * A very small {@link IAccessorCache} that records the last call to {@code getAccessor}
     * and returns simple stub accessor instances based on the requested accessor type.
     */
    private static class RecordingAccessorCache implements IAccessorCache {
        Object lastObject;
        Class<?> lastClass;

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current test suite.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.lastObject = modelObject;
            this.lastClass = accessorType;
            if (accessorType == IStructureDefinitionSnapshotComponentAccessor.class) {
                return (T) new SimpleSnapshotAccessor();
            } else if (accessorType == IStructureDefinitionDifferentialComponentAccessor.class) {
                return (T) new SimpleDifferentialAccessor();
            } else if (accessorType == IExtensionAccessor.class) {
                return (T) new SimpleExtensionAccessor();
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /* ----------------------------------------------------------------------
     * Helper method to create a fresh accessor together with a recording cache.
     * ---------------------------------------------------------------------- */
    private static class AccessorUnderTest {
        final RecordingAccessorCache cache = new RecordingAccessorCache();
        final StructureDefinition structureDefinition = new StructureDefinition();
        final StructureDefinitionAccessorR4B accessor;

        AccessorUnderTest() {
            accessor = new StructureDefinitionAccessorR4B(cache, structureDefinition);
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for getName()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetName_Present() {
        AccessorUnderTest uut = new AccessorUnderTest();
        uut.structureDefinition.setName("MyStructure");
        Optional<String> result = uut.accessor.getName();
        assertTrue(result.isPresent());
        assertEquals("MyStructure", result.get());
    }

    @Test
    public void testGetName_Absent() {
        AccessorUnderTest uut = new AccessorUnderTest(); // name not set
        Optional<String> result = uut.accessor.getName();
        assertFalse(result.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Tests for getUrl()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetUrl_Present() {
        AccessorUnderTest uut = new AccessorUnderTest();
        uut.structureDefinition.setUrl("http://example.org/fhir/StructureDefinition/MyStructure");
        Optional<String> result = uut.accessor.getUrl();
        assertTrue(result.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/MyStructure", result.get());
    }

    @Test
    public void testGetUrl_Absent() {
        AccessorUnderTest uut = new AccessorUnderTest();
        Optional<String> result = uut.accessor.getUrl();
        assertFalse(result.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Tests for getDescription()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetDescription_Present() {
        AccessorUnderTest uut = new AccessorUnderTest();
        uut.structureDefinition.setDescription("A test structure definition");
        Optional<String> result = uut.accessor.getDescription();
        assertTrue(result.isPresent());
        assertEquals("A test structure definition", result.get());
    }

    @Test
    public void testGetDescription_Absent() {
        AccessorUnderTest uut = new AccessorUnderTest();
        Optional<String> result = uut.accessor.getDescription();
        assertFalse(result.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Tests for getType()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetType_Present() {
        AccessorUnderTest uut = new AccessorUnderTest();
        uut.structureDefinition.setType("Observation");
        Optional<String> result = uut.accessor.getType();
        assertTrue(result.isPresent());
        assertEquals("Observation", result.get());
    }

    @Test
    public void testGetType_Absent() {
        AccessorUnderTest uut = new AccessorUnderTest();
        Optional<String> result = uut.accessor.getType();
        assertFalse(result.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Tests for getBaseDefinition()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetBaseDefinition_Present() {
        AccessorUnderTest uut = new AccessorUnderTest();
        uut.structureDefinition.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");
        Optional<String> result = uut.accessor.getBaseDefinition();
        assertTrue(result.isPresent());
        assertEquals("http://hl7.org/fhir/StructureDefinition/DomainResource", result.get());
    }

    @Test
    public void testGetBaseDefinition_Absent() {
        AccessorUnderTest uut = new AccessorUnderTest();
        Optional<String> result = uut.accessor.getBaseDefinition();
        assertFalse(result.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Tests for getSnapshot()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetSnapshot_Present() {
        AccessorUnderTest uut = new AccessorUnderTest();
        // Initialise snapshot component (the FHIR model creates it lazily when setSnapshot is called)
        StructureDefinition.StructureDefinitionSnapshotComponent snapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();
        uut.structureDefinition.setSnapshot(snapshot);

        Optional<IStructureDefinitionSnapshotComponentAccessor> opt = uut.accessor.getSnapshot();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get());

        // Verify that the cache received the correct object and accessor type
        assertSame(snapshot, uut.cache.lastObject);
        assertEquals(IStructureDefinitionSnapshotComponentAccessor.class, uut.cache.lastClass);
    }

    @Test
    public void testGetSnapshot_Absent() {
        AccessorUnderTest uut = new AccessorUnderTest(); // no snapshot set
        Optional<IStructureDefinitionSnapshotComponentAccessor> opt = uut.accessor.getSnapshot();
        assertFalse(opt.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Tests for getDifferential()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetDifferential_Present() {
        AccessorUnderTest uut = new AccessorUnderTest();
        StructureDefinition.StructureDefinitionDifferentialComponent diff = new StructureDefinition.StructureDefinitionDifferentialComponent();
        uut.structureDefinition.setDifferential(diff);

        Optional<IStructureDefinitionDifferentialComponentAccessor> opt = uut.accessor.getDifferential();
        assertTrue(opt.isPresent());
        assertNotNull(opt.get());

        // Verify cache interaction
        assertSame(diff, uut.cache.lastObject);
        assertEquals(IStructureDefinitionDifferentialComponentAccessor.class, uut.cache.lastClass);
    }

    @Test
    public void testGetDifferential_Absent() {
        AccessorUnderTest uut = new AccessorUnderTest(); // no differential set
        Optional<IStructureDefinitionDifferentialComponentAccessor> opt = uut.accessor.getDifferential();
        assertFalse(opt.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Tests for getExtensions()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetExtensions_Empty() {
        AccessorUnderTest uut = new AccessorUnderTest(); // no extensions added
        ImmutableList<IExtensionAccessor> list = uut.accessor.getExtensions();
        assertNotNull(list);
        assertTrue(list.isEmpty());
    }

    @Test
    public void testGetExtensions_Multiple() {
        AccessorUnderTest uut = new AccessorUnderTest();
        // Add two extensions to the StructureDefinition
        Extension ext1 = new Extension();
        ext1.setUrl("http://example.org/ext1");
        Extension ext2 = new Extension();
        ext2.setUrl("http://example.org/ext2");
        uut.structureDefinition.addExtension(ext1);
        uut.structureDefinition.addExtension(ext2);

        ImmutableList<IExtensionAccessor> list = uut.accessor.getExtensions();
        assertNotNull(list);
        assertEquals(2, list.size());

        // Verify that the cache was called for each extension (last call will be for ext2)
        assertSame(ext2, uut.cache.lastObject);
        assertEquals(IExtensionAccessor.class, uut.cache.lastClass);
    }

    /* ----------------------------------------------------------------------
     * Tests for getModifierExtensions()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetModifierExtensions_Empty() {
        AccessorUnderTest uut = new AccessorUnderTest(); // no modifier extensions
        ImmutableList<IExtensionAccessor> list = uut.accessor.getModifierExtensions();
        assertNotNull(list);
        assertTrue(list.isEmpty());
    }

    @Test
    public void testGetModifierExtensions_Multiple() {
        AccessorUnderTest uut = new AccessorUnderTest();
        // Add two modifier extensions
        Extension mod1 = new Extension();
        mod1.setUrl("http://example.org/mod1");
        Extension mod2 = new Extension();
        mod2.setUrl("http://example.org/mod2");
        uut.structureDefinition.addModifierExtension(mod1);
        uut.structureDefinition.addModifierExtension(mod2);

        ImmutableList<IExtensionAccessor> list = uut.accessor.getModifierExtensions();
        assertNotNull(list);
        assertEquals(2, list.size());

        // Verify cache received the last modifier extension
        assertSame(mod2, uut.cache.lastObject);
        assertEquals(IExtensionAccessor.class, uut.cache.lastClass);
    }

    /* ----------------------------------------------------------------------
     * Edge‑case tests – empty strings and null‑like behaviour.
     * ---------------------------------------------------------------------- */
    @Test
    public void testEmptyStringFieldsAreTreatedAsAbsent() {
        AccessorUnderTest uut = new AccessorUnderTest();
        // The FHIR model treats empty strings as "not set"
        uut.structureDefinition.setName("");
        uut.structureDefinition.setUrl("");
        uut.structureDefinition.setDescription("");
        uut.structureDefinition.setType("");
        uut.structureDefinition.setBaseDefinition("");

        assertFalse(uut.accessor.getName().isPresent());
        assertFalse(uut.accessor.getUrl().isPresent());
        assertFalse(uut.accessor.getDescription().isPresent());
        assertFalse(uut.accessor.getType().isPresent());
        assertFalse(uut.accessor.getBaseDefinition().isPresent());
    }

    @Test
    public void testConstructor_NullCacheOrStructureDefinition() {
        // The class does not guard against null arguments; passing null should lead
        // to a NullPointerException when a method is invoked that relies on the cache
        // or the wrapped StructureDefinition.
        try {
            new StructureDefinitionAccessorR4B(null, new StructureDefinition());
            fail("Expected NullPointerException because cache is null");
        } catch (NullPointerException expected) {
            // expected
        }

        try {
            new StructureDefinitionAccessorR4B(new RecordingAccessorCache(), null);
            fail("Expected NullPointerException because StructureDefinition is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
