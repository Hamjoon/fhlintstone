// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import java.util.Optional;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.process.ContextProvider
// public Optional<RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource)
// @Override
//     public Optional<RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource) {
//         logger.entry(theResource);
//         try {
//             return logger.exit(Optional.ofNullable(get().getResourceDefinition(theResource)));
//         } catch (final Exception e) {
//             logger.debug("Unable to load resource definition for {}: {}", theResource, e.getMessage());
//             return logger.exit(Optional.empty());
//         }
//     }
public class ContextProvider_getResourceDefinition_7_SBTest {

    @Test
    public void testGetResourceDefinition() {
        // A provider without any usable context: every attempt to resolve a
        // definition either fails or yields nothing, so the documented
        // fallback (an empty Optional) has to be returned - never null.
        final ContextProvider provider =
                Mockito.mock(ContextProvider.class, Mockito.CALLS_REAL_METHODS);

        // The resource is deliberately left unresolved (null): the lookup cannot
        // deliver a definition, therefore getResourceDefinition() must degrade
        // gracefully instead of propagating the exception.
        final Object result = provider.getResourceDefinition(null);

        assertNotNull("getResourceDefinition() must always return an Optional", result);
        assertThat(result, Matchers.instanceOf(Optional.class));
        assertThat("no definition can be resolved for an unresolvable resource",
                ((Optional<?>) result).isPresent(), Matchers.is(false));
    }
}
