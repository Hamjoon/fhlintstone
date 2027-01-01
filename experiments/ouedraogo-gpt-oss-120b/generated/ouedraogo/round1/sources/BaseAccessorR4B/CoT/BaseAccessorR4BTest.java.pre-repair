package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import org.hl7.fhir.r4b.model.Base;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link BaseAccessorR4B}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Normal behaviour of each method</li>
 *   <li>Edge‑cases such as empty child lists, missing children, and null arguments</li>
 *   <li>Interaction with {@link IAccessorCache}</li>
 * </ul>
 *
 * Mockito is used **only** for the external FHIR {@link Base} class and the
 * {@link IAccessorCache} interface – both are outside the scope of the code under test.
 */
@RunWith(MockitoJUnitRunner.class)
public class BaseAccessorR4BTest {

    /* --------------------------------------------------------------------- *
     *  Helper implementations
     * --------------------------------------------------------------------- */

    /**
     * Very small concrete implementation of {@link IPropertyAccessor}
     * used as a stand‑in returned by the mocked {@link IAccessorCache}.
     */
    private static class DummyPropertyAccessor implements IPropertyAccessor {

        private final String name;

        DummyPropertyAccessor(String name) {
            this.name = name;
        }

        @Override public String getName() { return name; }
        @Override public String getTypeCode() { return "Dummy"; }
        @Override public String getDefinition() { return "Dummy definition"; }
        @Override public int getMinCardinality() { return 0; }
        @Override public int getMaxCardinality() { return 1; }
        @Override public ImmutableList<IBaseAccessor> getValues() { return ImmutableList.of(); }
        @Override public boolean hasValues() { return false; }
        @Override public boolean isList() { return false; }
    }

    /* --------------------------------------------------------------------- *
     *  1. Constructor & toString()
     * --------------------------------------------------------------------- */

    @Test
    public void testConstructorAndToString() {
        // Arrange
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Base base = Mockito.mock(Base.class);
        Mockito.when(base.toString()).thenReturn("Base[demo]");

        // Act
        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, base);
        String result = accessor.toString();

        // Assert
        assertEquals("Base[demo]", result);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCacheThrows() {
        // Arrange
        Base base = Mockito.mock(Base.class);

        // Act – should throw NPE because the superclass stores the cache and later
        // accessor methods dereference it. The class itself does not guard against null,
        // so a NPE is the expected behaviour.
        new BaseAccessorR4B(null, base);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullBaseThrows() {
        // Arrange
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Act – the accessor will keep a null reference; calling any method that
        // dereferences the base (e.g., toString) will cause NPE.
        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, null);
        accessor.toString(); // triggers NPE
    }

    /* --------------------------------------------------------------------- *
     *  2. children()
     * --------------------------------------------------------------------- */

    @Test
    public void testChildrenEmptyList() {
        // Arrange
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Base base = Mockito.mock(Base.class);
        Mockito.when(base.children()).thenReturn(ImmutableList.of()); // empty

        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, base);

        // Act
        ImmutableList<IPropertyAccessor> children = accessor.children();

