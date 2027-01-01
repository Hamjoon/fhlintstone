package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Optional;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ConceptReferenceComponentAccessorR4B}.
 *
 * The tests cover:
 * <ul>
 *   <li>Retrieving the {@code code} when it is present or absent.</li>
 *   <li>Retrieving the {@code display} when it is present or absent.</li>
 *   <li>Basic {@code equals} / {@code hashCode} contract supplied by Lombok.</li>
 *   <li>That the accessor can be instantiated without throwing exceptions.</li>
 * </ul>
 */
public class ConceptReferenceComponentAccessorR4BTest {

    /**
     * Helper that creates a mock {@link IAccessorCache} and a new accessor instance.
     */
    private ConceptReferenceComponentAccessorR4B createAccessor(ConceptReferenceComponent component) {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        // The cache is not used by the methods under test, so a simple mock is sufficient.
        return new ConceptReferenceComponentAccessorR4B(cache, component);
    }

    @Test
    public void getCode_returnsPresentOptional_whenCodeIsSet() {
        // Arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("my-code");
        ConceptReferenceComponentAccessorR4B accessor = createAccessor(component);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertTrue("Expected code to be present", result.isPresent());
        assertEquals("my-code", result.get());
    }

    @Test
    public void getCode_returnsEmptyOptional_whenCodeIsNotSet() {
        // Arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no code set
        ConceptReferenceComponentAccessorR4B accessor = createAccessor(component);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertFalse("Expected code to be absent", result.isPresent());
    }

    @Test
    public void getDisplay_returnsPresentOptional_whenDisplayIsSet() {
        // Arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("Human readable display");
        ConceptReferenceComponentAccessorR4B accessor = createAccessor(component);

        // Act
        Optional<String> result = accessor.getDisplay();

        // Assert
        assertTrue("Expected display to be present", result.isPresent());
        assertEquals("Human readable display", result.get());
    }

    @Test
    public void getDisplay_returnsEmptyOptional_whenDisplayIsNotSet() {
        // Arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no display set
        ConceptReferenceComponentAccessorR4B accessor = createAccessor(component);

        // Act
        Optional<String> result = accessor.getDisplay();

        // Assert
        assertFalse("Expected display to be absent", result.isPresent());
    }

    @Test
    public void equals_and_hashCode_behaveAsExpected() {
        // Arrange
        ConceptReferenceComponent component1 = new ConceptReferenceComponent();
        component1.setCode("code1");
        component1.setDisplay("display1");

        ConceptReferenceComponent component2 = new ConceptReferenceComponent();
        component2.setCode("code1");
        component2.setDisplay("display1");

        IAccessorCache sharedCache = Mockito.mock(IAccessorCache.class);

        ConceptReferenceComponentAccessorR4B accessorA = new ConceptReferenceComponentAccessorR4B(sharedCache, component1);
        ConceptReferenceComponentAccessorR4B accessorB = new ConceptReferenceComponentAccessorR4B(sharedCache, component1);
        ConceptReferenceComponentAccessorR4B accessorC = new ConceptReferenceComponentAccessorR4B(sharedCache, component2);

        // Act & Assert
        // Same underlying component instance → equal
        assertEquals(accessorA, accessorB);
        assertEquals(accessorA.hashCode(), accessorB.hashCode());

        // Different component instances (even with same data) → not equal because Lombok includes the reference
        assertNotEquals(accessorA, accessorC);
    }

    @Test
    public void toString_doesNotThrow_andReturnsNonNull() {
        // Arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("code-for-toString");
        ConceptReferenceComponentAccessorR4B accessor = createAccessor(component);

        // Act
        String representation = accessor.toString();

        // Assert
        assertNotNull("toString() should never return null", representation);
        // The exact format is not defined; we only assert that it contains the class name.
        assertThat(representation, containsString(ConceptReferenceComponentAccessorR4B.class.getSimpleName()));
    }
}
