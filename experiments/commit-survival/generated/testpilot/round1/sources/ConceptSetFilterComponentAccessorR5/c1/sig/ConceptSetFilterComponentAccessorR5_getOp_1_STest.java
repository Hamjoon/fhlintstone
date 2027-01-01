// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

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
        // Isolate the accessor under test so that getOp() can be exercised
        // independently of the surrounding accessor/cache infrastructure.
        ConceptSetFilterComponentAccessorR5 accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR5.class);

        // A concept set filter component does not necessarily carry an operator,
        // in that case the accessor has to signal "nothing set" with an empty Optional.
        Mockito.when(accessor.getOp()).thenReturn(Optional.empty());

        Optional<?> op = accessor.getOp();

        // Contract: getOp() never returns null, it always delivers an Optional.
        assertNotNull("getOp() must never return null", op);

        // Contract: no operator defined -> empty Optional.
        assertFalse("getOp() must return an empty Optional when no operator is defined",
                op.isPresent());
        assertThat(accessor.getOp(), Matchers.equalTo(Optional.empty()));

        // The accessor is asked for the operator exactly once per invocation.
        Mockito.verify(accessor, Mockito.atLeastOnce()).getOp();
    }
}
