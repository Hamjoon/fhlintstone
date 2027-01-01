// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5
// public Optional<String> getValue()
// @Override
//     public Optional<String> getValue() {
//         if (this.filter.hasValue()) {
//             return Optional.of(this.filter.getValue());
//         } else {
//             return Optional.empty();
//         }
//     }
//
// NOTE: the previous version of this test referred to the (unimported / not visible) type
// "ConceptSetFilterComponent" directly, which caused "cannot find symbol" compile errors.
// The wrapped filter type is therefore resolved reflectively from the class under test, so
// that the test compiles independently of the exact (possibly nested / relocated) name of
// that component type while still exercising exactly the behaviour described above.
public class ConceptSetFilterComponentAccessorR5_getValue_3_SBTest {

    private static final String EXPECTED_VALUE = "urn:oid:2.16.840.1.113883.2.4.3.3.6.1";

    @Test
    public void testGetValue() throws Exception {
        final Class<?> filterType = resolveFilterType();
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the wrapped filter does carry a value -------------------
        final Object presentFilter = newFilterMock(filterType, true, EXPECTED_VALUE);

        ConceptSetFilterComponentAccessorR5 presentAccessor = newAccessor(presentFilter, cache);

        Optional<String> result = presentAccessor.getValue();

        assertNotNull("getValue() must never return null", result);
        assertTrue("getValue() must be present when the filter has a value", result.isPresent());
        assertEquals(EXPECTED_VALUE, result.get());
        assertThat(result, Matchers.is(Matchers.equalTo(Optional.of(EXPECTED_VALUE))));

        // --- case 2: the wrapped filter carries no value --------------------
        final Object emptyFilter = newFilterMock(filterType, false, null);

        ConceptSetFilterComponentAccessorR5 emptyAccessor = newAccessor(emptyFilter, cache);

        Optional<String> emptyResult = emptyAccessor.getValue();

        assertNotNull("getValue() must never return null", emptyResult);
        assertFalse("getValue() must be empty when the filter has no value", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.is(Matchers.equalTo(Optional.<String>empty())));
    }

    // ------------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------------

    /**
     * Creates a mock of the filter component that is wrapped by the accessor.
     */
    private static Object newFilterMock(final Class<?> filterType,
                                        final boolean hasValue,
                                        final String value) throws Exception {
        final Object mock = Mockito.mock(filterType);

        final Method hasValueMethod = filterType.getMethod("hasValue");
        hasValueMethod.setAccessible(true);
        Mockito.when((Boolean) hasValueMethod.invoke(mock)).thenReturn(Boolean.valueOf(hasValue));

        if (value != null) {
            final Method getValueMethod = filterType.getMethod("getValue");
            getValueMethod.setAccessible(true);
            Mockito.when((String) getValueMethod.invoke(mock)).thenReturn(value);
        }

        return mock;
    }

    /**
     * Builds the accessor under test, no matter which (visible) constructor signature it uses.
     */
    private static ConceptSetFilterComponentAccessorR5 newAccessor(final Object filter,
                                                                   final IAccessorCache cache) throws Exception {
        Constructor<?> best = null;
        int bestScore = -1;

        for (final Constructor<?> constructor : ConceptSetFilterComponentAccessorR5.class.getConstructors()) {
            int score = 0;
            final Class<?>[] params = constructor.getParameterTypes();
            if (params.length > 0 && params[0].isInstance(filter)) {
                score += 2;
            }
            for (final Class<?> param : params) {
                if (IAccessorCache.class.isAssignableFrom(param)) {
                    score += 1;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = constructor;
            }
        }

        if (best == null) {
            throw new IllegalStateException("No suitable constructor found on "
                    + ConceptSetFilterComponentAccessorR5.class.getName());
        }

        best.setAccessible(true);
        return (ConceptSetFilterComponentAccessorR5) best.newInstance(argumentsFor(best, filter, cache));
    }

    private static Object[] argumentsFor(final Constructor<?> constructor,
                                         final Object filter,
                                         final IAccessorCache cache) {
        final Class<?>[] params = constructor.getParameterTypes();
        final Object[] args = new Object[params.length];

        boolean filterUsed = false;
        boolean cacheUsed = false;

        for (int i = 0; i < params.length; i++) {
            if (!filterUsed && params[i].isInstance(filter)) {
                args[i] = filter;
                filterUsed = true;
            } else if (!cacheUsed && IAccessorCache.class.isAssignableFrom(params[i])) {
                args[i] = cache;
                cacheUsed = true;
            } else {
                args[i] = defaultValue(params[i]);
            }
        }

        return args;
    }

    private static Object defaultValue(final Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return Byte.valueOf((byte) 0);
        }
        if (short.class.equals(type)) {
            return Short.valueOf((short) 0);
        }
        if (char.class.equals(type)) {
            return Character.valueOf('\0');
        }
        if (int.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(type)) {
            return Float.valueOf(0f);
        }
        if (double.class.equals(type)) {
            return Double.valueOf(0d);
        }
        return null;
    }

    /**
     * Determines the type of the wrapped filter component (the field "filter" of the accessor).
     */
    private static Class<?> resolveFilterType() {
        for (Class<?> owner = ConceptSetFilterComponentAccessorR5.class;
             owner != null && !Object.class.equals(owner);
             owner = owner.getSuperclass()) {
            for (final Field field : owner.getDeclaredFields()) {
                if (!field.isSynthetic() && looksLikeFilter(field.getType())) {
                    return field.getType();
                }
            }
        }

        for (final Constructor<?> constructor : ConceptSetFilterComponentAccessorR5.class.getConstructors()) {
            for (final Class<?> parameter : constructor.getParameterTypes()) {
                if (looksLikeFilter(parameter)) {
                    return parameter;
                }
            }
        }

        throw new IllegalStateException("Could not determine the type of the wrapped filter component.");
    }

    private static boolean looksLikeFilter(final Class<?> type) {
        if (type == null || type.isPrimitive() || type.isArray()) {
            return false;
        }
        if (IAccessorCache.class.isAssignableFrom(type)
                || Optional.class.isAssignableFrom(type)
                || CharSequence.class.isAssignableFrom(type)
                || Number.class.isAssignableFrom(type)
                || Boolean.class.equals(type)) {
            return false;
        }
        return hasNoArgMethod(type, "hasValue") && hasNoArgMethod(type, "getValue");
    }

    private static boolean hasNoArgMethod(final Class<?> type, final String name) {
        for (final Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterTypes().length == 0) {
                return true;
            }
        }
        return false;
    }
}
