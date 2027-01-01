package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class StructureDefinitionSnapshotComponentAccessorR4BTest {

    /** Simple in‑memory cache used only for the tests. */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        void register(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = map.get(modelObject);
            return accessor == null ? null : (T) accessor;
        }
    }

    /** Minimal implementation of {@link IElementDefinitionAccessor}. All optional data are empty. */
    private static class SimpleElementDefinitionAccessor implements IElementDefinitionAccessor {
        private final ElementDefinition elementDefinition;

        SimpleElementDefinitionAccessor(ElementDefinition elementDefinition) {
            this.elementDefinition = elementDefinition;
        }

        // The following methods are required by the interface – they return empty values because
        // the tests only need to verify that the correct accessor instance is returned.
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
    public void testGetElementReturnsEmptyWhenNoElements() {
        // Arrange – a snapshot component with no element definitions
        StructureDefinition.StructureDefinitionSnapshotComponent snapshot =
                new StructureDefinition.StructureDefinitionSnapshotComponent();

        SimpleAccessorCache cache = new SimpleAccessorCache();

        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, snapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert
        assertNotNull("Result must never be null", result);
        assertTrue("Result must be empty when the snapshot has no elements", result.isEmpty());
        assertTrue("Result must be an ImmutableList", result instanceof ImmutableList);
    }

    @Test
    public void testGetElementReturnsWrappedAccessorsInOrder() {
        // Arrange – create a snapshot component with two element definitions
        StructureDefinition.StructureDefinitionSnapshotComponent snapshot =
                new StructureDefinition.StructureDefinitionSnapshotComponent();

        ElementDefinition ed1 = new ElementDefinition();
        ed1.setId("ed1");
        ElementDefinition ed2 = new ElementDefinition();
        ed2.setId("ed2");

        snapshot.addElement(ed1);
        snapshot.addElement(ed2);

        // Prepare a cache that returns a dedicated accessor for each element definition
        SimpleAccessorCache cache = new SimpleAccessorCache();
        SimpleElementDefinitionAccessor accessor1 = new SimpleElementDefinitionAccessor(ed1);
        SimpleElementDefinitionAccessor accessor2 = new SimpleElementDefinitionAccessor(ed2);
        cache.register(ed1, accessor1);
        cache.register(ed2, accessor2);

        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, snapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert – size, order, identity and immutability
        assertEquals("Result size must match number of element definitions", 2, result.size());
        assertSame("First element must be accessor for first definition", accessor1, result.get(0));
        assertSame("Second element must be accessor for second definition", accessor2, result.get(1));
        assertTrue("Result must be an ImmutableList", result instanceof ImmutableList);

        // The list returned by Guava is immutable – attempting to modify it should throw
        try {
            result.add(accessor1);
            fail("ImmutableList should throw UnsupportedOperationException on add()");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }

    @Test
    public void testGetElementHandlesNullCacheEntryGracefully() {
        // Arrange – snapshot with a single element but cache does not contain an entry for it
        StructureDefinition.StructureDefinitionSnapshotComponent snapshot =
                new StructureDefinition.StructureDefinitionSnapshotComponent();

        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed");
        snapshot.addElement(ed);

        SimpleAccessorCache cache = new SimpleAccessorCache(); // deliberately empty

        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, snapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert – the accessor returned is null (the cache returns null) but the method still
        // returns a list of the same size containing a null entry.
        assertEquals("Result size should reflect the number of elements even if cache returns null",
                1, result.size());
        assertNull("Cache miss should yield a null entry in the list", result.get(0));
    }
}
