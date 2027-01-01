package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link ValueSetComposeComponentAccessorR4}.
 *
 * <p>The tests verify that {@code getInclude()} and {@code getExclude()} correctly
 * delegate to the supplied {@link IAccessorCache} and return immutable lists of
 * {@link IConceptSetComponentAccessor} instances that wrap the underlying
 * FHIR {@link ValueSet.ConceptSetComponent}s.</p>
 *
 * <p>No external mocking frameworks are used – a lightweight test‑only
 * implementation of {@link IAccessorCache} and a minimal stub for
 * {@link IConceptSetComponentAccessor} are provided.</p>
 */
public class ValueSetComposeComponentAccessorR4Test {

    /** --------------------------------------------------------------------
     *  Simple stub implementation of {@link IConceptSetComponentAccessor}
     *  --------------------------------------------------------------------
     *  It merely holds a reference to the wrapped {@link ValueSet.ConceptSetComponent}
     *  and returns empty/default values for the other methods defined by the
     *  interface.  This is sufficient for the behaviour we want to assert in the
     *  tests (i.e. that the correct model objects are handed to the cache and that
     *  the returned accessor objects expose those model objects).
     */
    private static final class StubConceptSetComponentAccessor implements IConceptSetComponentAccessor {

        private final ValueSet.ConceptSetComponent wrapped;

        StubConceptSetComponentAccessor(ValueSet.ConceptSetComponent wrapped) {
            this.wrapped = wrapped;
        }

        ValueSet.ConceptSetComponent getWrapped() {
            return wrapped;
        }

        // -----------------------------------------------------------------
        // Methods required by the interface – they are not relevant for the
        // current test suite, so we return empty / default values.
        // -----------------------------------------------------------------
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

        // The accessor hierarchy methods (from IAccessor, IBaseAccessor, etc.)
        // are not needed for these tests, therefore we leave them unimplemented.
        // The compiler accepts the class because the interfaces do not declare
        // any additional abstract methods beyond those already overridden.
    }

