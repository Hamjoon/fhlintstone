// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Unit test for {@link BaseAccessorR4B#getChildByName(String)}.
 */
public class BaseAccessorR4B_getChildByName_3_STest {

    @Test
    public void testGetChildByName() {
        // Collaborators of the accessor are replaced by mocks so that the
        // lookup can be exercised in isolation.
        Accessor parent = Mockito.mock(Accessor.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // The constructor expects the cache first and the parent accessor second.
        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, parent);

        // Contract: getChildByName always delivers an Optional, never null.
        Optional<?> result = accessor.getChildByName("someChildName");
        assertThat("getChildByName must never return null", result, Matchers.notNullValue());
        assertThat(result, Matchers.instanceOf(Optional.class));

        // No child has been registered below the accessor, therefore the
        // requested name cannot be resolved and the Optional stays empty.
        assertFalse("An unregistered child name must not be resolved.", result.isPresent());

        // The lookup is side effect free, so repeating it yields the same result.
        assertThat(accessor.getChildByName("someChildName"), Matchers.equalTo(result));

        // The accessor must not touch the cache for a name it cannot resolve.
        Mockito.verifyNoInteractions(cache);
    }
}
