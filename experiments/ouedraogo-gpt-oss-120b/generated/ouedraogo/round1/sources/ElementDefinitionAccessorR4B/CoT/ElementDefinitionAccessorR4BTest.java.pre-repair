package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementDefinitionAccessorR4BTest {

    /* ----------------------------------------------------------------------
     * Helper classes – a very small stub implementation of IAccessorCache
     * and minimal accessor implementations required for the tests.
     * ---------------------------------------------------------------------- */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType.equals(ITypeAccessor.class)) {
                return (T) new DummyTypeAccessor();
            }
            if (accessorType.equals(IElementDefinitionBindingComponentAccessor.class)) {
                return (T) new DummyBindingAccessor();
            }
            if (accessorType.equals(IElementTypeRefComponentAccessor.class)) {
                return (T) new DummyTypeRefAccessor();
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            throw new UnsupportedOperationException("Not used in these tests");
        }
    }

    /** Minimal ITypeAccessor implementation – no behaviour needed for tests. */
    private static class DummyTypeAccessor implements ITypeAccessor {
        // all methods are inherited from super‑interfaces; they are not used in the tests.
    }

    /** Minimal IElementDefinitionBindingComponentAccessor implementation. */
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
    }

    /** Minimal IElementTypeRefComponentAccessor implementation. */
    private static class DummyTypeRefAccessor implements IElementTypeRefComponentAccessor {
        @Override
        public Optional<String> getCode() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getProfile() {
            return ImmutableList.of();
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Constructor tests
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void constructor_nullCache_throwsNPE() {
        new ElementDefinitionAccessorR4B(null, new ElementDefinition());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullElementDefinition_throwsNPE() {
        new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), null);
    }

    /* ----------------------------------------------------------------------
     * 2. getId()
     * ---------------------------------------------------------------------- */
    @Test
    public void getId_whenIdIsSet_returnsId() {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("my-id");
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        Optional<String> result = accessor.getId();
        assertTrue(result.isPresent());
        assertEquals("my-id", result.get());
    }

    @Test
    public void getId_whenIdNotSet_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition(); // no id
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        assertFalse(accessor.getId().isPresent());
    }

    /* ----------------------------------------------------------------------
     * 3. getPath()
     * ---------------------------------------------------------------------- */
    @Test
    public void getPath_whenPathIsSet_returnsPath() {
        ElementDefinition ed = new ElementDefinition();
        ed.setPath("Patient.name");
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        Optional<String> result = accessor.getPath();
        assertTrue(result.isPresent());
        assertEquals("Patient.name", result.get());
    }

    @Test
    public void getPath_whenPathNotSet_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        assertFalse(accessor.getPath().isPresent());
    }

    /* ----------------------------------------------------------------------
     * 4. getMin()
     * ---------------------------------------------------------------------- */
    @Test
    public void getMin_whenSet_returnsValue() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMin(1);
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        Optional<Integer> result = accessor.getMin();
        assertTrue(result.isPresent());
        assertEquals(Integer.valueOf(1), result.get());
    }

    @Test
    public void getMin_whenNotSet_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        assertFalse(accessor.getMin().isPresent());
    }

    /* ----------------------------------------------------------------------
     * 5. getMax()
     * ---------------------------------------------------------------------- */
    @Test
    public void getMax_whenSet_returnsValue() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMax("1");
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        Optional<String> result = accessor.getMax();
        assertTrue(result.isPresent());
        assertEquals("1", result.get());
    }

    @Test
    public void getMax_whenNotSet_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        assertFalse(accessor.getMax().isPresent());
    }

    /* ----------------------------------------------------------------------
     * 6. getDefinition()
     * ---------------------------------------------------------------------- */
    @Test
    public void getDefinition_whenSet_returnsValue() {
        ElementDefinition ed = new ElementDefinition();
        ed.setDefinition("A patient name");
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        Optional<String> result = accessor.getDefinition();
        assertTrue(result.isPresent());
        assertEquals("A patient name", result.get());
    }

    @Test
    public void getDefinition_whenNotSet_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        assertFalse(accessor.getDefinition().isPresent());
    }

    /* ----------------------------------------------------------------------
     * 7. getShort()
     * ---------------------------------------------------------------------- */
    @Test
    public void getShort_whenSet_returnsValue() {
        ElementDefinition ed = new ElementDefinition();
        ed.setShort("Name");
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        Optional<String> result = accessor.getShort();
        assertTrue(result.isPresent());
        assertEquals("Name", result.get());
    }

    @Test
    public void getShort_whenNotSet_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        assertFalse(accessor.getShort().isPresent());
    }

    /* ----------------------------------------------------------------------
     * 8. getFixed()
     * ---------------------------------------------------------------------- */
    @Test
    public void getFixed_whenFixedIsSet_returnsAccessor() {
        ElementDefinition ed = new ElementDefinition();
        ed.setFixed(new StringType("fixedValue"));
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        Optional<ITypeAccessor> result = accessor.getFixed();
        assertTrue(result.isPresent());
        assertTrue(result.get() instanceof DummyTypeAccessor);
    }

    @Test
    public void getFixed_whenNotSet_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition(); // no fixed
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        assertFalse(accessor.getFixed().isPresent());
    }

    /* ----------------------------------------------------------------------
     * 9. getPattern()
     * ---------------------------------------------------------------------- */
    @Test
    public void getPattern_whenPatternIsSet_returnsAccessor() {
        ElementDefinition ed = new ElementDefinition();
        ed.setPattern(new StringType("patternValue"));
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        Optional<ITypeAccessor> result = accessor.getPattern();
        assertTrue(result.isPresent());
        assertTrue(result.get() instanceof DummyTypeAccessor);
    }

    @Test
    public void getPattern_whenNotSet_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition(); // no pattern
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        assertFalse(accessor.getPattern().isPresent());
    }

    /* ----------------------------------------------------------------------
     * 10. getBinding()
     * ---------------------------------------------------------------------- */
    @Test
    public void getBinding_whenBindingIsSet_returnsAccessor() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.REQUIRED);
        ed.setBinding(binding);
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        Optional<IElementDefinitionBindingComponentAccessor> result = accessor.getBinding();
        assertTrue(result.isPresent());
        assertTrue(result.get() instanceof DummyBindingAccessor);
    }

    @Test
    public void getBinding_whenNotSet_returnsEmpty() {
        ElementDefinition ed = new ElementDefinition(); // no binding
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        assertFalse(accessor.getBinding().isPresent());
    }

    /* ----------------------------------------------------------------------
     * 11. getType()
     * ---------------------------------------------------------------------- */
    @Test
    public void getType_whenMultipleTypes_returnAccessorList() {
        ElementDefinition ed = new ElementDefinition();

        // first type component
        ElementDefinition.TypeRefComponent type1 = new ElementDefinition.TypeRefComponent();
        type1.setCode("string");
        ed.addType(type1);

        // second type component
        ElementDefinition.TypeRefComponent type2 = new ElementDefinition.TypeRefComponent();
        type2.setCode("Reference");
        ed.addType(type2);

        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        ImmutableList<IElementTypeRefComponentAccessor> list = accessor.getType();
        assertEquals(2, list.size());
        assertTrue(list.get(0) instanceof DummyTypeRefAccessor);
        assertTrue(list.get(1) instanceof DummyTypeRefAccessor);
    }

    @Test
    public void getType_whenNoTypes_returnsEmptyList() {
        ElementDefinition ed = new ElementDefinition(); // no type components added
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), ed);

        ImmutableList<IElementTypeRefComponentAccessor> list = accessor.getType();
        assertTrue(list.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * Edge‑case: cache returns null (simulated by a cache that throws)
     * ---------------------------------------------------------------------- */
    private static class NullReturningCache implements IAccessorCache {
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null; // deliberately return null to test NPE handling in accessor methods
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }
    }

    @Test(expected = NullPointerException.class)
    public void getFixed_cacheReturnsNull_throwsNPE() {
        ElementDefinition ed = new ElementDefinition();
        ed.setFixed(new StringType("value"));
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new NullReturningCache(), ed);
        // The accessor attempts to call .getAccessor(...).getCache().getAccessor(...)
        // which will return null and then be wrapped in Optional.of(null) → NPE
        accessor.getFixed();
    }

    @Test(expected = NullPointerException.class)
    public void getPattern_cacheReturnsNull_throwsNPE() {
        ElementDefinition ed = new ElementDefinition();
        ed.setPattern(new StringType("value"));
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new NullReturningCache(), ed);
        accessor.getPattern();
    }

    @Test(expected = NullPointerException.class)
    public void getBinding_cacheReturnsNull_throwsNPE() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(org.hl7.fhir.r4b.model.Enumerations.BindingStrength.REQUIRED);
        ed.setBinding(binding);
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new NullReturningCache(), ed);
        accessor.getBinding();
    }

    @Test(expected = NullPointerException.class)
    public void getType_cacheReturnsNull_throwsNPE() {
        ElementDefinition ed = new ElementDefinition();
        ed.addType(new ElementDefinition.TypeRefComponent().setCode("string"));
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(new NullReturningCache(), ed);
        accessor.getType();
    }
}
