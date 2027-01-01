// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests for the delegation of
 * de.fhlintstone.accessors.implementations.LocatorSelector#isDerivedFromPrimitiveType(TypeName).
 *
 * The implementation under test simply forwards the call to the locator that is
 * supplied by the (context dependent) locator supplier, therefore the locator
 * itself is mocked (deep stubs are used so that the intermediate locator type
 * does not have to be referenced explicitly).
 */
public class LocatorSelector_isDerivedFromPrimitiveType_12_SBTest {

    @Test
    public void testIsDerivedFromPrimitiveType() throws UnsupportedFHIRVersionException {
        // --- case 1: the selected locator reports "derived from a primitive type" ---
        IContextProvider primitiveContext =
                Mockito.mock(IContextProvider.class, Mockito.RETURNS_DEEP_STUBS);
        LocatorSelector primitiveSelector = new LocatorSelector(primitiveContext);

        Mockito.when(primitiveContext.getLocator().isDerivedFromPrimitiveType(Mockito.any()))
                .thenReturn(true);

        assertTrue(primitiveSelector.isDerivedFromPrimitiveType(null));

        // the selector must have asked the context provider for its locator
        Mockito.verify(primitiveContext).getLocator();

        // --- case 2: the selected locator reports "not derived from a primitive type" ---
        IContextProvider nonPrimitiveContext =
                Mockito.mock(IContextProvider.class, Mockito.RETURNS_DEEP_STUBS);
        LocatorSelector nonPrimitiveSelector = new LocatorSelector(nonPrimitiveContext);

        Mockito.when(nonPrimitiveContext.getLocator().isDerivedFromPrimitiveType(Mockito.any()))
                .thenReturn(false);

        assertFalse(nonPrimitiveSelector.isDerivedFromPrimitiveType(null));

        Mockito.verify(nonPrimitiveContext).getLocator();
    }
}
