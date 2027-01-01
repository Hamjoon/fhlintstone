package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import java.net.URISyntaxException;
import java.util.List;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Enumerations.BindingStrength;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link DependencyResourceVisitorR4}.
 */
public class DependencyResourceVisitorR4Test {

    private static final String STRUCTURE_DEFINITION_BASE_URI = "http://hl7.org/fhir/StructureDefinition/";

    private static final List<String> IGNORED_TYPES = List.of(
            "boolean",
            "integer",
            "string",
            "decimal",
            "uri",
            "url",
            "canonical",
            "base64Binary",
            "instant",
            "date",
            "dateTime",
            "time",
            "code",
            "oid",
            "id",
            "markdown",
            "unsignedInt",
            "positiveInt",
            "uuid",
            "http://hl7.org/fhirpath/System.Boolean",
            "http://hl7.org/fhirpath/System.String",
            "http://hl7.org/fhirpath/System.Integer",
            "http://hl7.org/fhirpath/System.Long",
            "http://hl7.org/fhirpath/System.Decimal",
            "http://hl7.org/fhirpath/System.DateTime",
            "http://hl7.org/fhirpath/System.Time");

    private DependencyResourceVisitorR4 visitor;

    private IDependencyCollector collector;

    @Before
    public void setUp() {
        visitor = new DependencyResourceVisitorR4();
        collector = Mockito.mock(IDependencyCollector.class);
    }

    // ---------------------------------------------------------------- constructor

    @Test
    public void testConstructorCreatesInstance() {
        final DependencyResourceVisitorR4 created = new DependencyResourceVisitorR4();
        assertNotNull(created);
        assertTrue(created instanceof IDependencyResourceVisitor);
    }

    // ---------------------------------------------------------------- visit dispatch

    @Test(expected = NullPointerException.class)
    public void testVisitNullResourceThrowsNullPointerException() throws DependencyException {
        visitor.visit(null, collector);
    }

    @Test
    public void testVisitUnknownResourceCollectsNothing() throws DependencyException {
        visitor.visit(new Patient(), collector);
        Mockito.verifyNoMoreInteractions(collector);
    }

    // ---------------------------------------------------------------- StructureDefinition

