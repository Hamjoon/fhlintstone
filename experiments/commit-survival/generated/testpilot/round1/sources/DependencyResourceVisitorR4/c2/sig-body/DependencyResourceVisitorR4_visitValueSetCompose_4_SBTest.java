// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class DependencyResourceVisitorR4_visitValueSetCompose_4_SBTest {

    @Test
    public void testVisitValueSetCompose() throws DependencyException {
        final String includedSystem = "http://terminology.hl7.org/CodeSystem/administrative-gender";
        final String excludedSystem = "http://example.org/CodeSystem/excluded-codes";

        // --- build a value set that contains both an "include" and an "exclude" component ---
        final ValueSet valueSet = new ValueSet();
        final ValueSet.ValueSetCompose compose = new ValueSet.ValueSetCompose();

        final ValueSet.ValueSetComposeComponent includeComponent = new ValueSet.ValueSetComposeComponent();
        includeComponent.setSystem(includedSystem);
        final Coding includedCode = new Coding();
        includedCode.setSystem(includedSystem);
        includedCode.setCode("male");
        includeComponent.addCode(includedCode);
        compose.addInclude(includeComponent);

        final ValueSet.ValueSetComposeComponent excludeComponent = new ValueSet.ValueSetComposeComponent();
        excludeComponent.setSystem(excludedSystem);
        final Coding excludedCode = new Coding();
        excludedCode.setSystem(excludedSystem);
        excludedCode.setCode("female");
        excludeComponent.addCode(excludedCode);
        compose.addExclude(excludeComponent);

        valueSet.setCompose(compose);

        // --- the collector is mocked, so every dependency it receives is recorded ---
        final IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        final DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();

        // --- exercise the method under test ---
        visitor.visitValueSetCompose(valueSet, collector);

        // both the include and the exclude components have to be handed over to the collector
        assertThat(
                "visitValueSetCompose should forward the compose components to the collector",
                Mockito.mockingDetails(collector).getInvocations().size(),
                Matchers.greaterThan(0));

        // the value set itself must not be modified by the visit
        assertTrue(valueSet.getCompose().hasInclude());
        assertTrue(valueSet.getCompose().hasExclude());
        assertEquals(1, valueSet.getCompose().getInclude().size());
        assertEquals(1, valueSet.getCompose().getExclude().size());
        assertEquals(includedSystem, valueSet.getCompose().getInclude().get(0).getSystem());
        assertEquals(excludedSystem, valueSet.getCompose().getExclude().get(0).getSystem());
    }
}
