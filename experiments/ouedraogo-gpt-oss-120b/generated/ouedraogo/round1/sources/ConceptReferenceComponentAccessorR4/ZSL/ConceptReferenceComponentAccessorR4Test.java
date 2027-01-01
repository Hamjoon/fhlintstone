package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConceptReferenceComponentAccessorR4Test {

    /** Helper to create a mock cache that does nothing. */
    private static IAccessorCache mockCache() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        // The accessor cache is not used by the methods we test, but we stub the generic
        // methods to avoid NullPointerExceptions if they are called indirectly.
        Mockito.when(cache.getAccessor(Mockito.any())).thenReturn(null);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.any())).thenReturn(null);
        return cache;
    }

    @Test
    public void testGetCode_Present() {
        // Arrange
        IAccessorCache cache = mockCache();
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("test-code");

        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertTrue("Code should be present", result.isPresent());
        assertEquals("test-code", result.get());
    }

    @Test
    public void testGetCode_Absent() {
        // Arrange
        IAccessorCache cache = mockCache();
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no code set

        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertFalse("Code should be absent", result.isPresent());
    }

    @Test
    public void testGetDisplay_Present() {
        // Arrange
        IAccessorCache cache = mockCache();
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("display-text");

        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        // Act
        Optional<String> result = accessor.getDisplay();

        // Assert
        assertTrue("Display should be present", result.isPresent());
        assertEquals("display-text", result.get());
    }

    @Test
    public void testGetDisplay_Absent() {
        // Arrange
        IAccessorCache cache = mockCache();
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no display set

        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        // Act
        Optional<String> result = accessor.getDisplay();

        // Assert
        assertFalse("Display should be absent", result.isPresent());
    }

    @Test
    public void testEqualsAndHashCode_SameInstance() {
        // Arrange
        IAccessorCache cache = mockCache();
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("c1");
        component.setDisplay("d1");

        ConceptReferenceComponentAccessorR4 accessor1 =
                new ConceptReferenceComponentAccessorR4(cache, component);
        ConceptReferenceComponentAccessorR4 accessor2 =
                new ConceptReferenceComponentAccessorR4(cache, component);

        // Act & Assert
        assertEquals("Accessors wrapping the same component and cache must be equal", accessor1, accessor2);
        assertEquals("Hash codes must be equal for equal objects", accessor1.hashCode(), accessor2.hashCode());
    }

    @Test
    public void testEqualsAndHashCode_DifferentComponent() {
        // Arrange
        IAccessorCache cache = mockCache();

        ConceptReferenceComponent componentA = new ConceptReferenceComponent();
        componentA.setCode("codeA");
        componentA.setDisplay("displayA");

        ConceptReferenceComponent componentB = new ConceptReferenceComponent();
        componentB.setCode("codeB");
        componentB.setDisplay("displayB");

        ConceptReferenceComponentAccessorR4 accessorA =
                new ConceptReferenceComponentAccessorR4(cache, componentA);
        ConceptReferenceComponentAccessorR4 accessorB =
                new ConceptReferenceComponentAccessorR4(cache, componentB);

        // Act & Assert
        assertNotEquals("Accessors with different wrapped components should not be equal", accessorA, accessorB);
    }

    @Test
    public void testImplementsInterfaces() {
        // Arrange
        IAccessorCache cache = mockCache();
        ConceptReferenceComponent component = new ConceptReferenceComponent();

        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(cache, component);

        // Assert that the accessor implements the expected accessor interfaces
        assertThat(accessor, instanceOf(IConceptReferenceComponentAccessor.class));
        assertThat(accessor, instanceOf(IBackboneElementAccessor.class));
        assertThat(accessor, instanceOf(IElementAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
        assertThat(accessor, instanceOf(IAccessor.class));
    }
}
