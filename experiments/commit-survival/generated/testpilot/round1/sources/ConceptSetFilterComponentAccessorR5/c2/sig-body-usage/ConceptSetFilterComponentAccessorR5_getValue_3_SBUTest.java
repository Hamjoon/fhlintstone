// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetFilterComponentAccessorR5_getValue_3_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // ConceptSetFilterComponentAccessorR5#getValue() only forwards the value of the
        // wrapped filter component:
        //     filter.hasValue() == true  -> Optional.of(filter.getValue())
        //     filter.hasValue() == false -> Optional.empty()
        // The wrapped component is therefore mocked, so that both branches can be covered.
        final Class<?> filterType = resolveFilterComponentType();
        assertNotNull("the wrapped filter component could not be resolved", filterType);

        final Object filter = Mockito.mock(filterType);
        final Method hasValue = filterType.getMethod("hasValue");
        final Method getValue = filterType.getMethod("getValue");

        // 1) the filter component carries a value -> that value is returned
        Mockito.when(((Boolean) hasValue.invoke(filter))).thenReturn(true);
        Mockito.when(((String) getValue.invoke(filter))).thenReturn("code.exists()");

        final ConceptSetFilterComponentAccessorR5 accessor = newAccessor(filter);
        assertThat(accessor.getValue(), Matchers.equalTo(Optional.of("code.exists()")));

        // 2) the filter component carries no value -> an empty optional is returned
        Mockito.reset(filter);
        Mockito.when(((Boolean) hasValue.invoke(filter))).thenReturn(false);

        final ConceptSetFilterComponentAccessorR5 emptyAccessor = newAccessor(filter);
        assertThat(emptyAccessor.getValue(), Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Determines the type of the filter component which is wrapped by the accessor
     * (either from the "filter" field or from one of the constructor parameters).
     */
    private static Class<?> resolveFilterComponentType() {
        for (Class<?> type = ConceptSetFilterComponentAccessorR5.class;
             type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (isFilterComponent(field.getType())) {
                    return field.getType();
                }
            }
        }

        for (final Constructor<?> constructor : ConceptSetFilterComponentAccessorR5.class.getDeclaredConstructors()) {
            for (final Class<?> parameterType : constructor.getParameterTypes()) {
                if (isFilterComponent(parameterType)) {
                    return parameterType;
                }
            }
        }

        return null;
    }

    /**
     * A filter component exposes "hasValue()" (boolean) and "getValue()" (String).
     */
    private static boolean isFilterComponent(final Class<?> type) {
        try {
            final Method hasValue = type.getMethod("hasValue");
            type.getMethod("getValue");
            return Boolean.TYPE.equals(hasValue.getReturnType())
                    || Boolean.class.equals(hasValue.getReturnType());
        } catch (final NoSuchMethodException e) {
            return false;
        }
    }

    /**
     * Creates a new accessor instance and injects the (mocked) filter component.
     */
    private static ConceptSetFilterComponentAccessorR5 newAccessor(final Object filter) throws Exception {
        for (final Constructor<?> constructor : ConceptSetFilterComponentAccessorR5.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(filter)) {
                    arguments[i] = filter;
                } else if (!parameterTypes[i].isPrimitive()) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } else {
                    usable = false;
                    break;
                }
            }

            if (usable) {
                constructor.setAccessible(true);
                return (ConceptSetFilterComponentAccessorR5) constructor.newInstance(arguments);
            }
        }

        throw new IllegalStateException("no usable constructor found in "
                + ConceptSetFilterComponentAccessorR5.class.getName());
    }
}
