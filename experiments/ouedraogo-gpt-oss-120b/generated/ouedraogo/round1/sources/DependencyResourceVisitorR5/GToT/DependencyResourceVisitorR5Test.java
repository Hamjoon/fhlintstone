package de.fhlintstone.accessors.dependencies;
import de.fhlintstone.accessors.model.BindingStrength;


import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.net.URISyntaxException;
import java.util.Collections;

import org.hl7.fhir.r5.model.*;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;

/**
 * JUnit‑4 test suite for {@link DependencyResourceVisitorR5}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API (constructor and {@code visit})</li>
 *   <li>normal processing of StructureDefinition, ValueSet and CodeSystem resources</li>
 *   <li>edge‑cases such as missing attributes, ignored primitive types, binding strengths,
 *       unknown resource types and malformed type references.</li>
 * </ul>
 */
public class DependencyResourceVisitorR5Test {

    private DependencyResourceVisitorR5 visitor;
    private IDependencyCollector collector;

    @Before
    public void setUp() {
        visitor = new DependencyResourceVisitorR5();
        collector = mock(IDependencyCollector.class);
    }

    /**
     * Helper that creates an {@link ElementDefinition} containing a binding with the
     * given {@code valueSet} URI and the given {@code strength}.
     */
    private ElementDefinition makeElementWithBinding(String valueSetUri, BindingStrength strength) {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed1");
        ed.setName("testElement");
        if (valueSetUri != null) {
            ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
            binding.setStrength(strength);
            binding.setValueSet(valueSetUri);
            ed.setBinding(binding);
        } else {
            // binding without valueSet (to trigger warning path)
            ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
            binding.setStrength(strength);
            ed.setBinding(binding);
        }
        return ed;
    }

    /**
     * Verify that a StructureDefinition with a base definition, a differential element
     * containing a binding value set and a type reference (non‑ignored) results in
     * the correct collector calls.
     */
    @Test
    public void testVisitStructureDefinition_full() throws Exception {
        // ---- build StructureDefinition -------------------------------------------------
        StructureDefinition sd = new StructureDefinition();
        sd.setId("MyStructure");
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");

        // differential element with binding (value set) and a non‑ignored type code "Patient"
        ElementDefinition diff = makeElementWithBinding("http://example.org/ValueSet/VS1", BindingStrength.REQUIRED);
        diff.addType().setCode("Patient"); // non‑primitive, should be collected
        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent()
                .addElement(diff));

        // snapshot element with an ignored type "string" (should NOT be collected)
        ElementDefinition snapshot = makeElementWithBinding(null, BindingStrength.NULL);
        snapshot.addType().setCode("string"); // ignored primitive
        sd.setSnapshot(new StructureDefinition.StructureDefinitionSnapshotComponent()
                .addElement(snapshot));

        // ---- invoke visitor ------------------------------------------------------------
        visitor.visit(sd, collector);

        // ---- verify collector interactions ---------------------------------------------
        // base definition
        verify(collector).collect("http://hl7.org/fhir/StructureDefinition/DomainResource",
                Origin.BASE_DEFINITION);

        // binding value set from differential element
        verify(collector).collect("http://example.org/ValueSet/VS1",
                Origin.BINDING_VALUE_SET);

        // type reference "Patient" – absolute URI will be built automatically
        verify(collector).collect("http://hl7.org/fhir/StructureDefinition/Patient",
                Origin.TYPE_CODE);

