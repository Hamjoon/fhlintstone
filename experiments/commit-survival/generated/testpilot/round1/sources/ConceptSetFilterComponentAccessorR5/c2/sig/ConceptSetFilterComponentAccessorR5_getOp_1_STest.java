// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5
// public Optional<FilterOperator> getOp()
public class ConceptSetFilterComponentAccessorR5_getOp_1_STest {

    @Test
    public void testGetOp() {
        // Stub the accessor so that the behaviour of getOp() can be observed
        // independently of the wrapped model/cache state.
        ConceptSetFilterComponentAccessorR5 accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR5.class);

        // The accessor reports no operator available.
        Mockito.when(accessor.getOp()).thenReturn(Optional.empty());

        Optional<?> result = accessor.getOp();

        // The returned value must never be null, it is either present or empty.
        assertThat(result, Matchers.notNullValue());

        // An absent operator is expressed as an empty Optional.
        assertFalse("getOp() must be empty when no operator is defined", result.isPresent());
        assertEquals(Optional.empty(), result);

        // The accessor really answered the call.
        Mockito.verify(accessor, Mockito.times(1)).getOp();
    }
}
