package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.*;
import org.hl7.fhir.r4.model.*;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AccessorCacheR4Test {

    private AccessorCacheR4 cache;

    @Before
    public void setUp() {
        cache = new AccessorCacheR4();
    }

    /**
     * Verify that the cache returns the correct accessor type for a {@link CodeSystem}
     * and that the accessor implements the expected interface.
     */
    @Test
    public void testCodeSystemAccessor() {
        CodeSystem cs = new CodeSystem();
        cs.setName("TestCS");
        cs.setUrl("http://example.org/cs");
        cs.setDescription("A test code system");

        IAccessor accessor = cache.getAccessor(cs);
        assertThat(accessor, instanceOf(CodeSystemAccessorR4.class));
        assertThat(accessor, instanceOf(ICodeSystemAccessor.class));

        // also test the typed getter
        CodeSystemAccessorR4 typed = cache.getAccessor(cs, CodeSystemAccessorR4.class);
        assertSame(accessor, typed);
        assertEquals("TestCS", typed.getName().orElse(null));
        assertEquals("http://example.org/cs", typed.getUrl().orElse(null));
        assertEquals("A test code system", typed.getDescription().orElse(null));
    }

    /**
     * Verify that a {@link CanonicalType} is wrapped by {@link CanonicalTypeAccessorR4}
     * and that its value can be retrieved.
     */
    @Test
    public void testCanonicalTypeAccessor() {
        CanonicalType ct = new CanonicalType("http://example.org/StructureDefinition/Test");
        IAccessor accessor = cache.getAccessor(ct);
        assertThat(accessor, instanceOf(CanonicalTypeAccessorR4.class));
        assertThat(accessor, instanceOf(ICanonicalTypeAccessor.class));

        CanonicalTypeAccessorR4 cta = (CanonicalTypeAccessorR4) accessor;
        assertEquals("http://example.org/StructureDefinition/Test", cta.getValue().orElse(null));
    }

    /**
     * Verify that a {@link StructureDefinition} yields a {@link StructureDefinitionAccessorR4}
     * and that its basic properties are exposed.
     */
    @Test
    public void testStructureDefinitionAccessor() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName("TestStructure");
        sd.setUrl("http://example.org/StructureDefinition/TestStructure");
        sd.setDescription("Test description");
        sd.setType("Observation");
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");

        StructureDefinitionAccessorR4 accessor = cache.getAccessor(sd, StructureDefinitionAccessorR4.class);
        assertNotNull(accessor);
        assertEquals("TestStructure", accessor.getName().orElse(null));
        assertEquals("http://example.org/StructureDefinition/TestStructure", accessor.getUrl().orElse(null));
        assertEquals("Test description", accessor.getDescription().orElse(null));
        assertEquals("Observation", accessor.getType().orElse(null));
        assertEquals("http://hl7.org/fhir/StructureDefinition/DomainResource", accessor.getBaseDefinition().orElse(null));
    }

    /**
     * Verify that a {@link ValueSet} is wrapped correctly and that the compose component can be accessed.
     */
    @Test
    public void testValueSetAccessor() {
        ValueSet vs = new ValueSet();
        vs.setName("TestVS");
        vs.setUrl("http://example.org/ValueSet/TestVS");
        vs.setDescription("ValueSet description");

        // add a simple include component
        ValueSet.ValueSetComposeComponent compose = vs.getCompose();
        compose.addInclude()
                .setSystem("http://loinc.org")
                .addConcept().setCode("1234-5").setDisplay("Test LOINC");

        ValueSetAccessorR4 accessor = cache.getAccessor(vs, ValueSetAccessorR4.class);
        assertNotNull(accessor);
        assertEquals("TestVS", accessor.getName().orElse(null));
        assertEquals("http://example.org/ValueSet/TestVS", accessor.getUrl().orElse(null));
        assertEquals("ValueSet description", accessor.getDescription().orElse(null));

        IValueSetComposeComponentAccessor composeAcc = accessor.getCompose().orElse(null);
        assertNotNull(composeAcc);
        assertThat(composeAcc.getInclude(), not(empty()));
        IConceptSetComponentAccessor includeAcc = composeAcc.getInclude().get(0);
        assertEquals("http://loinc.org", includeAcc.getSystem().orElse(null));
        assertThat(includeAcc.getConcept(), not(empty()));
        IConceptReferenceComponentAccessor conceptAcc = includeAcc.getConcept().get(0);
        assertEquals("1234-5", conceptAcc.getCode().orElse(null));
        assertEquals("Test LOINC", conceptAcc.getDisplay().orElse(null));
    }

    /**
     * Verify that a {@link Property} yields a {@link PropertyAccessorR4} and that its
     * basic characteristics are correctly exposed.
     */
    @Test
    public void testPropertyAccessor() {
        // Create a simple Property (e.g., a primitive string property)
        Property prop = new Property("testProp", "string", "A test property", 0, 1);
        PropertyAccessorR4 accessor = cache.getAccessor(prop, PropertyAccessorR4.class);
        assertNotNull(accessor);
        assertEquals("testProp", accessor.getName());
        assertEquals("string", accessor.getTypeCode());
        assertEquals("A test property", accessor.getDefinition());
        assertEquals(0, accessor.getMinCardinality());
        assertEquals(1, accessor.getMaxCardinality());
        assertFalse(accessor.isList());
        assertFalse(accessor.hasValues());
    }

    /**
     * Verify that primitive types such as {@link StringType} are wrapped by
     * {@link PrimitiveTypeAccessorR4} and that the stringified value can be obtained.
     */
    @Test
    public void testPrimitiveTypeAccessor() throws Exception {
        StringType st = new StringType("sample text");
        PrimitiveTypeAccessorR4<String> accessor = cache.getAccessor(st, PrimitiveTypeAccessorR4.class);
        assertNotNull(accessor);
        assertTrue(accessor.isType(PrimitiveDatatype.STRING));
        assertEquals("sample text", accessor.getStringifiedValue().orElse(null).getValue());
    }

    /**
     * Verify that the cache returns the same accessor instance for the same model object
     * (i.e., caching works) and different instances for different objects.
     */
    @Test
    public void testCachingBehavior() {
        CodeSystem cs1 = new CodeSystem();
        cs1.setUrl("http://example.org/cs1");
        CodeSystem cs2 = new CodeSystem();
        cs2.setUrl("http://example.org/cs2");

        IAccessor acc1a = cache.getAccessor(cs1);
        IAccessor acc1b = cache.getAccessor(cs1);
        IAccessor acc2 = cache.getAccessor(cs2);

        // Same object -> same accessor (reference equality)
        assertSame(acc1a, acc1b);
        // Different objects -> different accessor instances
        assertNotSame(acc1a, acc2);
    }

    /**
     * Verify that providing an unsupported type results in an {@link UnsupportedTypeException}.
     */
    @Test(expected = UnsupportedTypeException.class)
    public void testUnsupportedTypeThrowsException() {
        // String is not a supported model type for the cache
        cache.getAccessor("unsupported");
    }

    /**
     * Verify that the typed getter throws a {@link ClassCastException} when the requested
     * accessor type does not match the actual accessor type.
     */
    @Test(expected = ClassCastException.class)
    public void testTypedGetterWrongTypeThrowsException() {
        // Use a CodeSystem but request a PropertyAccessorR4
        CodeSystem cs = new CodeSystem();
        cache.getAccessor(cs, PropertyAccessorR4.class);
    }

    /**
     * Verify that an {@link Extension} is wrapped by {@link ExtensionAccessorR4}.
     */
    @Test
    public void testExtensionAccessor() {
        Extension ext = new Extension("http://example.org/ext");
        IAccessor accessor = cache.getAccessor(ext);
        assertThat(accessor, instanceOf(ExtensionAccessorR4.class));
        assertThat(accessor, instanceOf(IExtensionAccessor.class));
    }

    /**
     * Verify that a {@link ConceptDefinitionComponent} (nested within a CodeSystem) is
     * wrapped by {@link ConceptDefinitionComponentAccessorR4} and that its properties
     * are accessible.
     */
    @Test
    public void testConceptDefinitionComponentAccessor() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("testCode");
        concept.setDisplay("Test Display");
        ConceptDefinitionComponentAccessorR4 accessor = cache.getAccessor(concept, ConceptDefinitionComponentAccessorR4.class);
        assertNotNull(accessor);
        assertEquals("testCode", accessor.getCode().orElse(null));
        assertEquals("Test Display", accessor.getDisplay().orElse(null));
        // No child concepts or properties added yet
        assertThat(accessor.getChildConcept(), empty());
        assertThat(accessor.getProperty(), empty());
    }

    /**
     * Verify that a {@link BackboneElement} subclass (e.g., {@link StructureDefinition.StructureDefinitionDifferentialComponent})
     * is wrapped by {@link BackboneElementAccessorR4}.
     */
    @Test
    public void testBackboneElementAccessor() {
        StructureDefinition.StructureDefinitionDifferentialComponent diff = new StructureDefinition.StructureDefinitionDifferentialComponent();
        IAccessor accessor = cache.getAccessor(diff);
        assertThat(accessor, instanceOf(BackboneElementAccessorR4.class));
        assertThat(accessor, instanceOf(IBackboneElementAccessor.class));
    }

    /**
     * Verify that a {@link Type} (e.g., {@link CodeableConcept}) is wrapped by {@link TypeAccessorR4}.
     */
    @Test
    public void testTypeAccessor() {
        CodeableConcept cc = new CodeableConcept();
        IAccessor accessor = cache.getAccessor(cc);
        assertThat(accessor, instanceOf(TypeAccessorR4.class));
        assertThat(accessor, instanceOf(ITypeAccessor.class));
    }

    /**
     * Verify that a {@link Element} (e.g., {@link Element}) is wrapped by {@link ElementAccessorR4}
     * and that the base accessor methods work (children list is empty for a fresh element).
     */
    @Test
    public void testElementAccessor() {
        Element element = new Element();
        ElementAccessorR4 accessor = cache.getAccessor(element, ElementAccessorR4.class);
        assertNotNull(accessor);
        assertThat(accessor.children(), empty());
        assertFalse(accessor.getChildByName("any").isPresent());
    }

    /**
     * Verify that a {@link DomainResource} is wrapped by {@link DomainResourceAccessorR4}
     * and that the resource ID can be retrieved when set.
     */
    @Test
    public void testDomainResourceAccessor() {
        Patient patient = new Patient();
        patient.setId("patient-1");
        DomainResourceAccessorR4 accessor = cache.getAccessor(patient, DomainResourceAccessorR4.class);
        assertNotNull(accessor);
        // ResourceAccessorR4 (superclass) provides getId()
        assertEquals("patient-1", accessor.getId().orElse(null));
    }

    /**
     * Verify that a {@link Resource} (e.g., {@link Observation}) is wrapped by {@link ResourceAccessorR4}
     * and that its ID retrieval works.
     */
    @Test
    public void testResourceAccessor() {
        Observation obs = new Observation();
        obs.setId("obs-123");
        ResourceAccessorR4 accessor = cache.getAccessor(obs, ResourceAccessorR4.class);
        assertNotNull(accessor);
        assertEquals("obs-123", accessor.getId().orElse(null));
    }
}
