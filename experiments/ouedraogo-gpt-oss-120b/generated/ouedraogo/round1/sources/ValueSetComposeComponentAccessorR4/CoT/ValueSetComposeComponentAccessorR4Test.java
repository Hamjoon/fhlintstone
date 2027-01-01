package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;


import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Optional;

/**
 * Unit tests for {@link ValueSetComposeComponentAccessorR4}.
 *
 * The tests avoid using any external mocking framework for library interfaces
 * (as required by the task) and instead provide simple concrete test‑double
 * implementations of {@link IAccessorCache} and {@link IConceptSetComponentAccessor}.
 */
public class ValueSetComposeComponentAccessorR4Test {

    /** Simple dummy implementation of {@link IConceptSetComponentAccessor}. */
    private static class DummyConceptSetComponentAccessor implements IConceptSetComponentAccessor {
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
    }

    /**
     * A test‑double cache that always returns a {@link DummyConceptSetComponentAccessor}
     * for any model object that is a {@link ValueSet.ConceptSetComponent}.
     */
    private static class NormalAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current tests
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (ValueSet.ConceptSetComponent.class.isInstance(modelObject)
                    && IConceptSetComponentAccessor.class.isAssignableFrom(accessorType)) {
                return (T) new DummyConceptSetComponentAccessor((ValueSet.ConceptSetComponent) modelObject);
            }
            // For any other type we simply return null – this mirrors a “not found” situation.
            return null;
        }
    }

    /**
     * A cache that deliberately returns {@code null} for the accessor request.
     * Used to verify that the accessor under test propagates the resulting
     * {@link NullPointerException} from Guava's {@link ImmutableList} builder.
     */
    private static class NullReturningCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null; // always null
        }
    }

    /** Helper to create a fresh {@link ValueSetComposeComponent} with the supplied includes/excludes. */
    private ValueSet.ValueSetComposeComponent createComposeComponent(
            int includeCount, int excludeCount) {

        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = vs.getCompose();

        for (int i = 0; i < includeCount; i++) {
            compose.addInclude(new ValueSet.ConceptSetComponent());
        }
        for (int i = 0; i < excludeCount; i++) {
            compose.addExclude(new ValueSet.ConceptSetComponent());
        }
        return compose;
    }

    /* --------------------------------------------------------------------- */
    /* Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetIncludeReturnsWrappedAccessors() {
        // Arrange: 2 include components
        ValueSet.ValueSetComposeComponent compose = createComposeComponent(2, 0);
        IAccessorCache cache = new NormalAccessorCache();

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);

        // Act
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        // Assert
        assertThat(includes, is(notNullValue()));
        assertThat(includes.size(), is(2));
        includes.forEach(i -> assertThat(i, instanceOf(DummyConceptSetComponentAccessor.class)));
    }

    @Test
    public void testGetExcludeReturnsWrappedAccessors() {
        // Arrange: 3 exclude components
        ValueSet.ValueSetComposeComponent compose = createComposeComponent(0, 3);
        IAccessorCache cache = new NormalAccessorCache();

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);

        // Act
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        // Assert
        assertThat(excludes, is(notNullValue()));
        assertThat(excludes.size(), is(3));
        excludes.forEach(e -> assertThat(e, instanceOf(DummyConceptSetComponentAccessor.class)));
    }

    @Test
    public void testEmptyIncludeReturnsEmptyImmutableList() {
        // Arrange: no include components
        ValueSet.ValueSetComposeComponent compose = createComposeComponent(0, 1);
        IAccessorCache cache = new NormalAccessorCache();

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);

        // Act
        ImmutableList<IConceptSetComponentAccessor> includes = accessor.getInclude();

        // Assert
        assertThat(includes, is(notNullValue()));
        assertTrue(includes.isEmpty());
    }

    @Test
    public void testEmptyExcludeReturnsEmptyImmutableList() {
        // Arrange: no exclude components
        ValueSet.ValueSetComposeComponent compose = createComposeComponent(1, 0);
        IAccessorCache cache = new NormalAccessorCache();

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);

        // Act
        ImmutableList<IConceptSetComponentAccessor> excludes = accessor.getExclude();

        // Assert
        assertThat(excludes, is(notNullValue()));
        assertTrue(excludes.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* Edge‑case / exception tests                                          */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetIncludePropagatesNullPointerWhenCacheReturnsNull() {
        // Arrange: one include component but cache returns null for the accessor
        ValueSet.ValueSetComposeComponent compose = createComposeComponent(1, 0);
        IAccessorCache cache = new NullReturningCache();

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);

        // Act – should throw NPE because Guava's ImmutableList builder rejects null elements
        accessor.getInclude();
    }

    @Test(expected = NullPointerException.class)
    public void testGetExcludePropagatesNullPointerWhenCacheReturnsNull() {
        // Arrange: one exclude component but cache returns null for the accessor
        ValueSet.ValueSetComposeComponent compose = createComposeComponent(0, 1);
        IAccessorCache cache = new NullReturningCache();

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);

        // Act – should throw NPE
        accessor.getExclude();
    }

    @Test
    public void testConstructorStoresComposeComponentCorrectly() {
        // This test validates that the accessor keeps a reference to the supplied component.
        ValueSet.ValueSetComposeComponent compose = createComposeComponent(1, 1);
        IAccessorCache cache = new NormalAccessorCache();

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, compose);

        // Using reflection to read the private field (allowed in tests)
        try {
            java.lang.reflect.Field field = ValueSetComposeComponentAccessorR4.class
                    .getDeclaredField("composeComponent");
            field.setAccessible(true);
            Object stored = field.get(accessor);
            assertSame("Stored compose component should be the one passed to the constructor",
                    compose, stored);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }
}
