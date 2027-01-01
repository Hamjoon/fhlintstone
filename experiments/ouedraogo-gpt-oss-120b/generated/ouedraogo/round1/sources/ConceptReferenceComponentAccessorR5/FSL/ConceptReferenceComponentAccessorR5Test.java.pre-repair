package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptReferenceComponentAccessorR5Test {

    /** Helper to create the accessor under test with a mocked cache. */
    private ConceptReferenceComponentAccessorR5 createAccessor(ConceptReferenceComponent component) {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        return new ConceptReferenceComponentAccessorR5(cache, component);
    }

    @Test
    public void getCode_returnsPresentOptional_whenCodeIsSet() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("myCode");
        ConceptReferenceComponentAccessorR5 accessor = createAccessor(component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Optional should be present", result.isPresent());
        assertEquals("myCode", result.get());
    }

    @Test
    public void getCode_returnsEmptyOptional_whenCodeIsNotSet() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no code set
        ConceptReferenceComponentAccessorR5 accessor = createAccessor(component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Optional should be empty", result.isPresent());
    }

    @Test
    public void getDisplay_returnsPresentOptional_whenDisplayIsSet() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("myDisplay");
        ConceptReferenceComponentAccessorR5 accessor = createAccessor(component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertTrue("Optional should be present", result.isPresent());
        assertEquals("myDisplay", result.get());
    }

    @Test
    public void getDisplay_returnsEmptyOptional_whenDisplayIsNotSet() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no display set
        ConceptReferenceComponentAccessorR5 accessor = createAccessor(component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertFalse("Optional should be empty", result.isPresent());
    }

    @Test
    public void equalsAndHashCode_behaveAccordingToUnderlyingComponent() {
        // arrange – two different components
        ConceptReferenceComponent compA = new ConceptReferenceComponent();
        compA.setCode("codeA");
        ConceptReferenceComponent compB = new ConceptReferenceComponent();
        compB.setCode("codeB");

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptReferenceComponentAccessorR5 accessorA1 = new ConceptReferenceComponentAccessorR5(cache, compA);
        ConceptReferenceComponentAccessorR5 accessorA2 = new ConceptReferenceComponentAccessorR5(cache, compA);
        ConceptReferenceComponentAccessorR5 accessorB  = new ConceptReferenceComponentAccessorR5(cache, compB);

        // act & assert
        // same component → equal & same hashCode
        assertEquals(accessorA1, accessorA2);
        assertEquals(accessorA1.hashCode(), accessorA2.hashCode());

        // different component → not equal
        assertNotEquals(accessorA1, accessorB);
    }

    @Test
    public void toString_doesNotThrow_andReturnsNonNull() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("c");
        ConceptReferenceComponentAccessorR5 accessor = createAccessor(component);

        // act
        String representation = accessor.toString();

        // assert
        assertNotNull("toString should never return null", representation);
        // not asserting exact format because it is defined in the superclass
    }
}
