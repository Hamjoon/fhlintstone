package de.fhlintstone.accessors;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.junit.Test;
import org.junit.Before;

import com.google.common.cache.CacheLoader;

import org.hl7.fhir.r4b.model.*;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4b.model.ValueSet.ValueSetComposeComponent;

import de.fhlintstone.accessors.model.*;

public class AccessorCacheR4BTest {

    private AccessorCacheR4B cache;

    @Before
    public void setUp() {
        cache = new AccessorCacheR4B();
    }

    /* -------------------------------------------------------------
     *  Happy‑path tests – one for each switch branch
     * ------------------------------------------------------------- */

    @Test
    public void testGetAccessor_forProperty() {
        Property property = new Property()
                .setCode("test")
                .setType("string")
                .setMin(0)
                .setMax("1");
        IAccessor accessor = cache.getAccessor(property);
        assertThat(accessor, instanceOf(PropertyAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forCodeSystem() {
        CodeSystem cs = new CodeSystem()
                .setUrl("http://example.org/cs")
                .setName("ExampleCS");
        IAccessor accessor = cache.getAccessor(cs);
        assertThat(accessor, instanceOf(CodeSystemAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forStructureDefinition() {
        StructureDefinition sd = new StructureDefinition()
                .setUrl("http://example.org/sd")
                .setName("ExampleSD");
        IAccessor accessor = cache.getAccessor(sd);
        assertThat(accessor, instanceOf(StructureDefinitionAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forValueSet() {
        ValueSet vs = new ValueSet()
                .setUrl("http://example.org/vs")
                .setName("ExampleVS");
        IAccessor accessor = cache.getAccessor(vs);
        assertThat(accessor, instanceOf(ValueSetAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forCanonicalResource() {
        // ConceptMap extends CanonicalResource and is not matched by earlier cases
        ConceptMap cm = new ConceptMap()
                .setUrl("http://example.org/cm")
                .setName("ExampleCM");
        IAccessor accessor = cache.getAccessor(cm);
        assertThat(accessor, instanceOf(CanonicalResourceAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forDomainResource() {
        // Patient extends DomainResource (and also Resource)
        Patient patient = new Patient()
                .setId("patient-1");
        IAccessor accessor = cache.getAccessor(patient);
        assertThat(accessor, instanceOf(DomainResourceAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forResource() {
        // Parameters extends Resource but not DomainResource
        Parameters params = new Parameters();
        IAccessor accessor = cache.getAccessor(params);
        assertThat(accessor, instanceOf(ResourceAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forConceptDefinitionComponent() {
        ConceptDefinitionComponent comp = new ConceptDefinitionComponent()
                .setCode("code1");
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptDefinitionComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forConceptPropertyComponent() {
        ConceptPropertyComponent prop = new ConceptPropertyComponent()
                .setCode("propCode");
        IAccessor accessor = cache.getAccessor(prop);
        assertThat(accessor, instanceOf(ConceptPropertyComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forConceptReferenceComponent() {
        ConceptReferenceComponent cref = new ConceptReferenceComponent()
                .setCode("refCode");
        IAccessor accessor = cache.getAccessor(cref);
        assertThat(accessor, instanceOf(ConceptReferenceComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forConceptSetComponent() {
        ConceptSetComponent cset = new ConceptSetComponent()
                .setSystem("http://example.org/system");
        IAccessor accessor = cache.getAccessor(cset);
        assertThat(accessor, instanceOf(ConceptSetComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forConceptSetFilterComponent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent()
                .setProperty("prop")
                .setOp(ConceptSetFilterComponent.FilterOperator.EQUAL);
        IAccessor accessor = cache.getAccessor(filter);
        assertThat(accessor, instanceOf(ConceptSetFilterComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forStructureDefinitionDifferentialComponent() {
        StructureDefinitionDifferentialComponent diff = new StructureDefinition()
                .getDifferential();
        IAccessor accessor = cache.getAccessor(diff);
        // Because BackboneElement case appears before the specific one,
        // the result is a BackboneElementAccessorR4B
        assertThat(accessor, instanceOf(BackboneElementAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forStructureDefinitionSnapshotComponent() {
        StructureDefinitionSnapshotComponent snap = new StructureDefinition()
                .getSnapshot();
        IAccessor accessor = cache.getAccessor(snap);
        // Same reasoning as above – BackboneElement case is chosen first
        assertThat(accessor, instanceOf(BackboneElementAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forValueSetComposeComponent() {
        ValueSetComposeComponent compose = new ValueSet()
                .getCompose();
        IAccessor accessor = cache.getAccessor(compose);
        assertThat(accessor, instanceOf(ValueSetComposeComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forBackboneElement_generic() {
        // Use an anonymous subclass of BackboneElement that is not covered by any later case
        BackboneElement be = new BackboneElement() {};
        IAccessor accessor = cache.getAccessor(be);
        assertThat(accessor, instanceOf(BackboneElementAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forElementDefinition() {
        ElementDefinition ed = new ElementDefinition()
                .setPath("Patient.name");
        IAccessor accessor = cache.getAccessor(ed);
        assertThat(accessor, instanceOf(ElementDefinitionAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forElementDefinitionBindingComponent() {
        ElementDefinitionBindingComponent bind = new ElementDefinition.ElementDefinitionBindingComponent()
                .setStrength(ElementDefinitionBindingComponent.BindingStrength.REQUIRED);
        IAccessor accessor = cache.getAccessor(bind);
        assertThat(accessor, instanceOf(ElementDefinitionBindingComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forTypeRefComponent() {
        TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent()
                .setCode("string");
        IAccessor accessor = cache.getAccessor(typeRef);
        assertThat(accessor, instanceOf(ElementTypeRefComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forBackboneType_generic() {
        // Use a concrete subclass of BackboneType that is not captured earlier.
        // TypeRefComponent itself extends BackboneType, but it already matches the
        // specific case above, so we create a simple subclass.
        BackboneType bt = new BackboneType() {};
        IAccessor accessor = cache.getAccessor(bt);
        assertThat(accessor, instanceOf(BackboneTypeAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forExtension() {
        Extension ext = new Extension()
                .setUrl("http://example.org/ext");
        IAccessor accessor = cache.getAccessor(ext);
        assertThat(accessor, instanceOf(ExtensionAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forCanonicalType() {
        CanonicalType ct = new CanonicalType("http://example.org/canonical");
        IAccessor accessor = cache.getAccessor(ct);
        assertThat(accessor, instanceOf(CanonicalTypeAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forUriType() {
        UriType uri = new UriType("http://example.org/uri");
        IAccessor accessor = cache.getAccessor(uri);
        assertThat(accessor, instanceOf(UriTypeAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forPrimitiveType() {
        StringType st = new StringType("hello");
        IAccessor accessor = cache.getAccessor(st);
        assertThat(accessor, instanceOf(PrimitiveTypeAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forDataType() {
        Quantity qty = new Quantity()
                .setValue(5)
                .setUnit("kg");
        IAccessor accessor = cache.getAccessor(qty);
        assertThat(accessor, instanceOf(TypeAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forElement() {
        Element el = new Element()
                .setId("elem-1");
        IAccessor accessor = cache.getAccessor(el);
        assertThat(accessor, instanceOf(ElementAccessorR4B.class));
    }

    @Test
    public void testGetAccessor_forBase_generic() {
        // Base is abstract; use a concrete subclass that is not caught earlier.
        // Element is already matched, so we use a simple subclass of Base.
        Base base = new Base() {
            @Override
            public Base copy() {
                return this;
            }
        };
        IAccessor accessor = cache.getAccessor(base);
        assertThat(accessor, instanceOf(BaseAccessorR4B.class));
    }

    /* -------------------------------------------------------------
     *  Negative / edge‑case tests
     * ------------------------------------------------------------- */

    @Test(expected = UnsupportedTypeException.class)
    public void testGetAccessor_unsupportedTypeThrowsException() {
        cache.getAccessor("I am not a FHIR model object");
    }

    @Test(expected = NullPointerException.class)
    public void testGetAccessor_nullKeyThrowsNullPointerException() {
        cache.getAccessor(null);
    }

    /* -------------------------------------------------------------
     *  Additional behavioural checks
     * ------------------------------------------------------------- */

    @Test
    public void testCacheReturnsSameInstanceForSameKey() {
        CodeSystem cs = new CodeSystem()
                .setUrl("http://example.org/cs")
                .setName("ExampleCS");
        IAccessor first = cache.getAccessor(cs);
        IAccessor second = cache.getAccessor(cs);
        // The cache should return the *same* accessor instance for identical keys
        assertSame(first, second);
    }

    @Test
    public void testCacheHandlesDifferentObjectsSeparately() {
        CodeSystem cs1 = new CodeSystem()
                .setUrl("http://example.org/cs1")
                .setName("CS1");
        CodeSystem cs2 = new CodeSystem()
                .setUrl("http://example.org/cs2")
                .setName("CS2");
        IAccessor a1 = cache.getAccessor(cs1);
        IAccessor a2 = cache.getAccessor(cs2);
        assertNotSame(a1, a2);
        assertThat(a1, instanceOf(CodeSystemAccessorR4B.class));
        assertThat(a2, instanceOf(CodeSystemAccessorR4B.class));
    }
}
