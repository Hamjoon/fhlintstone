// Use this package and copy the imports your test needs.
package de.fhlintstone.process;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.process.ContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.process.ContextProvider
// public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName)
public class ContextProvider_getElementDefinition_4_SBTest {

    @Test
    public void testGetElementDefinition() {
        // The method under test resolves the element definition through the currently
        // available context. In a plain unit test no context has been initialized, so the
        // lookup cannot succeed and the implementation is expected to swallow the failure
        // and report an empty result instead of propagating an exception.
        final ContextProvider contextProvider = new ContextProvider();

        final Optional<?> elementDefinition =
                contextProvider.getElementDefinition("unknownElementDefinition");

        // The contract guarantees a non-null Optional (never null, never an exception).
        assertThat("getElementDefinition() must never return null",
                elementDefinition, Matchers.notNullValue());

        // Without a usable context (or for an element that is not registered) the
        // definition cannot be resolved, therefore the Optional has to be empty.
        assertThat("No element definition can be resolved without a context",
                elementDefinition.isPresent(), Matchers.is(false));

        // A null element name must be handled the same way (no exception escapes).
        // The cast disambiguates the overloaded getElementDefinition methods.
        final Optional<?> elementDefinitionForNull =
                contextProvider.getElementDefinition((String) null);

        assertThat("getElementDefinition(null) must never return null",
                elementDefinitionForNull, Matchers.notNullValue());
        assertThat("No element definition can be resolved for a null element name",
                elementDefinitionForNull.isPresent(), Matchers.is(false));
    }
}
