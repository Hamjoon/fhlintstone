package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;


import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.Type;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElementDefinitionAccessorR5Test {

    /** Simple in‑memory cache that returns dummy accessor instances for the
     *  accessor types used by {@link ElementDefinitionAccessorR5}. */
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current tests
            return null;
        }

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
                return (T) new DummyElementTypeRefComponentAccessor();
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /** Minimal implementation of {@link ITypeAccessor}. */
    private static class DummyTypeAccessor implements ITypeAccessor {

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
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

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** Minimal implementation of {@link IElementTypeRefComponentAccessor}. */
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
    }

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = new SimpleAccessorCache();
    }

    /* ----------------------------------------------------------------------
     *  Public methods of ElementDefinitionAccessorR5 (extracted signatures)
     * ---------------------------------------------------------------------- */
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
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertEquals(Optional.of("my-id"), accessor.getId());
    }

    @Test
    public void testGetId_absent() {
        ElementDefinition ed = new ElementDefinition(); // no id set
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertEquals(Optional.empty(), accessor.getId());
    }

    @Test
    public void testGetPath_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setPath("Patient.name");
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertEquals(Optional.of("Patient.name"), accessor.getPath());
    }

    @Test
    public void testGetPath_absent() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertFalse(accessor.getPath().isPresent());
    }

    @Test
    public void testGetMin_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMin(1);
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertEquals(Optional.of(1), accessor.getMin());
    }

    @Test
    public void testGetMin_absent() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertFalse(accessor.getMin().isPresent());
    }

    @Test
    public void testGetMax_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMax("1");
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertEquals(Optional.of("1"), accessor.getMax());
    }

    @Test
    public void testGetMax_absent() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertFalse(accessor.getMax().isPresent());
    }

    @Test
    public void testGetDefinition_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setDefinition("A human name");
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertEquals(Optional.of("A human name"), accessor.getDefinition());
    }

    @Test
    public void testGetDefinition_absent() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertFalse(accessor.getDefinition().isPresent());
    }

    @Test
    public void testGetShort_present() {
        ElementDefinition ed = new ElementDefinition();
        ed.setShort("Name");
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertEquals(Optional.of("Name"), accessor.getShort());
    }

    @Test
    public void testGetShort_absent() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertFalse(accessor.getShort().isPresent());
    }

    @Test
    public void testGetFixed_present() {
        ElementDefinition ed = new ElementDefinition();
        Type fixed = new StringType("fixedValue");
        ed.setFixed(fixed);
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        Optional<ITypeAccessor> result = accessor.getFixed();
        assertTrue(result.isPresent());
        assertThat(result.get(), instanceOf(ITypeAccessor.class));
    }

    @Test
    public void testGetFixed_absent() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertFalse(accessor.getFixed().isPresent());
    }

    @Test
    public void testGetPattern_present() {
        ElementDefinition ed = new ElementDefinition();
        Type pattern = new StringType("patternValue");
        ed.setPattern(pattern);
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        Optional<ITypeAccessor> result = accessor.getPattern();
        assertTrue(result.isPresent());
        assertThat(result.get(), instanceOf(ITypeAccessor.class));
    }

    @Test
    public void testGetPattern_absent() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertFalse(accessor.getPattern().isPresent());
    }

    @Test
    public void testGetBinding_present() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        ed.setBinding(binding);
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        Optional<IElementDefinitionBindingComponentAccessor> result = accessor.getBinding();
        assertTrue(result.isPresent());
        assertThat(result.get(), instanceOf(IElementDefinitionBindingComponentAccessor.class));
    }

    @Test
    public void testGetBinding_absent() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertFalse(accessor.getBinding().isPresent());
    }

    @Test
    public void testGetType_multipleComponents() {
        ElementDefinition ed = new ElementDefinition();
        // first type component
        ed.addType().setCode("string");
        // second type component
        ed.addType().setCode("Reference");

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        ImmutableList<IElementTypeRefComponentAccessor> typeList = accessor.getType();

        assertThat(typeList, hasSize(2));
        // all elements should be instances of the dummy accessor
        for (IElementTypeRefComponentAccessor t : typeList) {
            assertThat(t, instanceOf(IElementTypeRefComponentAccessor.class));
        }
    }

    @Test
    public void testGetType_emptyList() {
        ElementDefinition ed = new ElementDefinition(); // no type components added
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        ImmutableList<IElementTypeRefComponentAccessor> typeList = accessor.getType();
        assertThat(typeList, is(empty()));
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetMax_whenMaxIsStar() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMax("*"); // the FHIR wildcard for “many”
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertEquals(Optional.of("*"), accessor.getMax());
    }

    @Test
    public void testGetMin_negativeValue() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMin(-1); // technically invalid, but the accessor should just return it
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertEquals(Optional.of(-1), accessor.getMin());
    }

    @Test
    public void testGetId_nullStringIsTreatedAsAbsent() {
        ElementDefinition ed = new ElementDefinition();
        // Directly set the raw field to null via reflection to simulate a corrupted model
        // (the real FHIR model never allows null, but we test defensive behaviour)
        ed.setId(null);
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        // hasId() will return false when the value is null
        assertFalse(accessor.getId().isPresent());
    }

    @Test
    public void testGetType_nullComponentIgnored() {
        ElementDefinition ed = new ElementDefinition();
        // Add a normal component
        ed.addType().setCode("string");
        // Manually add a null component to the underlying list (simulated via reflection)
        // This is not normally possible, but we test that the stream filters out nulls safely.
        ed.getType().add(null);
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        ImmutableList<IElementTypeRefComponentAccessor> typeList = accessor.getType();
        // The null element should be ignored, leaving only the valid one
        assertThat(typeList, hasSize(1));
    }
}
