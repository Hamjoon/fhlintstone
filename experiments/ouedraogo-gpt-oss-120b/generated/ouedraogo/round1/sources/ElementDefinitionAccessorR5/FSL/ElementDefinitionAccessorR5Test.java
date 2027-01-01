package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.*;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import java.util.*;

import static org.junit.Assert.*;

public class ElementDefinitionAccessorR5Test {

    /** Simple dummy accessor that implements IAccessor (base marker). */
    private static class DummyAccessor implements IAccessor {
    }

    /** Dummy implementation of ITypeAccessor. */
    private static class DummyTypeAccessor extends DummyAccessor implements ITypeAccessor {
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** Dummy implementation of IElementDefinitionBindingComponentAccessor. */
    private static class DummyBindingAccessor extends DummyAccessor implements IElementDefinitionBindingComponentAccessor {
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

    /** Dummy implementation of IElementTypeRefComponentAccessor. */
    private static class DummyTypeRefAccessor extends DummyAccessor implements IElementTypeRefComponentAccessor {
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

    /** Very small concrete implementation of IAccessorCache used only for the tests. */
    private static class SimpleAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            // fallback – return a generic dummy accessor
            return new DummyAccessor();
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == ITypeAccessor.class) {
                return (T) new DummyTypeAccessor();
            } else if (accessorType == IElementDefinitionBindingComponentAccessor.class) {
                return (T) new DummyBindingAccessor();
            } else if (accessorType == IElementTypeRefComponentAccessor.class) {
                return (T) new DummyTypeRefAccessor();
            }
            // default – return a generic dummy accessor casted
            return (T) new DummyAccessor();
        }
    }

    private final IAccessorCache cache = new SimpleAccessorCache();

    /** Helper to create a fully populated ElementDefinition for positive tests. */
    private ElementDefinition createPopulatedElementDefinition() {
        ElementDefinition ed = new ElementDefinition();

        // primitive fields
        ed.setId("elem-id");
        ed.setPath("Patient.name");
        ed.setMin(1);
        ed.setMax("1");
        ed.setDefinition("The name of the patient.");
        ed.setShort("Patient name");

        // fixed and pattern (using a simple FHIR StringType)
        ed.setFixed(new StringType("fixed-value"));
        ed.setPattern(new StringType("pattern-value"));

        // binding component
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(ElementDefinition.BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/ValueSet");
        ed.setBinding(binding);

        // type component
        ElementDefinition.TypeRefComponent type = new ElementDefinition.TypeRefComponent();
        type.setCode("string");
        ed.addType(type);

        return ed;
    }

    @Test
    public void testGetId_presentAndAbsent() {
        // present
        ElementDefinition ed = new ElementDefinition();
        ed.setId("my-id");
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertTrue(accessor.getId().isPresent());
        assertEquals("my-id", accessor.getId().get());

        // absent
        ElementDefinition ed2 = new ElementDefinition(); // no id set
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertFalse(accessor2.getId().isPresent());
    }

    @Test
    public void testGetPath_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setPath("Observation.value");
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertEquals(Optional.of("Observation.value"), accessor.getPath());

        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertEquals(Optional.empty(), accessor2.getPath());
    }

