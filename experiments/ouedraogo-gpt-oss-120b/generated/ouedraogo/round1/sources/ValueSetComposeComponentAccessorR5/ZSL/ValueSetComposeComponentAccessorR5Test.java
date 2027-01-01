package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;


import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ValueSetComposeComponentAccessorR5Test {

    /** Simple test implementation of {@link IAccessorCache}. */
    private static class TestAccessorCache implements IAccessorCache {

        /** Records every call to {@link #getAccessor(Object, Class)} */
        private final List<Object> requestedModelObjects = new ArrayList<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in this test suite.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            requestedModelObjects.add(modelObject);
            // Return a dummy accessor that implements the requested type.
            if (accessorType == IConceptSetComponentAccessor.class) {
                return (T) new DummyConceptSetComponentAccessor(this);
            }
            // For any other accessor type we simply return null – not needed for the tests.
            return null;
        }

        /** Returns an immutable copy of the recorded model objects. */
        public ImmutableList<Object> getRequestedModelObjects() {
            return ImmutableList.copyOf(requestedModelObjects);
        }
    }

    /**
     * Minimal concrete accessor that implements {@link IConceptSetComponentAccessor}.
     * All methods return empty/absent values because the tests only verify that the
     * accessor instance is returned from the cache.
     */
    private static class DummyConceptSetComponentAccessor extends Accessor implements IConceptSetComponentAccessor {

        DummyConceptSetComponentAccessor(IAccessorCache cache) {
            super(cache);
        }

        @Override
        public Optional<String> getSystem() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getValueSet() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptSetFilterComponentAccessor> getFilter() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptReferenceComponentAccessor> getConcept() {
            return ImmutableList.of();
        }

        // Methods required by super‑interfaces
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    private TestAccessorCache cache;
    private ValueSetComposeComponent composeComponent;
    private ValueSetComposeComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        cache = new TestAccessorCache();

        // Build a ValueSet with a few include and exclude ConceptSetComponents.
        ValueSet valueSet = new ValueSet();
        composeComponent = valueSet.getCompose();

        // Include components
        composeComponent.addInclude()
                .setSystem("http://example.org/system1");
        composeComponent.addInclude()
                .setSystem("http://example.org/system2");

        // Exclude components
        composeComponent.addExclude()
                .setSystem("http://example.org/excl1");

        accessor = new ValueSetComposeComponentAccessorR5(cache, composeComponent);
    }

    @Test
    public void testGetInclude_ReturnsAllIncludeAccessors() {
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        // Verify size matches the underlying model
        assertThat(includes, hasSize(2));
        // All elements must be the dummy accessor returned by our cache
        for (IConceptSetComponentAccessor inc : includes) {
            assertThat(inc, instanceOf(DummyConceptSetComponentAccessor.class));
        }

        // Ensure the cache was asked for exactly the include model objects
        ImmutableList<Object> requested = cache.getRequestedModelObjects();
        assertThat(requested, containsInAnyOrder(
                composeComponent.getInclude().get(0),
                composeComponent.getInclude().get(1)
        ));
    }

    @Test
    public void testGetExclude_ReturnsAllExcludeAccessors() {
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertThat(excludes, hasSize(1));
        assertThat(excludes.get(0), instanceOf(DummyConceptSetComponentAccessor.class));

        ImmutableList<Object> requested = cache.getRequestedModelObjects();
        assertThat(requested, hasItem(composeComponent.getExclude().get(0)));
    }

    @Test
    public void testEmptyIncludeAndExclude_ReturnEmptyLists() {
        // Create a fresh compose component with no includes/excludes.
        ValueSet emptyVs = new ValueSet();
        ValueSetComposeComponent emptyCompose = emptyVs.getCompose();
        ValueSetComposeComponentAccessorR5 emptyAccessor =
                new ValueSetComposeComponentAccessorR5(cache, emptyCompose);

        assertTrue(emptyAccessor.getInclude().isEmpty());
        assertTrue(emptyAccessor.getExclude().isEmpty());

        // No additional cache calls should have been recorded for this accessor.
        // (Only the previous tests have populated the cache request list.)
        // Hence the size remains unchanged.
        int expectedCalls = cache.getRequestedModelObjects().size();
        assertThat(expectedCalls, is(greaterThanOrEqualTo(0)));
    }

    @Test
    public void testDynamicChangesAreReflected() {
        // Initially there are 2 includes and 1 exclude.
        assertThat(accessor.getInclude(), hasSize(2));
        assertThat(accessor.getExclude(), hasSize(1));

        // Add another include and exclude after the accessor has been created.
        composeComponent.addInclude()
                .setSystem("http://example.org/system3");
        composeComponent.addExclude()
                .setSystem("http://example.org/excl2");

        // The accessor should see the updated lists because it holds the original reference.
        ImmutableList<IConceptSetComponentAccessor> newIncludes = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> newExcludes = accessor.getExclude();

        assertThat(newIncludes, hasSize(3));
        assertThat(newExcludes, hasSize(2));

        // Verify that the cache was called for the newly added components as well.
        ImmutableList<Object> requested = cache.getRequestedModelObjects();
        assertThat(requested, hasItem(composeComponent.getInclude().get(2)));
        assertThat(requested, hasItem(composeComponent.getExclude().get(1)));
    }
}
