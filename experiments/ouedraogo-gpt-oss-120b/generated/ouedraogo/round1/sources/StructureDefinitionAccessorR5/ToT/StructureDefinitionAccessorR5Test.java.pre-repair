package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.Optional;

import static org.junit.Assert.*;

public class StructureDefinitionAccessorR5Test {

    /**
     * Simple {@link IAccessorCache} implementation that returns a dynamic proxy for any requested accessor type.
     * The proxy returns {@code null} (or the primitive default) for every method invocation.
     * This satisfies the contract of the accessor cache without pulling in any concrete library implementations.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null; // not used in the tests
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // Create a proxy that implements the requested accessor interface.
            Object proxy = Proxy.newProxyInstance(
                    accessorType.getClassLoader(),
                    new Class[]{accessorType},
                    (p, method, args) -> {
                        Class<?> ret = method.getReturnType();
                        if (ret.isPrimitive()) {
                            if (ret.equals(boolean.class)) return false;
                            if (ret.equals(byte.class)) return (byte) 0;
                            if (ret.equals(short.class)) return (short) 0;
                            if (ret.equals(int.class)) return 0;
                            if (ret.equals(long.class)) return 0L;
                            if (ret.equals(float.class)) return 0f;
                            if (ret.equals(double.class)) return 0d;
                            if (ret.equals(char.class)) return '\0';
                        }
                        return null;
                    });
            return accessorType.cast(proxy);
        }
    }

    /** Helper to build a fresh accessor with a fresh cache for each test. */
    private StructureDefinitionAccessorR5 createAccessor(StructureDefinition sd) {
        return new StructureDefinitionAccessorR5(new SimpleAccessorCache(), sd);
    }

    /* ---------- Tests for primitive string properties ---------- */

    @Test
    public void testGetName_present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName("TestName");
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        Optional<String> name = accessor.getName();
        assertTrue(name.isPresent());
        assertEquals("TestName", name.get());
    }

    @Test
    public void testGetName_absent() {
        StructureDefinition sd = new StructureDefinition(); // no name set
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        assertFalse(accessor.getName().isPresent());
    }

    @Test
    public void testGetUrl_present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/fhir/StructureDefinition/Test");
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/Test", url.get());
    }

    @Test
    public void testGetUrl_absent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        assertFalse(accessor.getUrl().isPresent());
    }

    @Test
    public void testGetDescription_present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setDescription("A test description");
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        Optional<String> desc = accessor.getDescription();
        assertTrue(desc.isPresent());
        assertEquals("A test description", desc.get());
    }

    @Test
    public void testGetDescription_absent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        assertFalse(accessor.getDescription().isPresent());
    }

    @Test
    public void testGetType_present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setType("Patient");
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        Optional<String> type = accessor.getType();
        assertTrue(type.isPresent());
        assertEquals("Patient", type.get());
    }

    @Test
    public void testGetType_absent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        assertFalse(accessor.getType().isPresent());
    }

    @Test
    public void testGetBaseDefinition_present() {
        StructureDefinition sd = new StructureDefinition();
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        Optional<String> base = accessor.getBaseDefinition();
        assertTrue(base.isPresent());
        assertEquals("http://hl7.org/fhir/StructureDefinition/DomainResource", base.get());
    }

    @Test
    public void testGetBaseDefinition_absent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        assertFalse(accessor.getBaseDefinition().isPresent());
    }

    /* ---------- Tests for Snapshot & Differential ---------- */

    @Test
    public void testGetSnapshot_present() {
        StructureDefinition sd = new StructureDefinition();
        // Initialise a snapshot component (the concrete class name in R5 is SnapshotComponent)
        StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        sd.setSnapshot(snapshot);

        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        Optional<IStructureDefinitionSnapshotComponentAccessor> opt = accessor.getSnapshot();
        assertTrue(opt.isPresent());
        assertTrue(opt.get() instanceof IStructureDefinitionSnapshotComponentAccessor);
    }

    @Test
    public void testGetSnapshot_absent() {
        StructureDefinition sd = new StructureDefinition(); // no snapshot set
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        assertFalse(accessor.getSnapshot().isPresent());
    }

    @Test
    public void testGetDifferential_present() {
        StructureDefinition sd = new StructureDefinition();
        // Initialise a differential component (the concrete class name in R5 is DifferentialComponent)
        StructureDefinition.DifferentialComponent diff = new StructureDefinition.DifferentialComponent();
        sd.setDifferential(diff);

        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        Optional<IStructureDefinitionDifferentialComponentAccessor> opt = accessor.getDifferential();
        assertTrue(opt.isPresent());
        assertTrue(opt.get() instanceof IStructureDefinitionDifferentialComponentAccessor);
    }

    @Test
    public void testGetDifferential_absent() {
        StructureDefinition sd = new StructureDefinition(); // no differential set
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        assertFalse(accessor.getDifferential().isPresent());
    }

    /* ---------- Tests for Extensions ---------- */

    @Test
    public void testGetExtensions_multiple() {
        StructureDefinition sd = new StructureDefinition();
        sd.addExtension(new Extension("http://example.org/ext1", null));
        sd.addExtension(new Extension("http://example.org/ext2", null));

        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertEquals(2, extensions.size());
        for (IExtensionAccessor extAcc : extensions) {
            assertNotNull(extAcc);
            assertTrue(extAcc instanceof IExtensionAccessor);
        }

        // Verify immutability
        try {
            extensions.add(null);
            fail("ImmutableList should throw UnsupportedOperationException on add()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetExtensions_empty() {
        StructureDefinition sd = new StructureDefinition(); // no extensions added
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertTrue(extensions.isEmpty());
    }

    @Test
    public void testGetModifierExtensions_multiple() {
        StructureDefinition sd = new StructureDefinition();
        sd.addModifierExtension(new Extension("http://example.org/mod1", null));
        sd.addModifierExtension(new Extension("http://example.org/mod2", null));

        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        ImmutableList<IExtensionAccessor> mods = accessor.getModifierExtensions();
        assertEquals(2, mods.size());
        for (IExtensionAccessor modAcc : mods) {
            assertNotNull(modAcc);
            assertTrue(modAcc instanceof IExtensionAccessor);
        }

        // Verify immutability
        try {
            mods.remove(0);
            fail("ImmutableList should throw UnsupportedOperationException on remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetModifierExtensions_empty() {
        StructureDefinition sd = new StructureDefinition(); // no modifier extensions
        StructureDefinitionAccessorR5 accessor = createAccessor(sd);

        ImmutableList<IExtensionAccessor> mods = accessor.getModifierExtensions();
        assertTrue(mods.isEmpty());
    }
}
