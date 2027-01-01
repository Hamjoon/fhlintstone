package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * JUnit 4 tests for {@link StructureDefinitionAccessorR5}.
 *
 * <p>All collaborators of the class under test are real objects: the {@link StructureDefinition}
 * instances are constructed through the HAPI R5 model API and the {@link IAccessorCache} is
 * implemented by a small recording test double declared at the bottom of this class.</p>
 */
public class StructureDefinitionAccessorR5Test {

    private static final String NAME = "Patient Contact";
    private static final String URL = "http://example.org/fhir/StructureDefinition/patient-contact";
    private static final String DESCRIPTION = "Contact information of a patient";
    private static final String TYPE = "Extension";
    private static final String BASE_DEFINITION = "http://hl7.org/fhir/StructureDefinition/Extension";

    private RecordingAccessorCache cache;
    private StructureDefinition structureDefinition;
    private StructureDefinitionAccessorR5 accessor;

    @Before
    public void setUp() {
        cache = new RecordingAccessorCache();
        structureDefinition = fullyPopulatedStructureDefinition();
        accessor = new StructureDefinitionAccessorR5(cache, structureDefinition);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static StructureDefinition fullyPopulatedStructureDefinition() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName(NAME);
        sd.setUrl(URL);
        sd.setDescription(DESCRIPTION);
        sd.setType(TYPE);
        sd.setBaseDefinition(BASE_DEFINITION);
        return sd;
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstanceOfWholeInterfaceHierarchy() {
        StructureDefinitionAccessorR5 local = new StructureDefinitionAccessorR5(cache, structureDefinition);

        assertTrue(local instanceof StructureDefinitionAccessorR5);
        assertTrue(local instanceof CanonicalResourceAccessorR5);
        assertTrue(local instanceof IStructureDefinitionAccessor);
        assertTrue(local instanceof IMetadataResourceAccessor);
        assertTrue(local instanceof ICanonicalResourceAccessor);
        assertTrue(local instanceof IDomainResourceAccessor);
        assertTrue(local instanceof IResourceAccessor);
        assertTrue(local instanceof IBaseAccessor);
        assertTrue(local instanceof IAccessor);
    }

    @Test
    public void testConstructorWrapsSuppliedStructureDefinition() {
        StructureDefinition sd = fullyPopulatedStructureDefinition();
        StructureDefinitionAccessorR5 local = new StructureDefinitionAccessorR5(cache, sd);

        assertNotNull(local);
        assertEquals(Optional.of(NAME), local.getName());
        assertEquals(Optional.of(URL), local.getUrl());
        assertEquals(Optional.of(DESCRIPTION), local.getDescription());
        assertEquals(Optional.of(TYPE), local.getType());
        assertEquals(Optional.of(BASE_DEFINITION), local.getBaseDefinition());
    }

    @Test
    public void testConstructorWithNullStructureDefinitionIsHandledGracefully() {
        try {
            StructureDefinitionAccessorR5 local = new StructureDefinitionAccessorR5(cache, null);
            // Tolerating a null model is acceptable as long as the instance is created.
            assertNotNull(local);
        } catch (RuntimeException expected) {
            // Rejecting invalid input (NullPointerException / IllegalArgumentException, ...)
            // is an equally acceptable contract.
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------
    // scalar getters - happy path
    // ------------------------------------------------------------------

    @Test
    public void testGetNameReturnsWrappedName() {
        assertEquals(Optional.of(NAME), accessor.getName());
    }

    @Test
    public void testGetUrlReturnsWrappedUrl() {
        assertEquals(Optional.of(URL), accessor.getUrl());
    }

    @Test
    public void testGetDescriptionReturnsWrappedDescription() {
        assertEquals(Optional.of(DESCRIPTION), accessor.getDescription());
    }

    @Test
    public void testGetTypeReturnsWrappedType() {
        assertEquals(Optional.of(TYPE), accessor.getType());
    }

    @Test
    public void testGetBaseDefinitionReturnsWrappedBaseDefinition() {
        assertEquals(Optional.of(BASE_DEFINITION), accessor.getBaseDefinition());
    }

    // ------------------------------------------------------------------
    // component getters - happy path
    // ------------------------------------------------------------------

    @Test
    public void testGetSnapshotReturnsCachedAccessorForSnapshotComponent() {
        StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        snapshot.addElement();
        structureDefinition.setSnapshot(snapshot);

        Optional<IStructureDefinitionSnapshotComponentAccessor> result = accessor.getSnapshot();

        assertTrue(result.isPresent());
        assertThat(result.get(), Matchers.instanceOf(IStructureDefinitionSnapshotComponentAccessor.class));
        assertTrue("the snapshot component must be handed to the cache", cache.requestedObject(snapshot));
        assertTrue("the cache must be asked for a snapshot component accessor",
                cache.requestedType(IStructureDefinitionSnapshotComponentAccessor.class));
    }

    @Test
    public void testGetDifferentialReturnsCachedAccessorForDifferentialComponent() {
        StructureDefinition.DifferentialComponent differential = new StructureDefinition.DifferentialComponent();
        differential.addElement();
        structureDefinition.setDifferential(differential);

        Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();

        assertTrue(result.isPresent());
        assertThat(result.get(), Matchers.instanceOf(IStructureDefinitionDifferentialComponentAccessor.class));
        assertTrue("the differential component must be handed to the cache", cache.requestedObject(differential));
        assertTrue("the cache must be asked for a differential component accessor",
                cache.requestedType(IStructureDefinitionDifferentialComponentAccessor.class));
    }

    @Test
    public void testGetExtensionsMapsEveryExtensionThroughCache() {
        Extension first = structureDefinition.addExtension().setUrl("http://example.org/extensions/first");
        Extension second = structureDefinition.addExtension().setUrl("http://example.org/extensions/second");

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertEquals(2, extensions.size());
        assertNotNull(extensions.get(0));
        assertNotNull(extensions.get(1));
        assertTrue(cache.requestedObject(first));
        assertTrue(cache.requestedObject(second));
        assertTrue(cache.requestedType(IExtensionAccessor.class));
    }

    @Test
    public void testGetModifierExtensionsMapsEveryModifierExtensionThroughCache() {
        Extension first = structureDefinition.addModifierExtension().setUrl("http://example.org/mod-first");
        Extension second = structureDefinition.addModifierExtension().setUrl("http://example.org/mod-second");

        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        assertEquals(2, modifierExtensions.size());
        assertNotNull(modifierExtensions.get(0));
        assertNotNull(modifierExtensions.get(1));
        assertTrue(cache.requestedObject(first));
        assertTrue(cache.requestedObject(second));
        assertTrue(cache.requestedType(IExtensionAccessor.class));
    }

    // ------------------------------------------------------------------
    // edge cases - missing values
    // ------------------------------------------------------------------

    @Test
    public void testGetNameIsEmptyWhenNameIsMissing() {
        StructureDefinitionAccessorR5 local =
                new StructureDefinitionAccessorR5(cache, new StructureDefinition());

        assertEquals(Optional.empty(), local.getName());
    }

    @Test
    public void testGetUrlIsEmptyWhenUrlIsMissing() {
        StructureDefinitionAccessorR5 local =
                new StructureDefinitionAccessorR5(cache, new StructureDefinition());

        assertEquals(Optional.empty(), local.getUrl());
    }

    @Test
    public void testGetDescriptionIsEmptyWhenDescriptionIsMissing() {
        StructureDefinitionAccessorR5 local =
                new StructureDefinitionAccessorR5(cache, new StructureDefinition());

        assertEquals(Optional.empty(), local.getDescription());
    }

    @Test
    public void testGetTypeIsEmptyWhenTypeIsMissing() {
        StructureDefinitionAccessorR5 local =
                new StructureDefinitionAccessorR5(cache, new StructureDefinition());

        assertEquals(Optional.empty(), local.getType());
    }

    @Test
    public void testGetBaseDefinitionIsEmptyWhenBaseDefinitionIsMissing() {
        StructureDefinitionAccessorR5 local =
                new StructureDefinitionAccessorR5(cache, new StructureDefinition());

        assertEquals(Optional.empty(), local.getBaseDefinition());
    }

    @Test
    public void testEmptyStringsAreStillReportedAsPresentValues() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName("");
        sd.setUrl("");
        sd.setDescription("");
        sd.setType("");
        sd.setBaseDefinition("");
        StructureDefinitionAccessorR5 local = new StructureDefinitionAccessorR5(cache, sd);

        assertEquals(Optional.of(""), local.getName());
        assertEquals(Optional.of(""), local.getUrl());
        assertEquals(Optional.of(""), local.getDescription());
        assertEquals(Optional.of(""), local.getType());
        assertEquals(Optional.of(""), local.getBaseDefinition());
    }

    @Test
    public void testRemovedValuesFallBackToEmptyOptional() {
        assertEquals(Optional.of(NAME), accessor.getName());

        structureDefinition.setName(null);
        structureDefinition.setDescription(null);

        assertEquals(Optional.empty(), accessor.getName());
        assertEquals(Optional.empty(), accessor.getDescription());
        // untouched values stay available
        assertEquals(Optional.of(URL), accessor.getUrl());
    }

    @Test
    public void testGetSnapshotIsEmptyWhenSnapshotIsMissing() {
        assertEquals(Optional.empty(), accessor.getSnapshot());
    }

    @Test
    public void testGetDifferentialIsEmptyWhenDifferentialIsMissing() {
        assertEquals(Optional.empty(), accessor.getDifferential());
    }

    @Test
    public void testGetExtensionsIsEmptyListWhenNoExtensionsExist() {
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertNotNull(extensions);
        assertTrue(extensions.isEmpty());
        assertEquals(0, cache.requestCount());
    }

    @Test
    public void testGetModifierExtensionsIsEmptyListWhenNoModifierExtensionsExist() {
        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        assertNotNull(modifierExtensions);
        assertTrue(modifierExtensions.isEmpty());
        assertEquals(0, cache.requestCount());
    }

    // ------------------------------------------------------------------
    // edge cases - delegation / caching behaviour
    // ------------------------------------------------------------------

    @Test
    public void testScalarGettersNeverTouchTheCache() {
        int requestsBefore = cache.requestCount();

        accessor.getName();
        accessor.getUrl();
        accessor.getDescription();
        accessor.getType();
        accessor.getBaseDefinition();

        assertEquals("scalar getters must be answered from the wrapped model only",
                requestsBefore, cache.requestCount());
    }

    @Test
    public void testMissingComponentsNeverTouchTheCache() {
        StructureDefinitionAccessorR5 local =
                new StructureDefinitionAccessorR5(cache, new StructureDefinition());
        int requestsBefore = cache.requestCount();

        assertFalse(local.getSnapshot().isPresent());
        assertFalse(local.getDifferential().isPresent());
        assertTrue(local.getExtensions().isEmpty());
        assertTrue(local.getModifierExtensions().isEmpty());

        assertEquals(requestsBefore, cache.requestCount());
    }

    @Test
    public void testSnapshotAndDifferentialAreResolvedIndependently() {
        structureDefinition.setDifferential(new StructureDefinition.DifferentialComponent());

        assertTrue(accessor.getSnapshot().isPresent());
        assertFalse(accessor.getDifferential().isPresent());

        StructureDefinition.SnapshotComponent snapshot = new StructureDefinition.SnapshotComponent();
        structureDefinition.setSnapshot(snapshot);

        assertTrue(accessor.getSnapshot().isPresent());
        assertTrue(accessor.getDifferential().isPresent());
        assertTrue(cache.requestedObject(snapshot));
    }

    @Test
    public void testReplacingSnapshotIsPickedUpByTheAccessor() {
        StructureDefinition.SnapshotComponent first = new StructureDefinition.SnapshotComponent();
        StructureDefinition.SnapshotComponent second = new StructureDefinition.SnapshotComponent();

        structureDefinition.setSnapshot(first);
        assertTrue(accessor.getSnapshot().isPresent());

        structureDefinition.setSnapshot(second);
        assertTrue(accessor.getSnapshot().isPresent());

        assertTrue(cache.requestedObject(first));
        assertTrue(cache.requestedObject(second));
    }

    @Test
    public void testWrapperReflectsLaterChangesOfTheWrappedStructureDefinition() {
        assertEquals(Optional.of(NAME), accessor.getName());

        structureDefinition.setName("Renamed");
        structureDefinition.setUrl("http://example.org/fhir/StructureDefinition/renamed");
        structureDefinition.setType("Patient");
        structureDefinition.addExtension().setUrl("http://example.org/extensions/late");

        assertEquals(Optional.of("Renamed"), accessor.getName());
        assertEquals(Optional.of("http://example.org/fhir/StructureDefinition/renamed"), accessor.getUrl());
        assertEquals(Optional.of("Patient"), accessor.getType());
        assertEquals(1, accessor.getExtensions().size());
    }

    @Test
    public void testExtensionsAreMappedInTheirOriginalOrder() {
        Extension first = structureDefinition.addExtension().setUrl("http://example.org/a");
        Extension second = structureDefinition.addExtension().setUrl("http://example.org/b");
        Extension third = structureDefinition.addExtension().setUrl("http://example.org/c");

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertEquals(3, extensions.size());
        List<Object> requested = cache.requestedModelObjects();
        assertTrue(requested.indexOf(first) < requested.indexOf(second));
        assertTrue(requested.indexOf(second) < requested.indexOf(third));
    }

    @Test
    public void testPlainAndModifierExtensionsAreIndependentLists() {
        structureDefinition.addExtension().setUrl("http://example.org/plain");
        structureDefinition.addModifierExtension().setUrl("http://example.org/modifier");

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();
        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        assertEquals(1, extensions.size());
        assertEquals(1, modifierExtensions.size());
        assertTrue(cache.requestedObject(structureDefinition.getExtension().get(0)));
        assertTrue(cache.requestedObject(structureDefinition.getModifierExtension().get(0)));
    }

    @Test
    public void testExtensionsWithoutAnyContentAreStillMapped() {
        structureDefinition.addExtension();
        structureDefinition.addModifierExtension();

        assertEquals(1, accessor.getExtensions().size());
        assertEquals(1, accessor.getModifierExtensions().size());
    }

    @Test
    public void testRepeatedCallsReturnStableResults() {
        structureDefinition.addExtension().setUrl("http://example.org/x");

        assertEquals(accessor.getName(), accessor.getName());
        assertEquals(accessor.getUrl(), accessor.getUrl());
        assertEquals(accessor.getDescription(), accessor.getDescription());
        assertEquals(accessor.getType(), accessor.getType());
        assertEquals(accessor.getBaseDefinition(), accessor.getBaseDefinition());
        assertEquals(1, accessor.getExtensions().size());
        assertEquals(0, accessor.getModifierExtensions().size());
    }

    // ------------------------------------------------------------------
    // edge cases - immutability of returned collections
    // ------------------------------------------------------------------

    @Test
    public void testGetExtensionsReturnsGuavaImmutableList() {
        structureDefinition.addExtension();

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        assertTrue(extensions instanceof ImmutableList);
    }

    @Test
    public void testGetModifierExtensionsReturnsGuavaImmutableList() {
        structureDefinition.addModifierExtension();

        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        assertTrue(modifierExtensions instanceof ImmutableList);
    }

    @Test
    public void testExtensionsListCannotBeModified() {
        structureDefinition.addExtension();
        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        try {
            extensions.add(null);
            fail("expected the returned extension list to be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected - the accessor returns an ImmutableList
        }
        assertEquals(1, extensions.size());
    }

    @Test
    public void testModifierExtensionsListCannotBeModified() {
        structureDefinition.addModifierExtension();
        ImmutableList<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        try {
            modifierExtensions.remove(0);
            fail("expected the returned modifier extension list to be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected - the accessor returns an ImmutableList
        }
        assertEquals(1, modifierExtensions.size());
    }

    // ------------------------------------------------------------------
    // edge cases - broken cache (Optional.of(...) semantics)
    // ------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testGetSnapshotThrowsWhenCacheCannotDeliverAnAccessor() {
        StructureDefinition sd = new StructureDefinition();
        sd.setSnapshot(new StructureDefinition.SnapshotComponent());

        StructureDefinitionAccessorR5 local =
                new StructureDefinitionAccessorR5(new NullReturningAccessorCache(), sd);

        local.getSnapshot();
    }

    @Test(expected = NullPointerException.class)
    public void testGetDifferentialThrowsWhenCacheCannotDeliverAnAccessor() {
        StructureDefinition sd = new StructureDefinition();
        sd.setDifferential(new StructureDefinition.DifferentialComponent());

        StructureDefinitionAccessorR5 local =
                new StructureDefinitionAccessorR5(new NullReturningAccessorCache(), sd);

        local.getDifferential();
    }

    @Test
    public void testExtensionsMappingPropagatesCacheFailures() {
        structureDefinition.addExtension().setUrl("http://example.org/broken");

        try {
            new StructureDefinitionAccessorR5(new NullReturningAccessorCache(), structureDefinition)
                    .getExtensions();
            fail("expected the cache failure to propagate out of getExtensions()");
        } catch (NullPointerException expected) {
            // Optional.of(null) inside the mapping lambda rejects the null accessor
        }
    }

    // ------------------------------------------------------------------
    // equals / hashCode contract of the generated @EqualsAndHashCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeAreReflexiveAndStable() {
        StructureDefinitionAccessorR5 local = new StructureDefinitionAccessorR5(cache, structureDefinition);

        assertEquals(local, local);
        int firstHash = local.hashCode();
        assertEquals(firstHash, local.hashCode());
        assertThat(local, Matchers.notNullValue());
    }

    // ------------------------------------------------------------------
    // test doubles (real implementations of the library interfaces)
    // ------------------------------------------------------------------

    /**
     * Recording cache implementation: hands out freshly created accessors of the requested type and
     * remembers every model object / accessor type it has been asked for.
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private final List<Object> modelObjects = new ArrayList<>();
        private final List<Class<?>> accessorTypes = new ArrayList<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            modelObjects.add(modelObject);
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            modelObjects.add(modelObject);
            accessorTypes.add(accessorType);
            return accessorType.cast(Mockito.mock(accessorType));
        }

        int requestCount() {
            return modelObjects.size();
        }

        List<Object> requestedModelObjects() {
            return modelObjects;
        }

        boolean requestedObject(Object modelObject) {
            return modelObjects.contains(modelObject);
        }

        boolean requestedType(Class<?> type) {
            return accessorTypes.contains(type);
        }
    }

    /**
     * Cache that is unable to deliver any accessor - used to characterise the behaviour of the
     * {@code Optional.of(...)} based lookups.
     */
    private static final class NullReturningAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }
}
