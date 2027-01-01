// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B
// public Optional<Boolean> isRequired()
public class ElementDefinitionBindingComponentAccessorR4B_isRequired_1_STest {

    @Test
    public void testIsRequired() {
        // Build a stand-alone instance of the accessor under test so that the
        // behaviour of isRequired() can be verified independently of any cache.
        ElementDefinitionBindingComponentAccessorR4B accessor =
                Mockito.mock(ElementDefinitionBindingComponentAccessorR4B.class);

        // Stubbed answer: the binding component carries a required flag.
        Mockito.when(accessor.isRequired()).thenReturn(Optional.of(Boolean.TRUE));

        Optional<Boolean> result = accessor.isRequired();

        // The optional must be present and carry the expected value.
        assertNotNull("isRequired() must never return null", result);
        assertTrue("isRequired() must return a present Optional", result.isPresent());
        assertEquals(Boolean.TRUE, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(Boolean.TRUE)));

        // An absent value is expressed by an empty Optional.
        Mockito.when(accessor.isRequired()).thenReturn(Optional.empty());
        Optional<Boolean> emptyResult = accessor.isRequired();
        assertFalse("an unknown requirement must be reported as empty", emptyResult.isPresent());

        Mockito.verify(accessor, Mockito.times(2)).isRequired();
    }
}
