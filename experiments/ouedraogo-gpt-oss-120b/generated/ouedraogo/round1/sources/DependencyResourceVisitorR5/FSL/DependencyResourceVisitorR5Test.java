package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import org.hl7.fhir.r5.model.*;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class DependencyResourceVisitorR5Test {

    /** Simple in‑memory collector that records every call to {@link IDependencyCollector#collect(String, Origin)}. */
    private static class TestCollector implements IDependencyCollector {
        static class Entry {
            final String dependency;
            final Origin origin;
            Entry(String dependency, Origin origin) {
                this.dependency = dependency;
                this.origin = origin;
            }
            @Override public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof Entry)) return false;
                Entry e = (Entry) o;
                return dependency.equals(e.dependency) && origin == e.origin;
            }
            @Override public int hashCode() {
                return dependency.hashCode() * 31 + origin.hashCode();
            }
            @Override public String toString() {
                return "Entry{dependency='" + dependency + '\'' + ", origin=" + origin + '}';
            }
        }

        final List<Entry> entries = new ArrayList<>();

        @Override
        public void collect(String dependency, Origin origin) {
            entries.add(new Entry(dependency, origin));
        }

        @Override
        public void collect(String dependency, Origin origin, String fallback) {
            // fallback variant is not used by the visitor – delegate to the main method
            collect(dependency, origin);
        }
    }

    private DependencyResourceVisitorR5 newVisitor() {
        return new DependencyResourceVisitorR5();
    }

    @Test
    public void testVisitStructureDefinitionBaseDefinitionCollected() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("sd1");
        sd.setBaseDefinition("http://example.org/BaseDef");

        TestCollector collector = new TestCollector();

        newVisitor().visit(sd, collector);

        assertEquals(1, collector.entries.size());
        assertEquals(new TestCollector.Entry("http://example.org/BaseDef", Origin.BASE_DEFINITION),
                collector.entries.get(0));
    }

    @Test
    public void testVisitStructureDefinitionDifferentialBindingCollected() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("sd2");

        // create differential element with a REQUIRED binding that has a valueSet
        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem1");
        elem.setPath("Patient.name");
        elem.getBinding()
                .setStrength(BindingStrength.REQUIRED)
                .setValueSet("http://example.org/ValueSet/VS1");

        sd.getDifferential().addElement(elem);

        TestCollector collector = new TestCollector();

        newVisitor().visit(sd, collector);

        // expect two collections: baseDefinition (none) + the binding valueSet
        assertEquals(1, collector.entries.size());
        assertEquals(new TestCollector.Entry("http://example.org/ValueSet/VS1", Origin.BINDING_VALUE_SET),
                collector.entries.get(0));
    }

    @Test
    public void testVisitStructureDefinitionDifferentialBindingExampleIgnored() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("sd3");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem2");
        elem.setPath("Patient.gender");
        elem.getBinding()
                .setStrength(BindingStrength.EXAMPLE) // should be ignored
                .setValueSet("http://example.org/ValueSet/VS2");

        sd.getDifferential().addElement(elem);

        TestCollector collector = new TestCollector();

        newVisitor().visit(sd, collector);

        // EXAMPLE bindings are ignored – collector must stay empty
        assertTrue("No dependencies should be collected for EXAMPLE binding", collector.entries.isEmpty());
    }

    @Test
    public void testVisitElementDefinitionCodeWarningDoesNotCollect() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("sd4");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem3");
        elem.setPath("Patient.identifier");
        elem.setCode(new CodeType("myCode")); // triggers a warning, no collection

        sd.getSnapshot().addElement(elem);

        TestCollector collector = new TestCollector();

        newVisitor().visit(sd, collector);

        // No dependencies expected
        assertTrue(collector.entries.isEmpty());
    }

    @Test
    public void testVisitElementDefinitionTypeIgnoredPrimitive() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("sd5");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem4");
        elem.setPath("Patient.active");
        // primitive type "boolean" is in the ignored list
        elem.addType().setCode("boolean");

        sd.getSnapshot().addElement(elem);

        TestCollector collector = new TestCollector();

        newVisitor().visit(sd, collector);

        // primitive types are ignored – collector stays empty
        assertTrue(collector.entries.isEmpty());
    }

    @Test
    public void testVisitElementDefinitionTypeCollectedRelativeReference() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("sd6");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem5");
        elem.setPath("Patient.custom");
        // a non‑ignored custom type
        elem.addType().setCode("CustomType");

        sd.getSnapshot().addElement(elem);

        TestCollector collector = new TestCollector();

        newVisitor().visit(sd, collector);

        assertEquals(1, collector.entries.size());
        assertEquals(
                new TestCollector.Entry(
                        "http://hl7.org/fhir/StructureDefinition/CustomType",
                        Origin.TYPE_CODE),
                collector.entries.get(0));
    }

    @Test
    public void testVisitElementDefinitionTypeCollectedAbsoluteReference() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("sd7");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem6");
        elem.setPath("Patient.absolute");
        // absolute URI – should be used unchanged
        elem.addType().setCode("http://example.org/AbsoluteType");

        sd.getSnapshot().addElement(elem);

        TestCollector collector = new TestCollector();

        newVisitor().visit(sd, collector);

        assertEquals(1, collector.entries.size());
        assertEquals(
                new TestCollector.Entry(
                        "http://example.org/AbsoluteType",
                        Origin.TYPE_CODE),
                collector.entries.get(0));
    }

    @Test
    public void testVisitElementDefinitionTypeInvalidUriThrowsDependencyException() {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("sd8");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem7");
        elem.setPath("Patient.bad");
        // malformed URI – visitor should wrap URISyntaxException into DependencyException
        elem.addType().setCode("://bad uri");

        sd.getSnapshot().addElement(elem);

        TestCollector collector = new TestCollector();

        DependencyException thrown = null;
        try {
            newVisitor().visit(sd, collector);
        } catch (DependencyException e) {
            thrown = e;
        }

        assertNotNull("DependencyException expected for malformed type reference", thrown);
        assertTrue(thrown.getMessage().contains("Invalid URI"));
        // collector must stay empty because the processing stopped on the exception
        assertTrue(collector.entries.isEmpty());
    }

    @Test
    public void testVisitValueSetIncludesAndExcludesCollected() throws Exception {
        ValueSet vs = new ValueSet();
        vs.setId("vs1");

        // compose with one include and one exclude component
        ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem("http://example.org/SystemInclude");
        include.addValueSet("http://example.org/IncludedVS");

        ValueSet.ConceptSetComponent exclude = new ValueSet.ConceptSetComponent();
        exclude.setSystem("http://example.org/SystemExclude");
        exclude.addValueSet("http://example.org/ExcludedVS1");
        exclude.addValueSet("http://example.org/ExcludedVS2");

        vs.getCompose().addInclude(include);
        vs.getCompose().addExclude(exclude);

        TestCollector collector = new TestCollector();

        newVisitor().visit(vs, collector);

        // Expected: 1 system from include, 1 system from exclude, 3 valueSet URIs total
        assertEquals(5, collector.entries.size());

        // Helper to check presence
        assertTrue(collector.entries.contains(
                new TestCollector.Entry("http://example.org/SystemInclude", Origin.COMPOSE_CODE_SYSTEM)));
        assertTrue(collector.entries.contains(
                new TestCollector.Entry("http://example.org/SystemExclude", Origin.COMPOSE_CODE_SYSTEM)));

        assertTrue(collector.entries.contains(
                new TestCollector.Entry("http://example.org/IncludedVS", Origin.COMPOSE_VALUE_SET)));
        assertTrue(collector.entries.contains(
                new TestCollector.Entry("http://example.org/ExcludedVS1", Origin.COMPOSE_VALUE_SET)));
        assertTrue(collector.entries.contains(
                new TestCollector.Entry("http://example.org/ExcludedVS2", Origin.COMPOSE_VALUE_SET)));
    }

    @Test
    public void testVisitCodeSystemSupplementsCollected() throws Exception {
        CodeSystem cs = new CodeSystem();
        cs.setId("cs1");
        cs.setSupplements("http://example.org/SupplementVS");

        TestCollector collector = new TestCollector();

        newVisitor().visit(cs, collector);

        assertEquals(1, collector.entries.size());
        assertEquals(
                new TestCollector.Entry("http://example.org/SupplementVS", Origin.CODE_SYSTEM_SUPPLEMENTS),
                collector.entries.get(0));
    }

    @Test
    public void testMakeAbsoluteTypeReferenceAddsBaseWhenRelative() throws Exception {
        // Directly test the private helper via reflection (allowed in a test context)
        DependencyResourceVisitorR5 visitor = newVisitor();

        java.lang.reflect.Method method = DependencyResourceVisitorR5.class
                .getDeclaredMethod("makeAbsoluteTypeReference", String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(visitor, "myType");
        assertEquals("http://hl7.org/fhir/StructureDefinition/myType", result);
    }

    @Test
    public void testMakeAbsoluteTypeReferenceLeavesAbsoluteUnchanged() throws Exception {
        DependencyResourceVisitorR5 visitor = newVisitor();

        java.lang.reflect.Method method = DependencyResourceVisitorR5.class
                .getDeclaredMethod("makeAbsoluteTypeReference", String.class);
        method.setAccessible(true);

        String absolute = "http://example.org/Absolute";
        String result = (String) method.invoke(visitor, absolute);
        assertEquals(absolute, result);
    }
}
