package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import java.net.URISyntaxException;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.Enumerations;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * JUnit 4 tests for {@link DependencyResourceVisitorR5}.
 */
public class DependencyResourceVisitorR5Test {

    private static final String SD_PREFIX = "http://hl7.org/fhir/StructureDefinition/";

    private DependencyResourceVisitorR5 visitor;
    private IDependencyCollector collector;

    @Before
    public void setUp() {
        visitor = new DependencyResourceVisitorR5();
        collector = Mockito.mock(IDependencyCollector.class);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ElementDefinition elementWithId(final String id) {
        final ElementDefinition element = new ElementDefinition();
        element.setId(id);
        return element;
    }

    private static StructureDefinition structureDefinitionWithDifferential(final ElementDefinition... elements) {
        final StructureDefinition sd = new StructureDefinition();
        sd.setId("TestStructureDefinition");
        final var differential = sd.getDifferential();
        for (final ElementDefinition element : elements) {
            differential.addElement(element);
        }
        return sd;
    }

    // ------------------------------------------------------------------
    // basic functionality
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstance() {
        assertNotNull(new DependencyResourceVisitorR5());
    }

    @Test
    public void testVisitorImplementsDependencyResourceVisitor() {
        assertTrue(visitor instanceof IDependencyResourceVisitor);
    }

    @Test
    public void testVisitStructureDefinitionCollectsBaseDefinition() throws DependencyException {
        final StructureDefinition sd = new StructureDefinition();
        sd.setId("MyPatient");
        sd.setBaseDefinition(SD_PREFIX + "Patient");

        visitor.visit(sd, collector);

        Mockito.verify(collector).collect(SD_PREFIX + "Patient", IDependency.Origin.BASE_DEFINITION);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitStructureDefinitionDifferentialCollectsTypeCode() throws DependencyException {
        final ElementDefinition element = elementWithId("MyPatient.name");
        element.addType().setCode("Reference");

        visitor.visit(structureDefinitionWithDifferential(element), collector);

        Mockito.verify(collector).collect(SD_PREFIX + "Reference", IDependency.Origin.TYPE_CODE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitStructureDefinitionSnapshotCollectsTypeCode() throws DependencyException {
        final StructureDefinition sd = new StructureDefinition();
        sd.setId("MyObservation");
        final ElementDefinition element = elementWithId("MyObservation.value");
        element.addType().setCode("Quantity");
        sd.getSnapshot().addElement(element);

        visitor.visit(sd, collector);

        Mockito.verify(collector).collect(SD_PREFIX + "Quantity", IDependency.Origin.TYPE_CODE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionBindingCollectsValueSet() throws DependencyException {
        final ElementDefinition element = elementWithId("MyPatient.active");
        final var binding = element.addBinding();
        binding.setStrength(Enumerations.BindingStrength.REQUIRED);
        binding.setValueSet("http://hl7.org/fhir/ValueSet/false-hard");

        visitor.visit(structureDefinitionWithDifferential(element), collector);

        Mockito.verify(collector).collect("http://hl7.org/fhir/ValueSet/false-hard",
                IDependency.Origin.BINDING_VALUE_SET);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionTypeProfileIsCollected() throws DependencyException {
        final ElementDefinition element = elementWithId("MyPatient.subject");
        element.addType().setCode("Reference")
                .addProfile().setValue("http://example.org/StructureDefinition/MySubject");

        visitor.visit(structureDefinitionWithDifferential(element), collector);

        Mockito.verify(collector).collect("http://example.org/StructureDefinition/MySubject",
                IDependency.Origin.TYPE_PROFILE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionTypeTargetProfileIsCollected() throws DependencyException {
        final ElementDefinition element = elementWithId("MyPatient.subject");
        element.addType().setCode("Reference")
                .addTargetProfile().setValue("http://example.org/StructureDefinition/MyTarget");

        visitor.visit(structureDefinitionWithDifferential(element), collector);

        Mockito.verify(collector).collect("http://example.org/StructureDefinition/MyTarget",
                IDependency.Origin.TYPE_TARGET_PROFILE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitValueSetComposeIncludeCollectsCodeSystem() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("MyValueSet");
        valueSet.getCompose().addInclude().setSystem("http://snomed.info/sct");

        visitor.visit(valueSet, collector);

        Mockito.verify(collector).collect("http://snomed.info/sct", IDependency.Origin.COMPOSE_CODE_SYSTEM);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitValueSetComposeExcludeCollectsValueSetReference() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("MyValueSet");
        valueSet.getCompose().addExclude().addValueSet().setValue("http://example.org/ValueSet/OldCodes");

        visitor.visit(valueSet, collector);

        Mockito.verify(collector).collect("http://example.org/ValueSet/OldCodes",
                IDependency.Origin.COMPOSE_VALUE_SET);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitCodeSystemCollectsSupplements() throws DependencyException {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("MyCodeSystem");
        codeSystem.setSupplements("http://hl7.org/fhir/ValueSet/v3-ActCode");

        visitor.visit(codeSystem, collector);

        Mockito.verify(collector).collect("http://hl7.org/fhir/ValueSet/v3-ActCode",
                IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitCollectsAllDependenciesInDocumentOrder() throws DependencyException {
        final StructureDefinition sd = new StructureDefinition();
        sd.setId("Ordered");
        sd.setBaseDefinition(SD_PREFIX + "DomainResource");

        final ElementDefinition first = elementWithId("Ordered.first");
        first.addType().setCode("Element");
        final ElementDefinition second = elementWithId("Ordered.second");
        second.addType().setCode("BackboneElement");
        sd.getDifferential().addElement(first);
        sd.getDifferential().addElement(second);

        visitor.visit(sd, collector);

        final var inOrder = Mockito.inOrder(collector);
        inOrder.verify(collector).collect(SD_PREFIX + "DomainResource", IDependency.Origin.BASE_DEFINITION);
        inOrder.verify(collector).collect(SD_PREFIX + "Element", IDependency.Origin.TYPE_CODE);
        inOrder.verify(collector).collect(SD_PREFIX + "BackboneElement", IDependency.Origin.TYPE_CODE);
        inOrder.verifyNoMoreInteractions();
    }

    // ------------------------------------------------------------------
    // edge cases and exception handling
    // ------------------------------------------------------------------

    @Test
    public void testVisitUnknownResourceTypeDoesNotCollectAnything() throws DependencyException {
        final IBaseResource patient = new Patient();

        visitor.visit(patient, collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test(expected = NullPointerException.class)
    public void testVisitNullResourceThrowsNullPointerException() throws DependencyException {
        visitor.visit(null, collector);
    }

    @Test
    public void testVisitEmptyStructureDefinitionDoesNotCollectAnything() throws DependencyException {
        final StructureDefinition sd = new StructureDefinition();
        sd.setId("Empty");

        visitor.visit(sd, collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitStructureDefinitionWithoutDifferentialOrSnapshotDoesNotCollect()
            throws DependencyException {
        final StructureDefinition sd = new StructureDefinition();
        sd.setId("NoElements");
        sd.setName("No Elements");
        sd.setType("Patient");

        visitor.visit(sd, collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitValueSetWithoutComposeDoesNotCollectAnything() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("NoCompose");
        valueSet.setName("No Compose");

        visitor.visit(valueSet, collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitValueSetWithEmptyComposeDoesNotCollectAnything() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("EmptyCompose");
        valueSet.getCompose(); // creates an empty compose without include/exclude

        visitor.visit(valueSet, collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitCodeSystemWithoutSupplementsDoesNotCollectAnything() throws DependencyException {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("NoSupplements");
        codeSystem.setName("No Supplements");

        visitor.visit(codeSystem, collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testIgnoredPrimitiveTypeIsNotCollected() throws DependencyException {
        final ElementDefinition element = elementWithId("MyPatient.name");
        element.addType().setCode("string");

        visitor.visit(structureDefinitionWithDifferential(element), collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testIgnoredFhirPathTypeIsNotCollected() throws DependencyException {
        final ElementDefinition element = elementWithId("MyPatient.name");
        element.addType().setCode("http://hl7.org/fhirpath/System.String");

        visitor.visit(structureDefinitionWithDifferential(element), collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testAbsoluteTypeReferenceIsNotPrefixed() throws DependencyException {
        final ElementDefinition element = elementWithId("MyPatient.extension");
        element.addType().setCode("http://example.org/StructureDefinition/MyExtension");

        visitor.visit(structureDefinitionWithDifferential(element), collector);

        Mockito.verify(collector).collect("http://example.org/StructureDefinition/MyExtension",
                IDependency.Origin.TYPE_CODE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testInvalidTypeReferenceThrowsDependencyException() throws DependencyException {
        final ElementDefinition element = elementWithId("Broken.value");
        element.addType().setCode(SD_PREFIX + "Broken Reference");

        try {
            visitor.visit(structureDefinitionWithDifferential(element), collector);
            fail("Expected a DependencyException for an invalid type reference");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), containsString("Invalid URI"));
            assertNotNull("The URISyntaxException must be kept as cause", e.getCause());
            assertTrue("Cause must be a URISyntaxException but was " + e.getCause(),
                    e.getCause() instanceof URISyntaxException);
        }
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testTypeComponentWithoutCodeButWithProfileStillCollectsProfile() throws DependencyException {
        final ElementDefinition element = elementWithId("MyPatient.subject");
        final var type = element.addType();
        type.addProfile().setValue("http://example.org/StructureDefinition/OnlyProfile");

        visitor.visit(structureDefinitionWithDifferential(element), collector);

        Mockito.verify(collector).collect("http://example.org/StructureDefinition/OnlyProfile",
                IDependency.Origin.TYPE_PROFILE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testBindingWithoutStrengthIsIgnored() throws DependencyException {
        final ElementDefinition element = elementWithId("MyPatient.active");
        final var binding = element.addBinding();
        binding.setValueSet("http://hl7.org/fhir/ValueSet/false-hard");

        visitor.visit(structureDefinitionWithDifferential(element), collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testBindingWithExampleStrengthIsIgnored() throws DependencyException {
        final ElementDefinition element = elementWithId("MyPatient.active");
        final var binding = element.addBinding();
        binding.setStrength(Enumerations.BindingStrength.EXAMPLE);
        binding.setValueSet("http://hl7.org/fhir/ValueSet/false-hard");

        visitor.visit(structureDefinitionWithDifferential(element), collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testBindingWithStrengthButWithoutValueSetIsIgnored() throws DependencyException {
        final ElementDefinition element = elementWithId("MyPatient.active");
        final var binding = element.addBinding();
        binding.setStrength(Enumerations.BindingStrength.REQUIRED);

        visitor.visit(structureDefinitionWithDifferential(element), collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testElementDefinitionWithCodeIsIgnored() throws DependencyException {
        final ElementDefinition element = elementWithId("MyPatient.active");
        element.setCode("active");

        visitor.visit(structureDefinitionWithDifferential(element), collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testBaseDefinitionIsCollectedWithoutUriValidation() throws DependencyException {
        final StructureDefinition sd = new StructureDefinition();
        sd.setId("Relative");
        // not a valid URI - base definitions are collected verbatim, no URI parsing happens
        sd.setBaseDefinition("Patient Profile");

        visitor.visit(sd, collector);

        Mockito.verify(collector).collect("Patient Profile", IDependency.Origin.BASE_DEFINITION);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testDependencyExceptionFromCollectorIsPropagated() throws DependencyException {
        final StructureDefinition sd = new StructureDefinition();
        sd.setId("Propagating");
        sd.setBaseDefinition(SD_PREFIX + "Resource");

        final DependencyException expected = new DependencyException("collector failure");
        Mockito.doThrow(expected)
                .when(collector)
                .collect(Mockito.anyString(), Mockito.eq(IDependency.Origin.BASE_DEFINITION));

        try {
            visitor.visit(sd, collector);
            fail("Expected the collector's DependencyException to be propagated");
        } catch (final DependencyException e) {
            assertSame(expected, e);
        }
    }

    @Test
    public void testRepeatedVisitsCollectDependenciesEveryTime() throws DependencyException {
        final ElementDefinition element = elementWithId("MyPatient.name");
        element.addType().setCode("string"); // ignored
        element.addType().setCode("Reference"); // collected
        final StructureDefinition sd = structureDefinitionWithDifferential(element);

        visitor.visit(sd, collector);
        visitor.visit(sd, collector);

        Mockito.verify(collector, Mockito.times(2))
                .collect(SD_PREFIX + "Reference", IDependency.Origin.TYPE_CODE);
        Mockito.verifyNoMoreInteractions(collector);
    }
}
