package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.Test;

import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;

public class ElementDefinitionAccessorR4BTest {

    /** -----------------------------------------------------------------------
     *  Simple in‑memory implementation of {@link IAccessorCache} used for all
     *  tests.  It creates tiny concrete accessor objects that only implement the
     *  interfaces required by the methods under test – no real logic is needed.
     *  ----------------------------------------------------------------------- */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject,
                                                                          Class<T> accessorType) {
            // Return a dummy accessor that matches the requested accessor type.
            if (accessorType == ITypeAccessor.class) {
                return (T) new DummyTypeAccessor();
            }
            if (accessorType == IElementDefinitionBindingComponentAccessor.class) {
                return (T) new DummyBindingAccessor();
            }
            if (accessorType == IElementTypeRefComponentAccessor.class) {
                return (T) new DummyElementTypeRefAccessor();
            }
            // Fallback – should never be hit by the current tests.
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test.
            throw new UnsupportedOperationException();
        }
    }

    /** Minimal implementation of {@link ITypeAccessor}. */
    private static class DummyTypeAccessor extends TypeAccessorR4B implements ITypeAccessor {
        DummyTypeAccessor() {
            super(new SimpleAccessorCache(), new org.hl7.fhir.r4b.model.Base());
        }
    }

    /** Minimal implementation of {@link IElementDefinitionBindingComponentAccessor}. */
    private static class DummyBindingAccessor implements IElementDefinitionBindingComponentAccessor {
        @Override
        public Optional<Boolean> isRequired() {
            return Optional.empty();
        }

        @Override
        public Optional<BindingStrength> getStrength() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getValueSet() {
            return Optional.empty();
        }

        // Methods inherited from IElementAccessor / IBaseAccessor are not needed for the tests.
    }

    /** Minimal implementation of {@link IElementTypeRefComponentAccessor}. */
    private static class DummyElementTypeRefAccessor implements IElementTypeRefComponentAccessor {
        @Override
        public Optional<String> getCode() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getProfile() {
            return ImmutableList.of();
        }

        // Methods inherited from IElementAccessor / IBaseAccessor are not needed for the tests.
    }

    // -----------------------------------------------------------------------
    //  Helper to create a fresh accessor together with a shared cache.
    // -----------------------------------------------------------------------
    private static ElementDefinitionAccessorR4B createAccessor(ElementDefinition ed) {
        return new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);
    }

    // -----------------------------------------------------------------------
    //  Tests for primitive (String / Integer) optional getters.
    // -----------------------------------------------------------------------

    @Test
    public void testGetId_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("my-id");
        ElementDefinitionAccessorR4B accessor = createAccessor(ed);

        // present
        Optional<String> id = accessor.getId();
        assertTrue(id.isPresent());
        assertEquals("my-id", id.get());

        // absent
        ed = new ElementDefinition(); // no id set
        accessor = createAccessor(ed);
        assertFalse(accessor.getId().isPresent());
    }

    @Test
    public void testGetPath_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setPath("Patient.name");
        ElementDefinitionAccessorR4B accessor = createAccessor(ed);
        assertTrue(accessor.getPath().isPresent());
        assertEquals("Patient.name", accessor.getPath().get());

        accessor = createAccessor(new ElementDefinition());
        assertFalse(accessor.getPath().isPresent());
    }

    @Test
    public void testGetMin_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMin(1);
        ElementDefinitionAccessorR4B accessor = createAccessor(ed);
        assertTrue(accessor.getMin().isPresent());
        assertEquals(Integer.valueOf(1), accessor.getMin().get());

        accessor = createAccessor(new ElementDefinition());
        assertFalse(accessor.getMin().isPresent());
    }

    @Test
    public void testGetMax_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMax("1");
        ElementDefinitionAccessorR4B accessor = createAccessor(ed);
        assertTrue(accessor.getMax().isPresent());
        assertEquals("1", accessor.getMax().get());

        accessor = createAccessor(new ElementDefinition());
        assertFalse(accessor.getMax().isPresent());
    }

    @Test
    public void testGetDefinition_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setDefinition("A human name");
        ElementDefinitionAccessorR4B accessor = createAccessor(ed);
        assertTrue(accessor.getDefinition().isPresent());
        assertEquals("A human name", accessor.getDefinition().get());

        accessor = createAccessor(new ElementDefinition());
        assertFalse(accessor.getDefinition().isPresent());
    }

    @Test
    public void testGetShort_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setShort("Name");
        ElementDefinitionAccessorR4B accessor = createAccessor(ed);
        assertTrue(accessor.getShort().isPresent());
        assertEquals("Name", accessor.getShort().get());

        accessor = createAccessor(new ElementDefinition());
        assertFalse(accessor.getShort().isPresent());
    }

    // -----------------------------------------------------------------------
    //  Tests for complex optional getters that rely on the accessor cache.
    // -----------------------------------------------------------------------

    @Test
    public void testGetFixed_presentAndAbsent() {
        // ---- present -------------------------------------------------------
        ElementDefinition ed = new ElementDefinition();
        ed.setFixed(new StringType("fixed-value"));
        ElementDefinitionAccessorR4B accessor = createAccessor(ed);

        Optional<ITypeAccessor> fixed = accessor.getFixed();
        assertTrue(fixed.isPresent());
        assertTrue(fixed.get() instanceof ITypeAccessor);

        // ---- absent --------------------------------------------------------
        accessor = createAccessor(new ElementDefinition());
        assertFalse(accessor.getFixed().isPresent());
    }

    @Test
    public void testGetPattern_presentAndAbsent() {
        // ---- present -------------------------------------------------------
        ElementDefinition ed = new ElementDefinition();
        ed.setPattern(new StringType("pattern-value"));
        ElementDefinitionAccessorR4B accessor = createAccessor(ed);

        Optional<ITypeAccessor> pattern = accessor.getPattern();
        assertTrue(pattern.isPresent());
        assertTrue(pattern.get() instanceof ITypeAccessor);

        // ---- absent --------------------------------------------------------
        accessor = createAccessor(new ElementDefinition());
        assertFalse(accessor.getPattern().isPresent());
    }

    @Test
    public void testGetBinding_presentAndAbsent() {
        // ---- present -------------------------------------------------------
        ElementDefinition ed = new ElementDefinition();
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(ElementDefinition.BindingStrength.REQUIRED);
        ed.setBinding(binding);
        ElementDefinitionAccessorR4B accessor = createAccessor(ed);

        Optional<IElementDefinitionBindingComponentAccessor> optBinding = accessor.getBinding();
        assertTrue(optBinding.isPresent());
        assertTrue(optBinding.get() instanceof IElementDefinitionBindingComponentAccessor);

        // ---- absent --------------------------------------------------------
        accessor = createAccessor(new ElementDefinition());
        assertFalse(accessor.getBinding().isPresent());
    }

    @Test
    public void testGetType_multipleElements() {
        ElementDefinition ed = new ElementDefinition();

        // First type component
        ElementDefinition.TypeRefComponent type1 = ed.addType();
        type1.setCode("string");

        // Second type component
        ElementDefinition.TypeRefComponent type2 = ed.addType();
        type2.setCode("CodeableConcept");

        ElementDefinitionAccessorR4B accessor = createAccessor(ed);
        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

        assertEquals(2, types.size());
        for (IElementTypeRefComponentAccessor t : types) {
            assertTrue(t instanceof IElementTypeRefComponentAccessor);
        }
    }

    // -----------------------------------------------------------------------
    //  Edge‑case test: ensure that calling the getters does not modify the
    //  underlying ElementDefinition instance.
    // -----------------------------------------------------------------------
    @Test
    public void testGettersDoNotMutateElementDefinition() {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("id-123");
        ed.setPath("Patient.id");
        ed.setMin(0);
        ed.setMax("1");
        ed.setDefinition("Patient identifier");
        ed.setShort("ID");

        ElementDefinitionAccessorR4B accessor = createAccessor(ed);

        // Invoke all getters
        accessor.getId();
        accessor.getPath();
        accessor.getMin();
        accessor.getMax();
        accessor.getDefinition();
        accessor.getShort();

        // Verify the original values are unchanged
        assertEquals("id-123", ed.getId());
        assertEquals("Patient.id", ed.getPath());
        assertEquals(0, ed.getMin());
        assertEquals("1", ed.getMax());
        assertEquals("Patient identifier", ed.getDefinition());
        assertEquals("ID", ed.getShort());
    }
}
