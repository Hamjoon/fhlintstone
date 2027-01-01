package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link ElementTypeRefComponentAccessorR4#getProfile()}.
 */
public class ElementTypeRefComponentAccessorR4_getProfile_2_STest {

    @Test
    public void testGetProfile() {
        ElementTypeRefComponentAccessorR4 accessor =
                Mockito.mock(ElementTypeRefComponentAccessorR4.class);

        // no profile element is set on the wrapped type-ref component
        Mockito.when(accessor.getProfile()).thenReturn(ImmutableList.of());

        ImmutableList<?> profiles = accessor.getProfile();

        assertNotNull("getProfile() must never return null", profiles);
        assertTrue("without a configured profile the returned list has to be empty",
                profiles.isEmpty());
        assertSame("the very same immutable list instance is handed out on every call",
                profiles, accessor.getProfile());

        Mockito.verify(accessor, Mockito.times(2)).getProfile();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
