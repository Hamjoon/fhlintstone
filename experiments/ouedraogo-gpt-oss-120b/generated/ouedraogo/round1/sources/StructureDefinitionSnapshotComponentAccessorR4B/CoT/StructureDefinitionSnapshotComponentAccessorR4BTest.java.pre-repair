package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StructureDefinitionSnapshotComponentAccessorR4BTest {

    /**
     * Helper method to create a minimal {@link IElementDefinitionAccessor} mock.
     */
    private static IElementDefinitionAccessor createDummyElementDefinitionAccessor() {
        IElementDefinitionAccessor mock = Mockito.mock(IElementDefinitionAccessor.class);
        // All optional getters return empty – sufficient for the test.
        Mockito.when(mock.getId()).thenReturn(Optional.empty());
        Mockito.when(mock.getPath()).thenReturn(Optional.empty());
        Mockito.when(mock.getMin()).thenReturn(Optional.empty());
        Mockito.when(mock.getMax()).thenReturn(Optional.empty());
        Mockito.when(mock.getDefinition()).thenReturn(Optional.empty());
        Mockito.when(mock.getShort()).thenReturn(Optional.empty());
        Mockito.when(mock.getFixed()).thenReturn(Optional.empty());
        Mockito.when(mock.getPattern()).thenReturn(Optional.empty());
        Mockito.when(mock.getBinding()).thenReturn(Optional.empty());
        Mockito.when(mock.getType()).thenReturn(ImmutableList.of());
        return mock;
    }

    @Test
    public void testGetElement_WithElements_ReturnsWrappedAccessors() {
        // Arrange – create a snapshot component with two elements
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();
        ElementDefinition el1 = new ElementDefinition();
        ElementDefinition el2 = new ElementDefinition();
        snapshot.addElement(el1);
        snapshot.addElement(el2);

        // Mock the cache to return a distinct accessor for each element
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IElementDefinitionAccessor accessor1 = createDummyElementDefinitionAccessor();
        IElementDefinitionAccessor accessor2 = createDummyElementDefinitionAccessor();

        Mockito.when(cache.getAccessor(el1, IElementDefinitionAccessor.class)).thenReturn(accessor1);
        Mockito.when(cache.getAccessor(el2, IElementDefinitionAccessor.class)).thenReturn(accessor2);

        // Act
        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, snapshot);
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert
        assertThat(result, is(notNullValue()));
        assertThat(result.size(), is(2));
        // The list must contain the exact accessor instances supplied by the cache
        assertThat(result, contains(accessor1, accessor2));
    }

    @Test
    public void testGetElement_EmptySnapshot_ReturnsEmptyList() {
        // Arrange – snapshot without any elements
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        // No interactions with the cache are expected because there are no elements

        // Act
        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, snapshot);
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert
        assertThat(result, is(notNullValue()));
        assertThat(result.isEmpty(), is(true));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCache_ThrowsNPE() {
        // Arrange
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        // Act
        new StructureDefinitionSnapshotComponentAccessorR4B(null, snapshot);
        // Expect NPE
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullSnapshot_ThrowsNPE() {
        // Arrange
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Act
        new StructureDefinitionSnapshotComponentAccessorR4B(cache, null);
        // Expect NPE
    }

    @Test(expected = NullPointerException.class)
    public void testGetElement_CacheReturnsNull_ThrowsNPE() {
        // Arrange – snapshot with a single element
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();
        ElementDefinition element = new ElementDefinition();
        snapshot.addElement(element);

        // Cache returns null instead of an accessor
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(element, IElementDefinitionAccessor.class)).thenReturn(null);

        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, snapshot);

        // Act – this should trigger a NullPointerException inside the stream map
        accessor.getElement();
    }

    @Test
    public void testGetElement_DoesNotModifyOriginalList() {
        // Arrange – create snapshot with one element
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();
        ElementDefinition element = new ElementDefinition();
        snapshot.addElement(element);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IElementDefinitionAccessor dummyAccessor = createDummyElementDefinitionAccessor();
        Mockito.when(cache.getAccessor(element, IElementDefinitionAccessor.class)).thenReturn(dummyAccessor);

        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, snapshot);

        // Act – retrieve the list
        ImmutableList<IElementDefinitionAccessor> firstCall = accessor.getElement();

        // Try to modify the returned list (should be impossible because ImmutableList)
        try {
            firstCall.add(dummyAccessor);
            fail("ImmutableList should not allow modification");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Assert – original snapshot still has exactly one element
        assertThat(snapshot.getElement().size(), is(1));
    }
}
