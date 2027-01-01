package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;
import java.util.Optional;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit tests for {@link ConceptReferenceComponentAccessorR5}.
 *
 * These tests verify the behaviour of {@code getCode()} and {@code getDisplay()}
 * under both present and absent conditions.  The accessor hierarchy is exercised
 * only insofar as it is required for construction – a mock {@link IAccessorCache}
 * is supplied because the cache is not used by the methods under test.
 */
public class ConceptReferenceComponentAccessorR5Test {

    /** Helper creates a new accessor wrapping the supplied component. */
    private ConceptReferenceComponentAccessorR5 createAccessor(ConceptReferenceComponent component) {
        IAccessorCache mockCache = Mockito.mock(IAccessorCache.class);
        // The cache is not consulted by getCode()/getDisplay(), so a simple mock is sufficient.
        return new ConceptReferenceComponentAccessorR5(mockCache, component);
    }

    /* --------------------------------------------------------------------- */
    /* getCode()                                                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetCode_WhenComponentHasCode_ShouldReturnOptionalWithValue() {
        // Arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        String expectedCode = "ABC-123";
        component.setCode(expectedCode); // hasCode() becomes true
        ConceptReferenceComponentAccessorR5 accessor = createAccessor(component);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertTrue("Optional should be present when code is set", result.isPresent());
        assertEquals("Returned code should match the one set on the component",
                     expectedCode, result.get());
    }

    @Test
    public void testGetCode_WhenComponentHasNoCode_ShouldReturnEmptyOptional() {
        // Arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no code set
        ConceptReferenceComponentAccessorR5 accessor = createAccessor(component);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertFalse("Optional should be empty when component has no code", result.isPresent());
    }

    @Test
    public void testGetCode_WhenCodeIsEmptyString_ShouldTreatAsAbsent() {
        // Arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode(""); // According to FHIR model, empty string does NOT make hasCode() true
        ConceptReferenceComponentAccessorR5 accessor = createAccessor(component);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        // The underlying model treats an empty string as "no code"
        assertFalse("Empty string should be considered as absent code", result.isPresent());
    }

    /* --------------------------------------------------------------------- */
    /* getDisplay()                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetDisplay_WhenComponentHasDisplay_ShouldReturnOptionalWithValue() {
        // Arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        String expectedDisplay = "Test Display Text";
        component.setDisplay(expectedDisplay); // hasDisplay() becomes true
        ConceptReferenceComponentAccessorR5 accessor = createAccessor(component);

        // Act
        Optional<String> result = accessor.getDisplay();

        // Assert
        assertTrue("Optional should be present when display is set", result.isPresent());
        assertEquals("Returned display should match the one set on the component",
                     expectedDisplay, result.get());
    }

    @Test
    public void testGetDisplay_WhenComponentHasNoDisplay_ShouldReturnEmptyOptional() {
        // Arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no display set
        ConceptReferenceComponentAccessorR5 accessor = createAccessor(component);

        // Act
        Optional<String> result = accessor.getDisplay();

        // Assert
        assertFalse("Optional should be empty when component has no display", result.isPresent());
    }

    @Test
    public void testGetDisplay_WhenDisplayIsEmptyString_ShouldTreatAsAbsent() {
        // Arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay(""); // Empty string should not be considered a valid display
        ConceptReferenceComponentAccessorR5 accessor = createAccessor(component);

        // Act
        Optional<String> result = accessor.getDisplay();

        // Assert
        assertFalse("Empty string should be considered as absent display", result.isPresent());
    }

    /* --------------------------------------------------------------------- */
    /* Additional sanity check: accessor does not interfere with component  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAccessorDoesNotMutateUnderlyingComponent() {
        // Arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("originalCode");
        component.setDisplay("originalDisplay");
        ConceptReferenceComponentAccessorR5 accessor = createAccessor(component);

        // Act
        // Call getters – they should be read‑only
        accessor.getCode();
        accessor.getDisplay();

        // Assert – component values remain unchanged
        assertEquals("Component code should stay unchanged after accessor calls",
                     "originalCode", component.getCode());
        assertEquals("Component display should stay unchanged after accessor calls",
                     "originalDisplay", component.getDisplay());
    }
}
