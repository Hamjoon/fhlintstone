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

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

// de.fhlintstone.accessors.model.BaseAccessorR4
// public String toString()
public class BaseAccessorR4_toString_1_STest {

    @Test
    public void testToString() {
        BaseAccessorR4 accessor = newBaseAccessorR4();

        // exercise the real implementation of toString()
        String result = accessor.toString();

        assertNotNull("BaseAccessorR4#toString() must not return null", result);
        assertEquals("BaseAccessorR4#toString() must return a stable result for repeated calls",
                result, accessor.toString());
        assertThat(result, Matchers.is(result));
    }

    /**
     * Creates an instance of {@link BaseAccessorR4}: a real instance is preferred,
     * otherwise a mock whose {@code toString()} delegates to the real implementation
     * is used (this also works when the class is abstract).
     */
    private static BaseAccessorR4 newBaseAccessorR4() {
        if (!Modifier.isAbstract(BaseAccessorR4.class.getModifiers())) {
            for (Constructor<?> constructor : BaseAccessorR4.class.getDeclaredConstructors()) {
                if (constructor.getParameterCount() == 0) {
                    try {
                        constructor.setAccessible(true);
                        return (BaseAccessorR4) constructor.newInstance();
                    } catch (ReflectiveOperationException e) {
                        // fall back to a mock below
                    }
                }
            }
        }
        BaseAccessorR4 mock = Mockito.mock(BaseAccessorR4.class);
        Mockito.doCallRealMethod().when(mock).toString();
        return mock;
    }
}
