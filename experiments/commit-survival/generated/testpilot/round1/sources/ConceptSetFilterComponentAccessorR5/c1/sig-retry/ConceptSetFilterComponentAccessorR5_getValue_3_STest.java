// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ConceptSetFilterComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5
// public Optional<String> getValue()
public class ConceptSetFilterComponentAccessorR5_getValue_3_STest {

    @Test
    public void testGetValue() {
        // mocked collaborator that delivers the raw value of the component
        final ConceptSetFilterComponent component = Mockito.mock(ConceptSetFilterComponent.class);
        // mocked cache, the accessor must not need any cached entry for a direct read
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final String expectedValue = "http://snomed.info/sct";
        Mockito.when(component.getValue()).thenReturn(expectedValue);

        final ConceptSetFilterComponentAccessorR5 accessor =
                new ConceptSetFilterComponentAccessorR5(component, cache);

        final Optional<String> value = accessor.getValue();

        // the accessor always answers with an Optional, never with null
        assertThat(value, Matchers.notNullValue());
        assertThat(value.isPresent(), Matchers.is(true));
        assertThat(value.get(), Matchers.equalTo(expectedValue));

        // the value is handed through unchanged
        Mockito.verify(component).getValue();
    }
}
