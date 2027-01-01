/*
 * JUnit 4 test cases for de.fhlintstone.accessors.AccessorCacheR4
 *
 * Scope:
 *   - public AccessorCacheR4()
 *   - public IAccessor getAccessor(Object)                       (inherited)
 *   - public <T extends IAccessor> T getAccessor(Object, Class<T>) (inherited)
 *   - protected CacheLoader<Object, IAccessor> provideCacheLoader()  (same-package seam)
 *
 * No mocks are used: real HAPI FHIR R4 model objects are fed into a real
 * AccessorCacheR4 and the produced accessor types are asserted.
 */
package de.fhlintstone.accessors;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.google.common.cache.CacheLoader;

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
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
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

import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.BackboneType;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.DomainResource;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.MetadataResource;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.ValueSet;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link AccessorCacheR4}.
 */
public class AccessorCacheR4Test {

    /** Fixture under test - a fresh cache for every test case. */
    private AccessorCacheR4 accessorCache;

    @Before
    public void setUp() {
        accessorCache = new AccessorCacheR4();
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Resolves {@code modelObject} through the cache and asserts that the resulting
     * accessor is an instance of {@code expectedAccessorType}.
     */
    private void assertResolvesTo(Object modelObject, Class<?> expectedAccessorType) {
        IAccessor accessor = accessorCache.getAccessor(modelObject);
        assertNotNull("The cache returned no accessor for " + modelObject.getClass().getName(), accessor);
        assertTrue(modelObject.getClass().getName() + " must be resolved to " + expectedAccessorType.getName()
                + " but was resolved to " + accessor.getClass().getName(),
                expectedAccessorType.isInstance(accessor));
    }

    /**
     * Resolves {@code modelObject}, asserts the accessor type and returns the narrowed accessor.
     */
    private <T extends IAccessor> T resolveAs(Object modelObject, Class<T> expectedAccessorType) {
        assertResolvesTo(modelObject, expectedAccessorType);
        return expectedAccessorType.cast(accessorCache.getAccessor(modelObject));
    }

    // ------------------------------------------------------------------
    // 1) constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAnIndependentCacheInstance() {
        AccessorCacheR4 cache = new AccessorCacheR4();

        assertNotNull("The constructor must produce an instance", cache);
        assertTrue("AccessorCacheR4 must be an AccessorCache", cache instanceof AccessorCache);
        assertTrue("AccessorCacheR4 must be an IAccessorCache", cache instanceof IAccessorCache);

        AccessorCacheR4 otherCache = new AccessorCacheR4();
        assertNotNull("A second instance must be created independently", otherCache);
        assertNotSame("Each construction must yield its own cache instance", cache, otherCache);
    }

    // ------------------------------------------------------------------
    // 2) getAccessor(Object) - typical use cases (every dispatch arm)
    // ------------------------------------------------------------------

    @Test
    public void testGetAccessorResolvesEverySupportedModelTypeToItsOwnAccessor() {
        // -- resources -------------------------------------------------------------
        assertResolvesTo(new Property(), PropertyAccessorR4.class);
        assertResolvesTo(new CodeSystem(), CodeSystemAccessorR4.class);
        assertResolvesTo(new StructureDefinition(), StructureDefinitionAccessorR4.class);
        assertResolvesTo(new ValueSet(), ValueSetAccessorR4.class);
        assertResolvesTo(new MetadataResource(), MetadataResourceAccessorR4.class);
        assertResolvesTo(new DomainResource(), DomainResourceAccessorR4.class);
        assertResolvesTo(new Resource(), ResourceAccessorR4.class);

        // -- components -----------------------------------------------------------
        assertResolvesTo(new CodeSystem.ConceptDefinitionComponent(),
                ConceptDefinitionComponentAccessorR4.class);
        assertResolvesTo(new CodeSystem.ConceptPropertyComponent(), ConceptPropertyComponentAccessorR4.class);
        assertResolvesTo(new ValueSet.ConceptReferenceComponent(), ConceptReferenceComponentAccessorR4.class);
        assertResolvesTo(new ValueSet.ConceptSetComponent(), ConceptSetComponentAccessorR4.class);
        assertResolvesTo(new ValueSet.ConceptSetFilterComponent(), ConceptSetFilterComponentAccessorR4.class);
        assertResolvesTo(new StructureDefinition.StructureDefinitionDifferentialComponent(),
                StructureDefinitionDifferentialComponentAccessorR4.class);
        assertResolvesTo(new StructureDefinition.StructureDefinitionSnapshotComponent(),
                StructureDefinitionSnapshotComponentAccessorR4.class);
        assertResolvesTo(new ValueSet.ValueSetComposeComponent(), ValueSetComposeComponentAccessorR4.class);

        // -- structures / elements -------------------------------------------------
        assertResolvesTo(new BackboneElement(), BackboneElementAccessorR4.class);
        assertResolvesTo(new ElementDefinition(), ElementDefinitionAccessorR4.class);
        assertResolvesTo(new ElementDefinition.ElementDefinitionBindingComponent(),
                ElementDefinitionBindingComponentAccessorR4.class);
        assertResolvesTo(new ElementDefinition.TypeRefComponent(), ElementTypeRefComponentAccessorR4.class);

        // -- data types ------------------------------------------------------------
        assertResolvesTo(new BackboneType(), BackboneTypeAccessorR4.class);
        assertResolvesTo(new Extension(), ExtensionAccessorR4.class);
        assertResolvesTo(new CanonicalType(), CanonicalTypeAccessorR4.class);
        assertResolvesTo(new UriType(), UriTypeAccessorR4.class);
        assertResolvesTo(new StringType(), PrimitiveTypeAccessorR4.class);
        assertResolvesTo(new Identifier(), TypeAccessorR4.class);

        // -- roots -----------------------------------------------------------------
        assertResolvesTo(new Element(), ElementAccessorR4.class);
        assertResolvesTo(new Base(), BaseAccessorR4.class);
    }

