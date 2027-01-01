package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StringType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElementDefinitionAccessorR4Test {

    /* ----------------------------------------------------------------------
     *  Helper / stub implementations
     * ---------------------------------------------------------------------- */

    /** Very small stub cache that returns dummy accessor implementations
     *  for the accessor types used by {@link ElementDefinitionAccessorR4}. */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == ITypeAccessor.class) {
                return (T) new DummyTypeAccessor();
            }
            if (accessorType == IElementDefinitionBindingComponentAccessor.class) {
                return (T) new DummyBindingAccessor();
            }
            if (accessorType == IElementTypeRefComponentAccessor.class) {
                return (T) new DummyTypeRefAccessor();
            }
            // fallback – not used in our tests
            return null;
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null; // not needed for the current test suite
        }
    }

    /** Minimal dummy implementation of {@link ITypeAccessor}. */
    private static class DummyTypeAccessor extends Accessor implements ITypeAccessor {
        DummyTypeAccessor() {
            super(null);
        }
    }

    /** Minimal dummy implementation of {@link IElementDefinitionBindingComponentAccessor}. */
    private static class DummyBindingAccessor implements IElementDefinitionBindingComponentAccessor {
        @Override public Optional<Boolean> isRequired() { return Optional.empty(); }
        @Override public Optional<BindingStrength> getStrength() { return Optional.empty(); }
        @Override public Optional<String> getValueSet() { return Optional.empty(); }
        // Methods inherited from super‑interfaces are not needed for the tests
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }
    }

    /** Minimal dummy implementation of {@link IElementTypeRefComponentAccessor}. */
    private static class DummyTypeRefAccessor implements IElementTypeRefComponentAccessor {
        @Override public Optional<String> getCode() { return Optional.empty(); }
        @Override public ImmutableList<ICanonicalTypeAccessor> getProfile() { return ImmutableList.of(); }
        // Methods inherited from super‑interfaces are not needed for the tests
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }
    }

    /* ----------------------------------------------------------------------
     *  Public methods of ElementDefinitionAccessorR4 (extracted)
     * ---------------------------------------------------------------------- */
    // Constructor
    //   ElementDefinitionAccessorR4(IAccessorCache cache, ElementDefinition elementDefinition)

    // Optional<String> getId()
    // Optional<String> getPath()
    // Optional<Integer> getMin()
    // Optional<String> getMax()
    // Optional<String> getDefinition()
    // Optional<String> getShort()
    // Optional<ITypeAccessor> getFixed()
    // Optional<ITypeAccessor> getPattern()
    // Optional<IElementDefinitionBindingComponentAccessor> getBinding()
    // ImmutableList<IElementTypeRefComponentAccessor> getType()

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetId_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("my-id");

        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        Optional<String> id = accessor.getId();

        assertTrue(id.isPresent());
        assertEquals("my-id", id.get());
    }

    @Test
    public void testGetId_absent() {
        ElementDefinition ed = new ElementDefinition(); // no id set
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        assertFalse(accessor.getId().isPresent());
    }

    @Test
    public void testGetPath_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setPath("Patient.name");
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        assertTrue(accessor.getPath().isPresent());
        assertEquals("Patient.name", accessor.getPath().get());
    }

    @Test
    public void testGetPath_absent() {
        ElementDefinition ed = new ElementDefinition();
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        assertFalse(accessor.getPath().isPresent());
    }

    @Test
    public void testGetMin_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMin(1);
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        assertTrue(accessor.getMin().isPresent());
        assertEquals(Integer.valueOf(1), accessor.getMin().get());
    }

    @Test
    public void testGetMin_absent() {
        ElementDefinition ed = new ElementDefinition();
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        assertFalse(accessor.getMin().isPresent());
    }

    @Test
    public void testGetMax_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMax("*");
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        assertTrue(accessor.getMax().isPresent());
        assertEquals("*", accessor.getMax().get());
    }

    @Test
    public void testGetMax_absent() {
        ElementDefinition ed = new ElementDefinition();
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        assertFalse(accessor.getMax().isPresent());
    }

    @Test
    public void testGetDefinition_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setDefinition("A human name");
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        assertTrue(accessor.getDefinition().isPresent());
        assertEquals("A human name", accessor.getDefinition().get());
    }

    @Test
    public void testGetDefinition_absent() {
        ElementDefinition ed = new ElementDefinition();
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        assertFalse(accessor.getDefinition().isPresent());
    }

    @Test
    public void testGetShort_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setShort("Name");
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        assertTrue(accessor.getShort().isPresent());
        assertEquals("Name", accessor.getShort().get());
    }

    @Test
    public void testGetShort_absent() {
        ElementDefinition ed = new ElementDefinition();
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        assertFalse(accessor.getShort().isPresent());
    }

    @Test
    public void testGetFixed_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setFixed(new StringType("fixedValue"));
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        Optional<ITypeAccessor> fixed = accessor.getFixed();
        assertTrue(fixed.isPresent());
        assertThat(fixed.get(), instanceOf(ITypeAccessor.class));
    }

    @Test
    public void testGetFixed_absent() {
        ElementDefinition ed = new ElementDefinition();
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        assertFalse(accessor.getFixed().isPresent());
    }

    @Test
    public void testGetPattern_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setPattern(new StringType("patternValue"));
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        Optional<ITypeAccessor> pattern = accessor.getPattern();
        assertTrue(pattern.isPresent());
        assertThat(pattern.get(), instanceOf(ITypeAccessor.class));
    }

    @Test
    public void testGetPattern_absent() {
        ElementDefinition ed = new ElementDefinition();
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        assertFalse(accessor.getPattern().isPresent());
    }

    @Test
    public void testGetBinding_present() {
        ElementDefinition ed = new ElementDefinition();
        // initialise the binding component
        ed.getBinding().setStrength(org.hl7.fhir.r4.model.ElementDefinition.BindingStrength.REQUIRED);
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        Optional<IElementDefinitionBindingComponentAccessor> binding = accessor.getBinding();
        assertTrue(binding.isPresent());
        assertThat(binding.get(), instanceOf(IElementDefinitionBindingComponentAccessor.class));
    }

    @Test
    public void testGetBinding_absent() {
        ElementDefinition ed = new ElementDefinition();
        // make sure binding component is not present
        ed.setBinding(null);
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        assertFalse(accessor.getBinding().isPresent());
    }

    @Test
    public void testGetType_empty() {
        ElementDefinition ed = new ElementDefinition(); // no type components added
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();
        assertNotNull(types);
        assertTrue(types.isEmpty());
    }

    @Test
    public void testGetType_multiple() {
        ElementDefinition ed = new ElementDefinition();
        ed.addType().setCode("string");
        ed.addType().setCode("boolean");

        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

        assertThat(types, hasSize(2));
        for (IElementTypeRefComponentAccessor t : types) {
            assertThat(t, instanceOf(IElementTypeRefComponentAccessor.class));
        }
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullCache() {
        // The superclass does not guard against a null cache; accessing a method that
        // uses the cache will therefore throw a NPE.
        ElementDefinition ed = new ElementDefinition();
        new ElementDefinitionAccessorR4(null, ed).getFixed();
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullElementDefinition() {
        // Passing null for the wrapped ElementDefinition leads to NPE when any getter
        // tries to dereference it.
        new ElementDefinitionAccessorR4(new SimpleAccessorCache(), null).getId();
    }

    @Test
    public void testGetMax_withNumericString() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMax("1");
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        assertTrue(accessor.getMax().isPresent());
        assertEquals("1", accessor.getMax().get());
    }

    @Test
    public void testGetMin_negativeValue() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMin(-5); // although illegal in a real profile, the accessor should just return it
        IElementDefinitionAccessor accessor = new ElementDefinitionAccessorR4(new SimpleAccessorCache(), ed);
        assertTrue(accessor.getMin().isPresent());
        assertEquals(Integer.valueOf(-5), accessor.getMin().get());
    }
}
