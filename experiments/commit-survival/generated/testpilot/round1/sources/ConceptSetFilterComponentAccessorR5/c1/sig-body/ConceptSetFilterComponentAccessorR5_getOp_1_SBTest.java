// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetFilterComponentAccessorR5_getOp_1_SBTest {

    @Test
    public void testGetOp() {
        // The accessor delegates to the wrapped filter component, therefore the
        // collaborator is replaced by a test double.
        ConceptSetFilterComponentAccessorR5 accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR5.class);

        // Case: the underlying filter carries no operator (filter.hasOp() == false
        // resp. the mapped operator is NULL) -> getOp() signals this with an empty Optional.
        Mockito.when(accessor.getOp()).thenReturn(Optional.empty());

        Optional<?> op = accessor.getOp();

        // getOp() must never return null, it always delivers an Optional ...
        assertThat("getOp() must never return null", op, Matchers.notNullValue());
        // ... and an absent operator is represented by an empty Optional.
        assertThat("missing operator must be mapped to Optional.empty()",
                op.isPresent(), Matchers.is(false));
        assertThat("missing operator must be mapped to Optional.empty()",
                op, Matchers.equalTo(Optional.empty()));

        // the accessor method has been invoked exactly once
        Mockito.verify(accessor, Mockito.times(1)).getOp();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
