// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class DependencyResourceVisitorR4_visitValueSetCompose_4_SBTest {

    @Test
    public void testVisitValueSetCompose() throws DependencyException {
        // --- a value set that contains both an include and an exclude component ---
        final var valueSet = new ValueSet();
        valueSet.setId("ValueSet/test-value-set");

        final var compose = new ValueSet.ComposeComponent();
        valueSet.setCompose(compose);

        final var include = new ValueSet.ComposeIncludeComponent();
        include.setSystem("http://terminology.hl7.org/CodeSystem/test-code-system");
        final var includedConcept = new ValueSet.ConceptReferenceComponent();
        includedConcept.setCode("included-code");
        includedConcept.setDisplay("Included Code");
        include.addConcept(includedConcept);
        compose.addInclude(include);

        final var exclude = new ValueSet.ComposeExcludeComponent();
        exclude.setSystem("http://terminology.hl7.org/CodeSystem/test-code-system");
        final var excludedConcept = new ValueSet.ConceptReferenceComponent();
        excludedConcept.setCode("excluded-code");
        excludedConcept.setDisplay("Excluded Code");
        exclude.addConcept(excludedConcept);
        exclude.setValueSet(new Reference("ValueSet/referenced-value-set"));
        compose.addExclude(exclude);

        final IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);
        final var visitor = new DependencyResourceVisitorR4();

        visitor.visitValueSetCompose(valueSet, collector);

        final var invocations = Mockito.mockingDetails(collector).getInvocations();
        assertThat("The collector should have been notified about the compose components.",
                invocations, Matchers.not(Matchers.empty()));

        // --- a value set whose compose contains neither include nor exclude ---
        final var emptyValueSet = new ValueSet();
        emptyValueSet.setId("ValueSet/empty-value-set");
        emptyValueSet.setCompose(new ValueSet.ComposeComponent());

        final IDependencyCollector emptyCollector = Mockito.mock(IDependencyCollector.class);

        visitor.visitValueSetCompose(emptyValueSet, emptyCollector);

        assertTrue("No dependency should be collected for an empty compose.",
                Mockito.mockingDetails(emptyCollector).getInvocations().isEmpty());
    }
}
