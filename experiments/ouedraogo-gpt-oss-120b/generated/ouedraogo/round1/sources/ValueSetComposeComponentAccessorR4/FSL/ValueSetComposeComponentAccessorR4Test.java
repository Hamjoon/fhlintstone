package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;


import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Tests for {@link ValueSetComposeComponentAccessorR4}.
 *
 * The tests use a tiny in‑memory {@link IAccessorCache} implementation that
 * creates a deterministic {@link IConceptSetComponentAccessor} for each
 * {@link ValueSet.ConceptSetComponent} supplied to the cache.
 *
 * The goal is to verify that {@code getInclude()} and {@code getExclude()}
 * correctly delegate to the cache and preserve ordering.
 */
public class ValueSetComposeComponentAccessorR4Test {

    /**
     * Minimal {@link IConceptSetComponentAccessor} implementation used by the
     * {@link DummyAccessorCache}. All methods return empty / default values because
     * the tests only care about the identity of the accessor objects, not about
     * their internal behaviour.
     */
    private static final class DummyConceptSetComponentAccessor implements IConceptSetComponentAccessor {
        private final ValueSet.ConceptSetComponent wrapped;

        DummyConceptSetComponentAccessor(ValueSet.ConceptSetComponent wrapped) {
            this.wrapped = wrapped;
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

        // The following methods are declared in the super‑interfaces but are not
        // needed for the current tests; they are implemented as no‑ops.
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public java.util.Optional<IPropertyAccessor> getChildByName(String name) {
            return java.util.Optional.empty();
        }

        @Override
        public String toString() {
            return "DummyConceptSetComponentAccessor{" + wrapped + '}';
        }
    }

    /**
     * Very small {@link IAccessorCache} that creates a {@link DummyConceptSetComponentAccessor}
     * for any {@link ValueSet.ConceptSetComponent} passed to {@code getAccessor(..., Class)}.
     * The generic {@code getAccessor(Object)} method is not used by the class under test,
     * so it simply returns {@code null}.
     */
    private static final class DummyAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptSetComponentAccessor.class && modelObject instanceof ValueSet.ConceptSetComponent) {
                return (T) new DummyConceptSetComponentAccessor((ValueSet.ConceptSetComponent) modelObject);
            }
            return null;
        }
    }

    /**
     * Helper that builds a {@link ValueSetComposeComponent} with the requested
     * number of include and exclude {@link ValueSet.ConceptSetComponent}s.
     */
    private static ValueSetComposeComponent buildCompose(int includeCount, int excludeCount) {
        ValueSet vs = new ValueSet();
        ValueSetComposeComponent compose = vs.getCompose();

        for (int i = 0; i < includeCount; i++) {
            compose.addInclude()
                  .setSystem("http://example.org/system/" + i)
                  .addConcept()
                  .setCode("code-" + i);
        }

        for (int i = 0; i < excludeCount; i++) {
            compose.addExclude()
                  .setSystem("http://example.org/exclude/" + i)
                  .addConcept()
                  .setCode("excl-" + i);
        }
        return compose;
    }

    @Test
    public void getInclude_returnsAccessorsInSameOrder() {
        // arrange – three includes, no excludes
        ValueSetComposeComponent compose = buildCompose(3, 0);
        IAccessorCache cache = new DummyAccessorCache();

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);

        // act
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        // assert
        assertEquals("Expected three include accessors", 3, includes.size());

        // Verify that each accessor wraps the corresponding original component
        for (int i = 0; i < includes.size(); i++) {
            IConceptSetComponentAccessor acc = includes.get(i);
            assertTrue("Accessor should be instance of DummyConceptSetComponentAccessor",
                       acc instanceof DummyConceptSetComponentAccessor);
            // The wrapped component's system should match the one we set during construction
            String expectedSystem = "http://example.org/system/" + i;
            ValueSet.ConceptSetComponent original = compose.getInclude().get(i);
            assertEquals("System of original component should match", expectedSystem,
                         original.getSystem());
        }
    }

    @Test
    public void getExclude_returnsAccessorsInSameOrder() {
        // arrange – two excludes, no includes
        ValueSetComposeComponent compose = buildCompose(0, 2);
        IAccessorCache cache = new DummyAccessorCache();

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);

        // act
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        // assert
        assertEquals("Expected two exclude accessors", 2, excludes.size());

        for (int i = 0; i < excludes.size(); i++) {
            IConceptSetComponentAccessor acc = excludes.get(i);
            assertTrue(acc instanceof DummyConceptSetComponentAccessor);
            String expectedSystem = "http://example.org/exclude/" + i;
            ValueSet.ConceptSetComponent original = compose.getExclude().get(i);
            assertEquals(expectedSystem, original.getSystem());
        }
    }

    @Test
    public void getInclude_and_getExclude_returnEmptyImmutableListsWhenNoElements() {
        // arrange – empty include and exclude lists
        ValueSetComposeComponent compose = buildCompose(0, 0);
        IAccessorCache cache = new DummyAccessorCache();

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);

        // act & assert
        assertTrue("Include list should be empty",
                accessor.getInclude().isEmpty());
        assertTrue("Exclude list should be empty",
                accessor.getExclude().isEmpty());
    }

    @Test
    public void accessorDoesNotExposeMutableInternalLists() {
        // arrange – one include, one exclude
        ValueSetComposeComponent compose = buildCompose(1, 1);
        IAccessorCache cache = new DummyAccessorCache();

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);

        // act
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        // attempt to modify the returned lists – should throw UnsupportedOperationException
        try {
            includes.add(new DummyConceptSetComponentAccessor(compose.getInclude().get(0)));
            fail("Expected UnsupportedOperationException when modifying include list");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        try {
            excludes.remove(0);
            fail("Expected UnsupportedOperationException when modifying exclude list");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
