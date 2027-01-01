package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ElementDefinitionAccessorR4B}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal (happy‑path) behaviour of every public method</li>
 *   <li>edge cases – e.g. missing values, zero/negative numbers, “*” max value</li>
 *   <li>error handling – constructor arguments, null model objects</li>
 * </ul>
 *
 * A very small, self‑contained {@link IAccessorCache} implementation is used
 * ( {@code SimpleAccessorCache}) which creates lightweight dummy accessor objects
 * for the few accessor types required by the class under test.  No external
 * mocking frameworks are used – the dummy accessors implement the required
 * interfaces directly.
 */
public class ElementDefinitionAccessorR4BTest {

    /** --------------------------------------------------------------------- *
     *  Minimal dummy implementations – they only satisfy the interface contract
     *  and are sufficient for the tests that only check presence of the
     *  accessor, not its internal behaviour.
     *  --------------------------------------------------------------------- */
    private static class DummyTypeAccessor implements ITypeAccessor {
        private final Object modelObject;

        DummyTypeAccessor(Object modelObject) {
            this.modelObject = modelObject;
        }

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        @Override
        public String toString() {
            return "DummyTypeAccessor{" + modelObject + '}';
        }
    }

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

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        @Override
        public String toString() {
            return "DummyBindingAccessor";
        }
    }

    private static class DummyElementTypeRefComponentAccessor implements IElementTypeRefComponentAccessor {
        @Override
        public Optional<String> getCode() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getProfile() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        @Override
        public String toString() {
            return "DummyElementTypeRefComponentAccessor";
        }
    }

    /** --------------------------------------------------------------------- *
     *  Very small accessor‑cache used by the tests.
     *  --------------------------------------------------------------------- */
    private static class SimpleAccessorCache implements IAccessorCache {
        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == ITypeAccessor.class) {
                return (T) new DummyTypeAccessor(modelObject);
            }
            if (accessorType == IElementDefinitionBindingComponentAccessor.class) {
                return (T) new DummyBindingAccessor();
            }
            if (accessorType == IElementTypeRefComponentAccessor.class) {
                return (T) new DummyElementTypeRefComponentAccessor();
            }
            // fallback – not used in the current test suite
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by ElementDefinitionAccessorR4B
            throw new UnsupportedOperationException();
        }
    }

    /** --------------------------------------------------------------------- *
     *  Helper to create a fully initialised ElementDefinitionAccessorR4B for the
     *  happy‑path tests.
     *  --------------------------------------------------------------------- */
    private ElementDefinitionAccessorR4B createAccessorWithAllFieldsSet() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = new ElementDefinition();

        ed.setId("elem-id");
        ed.setPath("Patient.name");
        ed.setMin(1);
        ed.setMax("1");
        ed.setDefinition("Human name of the patient");
        ed.setShort("Name");

        // fixed = a simple StringType
        ed.setFixed(new StringType("fixed-value"));
        // pattern = another simple StringType
        ed.setPattern(new StringType("pattern-value"));

        // add a single type reference component (code = "string")
        ElementDefinition.TypeRefComponent typeComp = ed.addType();
        typeComp.setCode("string");

        // binding – we set a simple binding component so that hasBinding() returns true
        ElementDefinition.ElementDefinitionBindingComponent binding = ed.getBinding();
        binding.setStrength(org.hl7.fhir.r4b.model.ElementDefinition.BindingStrength.REQUIRED);
        // valueSet is optional – we leave it empty for the test

        return new ElementDefinitionAccessorR4B(cache, ed);
    }

    /** --------------------------------------------------------------------- *
     *  1. Constructor argument validation
     *  --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void constructor_nullCache_throwsNPE() {
        new ElementDefinitionAccessorR4B(null, new ElementDefinition());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullElementDefinition_throwsNPE() {
        new ElementDefinitionAccessorR4B(new SimpleAccessorCache(), null);
    }

    /** --------------------------------------------------------------------- *
     *  2. getId()
     *  --------------------------------------------------------------------- */
    @Test
    public void getId_present_returnsOptionalWithValue() {
        ElementDefinitionAccessorR4B accessor = createAccessorWithAllFieldsSet();
        Optional<String> id = accessor.getId();
        assertTrue(id.isPresent());
        assertEquals("elem-id", id.get());
    }

    @Test
    public void getId_missing_returnsEmptyOptional() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = new ElementDefinition(); // no id set
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        assertFalse(accessor.getId().isPresent());
    }

    /** --------------------------------------------------------------------- *
     *  3. getPath()
     *  --------------------------------------------------------------------- */
    @Test
    public void getPath_present_returnsOptionalWithValue() {
        ElementDefinitionAccessorR4B accessor = createAccessorWithAllFieldsSet();
        Optional<String> path = accessor.getPath();
        assertTrue(path.isPresent());
        assertEquals("Patient.name", path.get());
    }

    @Test
    public void getPath_missing_returnsEmptyOptional() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = new ElementDefinition(); // no path
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        assertFalse(accessor.getPath().isPresent());
    }

    /** --------------------------------------------------------------------- *
     *  4. getMin()
     *  --------------------------------------------------------------------- */
    @Test
    public void getMin_present_returnsOptionalWithValue() {
        ElementDefinitionAccessorR4B accessor = createAccessorWithAllFieldsSet();
        Optional<Integer> min = accessor.getMin();
        assertTrue(min.isPresent());
        assertEquals(Integer.valueOf(1), min.get());
    }

    @Test
    public void getMin_missing_returnsEmptyOptional() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = new ElementDefinition(); // default min = 0 but hasMin() is false until set
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        assertFalse(accessor.getMin().isPresent());
    }

    /** --------------------------------------------------------------------- *
     *  5. getMax()
     *  --------------------------------------------------------------------- */
    @Test
    public void getMax_present_returnsOptionalWithValue() {
        ElementDefinitionAccessorR4B accessor = createAccessorWithAllFieldsSet();
        Optional<String> max = accessor.getMax();
        assertTrue(max.isPresent());
        assertEquals("1", max.get());
    }

    @Test
    public void getMax_missing_returnsEmptyOptional() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = new ElementDefinition(); // no max
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        assertFalse(accessor.getMax().isPresent());
    }

    /** --------------------------------------------------------------------- *
     *  6. getDefinition()
     *  --------------------------------------------------------------------- */
    @Test
    public void getDefinition_present_returnsOptionalWithValue() {
        ElementDefinitionAccessorR4B accessor = createAccessorWithAllFieldsSet();
        Optional<String> def = accessor.getDefinition();
        assertTrue(def.isPresent());
        assertEquals("Human name of the patient", def.get());
    }

    @Test
    public void getDefinition_missing_returnsEmptyOptional() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        assertFalse(accessor.getDefinition().isPresent());
    }

    /** --------------------------------------------------------------------- *
     *  7. getShort()
     *  --------------------------------------------------------------------- */
    @Test
    public void getShort_present_returnsOptionalWithValue() {
        ElementDefinitionAccessorR4B accessor = createAccessorWithAllFieldsSet();
        Optional<String> shortDesc = accessor.getShort();
        assertTrue(shortDesc.isPresent());
        assertEquals("Name", shortDesc.get());
    }

    @Test
    public void getShort_missing_returnsEmptyOptional() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        assertFalse(accessor.getShort().isPresent());
    }

    /** --------------------------------------------------------------------- *
     *  8. getFixed()
     *  --------------------------------------------------------------------- */
    @Test
    public void getFixed_present_returnsAccessorWrappedInOptional() {
        ElementDefinitionAccessorR4B accessor = createAccessorWithAllFieldsSet();
        Optional<ITypeAccessor> fixed = accessor.getFixed();
        assertTrue(fixed.isPresent());
        ITypeAccessor accessorObj = fixed.get();
        assertTrue(accessorObj instanceof DummyTypeAccessor);
        // sanity check – the dummy accessor stores the original model object
        assertEquals(StringType.class, ((DummyTypeAccessor) accessorObj).modelObject.getClass());
    }

    @Test
    public void getFixed_missing_returnsEmptyOptional() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = new ElementDefinition(); // no fixed value
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        assertFalse(accessor.getFixed().isPresent());
    }

    /** --------------------------------------------------------------------- *
     *  9. getPattern()
     *  --------------------------------------------------------------------- */
    @Test
    public void getPattern_present_returnsAccessorWrappedInOptional() {
        ElementDefinitionAccessorR4B accessor = createAccessorWithAllFieldsSet();
        Optional<ITypeAccessor> pattern = accessor.getPattern();
        assertTrue(pattern.isPresent());
        ITypeAccessor accessorObj = pattern.get();
        assertTrue(accessorObj instanceof DummyTypeAccessor);
        assertEquals(StringType.class, ((DummyTypeAccessor) accessorObj).modelObject.getClass());
    }

    @Test
    public void getPattern_missing_returnsEmptyOptional() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = new ElementDefinition(); // no pattern
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        assertFalse(accessor.getPattern().isPresent());
    }

    /** --------------------------------------------------------------------- *
     *  10. getBinding()
     *  --------------------------------------------------------------------- */
    @Test
    public void getBinding_present_returnsAccessorWrappedInOptional() {
        // The binding component is created in the helper method
        ElementDefinitionAccessorR4B accessor = createAccessorWithAllFieldsSet();
        Optional<IElementDefinitionBindingComponentAccessor> binding = accessor.getBinding();
        assertTrue(binding.isPresent());
        assertTrue(binding.get() instanceof DummyBindingAccessor);
    }

    @Test
    public void getBinding_missing_returnsEmptyOptional() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = new ElementDefinition(); // binding left empty
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        assertFalse(accessor.getBinding().isPresent());
    }

    /** --------------------------------------------------------------------- *
     *  11. getType()
     *  --------------------------------------------------------------------- */
    @Test
    public void getType_multipleComponents_returnsListOfAccessors() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = new ElementDefinition();

        // first type component
        ElementDefinition.TypeRefComponent comp1 = ed.addType();
        comp1.setCode("string");

        // second type component
        ElementDefinition.TypeRefComponent comp2 = ed.addType();
        comp2.setCode("Reference");

        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

        assertEquals(2, types.size());
        for (IElementTypeRefComponentAccessor a : types) {
            assertTrue(a instanceof DummyElementTypeRefComponentAccessor);
        }
    }

    @Test
    public void getType_noComponents_returnsEmptyList() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = new ElementDefinition(); // no type components added
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();
        assertTrue(types.isEmpty());
    }

    /** --------------------------------------------------------------------- *
     *  12. Edge case – max value "*"
     *  --------------------------------------------------------------------- */
    @Test
    public void getMax_starWildcard_isReturnedCorrectly() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = new ElementDefinition();
        ed.setMax("*");
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        Optional<String> max = accessor.getMax();
        assertTrue(max.isPresent());
        assertEquals("*", max.get());
    }

    /** --------------------------------------------------------------------- *
     *  13. Edge case – min = 0 (allowed by the FHIR spec)
     *  --------------------------------------------------------------------- */
    @Test
    public void getMin_zero_isHandledProperly() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ElementDefinition ed = new ElementDefinition();
        ed.setMin(0);
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, ed);
        Optional<Integer> min = accessor.getMin();
        assertTrue(min.isPresent());
        assertEquals(Integer.valueOf(0), min.get());
    }
}
