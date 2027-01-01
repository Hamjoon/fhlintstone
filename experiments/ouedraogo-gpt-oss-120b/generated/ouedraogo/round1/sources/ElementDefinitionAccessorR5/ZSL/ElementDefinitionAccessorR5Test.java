package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.BindingStrength;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r5.model.*;
import org.junit.Test;

import java.util.Optional;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElementDefinitionAccessorR5Test {

    /**
     * Simple in‑memory implementation of {@link IAccessorCache} that returns minimal dummy
     * accessor instances for the model objects used in the tests.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the tests – the generic version is used instead.
            throw new UnsupportedOperationException("Not needed for these tests");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (modelObject instanceof DataType && accessorType.isAssignableFrom(ITypeAccessor.class)) {
                return (T) new DummyTypeAccessor(this, (DataType) modelObject);
            }
            if (modelObject instanceof ElementDefinition.ElementDefinitionBindingComponent &&
                accessorType.isAssignableFrom(IElementDefinitionBindingComponentAccessor.class)) {
                return (T) new DummyBindingAccessor(this,
                        (ElementDefinition.ElementDefinitionBindingComponent) modelObject);
            }
            if (modelObject instanceof ElementDefinition.TypeRefComponent &&
                accessorType.isAssignableFrom(IElementTypeRefComponentAccessor.class)) {
                return (T) new DummyTypeRefAccessor(this,
                        (ElementDefinition.TypeRefComponent) modelObject);
            }
            throw new IllegalArgumentException("Unsupported model object / accessor type");
        }
    }

    /** Minimal {@link ITypeAccessor} implementation – no behaviour required for the tests. */
    private static class DummyTypeAccessor extends Accessor implements ITypeAccessor {
        private final DataType dataType;

        DummyTypeAccessor(IAccessorCache cache, DataType dataType) {
            super(cache);
            this.dataType = dataType;
        }
    }

    /** Minimal {@link IElementDefinitionBindingComponentAccessor} implementation. */
    private static class DummyBindingAccessor extends Accessor implements IElementDefinitionBindingComponentAccessor {
        private final ElementDefinition.ElementDefinitionBindingComponent component;

        DummyBindingAccessor(IAccessorCache cache,
                             ElementDefinition.ElementDefinitionBindingComponent component) {
            super(cache);
            this.component = component;
        }

        @Override
        public Optional<Boolean> isRequired() {
            return component.hasStrength() ? Optional.of(component.getStrength() == BindingStrength.REQUIRED) : Optional.empty();
        }

        @Override
        public Optional<BindingStrength> getStrength() {
            return component.hasStrength() ? Optional.of(component.getStrength()) : Optional.empty();
        }

        @Override
        public Optional<String> getValueSet() {
            return component.hasValueSet() ? Optional.of(component.getValueSet()) : Optional.empty();
        }
    }

    /** Minimal {@link IElementTypeRefComponentAccessor} implementation. */
    private static class DummyTypeRefAccessor extends Accessor implements IElementTypeRefComponentAccessor {
        private final ElementDefinition.TypeRefComponent component;

        DummyTypeRefAccessor(IAccessorCache cache,
                             ElementDefinition.TypeRefComponent component) {
            super(cache);
            this.component = component;
        }

        @Override
        public Optional<String> getCode() {
            return component.hasCode() ? Optional.of(component.getCode()) : Optional.empty();
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getProfile() {
            // For simplicity, return an empty list – profiles are not needed in current tests.
            return ImmutableList.of();
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Helper to create a fully wired accessor for a given ElementDefinition. */
    private ElementDefinitionAccessorR5 createAccessor(ElementDefinition ed) {
        return new ElementDefinitionAccessorR5(new SimpleAccessorCache(), ed);
    }

    @Test
    public void testGetId_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("my-id");
        ElementDefinitionAccessorR5 accessor = createAccessor(ed);

        assertTrue(accessor.getId().isPresent());
        assertEquals("my-id", accessor.getId().get());

        // absent case
        ElementDefinition ed2 = new ElementDefinition(); // no id set
        ElementDefinitionAccessorR5 accessor2 = createAccessor(ed2);
        assertFalse(accessor2.getId().isPresent());
    }

    @Test
    public void testGetPath_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setPath("Patient.name");
        ElementDefinitionAccessorR5 accessor = createAccessor(ed);
        assertTrue(accessor.getPath().isPresent());
        assertEquals("Patient.name", accessor.getPath().get());

        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = createAccessor(ed2);
        assertFalse(accessor2.getPath().isPresent());
    }

    @Test
    public void testGetMin_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMin(1);
        ElementDefinitionAccessorR5 accessor = createAccessor(ed);
        assertTrue(accessor.getMin().isPresent());
        assertEquals(Integer.valueOf(1), accessor.getMin().get());

        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = createAccessor(ed2);
        assertFalse(accessor2.getMin().isPresent());
    }

    @Test
    public void testGetMax_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setMax("1");
        ElementDefinitionAccessorR5 accessor = createAccessor(ed);
        assertTrue(accessor.getMax().isPresent());
        assertEquals("1", accessor.getMax().get());

        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = createAccessor(ed2);
        assertFalse(accessor2.getMax().isPresent());
    }

    @Test
    public void testGetDefinition_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setDefinition("A definition");
        ElementDefinitionAccessorR5 accessor = createAccessor(ed);
        assertTrue(accessor.getDefinition().isPresent());
        assertEquals("A definition", accessor.getDefinition().get());

        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = createAccessor(ed2);
        assertFalse(accessor2.getDefinition().isPresent());
    }

    @Test
    public void testGetShort_presentAndAbsent() {
        ElementDefinition ed = new ElementDefinition();
        ed.setShort("short text");
        ElementDefinitionAccessorR5 accessor = createAccessor(ed);
        assertTrue(accessor.getShort().isPresent());
        assertEquals("short text", accessor.getShort().get());

        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = createAccessor(ed2);
        assertFalse(accessor2.getShort().isPresent());
    }

    @Test
    public void testGetFixed_presentAndAbsent() {
        // Fixed value – use a simple primitive type like StringType
        ElementDefinition ed = new ElementDefinition();
        ed.setFixed(new StringType("fixedValue"));
        ElementDefinitionAccessorR5 accessor = createAccessor(ed);

        Optional<ITypeAccessor> fixedOpt = accessor.getFixed();
        assertTrue(fixedOpt.isPresent());
        assertThat(fixedOpt.get(), instanceOf(DummyTypeAccessor.class));

        // absent case
        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = createAccessor(ed2);
        assertFalse(accessor2.getFixed().isPresent());
    }

    @Test
    public void testGetPattern_presentAndAbsent() {
        // Pattern value – also a primitive type
        ElementDefinition ed = new ElementDefinition();
        ed.setPattern(new StringType("patternValue"));
        ElementDefinitionAccessorR5 accessor = createAccessor(ed);

        Optional<ITypeAccessor> patternOpt = accessor.getPattern();
        assertTrue(patternOpt.isPresent());
        assertThat(patternOpt.get(), instanceOf(DummyTypeAccessor.class));

        // absent case
        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = createAccessor(ed2);
        assertFalse(accessor2.getPattern().isPresent());
    }

    @Test
    public void testGetBinding_presentAndAbsent() {
        // Build a binding component
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/ValueSet");

        ElementDefinition ed = new ElementDefinition();
        ed.setBinding(binding);
        ElementDefinitionAccessorR5 accessor = createAccessor(ed);

        Optional<IElementDefinitionBindingComponentAccessor> bindingOpt = accessor.getBinding();
        assertTrue(bindingOpt.isPresent());
        IElementDefinitionBindingComponentAccessor bindingAcc = bindingOpt.get();
        assertTrue(bindingAcc.getStrength().isPresent());
        assertEquals(BindingStrength.REQUIRED, bindingAcc.getStrength().get());
        assertTrue(bindingAcc.getValueSet().isPresent());
        assertEquals("http://example.org/ValueSet", bindingAcc.getValueSet().get());

        // absent case
        ElementDefinition ed2 = new ElementDefinition();
        ElementDefinitionAccessorR5 accessor2 = createAccessor(ed2);
        assertFalse(accessor2.getBinding().isPresent());
    }

    @Test
    public void testGetType_multipleComponents() {
        // Prepare two type components
        ElementDefinition.TypeRefComponent type1 = new ElementDefinition.TypeRefComponent();
        type1.setCode("string");
        ElementDefinition.TypeRefComponent type2 = new ElementDefinition.TypeRefComponent();
        type2.setCode("boolean");

        ElementDefinition ed = new ElementDefinition();
        ed.addType(type1);
        ed.addType(type2);

        ElementDefinitionAccessorR5 accessor = createAccessor(ed);
        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

        assertEquals(2, types.size());

        // Verify each accessor is our dummy and returns correct code
        List<String> codes = new ArrayList<>();
        for (IElementTypeRefComponentAccessor tAcc : types) {
            assertThat(tAcc, instanceOf(DummyTypeRefAccessor.class));
            assertTrue(tAcc.getCode().isPresent());
            codes.add(tAcc.getCode().get());
        }
        assertThat(codes, containsInAnyOrder("string", "boolean"));
    }

    @Test
    public void testGetType_emptyList() {
        ElementDefinition ed = new ElementDefinition(); // no type components added
        ElementDefinitionAccessorR5 accessor = createAccessor(ed);
        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();
        assertTrue(types.isEmpty());
    }
}
