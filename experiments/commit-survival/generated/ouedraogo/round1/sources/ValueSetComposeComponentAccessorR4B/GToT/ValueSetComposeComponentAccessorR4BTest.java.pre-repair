package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive JUnit 4 test suite for {@link ValueSetComposeComponentAccessorR4B}.
 *
 * <p>Covers the constructor, {@code getInclude()} and {@code getExclude()} plus the
 * Lombok generated {@code equals}/{@code hashCode}, including typical use cases,
 * boundary conditions and error scenarios.</p>
 *
 * <p>No library interface is mocked: {@link IAccessorCache} is realised by a small
 * hand written test fixture ({@link RecordingAccessorCache}) that records the
 * interactions made by the class under test.</p>
 */
public class ValueSetComposeComponentAccessorR4BTest {

    private static final String SYSTEM_SCT = "http://snomed.info/sct";
    private static final String SYSTEM_LOINC = "http://loinc.org";

    private RecordingAccessorCache cache;
    private ValueSet.ValueSetComposeComponent composeComponent;
    private ValueSetComposeComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = new RecordingAccessorCache();
        composeComponent = new ValueSet.ValueSetComposeComponent();
        accessor = new ValueSetComposeComponentAccessorR4B(cache, composeComponent);
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorProducesAccessorImplementingAllExpectedInterfaces() {
        assertNotNull(accessor);
        assertTrue("must implement IValueSetComposeComponentAccessor",
                accessor instanceof IValueSetComposeComponentAccessor);
        assertTrue("must implement IBackboneElementAccessor",
                accessor instanceof IBackboneElementAccessor);
        assertTrue("must implement IElementAccessor",
                accessor instanceof IElementAccessor);
        assertTrue("must implement IBaseAccessor",
                accessor instanceof IBaseAccessor);
        assertTrue("must implement IAccessor",
                accessor instanceof IAccessor);
    }

    @Test
    public void testConstructorResultIsUsableThroughTheInterfaceView() {
        composeComponent.addInclude(newConceptSet(SYSTEM_SCT));
        composeComponent.addExclude(newConceptSet(SYSTEM_LOINC));

        IValueSetComposeComponentAccessor interfaceView = accessor;

        assertThat(interfaceView.getInclude(), hasSize(1));
        assertThat(interfaceView.getExclude(), hasSize(1));
    }

    // ------------------------------------------------------------------
    // getInclude() - typical use cases
    // ------------------------------------------------------------------

    @Test
    public void testGetIncludeIsEmptyForAFreshComposeComponent() {
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        assertNotNull("getInclude() must never return null", includes);
        assertTrue(includes.isEmpty());
        assertThat(includes, hasSize(0));
        assertThat("an empty compose component must not consult the cache",
                cache.getRequestedModelObjects(), hasSize(0));
    }

    @Test
    public void testGetIncludeMapsEachIncludeComponentToAnAccessor() {
        ValueSet.ConceptSetComponent first = newConceptSet(SYSTEM_SCT);
        ValueSet.ConceptSetComponent second = newConceptSet(SYSTEM_LOINC);
        composeComponent.addInclude(first);
        composeComponent.addInclude(second);

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        assertThat(includes, hasSize(2));

        List<Object> requestedObjects = cache.getRequestedModelObjects();
        assertThat(requestedObjects, hasSize(2));
        assertSame("first include must be forwarded to the cache", first, requestedObjects.get(0));
        assertSame("second include must be forwarded to the cache", second, requestedObjects.get(1));

        List<Class<? extends IAccessor>> requestedTypes = cache.getRequestedAccessorTypes();
        assertThat(requestedTypes, hasSize(2));
        assertSame(IConceptSetComponentAccessor.class, requestedTypes.get(0));
        assertSame(IConceptSetComponentAccessor.class, requestedTypes.get(1));
    }

    @Test
    public void testGetIncludePreservesOrderForManyComponents() {
        List<ValueSet.ConceptSetComponent> created = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            ValueSet.ConceptSetComponent conceptSet = newConceptSet("http://example.com/system-" + i);
            created.add(conceptSet);
            composeComponent.addInclude(conceptSet);
        }

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();
        assertThat(includes, hasSize(50));

