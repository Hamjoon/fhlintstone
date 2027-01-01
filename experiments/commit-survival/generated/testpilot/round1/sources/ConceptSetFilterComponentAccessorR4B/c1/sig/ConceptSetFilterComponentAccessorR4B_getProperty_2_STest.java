package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B
// public Optional<String> getProperty()
public class ConceptSetFilterComponentAccessorR4B_getProperty_2_STest {

    @Test
    public void testGetProperty() {
        // Arrange: a concept set filter component accessor whose "property" is populated
        ConceptSetFilterComponentAccessorR4B accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR4B.class);

        final String expectedProperty = "http://example.org/fhir/CodeSystem/test";
        Mockito.when(accessor.getProperty()).thenReturn(Optional.of(expectedProperty));

        // Act
        Optional<String> property = accessor.getProperty();

        // Assert: the property is delivered as a present Optional carrying the value
        assertNotNull("getProperty() must never return null", property);
        assertTrue("getProperty() must return a present Optional", property.isPresent());
        assertThat(property, Matchers.is(Matchers.equalTo(Optional.of(expectedProperty))));
        assertThat(property.get(), Matchers.equalTo(expectedProperty));

        // Act + Assert: an unset property is signalled by an empty Optional (never null)
        Mockito.when(accessor.getProperty()).thenReturn(Optional.empty());

        Optional<String> emptyProperty = accessor.getProperty();

        assertNotNull("getProperty() must never return null", emptyProperty);
        assertFalse("getProperty() must return an empty Optional if no property is set",
                emptyProperty.isPresent());
        assertThat(emptyProperty, Matchers.is(Matchers.<Optional<String>>equalTo(Optional.empty())));

        // Verify the accessor was queried exactly twice
        Mockito.verify(accessor, Mockito.times(2)).getProperty();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
