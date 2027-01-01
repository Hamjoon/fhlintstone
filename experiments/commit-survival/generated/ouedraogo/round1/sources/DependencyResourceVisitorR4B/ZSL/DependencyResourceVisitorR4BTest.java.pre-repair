
/*
 * Test for DependencyResourceVisitorR4B
 */
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.Differential;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.Enumerations.BindingStrength;
import org.hl7.fhir.r4b.model.Patient;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hamcrest.Matchers;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive unit tests for {@link DependencyResourceVisitorR4B}.
 */
public class DependencyResourceVisitorR4BTest {

    private static final String ABSOLUTE_TYPE_PREFIX = "http://hl7.org/fhir/StructureDefinition/";

    private static final String BOUND_VALUE_SET = "http://terminology.hl7.org/ValueSet/observation-codes";

    private static final String CODE_SYSTEM = "http://terminology.hl7.org/CodeSystem/v2-0001";

    private static final String PROFILE_URL = "http://example.org/StructureDefinition/MyProfile";

    private static final String TARGET_PROFILE_URL = "http://example.org/StructureDefinition/TargetProfile";

    private final DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();

    // ------------------------------------------------------------------
    // general dispatch
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstance() {
        assertNotNull(new DependencyResourceVisitorR4B());
    }

    @Test
    public void testVisitUnknownResourceCollectsNothing() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        visitor.visit(new Patient(), collector);
        assertTrue("unknown resource types must not produce dependencies", collector.isEmpty());
    }

    @Test
    public void testVisitAcceptsInterfaceType() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final IDependencyResourceVisitor visitorUnderTest = new DependencyResourceVisitorR4B();
        visitorUnderTest.visit(new CodeSystem(), collector);
        assertTrue(collector.isEmpty());
    }

    // ------------------------------------------------------------------
    // StructureDefinition
    // ------------------------------------------------------------------

    @Test
    public void testVisitEmptyStructureDefinitionCollectsNothing() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        visitor.visit(newStructureDefinition("empty"), collector);
        assertTrue(collector.isEmpty());
    }

    @Test
    public void testVisitStructureDefinitionCollectsBaseDefinition() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final StructureDefinition structureDefinition = newStructureDefinition("withBase");
        structureDefinition.setBaseDefinition(ABSOLUTE_TYPE_PREFIX + "DomainResource");

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(IDependency.Origin.BASE_DEFINITION),
                Matchers.contains(ABSOLUTE_TYPE_PREFIX + "DomainResource"));
        assertThat(collector.size(), Matchers.is(1));
    }

    @Test
    public void testVisitStructureDefinitionWithContextInvariantCollectsNothing() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final StructureDefinition structureDefinition = newStructureDefinition("invariant");
        structureDefinition.setContextInvariant("This property is unchecked");

        visitor.visit(structureDefinition, collector);

        assertTrue("context invariant is not collected as dependency", collector.isEmpty());
    }

    @Test
    public void testVisitStructureDefinitionDifferentialBindingRequiredWithValueSet() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final StructureDefinition structureDefinition = newStructureDefinition("bound");
        addDifferentialElement(structureDefinition, elementWithBinding(BindingStrength.REQUIRED, BOUND_VALUE_SET));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(IDependency.Origin.BINDING_VALUE_SET),
                Matchers.contains(BOUND_VALUE_SET));
    }

    @Test
    public void testVisitStructureDefinitionBindingStandardIsCollected() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final StructureDefinition structureDefinition = newStructureDefinition("boundStandard");
        addDifferentialElement(structureDefinition, elementWithBinding(BindingStrength.STANDARD, BOUND_VALUE_SET));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(IDependency.Origin.BINDING_VALUE_SET),
                Matchers.contains(BOUND_VALUE_SET));
    }

    @Test
    public void testVisitStructureDefinitionBindingStrengthNullIsIgnored() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final StructureDefinition structureDefinition = newStructureDefinition("boundNull");
        addDifferentialElement(structureDefinition, elementWithBinding(BindingStrength.NULL, BOUND_VALUE_SET));

        visitor.visit(structureDefinition, collector);

        assertTrue("NULL binding strength must be ignored", collector.isEmpty());
    }

    @Test
    public void testVisitStructureDefinitionBindingExampleIsIgnored() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final StructureDefinition structureDefinition = newStructureDefinition("boundExample");
        addDifferentialElement(structureDefinition, elementWithBinding(BindingStrength.EXAMPLE, BOUND_VALUE_SET));

        visitor.visit(structureDefinition, collector);

        assertTrue("EXAMPLE binding strength must be ignored", collector.isEmpty());
    }

    @Test
    public void testVisitStructureDefinitionBindingWithoutValueSetIsIgnored() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final ElementDefinition elementDefinition = newElementDefinition("Observation.value[x]");
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setStrength(BindingStrength.REQUIRED);
        elementDefinition.setBinding(binding);
        final StructureDefinition structureDefinition = newStructureDefinition("noValueSet");
        addDifferentialElement(structureDefinition, elementDefinition);

        visitor.visit(structureDefinition, collector);

        assertTrue("binding without value set must not be collected", collector.isEmpty());
    }

    @Test
    public void testVisitStructureDefinitionSnapshotBindingIsCollected() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final StructureDefinition structureDefinition = newStructureDefinition("snapshotBound");
        addSnapshotElement(structureDefinition, elementWithBinding(BindingStrength.PREFERRED, BOUND_VALUE_SET));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(IDependency.Origin.BINDING_VALUE_SET),
                Matchers.contains(BOUND_VALUE_SET));
    }

    @Test
    public void testVisitStructureDefinitionDifferentialAndSnapshotBothVisited() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final StructureDefinition structureDefinition = newStructureDefinition("both");
        structureDefinition.setBaseDefinition(ABSOLUTE_TYPE_PREFIX + "DomainResource");
        addDifferentialElement(structureDefinition, elementWithBinding(BindingStrength.REQUIRED, BOUND_VALUE_SET));
        addSnapshotElement(structureDefinition, elementWithSingleType("HumanName"));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(IDependency.Origin.BASE_DEFINITION),
                Matchers.contains(ABSOLUTE_TYPE_PREFIX + "DomainResource"));
        assertThat(collector.getDependencies(IDependency.Origin.BINDING_VALUE_SET),
                Matchers.contains(BOUND_VALUE_SET));
        assertThat(collector.getDependencies(IDependency.Origin.TYPE_CODE),
                Matchers.contains(ABSOLUTE_TYPE_PREFIX + "HumanName"));
    }

    @Test
    public void testVisitStructureDefinitionDifferentialWithMultipleElements() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final StructureDefinition structureDefinition = newStructureDefinition("multiple");
        addDifferentialElement(structureDefinition, elementWithBinding(BindingStrength.REQUIRED, BOUND_VALUE_SET));
        addDifferentialElement(structureDefinition, elementWithSingleType("HumanName"));
        addDifferentialElement(structureDefinition, elementWithProfileOnly(PROFILE_URL));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(IDependency.Origin.BINDING_VALUE_SET),
                Matchers.contains(BOUND_VALUE_SET));
        assertThat(collector.getDependencies(IDependency.Origin.TYPE_CODE),
                Matchers.contains(ABSOLUTE_TYPE_PREFIX + "HumanName"));
        assertThat(collector.getDependencies(IDependency.Origin.TYPE_PROFILE),
                Matchers.contains(PROFILE_URL));
    }

    // ------------------------------------------------------------------
    // ElementDefinition types
    // ------------------------------------------------------------------

    @Test
    public void testRelativeTypeCodeIsMadeAbsolute() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final StructureDefinition structureDefinition = newStructureDefinition("relType");
        addDifferentialElement(structureDefinition, elementWithSingleType("HumanName"));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(IDependency.Origin.TYPE_CODE),
                Matchers.contains(ABSOLUTE_TYPE_PREFIX + "HumanName"));
    }

    @Test
    public void testAbsoluteTypeCodeIsKeptUnchanged() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final StructureDefinition structureDefinition = newStructureDefinition("absType");
        addDifferentialElement(structureDefinition, elementWithSingleType("http://example.org/StructureDefinition/Custom"));

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(IDependency.Origin.TYPE_CODE),
                Matchers.contains("http://example.org/StructureDefinition/Custom"));
    }

    @Test
    public void testPrimitiveTypesAreIgnored() throws Exception {
        final List<String> primitives = Arrays.asList("boolean", "integer", "string", "decimal", "uri", "url",
                "canonical", "base64Binary", "instant", "date", "dateTime", "time", "code", "oid", "id", "markdown",
                "unsignedInt", "positiveInt", "uuid");
        for (final String primitive : primitives) {
            final RecordingCollector collector = new RecordingCollector();
            final StructureDefinition structureDefinition = newStructureDefinition("prim-" + primitive);
            addDifferentialElement(structureDefinition, elementWithSingleType(primitive));

            visitor.visit(structureDefinition, collector);

            assertThat("primitive type " + primitive + " must be ignored", collector.isEmpty(), Matchers.is(true));
        }
    }

    @Test
    public void testFhirPathTypesAreIgnored() throws Exception {
        final List<String> fhirPathTypes = Arrays.asList("http://hl7.org/fhirpath/System.Boolean",
                "http://hl7.org/fhirpath/System.String", "http://hl7.org/fhirpath/System.Integer",
                "http://hl7.org/fhirpath/System.Long", "http://hl7.org/fhirpath/System.Decimal",
                "http://hl7.org/fhirpath/System.DateTime", "http://hl7.org/fhirpath/System.Time");
        for (final String fhirPathType : fhirPathTypes) {
            final RecordingCollector collector = new RecordingCollector();
            final StructureDefinition structureDefinition = newStructureDefinition("fhirpath");
            addDifferentialElement(structureDefinition, elementWithSingleType(fhirPathType));

            visitor.visit(structureDefinition, collector);

            assertThat("FHIRPath type " + fhirPathType + " must be ignored", collector.isEmpty(), Matchers.is(true));
        }
    }

    @Test
    public void testTypeProfileIsCollected() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final StructureDefinition structureDefinition = newStructureDefinition("profile");
        final ElementDefinition elementDefinition = newElementDefinition("Patient.name");
        final ElementDefinition.TypeComponent typeComponent = elementDefinition.addType();
        typeComponent.setCode("string");
        typeComponent.addProfile().setValue(PROFILE_URL);
        addDifferentialElement(structureDefinition, elementDefinition);

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(IDependency.Origin.TYPE_PROFILE), Matchers.contains(PROFILE_URL));
        assertTrue("primitive type code 'string' must be ignored",
                collector.getDependencies(IDependency.Origin.TYPE_CODE).isEmpty());
    }

    @Test
    public void testTargetProfileIsCollected() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final StructureDefinition structureDefinition = newStructureDefinition("target");
        final ElementDefinition elementDefinition = newElementDefinition("Patient.generalPractitioner");
        final ElementDefinition.TypeComponent typeComponent = elementDefinition.addType();
        typeComponent.setCode("Reference");
        typeComponent.addTargetProfile().setValue(TARGET_PROFILE_URL);
        addDifferentialElement(structureDefinition, elementDefinition);

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(IDependency.Origin.TYPE_TARGET_PROFILE),
                Matchers.contains(TARGET_PROFILE_URL));
        assertThat(collector.getDependencies(IDependency.Origin.TYPE_CODE),
                Matchers.contains(ABSOLUTE_TYPE_PREFIX + "Reference"));
    }

    @Test
    public void testTypeComponentWithoutCodeStillCollectsProfiles() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final ElementDefinition elementDefinition = newElementDefinition("noCode");
        final ElementDefinition.TypeComponent typeComponent = new ElementDefinition.TypeComponent();
        typeComponent.addProfile().setValue(PROFILE_URL);
        typeComponent.addTargetProfile().setValue(TARGET_PROFILE_URL);
        elementDefinition.getType().add(typeComponent);

        final StructureDefinition structureDefinition = newStructureDefinition("noCode");
        addDifferentialElement(structureDefinition, elementDefinition);

        visitor.visit(structureDefinition, collector);

        assertThat(collector.getDependencies(IDependency.Origin.TYPE_PROFILE), Matchers.contains(PROFILE_URL));
        assertThat(collector.getDependencies(IDependency.Origin.TYPE_TARGET_PROFILE),
                Matchers.contains(TARGET_PROFILE_URL));
        assertTrue("no type code was set, therefore no TYPE_CODE dependency expected",
                collector.getDependencies(IDependency.Origin.TYPE_CODE).isEmpty());
    }

    @Test
    public void testElementCodeIsNotCollected() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final ElementDefinition elementDefinition = newElementDefinition("withCode");
        elementDefinition.setCode("someCode");
        final StructureDefinition structureDefinition = newStructureDefinition("withCode");
        addDifferentialElement(structureDefinition, elementDefinition);

        visitor.visit(structureDefinition, collector);

        assertTrue("element code is unchecked and must not be collected", collector.isEmpty());
    }

    @Test
    public void testInvalidTypeReferenceThrowsDependencyException() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final StructureDefinition structureDefinition = newStructureDefinition("invalid");
        addDifferentialElement(structureDefinition, elementWithSingleType("invalid type reference"));

        try {
            visitor.visit(structureDefinition, collector);
            fail("expected a DependencyException for an invalid URI");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), Matchers.containsString("Invalid URI"));
            assertThat(e.getMessage(), Matchers.containsString("type.code"));
        }
    }

    @Test
    public void testInvalidProfileReferenceThrowsDependencyException() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final ElementDefinition elementDefinition = newElementDefinition("invalidProfile");
        final ElementDefinition.TypeComponent typeComponent = elementDefinition.addType();
        typeComponent.setCode("string");
        typeComponent.addProfile().setValue("invalid profile reference");
        final StructureDefinition structureDefinition = newStructureDefinition("invalidProfile");
        addDifferentialElement(structureDefinition, elementDefinition);

        try {
            visitor.visit(structureDefinition, collector);
            fail("expected a DependencyException for an invalid URI");
        } catch (final DependencyException e) {
            assertThat(e.getMessage(), Matchers.containsString("Invalid URI"));
            assertThat(e.getMessage(), Matchers.containsString("type.profile"));
        }
    }

    // ------------------------------------------------------------------
    // ValueSet
    // ------------------------------------------------------------------

    @Test
    public void testVisitEmptyValueSetCollectsNothing() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        visitor.visit(new ValueSet(), collector);
        assertTrue(collector.isEmpty());
    }

    @Test
    public void testVisitValueSetWithoutComposeCollectsNothing() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("noCompose");
        valueSet.setUrl("http://example.org/ValueSet/noCompose");
        valueSet.setName("NoCompose");

        visitor.visit(valueSet, collector);

        assertTrue(collector.isEmpty());
    }

    @Test
    public void testVisitValueSetComposeIncludeSystemAndValueSet() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final ValueSet valueSet = newValueSet("include");
        valueSet.getCompose().addInclude().setSystem(CODE_SYSTEM).addValueSet().setValue(BOUND_VALUE_SET);

        visitor.visit(valueSet, collector);

        assertThat(collector.getDependencies(IDependency.Origin.COMPOSE_CODE_SYSTEM), Matchers.contains(CODE_SYSTEM));
        assertThat(collector.getDependencies(IDependency.Origin.COMPOSE_VALUE_SET), Matchers.contains(BOUND_VALUE_SET));
    }

    @Test
    public void testVisitValueSetComposeExcludeSystemAndValueSet() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final ValueSet valueSet = newValueSet("exclude");
        valueSet.getCompose().addExclude().setSystem(CODE_SYSTEM).addValueSet().setValue(BOUND_VALUE_SET);

        visitor.visit(valueSet, collector);

        assertThat(collector.getDependencies(IDependency.Origin.COMPOSE_CODE_SYSTEM), Matchers.contains(CODE_SYSTEM));
        assertThat(collector.getDependencies(IDependency.Origin.COMPOSE_VALUE_SET), Matchers.contains(BOUND_VALUE_SET));
    }

    @Test
    public void testVisitValueSetComposeIncludeAndExcludeTogether() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final ValueSet valueSet = newValueSet("both");
        valueSet.getCompose().addInclude().setSystem("http://example.org/CodeSystem/inc");
        valueSet.getCompose().addExclude().setSystem("http://example.org/CodeSystem/exc");
        valueSet.getCompose().addExclude().addValueSet().setValue("http://example.org/ValueSet/exc");

        visitor.visit(valueSet, collector);

        assertThat(collector.getDependencies(IDependency.Origin.COMPOSE_CODE_SYSTEM),
                Matchers.contains("http://example.org/CodeSystem/inc", "http://example.org/CodeSystem/exc"));
        assertThat(collector.getDependencies(IDependency.Origin.COMPOSE_VALUE_SET),
                Matchers.contains("http://example.org/ValueSet/exc"));
    }

    @Test
    public void testVisitValueSetComponentWithoutSystemOrValueSetCollectsNothing() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final ValueSet valueSet = newValueSet("emptyComponent");
        valueSet.getCompose().addInclude();

        visitor.visit(valueSet, collector);

        assertTrue(collector.isEmpty());
    }

    @Test
    public void testVisitValueSetComposeWithoutIncludeOrExcludeCollectsNothing() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final ValueSet valueSet = newValueSet("nothingComposed");
        valueSet.getCompose().setCount(0);

        visitor.visit(valueSet, collector);

        assertTrue(collector.isEmpty());
    }

    // ------------------------------------------------------------------
    // CodeSystem
    // ------------------------------------------------------------------

    @Test
    public void testVisitEmptyCodeSystemCollectsNothing() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        visitor.visit(new CodeSystem(), collector);
        assertTrue(collector.isEmpty());
    }

    @Test
    public void testVisitCodeSystemWithoutSupplementsCollectsNothing() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("plain");
        codeSystem.setUrl("http://example.org/CodeSystem/plain");
        codeSystem.setName("Plain");

        visitor.visit(codeSystem, collector);

        assertTrue(collector.isEmpty());
    }

    @Test
    public void testVisitCodeSystemWithSupplementsCollectsDependency() throws Exception {
        final RecordingCollector collector = new RecordingCollector();
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("supplementing");
        codeSystem.setSupplements(CODE_SYSTEM);

        visitor.visit(codeSystem, collector);

        assertThat(collector.getDependencies(IDependency.Origin.CODE_SYSTEM_SUPPLEMENTS),
                Matchers.contains(CODE_SYSTEM));
        assertThat(collector.size(), Matchers.is(1));
    }

    // ------------------------------------------------------------------
    // builder helpers
    // ------------------------------------------------------------------

    private static StructureDefinition newStructureDefinition(final String id) {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId(id);
        structureDefinition.setUrl("http://example.org/StructureDefinition/" + id);
        structureDefinition.setName(id);
        return structureDefinition;
    }

    private static ValueSet newValueSet(final String id) {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId(id);
        valueSet.setUrl("http://example.org/ValueSet/" + id);
        valueSet.setName(id);
        return valueSet;
    }

    private static ElementDefinition newElementDefinition(final String id) {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(id);
        return elementDefinition;
    }

    private static ElementDefinition elementWithSingleType(final String typeCode) {
        final ElementDefinition elementDefinition = newElementDefinition("element." + typeCode);
        final ElementDefinition.TypeComponent typeComponent = new ElementDefinition.TypeComponent();
        typeComponent.setCode(typeCode);
        elementDefinition.getType().add(typeComponent);
        return elementDefinition;
    }

    private static ElementDefinition elementWithProfileOnly(final String profileUrl) {
        final ElementDefinition elementDefinition = newElementDefinition("element.profile");
        final ElementDefinition.TypeComponent typeComponent = new ElementDefinition.TypeComponent();
        typeComponent.addProfile().setValue(profileUrl);
        elementDefinition.getType().add(typeComponent);
        return elementDefinition;
    }

    private static ElementDefinition elementWithBinding(final BindingStrength strength, final String valueSetUrl) {
        final ElementDefinition elementDefinition = newElementDefinition("element.bound");
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setStrength(strength);
        binding.setValueSet(valueSetUrl);
        elementDefinition.setBinding(binding);
        return elementDefinition;
    }

    private static void addDifferentialElement(final StructureDefinition structureDefinition,
            final ElementDefinition elementDefinition) {
        Differential differential = structureDefinition.getDifferential();
        if (differential == null) {
            differential = new Differential();
            structureDefinition.setDifferential(differential);
        }
        differential.addElement(elementDefinition);
    }

    private static void addSnapshotElement(final StructureDefinition structureDefinition,
            final ElementDefinition elementDefinition) {
        StructureDefinition.SnapshotComponent snapshot = structureDefinition.getSnapshot();
        if (snapshot == null) {
            snapshot = new StructureDefinition.SnapshotComponent();
            structureDefinition.setSnapshot(snapshot);
        }
        snapshot.addElement(elementDefinition);
    }

    // ------------------------------------------------------------------
    // test doubles / support types
    // ------------------------------------------------------------------

    /** A simple, non-mocking implementation of {@link IDependencyCollector} which records all calls. */
    private static final class RecordingCollector implements IDependencyCollector {

        private final List<RecordedDependency> recorded = new ArrayList<>();

        @Override
        public void collect(final String dependency, final IDependency.Origin origin) throws DependencyException {
            recorded.add(new RecordedDependency(dependency, origin, null));
        }

        @Override
        public void collect(final String dependency, final IDependency.Origin origin, final String fallback)
                throws DependencyException {
            recorded.add(new RecordedDependency(dependency, origin, fallback));
        }

        List<RecordedDependency> getRecorded() {
            return Collections.unmodifiableList(recorded);
        }

        List<String> getDependencies(final IDependency.Origin origin) {
            return recorded.stream()
                    .filter(recordedDependency -> recordedDependency.origin == origin)
                    .map(recordedDependency -> recordedDependency.dependency)
                    .collect(Collectors.toList());
        }

        int size() {
            return recorded.size();
        }

        boolean isEmpty() {
            return recorded.isEmpty();
        }
    }

    /** Records a single collected dependency. */
    private static final class RecordedDependency {

        private final String dependency;

        private final IDependency.Origin origin;

        private final String fallback;

        RecordedDependency(final String dependency, final IDependency.Origin origin, final String fallback) {
            this.dependency = dependency;
            this.origin = origin;
            this.fallback = fallback;
        }

        String getDependency() {
            return dependency;
        }

        IDependency.Origin getOrigin() {
            return origin;
        }

        String getFallback() {
            return fallback;
        }

        @Override
        public String toString() {
            return origin + "[" + dependency + "]";
        }
    }
}
