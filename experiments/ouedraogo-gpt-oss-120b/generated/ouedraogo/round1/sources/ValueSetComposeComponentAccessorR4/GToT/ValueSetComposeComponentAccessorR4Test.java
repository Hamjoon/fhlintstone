package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;

import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ValueSetComposeComponentAccessorR4}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction and basic functionality</li>
 *   <li>Typical use cases (populated include / exclude lists)</li>
 *   <li>Edge cases (empty lists, null arguments)</li>
 *   <li>Exception handling (null cache, null compose component)</li>
 * </ul>
 *
 * No external mocking frameworks are used – a lightweight in‑test implementation of
 * {@link IAccessorCache} and {@link IConceptSetComponentAccessor} is provided.
 */
public class ValueSetComposeComponentAccessorR4Test {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Minimal stub for {@link IConceptSetComponentAccessor}.  All methods return
     * empty or {@code Optional.empty()} values because the tests only verify that
     * the accessor objects returned by the cache are handed back unchanged.
     */
    private static class StubConceptSetComponentAccessor implements IConceptSetComponentAccessor {

        private final ValueSet.ConceptSetComponent wrapped;

        StubConceptSetComponentAccessor(ValueSet.ConceptSetComponent wrapped) {
            this.wrapped = Objects.requireNonNull(wrapped);
        }

        /* ----- IConceptSetComponentAccessor ----- */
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

        /* ----- IBackboneElementAccessor / IElementAccessor / IBaseAccessor ----- */
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        /* ----- IAccessor (no methods) ----- */
    }

    /**
     * Simple {@link IAccessorCache} implementation that returns a pre‑registered accessor
     * for a given model object.  It is deliberately tiny – just enough for the tests.
     */
    private static class StubAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> registry = new IdentityHashMap<>();

        /** Register an accessor for a specific model object. */
        void register(Object modelObject, IAccessor accessor) {
            registry.put(Objects.requireNonNull(modelObject), Objects.requireNonNull(accessor));
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return registry.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = registry.get(modelObject);
            if (accessor == null) {
                return null;
            }
            if (!accessorType.isInstance(accessor)) {
                throw new ClassCastException("Registered accessor is not of type " + accessorType);
            }
            return (T) accessor;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Public method signatures (extracted)                                 */
    /* --------------------------------------------------------------------- */
    // 1. public ValueSetComposeComponentAccessorR4(IAccessorCache cache,
    //                                            ValueSet.ValueSetComposeComponent composeComponent)
    // 2. public ImmutableList<IConceptSetComponentAccessor> getInclude()
    // 3. public ImmutableList<IConceptSetComponentAccessor> getExclude()

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    /** Constructor should reject a {@code null} cache. */
    @Test(expected = NullPointerException.class)
    public void constructor_nullCache_throwsNPE() {
        ValueSet.ValueSetComposeComponent compose = new ValueSet().getCompose();
        // The superclass (BaseAccessorR4) stores the cache and will NPE when used.
        new ValueSetComposeComponentAccessorR4(null, compose);
    }

    /** Constructor should reject a {@code null} compose component. */
    @Test(expected = NullPointerException.class)
    public void constructor_nullComposeComponent_throwsNPE() {
        StubAccessorCache cache = new StubAccessorCache();
        new ValueSetComposeComponentAccessorR4(cache, null);
    }

    /** getInclude() returns an empty list when the underlying component has none. */
    @Test
    public void getInclude_emptyList_returnsEmptyImmutableList() {
        StubAccessorCache cache = new StubAccessorCache();
        ValueSet.ValueSetComposeComponent compose = new ValueSet().getCompose(); // empty by default

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();
        assertNotNull(includes);
        assertTrue(includes.isEmpty());
    }

    /** getExclude() returns an empty list when the underlying component has none. */
    @Test
    public void getExclude_emptyList_returnsEmptyImmutableList() {
        StubAccessorCache cache = new StubAccessorCache();
        ValueSet.ValueSetComposeComponent compose = new ValueSet().getCompose(); // empty by default

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);

        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();
        assertNotNull(excludes);
        assertTrue(excludes.isEmpty());
    }

