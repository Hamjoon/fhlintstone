package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.*;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4;
import de.fhlintstone.accessors.model.BackboneTypeAccessorR4;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.model.DomainResourceAccessorR4;
import de.fhlintstone.accessors.model.ElementAccessorR4;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4;
import de.fhlintstone.accessors.model.ExtensionAccessorR4;
import de.fhlintstone.accessors.model.MetadataResourceAccessorR4;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4;
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.model.ResourceAccessorR4;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4;
import de.fhlintstone.accessors.model.TypeAccessorR4;
import de.fhlintstone.accessors.model.UriTypeAccessorR4;
import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hl7.fhir.r4.model.*;
import org.junit.Test;

import static org.junit.Assert.*;

public class AccessorCacheR4Test {

    /**
     * Helper to create a fresh cache for each test.
     */
    private AccessorCacheR4 newCache() {
        return new AccessorCacheR4();
    }

    @Test
    public void testGetAccessorForSimpleTypes() {
        AccessorCacheR4 cache = newCache();

        // Property
        Property property = new Property("propName", 0, 1, new StringType("value"));
        IAccessor accessor = cache.getAccessor(property);
        assertTrue(accessor instanceof PropertyAccessorR4);
        PropertyAccessorR4 propAcc = (PropertyAccessorR4) accessor;
        assertEquals("propName", propAcc.getName());
        assertEquals("String", propAcc.getTypeCode());

        // Base (using a plain Base instance)
        Base base = new Base() {};
        IAccessor baseAcc = cache.getAccessor(base);
        assertTrue(baseAcc instanceof BaseAccessorR4);
        assertSame(baseAcc, cache.getAccessor(base)); // cached instance
    }