        List<Object> requestedObjects = cache.getRequestedModelObjects();
        assertThat(requestedObjects, hasSize(50));
        for (int i = 0; i < 50; i++) {
            assertSame("include #" + i + " must keep its position", created.get(i), requestedObjects.get(i));
        }
    }

    // ------------------------------------------------------------------
    // getExclude() - typical use cases
    // ------------------------------------------------------------------

    @Test
    public void testGetExcludeIsEmptyForAFreshComposeComponent() {
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertNotNull("getExclude() must never return null", excludes);
        assertTrue(excludes.isEmpty());
        assertThat(excludes, hasSize(0));
        assertThat("an empty compose component must not consult the cache",
                cache.getRequestedModelObjects(), hasSize(0));
    }

    @Test
    public void testGetExcludeMapsEachExcludeComponentToAnAccessor() {
        ValueSet.ConceptSetComponent first = newConceptSet(SYSTEM_LOINC);
        ValueSet.ConceptSetComponent second = newConceptSet(SYSTEM_SCT);
        composeComponent.addExclude(first);
        composeComponent.addExclude(second);

        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertThat(excludes, hasSize(2));

        List<Object> requestedObjects = cache.getRequestedModelObjects();
        assertThat(requestedObjects, hasSize(2));
        assertSame(first, requestedObjects.get(0));
        assertSame(second, requestedObjects.get(1));

        List<Class<? extends IAccessor>> requestedTypes = cache.getRequestedAccessorTypes();
        assertThat(requestedTypes, hasSize(2));
        assertSame(IConceptSetComponentAccessor.class, requestedTypes.get(0));
        assertSame(IConceptSetComponentAccessor.class, requestedTypes.get(1));
    }

    // ------------------------------------------------------------------
    // Interaction between include / exclude
    // ------------------------------------------------------------------

    @Test
    public void testGetIncludeAndExcludeDoNotInterfere() {
        ValueSet.ConceptSetComponent include = newConceptSet("http://example.com/include");
        ValueSet.ConceptSetComponent exclude = newConceptSet("http://example.com/exclude");
        composeComponent.addInclude(include);
        composeComponent.addExclude(exclude);

        assertThat(accessor.getInclude(), hasSize(1));
        assertThat(accessor.getExclude(), hasSize(1));

        List<Object> requestedObjects = cache.getRequestedModelObjects();
        assertThat(requestedObjects, hasSize(2));
        assertSame("getInclude() must only forward include components",
                include, requestedObjects.get(0));
        assertSame("getExclude() must only forward exclude components",
                exclude, requestedObjects.get(1));
    }

    // ------------------------------------------------------------------
    // Edge cases
    // ------------------------------------------------------------------

    @Test
    public void testGetIncludeReflectsChangesAppliedAfterConstruction() {
        assertThat(accessor.getInclude(), hasSize(0));

        composeComponent.addInclude(newConceptSet("http://example.com/a"));
        composeComponent.addInclude(newConceptSet("http://example.com/b"));
        assertThat("the accessor must see later additions", accessor.getInclude(), hasSize(2));

        composeComponent.getInclude().remove(0);
        assertThat("the accessor must see later removals", accessor.getInclude(), hasSize(1));
    }

    @Test
    public void testGetExcludeReflectsChangesAppliedAfterConstruction() {
        assertThat(accessor.getExclude(), hasSize(0));

        composeComponent.addExclude(newConceptSet("http://example.com/a"));
        assertThat(accessor.getExclude(), hasSize(1));

        composeComponent.getExclude().clear();
        assertThat(accessor.getExclude(), hasSize(0));
    }

    @Test
    public void testGetIncludeReturnsAnImmutableList() {
        composeComponent.addInclude(newConceptSet(SYSTEM_SCT));

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();
        try {
            includes.add(null);
            fail("expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected - Guava ImmutableList refuses modification
        }

        assertThat("the failed mutation must not change the list", includes, hasSize(1));
    }

    @Test
    public void testGetExcludeReturnsAnImmutableList() {
        composeComponent.addExclude(newConceptSet(SYSTEM_LOINC));

        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();
        try {
            excludes.remove(0);
            fail("expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        assertThat(excludes, hasSize(1));
    }

    @Test
    public void testGetIncludeIsRepeatableAndStateless() {
        ValueSet.ConceptSetComponent include = newConceptSet(SYSTEM_SCT);
        composeComponent.addInclude(include);

        ImmutableList<IConceptSetComponentAccessor> firstCall = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> secondCall = accessor.getInclude();

        assertThat(firstCall, hasSize(1));
        assertThat(secondCall, hasSize(1));
        assertEquals("repeated calls must yield equivalent results", firstCall, secondCall);

        List<Object> requestedObjects = cache.getRequestedModelObjects();
        assertThat("the cache must be consulted once per invocation", requestedObjects, hasSize(2));
        assertSame(include, requestedObjects.get(0));
        assertSame(include, requestedObjects.get(1));
    }

    // ------------------------------------------------------------------
    // Error scenarios
    // ------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testGetIncludeWithNullComposeComponentThrowsNullPointerException() {
        ValueSetComposeComponentAccessorR4B broken =
                new ValueSetComposeComponentAccessorR4B(cache, null);
        broken.getInclude();
    }

    @Test(expected = NullPointerException.class)
    public void testGetExcludeWithNullComposeComponentThrowsNullPointerException() {
        ValueSetComposeComponentAccessorR4B broken =
                new ValueSetComposeComponentAccessorR4B(cache, null);
        broken.getExclude();
    }

    @Test
    public void testGetIncludePropagatesCacheFailures() {
        composeComponent.addInclude(newConceptSet(SYSTEM_SCT));
        cache.failWith(new IllegalStateException("cache failure"));

        try {
            accessor.getInclude();
            fail("expected the cache failure to propagate");
        } catch (IllegalStateException expected) {
            assertEquals("cache failure", expected.getMessage());
        }
    }

    @Test
    public void testGetExcludePropagatesCacheFailures() {
        composeComponent.addExclude(newConceptSet(SYSTEM_LOINC));
        cache.failWith(new IllegalArgumentException("unknown model object"));

        try {
            accessor.getExclude();
            fail("expected the cache failure to propagate");
        } catch (IllegalArgumentException expected) {
            assertEquals("unknown model object", expected.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Generated equals()/hashCode() (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeContractBasics() {
        ValueSetComposeComponentAccessorR4B same = accessor;

        assertEquals("reflexivity", accessor, same);
        assertEquals("stable hash code", accessor.hashCode(), accessor.hashCode());
        assertNotEquals("must not be equal to null", accessor, null);
        assertNotEquals("must not be equal to a foreign object", accessor, new Object());
    }

    // ------------------------------------------------------------------
    // Fixtures / helpers
    // ------------------------------------------------------------------

    private static ValueSet.ConceptSetComponent newConceptSet(String system) {
        ValueSet.ConceptSetComponent conceptSet = new ValueSet.ConceptSetComponent();
        conceptSet.setSystem(system);
        return conceptSet;
    }

    /**
     * Hand written {@link IAccessorCache} test fixture (no mocking framework involved).
     * Records every requested model object and accessor type and optionally simulates
     * cache failures.
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private final List<Object> requestedModelObjects = new ArrayList<>();
        private final List<Class<? extends IAccessor>> requestedAccessorTypes = new ArrayList<>();

        private RuntimeException failure;

        void failWith(RuntimeException failure) {
            this.failure = failure;
        }

        List<Object> getRequestedModelObjects() {
            return requestedModelObjects;
        }

        List<Class<? extends IAccessor>> getRequestedAccessorTypes() {
            return requestedAccessorTypes;
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            requestedModelObjects.add(modelObject);
            if (failure != null) {
                throw failure;
            }
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            requestedModelObjects.add(modelObject);
            requestedAccessorTypes.add(accessorType);
            if (failure != null) {
                throw failure;
            }
            return null;
        }
    }
}
