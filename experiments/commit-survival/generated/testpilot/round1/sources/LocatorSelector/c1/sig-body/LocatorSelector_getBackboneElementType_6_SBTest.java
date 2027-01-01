// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getBackboneElementType()
// @Override
//     public TypeName getBackboneElementType() {
//         return this.locatorSupplier.get().getBackboneElementType();
//     }
public class LocatorSelector_getBackboneElementType_6_SBTest {

    @Test
    public void testGetBackboneElementType() {
        // The locator that is handed out by the supplier used by the selector.
        IElementDefinitionAccessor locator = Mockito.mock(IElementDefinitionAccessor.class);

        // The selector delegates to whatever the supplied locator returns.
        LocatorSelector selector = new LocatorSelector(() -> locator);

        // The result is passed through unchanged (the mock returns null by default).
        Object backboneElementType = selector.getBackboneElementType();

        assertNull(backboneElementType);

        // The selector must have asked the supplied locator for its backbone element type.
        Mockito.verify(locator).getBackboneElementType();
        Mockito.verifyNoMoreInteractions(locator);
    }
}
