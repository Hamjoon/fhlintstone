package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;


import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link StructureDefinitionSnapshotComponentAccessorR5}.
 *
 * The tests cover:
 *   • Normal behaviour with an empty snapshot
 *   • Normal behaviour with populated snapshot (including cache interaction)
 *   • Edge cases such as null arguments and null list entries
 */
public class StructureDefinitionSnapshotComponentAccessorR5Test {

    /* --------------------------------------------------------------------- */
    /* Helper test doubles                                                   */
    /* --------------------------------------------------------------------- */

    /**
     * Very small stub implementation of {@link IAccessorCache}.
     * It simply returns a previously registered accessor for a given model
     * object.  This allows us to avoid using any real caching infrastructure
     * while still exercising the code path that calls {@code getCache().
     * getAccessor(...)}.
     */
    private static class DummyAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> registry = new HashMap<>();

        void register(Object modelObject, IAccessor accessor) {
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
                throw new IllegalArgumentException("No accessor registered for model object");
            }
            if (!accessorType.isInstance(accessor)) {
                throw new IllegalArgumentException(
                        "Registered accessor is not of the requested type: " + accessorType);
            }
            return (T) accessor;
        }
    }

    /**
     * Minimal stub for {@link IElementDefinitionAccessor}.  All optional
     * getters return {@link Optional#empty()} and the type list is empty.
     * The stub is sufficient for the {@code getElement()} test which only
     * checks that the accessor instances returned by the cache are propagated.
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

        // The remaining methods are inherited from the super‑interfaces
        // (IBackboneTypeAccessor, IBackboneElementAccessor, …) but they are not
        // used by the class under test, so we leave them with default
        // (empty) implementations.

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

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    /**
     * Verify that the accessor returns an empty list when the underlying
     * {@code StructureDefinitionSnapshotComponent} contains no elements.
     */
    @Test
    public void testGetElement_EmptySnapshot() {
        // Arrange
        StructureDefinitionSnapshotComponent emptySnapshot =
                new StructureDefinitionSnapshotComponent(); // no elements added
        DummyAccessorCache cache = new DummyAccessorCache();

        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, emptySnapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert
        assertNotNull("Result must never be null", result);
        assertTrue("Result should be empty for an empty snapshot", result.isEmpty());
    }

    /**
     * Verify that the accessor correctly maps each {@link ElementDefinition}
     * to an {@link IElementDefinitionAccessor} using the provided cache.
     */
    @Test
    public void testGetElement_WithElements() {
        // Arrange
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        ElementDefinition element1 = new ElementDefinition();
        element1.setId("elem1");
        ElementDefinition element2 = new ElementDefinition();
        element2.setId("elem2");

        // Populate the snapshot component
        snapshot.addElement(element1);
        snapshot.addElement(element2);

        // Prepare a dummy cache that returns a dedicated accessor for each element
        DummyAccessorCache cache = new DummyAccessorCache();
        DummyElementDefinitionAccessor accessor1 = new DummyElementDefinitionAccessor(element1);
        DummyElementDefinitionAccessor accessor2 = new DummyElementDefinitionAccessor(element2);
        cache.register(element1, accessor1);
        cache.register(element2, accessor2);

        StructureDefinitionSnapshotComponentAccessorR5 accessorUnderTest =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, snapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();

        // Assert
        assertNotNull(result);
        assertEquals("Two accessors should be returned", 2, result.size());
        // Order must be preserved (stream preserves list order)
        assertSame("First accessor should correspond to first element", accessor1, result.get(0));
        assertSame("Second accessor should correspond to second element", accessor2, result.get(1));
    }

    /**
     * Edge case: the constructor should reject a {@code null} snapshot component.
     * The superclass constructor eventually passes the component to a
     * {@code BackboneElement} constructor, which expects a non‑null argument.
     * We therefore expect a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullSnapshotComponent() {
        // Arrange
        DummyAccessorCache cache = new DummyAccessorCache();

        // Act – should throw NPE
        new StructureDefinitionSnapshotComponentAccessorR5(cache, null);
    }

    /**
     * Edge case: the snapshot component contains a {@code null} element.
     * The accessor method does not guard against null list entries, so a
     * {@link NullPointerException} is expected when the cache is consulted.
     */
    @Test(expected = NullPointerException.class)
    public void testGetElement_NullElementInList() {
        // Arrange
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        // Directly add a null entry to the underlying list.
        // The FHIR list returned by {@code getElement()} is mutable.
        snapshot.getElement().add(null);

        DummyAccessorCache cache = new DummyAccessorCache();

        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, snapshot);

        // Act – should throw NPE when processing the null entry
        accessor.getElement();
    }

    /**
     * Edge case: the cache does not contain an accessor for a given element.
     * The implementation calls {@code getCache().getAccessor(...)} which,
     * in our dummy cache, throws {@link IllegalArgumentException} when the
     * mapping is missing.  The test confirms that the exception propagates.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testGetElement_MissingAccessorInCache() {
        // Arrange
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        ElementDefinition element = new ElementDefinition();
        element.setId("unregistered");
        snapshot.addElement(element);

        // Cache deliberately left empty – no registration for 'element'
        DummyAccessorCache cache = new DummyAccessorCache();

        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, snapshot);

        // Act – should throw IllegalArgumentException because the cache cannot supply an accessor
        accessor.getElement();
    }
}
