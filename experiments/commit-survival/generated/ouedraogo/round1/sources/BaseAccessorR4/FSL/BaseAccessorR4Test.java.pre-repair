package de.fhlintstone.accessors.model;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.hl7.fhir.r4.model.Base;
import org.junit.Test;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;

/**
 * Tests for {@link BaseAccessorR4}.
 */
public class BaseAccessorR4Test {

    private static final String CHILD_NAME = "value";

    /**
     * The accessor cache is managed externally, therefore a test double is used here.
     */
    private final IAccessorCache cache = mock(IAccessorCache.class);

    private BaseAccessorR4 newAccessor(final Base base) {
        return new BaseAccessorR4(cache, base);
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorForGivenBase() {
        final Base base = mock(Base.class);

        final BaseAccessorR4 accessor = newAccessor(base);

        assertThat(accessor, is(notNullValue()));
        assertThat(accessor, is(instanceOf(BaseAccessorR4.class)));
        assertThat(accessor, is(instanceOf(IBaseAccessor.class)));
        assertThat(accessor, is(instanceOf(IAccessor.class)));
        assertThat(accessor, is(instanceOf(Accessor.class)));
    }

    // ------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------

    @Test
    public void testToStringDelegatesToWrappedBase() {
        final Base base = mock(Base.class);
        doReturn("Patient/[Patient.id=1]").when(base).toString();

        final BaseAccessorR4 accessor = newAccessor(base);

        assertEquals("Patient/[Patient.id=1]", accessor.toString());
    }

    @Test
    public void testToStringHandlesEmptyRepresentation() {
        final Base base = mock(Base.class);
        doReturn("").when(base).toString();

        final BaseAccessorR4 accessor = newAccessor(base);

        assertEquals("", accessor.toString());
    }

    @Test
    public void testToStringIsEvaluatedOnEveryCall() {
        final Base base = mock(Base.class);
        doReturn("first", "second").when(base).toString();

        final BaseAccessorR4 accessor = newAccessor(base);

        assertEquals("first", accessor.toString());
        assertEquals("second", accessor.toString());
        verify(base, times(2)).toString();
    }

    // ------------------------------------------------------------------
    // children()
    // ------------------------------------------------------------------

    @Test
    public void testChildrenIsEmptyIfBaseHasNoChildren() {
        final Base base = mock(Base.class);
        when(base.children()).thenReturn(Collections.<Base>emptyList());

        final ImmutableList<IPropertyAccessor> children = newAccessor(base).children();

        assertThat(children, is(notNullValue()));
        assertTrue(children.isEmpty());
        assertEquals(0, children.size());
        verify(cache, never()).getAccessor(any(), eq(IPropertyAccessor.class));
    }

    @Test
    public void testChildrenWrapsEveryChildOfTheBaseInOrder() {
        final Base firstChild = mock(Base.class);
        final Base secondChild = mock(Base.class);
        final Base thirdChild = mock(Base.class);
        final Base base = mock(Base.class);
        when(base.children()).thenReturn(Arrays.asList(firstChild, secondChild, thirdChild));

        final IPropertyAccessor firstAccessor = mock(IPropertyAccessor.class);
        final IPropertyAccessor secondAccessor = mock(IPropertyAccessor.class);
        final IPropertyAccessor thirdAccessor = mock(IPropertyAccessor.class);
        when(cache.getAccessor(same(firstChild), eq(IPropertyAccessor.class))).thenReturn(firstAccessor);
        when(cache.getAccessor(same(secondChild), eq(IPropertyAccessor.class))).thenReturn(secondAccessor);
        when(cache.getAccessor(same(thirdChild), eq(IPropertyAccessor.class))).thenReturn(thirdAccessor);

        final ImmutableList<IPropertyAccessor> children = newAccessor(base).children();

        assertEquals(3, children.size());
        assertSame(firstAccessor, children.get(0));
        assertSame(secondAccessor, children.get(1));
        assertSame(thirdAccessor, children.get(2));
        verify(cache, times(3)).getAccessor(any(), eq(IPropertyAccessor.class));
    }

    @Test
    public void testChildrenRequestsPropertyAccessorsFromTheCache() {
        final Base child = mock(Base.class);
        final Base base = mock(Base.class);
        when(base.children()).thenReturn(Collections.singletonList(child));
        final IPropertyAccessor propertyAccessor = mock(IPropertyAccessor.class);
        when(cache.getAccessor(same(child), eq(IPropertyAccessor.class))).thenReturn(propertyAccessor);

        final ImmutableList<IPropertyAccessor> children = newAccessor(base).children();

        assertThat(children, is(notNullValue()));
        assertEquals(1, children.size());
        verify(cache).getAccessor(same(child), eq(IPropertyAccessor.class));
        verify(cache, never()).getAccessor(any());
    }

    @Test
    public void testChildrenReflectsCurrentStateOfWrappedBase() {
        final Base child = mock(Base.class);
        final Base base = mock(Base.class);
        when(base.children()).thenReturn(Collections.<Base>emptyList(), Collections.singletonList(child));

        final IPropertyAccessor propertyAccessor = mock(IPropertyAccessor.class);
        when(cache.getAccessor(same(child), eq(IPropertyAccessor.class))).thenReturn(propertyAccessor);

        final BaseAccessorR4 accessor = newAccessor(base);

        assertTrue(accessor.children().isEmpty());

        final ImmutableList<IPropertyAccessor> children = accessor.children();
        assertEquals(1, children.size());
        assertSame(propertyAccessor, children.get(0));
    }

    @Test
    public void testChildrenResultIsImmutable() {
        final Base base = mock(Base.class);
        when(base.children()).thenReturn(Collections.singletonList(mock(Base.class)));
        final IPropertyAccessor propertyAccessor = mock(IPropertyAccessor.class);
        when(cache.getAccessor(any(), eq(IPropertyAccessor.class))).thenReturn(propertyAccessor);

        final ImmutableList<IPropertyAccessor> children = newAccessor(base).children();

        try {
            children.add(mock(IPropertyAccessor.class));
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
        assertEquals(1, children.size());
    }

    // ------------------------------------------------------------------
    // getChildByName()
    // ------------------------------------------------------------------

    @Test
    public void testGetChildByNameReturnsEmptyOptionalIfBaseHasNoSuchChild() {
        final Base base = mock(Base.class);
        when(base.getChildByName(CHILD_NAME)).thenReturn(null);

        final Optional<IPropertyAccessor> child = newAccessor(base).getChildByName(CHILD_NAME);

        assertThat(child, is(notNullValue()));
        assertTrue(child.isPresent() == false);
        assertFalse(child.isPresent());
        verify(base).getChildByName(CHILD_NAME);
        verify(cache, never()).getAccessor(any(), eq(IPropertyAccessor.class));
    }

    @Test
    public void testGetChildByNameReturnsEmptyOptionalForUnknownName() {
        final Base base = mock(Base.class);
        when(base.getChildByName("does.not.exist")).thenReturn(null);

        assertThat(newAccessor(base).getChildByName("does.not.exist"), is(nullValue()));
    }

    @Test
    public void testGetChildByNameWrapsExistingChild() {
        final Base child = mock(Base.class);
        final Base base = mock(Base.class);
        when(base.getChildByName(CHILD_NAME)).thenReturn(child);

        final IPropertyAccessor expected = mock(IPropertyAccessor.class);
        when(cache.getAccessor(same(child), eq(IPropertyAccessor.class))).thenReturn(expected);

        final Optional<IPropertyAccessor> result = newAccessor(base).getChildByName(CHILD_NAME);

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        verify(base).getChildByName(CHILD_NAME);
        verify(cache).getAccessor(same(child), eq(IPropertyAccessor.class));
    }

    @Test
    public void testGetChildByNameUsesGivenNameOnlyOnce() {
        final Base child = mock(Base.class);
        final Base base = mock(Base.class);
        when(base.getChildByName(CHILD_NAME)).thenReturn(child);
        when(cache.getAccessor(same(child), eq(IPropertyAccessor.class))).thenReturn(mock(IPropertyAccessor.class));

        final BaseAccessorR4 accessor = newAccessor(base);

        accessor.getChildByName(CHILD_NAME);
        accessor.getChildByName(CHILD_NAME);

        verify(base, times(2)).getChildByName(CHILD_NAME);
        verify(cache, times(2)).getAccessor(same(child), eq(IPropertyAccessor.class));
    }

    @Test
    public void testGetChildByNameAndChildrenAreIndependent() {
        final Base namedChild = mock(Base.class);
        final Base base = mock(Base.class);
        when(base.getChildByName(CHILD_NAME)).thenReturn(namedChild);
        when(base.children()).thenReturn(Collections.<Base>emptyList());

        final IPropertyAccessor namedAccessor = mock(IPropertyAccessor.class);
        when(cache.getAccessor(same(namedChild), eq(IPropertyAccessor.class))).thenReturn(namedAccessor);

        final BaseAccessorR4 accessor = newAccessor(base);

        final List<IPropertyAccessor> children = accessor.children();
        final Optional<IPropertyAccessor> child = accessor.getChildByName(CHILD_NAME);

        assertTrue(children.isEmpty());
        assertTrue(child.isPresent());
        assertSame(namedAccessor, child.get());
    }
}
