// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.List;

import org.hl7.fhir.r4.model.ValueSet;

import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4
// public ImmutableList<IConceptSetComponentAccessor> getInclude()
public class ValueSetComposeComponentAccessorR4_getInclude_1_STest {

    @Test
    public void testGetInclude() {
        // Arrange: a compose component that declares exactly one include entry
        ValueSet valueSet = new ValueSet();
        ValueSet.ConceptSetCompose compose = valueSet.getCompose();
        ValueSet.ConceptSetComponent component = compose.addComponent();

        ValueSet.ConceptSetComponent include = component.addInclude();
        include.setSystem("http://example.org/CodeSystem/test");
        include.addConcept().setCode("test-code").setDisplay("Test Code");

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(component);

        // Act
        List<?> includes = accessor.getInclude();

        // Assert: every configured include component is exposed, never null
        assertNotNull("getInclude() must never return null", includes);
        assertThat("the configured include component must be returned",
                includes, Matchers.hasSize(1));

        // A compose component without any include yields an empty (but non null) result
        ValueSet emptyValueSet = new ValueSet();
        ValueSet.ConceptSetComponent emptyComponent =
                emptyValueSet.getCompose().addComponent();
        ValueSetComposeComponentAccessorR4 emptyAccessor =
                new ValueSetComposeComponentAccessorR4(emptyComponent);

        List<?> emptyIncludes = emptyAccessor.getInclude();
        assertNotNull("getInclude() must never return null", emptyIncludes);
        assertThat("no include component means an empty result",
                emptyIncludes, Matchers.empty());
    }
}
