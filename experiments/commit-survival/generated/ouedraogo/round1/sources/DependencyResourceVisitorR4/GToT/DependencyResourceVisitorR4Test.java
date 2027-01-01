package de.fhlintstone.accessors.dependencies;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Enumerations.BindingStrength;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

/**
 * Comprehensive JUnit 4 test suite for {@link DependencyResourceVisitorR4}.
 *
 * <p>The class under test is package private, therefore this test lives in the very same package.
 * Dependencies are captured with a small hand written {@link IDependencyCollector} implementation
 * (no mocking of library interfaces).</p>
 */
public class DependencyResourceVisitorR4Test {

    private static final String LOCATION = "StructureDefinition[Patient].differential";

    private DependencyResourceVisitorR4 visitor;

    private RecordingDependencyCollector collector;

    @Before
    public void setUp() {
        this.visitor = new DependencyResourceVisitorR4();
        this.collector = new RecordingDependencyCollector();
    }

    // ------------------------------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesVisitor() {
        assertNotNull(new DependencyResourceVisitorR4());
    }

    // ------------------------------------------------------------------------------------------
    // visit(IBaseResource, IDependencyCollector)
    // ------------------------------------------------------------------------------------------

    @Test
    public void testVisitStructureDefinitionCollectsBaseDefinition() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("My-Patient");
        structureDefinition.setBaseDefinition("Resource");

        this.visitor.visit(structureDefinition, this.collector);

        assertThat(this.collector.getDependencies(), contains("Resource"));
        assertThat(this.collector.getOrigins(), contains(IDependency.Origin.BASE_DEFINITION));
    }

    @Test
    public void testVisitStructureDefinitionVisitsDifferentialAndSnapshot() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("My-Observation");
        structureDefinition.setBaseDefinition("Observation");

        final StructureDefinition.Differential differential = new StructureDefinition.Differential();
        differential.addElement(createElementDefinitionWithType("My-Observation.subject", "Reference"));
        structureDefinition.setDifferential(differential);

        final StructureDefinition.Snapshot snapshot = new StructureDefinition.Snapshot();
        snapshot.addElement(createElementDefinitionWithType("My-Observation.subject", "Reference"));
        structureDefinition.setSnapshot(snapshot);

        this.visitor.visit(structureDefinition, this.collector);

        // base definition first, then differential, then snapshot
        assertThat(this.collector.getDependencies(), contains(
                "Observation",
                "http://hl7.org/fhir/StructureDefinition/Reference",
                "http://hl7.org/fhir/StructureDefinition/Reference"));
        assertThat(this.collector.getOrigins(), contains(
                IDependency.Origin.BASE_DEFINITION,
                IDependency.Origin.TYPE_CODE,
                IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void testVisitStructureDefinitionWithoutOptionalPartsCollectsNothing() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("Minimal");

        this.visitor.visit(structureDefinition, this.collector);

        assertThat(this.collector.getDependencies(), empty());
    }

    @Test
    public void testVisitValueSetCollectsComposeIncludesAndExcludes() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("My-ValueSet");
        valueSet.setCompose(createCompose());

        this.visitor.visit(valueSet, this.collector);

        assertThat(this.collector.getDependencies(), contains(
                "http://terminology.hl7.org/CodeSystem/administration-administrative-gender",
                "http://terminology.hl7.org/ValueSet/administrative-gender",
                "http://terminology.hl7.org/CodeSystem/v3-ActCode",
                "http://terminology.hl7.org/ValueSet/v3-ActCode"));
        assertThat(this.collector.getOrigins(), contains(
                IDependency.Origin.COMPOSE_CODE_SYSTEM,
                IDependency.Origin.COMPOSE_VALUE_SET,
                IDependency.Origin.COMPOSE_CODE_SYSTEM,
                IDependency.Origin.COMPOSE_VALUE_SET));
    }

    @Test
    public void testVisitValueSetWithoutComposeCollectsNothing() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("NoCompose");

        this.visitor.visit(valueSet, this.collector);

        assertThat(this.collector.getDependencies(), empty());
    }

    @Test
    public void testVisitCodeSystemCollectsSupplements() throws DependencyException {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("My-CodeSystem");
        codeSystem.setSupplements("http://terminology.hl7.org/CodeSystem/v3-ActCode");

        this.visitor.visit(codeSystem, this.collector);

        assertThat(this.collector.getDependencies(),
                contains("http://terminology.hl7.org/CodeSystem/v3-ActCode"));
        assertThat(this.collector.getOrigins(),
                contains(IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS));
    }

    @Test
    public void testVisitCodeSystemWithoutSupplementsCollectsNothing() throws DependencyException {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("Standalone");

        this.visitor.visit(codeSystem, this.collector);

        assertThat(this.collector.getDependencies(), empty());
    }

    @Test
    public void testVisitUnknownResourceTypeCollectsNothing() throws DependencyException {
        final Patient patient = new Patient();
        patient.setId("Patient/example");

        this.visitor.visit(patient, this.collector);

        assertThat(this.collector.getDependencies(), empty());
    }

    @Test
    public void testVisitNullResourceThrowsNullPointerException() {
        try {
            this.visitor.visit(null, this.collector);
            fail("Expected a NullPointerException for a null resource");
        } catch (final NullPointerException e) {
            // expected: a pattern matching switch rejects null selectors
        } catch (final DependencyException e) {
            fail("Unexpected DependencyException: " + e.getMessage());
        }
        assertThat(this.collector.getDependencies(), empty());
    }

    // ------------------------------------------------------------------------------------------
    // visitElementDefinitionBase(ElementDefinition, IDependencyCollector, String)
    // ------------------------------------------------------------------------------------------

    @Test
    public void testVisitElementDefinitionBaseCollectsBoundValueSet() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.gender");
        elementDefinition.setBinding(
                createBinding(BindingStrength.REQUIRED, "http://hl7.org/fhir/ValueSet/administrative-gender"));

        this.visitor.visitElementDefinitionBase(elementDefinition, this.collector, LOCATION);

        assertThat(this.collector.getDependencies(),
                contains("http://hl7.org/fhir/ValueSet/administrative-gender"));
        assertThat(this.collector.getOrigins(), contains(IDependency.Origin.BINDING_VALUE_SET));
    }

    @Test
    public void testVisitElementDefinitionBaseIgnoresUnsetStrength() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.deceasedBoolean");
        elementDefinition.setBinding(createBinding(null, "http://hl7.org/fhir/ValueSet/whatever"));

        this.visitor.visitElementDefinitionBase(elementDefinition, this.collector, LOCATION);

        assertThat(this.collector.getDependencies(), empty());
    }

    @Test
    public void testVisitElementDefinitionBaseIgnoresExampleStrength() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name");
        elementDefinition.setBinding(
                createBinding(BindingStrength.EXAMPLE, "http://hl7.org/fhir/ValueSet/administrative-gender"));

        this.visitor.visitElementDefinitionBase(elementDefinition, this.collector, LOCATION);

        assertThat(this.collector.getDependencies(), empty());
    }

    @Test
    public void testVisitElementDefinitionBaseIgnoresBindingWithoutValueSet() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.status");
        elementDefinition.setBinding(createBinding(BindingStrength.REQUIRED, null));

        this.visitor.visitElementDefinitionBase(elementDefinition, this.collector, LOCATION);

        assertThat(this.collector.getDependencies(), empty());
    }

    // ------------------------------------------------------------------------------------------
    // visitElementDefinitionType(ElementDefinition, IDependencyCollector, String)
    // ------------------------------------------------------------------------------------------

    @Test
    public void testVisitElementDefinitionTypeCollectsCodeProfileAndTargetProfile() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.generalPractitioner");
        final ElementDefinition.TypeRefComponent typeRef = elementDefinition.getTypeFirstRep();
        typeRef.setCode("Reference");
        typeRef.addProfile("http://example.org/StructureDefinition/Patient-de");
        typeRef.addTargetProfile("Patient");
        typeRef.addTargetProfile("RelatedPerson");

        this.visitor.visitElementDefinitionType(elementDefinition, this.collector, LOCATION);

        assertThat(this.collector.getDependencies(), contains(
                "http://hl7.org/fhir/StructureDefinition/Reference",
                "http://example.org/StructureDefinition/Patient-de",
                "http://hl7.org/fhir/StructureDefinition/Patient",
                "http://hl7.org/fhir/StructureDefinition/RelatedPerson"));
        assertThat(this.collector.getOrigins(), contains(
                IDependency.Origin.TYPE_CODE,
                IDependency.Origin.TYPE_PROFILE,
                IDependency.Origin.TYPE_TARGET_PROFILE,
                IDependency.Origin.TYPE_TARGET_PROFILE));
    }

    @Test
    public void testVisitElementDefinitionTypeIgnoresPrimitiveTypes() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.active");
        elementDefinition.getTypeFirstRep().setCode("boolean");

        this.visitor.visitElementDefinitionType(elementDefinition, this.collector, LOCATION);

        assertThat(this.collector.getDependencies(), empty());
    }

    @Test
    public void testVisitElementDefinitionTypeIgnoresFhirPathTypes() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.expr");
        elementDefinition.getTypeFirstRep().setCode("http://hl7.org/fhirpath/System.String");

        this.visitor.visitElementDefinitionType(elementDefinition, this.collector, LOCATION);

        assertThat(this.collector.getDependencies(), empty());
    }

    @Test
    public void testVisitElementDefinitionTypeKeepsAlreadyAbsoluteReferences() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.custom");
        elementDefinition.getTypeFirstRep().setCode("http://example.org/StructureDefinition/Custom");

        this.visitor.visitElementDefinitionType(elementDefinition, this.collector, LOCATION);

        assertThat(this.collector.getDependencies(),
                contains("http://example.org/StructureDefinition/Custom"));
        assertThat(this.collector.getOrigins(), contains(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void testVisitElementDefinitionTypeWithoutTypeCodeStillCollectsProfiles() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.extension");
        elementDefinition.getTypeFirstRep().addProfile("http://example.org/StructureDefinition/MyExtension");

        this.visitor.visitElementDefinitionType(elementDefinition, this.collector, LOCATION);

        assertThat(this.collector.getDependencies(),
                contains("http://example.org/StructureDefinition/MyExtension"));
        assertThat(this.collector.getOrigins(), contains(IDependency.Origin.TYPE_PROFILE));
    }

    @Test
    public void testVisitElementDefinitionTypeWithoutTypeCollectsNothing() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.text");

        this.visitor.visitElementDefinitionType(elementDefinition, this.collector, LOCATION);

        assertThat(this.collector.getDependencies(), empty());
    }

    @Test
    public void testVisitElementDefinitionTypeWithInvalidUriThrowsDependencyException() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.broken");
        elementDefinition.getTypeFirstRep().setCode("Broken Profile");

        try {
            this.visitor.visitElementDefinitionType(elementDefinition, this.collector, LOCATION);
            fail("Expected a DependencyException for an invalid type URI");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), containsString("Broken Profile"));
            assertThat(e.getCause(), instanceOf(URISyntaxException.class));
        }
        assertThat(this.collector.getDependencies(), empty());
    }

    // ------------------------------------------------------------------------------------------
    // visitValueSetCompose(ValueSet, IDependencyCollector)
    // ------------------------------------------------------------------------------------------

    @Test
    public void testVisitValueSetComposeCollectsIncludeAndExclude() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.setCompose(createCompose());

        this.visitor.visitValueSetCompose(valueSet, this.collector);

        assertThat(this.collector.getDependencies(), contains(
                "http://terminology.hl7.org/CodeSystem/administration-administrative-gender",
                "http://terminology.hl7.org/ValueSet/administrative-gender",
                "http://terminology.hl7.org/CodeSystem/v3-ActCode",
                "http://terminology.hl7.org/ValueSet/v3-ActCode"));
        assertThat(this.collector.getOrigins(), contains(
                IDependency.Origin.COMPOSE_CODE_SYSTEM,
                IDependency.Origin.COMPOSE_VALUE_SET,
                IDependency.Origin.COMPOSE_CODE_SYSTEM,
                IDependency.Origin.COMPOSE_VALUE_SET));
    }

    @Test
    public void testVisitValueSetComposeWithoutComponentsCollectsNothing() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.setCompose(new ValueSet.ValueSetComposeComponent());

        this.visitor.visitValueSetCompose(valueSet, this.collector);

        assertThat(this.collector.getDependencies(), empty());
    }

    @Test
    public void testVisitValueSetComposeIgnoresComponentsWithoutSystemOrValueSet() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        final ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        compose.addInclude(new ValueSet.ConceptSetComponent());
        valueSet.setCompose(compose);

        this.visitor.visitValueSetCompose(valueSet, this.collector);

        assertThat(this.collector.getDependencies(), empty());
    }

    // ------------------------------------------------------------------------------------------
    // Fixtures / helpers
    // ------------------------------------------------------------------------------------------

    private static ElementDefinition createElementDefinitionWithType(final String id, final String typeCode) {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(id);
        elementDefinition.getTypeFirstRep().setCode(typeCode);
        return elementDefinition;
    }

    private static ElementDefinition.Binding createBinding(final BindingStrength strength, final String valueSet) {
        final ElementDefinition.Binding binding = new ElementDefinition.Binding();
        if (strength != null) {
            binding.setStrength(strength);
        }
        if (valueSet != null) {
            binding.setValueSet(valueSet);
        }
        return binding;
    }

    private static ValueSet.ValueSetComposeComponent createCompose() {
        final ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();

        final ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem("http://terminology.hl7.org/CodeSystem/administration-administrative-gender");
        include.addValueSet("http://terminology.hl7.org/ValueSet/administrative-gender");
        compose.addInclude(include);

        final ValueSet.ConceptSetComponent exclude = new ValueSet.ConceptSetComponent();
        exclude.setSystem("http://terminology.hl7.org/CodeSystem/v3-ActCode");
        exclude.addValueSet("http://terminology.hl7.org/ValueSet/v3-ActCode");
        compose.addExclude(exclude);

        return compose;
    }

    /**
     * Hand written {@link IDependencyCollector} that simply records everything the visitor collects.
     */
    private static final class RecordingDependencyCollector implements IDependencyCollector {

        private final List<String> dependencies = new ArrayList<>();

        private final List<IDependency.Origin> origins = new ArrayList<>();

        @Override
        public void collect(final String dependency, final IDependency.Origin origin) {
            this.dependencies.add(dependency);
            this.origins.add(origin);
        }

        @Override
        public void collect(final String dependency, final IDependency.Origin origin, final String fallback) {
            collect(dependency, origin);
        }

        private List<String> getDependencies() {
            return this.dependencies;
        }

        private List<IDependency.Origin> getOrigins() {
            return this.origins;
        }
    }
}
