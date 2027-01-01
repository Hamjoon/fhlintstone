// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ConceptSet;
import org.hl7.fhir.r4.model.ConceptSet.FilterComponent.FilterOperator;

import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4
// public Optional<FilterOperator> getOp()
public class ConceptSetFilterComponentAccessorR4_getOp_1_STest {

    @Test
    public void testGetOp() {
        ConceptSet.FilterComponent component = Mockito.mock(ConceptSet.FilterComponent.class);
        ConceptSetFilterComponentAccessorR4 accessor = new ConceptSetFilterComponentAccessorR4(component);

        // 1) the wrapped component carries an operator -> Optional holds that operator
        Mockito.when(component.getOp()).thenReturn(FilterOperator.EQUALS);

        Optional<FilterOperator> result = accessor.getOp();

        assertNotNull("getOp() must never return null", result);
        assertThat(result, Matchers.equalTo(Optional.of(FilterOperator.EQUALS)));
        assertThat(result.isPresent(), Matchers.is(true));
        assertThat(result.get(), Matchers.sameInstance(FilterOperator.EQUALS));

        // 2) the wrapped component has no operator -> empty Optional
        Mockito.when(component.getOp()).thenReturn(null);

        Optional<FilterOperator> emptyResult = accessor.getOp();

        assertNotNull("getOp() must never return null", emptyResult);
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));
        assertThat(emptyResult.isPresent(), Matchers.is(false));

        // the accessor delegates to the wrapped component
        Mockito.verify(component, Mockito.atLeastOnce()).getOp();
    }
}
