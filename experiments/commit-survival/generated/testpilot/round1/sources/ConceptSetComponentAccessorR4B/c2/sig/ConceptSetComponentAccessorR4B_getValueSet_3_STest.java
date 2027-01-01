package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.ConceptSet;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B
// public ImmutableList<ICanonicalTypeAccessor> getValueSet()
public class ConceptSetComponentAccessorR4B_getValueSet_3_STest {

    @Test
    public void testGetValueSet() {
        // given: a concept set component that references exactly one value set
        final ConceptSet.ConceptSetComponent component = new ConceptSet.ConceptSetComponent();
        component.getValueSet().add(new CanonicalType("http://example.org/fhir/ValueSet/test"));

        // when: the accessor is created for that component
        final ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(component);

        // then: the value sets are exposed as accessors and are never null
        assertThat(accessor.getValueSet(), Matchers.notNullValue());
        assertThat(accessor.getValueSet(), Matchers.hasSize(1));

        // and: repeated calls deliver a stable (unchanged) result
        assertThat(accessor.getValueSet(), Matchers.sameInstance(accessor.getValueSet()));
        assertThat(accessor.getValueSet(), Matchers.hasSize(1));
    }
}
