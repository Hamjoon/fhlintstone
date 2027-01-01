// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.BaseAccessorR4B
// public String toString()
public class BaseAccessorR4B_toString_1_STest {

    @Test
    public void testToString() {
        // The constructor requires an IAccessorCache and the wrapped Base instance,
        // so both collaborators are provided as mocks.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Base base = Mockito.mock(Base.class);

        BaseAccessorR4B accessor = new BaseAccessorR4B(cache, base);

        // toString() must never blow up and must never return null
        String result = accessor.toString();
        assertThat("toString() must not return null", result, Matchers.notNullValue());

        // toString() must be stable/reproducible for the same instance
        assertThat("toString() must be reproducible",
                result, Matchers.equalTo(accessor.toString()));

        // the overridden toString() must not simply fall back to the
        // default java.lang.Object implementation
        String defaultObjectForm = accessor.getClass().getName() + "@"
                + Integer.toHexString(System.identityHashCode(accessor));
        assertThat("toString() must be overridden",
                result, Matchers.not(Matchers.equalTo(defaultObjectForm)));
    }
}
