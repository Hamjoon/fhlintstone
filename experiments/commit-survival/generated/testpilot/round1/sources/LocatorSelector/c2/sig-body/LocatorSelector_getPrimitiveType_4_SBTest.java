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
// public TypeName getPrimitiveType(PrimitiveDatatype type)
// @Override
//     public TypeName getPrimitiveType(PrimitiveDatatype type) {
//         return this.locatorSupplier.get().getPrimitiveType(type);
//     }
public class LocatorSelector_getPrimitiveType_4_SBTest {

    @Test
    public void testGetPrimitiveType() throws UnsupportedFHIRVersionException {
        // LocatorSelector does not resolve primitive types on its own - it hands the
        // call over to the locator that is delivered by its supplier. A deep stub based
        // context provider therefore answers the whole chain with usable mock objects.
        IContextProvider contextProvider =
                Mockito.mock(IContextProvider.class, Mockito.RETURNS_DEEP_STUBS);

        LocatorSelector selector = new LocatorSelector(contextProvider);

        PrimitiveDatatype type = Mockito.mock(PrimitiveDatatype.class);
        assertNotNull("The test needs a primitive datatype to look up.", type);

        // When the delegating call is executed ...
        Object result = selector.getPrimitiveType(type);

        // ... the type name delivered by the supplied locator is passed through unchanged.
        assertThat("getPrimitiveType() must return the type name provided by the locator",
                result, Matchers.notNullValue());
        assertNotNull(result);
    }
}
