package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link StructureDefinitionSnapshotComponentAccessorR4}.
 *
 * The tests cover:
 * <ul>
 *   <li>Behaviour when the wrapped {@link StructureDefinitionSnapshotComponent} contains element definitions.</li>
 *   <li>Behaviour when the wrapped component contains no element definitions.</li>
 * </ul>
 *
 * A very small in‑memory {@link IAccessorCache} implementation is used so that the tests do not rely on any
 * external mocking frameworks for library interfaces.  The {@link IElementDefinitionAccessor} instances are created
 * with Mockito because they are pure interfaces with many methods that would otherwise need to be implemented
 * manually – this is acceptable for the purpose of the test as the accessor under test only forwards the objects
 * obtained from the cache.
 */
public class StructureDefinitionSnapshotComponentAccessorR4Test {

    /** Simple mutable cache used only for the tests. */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        /** Registers a model object together with the accessor that should be returned for it. */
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
            // The cache is used only with the correct type in this test suite,
            // so an unchecked cast is safe.
            return (T) accessor;
        }
    }

    /**
     * Verifies that {@code getElement()} returns a list containing the exact accessor instances
     * that the cache supplies for each {@link ElementDefinition} stored in the snapshot component.
     */
    @Test
    public void testGetElement_WithElements_ReturnsAccessorsFromCache() {
        // Arrange ------------------------------------------------------------
        SimpleAccessorCache cache = new SimpleAccessorCache();

        // Create a snapshot component and add two element definitions.
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();
        ElementDefinition elementA = new ElementDefinition();
        ElementDefinition elementB = new ElementDefinition();
        snapshot.addElement(elementA);
        snapshot.addElement(elementB);

        // Create mock accessors for the two element definitions.
        IElementDefinitionAccessor accessorA = org.mockito.Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor accessorB = org.mockito.Mockito.mock(IElementDefinitionAccessor.class);

        // Register the mock accessors in the cache.
        cache.register(elementA, accessorA);
        cache.register(elementB, accessorB);

        // Build the accessor under test.
        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, snapshot);

        // Act ----------------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert -------------------------------------------------------------
        assertThat("Result list should contain exactly two entries", result, hasSize(2));
        // The order of elements returned by getElement() follows the order in the underlying list.
        assertThat(result.get(0), sameInstance(accessorA));
        assertThat(result.get(1), sameInstance(accessorB));
    }

    /**
     * Verifies that {@code getElement()} returns an empty immutable list when the wrapped
     * {@link StructureDefinitionSnapshotComponent} does not contain any element definitions.
     */
    @Test
    public void testGetElement_WithoutElements_ReturnsEmptyList() {
        // Arrange ------------------------------------------------------------
        SimpleAccessorCache cache = new SimpleAccessorCache();
        StructureDefinitionSnapshotComponent emptySnapshot = new StructureDefinitionSnapshotComponent();

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, emptySnapshot);

        // Act ----------------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert -------------------------------------------------------------
        assertThat("Result should be an empty immutable list", result, is(empty()));
        // Verify that the returned list is indeed immutable – attempting to add should throw.
        try {
            result.add(org.mockito.Mockito.mock(IElementDefinitionAccessor.class));
            fail("Expected UnsupportedOperationException when trying to modify the immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    /**
     * Additional sanity check: the accessor should never return {@code null}.
     */
    @Test
    public void testGetElement_NeverReturnsNull() {
        // Arrange ------------------------------------------------------------
        SimpleAccessorCache cache = new SimpleAccessorCache();
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        // No elements are added – the component is empty.
        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                new StructureDefinitionSnapshotComponentAccessorR4(cache, snapshot);

        // Act ----------------------------------------------------------------
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert -------------------------------------------------------------
        assertNotNull("getElement() must never return null", result);
    }
}
