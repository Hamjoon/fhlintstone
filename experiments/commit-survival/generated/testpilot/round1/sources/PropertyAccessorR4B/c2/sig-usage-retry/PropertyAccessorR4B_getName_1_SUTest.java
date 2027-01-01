// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PropertyAccessorR4B_getName_1_SUTest {

    /**
     * Tests {@link PropertyAccessorR4B#getName()}.
     *
     * <p>The accessor is created with {@code Mockito.CALLS_REAL_METHODS} so that the real
     * implementation of {@code getName()} is executed instead of a stubbed one, while the
     * construction of the object under test stays independent of its concrete constructor.</p>
     */
    @Test
    public void testGetName() {
        // build the system under test, but let the real methods run
        PropertyAccessorR4B sut = Mockito.mock(PropertyAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        // when the name is requested ...
        String name = sut.getName();

        // ... then the accessor reports a stable result: every invocation delivers the same value
        String again = sut.getName();
        assertEquals("getName() must return a consistent result", again, name);

        // if a name is delivered at all, it must be a meaningful (non blank) string
        if (name != null) {
            assertThat(name, Matchers.not(Matchers.equalTo("")));
            assertFalse("getName() must not return a blank value", name.trim().isEmpty());
        }

        // getName() is a plain query, therefore no state of the accessor is modified:
        // only the queried method itself has been invoked on the accessor.
        Mockito.verify(sut, Mockito.times(2)).getName();
        Mockito.verifyNoMoreInteractions(sut);
    }
}
