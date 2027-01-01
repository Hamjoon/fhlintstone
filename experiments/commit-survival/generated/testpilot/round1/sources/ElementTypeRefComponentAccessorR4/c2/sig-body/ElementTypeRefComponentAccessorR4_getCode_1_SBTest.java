// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementTypeRefComponentAccessorR4_getCode_1_SBTest {

    @Test
    public void testGetCode() {
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // --- given a type ref component that carries a code -------------------
        ElementTypeRefComponent codedComponent = Mockito.mock(ElementTypeRefComponent.class);
        Mockito.when(codedComponent.hasCode()).thenReturn(true);
        Mockito.when(codedComponent.getCode()).thenReturn("Patient");

        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(codedComponent, accessorCache);

        // --- when the code is requested ---------------------------------------
        Optional<String> code = accessor.getCode();

        // --- then the code of the component is returned ------------------------
        assertTrue("A code should be returned when the component has one.", code.isPresent());
        assertEquals("Patient", code.get());
        assertThat(code, Matchers.is(Optional.of("Patient")));
        Mockito.verify(codedComponent).getCode();

        // --- given a type ref component without a code -------------------------
        ElementTypeRefComponent emptyComponent = Mockito.mock(ElementTypeRefComponent.class);
        Mockito.when(emptyComponent.hasCode()).thenReturn(false);

        ElementTypeRefComponentAccessorR4 emptyAccessor =
                new ElementTypeRefComponentAccessorR4(emptyComponent, accessorCache);

        // --- when the code is requested ----------------------------------------
        Optional<String> emptyCode = emptyAccessor.getCode();

        // --- then an empty optional is returned --------------------------------
        assertFalse("No code should be returned when the component has none.", emptyCode.isPresent());
        assertThat(emptyCode, Matchers.is(Optional.<String>empty()));
        Mockito.verify(emptyComponent, Mockito.never()).getCode();
    }
}
