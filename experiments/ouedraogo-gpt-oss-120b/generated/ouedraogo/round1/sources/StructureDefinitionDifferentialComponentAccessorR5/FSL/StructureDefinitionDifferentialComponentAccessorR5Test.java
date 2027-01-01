package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class StructureDefinitionDifferentialComponentAccessorR5Test {

    /**
     * Very small stub implementation of {@link IAccessorCache}. It simply returns a
     * pre‑registered accessor for a given model object. This avoids the need for any
     * external library code while still exercising the real {@code getElement()}
     * logic of the class under test.
     */
    private static class StubAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> registry = new HashMap<>();

        /** Register a concrete accessor for a model object. */
        void register(Object modelObject, IAccessor accessor) {
            registry.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return registry.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = registry.get(modelObject);
            // the test guarantees the type matches, otherwise a ClassCastException will be thrown
            return (T) accessor;
        }
    }

    /**
     * Minimal stub for {@link IElementDefinitionAccessor}. All methods return empty
     * {@link Optional}s or empty immutable lists – the test only needs the concrete
     * instance to exist, not its behaviour.
     */
    private static class DummyElementDefinitionAccessor implements IElementDefinitionAccessor {
        private final ElementDefinition wrapped;

        DummyElementDefinitionAccessor(ElementDefinition wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public Optional<String> getId() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getPath() {
            return Optional.empty();
        }

        @Override
        public Optional<Integer> getMin() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getMax() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getDefinition() {
            return Optional.empty();
        }

        @Override
        public Optional<String> getShort() {
            return Optional.empty();
        }

        @Override
        public Optional<ITypeAccessor> getFixed() {
            return Optional.empty();
        }

        @Override
        public Optional<ITypeAccessor> getPattern() {
            return Optional.empty();
        }

        @Override
        public Optional<IElementDefinitionBindingComponentAccessor> getBinding() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<IElementTypeRefComponentAccessor> getType() {
            return ImmutableList.of();
        }

        // The remaining methods come from the super‑interfaces (IBackboneTypeAccessor,
        // IBackboneElementAccessor, …). They are not required for the current tests,
        // therefore we provide default (no‑op) implementations.
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public java.util.Optional<IPropertyAccessor> getChildByName(String name) {
            return java.util.Optional.empty();
        }

        @Override
        public String toString() {
            return "DummyElementDefinitionAccessor{" + wrapped + '}';
        }
    }

    /**
     * Test that {@code getElement()} returns an empty immutable list when the
     * underlying differential component contains no elements.
     */
    @Test
    public void testGetElement_EmptyDifferential() {
        // Arrange: an empty differential component and a stub cache (no registrations needed)
        StructureDefinition.StructureDefinitionDifferentialComponent diff =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        StubAccessorCache cache = new StubAccessorCache();

        StructureDefinitionDifferentialComponentAccessorR5 accessor =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, diff);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert
        assertNotNull("Result should never be null", result);
        assertTrue("Result should be empty when no elements are present", result.isEmpty());

        // Verify immutability – Guava's ImmutableList throws UnsupportedOperationException on mutation attempts
        try {
            result.add(null);
            fail("ImmutableList should not allow add()");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    /**
     * Test that {@code getElement()} correctly forwards each {@link ElementDefinition}
     * to the cache and returns the accessors in the same order.
     */
    @Test
    public void testGetElement_WithElements() {
        // Arrange
        StructureDefinition.StructureDefinitionDifferentialComponent diff =
                new StructureDefinition.StructureDefinitionDifferentialComponent();

        ElementDefinition ed1 = new ElementDefinition();
        ed1.setId("ed1");
        ElementDefinition ed2 = new ElementDefinition();
        ed2.setId("ed2");

        diff.addElement(ed1);
        diff.addElement(ed2);

        StubAccessorCache cache = new StubAccessorCache();
        DummyElementDefinitionAccessor accessor1 = new DummyElementDefinitionAccessor(ed1);
        DummyElementDefinitionAccessor accessor2 = new DummyElementDefinitionAccessor(ed2);

        // Register the dummy accessors so that the cache returns them when asked.
        cache.register(ed1, accessor1);
        cache.register(ed2, accessor2);

        StructureDefinitionDifferentialComponentAccessorR5 wrapper =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, diff);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = wrapper.getElement();

        // Assert size and order
        assertNotNull(result);
        assertEquals("Exactly two accessors should be returned", 2, result.size());
        assertSame("First accessor must correspond to the first element", accessor1, result.get(0));
        assertSame("Second accessor must correspond to the second element", accessor2, result.get(1));

        // Verify that the list is immutable
        try {
            result.remove(0);
            fail("ImmutableList should not allow remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /**
     * Test that the accessor correctly deals with a {@code null} cache entry.
     * The implementation does not guard against a {@code null} return value from
     * {@code IAccessorCache#getAccessor(...)}; it simply propagates it into the
     * resulting list. This test confirms that behaviour.
     */
    @Test
    public void testGetElement_NullCacheEntry() {
        // Arrange
        StructureDefinition.StructureDefinitionDifferentialComponent diff =
                new StructureDefinition.StructureDefinitionDifferentialComponent();

        ElementDefinition ed = new ElementDefinition();
        ed.setId("nullEntry");
        diff.addElement(ed);

        StubAccessorCache cache = new StubAccessorCache(); // deliberately do NOT register the element

        StructureDefinitionDifferentialComponentAccessorR5 wrapper =
                new StructureDefinitionDifferentialComponentAccessorR5(cache, diff);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = wrapper.getElement();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertNull("Cache returned null, so list element should be null", result.get(0));
    }
}
