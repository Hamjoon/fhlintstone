package de.fhlintstone.accessors;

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

import com.google.common.cache.CacheLoader;
import com.google.common.util.concurrent.UncheckedExecutionException;

import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.BackboneType;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4.model.DomainResource;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.MetadataResource;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.hl7.fhir.r4.model.Type;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent;
import org.hl7.fhir.r4.model.StringType;

import de.fhlintstone.accessors.UnsupportedTypeException;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;

/**
 * JUnit‑4 test suite for {@link AccessorCacheR4}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction of the cache.</li>
 *   <li>Successful creation of each concrete {@link IAccessor} type via {@code getAccessor(Object)}.</li>
 *   <li>The generic {@code getAccessor(Object, Class<T>)} overload.</li>
 *   <li>Caching behaviour (same key → same accessor instance).</li>
 *   <li>Edge‑case handling – null key and unsupported types.</li>
 * </ul>
 */
public class AccessorCacheR4Test {

    /** Helper to create a fresh cache for each test. */
    private AccessorCacheR4 newCache() {
        return new AccessorCacheR4();
    }

    /* --------------------------------------------------------------------- *
     *  Basic constructor test
     * --------------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        AccessorCacheR4 cache = new AccessorCacheR4();
        assertNotNull("Cache instance should not be null", cache);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for the public getAccessor(Object) method – one per concrete type
     * --------------------------------------------------------------------- */

    @Test
    public void testGetAccessorForProperty() {
        Property property = new Property("testProp", "string", "a test property", 0, 1, Collections.emptyList());
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(property);
        assertThat(accessor, instanceOf(PropertyAccessorR4.class));
        // verify a couple of accessor behaviours
        PropertyAccessorR4 pa = (PropertyAccessorR4) accessor;
        assertEquals("testProp", pa.getName());
        assertEquals("string", pa.getTypeCode());
    }

    @Test
    public void testGetAccessorForCodeSystem() {
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/codesystem");
        cs.setName("ExampleCS");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(cs);
        assertThat(accessor, instanceOf(CodeSystemAccessorR4.class));
        CodeSystemAccessorR4 csAcc = (CodeSystemAccessorR4) accessor;
        assertEquals(Optional.of("ExampleCS"), csAcc.getName());
        assertEquals(Optional.of("http://example.org/codesystem"), csAcc.getUrl());
    }

