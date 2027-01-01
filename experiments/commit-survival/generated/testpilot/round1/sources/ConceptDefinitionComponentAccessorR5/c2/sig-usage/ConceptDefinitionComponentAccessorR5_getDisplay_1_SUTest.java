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

public class ConceptDefinitionComponentAccessorR5_getDisplay_1_SUTest {

    @Test
    public void testGetDisplay() {
        // The accessor is backed by the shared accessor cache, which is the only
        // collaborator it needs in order to resolve the display of the component.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptDefinitionComponentAccessorR5 accessor = new ConceptDefinitionComponentAccessorR5(cache);

        Optional<String> display = accessor.getDisplay();

        // getDisplay() signals "no display available" with an empty Optional,
        // therefore it must never hand out a null reference.
        assertThat("getDisplay() must always return an Optional", display, Matchers.notNullValue());

        if (display.isPresent()) {
            String value = display.get();
            assertNotNull("A present display must not be null", value);
            assertFalse("A present display must not be blank", value.trim().isEmpty());
        }

        // The accessor must not touch anything else while resolving the display.
        Mockito.verifyNoMoreInteractions(cache);
    }
}
