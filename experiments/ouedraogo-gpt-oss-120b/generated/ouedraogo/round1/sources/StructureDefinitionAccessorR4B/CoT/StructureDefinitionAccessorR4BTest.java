package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StructureDefinitionAccessorR4BTest {

    /** ----------------------------------------------------------------------
     *  Simple stub implementations of the accessor interfaces used by the
     *  StructureDefinitionAccessorR4B.  They provide just enough behaviour for
     *  the tests – the real library would return rich wrapper objects.
     *  ------------------------------------------------------------------- */
    private static class DummyExtensionAccessor implements IExtensionAccessor {
        private final Extension ext;
        DummyExtensionAccessor(Extension ext) { this.ext = ext; }
    }

    private static class DummySnapshotAccessor implements IStructureDefinitionSnapshotComponentAccessor {
        private final StructureDefinition.StructureDefinitionSnapshotComponent comp;
        DummySnapshotAccessor(StructureDefinition.StructureDefinitionSnapshotComponent comp) {
            this.comp = comp;
        }
        @Override public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.of(); // not needed for current tests
        }
    }

    private static class DummyDifferentialAccessor implements IStructureDefinitionDifferentialComponentAccessor {
        private final StructureDefinition.StructureDefinitionDifferentialComponent comp;
        DummyDifferentialAccessor(StructureDefinition.StructureDefinitionDifferentialComponent comp) {
            this.comp = comp;
        }
        @Override public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.of(); // not needed for current tests
        }
    }

    /** ----------------------------------------------------------------------
     *  Very small, deterministic implementation of IAccessorCache used by the
     *  tests.  It returns the appropriate dummy accessor based on the requested
     *  type, or null if the type is unknown (which should never happen in the
     *  current test suite).
     *  ------------------------------------------------------------------- */
    private static class SimpleAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by StructureDefinitionAccessorR4B
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IExtensionAccessor.class) {
                return (T) new DummyExtensionAccessor((Extension) modelObject);
            }
            if (accessorType == IStructureDefinitionSnapshotComponentAccessor.class) {
                return (T) new DummySnapshotAccessor(
                        (StructureDefinition.StructureDefinitionSnapshotComponent) modelObject);
            }
            if (accessorType == IStructureDefinitionDifferentialComponentAccessor.class) {
                return (T) new DummyDifferentialAccessor(
                        (StructureDefinition.StructureDefinitionDifferentialComponent) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /** ----------------------------------------------------------------------
     *  Helper to build a fully‑populated StructureDefinition instance.
     *  ------------------------------------------------------------------- */
    private StructureDefinition buildFullStructureDefinition() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName("TestName");
        sd.setUrl("http://example.org/StructureDefinition/Test");
        sd.setDescription("A test StructureDefinition");
        sd.setType("TestType");
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/Base");

        // Snapshot component
        StructureDefinition.StructureDefinitionSnapshotComponent snapshot =
                new StructureDefinition.StructureDefinitionSnapshotComponent();
        sd.setSnapshot(snapshot);

        // Differential component
        StructureDefinition.StructureDefinitionDifferentialComponent diff =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        sd.setDifferential(diff);

        // Extensions
        sd.addExtension(new Extension("http://example.org/ext1"));
        sd.addExtension(new Extension("http://example.org/ext2"));

        // Modifier extensions
        sd.addModifierExtension(new Extension("http://example.org/modExt1"));
        sd.addModifierExtension(new Extension("http://example.org/modExt2"));

        return sd;
    }

    /** ----------------------------------------------------------------------
     *  Public method list (extracted from the class under test):
     *
     *  public StructureDefinitionAccessorR4B(IAccessorCache cache,
     *                                        StructureDefinition structureDefinition)
     *  public Optional<String> getName()
     *  public Optional<String> getUrl()
     *  public Optional<String> getDescription()
     *  public Optional<String> getType()
     *  public Optional<String> getBaseDefinition()
     *  public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot()
     *  public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential()
     *  public ImmutableList<IExtensionAccessor> getExtensions()
     *  public ImmutableList<IExtensionAccessor> getModifierExtensions()
     *  ------------------------------------------------------------------- */

    /** ---------------------------  BASIC FUNCTIONALITY --------------------------- */

    @Test
    public void testGetName_present() {
        StructureDefinition sd = buildFullStructureDefinition();
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        Optional<String> name = accessor.getName();
        assertTrue(name.isPresent());
        assertEquals("TestName", name.get());
    }

    @Test
    public void testGetName_absent() {
        StructureDefinition sd = new StructureDefinition(); // no name set
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        assertFalse(accessor.getName().isPresent());
    }

    @Test
    public void testGetUrl_present() {
        StructureDefinition sd = buildFullStructureDefinition();
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        assertThat(accessor.getUrl().orElse(null), is("http://example.org/StructureDefinition/Test"));
    }

    @Test
    public void testGetUrl_absent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        assertFalse(accessor.getUrl().isPresent());
    }

    @Test
    public void testGetDescription_present() {
        StructureDefinition sd = buildFullStructureDefinition();
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        assertEquals(Optional.of("A test StructureDefinition"), accessor.getDescription());
    }

    @Test
    public void testGetDescription_absent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        assertFalse(accessor.getDescription().isPresent());
    }

    @Test
    public void testGetType_present() {
        StructureDefinition sd = buildFullStructureDefinition();
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        assertEquals(Optional.of("TestType"), accessor.getType());
    }

    @Test
    public void testGetType_absent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        assertFalse(accessor.getType().isPresent());
    }

    @Test
    public void testGetBaseDefinition_present() {
        StructureDefinition sd = buildFullStructureDefinition();
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        assertEquals(Optional.of("http://hl7.org/fhir/StructureDefinition/Base"),
                accessor.getBaseDefinition());
    }

    @Test
    public void testGetBaseDefinition_absent() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        assertFalse(accessor.getBaseDefinition().isPresent());
    }

    @Test
    public void testGetSnapshot_present() {
        StructureDefinition sd = buildFullStructureDefinition();
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshotOpt = accessor.getSnapshot();
        assertTrue(snapshotOpt.isPresent());
        assertThat(snapshotOpt.get(), instanceOf(IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    public void testGetSnapshot_absent() {
        StructureDefinition sd = new StructureDefinition(); // no snapshot set
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        assertFalse(accessor.getSnapshot().isPresent());
    }

    @Test
    public void testGetDifferential_present() {
        StructureDefinition sd = buildFullStructureDefinition();
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        Optional<IStructureDefinitionDifferentialComponentAccessor> diffOpt = accessor.getDifferential();
        assertTrue(diffOpt.isPresent());
        assertThat(diffOpt.get(), instanceOf(IStructureDefinitionDifferentialComponentAccessor.class));
    }

    @Test
    public void testGetDifferential_absent() {
        StructureDefinition sd = new StructureDefinition(); // no differential set
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        assertFalse(accessor.getDifferential().isPresent());
    }

    @Test
    public void testGetExtensions_multiple() {
        StructureDefinition sd = buildFullStructureDefinition(); // adds 2 extensions
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertThat(extensions, hasSize(2));
        for (IExtensionAccessor extAcc : extensions) {
            assertThat(extAcc, instanceOf(IExtensionAccessor.class));
        }
    }

    @Test
    public void testGetExtensions_none() {
        StructureDefinition sd = new StructureDefinition(); // no extensions
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertThat(extensions, is(ImmutableList.of()));
    }

    @Test
    public void testGetModifierExtensions_multiple() {
        StructureDefinition sd = buildFullStructureDefinition(); // adds 2 modifier extensions
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        ImmutableList<IExtensionAccessor> modExt = accessor.getModifierExtensions();
        assertThat(modExt, hasSize(2));
        for (IExtensionAccessor extAcc : modExt) {
            assertThat(extAcc, instanceOf(IExtensionAccessor.class));
        }
    }

    @Test
    public void testGetModifierExtensions_none() {
        StructureDefinition sd = new StructureDefinition(); // no modifier extensions
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);
        ImmutableList<IExtensionAccessor> modExt = accessor.getModifierExtensions();
        assertThat(modExt, is(ImmutableList.of()));
    }

    /** ---------------------------  EDGE CASES --------------------------- */

    @Test
    public void testEmptyStructureDefinition_allOptionalsEmpty() {
        StructureDefinition sd = new StructureDefinition(); // completely empty
        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(
                new SimpleAccessorCache(), sd);

        assertFalse(accessor.getName().isPresent());
        assertFalse(accessor.getUrl().isPresent());
        assertFalse(accessor.getDescription().isPresent());
        assertFalse(accessor.getType().isPresent());
        assertFalse(accessor.getBaseDefinition().isPresent());
        assertFalse(accessor.getSnapshot().isPresent());
        assertFalse(accessor.getDifferential().isPresent());
        assertThat(accessor.getExtensions(), is(ImmutableList.of()));
        assertThat(accessor.getModifierExtensions(), is(ImmutableList.of()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAccessorCache_unsupportedAccessorType_throws() {
        // The cache deliberately throws for an unknown accessor type; the accessor
        // class never asks for such a type, so this test validates the cache's
        // defensive behaviour.
        IAccessorCache badCache = new SimpleAccessorCache() {
            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                throw new IllegalArgumentException("Unsupported accessor type");
            }
        };
        StructureDefinition sd = new StructureDefinition();
        sd.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent());
        // This call will trigger the cache and consequently the exception.
        new StructureDefinitionAccessorR4B(badCache, sd).getSnapshot();
    }

    @Test
    public void testConstructor_nullCache_throwsNPE() {
        StructureDefinition sd = new StructureDefinition();
        try {
            new StructureDefinitionAccessorR4B(null, sd);
            fail("Expected NullPointerException when cache is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testConstructor_nullStructureDefinition_throwsNPE() {
        IAccessorCache cache = new SimpleAccessorCache();
        try {
            new StructureDefinitionAccessorR4B(cache, null);
            fail("Expected NullPointerException when StructureDefinition is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
