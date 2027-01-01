// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.BaseAccessorR4
// public String toString()
public class BaseAccessorR4_toString_1_SUTest {

    /**
     * Verifies the contract of {@link BaseAccessorR4#toString()}:
     * <ul>
     *   <li>it always delivers a textual (non null) representation,</li>
     *   <li>the delivered representation is stable, i.e. repeated calls return the
     *       same value (a string representation must not change without a state change).</li>
     * </ul>
     * The instance under test is created with {@code Mockito.CALLS_REAL_METHODS}, therefore the
     * real {@code toString()} implementation of {@code BaseAccessorR4} - and not the default
     * stubbing of a plain mock - is executed.
     */
    @Test
    public void testToString() {
        // real implementation of toString() is invoked, no constructor / no fixture needed
        final BaseAccessorR4 accessor = Mockito.mock(BaseAccessorR4.class, Mockito.CALLS_REAL_METHODS);

        final String result = accessor.toString();

        // a string representation must never be null ...
        assertThat("BaseAccessorR4#toString() must not return null", result, Matchers.notNullValue(String.class));

        // ... and it must be reproducible / stable for an unchanged accessor
        final String again = accessor.toString();
        assertThat("BaseAccessorR4#toString() must deliver a stable representation",
                again, Matchers.equalTo(result));

        // sanity check on the returned type
        assertEquals(String.class, result.getClass());
    }
}
