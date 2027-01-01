// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B
// public Optional<String> getDisplay()
public class ConceptReferenceComponentAccessorR4B_getDisplay_2_STest {

    @Test
    public void testGetDisplay() {
        // Arrange: a mocked concept reference component together with a mocked accessor cache
        ConceptReferenceComponent component = Mockito.mock(ConceptReferenceComponent.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final String expectedDisplay = "Reference to the requested concept";
        Mockito.when(component.getDisplay()).thenReturn(expectedDisplay);

        // Act: wrap the component in the R4B accessor and read the display
        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(component, cache);

        Optional<String> display = accessor.getDisplay();

        // Assert: the display is handed out as a present Optional carrying the component's value
        assertNotNull("getDisplay() must never return null", display);
        assertThat(display, Matchers.equalTo(Optional.of(expectedDisplay)));
        assertThat(display.isPresent(), Matchers.is(true));
        assertThat(display.get(), Matchers.equalTo(expectedDisplay));

        // The accessor simply forwards the value, so the underlying component is queried
        Mockito.verify(component).getDisplay();
    }
}
