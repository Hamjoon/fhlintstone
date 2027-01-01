package de.fhlintstone.accessors.dependencies;

// ---------------------------------------------------------------------------
// imports
// ---------------------------------------------------------------------------
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4b.model.*;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

// ---------------------------------------------------------------------------
// Test class
// ---------------------------------------------------------------------------
public class DependencyResourceVisitorR4BTest {

    /** Simple collector that stores every (dependency,origin) pair. */
    private static class TestCollector implements IDependencyCollector {
        final List<Pair> collected = new ArrayList<>();

        static class Pair {
            final String dependency;
            final Origin origin;
            Pair(String d, Origin o) { this.dependency = d; this.origin = o; }
        }

        @Override
        public void collect(String dependency, Origin origin) throws DependencyException {
            collected.add(new Pair(dependency, origin));
        }

        @Override
        public void collect(String dependency, Origin origin, String fallback) throws DependencyException {
            // the visitor never calls the three‑argument overload – implement for completeness
            collect(dependency, origin);
        }

        /** Helper to check whether a given (dependency,origin) was recorded. */
        boolean contains(String dep, Origin org) {
            return collected.stream().anyMatch(p -> p.dependency.equals(dep) && p.origin == org);
        }
    }

    // -----------------------------------------------------------------------
    // 1.  Basic constructor test
    // -----------------------------------------------------------------------
    @Test
    public void testConstructorCreatesInstance() {
        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        assertNotNull(visitor);
    }

    // -----------------------------------------------------------------------
    // 2.  Basic visit() test – unknown resource (Patient) triggers no collection
    // -----------------------------------------------------------------------
    @Test
    public void testVisit_UnknownResourceDoesNotCollect() throws Exception {
        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        Patient patient = new Patient();   // implements IBaseResource but not handled
        visitor.visit(patient, collector);

        assertTrue("Collector must be empty for unknown resource", collector.collected.isEmpty());
    }

    // -----------------------------------------------------------------------
    // 3.  StructureDefinition – baseDefinition & differential type handling
    // -----------------------------------------------------------------------
    @Test
    public void testVisit_StructureDefinition_CollectsBaseAndType() throws Exception {
        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        StructureDefinition sd = new StructureDefinition();
        sd.setId("MySD");
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");

        // differential element with a non‑ignored relative type code
        ElementDefinition diffElem = new ElementDefinition();
        diffElem.setId("elem1");
        TypeRefComponent type = diffElem.addType();
        type.setCode("CustomType");                     // not in ignored list → must be collected
        // also add a profile (absolute URL) and a targetProfile (relative)
        type.addProfile("http://example.org/ProfileA");
        type.addTargetProfile("TargetProfileB");

        sd.getDifferential().addElement(diffElem);

        visitor.visit(sd, collector);

        // base definition must be collected
        assertTrue(collector.contains("http://hl7.org/fhir/StructureDefinition/DomainResource",
                Origin.BASE_DEFINITION));

        // type.code → absolute URI
        assertTrue(collector.contains("http://hl7.org/fhir/StructureDefinition/CustomType",
                Origin.TYPE_CODE));

        // profile (absolute) → collected unchanged
        assertTrue(collector.contains("http://example.org/ProfileA",
                Origin.TYPE_PROFILE));

        // targetProfile (relative) → made absolute
        assertTrue(collector.contains("http://hl7.org/fhir/StructureDefinition/TargetProfileB",
                Origin.TYPE_TARGET_PROFILE));
    }

    // -----------------------------------------------------------------------
    // 4.  StructureDefinition – ignored primitive type (should NOT be collected)
    // -----------------------------------------------------------------------
    @Test
    public void testVisit_StructureDefinition_IgnoresPrimitiveType() throws Exception {
        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        StructureDefinition sd = new StructureDefinition();
        sd.setId("IgnoredSD");
        ElementDefinition elem = new ElementDefinition();
        elem.setId("elemIgn");
        elem.addType().setCode("string");   // primitive – listed in ignoredTypesSupplier
        sd.getDifferential().addElement(elem);

        visitor.visit(sd, collector);
        assertFalse("Primitive type 'string' must be ignored",
                collector.collected.stream().anyMatch(p -> p.origin == Origin.TYPE_CODE));
    }

    // -----------------------------------------------------------------------
    // 5.  StructureDefinition – malformed type reference → DependencyException
    // -----------------------------------------------------------------------
    @Test(expected = DependencyException.class)
    public void testVisit_StructureDefinition_MalformedTypeThrows() throws Exception {
        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        StructureDefinition sd = new StructureDefinition();
        sd.setId("BadSD");
        ElementDefinition elem = new ElementDefinition();
        elem.setId("elemBad");
        // an illegal URI fragment (space) will cause URISyntaxException inside makeAbsolute...
        elem.addType().setCode("http://[");
        sd.getDifferential().addElement(elem);

        visitor.visit(sd, collector);   // must throw DependencyException
    }

