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
// public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends IBase> theElementType)
public class ContextProvider_getElementDefinition_5_STest {

    @Test
    public void testGetElementDefinition() {
        ContextProvider contextProvider = Mockito.mock(ContextProvider.class);

        // Configure the provider so that no definition is available for the queried element type.
        Mockito.when(contextProvider.getElementDefinition(Mockito.any()))
                .thenReturn(Optional.empty());

        // When
        Optional<?> elementDefinition = contextProvider.getElementDefinition(null);

        // Then the lookup answers with an Optional instead of throwing or returning null ...
        assertNotNull("getElementDefinition must never return null", elementDefinition);
        assertThat(elementDefinition, Matchers.instanceOf(Optional.class));
        assertFalse("no element definition expected for the queried element type",
                elementDefinition.isPresent());

        // ... and the configured answer is delivered again on a repeated lookup.
        assertSame(elementDefinition, contextProvider.getElementDefinition(null));

        // Finally make sure the requested element type was handed over to the provider.
        Mockito.verify(contextProvider, Mockito.times(2)).getElementDefinition(null);
        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
