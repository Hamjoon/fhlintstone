package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.*;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class DependencyResourceVisitorR4Test {

    /** Simple in‑memory collector that records every collect() call. */
    private static class TestCollector implements IDependencyCollector {
        private final List<String> dependencies = new ArrayList<>();
        private final List<Origin> origins = new ArrayList<>();

        @Override
        public void collect(String dependency, Origin origin) {
            dependencies.add(dependency);
            origins.add(origin);
        }

        @Override
        public void collect(String dependency, Origin origin, String fallback) {
            collect(dependency, origin);
        }

        public List<String> getDependencies() {
            return dependencies;
        }

        public List<Origin> getOrigins() {
            return origins;
        }

        public void clear() {
            dependencies.clear();
            origins.clear();
        }
    }

    private DependencyResourceVisitorR4 visitor;
    private TestCollector collector;

    @Before
    public void setUp() {
        visitor = new DependencyResourceVisitorR4();
        collector = new TestCollector();
    }

    /** -----------------------------------------------------------------------
     *  1.  visit(IBaseResource,…) – basic StructureDefinition handling
     *  ---------------------------------------------------------------------*/
    @Test
    public void testVisitStructureDefinitionBaseDefinitionCollected() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("MySD");
        sd.setBaseDefinition("http://example.org/BaseDef");

        visitor.visit(sd, collector);

        assertTrue(collector.getDependencies().contains("http://example.org/BaseDef"));
        assertTrue(collector.getOrigins().contains(Origin.BASE_DEFINITION));
    }

    @Test
    public void testVisitStructureDefinitionDifferentialBindingCollected() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("DiffSD");

        // create differential element with a binding that has a value set
        ElementDefinition diffElem = new ElementDefinition();
        diffElem.setId("elem1");
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(Enumerations.BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/ValueSet");
        diffElem.setBinding(binding);
        sd.getDifferential().addElement(diffElem);

        visitor.visit(sd, collector);

        assertTrue(collector.getDependencies().contains("http://example.org/ValueSet"));
        assertTrue(collector.getOrigins().contains(Origin.BINDING_VALUE_SET));
    }

    /** -----------------------------------------------------------------------
     *  2.  visitElementDefinitionBase – different binding strengths
     *  ---------------------------------------------------------------------*/
    @Test
    public void testVisitElementDefinitionBaseNullStrength() throws Exception {
        ElementDefinition elem = new ElementDefinition();
        elem.setId("nullStr");
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        // No strength set → defaults to NULL
        elem.setBinding(binding);

        visitor.visitElementDefinitionBase(elem, collector, "loc/nullStr");

        // No dependency should be collected
        assertTrue(collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionBaseExampleStrength() throws Exception {
        ElementDefinition elem = new ElementDefinition();
        elem.setId("exampleStr");
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(Enumerations.BindingStrength.EXAMPLE);
        elem.setBinding(binding);

        visitor.visitElementDefinitionBase(elem, collector, "loc/exampleStr");

        // No dependency should be collected
        assertTrue(collector.getDependencies().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionBaseWithValueSet() throws Exception {
        ElementDefinition elem = new ElementDefinition();
        elem.setId("withVS");
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(Enumerations.BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/BindingVS");
        elem.setBinding(binding);

        visitor.visitElementDefinitionBase(elem, collector, "loc/withVS");

        assertEquals(1, collector.getDependencies().size());
        assertEquals("http://example.org/BindingVS", collector.getDependencies().get(0));
        assertEquals(Origin.BINDING_VALUE_SET, collector.getOrigins().get(0));
    }

    /** -----------------------------------------------------------------------
     *  3.  visitElementDefinitionType – ignored primitive types
     *  ---------------------------------------------------------------------*/
    @Test
    public void testVisitElementDefinitionTypeIgnoresPrimitive() throws Exception {
        ElementDefinition elem = new ElementDefinition();
        elem.setId("prim");
        ElementDefinition.TypeRefComponent type = elem.addType();
        type.setCode("string"); // primitive – should be ignored

        visitor.visitElementDefinitionType(elem, collector, "loc/prim");

        assertTrue(collector.getDependencies().isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  4.  visitElementDefinitionType – relative and absolute type references
     *  ---------------------------------------------------------------------*/
    @Test
    public void testVisitElementDefinitionTypeRelativeReference() throws Exception {
        ElementDefinition elem = new ElementDefinition();
        elem.setId("rel");
        ElementDefinition.TypeRefComponent type = elem.addType();
        type.setCode("CustomType"); // relative

        visitor.visitElementDefinitionType(elem, collector, "loc/rel");

        assertEquals(1, collector.getDependencies().size());
        assertEquals("http://hl7.org/fhir/StructureDefinition/CustomType", collector.getDependencies().get(0));
        assertEquals(Origin.TYPE_CODE, collector.getOrigins().get(0));
    }

    @Test
    public void testVisitElementDefinitionTypeAbsoluteReference() throws Exception {
        ElementDefinition elem = new ElementDefinition();
        elem.setId("abs");
        ElementDefinition.TypeRefComponent type = elem.addType();
        type.setCode("http://example.org/StructureDefinition/Absolute");

        visitor.visitElementDefinitionType(elem, collector, "loc/abs");

        assertEquals(1, collector.getDependencies().size());
        assertEquals("http://example.org/StructureDefinition/Absolute", collector.getDependencies().get(0));
        assertEquals(Origin.TYPE_CODE, collector.getOrigins().get(0));
    }

    /** -----------------------------------------------------------------------
     *  5.  visitElementDefinitionType – profile and targetProfile handling
     *  ---------------------------------------------------------------------*/
    @Test
    public void testVisitElementDefinitionTypeProfileAndTargetProfile() throws Exception {
        ElementDefinition elem = new ElementDefinition();
        elem.setId("profiles");
        ElementDefinition.TypeRefComponent type = elem.addType();
        type.setCode("Reference");
        type.addProfile("http://example.org/Profile1");
        type.addTargetProfile("http://example.org/TargetProfile1");

        visitor.visitElementDefinitionType(elem, collector, "loc/profiles");

        // Expected three dependencies: type code (Reference), profile, targetProfile
        assertEquals(3, collector.getDependencies().size());
        assertTrue(collector.getDependencies().contains("http://hl7.org/fhir/StructureDefinition/Reference"));
        assertTrue(collector.getDependencies().contains("http://example.org/Profile1"));
        assertTrue(collector.getDependencies().contains("http://example.org/TargetProfile1"));
        // Verify origins
        assertTrue(collector.getOrigins().contains(Origin.TYPE_CODE));
        assertTrue(collector.getOrigins().contains(Origin.TYPE_PROFILE));
        assertTrue(collector.getOrigins().contains(Origin.TYPE_TARGET_PROFILE));
    }

    /** -----------------------------------------------------------------------
     *  6.  visitElementDefinitionType – invalid URI leads to DependencyException
     *  ---------------------------------------------------------------------*/
    @Test(expected = DependencyException.class)
    public void testVisitElementDefinitionTypeInvalidUriThrowsException() throws Exception {
        ElementDefinition elem = new ElementDefinition();
        elem.setId("invalid");
        ElementDefinition.TypeRefComponent type = elem.addType();
        // Space character makes the URI invalid
        type.setCode("invalid uri");

        visitor.visitElementDefinitionType(elem, collector, "loc/invalid");
    }

    /** -----------------------------------------------------------------------
     *  7.  visitValueSetCompose – include and exclude components
     *  ---------------------------------------------------------------------*/
    @Test
    public void testVisitValueSetComposeIncludesAndExcludes() throws Exception {
        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = vs.getCompose();

        // include component
        ConceptSetComponent include = compose.addInclude();
        include.setSystem("http://example.org/System1");
        include.addValueSet("http://example.org/IncVS1");
        include.addValueSet("http://example.org/IncVS2");

        // exclude component
        ConceptSetComponent exclude = compose.addExclude();
        exclude.setSystem("http://example.org/System2");
        exclude.addValueSet("http://example.org/ExcVS1");

        visitor.visitValueSetCompose(vs, collector);

        // Expected dependencies: 2 systems + 3 valueSets = 5
        assertEquals(5, collector.getDependencies().size());
        assertTrue(collector.getDependencies().contains("http://example.org/System1"));
        assertTrue(collector.getDependencies().contains("http://example.org/System2"));
        assertTrue(collector.getDependencies().contains("http://example.org/IncVS1"));
        assertTrue(collector.getDependencies().contains("http://example.org/IncVS2"));
        assertTrue(collector.getDependencies().contains("http://example.org/ExcVS1"));

        // Verify origins
        for (Origin o : collector.getOrigins()) {
            assertTrue(
                    o == Origin.COMPOSE_CODE_SYSTEM ||
                    o == Origin.COMPOSE_VALUE_SET);
        }
    }

    /** -----------------------------------------------------------------------
     *  8.  visit(CodeSystem) – supplements handling (indirect via visit)
     *  ---------------------------------------------------------------------*/
    @Test
    public void testVisitCodeSystemSupplementsCollected() throws Exception {
        CodeSystem cs = new CodeSystem();
        cs.setId("myCS");
        cs.setSupplements("http://example.org/SupplementsVS");

        visitor.visit(cs, collector);

        assertEquals(1, collector.getDependencies().size());
        assertEquals("http://example.org/SupplementsVS", collector.getDependencies().get(0));
        assertEquals(Origin.CODE_SYSTEM_SUPPLEMENTS, collector.getOrigins().get(0));
    }

    /** -----------------------------------------------------------------------
     *  9.  visit(IBaseResource) – unknown resource type should not throw
     *  ---------------------------------------------------------------------*/
    @Test
    public void testVisitUnknownResourceDoesNotThrow() throws Exception {
        // Anonymous implementation of IBaseResource that is not a known FHIR resource
        IBaseResource unknown = new IBaseResource() {
            @Override public String fhirType() { return "Unknown"; }
            @Override public String getIdBase() { return null; }
            @Override public void setIdBase(String theId) {}
            @Override public String getIdElement() { return null; }
            @Override public void setIdElement(String theId) {}
            @Override public String getIdPart() { return null; }
            @Override public void setIdPart(String theId) {}
        };

        // Should simply log a warning and return without exception
        visitor.visit(unknown, collector);
        assertTrue(collector.getDependencies().isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  10.  Direct test of makeAbsoluteTypeReference via public API
     *       (relative → absolute, already absolute)
     *  ---------------------------------------------------------------------*/
    @Test
    public void testMakeAbsoluteTypeReferenceIndirectly() throws Exception {
        // Relative reference
        ElementDefinition elemRel = new ElementDefinition();
        elemRel.setId("relRef");
        ElementDefinition.TypeRefComponent typeRel = elemRel.addType();
        typeRel.setCode("MyRelativeType");

        visitor.visitElementDefinitionType(elemRel, collector, "loc/relRef");
        assertEquals("http://hl7.org/fhir/StructureDefinition/MyRelativeType",
                collector.getDependencies().get(0));

        collector.clear();

        // Absolute reference
        ElementDefinition elemAbs = new ElementDefinition();
        elemAbs.setId("absRef");
        ElementDefinition.TypeRefComponent typeAbs = elemAbs.addType();
        typeAbs.setCode("http://example.org/StructureDefinition/AlreadyAbsolute");

        visitor.visitElementDefinitionType(elemAbs, collector, "loc/absRef");
        assertEquals("http://example.org/StructureDefinition/AlreadyAbsolute",
                collector.getDependencies().get(0));
    }
}
