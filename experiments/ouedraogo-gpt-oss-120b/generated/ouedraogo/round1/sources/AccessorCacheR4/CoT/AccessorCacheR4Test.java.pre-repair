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
import org.hl7.fhir.r4.model.*;
import org.junit.Test;

import static org.junit.Assert.*;

public class AccessorCacheR4Test {

    /** Helper to create a fresh cache for each test. */
    private AccessorCacheR4 newCache() {
        return new AccessorCacheR4();
    }

    /* --------------------------------------------------------------------- *
     *  Public methods of AccessorCacheR4 (extracted)
     * --------------------------------------------------------------------- *
     *
     * 1) public AccessorCacheR4()
     *
     * The class inherits the following public methods from AccessorCache:
     *
     * 2) public IAccessor getAccessor(Object modelObject)
     * 3) public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType)
     *
     * --------------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        AccessorCacheR4 cache = new AccessorCacheR4();
        assertNotNull(cache);
    }

    /* ----------------------- Basic functional tests ---------------------- */

    @Test
    public void testGetAccessorForProperty() {
        AccessorCacheR4 cache = newCache();
        Property prop = new Property("name", "type", "definition", 0, 1);
        IAccessor accessor = cache.getAccessor(prop);
        assertTrue(accessor instanceof PropertyAccessorR4);
    }

    @Test
    public void testGetAccessorForCodeSystem() {
        AccessorCacheR4 cache = newCache();
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/codesystem");
        IAccessor accessor = cache.getAccessor(cs);
        assertTrue(accessor instanceof CodeSystemAccessorR4);
    }

    @Test
    public void testGetAccessorForStructureDefinition() {
        AccessorCacheR4 cache = newCache();
        StructureDefinition sd = new StructureDefinition();
        IAccessor accessor = cache.getAccessor(sd);
        assertTrue(accessor instanceof StructureDefinitionAccessorR4);
    }

    @Test
    public void testGetAccessorForValueSet() {
        AccessorCacheR4 cache = newCache();
        ValueSet vs = new ValueSet();
        IAccessor accessor = cache.getAccessor(vs);
        assertTrue(accessor instanceof ValueSetAccessorR4);
    }

    @Test
    public void testGetAccessorForDomainResource() {
        AccessorCacheR4 cache = newCache();
        // DomainResource is abstract – use an anonymous subclass.
        DomainResource dr = new DomainResource() {};
        IAccessor accessor = cache.getAccessor(dr);
        assertTrue(accessor instanceof DomainResourceAccessorR4);
    }

    @Test
    public void testGetAccessorForResource() {
        AccessorCacheR4 cache = newCache();
        // Resource is abstract – use an anonymous subclass.
        Resource res = new Resource() {};
        IAccessor accessor = cache.getAccessor(res);
        assertTrue(accessor instanceof ResourceAccessorR4);
    }

    @Test
    public void testGetAccessorForConceptDefinitionComponent() {
        AccessorCacheR4 cache = newCache();
        ConceptDefinitionComponent comp = new CodeSystem.ConceptDefinitionComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertTrue(accessor instanceof ConceptDefinitionComponentAccessorR4);
    }

    @Test
    public void testGetAccessorForConceptPropertyComponent() {
        AccessorCacheR4 cache = newCache();
        ConceptPropertyComponent comp = new CodeSystem.ConceptPropertyComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertTrue(accessor instanceof ConceptPropertyComponentAccessorR4);
    }

    @Test
    public void testGetAccessorForConceptReferenceComponent() {
        AccessorCacheR4 cache = newCache();
        ConceptReferenceComponent comp = new ValueSet.ConceptReferenceComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertTrue(accessor instanceof ConceptReferenceComponentAccessorR4);
    }

    @Test
    public void testGetAccessorForConceptSetComponent() {
        AccessorCacheR4 cache = newCache();
        ConceptSetComponent comp = new ValueSet.ConceptSetComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertTrue(accessor instanceof ConceptSetComponentAccessorR4);
    }

    @Test
    public void testGetAccessorForConceptSetFilterComponent() {
        AccessorCacheR4 cache = newCache();
        ConceptSetFilterComponent comp = new ValueSet.ConceptSetFilterComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertTrue(accessor instanceof ConceptSetFilterComponentAccessorR4);
    }

    @Test
    public void testGetAccessorForStructureDefinitionDifferentialComponent() {
        AccessorCacheR4 cache = newCache();
        StructureDefinitionDifferentialComponent comp = new StructureDefinition.StructureDefinitionDifferentialComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertTrue(accessor instanceof StructureDefinitionDifferentialComponentAccessorR4);
    }

    @Test
    public void testGetAccessorForStructureDefinitionSnapshotComponent() {
        AccessorCacheR4 cache = newCache();
        StructureDefinitionSnapshotComponent comp = new StructureDefinition.StructureDefinitionSnapshotComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertTrue(accessor instanceof StructureDefinitionSnapshotComponentAccessorR4);
    }

    @Test
    public void testGetAccessorForValueSetComposeComponent() {
        AccessorCacheR4 cache = newCache();
        ValueSetComposeComponent comp = new ValueSet.ValueSetComposeComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertTrue(accessor instanceof ValueSetComposeComponentAccessorR4);
    }

