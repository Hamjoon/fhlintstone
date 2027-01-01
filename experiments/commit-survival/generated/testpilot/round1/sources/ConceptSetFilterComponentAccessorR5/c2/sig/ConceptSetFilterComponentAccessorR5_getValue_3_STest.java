// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r5.model.ConceptSetFilterComponent;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5
// public Optional<String> getValue()
public class ConceptSetFilterComponentAccessorR5_getValue_3_STest {

    @Test
    public void testGetValue() {
        final String expectedValue = "2.16.840.1.113883.2.9.3.3.10";

        // --- component carrying a value -------------------------------------
        ConceptSetFilterComponent component = new ConceptSetFilterComponent();
        component.setValue(expectedValue);

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);
        ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(component, accessorCache);

        Optional<String> result = accessor.getValue();

        assertThat(result, Matchers.notNullValue());
        assertThat(result.isPresent(), Matchers.is(true));
        assertThat(result.get(), Matchers.is(expectedValue));
        assertThat(result, Matchers.equalTo(Optional.of(expectedValue)));

        // --- component without a value --------------------------------------
        ConceptSetFilterComponent emptyComponent = new ConceptSetFilterComponent();

        ConceptSetFilterComponentAccessorR5 emptyAccessor =
                new ConceptSetFilterComponentAccessorR5(emptyComponent, accessorCache);

        Optional<String> emptyResult = emptyAccessor.getValue();

        assertThat(emptyResult, Matchers.notNullValue());
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));
        assertThat(emptyResult.isPresent(), Matchers.is(false));
    }
}
