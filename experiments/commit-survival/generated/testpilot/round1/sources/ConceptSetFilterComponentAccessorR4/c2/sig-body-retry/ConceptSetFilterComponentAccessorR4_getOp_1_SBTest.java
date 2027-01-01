package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r4.model.ConceptSetFilter;

public class ConceptSetFilterComponentAccessorR4_getOp_1_SBTest {

    @Test
    public void testGetOp() {
        ConceptSetFilter filter = new ConceptSetFilter();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(filter, cache);

        // nothing set -> filter.hasOp() == false -> Optional.empty()
        assertFalse("op must not be set on a fresh filter", filter.hasOp());
        assertThat(accessor.getOp(), Matchers.is(Matchers.equalTo(Optional.<FilterOperator>empty())));

        // EQUAL
        filter.setOp(ConceptSetFilter.ConceptSetFilterOperator.EQUAL);
        assertTrue(filter.hasOp());
        assertThat(accessor.getOp(), Matchers.is(Matchers.equalTo(Optional.of(FilterOperator.EQUAL))));

        // ISA
        filter.setOp(ConceptSetFilter.ConceptSetFilterOperator.ISA);
        assertThat(accessor.getOp(), Matchers.is(Matchers.equalTo(Optional.of(FilterOperator.ISA))));

        // DESCENDENTOF
        filter.setOp(ConceptSetFilter.ConceptSetFilterOperator.DESCENDENTOF);
        assertThat(accessor.getOp(),
                Matchers.is(Matchers.equalTo(Optional.of(FilterOperator.DESCENDENTOF))));

        // ISNOTA
        filter.setOp(ConceptSetFilter.ConceptSetFilterOperator.ISNOTA);
        assertThat(accessor.getOp(), Matchers.is(Matchers.equalTo(Optional.of(FilterOperator.ISNOTA))));

        // REGEX
        filter.setOp(ConceptSetFilter.ConceptSetFilterOperator.REGEX);
        assertThat(accessor.getOp(), Matchers.is(Matchers.equalTo(Optional.of(FilterOperator.REGEX))));

        // IN
        filter.setOp(ConceptSetFilter.ConceptSetFilterOperator.IN);
        assertThat(accessor.getOp(), Matchers.is(Matchers.equalTo(Optional.of(FilterOperator.IN))));

        // NOTIN
        filter.setOp(ConceptSetFilter.ConceptSetFilterOperator.NOTIN);
        assertThat(accessor.getOp(), Matchers.is(Matchers.equalTo(Optional.of(FilterOperator.NOTIN))));

        // GENERALIZES
        filter.setOp(ConceptSetFilter.ConceptSetFilterOperator.GENERALIZES);
        assertThat(accessor.getOp(),
                Matchers.is(Matchers.equalTo(Optional.of(FilterOperator.GENERALIZES))));

        // EXISTS
        filter.setOp(ConceptSetFilter.ConceptSetFilterOperator.EXISTS);
        assertThat(accessor.getOp(), Matchers.is(Matchers.equalTo(Optional.of(FilterOperator.EXISTS))));

        // the accessor stays stateless w.r.t. the cache
        Mockito.verifyNoMoreInteractions(cache);
    }
}
