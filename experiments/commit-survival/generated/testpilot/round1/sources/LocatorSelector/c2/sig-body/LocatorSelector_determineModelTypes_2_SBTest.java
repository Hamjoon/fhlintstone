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
// public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element)
//             throws TypeLocatorException
// @Override
//     public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element)
//             throws TypeLocatorException {
//         return this.locatorSupplier.get().determineModelTypes(element);
//     }
public class LocatorSelector_determineModelTypes_2_SBTest {

    @Test
    public void testDetermineModelTypes() throws Exception {
        // The selector only delegates: it asks the locator supplier (which is
        // bound to the context/FHIR version) for a locator and forwards the
        // element definition to it.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);

        Object modelTypes = locatorSelector.determineModelTypes(element);

        // The delegation must produce a result (never null) for the given element.
        assertThat(modelTypes, Matchers.notNullValue());
    }
}
