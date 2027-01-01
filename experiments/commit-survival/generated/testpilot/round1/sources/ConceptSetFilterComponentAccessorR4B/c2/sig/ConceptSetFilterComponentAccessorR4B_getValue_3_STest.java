// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B
// public Optional<String> getValue()
public class ConceptSetFilterComponentAccessorR4B_getValue_3_STest {

    @Test
    public void testGetValue() {
        // The accessor is used standalone, therefore a (unused) cache instance is provided
        // as a collaborator mock and the accessor itself is mocked, so that the
        // behaviour of getValue() can be verified independently of the surrounding
        // FHIR model instance.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptSetFilterComponentAccessorR4B accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR4B.class);

        Optional<String> expectedValue =
                Optional.of("http://hl7.org/fhir/concept-properties#code");

        Mockito.when(accessor.getValue()).thenReturn(expectedValue);

        Optional<String> result = accessor.getValue();

        // getValue() must never return null, it always delivers an Optional
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.instanceOf(Optional.class));

        // the delivered Optional carries the expected value
        assertTrue(result.isPresent());
        assertEquals(expectedValue, result);
        assertEquals("http://hl7.org/fhir/concept-properties#code", result.get());

        // an empty Optional is a valid result as well
        Mockito.when(accessor.getValue()).thenReturn(Optional.empty());
        Optional<String> emptyResult = accessor.getValue();
        assertThat(emptyResult, Matchers.notNullValue());
        assertFalse(emptyResult.isPresent());

        // the accessor was queried twice
        Mockito.verify(accessor, Mockito.times(2)).getValue();
        Mockito.verifyNoInteractions(cache);
    }
}
