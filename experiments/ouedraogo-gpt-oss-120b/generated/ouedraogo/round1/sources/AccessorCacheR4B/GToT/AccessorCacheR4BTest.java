package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.*;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.BackboneTypeAccessorR4B;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.CanonicalResourceAccessorR4B;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.model.DomainResourceAccessorR4B;
import de.fhlintstone.accessors.model.ElementAccessorR4B;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import de.fhlintstone.accessors.model.ExtensionAccessorR4B;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B;
import de.fhlintstone.accessors.model.TypeAccessorR4B;
import de.fhlintstone.accessors.model.UriTypeAccessorR4B;
import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B;

import org.hl7.fhir.r4b.model.*;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4b.model.ValueSet.ValueSetComposeComponent;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionSnapshotComponent;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AccessorCacheR4BTest {

    /* --------------------------------------------------------------------- *
     *  Helper – creates a fresh cache for every test.
     * --------------------------------------------------------------------- */
    private AccessorCacheR4B newCache() {
        return new AccessorCacheR4B();
    }

    /* --------------------------------------------------------------------- *
     *  1. Constructor test
     * --------------------------------------------------------------------- */
    @Test
    public void testConstructorCreatesInstance() {
        AccessorCacheR4B cache = new AccessorCacheR4B();
        assertNotNull(cache);
    }

    /* --------------------------------------------------------------------- *
     *  2. Positive paths – each supported model type returns the correct accessor.
     * --------------------------------------------------------------------- */
    @Test
    public void testGetAccessorForProperty() {
        Property prop = new Property("test", "string", "definition", 0, 1);
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(prop);
        assertThat(accessor, instanceOf(PropertyAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForCodeSystem() {
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/cs");
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(cs);
        assertThat(accessor, instanceOf(CodeSystemAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForStructureDefinition() {
        StructureDefinition sd = new StructureDefinition();
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(sd);
        assertThat(accessor, instanceOf(StructureDefinitionAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForValueSet() {
        ValueSet vs = new ValueSet();
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(vs);
        assertThat(accessor, instanceOf(ValueSetAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForCanonicalResource() {
        // A CanonicalResource that is *not* a CodeSystem/StructureDefinition/ValueSet
        CanonicalResource cr = new CanonicalResource() {};
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(cr);
        assertThat(accessor, instanceOf(CanonicalResourceAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForDomainResource() {
        // Patient is a concrete DomainResource subclass
        Patient patient = new Patient();
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(patient);
        assertThat(accessor, instanceOf(DomainResourceAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForResource() {
        // Observation is a Resource but NOT a DomainResource
        Observation obs = new Observation();
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(obs);
        assertThat(accessor, instanceOf(ResourceAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForConceptDefinitionComponent() {
        ConceptDefinitionComponent comp = new ConceptDefinitionComponent();
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptDefinitionComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForConceptPropertyComponent() {
        ConceptPropertyComponent prop = new ConceptPropertyComponent();
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(prop);
        assertThat(accessor, instanceOf(ConceptPropertyComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForConceptReferenceComponent() {
        ConceptReferenceComponent comp = new ConceptReferenceComponent();
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptReferenceComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForConceptSetComponent() {
        ConceptSetComponent comp = new ConceptSetComponent();
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptSetComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForConceptSetFilterComponent() {
        ConceptSetFilterComponent comp = new ConceptSetFilterComponent();
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptSetFilterComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForStructureDefinitionDifferentialComponent() {
        StructureDefinitionDifferentialComponent comp = new StructureDefinitionDifferentialComponent();
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(StructureDefinitionDifferentialComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForStructureDefinitionSnapshotComponent() {
        StructureDefinitionSnapshotComponent comp = new StructureDefinitionSnapshotComponent();
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(StructureDefinitionSnapshotComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForValueSetComposeComponent() {
        ValueSetComposeComponent comp = new ValueSetComposeComponent();
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ValueSetComposeComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForBackboneElement() {
        // Use an anonymous subclass because BackboneElement is abstract.
        BackboneElement be = new BackboneElement() {};
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(be);
        assertThat(accessor, instanceOf(BackboneElementAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForElementDefinition() {
        ElementDefinition ed = new ElementDefinition();
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(ed);
        assertThat(accessor, instanceOf(ElementDefinitionAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForElementDefinitionBindingComponent() {
        ElementDefinitionBindingComponent bind = new ElementDefinitionBindingComponent();
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(bind);
        assertThat(accessor, instanceOf(ElementDefinitionBindingComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForTypeRefComponent() {
        TypeRefComponent trc = new TypeRefComponent();
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(trc);
        assertThat(accessor, instanceOf(ElementTypeRefComponentAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForBackboneType() {
        BackboneType bt = new BackboneType() {};
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(bt);
        assertThat(accessor, instanceOf(BackboneTypeAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForExtension() {
        Extension ext = new Extension();
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(ext);
        assertThat(accessor, instanceOf(ExtensionAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForCanonicalType() {
        CanonicalType ct = new CanonicalType("http://example.org/canonical");
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(ct);
        assertThat(accessor, instanceOf(CanonicalTypeAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForUriType() {
        UriType uri = new UriType("http://example.org/uri");
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(uri);
        assertThat(accessor, instanceOf(UriTypeAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForPrimitiveType() {
        StringType prim = new StringType("hello");
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(prim);
        assertThat(accessor, instanceOf(PrimitiveTypeAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForDataType() {
        // PrimitiveType is also a DataType – we reuse the StringType instance.
        StringType data = new StringType("data");
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(data);
        assertThat(accessor, instanceOf(TypeAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForElement() {
        Element el = new Element() {};
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(el);
        assertThat(accessor, instanceOf(ElementAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForBase() {
        Base base = new Base() {};
        AccessorCacheR4B cache = newCache();

        IAccessor accessor = cache.getAccessor(base);
        assertThat(accessor, instanceOf(BaseAccessorR4B.class));
    }

    /* --------------------------------------------------------------------- *
     *  3. Edge‑case / exception tests
     * --------------------------------------------------------------------- */
    @Test(expected = UnsupportedTypeException.class)
    public void testGetAccessorWithNullThrows() {
        AccessorCacheR4B cache = newCache();
        cache.getAccessor(null);
    }

    @Test(expected = UnsupportedTypeException.class)
    public void testGetAccessorWithUnsupportedTypeThrows() {
        AccessorCacheR4B cache = newCache();
        cache.getAccessor(Integer.valueOf(42));
    }

    @Test
    public void testGenericGetAccessorWithWrongClassFails() {
        AccessorCacheR4B cache = newCache();
        CodeSystem cs = new CodeSystem();

        // The cache will create a CodeSystemAccessorR4B, but we ask for PropertyAccessorR4B.
        try {
            cache.getAccessor(cs, PropertyAccessorR4B.class);
            fail("Expected ClassCastException because the returned accessor is not a PropertyAccessorR4B");
        } catch (ClassCastException e) {
            // expected – the generic cast performed inside the test method fails.
        }
    }

    /* --------------------------------------------------------------------- *
     *  4. Overloaded method – type‑safe retrieval
     * --------------------------------------------------------------------- */
    @Test
    public void testGetAccessorWithExplicitClass() {
        CodeSystem cs = new CodeSystem();
        AccessorCacheR4B cache = newCache();

        CodeSystemAccessorR4B accessor = cache.getAccessor(cs, CodeSystemAccessorR4B.class);
        assertNotNull(accessor);
        assertThat(accessor, instanceOf(CodeSystemAccessorR4B.class));
    }
}
