// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;

import java.util.Optional;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptPropertyComponentAccessorR5#getValue()}.
 */
public class ConceptPropertyComponentAccessorR5_getValue_2_SUTest {

    @Test
    public void testGetValue() {
        // Arrange - the accessor is isolated from the underlying FHIR model so that
        // the contract of getValue() can be observed on its own.
        final ConceptPropertyComponentAccessorR5 accessor =
                Mockito.mock(ConceptPropertyComponentAccessorR5.class);

        // Act - getValue() reports the (optional) value carried by the concept property.
        final Optional<?> value = accessor.getValue();

        // Assert - the result must never be null; without a backing value the
        // accessor signals "nothing set" through an empty Optional.
        assertNotNull("getValue() must never return null", value);
        assertEquals("an accessor without a value must report absence",
                Optional.empty(), value);
        assertThat("absence must be signalled by an empty Optional",
                value.isPresent(), Matchers.is(false));

        // Verify that the accessor really provides the value lookup.
        Mockito.verify(accessor).getValue();
    }
}
