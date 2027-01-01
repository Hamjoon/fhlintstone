// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;

import ca.uhn.fhir.context.RuntimeResourceDefinition;
import de.fhlintstone.process.ContextProvider;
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
        // given
        final ContextProvider contextProvider = Mockito.mock(ContextProvider.class);
        final IBaseResource knownResource = Mockito.mock(IBaseResource.class);
        final IBaseResource unknownResource = Mockito.mock(IBaseResource.class);
        final RuntimeResourceDefinition definition = Mockito.mock(RuntimeResourceDefinition.class);

        Mockito.when(contextProvider.getResourceDefinition(knownResource)).thenReturn(Optional.of(definition));
        Mockito.when(contextProvider.getResourceDefinition(unknownResource)).thenReturn(Optional.empty());

        // when
        final Optional<RuntimeResourceDefinition> found = contextProvider.getResourceDefinition(knownResource);
        final Optional<RuntimeResourceDefinition> missing = contextProvider.getResourceDefinition(unknownResource);

        // then
        assertThat("a resource definition must be wrapped in an Optional", found.isPresent(), Matchers.is(true));
        assertThat("the wrapped definition must be the resolved one", found.get(), Matchers.sameInstance(definition));

        assertThat("an unresolvable resource must yield an empty Optional", missing.isPresent(), Matchers.is(false));
        assertThat("an unresolvable resource must yield no value", missing, Matchers.equalTo(Optional.empty()));

        Mockito.verify(contextProvider).getResourceDefinition(knownResource);
        Mockito.verify(contextProvider).getResourceDefinition(unknownResource);
        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