    // -----------------------------------------------------------------------
    // 6.  ElementDefinition binding – different strengths and presence/absence of valueSet
    // -----------------------------------------------------------------------
    @Test
    public void testVisit_ElementDefinition_BindingScenarios() throws Exception {
        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        StructureDefinition sd = new StructureDefinition();
        sd.setId("BindingSD");

        // 6a) Strength NULL – should be ignored (no collection)
        ElementDefinition eNull = new ElementDefinition();
        eNull.setId("eNull");
        ElementDefinition.ElementDefinitionBindingComponent bNull = new ElementDefinition.ElementDefinitionBindingComponent();
        bNull.setStrength(null); // explicit null → treated as NULL
        eNull.setBinding(bNull);
        sd.getDifferential().addElement(eNull);

        // 6b) Strength EXAMPLE – ignored as well
        ElementDefinition eExample = new ElementDefinition();
        eExample.setId("eExample");
        ElementDefinition.ElementDefinitionBindingComponent bExample = new ElementDefinition.ElementDefinitionBindingComponent();
        bExample.setStrength(BindingStrength.EXAMPLE);
        eExample.setBinding(bExample);
        sd.getDifferential().addElement(eExample);

        // 6c) Strength REQUIRED with a valueSet – must be collected
        ElementDefinition eReq = new ElementDefinition();
        eReq.setId("eReq");
        ElementDefinition.ElementDefinitionBindingComponent bReq = new ElementDefinition.ElementDefinitionBindingComponent();
        bReq.setStrength(BindingStrength.REQUIRED);
        bReq.setValueSet("http://example.org/ValueSet/VS1");
        eReq.setBinding(bReq);
        sd.getDifferential().addElement(eReq);

        // 6d) Strength REQUIRED without valueSet – only a warning, no collection
        ElementDefinition eReqNoVS = new ElementDefinition();
        eReqNoVS.setId("eReqNoVS");
        ElementDefinition.ElementDefinitionBindingComponent bReqNoVS = new ElementDefinition.ElementDefinitionBindingComponent();
        bReqNoVS.setStrength(BindingStrength.REQUIRED);
        // no valueSet set
        eReqNoVS.setBinding(bReqNoVS);
        sd.getDifferential().addElement(eReqNoVS);

        visitor.visit(sd, collector);

        // only the REQUIRED+valueSet case should have resulted in a collection
        assertTrue(collector.contains("http://example.org/ValueSet/VS1", Origin.BINDING_VALUE_SET));

        // ensure that no other bindings produced a collection
        long bindingCollections = collector.collected.stream()
                .filter(p -> p.origin == Origin.BINDING_VALUE_SET).count();
        assertEquals("Exactly one binding collection expected", 1, bindingCollections);
    }

    // -----------------------------------------------------------------------
    // 7.  ValueSet – include & exclude components (system & valueSet)
    // -----------------------------------------------------------------------
    @Test
    public void testVisit_ValueSet_CollectsComposeComponents() throws Exception {
        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        ValueSet vs = new ValueSet();
        vs.setId("VS-Test");

        // compose with include
        ValueSet.ConceptSetComponent inc = vs.getCompose().addInclude();
        inc.setSystem("http://loinc.org");
        inc.addValueSet("http://example.org/ValueSet/IncVS1");
        inc.addValueSet("http://example.org/ValueSet/IncVS2");

        // compose with exclude
        ValueSet.ConceptSetComponent exc = vs.getCompose().addExclude();
        exc.setSystem("http://snomed.info/sct");
        exc.addValueSet("http://example.org/ValueSet/ExcVS");

        visitor.visit(vs, collector);

        // include system
        assertTrue(collector.contains("http://loinc.org", Origin.COMPOSE_CODE_SYSTEM));
        // include valueSets
        assertTrue(collector.contains("http://example.org/ValueSet/IncVS1", Origin.COMPOSE_VALUE_SET));
        assertTrue(collector.contains("http://example.org/ValueSet/IncVS2", Origin.COMPOSE_VALUE_SET));

        // exclude system
        assertTrue(collector.contains("http://snomed.info/sct", Origin.COMPOSE_CODE_SYSTEM));
        // exclude valueSet
        assertTrue(collector.contains("http://example.org/ValueSet/ExcVS", Origin.COMPOSE_VALUE_SET));
    }

    // -----------------------------------------------------------------------
    // 8.  CodeSystem – supplements URL collection
    // -----------------------------------------------------------------------
    @Test
    public void testVisit_CodeSystem_CollectsSupplements() throws Exception {
        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        CodeSystem cs = new CodeSystem();
        cs.setId("CS-Test");
        cs.setSupplements("http://example.org/ValueSet/CS-Supplements");

        visitor.visit(cs, collector);

        assertTrue(collector.contains("http://example.org/ValueSet/CS-Supplements",
                Origin.CODE_SYSTEM_SUPPLEMENTS));
    }

    // -----------------------------------------------------------------------
    // 9.  Null arguments – expect NullPointerException (the visitor does not guard)
    // -----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testVisit_NullResourceThrowsNPE() throws Exception {
        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();
        visitor.visit(null, collector);
    }

    @Test(expected = NullPointerException.class)
    public void testVisit_NullCollectorThrowsNPE() throws Exception {
        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        StructureDefinition sd = new StructureDefinition();
        visitor.visit(sd, null);
    }
}
