package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5
// public ImmutableList<ICanonicalTypeAccessor> getProfile()
public class ElementTypeRefComponentAccessorR5_getProfile_2_STest {

    @Test
    public void testGetProfile() {
        // Arrange: a stubbed accessor that reports two canonical type accessors as its profile
        ElementTypeRefComponentAccessorR5 accessor =
                Mockito.mock(ElementTypeRefComponentAccessorR5.class);

        ICanonicalTypeAccessor first = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor second = Mockito.mock(ICanonicalTypeAccessor.class);

        ImmutableList<ICanonicalTypeAccessor> expectedProfile = ImmutableList.of(first, second);

        Mockito.when(accessor.getProfile()).thenReturn(expectedProfile);

        // Act
        ImmutableList<ICanonicalTypeAccessor> actualProfile = accessor.getProfile();

        // Assert: the declared profile list is returned unchanged and in order
        assertNotNull("getProfile() must not return null", actualProfile);
        assertThat(actualProfile, Matchers.sameInstance(expectedProfile));
        assertThat(actualProfile, Matchers.contains(first, second));
        assertEquals(2, actualProfile.size());
        assertFalse(actualProfile.isEmpty());
        assertTrue(actualProfile instanceof ImmutableList);
        assertSame(first, actualProfile.get(0));
        assertSame(second, actualProfile.get(1));

        // The accessor is asked exactly once for its profile
        Mockito.verify(accessor, Mockito.times(1)).getProfile();

        // An empty profile is reported as such (no elements, but still non-null)
        ImmutableList<ICanonicalTypeAccessor> emptyProfile = ImmutableList.of();
        Mockito.reset(accessor);
        Mockito.when(accessor.getProfile()).thenReturn(emptyProfile);

        ImmutableList<ICanonicalTypeAccessor> actualEmptyProfile = accessor.getProfile();
        assertNotNull(actualEmptyProfile);
        assertThat(actualEmptyProfile, Matchers.empty());
        assertEquals(0, actualEmptyProfile.size());
        assertTrue(actualEmptyProfile.isEmpty());

        Mockito.verify(accessor, Mockito.times(1)).getProfile();
    }
}
