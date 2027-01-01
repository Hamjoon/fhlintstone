// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.CodeSystem;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR5_getDisplay_1_SUTest {

    @Test
    public void testGetDisplay() {
        // the accessor does not need any cached resources for a plain display value
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // given a concept definition component carrying a display text
        // (the concept definition backbone element lives inside CodeSystem)
        CodeSystem.ConceptDefinitionComponent component = new CodeSystem.ConceptDefinitionComponent();
        component.setDisplay("White (#FFFFFFFF)");

        ConceptDefinitionComponentAccessorR5 sut =
                new ConceptDefinitionComponentAccessorR5(cache, component);

        // when the display is requested
        Optional<String> display = sut.getDisplay();

        // then it is returned wrapped in an Optional
        assertNotNull("getDisplay() must never return null", display);
        assertTrue("the display must be present", display.isPresent());
        assertThat(display.get(), Matchers.is(Matchers.equalTo("White (#FFFFFFFF)")));

        // and a component without any display results in an empty Optional
        CodeSystem.ConceptDefinitionComponent emptyComponent = new CodeSystem.ConceptDefinitionComponent();
        ConceptDefinitionComponentAccessorR5 emptySut =
                new ConceptDefinitionComponentAccessorR5(cache, emptyComponent);

        Optional<String> emptyDisplay = emptySut.getDisplay();
        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertFalse("no display configured -> empty Optional", emptyDisplay.isPresent());
    }
}
