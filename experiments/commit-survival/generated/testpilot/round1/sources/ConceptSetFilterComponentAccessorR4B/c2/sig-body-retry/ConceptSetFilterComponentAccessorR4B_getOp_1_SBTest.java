package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ConceptMap.ConceptMapGroupComponent.ConceptSetFilterComponent.FilterComponent;
import org.hl7.fhir.r4b.model.Enumeration;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertTrue;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B
// public Optional<FilterOperator> getOp()
public class ConceptSetFilterComponentAccessorR4B_getOp_1_SBTest {

    @Test
    public void testGetOp() {
        FilterComponent filter = new FilterComponent();
        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(filter, Mockito.mock(IAccessorCache.class));

        // 1) no "op" element present at all -> Optional.empty()
        assertTrue("precondition: filter has no op", !filter.hasOp());
        assertThat(accessor.getOp(), Matchers.is(Optional.<FilterComponent.FilterOperator>empty()));

        // 2) every operator of the value set is mapped onto the matching FilterOperator,
        //    the pseudo value NULL is mapped onto Optional.empty()
        for (FilterComponent.FilterOperator op : FilterComponent.FilterOperator.values()) {
            filter.setOp(new Enumeration<FilterComponent.FilterOperator>(op));

            Optional<FilterComponent.FilterOperator> result = accessor.getOp();

            if (op == FilterComponent.FilterOperator.NULL) {
                assertThat("NULL must not be mapped to a FilterOperator",
                        result, Matchers.is(Optional.<FilterComponent.FilterOperator>empty()));
            } else {
                assertThat("op '" + op.name() + "' was not mapped correctly",
                        result, Matchers.is(Optional.of(op)));
                assertThat(result.get(), Matchers.sameInstance(op));
            }
        }

        // 3) after removing the element again the accessor falls back to Optional.empty()
        filter.setOp((Enumeration<FilterComponent.FilterOperator>) null);
        assertThat(accessor.getOp(), Matchers.is(Optional.<FilterComponent.FilterOperator>empty()));
    }
}
