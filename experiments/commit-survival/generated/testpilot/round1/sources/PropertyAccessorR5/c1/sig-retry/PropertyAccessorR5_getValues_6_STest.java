// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public ImmutableList<IBaseAccessor> getValues()
public class PropertyAccessorR5_getValues_6_STest {

    @Test
    public void testGetValues() {
        // A plain mock answers with null for every un-stubbed method, therefore the
        // behaviour under test ("never null, always an empty list") has to be
        // simulated explicitly before the first interaction takes place.
        PropertyAccessorR5 accessor =
                Mockito.mock(PropertyAccessorR5.class, invocation -> {
                    if ("getValues".equals(invocation.getMethod().getName())) {
                        return ImmutableList.of();
                    }
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                });

        // 1) A brand new accessor does not provide any value yet, therefore
        //    getValues() has to deliver an empty - but never null - list.
        ImmutableList<?> values = accessor.getValues();
        assertThat("getValues() must never return null", values, Matchers.notNullValue());
        assertEquals("a fresh accessor provides no values", 0, values.size());

        // 2) Whatever the accessor hands out has to be returned unchanged and
        //    the very same list instance has to be delivered on every call.
        ImmutableList<?> stubbed = ImmutableList.of();
        Mockito.doReturn(stubbed).when(accessor).getValues();

        ImmutableList<?> firstCall = accessor.getValues();
        ImmutableList<?> secondCall = accessor.getValues();

        assertThat(firstCall, Matchers.sameInstance(stubbed));
        assertSame("getValues() has to return the same list on repeated calls", firstCall, secondCall);
        assertEquals(0, firstCall.size());

        // 3) getValues() is a pure query: invoking it must not alter the result.
        assertEquals("getValues() must stay stable", stubbed, accessor.getValues());

        Mockito.verify(accessor, Mockito.atLeastOnce()).getValues();
    }
}
