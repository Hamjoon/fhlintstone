/*
 * JUnit 4 test suite for de.fhlintstone.accessors.AccessorCacheR4B
 *
 * Merged result of the three-expert review session:
 *   E1 - Coverage Carl  : full switch-arm (branch) coverage
 *   E2 - Edge-case Erin : nulls, unsupported keys, pattern order, exception paths
 *   E3 - Contract Casandra : public API contract + cache semantics
 */
package de.fhlintstone.accessors;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.cache.CacheLoader;

import org.hl7.fhir.r4b.model.Base;
import org.hl7.fhir.r4b.model.BackboneElement;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.Element;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.Property;
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.hl7.fhir.r4b.model.UriType;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4b.model.ValueSet.ValueSetComposeComponent;

import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.model.ElementAccessorR4B;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import de.fhlintstone.accessors.model.ExtensionAccessorR4B;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B;
import de.fhlintstone.accessors.model.UriTypeAccessorR4B;
import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B;

import de.fhlintstone.accessors.model.IAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IBufferedDataset;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.ICanonicalResourceAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;

import org.hamcrest.Matchers;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link AccessorCacheR4B}.
 */
public class AccessorCacheR4BTest {

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static AccessorCacheR4B newCache() {
        return new AccessorCacheR4B();
    }

    // ==================================================================
    // Method 1: public AccessorCacheR4B()
    // ==================================================================

    @Test
    public void testConstructorCreatesInstance() {
        final AccessorCacheR4B cache = newCache();
        assertNotNull(cache);
    }

    @Test
    public void testConstructorProducesIAccessorCache() {
        final AccessorCacheR4B cache = newCache();
        assertTrue(cache instanceof IAccessorCache);
        assertTrue(cache instanceof AccessorCache);
    }

