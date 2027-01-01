package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.*;
import org.hl7.fhir.r5.model.*;
import org.junit.Test;
import org.junit.Before;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AccessorCacheR5Test {

    private AccessorCacheR5 cache;

    @Before
    public void setUp() {
        cache = new AccessorCacheR5();
    }

    /**
     * Verify that the cache returns a PropertyAccessorR5 for a {@link Property} instance.
     * The {@link Property} class does not expose a public constructor, therefore we use a
     * concrete subclass {@link org.hl7.fhir.r5.model.ElementDefinition.Property} which is
     * a subclass of {@link Property}. This allows us to create a real instance without
     * mocks.
     */
    @Test
    public void testPropertyAccessor() {
        // ElementDefinition.Property is a concrete subclass of Property
        Property property = new ElementDefinition.Property()
                .setCode("test")
                .setMin(0)
                .setMax("1")
                .setType(Collections.singletonList(new ElementDefinition.TypeRefComponent().setCode("string")));

        IAccessor accessor = cache.getAccessor(property);
        assertThat(accessor, instanceOf(PropertyAccessorR5.class));
        // basic contract check – the accessor should be able to return its name
        PropertyAccessorR5 pa = (PropertyAccessorR5) accessor;
        assertEquals("test", pa.getName());
    }

    @Test
    public void testCodeSystemAccessor() {
        CodeSystem cs = new CodeSystem();
        cs.setName("MyCodeSystem");
        cs.setUrl("http://example.org/codesystem");
        cs.setDescription("A test code system");

        IAccessor accessor = cache.getAccessor(cs);
        assertThat(accessor, instanceOf(CodeSystemAccessorR5.class));
        CodeSystemAccessorR5 csAcc = (CodeSystemAccessorR5) accessor;
        assertEquals("MyCodeSystem", csAcc.getName().orElse(null));
        assertEquals("http://example.org/codesystem", csAcc.getUrl().orElse(null));
        assertEquals("A test code system", csAcc.getDescription().orElse(null));
    }

    @Test
    public void testStructureDefinitionAccessor() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName("MyStructure");
        sd.setUrl("http://example.org/structure");
        sd.setDescription("Structure description");
        sd.setType("Patient");
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");

        IAccessor accessor = cache.getAccessor(sd);
        assertThat(accessor, instanceOf(StructureDefinitionAccessorR5.class));
        StructureDefinitionAccessorR5 sdAcc = (StructureDefinitionAccessorR5) accessor;
        assertEquals("MyStructure", sdAcc.getName().orElse(null));
        assertEquals("http://example.org/structure", sdAcc.getUrl().orElse(null));
        assertEquals("Structure description", sdAcc.getDescription().orElse(null));
        assertEquals("Patient", sdAcc.getType().orElse(null));
        assertEquals("http://hl7.org/fhir/StructureDefinition/DomainResource",
                sdAcc.getBaseDefinition().orElse(null));
    }

    @Test
    public void testValueSetAccessor() {
        ValueSet vs = new ValueSet();
        vs.setName("MyValueSet");
        vs.setUrl("http://example.org/valueset");
        vs.setDescription("ValueSet description");

        IAccessor accessor = cache.getAccessor(vs);
        assertThat(accessor, instanceOf(ValueSetAccessorR5.class));
        ValueSetAccessorR5 vsAcc = (ValueSetAccessorR5) accessor;
        assertEquals("MyValueSet", vsAcc.getName().orElse(null));
        assertEquals("http://example.org/valueset", vsAcc.getUrl().orElse(null));
        assertEquals("ValueSet description", vsAcc.getDescription().orElse(null));
    }

    @Test
    public void testBackboneElementAccessor() {
        // ConceptDefinitionComponent extends BackboneElement
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent()
                .setCode("code1")
                .setDisplay("Display1");

        IAccessor accessor = cache.getAccessor(concept);
        assertThat(accessor, instanceOf(ConceptDefinitionComponentAccessorR5.class));
        ConceptDefinitionComponentAccessorR5 cAcc = (ConceptDefinitionComponentAccessorR5) accessor;
        assertEquals("code1", cAcc.getCode().orElse(null));
        assertEquals("Display1", cAcc.getDisplay().orElse(null));
    }

    @Test
    public void testElementDefinitionAccessor() {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed1");
        ed.setPath("Patient.name");
        ed.setMin(0);
        ed.setMax("1");
        ed.setDefinition("Patient name");
        ed.setShort("Name");

        IAccessor accessor = cache.getAccessor(ed);
        assertThat(accessor, instanceOf(ElementDefinitionAccessorR5.class));
        ElementDefinitionAccessorR5 edAcc = (ElementDefinitionAccessorR5) accessor;
        assertEquals("ed1", edAcc.getId().orElse(null));
        assertEquals("Patient.name", edAcc.getPath().orElse(null));
        assertEquals(Integer.valueOf(0), edAcc.getMin().orElse(null));
        assertEquals("1", edAcc.getMax().orElse(null));
        assertEquals("Patient name", edAcc.getDefinition().orElse(null));
        assertEquals("Name", edAcc.getShort().orElse(null));
    }

    @Test
    public void testExtensionAccessor() {
        Extension ext = new Extension("http://example.org/ext", new StringType("value"));
        IAccessor accessor = cache.getAccessor(ext);
        assertThat(accessor, instanceOf(ExtensionAccessorR5.class));
        // No further getters on the accessor are required for this test
    }

    @Test
    public void testPrimitiveTypeAccessor() {
        StringType stringType = new StringType("hello");
        IAccessor accessor = cache.getAccessor(stringType);
        assertThat(accessor, instanceOf(PrimitiveTypeAccessorR5.class));
        PrimitiveTypeAccessorR5<?> primAcc = (PrimitiveTypeAccessorR5<?>) accessor;
        // The primitive accessor should be able to return a stringified value
        try {
            StringifiedValue sv = primAcc.getStringifiedValue().orElse(null);
            assertNotNull(sv);
            assertEquals("hello", sv.getValue());
        } catch (UnsupportedTypeException e) {
            fail("Unexpected UnsupportedTypeException: " + e.getMessage());
        }
    }

    @Test
    public void testDataTypeAccessor() {
        BooleanType boolType = new BooleanType(true);
        IAccessor accessor = cache.getAccessor(boolType);
        assertThat(accessor, instanceOf(TypeAccessorR5.class));
        // TypeAccessorR5 does not expose additional behavior needed for the test
    }

    @Test
    public void testBaseAccessor() {
        // Base is abstract; use a concrete subclass – e.g., CodeSystem (which extends Base)
        CodeSystem cs = new CodeSystem();
        cs.setId("cs-id");
        IAccessor accessor = cache.getAccessor(cs);
        assertThat(accessor, instanceOf(BaseAccessorR5.class));
        BaseAccessorR5 baseAcc = (BaseAccessorR5) accessor;
        // Verify that toString includes the class name (basic sanity)
        assertThat(baseAcc.toString(), containsString("BaseAccessorR5"));
    }

    @Test
    public void testUnsupportedTypeThrowsException() {
        Object unsupported = new java.util.Date();
        try {
            cache.getAccessor(unsupported);
            fail("Expected UnsupportedTypeException to be thrown");
        } catch (UnsupportedTypeException e) {
            assertThat(e.getMessage(), containsString("Unsupported type"));
        }
    }

    @Test
    public void testNullKeyThrowsException() {
        try {
            cache.getAccessor(null);
            fail("Expected NullPointerException or UnsupportedTypeException for null key");
        } catch (Exception e) {
            // Accept either NPE (from Guava cache) or the library's own exception
            assertTrue(e instanceof NullPointerException || e instanceof UnsupportedTypeException);
        }
    }
}
