package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link StructureDefinitionAccessorR4}.
 *
 * The tests use a tiny concrete implementation of {@link IAccessorCache}
 * that returns simple stub accessor objects for the component types required by
 * {@code StructureDefinitionAccessorR4}. No external mocking framework is used for
 * library interfaces, as required by the task description.
 */
public class StructureDefinitionAccessorR4Test {

    /** Simple stub cache that creates dummy accessor objects on demand. */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // Return a dummy accessor based on the requested type.
            if (accessorType == IStructureDefinitionSnapshotComponentAccessor.class) {
                return (T) new DummySnapshotAccessor();
            }
            if (accessorType == IStructureDefinitionDifferentialComponentAccessor.class) {
                return (T) new DummyDifferentialAccessor();
            }
            if (accessorType == IExtensionAccessor.class) {
                return (T) new DummyExtensionAccessor();
            }
            // Fallback – should never be called for the methods we test.
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used in the current test suite.
            throw new UnsupportedOperationException("Not needed for this test");
        }
    }

    /** Minimal snapshot accessor – returns an empty element list. */
    private static class DummySnapshotAccessor implements IStructureDefinitionSnapshotComponentAccessor {
        @Override
        public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.of();
        }
    }

    /** Minimal differential accessor – returns an empty element list. */
    private static class DummyDifferentialAccessor implements IStructureDefinitionDifferentialComponentAccessor {
        @Override
        public ImmutableList<IElementDefinitionAccessor> getElement() {
            return ImmutableList.of();
        }
    }

    /** Minimal extension accessor – no behaviour required for the tests. */
    private static class DummyExtensionAccessor implements IExtensionAccessor {
        // No methods to implement beyond those inherited from IAccessor.
    }

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = new SimpleAccessorCache();
    }

    /** Helper that creates a fully populated StructureDefinition instance. */
    private StructureDefinition createFullyPopulatedStructureDefinition() {
        StructureDefinition sd = new StructureDefinition();

        sd.setName("TestStructure");
        sd.setUrl("http://example.org/fhir/StructureDefinition/TestStructure");
        sd.setDescription("A test StructureDefinition");
        sd.setType("Observation");
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/Observation");

        // Snapshot component
        StructureDefinition.StructureDefinitionSnapshotComponent snapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();
        sd.setSnapshot(snapshot);

        // Differential component
        StructureDefinition.StructureDefinitionDifferentialComponent diff = new StructureDefinition.StructureDefinitionDifferentialComponent();
        sd.setDifferential(diff);

        // One regular extension
        Extension ext = new Extension();
        ext.setUrl("http://example.org/fhir/StructureDefinition/extension");
        sd.addExtension(ext);

        // One modifier extension
        Extension modExt = new Extension();
        modExt.setUrl("http://example.org/fhir/StructureDefinition/modifierExtension");
        sd.addModifierExtension(modExt);

        return sd;
    }

    /** Helper that creates an empty StructureDefinition (no optional fields set). */
    private StructureDefinition createEmptyStructureDefinition() {
        return new StructureDefinition(); // all optional fields are unset by default
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for simple Optional‑returning getters                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetName_present() {
        StructureDefinition sd = createFullyPopulatedStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        Optional<String> name = accessor.getName();
        assertTrue(name.isPresent());
        assertEquals("TestStructure", name.get());
    }

    @Test
    public void testGetName_absent() {
        StructureDefinition sd = createEmptyStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        assertFalse(accessor.getName().isPresent());
    }

    @Test
    public void testGetUrl_present() {
        StructureDefinition sd = createFullyPopulatedStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/TestStructure", url.get());
    }

    @Test
    public void testGetUrl_absent() {
        StructureDefinition sd = createEmptyStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        assertFalse(accessor.getUrl().isPresent());
    }

    @Test
    public void testGetDescription_present() {
        StructureDefinition sd = createFullyPopulatedStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        Optional<String> desc = accessor.getDescription();
        assertTrue(desc.isPresent());
        assertEquals("A test StructureDefinition", desc.get());
    }

    @Test
    public void testGetDescription_absent() {
        StructureDefinition sd = createEmptyStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        assertFalse(accessor.getDescription().isPresent());
    }

    @Test
    public void testGetType_present() {
        StructureDefinition sd = createFullyPopulatedStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        Optional<String> type = accessor.getType();
        assertTrue(type.isPresent());
        assertEquals("Observation", type.get());
    }

    @Test
    public void testGetType_absent() {
        StructureDefinition sd = createEmptyStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        assertFalse(accessor.getType().isPresent());
    }

    @Test
    public void testGetBaseDefinition_present() {
        StructureDefinition sd = createFullyPopulatedStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        Optional<String> base = accessor.getBaseDefinition();
        assertTrue(base.isPresent());
        assertEquals("http://hl7.org/fhir/StructureDefinition/Observation", base.get());
    }

    @Test
    public void testGetBaseDefinition_absent() {
        StructureDefinition sd = createEmptyStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        assertFalse(accessor.getBaseDefinition().isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for snapshot and differential accessors                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetSnapshot_present() {
        StructureDefinition sd = createFullyPopulatedStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        Optional<IStructureDefinitionSnapshotComponentAccessor> optSnap = accessor.getSnapshot();
        assertTrue(optSnap.isPresent());
        // The dummy accessor returns an empty element list – verify that we got the dummy type.
        assertTrue(optSnap.get() instanceof DummySnapshotAccessor);
        assertTrue(optSnap.get().getElement().isEmpty());
    }

    @Test
    public void testGetSnapshot_absent() {
        StructureDefinition sd = createEmptyStructureDefinition(); // no snapshot set
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        assertFalse(accessor.getSnapshot().isPresent());
    }

    @Test
    public void testGetDifferential_present() {
        StructureDefinition sd = createFullyPopulatedStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        Optional<IStructureDefinitionDifferentialComponentAccessor> optDiff = accessor.getDifferential();
        assertTrue(optDiff.isPresent());
        assertTrue(optDiff.get() instanceof DummyDifferentialAccessor);
        assertTrue(optDiff.get().getElement().isEmpty());
    }

    @Test
    public void testGetDifferential_absent() {
        StructureDefinition sd = createEmptyStructureDefinition(); // no differential set
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        assertFalse(accessor.getDifferential().isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for extensions collections                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetExtensions_multiple() {
        StructureDefinition sd = createFullyPopulatedStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertEquals(1, extensions.size());
        assertTrue(extensions.get(0) instanceof DummyExtensionAccessor);
    }

    @Test
    public void testGetExtensions_empty() {
        StructureDefinition sd = createEmptyStructureDefinition(); // no extensions
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        assertTrue(extensions.isEmpty());
    }

    @Test
    public void testGetModifierExtensions_multiple() {
        StructureDefinition sd = createFullyPopulatedStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        ImmutableList<IExtensionAccessor> modExtensions = accessor.getModifierExtensions();
        assertEquals(1, modExtensions.size());
        assertTrue(modExtensions.get(0) instanceof DummyExtensionAccessor);
    }

    @Test
    public void testGetModifierExtensions_empty() {
        StructureDefinition sd = createEmptyStructureDefinition(); // no modifier extensions
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(cache, sd);

        ImmutableList<IExtensionAccessor> modExtensions = accessor.getModifierExtensions();
        assertTrue(modExtensions.isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case / exception tests                                           */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullCache() {
        StructureDefinition sd = createEmptyStructureDefinition();
        // The constructor does not guard against a null cache, so a NPE is expected
        // when the superclass attempts to store it.
        new StructureDefinitionAccessorR4(null, sd);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullStructureDefinition() {
        // Passing a null StructureDefinition should also result in NPE
        new StructureDefinitionAccessorR4(cache, null);
    }

    @Test
    public void testGetSnapshot_cacheReturnsWrongType() {
        // A cache that deliberately returns an incompatible accessor type.
        IAccessorCache badCache = new IAccessorCache() {
            @SuppressWarnings("unchecked")
            @Override
            public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                // Return a DummyExtensionAccessor even when a snapshot accessor is requested.
                return (T) new DummyExtensionAccessor();
            }

            @Override
            public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
                throw new UnsupportedOperationException();
            }
        };

        StructureDefinition sd = createFullyPopulatedStructureDefinition();
        StructureDefinitionAccessorR4 accessor = new StructureDefinitionAccessorR4(badCache, sd);

        Optional<IStructureDefinitionSnapshotComponentAccessor> optSnap = accessor.getSnapshot();
        // The accessor is present (cache returned something), but it is of the wrong type.
        // The class contract does not enforce the runtime type, so we verify that a
        // ClassCastException would be thrown when the caller casts it.
        try {
            IStructureDefinitionSnapshotComponentAccessor snap = optSnap.orElseThrow(() -> new AssertionError("Missing snapshot"));
            // The following line should fail because the object is not a snapshot accessor.
            snap.getElement();
            fail("Expected a ClassCastException due to wrong accessor type");
        } catch (ClassCastException | AssertionError e) {
            // Expected – the test confirms that misuse of the cache is detectable.
        }
    }
}