    @Test
    public void testGetAccessorForStructureDefinition() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/StructureDefinition");
        sd.setName("ExampleSD");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(sd);
        assertThat(accessor, instanceOf(StructureDefinitionAccessorR4.class));
        StructureDefinitionAccessorR4 sdAcc = (StructureDefinitionAccessorR4) accessor;
        assertEquals(Optional.of("ExampleSD"), sdAcc.getName());
        assertEquals(Optional.of("http://example.org/StructureDefinition"), sdAcc.getUrl());
    }

    @Test
    public void testGetAccessorForValueSet() {
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/valueset");
        vs.setName("ExampleVS");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(vs);
        assertThat(accessor, instanceOf(ValueSetAccessorR4.class));
        ValueSetAccessorR4 vsAcc = (ValueSetAccessorR4) accessor;
        assertEquals(Optional.of("ExampleVS"), vsAcc.getName());
        assertEquals(Optional.of("http://example.org/valueset"), vsAcc.getUrl());
    }

    @Test
    public void testGetAccessorForMetadataResource() {
        MetadataResource mr = new MetadataResource() {};
        mr.setUrl("http://example.org/meta");
        mr.setName("MetaRes");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(mr);
        assertThat(accessor, instanceOf(MetadataResourceAccessorR4.class));
    }

    @Test
    public void testGetAccessorForDomainResource() {
        DomainResource dr = new DomainResource() {};
        dr.setId("domain-1");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(dr);
        assertThat(accessor, instanceOf(DomainResourceAccessorR4.class));
    }

    @Test
    public void testGetAccessorForResource() {
        Resource res = new Resource() {};
        res.setId("res-1");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(res);
        assertThat(accessor, instanceOf(ResourceAccessorR4.class));
    }

    @Test
    public void testGetAccessorForConceptDefinitionComponent() {
        ConceptDefinitionComponent comp = new ConceptDefinitionComponent();
        comp.setCode("codeA");
        comp.setDisplay("Display A");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptDefinitionComponentAccessorR4.class));
        ConceptDefinitionComponentAccessorR4 cdAcc = (ConceptDefinitionComponentAccessorR4) accessor;
        assertEquals(Optional.of("codeA"), cdAcc.getCode());
        assertEquals(Optional.of("Display A"), cdAcc.getDisplay());
    }

    @Test
    public void testGetAccessorForConceptPropertyComponent() {
        ConceptPropertyComponent prop = new ConceptPropertyComponent();
        prop.setCode("propCode");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(prop);
        assertThat(accessor, instanceOf(ConceptPropertyComponentAccessorR4.class));
        ConceptPropertyComponentAccessorR4 cpAcc = (ConceptPropertyComponentAccessorR4) accessor;
        assertEquals(Optional.of("propCode"), cpAcc.getCode());
    }

    @Test
    public void testGetAccessorForConceptReferenceComponent() {
        ConceptReferenceComponent cref = new ConceptReferenceComponent();
        cref.setCode("refCode");
        cref.setDisplay("Ref Display");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(cref);
        assertThat(accessor, instanceOf(ConceptReferenceComponentAccessorR4.class));
        ConceptReferenceComponentAccessorR4 crAcc = (ConceptReferenceComponentAccessorR4) accessor;
        assertEquals(Optional.of("refCode"), crAcc.getCode());
        assertEquals(Optional.of("Ref Display"), crAcc.getDisplay());
    }

    @Test
    public void testGetAccessorForConceptSetComponent() {
        ConceptSetComponent setComp = new ConceptSetComponent();
        setComp.setSystem("http://example.org/system");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(setComp);
        assertThat(accessor, instanceOf(ConceptSetComponentAccessorR4.class));
        ConceptSetComponentAccessorR4 csAcc = (ConceptSetComponentAccessorR4) accessor;
        assertEquals(Optional.of("http://example.org/system"), csAcc.getSystem());
    }

    @Test
    public void testGetAccessorForConceptSetFilterComponent() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("prop");
        filter.setOp(ConceptSetFilterComponent.FilterOperator.EQUAL);
        filter.setValue("val");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(filter);
        assertThat(accessor, instanceOf(ConceptSetFilterComponentAccessorR4.class));
        ConceptSetFilterComponentAccessorR4 fAcc = (ConceptSetFilterComponentAccessorR4) accessor;
        assertEquals(Optional.of("prop"), fAcc.getProperty());
        assertEquals(Optional.of(ConceptSetFilterComponent.FilterOperator.EQUAL), fAcc.getOp());
        assertEquals(Optional.of("val"), fAcc.getValue());
    }

    @Test
    public void testGetAccessorForStructureDefinitionDifferentialComponent() {
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(diff);
        assertThat(accessor, instanceOf(StructureDefinitionDifferentialComponentAccessorR4.class));
    }

    @Test
    public void testGetAccessorForStructureDefinitionSnapshotComponent() {
        StructureDefinitionSnapshotComponent snap = new StructureDefinitionSnapshotComponent();
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(snap);
        assertThat(accessor, instanceOf(StructureDefinitionSnapshotComponentAccessorR4.class));
    }

    @Test
    public void testGetAccessorForValueSetComposeComponent() {
        ValueSetComposeComponent compose = new ValueSetComposeComponent();
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(compose);
        assertThat(accessor, instanceOf(ValueSetComposeComponentAccessorR4.class));
    }

    @Test
    public void testGetAccessorForElementDefinition() {
        ElementDefinition ed = new ElementDefinition();
        ed.setId("elemDef1");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(ed);
        assertThat(accessor, instanceOf(ElementDefinitionAccessorR4.class));
        ElementDefinitionAccessorR4 edAcc = (ElementDefinitionAccessorR4) accessor;
        assertEquals(Optional.of("elemDef1"), edAcc.getId());
    }

    @Test
    public void testGetAccessorForElementDefinitionBindingComponent() {
        ElementDefinitionBindingComponent bind = new ElementDefinitionBindingComponent();
        bind.setStrength(ElementDefinitionBindingComponent.BindingStrength.REQUIRED);
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(bind);
        assertThat(accessor, instanceOf(ElementDefinitionBindingComponentAccessorR4.class));
    }

    @Test
    public void testGetAccessorForTypeRefComponent() {
        TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.setCode("ReferenceCode");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(typeRef);
        assertThat(accessor, instanceOf(ElementTypeRefComponentAccessorR4.class));
        ElementTypeRefComponentAccessorR4 trAcc = (ElementTypeRefComponentAccessorR4) accessor;
        assertEquals(Optional.of("ReferenceCode"), trAcc.getCode());
    }

    @Test
    public void testGetAccessorForBackboneElement() {
        // Use a concrete subclass of BackboneElement – e.g., CodeSystem.ConceptDefinitionComponent
        ConceptDefinitionComponent be = new ConceptDefinitionComponent();
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(be);
        assertThat(accessor, instanceOf(BackboneElementAccessorR4.class));
    }

    @Test
    public void testGetAccessorForBackboneType() {
        BackboneType bt = new BackboneType() {};
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(bt);
        assertThat(accessor, instanceOf(BackboneTypeAccessorR4.class));
    }

    @Test
    public void testGetAccessorForExtension() {
        Extension ext = new Extension();
        ext.setUrl("http://example.org/ext");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(ext);
        assertThat(accessor, instanceOf(ExtensionAccessorR4.class));
    }

    @Test
    public void testGetAccessorForCanonicalType() {
        CanonicalType ct = new CanonicalType("http://example.org/canonical");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(ct);
        assertThat(accessor, instanceOf(CanonicalTypeAccessorR4.class));
        CanonicalTypeAccessorR4 ctAcc = (CanonicalTypeAccessorR4) accessor;
        assertEquals(Optional.of("http://example.org/canonical"), ctAcc.getValue());
    }

    @Test
    public void testGetAccessorForUriType() {
        UriType uri = new UriType("http://example.org/uri");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(uri);
        assertThat(accessor, instanceOf(UriTypeAccessorR4.class));
    }

    @Test
    public void testGetAccessorForPrimitiveType() {
        PrimitiveType<String> pt = new StringType("hello");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(pt);
        assertThat(accessor, instanceOf(PrimitiveTypeAccessorR4.class));
        PrimitiveTypeAccessorR4 ptAcc = (PrimitiveTypeAccessorR4) accessor;
        assertTrue(ptAcc.isType(PrimitiveDatatype.STRING));
    }

    @Test
    public void testGetAccessorForType() {
        Type t = new StringType("type");
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(t);
        assertThat(accessor, instanceOf(TypeAccessorR4.class));
    }

    @Test
    public void testGetAccessorForElement() {
        Element el = new Element();
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(el);
        assertThat(accessor, instanceOf(ElementAccessorR4.class));
    }

    @Test
    public void testGetAccessorForBase() {
        Base base = new Base() {};
        AccessorCacheR4 cache = newCache();

        IAccessor accessor = cache.getAccessor(base);
        assertThat(accessor, instanceOf(BaseAccessorR4.class));
    }

    /* --------------------------------------------------------------------- *
     *  Generic getAccessor(Object, Class<T>) overload tests
     * --------------------------------------------------------------------- */

    @Test
    public void testGetAccessorWithExplicitType() {
        Property property = new Property("propX", "string", "desc", 0, 1, Collections.emptyList());
        AccessorCacheR4 cache = newCache();

        PropertyAccessorR4 accessor = cache.getAccessor(property, PropertyAccessorR4.class);
        assertNotNull(accessor);
        assertEquals("propX", accessor.getName());
    }

    @Test(expected = ClassCastException.class)
    public void testGetAccessorWithMismatchedExplicitTypeThrows() {
        Property property = new Property("propY", "string", "desc", 0, 1, Collections.emptyList());
        AccessorCacheR4 cache = newCache();

        // request a different accessor type – should cause a ClassCastException
        cache.getAccessor(property, CodeSystemAccessorR4.class);
    }

    /* --------------------------------------------------------------------- *
     *  Caching behaviour – same key must return the same accessor instance
     * --------------------------------------------------------------------- */

    @Test
    public void testCachingReturnsSameInstance() {
        Property property = new Property("cachedProp", "string", "desc", 0, 1, Collections.emptyList());
        AccessorCacheR4 cache = newCache();

        IAccessor first = cache.getAccessor(property);
        IAccessor second = cache.getAccessor(property);
        assertSame("Accessor instances for the same key should be identical (cached)", first, second);
    }

    /* --------------------------------------------------------------------- *
     *  Edge‑case and error handling tests (null key, unsupported type)
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testLoadNullKeyThrowsNPE() throws Exception {
        AccessorCacheR4 cache = newCache();
        CacheLoader<Object, IAccessor> loader = cache.provideCacheLoader();
        loader.load(null); // switch on null triggers NPE before default case
    }

    @Test
    public void testUnsupportedTypeThrowsUnsupportedTypeException() {
        AccessorCacheR4 cache = newCache();
        CacheLoader<Object, IAccessor> loader = cache.provideCacheLoader();

        Object unsupported = "I am not a FHIR model object";

        try {
            loader.load(unsupported);
            fail("Expected UnsupportedTypeException to be thrown for unsupported key type");
        } catch (UnsupportedTypeException ex) {
            assertThat(ex.getMessage(), containsString("Object of type java.lang.String"));
        } catch (Exception e) {
            // Guava wraps checked exceptions in UncheckedExecutionException when using cache.get()
            // but we call loader directly, so we expect the original exception.
            fail("Unexpected exception type: " + e);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Verify that the protected provideCacheLoader() method returns a loader
     *  that never returns null (sanity check)
     * --------------------------------------------------------------------- */

    @Test
    public void testCacheLoaderNeverReturnsNull() throws Exception {
        Property property = new Property("nonNull", "string", "desc", 0, 1, Collections.emptyList());
        AccessorCacheR4 cache = newCache();
        CacheLoader<Object, IAccessor> loader = cache.provideCacheLoader();

        IAccessor accessor = loader.load(property);
        assertNotNull("CacheLoader must never return null for a supported key", accessor);
    }
}
