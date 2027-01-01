package de.fhlintstone.accessors;

import com.google.common.cache.CacheLoader;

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

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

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
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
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
 * Tests for {@link AccessorCacheR5}.
 *
 * <p>The class under test contributes exactly one overridable hook
 * ({@code provideCacheLoader()}) plus the constructor; the two public
 * {@code getAccessor(..)} operations are inherited from
 * {@link AccessorCache} and are fully driven by the switch inside the cache
 * loader.</p>
 */
public class AccessorCacheR5Test {

    /* ------------------------------------------------------------------ */
    /* helpers                                                            */
    /* ------------------------------------------------------------------ */

    private static AccessorCacheR5 cache() {
        return new AccessorCacheR5();
    }

    /**
     * {@code provideCacheLoader()} is protected; this test lives in the very
     * same package (de.fhlintstone.accessors) so it can be invoked directly.
     */
    private static CacheLoader<Object, IAccessor> loader() throws Exception {
        return cache().provideCacheLoader();
    }

    /** Stand-in for FHIR model types that cannot be instantiated (abstract). */
    private static Object standInFor(Class<?> modelType) {
        return Mockito.mock(modelType);
    }

    private static void assertCachedAs(Object modelObject, Class<? extends IAccessor> expected) {
        IAccessor accessor = cache().getAccessor(modelObject);
        assertNotNull("accessor for " + modelObject, accessor);
        assertThat(expected.getSimpleName(), accessor, Matchers.instanceOf(expected));
    }

    /* ------------------------------------------------------------------ */
    /* 1) constructor                                                     */
    /* ------------------------------------------------------------------ */

    @Test
    public void testConstructorCreatesAnIAccessorCache() {
        AccessorCacheR5 cache = cache();

        assertNotNull(cache);
        assertTrue("AccessorCacheR5 must be an AccessorCache", cache instanceof AccessorCache);
        assertTrue("AccessorCacheR5 must be an IAccessorCache", cache instanceof IAccessorCache);
    }

    /* ------------------------------------------------------------------ */
    /* 2) provideCacheLoader()                                            */
    /* ------------------------------------------------------------------ */

    @Test
    public void testProvideCacheLoaderReturnsCacheLoader() throws Exception {
        assertNotNull(loader());
    }

    @Test
    public void testProvideCacheLoaderHandlesRepeatedLoads() throws Exception {
        CacheLoader<Object, IAccessor> loader = loader();
        CodeSystem codeSystem = new CodeSystem();

        assertThat(loader.load(codeSystem), Matchers.instanceOf(CodeSystemAccessorR5.class));
        assertThat(loader.load(codeSystem), Matchers.instanceOf(CodeSystemAccessorR5.class));
    }

    @Test
    public void testLoaderCreatesFreshAccessorsOnEveryCall() throws Exception {
        CacheLoader<Object, IAccessor> loader = loader();
        CodeSystem codeSystem = new CodeSystem();

        IAccessor first = loader.load(codeSystem);
        IAccessor second = loader.load(codeSystem);

        assertNotNull(first);
        assertNotNull(second);
        assertEquals("both loads must produce the same accessor kind", first.getClass(), second.getClass());
        assertNotSame("memoisation belongs to the cache, not to the loader", first, second);
    }

    /* ------------------------------------------------------------------ */
    /* 3) getAccessor(Object) - resources                                 */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetAccessorForCodeSystem() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://hl7.org/fhir/CodeSystem/accessor-cache-r5");

