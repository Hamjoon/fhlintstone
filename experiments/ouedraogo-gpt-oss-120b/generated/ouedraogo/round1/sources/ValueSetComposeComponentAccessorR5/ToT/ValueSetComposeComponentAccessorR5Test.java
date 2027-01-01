package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class ValueSetComposeComponentAccessorR5Test {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementation of {@link IConceptSetComponentAccessor}.
     *  It only stores the wrapped model object and returns empty collections for
     *  all other methods – enough for the tests that verify the mapping performed
     *  by {@code ValueSetComposeComponentAccessorR5}.
     *  -------------------------------------------------------------------- */
    private static final class StubConceptSetComponentAccessor implements IConceptSetComponentAccessor {
        private final Object modelObject;

        StubConceptSetComponentAccessor(Object modelObject) {
            this.modelObject = modelObject;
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

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        // equals / hashCode are based on the wrapped model object – this makes it easy
        // to compare expected vs. actual accessors in the test assertions.
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof StubConceptSetComponentAccessor)) return false;
            StubConceptSetComponentAccessor that = (StubConceptSetComponentAccessor) o;
            return modelObject.equals(that.modelObject);
        }

        @Override
        public int hashCode() {
            return modelObject.hashCode();
        }
    }

    /** -----------------------------------------------------------------------
     *  Very small {@link IAccessorCache} implementation used only for the tests.
     *  It creates a {@link StubConceptSetComponentAccessor} for each model object
     *  the first time it is requested and then returns the same instance on
     *  subsequent calls (behaviour similar to a real cache).
     *  -------------------------------------------------------------------- */
    private static final class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> store = new HashMap<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return store.get(modelObject);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (!accessorType.equals(IConceptSetComponentAccessor.class)) {
                throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
            }
            return (T) store.computeIfAbsent(modelObject,
                    key -> new StubConceptSetComponentAccessor(key));
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper that creates a {@link ValueSetComposeComponent} with a given number
     *  of include and exclude ConceptSetComponent entries.
     *  -------------------------------------------------------------------- */
    private static ValueSet.ValueSetComposeComponent createComposeComponent(int includes, int excludes) {
        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = vs.getCompose();

        for (int i = 0; i < includes; i++) {
            // each include is a new ConceptSetComponent instance
            compose.addInclude()
                    .setSystem("http://example.org/include" + i);
        }

        for (int i = 0; i < excludes; i++) {
            compose.addExclude()
                    .setSystem("http://example.org/exclude" + i);
        }

        return compose;
    }

    /** -----------------------------------------------------------------------
     *  Test that {@code getInclude()} returns a list of accessors that correspond
     *  one‑to‑one with the underlying include components and that the order is
     *  preserved.
     *  -------------------------------------------------------------------- */
    @Test
    public void testGetInclude_ReturnsMappedAccessorsInOrder() {
        // arrange
        ValueSet.ValueSetComposeComponent compose = createComposeComponent(3, 0);
        SimpleAccessorCache cache = new SimpleAccessorCache();

        // the three include components we expect to be wrapped
        ValueSet.ConceptSetComponent include0 = compose.getInclude().get(0);
        ValueSet.ConceptSetComponent include1 = compose.getInclude().get(1);
        ValueSet.ConceptSetComponent include2 = compose.getInclude().get(2);

        // pre‑populate the cache so we can later compare reference equality
        IConceptSetComponentAccessor expected0 = cache.getAccessor(include0, IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor expected1 = cache.getAccessor(include1, IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor expected2 = cache.getAccessor(include2, IConceptSetComponentAccessor.class);

        ValueSetComposeComponentAccessorR5 accessor = new ValueSetComposeComponentAccessorR5(cache, compose);

        // act
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        // assert
        assertEquals("Include list size must match", 3, result.size());
        assertSame("First element must be the cached accessor", expected0, result.get(0));
        assertSame("Second element must be the cached accessor", expected1, result.get(1));
        assertSame("Third element must be the cached accessor", expected2, result.get(2));
    }

    /** -----------------------------------------------------------------------
     *  Test that {@code getExclude()} behaves analogously to {@code getInclude()}
     *  for the exclude list.
     *  -------------------------------------------------------------------- */
    @Test
    public void testGetExclude_ReturnsMappedAccessorsInOrder() {
        // arrange
        ValueSet.ValueSetComposeComponent compose = createComposeComponent(0, 2);
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ValueSet.ConceptSetComponent exclude0 = compose.getExclude().get(0);
        ValueSet.ConceptSetComponent exclude1 = compose.getExclude().get(1);

        IConceptSetComponentAccessor expected0 = cache.getAccessor(exclude0, IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor expected1 = cache.getAccessor(exclude1, IConceptSetComponentAccessor.class);

        ValueSetComposeComponentAccessorR5 accessor = new ValueSetComposeComponentAccessorR5(cache, compose);

        // act
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        // assert
        assertEquals("Exclude list size must match", 2, result.size());
        assertSame("First exclude accessor must be the cached one", expected0, result.get(0));
        assertSame("Second exclude accessor must be the cached one", expected1, result.get(1));
    }

    /** -----------------------------------------------------------------------
     *  Verify that empty include / exclude collections are handled gracefully and
     *  result in empty immutable lists (no NullPointerException, no mutable list).
     *  -------------------------------------------------------------------- */
    @Test
    public void testEmptyLists_ReturnEmptyImmutableLists() {
        // arrange: a compose component with no includes and no excludes
        ValueSet.ValueSetComposeComponent compose = createComposeComponent(0, 0);
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ValueSetComposeComponentAccessorR5 accessor = new ValueSetComposeComponentAccessorR5(cache, compose);

        // act
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        // assert
        assertTrue("Includes must be empty", includes.isEmpty());
        assertTrue("Excludes must be empty", excludes.isEmpty());

        // also verify that the returned lists are indeed immutable – attempting to
        // modify them should throw an UnsupportedOperationException.
        try {
            includes.add(null);
            fail("Expected UnsupportedOperationException when modifying includes list");
        } catch (UnsupportedOperationException ignored) {
        }

        try {
            excludes.add(null);
            fail("Expected UnsupportedOperationException when modifying excludes list");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /** -----------------------------------------------------------------------
     *  Ensure that the accessor does *not* cache a new accessor for the same model
     *  object more than once. The cache should return the exact same instance each
     *  time, which we verify via reference equality.
     *  -------------------------------------------------------------------- */
    @Test
    public void testCacheIsUsedOnlyOncePerModelObject() {
        // arrange
        ValueSet.ValueSetComposeComponent compose = createComposeComponent(1, 1);
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ValueSetComposeComponentAccessorR5 accessor = new ValueSetComposeComponentAccessorR5(cache, compose);

        // act – call the methods twice
        ImmutableList<IConceptSetComponentAccessor> firstIncludeCall = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> secondIncludeCall = accessor.getInclude();

        ImmutableList<IConceptSetComponentAccessor> firstExcludeCall = accessor.getExclude();
        ImmutableList<IConceptSetComponentAccessor> secondExcludeCall = accessor.getExclude();

        // assert – the lists themselves are new immutable instances, but their
        // contained accessor objects must be the same (cached) instances.
        assertSame("Include accessor should be cached",
                firstIncludeCall.get(0), secondIncludeCall.get(0));

        assertSame("Exclude accessor should be cached",
                firstExcludeCall.get(0), secondExcludeCall.get(0));
    }
}
