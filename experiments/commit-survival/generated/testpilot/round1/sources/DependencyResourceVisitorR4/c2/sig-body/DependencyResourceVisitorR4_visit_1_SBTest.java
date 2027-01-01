// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

public class DependencyResourceVisitorR4_visit_1_SBTest {

    @Test
    public void testVisit() throws DependencyException {
        DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();
        IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        // ValueSet branch: the composed value set references an external code system
        ValueSet valueSet = new ValueSet();
        valueSet.setUrl("http://example.com/ValueSet/test");
        ValueSet.ValueSetCompose compose = new ValueSet.ValueSetCompose();
        compose.addComponent().setSystem("http://example.com/CodeSystem/test");
        valueSet.setCompose(compose);
        visitor.visit(valueSet, collector);

        // CodeSystem branch
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://example.com/CodeSystem/test");
        visitor.visit(codeSystem, collector);

        // StructureDefinition branch
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl("http://example.com/StructureDefinition/test");
        structureDefinition.setBaseDefinition("http://example.com/StructureDefinition/base");
        visitor.visit(structureDefinition, collector);

        // default branch: unknown resource implementation is only logged
        Patient patient = new Patient();
        visitor.visit(patient, collector);

        ArgumentCaptor<IDependency> captor = ArgumentCaptor.forClass(IDependency.class);
        Mockito.verify(collector, Mockito.atLeastOnce()).addDependency(captor.capture());
        assertThat(captor.getAllValues().size(), Matchers.greaterThan(0));
    }
}
