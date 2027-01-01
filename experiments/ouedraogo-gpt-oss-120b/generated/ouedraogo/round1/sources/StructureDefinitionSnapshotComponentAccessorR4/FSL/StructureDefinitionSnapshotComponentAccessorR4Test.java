package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StructureDefinitionSnapshotComponentAccessorR4Test {

    /**
     * Helper that creates a minimal accessor instance.
     */
    private StructureDefinitionSnapshotComponentAccessorR4 createAccessor(
            IAccessorCache cache,
            StructureDefinitionSnapshotComponent snapshot) {
        return new StructureDefinitionSnapshotComponentAccessorR4(cache, snapshot);
    }

    @Test
    public void getElement_returnsEmptyListWhenSnapshotHasNoElements() {
        // arrange
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent(); // empty

        StructureDefinitionSnapshotComponentAccessorR4 accessor = createAccessor(cache, snapshot);

        // act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // the cache must never be consulted because there are no elements
        Mockito.verifyZeroInteractions(cache);
    }

    @Test
    public void getElement_returnsImmutableListWithAccessorsInSameOrder() {
        // arrange
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        // create two distinct ElementDefinition instances
        ElementDefinition ed1 = new ElementDefinition();
        ed1.setId("ed1");
        ElementDefinition ed2 = new ElementDefinition();
        ed2.setId("ed2");

        snapshot.addElement(ed1);
        snapshot.addElement(ed2); // now snapshot.hasElement() == true

        // mock the cache to return a distinct accessor for each element
        IElementDefinitionAccessor accessor1 = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor accessor2 = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(ed1, IElementDefinitionAccessor.class)).thenReturn(accessor1);
        Mockito.when(cache.getAccessor(ed2, IElementDefinitionAccessor.class)).thenReturn(accessor2);

        StructureDefinitionSnapshotComponentAccessorR4 accessor = createAccessor(cache, snapshot);

        // act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // assert list content and order
        assertThat(result, contains(accessor1, accessor2));
        assertEquals(2, result.size());

        // verify that the cache was asked exactly once per element with the correct arguments
        Mockito.verify(cache, Mockito.times(1)).getAccessor(ed1, IElementDefinitionAccessor.class);
        Mockito.verify(cache, Mockito.times(1)).getAccessor(ed2, IElementDefinitionAccessor.class);

        // the returned list must be immutable – attempting to modify it should throw
        try {
            result.add(Mockito.mock(IElementDefinitionAccessor.class));
            fail("Expected UnsupportedOperationException when modifying the immutable list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void getElement_usesCacheArgumentExactlyAsProvided() {
        // arrange
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        ElementDefinition element = new ElementDefinition();
        element.setId("unique");
        snapshot.addElement(element);

        IElementDefinitionAccessor mockedAccessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.eq(element), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(mockedAccessor);

        StructureDefinitionSnapshotComponentAccessorR4 accessor = createAccessor(cache, snapshot);

        // act
        accessor.getElement();

        // capture the arguments passed to the cache
        ArgumentCaptor<Object> objectCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Class<?>> classCaptor = ArgumentCaptor.forClass(Class.class);
        Mockito.verify(cache).getAccessor(objectCaptor.capture(), classCaptor.capture());

        assertSame(element, objectCaptor.getValue());
        assertEquals(IElementDefinitionAccessor.class, classCaptor.getValue());
    }

    @Test
    public void equalsAndHashCode_behaveConsistently() {
        // arrange two equal accessors (same cache instance and same snapshot instance)
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        StructureDefinitionSnapshotComponentAccessorR4 accessorA =
                createAccessor(cache, snapshot);
        StructureDefinitionSnapshotComponentAccessorR4 accessorB =
                createAccessor(cache, snapshot);

        // act / assert
        assertEquals(accessorA, accessorB);
        assertEquals(accessorA.hashCode(), accessorB.hashCode());

        // different snapshot -> not equal
        StructureDefinitionSnapshotComponent otherSnapshot = new StructureDefinitionSnapshotComponent();
        StructureDefinitionSnapshotComponentAccessorR4 accessorC =
                createAccessor(cache, otherSnapshot);
        assertNotEquals(accessorA, accessorC);
    }

    @Test
    public void toString_isNotNullAndContainsClassName() {
        // arrange
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        StructureDefinitionSnapshotComponentAccessorR4 accessor = createAccessor(cache, snapshot);

        // act
        String description = accessor.toString();

        // assert
        assertNotNull(description);
        assertThat(description, containsString(StructureDefinitionSnapshotComponentAccessorR4.class.getSimpleName()));
    }
}
