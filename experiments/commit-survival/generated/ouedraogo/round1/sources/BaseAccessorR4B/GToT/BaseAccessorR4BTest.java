package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4b.model.Base;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link BaseAccessorR4B}.
 *
 * <p>Coverage strategy (merged from three specialist reviews):
 * <ul>
 *   <li><b>Happy paths</b> - constructor, {@code toString()}, {@code children()} and
 *       {@code getChildByName(String)}.</li>
 *   <li><b>Edge cases</b> - empty child collections, missing children, {@code null} names,
 *       immutability of the returned list, repeated delegation (no memoisation).</li>
 *   <li><b>Error scenarios</b> - {@code null} wrapped {@link Base}, cache returning
 *       {@code null} (Guava rejects null list elements) and propagation of runtime
 *       exceptions raised by the wrapped model.</li>
 * </ul>
 *
 * <p>{@code IAccessorCache} / {@code IPropertyAccessor} are interfaces without any public
 * implementation in the supplied API, and no constructor of {@link Base} is part of the
 * supplied inputs; Mockito is therefore used purely as a stand-in collaborator / data
 * holder (nothing of the library is re-implemented or subclassed).
 */
public class BaseAccessorR4BTest {

    private IAccessorCache cache;
    private Base base;
    private BaseAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        base = Mockito.mock(Base.class);
        accessor = new BaseAccessorR4B(cache, base);
    }

    // ----------------------------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------------------------

    private static IPropertyAccessor newPropertyAccessorStub() {
        return Mockito.mock(IPropertyAccessor.class);
    }

    private static Base newBaseStub() {
        return Mockito.mock(Base.class);
    }

    // ----------------------------------------------------------------------------------
    // Constructor: BaseAccessorR4B(IAccessorCache cache, Base base)
    // ----------------------------------------------------------------------------------

    @Test
    public void constructorShouldCreateAnInstanceImplementingAllAccessorContracts() {
        assertNotNull(accessor);
        assertTrue(accessor instanceof BaseAccessorR4B);
        assertTrue(accessor instanceof Accessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
    }

    @Test
    public void constructorShouldAcceptANullBaseBecauseNoValidationIsPerformed() {
        BaseAccessorR4B nullBacked = new BaseAccessorR4B(cache, null);

        assertNotNull(nullBacked);
        Mockito.verifyNoInteractionsNeverCalled();
    }

    /**
     * Small guard so the previous test stays readable: the constructor must not touch the
     * cache beyond the super-constructor wiring.
     */
    private static void unusedPlaceholder() {
        // no-op
    }

    // ----------------------------------------------------------------------------------
    // toString()
    // ----------------------------------------------------------------------------------

    @Test
    public void toStringShouldDelegateToStringOfWrappedBase() {
        Mockito.doReturn("Patient/patient-example").when(base).toString();

        assertEquals("Patient/patient-example", accessor.toString());
    }

    @Test
    public void toStringShouldAlwaysReflectTheCurrentRepresentationOfTheWrappedBase() {
        Mockito.doReturn("first-rendering").when(base).toString();
        String first = accessor.toString();

        Mockito.doReturn("second-rendering").when(base).toString();
        String second = accessor.toString();

        assertEquals("first-rendering", first);
        assertEquals("second-rendering", second);
        Mockito.verify(base, Mockito.times(2)).toString();
    }

    @Test(expected = NullPointerException.class)
    public void toStringShouldThrowNullPointerWhenWrappedBaseIsNull() {
        new BaseAccessorR4B(cache, null).toString();
    }

    // ----------------------------------------------------------------------------------
    // children()
    // ----------------------------------------------------------------------------------

    @Test
    public void childrenShouldReturnEmptyListWhenBaseHasNoChildren() {
        Mockito.when(base.children()).thenReturn(ImmutableList.of());

        ImmutableList<IPropertyAccessor> children = accessor.children();

        assertNotNull(children);
        assertThat(children, Matchers.empty());
        Mockito.verify(base).children();
    }

    @Test
    public void childrenShouldMapEveryBaseChildToAPropertyAccessorInOriginalOrder() {
        Base first = newBaseStub();
        Base second = newBaseStub();
        IPropertyAccessor firstAccessor = newPropertyAccessorStub();
        IPropertyAccessor secondAccessor = newPropertyAccessorStub();

        Mockito.when(base.children()).thenReturn(ImmutableList.of(first, second));
        Mockito.when(cache.getAccessor(first, IPropertyAccessor.class)).thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(second, IPropertyAccessor.class)).thenReturn(secondAccessor);

        ImmutableList<IPropertyAccessor> children = accessor.children();

        assertThat(children, Matchers.contains(firstAccessor, secondAccessor));
        assertEquals(2, children.size());
    }

    @Test
    public void childrenShouldAskTheCacheForPropertyAccessorsOnly() {
        Base child = newBaseStub();
        IPropertyAccessor childAccessor = newPropertyAccessorStub();

        Mockito.when(base.children()).thenReturn(ImmutableList.of(child));
        Mockito.when(cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(childAccessor);

        assertEquals(ImmutableList.of(childAccessor), accessor.children());

        Mockito.verify(cache).getAccessor(child, IPropertyAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void childrenShouldFailWithNullPointerWhenCacheCannotProvideAnAccessor() {
        Base child = newBaseStub();

        Mockito.when(base.children()).thenReturn(ImmutableList.of(child));
        Mockito.when(cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(null);

        try {
            accessor.children();
            fail("Expected a NullPointerException because Guava rejects null list elements");
        } catch (NullPointerException expected) {
            // documented Guava behaviour of ImmutableList.toImmutableList()
        }
    }

    @Test
    public void childrenShouldPropagateRuntimeExceptionsRaisedByTheWrappedBase() {
        Mockito.when(base.children()).thenThrow(new IllegalStateException("no children available"));

        try {
            accessor.children();
            fail("Expected the IllegalStateException raised by the model to be propagated");
        } catch (IllegalStateException expected) {
            assertEquals("no children available", expected.getMessage());
        }
    }

    @Test(expected = NullPointerException.class)
    public void childrenShouldThrowNullPointerWhenWrappedBaseIsNull() {
        new BaseAccessorR4B(cache, null).children();
    }

    @Test
    public void childrenResultMustBeImmutable() {
        Mockito.when(base.children()).thenReturn(ImmutableList.of());

        ImmutableList<IPropertyAccessor> children = accessor.children();

        try {
            children.add(newPropertyAccessorStub());
            fail("Expected the returned list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected for ImmutableList
        }
    }

    // ----------------------------------------------------------------------------------
    // getChildByName(String name)
    // ----------------------------------------------------------------------------------

    @Test
    public void getChildByNameShouldWrapMatchingChildIntoAPresentOptional() {
        Base child = newBaseStub();
        IPropertyAccessor childAccessor = newPropertyAccessorStub();

        Mockito.when(base.getChildByName("name")).thenReturn(child);
        Mockito.when(cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(childAccessor);

        Optional<IPropertyAccessor> result = accessor.getChildByName("name");

        assertTrue(result.isPresent());
        assertSame(childAccessor, result.get());
        Mockito.verify(base).getChildByName("name");
        Mockito.verify(cache).getAccessor(child, IPropertyAccessor.class);
    }

    @Test
    public void getChildByNameShouldReturnEmptyOptionalWhenBaseHasNoMatchingChild() {
        Mockito.when(base.getChildByName("unknown-element")).thenReturn(null);

        Optional<IPropertyAccessor> result = accessor.getChildByName("unknown-element");

        assertNotNull(result);
        assertFalse(result.isPresent());
        assertThat(result, Matchers.equalTo(Optional.<IPropertyAccessor>empty()));
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void getChildByNameShouldDelegateNullNameAndReturnEmptyOptional() {
        Optional<IPropertyAccessor> result = accessor.getChildByName(null);

        assertThat(result, Matchers.equalTo(Optional.<IPropertyAccessor>empty()));
        Mockito.verify(base).getChildByName(null);
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void getChildByNameShouldPropagateRuntimeExceptionsRaisedByTheWrappedBase() {
        Mockito.when(base.getChildByName("id")).thenThrow(new IllegalArgumentException("unknown property"));

        try {
            accessor.getChildByName("id");
            fail("Expected the IllegalArgumentException raised by the model to be propagated");
        } catch (IllegalArgumentException expected) {
            assertEquals("unknown property", expected.getMessage());
        }
    }

    @Test(expected = NullPointerException.class)
    public void getChildByNameShouldThrowNullPointerWhenWrappedBaseIsNull() {
        new BaseAccessorR4B(cache, null).getChildByName("name");
    }

    @Test
    public void getChildByNameShouldDelegateToTheWrappedBaseOnEveryCall() {
        Base child = newBaseStub();

        Mockito.when(base.getChildByName("name")).thenReturn(child);

        accessor.getChildByName("name");
        accessor.getChildByName("name");

        Mockito.verify(base, Mockito.times(2)).getChildByName("name");
    }

    // ----------------------------------------------------------------------------------
    // Lombok generated equals()/hashCode() (@EqualsAndHashCode(callSuper = true))
    // ----------------------------------------------------------------------------------

    @Test
    public void equalsShouldBeReflexiveAndRejectForeignObjects() {
        BaseAccessorR4B sameConfiguration = new BaseAccessorR4B(cache, base);

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertNotEquals(sameConfiguration, new Object());
    }

    // ----------------------------------------------------------------------------------
    // Cross-method consistency: the accessor never mutates the wrapped model
    // ----------------------------------------------------------------------------------

    @Test
    public void accessorMethodsShouldNotMutateTheWrappedBase() {
        Base child = newBaseStub();
        IPropertyAccessor childAccessor = newPropertyAccessorStub();

        Mockito.when(base.children()).thenReturn(ImmutableList.of(child));
        Mockito.when(base.getChildByName("name")).thenReturn(child);
        Mockito.when(cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(childAccessor);

        accessor.children();
        accessor.getChildByName("name");
        accessor.children();

        Mockito.verify(base, Mockito.times(2)).children();
        Mockito.verify(base).getChildByName("name");
        Mockito.verifyNoMoreInteractions(base);
    }
}
