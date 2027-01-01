// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4
// public ImmutableList<ICanonicalTypeAccessor> getProfile()
public class ElementTypeRefComponentAccessorR4_getProfile_2_STest {

    @Test
    public void testGetProfile() {
        // The accessor is bound to an accessor cache and to the wrapped component.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ElementTypeRefComponent component = Mockito.mock(ElementTypeRefComponent.class);

        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, component);

        // Calling getProfile() must never blow up, even if the wrapped component
        // carries no profile information at all.
        assertNotNull("getProfile() must return a list", accessor.getProfile());

        // A component without any profile entries yields an empty (immutable) list.
        assertThat(accessor.getProfile(), Matchers.not(Matchers.nullValue()));
        assertThat(accessor.getProfile(), Matchers.empty());

        // Repeated calls are stable/idempotent - the accessor does not consume state.
        assertThat(accessor.getProfile(), Matchers.is(accessor.getProfile()));
    }
}
