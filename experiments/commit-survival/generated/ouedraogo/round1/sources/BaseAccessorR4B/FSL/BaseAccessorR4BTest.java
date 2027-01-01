package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.Base;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for {@link BaseAccessorR4B}.
 */
public class BaseAccessorR4BTest {

    private IAccessorCache cache;
    private Base base;
    private BaseAccessorR4B accessor;

    @Before
    public void setUp() {
        this.cache = mock(IAccessorCache.class);
        this.base = mock(Base.class);
        this.accessor = new BaseAccessorR4B(this.cache, this.base);
    }

    @Test
    public void testCreatedWrapperIsAnAccessor() {
        assertNotNull(this.accessor);
        assertTrue("wrapper must be an Accessor", this.accessor instanceof Accessor);
        assertTrue("wrapper must be an IAccessor", this.accessor instanceof IAccessor);
        assertTrue("wrapper must be an IBaseAccessor", this.accessor instanceof IBaseAccessor);
    }

    @Test
    public void testToStringDelegatesToWrappedBase() {
        // the wrapper does not modify the representation of the wrapped FHIR object
        assertThat(this.accessor.toString(), is(this.base.toString()));
    }

    @Test
    public void testChildrenMapsEveryChildThroughTheCache() {
        final Base child1 = mock(Base.class);
        final Base child2 = mock(Base.class);
        final IPropertyAccessor childAccessor1 = mock(IPropertyAccessor.class);
        final IPropertyAccessor childAccessor2 = mock(IPropertyAccessor.class);

        when(this.base.children()).thenReturn(ImmutableList.of(child1, child2));
        when(this.cache.getAccessor(child1, IPropertyAccessor.class)).thenReturn(childAccessor1);
        when(this.cache.getAccessor(child2, IPropertyAccessor.class)).thenReturn(childAccessor2);

        final ImmutableList<IPropertyAccessor> children = this.accessor.children();

        assertThat(children, hasSize(2));
        assertThat(children, contains(childAccessor1, childAccessor2));
        verify(this.cache).getAccessor(child1, IPropertyAccessor.class);
        verify(this.cache).getAccessor(child2, IPropertyAccessor.class);
    }

    @Test
    public void testChildrenOfBaseWithoutChildrenIsEmpty() {
        when(this.base.children()).thenReturn(ImmutableList.<Base>of());

        final ImmutableList<IPropertyAccessor> children = this.accessor.children();

        assertNotNull(children);
        assertThat(children, is(empty()));
        verify(this.cache, never()).getAccessor(org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.eq(IPropertyAccessor.class));
    }

    @Test
    public void testChildrenPreservesOrderAndDuplicates() {
        final Base first = mock(Base.class);
        final Base second = mock(Base.class);
        final IPropertyAccessor firstAccessor = mock(IPropertyAccessor.class);
        final IPropertyAccessor secondAccessor = mock(IPropertyAccessor.class);

        when(this.base.children()).thenReturn(ImmutableList.of(first, second, first));
        when(this.cache.getAccessor(first, IPropertyAccessor.class)).thenReturn(firstAccessor);
        when(this.cache.getAccessor(second, IPropertyAccessor.class)).thenReturn(secondAccessor);

        final ImmutableList<IPropertyAccessor> children = this.accessor.children();

        assertThat(children, hasSize(3));
        assertThat(children, contains(firstAccessor, secondAccessor, firstAccessor));
    }

    @Test
    public void testChildrenResultIsImmutable() {
        final Base child = mock(Base.class);
        final IPropertyAccessor childAccessor = mock(IPropertyAccessor.class);

        when(this.base.children()).thenReturn(ImmutableList.of(child));
        when(this.cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(childAccessor);

        final ImmutableList<IPropertyAccessor> children = this.accessor.children();

        try {
            children.add(mock(IPropertyAccessor.class));
            fail("the returned list of children must be immutable");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testGetChildByNameReturnsCachedAccessorIfChildExists() {
        final Base child = mock(Base.class);
        final IPropertyAccessor childAccessor = mock(IPropertyAccessor.class);

        when(this.base.getChildByName("name")).thenReturn(child);
        when(this.cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(childAccessor);

        final Optional<IPropertyAccessor> result = this.accessor.getChildByName("name");

        assertNotNull(result);
        assertTrue("an existing child must be wrapped", result.isPresent());
        assertSame(childAccessor, result.get());
        verify(this.base).getChildByName("name");
    }

    @Test
    public void testGetChildByNameReturnsEmptyOptionalIfChildDoesNotExist() {
        when(this.base.getChildByName("doesNotExist")).thenReturn(null);

        final Optional<IPropertyAccessor> result = this.accessor.getChildByName("doesNotExist");

        assertNotNull(result);
        assertFalse("a missing child must result in an empty optional", result.isPresent());
        assertThat(result, is(Optional.empty()));
        verify(this.cache, never()).getAccessor(org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.eq(IPropertyAccessor.class));
    }

    @Test
    public void testGetChildByNamePassesTheGivenNameToTheBase() {
        final Base child = mock(Base.class);
        final IPropertyAccessor childAccessor = mock(IPropertyAccessor.class);

        when(this.base.getChildByName("given")).thenReturn(child);
        when(this.cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(childAccessor);

        assertTrue(this.accessor.getChildByName("given").isPresent());
        verify(this.base).getChildByName("given");
        verify(this.base, never()).getChildByName("other");
    }

    @Test
    public void testRepeatedCallsAreStable() {
        final Base child = mock(Base.class);
        final IPropertyAccessor childAccessor = mock(IPropertyAccessor.class);

        when(this.base.children()).thenReturn(ImmutableList.of(child));
        when(this.base.getChildByName("name")).thenReturn(child);
        when(this.cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(childAccessor);

        assertThat(this.accessor.children(), contains(childAccessor));
        assertThat(this.accessor.children(), contains(childAccessor));

        final Optional<IPropertyAccessor> once = this.accessor.getChildByName("name");
        final Optional<IPropertyAccessor> twice = this.accessor.getChildByName("name");

        assertTrue(once.isPresent());
        assertTrue(twice.isPresent());
        assertNotSame(once, twice);
        assertSame(childAccessor, once.get());
        assertSame(childAccessor, twice.get());
    }
}
