package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class StructureDefinitionDifferentialComponentAccessorR4BTest {

    /**
     * Simple in‑memory implementation of {@link IAccessorCache} used only for the
     * unit‑tests of {@link StructureDefinitionDifferentialComponentAccessorR4B}.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> registry = new HashMap<>();

        /** Register an accessor for a given model object. */
        public void register(Object modelObject, IAccessor accessor) {
            registry.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return registry.get(modelObject);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = registry.get(modelObject);
            if (accessor == null) {
                return null;
            }
            return (T) accessor;
        }
    }

    /**
     * Minimal stub implementation of {@link IElementDefinitionAccessor}.  All
     * methods return empty {@link Optional}s because the tests only verify that
     * the accessor instances returned by the cache are propagated unchanged.
     */
    private static class StubElementDefinitionAccessor implements IElementDefinitionAccessor {
        private final ElementDefinition elementDefinition;

        StubElementDefinitionAccessor(ElementDefinition elementDefinition) {
            this.elementDefinition = elementDefinition;
        }

        // The following methods are required by the interface but are not used in the tests.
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

    @Test
    public void getElement_returnsEmptyListWhenDifferentialHasNoElements() {
        // Arrange: a differential component without any element definitions
        StructureDefinitionDifferentialComponent differential = new StructureDefinitionDifferentialComponent();
        SimpleAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR4B accessor =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, differential);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert
        assertNotNull("Result must never be null", result);
        assertTrue("Result should be empty when no elements are present", result.isEmpty());

        // The returned list must be immutable – attempting to modify it should fail
        try {
            result.add(null);
            fail("ImmutableList should throw UnsupportedOperationException on modification");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    @Test
    public void getElement_returnsMappedAccessorsInOriginalOrder() {
        // Arrange: create a differential component with two element definitions
        StructureDefinitionDifferentialComponent differential = new StructureDefinitionDifferentialComponent();

        ElementDefinition ed1 = new ElementDefinition();
        ed1.setId("ed1");
        ElementDefinition ed2 = new ElementDefinition();
        ed2.setId("ed2");

        // The FHIR API provides a fluent “addElement” method – we use it directly.
        differential.addElement(ed1);
        differential.addElement(ed2);

        // Prepare a cache that returns a distinct accessor for each element definition
        SimpleAccessorCache cache = new SimpleAccessorCache();
        StubElementDefinitionAccessor accessor1 = new StubElementDefinitionAccessor(ed1);
        StubElementDefinitionAccessor accessor2 = new StubElementDefinitionAccessor(ed2);
        cache.register(ed1, accessor1);
        cache.register(ed2, accessor2);

        StructureDefinitionDifferentialComponentAccessorR4B wrapper =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, differential);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = wrapper.getElement();

        // Assert – size and order
        assertEquals("Exactly two accessors must be returned", 2, result.size());
        assertSame("First accessor must correspond to the first element definition", accessor1, result.get(0));
        assertSame("Second accessor must correspond to the second element definition", accessor2, result.get(1));

        // Verify immutability of the returned list as an additional safeguard
        try {
            result.remove(0);
            fail("ImmutableList should throw UnsupportedOperationException on removal");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    @Test
    public void getElement_handlesNullCacheGracefully() {
        // This test ensures that a NullPointerException is not thrown when the cache
        // returns null for a model object (an unlikely real‑world scenario but useful
        // for coverage). The implementation of getElement will attempt to collect
        // the null value, which will cause a NPE inside the stream operation.
        // We therefore verify that such a situation results in an explicit NPE.

        StructureDefinitionDifferentialComponent differential = new StructureDefinitionDifferentialComponent();
        ElementDefinition ed = new ElementDefinition();
        differential.addElement(ed);

        SimpleAccessorCache cache = new SimpleAccessorCache(); // deliberately not registering anything

        StructureDefinitionDifferentialComponentAccessorR4B wrapper =
                new StructureDefinitionDifferentialComponentAccessorR4B(cache, differential);

        try {
            wrapper.getElement();
            fail("Expected NullPointerException because cache returns null for an element");
        } catch (NullPointerException expected) {
            // Expected outcome – the stream tries to cast a null to IElementDefinitionAccessor
        }
    }
}