    @Test
    public void testGetAccessorNeverReturnsNullForASupportedModelObject() {
        IAccessor accessor = accessorCache.getAccessor(new CodeSystem());

        assertNotNull("A supported model object must always yield an accessor", accessor);
        assertTrue(accessor instanceof IAccessor);
    }

    // ------------------------------------------------------------------
    // 3) getAccessor(Object, Class<T>) - typed lookup
    // ------------------------------------------------------------------

    @Test
    public void testTypedLookupReturnsTheRequestedAccessorType() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("typedLookup");

        CodeSystemAccessorR4 typedAccessor = accessorCache.getAccessor(codeSystem, CodeSystemAccessorR4.class);

        assertNotNull("The typed lookup must return an accessor", typedAccessor);
        assertEquals("The typed lookup must return exactly the requested accessor type",
                CodeSystemAccessorR4.class, typedAccessor.getClass());
        assertEquals(Optional.of("typedLookup"), typedAccessor.getName());
    }

    @Test
    public void testTypedLookupAcceptsTheSuperTypeIAccessor() {
        ValueSet valueSet = new ValueSet();

        IAccessor accessor = accessorCache.getAccessor(valueSet, IAccessor.class);

        assertNotNull(accessor);
        assertTrue("The typed lookup must honour the requested (wider) type",
                accessor instanceof ValueSetAccessorR4);
    }

    // ------------------------------------------------------------------
    // 4) provideCacheLoader() - the dispatch seam
    // ------------------------------------------------------------------

    @Test
    public void testProvideCacheLoaderSuppliesAWorkingLoader() throws Exception {
        CacheLoader<Object, IAccessor> loader = accessorCache.provideCacheLoader();

        assertNotNull("provideCacheLoader() must return a cache loader", loader);

        IAccessor loaded = loader.load(new CodeSystem());
        assertNotNull("The loader must produce an accessor", loaded);
        assertTrue("The loader must produce the R4 code system accessor",
                loaded instanceof CodeSystemAccessorR4);

        IAccessor loadedProperty = loader.load(new Property());
        assertNotNull(loadedProperty);
        assertTrue(loadedProperty instanceof PropertyAccessorR4);
    }

    // ------------------------------------------------------------------
    // 5) error scenarios - unsupported keys
    // ------------------------------------------------------------------

    @Test
    public void testCacheLoaderRejectsKeysItCannotHandle() throws Exception {
        CacheLoader<Object, IAccessor> loader = accessorCache.provideCacheLoader();

        assertLoaderRejects(loader, new Object());
        assertLoaderRejects(loader, "not a FHIR model object");
        assertLoaderRejects(loader, Integer.valueOf(42));
    }

    @Test
    public void testAFailedLoadDoesNotPreventLaterSuccessfulLoads() throws Exception {
        CacheLoader<Object, IAccessor> loader = accessorCache.provideCacheLoader();

        try {
            loader.load(new Object());
            fail("An unsupported key must be rejected with " + UnsupportedTypeException.class.getName());
        } catch (UnsupportedTypeException expected) {
            assertNotNull("The raised exception must carry information", expected);
        }

        IAccessor accessor = loader.load(new StructureDefinition());
        assertNotNull("The loader must still work after a rejected key", accessor);
        assertTrue(accessor instanceof StructureDefinitionAccessorR4);
    }

    private void assertLoaderRejects(CacheLoader<Object, IAccessor> loader, Object key) throws Exception {
        try {
            IAccessor result = loader.load(key);
            fail("Loading '" + key + "' (" + key.getClass().getName() + ") must fail with "
                    + UnsupportedTypeException.class.getName() + " but returned " + result);
        } catch (UnsupportedTypeException expected) {
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------
    // 6) edge cases - type hierarchy / most specific arm wins
    // ------------------------------------------------------------------

    @Test
    public void testMostSpecificModelTypeWinsOverItsSuperTypes() {
        StructureDefinition structureDefinition = new StructureDefinition();
        IAccessor structureDefinitionAccessor = accessorCache.getAccessor(structureDefinition);

        assertTrue(structureDefinitionAccessor instanceof StructureDefinitionAccessorR4);
        assertTrue("The accessor must stay assignable along the R4 resource chain",
                structureDefinitionAccessor instanceof MetadataResourceAccessorR4);
        assertTrue(structureDefinitionAccessor instanceof DomainResourceAccessorR4);
        assertTrue(structureDefinitionAccessor instanceof ResourceAccessorR4);
        assertTrue(structureDefinitionAccessor instanceof BaseAccessorR4);

        ElementDefinition elementDefinition = new ElementDefinition();
        IAccessor elementDefinitionAccessor = accessorCache.getAccessor(elementDefinition);

        assertTrue(elementDefinitionAccessor instanceof ElementDefinitionAccessorR4);
        assertTrue("ElementDefinition is a BackboneType", elementDefinitionAccessor instanceof BackboneTypeAccessorR4);
        assertTrue("ElementDefinition is an Element", elementDefinitionAccessor instanceof ElementAccessorR4);
        assertTrue(elementDefinitionAccessor instanceof BaseAccessorR4);

        CanonicalType canonicalType = new CanonicalType();
        IAccessor canonicalTypeAccessor = accessorCache.getAccessor(canonicalType);

        assertTrue(canonicalTypeAccessor instanceof CanonicalTypeAccessorR4);
        assertTrue("CanonicalType is a UriType", canonicalTypeAccessor instanceof UriTypeAccessorR4);
        assertTrue("CanonicalType is a PrimitiveType", canonicalTypeAccessor instanceof PrimitiveTypeAccessorR4);
        assertTrue("CanonicalType is a Type", canonicalTypeAccessor instanceof TypeAccessorR4);

        // Property is an Element too, but must never fall through to the Element arm.
        IAccessor propertyAccessor = accessorCache.getAccessor(new Property());
        assertTrue(propertyAccessor instanceof PropertyAccessorR4);
        assertFalse("Property must not degrade to the generic Element accessor",
                propertyAccessor instanceof ElementAccessorR4 && !(propertyAccessor instanceof PropertyAccessorR4));
    }

    @Test
    public void testDataTypeArmsAreSelectedBySpecificity() {
        // UriType must not be served by the generic primitive accessor
        IAccessor uriTypeAccessor = accessorCache.getAccessor(new UriType());
        assertTrue(uriTypeAccessor instanceof UriTypeAccessorR4);
        assertTrue(uriTypeAccessor instanceof PrimitiveTypeAccessorR4);

        // An ordinary (non primitive, non canonical, non uri) data type falls back to Type
        IAccessor identifierAccessor = accessorCache.getAccessor(new Identifier());
        assertTrue(identifierAccessor instanceof TypeAccessorR4);
        assertFalse("Identifier is not a primitive type", identifierAccessor instanceof PrimitiveTypeAccessorR4);

        // Extension is a Type but has its own accessor
        IAccessor extensionAccessor = accessorCache.getAccessor(new Extension());
        assertTrue(extensionAccessor instanceof ExtensionAccessorR4);
        assertTrue(extensionAccessor instanceof TypeAccessorR4);
    }

    // ------------------------------------------------------------------
    // 7) edge cases - empty models and populated models
    // ------------------------------------------------------------------

    @Test
    public void testEmptyModelsStillProduceUsableAccessors() {
        StructureDefinition structureDefinition = new StructureDefinition();
        StructureDefinitionAccessorR4 structureDefinitionAccessor =
                resolveAs(structureDefinition, StructureDefinitionAccessorR4.class);

        assertFalse("An empty model must report no name", structureDefinitionAccessor.getName().isPresent());
        assertFalse("An empty model must report no url", structureDefinitionAccessor.getUrl().isPresent());
        assertFalse("An empty model must report no snapshot", structureDefinitionAccessor.getSnapshot().isPresent());
        assertFalse("An empty model must report no differential",
                structureDefinitionAccessor.getDifferential().isPresent());

        ValueSet valueSet = new ValueSet();
        ValueSetAccessorR4 valueSetAccessor = resolveAs(valueSet, ValueSetAccessorR4.class);
        assertFalse(valueSetAccessor.getName().isPresent());
        assertFalse(valueSetAccessor.getCompose().isPresent());
    }

    @Test
    public void testAccessorExposesTheWrappedModelData() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("hl7TestCodeSystem");
        codeSystem.setUrl("http://hl7.org/fhir/TestCodeSystem");

        CodeSystemAccessorR4 accessor = resolveAs(codeSystem, CodeSystemAccessorR4.class);

        assertEquals(Optional.of("hl7TestCodeSystem"), accessor.getName());
        assertEquals(Optional.of("http://hl7.org/fhir/TestCodeSystem"), accessor.getUrl());
        assertTrue("A freshly created code system carries no concepts", accessor.getConcept().isEmpty());
    }

    @Test
    public void testNestedComponentsAreAccessibleThroughTheParentAccessor() {
        CodeSystem codeSystem = new CodeSystem();
        CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent();
        concept.setCode("observed");
        concept.setDisplay("Observed");
        codeSystem.addConcept(concept);

        CodeSystemAccessorR4 codeSystemAccessor = resolveAs(codeSystem, CodeSystemAccessorR4.class);

        assertEquals("The parent accessor must expose the single concept", 1, codeSystemAccessor.getConcept().size());

        IConceptDefinitionComponentAccessor conceptAccessor = codeSystemAccessor.getConcept().get(0);
        assertNotNull(conceptAccessor);
        assertTrue("Nested concepts must be exposed through the R4 accessor",
                conceptAccessor instanceof ConceptDefinitionComponentAccessorR4);
        assertEquals(Optional.of("observed"), conceptAccessor.getCode());
        assertEquals(Optional.of("Observed"), conceptAccessor.getDisplay());
        assertTrue(conceptAccessor.getProperty().isEmpty());
        assertTrue(conceptAccessor.getChildConcept().isEmpty());
    }

    // ------------------------------------------------------------------
    // 8) edge cases - independence, repetition, concurrency
    // ------------------------------------------------------------------

    @Test
    public void testDistinctInstancesOfTheSameModelTypeAreHandledIndependently() {
        CodeSystem first = new CodeSystem();
        first.setName("first");
        CodeSystem second = new CodeSystem();
        second.setName("second");

        CodeSystemAccessorR4 firstAccessor = resolveAs(first, CodeSystemAccessorR4.class);
        CodeSystemAccessorR4 secondAccessor = resolveAs(second, CodeSystemAccessorR4.class);

        assertEquals(Optional.of("first"), firstAccessor.getName());
        assertEquals(Optional.of("second"), secondAccessor.getName());
    }

    @Test
    public void testRepeatedLookupsKeepReturningUsableAccessors() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("stable");

        for (int i = 0; i < 3; i++) {
            CodeSystemAccessorR4 accessor = resolveAs(codeSystem, CodeSystemAccessorR4.class);
            assertEquals("Every lookup must return a working accessor", Optional.of("stable"), accessor.getName());
        }
    }

    @Test
    public void testConcurrentLookupsResolveCorrectly() throws Exception {
        final int workerCount = 8;
        ExecutorService executor = Executors.newFixedThreadPool(workerCount);
        try {
            List<Future<Class<?>>> results = new ArrayList<>();
            for (int i = 0; i < workerCount; i++) {
                Callable<Class<?>> task = () -> accessorCache.getAccessor(new CodeSystem()).getClass();
                results.add(executor.submit(task));
            }
            for (Future<Class<?>> result : results) {
                assertEquals("Concurrent lookups must resolve to the R4 code system accessor",
                        CodeSystemAccessorR4.class, result.get());
            }
        } finally {
            executor.shutdownNow();
        }
    }
}