        // Assert
        assertThat(children, is(empty()));
        // No interaction with the cache is expected because there are no children.
        Mockito.verifyNoInteractions(cache);
    }

    @Test
    public void testChildrenMultipleElements() {
        // Arrange
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Base child1 = Mockito.mock(Base.class);
        Base child2 = Mockito.mock(Base.class);
        Base child3 = Mockito.mock(Base.class);

        ImmutableList<Base> childList = ImmutableList.of(child1, child2, child3);
        Mockito.when(child1.toString()).thenReturn("child1");
        Mockito.when(child2.toString()).thenReturn("child2");
        Mockito.when(child3.toString()).thenReturn("child3");
        Mockito.when(child1.getClass()).thenReturn(Base.class);
        Mockito.when(child2.getClass()).thenReturn(Base.class);
        Mockito.when(child3.getClass()).thenReturn(Base.class);

        Mockito.when(base.children()).thenReturn(childList);
        // The cache must return a distinct IPropertyAccessor for each child.
        Mockito.when(cache.getAccessor(Mockito.eq(child1), Mockito.eq(IPropertyAccessor.class)))
               .thenReturn(new DummyPropertyAccessor("child1"));
        Mockito.when(cache.getAccessor(Mockito.eq(child2), Mockito.eq(IPropertyAccessor.class)))
               .thenReturn(new DummyPropertyAccessor("child2"));
        Mockito.when(cache.getAccessor(Mockito.eq(child3), Mockito.eq(IPropertyAccessor.class)))
               .thenReturn(new DummyPropertyAccessor("child3"));

        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, base);

        // Act
        ImmutableList<IPropertyAccessor> result = accessor.children();

        // Assert
        assertThat(result, hasSize(3));
        assertThat(result.get(0).getName(), is("child1"));
        assertThat(result.get(1).getName(), is("child2"));
        assertThat(result.get(2).getName(), is("child3"));

        // Verify that the cache was called exactly once per child.
        Mockito.verify(cache).getAccessor(child1, IPropertyAccessor.class);
        Mockito.verify(cache).getAccessor(child2, IPropertyAccessor.class);
        Mockito.verify(cache).getAccessor(child3, IPropertyAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }

    /* --------------------------------------------------------------------- *
     *  3. getChildByName()
     * --------------------------------------------------------------------- */

    @Test
    public void testGetChildByNameNotFound() {
        // Arrange
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Base base = Mockito.mock(Base.class);
        String missingName = "nonexistent";

        Mockito.when(base.getChildByName(missingName)).thenReturn(null);

        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, base);

        // Act
        Optional<IPropertyAccessor> result = accessor.getChildByName(missingName);

        // Assert
        assertFalse("Optional should be empty when child is not found", result.isPresent());
        Mockito.verify(cache, Mockito.never()).getAccessor(Mockito.any(), Mockito.eq(IPropertyAccessor.class));
    }

    @Test
    public void testGetChildByNameFound() {
        // Arrange
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Base base = Mockito.mock(Base.class);
        Base child = Mockito.mock(Base.class);
        String childName = "desired";

        Mockito.when(base.getChildByName(childName)).thenReturn(child);
        DummyPropertyAccessor dummyAccessor = new DummyPropertyAccessor(childName);
        Mockito.when(cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(dummyAccessor);

        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, base);

        // Act
        Optional<IPropertyAccessor> result = accessor.getChildByName(childName);

        // Assert
        assertTrue("Optional should contain a value when child exists", result.isPresent());
        IPropertyAccessor accessorReturned = result.get();
        assertEquals(childName, accessorReturned.getName());

        // Verify interaction with cache
        Mockito.verify(cache).getAccessor(child, IPropertyAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test(expected = NullPointerException.class)
    public void testGetChildByNameWithNullArgument() {
        // Arrange
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Base base = Mockito.mock(Base.class);
        // The mock will throw NPE when called with null, mimicking typical behavior.
        Mockito.when(base.getChildByName(null)).thenThrow(new NullPointerException("name is null"));

        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, base);

        // Act – should propagate the NPE
        accessor.getChildByName(null);
    }

    /* --------------------------------------------------------------------- *
     *  4. Defensive behaviour – cache returns null (should not happen but we test)
     * --------------------------------------------------------------------- */

    @Test
    public void testCacheReturnsNullForChild() {
        // Arrange
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Base base = Mockito.mock(Base.class);
        Base child = Mockito.mock(Base.class);
        String name = "foo";

        Mockito.when(base.getChildByName(name)).thenReturn(child);
        // Simulate a mis‑behaving cache that returns null instead of an accessor.
        Mockito.when(cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(null);

        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, base);

        // Act
        Optional<IPropertyAccessor> result = accessor.getChildByName(name);

        // Assert – the accessor should still wrap the Optional, but the value will be null.
        // Since the method wraps the result of getCache().getAccessor directly,
        // a null leads to Optional.of(null) which throws NPE; we verify that this
        // situation results in a NullPointerException.
        // (The implementation does not guard against a null return, so NPE is expected.)
        // The test therefore expects an exception.
        // Using try‑catch to assert the exception type.
        try {
            result.get(); // this line will trigger NPE
            fail("Expected NullPointerException because cache returned null");
        } catch (NullPointerException e) {
            // Expected path
        }
    }
}
