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
public class ContextProvider_getResourceDefinition_6_STest {

    @Test
    public void testGetResourceDefinition() {
        // given
        ContextProvider contextProvider = Mockito.mock(ContextProvider.class);
        String resourceName = "my-resource-name";

        Mockito.when(contextProvider.getResourceDefinition(resourceName))
                .thenReturn(Optional.empty());

        // when
        Optional<?> resourceDefinition = contextProvider.getResourceDefinition(resourceName);

        // then
        assertNotNull("getResourceDefinition must never return null", resourceDefinition);
        assertThat(resourceDefinition, Matchers.equalTo(Optional.empty()));
        assertFalse("No definition expected for the given resource name",
                resourceDefinition.isPresent());

        Mockito.verify(contextProvider, Mockito.times(1)).getResourceDefinition(resourceName);
        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
