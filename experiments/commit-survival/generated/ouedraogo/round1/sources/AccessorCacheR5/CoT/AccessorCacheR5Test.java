/*
 * JUnit 4 test cases for de.fhlintstone.accessors.AccessorCacheR5
 */
package de.fhlintstone.accessors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.hl7.fhir.r5.model.BackboneElement;
import org.hl7.fhir.r5.model.BackboneType;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.CanonicalResource;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r5.model.DataType;
import org.hl7.fhir.r5.model.DomainResource;
import org.hl7.fhir.r5.model.Element;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.MetadataResource;
import org.hl7.fhir.r5.model.PrimitiveType;
import org.hl7.fhir.r5.model.Property;
import org.hl7.fhir.r5.model.Resource;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.hl7.fhir.r5.model.UriType;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.cache.CacheLoader;

import de.fhlintstone.accessors.model.BackboneElementAccessorR5;
import de.fhlintstone.accessors.model.BackboneTypeAccessorR5;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.CanonicalResourceAccessorR5;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR5;
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.model.DomainResourceAccessorR5;
import de.fhlintstone.accessors.model.ElementAccessorR5;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5;
import de.fhlintstone.accessors.model.ExtensionAccessorR5;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalResourceAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IDomainResourceAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import de.fhlintstone.accessors.model.MetadataResourceAccessorR5;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.model.ResourceAccessorR5;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR5;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR5;
import de.fhlintstone.accessors.model.TypeAccessorR5;
import de.fhlintstone.accessors.model.UriTypeAccessorR5;
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5;

/**
 * Comprehensive JUnit 4 tests for {@link AccessorCacheR5}.
 *
 * <p>{@code AccessorCacheR5} is a thin subclass of {@link AccessorCache}: it only supplies the Guava
 * {@link CacheLoader} whose {@code load(Object)} method dispatches a FHIR R5 model object onto the
 * matching {@code *AccessorR5} implementation. The tests therefore verify</p>
 * <ul>
 *   <li>construction / wiring of the cache,</li>
 *   <li>the dispatch of every single {@code switch} branch,</li>
 *   <li>the precedence of the most specific type pattern,</li>
 *   <li>the caching semantics of {@link AccessorCache#getAccessor(Object)},</li>
 *   <li>the {@code UnsupportedTypeException} contract for unsupported / null keys.</li>
 * </ul>
 */
public class AccessorCacheR5Test {

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static AccessorCacheR5 newCache() {
        return new AccessorCacheR5();
    }

    /**
     * Walks the cause chain, because a Guava cache may surface the original
     * {@link UnsupportedTypeException} directly or wrapped into an
     * {@code ExecutionException} / {@code UncheckedExecutionException}.
     */
    private static boolean causedByUnsupportedType(Throwable throwable) {
        Throwable current = throwable;
        int guard = 0;
        while (current != null && guard++ < 100) {
            if (current instanceof UnsupportedTypeException) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    // ==================================================================
    // 1. Construction and wiring
    // ==================================================================

    @Test
    public void testConstructorCreatesUsableInstance() {
        AccessorCacheR5 underTest = newCache();

        assertNotNull("AccessorCacheR5 must be constructible", underTest);
        assertTrue("AccessorCacheR5 must be an AccessorCache", underTest instanceof AccessorCache);
        assertTrue("AccessorCacheR5 must be an IAccessorCache", underTest instanceof IAccessorCache);
    }

    @Test
    public void testProvideCacheLoaderIsProvided() {
        CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();

        assertNotNull("provideCacheLoader() must never return null", loader);
    }

    @Test
    public void testProvideCacheLoaderReturnsNewLoaderOnEveryCall() {
        AccessorCacheR5 underTest = newCache();

        assertNotSame("each call must build a fresh CacheLoader",
                underTest.provideCacheLoader(), underTest.provideCacheLoader());
    }

    // ==================================================================
    // 2. Dispatch of the individual switch branches (real HAPI objects)
    // ==================================================================

    @Test
    public void testGetAccessorForProperty() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new Property());

        assertNotNull(accessor);
        assertEquals(PropertyAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IPropertyAccessor);
        assertTrue(accessor instanceof Accessor);
    }

