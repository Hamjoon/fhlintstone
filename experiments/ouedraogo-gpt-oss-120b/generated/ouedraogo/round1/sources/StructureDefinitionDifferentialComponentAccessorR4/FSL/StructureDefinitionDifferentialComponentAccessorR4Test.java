package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class StructureDefinitionDifferentialComponentAccessorR4Test {

    /**
     * Simple in‑memory cache that returns a {@link SimpleElementDefinitionAccessor}
     * for each {@link ElementDefinition} that is stored in the map.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        void register(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = map.get(modelObject);
            if (accessor == null) {
                return null;
            }
            // the test guarantees that the stored accessor is of the requested type
            return (T) accessor;
        }
    }

    /**
     * Minimal concrete implementation of {@link IElementDefinitionAccessor}.
     * All methods return empty {@link Optional}s or empty {@link ImmutableList}s
     * because the tests only need the instance identity, not its internal data.
     */
    private static class SimpleElementDefinitionAccessor implements IElementDefinitionAccessor {
        private final ElementDefinition element;

        SimpleElementDefinitionAccessor(ElementDefinition element) {
            this.element = element;
        }

        // ----- IElementDefinitionAccessor -------------------------------------------------
        @Override
        public Optional<String> getId() { return Optional.empty(); }

        @Override
        public Optional<String> getPath() { return Optional.empty(); }

        @Override
        public Optional<Integer> getMin() { return Optional.empty(); }

        @Override
        public Optional<String> getMax() { return Optional.empty(); }

        @Override
        public Optional<String> getDefinition() { return Optional.empty(); }

        @Override
        public Optional<String> getShort() { return Optional.empty(); }

        @Override
        public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }

        @Override
        public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }

        @Override
        public Optional<IElementDefinitionBindingComponentAccessor> getBinding() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<IElementTypeRefComponentAccessor> getType() {
            return ImmutableList.of();
        }

        // ----- IBaseAccessor ------------------------------------------------------------
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        // ----- Object --------------------------------------------------------------------
        @Override
        public String toString() {
            return "SimpleElementDefinitionAccessor{" + element.getIdBase() + "}";
        }
    }

    /**
     * Verifies that {@code getElement()} returns an empty list when the wrapped
     * {@link StructureDefinition.StructureDefinitionDifferentialComponent} does not contain any
     * element definitions.
     */
    @Test
    public void testGetElement_EmptyDifferential() {
        // arrange – a differential component with no elements
        StructureDefinition.StructureDefinitionDifferentialComponent diff =
                new StructureDefinition.StructureDefinitionDifferentialComponent();

        SimpleAccessorCache cache = new SimpleAccessorCache();
        // (no elements are put into the cache – it will never be asked)

        StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(cache, diff);

        // act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // assert
        assertNotNull("Result must never be null", result);
        assertTrue("Result should be empty when no elements are present", result.isEmpty());
    }

    /**
     * Verifies that {@code getElement()} correctly delegates to the underlying
     * {@link StructureDefinition.StructureDefinitionDifferentialComponent} and that the
     * {@link IAccessorCache} is used to turn each {@link ElementDefinition} into an
     * {@link IElementDefinitionAccessor}.
     */
    @Test
    public void testGetElement_WithElements() {
        // arrange – create two distinct ElementDefinition instances
        ElementDefinition elem1 = new ElementDefinition();
        elem1.setId("elem1");
        ElementDefinition elem2 = new ElementDefinition();
        elem2.setId("elem2");

        // differential component that contains the two elements
        StructureDefinition.StructureDefinitionDifferentialComponent diff =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        diff.addElement(elem1);
        diff.addElement(elem2);

        // cache that returns a dedicated SimpleElementDefinitionAccessor for each element
        SimpleAccessorCache cache = new SimpleAccessorCache();
        SimpleElementDefinitionAccessor accessor1 = new SimpleElementDefinitionAccessor(elem1);
        SimpleElementDefinitionAccessor accessor2 = new SimpleElementDefinitionAccessor(elem2);
        cache.register(elem1, accessor1);
        cache.register(elem2, accessor2);

        StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(cache, diff);

        // act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // assert – size and order are preserved
        assertNotNull(result);
        assertEquals("Exactly two accessors should be returned", 2, result.size());
        assertSame("First element should be the accessor for elem1", accessor1, result.get(0));
        assertSame("Second element should be the accessor for elem2", accessor2, result.get(1));
    }
}
