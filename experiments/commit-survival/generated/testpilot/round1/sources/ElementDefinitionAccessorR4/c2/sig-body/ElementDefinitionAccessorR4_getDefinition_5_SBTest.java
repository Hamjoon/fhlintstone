// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<String> getDefinition()
// @Override
//     public Optional<String> getDefinition() {
//         if (this.elementDefinition.hasDefinition()) {
//             return Optional.of(this.elementDefinition.getDefinition());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4_getDefinition_5_SBTest {

    @Test
    public void testGetDefinition() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the wrapped ElementDefinition carries a definition ---
        final ElementDefinition present = Mockito.mock(ElementDefinition.class);
        Mockito.when(present.hasDefinition()).thenReturn(true);
        Mockito.when(present.getDefinition()).thenReturn("The path element definition.");

        final ElementDefinitionAccessorR4 accessorPresent =
                new ElementDefinitionAccessorR4(cache, present);

        final Optional<String> resultPresent = accessorPresent.getDefinition();

        assertThat(resultPresent, Matchers.<Optional<String>>not(Matchers.nullValue()));
        assertTrue("expected a present Optional", resultPresent.isPresent());
        assertEquals(Optional.of("The path element definition."), resultPresent);
        assertEquals("The path element definition.", resultPresent.get());

        Mockito.verify(present).hasDefinition();
        Mockito.verify(present).getDefinition();

        // --- case 2: the wrapped ElementDefinition has no definition ---
        final ElementDefinition absent = Mockito.mock(ElementDefinition.class);
        Mockito.when(absent.hasDefinition()).thenReturn(false);

        final ElementDefinitionAccessorR4 accessorAbsent =
                new ElementDefinitionAccessorR4(cache, absent);

        final Optional<String> resultAbsent = accessorAbsent.getDefinition();

        assertThat(resultAbsent, Matchers.<Optional<String>>not(Matchers.nullValue()));
        assertFalse("expected an empty Optional", resultAbsent.isPresent());
        assertEquals(Optional.empty(), resultAbsent);

        Mockito.verify(absent).hasDefinition();
        Mockito.verify(absent, Mockito.never()).getDefinition();
    }
}