    @Test
    public void testVisitEmptyStructureDefinitionCollectsNothing() throws DependencyException {
        visitor.visit(new StructureDefinition(), collector);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitStructureDefinitionCollectsBaseDefinition() throws DependencyException {
        final StructureDefinition structureDefinition = structureDefinition("MyPatient", "DomainResource");

        visitor.visit(structureDefinition, collector);

        Mockito.verify(collector).collect("DomainResource", IDependency.Origin.BASE_DEFINITION);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitStructureDefinitionCollectsDifferentialElementTypes() throws DependencyException {
        final StructureDefinition structureDefinition = structureDefinition("MyPatient", null);
        differentialOf(structureDefinition).addElement(elementWithType("Patient"));

        visitor.visit(structureDefinition, collector);

        Mockito.verify(collector).collect(STRUCTURE_DEFINITION_BASE_URI + "Patient", IDependency.Origin.TYPE_CODE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitStructureDefinitionCollectsSnapshotElementTypes() throws DependencyException {
        final StructureDefinition structureDefinition = structureDefinition("MyPatient", null);
        snapshotOf(structureDefinition).addElement(elementWithType("Observation"));

        visitor.visit(structureDefinition, collector);

        Mockito.verify(collector).collect(STRUCTURE_DEFINITION_BASE_URI + "Observation",
                IDependency.Origin.TYPE_CODE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitStructureDefinitionVisitsDifferentialAndSnapshot() throws DependencyException {
        final StructureDefinition structureDefinition = structureDefinition("MyPatient", null);
        differentialOf(structureDefinition).addElement(elementWithType("Patient"));
        snapshotOf(structureDefinition).addElement(elementWithType("Patient"));

        visitor.visit(structureDefinition, collector);

        Mockito.verify(collector, Mockito.times(2))
                .collect(STRUCTURE_DEFINITION_BASE_URI + "Patient", IDependency.Origin.TYPE_CODE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitStructureDefinitionCollectsAllRelevantDependencies() throws DependencyException {
        final StructureDefinition structureDefinition = structureDefinition("MyPatient", "Patient");

        final ElementDefinition differentialElement = element("MyPatient.extension");
        differentialElement.addType().setCode("Extension")
                .addProfile("http://example.org/StructureDefinition/MyExtension");
        elementWithBinding(differentialElement, BindingStrength.REQUIRED, "http://example.org/ValueSet/vs1");
        differentialOf(structureDefinition).addElement(differentialElement);

        final ElementDefinition snapshotElement = element("MyPatient.name");
        snapshotElement.addType().setCode("string");
        snapshotElement.addType().setCode("Reference").addTargetProfile("Patient");
        snapshotOf(structureDefinition).addElement(snapshotElement);

        visitor.visit(structureDefinition, collector);

        Mockito.verify(collector).collect("Patient", IDependency.Origin.BASE_DEFINITION);
        Mockito.verify(collector).collect(STRUCTURE_DEFINITION_BASE_URI + "Extension",
                IDependency.Origin.TYPE_CODE);
        Mockito.verify(collector).collect("http://example.org/StructureDefinition/MyExtension",
                IDependency.Origin.TYPE_PROFILE);
        Mockito.verify(collector).collect("http://example.org/ValueSet/vs1",
                IDependency.Origin.BINDING_VALUE_SET);
        Mockito.verify(collector).collect(STRUCTURE_DEFINITION_BASE_URI + "Reference",
                IDependency.Origin.TYPE_CODE);
        Mockito.verify(collector).collect(STRUCTURE_DEFINITION_BASE_URI + "Patient",
                IDependency.Origin.TYPE_TARGET_PROFILE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    // ---------------------------------------------------------------- ValueSet

    @Test
    public void testVisitValueSetWithoutComposeCollectsNothing() throws DependencyException {
        visitor.visit(new ValueSet(), collector);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitValueSetCollectsIncludeSystemAndValueSet() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        final ValueSet.ConceptSetComponent include = composeOf(valueSet).addInclude();
        include.setSystem("http://terminology.hl7.org/CodeSystem/administrative-gender");
        include.addValueSet("http://example.org/ValueSet/other");

        visitor.visit(valueSet, collector);

        Mockito.verify(collector).collect("http://terminology.hl7.org/CodeSystem/administrative-gender",
                IDependency.Origin.COMPOSE_CODE_SYSTEM);
        Mockito.verify(collector).collect("http://example.org/ValueSet/other",
                IDependency.Origin.COMPOSE_VALUE_SET);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitValueSetComposeCollectsExcludeComponents() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        final ValueSet.ConceptSetComponent exclude = composeOf(valueSet).addExclude();
        exclude.setSystem("http://terminology.hl7.org/CodeSystem/v3-ActCode");
        exclude.addValueSet("http://example.org/ValueSet/excluded");

        visitor.visitValueSetCompose(valueSet, collector);

        Mockito.verify(collector).collect("http://terminology.hl7.org/CodeSystem/v3-ActCode",
                IDependency.Origin.COMPOSE_CODE_SYSTEM);
        Mockito.verify(collector).collect("http://example.org/ValueSet/excluded",
                IDependency.Origin.COMPOSE_VALUE_SET);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitValueSetComposeCollectsIncludeAndExclude() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        final ValueSet.ValueSetComposeComponent compose = composeOf(valueSet);

        final ValueSet.ConceptSetComponent include = compose.addInclude();
        include.setSystem("http://terminology.hl7.org/CodeSystem/v2-0235");
        include.addValueSet("http://example.org/ValueSet/included");

        final ValueSet.ConceptSetComponent exclude = compose.addExclude();
        exclude.setSystem("http://terminology.hl7.org/CodeSystem/v3-ActCode");

        visitor.visitValueSetCompose(valueSet, collector);

        Mockito.verify(collector).collect("http://terminology.hl7.org/CodeSystem/v2-0235",
                IDependency.Origin.COMPOSE_CODE_SYSTEM);
        Mockito.verify(collector).collect("http://example.org/ValueSet/included",
                IDependency.Origin.COMPOSE_VALUE_SET);
        Mockito.verify(collector).collect("http://terminology.hl7.org/CodeSystem/v3-ActCode",
                IDependency.Origin.COMPOSE_CODE_SYSTEM);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitValueSetComposeWithoutComponentsCollectsNothing() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        composeOf(valueSet);

        visitor.visitValueSetCompose(valueSet, collector);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitValueSetComposeComponentWithoutSystemAndValueSetCollectsNothing()
            throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        composeOf(valueSet).addInclude();
        composeOf(valueSet).addExclude();

        visitor.visitValueSetCompose(valueSet, collector);
        Mockito.verifyNoMoreInteractions(collector);
    }

    // ---------------------------------------------------------------- CodeSystem

    @Test
    public void testVisitCodeSystemWithoutSupplementsCollectsNothing() throws DependencyException {
        visitor.visit(new CodeSystem(), collector);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitCodeSystemCollectsSupplements() throws DependencyException {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setSupplements("http://hl7.org/fhir/ValueSet/administrative-gender");

        visitor.visit(codeSystem, collector);

        Mockito.verify(collector).collect("http://hl7.org/fhir/ValueSet/administrative-gender",
                IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS);
        Mockito.verifyNoMoreInteractions(collector);
    }

    // ---------------------------------------------------------------- ElementDefinition.binding

    @Test
    public void testVisitElementDefinitionBaseWithStrengthAndValueSetCollectsValueSet()
            throws DependencyException {
        final ElementDefinition element = element("MyPatient.administrativeGender");
        elementWithBinding(element, BindingStrength.REQUIRED, "http://example.org/ValueSet/administrative-gender");

        visitor.visitElementDefinitionBase(element, collector,
                "StructureDefinition[MyPatient].snapshot/ElementDefinition[MyPatient.administrativeGender].binding");

        Mockito.verify(collector).collect("http://example.org/ValueSet/administrative-gender",
                IDependency.Origin.BINDING_VALUE_SET);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionBaseWithExampleStrengthIgnoresBinding() throws DependencyException {
        final ElementDefinition element = element("MyPatient.test");
        elementWithBinding(element, BindingStrength.EXAMPLE, "http://example.org/ValueSet/example");

        visitor.visitElementDefinitionBase(element, collector, "location");

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionBaseWithoutStrengthIgnoresBinding() throws DependencyException {
        final ElementDefinition element = element("MyPatient.test");
        elementWithBinding(element, null, "http://example.org/ValueSet/no-strength");

        visitor.visitElementDefinitionBase(element, collector, "location");

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionBaseWithNullStrengthIgnoresBinding() throws DependencyException {
        final ElementDefinition element = element("MyPatient.test");
        elementWithBinding(element, BindingStrength.NULL, "http://example.org/ValueSet/null-strength");

        visitor.visitElementDefinitionBase(element, collector, "location");

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionBaseWithStrengthButWithoutValueSetCollectsNothing()
            throws DependencyException {
        final ElementDefinition element = element("MyPatient.test");
        elementWithBinding(element, BindingStrength.EXTENSION, null);

        visitor.visitElementDefinitionBase(element, collector, "location");

        Mockito.verifyNoMoreInteractions(collector);
    }

    // ---------------------------------------------------------------- ElementDefinition.type

    @Test
    public void testVisitElementDefinitionTypeIgnoresPrimitiveAndFhirPathTypes() throws DependencyException {
        final ElementDefinition element = element("MyPatient.test");
        for (final String ignoredType : IGNORED_TYPES) {
            element.addType().setCode(ignoredType);
        }

        visitor.visitElementDefinitionType(element, collector, "location");

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionTypeMakesRelativeTypeCodeAbsolute() throws DependencyException {
        final ElementDefinition element = element("MyPatient.test");
        element.addType().setCode("Patient");

        visitor.visitElementDefinitionType(element, collector, "location");

        Mockito.verify(collector).collect(STRUCTURE_DEFINITION_BASE_URI + "Patient",
                IDependency.Origin.TYPE_CODE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionTypeKeepsAbsoluteTypeCode() throws DependencyException {
        final ElementDefinition element = element("MyPatient.test");
        element.addType().setCode("http://example.org/StructureDefinition/MyResource");

        visitor.visitElementDefinitionType(element, collector, "location");

        Mockito.verify(collector).collect("http://example.org/StructureDefinition/MyResource",
                IDependency.Origin.TYPE_CODE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionTypeVisitsAllTypeComponents() throws DependencyException {
        final ElementDefinition element = element("MyPatient.test");
        element.addType().setCode("Reference");
        element.addType().setCode("BackboneElement");

        visitor.visitElementDefinitionType(element, collector, "location");

        Mockito.verify(collector).collect(STRUCTURE_DEFINITION_BASE_URI + "Reference",
                IDependency.Origin.TYPE_CODE);
        Mockito.verify(collector).collect(STRUCTURE_DEFINITION_BASE_URI + "BackboneElement",
                IDependency.Origin.TYPE_CODE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionTypeWithoutCodeCollectsNothing() throws DependencyException {
        final ElementDefinition element = element("MyPatient.test");
        element.addType();

        visitor.visitElementDefinitionType(element, collector, "location");

        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionTypeCollectsProfilesAndTargetProfiles() throws DependencyException {
        final ElementDefinition element = element("MyPatient.test");
        final ElementDefinition.TypeRefComponent type = element.addType();
        type.setCode("Reference");
        type.addProfile("http://example.org/StructureDefinition/MyPatient");
        type.addProfile("http://example.org/StructureDefinition/MyOtherPatient");
        type.addTargetProfile("Patient");

        visitor.visitElementDefinitionType(element, collector, "location");

        Mockito.verify(collector).collect(STRUCTURE_DEFINITION_BASE_URI + "Reference",
                IDependency.Origin.TYPE_CODE);
        Mockito.verify(collector).collect("http://example.org/StructureDefinition/MyPatient",
                IDependency.Origin.TYPE_PROFILE);
        Mockito.verify(collector).collect("http://example.org/StructureDefinition/MyOtherPatient",
                IDependency.Origin.TYPE_PROFILE);
        Mockito.verify(collector).collect(STRUCTURE_DEFINITION_BASE_URI + "Patient",
                IDependency.Origin.TYPE_TARGET_PROFILE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionTypeIgnoresIgnoredProfilesAndTargetProfiles() throws DependencyException {
        final ElementDefinition element = element("MyPatient.test");
        final ElementDefinition.TypeRefComponent type = element.addType();
        type.setCode("Reference");
        type.addProfile("http://hl7.org/fhirpath/System.String");
        type.addTargetProfile("string");

        visitor.visitElementDefinitionType(element, collector, "location");

        Mockito.verify(collector).collect(STRUCTURE_DEFINITION_BASE_URI + "Reference",
                IDependency.Origin.TYPE_CODE);
        Mockito.verifyNoMoreInteractions(collector);
    }

    @Test
    public void testVisitElementDefinitionTypeWithInvalidUriThrowsDependencyException() throws DependencyException {
        final ElementDefinition element = element("MyPatient.test");
        element.addType().setCode("Patient with invalid characters");

        try {
            visitor.visitElementDefinitionType(element, collector, "location");
            fail("Expected a DependencyException to be thrown");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), containsString("Invalid URI"));
            assertThat(e.getCause(), instanceOf(URISyntaxException.class));
        }

        Mockito.verifyNoMoreInteractions(collector);
    }

    // ---------------------------------------------------------------- helpers

    private static ElementDefinition element(final String id) {
        final ElementDefinition element = new ElementDefinition();
        element.setId(id);
        return element;
    }

    private static ElementDefinition elementWithType(final String typeCode) {
        final ElementDefinition element = element("MyPatient.test");
        element.addType().setCode(typeCode);
        return element;
    }

    private static ElementDefinition elementWithBinding(
            final ElementDefinition element, final BindingStrength strength, final String valueSet) {
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        if (strength != null) {
            binding.setStrength(strength);
        }
        if (valueSet != null) {
            binding.setValueSet(valueSet);
        }
        element.setBinding(binding);
        return element;
    }

    private static StructureDefinition structureDefinition(final String id, final String baseDefinition) {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId(id);
        if (baseDefinition != null) {
            structureDefinition.setBaseDefinition(baseDefinition);
        }
        return structureDefinition;
    }

    private static StructureDefinition.DifferentialType differentialOf(final StructureDefinition structureDefinition) {
        final StructureDefinition.DifferentialType differential = structureDefinition.getDifferential();
        if (differential == null) {
            final StructureDefinition.DifferentialType created = new StructureDefinition.DifferentialType();
            structureDefinition.setDifferential(created);
            return created;
        }
        return differential;
    }

    private static StructureDefinition.SnapshotType snapshotOf(final StructureDefinition structureDefinition) {
        final StructureDefinition.SnapshotType snapshot = structureDefinition.getSnapshot();
        if (snapshot == null) {
            final StructureDefinition.SnapshotType created = new StructureDefinition.SnapshotType();
            structureDefinition.setSnapshot(created);
            return created;
        }
        return snapshot;
    }

    private static ValueSet.ValueSetComposeComponent composeOf(final ValueSet valueSet) {
        final ValueSet.ValueSetComposeComponent compose = valueSet.getCompose();
        if (compose == null) {
            final ValueSet.ValueSetComposeComponent created = new ValueSet.ValueSetComposeComponent();
            valueSet.setCompose(created);
            return created;
        }
        return compose;
    }
}
