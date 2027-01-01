package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import java.util.ArrayList;
import java.util.List;
import org.hamcrest.Matchers;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.Enumerations.BindingStrength;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * JUnit 4 tests for {@link DependencyResourceVisitorR5}.
 *
 * <p>All private visitation steps ({@code visitStructureDefinition},
 * {@code visitElementDefinition}, {@code visitElementDefinitionType},
 * {@code visitValueSet}, {@code visitValueSetComponents}, {@code visitCodeSystem} and
 * {@code makeAbsoluteTypeReference}) are driven through the single public entry point
 * {@link IDependencyResourceVisitor#visit}. Dependencies are captured by a hand written
 * {@link RecordingCollector}; no library interface is mocked.</p>
 */
public class DependencyResourceVisitorR5Test {

    private static final String STRUCTURE_DEFINITION_BASE = "http://hl7.org/fhir/StructureDefinition/";

    // ---------------------------------------------------------------- fixtures

    /** Records every collected dependency together with its {@link IDependency.Origin}. */
    private static final class RecordingCollector implements IDependencyCollector {

        private final List<String> dependencies = new ArrayList<>();
        private final List<IDependency.Origin> origins = new ArrayList<>();

        @Override
        public void collect(final String dependency, final IDependency.Origin origin) {
            dependencies.add(dependency);
            origins.add(origin);
        }

        @Override
        public void collect(final String dependency, final IDependency.Origin origin, final String fallback) {
            collect(dependency, origin);
        }

        private long countOf(final IDependency.Origin origin) {
            long count = 0;
            for (final IDependency.Origin recorded : origins) {
                if (origin.equals(recorded)) {
                    count++;
                }
            }
            return count;
        }
    }

    private static StructureDefinition newStructureDefinition(final String id) {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId(id);
        return structureDefinition;
    }

    private static ElementDefinition newElementDefinition(final String id, final String typeCode) {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(id);
        elementDefinition.getTypeFirstRep().setCode(typeCode);
        return elementDefinition;
    }

    // ------------------------------------------------------------- visit()

    /** visit(): a resource type that is not handled falls into the default branch. */
    @Test
    public void visitUnknownResourceTypeCollectsNothing() throws Exception {
        final RecordingCollector collector = new RecordingCollector();

        new DependencyResourceVisitorR5().visit(new Patient(), collector);

        assertTrue("No dependency may be collected for unknown resource types",
                collector.dependencies.isEmpty());
        assertTrue("No origin may be recorded for unknown resource types",
                collector.origins.isEmpty());
    }

    /** visit(): one visitor instance may be reused; the memoized ignore list stays intact. */
    @Test
    public void visitReusesSameVisitorInstanceForSeveralResources() throws Exception {
        final DependencyResourceVisitorR5 visitor = new DependencyResourceVisitorR5();
        final RecordingCollector collector = new RecordingCollector();

        final StructureDefinition structureDefinition = newStructureDefinition("Reusable");
        structureDefinition.setBaseDefinition(STRUCTURE_DEFINITION_BASE + "DomainResource");
        visitor.visit(structureDefinition, collector);

        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("Reusable-CS");
        codeSystem.setSupplements("http://example.org/CodeSystem/base");
        visitor.visit(codeSystem, collector);

        assertThat(collector.dependencies, Matchers.contains(
                STRUCTURE_DEFINITION_BASE + "DomainResource",
                "http://example.org/CodeSystem/base"));
        assertThat(collector.origins, Matchers.contains(
                IDependency.Origin.BASE_DEFINITION,
                IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS));
    }

    // ------------------------------------------- visitStructureDefinition()

    /** visitStructureDefinition(): baseDefinition is collected with origin BASE_DEFINITION. */
    @Test
    public void visitStructureDefinitionCollectsBaseDefinition() throws Exception {
        final StructureDefinition structureDefinition = newStructureDefinition("My-Derived");
        structureDefinition.setBaseDefinition(STRUCTURE_DEFINITION_BASE + "DomainResource");

        final RecordingCollector collector = new RecordingCollector();
        new DependencyResourceVisitorR5().visit(structureDefinition, collector);

        assertThat(collector.dependencies,
                Matchers.contains(STRUCTURE_DEFINITION_BASE + "DomainResource"));
        assertThat(collector.origins, Matchers.contains(IDependency.Origin.BASE_DEFINITION));
    }

    /** visitStructureDefinition(): a bare StructureDefinition yields no dependencies. */
    @Test
    public void visitEmptyStructureDefinitionCollectsNothing() throws Exception {
        final RecordingCollector collector = new RecordingCollector();

        new DependencyResourceVisitorR5().visit(newStructureDefinition("Bare"), collector);

        assertTrue(collector.dependencies.isEmpty());
        assertTrue(collector.origins.isEmpty());
    }

    /**
     * visitStructureDefinition(): differential and snapshot are both traversed, therefore the same
     * type reference is collected twice while ignored primitive types stay invisible.
     */
    @Test
    public void visitStructureDefinitionWalksDifferentialAndSnapshot() throws Exception {
        final StructureDefinition structureDefinition = newStructureDefinition("My-Observation");
        structureDefinition.getDifferential().addElement(newElementDefinition("My-Observation.subject", "Patient"));
        structureDefinition.getDifferential().addElement(newElementDefinition("My-Observation.value", "string"));
        structureDefinition.getSnapshot().addElement(newElementDefinition("My-Observation.subject", "Observation"));

        final RecordingCollector collector = new RecordingCollector();
        new DependencyResourceVisitorR5().visit(structureDefinition, collector);

        assertThat(collector.dependencies, Matchers.contains(
                STRUCTURE_DEFINITION_BASE + "Patient",
                STRUCTURE_DEFINITION_BASE + "Observation"));
        assertThat(collector.origins, Matchers.contains(
                IDependency.Origin.TYPE_CODE,
                IDependency.Origin.TYPE_CODE));
        assertThat(collector.countOf(IDependency.Origin.TYPE_CODE), Matchers.is(2L));
    }

    // ------------------------------------------- visitElementDefinition(Type)

    /** visitElementDefinitionType(): a relative type code is resolved against the FHIR base URL. */
    @Test
    public void visitElementDefinitionMakesRelativeTypeCodeAbsolute() throws Exception {
        final StructureDefinition structureDefinition = newStructureDefinition("Relative");
        structureDefinition.getDifferential()
                .addElement(newElementDefinition("Relative.subject", "Patient"));

        final RecordingCollector collector = new RecordingCollector();
        new DependencyResourceVisitorR5().visit(structureDefinition, collector);

        assertThat(collector.dependencies,
                Matchers.contains(STRUCTURE_DEFINITION_BASE + "Patient"));
        assertThat(collector.origins, Matchers.contains(IDependency.Origin.TYPE_CODE));
    }

    /** visitElementDefinitionType(): an already absolute type reference is passed through unchanged. */
    @Test
    public void visitElementDefinitionKeepsAbsoluteTypeCode() throws Exception {
        final String absolute = "https://profiles.example.org/StructureDefinition/my-observation";
        final StructureDefinition structureDefinition = newStructureDefinition("Absolute");
        structureDefinition.getDifferential()
                .addElement(newElementDefinition("Absolute.subject", absolute));

        final RecordingCollector collector = new RecordingCollector();
        new DependencyResourceVisitorR5().visit(structureDefinition, collector);

        assertThat(collector.dependencies, Matchers.contains(absolute));
        assertThat(collector.origins, Matchers.contains(IDependency.Origin.TYPE_CODE));
    }

    /** visitElementDefinitionType(): FHIR primitives and FHIRPath types are ignored. */
    @Test
    public void visitElementDefinitionIgnoresPrimitiveAndFhirPathTypes() throws Exception {
        final StructureDefinition structureDefinition = newStructureDefinition("Ignored");
        for (final String primitiveType : List.of("boolean", "integer", "string", "decimal", "uri", "url",
                "canonical", "base64Binary", "instant", "date", "dateTime", "time", "code", "oid", "id",
                "markdown", "unsignedInt", "positiveInt", "uuid")) {
            structureDefinition.getDifferential()
                    .addElement(newElementDefinition("Ignored.e-" + primitiveType, primitiveType));
        }
        structureDefinition.getDifferential()
                .addElement(newElementDefinition("Ignored.path", "http://hl7.org/fhirpath/System.String"));
        structureDefinition.getDifferential()
                .addElement(newElementDefinition("Ignored.pathLong", "http://hl7.org/fhirpath/System.Integer"));

        final RecordingCollector collector = new RecordingCollector();
        new DependencyResourceVisitorR5().visit(structureDefinition, collector);

        assertTrue("Primitive and FHIRPath types must not be collected",
                collector.dependencies.isEmpty());
    }

    /** visitElementDefinition(): type.profile and type.targetProfile are collected with their own origins. */
    @Test
    public void visitElementDefinitionCollectsProfilesAndTargetProfiles() throws Exception {
        final StructureDefinition structureDefinition = newStructureDefinition("Typed");
        final ElementDefinition elementDefinition = newElementDefinition("Typed.subject", "Reference");
        final ElementDefinition.TypeRefComponent typeRef = elementDefinition.getTypeFirstRep();
        typeRef.addProfile().setValue("http://example.org/StructureDefinition/my-patient");
        typeRef.addTargetProfile().setValue("Patient");
        structureDefinition.getDifferential().addElement(elementDefinition);

        final RecordingCollector collector = new RecordingCollector();
        new DependencyResourceVisitorR5().visit(structureDefinition, collector);

        assertThat(collector.dependencies, Matchers.contains(
                STRUCTURE_DEFINITION_BASE + "Reference",
                "http://example.org/StructureDefinition/my-patient",
                STRUCTURE_DEFINITION_BASE + "Patient"));
        assertThat(collector.origins, Matchers.contains(
                IDependency.Origin.TYPE_CODE,
                IDependency.Origin.TYPE_PROFILE,
                IDependency.Origin.TYPE_TARGET_PROFILE));
    }

    /** visitElementDefinition(): a binding with a value set is collected as BINDING_VALUE_SET. */
    @Test
    public void visitElementDefinitionCollectsBindingValueSet() throws Exception {
        final StructureDefinition structureDefinition = newStructureDefinition("Bound");
        final ElementDefinition elementDefinition =
                newElementDefinition("Bound.administrative-gender", "code");
        final ElementDefinition.BindingComponent binding = elementDefinition.addBinding();
        binding.setStrength(BindingStrength.REQUIRED);
        binding.setValueSet("http://terminology.hl7.org/ValueSet/administrative-gender");
        structureDefinition.getDifferential().addElement(elementDefinition);

        final RecordingCollector collector = new RecordingCollector();
        new DependencyResourceVisitorR5().visit(structureDefinition, collector);

        assertThat(collector.dependencies,
                Matchers.contains("http://terminology.hl7.org/ValueSet/administrative-gender"));
        assertThat(collector.origins, Matchers.contains(IDependency.Origin.BINDING_VALUE_SET));
    }

    /** visitElementDefinition(): EXAMPLE bindings and bindings without strength are skipped. */
    @Test
    public void visitElementDefinitionIgnoresExampleAndStrengthlessBindings() throws Exception {
        final StructureDefinition structureDefinition = newStructureDefinition("Unbound");

        final ElementDefinition example = newElementDefinition("Unbound.example", "code");
        final ElementDefinition.BindingComponent exampleBinding = example.addBinding();
        exampleBinding.setStrength(BindingStrength.EXAMPLE);
        exampleBinding.setValueSet("http://example.org/ValueSet/example");
        structureDefinition.getDifferential().addElement(example);

        final ElementDefinition withoutStrength = newElementDefinition("Unbound.no-strength", "code");
        withoutStrength.addBinding().setValueSet("http://example.org/ValueSet/no-strength");
        structureDefinition.getDifferential().addElement(withoutStrength);

        final RecordingCollector collector = new RecordingCollector();
        new DependencyResourceVisitorR5().visit(structureDefinition, collector);

        assertTrue("Neither example nor strength-less bindings may be collected",
                collector.dependencies.isEmpty());
    }

    /** visitElementDefinition(): a required binding without value set only produces a warning. */
    @Test
    public void visitElementDefinitionWithoutBindingValueSetCollectsNothing() throws Exception {
        final StructureDefinition structureDefinition = newStructureDefinition("NoValueSet");
        final ElementDefinition elementDefinition = newElementDefinition("NoValueSet.status", "code");
        elementDefinition.addBinding().setStrength(BindingStrength.REQUIRED);
        structureDefinition.getDifferential().addElement(elementDefinition);

        final RecordingCollector collector = new RecordingCollector();
        new DependencyResourceVisitorR5().visit(structureDefinition, collector);

        assertTrue(collector.dependencies.isEmpty());
    }

    /** Error scenario: a type reference that is not a valid URI is reported as DependencyException. */
    @Test
    public void visitElementDefinitionWithMalformedTypeReferenceThrowsDependencyException() {
        final StructureDefinition structureDefinition = newStructureDefinition("Broken");
        structureDefinition.getDifferential()
                .addElement(newElementDefinition("Broken.subject", "not a valid uri"));

        final RecordingCollector collector = new RecordingCollector();
        try {
            new DependencyResourceVisitorR5().visit(structureDefinition, collector);
            fail("Expected a DependencyException for the malformed type reference");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), Matchers.containsString("not a valid uri"));
            assertThat(e.getMessage(), Matchers.containsString("StructureDefinition[Broken].differential"));
            assertThat(e.getMessage(), Matchers.containsString("Broken.subject"));
            assertThat(e.getMessage(), Matchers.containsString("type.code"));
            assertNotNull("The URISyntaxException must be kept as cause", e.getCause());
            assertTrue("No dependency may be collected before the failure", collector.dependencies.isEmpty());
        }
    }

    // -------------------------------------------------- visitValueSet(+Components)

    /** visitValueSetComponents(): compose.include and compose.exclude are both traversed. */
    @Test
    public void visitValueSetCollectsComposeIncludesAndExcludes() throws Exception {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("Test-ValueSet");
        final ValueSet.ValueSetComposeComponent compose = valueSet.getCompose();
        compose.addInclude().setSystem("http://snomed.info/sct");
        compose.addInclude().addValueSet().setValue("http://example.org/ValueSet/included");
        compose.addExclude().addValueSet().setValue("http://example.org/ValueSet/excluded");

        final RecordingCollector collector = new RecordingCollector();
        new DependencyResourceVisitorR5().visit(valueSet, collector);

        assertThat(collector.dependencies, Matchers.contains(
                "http://snomed.info/sct",
                "http://example.org/ValueSet/included",
                "http://example.org/ValueSet/excluded"));
        assertThat(collector.origins, Matchers.contains(
                IDependency.Origin.COMPOSE_CODE_SYSTEM,
                IDependency.Origin.COMPOSE_VALUE_SET,
                IDependency.Origin.COMPOSE_VALUE_SET));
    }

    /** visitValueSetComponents(): a component without system and valueSet contributes nothing. */
    @Test
    public void visitValueSetWithEmptyComponentCollectsNothing() throws Exception {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("Empty-Component");
        valueSet.getCompose().addInclude();

        final RecordingCollector collector = new RecordingCollector();
        new DependencyResourceVisitorR5().visit(valueSet, collector);

        assertTrue(collector.dependencies.isEmpty());
    }

    /** visitValueSet(): a ValueSet without compose yields no dependencies. */
    @Test
    public void visitValueSetWithoutComposeCollectsNothing() throws Exception {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("No-Compose");
        valueSet.setName("NoCompose");
        valueSet.setStatus(org.hl7.fhir.r5.model.Enumerations.PublicationStatus.ACTIVE);

        final RecordingCollector collector = new RecordingCollector();
        new DependencyResourceVisitorR5().visit(valueSet, collector);

        assertTrue(collector.dependencies.isEmpty());
    }

    // ------------------------------------------------------ visitCodeSystem()

    /** visitCodeSystem(): supplements is collected with origin CODE_SYSTEM_SUPPLEMENTS. */
    @Test
    public void visitCodeSystemCollectsSupplements() throws Exception {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("Test-CodeSystem");
        codeSystem.setSupplements("http://example.org/CodeSystem/base");

        final RecordingCollector collector = new RecordingCollector();
        new DependencyResourceVisitorR5().visit(codeSystem, collector);

        assertThat(collector.dependencies, Matchers.contains("http://example.org/CodeSystem/base"));
        assertThat(collector.origins, Matchers.contains(IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS));
    }

    /** visitCodeSystem(): concepts alone are not relevant for the dependency graph. */
    @Test
    public void visitCodeSystemWithoutSupplementsCollectsNothing() throws Exception {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("Standalone-CodeSystem");
        codeSystem.addConcept().setCode("foo").setDisplay("Foo");

        final RecordingCollector collector = new RecordingCollector();
        new DependencyResourceVisitorR5().visit(codeSystem, collector);

        assertTrue(collector.dependencies.isEmpty());
    }
}
