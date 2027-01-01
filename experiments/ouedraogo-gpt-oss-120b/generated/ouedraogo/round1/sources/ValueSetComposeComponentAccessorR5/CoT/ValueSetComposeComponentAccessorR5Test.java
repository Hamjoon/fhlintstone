package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ValueSetComposeComponentAccessorR5Test {

    /**
     * Simple {@link IAccessorCache} implementation used only for the unit‑tests.
     * It creates a fresh {@link SimpleConceptSetComponentAccessor} for every
     * {@link ValueSet.ConceptSetComponent} it receives.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptSetComponentAccessor.class && modelObject instanceof ValueSet.ConceptSetComponent) {
                return (T) new SimpleConceptSetComponentAccessor(this,
                        (ValueSet.ConceptSetComponent) modelObject);
            }
            // fallback – not used by the tests
            return null;
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not required for the current test suite
            return null;
        }
    }

    /**
     * Minimal concrete implementation of {@link IConceptSetComponentAccessor}.
     * All navigation methods return empty data – the tests only need an
     * instance to be returned from the cache.
     */
    private static class SimpleConceptSetComponentAccessor extends BackboneElementAccessorR5
            implements IConceptSetComponentAccessor {

        private final ValueSet.ConceptSetComponent conceptSetComponent;

        SimpleConceptSetComponentAccessor(IAccessorCache cache,
                                          ValueSet.ConceptSetComponent conceptSetComponent) {
            super(cache, conceptSetComponent);
            this.conceptSetComponent = conceptSetComponent;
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

        // --------- IBackboneElementAccessor / IBaseAccessor methods ----------
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    // ------------------------------------------------------------------------
    //  Public method list (extracted from the class under test)
    // ------------------------------------------------------------------------
    // public ValueSetComposeComponentAccessorR5(IAccessorCache cache,
    //                                          ValueSet.ValueSetComposeComponent composeComponent)
    // public ImmutableList<IConceptSetComponentAccessor> getInclude()
    // public ImmutableList<IConceptSetComponentAccessor> getExclude()
    // ------------------------------------------------------------------------

    @Test
    public void constructor_nullComposeComponent_throwsNullPointerException() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        try {
            new ValueSetComposeComponentAccessorR5(cache, null);
            fail("Expected NullPointerException when composeComponent is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void getInclude_whenNoIncludes_returnsEmptyImmutableList() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = vs.getCompose(); // empty by default

        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, compose);

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();
        assertNotNull(includes);
        assertTrue(includes.isEmpty());

        // verify immutability
        try {
            includes.add(null);
            fail("Expected UnsupportedOperationException when mutating the returned list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void getExclude_whenNoExcludes_returnsEmptyImmutableList() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = vs.getCompose(); // empty by default

        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, compose);

        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();
        assertNotNull(excludes);
        assertTrue(excludes.isEmpty());

        // verify immutability
        try {
            excludes.add(null);
            fail("Expected UnsupportedOperationException when mutating the returned list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void getInclude_returnsAccessorsCreatedByCache() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = vs.getCompose();

        // add two include components
        ValueSet.ConceptSetComponent inc1 = compose.addInclude();
        inc1.setSystem("http://example.org/system1");
        ValueSet.ConceptSetComponent inc2 = compose.addInclude();
        inc2.setSystem("http://example.org/system2");

        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, compose);

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        assertThat(includes, hasSize(2));
        // each element must be an instance of our simple accessor
        for (IConceptSetComponentAccessor a : includes) {
            assertThat(a, instanceOf(SimpleConceptSetComponentAccessor.class));
        }

        // immutability check
        try {
            includes.clear();
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void getExclude_returnsAccessorsCreatedByCache() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = vs.getCompose();

        // add two exclude components
        ValueSet.ConceptSetComponent exc1 = compose.addExclude();
        exc1.setSystem("http://example.org/excl1");
        ValueSet.ConceptSetComponent exc2 = compose.addExclude();
        exc2.setSystem("http://example.org/excl2");

        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, compose);

        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertThat(excludes, hasSize(2));
        for (IConceptSetComponentAccessor a : excludes) {
            assertThat(a, instanceOf(SimpleConceptSetComponentAccessor.class));
        }

        // immutability check
        try {
            excludes.remove(0);
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void getInclude_and_getExclude_areIndependentLists() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = vs.getCompose();

        // one include, one exclude
        compose.addInclude().setSystem("http://example.org/include");
        compose.addExclude().setSystem("http://example.org/exclude");

        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, compose);

        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        assertThat(includes, hasSize(1));
        assertThat(excludes, hasSize(1));
        assertNotSame(includes, excludes);
    }
}
