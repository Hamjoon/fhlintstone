// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4
// public Optional<String> getProperty()
// @Override
//     public Optional<String> getProperty() {
//         if (this.filter.hasProperty()) {
//             return Optional.of(this.filter.getProperty());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptSetFilterComponentAccessorR4_getProperty_2_SBTest {

    @Test
    public void testGetProperty() {
        // given: a filter component that carries a property value
        // (the wrapped type is ValueSet.ConceptSetFilterComponent, there is no
        //  org.hl7.fhir.r4.model.ConceptSet class in HAPI FHIR R4)
        ValueSet.ConceptSetFilterComponent filterWithProperty =
                Mockito.mock(ValueSet.ConceptSetFilterComponent.class);
        Mockito.when(filterWithProperty.hasProperty()).thenReturn(true);
        Mockito.when(filterWithProperty.getProperty()).thenReturn("http://hl7.org/fhir/concept-map-other");

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(filterWithProperty, accessorCache);

        // when
        Optional<String> result = accessor.getProperty();

        // then: the property is wrapped into an Optional
        assertNotNull(result);
        assertThat(result.isPresent(), Matchers.is(true));
        assertThat(result.get(), Matchers.is("http://hl7.org/fhir/concept-map-other"));

        // and: a filter component without a property yields an empty Optional
        ValueSet.ConceptSetFilterComponent filterWithoutProperty =
                Mockito.mock(ValueSet.ConceptSetFilterComponent.class);
        Mockito.when(filterWithoutProperty.hasProperty()).thenReturn(false);

        ConceptSetFilterComponentAccessorR4 emptyAccessor =
                new ConceptSetFilterComponentAccessorR4(filterWithoutProperty, accessorCache);

        Optional<String> emptyResult = emptyAccessor.getProperty();

        assertNotNull(emptyResult);
        assertThat(emptyResult.isPresent(), Matchers.is(false));
        assertThat(emptyResult, Matchers.is(Optional.empty()));
    }
}
