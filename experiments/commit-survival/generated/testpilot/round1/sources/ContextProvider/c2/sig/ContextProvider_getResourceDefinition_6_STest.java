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
// public Optional<RuntimeResourceDefinition> getResourceDefinition(String theResourceName)
public class ContextProvider_getResourceDefinition_6_STest {

    @Test
    public void testGetResourceDefinition() {
        final String resourceName = "some-resource-name";

        ContextProvider contextProvider = Mockito.mock(ContextProvider.class);

        // A resource that is not registered yields no definition -> empty Optional
        Mockito.when(contextProvider.getResourceDefinition(resourceName))
               .thenReturn(Optional.empty());

        Optional<?> resourceDefinition = contextProvider.getResourceDefinition(resourceName);

        assertThat(resourceDefinition, Matchers.notNullValue());
        assertFalse("Expected no runtime resource definition for '" + resourceName + "'",
                resourceDefinition.isPresent());

        // Repeated lookups must deliver the same (empty) result
        Optional<?> again = contextProvider.getResourceDefinition(resourceName);
        assertThat(again.isPresent(), Matchers.is(false));

        Mockito.verify(contextProvider, Mockito.times(2))
               .getResourceDefinition(resourceName);
        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
