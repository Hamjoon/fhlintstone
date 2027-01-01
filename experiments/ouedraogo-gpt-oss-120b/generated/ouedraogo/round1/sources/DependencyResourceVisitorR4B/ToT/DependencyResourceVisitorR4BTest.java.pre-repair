package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4b.model.*;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.net.URISyntaxException;
import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class DependencyResourceVisitorR4BTest {

    private DependencyResourceVisitorR4B visitor;
    private TestCollector collector;

    @Before
    public void setUp() {
        visitor = new DependencyResourceVisitorR4B();
        collector = new TestCollector();
    }

    /** Simple in‑memory collector that records every call. */
    private static class TestCollector implements IDependencyCollector {
        private final Map<Origin, List<String>> collected = new EnumMap<>(Origin.class);

        @Override
        public void collect(String dependency, Origin origin) throws DependencyException {
            collected.computeIfAbsent(origin, k -> new ArrayList<>()).add(dependency);
        }

        @Override
        public void collect(String dependency, Origin origin, String fallback) throws DependencyException {
            // fallback is not used in the class under test – delegate to the two‑arg version.
            collect(dependency, origin);
        }

        List<String> get(Origin origin) {
            return collected.getOrDefault(origin, Collections.emptyList());
        }

        int totalCalls() {
            return collected.values().stream().mapToInt(List::size).sum();
        }
    }

    /* --------------------------------------------------------------------- *
     *  visit() – dispatch tests
     * --------------------------------------------------------------------- */

    @Test
    public void visit_structureDefinition_callsVisitStructureDefinition() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("MyStructure");
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");

        // Add a differential element with a binding that points to a ValueSet.
        ElementDefinition diff = new ElementDefinition();
        diff.setId("diff1");
        diff.setPath("MyStructure.field");
        diff.getBinding()
                .setStrength(BindingStrength.REQUIRED)
                .setValueSet("http://example.org/ValueSet/1");
        sd.getDifferential().addElement(diff);

        visitor.visit(sd, collector);

        // base definition
        assertThat(collector.get(Origin.BASE_DEFINITION), contains("http://hl7.org/fhir/StructureDefinition/DomainResource"));
        // binding value set
        assertThat(collector.get(Origin.BINDING_VALUE_SET), contains("http://example.org/ValueSet/1"));
        // No other origins should have been touched
        assertThat(collector.totalCalls(), is(2));
    }

    @Test
    public void visit_valueSet_callsVisitValueSet() throws Exception {
        ValueSet vs = new ValueSet();
        vs.setId("my-vs");

        ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem("http://loinc.org");
        include.addValueSet("http://example.org/VS/2");
        vs.getCompose().addInclude(include);

        ValueSet.ConceptSetComponent exclude = new ValueSet.ConceptSetComponent();
        exclude.setSystem("http://snomed.info/sct");
        vs.getCompose().addExclude(exclude);

        visitor.visit(vs, collector);

        assertThat(collector.get(Origin.COMPOSE_CODE_SYSTEM), containsInAnyOrder(
                "http://loinc.org", "http://snomed.info/sct"));
        assertThat(collector.get(Origin.COMPOSE_VALUE_SET), contains("http://example.org/VS/2"));
    }

    @Test
    public void visit_codeSystem_callsVisitCodeSystem() throws Exception {
        CodeSystem cs = new CodeSystem();
        cs.setId("my-cs");
        cs.setSupplements("http://hl7.org/fhir/ValueSet/SomeVs");

        visitor.visit(cs, collector);

        assertThat(collector.get(Origin.CODE_SYSTEM_SUPPLEMENTS), contains("http://hl7.org/fhir/ValueSet/SomeVs"));
    }

    @Test
    public void visit_unknownResource_logsWarningAndDoesNotCollect() throws Exception {
        // Create an anonymous implementation of IBaseResource that is not one of the known types.
        IBaseResource unknown = new IBaseResource() {
            @Override public String fhirType() { return "Unknown"; }
            @Override public boolean isEmpty() { return false; }
        };

        // No exception should be thrown and collector stays empty.
        visitor.visit(unknown, collector);
        assertThat(collector.totalCalls(), is(0));
    }

    /* --------------------------------------------------------------------- *
     *  visitStructureDefinition – differential & snapshot handling
     * --------------------------------------------------------------------- */

    @Test
    public void visitStructureDefinition_processesBothDifferentialAndSnapshot() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("Both");
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/BackboneElement");

        // differential element
        ElementDefinition diff = new ElementDefinition();
        diff.setId("diff");
        diff.setPath("Both.diff");
        diff.getBinding()
                .setStrength(BindingStrength.REQUIRED)
                .setValueSet("http://example.org/VS/diff");
        sd.getDifferential().addElement(diff);

        // snapshot element
        ElementDefinition snap = new ElementDefinition();
        snap.setId("snap");
        snap.setPath("Both.snap");
        snap.getBinding()
                .setStrength(BindingStrength.REQUIRED)
                .setValueSet("http://example.org/VS/snap");
        sd.getSnapshot().addElement(snap);

        visitor.visit(sd, collector);

        assertThat(collector.get(Origin.BASE_DEFINITION), contains("http://hl7.org/fhir/StructureDefinition/BackboneElement"));
        assertThat(collector.get(Origin.BINDING_VALUE_SET), containsInAnyOrder(
                "http://example.org/VS/diff", "http://example.org/VS/snap"));
    }

    /* --------------------------------------------------------------------- *
     *  visitElementDefinition – binding strength handling
     * --------------------------------------------------------------------- */

    @Test
    public void visitElementDefinition_ignoresNullAndExampleBindingStrengths() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("nullStrength");
        ed.setPath("test.null");
        ed.getBinding().setStrength(BindingStrength.NULL); // should be ignored

        ElementDefinition ed2 = new ElementDefinition();
        ed2.setId("exampleStrength");
        ed2.setPath("test.example");
        ed2.getBinding().setStrength(BindingStrength.EXAMPLE); // should be ignored

        // invoke private method via reflection to reuse the same logic used by visit()
        Method m = DependencyResourceVisitorR4B.class.getDeclaredMethod(
                "visitElementDefinition", ElementDefinition.class, IDependencyCollector.class, String.class);
        m.setAccessible(true);
        m.invoke(visitor, ed, collector, "parent");
        m.invoke(visitor, ed2, collector, "parent");

        // No binding value set should have been collected
        assertThat(collector.get(Origin.BINDING_VALUE_SET), is(empty()));
    }

    @Test
    public void visitElementDefinition_collectsBindingWhenStrengthIsRequiredAndValueSetPresent() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("required");
        ed.setPath("test.required");
        ed.getBinding()
                .setStrength(BindingStrength.REQUIRED)
                .setValueSet("http://example.org/VS/required");

        Method m = DependencyResourceVisitorR4B.class.getDeclaredMethod(
                "visitElementDefinition", ElementDefinition.class, IDependencyCollector.class, String.class);
        m.setAccessible(true);
        m.invoke(visitor, ed, collector, "parent");

        assertThat(collector.get(Origin.BINDING_VALUE_SET), contains("http://example.org/VS/required"));
    }

    /* --------------------------------------------------------------------- *
     *  visitElementDefinitionType – ignored types, absolute/relative handling,
     *  and error path.
     * --------------------------------------------------------------------- */

    @Test
    public void visitElementDefinitionType_ignoresPrimitiveTypes() throws Exception {
        // Primitive type "string" is part of the ignored set.
        ElementDefinition ed = new ElementDefinition();
        ed.setId("typeTest");
        ed.setPath("test.type");
        ElementDefinition.TypeRefComponent trc = new ElementDefinition.TypeRefComponent();
        trc.setCode("string"); // primitive
        ed.addType(trc);

        Method m = DependencyResourceVisitorR4B.class.getDeclaredMethod(
                "visitElementDefinition", ElementDefinition.class, IDependencyCollector.class, String.class);
        m.setAccessible(true);
        m.invoke(visitor, ed, collector, "parent");

        // No TYPE_CODE dependency should have been recorded.
        assertThat(collector.get(Origin.TYPE_CODE), is(empty()));
    }

    @Test
    public void visitElementDefinitionType_collectsAbsoluteReferenceUnchanged() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("absType");
        ed.setPath("test.abs");
        ElementDefinition.TypeRefComponent trc = new ElementDefinition.TypeRefComponent();
        trc.setCode("http://example.org/StructureDefinition/Custom");
        ed.addType(trc);

        Method m = DependencyResourceVisitorR4B.class.getDeclaredMethod(
                "visitElementDefinition", ElementDefinition.class, IDependencyCollector.class, String.class);
        m.setAccessible(true);
        m.invoke(visitor, ed, collector, "parent");

        assertThat(collector.get(Origin.TYPE_CODE), contains("http://example.org/StructureDefinition/Custom"));
    }

    @Test
    public void visitElementDefinitionType_convertsRelativeReferenceToAbsolute() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("relType");
        ed.setPath("test.rel");
        ElementDefinition.TypeRefComponent trc = new ElementDefinition.TypeRefComponent();
        trc.setCode("CustomType");
        ed.addType(trc);

        Method m = DependencyResourceVisitorR4B.class.getDeclaredMethod(
                "visitElementDefinition", ElementDefinition.class, IDependencyCollector.class, String.class);
        m.setAccessible(true);
        m.invoke(visitor, ed, collector, "parent");

        assertThat(collector.get(Origin.TYPE_CODE),
                contains("http://hl7.org/fhir/StructureDefinition/CustomType"));
    }

    @Test
    public void visitElementDefinitionType_throwsDependencyExceptionOnInvalidUri() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("badUri");
        ed.setPath("test.bad");
        ElementDefinition.TypeRefComponent trc = new ElementDefinition.TypeRefComponent();
        trc.setCode("://baduri"); // malformed URI
        ed.addType(trc);

        Method m = DependencyResourceVisitorR4B.class.getDeclaredMethod(
                "visitElementDefinition", ElementDefinition.class, IDependencyCollector.class, String.class);
        m.setAccessible(true);

        try {
            m.invoke(visitor, ed, collector, "parent");
            fail("Expected an InvocationTargetException wrapping DependencyException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getCause(), instanceOf(DependencyException.class));
            assertThat(e.getCause().getMessage(), containsString("Invalid URI"));
        }
    }

    /* --------------------------------------------------------------------- *
     *  makeAbsoluteTypeReference – direct reflection test
     * --------------------------------------------------------------------- */

    @Test
    public void makeAbsoluteTypeReference_returnsAbsoluteWhenAlreadyAbsolute() throws Exception {
        Method makeAbs = DependencyResourceVisitorR4B.class.getDeclaredMethod("makeAbsoluteTypeReference", String.class);
        makeAbs.setAccessible(true);

        String result = (String) makeAbs.invoke(visitor, "http://example.org/StructureDefinition/Foo");
        assertThat(result, is("http://example.org/StructureDefinition/Foo"));
    }

    @Test
    public void makeAbsoluteTypeReference_prependsBaseWhenRelative() throws Exception {
        Method makeAbs = DependencyResourceVisitorR4B.class.getDeclaredMethod("makeAbsoluteTypeReference", String.class);
        makeAbs.setAccessible(true);

        String result = (String) makeAbs.invoke(visitor, "FooBar");
        assertThat(result, is("http://hl7.org/fhir/StructureDefinition/FooBar"));
    }

    /* --------------------------------------------------------------------- *
     *  visitValueSetComponents – system & valueSet handling
     * --------------------------------------------------------------------- */

    @Test
    public void visitValueSetComponents_collectsSystemAndValueSets() throws Exception {
        // Build a component list manually.
        ConceptSetComponent comp1 = new ConceptSetComponent();
        comp1.setSystem("http://loinc.org");
        comp1.addValueSet("http://example.org/VS/1");

        ConceptSetComponent comp2 = new ConceptSetComponent();
        comp2.setSystem("http://snomed.info/sct");
        // no valueSet for comp2

        Method m = DependencyResourceVisitorR4B.class.getDeclaredMethod(
                "visitValueSetComponents", IDependencyCollector.class, List.class, String.class);
        m.setAccessible(true);
        m.invoke(visitor, collector, Arrays.asList(comp1, comp2), "include");

        assertThat(collector.get(Origin.COMPOSE_CODE_SYSTEM), containsInAnyOrder(
                "http://loinc.org", "http://snomed.info/sct"));
        assertThat(collector.get(Origin.COMPOSE_VALUE_SET), contains("http://example.org/VS/1"));
    }

    /* --------------------------------------------------------------------- *
     *  Helper – verify collected dependencies
     * --------------------------------------------------------------------- */

    private static void assertCollected(TestCollector collector, Origin origin, String... expected) {
        List<String> actual = collector.get(origin);
        assertThat("Collected for " + origin, actual, containsInAnyOrder(expected));
    }
}
