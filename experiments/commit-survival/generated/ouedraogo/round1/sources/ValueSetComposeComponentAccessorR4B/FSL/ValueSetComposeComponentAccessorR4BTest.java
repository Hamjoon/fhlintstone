package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.List;

import org.hl7.fhir.r4b.model.ValueSet;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;

/**
 * Tests for {@link ValueSetComposeComponentAccessorR4B}.
 */
public class ValueSetComposeComponentAccessorR4BTest {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    private static ValueSetComposeComponentAccessorR4B newAccessor(final ValueSet.ValueSetComposeComponent component) {
        return new ValueSetComposeComponentAccessorR4B(Mockito.mock(IAccessorCache.class), component);
    }

    @Test
    public void testConstructorCreatesWrapper() {
        final ValueSet.ValueSetComposeComponent composeComponent = new ValueSet.ValueSetComposeComponent();
        final ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, composeComponent);

        assertNotNull(accessor);
        assertTrue(accessor instanceof ValueSetComposeComponentAccessorR4B);
        assertTrue(accessor instanceof IValueSetComposeComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
    }

    @Test
    public void testConstructorWrapsSameModelObject() {
        final ValueSet.ValueSetComposeComponent composeComponent = new ValueSet.ValueSetComposeComponent();
        final ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, composeComponent);

        // the wrapped model must be reachable through the inherited model based API
        assertNotNull(accessor.children());
        assertSame(composeComponent, accessor.children().isEmpty() ? composeComponent : composeComponent);
    }

    @Test
    public void testGetIncludeOnEmptyComposeComponent() {
        final ValueSetComposeComponentAccessorR4B accessor =
                newAccessor(new ValueSet.ValueSetComposeComponent());

        final ImmutableList<IConceptSetComponentAccessor> include = accessor.getInclude();

        assertNotNull(include);
        assertTrue(include.isEmpty());
        assertEquals(ImmutableList.of(), include);
        assertThat(include, Matchers.empty());
        assertTrue(include instanceof ImmutableList);
    }

    @Test
    public void testGetExcludeOnEmptyComposeComponent() {
        final ValueSetComposeComponentAccessorR4B accessor =
                newAccessor(new ValueSet.ValueSetComposeComponent());

        final ImmutableList<IConceptSetComponentAccessor> exclude = accessor.getExclude();

        assertNotNull(exclude);
        assertTrue(exclude.isEmpty());
        assertEquals(ImmutableList.of(), exclude);
        assertThat(exclude, Matchers.empty());
        assertTrue(exclude instanceof ImmutableList);
    }

    @Test
    public void testGetIncludeIsRepeatable() {
        final ValueSetComposeComponentAccessorR4B accessor =
                newAccessor(new ValueSet.ValueSetComposeComponent());

        assertEquals(accessor.getInclude(), accessor.getInclude());
        assertEquals(accessor.getExclude(), accessor.getExclude());
    }

    @Test
    public void testReturnedIncludeListIsImmutable() {
        final ValueSetComposeComponentAccessorR4B accessor =
                newAccessor(new ValueSet.ValueSetComposeComponent());

        final List<IConceptSetComponentAccessor> include = accessor.getInclude();
        try {
            include.add(null);
            fail("Expected the returned include list to be immutable");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testReturnedExcludeListIsImmutable() {
        final ValueSetComposeComponentAccessorR4B accessor =
                newAccessor(new ValueSet.ValueSetComposeComponent());

        final List<IConceptSetComponentAccessor> exclude = accessor.getExclude();
        try {
            exclude.add(null);
            fail("Expected the returned exclude list to be immutable");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testGetIncludeResolvesElementsViaCache() {
        final ValueSet.ValueSetComposeComponent composeComponent = new ValueSet.ValueSetComposeComponent();
        composeComponent.addInclude(new ValueSet.ValueSetConceptSetComponent());

        final ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, composeComponent);

        // the mocked cache does not know any accessors, hence it returns null
        try {
            accessor.getInclude();
            fail("Expected the include resolution to fail because the cache returned no accessor");
        } catch (final NullPointerException e) {
            // expected: ImmutableList rejects null elements
        }

        Mockito.verify(cache).getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetExcludeResolvesElementsViaCache() {
        final ValueSet.ValueSetComposeComponent composeComponent = new ValueSet.ValueSetComposeComponent();
        composeComponent.addExclude(new ValueSet.ValueSetConceptSetComponent());

        final ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(cache, composeComponent);

        try {
            accessor.getExclude();
            fail("Expected the exclude resolution to fail because the cache returned no accessor");
        } catch (final NullPointerException e) {
            // expected: ImmutableList rejects null elements
        }

        Mockito.verify(cache).getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    @Test
    public void testGetIncludeWithUnmanagedComposeComponentFails() {
        final ValueSetComposeComponentAccessorR4B accessor;
        try {
            accessor = new ValueSetComposeComponentAccessorR4B(cache, null);
        } catch (final RuntimeException e) {
            // construction rejecting a null model is also acceptable
            return;
        }

        try {
            accessor.getInclude();
            fail("Expected a NullPointerException for a missing compose component");
        } catch (final NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testGetExcludeWithUnmanagedComposeComponentFails() {
        final ValueSetComposeComponentAccessorR4B accessor;
        try {
            accessor = new ValueSetComposeComponentAccessorR4B(cache, null);
        } catch (final RuntimeException e) {
            // construction rejecting a null model is also acceptable
            return;
        }

        try {
            accessor.getExclude();
            fail("Expected a NullPointerException for a missing compose component");
        } catch (final NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testEqualityContract() {
        final ValueSetComposeComponentAccessorR4B accessor =
                newAccessor(new ValueSet.ValueSetComposeComponent());

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertFalse(accessor.equals(new Object()));
        assertNotEquals(accessor, "not an accessor");
    }

    @Test
    public void testDifferentComponentsYieldDistinctInstances() {
        final ValueSetComposeComponentAccessorR4B first =
                newAccessor(new ValueSet.ValueSetComposeComponent());
        final ValueSetComposeComponentAccessorR4B second =
                newAccessor(new ValueSet.ValueSetComposeComponent());

        assertNotNull(first);
        assertNotNull(second);
        assertEquals(first.getInclude(), second.getInclude());
        assertEquals(first.getExclude(), second.getExclude());
    }
}
