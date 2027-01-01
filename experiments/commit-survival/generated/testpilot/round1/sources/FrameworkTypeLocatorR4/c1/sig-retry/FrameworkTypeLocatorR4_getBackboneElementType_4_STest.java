// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getBackboneElementType()
public class FrameworkTypeLocatorR4_getBackboneElementType_4_STest {

    @Test
    public void testGetBackboneElementType() {
        // the locator needs a context provider to resolve the types of the framework
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        // the concrete return type is bound generically, because the model
        // provides no "TypeName" class - the test only verifies the contract
        Object backboneElementType = typeLocator.getBackboneElementType();

        // the R4 locator must always be able to deliver the backbone element type
        assertThat("getBackboneElementType() must not return null",
                backboneElementType, Matchers.notNullValue());

        // the lookup is deterministic, therefore repeated calls deliver the same type
        assertThat(typeLocator.getBackboneElementType(),
                Matchers.equalTo(backboneElementType));
    }
}
