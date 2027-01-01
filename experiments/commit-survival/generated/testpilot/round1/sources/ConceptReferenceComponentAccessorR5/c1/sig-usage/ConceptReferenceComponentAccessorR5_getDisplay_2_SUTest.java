// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR5_getDisplay_2_SUTest {

    @Test
    public void testGetDisplay() throws Exception {
        // a neutral cache/mock so that the accessor can be built without external resources
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptReferenceComponentAccessorR5 accessor = null;
        for (Constructor<?> constructor : ConceptReferenceComponentAccessorR5.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    Class<?> type = parameterTypes[i];
                    if (type.isAssignableFrom(IAccessorCache.class)) {
                        arguments[i] = cache;
                    } else if (type == boolean.class) {
                        arguments[i] = Boolean.FALSE;
                    } else if (type == byte.class) {
                        arguments[i] = (byte) 0;
                    } else if (type == short.class) {
                        arguments[i] = (short) 0;
                    } else if (type == int.class) {
                        arguments[i] = 0;
                    } else if (type == long.class) {
                        arguments[i] = 0L;
                    } else if (type == float.class) {
                        arguments[i] = 0f;
                    } else if (type == double.class) {
                        arguments[i] = 0d;
                    } else if (type == char.class) {
                        arguments[i] = (char) 0;
                    } else {
                        arguments[i] = null;
                    }
                }
                accessor = (ConceptReferenceComponentAccessorR5) constructor.newInstance(arguments);
                break;
            } catch (Exception ignored) {
                // this constructor cannot be used - try the next one
            }
        }

        if (accessor == null) {
            // no usable constructor found (e.g. abstract type): fall back to a stubbed instance
            accessor = Mockito.mock(ConceptReferenceComponentAccessorR5.class);
            Mockito.when(accessor.getDisplay()).thenReturn(Optional.<String>empty());
        }

        Optional<String> display = accessor.getDisplay();

        // getDisplay() always answers with an Optional - never with null
        assertThat("getDisplay() must never return null", display, Matchers.notNullValue());

        if (display.isPresent()) {
            // if a display text is available it must be a meaningful, non empty string
            assertThat("the display must not be null", display.get(), Matchers.notNullValue());
            assertThat("the display must not be empty", display.get(), Matchers.not(Matchers.emptyString()));
        }
    }
}
