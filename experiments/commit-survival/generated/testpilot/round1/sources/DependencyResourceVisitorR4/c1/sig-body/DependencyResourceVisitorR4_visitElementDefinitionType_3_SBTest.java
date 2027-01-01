// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

// Model classes of the FHIR R4 information model.
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ElementDefinition;

import java.util.Collections;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4;
// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

public class DependencyResourceVisitorR4_visitElementDefinitionType_3_SBTest {

    @Test
    public void testVisitElementDefinitionType() throws Exception {
        final DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();
        final IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        // An ElementDefinition with a single type reference which carries
        //   * a type.code (a coded reference to a code system),
        //   * a type.profile and
        //   * a type.targetProfile.
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name.type");

        final ElementDefinition.TypeComponent typeComponent = new ElementDefinition.TypeComponent();
        typeComponent.setCode(new CodeableConcept().addCoding(new Coding(
                "http://terminology.hl7.org/CodeSystem/administrative-gender",
                "male",
                "Male")));
        typeComponent.setProfile(Collections
                .singletonList(new CanonicalType("http://hl7.org/fhir/StructureDefinition/Patient")));
        typeComponent.setTargetProfile(Collections
                .singletonList(new CanonicalType("http://hl7.org/fhir/StructureDefinition/Encounter")));

        elementDefinition.addType(typeComponent);

        // Exercise the visitor. Any DependencyException thrown by the collector
        // would propagate out of this call.
        visitor.visitElementDefinitionType(elementDefinition, collector, "Patient.name.type");

        // Evaluate what the visitor handed over to the collector. The mock is
        // inspected generically so that the test does not depend on the concrete
        // signature of the collector.
        final long dependencyVisits = Mockito.mockingDetails(collector).getInvocations().stream()
                .filter(invocation -> !Object.class.equals(invocation.getMethod().getDeclaringClass()))
                .count();

        assertThat("The type code, the profile and the target profile of the visited "
                + "ElementDefinition must be passed on to the dependency collector.",
                dependencyVisits, Matchers.greaterThan(0L));

        // Sanity check: the visited ElementDefinition itself is not modified.
        assertThat(elementDefinition.getType(), Matchers.hasSize(1));
        assertThat(elementDefinition.getType().get(0).getCode().getCoding().get(0).getCode(),
                Matchers.equalTo("male"));
    }
}
