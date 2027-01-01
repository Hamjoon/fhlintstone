package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import org.hl7.fhir.r5.model.*;
import org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class DependencyResourceVisitorR5Test {

    /** Simple in‑memory collector that records every call to {@code collect}. */
    private static class RecordingCollector implements IDependencyCollector {
        static class Entry {
            final String dependency;
            final Origin origin;
            Entry(String d, Origin o) { this.dependency = d; this.origin = o; }
        }

        final List<Entry> entries = new ArrayList<>();

        @Override
        public void collect(String dependency, Origin origin) throws DependencyException {
            entries.add(new Entry(dependency, origin));
        }

        @Override
        public void collect(String dependency, Origin origin, String fallback) throws DependencyException {
            // The tests never use the three‑argument overload; delegate to the two‑argument one.
            collect(dependency, origin);
        }

        /** Helper to check whether a specific dependency/origin pair was recorded. */
        boolean contains(String dependency, Origin origin) {
            return entries.stream()
                    .anyMatch(e -> e.dependency.equals(dependency) && e.origin == origin);
        }

        /** Number of collected entries. */
        int size() {
            return entries.size();
        }
    }

    private DependencyResourceVisitorR5 visitor;
    private RecordingCollector collector;

    @Before
    public void setUp() {
        visitor = new DependencyResourceVisitorR5();
        collector = new RecordingCollector();
    }

    /** -----------------------------------------------------------------------
     *  PUBLIC METHOD LISTING
     *  -----------------------------------------------------------------------
     *  1. public DependencyResourceVisitorR5()
     *  2. public void visit(IBaseResource resource, IDependencyCollector collector)
     *       throws DependencyException
     *  -----------------------------------------------------------------------
     */

    /** ------------------- BASIC FUNCTIONALITY TESTS ----------------------- */

    @Test
    public void testVisit_StructureDefinition_BaseDefinitionCollected() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("MySD");
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/BaseType");

        visitor.visit(sd, collector);

        assertTrue("Base definition must be collected",
                collector.contains("http://hl7.org/fhir/StructureDefinition/BaseType", Origin.BASE_DEFINITION));
        assertEquals(1, collector.size());
    }

    @Test
    public void testVisit_ValueSet_ComponentsCollected() throws Exception {
        ValueSet vs = new ValueSet();
        vs.setId("MyVS");
        ValueSet.ValueSetComposeComponent compose = vs.getCompose();
        // include component
        ValueSet.ConceptSetComponent include = compose.addInclude();
        include.setSystem("http://example.org/system");
        include.addValueSet("http://example.org/otherVS");
        // exclude component
        ValueSet.ConceptSetComponent exclude = compose.addExclude();
        exclude.setSystem("http://example.org/excludeSystem");
        exclude.addValueSet("http://example.org/excludeVS");

        visitor.visit(vs, collector);

        assertTrue(collector.contains("http://example.org/system", Origin.COMPOSE_CODE_SYSTEM));
        assertTrue(collector.contains("http://example.org/otherVS", Origin.COMPOSE_VALUE_SET));
        assertTrue(collector.contains("http://example.org/excludeSystem", Origin.COMPOSE_CODE_SYSTEM));
        assertTrue(collector.contains("http://example.org/excludeVS", Origin.COMPOSE_VALUE_SET));
        assertEquals(4, collector.size());
    }

    @Test
    public void testVisit_CodeSystem_SupplementsCollected() throws Exception {
        CodeSystem cs = new CodeSystem();
        cs.setId("MyCS");
        cs.setSupplements("http://example.org/ValueSetForCS");

        visitor.visit(cs, collector);

        assertTrue(collector.contains("http://example.org/ValueSetForCS", Origin.CODE_SYSTEM_SUPPLEMENTS));
        assertEquals(1, collector.size());
    }

    @Test
    public void testVisit_UnknownResource_NoException() throws Exception {
        // Patient is a concrete FHIR resource not explicitly handled by the visitor.
        Patient patient = new Patient();
        patient.setId("patient-1");

        // Should not throw; just log a warning internally.
        visitor.visit(patient, collector);

        // No dependencies must be collected.
        assertEquals(0, collector.size());
    }

    /** ------------------- EDGE CASE & EXCEPTION TESTS -------------------- */

    @Test
    public void testVisit_ElementDefinition_IgnoredPrimitiveType_NoCollection() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SDWithIgnoredType");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem1");
        // add a primitive type which is listed in ignoredTypesSupplier
        TypeRefComponent typeRef = elem.addType();
        typeRef.setCode("string");          // primitive, should be ignored

        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent());
        sd.getDifferential().addElement(elem);

        visitor.visit(sd, collector);

        // Primitive type "string" must be ignored → no collection.
        assertEquals(0, collector.size());
    }

    @Test
    public void testVisit_ElementDefinition_NonPrimitiveAbsoluteType_Collected() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SDWithAbsoluteType");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem2");
        TypeRefComponent typeRef = elem.addType();
        typeRef.setCode("http://hl7.org/fhir/StructureDefinition/Patient"); // absolute URL, not ignored

        sd.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent());
        sd.getSnapshot().addElement(elem);

        visitor.visit(sd, collector);

        assertTrue(collector.contains(
                "http://hl7.org/fhir/StructureDefinition/Patient",
                Origin.TYPE_CODE));
        assertEquals(1, collector.size());
    }

    @Test
    public void testVisit_ElementDefinition_RelativeTypeConvertedToAbsolute() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SDWithRelativeType");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem3");
        TypeRefComponent typeRef = elem.addType();
        typeRef.setCode("Observation"); // relative, should become http://hl7.org/fhir/StructureDefinition/Observation

        sd.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent());
        sd.getSnapshot().addElement(elem);

        visitor.visit(sd, collector);

        assertTrue(collector.contains(
                "http://hl7.org/fhir/StructureDefinition/Observation",
                Origin.TYPE_CODE));
        assertEquals(1, collector.size());
    }

    @Test
    public void testVisit_ElementDefinition_InvalidUri_ThrowsDependencyException() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SDInvalidUri");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elemInvalid");
        TypeRefComponent typeRef = elem.addType();
        // This string is not a valid URI and not in the ignored list.
        typeRef.setCode("http:// example . org/ bad uri");

        sd.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent());
        sd.getSnapshot().addElement(elem);

        try {
            visitor.visit(sd, collector);
            fail("Expected DependencyException due to invalid URI");
        } catch (DependencyException ex) {
            assertTrue(ex.getMessage().contains("Invalid URI"));
        }
    }

    @Test
    public void testVisit_ElementDefinition_BindingWithNullStrength_NoCollection() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SDBindingNullStrength");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elemBindingNull");
        // Create a binding with no strength set (defaults to NULL)
        ElementDefinition.ElementDefinitionBindingComponent binding = elem.getBinding();
        binding.setValueSet("http://example.org/ValueSetX");

        sd.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent());
        sd.getSnapshot().addElement(elem);

        visitor.visit(sd, collector);

        // No collection because strength is NULL.
        assertEquals(0, collector.size());
    }

    @Test
    public void testVisit_ElementDefinition_BindingWithExampleStrength_NoCollection() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SDBindingExampleStrength");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elemBindingExample");
        ElementDefinition.ElementDefinitionBindingComponent binding = elem.getBinding();
        binding.setStrength(BindingStrength.EXAMPLE);
        binding.setValueSet("http://example.org/ValueSetY");

        sd.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent());
        sd.getSnapshot().addElement(elem);

        visitor.visit(sd, collector);

        // EXAMPLE strength must be ignored.
        assertEquals(0, collector.size());
    }

    @Test
    public void testVisit_ElementDefinition_BindingWithStrengthAndValueSet_Collected() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SDBindingCollected");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elemBinding");
        ElementDefinition.ElementDefinitionBindingComponent binding = elem.getBinding();
        binding.setStrength(BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/CollectedValueSet");

        sd.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent());
        sd.getSnapshot().addElement(elem);

        visitor.visit(sd, collector);

        assertTrue(collector.contains("http://example.org/CollectedValueSet", Origin.BINDING_VALUE_SET));
        assertEquals(1, collector.size());
    }

    @Test
    public void testVisit_ElementDefinition_BindingWithStrengthButNoValueSet_NoCollection() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SDBindingNoValueSet");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elemBindingNoVS");
        ElementDefinition.ElementDefinitionBindingComponent binding = elem.getBinding();
        binding.setStrength(BindingStrength.REQUIRED);
        // No valueSet set

        sd.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent());
        sd.getSnapshot().addElement(elem);

        visitor.visit(sd, collector);

        // No collection because there is no valueSet.
        assertEquals(0, collector.size());
    }

    @Test
    public void testVisit_ElementDefinition_TypeProfileAndTargetProfile_Collected() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SDProfileTypes");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elemProfile");
        TypeRefComponent typeRef = elem.addType();
        typeRef.setCode("Reference"); // code to be collected as TYPE_CODE
        // add profile
        typeRef.addProfile("http://example.org/Profile1");
        // add targetProfile
        typeRef.addTargetProfile("http://example.org/TargetProfile1");

        sd.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent());
        sd.getSnapshot().addElement(elem);

        visitor.visit(sd, collector);

        // TYPE_CODE for "Reference"
        assertTrue(collector.contains(
                "http://hl7.org/fhir/StructureDefinition/Reference",
                Origin.TYPE_CODE));
        // TYPE_PROFILE
        assertTrue(collector.contains(
                "http://example.org/Profile1",
                Origin.TYPE_PROFILE));
        // TYPE_TARGET_PROFILE
        assertTrue(collector.contains(
                "http://example.org/TargetProfile1",
                Origin.TYPE_TARGET_PROFILE));

        assertEquals(3, collector.size());
    }

    /** -----------------------------------------------------------------------
     *  End of test class
     *  ----------------------------------------------------------------------- */
}
