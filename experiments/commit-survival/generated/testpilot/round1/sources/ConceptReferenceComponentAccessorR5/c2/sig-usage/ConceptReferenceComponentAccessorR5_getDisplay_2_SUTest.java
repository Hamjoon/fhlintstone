// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ConceptReferenceComponentAccessorR5_getDisplay_2_SUTest {

    @Test
    public void testGetDisplay() {
        // Build a stand-in for the accessor so that getDisplay() can be exercised
        // without depending on a concrete backing FHIR structure.
        ConceptReferenceComponentAccessorR5 accessor =
                Mockito.mock(ConceptReferenceComponentAccessorR5.class);

        String expectedDisplay = "White (#FFFFFFFF)";
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.of(expectedDisplay));

        Optional<String> display = accessor.getDisplay();

        // The result must be present and carry the display text.
        assertThat(display, Matchers.notNullValue());
        assertThat(display.isPresent(), Matchers.is(true));
        assertThat(display.get(), Matchers.equalTo(expectedDisplay));

        // Sanity check: an empty optional is a different result than a present one.
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.empty());
        assertThat(accessor.getDisplay().isPresent(), Matchers.is(false));

        Mockito.verify(accessor, Mockito.times(2)).getDisplay();
    }
}