    @Test
    public void testGetAccessorForAllModelObjects() {
        AccessorCacheR4 cache = newCache();

        // CodeSystem
        CodeSystem cs = new CodeSystem();
        cs.setName("Test CS");
        cs.setUrl("http://example.org/cs");
        cs.setDescription("A test code system");
        IAccessor csAcc = cache.getAccessor(cs);
        assertTrue(csAcc instanceof CodeSystemAccessorR4);
        CodeSystemAccessorR4 csAccessor = (CodeSystemAccessorR4) csAcc;
        assertEquals("Test CS", csAccessor.getName().orElse(null));
        assertEquals("http://example.org/cs", csAccessor.getUrl().orElse(null));
        assertEquals("A test code system", csAccessor.getDescription().orElse(null));

        // StructureDefinition
        StructureDefinition sd = new StructureDefinition();
        sd.setName("Test SD");
        sd.setUrl("http://example.org/sd");
        sd.setDescription("Structure definition description");
        IAccessor sdAcc = cache.getAccessor(sd);
        assertTrue(sdAcc instanceof StructureDefinitionAccessorR4);
        StructureDefinitionAccessorR4 sdAccessor = (StructureDefinitionAccessorR4) sdAcc;
        assertEquals("Test SD", sdAccessor.getName().orElse(null));
        assertEquals("http://example.org/sd", sdAccessor.getUrl().orElse(null));
        assertEquals("Structure definition description", sdAccessor.getDescription().orElse(null));

        // ValueSet
        ValueSet vs = new ValueSet();
        vs.setName("Test VS");
        vs.setUrl("http://example.org/vs");
        IAccessor vsAcc = cache.getAccessor(vs);
        assertTrue(vsAcc instanceof ValueSetAccessorR4);
        ValueSetAccessorR4 vsAccessor = (ValueSetAccessorR4) vsAcc;
        assertEquals("Test VS", vsAccessor.getName().orElse(null));
        assertEquals("http://example.org/vs", vsAccessor.getUrl().orElse(null));

        // MetadataResource (using a CodeSystem which is also a MetadataResource – already covered)
        // DomainResource
        DomainResource dr = new DomainResource();
        IAccessor drAcc = cache.getAccessor(dr);
        assertTrue(drAcc instanceof DomainResourceAccessorR4);

        // Resource (Patient)
        Patient patient = new Patient();
        patient.setId("patient-1");
        IAccessor patientAcc = cache.getAccessor(patient);
        assertTrue(patientAcc instanceof ResourceAccessorR4);
        ResourceAccessorR4 patientAccessor = (ResourceAccessorR4) patientAcc;
        assertEquals("patient-1", patientAccessor.getId().orElse(null));

        // ConceptDefinitionComponent
        CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent();
        concept.setCode("code1");
        concept.setDisplay("display1");
        IAccessor conceptAcc = cache.getAccessor(concept);
        assertTrue(conceptAcc instanceof ConceptDefinitionComponentAccessorR4);
        ConceptDefinitionComponentAccessorR4 conceptAccessor = (ConceptDefinitionComponentAccessorR4) conceptAcc;
        assertEquals("code1", conceptAccessor.getCode().orElse(null));
        assertEquals("display1", conceptAccessor.getDisplay().orElse(null));

        // ConceptPropertyComponent
        CodeSystem.ConceptPropertyComponent propComp = new CodeSystem.ConceptPropertyComponent();
        propComp.setCode("propCode");
        propComp.setValue(new StringType("propValue"));
        IAccessor propCompAcc = cache.getAccessor(propComp);
        assertTrue(propCompAcc instanceof ConceptPropertyComponentAccessorR4);
        ConceptPropertyComponentAccessorR4 propCompAccessor = (ConceptPropertyComponentAccessorR4) propCompAcc;
        assertEquals("propCode", propCompAccessor.getCode().orElse(null));
        assertTrue(propCompAccessor.getValue().isPresent());

        // ConceptReferenceComponent
        ValueSet.ConceptReferenceComponent cref = new ValueSet.ConceptReferenceComponent();
        cref.setCode("cRef");
        cref.setDisplay("cDisplay");
        IAccessor crefAcc = cache.getAccessor(cref);
        assertTrue(crefAcc instanceof ConceptReferenceComponentAccessorR4);
        ConceptReferenceComponentAccessorR4 crefAccessor = (ConceptReferenceComponentAccessorR4) crefAcc;
        assertEquals("cRef", crefAccessor.getCode().orElse(null));
        assertEquals("cDisplay", crefAccessor.getDisplay().orElse(null));

        // ConceptSetComponent
        ValueSet.ConceptSetComponent cset = new ValueSet.ConceptSetComponent();
        cset.setSystem("http://example.org/system");
        IAccessor csetAcc = cache.getAccessor(cset);
        assertTrue(csetAcc instanceof ConceptSetComponentAccessorR4);
        ConceptSetComponentAccessorR4 csetAccessor = (ConceptSetComponentAccessorR4) csetAcc;
        assertEquals("http://example.org/system", csetAccessor.getSystem().orElse(null));

        // ConceptSetFilterComponent
        ValueSet.ConceptSetFilterComponent filter = new ValueSet.ConceptSetFilterComponent();
        filter.setProperty("prop");
        filter.setOp(ValueSet.ConceptSetFilterComponent.FilterOperator.EQUAL);
        filter.setValue("val");
        IAccessor filterAcc = cache.getAccessor(filter);
        assertTrue(filterAcc instanceof ConceptSetFilterComponentAccessorR4);
        ConceptSetFilterComponentAccessorR4 filterAccessor = (ConceptSetFilterComponentAccessorR4) filterAcc;
        assertEquals("prop", filterAccessor.getProperty().orElse(null));
        assertEquals(FilterOperator.EQUAL, filterAccessor.getOp().orElse(null));
        assertEquals("val", filterAccessor.getValue().orElse(null));

        // StructureDefinitionDifferentialComponent
        StructureDefinition.StructureDefinitionDifferentialComponent diff = new StructureDefinition.StructureDefinitionDifferentialComponent();
        IAccessor diffAcc = cache.getAccessor(diff);
        assertTrue(diffAcc instanceof StructureDefinitionDifferentialComponentAccessorR4);

        // StructureDefinitionSnapshotComponent
        StructureDefinition.StructureDefinitionSnapshotComponent snap = new StructureDefinition.StructureDefinitionSnapshotComponent();
        IAccessor snapAcc = cache.getAccessor(snap);
        assertTrue(snapAcc instanceof StructureDefinitionSnapshotComponentAccessorR4);

        // ValueSetComposeComponent
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        IAccessor composeAcc = cache.getAccessor(compose);
        assertTrue(composeAcc instanceof ValueSetComposeComponentAccessorR4);

        // BackboneElement (using a simple subclass, e.g., BackboneElement itself)
        BackboneElement be = new BackboneElement();
        IAccessor beAcc = cache.getAccessor(be);
        assertTrue(beAcc instanceof BackboneElementAccessorR4);

        // ElementDefinition
        ElementDefinition ed = new ElementDefinition();
        ed.setId("edId");
        IAccessor edAcc = cache.getAccessor(ed);
        assertTrue(edAcc instanceof ElementDefinitionAccessorR4);
        ElementDefinitionAccessorR4 edAccessor = (ElementDefinitionAccessorR4) edAcc;
        assertEquals("edId", edAccessor.getId().orElse(null));

        // ElementDefinitionBindingComponent
        ElementDefinition.ElementDefinitionBindingComponent bindComp = new ElementDefinition.ElementDefinitionBindingComponent();
        bindComp.setStrength(ElementDefinition.BindingStrength.REQUIRED);
        IAccessor bindAcc = cache.getAccessor(bindComp);
        assertTrue(bindAcc instanceof ElementDefinitionBindingComponentAccessorR4);
        ElementDefinitionBindingComponentAccessorR4 bindAccessor = (ElementDefinitionBindingComponentAccessorR4) bindAcc;
        assertEquals(BindingStrength.REQUIRED, bindAccessor.getStrength().orElse(null));

        // TypeRefComponent
        ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        typeRef.setCode("Reference");
        IAccessor typeRefAcc = cache.getAccessor(typeRef);
        assertTrue(typeRefAcc instanceof ElementTypeRefComponentAccessorR4);
        ElementTypeRefComponentAccessorR4 typeRefAccessor = (ElementTypeRefComponentAccessorR4) typeRefAcc;
        assertEquals("Reference", typeRefAccessor.getCode().orElse(null));

        // BackboneType
        BackboneType bt = new BackboneType();
        IAccessor btAcc = cache.getAccessor(bt);
        assertTrue(btAcc instanceof BackboneTypeAccessorR4);

        // Extension
        Extension ext = new Extension("http://example.org/ext", new StringType("extValue"));
        IAccessor extAcc = cache.getAccessor(ext);
        assertTrue(extAcc instanceof ExtensionAccessorR4);

        // CanonicalType
        CanonicalType ct = new CanonicalType("http://example.org/canonical|1");
        IAccessor ctAcc = cache.getAccessor(ct);
        assertTrue(ctAcc instanceof CanonicalTypeAccessorR4);
        CanonicalTypeAccessorR4 ctAccessor = (CanonicalTypeAccessorR4) ctAcc;
        assertEquals("http://example.org/canonical|1", ctAccessor.getValue().orElse(null));

        // UriType
        UriType uri = new UriType("http://example.org/uri");
        IAccessor uriAcc = cache.getAccessor(uri);
        assertTrue(uriAcc instanceof UriTypeAccessorR4);
        UriTypeAccessorR4 uriAccessor = (UriTypeAccessorR4) uriAcc;
        assertEquals("http://example.org/uri", uriAccessor.getValue().orElse(null));

        // PrimitiveType (StringType)
        StringType stringPrim = new StringType("primitiveString");
        IAccessor primAcc = cache.getAccessor(stringPrim);
        assertTrue(primAcc instanceof PrimitiveTypeAccessorR4);
        PrimitiveTypeAccessorR4 primAccessor = (PrimitiveTypeAccessorR4) primAcc;
        assertTrue(primAccessor.isType(PrimitiveDatatype.STRING));

        // Generic Type (Quantity)
        Quantity qty = new Quantity();
        qty.setValue(12.5);
        IAccessor qtyAcc = cache.getAccessor(qty);
        assertTrue(qtyAcc instanceof TypeAccessorR4);
    }

