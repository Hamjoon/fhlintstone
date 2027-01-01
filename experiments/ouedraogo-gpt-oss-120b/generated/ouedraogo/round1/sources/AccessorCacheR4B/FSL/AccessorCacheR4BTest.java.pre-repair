package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.*;
import org.hl7.fhir.r4b.model.*;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

import static org.junit.Assert.*;

public class AccessorCacheR4BTest {

    private final AccessorCacheR4B cache = new AccessorCacheR4B();

    @Test
    public void testPropertyAccessor() {
        Property property = new Property("name", "type", 0, 1);
        IAccessor accessor = cache.getAccessor(property);
        assertTrue(accessor instanceof PropertyAccessorR4B);
    }

    @Test
    public void testCodeSystemAccessor() {
        CodeSystem cs = new CodeSystem();
        cs.setName("MyCodeSystem");
        cs.setUrl("http://example.org/cs");
        IAccessor accessor = cache.getAccessor(cs);
        assertTrue(accessor instanceof CodeSystemAccessorR4B);
    }

    @Test
    public void testStructureDefinitionAccessor() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName("MyStructureDefinition");
        sd.setUrl("http://example.org/sd");
        IAccessor accessor = cache.getAccessor(sd);
        assertTrue(accessor instanceof StructureDefinitionAccessorR4B);
    }

    @Test
    public void testValueSetAccessor() {
        ValueSet vs = new ValueSet();
        vs.setName("MyValueSet");
        IAccessor accessor = cache.getAccessor(vs);
        assertTrue(accessor instanceof ValueSetAccessorR4B);
    }

    @Test
    public void testCanonicalResourceAccessor() {
        // CanonicalResource is abstract – use an anonymous subclass
        CanonicalResource cr = new CanonicalResource() {};
        IAccessor accessor = cache.getAccessor(cr);
        assertTrue(accessor instanceof CanonicalResourceAccessorR4B);
    }

    @Test
    public void testDomainResourceAccessor() {
        DomainResource dr = new DomainResource() {};
        IAccessor accessor = cache.getAccessor(dr);
        assertTrue(accessor instanceof DomainResourceAccessorR4B);
    }

    @Test
    public void testResourceAccessor() {
        Resource r = new Resource() {};
        IAccessor accessor = cache.getAccessor(r);
        assertTrue(accessor instanceof ResourceAccessorR4B);
    }

    @Test
    public void testConceptDefinitionComponentAccessor() {
        ConceptDefinitionComponent cdc = new ConceptDefinitionComponent();
        IAccessor accessor = cache.getAccessor(cdc);
        assertTrue(accessor instanceof ConceptDefinitionComponentAccessorR4B);
    }

    @Test
    public void testConceptPropertyComponentAccessor() {
        ConceptPropertyComponent cpc = new ConceptPropertyComponent();
        IAccessor accessor = cache.getAccessor(cpc);
        assertTrue(accessor instanceof ConceptPropertyComponentAccessorR4B);
    }

    @Test
    public void testConceptReferenceComponentAccessor() {
        ConceptReferenceComponent crc = new ConceptReferenceComponent();
        IAccessor accessor = cache.getAccessor(crc);
        assertTrue(accessor instanceof ConceptReferenceComponentAccessorR4B);
    }

    @Test
    public void testConceptSetComponentAccessor() {
        ConceptSetComponent csc = new ConceptSetComponent();
        IAccessor accessor = cache.getAccessor(csc);
        assertTrue(accessor instanceof ConceptSetComponentAccessorR4B);
    }

    @Test
    public void testConceptSetFilterComponentAccessor() {
        ConceptSetFilterComponent csfc = new ConceptSetFilterComponent();
        IAccessor accessor = cache.getAccessor(csfc);
        assertTrue(accessor instanceof ConceptSetFilterComponentAccessorR4B);
    }

    @Test
    public void testStructureDefinitionDifferentialComponentAccessor() {
        StructureDefinition.StructureDefinitionDifferentialComponent diff =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        IAccessor accessor = cache.getAccessor(diff);
        assertTrue(accessor instanceof StructureDefinitionDifferentialComponentAccessorR4B);
    }

    @Test
    public void testStructureDefinitionSnapshotComponentAccessor() {
        StructureDefinition.StructureDefinitionSnapshotComponent snap =
                new StructureDefinition.StructureDefinitionSnapshotComponent();
        IAccessor accessor = cache.getAccessor(snap);
        assertTrue(accessor instanceof StructureDefinitionSnapshotComponentAccessorR4B);
    }

    @Test
    public void testValueSetComposeComponentAccessor() {
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        IAccessor accessor = cache.getAccessor(compose);
        assertTrue(accessor instanceof ValueSetComposeComponentAccessorR4B);
    }

    @Test
    public void testBackboneElementAccessor() {
        BackboneElement be = new BackboneElement() {};
        IAccessor accessor = cache.getAccessor(be);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
    }

    @Test
    public void testElementDefinitionAccessor() {
        ElementDefinition ed = new ElementDefinition();
        IAccessor accessor = cache.getAccessor(ed);
        assertTrue(accessor instanceof ElementDefinitionAccessorR4B);
    }

    @Test
    public void testElementDefinitionBindingComponentAccessor() {
        ElementDefinition.ElementDefinitionBindingComponent bind =
                new ElementDefinition.ElementDefinitionBindingComponent();
        IAccessor accessor = cache.getAccessor(bind);
        assertTrue(accessor instanceof ElementDefinitionBindingComponentAccessorR4B);
    }

    @Test
    public void testTypeRefComponentAccessor() {
        ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        IAccessor accessor = cache.getAccessor(typeRef);
        assertTrue(accessor instanceof ElementTypeRefComponentAccessorR4B);
    }

    @Test
    public void testBackboneTypeAccessor() {
        BackboneType bt = new BackboneType() {};
        IAccessor accessor = cache.getAccessor(bt);
        assertTrue(accessor instanceof BackboneTypeAccessorR4B);
    }

    @Test
    public void testExtensionAccessor() {
        Extension ext = new Extension();
        IAccessor accessor = cache.getAccessor(ext);
        assertTrue(accessor instanceof ExtensionAccessorR4B);
    }

    @Test
    public void testCanonicalTypeAccessor() {
        CanonicalType ct = new CanonicalType("http://example.org/canonical");
        IAccessor accessor = cache.getAccessor(ct);
        assertTrue(accessor instanceof CanonicalTypeAccessorR4B);
    }

    @Test
    public void testUriTypeAccessor() {
        UriType ut = new UriType("http://example.org/uri");
        IAccessor accessor = cache.getAccessor(ut);
        assertTrue(accessor instanceof UriTypeAccessorR4B);
    }

    @Test
    public void testPrimitiveTypeAccessor() {
        // StringType extends PrimitiveType<String>
        StringType st = new StringType("hello");
        IAccessor accessor = cache.getAccessor(st);
        assertTrue(accessor instanceof PrimitiveTypeAccessorR4B);
    }

    @Test
    public void testDataTypeAccessor() {
        // CodeType extends DataType
        CodeType ct = new CodeType("code");
        IAccessor accessor = cache.getAccessor(ct);
        assertTrue(accessor instanceof TypeAccessorR4B);
    }

    @Test
    public void testElementAccessor() {
        Element el = new Element();
        IAccessor accessor = cache.getAccessor(el);
        assertTrue(accessor instanceof ElementAccessorR4B);
    }

    @Test
    public void testBaseAccessor() {
        Base base = new Base() {};
        IAccessor accessor = cache.getAccessor(base);
        assertTrue(accessor instanceof BaseAccessorR4B);
    }

    @Test
    public void testGetAccessorWithTypedReturn() {
        CodeSystem cs = new CodeSystem();
        cs.setName("TypedCS");
        CodeSystemAccessorR4B accessor = cache.getAccessor(cs, CodeSystemAccessorR4B.class);
        assertNotNull(accessor);
        assertEquals(cs, accessor.getModelObject()); // assuming accessor exposes the model object via a getter; if not, just check type
    }

    @Test
    public void testUnsupportedTypeThrowsException() {
        Object unknown = new Object();
        try {
            cache.getAccessor(unknown);
            fail("Expected UnsupportedTypeException to be thrown");
        } catch (UnsupportedTypeException e) {
            // expected
            assertThat(e.getMessage(), Matchers.containsString("Unsupported type"));
        }
    }
}
