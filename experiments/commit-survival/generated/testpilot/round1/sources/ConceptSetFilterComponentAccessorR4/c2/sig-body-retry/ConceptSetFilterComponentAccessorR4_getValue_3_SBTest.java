package de.fhlintstone.accessors.model;

import java.util.Optional;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ConceptSetFilterComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetFilterComponentAccessorR4_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        final String FILTER_VALUE = "http://example.org/fhir/ConceptSet/filter";

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the underlying filter carries a value -------------------
        ConceptSetFilterComponent componentWithValue = new ConceptSetFilterComponent();
        componentWithValue.setFilter(FILTER_VALUE);

        ConceptSetFilterComponentAccessorR4 accessorWithValue =
                new ConceptSetFilterComponentAccessorR4(componentWithValue, accessorCache);

        Optional<String> resultWithValue = accessorWithValue.getValue();

        assertNotNull("getValue() must never return null", resultWithValue);
        assertTrue("getValue() must be present when the filter has a value", resultWithValue.isPresent());
        assertEquals(FILTER_VALUE, resultWithValue.get());
        assertThat(resultWithValue, Matchers.equalTo(Optional.of(FILTER_VALUE)));

        // --- case 2: the underlying filter carries no value ------------------
        ConceptSetFilterComponent componentWithoutValue = new ConceptSetFilterComponent();

        ConceptSetFilterComponentAccessorR4 accessorWithoutValue =
                new ConceptSetFilterComponentAccessorR4(componentWithoutValue, accessorCache);

        Optional<String> resultWithoutValue = accessorWithoutValue.getValue();

        assertNotNull("getValue() must never return null", resultWithoutValue);
        assertFalse("getValue() must be empty when the filter has no value", resultWithoutValue.isPresent());
        assertThat(resultWithoutValue, Matchers.equalTo(Optional.empty()));
    }
}
