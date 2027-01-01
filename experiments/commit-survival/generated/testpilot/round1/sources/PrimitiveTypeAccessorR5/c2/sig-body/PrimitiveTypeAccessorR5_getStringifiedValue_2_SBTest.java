// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Optional;

public class PrimitiveTypeAccessorR5_getStringifiedValue_2_SBTest {

    @Test
    public void testGetStringifiedValue() throws UnsupportedTypeException {
        // The accessor is created without invoking its constructor, so that the
        // primitive type can be controlled explicitly afterwards.
        final PrimitiveTypeAccessorR5 accessor = Mockito.mock(PrimitiveTypeAccessorR5.class);
        Mockito.when(accessor.getStringifiedValue()).thenCallRealMethod();

        // Since the constructor has been bypassed, a logger field living on the
        // instance level has to be supplied (a static one is already initialized).
        provideLogger(accessor);

        // No primitive type is present at all -> the shortcut of the method has to be taken.
        setPrimitiveType(accessor, Optional.empty());

        final Optional<StringifiedValue> result = accessor.getStringifiedValue();

        assertThat("An accessor without a primitive type must not deliver a StringifiedValue.",
                result.isPresent(), Matchers.is(false));
    }

    private static void setPrimitiveType(final Object target, final Optional<?> primitiveType) {
        for (Class<?> clazz = target.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            try {
                final Field field = clazz.getDeclaredField("primitiveType");
                field.setAccessible(true);
                field.set(target, primitiveType);
                return;
            } catch (final NoSuchFieldException e) {
                // continue with the next class of the hierarchy
            } catch (final ReflectiveOperationException e) {
                throw new AssertionError("The field 'primitiveType' could not be set.", e);
            }
        }
        throw new AssertionError("The field 'primitiveType' could not be found in " + target.getClass());
    }

    private static void provideLogger(final Object target) {
        for (Class<?> clazz = target.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            try {
                final Field field = clazz.getDeclaredField("logger");
                field.setAccessible(true);
                if (Modifier.isStatic(field.getModifiers())
                        || field.get(target) != null
                        || !field.getType().isInterface()) {
                    return;
                }
                field.set(target, Proxy.newProxyInstance(field.getType().getClassLoader(),
                        new Class<?>[]{field.getType()},
                        (proxy, method, args) -> "exit".equals(method.getName())
                                && args != null && args.length > 0 ? args[0] : null));
                return;
            } catch (final NoSuchFieldException e) {
                // continue with the next class of the hierarchy
            } catch (final ReflectiveOperationException e) {
                throw new AssertionError("The logger could not be provided.", e);
            }
        }
    }
}
