// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.ElementDefinition;

public class DependencyResourceVisitorR4_visitElementDefinitionBase_2_SBTest {

    @Test
    public void testVisitElementDefinitionBase() throws DependencyException {
        final DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();
        final CanonicalType valueSet = new CanonicalType("http://example.org/ValueSet/test");
        final String location = "Patient.identifier.binding";

        // ------------------------------------------------------------------
        // 1) "required" binding carrying a value set -> dependency is collected
        // ------------------------------------------------------------------
        final ElementDefinition requiredElement = new ElementDefinition();
        requiredElement.setBinding(new ElementDefinition.BindingComponent()
                .setStrength(ElementDefinition.BindingStrength.REQUIRED)
                .setValueSet(valueSet));

        final IDependencyCollector requiredCollector = Mockito.mock(IDependencyCollector.class);

        visitor.visitElementDefinitionBase(requiredElement, requiredCollector, location);

        assertThat(requiredElement.getBinding().getValueSet().getValue(),
                Matchers.equalTo("http://example.org/ValueSet/test"));
        Mockito.verify(requiredCollector)
                .collect(valueSet, IDependency.Origin.BINDING_VALUE_SET);
        Mockito.verifyNoMoreInteractions(requiredCollector);

        // ------------------------------------------------------------------
        // 2) "preferred" binding carrying a value set -> dependency is collected
        // ------------------------------------------------------------------
        final ElementDefinition preferredElement = new ElementDefinition();
        preferredElement.setBinding(new ElementDefinition.BindingComponent()
                .setStrength(ElementDefinition.BindingStrength.PREFERRED)
                .setValueSet(valueSet));

        final IDependencyCollector preferredCollector = Mockito.mock(IDependencyCollector.class);

        visitor.visitElementDefinitionBase(preferredElement, preferredCollector, location);

        Mockito.verify(preferredCollector)
                .collect(valueSet, IDependency.Origin.BINDING_VALUE_SET);
        Mockito.verifyNoMoreInteractions(preferredCollector);

        // ------------------------------------------------------------------
        // 3) "example" binding -> explicitly ignored, nothing is collected
        // ------------------------------------------------------------------
        final ElementDefinition exampleElement = new ElementDefinition();
        exampleElement.setBinding(new ElementDefinition.BindingComponent()
                .setStrength(ElementDefinition.BindingStrength.EXAMPLE)
                .setValueSet(valueSet));

        final IDependencyCollector exampleCollector = Mockito.mock(IDependencyCollector.class);

        visitor.visitElementDefinitionBase(exampleElement, exampleCollector, location);

        Mockito.verifyNoMoreInteractions(exampleCollector);

        // ------------------------------------------------------------------
        // 4) binding strength not set (NULL) -> ignored, nothing is collected
        // ------------------------------------------------------------------
        final ElementDefinition noStrengthElement = new ElementDefinition();
        noStrengthElement.setBinding(new ElementDefinition.BindingComponent()
                .setValueSet(valueSet));

        final IDependencyCollector noStrengthCollector = Mockito.mock(IDependencyCollector.class);

        visitor.visitElementDefinitionBase(noStrengthElement, noStrengthCollector, location);

        Mockito.verifyNoMoreInteractions(noStrengthCollector);

        // ------------------------------------------------------------------
        // 5) binding without a value set -> nothing is collected
        // ------------------------------------------------------------------
        final ElementDefinition incompleteElement = new ElementDefinition();
        incompleteElement.setBinding(new ElementDefinition.BindingComponent()
                .setStrength(ElementDefinition.BindingStrength.EXTENSIBLE));

        final IDependencyCollector incompleteCollector = Mockito.mock(IDependencyCollector.class);

        visitor.visitElementDefinitionBase(incompleteElement, incompleteCollector, location);

        Mockito.verifyNoMoreInteractions(incompleteCollector);
    }
}
