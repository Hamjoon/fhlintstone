// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ConceptReference;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR4B_getDisplay_2_SUTest {

    @Test
    public void testGetDisplay() {
        // The accessor only needs the cache as a collaborator, which is mocked here.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the component carries a display value -------------------
        ConceptReference.ConceptReferenceComponent component =
                new ConceptReference.ConceptReferenceComponent();
        component.setDisplay("Test display");

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(cache, component);

        Optional<String> display = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertTrue("getDisplay() must be present for a component with a display value",
                display.isPresent());
        assertThat(display, Matchers.equalTo(Optional.of("Test display")));

        // --- case 2: the component has no display value ----------------------
        ConceptReferenceComponentAccessorR4B emptyAccessor =
                new ConceptReferenceComponentAccessorR4B(cache,
                        new ConceptReference.ConceptReferenceComponent());

        Optional<String> emptyDisplay = emptyAccessor.getDisplay();

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertThat(emptyDisplay, Matchers.equalTo(Optional.<String>empty()));
    }
}
