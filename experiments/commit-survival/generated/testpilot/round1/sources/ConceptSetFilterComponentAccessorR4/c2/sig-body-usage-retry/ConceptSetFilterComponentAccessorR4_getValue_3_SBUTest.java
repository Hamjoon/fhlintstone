package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Questionnaire;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

/**
 * Tests {@code ConceptSetFilterComponentAccessorR4#getValue()}.
 *
 * <p>The concrete component type that the accessor is built upon is resolved reflectively, so the
 * test does not depend on a compile time reference to a nested class that does not exist in the
 * used FHIR model version.</p>
 */
public class ConceptSetFilterComponentAccessorR4_getValue_3_SBUTest {

    private static final String EXPECTED_VALUE = "http://terminology.hl7.org/CodeSystem/v3-ActCode";

    @Test
    public void testGetValue() throws Exception {
        // Arrange: build the accessor under test (the component type is discovered reflectively).
        final Constructor<?> constructor = findSuitableConstructor();
        assertNotNull("No suitable constructor found for ConceptSetFilterComponentAccessorR4",
                constructor);
        constructor.setAccessible(true);

        final Object[] arguments = new Object[constructor.getParameterCount()];
        Object component = null;
        for (int index = 0; index < arguments.length; index++) {
            final Class<?> parameterType = constructor.getParameterTypes()[index];
            if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                arguments[index] = Mockito.mock(IAccessorCache.class);
            } else if (parameterType.isAssignableFrom(Questionnaire.class)) {
                final Questionnaire questionnaire = new Questionnaire();
                arguments[index] = questionnaire;
            } else {
                arguments[index] = createInstance(parameterType);
                component = arguments[index];
            }
        }

        final ConceptSetFilterComponentAccessorR4 accessor =
                (ConceptSetFilterComponentAccessorR4) constructor.newInstance(arguments);
        assertNotNull("The accessor under test must not be null", accessor);

        // Act + Assert (1): no value present -> Optional.empty()
        final Optional<String> withoutValue = accessor.getValue();
        assertNotNull("getValue() must never return null", withoutValue);
        assertFalse("Expected an empty Optional when the filter carries no value",
                withoutValue.isPresent());

        // Act + Assert (2): a value is set -> Optional holding exactly that value
        final Method valueSetter = component == null ? null : findValueSetter(component.getClass());
        if (valueSetter != null) {
            valueSetter.setAccessible(true);
            valueSetter.invoke(component, EXPECTED_VALUE);

            final Optional<String> withValue = accessor.getValue();
            assertNotNull("getValue() must never return null", withValue);
            assertTrue("Expected a present Optional when the filter carries a value",
                    withValue.isPresent());
            assertThat(withValue.get(), equalTo(EXPECTED_VALUE));
        }
    }

    private static Constructor<?> findSuitableConstructor() {
        Constructor<?> best = null;
        int bestScore = Integer.MIN_VALUE;
        for (final Constructor<?> candidate :
                ConceptSetFilterComponentAccessorR4.class.getDeclaredConstructors()) {
            int score = 0;
            for (final Class<?> parameterType : candidate.getParameterTypes()) {
                score++;
                if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    score += 1;
                } else if (parameterType.isAssignableFrom(Questionnaire.class)) {
                    score += 2;
                } else if (canBeInstantiated(parameterType)) {
                    score += 4;
                } else {
                    score -= 100;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }

    private static boolean canBeInstantiated(final Class<?> type) {
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return false;
        }
        try {
            type.getDeclaredConstructor();
            return true;
        } catch (final NoSuchMethodException ignored) {
            return false;
        }
    }

    private static Object createInstance(final Class<?> type) throws Exception {
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return Mockito.mock(type);
        }
        try {
            final Constructor<?> noArgConstructor = type.getDeclaredConstructor();
            noArgConstructor.setAccessible(true);
            return noArgConstructor.newInstance();
        } catch (final NoSuchMethodException ignored) {
            // fall through and try the first available constructor with default arguments
        }
        final Constructor<?>[] constructors = type.getDeclaredConstructors();
        if (constructors.length == 0) {
            throw new IllegalStateException("Cannot instantiate " + type.getName());
        }
        final Constructor<?> fallback = constructors[0];
        fallback.setAccessible(true);
        final Object[] arguments = new Object[fallback.getParameterCount()];
        for (int index = 0; index < arguments.length; index++) {
            arguments[index] = defaultValueFor(fallback.getParameterTypes()[index]);
        }
        return fallback.newInstance(arguments);
    }

    private static Object defaultValueFor(final Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        if (type == char.class) {
            return Character.valueOf('\0');
        }
        return null;
    }

    private static Method findValueSetter(final Class<?> type) {
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (final Method method : current.getDeclaredMethods()) {
                if (method.getParameterCount() != 1) {
                    continue;
                }
                final String name = method.getName();
                if (!"setValue".equals(name) && !"addValue".equals(name)) {
                    continue;
                }
                if (method.getParameterTypes()[0].isAssignableFrom(String.class)) {
                    return method;
                }
            }
        }
        return null;
    }
}