    /**
     * getInclude() should return a list containing the exact accessor instances
     * that the cache provides for each {@link ValueSet.ConceptSetComponent}
     * present in the compose component.
     */
    @Test
    public void getInclude_populatedList_returnsWrappedAccessors() {
        // Build a ValueSet with two include entries
        ValueSet vs = new ValueSet();
        ValueSet.ConceptSetComponent inc1 = vs.getCompose().addInclude();
        inc1.setSystem("http://loinc.org");
        ValueSet.ConceptSetComponent inc2 = vs.getCompose().addInclude();
        inc2.setSystem("http://snomed.info/sct");

        // Prepare cache mapping each ConceptSetComponent to a stub accessor
        StubAccessorCache cache = new StubAccessorCache();
        StubConceptSetComponentAccessor acc1 = new StubConceptSetComponentAccessor(inc1);
        StubConceptSetComponentAccessor acc2 = new StubConceptSetComponentAccessor(inc2);
        cache.register(inc1, acc1);
        cache.register(inc2, acc2);

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, vs.getCompose());

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertThat(result, hasSize(2));
        // Order must be preserved (stream preserves order of the source list)
        assertSame(acc1, result.get(0));
        assertSame(acc2, result.get(1));
    }

    /**
     * getExclude() should return a list containing the exact accessor instances
     * that the cache provides for each {@link ValueSet.ConceptSetComponent}
     * present in the compose component's exclude list.
     */
    @Test
    public void getExclude_populatedList_returnsWrappedAccessors() {
        // Build a ValueSet with two exclude entries
        ValueSet vs = new ValueSet();
        ValueSet.ConceptSetComponent exc1 = vs.getCompose().addExclude();
        exc1.setSystem("http://example.org/system1");
        ValueSet.ConceptSetComponent exc2 = vs.getCompose().addExclude();
        exc2.setSystem("http://example.org/system2");

        // Prepare cache
        StubAccessorCache cache = new StubAccessorCache();
        StubConceptSetComponentAccessor acc1 = new StubConceptSetComponentAccessor(exc1);
        StubConceptSetComponentAccessor acc2 = new StubConceptSetComponentAccessor(exc2);
        cache.register(exc1, acc1);
        cache.register(exc2, acc2);

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, vs.getCompose());

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        assertThat(result, hasSize(2));
        assertSame(acc1, result.get(0));
        assertSame(acc2, result.get(1));
    }

    /**
     * Verify that the accessor does not accidentally share mutable state
     * between include and exclude lists.
     */
    @Test
    public void includeAndExclude_areIndependent() {
        ValueSet vs = new ValueSet();
        // one include, one exclude
        ValueSet.ConceptSetComponent inc = vs.getCompose().addInclude();
        inc.setSystem("http://include");
        ValueSet.ConceptSetComponent exc = vs.getCompose().addExclude();
        exc.setSystem("http://exclude");

        StubAccessorCache cache = new StubAccessorCache();
        StubConceptSetComponentAccessor incAcc = new StubConceptSetComponentAccessor(inc);
        StubConceptSetComponentAccessor excAcc = new StubConceptSetComponentAccessor(exc);
        cache.register(inc, incAcc);
        cache.register(exc, excAcc);

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, vs.getCompose());

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertThat(includes, hasSize(1));
        assertThat(excludes, hasSize(1));
        assertSame(incAcc, includes.get(0));
        assertSame(excAcc, excludes.get(0));
        assertNotSame(includes.get(0), excludes.get(0));
    }

    /**
     * Edge case: the cache returns {@code null} for a component.
     * The implementation will collect the {@code null} entry – the test verifies
     * that this behaviour is observable (i.e. the list contains a {@code null} element)
     * and does not throw an unexpected exception.
     */
    @Test
    public void getInclude_cacheReturnsNull_resultContainsNull() {
        ValueSet vs = new ValueSet();
        ValueSet.ConceptSetComponent inc = vs.getCompose().addInclude();

        // Cache deliberately does NOT register the component
        StubAccessorCache cache = new StubAccessorCache();

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, vs.getCompose());

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertThat(result, hasSize(1));
        assertNull(result.get(0));
    }

    /**
     * Edge case: the cache returns an accessor of the wrong type.
     * This should cause a {@link ClassCastException} inside the accessor method.
     */
    @Test(expected = ClassCastException.class)
    public void getExclude_cacheWrongType_throwsClassCastException() {
        ValueSet vs = new ValueSet();
        ValueSet.ConceptSetComponent exc = vs.getCompose().addExclude();

        // Register an accessor that does NOT implement IConceptSetComponentAccessor
        StubAccessorCache cache = new StubAccessorCache();
        cache.register(exc, new Accessor(cache) {}); // anonymous Accessor, not the right type

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, vs.getCompose());

        // This call will trigger the ClassCastException inside StubAccessorCache#getAccessor
        accessor.getExclude();
    }
}
