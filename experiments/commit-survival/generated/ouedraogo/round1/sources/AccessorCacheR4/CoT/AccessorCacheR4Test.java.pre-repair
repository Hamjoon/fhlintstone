package de.fhlintstone.accessors;

import java.util.LinkedHashMap;
import java.util.Map;

import com.google.common.cache.CacheLoader;

import de.fhlintstone.accessors.model.BackboneElementAccessorR4;
import de.fhlintstone.accessors.model.BackboneTypeAccessorR4;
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
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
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

import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.BackboneType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.ValueSet;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests for {@link AccessorCacheR4}.
 *
 * <p>The test class deliberately lives in the same package as the class under test so that the
 * protected {@code provideCacheLoader()} method can be called directly. This allows the
 * {@code CacheLoader.load(Object)} contract (including its exception behaviour) to be verified
 * without the additional wrapping that Guava's {@code LoadingCache} would introduce.</p>
 */
public class AccessorCacheR4Test {

    /** Fixture under test. */
    private AccessorCacheR4 cache;

    /** The cache loader provided by the fixture. */
    private CacheLoader<Object, IAccessor> cacheLoader;

    @Before
    public void setUp() {
        cache = new AccessorCacheR4();
        assertNotNull("AccessorCacheR4 must be instantiated", cache);
        cacheLoader = cache.provideCacheLoader();
        assertNotNull("provideCacheLoader() must return a cache loader", cacheLoader);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Walks the exception cause chain and reports whether the expected exception type occurs
     * anywhere in it (the loader may throw the exception directly or Guava may wrap it).
     */
    private static boolean isOrContainsCause(final Throwable throwable, final Class<?> expectedType) {
        Throwable current = throwable;
        while (current != null) {
            if (expectedType.isInstance(current)) {
                return true;
            }
            final Throwable cause = current.getCause();
            current = (cause == current) ? null : cause;
        }
        return false;
    }

    // ------------------------------------------------------------------
    // 1. constructor / factory
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesNewInstance() {
        final AccessorCacheR4 anotherCache = new AccessorCacheR4();
        assertNotNull(anotherCache);
        assertNotNull(anotherCache.provideCacheLoader());
    }

    @Test
    public void testProvideCacheLoaderIsNeverNull() {
        assertNotNull(cache.provideCacheLoader());
        assertNotNull(cache.provideCacheLoader());
    }

    // ------------------------------------------------------------------
    // 2. mapping of the supported model types
    // ------------------------------------------------------------------

    @Test
    public void testLoadProperty() throws Exception {
        final Property property = new Property();
        final IAccessor accessor = cacheLoader.load(property);
        assertNotNull(accessor);
        assertEquals(PropertyAccessorR4.class, accessor.getClass());
        assertEquals(PropertyAccessorR4.class, cache.getAccessor(property).getClass());
    }

    @Test
    public void testLoadCodeSystem() throws Exception {
        final CodeSystem codeSystem = new CodeSystem();
        final IAccessor accessor = cacheLoader.load(codeSystem);
        assertEquals(CodeSystemAccessorR4.class, accessor.getClass());
        assertEquals(CodeSystemAccessorR4.class, cache.getAccessor(codeSystem).getClass());
    }

    @Test
    public void testLoadStructureDefinition() throws Exception {
        final StructureDefinition structureDefinition = new StructureDefinition();
        final IAccessor accessor = cacheLoader.load(structureDefinition);
        assertEquals(StructureDefinitionAccessorR4.class, accessor.getClass());
        assertEquals(StructureDefinitionAccessorR4.class, cache.getAccessor(structureDefinition).getClass());
    }

    @Test
    public void testLoadValueSet() throws Exception {
        final ValueSet valueSet = new ValueSet();
        final IAccessor accessor = cacheLoader.load(valueSet);
        assertEquals(ValueSetAccessorR4.class, accessor.getClass());
        assertEquals(ValueSetAccessorR4.class, cache.getAccessor(valueSet).getClass());
    }

    @Test
    public void testLoadDomainResource() throws Exception {
        final Patient patient = new Patient();
        final IAccessor accessor = cacheLoader.load(patient);
        assertEquals(DomainResourceAccessorR4.class, accessor.getClass());
        assertEquals(DomainResourceAccessorR4.class, cache.getAccessor(patient).getClass());
    }

    @Test
    public void testLoadPlainResource() throws Exception {
        final Bundle bundle = new Bundle();
        final IAccessor accessor = cacheLoader.load(bundle);
        assertEquals(ResourceAccessorR4.class, accessor.getClass());
        assertEquals(ResourceAccessorR4.class, cache.getAccessor(bundle).getClass());
    }

    @Test
    public void testLoadConceptDefinitionComponent() throws Exception {
        final CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent();
        final IAccessor accessor = cacheLoader.load(concept);
        assertEquals(ConceptDefinitionComponentAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadConceptPropertyComponent() throws Exception {
        final CodeSystem.ConceptPropertyComponent property = new CodeSystem.ConceptPropertyComponent();
        final IAccessor accessor = cacheLoader.load(property);
        assertEquals(ConceptPropertyComponentAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadConceptReferenceComponent() throws Exception {
        final ValueSet.ConceptReferenceComponent concept = new ValueSet.ConceptReferenceComponent();
        final IAccessor accessor = cacheLoader.load(concept);
        assertEquals(ConceptReferenceComponentAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadConceptSetComponent() throws Exception {
        final ValueSet.ConceptSetComponent conceptSet = new ValueSet.ConceptSetComponent();
        final IAccessor accessor = cacheLoader.load(conceptSet);
        assertEquals(ConceptSetComponentAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadConceptSetFilterComponent() throws Exception {
        final ValueSet.ConceptSetFilterComponent filter = new ValueSet.ConceptSetFilterComponent();
        final IAccessor accessor = cacheLoader.load(filter);
        assertEquals(ConceptSetFilterComponentAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadStructureDefinitionDifferentialComponent() throws Exception {
        final StructureDefinition.StructureDefinitionDifferentialComponent differential =
                new StructureDefinition.StructureDefinitionDifferentialComponent();
        final IAccessor accessor = cacheLoader.load(differential);
        assertEquals(StructureDefinitionDifferentialComponentAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadStructureDefinitionSnapshotComponent() throws Exception {
        final StructureDefinition.StructureDefinitionSnapshotComponent snapshot =
                new StructureDefinition.StructureDefinitionSnapshotComponent();
        final IAccessor accessor = cacheLoader.load(snapshot);
        assertEquals(StructureDefinitionSnapshotComponentAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadValueSetComposeComponent() throws Exception {
        final ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        final IAccessor accessor = cacheLoader.load(compose);
        assertEquals(ValueSetComposeComponentAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadBackboneElement() throws Exception {
        final BackboneElement backboneElement = new BackboneElement();
        final IAccessor accessor = cacheLoader.load(backboneElement);
        assertEquals(BackboneElementAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadElementDefinition() throws Exception {
        final ElementDefinition elementDefinition = new ElementDefinition();
        final IAccessor accessor = cacheLoader.load(elementDefinition);
        assertEquals(ElementDefinitionAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadElementDefinitionBindingComponent() throws Exception {
        final ElementDefinition.ElementDefinitionBindingComponent binding =
                new ElementDefinition.ElementDefinitionBindingComponent();
        final IAccessor accessor = cacheLoader.load(binding);
        assertEquals(ElementDefinitionBindingComponentAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadElementTypeRefComponent() throws Exception {
        final ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        final IAccessor accessor = cacheLoader.load(typeRef);
        assertEquals(ElementTypeRefComponentAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadBackboneType() throws Exception {
        final BackboneType backboneType = new BackboneType();
        final IAccessor accessor = cacheLoader.load(backboneType);
        assertEquals(BackboneTypeAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadExtension() throws Exception {
        final Extension extension = new Extension();
        final IAccessor accessor = cacheLoader.load(extension);
        assertEquals(ExtensionAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadCanonicalType() throws Exception {
        final CanonicalType canonicalType = new CanonicalType();
        final IAccessor accessor = cacheLoader.load(canonicalType);
        assertEquals(CanonicalTypeAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadUriType() throws Exception {
        final UriType uriType = new UriType();
        final IAccessor accessor = cacheLoader.load(uriType);
        assertEquals(UriTypeAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadPrimitiveTypes() throws Exception {
        final PrimitiveType<String> stringType = new StringType();
        final PrimitiveType<Integer> integerType = new IntegerType();
        final PrimitiveType<Boolean> booleanType = new BooleanType();

        assertEquals(PrimitiveTypeAccessorR4.class, cacheLoader.load(stringType).getClass());
        assertEquals(PrimitiveTypeAccessorR4.class, cacheLoader.load(integerType).getClass());
        assertEquals(PrimitiveTypeAccessorR4.class, cacheLoader.load(booleanType).getClass());

        assertEquals(PrimitiveTypeAccessorR4.class, cache.getAccessor(stringType).getClass());
    }

    @Test
    public void testLoadComplexType() throws Exception {
        final HumanName humanName = new HumanName();
        final IAccessor accessor = cacheLoader.load(humanName);
        assertEquals(TypeAccessorR4.class, accessor.getClass());
    }

    @Test
    public void testLoadElement() throws Exception {
        final Element element = new Element();
        final IAccessor accessor = cacheLoader.load(element);
        assertEquals(ElementAccessorR4.class, accessor.getClass());
    }

    /**
     * Table driven sanity check that every supported model type is mapped to its own accessor
     * both by the raw cache loader and by the public {@code getAccessor(Object)} method.
     */
    @Test
    public void testEverySupportedModelTypeIsMapped() throws Exception {
        final Map<Object, Class<? extends IAccessor>> expectedMappings = new LinkedHashMap<>();
        expectedMappings.put(new Property(), PropertyAccessorR4.class);
        expectedMappings.put(new CodeSystem(), CodeSystemAccessorR4.class);
        expectedMappings.put(new StructureDefinition(), StructureDefinitionAccessorR4.class);
        expectedMappings.put(new ValueSet(), ValueSetAccessorR4.class);
        expectedMappings.put(new Patient(), DomainResourceAccessorR4.class);
        expectedMappings.put(new Bundle(), ResourceAccessorR4.class);
        expectedMappings.put(new CodeSystem.ConceptDefinitionComponent(),
                ConceptDefinitionComponentAccessorR4.class);
        expectedMappings.put(new CodeSystem.ConceptPropertyComponent(),
                ConceptPropertyComponentAccessorR4.class);
        expectedMappings.put(new ValueSet.ConceptReferenceComponent(),
                ConceptReferenceComponentAccessorR4.class);
        expectedMappings.put(new ValueSet.ConceptSetComponent(), ConceptSetComponentAccessorR4.class);
        expectedMappings.put(new ValueSet.ConceptSetFilterComponent(), ConceptSetFilterComponentAccessorR4.class);
        expectedMappings.put(new StructureDefinition.StructureDefinitionDifferentialComponent(),
                StructureDefinitionDifferentialComponentAccessorR4.class);
        expectedMappings.put(new StructureDefinition.StructureDefinitionSnapshotComponent(),
                StructureDefinitionSnapshotComponentAccessorR4.class);
        expectedMappings.put(new ValueSet.ValueSetComposeComponent(), ValueSetComposeComponentAccessorR4.class);
        expectedMappings.put(new BackboneElement(), BackboneElementAccessorR4.class);
        expectedMappings.put(new ElementDefinition(), ElementDefinitionAccessorR4.class);
        expectedMappings.put(new ElementDefinition.ElementDefinitionBindingComponent(),
                ElementDefinitionBindingComponentAccessorR4.class);
        expectedMappings.put(new ElementDefinition.TypeRefComponent(), ElementTypeRefComponentAccessorR4.class);
        expectedMappings.put(new BackboneType(), BackboneTypeAccessorR4.class);
        expectedMappings.put(new Extension(), ExtensionAccessorR4.class);
        expectedMappings.put(new CanonicalType(), CanonicalTypeAccessorR4.class);
        expectedMappings.put(new UriType(), UriTypeAccessorR4.class);
        expectedMappings.put(new StringType(), PrimitiveTypeAccessorR4.class);
        expectedMappings.put(new HumanName(), TypeAccessorR4.class);
        expectedMappings.put(new Element(), ElementAccessorR4.class);

        for (final Map.Entry<Object, Class<? extends IAccessor>> entry : expectedMappings.entrySet()) {
            final Object key = entry.getKey();
            final Class<? extends IAccessor> expected = entry.getValue();

            final IAccessor loaded = cacheLoader.load(key);
            assertNotNull("Loader returned null for " + key.getClass().getName(), loaded);
            assertEquals("Wrong accessor for " + key.getClass().getName(), expected, loaded.getClass());

            final IAccessor cached = cache.getAccessor(key);
            assertNotNull("getAccessor returned null for " + key.getClass().getName(), cached);
            assertEquals("Wrong cached accessor for " + key.getClass().getName(), expected, cached.getClass());
        }
    }

    // ------------------------------------------------------------------
    // 3. caching behaviour
    // ------------------------------------------------------------------

    @Test
    public void testGetAccessorReturnsCachedInstanceOnSecondCall() {
        final Property property = new Property();
        final IAccessor first = cache.getAccessor(property);
        final IAccessor second = cache.getAccessor(property);
        assertNotNull(first);
        assertSame("The accessor must be served from the cache", first, second);
    }

    @Test
    public void testCacheLoaderItselfDoesNotCache() throws Exception {
        final Property property = new Property();
        final IAccessor first = cacheLoader.load(property);
        final IAccessor second = cacheLoader.load(property);
        assertNotNull(first);
        assertNotNull(second);
        assertEquals(first.getClass(), second.getClass());
        assertNotSame("A raw loader invocation always creates a new accessor", first, second);
    }

    @Test
    public void testDifferentCacheInstancesCreateIndependentAccessors() {
        final Property property = new Property();
        final IAccessor fromFirstCache = cache.getAccessor(property);
        final IAccessor fromSecondCache = new AccessorCacheR4().getAccessor(property);
        assertNotNull(fromFirstCache);
        assertNotNull(fromSecondCache);
        assertNotSame("Each cache instance owns its own accessors", fromFirstCache, fromSecondCache);
    }

    @Test
    public void testDifferentModelObjectsGetDifferentAccessors() {
        final IAccessor propertyAccessor = cache.getAccessor(new Property());
        final IAccessor codeSystemAccessor = cache.getAccessor(new CodeSystem());
        assertNotNull(propertyAccessor);
        assertNotNull(codeSystemAccessor);
        assertNotSame(propertyAccessor, codeSystemAccessor);
    }

    // ------------------------------------------------------------------
    // 4. typed accessor lookup
    // ------------------------------------------------------------------

    @Test
    public void testGetAccessorWithMatchingType() {
        final CodeSystem codeSystem = new CodeSystem();
        final ICodeSystemAccessor accessor = cache.getAccessor(codeSystem, ICodeSystemAccessor.class);
        assertNotNull(accessor);
        assertTrue(accessor instanceof CodeSystemAccessorR4);
        assertSame(accessor, cache.getAccessor(codeSystem));
    }

    @Test
    public void testGetAccessorWithGenericAccessorType() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        final IAccessor accessor = cache.getAccessor(elementDefinition, IAccessor.class);
        assertNotNull(accessor);
        assertEquals(ElementDefinitionAccessorR4.class, accessor.getClass());
    }

    // ------------------------------------------------------------------
    // 5. edge cases and exception handling
    // ------------------------------------------------------------------

    /**
     * Precedence of the {@code switch} arms: a {@code CodeSystem} is at the same time a
     * metadata/domain resource and a plain resource, therefore the most specific arm must win.
     */
    @Test
    public void testMostSpecificPatternWinsForResourceHierarchy() throws Exception {
        assertEquals(CodeSystemAccessorR4.class, cacheLoader.load(new CodeSystem()).getClass());
        assertEquals(StructureDefinitionAccessorR4.class, cacheLoader.load(new StructureDefinition()).getClass());
        assertEquals(ValueSetAccessorR4.class, cacheLoader.load(new ValueSet()).getClass());
        assertEquals(DomainResourceAccessorR4.class, cacheLoader.load(new Patient()).getClass());
        assertEquals(ResourceAccessorR4.class, cacheLoader.load(new Bundle()).getClass());
    }

    /**
     * Precedence of the {@code switch} arms inside the type hierarchy:
     * {@code ElementDefinition} before {@code BackboneType}, {@code CanonicalType} before
     * {@code UriType} and concrete primitives before {@code PrimitiveType<?>}.
     */
    @Test
    public void testMostSpecificPatternWinsForTypeHierarchy() throws Exception {
        assertEquals(ElementDefinitionAccessorR4.class, cacheLoader.load(new ElementDefinition()).getClass());
        assertEquals(BackboneTypeAccessorR4.class, cacheLoader.load(new BackboneType()).getClass());
        assertEquals(CanonicalTypeAccessorR4.class, cacheLoader.load(new CanonicalType()).getClass());
        assertEquals(UriTypeAccessorR4.class, cacheLoader.load(new UriType()).getClass());
        assertEquals(PrimitiveTypeAccessorR4.class, cacheLoader.load(new StringType()).getClass());
        assertEquals(TypeAccessorR4.class, cacheLoader.load(new HumanName()).getClass());
    }

    /**
     * Components are backbone elements at the same time - the component specific arm must win.
     */
    @Test
    public void testMostSpecificPatternWinsForBackboneComponents() throws Exception {
        assertEquals(ConceptDefinitionComponentAccessorR4.class,
                cacheLoader.load(new CodeSystem.ConceptDefinitionComponent()).getClass());
        assertEquals(ConceptPropertyComponentAccessorR4.class,
                cacheLoader.load(new CodeSystem.ConceptPropertyComponent()).getClass());
        assertEquals(ConceptReferenceComponentAccessorR4.class,
                cacheLoader.load(new ValueSet.ConceptReferenceComponent()).getClass());
        assertEquals(ConceptSetComponentAccessorR4.class,
                cacheLoader.load(new ValueSet.ConceptSetComponent()).getClass());
        assertEquals(ConceptSetFilterComponentAccessorR4.class,
                cacheLoader.load(new ValueSet.ConceptSetFilterComponent()).getClass());
        assertEquals(BackboneElementAccessorR4.class, cacheLoader.load(new BackboneElement()).getClass());
    }

    @Test
    public void testLoadWithUnsupportedObjectTypeThrows() {
        try {
            cacheLoader.load(new Object());
            fail("Expected an UnsupportedTypeException for an unsupported key type");
        } catch (final Exception e) {
            assertTrue("Expected an UnsupportedTypeException but got " + e,
                    isOrContainsCause(e, UnsupportedTypeException.class));
        }
    }

    @Test
    public void testLoadWithStringKeyThrows() {
        try {
            cacheLoader.load("not-a-fhir-object");
            fail("Expected an UnsupportedTypeException for a String key");
        } catch (final Exception e) {
            assertTrue("Expected an UnsupportedTypeException but got " + e,
                    isOrContainsCause(e, UnsupportedTypeException.class));
        }
    }

    @Test
    public void testLoadWithIntegerKeyThrows() {
        try {
            cacheLoader.load(Integer.valueOf(42));
            fail("Expected an UnsupportedTypeException for an Integer key");
        } catch (final Exception e) {
            assertTrue("Expected an UnsupportedTypeException but got " + e,
                    isOrContainsCause(e, UnsupportedTypeException.class));
        }
    }

    @Test
    public void testLoadWithNullKeyThrows() {
        try {
            cacheLoader.load(null);
            fail("Expected an UnsupportedTypeException for a null key");
        } catch (final Exception e) {
            assertTrue("Expected an UnsupportedTypeException but got " + e,
                    isOrContainsCause(e, UnsupportedTypeException.class));
        }
    }

    @Test
    public void testGetAccessorWithUnsupportedTypeThrows() {
        try {
            final IAccessor accessor = cache.getAccessor(new Object());
            fail("Expected an exception for an unsupported model object, but got " + accessor);
        } catch (final Exception e) {
            assertTrue("Expected an UnsupportedTypeException but got " + e,
                    isOrContainsCause(e, UnsupportedTypeException.class));
        }
    }

    @Test
    public void testGetAccessorWithNullKeyIsRejected() {
        try {
            final IAccessor accessor = cache.getAccessor(null);
            // caches normally refuse null keys; if an implementation chooses to return null that is
            // still an acceptable outcome - anything else is not.
            assertNull("Expected null or an exception for a null key, but got " + accessor, accessor);
        } catch (final Exception e) {
            assertNotNull(e); // expected: null keys are not supported
        }
    }

    @Test
    public void testGetAccessorWithNonMatchingAccessorType() {
        final Property property = new Property();
        try {
            final IAccessor accessor = cache.getAccessor(property, ICodeSystemAccessor.class);
            assertNull("Expected null or an exception when the requested accessor type does not fit, "
                    + "but got " + accessor, accessor);
        } catch (final Exception e) {
            assertNotNull(e); // expected: the requested type cannot be satisfied
        }
    }

    @Test
    public void testLoadedAccessorsAreUsableAfterLookup() {
        final StructureDefinition structureDefinition = new StructureDefinition();
        final IAccessor accessor = cache.getAccessor(structureDefinition);
        assertNotNull(accessor);
        assertTrue(accessor instanceof StructureDefinitionAccessorR4);
        // the very same instance must be handed out again
        assertSame(accessor, cache.getAccessor(structureDefinition));
    }
}
