package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorCacheR4B;
import de.fhlintstone.accessors.model.*;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hl7.fhir.r4b.model.*;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AccessorCacheR4BTest {

    /** Helper that checks that the accessor returned for *obj* is an instance of *expectedClass*. */
    private <T extends IAccessor> void assertAccessor(Object obj, Class<T> expectedClass) {
        AccessorCacheR4B cache = new AccessorCacheR4B();
        IAccessor accessor = cache.getAccessor(obj);
        assertNotNull("Accessor should not be null for " + obj.getClass().getSimpleName(), accessor);
        assertThat(accessor, instanceOf(expectedClass));

        // the generic overload must return the same instance (and be castable)
        T typed = cache.getAccessor(obj, expectedClass);
        assertSame("Typed accessor should be the same instance as the raw accessor", accessor, typed);
    }

    @Test
    public void testPropertyAccessor() {
        Property property = new Property("testProp", new StringType("value"));
        assertAccessor(property, PropertyAccessorR4B.class);
    }

    @Test
    public void testCodeSystemAccessor() {
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/cs");
        cs.setName("MyCodeSystem");
        assertAccessor(cs, CodeSystemAccessorR4B.class);
    }

    @Test
    public void testStructureDefinitionAccessor() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/sd");
        sd.setName("MyStructureDefinition");
        assertAccessor(sd, StructureDefinitionAccessorR4B.class);
    }

    @Test
    public void testValueSetAccessor() {
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/vs");
        vs.setName("MyValueSet");
        assertAccessor(vs, ValueSetAccessorR4B.class);
    }

    @Test
    public void testCanonicalResourceAccessor() {
        // Anonymous subclass of the abstract CanonicalResource to hit the dedicated branch
        CanonicalResource cr = new CanonicalResource() {
            private static final long serialVersionUID = 1L;
        };
        assertAccessor(cr, CanonicalResourceAccessorR4B.class);
    }

    @Test
    public void testDomainResourceAccessor() {
        DomainResource dr = new DomainResource() {
            private static final long serialVersionUID = 1L;
        };
        assertAccessor(dr, DomainResourceAccessorR4B.class);
    }

    @Test
    public void testResourceAccessor() {
        // Anonymous Resource that is *not* a DomainResource
        Resource res = new Resource() {
            private static final long serialVersionUID = 1L;
        };
        assertAccessor(res, ResourceAccessorR4B.class);
    }

    @Test
    public void testConceptDefinitionComponentAccessor() {
        ConceptDefinitionComponent comp = new ConceptDefinitionComponent();
        assertAccessor(comp, ConceptDefinitionComponentAccessorR4B.class);
    }

    @Test
    public void testConceptPropertyComponentAccessor() {
        ConceptPropertyComponent comp = new ConceptPropertyComponent();
        assertAccessor(comp, ConceptPropertyComponentAccessorR4B.class);
    }

    @Test
    public void testConceptReferenceComponentAccessor() {
        ConceptReferenceComponent comp = new ConceptReferenceComponent();
        assertAccessor(comp, ConceptReferenceComponentAccessorR4B.class);
    }

    @Test
    public void testConceptSetComponentAccessor() {
        ConceptSetComponent comp = new ConceptSetComponent();
        assertAccessor(comp, ConceptSetComponentAccessorR4B.class);
    }

    @Test
    public void testConceptSetFilterComponentAccessor() {
        ConceptSetFilterComponent comp = new ConceptSetFilterComponent();
        assertAccessor(comp, ConceptSetFilterComponentAccessorR4B.class);
    }

    @Test
    public void testStructureDefinitionDifferentialComponentAccessor() {
        StructureDefinitionDifferentialComponent comp = new StructureDefinitionDifferentialComponent();
        assertAccessor(comp, StructureDefinitionDifferentialComponentAccessorR4B.class);
    }

    @Test
    public void testStructureDefinitionSnapshotComponentAccessor() {
        StructureDefinitionSnapshotComponent comp = new StructureDefinitionSnapshotComponent();
        assertAccessor(comp, StructureDefinitionSnapshotComponentAccessorR4B.class);
    }

    @Test
    public void testValueSetComposeComponentAccessor() {
        ValueSetComposeComponent comp = new ValueSetComposeComponent();
        assertAccessor(comp, ValueSetComposeComponentAccessorR4B.class);
    }

    @Test
    public void testBackboneElementAccessor() {
        BackboneElement be = new BackboneElement() {
            private static final long serialVersionUID = 1L;
        };
        assertAccessor(be, BackboneElementAccessorR4B.class);
    }

    @Test
    public void testElementDefinitionAccessor() {
        ElementDefinition ed = new ElementDefinition();
        assertAccessor(ed, ElementDefinitionAccessorR4B.class);
    }

    @Test
    public void testElementDefinitionBindingComponentAccessor() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        assertAccessor(comp, ElementDefinitionBindingComponentAccessorR4B.class);
    }

    @Test
    public void testElementTypeRefComponentAccessor() {
        TypeRefComponent comp = new TypeRefComponent();
        assertAccessor(comp, ElementTypeRefComponentAccessorR4B.class);
    }

    @Test
    public void testBackboneTypeAccessor() {
        BackboneType bt = new BackboneType() {
            private static final long serialVersionUID = 1L;
        };
        assertAccessor(bt, BackboneTypeAccessorR4B.class);
    }

    @Test
    public void testExtensionAccessor() {
        Extension ext = new Extension();
        assertAccessor(ext, ExtensionAccessorR4B.class);
    }

    @Test
    public void testCanonicalTypeAccessor() {
        CanonicalType ct = new CanonicalType("http://example.org/canonical");
        assertAccessor(ct, CanonicalTypeAccessorR4B.class);
    }

    @Test
    public void testUriTypeAccessor() {
        UriType uri = new UriType("http://example.org/uri");
        assertAccessor(uri, UriTypeAccessorR4B.class);
    }

    @Test
    public void testPrimitiveTypeAccessor() {
        StringType primitive = new StringType("primitive");
        assertAccessor(primitive, PrimitiveTypeAccessorR4B.class);
    }

    @Test
    public void testDataTypeAccessor() {
        // CodeableConcept is a DataType but not a PrimitiveType, so it should hit the DataType branch
        CodeableConcept cc = new CodeableConcept();
        assertAccessor(cc, TypeAccessorR4B.class);
    }

    @Test
    public void testElementAccessor() {
        Element el = new Element();
        assertAccessor(el, ElementAccessorR4B.class);
    }

    @Test
    public void testBaseAccessor() {
        // An anonymous subclass of Base that is not an Element, BackboneElement, etc.
        Base base = new Base() {
            private static final long serialVersionUID = 1L;
        };
        assertAccessor(base, BaseAccessorR4B.class);
    }

    @Test
    public void testUnsupportedTypeThrowsException() {
        AccessorCacheR4B cache = new AccessorCacheR4B();
        String unsupported = "I am not a model object";
        try {
            cache.getAccessor(unsupported);
            fail("Expected UnsupportedTypeException to be thrown");
        } catch (UnsupportedTypeException e) {
            assertThat(e.getMessage(), containsString("Unsupported type"));
        }
    }

    @Test
    public void testCachingBehaviour() {
        AccessorCacheR4B cache = new AccessorCacheR4B();
        Property property = new Property("cachedProp", new StringType("x"));
        IAccessor first = cache.getAccessor(property);
        IAccessor second = cache.getAccessor(property);
        assertSame("Accessor instances should be cached and identical", first, second);
    }
}
