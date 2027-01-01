package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.Base;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link BaseAccessorR5}.
 *
 * <p>The two collaborators ({@link IAccessorCache} and the HAPI {@link Base}) have no
 * public constructor or factory in the published API surface, so they are supplied as
 * test doubles. Only those dependencies are substituted - every assertion below targets
 * the behaviour owned by {@code BaseAccessorR5} itself.</p>
 */
public class BaseAccessorR5Test {

    private IAccessorCache cache;
    private Base base;
    private BaseAccessorR5 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.base = Mockito.mock(Base.class);
        this.accessor = new BaseAccessorR5(this.cache, this.base);
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorRetainsBothCollaborators() {
        final BaseAccessorR5 underTest = new BaseAccessorR5(this.cache, this.base);

        assertNotNull(underTest);
        // the wrapped Base is only observable through toString()
        assertEquals(this.base.toString(), underTest.toString());
        // nothing may be resolved eagerly during construction
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void constructorAcceptsANullBaseWithoutFailing() {
        final BaseAccessorR5 underTest = new BaseAccessorR5(this.cache, null);

        assertNotNull(underTest);
    }

    @Test
    public void constructorAndChildResolutionBehaveWhenNoCacheIsProvided() {
        final BaseAccessorR5 cacheless = new BaseAccessorR5(null, this.base);
        assertNotNull(cacheless);

        // no child to resolve => the missing cache is never dereferenced
        Mockito.when(this.base.children()).thenReturn(ImmutableList.of());
        assertTrue(cacheless.children().isEmpty());

        // as soon as a child has to be wrapped the missing cache blows up
        final Base child = Mockito.mock(Base.class);
        Mockito.when(this.base.children()).thenReturn(ImmutableList.of(child));
        try {
            cacheless.children();
            fail("Expected a NullPointerException because no accessor cache was provided");
        } catch (final NullPointerException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------

    @Test
    public void toStringDelegatesToTheWrappedBase() {
        assertEquals(this.base.toString(), this.accessor.toString());
        Mockito.verify(this.base).toString();
    }

    @Test
    public void toStringReflectsTheWrappedBaseOnly() {
        final Base otherBase = Mockito.mock(Base.class);
        final BaseAccessorR5 otherAccessor = new BaseAccessorR5(this.cache, otherBase);

        assertEquals(this.base.toString(), this.accessor.toString());
        assertEquals(otherBase.toString(), otherAccessor.toString());
        assertNotEquals(this.base.toString(), otherBase.toString());
    }

    @Test
    public void toStringFailsWhenNoBaseWasProvided() {
        final BaseAccessorR5 underTest = new BaseAccessorR5(this.cache, null);

        try {
            underTest.toString();
            fail("Expected a NullPointerException because no Base was wrapped");
        } catch (final NullPointerException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // children()
    // ------------------------------------------------------------------

    @Test
    public void childrenWrapsEveryChildInDeclarationOrder() {
        final Base firstChild = Mockito.mock(Base.class);
        final Base secondChild = Mockito.mock(Base.class);
        final IPropertyAccessor firstAccessor = Mockito.mock(IPropertyAccessor.class);
        final IPropertyAccessor secondAccessor = Mockito.mock(IPropertyAccessor.class);

        Mockito.when(this.base.children()).thenReturn(ImmutableList.of(firstChild, secondChild));
        Mockito.when(this.cache.getAccessor(firstChild, IPropertyAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(this.cache.getAccessor(secondChild, IPropertyAccessor.class)).thenReturn(secondAccessor);

        final ImmutableList<IPropertyAccessor> children = this.accessor.children();

        assertEquals(2, children.size());
        assertEquals(ImmutableList.of(firstAccessor, secondAccessor), children);
        assertSame(firstAccessor, children.get(0));
        assertSame(secondAccessor, children.get(1));

        Mockito.verify(this.base).children();
        Mockito.verify(this.cache).getAccessor(firstChild, IPropertyAccessor.class);
        Mockito.verify(this.cache).getAccessor(secondChild, IPropertyAccessor.class);
    }

    @Test
    public void childrenIsEmptyWhenTheBaseHasNoChildren() {
        Mockito.when(this.base.children()).thenReturn(ImmutableList.of());

        final ImmutableList<IPropertyAccessor> children = this.accessor.children();

        assertNotNull(children);
        assertTrue(children.isEmpty());
        Mockito.verify(this.base).children();
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void childrenIsReturnedAsAnImmutableList() {
        Mockito.when(this.base.children()).thenReturn(ImmutableList.of());

        final ImmutableList<IPropertyAccessor> children = this.accessor.children();

        try {
            children.add(Mockito.mock(IPropertyAccessor.class));
            fail("Expected the returned children list to be immutable");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void childrenFailsWhenTheCacheCannotResolveAChild() {
        final Base child = Mockito.mock(Base.class);
        Mockito.when(this.base.children()).thenReturn(ImmutableList.of(child));
        Mockito.when(this.cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(null);

        try {
            this.accessor.children();
            fail("Expected a NullPointerException because the collected accessor was null");
        } catch (final NullPointerException expected) {
            // expected - the immutable-list collector rejects null elements
        }
    }

    @Test
    public void childrenPropagatesFailuresRaisedByTheCache() {
        final Base child = Mockito.mock(Base.class);
        Mockito.when(this.base.children()).thenReturn(ImmutableList.of(child));
        Mockito.when(this.cache.getAccessor(child, IPropertyAccessor.class))
                .thenThrow(new IllegalStateException("no accessor registered"));

        try {
            this.accessor.children();
            fail("Expected the cache failure to propagate unchanged");
        } catch (final IllegalStateException expected) {
            assertEquals("no accessor registered", expected.getMessage());
        }
    }

    @Test
    public void childrenFailsWhenTheBaseReportsANullChildList() {
        Mockito.doReturn(null).when(this.base).children();

        try {
            this.accessor.children();
            fail("Expected a NullPointerException because the child list was null");
        } catch (final NullPointerException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // getChildByName(String)
    // ------------------------------------------------------------------

    @Test
    public void getChildByNameWrapsTheMatchingChild() {
        final Base child = Mockito.mock(Base.class);
        final IPropertyAccessor propertyAccessor = Mockito.mock(IPropertyAccessor.class);

        Mockito.when(this.base.getChildByName("name")).thenReturn(child);
        Mockito.when(this.cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(propertyAccessor);

        final Optional<IPropertyAccessor> result = this.accessor.getChildByName("name");

        assertTrue(result.isPresent());
        assertSame(propertyAccessor, result.get());
        Mockito.verify(this.base).getChildByName("name");
        Mockito.verify(this.cache).getAccessor(child, IPropertyAccessor.class);
    }

    @Test
    public void getChildByNameIsEmptyWhenNoChildMatches() {
        Mockito.when(this.base.getChildByName("missing")).thenReturn(null);

        final Optional<IPropertyAccessor> result = this.accessor.getChildByName("missing");

        assertNotNull(result);
        assertFalse(result.isPresent());
        assertEquals(Optional.<IPropertyAccessor>empty(), result);
        assertNullValue(result.orElse(null));
        Mockito.verify(this.base).getChildByName("missing");
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void getChildByNameDelegatesEvenForANullName() {
        Mockito.when(this.base.getChildByName(null)).thenReturn(null);

        final Optional<IPropertyAccessor> result = this.accessor.getChildByName(null);

        assertFalse(result.isPresent());
        Mockito.verify(this.base).getChildByName(null);
        Mockito.verifyNoMoreInteractions(this.cache);
    }

    @Test
    public void getChildByNameResolvesEachNameIndependently() {
        final Base idChild = Mockito.mock(Base.class);
        final Base valueChild = Mockito.mock(Base.class);
        final IPropertyAccessor idAccessor = Mockito.mock(IPropertyAccessor.class);
        final IPropertyAccessor valueAccessor = Mockito.mock(IPropertyAccessor.class);

        Mockito.when(this.base.getChildByName("id")).thenReturn(idChild);
        Mockito.when(this.base.getChildByName("value")).thenReturn(valueChild);
        Mockito.when(this.cache.getAccessor(idChild, IPropertyAccessor.class)).thenReturn(idAccessor);
        Mockito.when(this.cache.getAccessor(valueChild, IPropertyAccessor.class)).thenReturn(valueAccessor);

        final Optional<IPropertyAccessor> id = this.accessor.getChildByName("id");
        final Optional<IPropertyAccessor> value = this.accessor.getChildByName("value");

        assertTrue(id.isPresent());
        assertTrue(value.isPresent());
        assertNotSame(id.get(), value.get());
        assertEquals(idAccessor, id.get());
        assertEquals(valueAccessor, value.get());
    }

    @Test
    public void getChildByNameFailsWhenTheCacheCannotWrapTheChild() {
        final Base child = Mockito.mock(Base.class);
        Mockito.when(this.base.getChildByName("name")).thenReturn(child);
        Mockito.when(this.cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(null);

        try {
            this.accessor.getChildByName("name");
            fail("Expected a NullPointerException because Optional.of rejects null");
        } catch (final NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void getChildByNamePropagatesFailuresRaisedByTheCache() {
        final Base child = Mockito.mock(Base.class);
        Mockito.when(this.base.getChildByName("name")).thenReturn(child);
        Mockito.when(this.cache.getAccessor(child, IPropertyAccessor.class))
                .thenThrow(new IllegalArgumentException("unsupported model object"));

        try {
            this.accessor.getChildByName("name");
            fail("Expected the cache failure to propagate unchanged");
        } catch (final IllegalArgumentException expected) {
            assertEquals("unsupported model object", expected.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Contract sanity
    // ------------------------------------------------------------------

    @Test
    public void accessorImplementsTheBaseAccessorContract() {
        assertTrue(this.accessor instanceof IBaseAccessor);
        assertTrue(this.accessor instanceof Accessor);
    }

    /** Small helper so the "miss" case also asserts the unwrapped value is absent. */
    private static void assertNullValue(final Object value) {
        assertEquals(null, value);
    }
}
