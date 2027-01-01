// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B
// public Optional<String> getValueSet()
public class ElementDefinitionBindingComponentAccessorR4B_getValueSet_3_STest {

    private static final String VALUE_SET = "http://www.nlm.nih.gov/research/umls/rxnorm";

    @Test
    public void testGetValueSet() {
        // a cache is required by the accessor, but it is not used for reading the value set
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final ElementDefinition.ElementDefinitionBindingComponent binding =
                new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setSystem("http://terminology.hl7.org/CodeSystem/v2-0074");
        binding.setCode("Y");
        binding.setValueSet(VALUE_SET);

        final ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(cache, binding);

        // the configured value set is returned as an optional
        assertThat(accessor.getValueSet(), Matchers.equalTo(Optional.of(VALUE_SET)));

        // if no value set is defined, the accessor reports an empty optional
        final ElementDefinition.ElementDefinitionBindingComponent emptyBinding =
                new ElementDefinition.ElementDefinitionBindingComponent();
        emptyBinding.setSystem("http://terminology.hl7.org/CodeSystem/v2-0074");
        emptyBinding.setCode("N");

        final ElementDefinitionBindingComponentAccessorR4B emptyAccessor =
                new ElementDefinitionBindingComponentAccessorR4B(cache, emptyBinding);

        assertThat(emptyAccessor.getValueSet(), Matchers.equalTo(Optional.<String>empty()));
        assertFalse(emptyAccessor.getValueSet().isPresent());
    }
}
