// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import java.util.Optional;

import de.fhlintstone.process.ContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.process.ContextProvider
// public Optional<RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource)
public class ContextProvider_getResourceDefinition_7_STest {

    @Test
    public void testGetResourceDefinition() {
        // given: a context provider and a (mocked) base resource that is looked up
        ContextProvider contextProvider = new ContextProvider();
        IBaseResource theResource = Mockito.mock(IBaseResource.class);

        // when: the resource definition is requested from the context provider
        Optional<RuntimeResourceDefinition> definition = contextProvider.getResourceDefinition(theResource);

        // then: the contract is fulfilled - an Optional is returned (never null),
        //       so callers can safely react on a missing definition
        assertThat("getResourceDefinition() must always return an Optional and never null",
                definition, Matchers.notNullValue());

        // and: the lookup is stable/deterministic for the very same resource
        Optional<RuntimeResourceDefinition> definitionAgain = contextProvider.getResourceDefinition(theResource);
        assertEquals("looking up the same resource twice must deliver the same result",
                definition, definitionAgain);
    }
}
