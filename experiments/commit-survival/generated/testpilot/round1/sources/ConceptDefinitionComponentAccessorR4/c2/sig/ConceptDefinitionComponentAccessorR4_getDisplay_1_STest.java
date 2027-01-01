// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ConceptDefinitionComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public Optional<String> getDisplay()
public class ConceptDefinitionComponentAccessorR4_getDisplay_1_STest {

    @Test
    public void testGetDisplay() {
        // given a component that carries a display value
        final ConceptDefinitionComponent component = new ConceptDefinitionComponent();
        component.setDisplay("Example concept display");

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(component, cache);

        // when the display is requested
        final Optional<String> display = accessor.getDisplay();

        // then the display is wrapped in an Optional and passed through unchanged
        assertThat(display, Matchers.notNullValue());
        assertThat(display.isPresent(), Matchers.is(true));
        assertThat(display.get(), Matchers.is("Example concept display"));
        assertThat(display, Matchers.is(Optional.of("Example concept display")));

        // and a component without a display results in an empty Optional
        final ConceptDefinitionComponent emptyComponent = new ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR4 emptyAccessor =
                new ConceptDefinitionComponentAccessorR4(emptyComponent, Mockito.mock(IAccessorCache.class));

        final Optional<String> emptyDisplay = emptyAccessor.getDisplay();

        assertThat(emptyDisplay, Matchers.notNullValue());
        assertThat(emptyDisplay.isPresent(), Matchers.is(false));
        assertThat(emptyDisplay, Matchers.is(Optional.empty()));
    }
}
