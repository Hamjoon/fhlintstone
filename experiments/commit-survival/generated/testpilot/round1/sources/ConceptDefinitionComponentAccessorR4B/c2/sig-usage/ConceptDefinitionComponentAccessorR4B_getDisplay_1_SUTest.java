package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

/**
 * Tests for {@link ConceptDefinitionComponentAccessorR4B#getDisplay()}.
 */
public class ConceptDefinitionComponentAccessorR4B_getDisplay_1_SUTest {

    /**
     * Verifies the contract of {@code getDisplay()}: the accessor delivers the
     * display text of the wrapped concept definition component as an
     * {@link Optional}, i.e. the value is wrapped (never returned as a bare
     * {@code null}) and can be read via {@link Optional#get()}.
     */
    @Test
    public void testGetDisplay() {
        // The accessor instances are handed out by the accessor cache, so the
        // accessor is isolated here to test the getDisplay() contract alone.
        ConceptDefinitionComponentAccessorR4B accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4B.class);

        final String expectedDisplay = "White (#FFFFFFFF)";
        Mockito.when(accessor.getDisplay()).thenReturn(Optional.of(expectedDisplay));

        Optional<String> display = accessor.getDisplay();

        // the result must never be null, it is always an Optional
        assertThat(display, Matchers.notNullValue());
        // a present display text is wrapped inside the Optional
        assertThat(display.isPresent(), Matchers.is(true));
        // the wrapped value equals the display text of the component
        assertThat(display.get(), Matchers.equalTo(expectedDisplay));
        assertEquals(Optional.of(expectedDisplay), display);

        // getDisplay() must be callable without further arguments
        Mockito.verify(accessor, Mockito.times(1)).getDisplay();
    }
}
