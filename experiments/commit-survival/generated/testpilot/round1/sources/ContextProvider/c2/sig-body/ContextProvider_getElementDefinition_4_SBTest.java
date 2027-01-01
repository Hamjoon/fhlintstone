package de.fhlintstone.process;

import java.util.Optional;

import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class ContextProvider_getElementDefinition_4_SBTest {

    @Test
    public void testGetElementDefinition() {
        final ContextProvider contextProvider = new ContextProvider();

        // An element name that cannot be resolved by the current context.
        final String unknownElementName = "NoSuchRuntimeElement";

        final Optional<?> elementDefinition = contextProvider.getElementDefinition(unknownElementName);

        // The contract guarantees a non-null Optional: either the definition or an empty result.
        assertNotNull("getElementDefinition must never return null", elementDefinition);

        // Without a usable context (or for an unknown element) the lookup fails and is
        // reported as an empty Optional instead of propagating the exception.
        assertThat("no element definition can be resolved for an unknown element name",
                elementDefinition.isPresent(), is(false));
    }
}
