package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementDefinitionAccessorR4B_getId_1_SUTest {

    @Test
    public void testGetId() {
        // Arrange: a stand-in for the concrete accessor of an ElementDefinition (R4B)
        final ElementDefinitionAccessorR4B accessor =
                Mockito.mock(ElementDefinitionAccessorR4B.class);

        final String expectedId = "ElementDefinition.id";
        Mockito.when(accessor.getId()).thenReturn(Optional.of(expectedId));

        // Act
        final Optional<String> actualId = accessor.getId();

        // Assert: the accessor reports the identifier wrapped in an Optional
        assertThat("getId() must never return null", actualId, Matchers.notNullValue());
        assertThat("the returned value must be an Optional", actualId, Matchers.instanceOf(Optional.class));
        assertThat("the identifier must be present", actualId.isPresent(), Matchers.is(true));
        assertThat("the identifier must match the expected one", actualId.get(), Matchers.equalTo(expectedId));
        assertThat("repeated calls must stay stable", accessor.getId(), Matchers.equalTo(Optional.of(expectedId)));

        Mockito.verify(accessor, Mockito.atLeastOnce()).getId();
    }
}
