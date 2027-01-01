// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Field;

import de.fhlintstone.accessors.model.BaseAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BaseAccessorR4B_toString_1_SBUTest {

    /**
     * {@code BaseAccessorR4B#toString()} simply delegates to the wrapped base object
     * ({@code return this.base.toString();}). Therefore the test provides a stand-in for
     * the wrapped base object and verifies that the very same representation is returned.
     */
    @Test
    public void testToString() throws Exception {
        // An instance whose real (i.e. production) implementations are executed.
        final BaseAccessorR4B accessor =
                Mockito.mock(BaseAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        // Provide the wrapped base object that toString() delegates to.
        final Field baseField = findField(BaseAccessorR4B.class, "base");
        baseField.setAccessible(true);
        final Object base = Mockito.mock(baseField.getType());
        baseField.set(accessor, base);

        final String result = accessor.toString();

        assertNotNull("toString() must not return null", result);
        assertThat(result, Matchers.equalTo(base.toString()));
    }

    private static Field findField(final Class<?> type, final String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (final NoSuchFieldException ignored) {
                // look in the next (super) class
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in " + type.getName());
    }
}
