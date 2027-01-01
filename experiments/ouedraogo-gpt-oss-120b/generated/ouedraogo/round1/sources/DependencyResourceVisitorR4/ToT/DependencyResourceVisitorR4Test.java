package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import org.hl7.fhir.r4.model.*;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class DependencyResourceVisitorR4Test {

    private DependencyResourceVisitorR4 visitor;
    private TestCollector collector;

    @Before
    public void setUp() {
        visitor = new DependencyResourceVisitorR4();
        collector = new TestCollector();
    }

    /** Simple collector that records every call to {@link IDependencyCollector}. */
    private static class TestCollector implements IDependencyCollector {

        static class Entry {
            final String dependency;
            final Origin origin;
            final String fallback; // may be null

            Entry(String dependency, Origin origin, String fallback) {
                this.dependency = dependency;
                this.origin = origin;
                this.fallback = fallback;
            }

            Entry(String dependency, Origin origin) {
                this(dependency, origin, null);
            }
        }

        final List<Entry> entries = new ArrayList<>();

        @Override
        public void collect(String dependency, Origin origin) {
            entries.add(new Entry(dependency, origin));
        }

        @Override
        public void collect(String dependency, Origin origin, String fallback) {
            entries.add(new Entry(dependency, origin, fallback));
        }

        List<Entry> getEntries() {
            return entries;
        }
    }

    /** --------------------------------------------------------------
     *  Tests for the public {@code visit} dispatcher
     *  -------------------------------------------------------------- */
    @Test
    public void testVisitDispatchStructureDefinition() throws Exception {
        // Build a minimal StructureDefinition with a base definition and a differential element
        StructureDefinition sd = new StructureDefinition();
        sd.setId("TestSD");
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");

        // differential element with a binding that points to a ValueSet
        ElementDefinition diff = new ElementDefinition();
        diff.setId("diff1");
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(Enumerations.BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/ValueSet/TestVS");
        diff.setBinding(binding);
        sd.getDifferential().addElement(diff);

        visitor.visit(sd, collector);

        // Expect two dependencies:
        // 1) the base definition (Origin.BASE_DEFINITION)
        // 2) the binding value set (Origin.BINDING_VALUE_SET)
        assertEquals(2, collector.getEntries().size());

        assertTrue(collector.getEntries().stream()
                .anyMatch(e -> e.dependency.equals("http://hl7.org/fhir/StructureDefinition/DomainResource")
                        && e.origin == Origin.BASE_DEFINITION));

        assertTrue(collector.getEntries().stream()
                .anyMatch(e -> e.dependency.equals("http://example.org/ValueSet/TestVS")
                        && e.origin == Origin.BINDING_VALUE_SET));
    }

    @Test
    public void testVisitDispatchValueSet() throws Exception {
        ValueSet vs = new ValueSet();
        vs.setId("test-vs");
        ValueSet.ValueSetComposeComponent compose = vs.getCompose();
        // include a system and a value set reference
        ValueSet.ConceptSetComponent include = compose.addInclude();
        include.setSystem("http://loinc.org");
        include.addValueSet("http://example.org/ValueSet/OtherVS");

        // exclude a system only
        ValueSet.ConceptSetComponent exclude = compose.addExclude();
        exclude.setSystem("http://snomed.info/sct");

        visitor.visit(vs, collector);

        // Expect three collections: one system (include), one valueSet (include), one system (exclude)
        assertEquals(3, collector.getEntries().size());

        assertTrue(collector.getEntries().stream()
                .anyMatch(e -> e.dependency.equals("http://loinc.org") && e.origin == Origin.COMPOSE_CODE_SYSTEM));

        assertTrue(collector.getEntries().stream()
                .anyMatch(e -> e.dependency.equals("http://example.org/ValueSet/OtherVS") && e.origin == Origin.COMPOSE_VALUE_SET));

        assertTrue(collector.getEntries().stream()
                .anyMatch(e -> e.dependency.equals("http://snomed.info/sct") && e.origin == Origin.COMPOSE_CODE_SYSTEM));
    }

    @Test
    public void testVisitDispatchCodeSystem() throws Exception {
        CodeSystem cs = new CodeSystem();
        cs.setId("codeSys");
        cs.setSupplements("http://hl7.org/fhir/ValueSet/SomeVS");

        visitor.visit(cs, collector);

        assertEquals(1, collector.getEntries().size());
        TestCollector.Entry entry = collector.getEntries().get(0);
        assertEquals("http://hl7.org/fhir/ValueSet/SomeVS", entry.dependency);
        assertEquals(Origin.CODE_SYSTEM_SUPPLEMENTS, entry.origin);
    }

    /** --------------------------------------------------------------
     *  Tests for {@code visitElementDefinitionBase}
     *  -------------------------------------------------------------- */
    @Test
    public void testVisitElementDefinitionBase_nullStrength() throws Exception {
        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem1");
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        // No strength set -> defaults to NULL
        elem.setBinding(binding);

        // invoke the private helper via reflection
        Method method = DependencyResourceVisitorR4.class
                .getDeclaredMethod("visitElementDefinitionBase", ElementDefinition.class, IDependencyCollector.class, String.class);
        method.setAccessible(true);
        method.invoke(visitor, elem, collector, "testLocation");

        // No collection expected because strength is NULL
        assertTrue(collector.getEntries().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionBase_exampleStrength() throws Exception {
        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem2");
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(Enumerations.BindingStrength.EXAMPLE);
        binding.setValueSet("http://example.org/ValueSet/IgnoreMe");
        elem.setBinding(binding);

        Method method = DependencyResourceVisitorR4.class
                .getDeclaredMethod("visitElementDefinitionBase", ElementDefinition.class, IDependencyCollector.class, String.class);
        method.setAccessible(true);
        method.invoke(visitor, elem, collector, "loc");

        // EXAMPLE strength should be ignored -> no collection
        assertTrue(collector.getEntries().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionBase_withValueSet() throws Exception {
        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem3");
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(Enumerations.BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/ValueSet/RealVS");
        elem.setBinding(binding);

        Method method = DependencyResourceVisitorR4.class
                .getDeclaredMethod("visitElementDefinitionBase", ElementDefinition.class, IDependencyCollector.class, String.class);
        method.setAccessible(true);
        method.invoke(visitor, elem, collector, "loc");

        assertEquals(1, collector.getEntries().size());
        TestCollector.Entry entry = collector.getEntries().get(0);
        assertEquals("http://example.org/ValueSet/RealVS", entry.dependency);
        assertEquals(Origin.BINDING_VALUE_SET, entry.origin);
    }

    /** --------------------------------------------------------------
     *  Tests for {@code visitElementDefinitionType}
     *  -------------------------------------------------------------- */
    @Test
    public void testVisitElementDefinitionType_ignoredPrimitive() throws Exception {
        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem4");
        // type code that is in the ignored list ("string")
        elem.addType().setCode("string");

        Method method = DependencyResourceVisitorR4.class
                .getDeclaredMethod("visitElementDefinitionType", ElementDefinition.class, IDependencyCollector.class, String.class);
        method.setAccessible(true);
        method.invoke(visitor, elem, collector, "loc");

        // No dependency should be recorded because "string" is ignored
        assertTrue(collector.getEntries().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionType_absoluteReference() throws Exception {
        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem5");
        elem.addType().setCode("http://example.org/StructureDefinition/AbsoluteType");

        Method method = DependencyResourceVisitorR4.class
                .getDeclaredMethod("visitElementDefinitionType", ElementDefinition.class, IDependencyCollector.class, String.class);
        method.setAccessible(true);
        method.invoke(visitor, elem, collector, "loc");

        assertEquals(1, collector.getEntries().size());
        TestCollector.Entry entry = collector.getEntries().get(0);
        assertEquals("http://example.org/StructureDefinition/AbsoluteType", entry.dependency);
        assertEquals(Origin.TYPE_CODE, entry.origin);
    }

    @Test
    public void testVisitElementDefinitionType_relativeReference() throws Exception {
        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem6");
        elem.addType().setCode("MyCustomType");

        Method method = DependencyResourceVisitorR4.class
                .getDeclaredMethod("visitElementDefinitionType", ElementDefinition.class, IDependencyCollector.class, String.class);
        method.setAccessible(true);
        method.invoke(visitor, elem, collector, "loc");

        assertEquals(1, collector.getEntries().size());
        TestCollector.Entry entry = collector.getEntries().get(0);
        assertEquals("http://hl7.org/fhir/StructureDefinition/MyCustomType", entry.dependency);
        assertEquals(Origin.TYPE_CODE, entry.origin);
    }

    @Test(expected = DependencyException.class)
    public void testVisitElementDefinitionType_invalidUri() throws Exception {
        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem7");
        // This string will cause URISyntaxException when prefixed with the base URL
        elem.addType().setCode("ht tp://bad");

        Method method = DependencyResourceVisitorR4.class
                .getDeclaredMethod("visitElementDefinitionType", ElementDefinition.class, IDependencyCollector.class, String.class);
        method.setAccessible(true);
        method.invoke(visitor, elem, collector, "loc");
        // Expect DependencyException to be thrown
    }

    /** --------------------------------------------------------------
     *  Direct test of the private {@code makeAbsoluteTypeReference}
     *  -------------------------------------------------------------- */
    @Test
    public void testMakeAbsoluteTypeReference_absolute() throws Exception {
        Method method = DependencyResourceVisitorR4.class
                .getDeclaredMethod("makeAbsoluteTypeReference", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(visitor, "http://example.org/StructureDefinition/Exact");
        assertEquals("http://example.org/StructureDefinition/Exact", result);
    }

    @Test
    public void testMakeAbsoluteTypeReference_relative() throws Exception {
        Method method = DependencyResourceVisitorR4.class
                .getDeclaredMethod("makeAbsoluteTypeReference", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(visitor, "RelativeType");
        assertEquals("http://hl7.org/fhir/StructureDefinition/RelativeType", result);
    }

    /** --------------------------------------------------------------
     *  Tests for {@code visitValueSetComponents} via the public compose method
     *  -------------------------------------------------------------- */
    @Test
    public void testVisitValueSetCompose_includeAndExclude() throws Exception {
        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = vs.getCompose();

        // include component
        ValueSet.ConceptSetComponent inc = compose.addInclude();
        inc.setSystem("http://loinc.org");
        inc.addValueSet("http://example.org/ValueSet/IncVS");

        // exclude component
        ValueSet.ConceptSetComponent exc = compose.addExclude();
        exc.setSystem("http://snomed.info/sct");
        exc.addValueSet("http://example.org/ValueSet/ExcVS");

        visitor.visitValueSetCompose(vs, collector);

        assertEquals(4, collector.getEntries().size());

        assertTrue(collector.getEntries().stream()
                .anyMatch(e -> e.dependency.equals("http://loinc.org") && e.origin == Origin.COMPOSE_CODE_SYSTEM));

        assertTrue(collector.getEntries().stream()
                .anyMatch(e -> e.dependency.equals("http://example.org/ValueSet/IncVS") && e.origin == Origin.COMPOSE_VALUE_SET));

        assertTrue(collector.getEntries().stream()
                .anyMatch(e -> e.dependency.equals("http://snomed.info/sct") && e.origin == Origin.COMPOSE_CODE_SYSTEM));

        assertTrue(collector.getEntries().stream()
                .anyMatch(e -> e.dependency.equals("http://example.org/ValueSet/ExcVS") && e.origin == Origin.COMPOSE_VALUE_SET));
    }

    /** --------------------------------------------------------------
     *  Tests for {@code visitCodeSystem} supplements handling
     *  -------------------------------------------------------------- */
    @Test
    public void testVisitCodeSystem_noSupplements() throws Exception {
        CodeSystem cs = new CodeSystem();
        cs.setId("csNoSupp");
        // No supplements set
        visitor.visit(cs, collector);
        // No dependency should be collected
        assertTrue(collector.getEntries().isEmpty());
    }
}