    @Test
    public void testGetAccessorForBackboneElement() {
        AccessorCacheR4 cache = newCache();
        BackboneElement be = new BackboneElement() {};
        IAccessor accessor = cache.getAccessor(be);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
    }

    @Test
    public void testGetAccessorForElementDefinition() {
        AccessorCacheR4 cache = newCache();
        ElementDefinition ed = new ElementDefinition();
        IAccessor accessor = cache.getAccessor(ed);
        assertTrue(accessor instanceof ElementDefinitionAccessorR4);
    }

    @Test
    public void testGetAccessorForElementDefinitionBindingComponent() {
        AccessorCacheR4 cache = newCache();
        ElementDefinitionBindingComponent bind = new ElementDefinitionBindingComponent();
        IAccessor accessor = cache.getAccessor(bind);
        assertTrue(accessor instanceof ElementDefinitionBindingComponentAccessorR4);
    }

    @Test
    public void testGetAccessorForElementTypeRefComponent() {
        AccessorCacheR4 cache = newCache();
        TypeRefComponent trc = new TypeRefComponent();
        IAccessor accessor = cache.getAccessor(trc);
        assertTrue(accessor instanceof ElementTypeRefComponentAccessorR4);
    }

    @Test
    public void testGetAccessorForBackboneType() {
        AccessorCacheR4 cache = newCache();
        BackboneType bt = new BackboneType() {};
        IAccessor accessor = cache.getAccessor(bt);
        assertTrue(accessor instanceof BackboneTypeAccessorR4);
    }

    @Test
    public void testGetAccessorForExtension() {
        AccessorCacheR4 cache = newCache();
        Extension ext = new Extension();
        IAccessor accessor = cache.getAccessor(ext);
        assertTrue(accessor instanceof ExtensionAccessorR4);
    }

    @Test
    public void testGetAccessorForCanonicalType() {
        AccessorCacheR4 cache = newCache();
        CanonicalType ct = new CanonicalType("http://example.org/canonical");
        IAccessor accessor = cache.getAccessor(ct);
        assertTrue(accessor instanceof CanonicalTypeAccessorR4);
    }

    @Test
    public void testGetAccessorForUriType() {
        AccessorCacheR4 cache = newCache();
        UriType uri = new UriType("http://example.org/uri");
        IAccessor accessor = cache.getAccessor(uri);
        assertTrue(accessor instanceof UriTypeAccessorR4);
    }

    @Test
    public void testGetAccessorForPrimitiveType() {
        AccessorCacheR4 cache = newCache();
        StringType primitive = new StringType("test");
        IAccessor accessor = cache.getAccessor(primitive);
        assertTrue(accessor instanceof PrimitiveTypeAccessorR4);
    }

    @Test
    public void testGetAccessorForType() {
        AccessorCacheR4 cache = newCache();
        CodeType code = new CodeType("code");
        IAccessor accessor = cache.getAccessor(code);
        assertTrue(accessor instanceof TypeAccessorR4);
    }

    @Test
    public void testGetAccessorForElement() {
        AccessorCacheR4 cache = newCache();
        Element el = new Element() {};
        IAccessor accessor = cache.getAccessor(el);
        assertTrue(accessor instanceof ElementAccessorR4);
    }

    @Test
    public void testGetAccessorForBase() {
        AccessorCacheR4 cache = newCache();
        Base base = new Base() {};
        IAccessor accessor = cache.getAccessor(base);
        assertTrue(accessor instanceof BaseAccessorR4);
    }

    /* ---------------------- Typed getAccessor(Object,Class) ---------------------- */

    @Test
    public void testGetTypedAccessor() {
        AccessorCacheR4 cache = newCache();
        Property prop = new Property("name", "type", "definition", 0, 1);
        PropertyAccessorR4 accessor = cache.getAccessor(prop, PropertyAccessorR4.class);
        assertNotNull(accessor);
        assertEquals("name", accessor.getName());
    }

    /* --------------------------- Edge / Exception tests --------------------------- */

    @Test(expected = UnsupportedTypeException.class)
    public void testGetAccessorUnsupportedType() {
        AccessorCacheR4 cache = newCache();
        cache.getAccessor("I am just a String");
    }

    @Test(expected = UnsupportedTypeException.class)
    public void testGetAccessorNullKey() {
        AccessorCacheR4 cache = newCache();
        cache.getAccessor(null);
    }

    @Test
    public void testCachingReturnsSameInstance() {
        AccessorCacheR4 cache = newCache();
        Property prop = new Property("name", "type", "definition", 0, 1);
        IAccessor first = cache.getAccessor(prop);
        IAccessor second = cache.getAccessor(prop);
        // Guava cache returns the same instance for the same key.
        assertSame(first, second);
    }

    /* --------------------------- Additional sanity checks --------------------------- */

    @Test
    public void testAccessorToStringDoesNotThrow() {
        AccessorCacheR4 cache = newCache();
        Property prop = new Property("name", "type", "definition", 0, 1);
        PropertyAccessorR4 accessor = cache.getAccessor(prop, PropertyAccessorR4.class);
        // The toString implementation should never be null.
        assertNotNull(accessor.toString());
    }
}
