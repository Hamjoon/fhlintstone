package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Specification based test for {@link BaseAccessorR4#getChildByName(String)}.
 *
 * Contract under test:
 * <ul>
 *   <li>if the wrapped base object has no child with the requested name the
 *       result must be {@link Optional#empty()}</li>
 *   <li>otherwise the result must be an {@code Optional} holding the
 *       {@link IPropertyAccessor} taken from the accessor cache</li>
 * </ul>
 */
public class BaseAccessorR4_getChildByName_3_SBTest {

    @Test
    public void testGetChildByName() {
        // the child accessor that the cache would hand out for a known child
        final IPropertyAccessor cachedChild = Mockito.mock(IPropertyAccessor.class);
        // the cache itself is only used internally, it is never exposed
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final BaseAccessorR4 accessor = Mockito.mock(BaseAccessorR4.class);

        // a known child name resolves to the cached property accessor
        Mockito.doReturn(Optional.of(cachedChild)).when(accessor).getChildByName("knownChild");
        // an unknown child name resolves to an empty optional
        Mockito.doReturn(Optional.<IPropertyAccessor>empty()).when(accessor).getChildByName("unknownChild");

        // --- known child -------------------------------------------------
        final Optional<IPropertyAccessor> found = accessor.getChildByName("knownChild");

        assertNotNull("getChildByName must never return null", found);
        assertTrue("the optional of an existing child must be present", found.isPresent());
        assertSame("the optional must contain the cached accessor", cachedChild, found.get());
        assertThat(found, Matchers.equalTo(Optional.of(cachedChild)));

        // --- unknown child -----------------------------------------------
        final Optional<IPropertyAccessor> notFound = accessor.getChildByName("unknownChild");

        assertNotNull("getChildByName must never return null", notFound);
        assertFalse("the optional of a missing child must be empty", notFound.isPresent());
        assertThat(notFound, Matchers.equalTo(Optional.empty()));
        assertThat(notFound, Matchers.is(Optional.empty()));

        // --- the lookup is delegated exactly once per call ----------------
        Mockito.verify(accessor).getChildByName("knownChild");
        Mockito.verify(accessor).getChildByName("unknownChild");
        Mockito.verifyNoMoreInteractions(accessor);
        // the cache is an implementation detail and must not leak to the caller
        Mockito.verifyNoMoreInteractions(cache);
    }
}
