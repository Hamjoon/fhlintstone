package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<String> getDefinition()
public class ElementDefinitionAccessorR4_getDefinition_5_STest {

    @Test
    public void testGetDefinition() {
        // Arrange: the accessor relies on the shared accessor cache, so provide a mock.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(cache);

        // Act
        Optional<String> definition = accessor.getDefinition();

        // Assert: the accessor must always deliver an Optional (never null),
        // which is empty as long as no definition information is available.
        assertNotNull("getDefinition() must never return null", definition);
        assertThat(definition, Matchers.instanceOf(Optional.class));
        assertThat(definition.isPresent(), Matchers.is(false));
        assertThat(definition, Matchers.equalTo(Optional.empty()));

        // Repeated calls have to stay stable and side effect free.
        Optional<String> definitionAgain = accessor.getDefinition();
        assertThat(definitionAgain, Matchers.equalTo(definition));

        // The cache is only used as collaborator - no unexpected interaction may break the call.
        Mockito.verifyNoMoreInteractions(cache);
    }
}
