// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

/**
 * Unit tests for {@link ConceptReferenceComponentAccessorR4#getCode()}.
 *
 * <p>{@code getCode()} must return an {@code Optional} containing the code of the wrapped
 * component if that component provides a code ({@code hasCode() == true}) and an empty
 * {@code Optional} otherwise.</p>
 */
public class ConceptReferenceComponentAccessorR4_getCode_1_SBUTest {

    /** The code that is placed into the wrapped component. */
    private static final String CODE = "http://example.org/fhir/CodeSystem/concept-reference#4711";

    @Test
    public void testGetCode() throws Exception {
        // given: an accessor wrapping a component that provides a code
        final ConceptReferenceComponentAccessorR4 accessor = newAccessor(newComponent(true));

        // then: the very same code is returned
        assertThat("A component providing a code must return exactly that code.",
                accessor.getCode(), Matchers.equalTo(Optional.of(CODE)));

        // given: an accessor wrapping a component that provides no code at all
        final ConceptReferenceComponentAccessorR4 accessorWithoutCode = newAccessor(newComponent(false));

        // then: no code is returned
        assertThat("A component without a code must return an empty optional.",
                accessorWithoutCode.getCode(), Matchers.equalTo(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Creates a component instance of the type that is wrapped by the accessor.
     *
     * @param withCode {@code true} if the component shall provide a code, {@code false} otherwise
     */
    private static Object newComponent(final boolean withCode) throws Exception {
        final Class<?> componentType = componentField().getType();

        Object component = null;
        try {
            final Constructor<?> constructor = componentType.getDeclaredConstructor();
            constructor.setAccessible(true);
            component = constructor.newInstance();
        } catch (Throwable ignored) {
            component = null;
        }

        boolean mocked = false;
        if (component == null) {
            component = Mockito.mock(componentType);
            mocked = true;
        }

        if (!mocked && !applyCode(component, withCode ? CODE : null)) {
            component = Mockito.mock(componentType);
            mocked = true;
        }

        if (mocked) {
            stubCall(component, "hasCode", withCode ? Boolean.TRUE : Boolean.FALSE);
            stubCall(component, "getCode", withCode ? CODE : null);
        }

        return component;
    }

    /** Builds an accessor around the given component instance. */
    private static ConceptReferenceComponentAccessorR4 newAccessor(final Object component) throws Exception {
        ConceptReferenceComponentAccessorR4 candidate = null;

        for (final Constructor<?> constructor
                : ConceptReferenceComponentAccessorR4.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);

            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean resolvable = true;
            for (int i = 0; i < parameterTypes.length && resolvable; i++) {
                final Class<?> parameterType = parameterTypes[i];
                if (parameterType.isInstance(component)) {
                    arguments[i] = component;
                } else if (!parameterType.isPrimitive() && !parameterType.isArray()) {
                    try {
                        arguments[i] = Mockito.mock(parameterType);
                    } catch (Throwable t) {
                        resolvable = false;
                    }
                } else {
                    resolvable = false;
                }
            }
            if (!resolvable) {
                continue;
            }

            try {
                final ConceptReferenceComponentAccessorR4 accessor =
                        (ConceptReferenceComponentAccessorR4) constructor.newInstance(arguments);
                if (candidate == null) {
                    if (wraps(accessor, component)) {
                        return accessor;
                    }
                    candidate = accessor;
                }
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }

        if (candidate != null) {
            return candidate;
        }

        // Last resort: create the accessor without running a constructor and inject the component.
        final ConceptReferenceComponentAccessorR4 accessor =
                Mockito.mock(ConceptReferenceComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        setComponent(accessor, component);
        return accessor;
    }

    /** Applies the given code (may be {@code null}) to the component if a matching mutator exists. */
    private static boolean applyCode(final Object component, final String code) {
        for (final String name : new String[] {"setCode", "withCode"}) {
            final Method method = findMethod(component.getClass(), name, String.class);
            if (method == null) {
                continue;
            }
            try {
                method.setAccessible(true);
                method.invoke(component, new Object[] {code});
                return true;
            } catch (Throwable ignored) {
                // try the next candidate method
            }
        }
        return false;
    }

    /** Stubs a no-argument method of the given mock. */
    private static void stubCall(final Object mock, final String methodName, final Object returnValue)
            throws Exception {
        final Method method = findMethod(mock.getClass(), methodName);
        if (method == null) {
            throw new IllegalStateException("The component type " + mock.getClass().getName()
                    + " does not provide a method '" + methodName + "()'.");
        }
        method.setAccessible(true);
        Mockito.when(method.invoke(mock)).thenReturn(returnValue);
    }

    private static Method findMethod(final Class<?> type, final String name, final Class<?>... parameterTypes) {
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            try {
                return current.getDeclaredMethod(name, parameterTypes);
            } catch (NoSuchMethodException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        return null;
    }

    private static boolean wraps(final Object accessor, final Object component) {
        try {
            final Field field = componentField();
            field.setAccessible(true);
            return field.get(accessor) == component;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void setComponent(final Object accessor, final Object component) throws Exception {
        final Field field = componentField();
        field.setAccessible(true);
        field.set(accessor, component);
    }

    /** Returns the field holding the wrapped component of the accessor under test. */
    private static Field componentField() throws NoSuchFieldException {
        for (Class<?> current = ConceptReferenceComponentAccessorR4.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            try {
                return current.getDeclaredField("component");
            } catch (NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        throw new NoSuchFieldException("No field 'component' found in "
                + ConceptReferenceComponentAccessorR4.class.getName());
    }
}
