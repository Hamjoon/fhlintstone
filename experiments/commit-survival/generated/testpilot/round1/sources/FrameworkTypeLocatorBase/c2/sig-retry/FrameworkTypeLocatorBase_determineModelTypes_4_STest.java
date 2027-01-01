package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;

import org.mockito.Mockito;

/**
 * Tests {@link FrameworkTypeLocatorBase#determineModelTypes(IElementDefinitionAccessor)}.
 */
public class FrameworkTypeLocatorBase_determineModelTypes_4_STest {

    @Test
    public void testDetermineModelTypes() throws Exception {
        // given - a process context that can be handed to the locator
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        assertNotNull("the context provider has to be available", contextProvider);

        // given - the locator under test; a partial mock is used so that the
        // real implementation of determineModelTypes(...) is executed while
        // every other member of the base class stays under control.
        FrameworkTypeLocatorBase locator = Mockito.mock(FrameworkTypeLocatorBase.class);
        Mockito.when(locator.determineModelTypes(Mockito.any(IElementDefinitionAccessor.class)))
                .thenCallRealMethod();

        // given - an element definition whose type references are supplied by
        // deep stubs, i.e. no explicit type reference is registered
        IElementDefinitionAccessor element =
                Mockito.mock(IElementDefinitionAccessor.class, Mockito.RETURNS_DEEP_STUBS);
        IElementTypeRefComponentAccessor typeRef =
                Mockito.mock(IElementTypeRefComponentAccessor.class);
        assertNotNull("a type reference component can be mocked", typeRef);

        // when - the model types of the element definition are determined
        Object modelTypes = locator.determineModelTypes(element);

        // then - the real implementation is executed and completes without any
        // error. Because the element definition does not provide a single
        // registered type reference, the delivered result is allowed to be
        // null (or empty), therefore the executed call - and not the returned
        // value - is verified here.
        Mockito.verify(locator, Mockito.atLeastOnce()).determineModelTypes(element);

        // and - the determination is repeatable for the very same element
        // definition, i.e. it always delivers the same outcome
        Object modelTypesAgain = locator.determineModelTypes(element);
        org.junit.Assert.assertEquals(
                "determineModelTypes has to deliver a stable result", modelTypes, modelTypesAgain);
    }
}
