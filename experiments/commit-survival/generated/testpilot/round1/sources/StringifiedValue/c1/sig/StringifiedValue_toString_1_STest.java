// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;

// de.fhlintstone.accessors.model.StringifiedValue
// public String toString()
public class StringifiedValue_toString_1_STest {

    private static final String PAYLOAD = "stringified-value";

    @Test
    public void testToString() throws Exception {
        StringifiedValue stringifiedValue = newInstance(PAYLOAD);

        String actual = stringifiedValue.toString();

        // toString() must never return null ...
        assertThat(actual, notNullValue());
        // ... it must render the wrapped value ...
        assertThat(actual, containsString(PAYLOAD));
        // ... and it has to be stable/repeatable for the same instance.
        assertEquals(actual, stringifiedValue.toString());
    }

    /**
     * Builds a {@link StringifiedValue} holding {@code payload} without binding the test
     * to one concrete constructor signature: a single argument constructor accepting the
     * payload is preferred, a no argument constructor is used as a fallback.
     */
    private static StringifiedValue newInstance(String payload) throws Exception {
        Constructor<?>[] constructors = StringifiedValue.class.getDeclaredConstructors();

        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1
                    && (String.class.equals(parameterTypes[0])
                        || Object.class.equals(parameterTypes[0])
                        || CharSequence.class.isAssignableFrom(parameterTypes[0]))) {
                constructor.setAccessible(true);
                return (StringifiedValue) constructor.newInstance(payload);
            }
        }

        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterTypes().length == 0) {
                constructor.setAccessible(true);
                return (StringifiedValue) constructor.newInstance();
            }
        }

        throw new IllegalStateException("No usable constructor found for "
                + StringifiedValue.class.getName());
    }
}
