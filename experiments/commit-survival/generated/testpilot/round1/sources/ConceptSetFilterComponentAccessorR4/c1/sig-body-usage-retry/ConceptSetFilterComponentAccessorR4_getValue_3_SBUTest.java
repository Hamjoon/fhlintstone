// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConceptSetFilterComponentAccessorR4_getValue_3_SBUTest {

    @Test
    public void testGetValue() {
        // given: a concept set filter component carrying a value
        final ElementDefinition.ConceptSetFilterComponent filter =
                new ElementDefinition.ConceptSetFilterComponent();
        final String expectedValue = "http://terminology.hl7.org/CodeSystem/allergy-intolerance-category#food";
        filter.setValue(expectedValue);

        final ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(filter);

        // when / then: the configured value is returned wrapped in an Optional
        final Optional<String> result = accessor.getValue();

        assertNotNull("getValue() must never return null", result);
        assertTrue("getValue() must be present when the filter has a value", result.isPresent());
        assertThat(result.get(), Matchers.equalTo(expectedValue));
        assertThat(accessor.getValue(), Matchers.is(Matchers.equalTo(Optional.of(expectedValue))));

        // given: a concept set filter component without any value
        final ElementDefinition.ConceptSetFilterComponent emptyFilter =
                new ElementDefinition.ConceptSetFilterComponent();
        final ConceptSetFilterComponentAccessorR4 emptyAccessor =
                new ConceptSetFilterComponentAccessorR4(emptyFilter);

        // when / then: an empty Optional is returned
        final Optional<String> emptyResult = emptyAccessor.getValue();

        assertNotNull("getValue() must never return null", emptyResult);
        assertFalse("getValue() must be empty when the filter has no value", emptyResult.isPresent());
        assertEquals(Optional.<String>empty(), emptyResult);
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
    }
}
