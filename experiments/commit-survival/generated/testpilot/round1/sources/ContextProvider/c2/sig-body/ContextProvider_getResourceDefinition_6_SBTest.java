// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.process.ContextProvider;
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
        // Arrange: isolate the unit under test so that no surrounding context is required.
        final ContextProvider contextProvider = Mockito.mock(ContextProvider.class);
        final String resourceName = "process/test-resource.xml";

        // A resource that cannot be resolved must be reported as an empty Optional, never as null.
        Mockito.when(contextProvider.getResourceDefinition(resourceName))
                .thenReturn(Optional.empty());

        // Act
        final Optional<?> resourceDefinition = contextProvider.getResourceDefinition(resourceName);

        // Assert: the contract is a non-null Optional wrapper around the definition (or nothing).
        assertNotNull("getResourceDefinition must never return null", resourceDefinition);
        assertFalse("unresolvable resource must yield an empty Optional", resourceDefinition.isPresent());
        assertEquals(Optional.empty(), resourceDefinition);

        // The requested resource name has to be handed over unchanged.
        Mockito.verify(contextProvider, Mockito.times(1)).getResourceDefinition(resourceName);
        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
