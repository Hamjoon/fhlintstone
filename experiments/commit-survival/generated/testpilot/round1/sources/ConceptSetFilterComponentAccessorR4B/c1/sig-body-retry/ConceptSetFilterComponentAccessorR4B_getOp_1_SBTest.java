// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ValueSet;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptSetFilterComponentAccessorR4B#getOp()}.
 */
public class ConceptSetFilterComponentAccessorR4B_getOp_1_SBTest {

    private IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    @Test
    public void testGetOp() {
        // --- Case 1: no operator is set on the wrapped filter component ---
        ValueSet.ConceptSetFilterComponent filterWithoutOp = new ValueSet.ConceptSetFilterComponent();
        assertFalse("precondition: the component must not carry an op", filterWithoutOp.hasOp());

        ConceptSetFilterComponentAccessorR4B accessorWithoutOp =
                new ConceptSetFilterComponentAccessorR4B(newCache(), filterWithoutOp);

        assertEquals("an unset op must be reported as Optional.empty()",
                Optional.empty(), accessorWithoutOp.getOp());
        assertFalse(accessorWithoutOp.getOp().isPresent());

        // --- Case 2: an operator is set and must be mapped 1:1 ---
        ValueSet.ConceptSetFilterComponent filter = new ValueSet.ConceptSetFilterComponent();
        filter.setOp(ValueSet.ConceptSetFilterComponent.FilterOperatorEnum.EQUAL);
        assertTrue("precondition: the component must carry an op", filter.hasOp());

        ConceptSetFilterComponentAccessorR4B accessor =
                new ConceptSetFilterComponentAccessorR4B(newCache(), filter);

        Optional<FilterOperator> result = accessor.getOp();
        assertTrue("the op must be present", result.isPresent());
        assertThat(result, Matchers.equalTo(Optional.of(FilterOperator.EQUAL)));
        assertThat(result.get(), Matchers.equalTo(FilterOperator.EQUAL));

        // --- Case 3: a second operator is mapped independently ---
        ValueSet.ConceptSetFilterComponent regexFilter = new ValueSet.ConceptSetFilterComponent();
        regexFilter.setOp(ValueSet.ConceptSetFilterComponent.FilterOperatorEnum.REGEX);

        ConceptSetFilterComponentAccessorR4B regexAccessor =
                new ConceptSetFilterComponentAccessorR4B(newCache(), regexFilter);

        assertThat(regexAccessor.getOp(), Matchers.equalTo(Optional.of(FilterOperator.REGEX)));
    }
}