        assertCachedAs(codeSystem, CodeSystemAccessorR5.class);
    }

    @Test
    public void testGetAccessorForStructureDefinition() {
        assertCachedAs(new StructureDefinition(), StructureDefinitionAccessorR5.class);
    }

    @Test
    public void testGetAccessorForValueSet() {
        assertCachedAs(new ValueSet(), ValueSetAccessorR5.class);
    }

    @Test
    public void testGetAccessorForElementDefinition() {
        assertCachedAs(new ElementDefinition(), ElementDefinitionAccessorR5.class);
    }

    @Test
    public void testGetAccessorForExtension() {
        assertCachedAs(new Extension(), ExtensionAccessorR5.class);
    }

    /* ------------------------------------------------------------------ */
    /* 3b) getAccessor(Object) - primitive / data types                   */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetAccessorForUriBasedPrimitiveTypes() {
        assertCachedAs(new UriType(), UriTypeAccessorR5.class);
        assertCachedAs(new CanonicalType(), CanonicalTypeAccessorR5.class);
    }

    @Test
    public void testPopulatedModelObjectsAreSupported() {
        UriType uriType = new UriType();
        uriType.setValue("http://example.org/fhir/StructureDefinition/example");

        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue("http://example.org/fhir/CodeSystem/example");

        Extension extension = new Extension();
        extension.setUrl("http://example.org/fhir/StructureDefinition/example-extension");

        assertEquals(UriTypeAccessorR5.class, cache().getAccessor(uriType).getClass());
        assertEquals(CanonicalTypeAccessorR5.class, cache().getAccessor(canonicalType).getClass());
        assertEquals(ExtensionAccessorR5.class, cache().getAccessor(extension).getClass());
    }

    /* ------------------------------------------------------------------ */
    /* 3c) getAccessor(Object) - backbone components                      */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetAccessorForCodeSystemConceptComponents() {
        assertCachedAs(new ConceptDefinitionComponent(), ConceptDefinitionComponentAccessorR5.class);
        assertCachedAs(new ConceptPropertyComponent(), ConceptPropertyComponentAccessorR5.class);
    }

    @Test
    public void testGetAccessorForValueSetComponents() {
        assertCachedAs(new ValueSetComposeComponent(), ValueSetComposeComponentAccessorR5.class);
        assertCachedAs(new ConceptSetComponent(), ConceptSetComponentAccessorR5.class);
        assertCachedAs(new ConceptSetFilterComponent(), ConceptSetFilterComponentAccessorR5.class);
        assertCachedAs(new ConceptReferenceComponent(), ConceptReferenceComponentAccessorR5.class);
    }

    @Test
    public void testGetAccessorForStructureDefinitionComponents() {
        assertCachedAs(new StructureDefinitionSnapshotComponent(),
                StructureDefinitionSnapshotComponentAccessorR5.class);
        assertCachedAs(new StructureDefinitionDifferentialComponent(),
                StructureDefinitionDifferentialComponentAccessorR5.class);
    }

    @Test
    public void testGetAccessorForElementDefinitionComponents() {
        assertCachedAs(new ElementDefinitionBindingComponent(),
                ElementDefinitionBindingComponentAccessorR5.class);
        assertCachedAs(new TypeRefComponent(), ElementTypeRefComponentAccessorR5.class);
    }

    /* ------------------------------------------------------------------ */
    /* 3d) getAccessor(Object) - generic FHIR base types                  */
    /*     (these model classes are abstract -> stand-ins are required)   */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetAccessorForGenericElementAndDataTypeStandIns() {
        assertCachedAs(standInFor(Property.class), PropertyAccessorR5.class);
        assertCachedAs(standInFor(PrimitiveType.class), PrimitiveTypeAccessorR5.class);
        assertCachedAs(standInFor(DataType.class), TypeAccessorR5.class);
        assertCachedAs(standInFor(BackboneType.class), BackboneTypeAccessorR5.class);
        assertCachedAs(standInFor(BackboneElement.class), BackboneElementAccessorR5.class);
        assertCachedAs(standInFor(Element.class), ElementAccessorR5.class);
        assertCachedAs(standInFor(Base.class), BaseAccessorR5.class);
    }

    @Test
    public void testGetAccessorForResourceHierarchyStandIns() {
        assertCachedAs(standInFor(Resource.class), ResourceAccessorR5.class);
        assertCachedAs(standInFor(DomainResource.class), DomainResourceAccessorR5.class);
        assertCachedAs(standInFor(CanonicalResource.class), CanonicalResourceAccessorR5.class);
        assertCachedAs(standInFor(MetadataResource.class), MetadataResourceAccessorR5.class);
    }

    /* ------------------------------------------------------------------ */
    /* 4) edge case: the most specific case label wins                    */
    /* ------------------------------------------------------------------ */

    @Test
    public void testExactRuntimeTypeIsSelectedForSpecialisedSubTypes() throws Exception {
        CacheLoader<Object, IAccessor> loader = loader();

        // instanceof is not usable here: every accessor extends its neighbour.
        assertEquals(ValueSetAccessorR5.class, loader.load(new ValueSet()).getClass());
        assertEquals(CodeSystemAccessorR5.class, loader.load(new CodeSystem()).getClass());
        assertEquals(StructureDefinitionAccessorR5.class, loader.load(new StructureDefinition()).getClass());
        assertEquals(ElementDefinitionAccessorR5.class, loader.load(new ElementDefinition()).getClass());
        assertEquals(CanonicalTypeAccessorR5.class, loader.load(new CanonicalType()).getClass());
        assertEquals(UriTypeAccessorR5.class, loader.load(new UriType()).getClass());
        assertEquals(ConceptSetComponentAccessorR5.class, loader.load(new ConceptSetComponent()).getClass());
        assertEquals(ExtensionAccessorR5.class, loader.load(new Extension()).getClass());
    }

    /* ------------------------------------------------------------------ */
    /* 5) getAccessor(Object, Class<T>) - typed variant                   */
    /* ------------------------------------------------------------------ */

    @Test
    public void testTypedGetAccessorReturnsRequestedType() {
        AccessorCacheR5 cache = cache();

        ICodeSystemAccessor codeSystemAccessor = cache.getAccessor(new CodeSystem(), ICodeSystemAccessor.class);
        assertNotNull(codeSystemAccessor);
        assertThat(codeSystemAccessor, Matchers.instanceOf(CodeSystemAccessorR5.class));

        IValueSetAccessor valueSetAccessor = cache.getAccessor(new ValueSet(), IValueSetAccessor.class);
        assertNotNull(valueSetAccessor);
        assertThat(valueSetAccessor, Matchers.instanceOf(ValueSetAccessorR5.class));

        IElementDefinitionAccessor elementDefinitionAccessor =
                cache.getAccessor(new ElementDefinition(), IElementDefinitionAccessor.class);
        assertNotNull(elementDefinitionAccessor);
        assertThat(elementDefinitionAccessor, Matchers.instanceOf(ElementDefinitionAccessorR5.class));
    }

    @Test
    public void testTypedAndGetAccessorShareTheSameCacheEntry() {
        AccessorCacheR5 cache = cache();
        CodeSystem codeSystem = new CodeSystem();

        IAccessor untyped = cache.getAccessor(codeSystem);
        ICodeSystemAccessor typed = cache.getAccessor(codeSystem, ICodeSystemAccessor.class);

        assertSame("typed and untyped lookup must hit the same cache entry", untyped, typed);
    }

    /* ------------------------------------------------------------------ */
    /* 6) caching semantics                                               */
    /* ------------------------------------------------------------------ */

    @Test
    public void testRepeatedLookupReturnsSameCachedInstance() {
        AccessorCacheR5 cache = cache();
        CodeSystem codeSystem = new CodeSystem();

        IAccessor first = cache.getAccessor(codeSystem);
        IAccessor second = cache.getAccessor(codeSystem);

        assertNotNull(first);
        assertSame(first, second);
    }

    @Test
    public void testDifferentModelObjectsGetDifferentAccessors() {
        AccessorCacheR5 cache = cache();

        IAccessor codeSystemAccessor = cache.getAccessor(new CodeSystem());
        IAccessor structureDefinitionAccessor = cache.getAccessor(new StructureDefinition());
        IAccessor valueSetAccessor = cache.getAccessor(new ValueSet());

        assertNotSame(codeSystemAccessor, structureDefinitionAccessor);
        assertNotSame(structureDefinitionAccessor, valueSetAccessor);
    }

    @Test
    public void testCacheEntriesRemainStableAcrossInterleavedLookups() {
        AccessorCacheR5 cache = cache();
        CodeSystem codeSystem = new CodeSystem();
        ValueSet valueSet = new ValueSet();

        IAccessor codeSystemAccessor = cache.getAccessor(codeSystem);
        IAccessor valueSetAccessor = cache.getAccessor(valueSet);
        IAccessor codeSystemAgain = cache.getAccessor(codeSystem);

        assertSame(codeSystemAccessor, codeSystemAgain);
        assertSame(valueSetAccessor, cache.getAccessor(valueSet));
    }

    /* ------------------------------------------------------------------ */
    /* 7) error scenarios                                                 */
    /* ------------------------------------------------------------------ */

    @Test
    public void testLoaderThrowsUnsupportedTypeExceptionForForeignObject() throws Exception {
        CacheLoader<Object, IAccessor> loader = loader();

        try {
            loader.load(new Object());
            fail("expected an UnsupportedTypeException for a plain java.lang.Object");
        } catch (UnsupportedTypeException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void testLoaderThrowsUnsupportedTypeExceptionForCommonNonFhirTypes() throws Exception {
        CacheLoader<Object, IAccessor> loader = loader();
        Object[] unsupported = {
                "http://hl7.org/fhir/StructureDefinition/example",
                Integer.valueOf(42),
                Long.valueOf(1L),
                Boolean.TRUE,
                Double.valueOf(1.5D),
                new StringBuilder("not a FHIR model object")
        };

        for (Object candidate : unsupported) {
            try {
                loader.load(candidate);
                fail("expected an UnsupportedTypeException for " + candidate.getClass().getName());
            } catch (UnsupportedTypeException expected) {
                assertNotNull(expected);
            }
        }
    }

    @Test
    public void testLoaderRejectsNullKey() throws Exception {
        CacheLoader<Object, IAccessor> loader = loader();

        try {
            loader.load(null);
            fail("expected a NullPointerException for a null key");
        } catch (NullPointerException expected) {
            // a pattern switch without a "case null" label rejects null
            assertNotNull(expected);
        }
    }

    @Test
    public void testGetAccessorPropagatesFailureForUnsupportedObject() {
        final AccessorCacheR5 cache = cache();
        boolean failed = false;

        try {
            cache.getAccessor("this is not a FHIR model object");
        } catch (Throwable ignored) {
            // the concrete wrapper (Guava's ExecutionException family or the
            // original UnsupportedTypeException) is an implementation detail
            // of AccessorCache - what matters is that nothing is served.
            failed = true;
        }

        assertTrue("getAccessor must not silently serve an accessor for unsupported objects", failed);
    }
}