    @Test
    public void testConstructorProducesDistinctInstances() {
        final AccessorCacheR4B first = newCache();
        final AccessorCacheR4B second = newCache();
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second);
    }

    // ==================================================================
    // Method 2: protected CacheLoader<Object, IAccessor> provideCacheLoader()
    // ==================================================================

    @Test
    public void testProvideCacheLoaderReturnsNonNullLoader() {
        final CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();
        assertNotNull(loader);
    }

    @Test
    public void testProvideCacheLoaderCanBeCalledRepeatedly() {
        final AccessorCacheR4B cache = newCache();
        assertNotNull(cache.provideCacheLoader());
        assertNotNull(cache.provideCacheLoader());
    }

    @Test
    public void testCacheLoaderLoadsPropertyAccessor() throws Exception {
        final CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();
        assertThat(loader.load(new Property()), Matchers.instanceOf(PropertyAccessorR4B.class));
    }

    @Test
    public void testCacheLoaderLoadsCodeSystemAccessor() throws Exception {
        final CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();
        assertThat(loader.load(new CodeSystem()), Matchers.instanceOf(CodeSystemAccessorR4B.class));
    }

    @Test
    public void testCacheLoaderLoadsStructureDefinitionAccessor() throws Exception {
        final CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();
        assertThat(loader.load(new StructureDefinition()),
                Matchers.instanceOf(StructureDefinitionAccessorR4B.class));
    }

    @Test
    public void testCacheLoaderLoadsValueSetAccessor() throws Exception {
        final CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();
        assertThat(loader.load(new ValueSet()), Matchers.instanceOf(ValueSetAccessorR4B.class));
    }

    @Test
    public void testCacheLoaderLoadsElementAndBackboneAccessors() throws Exception {
        final CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();
        assertThat(loader.load(new ElementDefinition()),
                Matchers.instanceOf(ElementDefinitionAccessorR4B.class));
        assertThat(loader.load(new BackboneElement()),
                Matchers.instanceOf(BackboneElementAccessorR4B.class));
        assertThat(loader.load(new Element()), Matchers.instanceOf(ElementAccessorR4B.class));
        assertThat(loader.load(new Base()), Matchers.instanceOf(BaseAccessorR4B.class));
    }

    @Test
    public void testCacheLoaderLoadsTypeAccessors() throws Exception {
        final CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();
        assertThat(loader.load(new Extension()), Matchers.instanceOf(ExtensionAccessorR4B.class));
        assertThat(loader.load(new CanonicalType()),
                Matchers.instanceOf(CanonicalTypeAccessorR4B.class));
        assertThat(loader.load(new UriType()), Matchers.instanceOf(UriTypeAccessorR4B.class));
        assertThat(loader.load(new StringType()),
                Matchers.instanceOf(PrimitiveTypeAccessorR4B.class));
    }

    @Test
    public void testCacheLoaderLoadsComponentAccessors() throws Exception {
        final CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();

        assertThat(loader.load(new ConceptDefinitionComponent()),
                Matchers.instanceOf(ConceptDefinitionComponentAccessorR4B.class));
        assertThat(loader.load(new ConceptPropertyComponent()),
                Matchers.instanceOf(ConceptPropertyComponentAccessorR4B.class));
        assertThat(loader.load(new ConceptReferenceComponent()),
                Matchers.instanceOf(ConceptReferenceComponentAccessorR4B.class));
        assertThat(loader.load(new ConceptSetComponent()),
                Matchers.instanceOf(ConceptSetComponentAccessorR4B.class));
        assertThat(loader.load(new ConceptSetFilterComponent()),
                Matchers.instanceOf(ConceptSetFilterComponentAccessorR4B.class));
        assertThat(loader.load(new ValueSetComposeComponent()),
                Matchers.instanceOf(ValueSetComposeComponentAccessorR4B.class));
        assertThat(loader.load(new StructureDefinitionDifferentialComponent()),
                Matchers.instanceOf(StructureDefinitionDifferentialComponentAccessorR4B.class));
        assertThat(loader.load(new StructureDefinitionSnapshotComponent()),
                Matchers.instanceOf(StructureDefinitionSnapshotComponentAccessorR4B.class));
        assertThat(loader.load(new ElementDefinitionBindingComponent()),
                Matchers.instanceOf(ElementDefinitionBindingComponentAccessorR4B.class));
        assertThat(loader.load(new TypeRefComponent()),
                Matchers.instanceOf(ElementTypeRefComponentAccessorR4B.class));
    }

    // ---- error handling of the loader ----

    @Test
    public void testCacheLoaderThrowsForUnsupportedKeyType() throws Exception {
        final CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();
        try {
            loader.load(new Object());
            fail("Expected UnsupportedTypeException for an unsupported key");
        } catch (UnsupportedTypeException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void testCacheLoaderThrowsForUnsupportedStringKey() throws Exception {
        final CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();
        try {
            loader.load("http://hl7.org/fhir/StructureDefinition/Patient");
            fail("Expected UnsupportedTypeException for a String key");
        } catch (UnsupportedTypeException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void testCacheLoaderThrowsForNullKey() throws Exception {
        final CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();
        try {
            loader.load(null);
            fail("Expected UnsupportedTypeException for a null key");
        } catch (UnsupportedTypeException expected) {
            assertNotNull(expected);
        }
    }

    // ==================================================================
    // Method 3: public IAccessor getAccessor(Object modelObject)
    // ==================================================================

    @Test
    public void testGetAccessorReturnsCodeSystemAccessor() {
        final IAccessor accessor = newCache().getAccessor(new CodeSystem());
        assertThat(accessor, Matchers.instanceOf(CodeSystemAccessorR4B.class));
    }

    @Test
    public void testGetAccessorReturnsStructureDefinitionAccessor() {
        final IAccessor accessor = newCache().getAccessor(new StructureDefinition());
        assertThat(accessor, Matchers.instanceOf(StructureDefinitionAccessorR4B.class));
    }

    @Test
    public void testGetAccessorReturnsValueSetAccessor() {
        final IAccessor accessor = newCache().getAccessor(new ValueSet());
        assertThat(accessor, Matchers.instanceOf(ValueSetAccessorR4B.class));
    }

    @Test
    public void testGetAccessorReturnsElementDefinitionAccessor() {
        final IAccessor accessor = newCache().getAccessor(new ElementDefinition());
        assertThat(accessor, Matchers.instanceOf(ElementDefinitionAccessorR4B.class));
    }

    @Test
    public void testGetAccessorReturnsElementAndBaseAccessors() {
        assertThat(newCache().getAccessor(new Element()),
                Matchers.instanceOf(ElementAccessorR4B.class));
        assertThat(newCache().getAccessor(new Base()),
                Matchers.instanceOf(BaseAccessorR4B.class));
    }

    @Test
    public void testGetAccessorReturnsTypeAccessors() {
        final AccessorCacheR4B cache = newCache();
        assertThat(cache.getAccessor(new Extension()),
                Matchers.instanceOf(ExtensionAccessorR4B.class));
        assertThat(cache.getAccessor(new CanonicalType()),
                Matchers.instanceOf(CanonicalTypeAccessorR4B.class));
        assertThat(cache.getAccessor(new UriType()),
                Matchers.instanceOf(UriTypeAccessorR4B.class));
        assertThat(cache.getAccessor(new StringType()),
                Matchers.instanceOf(PrimitiveTypeAccessorR4B.class));
    }

    @Test
    public void testGetAccessorReturnsPropertyAccessor() {
        final IAccessor accessor = newCache().getAccessor(new Property());
        assertThat(accessor, Matchers.instanceOf(PropertyAccessorR4B.class));
    }

    @Test
    public void testGetAccessorReturnsComponentAccessors() {
        final AccessorCacheR4B cache = newCache();
        assertThat(cache.getAccessor(new ConceptDefinitionComponent()),
                Matchers.instanceOf(ConceptDefinitionComponentAccessorR4B.class));
        assertThat(cache.getAccessor(new ConceptPropertyComponent()),
                Matchers.instanceOf(ConceptPropertyComponentAccessorR4B.class));
        assertThat(cache.getAccessor(new ConceptReferenceComponent()),
                Matchers.instanceOf(ConceptReferenceComponentAccessorR4B.class));
        assertThat(cache.getAccessor(new ConceptSetComponent()),
                Matchers.instanceOf(ConceptSetComponentAccessorR4B.class));
        assertThat(cache.getAccessor(new ConceptSetFilterComponent()),
                Matchers.instanceOf(ConceptSetFilterComponentAccessorR4B.class));
        assertThat(cache.getAccessor(new ValueSetComposeComponent()),
                Matchers.instanceOf(ValueSetComposeComponentAccessorR4B.class));
        assertThat(cache.getAccessor(new StructureDefinitionDifferentialComponent()),
                Matchers.instanceOf(StructureDefinitionDifferentialComponentAccessorR4B.class));
        assertThat(cache.getAccessor(new StructureDefinitionSnapshotComponent()),
                Matchers.instanceOf(StructureDefinitionSnapshotComponentAccessorR4B.class));
        assertThat(cache.getAccessor(new ElementDefinitionBindingComponent()),
                Matchers.instanceOf(ElementDefinitionBindingComponentAccessorR4B.class));
        assertThat(cache.getAccessor(new TypeRefComponent()),
                Matchers.instanceOf(ElementTypeRefComponentAccessorR4B.class));
    }

    /**
     * Pattern matching is evaluated top-down: the most specific type must win.
     */
    @Test
    public void testGetAccessorPrefersMostSpecificType() {
        final AccessorCacheR4B cache = newCache();

        // CodeSystem is a CanonicalResource -> resource accessor must win
        assertThat(cache.getAccessor(new CodeSystem()),
                Matchers.instanceOf(CodeSystemAccessorR4B.class));
        // CanonicalType <: UriType <: PrimitiveType -> canonical type must win
        assertThat(cache.getAccessor(new CanonicalType()),
                Matchers.instanceOf(CanonicalTypeAccessorR4B.class));
        assertThat(cache.getAccessor(new UriType()),
                Matchers.instanceOf(UriTypeAccessorR4B.class));
        // ElementDefinition <: BackboneType <: Type <: Element
        assertThat(cache.getAccessor(new ElementDefinition()),
                Matchers.instanceOf(ElementDefinitionAccessorR4B.class));
        // BackboneElement <: Element
        assertThat(cache.getAccessor(new BackboneElement()),
                Matchers.instanceOf(BackboneElementAccessorR4B.class));
    }

    @Test
    public void testGetAccessorReturnsCachedInstanceForSameKey() {
        final AccessorCacheR4B cache = newCache();
        final CodeSystem model = new CodeSystem();

        final IAccessor first = cache.getAccessor(model);
        final IAccessor second = cache.getAccessor(model);

        assertNotNull(first);
        assertSame(first, second);
    }

    @Test
    public void testGetAccessorReturnsDistinctAccessorsForDifferentKeys() {
        final AccessorCacheR4B cache = newCache();

        final CodeSystem first = new CodeSystem();
        first.setName("First");
        final CodeSystem second = new CodeSystem();
        second.setName("Second");

        final IAccessor firstAccessor = cache.getAccessor(first);
        final IAccessor secondAccessor = cache.getAccessor(second);

        assertNotNull(firstAccessor);
        assertNotNull(secondAccessor);
        assertNotSame(firstAccessor, secondAccessor);
    }

    @Test
    public void testGetAccessorForEmptyModelObject() {
        final ICodeSystemAccessor accessor =
                newCache().getAccessor(new CodeSystem(), ICodeSystemAccessor.class);

        assertNotNull(accessor);
        assertFalse(accessor.getName().isPresent());
        assertFalse(accessor.getUrl().isPresent());
        assertTrue(accessor.getConcept().isEmpty());
    }

    @Test
    public void testGetAccessorWithUnsupportedModelObjectFails() {
        final AccessorCacheR4B cache = newCache();
        try {
            final IAccessor result = cache.getAccessor(new Object());
            fail("Expected a failure for an unsupported model object, but got: " + result);
        } catch (RuntimeException expected) {
            // UnsupportedTypeException, possibly wrapped by the cache infrastructure
            assertNotNull(expected);
        }
    }

    @Test
    public void testGetAccessorWithNullModelObjectFails() {
        final AccessorCacheR4B cache = newCache();
        try {
            final IAccessor result = cache.getAccessor(null);
            fail("Expected a failure for a null model object, but got: " + result);
        } catch (RuntimeException expected) {
            assertNotNull(expected);
        }
    }

    // ==================================================================
    // Method 4: public <T extends IAccessor> T getAccessor(Object, Class<T>)
    // ==================================================================

    @Test
    public void testGetAccessorWithRequestedAccessorType() {
        final ICodeSystemAccessor accessor =
                newCache().getAccessor(new CodeSystem(), ICodeSystemAccessor.class);

        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(CodeSystemAccessorR4B.class));
    }

    @Test
    public void testGetAccessorWithElementDefinitionType() {
        final IElementDefinitionAccessor accessor =
                newCache().getAccessor(new ElementDefinition(), IElementDefinitionAccessor.class);
        assertNotNull(accessor);
    }

    @Test
    public void testGetAccessorWithPropertyType() {
        final IPropertyAccessor accessor =
                newCache().getAccessor(new Property(), IPropertyAccessor.class);
        assertNotNull(accessor);
    }

    @Test
    public void testGetAccessorWithBaseType() {
        final IBaseAccessor accessor = newCache().getAccessor(new Base(), IBaseAccessor.class);
        assertNotNull(accessor);
    }

    @Test
    public void testGetAccessorWithSuperTypeRequest() {
        // A CodeSystem accessor is a CanonicalResource accessor as well
        final ICanonicalResourceAccessor accessor =
                newCache().getAccessor(new CodeSystem(), ICanonicalResourceAccessor.class);
        assertNotNull(accessor);
    }

    @Test
    public void testGetAccessorWithIncompatibleRequestedType() {
        final AccessorCacheR4B cache = newCache();
        try {
            final IValueSetAccessor result =
                    cache.getAccessor(new CodeSystem(), IValueSetAccessor.class);
            // Never a silent success: either null or a failure is acceptable here
            assertNull(result);
        } catch (RuntimeException expected) {
            assertNotNull(expected);
        }
    }

    // ==================================================================
    // Cross-cutting: loader and public API must agree
    // ==================================================================

    @Test
    public void testLoaderAndPublicApiAgreeOnAccessorType() throws Exception {
        final AccessorCacheR4B cache = newCache();
        final CacheLoader<Object, IAccessor> loader = cache.provideCacheLoader();
        final CodeSystem model = new CodeSystem();

        final IAccessor viaApi = cache.getAccessor(model);
        final IAccessor viaLoader = loader.load(model);

        assertNotNull(viaApi);
        assertNotNull(viaLoader);
        assertThat(viaApi.getClass(), Matchers.sameInstance(viaLoader.getClass()));
    }
}
