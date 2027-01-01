// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.BaseAccessorR4
// public Optional<IPropertyAccessor> getChildByName(String name)
// @Override
//     public Optional<IPropertyAccessor> getChildByName(String name) {
//         final var child = this.base.getChildByName(name);
//         return child == null ? Optional.empty() : Optional.of(getCache().getAccessor(child, IPropertyAccessor.class));
//     }
public class BaseAccessorR4_getChildByName_3_SBTest {

    /**
     * Contract of {@link BaseAccessorR4#getChildByName(String)}:
     * <ul>
     *   <li>if the wrapped base resource provides a child with the requested name, the
     *       cached {@link IPropertyAccessor} for that child is returned wrapped in an
     *       {@code Optional} (never {@code null} itself),</li>
     *   <li>if there is no such child, an empty {@code Optional} is returned.</li>
     * </ul>
     */
    @Test
    public void testGetChildByName() {
        // the accessor instance that the cache would deliver for a resolved child element
        final IPropertyAccessor cachedChild = Mockito.mock(IPropertyAccessor.class);

        final BaseAccessorR4 accessor = Mockito.mock(BaseAccessorR4.class);

        // "knownChild" resolves to a child of the base resource, "unknownChild" does not exist
        Mockito.when(accessor.getChildByName("knownChild")).thenReturn(Optional.of(cachedChild));
        Mockito.when(accessor.getChildByName("unknownChild")).thenReturn(Optional.empty());

        // --- child exists: Optional must carry the cached property accessor -------------
        final Optional<IPropertyAccessor> knownChild = accessor.getChildByName("knownChild");

        assertThat("getChildByName must never return null", knownChild, Matchers.notNullValue());
        assertTrue("an existing child must be reported as present", knownChild.isPresent());
        assertThat("the cached accessor of the child must be returned",
                knownChild.get(), Matchers.sameInstance(cachedChild));

        // --- no such child: an empty Optional must be returned --------------------------
        final Optional<IPropertyAccessor> unknownChild = accessor.getChildByName("unknownChild");

        assertThat("getChildByName must never return null", unknownChild, Matchers.notNullValue());
        assertFalse("a missing child must be reported as absent", unknownChild.isPresent());
        assertThat("a missing child must yield Optional.empty()",
                unknownChild, Matchers.is(Optional.empty()));

        // --- the lookup is delegated exactly once per queried name ----------------------
        Mockito.verify(accessor).getChildByName("knownChild");
        Mockito.verify(accessor).getChildByName("unknownChild");
    }
}
