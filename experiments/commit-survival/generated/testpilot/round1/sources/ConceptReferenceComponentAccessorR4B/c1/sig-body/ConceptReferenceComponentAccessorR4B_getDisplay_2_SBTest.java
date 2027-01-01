// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.hl7.fhir.r4.model.CodeableConcept;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B
// public Optional<String> getDisplay()
// @Override
//     public Optional<String> getDisplay() {
//         if (this.component.hasDisplay()) {
//             return Optional.of(this.component.getDisplay());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptReferenceComponentAccessorR4B_getDisplay_2_SBTest {

    @Test
    public void testGetDisplay() {
        // --- Case 1: the wrapped component carries a display -> Optional.of(display) ---
        CodeableConcept componentWithDisplay = Mockito.mock(CodeableConcept.class);
        Mockito.when(componentWithDisplay.hasDisplay()).thenReturn(true);
        Mockito.when(componentWithDisplay.getDisplay()).thenReturn("Headache");

        ConceptReferenceComponentAccessorR4B accessorWithDisplay =
                new ConceptReferenceComponentAccessorR4B(componentWithDisplay);

        Optional<String> displayResult = accessorWithDisplay.getDisplay();

        assertNotNull("getDisplay() must never return null", displayResult);
        assertTrue("A present display must be wrapped in an Optional", displayResult.isPresent());
        assertEquals("Headache", displayResult.get());
        assertThat(displayResult, Matchers.equalTo(Optional.of("Headache")));

        // verify the accessor really delegates to the wrapped component
        Mockito.verify(componentWithDisplay).hasDisplay();
        Mockito.verify(componentWithDisplay).getDisplay();

        // --- Case 2: the wrapped component has no display -> Optional.empty() ---
        CodeableConcept componentWithoutDisplay = Mockito.mock(CodeableConcept.class);
        Mockito.when(componentWithoutDisplay.hasDisplay()).thenReturn(false);

        ConceptReferenceComponentAccessorR4B accessorWithoutDisplay =
                new ConceptReferenceComponentAccessorR4B(componentWithoutDisplay);

        Optional<String> emptyResult = accessorWithoutDisplay.getDisplay();

        assertNotNull("getDisplay() must never return null", emptyResult);
        assertFalse("A missing display must result in an empty Optional", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));

        // the display value must not be read when hasDisplay() is false
        Mockito.verify(componentWithoutDisplay).hasDisplay();
        Mockito.verify(componentWithoutDisplay, Mockito.never()).getDisplay();
    }
}
