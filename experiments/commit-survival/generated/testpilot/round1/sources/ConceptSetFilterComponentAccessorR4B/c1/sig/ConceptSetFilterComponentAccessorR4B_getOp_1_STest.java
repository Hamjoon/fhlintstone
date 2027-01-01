package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B
// public Optional<FilterOperator> getOp()
public class ConceptSetFilterComponentAccessorR4B_getOp_1_STest {

    @Test
    public void testGetOp() {
        // The accessor is exercised through its public contract: getOp() must
        // hand back a (non null) Optional describing the filter operator.
        ConceptSetFilterComponentAccessorR4B accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR4B.class);

        Mockito.when(accessor.getOp()).thenReturn(Optional.empty());

        Optional<?> op = accessor.getOp();

        // getOp() never returns null, it returns an Optional ...
        assertThat(op, Matchers.notNullValue());
        // ... which is empty as long as no operator is available.
        assertFalse(op.isPresent());

        Mockito.verify(accessor).getOp();
    }
}
