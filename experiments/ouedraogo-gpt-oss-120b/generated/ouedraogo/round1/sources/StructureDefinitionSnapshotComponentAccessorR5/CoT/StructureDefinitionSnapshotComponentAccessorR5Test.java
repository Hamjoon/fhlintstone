package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StructureDefinitionSnapshotComponentAccessorR5Test {

    /** -----------------------------------------------------------------------
     *  Helper classes
     *  --------------------------------------------------------------------- */

    /**
     * Simple {@link IAccessorCache} implementation that returns a pre‑registered
     * {@link IElementDefinitionAccessor} for each {@link ElementDefinition} it
     * receives.  For any other type it returns {@code null}.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        private final Map<ElementDefinition, IElementDefinitionAccessor> elementMap = new HashMap<>();

        void register(ElementDefinition element, IElementDefinitionAccessor accessor) {
            elementMap.put(element, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IElementDefinitionAccessor.class && modelObject instanceof ElementDefinition) {
                return (T) elementMap.get(modelObject);
            }
            return null;
        }
    }

    /** -----------------------------------------------------------------------
     *  Public method signatures of StructureDefinitionSnapshotComponentAccessorR5
     *  --------------------------------------------------------------------- *
     *
     *  1) public StructureDefinitionSnapshotComponentAccessorR5(
     *         IAccessorCache cache,
     *         StructureDefinitionSnapshotComponent snapshotComponent)
     *
     *  2) public ImmutableList<IElementDefinitionAccessor> getElement()
     *
     */

    /** -----------------------------------------------------------------------
     *  1. Basic functionality – snapshot contains elements
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetElement_WithElements_ReturnsWrappedAccessors() {
        // arrange – create two real ElementDefinition objects
        ElementDefinition ed1 = new ElementDefinition();
        ed1.setId("ed1");
        ElementDefinition ed2 = new ElementDefinition();
        ed2.setId("ed2");

        // create the snapshot component and add the elements
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();
        snapshot.addElement(ed1);
        snapshot.addElement(ed2);

        // create a simple cache that returns a distinct mock accessor for each element
        SimpleAccessorCache cache = new SimpleAccessorCache();

        IElementDefinitionAccessor mockAcc1 = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor mockAcc2 = Mockito.mock(IElementDefinitionAccessor.class);

        // optional – make the mocks behave like a minimal accessor (return empty optionals)
        Mockito.when(mockAcc1.getId()).thenReturn(Optional.of("ed1"));
        Mockito.when(mockAcc2.getId()).thenReturn(Optional.of("ed2"));

        cache.register(ed1, mockAcc1);
        cache.register(ed2, mockAcc2);

        // act – create the accessor under test and invoke getElement()
        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, snapshot);

        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // assert – list size and identity of returned accessors
        assertThat(result, hasSize(2));
        assertThat(result, containsInAnyOrder(mockAcc1, mockAcc2));
    }

    /** -----------------------------------------------------------------------
     *  2. Edge case – snapshot has no elements
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetElement_EmptySnapshot_ReturnsEmptyImmutableList() {
        // arrange – snapshot with no elements
        StructureDefinitionSnapshotComponent emptySnapshot = new StructureDefinitionSnapshotComponent();

        // a dummy cache – it will never be asked for an accessor because there are no elements
        IAccessorCache dummyCache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(dummyCache, emptySnapshot);

        // act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // assert – empty list and immutability
        assertTrue(result.isEmpty());

        // trying to modify the list must throw UnsupportedOperationException
        try {
            result.add(Mockito.mock(IElementDefinitionAccessor.class));
            fail("Expected UnsupportedOperationException when modifying the immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }

    /** -----------------------------------------------------------------------
     *  3. Edge case – snapshotComponent is null
     *  --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullSnapshot_ThrowsNPE() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        // The super‑constructor will attempt to pass the null snapshot to the parent
        // which will eventually cause a NPE when any method is invoked.
        new StructureDefinitionSnapshotComponentAccessorR5(cache, null);
    }

    /** -----------------------------------------------------------------------
     *  4. Edge case – cache is null
     *  --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCache_ThrowsNPE() {
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();
        // Passing a null cache should cause a NPE either in this class or in the super‑class.
        new StructureDefinitionSnapshotComponentAccessorR5(null, snapshot);
    }

    /** -----------------------------------------------------------------------
     *  5. Verify that getElement() never returns null (even when underlying cache
     *     returns null for an element). This tests defensive handling inside the
     *     accessor.
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetElement_CacheReturnsNull_ForAnElement_ResultsInNullInList() {
        // arrange – one real element definition
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed");

        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();
        snapshot.addElement(ed);

        // cache that deliberately returns null for the element
        IAccessorCache cache = new IAccessorCache() {
            @Override
            public IAccessor getAccessor(Object modelObject) {
                return null;
            }

            @Override
            @SuppressWarnings("unchecked")
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                return null; // return null on purpose
            }
        };

        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                new StructureDefinitionSnapshotComponentAccessorR5(cache, snapshot);

        // act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // assert – list contains a single null entry (the implementation does not filter nulls)
        // The contract of the class does not guarantee non‑null entries, but we verify the
        // actual behaviour.
        assertThat(result, hasSize(1));
        assertNull(result.get(0));
    }
}
