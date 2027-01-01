package de.fhlintstone.accessors.dependencies;
import de.fhlintstone.accessors.model.BindingStrength;


import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import org.hl7.fhir.r4b.model.*;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DependencyResourceVisitorR4BTest {

    /** Simple in‑memory collector that records every call to {@link IDependencyCollector}. */
    private static class TestCollector implements IDependencyCollector {
        static class Record {
            final String dependency;
            final Origin origin;

            Record(String dependency, Origin origin) {
                this.dependency = dependency;
                this.origin = origin;
            }

            @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof Record)) return false;
                Record that = (Record) o;
                return dependency.equals(that.dependency) && origin == that.origin;
            }

            @Override
            public int hashCode() {
                return 31 * dependency.hashCode() + origin.hashCode();
            }

            @Override
            public String toString() {
                return "Record{" + "dependency='" + dependency + '\'' + ", origin=" + origin + '}';
            }
        }

        private final List<Record> records = new ArrayList<>();

        @Override
        public void collect(String dependency, Origin origin) {
            records.add(new Record(dependency, origin));
        }

        @Override
        public void collect(String dependency, Origin origin, String fallback) {
            // fallback not used in the tested code – delegate to the two‑argument version.
            collect(dependency, origin);
        }

        List<Record> getRecords() {
            return records;
        }
    }

    /** Helper to build an {@link ElementDefinition} with the requested characteristics. */
    private static ElementDefinition buildElementDefinition(
            String id,
            String name,
            BindingStrength strength,
            String bindingValueSet,
            String code,
            List<TypeRefComponent> types) {

        ElementDefinition ed = new ElementDefinition();
        ed.setId(id);
        ed.setName(name);

        if (strength != null) {
            ElementDefinition.ElementDefinitionBindingComponent binding =
                    new ElementDefinition.ElementDefinitionBindingComponent();
            binding.setStrength(strength);
            if (bindingValueSet != null) {
                binding.setValueSet(bindingValueSet);
            }
            ed.setBinding(binding);
        }

        if (code != null) {
            ed.setCode(new CodeType(code));
        }

        if (types != null) {
            for (TypeRefComponent t : types) {
                ed.addType(t);
            }
        }

        return ed;
    }

    /** Helper to create a {@link TypeRefComponent} with the supplied values. */
    private static TypeRefComponent buildTypeRef(String code,
                                                  List<String> profiles,
                                                  List<String> targetProfiles) {
        TypeRefComponent tr = new TypeRefComponent();
        tr.setCode(code);
        if (profiles != null) {
            for (String p : profiles) {
                tr.addProfile(p);
            }
        }
        if (targetProfiles != null) {
            for (String tp : targetProfiles) {
                tr.addTargetProfile(tp);
            }
        }
        return tr;
    }

    @Test
    public void testVisitStructureDefinitionCollectsAllRelevantDependencies() throws Exception {
        // ----- Build a StructureDefinition with a rich differential element -----
        StructureDefinition sd = new StructureDefinition();
        sd.setId("MyStructure");
        sd.setBaseDefinition("http://example.org/BaseDef");
        sd.addContextInvariant("someInvariant");

        // Type components
        TypeRefComponent ignoredType = buildTypeRef("string", null, null); // primitive → ignored
        TypeRefComponent customType = buildTypeRef(
                "CustomType",
                List.of("http://example.org/ProfileA"),
                List.of("http://example.org/TargetProfileB")
        );

        // ElementDefinition with binding (REQUIRED + valueSet) and a code
        ElementDefinition element = buildElementDefinition(
                "elem1",
                "myElement",
                BindingStrength.REQUIRED,
                "http://example.org/BindingVS",
                "myCode",
                List.of(ignoredType, customType)
        );

        // Differential
        StructureDefinition.StructureDefinitionDifferentialComponent diff =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        diff.addElement(element);
        sd.setDifferential(diff);

        // Snapshot (empty – just to verify that processing works without NPE)
        StructureDefinition.StructureDefinitionSnapshotComponent snapshot =
                new StructureDefinition.StructureDefinitionSnapshotComponent();
        sd.setSnapshot(snapshot);

        // ----- Run the visitor -----
        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        visitor.visit(sd, collector);

        // ----- Verify collected dependencies -----
        List<TestCollector.Record> expected = List.of(
                new TestCollector.Record("http://example.org/BaseDef", Origin.BASE_DEFINITION),
                new TestCollector.Record("http://example.org/BindingVS", Origin.BINDING_VALUE_SET),
                // CustomType is not a primitive → absolute URI is created
                new TestCollector.Record(
                        "http://hl7.org/fhir/StructureDefinition/CustomType",
                        Origin.TYPE_CODE),
                new TestCollector.Record(
                        "http://example.org/ProfileA",
                        Origin.TYPE_PROFILE),
                new TestCollector.Record(
                        "http://example.org/TargetProfileB",
                        Origin.TYPE_TARGET_PROFILE)
        );

        assertThat(collector.getRecords(), containsInAnyOrder(expected.toArray()));
    }

    @Test
    public void testVisitStructureDefinitionIgnoresPrimitiveTypesAndHandlesNullBinding() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("IgnorePrimitives");
        sd.setBaseDefinition("http://example.org/BaseDef");

        // Element with NULL binding strength (should be ignored) and primitive type "boolean"
        TypeRefComponent primitiveType = buildTypeRef("boolean", null, null);
        ElementDefinition element = buildElementDefinition(
                "elem2",
                "element2",
                BindingStrength.NULL,
                null,
                null,
                List.of(primitiveType)
        );

        StructureDefinition.StructureDefinitionDifferentialComponent diff =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        diff.addElement(element);
        sd.setDifferential(diff);

        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        visitor.visit(sd, collector);

        // Only the base definition should be collected; all other things are ignored.
        List<TestCollector.Record> expected = List.of(
                new TestCollector.Record("http://example.org/BaseDef", Origin.BASE_DEFINITION)
        );

        assertThat(collector.getRecords(), containsInAnyOrder(expected.toArray()));
    }

    @Test(expected = DependencyException.class)
    public void testInvalidTypeReferenceThrowsDependencyException() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("InvalidType");
        sd.setBaseDefinition("http://example.org/BaseDef");

        // Type with an illegal URI (space character) – will cause URISyntaxException
        TypeRefComponent badType = buildTypeRef("invalid uri", null, null);
        ElementDefinition element = buildElementDefinition(
                "elem3",
                "badElement",
                BindingStrength.REQUIRED,
                "http://example.org/BindingVS",
                null,
                List.of(badType)
        );

        StructureDefinition.StructureDefinitionDifferentialComponent diff =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        diff.addElement(element);
        sd.setDifferential(diff);

        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        // Expect DependencyException because makeAbsoluteTypeReference cannot parse the bad URI.
        visitor.visit(sd, collector);
    }

    @Test
    public void testVisitValueSetCollectsComposeDependencies() throws Exception {
        ValueSet vs = new ValueSet();
        vs.setId("myVS");

        // Compose with include and exclude components
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();

        ConceptSetComponent include = new ConceptSetComponent();
        include.setSystem("http://example.org/systemA");
        include.addValueSet("http://example.org/vsInclude1");
        include.addValueSet("http://example.org/vsInclude2");

        ConceptSetComponent exclude = new ConceptSetComponent();
        exclude.setSystem("http://example.org/systemB");
        exclude.addValueSet("http://example.org/vsExclude");

        compose.addInclude(include);
        compose.addExclude(exclude);
        vs.setCompose(compose);

        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        visitor.visit(vs, collector);

        List<TestCollector.Record> expected = List.of(
                new TestCollector.Record("http://example.org/systemA", Origin.COMPOSE_CODE_SYSTEM),
                new TestCollector.Record("http://example.org/vsInclude1", Origin.COMPOSE_VALUE_SET),
                new TestCollector.Record("http://example.org/vsInclude2", Origin.COMPOSE_VALUE_SET),
                new TestCollector.Record("http://example.org/systemB", Origin.COMPOSE_CODE_SYSTEM),
                new TestCollector.Record("http://example.org/vsExclude", Origin.COMPOSE_VALUE_SET)
        );

        assertThat(collector.getRecords(), containsInAnyOrder(expected.toArray()));
    }

    @Test
    public void testVisitCodeSystemCollectsSupplementsDependency() throws Exception {
        CodeSystem cs = new CodeSystem();
        cs.setId("myCS");
        cs.setSupplements("http://example.org/supplementsVS");

        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        visitor.visit(cs, collector);

        List<TestCollector.Record> expected = List.of(
                new TestCollector.Record("http://example.org/supplementsVS", Origin.CODE_SYSTEM_SUPPLEMENTS)
        );

        assertThat(collector.getRecords(), containsInAnyOrder(expected.toArray()));
    }

    @Test
    public void testVisitUnknownResourceIsIgnoredGracefully() throws Exception {
        // Patient is a known FHIR resource but not handled by the visitor.
        Patient patient = new Patient();
        patient.setId("patient1");

        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        // Should not throw and should not collect anything.
        visitor.visit(patient, collector);

        assertThat(collector.getRecords(), is(empty()));
    }
}
