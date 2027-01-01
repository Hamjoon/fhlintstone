package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.*;
import de.fhlintstone.accessors.model.BackboneElement;
import de.fhlintstone.accessors.model.CanonicalResource;
import de.fhlintstone.accessors.model.CodeSystem;
import de.fhlintstone.accessors.model.ConceptDefinitionComponent;
import de.fhlintstone.accessors.model.ConceptPropertyComponent;
import de.fhlintstone.accessors.model.ConceptReferenceComponent;
import de.fhlintstone.accessors.model.ConceptSetComponent;
import de.fhlintstone.accessors.model.ConceptSetFilterComponent;
import de.fhlintstone.accessors.model.DomainResource;
import de.fhlintstone.accessors.model.Element;
import de.fhlintstone.accessors.model.ElementDefinition;
import de.fhlintstone.accessors.model.ElementDefinition.ElementDefinitionBindingComponent;
import de.fhlintstone.accessors.model.ElementDefinition.TypeRefComponent;
import de.fhlintstone.accessors.model.Extension;
import de.fhlintstone.accessors.model.MetadataResource;
import de.fhlintstone.accessors.model.PrimitiveType;
import de.fhlintstone.accessors.model.Property;
import de.fhlintstone.accessors.model.Resource;
import de.fhlintstone.accessors.model.StructureDefinition;
import de.fhlintstone.accessors.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import de.fhlintstone.accessors.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import de.fhlintstone.accessors.model.UriType;
import de.fhlintstone.accessors.model.ValueSet;
import de.fhlintstone.accessors.model.ValueSet.ConceptReferenceComponent;
import de.fhlintstone.accessors.model.ValueSet.ConceptSetComponent;
import de.fhlintstone.accessors.model.ValueSet.ConceptSetFilterComponent;
import de.fhlintstone.accessors.model.ValueSet.ValueSetComposeComponent;
import com.google.common.cache.CacheLoader;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AccessorCacheR5Test {

    private AccessorCacheR5 cache;

    @Before
    public void setUp() {
        cache = new AccessorCacheR5();
    }

    /** -----------------------------------------------------------------------
     *  List of public methods of AccessorCacheR5 (including inherited ones)
     *  -----------------------------------------------------------------------
     *  1. AccessorCacheR5()                              – constructor
     *  2. IAccessor getAccessor(Object modelObject)       – inherited from AccessorCache
     *  3. <T extends IAccessor> T getAccessor(Object modelObject,
     *                                          Class<T> accessorType) – inherited
     *  4. protected CacheLoader<Object, IAccessor> provideCacheLoader()
     *     – overridden (protected)
     *  -----------------------------------------------------------------------
     */

    /** --------------------------------------------------------------
     *  Basic functionality tests for getAccessor(Object)
     *  -------------------------------------------------------------- */

    @Test
    public void testGetAccessor_ForProperty() {
        Property prop = new Property("testProp", 0, 1, null);
        IAccessor accessor = cache.getAccessor(prop);
        assertThat(accessor, instanceOf(PropertyAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForCodeSystem() {
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/cs");
        cs.setName("TestCS");
        IAccessor accessor = cache.getAccessor(cs);
        assertThat(accessor, instanceOf(CodeSystemAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForStructureDefinition() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/sd");
        sd.setName("TestSD");
        IAccessor accessor = cache.getAccessor(sd);
        assertThat(accessor, instanceOf(StructureDefinitionAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForValueSet() {
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/vs");
        vs.setName("TestVS");
        IAccessor accessor = cache.getAccessor(vs);
        assertThat(accessor, instanceOf(ValueSetAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForMetadataResource() {
        MetadataResource mr = new MetadataResource();
        mr.setUrl("http://example.org/mr");
        IAccessor accessor = cache.getAccessor(mr);
        assertThat(accessor, instanceOf(MetadataResourceAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForDomainResource() {
        DomainResource dr = new DomainResource();
        dr.setId("dr1");
        IAccessor accessor = cache.getAccessor(dr);
        assertThat(accessor, instanceOf(DomainResourceAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForResource() {
        Resource r = new Resource() {};
        IAccessor accessor = cache.getAccessor(r);
        assertThat(accessor, instanceOf(ResourceAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForBackboneElement() {
        BackboneElement be = new BackboneElement();
        IAccessor accessor = cache.getAccessor(be);
        assertThat(accessor, instanceOf(BackboneElementAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForElementDefinition() {
        ElementDefinition ed = new ElementDefinition();
        IAccessor accessor = cache.getAccessor(ed);
        assertThat(accessor, instanceOf(ElementDefinitionAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForElementDefinitionBindingComponent() {
        ElementDefinitionBindingComponent bind = new ElementDefinitionBindingComponent();
        IAccessor accessor = cache.getAccessor(bind);
        assertThat(accessor, instanceOf(ElementDefinitionBindingComponentAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForTypeRefComponent() {
        TypeRefComponent trc = new TypeRefComponent();
        IAccessor accessor = cache.getAccessor(trc);
        assertThat(accessor, instanceOf(ElementTypeRefComponentAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForBackboneType() {
        BackboneType bt = new BackboneType();
        IAccessor accessor = cache.getAccessor(bt);
        assertThat(accessor, instanceOf(BackboneTypeAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForExtension() {
        Extension ext = new Extension();
        IAccessor accessor = cache.getAccessor(ext);
        assertThat(accessor, instanceOf(ExtensionAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForCanonicalType() {
        CanonicalType ct = new CanonicalType("http://example.org/ct");
        IAccessor accessor = cache.getAccessor(ct);
        assertThat(accessor, instanceOf(CanonicalTypeAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForUriType() {
        UriType uri = new UriType("http://example.org/uri");
        IAccessor accessor = cache.getAccessor(uri);
        assertThat(accessor, instanceOf(UriTypeAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForPrimitiveType() {
        PrimitiveType<String> pt = new PrimitiveType<>("primitive");
        IAccessor accessor = cache.getAccessor(pt);
        assertThat(accessor, instanceOf(PrimitiveTypeAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForDataType() {
        // Using a generic DataType implementation – StringType is a subclass of PrimitiveType
        PrimitiveType<String> dt = new PrimitiveType<>("string");
        IAccessor accessor = cache.getAccessor(dt);
        assertThat(accessor, instanceOf(TypeAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForConceptDefinitionComponent() {
        ConceptDefinitionComponent comp = new ConceptDefinitionComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptDefinitionComponentAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForConceptPropertyComponent() {
        ConceptPropertyComponent comp = new ConceptPropertyComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptPropertyComponentAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForConceptReferenceComponent() {
        ConceptReferenceComponent comp = new ConceptReferenceComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptReferenceComponentAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForConceptSetComponent() {
        ConceptSetComponent comp = new ConceptSetComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptSetComponentAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForConceptSetFilterComponent() {
        ConceptSetFilterComponent comp = new ConceptSetFilterComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptSetFilterComponentAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForStructureDefinitionDifferentialComponent() {
        StructureDefinitionDifferentialComponent comp = new StructureDefinitionDifferentialComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(StructureDefinitionDifferentialComponentAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForStructureDefinitionSnapshotComponent() {
        StructureDefinitionSnapshotComponent comp = new StructureDefinitionSnapshotComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(StructureDefinitionSnapshotComponentAccessorR5.class));
    }

    @Test
    public void testGetAccessor_ForValueSetComposeComponent() {
        ValueSetComposeComponent comp = new ValueSetComposeComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ValueSetComposeComponentAccessorR5.class));
    }

    /** --------------------------------------------------------------
     *  Cache behaviour – same instance should be returned for the same key
     *  -------------------------------------------------------------- */
    @Test
    public void testCacheReturnsSameInstance() {
        Property prop = new Property("cachedProp", 0, 1, null);
        IAccessor first = cache.getAccessor(prop);
        IAccessor second = cache.getAccessor(prop);
        assertSame("Accessor instances for the same model object must be identical (cached)", first, second);
    }

    /** --------------------------------------------------------------
     *  getAccessor(Object, Class<T>) – type‑safe overload
     *  -------------------------------------------------------------- */
    @Test
    public void testGetAccessor_WithClassParameter() {
        Property prop = new Property("typedProp", 0, 1, null);
        PropertyAccessorR5 accessor = cache.getAccessor(prop, PropertyAccessorR5.class);
        assertNotNull(accessor);
        assertThat(accessor, instanceOf(PropertyAccessorR5.class));
    }

    /** --------------------------------------------------------------
     *  Edge cases / exception handling
     *  -------------------------------------------------------------- */

    @Test(expected = UnsupportedTypeException.class)
    public void testGetAccessor_UnsupportedObjectThrows() {
        Object unsupported = new Object();
        cache.getAccessor(unsupported);
    }

    @Test(expected = UnsupportedTypeException.class)
    public void testGetAccessor_NullKeyThrows() {
        cache.getAccessor(null);
    }

    @Test
    public void testProvideCacheLoader_IsCorrectlyConfigured() throws Exception {
        // The protected method can be accessed via reflection
        java.lang.reflect.Method m = AccessorCacheR5.class.getDeclaredMethod("provideCacheLoader");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        CacheLoader<Object, IAccessor> loader = (CacheLoader<Object, IAccessor>) m.invoke(cache);
        // Verify that the loader returns a PropertyAccessorR5 for a Property instance
        Property prop = new Property("reflectProp", 0, 1, null);
        IAccessor accessor = loader.load(prop);
        assertThat(accessor, instanceOf(PropertyAccessorR5.class));
    }

    /** --------------------------------------------------------------
     *  Verify that an accessor returned via the generic overload matches
     *  the class supplied.
     *  -------------------------------------------------------------- */
    @Test
    public void testGetAccessor_WithClassParameter_MismatchedClass() {
        Property prop = new Property("mismatchProp", 0, 1, null);
        // Requesting a wrong accessor type should result in a ClassCastException
        try {
            cache.getAccessor(prop, CodeSystemAccessorR5.class);
            fail("Expected ClassCastException when requesting wrong accessor type");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
