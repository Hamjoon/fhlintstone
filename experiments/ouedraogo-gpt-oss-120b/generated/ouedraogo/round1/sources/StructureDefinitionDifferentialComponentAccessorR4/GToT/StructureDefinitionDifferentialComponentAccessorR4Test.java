package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IBaseAccessor;
import de.fhlintstone.accessors.IPropertyAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Test;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StructureDefinitionDifferentialComponentAccessorR4Test {

    /**
     * Simple in‑memory implementation of {@link IAccessorCache} used only for the
     * purpose of these unit tests. It creates a new {@link DummyElementDefinitionAccessor}
     * for every {@link ElementDefinition} it receives.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> cache = new ConcurrentHashMap<>();

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IElementDefinitionAccessor.class) {
                // return a cached dummy accessor if we already created one
                return (T) cache.computeIfAbsent(modelObject,
                        o -> new DummyElementDefinitionAccessor((ElementDefinition) o));
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current test suite
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Minimal stub that implements {@link IElementDefinitionAccessor}. All methods
     * return empty {@link Optional}s or empty lists because the test suite only
     * verifies that the correct accessor instance is returned from the cache.
     */
    private static class DummyElementDefinitionAccessor implements IElementDefinitionAccessor {

        private final ElementDefinition elementDefinition;

        DummyElementDefinitionAccessor(ElementDefinition elementDefinition) {
            this.elementDefinition = elementDefinition;
        }

        // -- IElementDefinitionAccessor contract (only a subset needed for compilation) --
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

        // -- IBackboneTypeAccessor & IBackboneElementAccessor & IElementAccessor & IBaseAccessor --
        @Override public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }
        @Override public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
    }

    // -------------------------------------------------------------------------
    // 1. Normal usage – component contains elements
    // -------------------------------------------------------------------------
    @Test
    public void testGetElement_WithElements_ReturnsAccessorList() {
        // Arrange -------------------------------------------------------------
        StructureDefinitionDifferentialComponent diffComp = new StructureDefinitionDifferentialComponent();

        ElementDefinition el1 = new ElementDefinition().setId("el1").setPath("Patient.name");
        ElementDefinition el2 = new ElementDefinition().setId("el2").setPath("Patient.birthDate");
        diffComp.addElement(el1);
        diffComp.addElement(el2);

        SimpleAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(cache, diffComp);

        // Act -----------------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert ---------------------------------------------------------------
        assertThat(result, is(notNullValue()));
        assertThat(result.size(), is(2));
        // the cache creates a distinct DummyElementDefinitionAccessor per element
        assertThat(result.get(0), instanceOf(DummyElementDefinitionAccessor.class));
        assertThat(result.get(1), instanceOf(DummyElementDefinitionAccessor.class));
        // verify that the underlying ElementDefinition objects are the ones we added
        // (by checking the identity via the cache map)
        assertSame(cache.getAccessor(el1, IElementDefinitionAccessor.class), result.get(0));
        assertSame(cache.getAccessor(el2, IElementDefinitionAccessor.class), result.get(1));
    }

    // -------------------------------------------------------------------------
    // 2. Edge case – component has no elements
    // -------------------------------------------------------------------------
    @Test
    public void testGetElement_NoElements_ReturnsEmptyList() {
        // Arrange -------------------------------------------------------------
        StructureDefinitionDifferentialComponent diffComp = new StructureDefinitionDifferentialComponent();
        SimpleAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(cache, diffComp);

        // Act -----------------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert ---------------------------------------------------------------
        assertThat(result, is(notNullValue()));
        assertThat(result, is(empty()));
    }

    // -------------------------------------------------------------------------
    // 3. Constructor defensive checks – null cache
    // -------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCache_ThrowsNPE() {
        // Arrange -------------------------------------------------------------
        StructureDefinitionDifferentialComponent diffComp = new StructureDefinitionDifferentialComponent();

        // Act -----------------------------------------------------------------
        new StructureDefinitionDifferentialComponentAccessorR4(null, diffComp);

        // Assert – exception expected
    }

    // -------------------------------------------------------------------------
    // 4. Constructor defensive checks – null differential component
    // -------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullDifferentialComponent_ThrowsNPE() {
        // Arrange -------------------------------------------------------------
        SimpleAccessorCache cache = new SimpleAccessorCache();

        // Act -----------------------------------------------------------------
        new StructureDefinitionDifferentialComponentAccessorR4(cache, null);

        // Assert – exception expected
    }

    // -------------------------------------------------------------------------
    // 5. Ensure that getElement never returns null even when the underlying
    //    component is malformed (e.g., hasElement() returns true but getElement()
    //    returns null). This scenario is simulated by subclassing the component
    //    because we cannot modify the library code.
    // -------------------------------------------------------------------------
    @Test
    public void testGetElement_MalformedComponent_ReturnsEmptyList() {
        // Arrange -------------------------------------------------------------
        StructureDefinitionDifferentialComponent brokenComp = new StructureDefinitionDifferentialComponent() {
            @Override
            public boolean hasElement() {
                return true; // claims to have elements
            }

            @Override
            public java.util.List<ElementDefinition> getElement() {
                return null; // broken implementation returning null
            }
        };

        SimpleAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(cache, brokenComp);

        // Act -----------------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert ---------------------------------------------------------------
        // The accessor guards against a null list by returning an empty ImmutableList
        assertThat(result, is(notNullValue()));
        assertThat(result, is(empty()));
    }
}
