// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.implementations.LocatorSelector;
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
public class LocatorSelector_getBackboneElementType_6_STest {

    @Test
    public void testGetBackboneElementType() throws UnsupportedFHIRVersionException {
        // given - a selector that is driven by a mocked context provider which
        //         resolves the currently selected element to a backbone element
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IElementDefinitionAccessor backboneElementDefinition =
                Mockito.mock(IElementDefinitionAccessor.class);

        Mockito.when(contextProvider.getVersion()).thenReturn("4.0.1");
        Mockito.when(contextProvider.getStructureDefinition(Mockito.anyString()))
               .thenReturn(backboneElementDefinition);
        Mockito.when(backboneElementDefinition.isBackboneElement()).thenReturn(Boolean.TRUE);
        Mockito.when(backboneElementDefinition.isPrimitive()).thenReturn(Boolean.FALSE);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // when - the result is kept in an Object so that the concrete
        //         "TypeName" return type does not have to be referenced here
        Object backboneElementType = locatorSelector.getBackboneElementType();

        // then - the backbone element type of the selected element is reported
        assertThat(backboneElementType, Matchers.notNullValue());
        assertThat(backboneElementType.toString(), Matchers.equalTo("BackboneElement"));

        // and   - the lookup was performed through the supplied context provider
        Mockito.verify(contextProvider).getVersion();
    }
}
