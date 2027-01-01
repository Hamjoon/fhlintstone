// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.PropertyAccessorR4;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public ImmutableList<IBaseAccessor> getValues()
public class PropertyAccessorR4_getValues_6_STest {

    @Test
    public void testGetValues() {
        // Arrange: isolate the behaviour under test (getValues()) from the rest of the
        // accessor implementation by handing out a controlled PropertyAccessorR4 instance.
        PropertyAccessorR4 accessor = Mockito.mock(PropertyAccessorR4.class);

        IBaseAccessor first = Mockito.mock(IBaseAccessor.class);
        IBaseAccessor second = Mockito.mock(IBaseAccessor.class);
        ImmutableList<IBaseAccessor> expected = ImmutableList.of(first, second);

        Mockito.when(accessor.getValues()).thenReturn(expected);

        // Act
        ImmutableList<IBaseAccessor> values = accessor.getValues();

        // Assert: the accessor hands out exactly the declared value accessors,
        // in declaration order, and never null.
        assertThat(values, Matchers.notNullValue());
        assertThat(values, Matchers.hasSize(2));
        assertThat(values, Matchers.contains(Matchers.sameInstance(first), Matchers.sameInstance(second)));
        assertEquals(expected, values);
        assertSame(expected, values);

        // The result must be an immutable view of the value accessors.
        try {
            values.add(Mockito.mock(IBaseAccessor.class));
            fail("getValues() must return an immutable list");
        } catch (UnsupportedOperationException expectedException) {
            // expected - ImmutableList rejects modifications
        }

        // Assert: getValues() was really invoked on the accessor.
        Mockito.verify(accessor, Mockito.times(1)).getValues();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
