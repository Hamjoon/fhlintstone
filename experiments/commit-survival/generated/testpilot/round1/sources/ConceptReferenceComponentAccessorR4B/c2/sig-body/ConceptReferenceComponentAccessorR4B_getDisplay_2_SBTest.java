package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ConceptReferenceComponent;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import org.mockito.Mockito;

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
        // given a component that carries a display value
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("Example display");

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(component, Mockito.mock(IAccessorCache.class));

        // when
        Optional<String> display = accessor.getDisplay();

        // then the display value is wrapped in an Optional
        assertThat(display, Matchers.notNullValue());
        assertTrue(display.isPresent());
        assertEquals("Example display", display.get());
        assertEquals(Optional.of("Example display"), display);

        // given a component without any display value
        ConceptReferenceComponent emptyComponent = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4B emptyAccessor =
                new ConceptReferenceComponentAccessorR4B(emptyComponent, Mockito.mock(IAccessorCache.class));

        // when
        Optional<String> emptyDisplay = emptyAccessor.getDisplay();

        // then an empty Optional is returned
        assertThat(emptyDisplay, Matchers.notNullValue());
        assertFalse(emptyDisplay.isPresent());
        assertEquals(Optional.empty(), emptyDisplay);
    }
}
