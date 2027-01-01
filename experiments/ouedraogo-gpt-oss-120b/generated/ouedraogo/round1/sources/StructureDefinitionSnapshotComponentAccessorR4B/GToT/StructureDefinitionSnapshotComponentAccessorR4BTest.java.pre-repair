package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StructureDefinitionSnapshotComponentAccessorR4BTest {

    /**
     * Helper method to create a minimal mock {@link IElementDefinitionAccessor}.
     */
    private IElementDefinitionAccessor createMockElementDefinitionAccessor() {
        IElementDefinitionAccessor mock = Mockito.mock(IElementDefinitionAccessor.class);
        // Return empty optionals / empty lists for all accessor methods – they are not used in the tests.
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

    /**
     * Test that {@code getElement()} returns an immutable list containing the accessors
     * supplied by the cache when the underlying snapshot component has elements.
     */
    @Test
    public void testGetElement_WithElements_ReturnsAccessorsList() {
        // Arrange – create a snapshot component with a single ElementDefinition
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();
        StructureDefinition.ElementDefinition elementDef = new StructureDefinition.ElementDefinition();
        snapshot.addElement(elementDef);

        // Mock the cache to return a known accessor for the element definition
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IElementDefinitionAccessor elementAccessor = createMockElementDefinitionAccessor();
        Mockito.when(cache.getAccessor(Mockito.eq(elementDef), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(elementAccessor);

        // Create the accessor under test
        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, snapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert – list contains exactly the mocked accessor
        assertThat(result, is(notNullValue()));
        assertThat(result, hasSize(1));
        assertThat(result.get(0), is(sameInstance(elementAccessor)));

        // Verify immutability – attempting to modify should throw UnsupportedOperationException
        try {
            result.add(createMockElementDefinitionAccessor());
            fail("Expected UnsupportedOperationException when modifying the immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }

    /**
     * Test that {@code getElement()} returns an empty immutable list when the snapshot
     * component has no elements.
     */
    @Test
    public void testGetElement_WithoutElements_ReturnsEmptyList() {
        // Arrange – empty snapshot component
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        // Cache is not consulted in this path, but we still provide a mock instance
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, snapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert – empty immutable list
        assertThat(result, is(notNullValue()));
        assertThat(result, is(empty()));
        // Verify immutability
        try {
            result.add(createMockElementDefinitionAccessor());
            fail("Expected UnsupportedOperationException when adding to empty immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /**
     * Edge‑case test: the cache returns {@code null} for an element.
     * The accessor should propagate the {@code null} inside the immutable list
     * (the current implementation does not guard against this).
     * This test documents the current behaviour.
     */
    @Test
    public void testGetElement_CacheReturnsNull_ElementIsNullInResult() {
        // Arrange – snapshot with one element
        StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();
        StructureDefinition.ElementDefinition elementDef = new StructureDefinition.ElementDefinition();
        snapshot.addElement(elementDef);

        // Cache returns null for the element
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.eq(elementDef), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(null);

        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                new StructureDefinitionSnapshotComponentAccessorR4B(cache, snapshot);

        // Act
        ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();

        // Assert – list size is 1 and contains null
        assertThat(result, hasSize(1));
        assertThat(result.get(0), is(nullValue()));
    }
}
