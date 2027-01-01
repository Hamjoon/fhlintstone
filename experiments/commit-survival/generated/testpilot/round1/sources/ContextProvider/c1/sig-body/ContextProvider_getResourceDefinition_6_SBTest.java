// Use this package and copy the imports your test needs.
package de.fhlintstone.process;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.process.ContextProvider;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.process.ContextProvider
// public Optional<RuntimeResourceDefinition> getResourceDefinition(String theResourceName)
// @Override
//     public Optional<RuntimeResourceDefinition> getResourceDefinition(String theResourceName) {
//         logger.entry(theResourceName);
//         try {
//             return logger.exit(Optional.ofNullable(get().getResourceDefinition(theResourceName)));
//         } catch (final Exception e) {
//             logger.debug("Unable to load resource definition for {}: {}", theResourceName, e.getMessage());
//             return logger.exit(Optional.empty());
//         }
//     }
public class ContextProvider_getResourceDefinition_6_SBTest {

    @Test
    public void testGetResourceDefinition() {
        // Create a partially mocked provider so that the real implementation of
        // getResourceDefinition(String) is executed while the surrounding context
        // does not deliver any resource definition.
        final ContextProvider contextProvider =
                Mockito.mock(ContextProvider.class, Mockito.CALLS_REAL_METHODS);

        final String resourceName = "unknown-resource-definition";

        // When the lookup cannot be resolved the method must swallow the failure
        // and report an empty result instead of throwing or returning null.
        final Optional<?> result = contextProvider.getResourceDefinition(resourceName);

        assertThat("getResourceDefinition must never return null", result, Matchers.notNullValue());
        assertThat("An unresolvable resource must be reported as an empty Optional",
                result.isPresent(), Matchers.is(false));

        // The very same resource name has to be handed over to the provider.
        Mockito.verify(contextProvider).getResourceDefinition(resourceName);
    }
}