    /** --------------------------------------------------------------------
     *  Test‑only {@link IAccessorCache} implementation.
     *  --------------------------------------------------------------------
     *  It records every call to {@code getAccessor(Object, Class)} so that the
     *  test can assert that the cache was consulted exactly once per element.
     *  For the requested {@link IConceptSetComponentAccessor} type it returns a
     *  new {@link StubConceptSetComponentAccessor} wrapping the supplied model
     *  object.
     */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private final List<Object> accessedObjects = new ArrayList<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test – return null to keep the contract simple.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            accessedObjects.add(modelObject);
            if (accessorType == IConceptSetComponentAccessor.class) {
                return (T) new StubConceptSetComponentAccessor((ValueSet.ConceptSetComponent) modelObject);
            }
            // For any other accessor type we return null – the production code never asks for them.
            return null;
        }

        List<Object> getAccessedObjects() {
            return accessedObjects;
        }
    }

    /** --------------------------------------------------------------------
     *  Helper to create a {@link ValueSetComposeComponent} populated with the
     *  given list of {@link ValueSet.ConceptSetComponent}s as includes.
     *  --------------------------------------------------------------------
     */
    private static ValueSet.ValueSetComposeComponent createComposeComponentWithIncludes(
            ValueSet.ConceptSetComponent... includes) {

        ValueSet valueSet = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = valueSet.getCompose(); // lazily creates the component
        for (ValueSet.ConceptSetComponent inc : includes) {
            compose.addInclude(inc);
        }
        return compose;
    }

    /** --------------------------------------------------------------------
     *  Helper to create a {@link ValueSetComposeComponent} populated with the
     *  given list of {@link ValueSet.ConceptSetComponent}s as excludes.
     *  --------------------------------------------------------------------
     */
    private static ValueSet.ValueSetComposeComponent createComposeComponentWithExcludes(
            ValueSet.ConceptSetComponent... excludes) {

        ValueSet valueSet = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = valueSet.getCompose(); // lazily creates the component
        for (ValueSet.ConceptSetComponent exc : excludes) {
            compose.addExclude(exc);
        }
        return compose;
    }

    // -------------------------------------------------------------------------
    //  Test cases for getInclude()
    // -------------------------------------------------------------------------

    @Test
    public void testGetIncludeReturnsWrappedAccessors() {
        // Arrange – two distinct include components
        ValueSet.ConceptSetComponent inc1 = new ValueSet.ConceptSetComponent();
        inc1.setSystem("http://example.org/system1");
        ValueSet.ConceptSetComponent inc2 = new ValueSet.ConceptSetComponent();
        inc2.setSystem("http://example.org/system2");

        ValueSet.ValueSetComposeComponent compose = createComposeComponentWithIncludes(inc1, inc2);
        RecordingAccessorCache cache = new RecordingAccessorCache();

        // Act
        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        // Assert – list size and order
        assertThat(includes, Matchers.hasSize(2));
        assertThat(includes.get(0), Matchers.instanceOf(IConceptSetComponentAccessor.class));
        assertThat(includes.get(1), Matchers.instanceOf(IConceptSetComponentAccessor.class));

        // Verify that the underlying model objects are the ones we supplied
        StubConceptSetComponentAccessor wrapped0 = (StubConceptSetComponentAccessor) includes.get(0);
        StubConceptSetComponentAccessor wrapped1 = (StubConceptSetComponentAccessor) includes.get(1);
        assertSame(inc1, wrapped0.getWrapped());
        assertSame(inc2, wrapped1.getWrapped());

        // Verify that the cache was consulted exactly twice (once per element)
        assertThat(cache.getAccessedObjects(), Matchers.containsInAnyOrder(inc1, inc2));
    }

    @Test
    public void testGetIncludeWhenNoIncludesReturnsEmptyList() {
        // Arrange – compose component with *no* includes
        ValueSet.ValueSetComposeComponent compose = createComposeComponentWithIncludes(); // empty
        RecordingAccessorCache cache = new RecordingAccessorCache();

        // Act
        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        // Assert – empty immutable list
        assertNotNull(includes);
        assertTrue(includes.isEmpty());

        // The cache should not have been asked for any model objects
        assertTrue(cache.getAccessedObjects().isEmpty());
    }

    // -------------------------------------------------------------------------
    //  Test cases for getExclude()
    // -------------------------------------------------------------------------

    @Test
    public void testGetExcludeReturnsWrappedAccessors() {
        // Arrange – three distinct exclude components
        ValueSet.ConceptSetComponent exc1 = new ValueSet.ConceptSetComponent();
        exc1.setSystem("http://example.org/exc1");
        ValueSet.ConceptSetComponent exc2 = new ValueSet.ConceptSetComponent();
        exc2.setSystem("http://example.org/exc2");
        ValueSet.ConceptSetComponent exc3 = new ValueSet.ConceptSetComponent();
        exc3.setSystem("http://example.org/exc3");

        ValueSet.ValueSetComposeComponent compose = createComposeComponentWithExcludes(exc1, exc2, exc3);
        RecordingAccessorCache cache = new RecordingAccessorCache();

        // Act
        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        // Assert – list size and content
        assertThat(excludes, Matchers.hasSize(3));
        for (int i = 0; i < excludes.size(); i++) {
            assertThat(excludes.get(i), Matchers.instanceOf(IConceptSetComponentAccessor.class));
        }

        // Verify the underlying model objects
        StubConceptSetComponentAccessor w0 = (StubConceptSetComponentAccessor) excludes.get(0);
        StubConceptSetComponentAccessor w1 = (StubConceptSetComponentAccessor) excludes.get(1);
        StubConceptSetComponentAccessor w2 = (StubConceptSetComponentAccessor) excludes.get(2);
        assertSame(exc1, w0.getWrapped());
        assertSame(exc2, w1.getWrapped());
        assertSame(exc3, w2.getWrapped());

        // Verify cache usage – exactly three calls
        assertThat(cache.getAccessedObjects(), Matchers.containsInAnyOrder(exc1, exc2, exc3));
    }

    @Test
    public void testGetExcludeWhenEmptyReturnsEmptyImmutableList() {
        // Arrange – compose component with no excludes
        ValueSet.ValueSetComposeComponent compose = createComposeComponentWithExcludes(); // empty
        RecordingAccessorCache cache = new RecordingAccessorCache();

        // Act
        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        // Assert
        assertNotNull(excludes);
        assertTrue(excludes.isEmpty());
        assertTrue(cache.getAccessedObjects().isEmpty());
    }

    // -------------------------------------------------------------------------
    //  Defensive test – constructor arguments must not be null
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenCacheIsNull() {
        // The class does not explicitly guard against null, but the super‑constructor
        // (BaseAccessorR4) will throw a NPE when trying to store a null cache.
        new ValueSetComposeComponentAccessorR4(null, new ValueSet().getCompose());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenComposeComponentIsNull() {
        // The super‑constructor receives the compose component as a BackboneElement;
        // passing null leads to an NPE inside the superclass chain.
        IAccessorCache dummyCache = new RecordingAccessorCache();
        new ValueSetComposeComponentAccessorR4(dummyCache, null);
    }
}
