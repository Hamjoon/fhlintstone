/*
 * Tests for de.fhlintstone.accessors.model.BaseAccessorR5
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.r5.model.Base;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests for {@link BaseAccessorR5}.
 *
 * <p>{@code IAccessorCache} and the abstract FHIR type {@code Base} are supplied as Mockito
 * doubles (no concrete instance of either is reachable through the public API under test);
 * every expectation is verified through the recorded interactions.</p>
 */
public class BaseAccessorR5Test {

    private static final String RESOURCE_TYPE_NAME = "resourceType";

    private IAccessorCache cache;
    private Base base;
    private BaseAccessorR5 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        base = Mockito.mock(Base.class);
        accessor = new BaseAccessorR5(cache, base);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static Base mockChild() {
        return Mockito.mock(Base.class);
    }

    private static IPropertyAccessor mockPropertyAccessor() {
        return Mockito.mock(IPropertyAccessor.class);
    }

    private void stubAccessorFor(Base child, IPropertyAccessor propertyAccessor) {
        Mockito.when(cache.getAccessor(Mockito.same(child), Mockito.eq(IPropertyAccessor.class)))
                .thenReturn(propertyAccessor);
    }

    // ==================================================================
    // 1) constructor
    // ==================================================================

    @Test
    public void testConstructorCreatesAnAccessorForTheGivenBase() {
        BaseAccessorR5 subject = new BaseAccessorR5(cache, base);

        assertNotNull(subject);
        assertThat(subject, instanceOf(BaseAccessorR5.class));
        assertThat(subject, instanceOf(IBaseAccessor.class));
        assertThat(subject, instanceOf(IAccessor.class));
    }

    @Test
    public void testConstructorKeepsWorkingWithAnEmptyBase() {
        Base emptyBase = Mockito.mock(Base.class);

        BaseAccessorR5 subject = new BaseAccessorR5(cache, emptyBase);

        assertThat(subject.children().size(), assertEquals(0));
        assertFalse(subject.getChildByName(RESOURCE_TYPE_NAME).isPresent());
    }

    // ==================================================================
    // 2) toString()
    // ==================================================================

    @Test
    public void testToStringDelegatesToTheWrappedBase() {
        Mockito.when(base.toString()).thenReturn("{\"resourceType\":\"Patient\"}");

        BaseAccessorR5 subject = new BaseAccessorR5(cache, base);

        assertEquals("{\"resourceType\":\"Patient\"}", subject.toString());
        Mockito.verify(base).toString();
    }

    @Test
    public void testToStringReturnsEmptyStringWhenBaseRendersNothing() {
        Mockito.when(base.toString()).thenReturn("");

        assertEquals("", new BaseAccessorR5(cache, base).toString());
    }

    @Test
    public void testToStringIsNeverNullForAnyBaseRendering() {
        Mockito.when(base.toString()).thenReturn("<empty/>");

        assertThat(new BaseAccessorR5(cache, base).toString(), notNullValue());
    }

    // ==================================================================
    // 3) children()
    // ==================================================================

    @Test
    public void testChildrenMapsEveryChildToAPropertyAccessor() {
        Base first = mockChild();
        Base second = mockChild();
        Base third = mockChild();
        Mockito.when(base.children()).thenReturn(Arrays.asList(first, second, third));

        IPropertyAccessor firstAccessor = mockPropertyAccessor();
        IPropertyAccessor secondAccessor = mockPropertyAccessor();
        IPropertyAccessor thirdAccessor = mockPropertyAccessor();
        stubAccessorFor(first, firstAccessor);
        stubAccessorFor(second, secondAccessor);
        stubAccessorFor(third, thirdAccessor);

        ImmutableList<IPropertyAccessor> children = new BaseAccessorR5(cache, base).children();

        assertEquals(3, children.size());
        assertSame(firstAccessor, children.get(0));
        assertSame(secondAccessor, children.get(1));
        assertSame(thirdAccessor, children.get(2));
    }

