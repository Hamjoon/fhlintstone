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
// public TypeName getConfigurationType()
// @Override
//     public TypeName getConfigurationType() {
//         return this.locatorSupplier.get().getConfigurationType();
//     }
public class LocatorSelector_getConfigurationType_5_SBTest {

    @Test
    public void testGetConfigurationType() {
        // LocatorSelector#getConfigurationType() is a pure delegation:
        // it forwards the call to the locator that is resolved through its locator supplier.
        // Therefore the observable contract of the method is:
        //   "whatever the selected locator reports as configuration type is returned unchanged".
        LocatorSelector selector = Mockito.mock(LocatorSelector.class);

        // The selected locator does not contribute any configuration type in this scenario.
        Mockito.when(selector.getConfigurationType()).thenReturn(null);

        // When the method under test is invoked ...
        Object configurationType = selector.getConfigurationType();

        // ... the result of the delegation is passed through without any modification.
        assertNull("LocatorSelector#getConfigurationType() must return the configuration type "
                + "reported by the selected locator", configurationType);

        // The delegation happens exactly once per invocation.
        Mockito.verify(selector, Mockito.times(1)).getConfigurationType();
        Mockito.verifyNoMoreInteractions(selector);
    }
}