    @Test
    public void testGetAccessorForCodeSystem() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new CodeSystem());

        assertEquals(CodeSystemAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof ICodeSystemAccessor);
        assertTrue(accessor instanceof ICanonicalResourceAccessor);
        assertTrue(accessor instanceof IDomainResourceAccessor);
        assertTrue(accessor instanceof IResourceAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
    }

    @Test
    public void testGetAccessorForStructureDefinition() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new StructureDefinition());

        assertEquals(StructureDefinitionAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IStructureDefinitionAccessor);
        assertTrue(accessor instanceof ICanonicalResourceAccessor);
    }

    @Test
    public void testGetAccessorForValueSet() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new ValueSet());

        assertEquals(ValueSetAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IValueSetAccessor);
        assertTrue(accessor instanceof IMetadataResourceAccessor);
        assertTrue(accessor instanceof ICanonicalResourceAccessor);
        // sanity: a ValueSet must not be treated as a sibling metadata resource
        assertFalse(accessor instanceof StructureDefinitionAccessorR5);
        assertFalse(accessor instanceof CodeSystemAccessorR5);
    }

    @Test
    public void testGetAccessorForExtension() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new Extension());

        assertEquals(ExtensionAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IExtensionAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
    }

    @Test
    public void testGetAccessorForCanonicalType() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new CanonicalType());

        assertEquals(CanonicalTypeAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof ICanonicalTypeAccessor);
        assertTrue(accessor instanceof IUriTypeAccessor);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
    }

    @Test
    public void testGetAccessorForUriType() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new UriType());

        assertEquals(UriTypeAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IUriTypeAccessor);
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
    }

    @Test
    public void testGetAccessorForElementDefinition() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new ElementDefinition());

        assertEquals(ElementDefinitionAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IElementDefinitionAccessor);
        assertTrue(accessor instanceof IBackboneTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
    }

    @Test
    public void testGetAccessorForElementDefinitionBindingComponent() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new ElementDefinitionBindingComponent());

        assertEquals(ElementDefinitionBindingComponentAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IElementDefinitionBindingComponentAccessor);
        assertTrue(accessor instanceof IElementAccessor);
    }

    @Test
    public void testGetAccessorForElementTypeRefComponent() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new TypeRefComponent());

        assertEquals(ElementTypeRefComponentAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IElementTypeRefComponentAccessor);
        assertTrue(accessor instanceof IElementAccessor);
    }

    @Test
    public void testGetAccessorForConceptDefinitionComponent() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new ConceptDefinitionComponent());

        assertEquals(ConceptDefinitionComponentAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IConceptDefinitionComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
    }

    @Test
    public void testGetAccessorForConceptPropertyComponent() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new ConceptPropertyComponent());

        assertEquals(ConceptPropertyComponentAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IConceptPropertyComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
    }

    @Test
    public void testGetAccessorForConceptReferenceComponent() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new ConceptReferenceComponent());

        assertEquals(ConceptReferenceComponentAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IConceptReferenceComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
    }

    @Test
    public void testGetAccessorForConceptSetComponent() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new ConceptSetComponent());

        assertEquals(ConceptSetComponentAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IConceptSetComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
    }

    @Test
    public void testGetAccessorForConceptSetFilterComponent() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new ConceptSetFilterComponent());

        assertEquals(ConceptSetFilterComponentAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IConceptSetFilterComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
    }

    @Test
    public void testGetAccessorForValueSetComposeComponent() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new ValueSetComposeComponent());

        assertEquals(ValueSetComposeComponentAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IValueSetComposeComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
    }

    @Test
    public void testGetAccessorForStructureDefinitionDifferentialComponent() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new StructureDefinitionDifferentialComponent());

        assertEquals(StructureDefinitionDifferentialComponentAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IStructureDefinitionDifferentialComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
    }

    @Test
    public void testGetAccessorForStructureDefinitionSnapshotComponent() {
        AccessorCacheR5 underTest = newCache();

        IAccessor accessor = underTest.getAccessor(new StructureDefinitionSnapshotComponent());

        assertEquals(StructureDefinitionSnapshotComponentAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IStructureDefinitionSnapshotComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
    }

    // ==================================================================
    // 3. Fallback branches for the abstract / pure base FHIR types
    //    (HAPI base types cannot be instantiated directly -> lightweight mocks)
    // ==================================================================

    @Test
    public void testFallbackToBackboneElementAccessor() {
        BackboneElement key = Mockito.mock(BackboneElement.class);

        IAccessor accessor = newCache().getAccessor(key);

        assertEquals(BackboneElementAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IBackboneElementAccessor);
    }

    @Test
    public void testFallbackToBackboneTypeAccessor() {
        BackboneType key = Mockito.mock(BackboneType.class);

        IAccessor accessor = newCache().getAccessor(key);

        assertEquals(BackboneTypeAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IBackboneTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
    }

    @Test
    public void testFallbackToTypeAccessorForPlainDataType() {
        DataType key = Mockito.mock(DataType.class);

        IAccessor accessor = newCache().getAccessor(key);

        assertEquals(TypeAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof ITypeAccessor);
    }

    @Test
    public void testFallbackToElementAccessor() {
        Element key = Mockito.mock(Element.class);

        IAccessor accessor = newCache().getAccessor(key);

        assertEquals(ElementAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IElementAccessor);
    }

    @Test
    public void testFallbackToBaseAccessor() {
        Base key = Mockito.mock(Base.class);

        IAccessor accessor = newCache().getAccessor(key);

        assertEquals(BaseAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IBaseAccessor);
    }

    @Test
    public void testFallbackToResourceAccessor() {
        Resource key = Mockito.mock(Resource.class);

        IAccessor accessor = newCache().getAccessor(key);

        assertEquals(ResourceAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IResourceAccessor);
    }

    @Test
    public void testFallbackToDomainResourceAccessor() {
        DomainResource key = Mockito.mock(DomainResource.class);

        IAccessor accessor = newCache().getAccessor(key);

        assertEquals(DomainResourceAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IDomainResourceAccessor);
    }

    @Test
    public void testFallbackToCanonicalResourceAccessor() {
        CanonicalResource key = Mockito.mock(CanonicalResource.class);

        IAccessor accessor = newCache().getAccessor(key);

        assertEquals(CanonicalResourceAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof ICanonicalResourceAccessor);
    }

    @Test
    public void testFallbackToMetadataResourceAccessor() {
        MetadataResource key = Mockito.mock(MetadataResource.class);

        IAccessor accessor = newCache().getAccessor(key);

        assertEquals(MetadataResourceAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IMetadataResourceAccessor);
    }

    @Test
    @SuppressWarnings("rawtypes")
    public void testFallbackToPrimitiveTypeAccessor() {
        PrimitiveType key = Mockito.mock(PrimitiveType.class);

        IAccessor accessor = newCache().getAccessor(key);

        assertEquals(PrimitiveTypeAccessorR5.class, accessor.getClass());
        assertTrue(accessor instanceof IPrimitiveTypeAccessor);
    }

    // ==================================================================
    // 4. Pattern-switch precedence (most specific branch wins)
    // ==================================================================

    @Test
    public void testMostSpecificTypePatternWins() {
        AccessorCacheR5 underTest = newCache();

        // ValueSet -> MetadataResource -> CanonicalResource -> DomainResource -> Resource
        assertEquals(ValueSetAccessorR5.class, underTest.getAccessor(new ValueSet()).getClass());
        // StructureDefinition -> CanonicalResource -> ...
        assertEquals(StructureDefinitionAccessorR5.class,
                underTest.getAccessor(new StructureDefinition()).getClass());
        // CodeSystem -> CanonicalResource -> ...
        assertEquals(CodeSystemAccessorR5.class, underTest.getAccessor(new CodeSystem()).getClass());
        // ElementDefinition -> BackboneType -> DataType -> Element -> Base
        assertEquals(ElementDefinitionAccessorR5.class,
                underTest.getAccessor(new ElementDefinition()).getClass());
        // CanonicalType -> UriType -> PrimitiveType<String> -> DataType -> Element -> Base
        assertEquals(CanonicalTypeAccessorR5.class, underTest.getAccessor(new CanonicalType()).getClass());
        assertEquals(UriTypeAccessorR5.class, underTest.getAccessor(new UriType()).getClass());
        // Property -> Element -> Base
        assertEquals(PropertyAccessorR5.class, underTest.getAccessor(new Property()).getClass());
    }

    // ==================================================================
    // 5. Typed overload getAccessor(Object, Class<T>)
    // ==================================================================

    @Test
    public void testGetAccessorWithExplicitType() {
        AccessorCacheR5 underTest = newCache();

        IPropertyAccessor propertyAccessor = underTest.getAccessor(new Property(), IPropertyAccessor.class);
        assertNotNull(propertyAccessor);
        assertTrue(propertyAccessor instanceof PropertyAccessorR5);

        ICodeSystemAccessor codeSystemAccessor = underTest.getAccessor(new CodeSystem(), ICodeSystemAccessor.class);
        assertNotNull(codeSystemAccessor);
        assertTrue(codeSystemAccessor instanceof CodeSystemAccessorR5);

        IValueSetAccessor valueSetAccessor = underTest.getAccessor(new ValueSet(), IValueSetAccessor.class);
        assertNotNull(valueSetAccessor);
        assertTrue(valueSetAccessor instanceof ValueSetAccessorR5);

        ITypeAccessor typeAccessor = underTest.getAccessor(new Extension(), ITypeAccessor.class);
        assertNotNull(typeAccessor);
        assertTrue(typeAccessor instanceof ExtensionAccessorR5);
    }

    @Test
    public void testTypedAndUntypedLookupShareTheSameCachedAccessor() {
        AccessorCacheR5 underTest = newCache();
        Property property = new Property();

        IAccessor untyped = underTest.getAccessor(property);
        IPropertyAccessor typed = underTest.getAccessor(property, IPropertyAccessor.class);

        assertNotNull(untyped);
        assertNotNull(typed);
        assertSame("both overloads must resolve to the very same cached accessor", untyped, typed);
    }

    // ==================================================================
    // 6. Cache semantics
    // ==================================================================

    @Test
    public void testSameModelObjectIsServedFromTheCache() {
        AccessorCacheR5 underTest = newCache();
        Property property = new Property();

        IAccessor first = underTest.getAccessor(property);
        IAccessor second = underTest.getAccessor(property);
        IAccessor third = underTest.getAccessor(property);

        assertSame(first, second);
        assertSame(second, third);
    }

    @Test
    public void testDifferentModelObjectsGetDifferentAccessors() {
        AccessorCacheR5 underTest = newCache();

        IAccessor propertyAccessor = underTest.getAccessor(new Property());
        IAccessor extensionAccessor = underTest.getAccessor(new Extension());
        IAccessor codeSystemAccessor = underTest.getAccessor(new CodeSystem());

        assertNotSame(propertyAccessor, extensionAccessor);
        assertNotSame(extensionAccessor, codeSystemAccessor);
        assertNotSame(propertyAccessor, codeSystemAccessor);
    }

    @Test
    public void testAccessorsAreNotSharedBetweenCacheInstances() {
        Property property = new Property();

        IAccessor first = newCache().getAccessor(property);
        IAccessor second = newCache().getAccessor(property);

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame("two caches must keep their own accessor instances", first, second);
    }

    @Test
    public void testLoaderCreatesANewAccessorPerCall() throws Exception {
        CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();
        Property property = new Property();

        IAccessor first = loader.load(property);
        IAccessor second = loader.load(property);

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame("the CacheLoader itself must not memoise - caching is done by AccessorCache",
                first, second);
        assertEquals(PropertyAccessorR5.class, first.getClass());
        assertEquals(PropertyAccessorR5.class, second.getClass());
    }

    @Test
    public void testConcurrentLookupsAreConsistent() throws Exception {
        final AccessorCacheR5 underTest = newCache();
        final Property property = new Property();
        final int threadCount = 4;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            Future<IAccessor>[] futures = new Future[threadCount];
            for (int i = 0; i < threadCount; i++) {
                futures[i] = executor.submit(() -> underTest.getAccessor(property));
            }
            IAccessor expected = futures[0].get();
            assertNotNull(expected);
            for (int i = 1; i < threadCount; i++) {
                assertSame("parallel lookups of one key must return the cached accessor",
                        expected, futures[i].get());
            }
        } finally {
            executor.shutdownNow();
        }
    }

    // ==================================================================
    // 7. Edge cases and exception handling
    // ==================================================================

    @Test
    public void testLoaderThrowsUnsupportedTypeExceptionForPlainObject() throws Exception {
        CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();

        assertThrows(UnsupportedTypeException.class, () -> loader.load(new Object()));
    }

    @Test
    public void testLoaderThrowsUnsupportedTypeExceptionForStringKey() throws Exception {
        CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();

        assertThrows(UnsupportedTypeException.class, () -> loader.load("http://hl7.org/fhir/StructureDefinition/Patient"));
    }

    @Test
    public void testLoaderThrowsUnsupportedTypeExceptionForNonFhirKeyTypes() throws Exception {
        CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();

        assertThrows(UnsupportedTypeException.class, () -> loader.load(Integer.valueOf(42)));
        assertThrows(UnsupportedTypeException.class, () -> loader.load(Boolean.TRUE));
        assertThrows(UnsupportedTypeException.class, () -> loader.load(new Object()));
    }

    @Test
    public void testLoaderRejectsNullKey() throws Exception {
        CacheLoader<Object, IAccessor> loader = newCache().provideCacheLoader();

        try {
            IAccessor accessor = loader.load(null);
            fail("a null key can never match a type pattern and must be rejected");
        } catch (UnsupportedTypeException | NullPointerException expected) {
            // acceptable: either the default branch signals the unsupported type
            // or the exception factory / cache rejects the null key outright
            assertNotNull(expected);
        }
    }

    @Test
    public void testGetAccessorReportsUnsupportedTypeThroughThePublicApi() {
        AccessorCacheR5 underTest = newCache();

        try {
            underTest.getAccessor("not-a-fhir-model-object");
            fail("an unsupported key must not produce an accessor");
        } catch (Throwable thrown) {
            assertTrue("the failure must be (or be caused by) an UnsupportedTypeException but was: " + thrown,
                    causedByUnsupportedType(thrown));
        }
    }

    @Test
    public void testGetAccessorHandlesNullKeyGracefully() {
        AccessorCacheR5 underTest = newCache();

        try {
            IAccessor accessor = underTest.getAccessor(null);
            // if the implementation tolerates a null key it must still hand out an accessor
            assertNotNull(accessor);
        } catch (UnsupportedTypeException | NullPointerException | RuntimeException expected) {
            // rejecting a null key is a perfectly valid contract
            assertNotNull(expected);
        }
    }

    @Test
    public void testEverySupportedModelTypeResolvesToANonNullAccessor() {
        AccessorCacheR5 underTest = newCache();

        Object[] supportedKeys = {
                new Property(),
                new CodeSystem(),
                new StructureDefinition(),
                new ValueSet(),
                new Extension(),
                new CanonicalType(),
                new UriType(),
                new ElementDefinition(),
                new ElementDefinitionBindingComponent(),
                new TypeRefComponent(),
                new ConceptDefinitionComponent(),
                new ConceptPropertyComponent(),
                new ConceptReferenceComponent(),
                new ConceptSetComponent(),
                new ConceptSetFilterComponent(),
                new ValueSetComposeComponent(),
                new StructureDefinitionDifferentialComponent(),
                new StructureDefinitionSnapshotComponent()
        };

        for (Object key : supportedKeys) {
            IAccessor accessor = underTest.getAccessor(key);
            assertNotNull("missing accessor for " + key.getClass().getName(), accessor);
            assertTrue("accessor must be an IAccessor", accessor instanceof IAccessor);
        }
    }

    @Test
    public void testRepeatedLookupsOfManyDifferentKeysStayStable() {
        AccessorCacheR5 underTest = newCache();

        for (int i = 0; i < 10; i++) {
            IAccessor propertyAccessor = underTest.getAccessor(new Property());
            IAccessor valueSetAccessor = underTest.getAccessor(new ValueSet());

            assertEquals(PropertyAccessorR5.class, propertyAccessor.getClass());
            assertEquals(ValueSetAccessorR5.class, valueSetAccessor.getClass());
        }
    }
}