        // No interaction for ignored "string" type
        verifyNoMoreInteractions(collector);
    }

    /**
     * StructureDefinition without any optional fields – no collector calls expected.
     */
    @Test
    public void testVisitStructureDefinition_minimal() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("EmptySD");
        // No baseDefinition, no differential, no snapshot
        visitor.visit(sd, collector);
        verifyZeroInteractions(collector);
    }

    /**
     * ValueSet with compose include (system) and exclude (valueSet) components.
     */
    @Test
    public void testVisitValueSet_compose() throws Exception {
        ValueSet vs = new ValueSet();
        vs.setId("MyVS");

        ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem("http://loinc.org");
        include.addValueSet("http://example.org/VS-include");

        ValueSet.ConceptSetComponent exclude = new ValueSet.ConceptSetComponent();
        exclude.setSystem("http://snomed.info/sct");
        exclude.addValueSet("http://example.org/VS-exclude");

        vs.getCompose()
                .addInclude(include)
                .addExclude(exclude);

        visitor.visit(vs, collector);

        // system URIs
        verify(collector).collect("http://loinc.org", Origin.COMPOSE_CODE_SYSTEM);
        verify(collector).collect("http://snomed.info/sct", Origin.COMPOSE_CODE_SYSTEM);
        // value set URIs
        verify(collector).collect("http://example.org/VS-include", Origin.COMPOSE_VALUE_SET);
        verify(collector).collect("http://example.org/VS-exclude", Origin.COMPOSE_VALUE_SET);
        verifyNoMoreInteractions(collector);
    }

    /**
     * CodeSystem with a supplements reference – should be collected.
     */
    @Test
    public void testVisitCodeSystem_withSupplements() throws Exception {
        CodeSystem cs = new CodeSystem();
        cs.setId("MyCS");
        cs.setSupplements("http://example.org/ValueSet/VS2");

        visitor.visit(cs, collector);

        verify(collector).collect("http://example.org/ValueSet/VS2", Origin.CODE_SYSTEM_SUPPLEMENTS);
        verifyNoMoreInteractions(collector);
    }

    /**
     * CodeSystem without supplements – no collector interaction.
     */
    @Test
    public void testVisitCodeSystem_withoutSupplements() throws Exception {
        CodeSystem cs = new CodeSystem();
        cs.setId("CS-noSupp");
        visitor.visit(cs, collector);
        verifyZeroInteractions(collector);
    }

    /**
     * ElementDefinition binding with strength NULL – should NOT trigger a collect.
     */
    @Test
    public void testBindingStrengthNull_noCollect() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SD-NullBinding");
        ElementDefinition ed = makeElementWithBinding("http://example.org/VS-null", BindingStrength.NULL);
        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent()
                .addElement(ed));

        visitor.visit(sd, collector);

        // Only the binding value set should be ignored because strength is NULL.
        verifyZeroInteractions(collector);
    }

    /**
     * ElementDefinition binding with strength EXAMPLE – should NOT trigger a collect.
     */
    @Test
    public void testBindingStrengthExample_noCollect() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SD-ExampleBinding");
        ElementDefinition ed = makeElementWithBinding("http://example.org/VS-example", BindingStrength.EXAMPLE);
        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent()
                .addElement(ed));

        visitor.visit(sd, collector);
        verifyZeroInteractions(collector);
    }

    /**
     * Type reference that is already an absolute URL – the visitor must use it unchanged.
     */
    @Test
    public void testVisitElementDefinitionType_absoluteUrl() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SD-AbsoluteType");
        ElementDefinition ed = new ElementDefinition();
        ed.setId("edAbs");
        ed.addType().setCode("http://example.org/custom/StructureDefinition/MyType");
        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent()
                .addElement(ed));

        visitor.visit(sd, collector);

        verify(collector).collect("http://example.org/custom/StructureDefinition/MyType",
                Origin.TYPE_CODE);
        verifyNoMoreInteractions(collector);
    }

    /**
     * Type reference that cannot be turned into a valid URI – visitor must throw
     * {@link DependencyException}.
     */
    @Test(expected = DependencyException.class)
    public void testVisitElementDefinitionType_invalidUri_throws() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SD-InvalidUri");
        ElementDefinition ed = new ElementDefinition();
        ed.setId("edInvalid");
        // Space character makes the URI invalid
        ed.addType().setCode("invalid uri");
        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent()
                .addElement(ed));

        visitor.visit(sd, collector);
        // Exception expected – no further assertions
    }

    /**
     * Visiting an unknown resource type (e.g., Organization) – should simply log a warning
     * and perform no collection.
     */
    @Test
    public void testVisit_unknownResource_noCollect() throws Exception {
        Organization org = new Organization();
        org.setId("Org1");
        visitor.visit(org, collector);
        verifyZeroInteractions(collector);
    }

    /**
     * Verify that the constructor creates a usable instance (sanity check).
     */
    @Test
    public void testConstructor_notNull() {
        DependencyResourceVisitorR5 v = new DependencyResourceVisitorR5();
        assertNotNull(v);
    }

    /**
     * Ensure that a StructureDefinition with a {@code contextInvariant} does not cause
     * any collection – only a warning is logged (which we cannot capture easily without
     * a logger framework, so we just assert no collector interaction).
     */
    @Test
    public void testStructureDefinition_contextInvariant_noCollect() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SD-ContextInv");
        sd.addContextInvariant("someInvariant");
        visitor.visit(sd, collector);
        verifyZeroInteractions(collector);
    }

    /**
     * Verify that when an ElementDefinition has a profile and a targetProfile, both are
     * collected with the correct origins.
     */
    @Test
    public void testVisitElementDefinition_profilesCollected() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("SD-Profiles");
        ElementDefinition ed = new ElementDefinition();
        ed.setId("edProf");
        // type with profile and targetProfile
        var type = ed.addType();
        type.setCode("Reference");
        type.addProfile("http://example.org/profile/Profile1");
        type.addTargetProfile("http://example.org/profile/Target1");

        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent()
                .addElement(ed));

        visitor.visit(sd, collector);

        // type.code "Reference" is NOT ignored, should become absolute URL
        verify(collector).collect("http://hl7.org/fhir/StructureDefinition/Reference",
                Origin.TYPE_CODE);
        // profile
        verify(collector).collect("http://example.org/profile/Profile1",
                Origin.TYPE_PROFILE);
        // targetProfile
        verify(collector).collect("http://example.org/profile/Target1",
                Origin.TYPE_TARGET_PROFILE);
        verifyNoMoreInteractions(collector);
    }
}