    @Test
    public void testGetMin_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMin(0);
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertEquals(Optional.of(0), accessor.getMin());

        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertEquals(Optional.empty(), accessor2.getMin());
    }

    @Test
    public void testGetMax_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMax("5");
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertEquals(Optional.of("5"), accessor.getMax());

        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertEquals(Optional.empty(), accessor2.getMax());
    }

    @Test
    public void testGetDefinition_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setDefinition("A definition");
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertEquals(Optional.of("A definition"), accessor.getDefinition());

        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertEquals(Optional.empty(), accessor2.getDefinition());
    }

    @Test
    public void testGetShort_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setShort("short text");
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        assertEquals(Optional.of("short text"), accessor.getShort());

        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertEquals(Optional.empty(), accessor2.getShort());
    }

    @Test
    public void testGetFixed_presentAndAbsent() {
        // present
        ElementDefinition ed = new ElementDefinition();
        ed.setFixed(new StringType("fixed"));
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        Optional<ITypeAccessor> fixedOpt = accessor.getFixed();
        assertTrue(fixedOpt.isPresent());
        assertTrue(fixedOpt.get() instanceof DummyTypeAccessor);

        // absent
        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertFalse(accessor2.getFixed().isPresent());
    }

    @Test
    public void testGetPattern_presentAndAbsent() {
        // present
        ElementDefinition ed = new ElementDefinition();
        ed.setPattern(new StringType("pattern"));
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        Optional<ITypeAccessor> patternOpt = accessor.getPattern();
        assertTrue(patternOpt.isPresent());
        assertTrue(patternOpt.get() instanceof DummyTypeAccessor);

        // absent
        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertFalse(accessor2.getPattern().isPresent());
    }

    @Test
    public void testGetBinding_presentAndAbsent() {
        // present
        ElementDefinition ed = new ElementDefinition();
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(ElementDefinition.BindingStrength.EXTENSIBLE);
        ed.setBinding(binding);
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);
        Optional<IElementDefinitionBindingComponentAccessor> bindOpt = accessor.getBinding();
        assertTrue(bindOpt.isPresent());
        assertTrue(bindOpt.get() instanceof DummyBindingAccessor);

        // absent
        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = new ElementDefinitionAccessorR5(cache, ed2);
        assertFalse(accessor2.getBinding().isPresent());
    }

    @Test
    public void testGetType_multipleAndEmpty() {
        // ElementDefinition with two type components
        ElementDefinition ed = new ElementDefinition();
        ElementDefinition.TypeRefComponent t1 = new ElementDefinition.TypeRefComponent();
        t1.setCode("string");
        ElementDefinition.TypeRefComponent t2 = new ElementDefinition.TypeRefComponent();
        t2.setCode("boolean");
        ed.addType(t1);
        ed.addType(t2);
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();
        assertEquals(2, types.size());
        assertTrue(types.get(0) instanceof DummyTypeRefAccessor);
        assertTrue(types.get(1) instanceof DummyTypeRefAccessor);

        // ElementDefinition with no type components
        ElementDefinition edEmpty = new ElementDefinition();
        ElementDefinitionAccessorR5 accessorEmpty = new ElementDefinitionAccessorR5(cache, edEmpty);
        ImmutableList<IElementTypeRefComponentAccessor> emptyTypes = accessorEmpty.getType();
        assertTrue(emptyTypes.isEmpty());
    }

    @Test
    public void testComprehensivePopulation() {
        // Build a fully populated ElementDefinition and verify every accessor returns a value.
        ElementDefinition ed = createPopulatedElementDefinition();
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, ed);

        assertEquals(Optional.of("elem-id"), accessor.getId());
        assertEquals(Optional.of("Patient.name"), accessor.getPath());
        assertEquals(Optional.of(1), accessor.getMin());
        assertEquals(Optional.of("1"), accessor.getMax());
        assertEquals(Optional.of("The name of the patient."), accessor.getDefinition());
        assertEquals(Optional.of("Patient name"), accessor.getShort());

        // fixed and pattern
        assertTrue(accessor.getFixed().isPresent());
        assertTrue(accessor.getFixed().get() instanceof DummyTypeAccessor);
        assertTrue(accessor.getPattern().isPresent());
        assertTrue(accessor.getPattern().get() instanceof DummyTypeAccessor);

        // binding
        assertTrue(accessor.getBinding().isPresent());
        assertTrue(accessor.getBinding().get() instanceof DummyBindingAccessor);

        // type list
        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();
        assertEquals(1, types.size());
        assertTrue(types.get(0) instanceof DummyTypeRefAccessor);
    }
}
