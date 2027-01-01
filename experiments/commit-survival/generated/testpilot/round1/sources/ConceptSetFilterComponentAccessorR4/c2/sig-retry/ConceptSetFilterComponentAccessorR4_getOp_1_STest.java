package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.hl7.fhir.r4.model.ValueSet;

public class ConceptSetFilterComponentAccessorR4_getOp_1_STest {

    @Test
    public void testGetOp() {
        // In R4 there is no "ConceptSet" resource; the ConceptSetFilterComponent
        // belongs to the ValueSet resource (ValueSet.ConceptSetFilterComponent).
        ValueSet.ConceptSetFilterComponent component = new ValueSet.ConceptSetFilterComponent();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(component, cache);

        assertThat(accessor.getOp(), Matchers.notNullValue());
        assertThat(accessor.getOp().isPresent(), Matchers.is(false));
    }
}
