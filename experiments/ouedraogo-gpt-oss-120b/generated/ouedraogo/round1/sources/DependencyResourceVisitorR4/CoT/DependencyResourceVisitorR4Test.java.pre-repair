package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.*;
import org.junit.Before;
import org.junit.Test;

import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DependencyResourceVisitorR4Test {

    /** Simple collector that records every collect(...) call */
    private static class RecordingCollector implements IDependencyCollector {
        static class Record {
            final String dependency;
            final Origin origin;
            final String fallback; // may be null

            Record(String dependency, Origin origin, String fallback) {
                this.dependency = dependency;
                this.origin = origin;
                this.fallback = fallback;
            }
        }

        private final List<Record> records = new ArrayList<>();

        @Override
        public void collect(String dependency, Origin origin) {
            records.add(new Record(dependency, origin, null));
        }

        @Override
        public void collect(String dependency, Origin origin, String fallback) {
            records.add(new Record(dependency, origin, fallback));
        }

        List<Record> getRecords() {
            return records;
        }

        void clear() {
            records.clear();
        }
    }

    private DependencyResourceVisitorR4 visitor;
    private RecordingCollector collector;

    @Before
    public void setUp() {
        visitor = new DependencyResourceVisitorR4();
        collector = new RecordingCollector();
    }

    /** --------------------------------------------------------------------
     *  Public method signatures extracted from DependencyResourceVisitorR4
     *  --------------------------------------------------------------------
     *  public DependencyResourceVisitorR4()
     *  public void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException
     *  public void visitElementDefinitionBase(ElementDefinition elementDefinition,
     *                                          IDependencyCollector collector,
     *                                          String location) throws DependencyException
     *  public void visitElementDefinitionType(ElementDefinition elementDefinition,
     *                                          IDependencyCollector collector,
     *                                          String location) throws DependencyException
     *  public void visitValueSetCompose(ValueSet valueSet,
     *                                   IDependencyCollector collector) throws DependencyException
     * -------------------------------------------------------------------- */

    /** --------------------------- Basic functionality tests --------------------------- */

    @Test
    public void testVisit_WithStructureDefinition_CollectsBaseDefinitionAndElements() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("MyStructure");
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");

        // differential element with a binding that has a value set
        ElementDefinition diffElem = new ElementDefinition();
        diffElem.setId("diff-1");
        diffElem.setPath("MyStructure.field");
        ElementDefinition.ElementDefinitionBindingComponent binding = diffElem.getBinding();
        binding.setStrength(BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/ValueSet/my-vs");
        sd.getDifferential().addElement(diffElem);

        // snapshot element with a type that should be collected (non‑primitive)
        ElementDefinition snapElem = new ElementDefinition();
        snapElem.setId("snap-1");
        snapElem.setPath("MyStructure.other");
        ElementDefinition.TypeRefComponent typeRef = snapElem.addType();
        typeRef.setCode("CustomType");
        sd.getSnapshot().addElement(snapElem);

        visitor.visit(sd, collector);

        // verify base definition collected
        assertThat(collector.getRecords(), hasItem(
                allOf(
                        hasProperty("dependency", is("http://hl7.org/fhir/StructureDefinition/DomainResource")),
                        hasProperty("origin", is(Origin.BASE_DEFINITION))
                )));

        // verify binding value set collected
        assertThat(collector.getRecords(), hasItem(
                allOf(
                        hasProperty("dependency", is("http://example.org/ValueSet/my-vs")),
                        hasProperty("origin", is(Origin.BINDING_VALUE_SET))
                )));

        // verify non‑primitive type collected with absolute URI
        assertThat(collector.getRecords(), hasItem(
                allOf(
                        hasProperty("dependency", is("http://hl7.org/fhir/StructureDefinition/CustomType")),
                        hasProperty("origin", is(Origin.TYPE_CODE))
                )));
    }

    @Test
    public void testVisit_WithValueSet_CollectsComposeDependencies() throws Exception {
        ValueSet vs = new ValueSet();
        vs.setId("my-vs");

        // compose include with system and valueSet references
        ValueSet.ConceptSetComponent include = vs.getCompose().addInclude();
        include.setSystem("http://loinc.org");
        include.addValueSet("http://example.org/ValueSet/inner1");
        include.addValueSet("http://example.org/ValueSet/inner2");

        // compose exclude with only system
        ValueSet.ConceptSetComponent exclude = vs.getCompose().addExclude();
        exclude.setSystem("http://snomed.info/sct");

        visitor.visit(vs, collector);

        // system includes
        assertThat(collector.getRecords(), hasItem(
                allOf(
                        hasProperty("dependency", is("http://loinc.org")),
                        hasProperty("origin", is(Origin.COMPOSE_CODE_SYSTEM))
                )));
        // system exclude
        assertThat(collector.getRecords(), hasItem(
                allOf(
                        hasProperty("dependency", is("http://snomed.info/sct")),
                        hasProperty("origin", is(Origin.COMPOSE_CODE_SYSTEM))
                )));

        // valueSet includes
        assertThat(collector.getRecords(), hasItem(
                allOf(
                        hasProperty("dependency", is("http://example.org/ValueSet/inner1")),
                        hasProperty("origin", is(Origin.COMPOSE_VALUE_SET))
                )));
        assertThat(collector.getRecords(), hasItem(
                allOf(
                        hasProperty("dependency", is("http://example.org/ValueSet/inner2")),
                        hasProperty("origin", is(Origin.COMPOSE_VALUE_SET))
                )));
    }

    @Test
    public void testVisit_WithCodeSystem_CollectsSupplements() throws Exception {
        CodeSystem cs = new CodeSystem();
        cs.setId("my-cs");
        cs.setSupplements("http://example.org/ValueSet/cs-supplement");

        visitor.visit(cs, collector);

        assertThat(collector.getRecords(), hasItem(
                allOf(
                        hasProperty("dependency", is("http://example.org/ValueSet/cs-supplement")),
                        hasProperty("origin", is(Origin.CODE_SYSTEM_SUPPLEMENTS))
                )));
    }

    @Test
    public void testVisit_WithUnknownResource_DoesNotThrow() throws Exception {
        // Create a minimal stub that implements IBaseResource but is not one of the known types.
        IBaseResource unknown = new IBaseResource() {
            @Override public String fhirType() { return "Unknown"; }
        };

        // Should simply log a warning and return without exception.
        visitor.visit(unknown, collector);
        assertTrue("No dependencies should be collected for unknown resource", collector.getRecords().isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testVisit_NullResource_ThrowsNPE() throws Exception {
        visitor.visit(null, collector);
    }

    /** --------------------------- Edge‑case & exception tests --------------------------- */

    @Test
    public void testVisitElementDefinitionBase_WithNullStrength_LogsWarningAndIgnores() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed1");
        // binding without strength but with valueSet
        ed.getBinding().setValueSet("http://example.org/ValueSet/withNoStrength");

        visitor.visitElementDefinitionBase(ed, collector, "testLocation");

        // Because strength is NULL, the method should *not* collect the value set.
        assertTrue("No dependency should be collected when binding strength is NULL", collector.getRecords().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionBase_WithExampleStrength_IgnoresValueSet() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed2");
        ed.getBinding().setStrength(BindingStrength.EXAMPLE);
        ed.getBinding().setValueSet("http://example.org/ValueSet/example");

        visitor.visitElementDefinitionBase(ed, collector, "loc2");

        // Example strength results in no collection
        assertTrue(collector.getRecords().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionBase_WithValidStrengthAndValueSet_Collects() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed3");
        ed.getBinding().setStrength(BindingStrength.REQUIRED);
        ed.getBinding().setValueSet("http://example.org/ValueSet/valid");

        visitor.visitElementDefinitionBase(ed, collector, "loc3");

        assertThat(collector.getRecords(), hasSize(1));
        RecordingCollector.Record rec = collector.getRecords().get(0);
        assertEquals("http://example.org/ValueSet/valid", rec.dependency);
        assertEquals(Origin.BINDING_VALUE_SET, rec.origin);
    }

    @Test
    public void testVisitElementDefinitionType_IgnoredPrimitiveType_IsNotCollected() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed4");
        ElementDefinition.TypeRefComponent typeRef = ed.addType();
        typeRef.setCode("string"); // primitive, should be ignored

        visitor.visitElementDefinitionType(ed, collector, "loc4");

        assertTrue("Primitive 'string' type must be ignored", collector.getRecords().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionType_NonIgnoredType_IsCollectedWithAbsoluteUri() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed5");
        ElementDefinition.TypeRefComponent typeRef = ed.addType();
        typeRef.setCode("MyCustomType");

        visitor.visitElementDefinitionType(ed, collector, "loc5");

        assertThat(collector.getRecords(), hasSize(1));
        RecordingCollector.Record rec = collector.getRecords().get(0);
        assertEquals("http://hl7.org/fhir/StructureDefinition/MyCustomType", rec.dependency);
        assertEquals(Origin.TYPE_CODE, rec.origin);
    }

    @Test
    public void testVisitElementDefinitionType_WithInvalidUri_ThrowsDependencyException() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed6");
        ElementDefinition.TypeRefComponent typeRef = ed.addType();
        // Space character makes the URI invalid
        typeRef.setCode("invalid uri");

        try {
            visitor.visitElementDefinitionType(ed, collector, "loc6");
            fail("Expected DependencyException due to invalid URI");
        } catch (DependencyException ex) {
            assertThat(ex.getMessage(), containsString("Invalid URI"));
        }
    }

    @Test
    public void testVisitElementDefinitionType_WithProfileAndTargetProfile_CollectsAll() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed7");
        ElementDefinition.TypeRefComponent typeRef = ed.addType();
        typeRef.setCode("Reference");

        // add profile URLs
        typeRef.addProfile("http://example.org/StructureDefinition/Profile1");
        typeRef.addProfile("RelativeProfile2"); // should become absolute

        // add targetProfile URLs
        typeRef.addTargetProfile("http://example.org/StructureDefinition/Target1");
        typeRef.addTargetProfile("RelativeTarget2"); // should become absolute

        visitor.visitElementDefinitionType(ed, collector, "loc7");

        // Expect 5 collections: type code (Reference), 2 profiles, 2 targetProfiles
        assertThat(collector.getRecords(), hasSize(5));

        // Helper matcher
        java.util.function.Predicate<RecordingCollector.Record> isProfile = r ->
                r.origin == Origin.TYPE_PROFILE && (r.dependency.equals("http://example.org/StructureDefinition/Profile1")
                        || r.dependency.equals("http://hl7.org/fhir/StructureDefinition/RelativeProfile2"));

        java.util.function.Predicate<RecordingCollector.Record> isTargetProfile = r ->
                r.origin == Origin.TYPE_TARGET_PROFILE && (r.dependency.equals("http://example.org/StructureDefinition/Target1")
                        || r.dependency.equals("http://hl7.org/fhir/StructureDefinition/RelativeTarget2"));

        assertTrue(collector.getRecords().stream().anyMatch(r ->
                r.origin == Origin.TYPE_CODE && r.dependency.equals("http://hl7.org/fhir/StructureDefinition/Reference")));

        assertTrue(collector.getRecords().stream().anyMatch(isProfile));
        assertTrue(collector.getRecords().stream().anyMatch(isTargetProfile));
    }

    @Test
    public void testMakeAbsoluteTypeReference_WithAbsoluteUri_ReturnsSame() throws Exception {
        // Use reflection to call the private method (allowed for testing)
        java.lang.reflect.Method method = DependencyResourceVisitorR4.class
                .getDeclaredMethod("makeAbsoluteTypeReference", String.class);
        method.setAccessible(true);
        String absolute = (String) method.invoke(visitor, "http://example.org/StructureDefinition/Absolute");
        assertEquals("http://example.org/StructureDefinition/Absolute", absolute);
    }

    @Test
    public void testMakeAbsoluteTypeReference_WithRelativeReference_PrependsBase() throws Exception {
        java.lang.reflect.Method method = DependencyResourceVisitorR4.class
                .getDeclaredMethod("makeAbsoluteTypeReference", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(visitor, "RelativeType");
        assertEquals("http://hl7.org/fhir/StructureDefinition/RelativeType", result);
    }

    @Test
    public void testMakeAbsoluteTypeReference_WithInvalidReference_ThrowsURISyntaxExceptionWrapped() throws Exception {
        java.lang.reflect.Method method = DependencyResourceVisitorR4.class
                .getDeclaredMethod("makeAbsoluteTypeReference", String.class);
        method.setAccessible(true);
        try {
            method.invoke(visitor, "bad uri");
            fail("Expected InvocationTargetException wrapping URISyntaxException");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertTrue(cause instanceof URISyntaxException);
        }
    }
}
