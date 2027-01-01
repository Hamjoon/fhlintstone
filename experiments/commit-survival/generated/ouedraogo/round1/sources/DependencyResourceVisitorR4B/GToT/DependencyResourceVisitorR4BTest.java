package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4B;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import java.util.ArrayList;
import java.util.List;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.Enumerations.BindingStrength;
import org.hl7.fhir.r4b.model.Patient;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit 4 test suite for {@link DependencyResourceVisitorR4B}.
 *
 * <p>The class under test is package private, therefore this test lives in the very same package.
 * All private methods ({@code visitStructureDefinition}, {@code visitElementDefinition},
 * {@code visitElementDefinitionType}, {@code visitValueSet}, {@code visitValueSetComponents},
 * {@code visitCodeSystem}, {@code makeAbsoluteTypeReference}) are exercised through the single
 * public entry point {@link IDependencyResourceVisitor#visit(IBaseResource, IDependencyCollector)}.
 *
 * <p>No library interface is mocked or subclassed by Mockito: a small hand written, in memory
 * implementation of {@link IDependencyCollector} records everything the visitor collects.
 */
public class DependencyResourceVisitorR4BTest {

    /** Prefix the visitor prepends to relative type references. */
    private static final String STRUCTURE_DEFINITION_BASE_URL = "http://hl7.org/fhir/StructureDefinition/";

    private IDependencyResourceVisitor visitor;
    private RecordingDependencyCollector collector;

    @Before
    public void setUp() {
        visitor = new DependencyResourceVisitorR4B();
        collector = new RecordingDependencyCollector();
    }

    // -------------------------------------------------------------------------------------------
    // Helper: invoke the public API
    // -------------------------------------------------------------------------------------------

    private void visit(final IBaseResource resource) throws DependencyException {
        visitor.visit(resource, collector);
    }

    // -------------------------------------------------------------------------------------------
    // Helper: build real model objects (no mocks)
    // -------------------------------------------------------------------------------------------

    private static ElementDefinition newElementDefinition(final String id) {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(id);
        return elementDefinition;
    }

    private static ElementDefinition newElementDefinitionWithTypeCode(final String id, final String typeCode) {
        final ElementDefinition elementDefinition = newElementDefinition(id);
        final ElementDefinition.TypeComponent type = elementDefinition.addType();
        type.setCode(typeCode);
        return elementDefinition;
    }

    private static StructureDefinition newStructureDefinitionWithDifferential(final ElementDefinition... elements) {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("Test-Structure");
        final StructureDefinition.ElementDefinitionSdDifferentialComponent differential =
                new StructureDefinition.ElementDefinitionSdDifferentialComponent();
        for (final ElementDefinition element : elements) {
            differential.addElement(element);
        }
        structureDefinition.setDifferential(differential);
        return structureDefinition;
    }

    private static ValueSet newValueSetWithCompose() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("Test-ValueSet");
        valueSet.setCompose(new ValueSet.ValueSetComposeComponent());
        return valueSet;
    }

    // -------------------------------------------------------------------------------------------
    // 1. Constructor
    // -------------------------------------------------------------------------------------------

    @Test
    public void constructorCreatesVisitorInstance() {
        assertNotNull("A freshly created visitor must not be null", new DependencyResourceVisitorR4B());
    }

    // -------------------------------------------------------------------------------------------
    // 2. visit() - resource type dispatching (typical use cases)
    // -------------------------------------------------------------------------------------------

    @Test
    public void visitStructureDefinitionCollectsBaseDefinition() throws Exception {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("My-Patient");
        structureDefinition.setBaseDefinition("Patient");

        visit(structureDefinition);

        assertThat(collector.dependencies(),
                Matchers.contains(STRUCTURE_DEFINITION_BASE_URL + "Patient"));
        assertThat(collector.origins(), Matchers.contains(IDependency.Origin.BASE_DEFINITION));
    }

    @Test
    public void visitValueSetComposeIncludeCollectsCodeSystem() throws Exception {
        final ValueSet valueSet = newValueSetWithCompose();
        final ValueSet.ConceptSetComponent include = valueSet.getCompose().addInclude();
        include.setSystem("http://terminology.hl7.org/CodeSystem/v2-0001");

        visit(valueSet);

        assertThat(collector.dependencies(),
                Matchers.contains("http://terminology.hl7.org/CodeSystem/v2-0001"));
        assertThat(collector.origins(), Matchers.contains(IDependency.Origin.COMPOSE_CODE_SYSTEM));
    }

    @Test
    public void visitCodeSystemCollectsSupplements() throws Exception {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("my-codes");
        codeSystem.setSupplements("http://hl7.org/fhir/CodeSystem/user-types");

        visit(codeSystem);

        assertThat(collector.dependencies(),
                Matchers.contains("http://hl7.org/fhir/CodeSystem/user-types"));
        assertThat(collector.origins(), Matchers.contains(IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS));
    }

    @Test
    public void visitIgnoresUnsupportedResourceTypes() throws Exception {
        // A Patient is neither StructureDefinition, ValueSet nor CodeSystem -> default branch.
        visit(new Patient());

        assertTrue("Unsupported resource types must not produce any dependency",
                collector.dependencies().isEmpty());
        assertTrue("Unsupported resource types must not produce any origin",
                collector.origins().isEmpty());
    }

    // -------------------------------------------------------------------------------------------
    // 3. visit() - StructureDefinition / ElementDefinition details
    // -------------------------------------------------------------------------------------------

    @Test
    public void visitEmptyStructureDefinitionCollectsNothing() throws Exception {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("Empty-Structure");

        visit(structureDefinition);

        assertTrue("An empty StructureDefinition has no dependencies",
                collector.dependencies().isEmpty());
    }

    @Test
    public void visitStructureDefinitionCollectsBaseDefinitionBeforeElementDependencies() throws Exception {
        final StructureDefinition structureDefinition =
                newStructureDefinitionWithDifferential(newElementDefinitionWithTypeCode("value", "Reference"));
        structureDefinition.setBaseDefinition("Observation");

        visit(structureDefinition);

        assertThat(collector.dependencies(), Matchers.<String>contains(
                STRUCTURE_DEFINITION_BASE_URL + "Observation",
                STRUCTURE_DEFINITION_BASE_URL + "Reference"));
        assertThat(collector.origins(), Matchers.<IDependency.Origin>contains(
                IDependency.Origin.BASE_DEFINITION,
                IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void visitStructureDefinitionCollectsDifferentialAndSnapshotTypeReferences() throws Exception {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("My-Observation");

        final StructureDefinition.ElementDefinitionSdDifferentialComponent differential =
                new StructureDefinition.ElementDefinitionSdDifferentialComponent();
        final ElementDefinition differentialElement = newElementDefinitionWithTypeCode("value", "Reference");
        final ElementDefinition.TypeRefComponent differentialTargetProfile =
                differentialElement.addType().addTargetProfile();
        differentialTargetProfile.setValue("http://hl7.org/fhir/StructureDefinition/Patient");
        differential.addElement(differentialElement);
        structureDefinition.setDifferential(differential);

        final StructureDefinition.ElementDefinitionSdSnapshotComponent snapshot =
                new StructureDefinition.ElementDefinitionSdSnapshotComponent();
        // Primitives are ignored -> the snapshot must not add anything.
        snapshot.addElement(newElementDefinitionWithTypeCode("value", "string"));
        structureDefinition.setSnapshot(snapshot);

        visit(structureDefinition);

        assertThat(collector.dependencies(), Matchers.<String>contains(
                STRUCTURE_DEFINITION_BASE_URL + "Reference",
                STRUCTURE_DEFINITION_BASE_URL + "Patient"));
        assertThat(collector.origins(), Matchers.<IDependency.Origin>contains(
                IDependency.Origin.TYPE_CODE,
                IDependency.Origin.TYPE_TARGET_PROFILE));
    }

    @Test
    public void visitIgnoresPrimitiveAndFhirPathTypes() throws Exception {
        final StructureDefinition structureDefinition = newStructureDefinitionWithDifferential(
                newElementDefinitionWithTypeCode("a", "string"),
                newElementDefinitionWithTypeCode("b", "boolean"),
                newElementDefinitionWithTypeCode("c", "integer"),
                newElementDefinitionWithTypeCode("d", "http://hl7.org/fhirpath/System.String"),
                newElementDefinitionWithTypeCode("e", "http://hl7.org/fhirpath/System.Integer"));

        visit(structureDefinition);

        assertTrue("Primitive and FHIRPath types must be filtered by the ignored types supplier",
                collector.dependencies().isEmpty());
    }

    @Test
    public void visitKeepsAbsoluteTypeReferenceUnchanged() throws Exception {
        final StructureDefinition structureDefinition = newStructureDefinitionWithDifferential(
                newElementDefinitionWithTypeCode("value", "http://example.org/StructureDefinition/MyType"));

        visit(structureDefinition);

        assertThat(collector.dependencies(),
                Matchers.contains("http://example.org/StructureDefinition/MyType"));
        assertThat(collector.origins(), Matchers.contains(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void visitCollectsTypeProfileAndTargetProfile() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("subject");
        final ElementDefinition.TypeComponent type = elementDefinition.addType();
        type.setCode("Reference");
        final ElementDefinition.TypeRefComponent profile = type.addProfile();
        profile.setValue("MyProfile"); // relative -> absolutized
        final ElementDefinition.TypeRefComponent targetProfile = type.addTargetProfile();
        targetProfile.setValue("http://example.org/StructureDefinition/Target");

        final StructureDefinition structureDefinition =
                newStructureDefinitionWithDifferential(elementDefinition);

        visit(structureDefinition);

        assertThat(collector.dependencies(), Matchers.<String>contains(
                STRUCTURE_DEFINITION_BASE_URL + "Reference",
                STRUCTURE_DEFINITION_BASE_URL + "MyProfile",
                "http://example.org/StructureDefinition/Target"));
        assertThat(collector.origins(), Matchers.<IDependency.Origin>contains(
                IDependency.Origin.TYPE_CODE,
                IDependency.Origin.TYPE_PROFILE,
                IDependency.Origin.TYPE_TARGET_PROFILE));
    }

    @Test
    public void visitElementDefinitionWithoutTypeCodeOnlyCollectsProfiles() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("value");
        final ElementDefinition.TypeComponent type = elementDefinition.addType();
        // deliberately no type.code -> only a warning
        final ElementDefinition.TypeRefComponent profile = type.addProfile();
        profile.setValue("http://example.org/StructureDefinition/OnlyProfile");

        final StructureDefinition structureDefinition =
                newStructureDefinitionWithDifferential(elementDefinition);

        visit(structureDefinition);

        assertThat(collector.dependencies(),
                Matchers.contains("http://example.org/StructureDefinition/OnlyProfile"));
        assertThat(collector.origins(), Matchers.contains(IDependency.Origin.TYPE_PROFILE));
    }

    // -------------------------------------------------------------------------------------------
    // 4. visit() - bindings
    // -------------------------------------------------------------------------------------------

    @Test
    public void visitBindingWithRequiredStrengthCollectsValueSet() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("status");
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setStrength(BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/ValueSet/AdministrativeGender");
        elementDefinition.setBinding(binding);

        visit(newStructureDefinitionWithDifferential(elementDefinition));

        assertThat(collector.dependencies(),
                Matchers.contains("http://example.org/ValueSet/AdministrativeGender"));
        assertThat(collector.origins(), Matchers.contains(IDependency.Origin.BINDING_VALUE_SET));
    }

    @Test
    public void visitBindingWithoutStrengthIsIgnored() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("status");
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        // no strength -> treated as BindingStrength.NULL
        binding.setValueSet("http://example.org/ValueSet/Ignored");
        elementDefinition.setBinding(binding);

        visit(newStructureDefinitionWithDifferential(elementDefinition));

        assertTrue("A binding without strength must be ignored", collector.dependencies().isEmpty());
    }

    @Test
    public void visitBindingWithExampleStrengthIsIgnored() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("status");
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setStrength(BindingStrength.EXAMPLE);
        binding.setValueSet("http://example.org/ValueSet/ExampleOnly");
        elementDefinition.setBinding(binding);

        visit(newStructureDefinitionWithDifferential(elementDefinition));

        assertTrue("Example bindings must not create dependencies", collector.dependencies().isEmpty());
    }

    @Test
    public void visitBindingWithoutValueSetIsIgnored() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("status");
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setStrength(BindingStrength.REQUIRED);
        // no value set -> incomplete graph, warning only
        elementDefinition.setBinding(binding);

        visit(newStructureDefinitionWithDifferential(elementDefinition));

        assertTrue("A binding without value set must not create dependencies",
                collector.dependencies().isEmpty());
    }

    // -------------------------------------------------------------------------------------------
    // 5. Error scenarios: invalid URIs are wrapped into DependencyException
    // -------------------------------------------------------------------------------------------

    @Test
    public void visitThrowsDependencyExceptionForMalformedTypeCode() throws Exception {
        final StructureDefinition structureDefinition = newStructureDefinitionWithDifferential(
                newElementDefinitionWithTypeCode("value", "http://hl7.org/fhir/StructureDefinition/Bad Reference"));

        try {
            visit(structureDefinition);
            fail("Expected a DependencyException for a malformed type.code");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), Matchers.startsWith("Invalid URI"));
            assertThat(e.getMessage(), Matchers.containsString("type.code"));
            assertNotNull("The URISyntaxException must be kept as cause", e.getCause());
        }
    }

    @Test
    public void visitThrowsDependencyExceptionForMalformedProfile() throws Exception {
        final ElementDefinition elementDefinition = newElementDefinition("subject");
        final ElementDefinition.TypeComponent type = elementDefinition.addType();
        type.setCode("Reference");
        final ElementDefinition.TypeRefComponent profile = type.addProfile();
        profile.setValue("Bad Profile"); // illegal character -> URISyntaxException

        final StructureDefinition structureDefinition =
                newStructureDefinitionWithDifferential(elementDefinition);

        try {
            visit(structureDefinition);
            fail("Expected a DependencyException for a malformed type.profile");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), Matchers.startsWith("Invalid URI"));
            assertThat(e.getMessage(), Matchers.containsString("type.profile"));
            assertNotNull("The URISyntaxException must be kept as cause", e.getCause());
        }
    }

    // -------------------------------------------------------------------------------------------
    // 6. visit() - ValueSet edge cases
    // -------------------------------------------------------------------------------------------

    @Test
    public void visitValueSetComposeExcludeCollectsCodeSystem() throws Exception {
        final ValueSet valueSet = newValueSetWithCompose();
        final ValueSet.ConceptSetComponent exclude = valueSet.getCompose().addExclude();
        exclude.setSystem("http://example.org/CodeSystem/Excluded");

        visit(valueSet);

        assertThat(collector.dependencies(), Matchers.contains("http://example.org/CodeSystem/Excluded"));
        assertThat(collector.origins(), Matchers.contains(IDependency.Origin.COMPOSE_CODE_SYSTEM));
    }

    @Test
    public void visitValueSetWithoutComposeCollectsNothing() throws Exception {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("No-Compose");

        visit(valueSet);

        assertTrue("A ValueSet without compose has no dependencies", collector.dependencies().isEmpty());
    }

    @Test
    public void visitValueSetComposeWithoutIncludeOrExcludeCollectsNothing() throws Exception {
        visit(newValueSetWithCompose());

        assertTrue("An empty compose section has no dependencies", collector.dependencies().isEmpty());
    }

    // -------------------------------------------------------------------------------------------
    // 7. visit() - CodeSystem edge cases
    // -------------------------------------------------------------------------------------------

    @Test
    public void visitCodeSystemWithoutSupplementsCollectsNothing() throws Exception {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("Standalone-Codes");

        visit(codeSystem);

        assertTrue("A CodeSystem without supplements has no dependencies",
                collector.dependencies().isEmpty());
    }

    // -------------------------------------------------------------------------------------------
    // 8. Repeatability / memoization of the ignored types supplier
    // -------------------------------------------------------------------------------------------

    @Test
    public void visitIsRepeatableAndMemoizesIgnoredTypes() throws Exception {
        final StructureDefinition structureDefinition = newStructureDefinitionWithDifferential(
                newElementDefinitionWithTypeCode("value", "Reference"),
                newElementDefinitionWithTypeCode("unit", "string"));

        visit(structureDefinition);
        final List<String> firstRun = new ArrayList<>(collector.dependencies());
        assertEquals(Matchers.<String>contains(STRUCTURE_DEFINITION_BASE_URL + "Reference"), firstRun);

        collector.reset();
        visit(structureDefinition);

        assertEquals("Repeated visits must deliver identical results", firstRun, collector.dependencies());
    }

    // -------------------------------------------------------------------------------------------
    // Test double: plain in-memory implementation of the library interface (no Mockito mocking)
    // -------------------------------------------------------------------------------------------

    private static class RecordingDependencyCollector implements IDependencyCollector {

        private final List<String> dependencies = new ArrayList<>();
        private final List<IDependency.Origin> origins = new ArrayList<>();

        @Override
        public void collect(final String dependency, final IDependency.Origin origin) throws DependencyException {
            this.dependencies.add(dependency);
            this.origins.add(origin);
        }

        @Override
        public void collect(final String dependency, final IDependency.Origin origin, final String fallback)
                throws DependencyException {
            this.dependencies.add(dependency);
            this.origins.add(origin);
        }

        List<String> dependencies() {
            return this.dependencies;
        }

        List<IDependency.Origin> origins() {
            return this.origins;
        }

        void reset() {
            this.dependencies.clear();
            this.origins.clear();
        }
    }
}
