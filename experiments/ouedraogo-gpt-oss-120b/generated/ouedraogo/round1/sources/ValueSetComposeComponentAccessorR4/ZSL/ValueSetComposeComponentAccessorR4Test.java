package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ValueSetComposeComponentAccessorR4Test {

    /** Simple stub implementation of {@link IConceptSetComponentAccessor}. */
    private static class DummyConceptSetComponentAccessor implements IConceptSetComponentAccessor {
        private final ValueSet.ConceptSetComponent delegate;

        DummyConceptSetComponentAccessor(ValueSet.ConceptSetComponent delegate) {
            this.delegate = delegate;
        }

        @Override
        public Optional<String> getSystem() {
            return Optional.ofNullable(delegate.getSystem());
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getValueSet() {
            return ImmutableList.of(); // not needed for these tests
        }

        @Override
        public ImmutableList<IConceptSetFilterComponentAccessor> getFilter() {
            return ImmutableList.of(); // not needed for these tests
        }

        @Override
        public ImmutableList<IConceptReferenceComponentAccessor> getConcept() {
            return ImmutableList.of(); // not needed for these tests
        }

        // The following methods are inherited from the accessor hierarchy.
        // They are not used in the current test suite, but we must provide
        // dummy implementations to satisfy the interface contracts.

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        @Override
        public String toString() {
            return "DummyConceptSetComponentAccessor{" + delegate + '}';
        }
    }

    /**
     * A very small {@link IAccessorCache} implementation that creates a
     * {@link DummyConceptSetComponentAccessor} for any {@link ValueSet.ConceptSetComponent}
     * passed to {@code getAccessor(Object, Class)} and records how many times it
     * has been invoked.
     */
    private static class RecordingAccessorCache implements IAccessorCache {
        private final AtomicInteger includeCalls = new AtomicInteger(0);
        private final AtomicInteger excludeCalls = new AtomicInteger(0);

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current tests.
            throw new UnsupportedOperationException("Not required for this test");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType != IConceptSetComponentAccessor.class) {
                throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
            }
            if (!(modelObject instanceof ValueSet.ConceptSetComponent)) {
                throw new IllegalArgumentException("Unsupported model object: " + modelObject);
            }
            // Count calls based on whether the component is part of include or exclude.
            // The test will reset counters before each verification.
            // We cannot know which list the component belongs to here,
            // so the test itself will inspect the counters after the call.
            // For simplicity we increment a single counter.
            includeCalls.incrementAndGet(); // reuse for both include/exclude
            return (T) new DummyConceptSetComponentAccessor((ValueSet.ConceptSetComponent) modelObject);
        }

        void resetCounters() {
            includeCalls.set(0);
            excludeCalls.set(0);
        }

        int getTotalCalls() {
            return includeCalls.get();
        }
    }

    private ValueSet valueSet;
    private ValueSet.ValueSetComposeComponent composeComponent;
    private RecordingAccessorCache cache;
    private ValueSetComposeComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        // Build a ValueSet with known include/exclude components.
        valueSet = new ValueSet();

        composeComponent = new ValueSet.ValueSetComposeComponent();

        // Include components
        ValueSet.ConceptSetComponent inc1 = new ValueSet.ConceptSetComponent();
        inc1.setSystem("http://example.org/system1");
        ValueSet.ConceptSetComponent inc2 = new ValueSet.ConceptSetComponent();
        inc2.setSystem("http://example.org/system2");
        composeComponent.addInclude(inc1);
        composeComponent.addInclude(inc2);

        // Exclude components
        ValueSet.ConceptSetComponent exc1 = new ValueSet.ConceptSetComponent();
        exc1.setSystem("http://example.org/exclude1");
        composeComponent.addExclude(exc1);

        // Attach the compose component to the ValueSet (not strictly required for the accessor,
        // but mirrors real usage).
        valueSet.setCompose(composeComponent);

        cache = new RecordingAccessorCache();

        accessor = new ValueSetComposeComponentAccessorR4(cache, composeComponent);
    }

    @Test
    public void testGetIncludeReturnsWrappedAccessorsInOrder() {
        cache.resetCounters();

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        // Verify the number of returned accessors matches the number of include components.
        assertThat(includes, hasSize(2));

        // Verify order is preserved.
        assertThat(includes.get(0).getSystem().orElse(null), is("http://example.org/system1"));
        assertThat(includes.get(1).getSystem().orElse(null), is("http://example.org/system2"));

        // Verify the cache was consulted exactly twice (once per include component).
        assertThat(cache.getTotalCalls(), is(2));
    }

    @Test
    public void testGetExcludeReturnsWrappedAccessorsInOrder() {
        cache.resetCounters();

        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        // Verify the number of returned accessors matches the number of exclude components.
        assertThat(excludes, hasSize(1));

        // Verify the system value of the wrapped accessor.
        assertThat(excludes.get(0).getSystem().orElse(null), is("http://example.org/exclude1"));

        // Verify the cache was consulted exactly once.
        assertThat(cache.getTotalCalls(), is(1));
    }

    @Test
    public void testEmptyIncludeAndExcludeListsReturnEmptyImmutableLists() {
        // Create a fresh compose component with no includes or excludes.
        ValueSet.ValueSetComposeComponent emptyCompose = new ValueSet.ValueSetComposeComponent();
        ValueSetComposeComponentAccessorR4 emptyAccessor =
                new ValueSetComposeComponentAccessorR4(cache, emptyCompose);

        ImmutableList<IConceptSetComponentAccessor> emptyIncludes = emptyAccessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> emptyExcludes = emptyAccessor.getExclude();

        assertThat(emptyIncludes, is(empty()));
        assertThat(emptyExcludes, is(empty()));

        // No cache calls should have been made.
        assertThat(cache.getTotalCalls(), is(0));
    }

    @Test
    public void testAccessorIsImmutableAndIndependentOfOriginalListModifications() {
        // Capture the original includes.
        ImmutableList<IConceptSetComponentAccessor> original = accessor.getInclude();

        // Mutate the underlying ValueSet model by adding another include component.
        ValueSet.ConceptSetComponent inc3 = new ValueSet.ConceptSetComponent();
        inc3.setSystem("http://example.org/system3");
        composeComponent.addInclude(inc3);

        // The previously obtained immutable list should stay unchanged.
        assertThat(original, hasSize(2));
        assertThat(original.get(0).getSystem().orElse(null), is("http://example.org/system1"));
        assertThat(original.get(1).getSystem().orElse(null), is("http://example.org/system2"));

        // A fresh call reflects the new state.
        ImmutableList<IConceptSetComponentAccessor> refreshed = accessor.getInclude();
        assertThat(refreshed, hasSize(3));
        assertThat(refreshed.get(2).getSystem().orElse(null), is("http://example.org/system3"));
    }
}
