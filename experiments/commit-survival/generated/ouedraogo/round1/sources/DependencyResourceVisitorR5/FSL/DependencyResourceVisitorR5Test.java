package de.fhlintstone.accessors.dependencies;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.Enumerations.BindingStrength;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

/**
 * Tests for {@link DependencyResourceVisitorR5}.
 */
public class DependencyResourceVisitorR5Test {

    private static final String FHIR_STRUCTURE_DEFINITION_PREFIX = "http://hl7.org/fhir/StructureDefinition/";

    private final IDependencyResourceVisitor visitor = new DependencyResourceVisitorR5();

    /**
     * Simple, deterministic {@link IDependencyCollector} implementation which records everything
     * it is asked to collect.
     */
    private static final class RecordingDependencyCollector implements IDependencyCollector {

        private final List<String> dependencies = new ArrayList<>();
        private final List<IDependency.Origin> origins = new ArrayList<>();

        @Override
        public void collect(String dependency, IDependency.Origin origin) {
            dependencies.add(dependency);
            origins.add(origin);
        }

        @Override
        public void collect(String dependency, IDependency.Origin origin, String fallback) {
            collect(dependency, origin);
        }

        private List<String> getDependencies() {
            return dependencies;
        }

        private List<IDependency.Origin> getOrigins() {
            return origins;
        }

        private int countOf(IDependency.Origin origin) {
            int count = 0;
            for (final IDependency.Origin o : origins) {
                if (o == origin) {
                    count++;
                }
            }
            return count;
        }
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static StructureDefinition.Differential newDifferential(final ElementDefinition... elements) {
        final StructureDefinition.Differential differential = new StructureDefinition.Differential();
        for (final ElementDefinition element : elements) {
            differential.addElement(element);
        }
        return differential;
    }

    private static StructureDefinition.Snapshot newSnapshot(final ElementDefinition... elements) {
        final StructureDefinition.Snapshot snapshot = new StructureDefinition.Snapshot();
        for (final ElementDefinition element : elements) {
            snapshot.addElement(element);
        }
        return snapshot;
    }

    private static ElementDefinition elementDefinitionWithType(final String id, final String typeCode) {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(id);
        elementDefinition.addType().setCode(typeCode);
        return elementDefinition;
    }

    private static ElementDefinition elementDefinitionWithoutType(final String id) {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(id);
        return elementDefinition;
    }

    private static StructureDefinition newStructureDefinition(final String id) {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId(id);
        return structureDefinition;
    }

    // ------------------------------------------------------------------
    // general
    // ------------------------------------------------------------------

    @Test
    public void testConstructor() {
        assertNotNull(new DependencyResourceVisitorR5());
    }

    // ------------------------------------------------------------------
    // StructureDefinition
    // ------------------------------------------------------------------

    @Test
    public void testVisitEmptyStructureDefinition() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition("TestStructureDefinition");

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(structureDefinition, collector);

        assertTrue(collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitStructureDefinitionWithBaseDefinition() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition("TestStructureDefinition");
        structureDefinition.setBaseDefinition(FHIR_STRUCTURE_DEFINITION_PREFIX + "DomainResource");

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(structureDefinition, collector);

        assertEquals(Collections.singletonList(FHIR_STRUCTURE_DEFINITION_PREFIX + "DomainResource"),
                collector.getDependencies());
        assertEquals(Collections.singletonList(IDependency.Origin.BASE_DEFINITION), collector.getOrigins());
    }

    @Test
    public void testVisitStructureDefinitionWithDifferentialRelativeTypeCode() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition("TestStructureDefinition");
        structureDefinition.setDifferential(
                newDifferential(elementDefinitionWithType("TestStructureDefinition.organization", "Organization")));

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(structureDefinition, collector);

        assertEquals(Collections.singletonList(FHIR_STRUCTURE_DEFINITION_PREFIX + "Organization"),
                collector.getDependencies());
        assertEquals(Collections.singletonList(IDependency.Origin.TYPE_CODE), collector.getOrigins());
    }

    @Test
    public void testVisitStructureDefinitionWithDifferentialAbsoluteTypeCode() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition("TestStructureDefinition");
        structureDefinition.setDifferential(newDifferential(
                elementDefinitionWithType("TestStructureDefinition.organization",
                        "http://example.org/StructureDefinition/Organization")));

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(structureDefinition, collector);

