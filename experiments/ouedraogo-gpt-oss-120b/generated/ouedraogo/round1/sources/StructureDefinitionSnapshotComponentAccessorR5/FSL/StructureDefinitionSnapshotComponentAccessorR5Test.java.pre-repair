package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StructureDefinitionSnapshotComponentAccessorR5Test {

    /**
     * A tiny {@link IAccessorCache} implementation that records the objects it is asked to
     * wrap and returns a dynamic‑proxy that implements the requested accessor type.
     */
    private static class RecordingAccessorCache implements IAccessorCache {
        private final List<Object> accessedObjects = new ArrayList<>();

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject,
                                                                          Class<T> accessorType) {
            accessedObjects.add(modelObject);
            // Return a simple proxy – all method calls return null / default values.
            return (T) Proxy.newProxyInstance(
                    accessorType.getClassLoader(),
                    new Class[]{accessorType},
                    (proxy, method, args) -> null);
        }

        List<Object> getAccessedObjects() {
            return accessedObjects;
        }
    }

    @Test
    public void getElement_returnsEmptyListWhenSnapshotHasNoElements() {
        // Arrange – empty snapshot component
        StructureDefinitionSnapshotComponent emptySnapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();
        RecordingAccessorCache cache = new RecordingAccessorCache();

        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, emptySnapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert – list is empty and immutable
        assertNotNull("Result must never be null", result);
        assertTrue("Result should be empty when snapshot has no elements", result.isEmpty());

        // The cache must not have been asked for any element accessors
        assertTrue("Cache should not be consulted when there are no elements", cache.getAccessedObjects().isEmpty());

        // Verify immutability – Guava's ImmutableList throws UnsupportedOperationException on mutation
        try {
            result.add(null);
            fail("Expected UnsupportedOperationException when trying to modify the returned ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getElement_wrapsEachElementWithCacheAccessor_andPreservesOrder() {
        // Arrange – snapshot component with two distinct ElementDefinition objects
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();
        ElementDefinition first = new ElementDefinition();
        first.setId("first");
        ElementDefinition second = new ElementDefinition();
        second.setId("second");
        snapshot.addElement(first);
        snapshot.addElement(second);

        RecordingAccessorCache cache = new RecordingAccessorCache();

        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, snapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert – size matches the number of elements added
        assertEquals("Result list size must equal number of snapshot elements", 2, result.size());

        // Verify that each entry is a proxy implementing IElementDefinitionAccessor
        for (IElementDefinitionAccessor elementAccessor : result) {
            assertNotNull("Proxy accessor must not be null", elementAccessor);
            assertTrue("Returned accessor should be a proxy instance",
                    Proxy.isProxyClass(elementAccessor.getClass()));
        }

        // Verify ordering – the cache should have been called with the elements in the same order
        List<Object> accessed = cache.getAccessedObjects();
        assertEquals("Cache should have been consulted exactly twice", 2, accessed.size());
        assertSame("First cached object must be the first element added", first, accessed.get(0));
        assertSame("Second cached object must be the second element added", second, accessed.get(1));

        // Verify that the list returned by the accessor is immutable
        try {
            result.remove(0);
            fail("Expected UnsupportedOperationException when attempting to modify the ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getElement_returnsImmutableListEvenWhenSnapshotHasElements() {
        // Arrange – snapshot with a single element
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();
        snapshot.addElement(new ElementDefinition());

        RecordingAccessorCache cache = new RecordingAccessorCache();

        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, snapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert – list is immutable (attempt to clear should fail)
        try {
            result.clear();
            fail("Expected UnsupportedOperationException when clearing the ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
