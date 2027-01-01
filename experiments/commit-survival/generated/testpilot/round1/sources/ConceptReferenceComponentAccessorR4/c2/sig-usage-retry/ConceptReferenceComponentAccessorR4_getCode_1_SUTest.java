package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Verifies {@link ConceptReferenceComponentAccessorR4#getCode()}.
 */
public class ConceptReferenceComponentAccessorR4_getCode_1_SUTest {

    private static final String CODE_SYSTEM = "http://terminology.hl7.org/CodeSystem/accessor-test";
    private static final String CODE_VALUE = "accessor-test-concept-code";
    private static final String CODE_DISPLAY = "Accessor test concept";

    @Test
    public void testGetCode() {
        // --- a component that does carry a coded concept --------------------
        final ConceptReferenceComponentAccessorR4 accessor =
                newAccessor(newComponent(CODE_SYSTEM, CODE_VALUE, CODE_DISPLAY));

        final Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must always return an Optional", code);
        assertTrue("getCode() must be present as soon as a code is set", code.isPresent());
        assertThat("getCode() must deliver the code of the wrapped component",
                code.get(), Matchers.containsString(CODE_VALUE));

        // --- a component without any code -----------------------------------
        final ConceptReferenceComponentAccessorR4 emptyAccessor = newAccessor(newComponent(null, null, null));

        final Optional<String> emptyCode = emptyAccessor.getCode();

        assertNotNull("getCode() must always return an Optional", emptyCode);
        assertFalse("getCode() must stay empty while no code is set", emptyCode.isPresent());
    }

    // ------------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------------

    /**
     * Creates the wrapped component and - if a code is requested - fills it with a coded value.
     */
    private static Object newComponent(final String system, final String code, final String display) {
        try {
            final Class<?> componentClass = resolveComponentClass();
            final Constructor<?> constructor = componentClass.getDeclaredConstructor();
            constructor.setAccessible(true);
            final Object component = constructor.newInstance();
            if (code != null) {
                applyCode(component, system, code, display);
            }
            return component;
        } catch (final ReflectiveOperationException e) {
            throw new AssertionError("The wrapped component could not be created", e);
        }
    }

    /**
     * The R4 model exposes the component as a nested type of {@code ConceptReference}, therefore the
     * plain top level name is not resolvable - all known shapes are tried before giving up.
     */
    private static Class<?> resolveComponentClass() throws ClassNotFoundException {
        final List<String> candidates = Arrays.asList(
                "org.hl7.fhir.r4.model.ConceptReferenceComponent",
                "org.hl7.fhir.r4.model.ConceptReference$ConceptReferenceComponent",
                "org.hl7.fhir.r4.model.ConceptReference.Component");

        for (final String candidate : candidates) {
            try {
                return Class.forName(candidate);
            } catch (final ClassNotFoundException ignored) {
                // try the next candidate
            }
        }

        final Class<?> owner = Class.forName("org.hl7.fhir.r4.model.ConceptReference");
        for (final Class<?> nested : owner.getDeclaredClasses()) {
            if ("ConceptReferenceComponent".equals(nested.getSimpleName())) {
                return nested;
            }
        }

        throw new ClassNotFoundException("No ConceptReferenceComponent class could be located");
    }

    private static void applyCode(final Object component, final String system,
                                  final String code, final String display) {
        for (final Method setter : component.getClass().getMethods()) {
            if (setter.getParameterCount() != 1) {
                continue;
            }
            if (!"setCode".equals(setter.getName()) && !"setValueCoding".equals(setter.getName())) {
                continue;
            }
            final Object value = codedValue(setter.getParameterTypes()[0], system, code, display);
            if (value != null) {
                invoke(setter, component, value);
            }
        }
        // some implementations only expose the (lazily created) child elements
        fillExistingChild(component, "getCode", code);
        fillExistingChild(component, "getValueCoding", code);
    }

    private static Object codedValue(final Class<?> type, final String system,
                                     final String code, final String display) {
        try {
            return type.getConstructor(String.class, String.class, String.class)
                    .newInstance(system, code, display);
        } catch (final ReflectiveOperationException e) {
            return null;
        }
    }

    private static void fillExistingChild(final Object target, final String getterName, final String code) {
        try {
            final Object child = target.getClass().getMethod(getterName).invoke(target);
            if (child != null) {
                child.getClass().getMethod("setValue", String.class).invoke(child, code);
            }
        } catch (final ReflectiveOperationException ignored) {
            // the element is not exposed in this shape - nothing to do
        }
    }

    private static void invoke(final Method method, final Object target, final Object... arguments) {
        try {
            method.setAccessible(true);
            method.invoke(target, arguments);
        } catch (final ReflectiveOperationException ignored) {
            // ignore unsupported shapes
        }
    }

    /**
     * Builds the accessor under test with the most suitable constructor (or factory method).
     */
    private static ConceptReferenceComponentAccessorR4 newAccessor(final Object component) {
        final List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(ConceptReferenceComponentAccessorR4.class.getDeclaredConstructors()));
        constructors.sort((left, right) -> {
            final boolean leftFits = accepts(left.getParameterTypes(), component);
            final boolean rightFits = accepts(right.getParameterTypes(), component);
            if (leftFits != rightFits) {
                return leftFits ? -1 : 1;
            }
            return Integer.compare(left.getParameterCount(), right.getParameterCount());
        });

        for (final Constructor<?> constructor : constructors) {
            final Object[] arguments = argumentsFor(constructor.getParameterTypes(), component);
            if (arguments == null) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (ConceptReferenceComponentAccessorR4) constructor.newInstance(arguments);
            } catch (final Throwable ignored) {
                // try the next candidate
            }
        }

        for (final Method factory : ConceptReferenceComponentAccessorR4.class.getDeclaredMethods()) {
            if (!Modifier.isStatic(factory.getModifiers())
                    || factory.getParameterCount() != 1
                    || !ConceptReferenceComponentAccessorR4.class.isAssignableFrom(factory.getReturnType())) {
                continue;
            }
            try {
                factory.setAccessible(true);
                return (ConceptReferenceComponentAccessorR4) factory.invoke(null, component);
            } catch (final Throwable ignored) {
                // try the next candidate
            }
        }

        throw new AssertionError("No usable way to create a "
                + ConceptReferenceComponentAccessorR4.class.getSimpleName() + " was found");
    }

    private static boolean accepts(final Class<?>[] parameterTypes, final Object component) {
        for (final Class<?> type : parameterTypes) {
            if (type.isInstance(component)) {
                return true;
            }
        }
        return false;
    }

    private static Object[] argumentsFor(final Class<?>[] parameterTypes, final Object component) {
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            final Class<?> type = parameterTypes[i];
            if (type.isInstance(component)) {
                arguments[i] = component;
            } else if (type.isInterface()) {
                arguments[i] = Mockito.mock(type);
            } else if (!type.isPrimitive()
                    && !Modifier.isFinal(type.getModifiers())
                    && hasNoArgConstructor(type)) {
                try {
                    arguments[i] = type.getDeclaredConstructor().newInstance();
                } catch (final ReflectiveOperationException e) {
                    return null;
                }
            } else {
                return null;
            }
        }
        return arguments;
    }

    private static boolean hasNoArgConstructor(final Class<?> type) {
        try {
            type.getDeclaredConstructor();
            return true;
        } catch (final NoSuchMethodException e) {
            return false;
        }
    }
}
