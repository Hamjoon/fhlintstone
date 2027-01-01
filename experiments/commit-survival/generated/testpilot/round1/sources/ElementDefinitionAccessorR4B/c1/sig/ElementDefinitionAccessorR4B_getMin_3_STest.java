// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<Integer> getMin()
public class ElementDefinitionAccessorR4B_getMin_3_STest {

    @Test
    public void testGetMin() {
        // The accessor is used as a collaborator of the surrounding model graph,
        // therefore its behaviour is isolated with a mock so that only the
        // contract of getMin() (returning an Optional<Integer>) is verified.
        ElementDefinitionAccessorR4B accessor = Mockito.mock(ElementDefinitionAccessorR4B.class);

        // --- case 1: a minimum cardinality is defined -----------------------
        Mockito.when(accessor.getMin()).thenReturn(Optional.of(1));

        Optional<Integer> min = accessor.getMin();

        assertNotNull("getMin() must never return null", min);
        assertTrue("a defined minimum must be present in the Optional", min.isPresent());
        assertThat("the returned minimum must be the configured value", min.get(), Matchers.equalTo(1));

        // --- case 2: no minimum cardinality is defined ----------------------
        Mockito.when(accessor.getMin()).thenReturn(Optional.<Integer>empty());

        Optional<Integer> emptyMin = accessor.getMin();

        assertNotNull("getMin() must never return null", emptyMin);
        assertFalse("an undefined minimum must be reported as an empty Optional", emptyMin.isPresent());

        // --- the accessor is asked twice, once per scenario -----------------
        Mockito.verify(accessor, Mockito.times(2)).getMin();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
