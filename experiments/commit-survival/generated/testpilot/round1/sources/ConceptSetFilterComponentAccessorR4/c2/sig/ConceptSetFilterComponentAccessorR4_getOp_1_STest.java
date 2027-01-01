package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.hl7.fhir.r4.model.ConceptSet;

public class ConceptSetFilterComponentAccessorR4_getOp_1_STest {

    @Test
    public void testGetOp() {
        ConceptSet.ConceptSetFilterComponent component = new ConceptSet.ConceptSetFilterComponent();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(component, cache);

        assertThat(accessor.getOp(), Matchers.notNullValue());
        assertThat(accessor.getOp().isPresent(), Matchers.is(false));
    }
}
