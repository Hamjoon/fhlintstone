// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Field;
import java.util.Optional;

import de.fhlintstone.accessors.model.BaseAccessorR5;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.BaseAccessorR5
// public Optional<IPropertyAccessor> getChildByName(String name)
// @Override
//     public Optional<IPropertyAccessor> getChildByName(String name) {
//         final var child = this.base.getChildByName(name);
//         return child == null ? Optional.empty() : Optional.of(getCache().getAccessor(child, IPropertyAccessor.class));
//     }
public class BaseAccessorR5_getChildByName_3_SBTest {

    private static final String CHILD_NAME = "someChild";

    @Test
    public void testGetChildByName() throws Exception {
        // Partial mock so that the real implementation of getChildByName(String) is executed.
        final BaseAccessorR5 accessor = Mockito.mock(BaseAccessorR5.class);

        // Provide a mocked "base" element. Mockito's default answer for an un-stubbed
        // method is null, therefore base.getChildByName(CHILD_NAME) delivers no child
        // and the wrapper must report an empty Optional.
        final Field baseField = findField(BaseAccessorR5.class, "base");
        baseField.setAccessible(true);
        final Object base = Mockito.mock(baseField.getType());
        baseField.set(accessor, base);

        Mockito.when(accessor.getChildByName(CHILD_NAME)).thenCallRealMethod();

        final Optional<IPropertyAccessor> result = accessor.getChildByName(CHILD_NAME);

        assertNotNull("getChildByName(String) must never return null", result);

        final Optional<IPropertyAccessor> expected = Optional.empty();
        assertThat(result, Matchers.is(expected));
        assertThat(result, Matchers.equalTo(expected));

        assertFalse("a missing child must be mapped to Optional.empty()", result.isPresent());
    }

    private static Field findField(final Class<?> type, final String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (final NoSuchFieldException ignored) {
                // continue with the next superclass
            }
        }
        throw new NoSuchFieldException("No field '" + name + "' declared in " + type.getName() + " or its superclasses");
    }
}
