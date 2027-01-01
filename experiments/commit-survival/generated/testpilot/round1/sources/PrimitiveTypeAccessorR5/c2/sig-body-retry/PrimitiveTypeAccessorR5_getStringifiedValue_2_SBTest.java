// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.hl7.fhir.r5.model.PrimitiveType;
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

        final boolean present = result != null && result.isPresent();

        assertThat("An accessor without a primitive type must not deliver a StringifiedValue.",
                present, Matchers.is(false));
    }

    /**
     * Sets the field 'primitiveType' - no matter whether it holds an {@link Optional}
     * or the primitive type itself (in the latter case 'absent' is expressed by null).
     */
    private static void setPrimitiveType(final Object target, final Optional<?> primitiveType) {
        for (Class<?> clazz = target.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            for (final Field field : clazz.getDeclaredFields()) {
                if (!"primitiveType".equals(field.getName())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(target, adaptPrimitiveType(primitiveType, field.getType()));
                    return;
                } catch (final ReflectiveOperationException e) {
                    throw new AssertionError("The field 'primitiveType' could not be set.", e);
                }
            }
        }
        // No such field exists: the mock instance already carries its default value
        // (null), which corresponds to 'no primitive type present'.
    }

    private static Object adaptPrimitiveType(final Optional<?> primitiveType, final Class<?> fieldType) {
        if (Optional.class.isAssignableFrom(fieldType)) {
            return primitiveType;
        }
        if (PrimitiveType.class.isAssignableFrom(fieldType)) {
            // The field stores the primitive type itself: absence is represented by null.
            return null;
        }
        if (!primitiveType.isPresent()) {
            return null;
        }
        final Object value = primitiveType.get();
        if (fieldType.isInstance(value)) {
            return value;
        }
        throw new AssertionError("The field of type " + fieldType.getName()
                + " does not accept a value of type " + value.getClass().getName() + ".");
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
