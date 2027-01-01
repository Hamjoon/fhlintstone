// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.util.Optional;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR4B_getDisplay_2_SUTest {

    @Test
    public void testGetDisplay() {
        // Arrange: the accessor needs an accessor cache to resolve its referenced concepts.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptReferenceComponentAccessorR4B accessor = new ConceptReferenceComponentAccessorR4B(cache);

        // Act
        Optional<String> display = accessor.getDisplay();

        // Assert: getDisplay() always delivers an Optional (never null) ...
        assertThat("getDisplay() must never return null", display, Matchers.notNullValue());
        assertThat("getDisplay() must return an Optional", display, Matchers.instanceOf(Optional.class));

        // ... and whenever a display text is available it must be a meaningful, non blank value.
        display.ifPresent(value ->
                assertThat("available display text must not be blank", value.trim(), Matchers.not(Matchers.emptyString())));

        // The accessor stays usable, repeated calls deliver a consistent result.
        Optional<String> displayAgain = accessor.getDisplay();
        assertThat(displayAgain, Matchers.notNullValue());
        assertThat(displayAgain, Matchers.equalTo(display));
    }
}
