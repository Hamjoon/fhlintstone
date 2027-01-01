// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Enumerations.BindingStrength;
import org.mockito.invocation.Invocation;

import java.util.ArrayList;
import java.util.List;

public class DependencyResourceVisitorR4_visitElementDefinitionBase_2_SBTest {

    private static final String LOCATION = "StructureDefinition/patient.json#Patient.name";
    private static final String VALUE_SET_URL = "http://hl7.org/fhir/ValueSet/administrative-gender";

    /**
     * Builds a mocked {@link ElementDefinition} whose binding component reports the given strength
     * ({@code null} simulates an unset strength) and the given value set ({@code null} simulates a
     * binding without any value set reference).
     */
    private static ElementDefinition elementDefinitionWithBinding(final BindingStrength strength, final String valueSet) {
        final ElementDefinition.BindingComponent binding = Mockito.mock(ElementDefinition.BindingComponent.class);
        if (strength != null) {
            Mockito.when(binding.hasStrength()).thenReturn(true);
            Mockito.when(binding.getStrength()).thenReturn(strength);
        }
        if (valueSet != null) {
            Mockito.when(binding.hasValueSet()).thenReturn(true);
            Mockito.when(binding.getValueSet()).thenReturn(valueSet);
        }
        final ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinition.getBinding()).thenReturn(binding);
        return elementDefinition;
    }

    private static List<Invocation> recordedInvocations(final IDependencyCollector collector) {
        return new ArrayList<>(Mockito.mockingDetails(collector).getInvocations());
    }

    @Test
    public void testVisitElementDefinitionBase() throws DependencyException {
        final DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();

        // 1) a checked binding (required) with a value set is collected as BINDING_VALUE_SET dependency
        final IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);
        visitor.visitElementDefinitionBase(
                elementDefinitionWithBinding(BindingStrength.REQUIRED, VALUE_SET_URL), collector, LOCATION);

        final List<Invocation> invocations = recordedInvocations(collector);
        assertThat(invocations, Matchers.hasSize(1));
        final Invocation invocation = invocations.get(0);
        assertEquals("collect", invocation.getMethod().getName());
        assertEquals(VALUE_SET_URL, invocation.getArguments()[0]);
        assertEquals(IDependency.Origin.BINDING_VALUE_SET, invocation.getArguments()[1]);

        // 2) an example binding is ignored, even if it carries a value set
        final IDependencyCollector exampleCollector = Mockito.mock(IDependencyCollector.class);
        visitor.visitElementDefinitionBase(
                elementDefinitionWithBinding(BindingStrength.EXAMPLE, VALUE_SET_URL), exampleCollector, LOCATION);
        assertThat(recordedInvocations(exampleCollector), Matchers.empty());

        // 3) a binding without a strength is ignored
        final IDependencyCollector unsetStrengthCollector = Mockito.mock(IDependencyCollector.class);
        visitor.visitElementDefinitionBase(
                elementDefinitionWithBinding(null, VALUE_SET_URL), unsetStrengthCollector, LOCATION);
        assertThat(recordedInvocations(unsetStrengthCollector), Matchers.empty());

        // 4) a binding with a strength but without a value set cannot be resolved and is ignored
        final IDependencyCollector incompleteCollector = Mockito.mock(IDependencyCollector.class);
        visitor.visitElementDefinitionBase(
                elementDefinitionWithBinding(BindingStrength.PREFERRED, null), incompleteCollector, LOCATION);
        assertThat(recordedInvocations(incompleteCollector), Matchers.empty());
    }
}
