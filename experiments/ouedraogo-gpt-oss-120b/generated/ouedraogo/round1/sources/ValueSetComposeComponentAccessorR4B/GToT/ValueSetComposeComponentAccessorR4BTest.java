package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * JUnit‑4 test suite for {@link ValueSetComposeComponentAccessorR4B}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic behaviour of {@code getInclude()} and {@code getExclude()}</li>
 *   <li>handling of empty include / exclude lists</li>
 *   <li>behaviour when the accessor cache returns {@code null}</li>
 *   <li>null‑argument validation for the constructor</li>
 * </ul>
 *
 * No external mocking frameworks are used – a tiny concrete {@link IAccessorCache}
 * implementation and a dummy {@link IConceptSetComponentAccessor} are provided
 * directly in the test source.
 */
public class ValueSetComposeComponentAccessorR4BTest {

    /* ---------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* ---------------------------------------------------------------------- */

    /**
     * Very small {@link IAccessorCache} implementation that simply returns
     * a pre‑registered accessor for a given model object.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        void register(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = map.get(modelObject);
            if (accessor == null) {
                return null;
            }
            return accessorType.cast(accessor);
        }
    }

    /**
     * Minimal concrete {@link IConceptSetComponentAccessor}. All methods that
     * are not needed for the current tests return empty values.
     */
    private static class DummyConceptSetComponentAccessor implements IConceptSetComponentAccessor {

        private final ConceptSetComponent wrapped;

        DummyConceptSetComponentAccessor(ConceptSetComponent wrapped) {
            this.wrapped = wrapped;
        }

        /* IConceptSetComponentAccessor methods -------------------------------- */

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

        /* IBaseAccessor methods ------------------------------------------------ */

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetIncludeReturnsAccessors() {
        // arrange -------------------------------------------------------------
        ValueSet valueSet = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = valueSet.getCompose();

        // create two include components
        ConceptSetComponent inc1 = compose.addInclude();
        ConceptSetComponent inc2 = compose.addInclude();

        // dummy accessors that the cache will return
        DummyConceptSetComponentAccessor acc1 = new DummyConceptSetComponentAccessor(inc1);
        DummyConceptSetComponentAccessor acc2 = new DummyConceptSetComponentAccessor(inc2);

        SimpleAccessorCache cache = new SimpleAccessorCache();
        cache.register(inc1, acc1);
        cache.register(inc2, acc2);

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, compose);

        // act -----------------------------------------------------------------
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        // assert --------------------------------------------------------------
        assertThat(result, hasSize(2));
        assertThat(result, containsInAnyOrder(acc1, acc2));
    }

    @Test
    public void testGetExcludeReturnsAccessors() {
        // arrange -------------------------------------------------------------
        ValueSet valueSet = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = valueSet.getCompose();

        // create two exclude components
        ConceptSetComponent exc1 = compose.addExclude();
        ConceptSetComponent exc2 = compose.addExclude();

        DummyConceptSetComponentAccessor acc1 = new DummyConceptSetComponentAccessor(exc1);
        DummyConceptSetComponentAccessor acc2 = new DummyConceptSetComponentAccessor(exc2);

        SimpleAccessorCache cache = new SimpleAccessorCache();
        cache.register(exc1, acc1);
        cache.register(exc2, acc2);

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, compose);

        // act -----------------------------------------------------------------
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        // assert --------------------------------------------------------------
        assertThat(result, hasSize(2));
        assertThat(result, containsInAnyOrder(acc1, acc2));
    }

    @Test
    public void testEmptyIncludeAndExcludeLists() {
        // arrange -------------------------------------------------------------
        ValueSet valueSet = new ValueSet(); // compose component with empty lists
        ValueSet.ValueSetComposeComponent compose = valueSet.getCompose();

        SimpleAccessorCache cache = new SimpleAccessorCache(); // cache not used

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, compose);

        // act -----------------------------------------------------------------
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        // assert --------------------------------------------------------------
        assertTrue(includes.isEmpty());
        assertTrue(excludes.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCacheThrows() {
        // arrange -------------------------------------------------------------
        ValueSet valueSet = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = valueSet.getCompose();

        // act -----------------------------------------------------------------
        // should throw NPE when the accessor later tries to use the cache
        new ValueSetComposeComponentAccessorR4B(null, compose);
    }

    @Test(expected = NullPointerException.class)
    public void testGetIncludeWithNullComposeComponentThrows() {
        // arrange -------------------------------------------------------------
        SimpleAccessorCache cache = new SimpleAccessorCache();

        // The class does not guard against a null compose component, so we
        // intentionally pass null and trigger a NPE on method call.
        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, null);

        // act -----------------------------------------------------------------
        accessor.getInclude(); // expected to throw NPE
    }

    @Test
    public void testCacheReturnsNullAccessorHandledGracefully() {
        // arrange -------------------------------------------------------------
        ValueSet valueSet = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = valueSet.getCompose();

        // add a single include component but do NOT register it in the cache
        ConceptSetComponent inc = compose.addInclude();

        SimpleAccessorCache cache = new SimpleAccessorCache(); // empty cache

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, compose);

        // act -----------------------------------------------------------------
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        // assert --------------------------------------------------------------
        // Guava's ImmutableList does not allow null elements – the stream
        // will produce a list containing a single null, which ImmutableList
        // will reject and therefore throw a NullPointerException.
        // The test expects that behaviour.
        // (If the implementation changes to filter nulls, the test will fail,
        // signalling a behavioural change.)
        try {
            result.size(); // force evaluation
            fail("Expected NullPointerException because cache returned null accessor");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
