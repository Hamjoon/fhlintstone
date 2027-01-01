package de.fhlintstone.accessors.dependencies;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import java.net.URISyntaxException;
import java.util.Collections;
import org.hl7.fhir.r5.model.*;
import org.junit.Test;
import org.junit.Before;
import org.mockito.ArgumentCaptor;

/**
 * Comprehensive JUnit‑4 test suite for {@link DependencyResourceVisitorR5}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>dispatch logic of {@code visit}</li>
 *   <li>handling of {@link StructureDefinition} (base definition, differential, snapshot)</li>
 *   <li>handling of {@link ElementDefinition} (binding strengths, code warnings, type handling)</li>
 *   <li>conversion of type references to absolute URIs</li>
 *   <li>processing of {@link ValueSet} compose components</li>
 *   <li>processing of {@link CodeSystem} supplements</li>
 *   <li>error paths (invalid URIs)</li>
 *   <li>the ignored‑type supplier behaviour</li>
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

    /* --------------------------------------------------------------
     *  visit() – dispatch tests
     * -------------------------------------------------------------- */
    @Test
    public void visit_ShouldDispatchToStructureDefinition() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("MyStructure");
        sd.setBaseDefinition("http://example.org/BaseDef");
        sd.setDifferential(new StructureDefinition.StructureDefinitionDifferentialComponent());

        visitor.visit(sd, collector);
        verify(collector).collect(eq("http://example.org/BaseDef"), eq(Origin.BASE_DEFINITION));
    }

    @Test
    public void visit_ShouldDispatchToValueSet() throws Exception {
        ValueSet vs = new ValueSet();
        vs.setId("MyVS");
        ValueSet.ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem("http://loinc.org");
        vs.getCompose().addInclude(include);

        visitor.visit(vs, collector);
        verify(collector).collect(eq("http://loinc.org"), eq(Origin.COMPOSE_CODE_SYSTEM));
    }

    @Test
    public void visit_ShouldDispatchToCodeSystem() throws Exception {
        CodeSystem cs = new CodeSystem();
        cs.setId("MyCS");
        cs.setSupplements("http://example.org/OtherVS");

        visitor.visit(cs, collector);
        verify(collector).collect(eq("http://example.org/OtherVS"), eq(Origin.CODE_SYSTEM_SUPPLEMENTS));
    }

    @Test
    public void visit_WithUnknownResource_ShouldDoNothing() throws Exception {
        // An arbitrary resource that is not handled by the visitor
        IBaseResource unknown = new Bundle(); // Bundle is a FHIR resource not covered above
        visitor.visit(unknown, collector);
        verifyZeroInteractions(collector);
    }

    /* --------------------------------------------------------------
     *  StructureDefinition handling
     * -------------------------------------------------------------- */
    @Test
    public void visitStructureDefinition_ProcessesBaseDefinitionAndDifferential() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("MyStructure");
        sd.setBaseDefinition("http://example.org/BaseDef");

        // differential with a single element that has a binding to a ValueSet
        ElementDefinition diffEl = new ElementDefinition();
        diffEl.setId("diff1");
        diffEl.setPath("MyStructure.diff1");
        ElementDefinition.ElementDefinitionBindingComponent binding = diffEl.getBinding();
        binding.setStrength(BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/BindingVS");

        sd.getDifferential().addElement(diffEl);

        visitor.visit(sd, collector);

        // base definition collected
        verify(collector).collect(eq("http://example.org/BaseDef"), eq(Origin.BASE_DEFINITION));
        // binding value set collected
        verify(collector).collect(eq("http://example.org/BindingVS"), eq(Origin.BINDING_VALUE_SET));
    }

    @Test
    public void visitStructureDefinition_WithSnapshotAndIgnoredContextInvariant() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("MyStructure");
        sd.setContextInvariant(Collections.singletonList("someInvariant")); // will trigger a warn only

        // snapshot with an element that has a type "Patient" (relative reference)
        ElementDefinition snapEl = new ElementDefinition();
        snapEl.setId("snap1");
        snapEl.setPath("MyStructure.snap1");
        ElementDefinition.TypeRefComponent typeRef = snapEl.addType();
        typeRef.setCode("Patient"); // not ignored, should become absolute URI

        sd.getSnapshot().addElement(snapEl);

        visitor.visit(sd, collector);

        // The type reference "Patient" should resolve to the absolute canonical URL
        verify(collector).collect(eq("http://hl7.org/fhir/StructureDefinition/Patient"),
                eq(Origin.TYPE_CODE));
    }

    /* --------------------------------------------------------------
     *  ElementDefinition handling – bindings, code, types
     * -------------------------------------------------------------- */
    @Test
    public void visitElementDefinition_BindingStrengthExample_IsIgnored() throws Exception {
        ElementDefinition el = new ElementDefinition();
        el.setId("elem1");
        el.setPath("Test.elem1");
        el.getBinding().setStrength(BindingStrength.EXAMPLE);
        // No collect should happen for EXAMPLE strength
        visitor.visitElementDefinition(el, collector, "parentLocation");
        verifyZeroInteractions(collector);
    }

    @Test
    public void visitElementDefinition_BindingStrengthNull_IsIgnoredWithWarning() throws Exception {
        ElementDefinition el = new ElementDefinition();
        el.setId("elem2");
        el.setPath("Test.elem2");
        // binding present but without strength
        el.getBinding().setValueSet("http://example.org/VS");
        // strength defaults to NULL -> should not collect
        visitor.visitElementDefinition(el, collector, "parentLocation");
        verifyZeroInteractions(collector);
    }

    @Test
    public void visitElementDefinition_BindingWithValueSet_Collected() throws Exception {
        ElementDefinition el = new ElementDefinition();
        el.setId("elem3");
        el.setPath("Test.elem3");
        el.getBinding().setStrength(BindingStrength.REQUIRED);
        el.getBinding().setValueSet("http://example.org/VS");
        visitor.visitElementDefinition(el, collector, "parentLocation");
        verify(collector).collect(eq("http://example.org/VS"), eq(Origin.BINDING_VALUE_SET));
    }

    @Test
    public void visitElementDefinition_WithCode_ShouldOnlyLogWarning() throws Exception {
        ElementDefinition el = new ElementDefinition();
        el.setId("elem4");
        el.setPath("Test.elem4");
        el.setCode(new CodeType("someCode"));
        visitor.visitElementDefinition(el, collector, "parentLocation");
        // No collect call expected for a code warning
        verifyZeroInteractions(collector);
    }

    @Test
    public void visitElementDefinition_TypeHandling_IgnoredAndCollected() throws Exception {
        ElementDefinition el = new ElementDefinition();
        el.setId("elem5");
        el.setPath("Test.elem5");

        // type that is ignored (primitive)
        ElementDefinition.TypeRefComponent ignored = el.addType();
        ignored.setCode("string"); // primitive, should be ignored

        // type that is not ignored, with profile and targetProfile
        ElementDefinition.TypeRefComponent notIgnored = el.addType();
        notIgnored.setCode("Patient");
        notIgnored.addProfile("http://example.org/ProfileA");
        notIgnored.addTargetProfile("http://example.org/TargetB");

        visitor.visitElementDefinition(el, collector, "parentLocation");

        // ignored type -> no collect
        verify(collector, never()).collect(eq("string"), any());

        // collected for type.code
        verify(collector).collect(eq("http://hl7.org/fhir/StructureDefinition/Patient"),
                eq(Origin.TYPE_CODE));

        // collected for profile
        verify(collector).collect(eq("http://example.org/ProfileA"), eq(Origin.TYPE_PROFILE));

        // collected for targetProfile
        verify(collector).collect(eq("http://example.org/TargetB"), eq(Origin.TYPE_TARGET_PROFILE));
    }

    /* --------------------------------------------------------------
     *  visitElementDefinitionType – absolute/relative conversion & errors
     * -------------------------------------------------------------- */
    @Test
    public void visitElementDefinitionType_RelativeReference_IsMadeAbsolute() throws Exception {
        // "Observation" is not ignored => should become absolute URI
        visitor.visitElementDefinitionType("Observation",
                "loc", "sub", Origin.TYPE_CODE, collector);
        verify(collector).collect(eq("http://hl7.org/fhir/StructureDefinition/Observation"),
                eq(Origin.TYPE_CODE));
    }

    @Test
    public void visitElementDefinitionType_AbsoluteReference_IsUsedAsIs() throws Exception {
        String absolute = "http://example.org/CustomType";
        visitor.visitElementDefinitionType(absolute, "loc", "sub", Origin.TYPE_CODE, collector);
        verify(collector).collect(eq(absolute), eq(Origin.TYPE_CODE));
    }

    @Test
    public void visitElementDefinitionType_IgnoredType_IsSkipped() throws Exception {
        // "boolean" is listed in ignoredTypesSupplier
        visitor.visitElementDefinitionType("boolean", "loc", "sub", Origin.TYPE_CODE, collector);
        verifyZeroInteractions(collector);
    }

    @Test
    public void visitElementDefinitionType_InvalidUri_ThrowsDependencyException() throws Exception {
        // space character makes URI invalid
        String invalid = "invalid uri";
        try {
            visitor.visitElementDefinitionType(invalid, "loc", "sub", Origin.TYPE_CODE, collector);
            fail("Expected DependencyException");
        } catch (DependencyException e) {
            assertThat(e.getMessage(), containsString("Invalid URI"));
        }
    }

    /* --------------------------------------------------------------
     *  ValueSet handling
     * -------------------------------------------------------------- */
    @Test
    public void visitValueSet_WithCompose_IncludesAndExcludesCollected() throws Exception {
        ValueSet vs = new ValueSet();
        vs.setId("vs1");

        // include component
        ValueSet.ConceptSetComponent inc = new ValueSet.ConceptSetComponent();
        inc.setSystem("http://loinc.org");
        inc.addValueSet("http://example.org/IncVS");
        vs.getCompose().addInclude(inc);

        // exclude component
        ValueSet.ConceptSetComponent exc = new ValueSet.ConceptSetComponent();
        exc.setSystem("http://snomed.info/sct");
        exc.addValueSet("http://example.org/ExcVS");
        vs.getCompose().addExclude(exc);

        visitor.visit(vs, collector);

        // verify include system
        verify(collector).collect(eq("http://loinc.org"), eq(Origin.COMPOSE_CODE_SYSTEM));
        // verify include valueSet
        verify(collector).collect(eq("http://example.org/IncVS"), eq(Origin.COMPOSE_VALUE_SET));
        // verify exclude system
        verify(collector).collect(eq("http://snomed.info/sct"), eq(Origin.COMPOSE_CODE_SYSTEM));
        // verify exclude valueSet
        verify(collector).collect(eq("http://example.org/ExcVS"), eq(Origin.COMPOSE_VALUE_SET));
    }

    /* --------------------------------------------------------------
     *  CodeSystem handling
     * -------------------------------------------------------------- */
    @Test
    public void visitCodeSystem_WithSupplements_Collected() throws Exception {
        CodeSystem cs = new CodeSystem();
        cs.setId("cs1");
        cs.setSupplements("http://example.org/SupplementVS");
        visitor.visit(cs, collector);
        verify(collector).collect(eq("http://example.org/SupplementVS"), eq(Origin.CODE_SYSTEM_SUPPLEMENTS));
    }

    /* --------------------------------------------------------------
     *  makeAbsoluteTypeReference – direct unit tests
     * -------------------------------------------------------------- */
    @Test
    public void makeAbsoluteTypeReference_Relative_IsConverted() throws Exception {
        String result = visitor.makeAbsoluteTypeReference("Encounter");
        assertThat(result, equalTo("http://hl7.org/fhir/StructureDefinition/Encounter"));
    }

    @Test
    public void makeAbsoluteTypeReference_Absolute_IsReturnedUnchanged() throws Exception {
        String absolute = "http://custom.org/Structure/XYZ";
        String result = visitor.makeAbsoluteTypeReference(absolute);
        assertThat(result, equalTo(absolute));
    }

    @Test
    public void makeAbsoluteTypeReference_InvalidUri_ThrowsURISyntaxException() {
        try {
            visitor.makeAbsoluteTypeReference("invalid uri");
            fail("Expected URISyntaxException");
        } catch (URISyntaxException e) {
            // expected
        }
    }

    /* --------------------------------------------------------------
     *  ignoredTypesSupplier – sanity check
     * -------------------------------------------------------------- */
    @Test
    public void ignoredTypesSupplier_ContainsKnownPrimitives() {
        // Access the supplier via reflection (it is private)
        // Since the field is final we can read it directly
        Supplier<ImmutableSet<String>> supplier = 
                (Supplier<ImmutableSet<String>>) 
                TestUtil.getFieldValue(visitor, "ignoredTypesSupplier");

        ImmutableSet<String> ignored = supplier.get();

        // A few representative primitive types
        assertThat(ignored, hasItems("boolean", "string", "integer"));
        // And a FHIRPath type
        assertThat(ignored, hasItem("http://hl7.org/fhirpath/System.Boolean"));
    }

    /* --------------------------------------------------------------
     *  Utility class for reflective field access (used only in the
     *  ignoredTypesSupplier test)
     * -------------------------------------------------------------- */
    private static class TestUtil {
        static Object getFieldValue(Object target, String fieldName) {
            try {
                java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}
