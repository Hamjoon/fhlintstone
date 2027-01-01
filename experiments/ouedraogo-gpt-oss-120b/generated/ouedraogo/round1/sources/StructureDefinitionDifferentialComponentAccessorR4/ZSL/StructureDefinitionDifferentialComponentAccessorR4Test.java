package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StructureDefinitionDifferentialComponentAccessorR4Test {

    /**
     * Simple stub implementation of {@link IAccessorCache}. It stores a mapping from
     * model objects to the accessor instances that should be returned.
     */
    private static class StubAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        /** registers an accessor for a specific model object */
        <T extends IAccessor> void register(Object modelObject, T accessor) {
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
                throw new IllegalArgumentException(
                        "No accessor registered for model object: " + modelObject);
            }
            if (!accessorType.isInstance(accessor)) {
                throw new IllegalArgumentException(
                        "Registered accessor is not of type " + accessorType.getSimpleName());
            }
            return (T) accessor;
        }
    }

    /**
     * Minimal stub accessor that implements {@link IElementDefinitionAccessor}.
     * All optional data‑accessor methods return {@code Optional.empty()} and collection
     * returning methods return empty immutable lists – sufficient for the unit tests
     * that only check identity and ordering.
     */
    private static class DummyElementDefinitionAccessor implements IElementDefinitionAccessor {
        private final ElementDefinition elementDefinition;

        DummyElementDefinitionAccessor(ElementDefinition elementDefinition) {
            this.elementDefinition = elementDefinition;
        }

        // ----------------------------------------------------------------------
        // IElementDefinitionAccessor contract – only the methods used by tests
        // ----------------------------------------------------------------------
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

        // ----------------------------------------------------------------------
        // Helper for test assertions – expose the wrapped model object
        // ----------------------------------------------------------------------
        ElementDefinition getWrappedElement() {
            return elementDefinition;
        }

        // ----------------------------------------------------------------------
        // Equality based on wrapped model object – simplifies assertions
        // ----------------------------------------------------------------------
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof DummyElementDefinitionAccessor)) return false;
            DummyElementDefinitionAccessor other = (DummyElementDefinitionAccessor) obj;
            return elementDefinition.equals(other.elementDefinition);
        }

        @Override
        public int hashCode() {
            return elementDefinition.hashCode();
        }

        @Override
        public String toString() {
            return "DummyElementDefinitionAccessor{" + elementDefinition.getIdBase() + '}';
        }
    }

    /**
     * Test that {@link StructureDefinitionDifferentialComponentAccessorR4#getElement()}
     * returns the correct immutable list when the underlying differential component
     * contains elements.
     */
    @Test
    public void getElement_returnsAccessorsInOrder_whenElementsPresent() {
        // ----- arrange -------------------------------------------------------
        // create two distinct ElementDefinition instances
        ElementDefinition elem1 = new ElementDefinition();
        elem1.setId("elem1");
        ElementDefinition elem2 = new ElementDefinition();
        elem2.setId("elem2");

        // build the differential component and add the elements
        StructureDefinition.StructureDefinitionDifferentialComponent diffComponent =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        diffComponent.addElement(elem1);
        diffComponent.addElement(elem2);

        // prepare a stub cache that returns a DummyElementDefinitionAccessor for each element
        StubAccessorCache cache = new StubAccessorCache();
        DummyElementDefinitionAccessor accessor1 = new DummyElementDefinitionAccessor(elem1);
        DummyElementDefinitionAccessor accessor2 = new DummyElementDefinitionAccessor(elem2);
        cache.register(elem1, accessor1);
        cache.register(elem2, accessor2);

        // create the accessor under test
        StructureDefinitionDifferentialComponentAccessorR4 accessorUnderTest =
                new StructureDefinitionDifferentialComponentAccessorR4(cache, diffComponent);

        // ----- act -----------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();

        // ----- assert --------------------------------------------------------
        // order must be preserved
        assertThat(result, contains(accessor1, accessor2));

        // list must be immutable – attempts to modify should throw
        try {
            result.add(accessor1);
            fail("Expected UnsupportedOperationException when modifying the immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // each accessor returned must be the exact instance supplied by the cache
        assertSame(accessor1, result.get(0));
        assertSame(accessor2, result.get(1));
    }

    /**
     * Test that {@link StructureDefinitionDifferentialComponentAccessorR4#getElement()}
     * returns an empty immutable list when the differential component has no elements.
     */
    @Test
    public void getElement_returnsEmptyList_whenNoElements() {
        // ----- arrange -------------------------------------------------------
        StructureDefinition.StructureDefinitionDifferentialComponent emptyDiff =
                new StructureDefinition.StructureDefinitionDifferentialComponent();

        // a cache is still required but it will never be consulted
        StubAccessorCache cache = new StubAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR4 accessorUnderTest =
                new StructureDefinitionDifferentialComponentAccessorR4(cache, emptyDiff);

        // ----- act -----------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();

        // ----- assert --------------------------------------------------------
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // verify immutability
        try {
            result.add(null);
            fail("Expected UnsupportedOperationException for empty immutable list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    /**
     * Verify that the accessor correctly delegates to the cache for each element
     * and that a missing registration causes an informative exception.
     */
    @Test(expected = IllegalArgumentException.class)
    public void getElement_throwsWhenCacheMissingEntry() {
        // ----- arrange -------------------------------------------------------
        ElementDefinition elem = new ElementDefinition();
        elem.setId("lonely");

        StructureDefinition.StructureDefinitionDifferentialComponent diff =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        diff.addElement(elem);

        // cache does NOT contain a mapping for 'elem'
        StubAccessorCache incompleteCache = new StubAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR4 accessorUnderTest =
                new StructureDefinitionDifferentialComponentAccessorR4(incompleteCache, diff);

        // ----- act -----------------------------------------------------------
        // this call should trigger the cache lookup and consequently throw
        accessorUnderTest.getElement();
    }
}
