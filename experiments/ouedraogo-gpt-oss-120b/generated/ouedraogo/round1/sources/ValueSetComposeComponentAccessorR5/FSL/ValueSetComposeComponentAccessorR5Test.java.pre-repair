package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class ValueSetComposeComponentAccessorR5Test {

    /**
     * Simple {@link IAccessorCache} implementation that returns a unique dummy
     * {@link IConceptSetComponentAccessor} for each model object it is asked to wrap.
     */
    private static class DummyAccessorCache implements IAccessorCache {

        private final Map<Object, IConceptSetComponentAccessor> conceptSetCache = new HashMap<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in this test suite.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptSetComponentAccessor.class) {
                // Return a previously created dummy or create a new one.
                return (T) conceptSetCache.computeIfAbsent(modelObject, k -> new DummyConceptSetComponentAccessor());
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        /** Minimal dummy implementation – all methods return empty / absent values. */
        private static class DummyConceptSetComponentAccessor implements IConceptSetComponentAccessor {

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

            // Methods inherited from IBackboneElementAccessor / IElementAccessor / IBaseAccessor
            @Override
            public ImmutableList<IPropertyAccessor> children() {
                return ImmutableList.of();
            }

            @Override
            public java.util.Optional<IPropertyAccessor> getChildByName(String name) {
                return java.util.Optional.empty();
            }
        }
    }

    /**
     * Verify that {@code getInclude()} returns an {@link ImmutableList} whose elements are the
     * exact accessor instances supplied by the {@link IAccessorCache}.
     */
    @Test
    public void testGetIncludeMapsEachComponentToCacheAccessor() {
        // Arrange --------------------------------------------------------------
        ValueSet vs = new ValueSet();
        ValueSetComposeComponent compose = vs.getCompose();

        // add two distinct include components
        ConceptSetComponent inc1 = compose.addInclude();
        inc1.setSystem("http://example.org/system1");
        ConceptSetComponent inc2 = compose.addInclude();
        inc2.setSystem("http://example.org/system2");

        DummyAccessorCache cache = new DummyAccessorCache();

        // pre‑fetch the expected accessor instances from the cache
        IConceptSetComponentAccessor expected1 = cache.getAccessor(inc1, IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor expected2 = cache.getAccessor(inc2, IConceptSetComponentAccessor.class);

        ValueSetComposeComponentAccessorR5 accessor = new ValueSetComposeComponentAccessorR5(cache, compose);

        // Act ------------------------------------------------------------------
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        // Assert ---------------------------------------------------------------
        assertNotNull("Result must not be null", includes);
        assertTrue("Result must be an ImmutableList", includes instanceof ImmutableList);
        assertEquals("Exactly two include accessors expected", 2, includes.size());

        // The order must be preserved (stream order == list order)
        assertSame("First include accessor should be the one returned by cache for inc1",
                expected1, includes.get(0));
        assertSame("Second include accessor should be the one returned by cache for inc2",
                expected2, includes.get(1));
    }

    /**
     * Verify that an empty include list yields an empty {@link ImmutableList}.
     */
    @Test
    public void testGetIncludeWhenEmpty() {
        // Arrange --------------------------------------------------------------
        ValueSet vs = new ValueSet();
        ValueSetComposeComponent compose = vs.getCompose(); // no includes added
        DummyAccessorCache cache = new DummyAccessorCache();

        ValueSetComposeComponentAccessorR5 accessor = new ValueSetComposeComponentAccessorR5(cache, compose);

        // Act ------------------------------------------------------------------
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        // Assert ---------------------------------------------------------------
        assertNotNull(includes);
        assertTrue(includes.isEmpty());
    }

    /**
     * Verify that {@code getExclude()} behaves symmetrically to {@code getInclude()}.
     */
    @Test
    public void testGetExcludeMapsEachComponentToCacheAccessor() {
        // Arrange --------------------------------------------------------------
        ValueSet vs = new ValueSet();
        ValueSetComposeComponent compose = vs.getCompose();

        // add two distinct exclude components
        ConceptSetComponent exc1 = compose.addExclude();
        exc1.setSystem("http://example.org/exc1");
        ConceptSetComponent exc2 = compose.addExclude();
        exc2.setSystem("http://example.org/exc2");

        DummyAccessorCache cache = new DummyAccessorCache();

        // pre‑fetch expected accessors
        IConceptSetComponentAccessor expected1 = cache.getAccessor(exc1, IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor expected2 = cache.getAccessor(exc2, IConceptSetComponentAccessor.class);

        ValueSetComposeComponentAccessorR5 accessor = new ValueSetComposeComponentAccessorR5(cache, compose);

        // Act ------------------------------------------------------------------
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        // Assert ---------------------------------------------------------------
        assertNotNull(excludes);
        assertEquals(2, excludes.size());
        assertSame(expected1, excludes.get(0));
        assertSame(expected2, excludes.get(1));
    }

    /**
     * Verify that an empty exclude list yields an empty {@link ImmutableList}.
     */
    @Test
    public void testGetExcludeWhenEmpty() {
        // Arrange --------------------------------------------------------------
        ValueSet vs = new ValueSet();
        ValueSetComposeComponent compose = vs.getCompose(); // no excludes added
        DummyAccessorCache cache = new DummyAccessorCache();

        ValueSetComposeComponentAccessorR5 accessor = new ValueSetComposeComponentAccessorR5(cache, compose);

        // Act ------------------------------------------------------------------
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        // Assert ---------------------------------------------------------------
        assertNotNull(excludes);
        assertTrue(excludes.isEmpty());
    }
}
