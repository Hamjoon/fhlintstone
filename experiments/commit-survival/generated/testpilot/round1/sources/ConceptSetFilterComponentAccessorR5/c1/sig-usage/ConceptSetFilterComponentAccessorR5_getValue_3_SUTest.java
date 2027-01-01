// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ConceptSet;
import org.junit.Test;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5
// public Optional<String> getValue()
public class ConceptSetFilterComponentAccessorR5_getValue_3_SUTest {

    @Test
    public void testGetValue() {
        // Arrange: a concept set filter component without any (filter) value assigned
        final ConceptSet.ConceptSetFilterComponent component =
                new ConceptSet.ConceptSetFilterComponent();

        final ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(component);

        // Act
        final Optional<String> value = accessor.getValue();

        // Assert: the accessor must always deliver an Optional (never null) and,
        // since no value has been set on the wrapped component, it must be empty.
        assertThat("getValue() must never return null", value, Matchers.notNullValue());
        assertFalse("getValue() must be empty for a component without a value", value.isPresent());
        assertEquals(Optional.empty(), value);
    }
}
