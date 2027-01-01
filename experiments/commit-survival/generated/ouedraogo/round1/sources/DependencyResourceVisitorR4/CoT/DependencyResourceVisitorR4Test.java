package de.fhlintstone.accessors.dependencies;
import de.fhlintstone.accessors.model.BindingStrength;


import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.Differential;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Enumerations.BindingStrength;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Snapshot;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

/**
 * Comprehensive JUnit 4 tests for {@link DependencyResourceVisitorR4}.
 */
public class DependencyResourceVisitorR4Test {

    private static final String STRUCTURE_DEFINITION_BASE_URL = "http://hl7.org/fhir/StructureDefinition/";

    private final DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();

    private final RecordingDependencyCollector collector = new RecordingDependencyCollector();

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstance() {
        assertNotNull(new DependencyResourceVisitorR4());
    }

    // ------------------------------------------------------------------
    // visit() - resource dispatch
    // ------------------------------------------------------------------

    @Test
    public void testVisitStructureDefinitionCollectsBaseDefinition() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("MyPatient");
        structureDefinition.setBaseDefinition(STRUCTURE_DEFINITION_BASE_URL + "Patient");

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(), contains(STRUCTURE_DEFINITION_BASE_URL + "Patient"));
        assertThat(collector.getOrigins(), contains(IDependency.Origin.BASE_DEFINITION));
    }

    @Test
    public void testVisitStructureDefinitionWithoutBaseDefinitionCollectsNothing() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("MyPatient");

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(), empty());
        assertThat(collector.getOrigins(), empty());
    }

    @Test
    public void testVisitStructureDefinitionCollectsDifferentialTypeCode() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("MyPatient");
        structureDefinition.setDifferential(
                createDifferential(createTypedElementDefinition("MyPatient.name", "Patient")));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(), contains(STRUCTURE_DEFINITION_BASE_URL + "Patient"));
        assertThat(collector.getOrigins(), contains(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void testVisitStructureDefinitionCollectsSnapshotTypeCode() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("MyPatient");
        structureDefinition.setSnapshot(
                createSnapshot(createTypedElementDefinition("MyPatient.name", "BackboneElement")));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(), contains(STRUCTURE_DEFINITION_BASE_URL + "BackboneElement"));
        assertThat(collector.getOrigins(), contains(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void testVisitStructureDefinitionCollectsDifferentialAndSnapshotTwice() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("MyPatient");
        structureDefinition.setDifferential(
                createDifferential(createTypedElementDefinition("MyPatient.name", "Patient")));
        structureDefinition.setSnapshot(
                createSnapshot(createTypedElementDefinition("MyPatient.name", "Patient")));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(),
                contains(STRUCTURE_DEFINITION_BASE_URL + "Patient", STRUCTURE_DEFINITION_BASE_URL + "Patient"));
        assertThat(collector.getOrigins(),
                contains(IDependency.Origin.TYPE_CODE, IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void testVisitStructureDefinitionCollectsBindingBeforeTypeCode() throws DependencyException {
        final ElementDefinition elementDefinition =
                createTypedElementDefinition("MyPatient.gender", "Patient");
        elementDefinition.setBinding(
                createBinding(BindingStrength.REQUIRED, "http://hl7.org/fhir/ValueSet/administrative-gender"));

        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("MyPatient");
        structureDefinition.setDifferential(createDifferential(elementDefinition));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(),
                contains("http://hl7.org/fhir/ValueSet/administrative-gender",
                        STRUCTURE_DEFINITION_BASE_URL + "Patient"));
        assertThat(collector.getOrigins(),
                contains(IDependency.Origin.BINDING_VALUE_SET, IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void testVisitStructureDefinitionElementWithOnlyCodeCollectsNothing() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("MyPatient.active");
        elementDefinition.setCode("active-flag");

        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("MyPatient");
        structureDefinition.setDifferential(createDifferential(elementDefinition));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(), empty());
    }

    @Test
    public void testVisitStructureDefinitionPropagatesDependencyExceptionForInvalidTypeReference() {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("Broken");
        structureDefinition.setDifferential(
                createDifferential(createTypedElementDefinition("Broken.element", "http://ex ample/Broken")));

        final DependencyException exception = expectThrows(DependencyException.class,
                () -> visitor.visit(structureDefinition, collector));

        assertThat(exception.getMessage(), containsString("http://ex ample/Broken"));
        assertThat(exception.getMessage(), containsString("type.code"));
        assertThat(exception.getCause(), instanceOf(URISyntaxException.class));
    }

    @Test
    public void testVisitValueSetCollectsComposeIncludeSystem() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.getCompose().addInclude().setSystem("http://terminology.hl7.org/CodeSystem/v3-ActCode");

        visitor.visit(valueSet, collector);

        assertThat(collector.getDependencies(), contains("http://terminology.hl7.org/CodeSystem/v3-ActCode"));
        assertThat(collector.getOrigins(), contains(IDependency.Origin.COMPOSE_CODE_SYSTEM));
    }

    @Test
    public void testVisitEmptyValueSetCollectsNothing() throws DependencyException {
        final ValueSet valueSet = new ValueSet();

        visitor.visit(valueSet, collector);

        assertThat(collector.getDependencies(), empty());
    }

    @Test
    public void testVisitCodeSystemCollectsSupplements() throws DependencyException {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setSupplements("http://hl7.org/fhir/CodeSystem/administration-server-concept-resources");

        visitor.visit(codeSystem, collector);

        assertThat(collector.getDependencies(),
                contains("http://hl7.org/fhir/CodeSystem/administration-server-concept-resources"));
        assertThat(collector.getOrigins(), contains(IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS));
    }

    @Test
    public void testVisitCodeSystemWithoutSupplementsCollectsNothing() throws DependencyException {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("LocalCodeSystem");

        visitor.visit(codeSystem, collector);

        assertThat(collector.getDependencies(), empty());
    }

    @Test
    public void testVisitUnknownResourceCollectsNothing() throws DependencyException {
        final Patient patient = new Patient();

        visitor.visit(patient, collector);

        assertThat(collector.getDependencies(), empty());
        assertThat(collector.getOrigins(), empty());
    }

    @Test
    public void testVisitNullResourceThrowsNullPointerException() {
        expectThrows(NullPointerException.class, () -> visitor.visit(null, collector));
    }

    @Test
    public void testVisitWithNullCollectorThrowsNullPointerException() {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("MyPatient");
        structureDefinition.setBaseDefinition(STRUCTURE_DEFINITION_BASE_URL + "Patient");

        expectThrows(NullPointerException.class, () -> visitor.visit(structureDefinition, null));
    }

    @Test
    public void testIgnoredTypesAreMemoizedAcrossInvocations() throws DependencyException {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("MyPatient");
        structureDefinition.setDifferential(createDifferential(
                createTypedElementDefinition("MyPatient.deceased", "boolean")));

        final RecordingDependencyCollector firstCollector = new RecordingDependencyCollector();
        final RecordingDependencyCollector secondCollector = new RecordingDependencyCollector();

        visitor.visit(structureDefinition, firstCollector);
        visitor.visit(structureDefinition, secondCollector);

        assertEquals(firstCollector.getDependencies(), secondCollector.getDependencies());
        assertThat(firstCollector.getDependencies(), empty());
    }

    // ------------------------------------------------------------------
    // visitElementDefinitionBase()
    // ------------------------------------------------------------------

    @Test
    public void testVisitElementDefinitionBaseCollectsValueSetForRequiredBinding() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.gender");
        elementDefinition.setBinding(
                createBinding(BindingStrength.REQUIRED, "http://hl7.org/fhir/ValueSet/administrative-gender"));

        visitor.visitElementDefinitionBase(elementDefinition, collector, "TestLocation");

        assertThat(collector.getDependencies(), contains("http://hl7.org/fhir/ValueSet/administrative-gender"));
        assertThat(collector.getOrigins(), contains(IDependency.Origin.BINDING_VALUE_SET));
    }

    @Test
    public void testVisitElementDefinitionBaseCollectsValueSetForSystemBinding() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.status");
        elementDefinition.setBinding(
                createBinding(BindingStrength.SYSTEM, "http://hl7.org/fhir/ValueSet/publication-status"));

        visitor.visitElementDefinitionBase(elementDefinition, collector, "TestLocation");

        assertThat(collector.getDependencies(), contains("http://hl7.org/fhir/ValueSet/publication-status"));
        assertThat(collector.getOrigins(), contains(IDependency.Origin.BINDING_VALUE_SET));
    }

    @Test
    public void testVisitElementDefinitionBaseIgnoresExampleBinding() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.gender");
        elementDefinition.setBinding(
                createBinding(BindingStrength.EXAMPLE, "http://hl7.org/fhir/ValueSet/administrative-gender"));

        visitor.visitElementDefinitionBase(elementDefinition, collector, "TestLocation");

        assertThat(collector.getDependencies(), empty());
    }

    @Test
    public void testVisitElementDefinitionBaseIgnoresUnsetBindingStrength() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.gender");
        elementDefinition.setBinding(createBinding(null, "http://hl7.org/fhir/ValueSet/administrative-gender"));

        visitor.visitElementDefinitionBase(elementDefinition, collector, "TestLocation");

        assertThat(collector.getDependencies(), empty());
    }

    @Test
    public void testVisitElementDefinitionBaseIgnoresBindingWithoutValueSet() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.gender");
        elementDefinition.setBinding(createBinding(BindingStrength.REQUIRED, null));

        visitor.visitElementDefinitionBase(elementDefinition, collector, "TestLocation");

        assertThat(collector.getDependencies(), empty());
    }

    // ------------------------------------------------------------------
    // visitElementDefinitionType()
    // ------------------------------------------------------------------

    @Test
    public void testVisitElementDefinitionTypeMakesRelativeReferenceAbsolute() throws DependencyException {
        final ElementDefinition elementDefinition = createTypedElementDefinition("Patient.mother", "Patient");

        visitor.visitElementDefinitionType(elementDefinition, collector, "TestLocation");

        assertThat(collector.getDependencies(), contains(STRUCTURE_DEFINITION_BASE_URL + "Patient"));
        assertThat(collector.getOrigins(), contains(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void testVisitElementDefinitionTypeKeepsAbsoluteReferenceUnchanged() throws DependencyException {
        final String absoluteReference = "http://example.org/StructureDefinition/MyExtension";
        final ElementDefinition elementDefinition =
                createTypedElementDefinition("Patient.extension", absoluteReference);

        visitor.visitElementDefinitionType(elementDefinition, collector, "TestLocation");

        assertThat(collector.getDependencies(), contains(absoluteReference));
        assertThat(collector.getOrigins(), contains(IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void testVisitElementDefinitionTypeKeepsUrnReferenceUnchanged() throws DependencyException {
        final ElementDefinition elementDefinition =
                createTypedElementDefinition("Patient.identifier", "urn:oid:1.2.345");

        visitor.visitElementDefinitionType(elementDefinition, collector, "TestLocation");

        assertThat(collector.getDependencies(), contains("urn:oid:1.2.345"));
    }

    @Test
    public void testVisitElementDefinitionTypeHandlesMultipleTypeComponents() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name");
        elementDefinition.addType().setCode("string");
        elementDefinition.addType().setCode("http://hl7.org/fhirpath/System.String");
        elementDefinition.addType().setCode("Patient");
        elementDefinition.addType().setCode("BackboneElement");

        visitor.visitElementDefinitionType(elementDefinition, collector, "TestLocation");

        assertThat(collector.getDependencies(),
                contains(STRUCTURE_DEFINITION_BASE_URL + "Patient",
                        STRUCTURE_DEFINITION_BASE_URL + "BackboneElement"));
        assertThat(collector.getOrigins(),
                contains(IDependency.Origin.TYPE_CODE, IDependency.Origin.TYPE_CODE));
    }

    @Test
    public void testVisitElementDefinitionTypeWithoutTypeComponentCollectsNothing() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name");

        visitor.visitElementDefinitionType(elementDefinition, collector, "TestLocation");

        assertThat(collector.getDependencies(), empty());
    }

    @Test
    public void testVisitElementDefinitionTypeWithoutTypeCodeCollectsNothing() throws DependencyException {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name");
        elementDefinition.addType();

        visitor.visitElementDefinitionType(elementDefinition, collector, "TestLocation");

        assertThat(collector.getDependencies(), empty());
    }

    @Test
    public void testVisitElementDefinitionTypeIgnoresAllKnownPrimitiveAndFhirPathTypes()
            throws DependencyException {
        final List<String> ignoredTypes = Arrays.asList(
                "boolean", "integer", "string", "decimal", "uri", "url", "canonical", "base64Binary",
                "instant", "date", "dateTime", "time", "code", "oid", "id", "markdown", "unsignedInt",
                "positiveInt", "uuid",
                "http://hl7.org/fhirpath/System.Boolean",
                "http://hl7.org/fhirpath/System.String",
                "http://hl7.org/fhirpath/System.Integer",
                "http://hl7.org/fhirpath/System.Long",
                "http://hl7.org/fhirpath/System.Decimal",
                "http://hl7.org/fhirpath/System.DateTime",
                "http://hl7.org/fhirpath/System.Time");

        for (final String ignoredType : ignoredTypes) {
            final RecordingDependencyCollector localCollector = new RecordingDependencyCollector();
            final ElementDefinition elementDefinition =
                    createTypedElementDefinition("Test.element", ignoredType);

            visitor.visitElementDefinitionType(elementDefinition, localCollector, "TestLocation");

            assertThat("Type '" + ignoredType + "' must be ignored",
                    localCollector.getDependencies(), empty());
        }
    }

    @Test
    public void testVisitElementDefinitionTypeThrowsDependencyExceptionForInvalidUri() {
        final ElementDefinition elementDefinition =
                createTypedElementDefinition("Broken.element", "http://ex ample/StructureDefinition/Broken");

        final DependencyException exception = expectThrows(DependencyException.class,
                () -> visitor.visitElementDefinitionType(elementDefinition, collector, "TestLocation"));

        assertThat(exception.getMessage(),
                containsString("Invalid URI http://ex ample/StructureDefinition/Broken"));
        assertThat(exception.getMessage(), containsString("TestLocation.type.code"));
        assertThat(exception.getCause(), instanceOf(URISyntaxException.class));
        assertThat(collector.getDependencies(), empty());
    }

    // ------------------------------------------------------------------
    // visitValueSetCompose()
    // ------------------------------------------------------------------

    @Test
    public void testVisitValueSetComposeCollectsIncludeSystem() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.getCompose().addInclude().setSystem("http://terminology.hl7.org/CodeSystem/v3-ActCode");

        visitor.visitValueSetCompose(valueSet, collector);

        assertThat(collector.getDependencies(), contains("http://terminology.hl7.org/CodeSystem/v3-ActCode"));
        assertThat(collector.getOrigins(), contains(IDependency.Origin.COMPOSE_CODE_SYSTEM));
    }

    @Test
    public void testVisitValueSetComposeCollectsExcludeSystem() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.getCompose().addExclude().setSystem("http://terminology.hl7.org/CodeSystem/v2-0001");

        visitor.visitValueSetCompose(valueSet, collector);

        assertThat(collector.getDependencies(), contains("http://terminology.hl7.org/CodeSystem/v2-0001"));
        assertThat(collector.getOrigins(), contains(IDependency.Origin.COMPOSE_CODE_SYSTEM));
    }

    @Test
    public void testVisitValueSetComposeCollectsIncludeValueSet() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.getCompose().addInclude().setValueSet("http://example.org/ValueSet/IncludedValueSet");

        visitor.visitValueSetCompose(valueSet, collector);

        assertThat(collector.getDependencies(), contains("http://example.org/ValueSet/IncludedValueSet"));
        assertThat(collector.getOrigins(), contains(IDependency.Origin.COMPOSE_VALUE_SET));
    }

    @Test
    public void testVisitValueSetComposeCollectsSystemAndValueSetOfSameComponent() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.getCompose().addInclude()
                .setSystem("http://terminology.hl7.org/CodeSystem/v3-ActCode")
                .setValueSet("http://example.org/ValueSet/IncludedValueSet");

        visitor.visitValueSetCompose(valueSet, collector);

        assertThat(collector.getDependencies(),
                contains("http://terminology.hl7.org/CodeSystem/v3-ActCode",
                        "http://example.org/ValueSet/IncludedValueSet"));
        assertThat(collector.getOrigins(),
                contains(IDependency.Origin.COMPOSE_CODE_SYSTEM, IDependency.Origin.COMPOSE_VALUE_SET));
    }

    @Test
    public void testVisitValueSetComposeProcessesIncludeBeforeExclude() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.getCompose().addInclude().setSystem("http://included/system");
        valueSet.getCompose().addExclude().setSystem("http://excluded/system");

        visitor.visitValueSetCompose(valueSet, collector);

        assertThat(collector.getDependencies(),
                contains("http://included/system", "http://excluded/system"));
        assertThat(collector.getOrigins(),
                contains(IDependency.Origin.COMPOSE_CODE_SYSTEM, IDependency.Origin.COMPOSE_CODE_SYSTEM));
    }

    @Test
    public void testVisitValueSetComposeWithMultipleIncludesCollectsAllSystems() throws DependencyException {
        final ValueSet valueSet = new ValueSet();
        valueSet.getCompose().addInclude().setSystem("http://first/system");
        valueSet.getCompose().addInclude().setSystem("http://second/system");
        valueSet.getCompose().addInclude().setSystem("http://third/system");

        visitor.visitValueSetCompose(valueSet, collector);

        assertThat(collector.getDependencies(),
                contains("http://first/system", "http://second/system", "http://third/system"));
    }

    @Test
    public void testVisitValueSetComposeWithoutComponentsCollectsNothing() throws DependencyException {
        final ValueSet valueSet = new ValueSet();

        visitor.visitValueSetCompose(valueSet, collector);

        assertThat(collector.getDependencies(), empty());
        assertThat(collector.getOrigins(), empty());
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static ElementDefinition createTypedElementDefinition(final String id, final String typeCode) {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(id);
        elementDefinition.addType().setCode(typeCode);
        return elementDefinition;
    }

    private static ElementDefinition.BindingStrength createBinding(final BindingStrength strength,
                                                                   final String valueSetUri) {
        final ElementDefinition.BindingStrength binding = new ElementDefinition.BindingStrength();
        if (strength != null) {
            binding.setStrength(strength);
        }
        if (valueSetUri != null) {
            binding.setValueSet(valueSetUri);
        }
        return binding;
    }

    private static Differential createDifferential(final ElementDefinition... elementDefinitions) {
        final Differential differential = new Differential();
        for (final ElementDefinition elementDefinition : elementDefinitions) {
            differential.addElement(elementDefinition);
        }
        return differential;
    }

    private static Snapshot createSnapshot(final ElementDefinition... elementDefinitions) {
        final Snapshot snapshot = new Snapshot();
        for (final ElementDefinition elementDefinition : elementDefinitions) {
            snapshot.addElement(elementDefinition);
        }
        return snapshot;
    }

    @FunctionalInterface
    private interface Thrower {
        void run() throws Exception;
    }

    private static <T extends Throwable> T expectThrows(final Class<T> expectedType, final Thrower action) {
        try {
            action.run();
        } catch (final Throwable actual) {
            if (expectedType.isInstance(actual)) {
                return expectedType.cast(actual);
            }
            throw new AssertionError("Expected " + expectedType.getName() + " but got " + actual, actual);
        }
        throw new AssertionError("Expected " + expectedType.getName() + " to be thrown, but nothing was thrown");
    }

    /** Simple, non-mocking recorder for collected dependencies. */
    private static final class RecordingDependencyCollector implements IDependencyCollector {

        private final List<String> dependencies = new ArrayList<>();
        private final List<IDependency.Origin> origins = new ArrayList<>();

        @Override
        public void collect(final String dependency, final IDependency.Origin origin) {
            dependencies.add(dependency);
            origins.add(origin);
        }

        @Override
        public void collect(final String dependency, final IDependency.Origin origin, final String fallback) {
            dependencies.add(dependency);
            origins.add(origin);
        }

        public List<String> getDependencies() {
            return Collections.unmodifiableList(dependencies);
        }

        public List<IDependency.Origin> getOrigins() {
            return Collections.unmodifiableList(origins);
        }
    }
}
