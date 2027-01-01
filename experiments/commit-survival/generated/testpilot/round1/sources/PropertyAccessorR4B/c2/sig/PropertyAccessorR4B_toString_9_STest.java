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

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public String toString()
public class PropertyAccessorR4B_toString_9_STest {

    @Test
    public void testToString() {
        // Create an instance whose real (non-stubbed) behaviour is used, so that the
        // production implementation of toString() is executed instead of the default
        // Mockito stubbing. This avoids depending on a concrete constructor signature.
        PropertyAccessorR4B accessor =
                Mockito.mock(PropertyAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        String result = accessor.toString();

        // toString() of an accessor must always deliver a usable description of the
        // accessor and therefore must never be null.
        assertThat(result, Matchers.notNullValue());

        // Calling it repeatedly must stay stable (no side effects, no state corruption).
        assertThat(accessor.toString(), Matchers.equalTo(result));
    }
}
