// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import org.hl7.fhir.r4.model.ValueSet;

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

// de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4
// public void visitValueSetCompose(ValueSet valueSet, IDependencyCollector collector) throws DependencyException
public class DependencyResourceVisitorR4_visitValueSetCompose_4_STest {

    private static final String INCLUDED_SYSTEM = "http://terminology.hl7.org/CodeSystem/v3-ActCode";
    private static final String EXCLUDED_SYSTEM = "http://example.org/fhir/CodeSystem/excluded-codes";

    @Test
    public void testVisitValueSetCompose() throws DependencyException {
        // ------------------------------------------------------------------
        // given: a value set with a compose section holding one include and
        //        one exclude, both referring to a code system
        // ------------------------------------------------------------------
        ValueSet valueSet = new ValueSet();
        valueSet.setId("value-set-compose-test");
        valueSet.setUrl("http://example.org/fhir/ValueSet/compose-test");

        ValueSet.ComposeComponent compose = new ValueSet.ComposeComponent();

        ValueSet.ComposeComponent.IncludeComponent include = new ValueSet.ComposeComponent.IncludeComponent();
        include.setSystem(INCLUDED_SYSTEM);
        include.setVersion("2.0");
        include.addConcept(new ValueSet.ConceptReferenceComponent()
                .setCode("IMP")
                .setDisplay("inpatient encounter"));
        compose.addInclude(include);

        ValueSet.ComposeComponent.ExcludeComponent exclude = new ValueSet.ComposeComponent.ExcludeComponent();
        exclude.setSystem(EXCLUDED_SYSTEM);
        exclude.addConcept(new ValueSet.ConceptReferenceComponent()
                .setCode("OBS")
                .setDisplay("observation"));
        compose.addExclude(exclude);

        valueSet.setCompose(compose);

        IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();

        // ------------------------------------------------------------------
        // when: the compose section of the value set is visited
        // ------------------------------------------------------------------
        visitor.visitValueSetCompose(valueSet, collector);

        // ------------------------------------------------------------------
        // then: the visited resource is left untouched ...
        // ------------------------------------------------------------------
        assertNotNull("the compose element must still be present", valueSet.getCompose());
        assertEquals("the include list must not be modified", 1, valueSet.getCompose().getInclude().size());
        assertEquals("the exclude list must not be modified", 1, valueSet.getCompose().getExclude().size());
        assertThat(valueSet.getCompose().getInclude().get(0).getSystem(), Matchers.is(INCLUDED_SYSTEM));
        assertThat(valueSet.getCompose().getExclude().get(0).getSystem(), Matchers.is(EXCLUDED_SYSTEM));
        assertThat(valueSet.getCompose().getInclude().get(0).getConcept().get(0).getCode(), Matchers.is("IMP"));

        // ... and the dependencies found in the compose section are handed
        //     over to the collector instead of being swallowed silently.
        assertFalse("the collector should have been notified about the dependencies of the compose section",
                Mockito.mockingDetails(collector).getInvocations().isEmpty());
    }
}
