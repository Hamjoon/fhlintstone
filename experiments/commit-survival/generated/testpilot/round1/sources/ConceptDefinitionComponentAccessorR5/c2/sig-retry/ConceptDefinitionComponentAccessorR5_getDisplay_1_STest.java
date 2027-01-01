// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5
// public Optional<String> getDisplay()
public class ConceptDefinitionComponentAccessorR5_getDisplay_1_STest {

    @Test
    public void testGetDisplay() {
        // The wrapped FHIR R5 element is a *nested* type of CodeSystem, therefore it has to be
        // written as Outer.Inner (fully qualified, because the simple name is ambiguous between
        // the different FHIR version models).
        final org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent element =
                new org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent();

        final ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(element, Mockito.mock(IAccessorCache.class));

        // No display has been set on the element -> the accessor must report an empty Optional.
        final Optional<String> withoutDisplay = accessor.getDisplay();
        assertNotNull("getDisplay() must never return null", withoutDisplay);
        assertThat(withoutDisplay, Matchers.equalTo(Optional.<String>empty()));
        assertFalse("getDisplay() must be empty while no display is set", withoutDisplay.isPresent());

        // Set a display value on the wrapped element.
        final String expectedDisplay = "Test concept display";
        element.setDisplay(expectedDisplay);

        // The accessor must now expose the very same value.
        final Optional<String> withDisplay = accessor.getDisplay();
        assertNotNull("getDisplay() must never return null", withDisplay);
        assertTrue("getDisplay() must be present once a display is set", withDisplay.isPresent());
        assertThat(withDisplay, Matchers.equalTo(Optional.of(expectedDisplay)));
        assertEquals(expectedDisplay, withDisplay.get());
    }
}
