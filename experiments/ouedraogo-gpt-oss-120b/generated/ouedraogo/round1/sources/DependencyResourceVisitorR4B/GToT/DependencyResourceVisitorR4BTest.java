package de.fhlintstone.accessors.dependencies;
import de.fhlintstone.accessors.model.BindingStrength;


import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import org.hl7.fhir.r4b.model.*;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DependencyResourceVisitorR4B}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API {@code visit}</li>
 *   <li>All logical branches inside the visitor (StructureDefinition, ValueSet, CodeSystem)</li>
 *   <li>Edge cases such as ignored primitive types, null resources and malformed URIs</li>
 *   <li>Correct handling of binding strengths and missing value‑sets</li>
 *   <li>Exception propagation when an invalid URI is encountered</li>
 * </ul>
 */
public class DependencyResourceVisitorR4BTest {

    private DependencyResourceVisitorR4B visitor;
    private RecordingCollector collector;

    /** Simple in‑memory collector that records every {@code collect} call. */
    private static class RecordingCollector implements IDependencyCollector {
        static class Record {
            final String dependency;
            final Origin origin;
            final String fallback; // may be null

            Record(String dependency, Origin origin) {
                this(dependency, origin, null);
            }

            Record(String dependency, Origin origin, String fallback) {
                this.dependency = dependency;
                this.origin = origin;
                this.fallback = fallback;
            }
        }

        final List<Record> records = new ArrayList<>();

        @Override
        public void collect(String dependency, Origin origin) throws DependencyException {
            records.add(new Record(dependency, origin));
        }

        @Override
        public void collect(String dependency, Origin origin, String fallback) throws DependencyException {
            records.add(new Record(dependency, origin, fallback));
        }

        List<Record> getRecords() {
            return records;
        }

        void clear() {
            records.clear();
        }
    }

    @Before
    public void setUp() {
        visitor = new DependencyResourceVisitorR4B();
        collector = new RecordingCollector();
    }

    // -------------------------------------------------------------------------
    // Helper methods to build resources used in many tests
    // -------------------------------------------------------------------------

    private StructureDefinition createStructureDefinitionWithBase(String base) {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/StructureDefinition/TestSD");
        sd.setId("TestSD");
        sd.setBaseDefinition(base);
        return sd;
    }

    private ElementDefinition createElementDefinitionWithType(String typeCode, String profile, String targetProfile) {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed1");
        ed.setPath("Test.path");

        // create a type component
        ElementDefinition.TypeRefComponent typeComp = new ElementDefinition.TypeRefComponent();
        typeComp.setCode(typeCode);
        if (profile != null) {
            typeComp.addProfile(profile);
        }
        if (targetProfile != null) {
            typeComp.addTargetProfile(targetProfile);
        }
        ed.addType(typeComp);
        return ed;
    }

    private ElementDefinition createElementDefinitionWithBinding(BindingStrength strength, String valueSet) {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("edBinding");
        ed.setPath("Binding.path");

        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(strength);
        if (valueSet != null) {
            binding.setValueSet(valueSet);
        }
        ed.setBinding(binding);
        return ed;
    }

    private ValueSet createValueSetWithCompose(String system, String vsUrl) {
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/ValueSet/TestVS");
        ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem(system);
        if (vsUrl != null) {
            include.addValueSet(vsUrl);
        }
        vs.getCompose().addInclude(include);
        return vs;
    }

    private CodeSystem createCodeSystemWithSupplements(String supplements) {
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/CodeSystem/TestCS");
        cs.setSupplements(supplements);
        return cs;
    }

    // -------------------------------------------------------------------------
    // 1. Public method signature verification (informational)
    // -------------------------------------------------------------------------

    @Test
    public void testPublicMethodSignature() throws NoSuchMethodException {
        // Verify that the class implements IDependencyResourceVisitor.visit correctly
        java.lang.reflect.Method m = DependencyResourceVisitorR4B.class.getMethod(
                "visit", IBaseResource.class, IDependencyCollector.class);
        assertEquals(void.class, m.getReturnType());
        assertArrayEquals(new Class[]{IBaseResource.class, IDependencyCollector.class}, m.getParameterTypes());
    }

