package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.*;
import org.junit.Test;

import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DependencyResourceVisitorR4Test {

    /** Simple collector that records all collect calls for later inspection. */
    private static class RecordingCollector implements IDependencyCollector {
        static class Record {
            final String dependency;
            final Origin origin;
            Record(String dependency, Origin origin) {
                this.dependency = dependency;
                this.origin = origin;
            }
        }

        private final List<Record> records = new ArrayList<>();

        @Override
        public void collect(String dependency, Origin origin) {
            records.add(new Record(dependency, origin));
        }

        @Override
        public void collect(String dependency, Origin origin, String fallback) {
            // fallback variant is not used by the class under test; delegate to the simple version
            collect(dependency, origin);
        }

        List<Record> getRecords() {
            return Collections.unmodifiableList(records);
        }

        void clear() {
            records.clear();
        }
    }

    private final DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();

    /** Helper to assert that a particular dependency/origin pair has been collected exactly once. */
    private void assertCollectedOnce(RecordingCollector collector, String dependency, Origin origin) {
        long count = collector.getRecords().stream()
                .filter(r -> r.dependency.equals(dependency) && r.origin == origin)
                .count();
        assertEquals("Expected exactly one collection of [" + dependency + "] with origin " + origin, 1, count);
    }

    /** Helper to assert that no collections were made. */
    private void assertNoCollections(RecordingCollector collector) {
        assertTrue("Expected no collections, but got: " + collector.getRecords(), collector.getRecords().isEmpty());
    }

    @Test
    public void testVisitStructureDefinition_baseDefinitionCollected() throws Exception {
        RecordingCollector collector = new RecordingCollector();

        StructureDefinition sd = new StructureDefinition();
        sd.setId("MyStructure");
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");

        visitor.visit(sd, collector);

        assertCollectedOnce(collector,
                "http://hl7.org/fhir/StructureDefinition/DomainResource",
                Origin.BASE_DEFINITION);
    }

    @Test
    public void testVisitStructureDefinition_differentialAndSnapshotTypes() throws Exception {
        RecordingCollector collector = new RecordingCollector();

        StructureDefinition sd = new StructureDefinition();
        sd.setId("MyStructure");

        // differential element with a non‑ignored type
        ElementDefinition diffElem = new ElementDefinition();
        diffElem.setId("diffElem");
        diffElem.addType().setCode("CustomDiff");
        sd.getDifferential().addElement(diffElem);

        // snapshot element with a profile and targetProfile
        ElementDefinition snapElem = new ElementDefinition();
        snapElem.setId("snapElem");
        var typeComp = snapElem.addType();
        typeComp.setCode("Reference");
        typeComp.addProfile("http://example.org/ProfileA");
        typeComp.addTargetProfile("http://example.org/ProfileB");
        sd.getSnapshot().addElement(snapElem);

        visitor.visit(sd, collector);

        // CustomDiff should be turned into an absolute reference
        assertCollectedOnce(collector,
                "http://hl7.org/fhir/StructureDefinition/CustomDiff",
                Origin.TYPE_CODE);

        // profiles and targetProfiles are collected with their respective origins
        assertCollectedOnce(collector,
                "http://example.org/ProfileA",
                Origin.TYPE_PROFILE);
        assertCollectedOnce(collector,
                "http://example.org/ProfileB",
                Origin.TYPE_TARGET_PROFILE);
    }

    @Test
    public void testVisitElementDefinitionBase_strengthNullLogsAndIgnores() throws Exception {
        RecordingCollector collector = new RecordingCollector();

        ElementDefinition ed = new ElementDefinition();
        ed.setId("elem1");
        // binding with no strength (defaults to NULL)
        ed.setBinding(new ElementDefinition.ElementDefinitionBindingComponent()
                .setStrength(null));

        // invoke the private method via the public wrapper
        visitor.visitElementDefinitionBase(ed, collector, "LocationX");

        // No collection expected for NULL strength
        assertNoCollections(collector);
    }

    @Test
    public void testVisitElementDefinitionBase_strengthExampleIgnored() throws Exception {
        RecordingCollector collector = new RecordingCollector();

        ElementDefinition ed = new ElementDefinition();
        ed.setId("elem2");
        ed.setBinding(new ElementDefinition.ElementDefinitionBindingComponent()
                .setStrength(BindingStrength.EXAMPLE));

        visitor.visitElementDefinitionBase(ed, collector, "LocationY");

        // No collection for EXAMPLE strength
        assertNoCollections(collector);
    }

    @Test
    public void testVisitElementDefinitionBase_strengthRequiredWithValueSet() throws Exception {
        RecordingCollector collector = new RecordingCollector();

        ElementDefinition ed = new ElementDefinition();
        ed.setId("elem3");
        ed.setBinding(new ElementDefinition.ElementDefinitionBindingComponent()
                .setStrength(BindingStrength.REQUIRED)
                .setValueSet("http://example.org/ValueSet/VS1"));

        visitor.visitElementDefinitionBase(ed, collector, "LocationZ");

        assertCollectedOnce(collector,
                "http://example.org/ValueSet/VS1",
                Origin.BINDING_VALUE_SET);
    }

    @Test
    public void testVisitElementDefinitionBase_strengthRequiredWithoutValueSet() throws Exception {
        RecordingCollector collector = new RecordingCollector();

        ElementDefinition ed = new ElementDefinition();
        ed.setId("elem4");
        ed.setBinding(new ElementDefinition.ElementDefinitionBindingComponent()
                .setStrength(BindingStrength.REQUIRED));

        visitor.visitElementDefinitionBase(ed, collector, "LocationW");

        // No collection because there is no valueSet
        assertNoCollections(collector);
    }

    @Test
    public void testVisitElementDefinitionType_ignoredAndCollected() throws Exception {
        RecordingCollector collector = new RecordingCollector();

        ElementDefinition ed = new ElementDefinition();
        ed.setId("elem5");

        // ignored primitive type
        ed.addType().setCode("string");

        // non‑ignored custom type
        ed.addType().setCode("MyCustomType");

        // profile and targetProfile on a second type component
        var type2 = ed.addType();
        type2.setCode("Reference");
        type2.addProfile("http://example.org/ProfileC");
        type2.addTargetProfile("TargetProfileD"); // relative reference, should become absolute

        visitor.visitElementDefinition(ed, collector, "ParentLoc");

        // "string" is ignored – no collection
        // "MyCustomType" should be collected as absolute reference
        assertCollectedOnce(collector,
                "http://hl7.org/fhir/StructureDefinition/MyCustomType",
                Origin.TYPE_CODE);

        // profile already absolute
        assertCollectedOnce(collector,
                "http://example.org/ProfileC",
                Origin.TYPE_PROFILE);

        // targetProfile relative -> absolute conversion
        assertCollectedOnce(collector,
                "http://hl7.org/fhir/StructureDefinition/TargetProfileD",
                Origin.TYPE_TARGET_PROFILE);
    }

    @Test(expected = DependencyException.class)
    public void testVisitElementDefinitionType_malformedUriThrowsDependencyException() throws Exception {
        RecordingCollector collector = new RecordingCollector();

        ElementDefinition ed = new ElementDefinition();
        ed.setId("elemBad");
        // malformed URI that will cause URISyntaxException when turned into absolute reference
        ed.addType().setCode("http://[invalid]");

        // The visitor should wrap the URISyntaxException into a DependencyException
        visitor.visitElementDefinition(ed, collector, "BadParent");
    }

    @Test
    public void testVisitValueSetCompose_includeAndExcludeCollected() throws Exception {
        RecordingCollector collector = new RecordingCollector();

        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = vs.getCompose();

        // include component
        ValueSet.ConceptSetComponent inc = compose.addInclude();
        inc.setSystem("http://example.org/system1");
        inc.addValueSet("http://example.org/vs/include1");
        inc.addValueSet("http://example.org/vs/include2");

        // exclude component
        ValueSet.ConceptSetComponent exc = compose.addExclude();
        exc.setSystem("http://example.org/system2");
        exc.addValueSet("http://example.org/vs/exclude1");

        visitor.visit(vs, collector);

        // Systems
        assertCollectedOnce(collector,
                "http://example.org/system1",
                Origin.COMPOSE_CODE_SYSTEM);
        assertCollectedOnce(collector,
                "http://example.org/system2",
                Origin.COMPOSE_CODE_SYSTEM);

        // Include valueSets
        assertCollectedOnce(collector,
                "http://example.org/vs/include1",
                Origin.COMPOSE_VALUE_SET);
        assertCollectedOnce(collector,
                "http://example.org/vs/include2",
                Origin.COMPOSE_VALUE_SET);

        // Exclude valueSet
        assertCollectedOnce(collector,
                "http://example.org/vs/exclude1",
                Origin.COMPOSE_VALUE_SET);
    }

    @Test
    public void testVisitValueSet_withoutComposeProducesNoCollections() throws Exception {
        RecordingCollector collector = new RecordingCollector();

        ValueSet vs = new ValueSet(); // no compose set

        visitor.visit(vs, collector);

        assertNoCollections(collector);
    }

    @Test
    public void testVisitCodeSystem_supplementsCollected() throws Exception {
        RecordingCollector collector = new RecordingCollector();

        CodeSystem cs = new CodeSystem();
        cs.setSupplements("http://example.org/ValueSet/SupplementsVS");

        visitor.visit(cs, collector);

        assertCollectedOnce(collector,
                "http://example.org/ValueSet/SupplementsVS",
                Origin.CODE_SYSTEM_SUPPLEMENTS);
    }

    @Test
    public void testVisitHandlesUnknownResourceGracefully() throws Exception {
        RecordingCollector collector = new RecordingCollector();

        // Create a dummy resource that is not StructureDefinition, ValueSet, or CodeSystem.
        // We can use a plain Resource subclass from the FHIR model, e.g., Patient.
        Patient patient = new Patient();
        patient.setId("patient1");

        // No exception should be thrown and no collections made.
        visitor.visit(patient, collector);
        assertNoCollections(collector);
    }

    @Test
    public void testMakeAbsoluteTypeReference_relativeAndAbsolute() throws Exception {
        // Access the private method via reflection to verify its behaviour.
        java.lang.reflect.Method method = DependencyResourceVisitorR4.class
                .getDeclaredMethod("makeAbsoluteTypeReference", String.class);
        method.setAccessible(true);

        // Relative reference should be prefixed
        String rel = (String) method.invoke(visitor, "Observation");
        assertEquals("http://hl7.org/fhir/StructureDefinition/Observation", rel);

        // Absolute reference should be returned unchanged
        String abs = (String) method.invoke(visitor, "http://example.org/StructureDefinition/Custom");
        assertEquals("http://example.org/StructureDefinition/Custom", abs);
    }

    @Test
    public void testIgnoredTypesSupplierContainsPrimitiveTypes() throws Exception {
        // Use reflection to obtain the supplier field.
        java.lang.reflect.Field field = DependencyResourceVisitorR4.class
                .getDeclaredField("ignoredTypesSupplier");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        com.google.common.base.Supplier<org.checkerframework.checker.nullness.qual.Nullable> supplier =
                (com.google.common.base.Supplier<?>) field.get(visitor);

        // The supplier should contain the primitive type "boolean"
        java.util.Set<String> ignored = (java.util.Set<String>) supplier.get();
        assertTrue(ignored.contains("boolean"));
        assertTrue(ignored.contains("string"));
        // and also a FHIRPath type
        assertTrue(ignored.contains("http://hl7.org/fhirpath/System.Boolean"));
    }
}
