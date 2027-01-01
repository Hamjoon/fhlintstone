
package de.fhlintstone.accessors.dependencies;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.fail;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.Enumerations.BindingStrength;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link DependencyResourceVisitorR4B}.
 */
public class DependencyResourceVisitorR4BTest {

    private static final String FHIR_STRUCTURE_DEFINITION_BASE = "http://hl7.org/fhir/StructureDefinition/";

    private DependencyResourceVisitorR4B newVisitor() {
        return new DependencyResourceVisitorR4B();
    }

    private IDependencyCollector newCollector() {
        return Mockito.mock(IDependencyCollector.class);
    }

    private static StructureDefinition newStructureDefinition() {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("TestStructure");
        return structureDefinition;
    }

    private static ElementDefinition addDifferentialElement(
            final StructureDefinition structureDefinition, final String id) {
        StructureDefinition.Differential differential = structureDefinition.getDifferential();
        if (differential == null) {
            differential = new StructureDefinition.Differential();
            structureDefinition.setDifferential(differential);
        }
        final ElementDefinition element = differential.addElement();
        element.setId(id);
        return element;
    }

    // ------------------------------------------------------------------
    // dispatching of resource types
    // ------------------------------------------------------------------

    @Test
    public void testVisitUnknownResourceIsIgnored() throws DependencyException {
        final IDependencyCollector collector = newCollector();
        final IBaseResource unknownResource = Mockito.mock(IBaseResource.class);

        newVisitor().visit(unknownResource, collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    // ------------------------------------------------------------------
    // StructureDefinition
    // ------------------------------------------------------------------

    @Test
    public void testVisitStructureDefinitionCollectsBaseDefinition() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition();
        structureDefinition.setBaseDefinition(FHIR_STRUCTURE_DEFINITION_BASE + "DomainResource");
        final IDependencyCollector collector = newCollector();

        newVisitor().visit(structureDefinition, collector);

        Mockito.verify(collector)
                .collect(
                        FHIR_STRUCTURE_DEFINITION_BASE + "DomainResource",
                        IDependency.Origin.BASE_DEFINITION);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitStructureDefinitionWithoutBaseDefinitionCollectsNothing()
            throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition();
        final IDependencyCollector collector = newCollector();

        newVisitor().visit(structureDefinition, collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitStructureDefinitionDifferentialAndSnapshot() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition();

        final ElementDefinition differentialElement =
                addDifferentialElement(structureDefinition, "TestStructure.name");
        differentialElement.addType().setCode("HumanName");

        final StructureDefinition.Snapshot snapshot = new StructureDefinition.Snapshot();
        structureDefinition.setSnapshot(snapshot);
        final ElementDefinition snapshotElement = snapshot.addElement();
        snapshotElement.setId("TestStructure.subject");
        final ElementDefinition.Type snapshotType = snapshotElement.addType();
        snapshotType.setCode("Reference");
        snapshotType.addTargetProfile().setValue("Patient");

        final IDependencyCollector collector = newCollector();

        newVisitor().visit(structureDefinition, collector);

        Mockito.verify(collector)
                .collect(FHIR_STRUCTURE_DEFINITION_BASE + "HumanName", IDependency.Origin.TYPE_CODE);
        Mockito.verify(collector)
                .collect(FHIR_STRUCTURE_DEFINITION_BASE + "Reference", IDependency.Origin.TYPE_CODE);
        Mockito.verify(collector)
                .collect(FHIR_STRUCTURE_DEFINITION_BASE + "Patient", IDependency.Origin.TYPE_TARGET_PROFILE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionIgnoresPrimitiveAndFhirPathTypes() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition();

        addDifferentialElement(structureDefinition, "TestStructure.a").addType().setCode("string");
        addDifferentialElement(structureDefinition, "TestStructure.b").addType().setCode("boolean");
        addDifferentialElement(structureDefinition, "TestStructure.c").addType().setCode("integer");
        addDifferentialElement(structureDefinition, "TestStructure.d")
                .addType()
                .setCode("http://hl7.org/fhirpath/System.String");
        addDifferentialElement(structureDefinition, "TestStructure.e")
                .addType()
                .setCode("canonical");

        final IDependencyCollector collector = newCollector();

        newVisitor().visit(structureDefinition, collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionAbsoluteTypeReferenceIsCollected() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition();
        addDifferentialElement(structureDefinition, "TestStructure.absolute")
                .addType()
                .setCode("http://example.org/StructureDefinition/MyExtension");
        final IDependencyCollector collector = newCollector();

        newVisitor().visit(structureDefinition, collector);

        Mockito.verify(collector)
                .collect(
                        "http://example.org/StructureDefinition/MyExtension",
                        IDependency.Origin.TYPE_CODE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionTypeWithoutCodeIsIgnored() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition();
        // a type component without a code must not fail nor collect anything
        addDifferentialElement(structureDefinition, "TestStructure.noCode").addType();
        final IDependencyCollector collector = newCollector();

        newVisitor().visit(structureDefinition, collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionCollectsProfile() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition();
        final ElementDefinition element =
                addDifferentialElement(structureDefinition, "TestStructure.profiled");
        final ElementDefinition.Type type = element.addType();
        type.setCode("string");
        type.addProfile().setValue("http://example.org/StructureDefinition/MyProfile");

        final IDependencyCollector collector = newCollector();

        newVisitor().visit(structureDefinition, collector);

        Mockito.verify(collector)
                .collect(
                        "http://example.org/StructureDefinition/MyProfile",
                        IDependency.Origin.TYPE_PROFILE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionInvalidTypeReferenceThrowsDependencyException() {
        final StructureDefinition structureDefinition = newStructureDefinition();
        addDifferentialElement(structureDefinition, "TestStructure.invalid")
                .addType()
                .setCode("not a valid uri");
        final IDependencyCollector collector = newCollector();

        try {
            newVisitor().visit(structureDefinition, collector);
            fail("Expected a DependencyException for an invalid type reference");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), containsString("Invalid URI"));
            assertThat(e.getMessage(), containsString("TestStructure.invalid"));
        }
        Mockito.verifyNoMoreInteractions(collector);
    }

    // ------------------------------------------------------------------
    // ElementDefinition bindings
    // ------------------------------------------------------------------

    @Test
    public void testVisitElementDefinitionCollectsBindingValueSet() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition();
        final ElementDefinition element =
                addDifferentialElement(structureDefinition, "TestStructure.bound");
        final ElementDefinition.Binding binding = element.addBinding();
        binding.setStrength(BindingStrength.REQUIRED);
        binding.setValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");

        final IDependencyCollector collector = newCollector();

        newVisitor().visit(structureDefinition, collector);

        Mockito.verify(collector)
                .collect(
                        "http://hl7.org/fhir/ValueSet/administrative-gender",
                        IDependency.Origin.BINDING_VALUE_SET);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionExampleBindingIsIgnored() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition();
        final ElementDefinition element =
                addDifferentialElement(structureDefinition, "TestStructure.exampleBound");
        final ElementDefinition.Binding binding = element.addBinding();
        binding.setStrength(BindingStrength.EXAMPLE);
        binding.setValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");

        final IDependencyCollector collector = newCollector();

        newVisitor().visit(structureDefinition, collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionBindingWithoutStrengthIsIgnored() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition();
        final ElementDefinition element =
                addDifferentialElement(structureDefinition, "TestStructure.nullStrength");
        final ElementDefinition.Binding binding = element.addBinding();
        binding.setValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");

        final IDependencyCollector collector = newCollector();

        newVisitor().visit(structureDefinition, collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionBindingWithoutValueSetIsIgnored() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition();
        final ElementDefinition element =
                addDifferentialElement(structureDefinition, "TestStructure.noValueSet");
        final ElementDefinition.Binding binding = element.addBinding();
        binding.setStrength(BindingStrength.PREFERRED);

        final IDependencyCollector collector = newCollector();

        newVisitor().visit(structureDefinition, collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    // ------------------------------------------------------------------
    // ValueSet
    // ------------------------------------------------------------------

    @Test
    public void testVisitValueSetComposeIncludeAndExclude() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        final ValueSet.ValueSetCompose compose = valueSet.addCompose();

        final ValueSet.ConceptSetComponent include = compose.addInclude();
        include.setSystem("http://terminology.hl7.org/CodeSystem/administrative-gender");
        include.addValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");

        final ValueSet.ConceptSetComponent exclude = compose.addExclude();
        exclude.setSystem("http://example.org/CodeSystem/other");
        exclude.addValueSet("http://example.org/ValueSet/other");

        final IDependencyCollector collector = newCollector();

        newVisitor().visit(valueSet, collector);

        Mockito.verify(collector)
                .collect(
                        "http://terminology.hl7.org/CodeSystem/administrative-gender",
                        IDependency.Origin.COMPOSE_CODE_SYSTEM);
        Mockito.verify(collector)
                .collect("http://example.org/CodeSystem/other", IDependency.Origin.COMPOSE_CODE_SYSTEM);
        Mockito.verify(collector)
                .collect(
                        "http://hl7.org/fhir/ValueSet/administrative-gender",
                        IDependency.Origin.COMPOSE_VALUE_SET);
        Mockito.verify(collector)
                .collect("http://example.org/ValueSet/other", IDependency.Origin.COMPOSE_VALUE_SET);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitValueSetWithoutComposeCollectsNothing() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        final IDependencyCollector collector = newCollector();

        newVisitor().visit(valueSet, collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitValueSetComposeWithoutSystemOrValueSetCollectsNothing()
            throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        final ValueSet.ValueSetCompose compose = valueSet.addCompose();
        compose.addInclude();

        final IDependencyCollector collector = newCollector();

        newVisitor().visit(valueSet, collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    // ------------------------------------------------------------------
    // CodeSystem
    // ------------------------------------------------------------------

    @Test
    public void testVisitCodeSystemCollectsSupplements() throws DependencyException {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setSupplements("http://hl7.org/fhir/ValueSet/example-supplements");

        final IDependencyCollector collector = newCollector();

        newVisitor().visit(codeSystem, collector);

        Mockito.verify(collector)
                .collect(
                        "http://hl7.org/fhir/ValueSet/example-supplements",
                        IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitCodeSystemWithoutSupplementsCollectsNothing() throws DependencyException {
        final CodeSystem codeSystem = new CodeSystem();
        final IDependencyCollector collector = newCollector();

        newVisitor().visit(codeSystem, collector);

        Mockito.verifyNoMoreInteractions(collector);
    }

    // ------------------------------------------------------------------
    // misc
    // ------------------------------------------------------------------

    @Test
    public void testVisitorImplementsInterface() {
        final IDependencyResourceVisitor visitor = newVisitor();
        assertThat(visitor instanceof IDependencyResourceVisitor, org.hamcrest.Matchers.is(true));
    }
}