    // -------------------------------------------------------------------------
    // 2. Basic happy‑path tests for each resource type
    // -------------------------------------------------------------------------

    @Test
    public void testVisitStructureDefinition_collectsBaseDefinition_andTypes() throws Exception {
        StructureDefinition sd = createStructureDefinitionWithBase("http://hl7.org/fhir/StructureDefinition/DomainResource");
        // add a differential element with a non‑ignored type "Patient"
        ElementDefinition diff = createElementDefinitionWithType("Patient", null, null);
        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent());
        sd.getDifferential().addElement(diff);

        visitor.visit(sd, collector);

        // Expect base definition collected
        assertTrue(collector.getRecords().stream()
                .anyMatch(r -> r.dependency.equals("http://hl7.org/fhir/StructureDefinition/DomainResource")
                        && r.origin == Origin.BASE_DEFINITION));

        // Expect the type reference to be turned into an absolute URI
        assertTrue(collector.getRecords().stream()
                .anyMatch(r -> r.dependency.equals("http://hl7.org/fhir/StructureDefinition/Patient")
                        && r.origin == Origin.TYPE_CODE));
    }

    @Test
    public void testVisitStructureDefinition_ignoresPrimitiveType() throws Exception {
        StructureDefinition sd = createStructureDefinitionWithBase("http://hl7.org/fhir/StructureDefinition/DomainResource");
        // primitive type "string" is in the ignored list
        ElementDefinition diff = createElementDefinitionWithType("string", null, null);
        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent());
        sd.getDifferential().addElement(diff);

        visitor.visit(sd, collector);

        // Base definition should still be collected
        assertTrue(collector.getRecords().stream()
                .anyMatch(r -> r.origin == Origin.BASE_DEFINITION));

        // No TYPE_CODE record for the ignored primitive type
        assertFalse(collector.getRecords().stream()
                .anyMatch(r -> r.origin == Origin.TYPE_CODE));
    }

    @Test
    public void testVisitElementDefinition_bindingWithValueSet() throws Exception {
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/ValueSet/BindingVS");
        // Create an element definition with a binding that has a value set
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(BindingStrength.REQUIRED);
        binding.setValueSet(vs.getUrl());

        ElementDefinition ed = new ElementDefinition();
        ed.setId("edBinding");
        ed.setPath("binding.path");
        ed.setBinding(binding);

        // Wrap into a StructureDefinition to trigger the visitor
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SD");
        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent());
        sd.getDifferential().addElement(ed);

        visitor.visit(sd, collector);

        // Verify that the binding value set was collected with the correct origin
        assertTrue(collector.getRecords().stream()
                .anyMatch(r -> r.dependency.equals(vs.getUrl()) && r.origin == Origin.BINDING_VALUE_SET));
    }

    @Test
    public void testVisitElementDefinition_bindingStrengthExampleIsIgnored() throws Exception {
        // Example strength should not cause a collect call
        ElementDefinition ed = createElementDefinitionWithBinding(BindingStrength.EXAMPLE, "http://example.org/VS");
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SD");
        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent());
        sd.getDifferential().addElement(ed);

        visitor.visit(sd, collector);

        assertFalse(collector.getRecords().stream()
                .anyMatch(r -> r.origin == Origin.BINDING_VALUE_SET));
    }

    @Test
    public void testVisitValueSet_collectsSystemAndIncludedValueSets() throws Exception {
        ValueSet vs = createValueSetWithCompose(
                "http://example.org/CodeSystem/TestCS",
                "http://example.org/ValueSet/IncludedVS");

        visitor.visit(vs, collector);

        // System URI must be collected
        assertTrue(collector.getRecords().stream()
                .anyMatch(r -> r.dependency.equals("http://example.org/CodeSystem/TestCS")
                        && r.origin == Origin.COMPOSE_CODE_SYSTEM));

        // Included value set must be collected
        assertTrue(collector.getRecords().stream()
                .anyMatch(r -> r.dependency.equals("http://example.org/ValueSet/IncludedVS")
                        && r.origin == Origin.COMPOSE_VALUE_SET));
    }

    @Test
    public void testVisitCodeSystem_collectsSupplements() throws Exception {
        CodeSystem cs = createCodeSystemWithSupplements("http://example.org/ValueSet/SupplementsVS");

        visitor.visit(cs, collector);

        assertTrue(collector.getRecords().stream()
                .anyMatch(r -> r.dependency.equals("http://example.org/ValueSet/SupplementsVS")
                        && r.origin == Origin.CODE_SYSTEM_SUPPLEMENTS));
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case and exception tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testVisit_nullResource_throwsNullPointerException() throws Exception {
        visitor.visit(null, collector);
    }

    @Test
    public void testVisit_unknownResource_typeIsLoggedButNoException() throws Exception {
        // An anonymous implementation of IBaseResource that is not one of the known types
        IBaseResource unknown = new IBaseResource() {
        };
        // Should not throw; just log a warning internally
        visitor.visit(unknown, collector);
        // No dependencies should have been collected
        assertTrue(collector.getRecords().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionType_invalidUri_throwsDependencyException() {
        // Create an element definition whose type is an invalid URI (contains spaces)
        ElementDefinition ed = createElementDefinitionWithType("invalid uri", null, null);
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SD");
        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent());
        sd.getDifferential().addElement(ed);

        try {
            visitor.visit(sd, collector);
            fail("Expected DependencyException due to malformed URI");
        } catch (DependencyException e) {
            assertTrue(e.getMessage().contains("Invalid URI"));
        }
    }

    @Test
    public void testVisitElementDefinition_hasProfile_andTargetProfile() throws Exception {
        // Type "Observation" with a profile and a targetProfile (both should be collected)
        String profileUrl = "http://example.org/StructureDefinition/ObsProfile";
        String targetProfileUrl = "http://example.org/StructureDefinition/ObsTargetProfile";

        ElementDefinition ed = createElementDefinitionWithType(
                "Observation", profileUrl, targetProfileUrl);

        StructureDefinition sd = new StructureDefinition();
        sd.setId("SD");
        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent());
        sd.getDifferential().addElement(ed);

        visitor.visit(sd, collector);

        // Verify profile collected
        assertTrue(collector.getRecords().stream()
                .anyMatch(r -> r.dependency.equals(profileUrl) && r.origin == Origin.TYPE_PROFILE));

        // Verify targetProfile collected
        assertTrue(collector.getRecords().stream()
                .anyMatch(r -> r.dependency.equals(targetProfileUrl) && r.origin == Origin.TYPE_TARGET_PROFILE));
    }

    @Test
    public void testVisitValueSet_withoutComposeDoesNothing() throws Exception {
        ValueSet vs = new ValueSet(); // empty ValueSet, no compose
        visitor.visit(vs, collector);
        assertTrue(collector.getRecords().isEmpty());
    }

    @Test
    public void testVisitStructureDefinition_withoutBaseDefinitionDoesNotCollectBase() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("NoBase");
        // No base definition set
        visitor.visit(sd, collector);
        // No BASE_DEFINITION record should be present
        assertFalse(collector.getRecords().stream()
                .anyMatch(r -> r.origin == Origin.BASE_DEFINITION));
    }

    // -------------------------------------------------------------------------
    // 4. Verify makeAbsoluteTypeReference behaviour via public API
    // -------------------------------------------------------------------------

    @Test
    public void testMakeAbsoluteTypeReference_relativeReferenceIsConverted() throws Exception {
        // Directly invoke the private method via reflection to prove conversion
        java.lang.reflect.Method m = DependencyResourceVisitorR4B.class
                .getDeclaredMethod("makeAbsoluteTypeReference", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(visitor, "Encounter");
        assertEquals("http://hl7.org/fhir/StructureDefinition/Encounter", result);
    }

    @Test
    public void testMakeAbsoluteTypeReference_alreadyAbsoluteIsReturnedUnchanged() throws Exception {
        java.lang.reflect.Method m = DependencyResourceVisitorR4B.class
                .getDeclaredMethod("makeAbsoluteTypeReference", String.class);
        m.setAccessible(true);
        String absolute = "http://custom.org/StructureDefinition/MyType";
        String result = (String) m.invoke(visitor, absolute);
        assertEquals(absolute, result);
    }
}
