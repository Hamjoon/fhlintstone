package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4B;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import org.hl7.fhir.r4b.model.*;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.junit.Test;

import java.lang.reflect.Method;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DependencyResourceVisitorR4BTest {

    /** Simple in‑memory collector that records every collect call. */
    private static class TestCollector implements IDependencyCollector {
        static class Entry {
            final String dependency;
            final Origin origin;
            Entry(String dependency, Origin origin) { this.dependency = dependency; this.origin = origin; }
            @Override public String toString() { return dependency + "@" + origin; }
        }

        final List<Entry> entries = new ArrayList<>();

        @Override
        public void collect(String dependency, Origin origin) {
            entries.add(new Entry(dependency, origin));
        }

        @Override
        public void collect(String dependency, Origin origin, String fallback) {
            // fallback variant is not used by the class under test, but implement for completeness
            entries.add(new Entry(dependency, origin));
        }

        List<Entry> getEntries() { return entries; }
    }

    /** Helper to assert that a collector contains a given dependency/origin pair. */
    private static void assertCollected(TestCollector collector, String dependency, Origin origin) {
        assertThat("Collector should contain " + dependency + " with origin " + origin,
                collector.getEntries(),
                hasItem(hasProperty("dependency", is(dependency))));
        assertThat(collector.getEntries(),
                hasItem(hasProperty("origin", is(origin))));
    }

    @Test
    public void testVisitStructureDefinitionBaseAndDifferential() throws Exception {
        // Build a StructureDefinition with a base definition and a differential element
        StructureDefinition sd = new StructureDefinition();
        sd.setId("MyStructure");
        sd.setBaseDefinition("http://example.org/BaseDef");

        // Differential element with a binding that has a value set and a type reference
        ElementDefinition diffElem = new ElementDefinition();
        diffElem.setId("diffElem");
        // binding
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(Enumerations.BindingStrength.REQUIRED);
        binding.setValueSet(new UriType("http://example.org/ValueSet"));
        diffElem.setBinding(binding);
        // type reference (non‑ignored)
        TypeRefComponent typeRef = diffElem.addType();
        typeRef.setCode("MyCustomType");          // not in ignored list
        // type profile (absolute URI)
        typeRef.addProfile("http://example.org/Profile");

        // assemble differential component
        StructureDefinition.StructureDefinitionDifferentialComponent differential = new StructureDefinition.StructureDefinitionDifferentialComponent();
        differential.addElement(diffElem);
        sd.setDifferential(differential);

        // Visitor & collector
        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        visitor.visit(sd, collector);

        // Verify base definition
        assertCollected(collector, "http://example.org/BaseDef", Origin.BASE_DEFINITION);
        // Verify binding value set
        assertCollected(collector, "http://example.org/ValueSet", Origin.BINDING_VALUE_SET);
        // Verify type.code (absolute URI generated)
        assertCollected(collector, "http://hl7.org/fhir/StructureDefinition/MyCustomType", Origin.TYPE_CODE);
        // Verify type.profile (absolute URI was already absolute)
        assertCollected(collector, "http://example.org/Profile", Origin.TYPE_PROFILE);
    }

    @Test
    public void testVisitStructureDefinitionIgnoredPrimitiveType() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("IgnoredTypeSD");
        sd.setBaseDefinition("http://example.org/BaseIgnored");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("elem");
        // type reference using a primitive that should be ignored
        elem.addType().setCode("string"); // primitive, should be ignored

        StructureDefinition.StructureDefinitionDifferentialComponent diff = new StructureDefinition.StructureDefinitionDifferentialComponent();
        diff.addElement(elem);
        sd.setDifferential(diff);

        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        visitor.visit(sd, collector);

        // Base definition must be collected
        assertCollected(collector, "http://example.org/BaseIgnored", Origin.BASE_DEFINITION);
        // No collection for the ignored type
        assertThat(collector.getEntries(),
                not(hasItem(hasProperty("origin", is(Origin.TYPE_CODE)))));
    }

    @Test
    public void testElementDefinitionBindingStrengths() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("BindingStrengthSD");
        sd.setBaseDefinition("http://example.org/Base");

        // Element with NULL strength – should produce no collection
        ElementDefinition nullStrengthElem = new ElementDefinition();
        nullStrengthElem.setId("nullStrength");
        ElementDefinition.ElementDefinitionBindingComponent nullBinding = new ElementDefinition.ElementDefinitionBindingComponent();
        nullBinding.setStrength(Enumerations.BindingStrength.NULL);
        nullStrengthElem.setBinding(nullBinding);

        // Element with EXAMPLE strength – should produce no collection
        ElementDefinition exampleStrengthElem = new ElementDefinition();
        exampleStrengthElem.setId("exampleStrength");
        ElementDefinition.ElementDefinitionBindingComponent exampleBinding = new ElementDefinition.ElementDefinitionBindingComponent();
        exampleBinding.setStrength(Enumerations.BindingStrength.EXAMPLE);
        exampleStrengthElem.setBinding(exampleBinding);

        // Element with REQUIRED strength but without a ValueSet – should not collect
        ElementDefinition requiredNoVS = new ElementDefinition();
        requiredNoVS.setId("requiredNoVS");
        ElementDefinition.ElementDefinitionBindingComponent requiredBinding = new ElementDefinition.ElementDefinitionBindingComponent();
        requiredBinding.setStrength(Enumerations.BindingStrength.REQUIRED);
        requiredNoVS.setBinding(requiredBinding);

        // Assemble differential
        StructureDefinition.StructureDefinitionDifferentialComponent diff = new StructureDefinition.StructureDefinitionDifferentialComponent();
        diff.addElement(nullStrengthElem);
        diff.addElement(exampleStrengthElem);
        diff.addElement(requiredNoVS);
        sd.setDifferential(diff);

        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        visitor.visit(sd, collector);

        // Only the base definition should have been collected – no binding value sets
        assertCollected(collector, "http://example.org/Base", Origin.BASE_DEFINITION);
        assertThat("No binding value set should have been collected",
                collector.getEntries(),
                not(hasItem(hasProperty("origin", is(Origin.BINDING_VALUE_SET)))));
    }

    @Test
    public void testElementDefinitionCodeWarningDoesNotCollect() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("CodeWarningSD");
        sd.setBaseDefinition("http://example.org/Base");

        ElementDefinition elem = new ElementDefinition();
        elem.setId("codeElem");
        elem.setCode(new CodeType("someCode")); // presence of code triggers a warning only

        StructureDefinition.StructureDefinitionDifferentialComponent diff = new StructureDefinition.StructureDefinitionDifferentialComponent();
        diff.addElement(elem);
        sd.setDifferential(diff);

        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        visitor.visit(sd, collector);

        // Only the base definition should be present
        assertCollected(collector, "http://example.org/Base", Origin.BASE_DEFINITION);
        assertEquals(1, collector.getEntries().size());
    }

    @Test
    public void testVisitValueSetIncludeAndExcludeComponents() throws Exception {
        ValueSet vs = new ValueSet();
        vs.setId("MyVS");

        // include component
        ConceptSetComponent include = new ConceptSetComponent();
        include.setSystem("http://example.org/system");
        include.addValueSet("http://example.org/includeVS1");
        include.addValueSet("http://example.org/includeVS2");

        // exclude component
        ConceptSetComponent exclude = new ConceptSetComponent();
        exclude.setSystem("http://example.org/excludeSystem");
        exclude.addValueSet("http://example.org/excludeVS");

        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        compose.addInclude(include);
        compose.addExclude(exclude);
        vs.setCompose(compose);

        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        visitor.visit(vs, collector);

        // Systems
        assertCollected(collector, "http://example.org/system", Origin.COMPOSE_CODE_SYSTEM);
        assertCollected(collector, "http://example.org/excludeSystem", Origin.COMPOSE_CODE_SYSTEM);
        // ValueSets
        assertCollected(collector, "http://example.org/includeVS1", Origin.COMPOSE_VALUE_SET);
        assertCollected(collector, "http://example.org/includeVS2", Origin.COMPOSE_VALUE_SET);
        assertCollected(collector, "http://example.org/excludeVS", Origin.COMPOSE_VALUE_SET);
    }

    @Test
    public void testVisitCodeSystemSupplements() throws Exception {
        CodeSystem cs = new CodeSystem();
        cs.setId("MyCS");
        cs.setSupplements("http://example.org/supplement");

        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        visitor.visit(cs, collector);

        assertCollected(collector, "http://example.org/supplement", Origin.CODE_SYSTEM_SUPPLEMENTS);
    }

    @Test
    public void testMakeAbsoluteTypeReferenceRelativeAndAbsolute() throws Exception {
        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();

        // Use reflection to access the private method
        Method method = DependencyResourceVisitorR4B.class.getDeclaredMethod("makeAbsoluteTypeReference", String.class);
        method.setAccessible(true);

        // Relative reference
        String relative = (String) method.invoke(visitor, "MyType");
        assertEquals("http://hl7.org/fhir/StructureDefinition/MyType", relative);

        // Absolute reference stays untouched
        String absolute = (String) method.invoke(visitor, "http://example.org/Absolute");
        assertEquals("http://example.org/Absolute", absolute);
    }

    @Test
    public void testMakeAbsoluteTypeReferenceInvalidUriThrowsDependencyException() throws Exception {
        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();

        // Make the private method accessible
        Method method = DependencyResourceVisitorR4B.class.getDeclaredMethod("visitElementDefinitionType",
                String.class, String.class, String.class, Origin.class, IDependencyCollector.class);
        method.setAccessible(true);

        TestCollector collector = new TestCollector();

        // The type string is malformed and will cause URISyntaxException -> DependencyException
        try {
            method.invoke(visitor, "::::", "loc", "sub", Origin.TYPE_CODE, collector);
            fail("Expected DependencyException to be thrown");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof DependencyException);
            DependencyException de = (DependencyException) ite.getCause();
            assertThat(de.getMessage(), containsString("Invalid URI"));
        }
    }

    @Test
    public void testVisitUnknownResourceLogsWarningOnly() throws Exception {
        // Create a dummy resource that is not one of the recognized types.
        // IBaseResource is a marker interface; we can use a concrete subclass from the model that is unrelated.
        // For example, a Medication resource (not handled by the visitor).
        Medication med = new Medication();
        med.setId("med1");

        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        TestCollector collector = new TestCollector();

        // No exception should be thrown and no collection should happen.
        visitor.visit(med, collector);
        assertTrue("Collector should be empty for unknown resource", collector.getEntries().isEmpty());
    }
}
