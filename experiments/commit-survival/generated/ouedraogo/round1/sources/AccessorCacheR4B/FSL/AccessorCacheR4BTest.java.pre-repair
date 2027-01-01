
package de.fhlintstone.accessors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.hl7.fhir.r4b.model.BackboneElement;
import org.hl7.fhir.r4b.model.BackboneType;
import org.hl7.fhir.r4b.model.Base;
import org.hl7.fhir.r4b.model.CanonicalResource;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.DataType;
import org.hl7.fhir.r4b.model.DomainResource;
import org.hl7.fhir.r4b.model.Element;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.Property;
import org.hl7.fhir.r4b.model.Resource;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.hl7.fhir.r4b.model.UriType;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4b.model.ValueSet.ValueSetComposeComponent;
import org.junit.Before;
import org.junit.Test;

import com.google.common.cache.CacheLoader;

import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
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

/**
 * Tests for {@link AccessorCacheR4B}.
 */
public class AccessorCacheR4BTest {

    private AccessorCacheR4B cache;

    @Before
    public void setUp() {
        cache = new AccessorCacheR4B();
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Returns the accessor for the given model object ensuring it is not {@literal null}.
     */
    private IAccessor accessorFor(final Object modelObject) {
        final IAccessor accessor = cache.getAccessor(modelObject);
        assertThat(accessor, is(notNullValue()));
        return accessor;
    }

    /**
     * Ensures the cache delivers exactly the expected accessor implementation.
     */
    private void assertAccessorClass(final Object modelObject, final Class<? extends IAccessor> expectedClass) {
        assertEquals(expectedClass, accessorFor(modelObject).getClass());
    }

    // ------------------------------------------------------------------
    // construction / cache loader
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesCache() {
        final AccessorCacheR4B newCache = new AccessorCacheR4B();
        assertThat(newCache, is(notNullValue()));
        assertTrue(newCache instanceof AccessorCache);
        assertTrue(newCache instanceof IAccessorCache);
    }

    @Test
    public void testProvideCacheLoaderIsNotNull() {
        final CacheLoader<Object, IAccessor> loader = cache.provideCacheLoader();
        assertThat(loader, is(notNullValue()));
    }

    @Test
    public void testProvideCacheLoaderDeliversNewLoader() {
        assertNotSame(cache.provideCacheLoader(), cache.provideCacheLoader());
    }

    @Test
    public void testCacheLoaderCreatesAccessors() throws Exception {
        final CacheLoader<Object, IAccessor> loader = cache.provideCacheLoader();

        assertEquals(PropertyAccessorR4B.class, loader.load(new Property()).getClass());
        assertEquals(CodeSystemAccessorR4B.class, loader.load(new CodeSystem()).getClass());
        assertEquals(StructureDefinitionAccessorR4B.class, loader.load(new StructureDefinition()).getClass());
        assertEquals(ValueSetAccessorR4B.class, loader.load(new ValueSet()).getClass());
        assertEquals(BaseAccessorR4B.class, loader.load(new Base()).getClass());
    }

    @Test
    public void testCacheLoaderThrowsOnUnsupportedType() throws Exception {
        final CacheLoader<Object, IAccessor> loader = cache.provideCacheLoader();
        final Object unsupported = new Object();

        final UnsupportedTypeException exception =
                assertThrows(UnsupportedTypeException.class, () -> loader.load(unsupported));
        assertThat(exception, is(notNullValue()));
    }

    // ------------------------------------------------------------------
    // resource related model objects
    // ------------------------------------------------------------------

    @Test
    public void testGetAccessorForProperty() {
        assertAccessorClass(new Property(), PropertyAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForCodeSystem() {
        assertAccessorClass(new CodeSystem(), CodeSystemAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForStructureDefinition() {
        assertAccessorClass(new StructureDefinition(), StructureDefinitionAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForValueSet() {
        assertAccessorClass(new ValueSet(), ValueSetAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForCanonicalResource() {
        assertAccessorClass(new CanonicalResource(), CanonicalResourceAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForDomainResource() {
        assertAccessorClass(new DomainResource(), DomainResourceAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForResource() {
        assertAccessorClass(new Resource(), ResourceAccessorR4B.class);
    }

    // ------------------------------------------------------------------
    // component model objects
    // ------------------------------------------------------------------

    @Test
    public void testGetAccessorForConceptDefinitionComponent() {
        assertAccessorClass(new ConceptDefinitionComponent(), ConceptDefinitionComponentAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForConceptPropertyComponent() {
        assertAccessorClass(new ConceptPropertyComponent(), ConceptPropertyComponentAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForConceptReferenceComponent() {
        assertAccessorClass(new ConceptReferenceComponent(), ConceptReferenceComponentAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForConceptSetComponent() {
        assertAccessorClass(new ConceptSetComponent(), ConceptSetComponentAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForConceptSetFilterComponent() {
        assertAccessorClass(new ConceptSetFilterComponent(), ConceptSetFilterComponentAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForStructureDefinitionDifferentialComponent() {
        assertAccessorClass(new StructureDefinitionDifferentialComponent(),
                StructureDefinitionDifferentialComponentAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForStructureDefinitionSnapshotComponent() {
        assertAccessorClass(new StructureDefinitionSnapshotComponent(),
                StructureDefinitionSnapshotComponentAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForValueSetComposeComponent() {
        assertAccessorClass(new ValueSetComposeComponent(), ValueSetComposeComponentAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForElementDefinition() {
        assertAccessorClass(new ElementDefinition(), ElementDefinitionAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForElementDefinitionBindingComponent() {
        assertAccessorClass(new ElementDefinitionBindingComponent(),
                ElementDefinitionBindingComponentAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForTypeRefComponent() {
        assertAccessorClass(new TypeRefComponent(), ElementTypeRefComponentAccessorR4B.class);
    }

    // ------------------------------------------------------------------
    // data type / element model objects
    // ------------------------------------------------------------------

    @Test
    public void testGetAccessorForBackboneElement() {
        assertAccessorClass(new BackboneElement(), BackboneElementAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForBackboneType() {
        assertAccessorClass(new BackboneType(), BackboneTypeAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForExtension() {
        assertAccessorClass(new Extension(), ExtensionAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForCanonicalType() {
        assertAccessorClass(new CanonicalType(), CanonicalTypeAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForUriType() {
        assertAccessorClass(new UriType(), UriTypeAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForDataType() {
        assertAccessorClass(new DataType(), TypeAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForElement() {
        assertAccessorClass(new Element(), ElementAccessorR4B.class);
    }

    @Test
    public void testGetAccessorForBase() {
        assertAccessorClass(new Base(), BaseAccessorR4B.class);
    }

    // ------------------------------------------------------------------
    // additional behaviour
    // ------------------------------------------------------------------

    @Test
    public void testAccessorsFollowModelHierarchy() {
        final IAccessor codeSystemAccessor = accessorFor(new CodeSystem());
        assertTrue(codeSystemAccessor instanceof CanonicalResourceAccessorR4B);
        assertTrue(codeSystemAccessor instanceof DomainResourceAccessorR4B);
        assertTrue(codeSystemAccessor instanceof ResourceAccessorR4B);
        assertTrue(codeSystemAccessor instanceof BaseAccessorR4B);

        final IAccessor canonicalTypeAccessor = accessorFor(new CanonicalType());
        assertTrue(canonicalTypeAccessor instanceof UriTypeAccessorR4B);
        assertTrue(canonicalTypeAccessor instanceof PrimitiveTypeAccessorR4B);
        assertTrue(canonicalTypeAccessor instanceof TypeAccessorR4B);
        assertTrue(canonicalTypeAccessor instanceof ElementAccessorR4B);
        assertTrue(canonicalTypeAccessor instanceof BaseAccessorR4B);

        final IAccessor elementDefinitionAccessor = accessorFor(new ElementDefinition());
        assertTrue(elementDefinitionAccessor instanceof BackboneTypeAccessorR4B);
        assertTrue(elementDefinitionAccessor instanceof TypeAccessorR4B);

        final IAccessor extensionAccessor = accessorFor(new Extension());
        assertTrue(extensionAccessor instanceof TypeAccessorR4B);
        assertTrue(extensionAccessor instanceof ElementAccessorR4B);

        final IAccessor bindingComponentAccessor = accessorFor(new ElementDefinitionBindingComponent());
        assertTrue(bindingComponentAccessor instanceof BackboneElementAccessorR4B);
        assertTrue(bindingComponentAccessor instanceof ElementAccessorR4B);
    }

    @Test
    public void testGetAccessorWithExplicitType() {
        final ICodeSystemAccessor codeSystemAccessor = cache.getAccessor(new CodeSystem(), ICodeSystemAccessor.class);
        assertThat(codeSystemAccessor, is(notNullValue()));
        assertEquals(CodeSystemAccessorR4B.class, codeSystemAccessor.getClass());

        final IBaseAccessor baseAccessor = cache.getAccessor(new Base(), IBaseAccessor.class);
        assertThat(baseAccessor, is(notNullValue()));
        assertEquals(BaseAccessorR4B.class, baseAccessor.getClass());

        final IPropertyAccessor propertyAccessor = cache.getAccessor(new Property(), IPropertyAccessor.class);
        assertThat(propertyAccessor, is(notNullValue()));
        assertEquals(PropertyAccessorR4B.class, propertyAccessor.getClass());
    }

    @Test
    public void testGetAccessorDeliversSubTypes() {
        final IElementAccessor elementAccessor = cache.getAccessor(new Element(), IElementAccessor.class);
        assertThat(elementAccessor, is(notNullValue()));
        assertEquals(ElementAccessorR4B.class, elementAccessor.getClass());

        final ITypeAccessor typeAccessor = cache.getAccessor(new DataType(), ITypeAccessor.class);
        assertThat(typeAccessor, is(notNullValue()));
        assertEquals(TypeAccessorR4B.class, typeAccessor.getClass());

        final IUriTypeAccessor uriTypeAccessor = cache.getAccessor(new UriType(), IUriTypeAccessor.class);
        assertThat(uriTypeAccessor, is(notNullValue()));
        assertEquals(UriTypeAccessorR4B.class, uriTypeAccessor.getClass());

        final IPrimitiveTypeAccessor<?> primitiveTypeAccessor =
                cache.getAccessor(new CanonicalType(), IPrimitiveTypeAccessor.class);
        assertThat(primitiveTypeAccessor, is(notNullValue()));
        assertEquals(CanonicalTypeAccessorR4B.class, primitiveTypeAccessor.getClass());
    }

    @Test
    public void testGetAccessorIsCached() {
        final Base base = new Base();
        final IAccessor first = cache.getAccessor(base);
        final IAccessor second = cache.getAccessor(base);

        assertThat(first, is(notNullValue()));
        assertSame(first, second);
    }

    @Test
    public void testDifferentModelObjectsGetDifferentAccessors() {
        final Base firstBase = new Base();
        final Base secondBase = new Base();

        assertNotSame(accessorFor(firstBase), accessorFor(secondBase));
        assertEquals(BaseAccessorR4B.class, accessorFor(firstBase).getClass());
        assertEquals(BaseAccessorR4B.class, accessorFor(secondBase).getClass());
    }
}

