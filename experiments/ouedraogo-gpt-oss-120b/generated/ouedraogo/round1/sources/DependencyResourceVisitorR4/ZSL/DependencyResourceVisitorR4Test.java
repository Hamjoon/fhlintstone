package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import org.hl7.fhir.r4.model.*;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.net.URISyntaxException;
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

    /** Simple in‑memory collector used by the tests */
    private static class TestCollector implements IDependencyCollector {
        static class Entry {
            final String dependency;
            final Origin origin;
            Entry(String d, Origin o) { this.dependency = d; this.origin = o; }
        }
        private final List<Entry> entries = new ArrayList<>();

        @Override
        public void collect(String dependency, Origin origin) throws DependencyException {
            entries.add(new Entry(dependency, origin));
        }

        @Override
        public void collect(String dependency, Origin origin, String fallback) throws DependencyException {
            // fallback not used in current visitor implementation – still record it
            entries.add(new Entry(dependency, origin));
        }

        List<Entry> getEntries() {
            return entries;
        }

        boolean contains(String dependency, Origin origin) {
            return entries.stream()
                    .anyMatch(e -> e.dependency.equals(dependency) && e.origin == origin);
        }
    }

    /** Helper to invoke private methods via reflection */
    private Object invokePrivate(String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = DependencyResourceVisitorR4.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(visitor, args);
    }

    @Test
    public void testVisitStructureDefinitionBaseDefinitionCollected() throws Exception {
        StructureDefinition sd = new StructureDefinition();
        sd.setId("MySD");
        sd.setBaseDefinition("http://example.org/BaseDef");

        // differential with a simple element that has a binding (valueSet) and a non‑ignored type
        ElementDefinition diffElem = new ElementDefinition();
        diffElem.setId("diff1");
        diffElem.setPath("MySD.diff1");

        // binding
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(Enumerations.BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/ValueSet/binding");
        diffElem.setBinding(binding);

        // type (non‑ignored)
        ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        typeRef.setCode("MyCustomType");
        diffElem.addType(typeRef);

        sd.getDifferential().addElement(diffElem);

        visitor.visit(sd, collector);

        // base definition
        assertTrue("BaseDefinition should be collected",
                collector.contains("http://example.org/BaseDef", Origin.BASE_DEFINITION));

        // binding value set
        assertTrue("Binding value set should be collected",
                collector.contains("http://example.org/ValueSet/binding", Origin.BINDING_VALUE_SET));

        // type reference – should be converted to absolute URI
        assertTrue("Non‑ignored type should be collected as absolute URI",
                collector.contains("http://hl7.org/fhir/StructureDefinition/MyCustomType", Origin.TYPE_CODE));
    }

    @Test
    public void testVisitElementDefinitionBaseStrengthNull() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed1");
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        // no strength set -> defaults to NULL
        ed.setBinding(binding);

        // invoke private method directly
        invokePrivate("visitElementDefinitionBase",
                new Class[]{ElementDefinition.class, IDependencyCollector.class, String.class},
                ed, collector, "testLocation");

        // No collection should happen
        assertTrue("No dependency should be collected for NULL strength", collector.getEntries().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionBaseStrengthExample() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed2");
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(Enumerations.BindingStrength.EXAMPLE);
        ed.setBinding(binding);

        invokePrivate("visitElementDefinitionBase",
                new Class[]{ElementDefinition.class, IDependencyCollector.class, String.class},
                ed, collector, "testLocation");

        // Still no collection
        assertTrue("Example strength should not cause collection", collector.getEntries().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionBaseWithValueSet() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed3");
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(Enumerations.BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/ValueSet/xyz");
        ed.setBinding(binding);

        invokePrivate("visitElementDefinitionBase",
                new Class[]{ElementDefinition.class, IDependencyCollector.class, String.class},
                ed, collector, "loc");

        assertTrue("Binding value set should be collected",
                collector.contains("http://example.org/ValueSet/xyz", Origin.BINDING_VALUE_SET));
    }

    @Test
    public void testVisitElementDefinitionBaseWithoutValueSetLogsWarningOnly() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed4");
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(Enumerations.BindingStrength.PREFERRED); // non‑null, non‑example
        // no valueSet
        ed.setBinding(binding);

        invokePrivate("visitElementDefinitionBase",
                new Class[]{ElementDefinition.class, IDependencyCollector.class, String.class},
                ed, collector, "loc2");

        // No collection expected
        assertTrue("Binding without value set should not collect anything", collector.getEntries().isEmpty());
    }

    @Test
    public void testVisitElementDefinitionTypeCollectsNonIgnoredAndIgnoresPrimitive() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed5");

        // type with ignored primitive "string"
        ElementDefinition.TypeRefComponent ignored = new ElementDefinition.TypeRefComponent();
        ignored.setCode("string"); // primitive, should be ignored
        ed.addType(ignored);

        // type with custom code and a profile + targetProfile
        ElementDefinition.TypeRefComponent custom = new ElementDefinition.TypeRefComponent();
        custom.setCode("CustomType");
        custom.addProfile("http://example.org/Profile/1");
        custom.addTargetProfile("http://example.org/Target/2");
        ed.addType(custom);

        // invoke private method that processes the whole element definition (calls type handling)
        invokePrivate("visitElementDefinition",
                new Class[]{ElementDefinition.class, IDependencyCollector.class, String.class},
                ed, collector, "parentLoc");

        // Primitive should be ignored – not present
        assertFalse("Ignored primitive type should not be collected",
                collector.contains("http://hl7.org/fhir/StructureDefinition/string", Origin.TYPE_CODE));

        // Custom type code collected
        assertTrue("Custom type code should be collected",
                collector.contains("http://hl7.org/fhir/StructureDefinition/CustomType", Origin.TYPE_CODE));

        // Profile collected
        assertTrue("Profile URL should be collected",
                collector.contains("http://example.org/Profile/1", Origin.TYPE_PROFILE));

        // TargetProfile collected
        assertTrue("TargetProfile URL should be collected",
                collector.contains("http://example.org/Target/2", Origin.TYPE_TARGET_PROFILE));
    }

    @Test(expected = DependencyException.class)
    public void testVisitElementDefinitionTypeInvalidUriThrows() throws Exception {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed6");
        ElementDefinition.TypeRefComponent bad = new ElementDefinition.TypeRefComponent();
        bad.setCode("ht tp://bad^uri"); // malformed
        ed.addType(bad);

        // This should result in a DependencyException bubbling up
        invokePrivate("visitElementDefinition",
                new Class[]{ElementDefinition.class, IDependencyCollector.class, String.class},
                ed, collector, "parentLoc");
    }

    @Test
    public void testVisitValueSetComposeCollectsSystemAndValueSet() throws Exception {
        ValueSet vs = new ValueSet();
        vs.setId("vs1");
        ValueSet.ValueSetComposeComponent compose = vs.getCompose();

        // include component
        ValueSet.ConceptSetComponent include = compose.addInclude();
        include.setSystem("http://example.org/SystemA");
        include.addValueSet("http://example.org/ValueSet/Inc1");
        include.addValueSet("http://example.org/ValueSet/Inc2");

        // exclude component
        ValueSet.ConceptSetComponent exclude = compose.addExclude();
        exclude.setSystem("http://example.org/SystemB");
        exclude.addValueSet("http://example.org/ValueSet/Exc1");

        visitor.visit(vs, collector);

        // Systems
        assertTrue(collector.contains("http://example.org/SystemA", Origin.COMPOSE_CODE_SYSTEM));
        assertTrue(collector.contains("http://example.org/SystemB", Origin.COMPOSE_CODE_SYSTEM));

        // Include value sets
        assertTrue(collector.contains("http://example.org/ValueSet/Inc1", Origin.COMPOSE_VALUE_SET));
        assertTrue(collector.contains("http://example.org/ValueSet/Inc2", Origin.COMPOSE_VALUE_SET));

        // Exclude value set
        assertTrue(collector.contains("http://example.org/ValueSet/Exc1", Origin.COMPOSE_VALUE_SET));
    }

    @Test
    public void testVisitCodeSystemSupplementsCollected() throws Exception {
        CodeSystem cs = new CodeSystem();
        cs.setId("cs1");
        cs.setSupplements("http://example.org/ValueSet/Supplements");

        visitor.visit(cs, collector);

        assertTrue("Supplements value set should be collected",
                collector.contains("http://example.org/ValueSet/Supplements", Origin.CODE_SYSTEM_SUPPLEMENTS));
    }

    @Test
    public void testMakeAbsoluteTypeReferenceRelative() throws Exception {
        String relative = "MyType";
        String result = (String) invokePrivate("makeAbsoluteTypeReference",
                new Class[]{String.class}, relative);
        assertEquals("http://hl7.org/fhir/StructureDefinition/MyType", result);
    }

    @Test
    public void testMakeAbsoluteTypeReferenceAbsolute() throws Exception {
        String absolute = "http://example.org/Some/Absolute";
        String result = (String) invokePrivate("makeAbsoluteTypeReference",
                new Class[]{String.class}, absolute);
        assertEquals(absolute, result);
    }

    @Test
    public void testIgnoredTypesSupplierContainsPrimitives() throws Exception {
        // Access the private supplier field via reflection
        java.lang.reflect.Field field = DependencyResourceVisitorR4.class.getDeclaredField("ignoredTypesSupplier");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        com.google.common.base.Supplier<com.google.common.collect.ImmutableSet<String>> supplier =
                (com.google.common.base.Supplier<com.google.common.collect.ImmutableSet<String>>) field.get(visitor);
        // Primitive "string" must be present
        assertTrue("Ignored types supplier should contain primitive 'string'",
                supplier.get().contains("string"));
        // FHIRPath type should also be present
        assertTrue("Ignored types supplier should contain FHIRPath type",
                supplier.get().contains("http://hl7.org/fhirpath/System.String"));
    }

    @Test
    public void testVisitUnknownResourceLogsWarningAndDoesNotFail() throws Exception {
        // Use a resource type that the visitor does not explicitly handle, e.g., Observation
        org.hl7.fhir.r4.model.Observation obs = new org.hl7.fhir.r4.model.Observation();
        obs.setId("obs1");
        // No exception should be thrown
        visitor.visit(obs, collector);
        // Collector should stay empty
        assertTrue("Collector should remain empty for unknown resource type", collector.getEntries().isEmpty());
    }
}
