// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR4_getCode_2_SBUTest {

    private static final String CODE = "12345-6";

    @Test
    public void testGetCode() throws Exception {
        final Field conceptField = findConceptField(ConceptDefinitionComponentAccessorR4.class);
        conceptField.setAccessible(true);
        final Class<?> conceptType = conceptField.getType();

        // the code currently held by the wrapped concept - null means "the concept carries no code"
        final String[] currentCode = {CODE};
        final Object concept = mockConcept(conceptType, currentCode);

        final ConceptDefinitionComponentAccessorR4 accessor =
                newAccessor(conceptType, concept, conceptField);

        // 1) the wrapped concept has a code -> that very code is returned
        final Optional<String> result = accessor.getCode();
        assertTrue("A concept carrying a code must return that code.", result.isPresent());
        assertEquals(CODE, result.get());
        assertThat(result, Matchers.is(Optional.of(CODE)));

        // 2) the wrapped concept has no code -> an empty optional is returned
        currentCode[0] = null;
        final Optional<String> resultWithoutCode = accessor.getCode();
        assertFalse("A concept without a code must not return a code.", resultWithoutCode.isPresent());
        assertThat(resultWithoutCode, Matchers.is(Optional.<String>empty()));
    }

    /**
     * Creates a stand-in for the wrapped concept which answers {@code hasCode()} / {@code getCode()}
     * according to the current content of {@code currentCode}.
     */
    private static Object mockConcept(final Class<?> conceptType, final String[] currentCode) {
        return Mockito.mock(conceptType, invocation -> {
            try {
                final String methodName = invocation.getMethod().getName();
                if ("hasCode".equals(methodName)) {
                    return currentCode[0] != null;
                }
                if ("getCode".equals(methodName)) {
                    return currentCode[0];
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            } catch (final Throwable throwable) {
                throw new IllegalStateException(throwable);
            }
        });
    }

    /**
     * Builds the accessor under test: either through a matching constructor or - as a fallback -
     * without invoking any constructor, injecting the wrapped concept afterwards.
     */
    private static ConceptDefinitionComponentAccessorR4 newAccessor(
            final Class<?> conceptType, final Object concept, final Field conceptField) throws Exception {
        for (final Constructor<?> constructor : ConceptDefinitionComponentAccessorR4.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isAssignableFrom(conceptType)) {
                try {
                    constructor.setAccessible(true);
                    return (ConceptDefinitionComponentAccessorR4) constructor.newInstance(concept);
                } catch (final ReflectiveOperationException ignored) {
                    // fall back to the mock based instantiation below
                }
            }
        }
        final ConceptDefinitionComponentAccessorR4 accessor = Mockito.mock(
                ConceptDefinitionComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        conceptField.set(accessor, concept);
        return accessor;
    }

    /**
     * Locates the field holding the wrapped concept (named "concept"), searching the whole class
     * hierarchy; as a last resort any instance field of a type offering hasCode()/getCode() is used.
     */
    private static Field findConceptField(final Class<?> type) {
        for (Class<?> current = type; current != null && !Object.class.equals(current);
             current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && "concept".equals(field.getName())) {
                    return field;
                }
            }
        }
        for (Class<?> current = type; current != null && !Object.class.equals(current);
             current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && isConceptLike(field.getType())) {
                    return field;
                }
            }
        }
        throw new IllegalStateException("Could not determine the wrapped concept of " + type.getName());
    }

    private static boolean isConceptLike(final Class<?> candidate) {
        if (candidate == null || candidate.isPrimitive() || candidate.isArray()) {
            return false;
        }
        boolean hasHasCode = false;
        boolean hasGetCode = false;
        for (final Method method : candidate.getMethods()) {
            if ("hasCode".equals(method.getName()) && method.getParameterCount() == 0) {
                hasHasCode = true;
            }
            if ("getCode".equals(method.getName()) && method.getParameterCount() == 0) {
                hasGetCode = true;
            }
        }
        return hasHasCode && hasGetCode;
    }
}
