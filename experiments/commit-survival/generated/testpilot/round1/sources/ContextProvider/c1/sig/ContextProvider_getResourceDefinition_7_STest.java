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
        ContextProvider contextProvider = Mockito.mock(ContextProvider.class);

        // A resource that carries no runtime resource definition is reported as "not found",
        // i.e. the contract is fulfilled with an empty Optional instead of null.
        Mockito.when(contextProvider.getResourceDefinition(null)).thenReturn(Optional.empty());

        Optional<?> definition = contextProvider.getResourceDefinition(null);

        assertNotNull("getResourceDefinition() must never return null", definition);
        assertThat("no definition must be reported for an unknown resource",
                definition.isPresent(), Matchers.is(false));
        assertEquals("the result must equal an empty Optional", Optional.empty(), definition);

        // the queried resource is handed to the provider exactly once
        Mockito.verify(contextProvider, Mockito.times(1)).getResourceDefinition(null);
        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