    @Test
    public void testGetAccessorWithExplicitClass() {
        AccessorCacheR4 cache = newCache();

        // Property – request with exact class
        Property prop = new Property("myProp", 0, 1, new BooleanType(true));
        PropertyAccessorR4 pa = cache.getAccessor(prop, PropertyAccessorR4.class);
        assertNotNull(pa);
        assertEquals("myProp", pa.getName());

        // Same property – request with a super‑type interface (IAccessor)
        IAccessor ia = cache.getAccessor(prop, IAccessor.class);
        assertNotNull(ia);
        assertTrue(ia instanceof PropertyAccessorR4);

        // Request wrong type – should return null (the cache returns an accessor but cannot be cast)
        StructureDefinition sd = new StructureDefinition();
        PropertyAccessorR4 wrong = cache.getAccessor(sd, PropertyAccessorR4.class);
        assertNull(wrong);
    }

    @Test
    public void testCacheReturnsSameInstanceForSameKey() {
        AccessorCacheR4 cache = newCache();

        Property p = new Property("dup", 0, 1, new StringType("v"));
        IAccessor first = cache.getAccessor(p);
        IAccessor second = cache.getAccessor(p);
        assertSame(first, second);
    }

    @Test(expected = UnsupportedTypeException.class)
    public void testUnsupportedObjectThrows() {
        AccessorCacheR4 cache = newCache();
        // An object that is not part of the supported switch (e.g., plain java.util.Date)
        cache.getAccessor(new java.util.Date());
    }
}
