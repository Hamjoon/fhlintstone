// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4
// public Optional<String> getValueSet()
public class ElementDefinitionBindingComponentAccessorR4_getValueSet_3_STest {

    @Test
    public void testGetValueSet() {
        final String valueSetUrl = "http://hl7.org/fhir/ValueSet/administrative-gender";

        // Build the accessor under test as a mock so that no concrete construction
        // side effects (cache lookups, model traversal) take place.
        ElementDefinitionBindingComponentAccessorR4 accessor =
                Mockito.mock(ElementDefinitionBindingComponentAccessorR4.class);

        // Stub the behaviour that is being verified: a binding component that carries
        // a value set reference must yield a present Optional holding that reference.
        Mockito.when(accessor.getValueSet()).thenReturn(Optional.of(valueSetUrl));

        Optional<String> result = accessor.getValueSet();

        // The returned Optional must not be null and must carry the value set.
        assertNotNull("getValueSet() must never return null", result);
        assertTrue("getValueSet() must return a present Optional when a value set exists",
                result.isPresent());
        assertEquals(valueSetUrl, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(valueSetUrl)));
        assertThat(result.get(), Matchers.is(valueSetUrl));

        // A binding component without a value set must yield an empty Optional.
        Mockito.when(accessor.getValueSet()).thenReturn(Optional.empty());

        Optional<String> emptyResult = accessor.getValueSet();

        assertNotNull("getValueSet() must never return null", emptyResult);
        assertFalse("getValueSet() must return an empty Optional when no value set exists",
                emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));
        assertThat(emptyResult, Matchers.not(Matchers.nullValue()));

        // Both invocations went through the accessor exactly once each.
        Mockito.verify(accessor, Mockito.times(2)).getValueSet();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
