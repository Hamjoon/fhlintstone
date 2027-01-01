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

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Locale;

// de.fhlintstone.accessors.model.BaseAccessorR4
// public String toString()
public class BaseAccessorR4_toString_1_SUTest {

    /** how deep the "base" references are filled in (defence against cycles / deep chains). */
    private static final int MAX_FILL_DEPTH = 4;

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
     *
     * <p>Because the real implementation dereferences the wrapped {@code base} instance, that
     * reference has to be present - otherwise the call ends in a {@link NullPointerException}
     * ("Cannot invoke "Object.toString()" because "...base" is null"). The reference is therefore
     * injected reflectively before the assertion is performed.</p>
     */
    @Test
    public void testToString() {
        // real implementation of toString() is invoked, no constructor / no fixture needed
        final BaseAccessorR4 accessor = Mockito.mock(BaseAccessorR4.class, Mockito.CALLS_REAL_METHODS);

        // the real toString() reads the wrapped "base" instance -> make sure it is not null
        fillBaseReferences(accessor, MAX_FILL_DEPTH);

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

    // ------------------------------------------------------------------
    // helper: make sure every "base" style reference is populated
    // ------------------------------------------------------------------

    /**
     * Walks the whole class hierarchy of {@code target} and replaces every null field whose name
     * refers to a wrapped/"base" object with a usable stub instance. The walk continues inside the
     * injected instances (bounded by {@code depth}) so that even chained wrappers are covered.
     */
    private static void fillBaseReferences(final Object target, final int depth) {
        if (target == null || depth <= 0) {
            return;
        }
        Class<?> type = target.getClass();
        while (type != null && type != Object.class) {
            for (final Field field : type.getDeclaredFields()) {
                final int modifiers = field.getModifiers();
                if (Modifier.isStatic(modifiers) || Modifier.isFinal(modifiers)) {
                    continue;
                }
                if (!field.getName().toLowerCase(Locale.ROOT).contains("base")) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(target) == null) {
                        final Object replacement = sampleValue(field.getType());
                        if (replacement != null) {
                            field.set(target, replacement);
                            fillBaseReferences(replacement, depth - 1);
                        }
                    }
                } catch (final Throwable ignored) {
                    // a field that cannot be written is simply left untouched
                }
            }
            type = type.getSuperclass();
        }
    }

    /** Creates a harmless, non null instance for the given field type. */
    private static Object sampleValue(final Class<?> fieldType) {
        if (fieldType == null) {
            return null;
        }
        if (fieldType.isPrimitive()) {
            return primitiveDefault(fieldType);
        }
        if (fieldType == String.class) {
            return "base";
        }
        if (fieldType.isArray()) {
            return Array.newInstance(fieldType.getComponentType(), 0);
        }
        try {
            return Mockito.mock(fieldType);
        } catch (final Throwable mockNotPossible) {
            if (fieldType.isInterface()) {
                return Proxy.newProxyInstance(fieldType.getClassLoader(),
                        new Class<?>[] { fieldType }, STUB_HANDLER);
            }
            try {
                return fieldType.getDeclaredConstructor().newInstance();
            } catch (final Throwable instantiationNotPossible) {
                return null;
            }
        }
    }

    /** Fallback handler for interfaces that cannot be mocked. */
    private static final InvocationHandler STUB_HANDLER = new InvocationHandler() {
        @Override
        public Object invoke(final Object proxy, final Method method, final Object[] args) {
            final String name = method.getName();
            if ("toString".equals(name)) {
                return "stub";
            }
            if ("hashCode".equals(name)) {
                return Integer.valueOf(System.identityHashCode(proxy));
            }
            if ("equals".equals(name)) {
                return Boolean.valueOf(proxy == (args == null || args.length == 0 ? null : args[0]));
            }
            return primitiveDefault(method.getReturnType());
        }
    };

    /** Default value of a primitive type (null for anything that is not primitive). */
    private static Object primitiveDefault(final Class<?> fieldType) {
        if (fieldType == boolean.class) {
            return Boolean.FALSE;
        }
        if (fieldType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (fieldType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (fieldType == char.class) {
            return Character.valueOf('\0');
        }
        if (fieldType == int.class) {
            return Integer.valueOf(0);
        }
        if (fieldType == long.class) {
            return Long.valueOf(0L);
        }
        if (fieldType == float.class) {
            return Float.valueOf(0.0F);
        }
        if (fieldType == double.class) {
            return Double.valueOf(0.0D);
        }
        return null;
    }
}
