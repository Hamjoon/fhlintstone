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
// public TypeName getExtensionType()
// @Override
//     public TypeName getExtensionType() {
//         return this.locatorSupplier.get().getExtensionType();
//     }
public class LocatorSelector_getExtensionType_7_SBTest {

    @Test
    public void testGetExtensionType() throws UnsupportedFHIRVersionException {
        IContextProvider contextProvider =
                Mockito.mock(IContextProvider.class, Mockito.RETURNS_DEEP_STUBS);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        Object extensionType = locatorSelector.getExtensionType();

        assertNotNull(extensionType);
    }
}