        assertEquals(Collections.singletonList("http://example.org/StructureDefinition/Organization"),
                collector.getDependencies());
        assertEquals(1, collector.countOf(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void testVisitStructureDefinitionWithIgnoredPrimitiveTypes() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition("TestStructureDefinition");
        structureDefinition.setDifferential(newDifferential(
                elementDefinitionWithType("TestStructureDefinition.a", "string"),
                elementDefinitionWithType("TestStructureDefinition.b", "boolean"),
                elementDefinitionWithType("TestStructureDefinition.c", "decimal"),
                elementDefinitionWithType("TestStructureDefinition.d", "http://hl7.org/fhirpath/System.String"),
                elementDefinitionWithType("TestStructureDefinition.e", "http://hl7.org/fhirpath/System.DateTime")));

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(structureDefinition, collector);

        assertTrue(collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitStructureDefinitionWithElementWithoutTypeCode() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition("TestStructureDefinition");
        structureDefinition.setDifferential(newDifferential(elementDefinitionWithoutType("TestStructureDefinition.x")));

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(structureDefinition, collector);

        assertTrue(collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionWithTypeProfileAndTargetProfile() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("TestStructureDefinition.subject");
        final ElementDefinition.TypeComponent type = elementDefinition.addType();
        type.setCode("Reference");
        type.addProfile("http://example.org/StructureDefinition/MyPatient");
        type.addTargetProfile("Patient");

        final StructureDefinition structureDefinition = newStructureDefinition("TestStructureDefinition");
        structureDefinition.setDifferential(newDifferential(elementDefinition));

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(structureDefinition, collector);

        assertEquals(Arrays.asList(
                        FHIR_STRUCTURE_DEFINITION_PREFIX + "Reference",
                        "http://example.org/StructureDefinition/MyPatient",
                        FHIR_STRUCTURE_DEFINITION_PREFIX + "Patient"),
                collector.getDependencies());
        assertEquals(Arrays.asList(IDependency.Origin.TYPE_CODE,
                        IDependency.Origin.TYPE_PROFILE,
                        IDependency.Origin.TYPE_TARGET_PROFILE),
                collector.getOrigins());
    }

    @Test
    public void testVisitElementDefinitionWithIgnoredTypeButProfile() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("TestStructureDefinition.text");
        final ElementDefinition.TypeComponent type = elementDefinition.addType();
        type.setCode("string");
        type.addProfile("http://example.org/StructureDefinition/MyNarrative");

        final StructureDefinition structureDefinition = newStructureDefinition("TestStructureDefinition");
        structureDefinition.setDifferential(newDifferential(elementDefinition));

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(structureDefinition, collector);

        assertEquals(Collections.singletonList("http://example.org/StructureDefinition/MyNarrative"),
                collector.getDependencies());
        assertEquals(Collections.singletonList(IDependency.Origin.TYPE_PROFILE), collector.getOrigins());
    }

    @Test
    public void testVisitStructureDefinitionWithSnapshot() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition("TestStructureDefinition");
        structureDefinition.setSnapshot(newSnapshot(elementDefinitionWithType("TestStructureDefinition.name", "HumanName")));

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(structureDefinition, collector);

        assertEquals(Collections.singletonList(FHIR_STRUCTURE_DEFINITION_PREFIX + "HumanName"),
                collector.getDependencies());
        assertEquals(Collections.singletonList(IDependency.Origin.TYPE_CODE), collector.getOrigins());
    }

    @Test
    public void testVisitStructureDefinitionWithDifferentialAndSnapshot() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition("TestStructureDefinition");
        structureDefinition.setDifferential(
                newDifferential(elementDefinitionWithType("TestStructureDefinition.organization", "Organization")));
        structureDefinition.setSnapshot(newSnapshot(elementDefinitionWithType("TestStructureDefinition.patient", "Patient")));

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(structureDefinition, collector);

        assertEquals(Arrays.asList(FHIR_STRUCTURE_DEFINITION_PREFIX + "Organization",
                        FHIR_STRUCTURE_DEFINITION_PREFIX + "Patient"),
                collector.getDependencies());
        assertEquals(2, collector.countOf(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void testVisitElementDefinitionWithRequiredBindingValueSet() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("TestStructureDefinition.gender");
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setStrength(BindingStrength.REQUIRED);
        binding.setValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");
        elementDefinition.setBinding(binding);

        final StructureDefinition structureDefinition = newStructureDefinition("TestStructureDefinition");
        structureDefinition.setDifferential(newDifferential(elementDefinition));

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(structureDefinition, collector);

        assertEquals(Collections.singletonList("http://hl7.org/fhir/ValueSet/administrative-gender"),
                collector.getDependencies());
        assertEquals(Collections.singletonList(IDependency.Origin.BINDING_VALUE_SET), collector.getOrigins());
    }

    @Test
    public void testVisitElementDefinitionWithExampleBindingIsIgnored() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("TestStructureDefinition.gender");
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setStrength(BindingStrength.EXAMPLE);
        binding.setValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");
        elementDefinition.setBinding(binding);

        final StructureDefinition structureDefinition = newStructureDefinition("TestStructureDefinition");
        structureDefinition.setDifferential(newDifferential(elementDefinition));

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(structureDefinition, collector);

        assertTrue(collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionWithUnsetBindingStrengthIsIgnored() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("TestStructureDefinition.gender");
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");
        elementDefinition.setBinding(binding);

        final StructureDefinition structureDefinition = newStructureDefinition("TestStructureDefinition");
        structureDefinition.setDifferential(newDifferential(elementDefinition));

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(structureDefinition, collector);

        assertTrue(collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionWithBindingWithoutValueSetIsIgnored() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("TestStructureDefinition.gender");
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setStrength(BindingStrength.EXTENSIBLE);
        elementDefinition.setBinding(binding);

        final StructureDefinition structureDefinition = newStructureDefinition("TestStructureDefinition");
        structureDefinition.setDifferential(newDifferential(elementDefinition));

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(structureDefinition, collector);

        assertTrue(collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitStructureDefinitionWithInvalidTypeReference() throws DependencyException {
        final StructureDefinition structureDefinition = newStructureDefinition("TestStructureDefinition");
        structureDefinition.setDifferential(
                newDifferential(elementDefinitionWithType("TestStructureDefinition.bad", "not a valid uri")));

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        try {
            visitor.visit(structureDefinition, collector);
            fail("Expected a DependencyException to be thrown");
        } catch (final DependencyException e) {
            assertTrue(String.valueOf(e.getMessage()), e.getMessage().contains("Invalid URI"));
        }
        assertTrue(collector.getDependencies().isEmpty());
    }

    // ------------------------------------------------------------------
    // ValueSet
    // ------------------------------------------------------------------

    @Test
    public void testVisitEmptyValueSet() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("TestValueSet");

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(valueSet, collector);

        assertTrue(collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitValueSetWithComposeWithoutIncludeOrExclude() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("TestValueSet");
        valueSet.setCompose(new ValueSet.ComposeComponent());

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(valueSet, collector);

        assertTrue(collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitValueSetWithComposeInclude() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("TestValueSet");
        final ValueSet.ComposeComponent compose = new ValueSet.ComposeComponent();
        final ValueSet.ConceptSetComponent include = compose.addInclude();
        include.setSystem("http://hl7.org/fhir/administrative-gender");
        include.addValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");
        valueSet.setCompose(compose);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(valueSet, collector);

        assertEquals(Arrays.asList("http://hl7.org/fhir/administrative-gender",
                        "http://hl7.org/fhir/ValueSet/administrative-gender"),
                collector.getDependencies());
        assertEquals(Arrays.asList(IDependency.Origin.COMPOSE_CODE_SYSTEM, IDependency.Origin.COMPOSE_VALUE_SET),
                collector.getOrigins());
    }

    @Test
    public void testVisitValueSetWithComposeExclude() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("TestValueSet");
        final ValueSet.ComposeComponent compose = new ValueSet.ComposeComponent();
        final ValueSet.ConceptSetComponent exclude = compose.addExclude();
        exclude.setSystem("http://example.org/system");
        exclude.addValueSet("http://example.org/ValueSet/excluded");
        valueSet.setCompose(compose);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(valueSet, collector);

        assertEquals(Arrays.asList("http://example.org/system", "http://example.org/ValueSet/excluded"),
                collector.getDependencies());
        assertEquals(Arrays.asList(IDependency.Origin.COMPOSE_CODE_SYSTEM, IDependency.Origin.COMPOSE_VALUE_SET),
                collector.getOrigins());
    }

    @Test
    public void testVisitValueSetWithMultipleComponents() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("TestValueSet");
        final ValueSet.ComposeComponent compose = new ValueSet.ComposeComponent();
        compose.addInclude().setSystem("http://hl7.org/fhir/administrative-gender");
        compose.addInclude().setSystem("http://hl7.org/fhir/resource-types");
        compose.addExclude().setSystem("http://example.org/system");
        valueSet.setCompose(compose);

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(valueSet, collector);

        assertEquals(Arrays.asList("http://hl7.org/fhir/administrative-gender",
                        "http://hl7.org/fhir/resource-types",
                        "http://example.org/system"),
                collector.getDependencies());
        assertEquals(3, collector.countOf(IDependency.Origin.COMPOSE_CODE_SYSTEM));
        assertEquals(0, collector.countOf(IDependency.Origin.COMPOSE_VALUE_SET));
    }

    // ------------------------------------------------------------------
    // CodeSystem
    // ------------------------------------------------------------------

    @Test
    public void testVisitEmptyCodeSystem() throws DependencyException {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("TestCodeSystem");

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(codeSystem, collector);

        assertTrue(collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitCodeSystemWithSupplements() throws DependencyException {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("TestCodeSystem");
        codeSystem.setSupplements("http://hl7.org/fhir/ValueSet/administrative-gender");

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(codeSystem, collector);

        assertEquals(Collections.singletonList("http://hl7.org/fhir/ValueSet/administrative-gender"),
                collector.getDependencies());
        assertEquals(Collections.singletonList(IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS), collector.getOrigins());
    }

    // ------------------------------------------------------------------
    // unknown resources
    // ------------------------------------------------------------------

    @Test
    public void testVisitUnknownResourceIsIgnored() throws DependencyException {
        final Patient patient = new Patient();
        patient.setId("TestPatient");

        final RecordingDependencyCollector collector = new RecordingDependencyCollector();
        visitor.visit(patient, collector);

        assertTrue(collector.getDependencies().isEmpty());
    }
}
