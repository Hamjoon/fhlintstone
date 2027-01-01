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

import org.hl7.fhir.r4b.model.ConceptSet.ConceptSetFilterComponent;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B
// public Optional<FilterOperator> getOp()
public class ConceptSetFilterComponentAccessorR4B_getOp_1_STest {

    @Test
    public void testGetOp() {
        // a filter component without any operator set
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(component, cache);

        Optional<?> op = accessor.getOp();

        // the accessor must always deliver an Optional (never null) ...
        assertNotNull("getOp() must never return null", op);

        // ... and it must be empty as long as no operator is set on the component
        assertThat("getOp() must be empty if no operator is set",
                op.isPresent(), Matchers.is(false));

        // the result must be stable for repeated calls
        assertThat("getOp() must return a consistent result",
                accessor.getOp().isPresent(), Matchers.is(false));
    }
}
