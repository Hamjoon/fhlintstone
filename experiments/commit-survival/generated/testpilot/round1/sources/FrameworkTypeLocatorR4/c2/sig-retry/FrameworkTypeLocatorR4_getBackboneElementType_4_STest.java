// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getBackboneElementType()
public class FrameworkTypeLocatorR4_getBackboneElementType_4_STest {

    @Test
    public void testGetBackboneElementType() {
        // The locator needs a context provider to resolve the framework types.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        // when
        Object backboneElementType = typeLocator.getBackboneElementType();

        // then: the locator must hand out a usable value for backbone elements
        assertThat(backboneElementType, Matchers.notNullValue());
        assertThat(String.valueOf(backboneElementType), Matchers.not(Matchers.emptyString()));

        // the lookup is deterministic: repeated calls deliver the very same type
        Object repeatedLookup = typeLocator.getBackboneElementType();
        assertThat(repeatedLookup, Matchers.notNullValue());
        assertThat(String.valueOf(repeatedLookup), Matchers.equalTo(String.valueOf(backboneElementType)));
    }
}