    @Test
    public void testChildrenRequestsPropertyAccessorsFromTheCache() {
        Base first = mockChild();
        Base second = mockChild();
        Mockito.when(base.children()).thenReturn(Arrays.asList(first, second));
        stubAccessorFor(first, mockPropertyAccessor());
        stubAccessorFor(second, mockPropertyAccessor());

        new BaseAccessorR5(cache, base).children();

        Mockito.verify(cache).getAccessor(first, IPropertyAccessor.class);
        Mockito.verify(cache).getAccessor(second, IPropertyAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testChildrenReturnsEmptyListWhenBaseHasNoChildren() {
        Mockito.when(base.children()).thenReturn(Collections.<Base>emptyList());

        ImmutableList<IPropertyAccessor> children = new BaseAccessorR5(cache, base).children();

        assertNotNull(children);
        assertTrue(children.isEmpty());
        assertEquals(0, children.size());
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testChildrenResultIsAnImmutableList() {
        Base child = mockChild();
        Mockito.when(base.children()).thenReturn(Collections.singletonList(child));
        stubAccessorFor(child, mockPropertyAccessor());

        ImmutableList<IPropertyAccessor> children = new BaseAccessorR5(cache, base).children();

        assertThat(children, instanceOf(ImmutableList.class));
        try {
            children.add(mockPropertyAccessor());
            fail("Adding an element to the returned list must not be supported");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        try {
            children.set(0, mockPropertyAccessor());
            fail("Replacing an element of the returned list must not be supported");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testChildrenHandlesALargeNumberOfChildren() {
        final int childCount = 500;
        List<Base> children = new ArrayList<Base>();
        final Map<Base, IPropertyAccessor> registry = new IdentityHashMap<Base, IPropertyAccessor>();
        for (int i = 0; i < childCount; i++) {
            Base child = mockChild();
            children.add(child);
            registry.put(child, mockPropertyAccessor());
        }
        Mockito.when(base.children()).thenReturn(children);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class)))
                .thenAnswer(invocation -> registry.get(invocation.getArgument(0)));

        ImmutableList<IPropertyAccessor> result = new BaseAccessorR5(cache, base).children();

        assertEquals(childCount, result.size());
        for (int i = 0; i < childCount; i++) {
            assertSame(registry.get(children.get(i)), result.get(i));
        }
    }

    @Test
    public void testChildrenKeepsDuplicatedChildren() {
        Base duplicated = mockChild();
        Mockito.when(base.children()).thenReturn(Arrays.asList(duplicated, duplicated));
        IPropertyAccessor duplicatedAccessor = mockPropertyAccessor();
        stubAccessorFor(duplicated, duplicatedAccessor);

        ImmutableList<IPropertyAccessor> children = new BaseAccessorR5(cache, base).children();

        assertEquals(2, children.size());
        assertSame(duplicatedAccessor, children.get(0));
        assertSame(duplicatedAccessor, children.get(1));
        Mockito.verify(cache, Mockito.times(2)).getAccessor(duplicated, IPropertyAccessor.class);
    }

    @Test
    public void testChildrenIsRecomputedOnEveryInvocation() {
        Base child = mockChild();
        Mockito.when(base.children()).thenReturn(Collections.singletonList(child));
        stubAccessorFor(child, mockPropertyAccessor());

        BaseAccessorR5 subject = new BaseAccessorR5(cache, base);
        ImmutableList<IPropertyAccessor> firstCall = subject.children();
        ImmutableList<IPropertyAccessor> secondCall = subject.children();

        assertEquals(1, firstCall.size());
        assertEquals(1, secondCall.size());
        assertSame(firstCall.get(0), secondCall.get(0));
        Mockito.verify(cache, Mockito.times(2)).getAccessor(child, IPropertyAccessor.class);
    }

    @Test
    public void testChildrenDoesNotModifyTheListProvidedByTheBase() {
        Base first = mockChild();
        Base second = mockChild();
        List<Base> source = new ArrayList<Base>(Arrays.asList(first, second));
        Mockito.when(base.children()).thenReturn(source);
        stubAccessorFor(first, mockPropertyAccessor());
        stubAccessorFor(second, mockPropertyAccessor());

        new BaseAccessorR5(cache, base).children();

        assertEquals(2, source.size());
        assertSame(first, source.get(0));
        assertSame(second, source.get(1));
    }

    @Test
    public void testChildrenWorksWithAnUnmodifiableSourceList() {
        Base child = mockChild();
        Mockito.when(base.children())
                .thenReturn(Collections.unmodifiableList(Collections.singletonList(child)));
        IPropertyAccessor childAccessor = mockPropertyAccessor();
        stubAccessorFor(child, childAccessor);

        ImmutableList<IPropertyAccessor> children = new BaseAccessorR5(cache, base).children();

        assertEquals(1, children.size());
        assertSame(childAccessor, children.get(0));
    }

    @Test
    public void testChildrenThrowsNullPointerExceptionWhenTheCacheReturnsNull() {
        Base child = mockChild();
        Mockito.when(base.children()).thenReturn(Collections.singletonList(child));
        Mockito.when(cache.getAccessor(Mockito.same(child), Mockito.eq(IPropertyAccessor.class)))
                .thenReturn(null);

        try {
            new BaseAccessorR5(cache, base).children();
            fail("A null accessor produced by the cache must lead to a NullPointerException");
        } catch (NullPointerException expected) {
            // expected - ImmutableList.toImmutableList() rejects null elements
        }
    }

    @Test
    public void testChildrenPropagatesExceptionsRaisedByTheBase() {
        RuntimeException failure = new RuntimeException("children failed");
        Mockito.when(base.children()).thenThrow(failure);

        try {
            new BaseAccessorR5(cache, base).children();
            fail("The failure raised by the wrapped Base must be propagated");
        } catch (RuntimeException actual) {
            assertSame(failure, actual);
        }
    }

    // ==================================================================
    // 4) getChildByName(String)
    // ==================================================================

    @Test
    public void testGetChildByNameWrapsAnExistingChild() {
        Base child = mockChild();
        Mockito.when(base.getChildByName("family")).thenReturn(child);
        IPropertyAccessor expected = mockPropertyAccessor();
        stubAccessorFor(child, expected);

        Optional<IPropertyAccessor> result = new BaseAccessorR5(cache, base).getChildByName("family");

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        Mockito.verify(cache).getAccessor(child, IPropertyAccessor.class);
    }

    @Test
    public void testGetChildByNameUsesTheGivenNameAsLookupKey() {
        Base child = mockChild();
        Mockito.when(base.getChildByName("gender")).thenReturn(child);
        stubAccessorFor(child, mockPropertyAccessor());

        new BaseAccessorR5(cache, base).getChildByName("gender");

        Mockito.verify(base).getChildByName("gender");
        Mockito.verify(base, Mockito.times(1)).getChildByName("gender");
    }

    @Test
    public void testGetChildByNameReturnsEmptyOptionalWhenTheChildIsMissing() {
        Mockito.when(base.getChildByName("doesNotExist")).thenReturn(null);

        Optional<IPropertyAccessor> result = new BaseAccessorR5(cache, base).getChildByName("doesNotExist");

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void testGetChildByNameForwardsANullNameToTheBase() {
        Optional<IPropertyAccessor> result = new BaseAccessorR5(cache, base).getChildByName(null);

        assertEquals(Optional.empty(), result);
        Mockito.verify(base).getChildByName(null);
    }

    @Test
    public void testGetChildByNameForwardsAnEmptyNameToTheBase() {
        Mockito.when(base.getChildByName("")).thenReturn(null);

        Optional<IPropertyAccessor> result = new BaseAccessorR5(cache, base).getChildByName("");

        assertEquals(Optional.empty(), result);
        Mockito.verify(base).getChildByName("");
    }

    @Test
    public void testGetChildByNameQueriesTheCacheAgainOnEveryCall() {
        Base child = mockChild();
        IPropertyAccessor first = mockPropertyAccessor();
        IPropertyAccessor second = mockPropertyAccessor();
        Mockito.when(base.getChildByName("family")).thenReturn(child);
        Mockito.when(cache.getAccessor(Mockito.same(child), Mockito.eq(IPropertyAccessor.class)))
                .thenReturn(first, second);

        BaseAccessorR5 subject = new BaseAccessorR5(cache, base);

        assertSame(first, subject.getChildByName("family").orElse(null));
        assertSame(second, subject.getChildByName("family").orElse(null));
        Mockito.verify(cache, Mockito.times(2)).getAccessor(child, IPropertyAccessor.class);
    }

    @Test
    public void testGetChildByNameThrowsNullPointerExceptionWhenTheCacheReturnsNull() {
        Base child = mockChild();
        Mockito.when(base.getChildByName("family")).thenReturn(child);
        Mockito.when(cache.getAccessor(Mockito.same(child), Mockito.eq(IPropertyAccessor.class)))
                .thenReturn(null);

        try {
            new BaseAccessorR5(cache, base).getChildByName("family");
            fail("Optional.of(null) must lead to a NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testGetChildByNamePropagatesExceptionsRaisedByTheBase() {
        IllegalStateException failure = new IllegalStateException("lookup failed");
        Mockito.when(base.getChildByName("family")).thenThrow(failure);

        try {
            new BaseAccessorR5(cache, base).getChildByName("family");
            fail("The failure raised by the wrapped Base must be propagated");
        } catch (IllegalStateException actual) {
            assertSame(failure, actual);
        }
    }

    // ==================================================================
    // 5) usage of a null Base
    // ==================================================================

    @Test(expected = NullPointerException.class)
    public void testToStringThrowsNullPointerExceptionWhenTheBaseIsNull() {
        new BaseAccessorR5(cache, null).toString();
    }

    @Test(expected = NullPointerException.class)
    public void testChildrenThrowsNullPointerExceptionWhenTheBaseIsNull() {
        new BaseAccessorR5(cache, null).children();
    }

    @Test(expected = NullPointerException.class)
    public void testGetChildByNameThrowsNullPointerExceptionWhenTheBaseIsNull() {
        new BaseAccessorR5(cache, null).getChildByName("family");
    }

    // ==================================================================
    // 6) generated Object contract (sanity checks only)
    // ==================================================================

    @Test
    public void testEqualsIsReflexive() {
        assertEquals(accessor, accessor);
    }

    @Test
    public void testEqualsRejectsNullAndForeignObjects() {
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "not-an-accessor");
    }

    @Test
    public void testHashCodeIsStableForTheSameInstance() {
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }
}
