package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR4_getDisplay_1_SBUTest {

    @Test
    public void testGetDisplay() throws Exception {
        // arrange: a concept definition component that carries a display
        CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent();
        concept.setDisplay("Blue (#0000FFFF)");

        ConceptDefinitionComponentAccessorR4 accessor = newAccessor(concept);
        assertNotNull("the accessor under test must be created", accessor);

        // act
        Optional<String> display = accessor.getDisplay();

        // assert: the display of the wrapped concept is returned
        assertTrue("getDisplay() must return a value while the concept has a display", display.isPresent());
        assertThat(display.get(), Matchers.equalTo("Blue (#0000FFFF)"));

        // arrange + act + assert: without a display an empty optional is returned
        CodeSystem.ConceptDefinitionComponent conceptWithoutDisplay = new CodeSystem.ConceptDefinitionComponent();
        Optional<String> missingDisplay = newAccessor(conceptWithoutDisplay).getDisplay();
        assertFalse("getDisplay() must return an empty optional when the concept has no display",
                missingDisplay.isPresent());
    }

    /**
     * Creates an accessor around the given concept definition component.
     */
    private static ConceptDefinitionComponentAccessorR4 newAccessor(
            final CodeSystem.ConceptDefinitionComponent concept) throws Exception {

        for (final Constructor<?> constructor : ConceptDefinitionComponentAccessorR4.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean resolvable = true;

            for (int i = 0; i < parameterTypes.length && resolvable; i++) {
                final Class<?> parameterType = parameterTypes[i];
                if (parameterType.isInstance(concept)) {
                    arguments[i] = concept;
                } else if (parameterType.isInterface()) {
                    arguments[i] = Mockito.mock(parameterType);
                } else if (parameterType == String.class) {
                    arguments[i] = "";
                } else if (parameterType == boolean.class) {
                    arguments[i] = Boolean.FALSE;
                } else if (parameterType == int.class) {
                    arguments[i] = Integer.valueOf(0);
                } else if (parameterType == long.class) {
                    arguments[i] = Long.valueOf(0L);
                } else {
                    resolvable = false;
                }
            }

            if (resolvable) {
                return (ConceptDefinitionComponentAccessorR4) constructor.newInstance(arguments);
            }
        }

        return newAccessorByFieldInjection(concept);
    }

    /**
     * Fallback: creates the accessor without running its constructor and injects the wrapped concept.
     */
    private static ConceptDefinitionComponentAccessorR4 newAccessorByFieldInjection(
            final CodeSystem.ConceptDefinitionComponent concept) throws Exception {

        final ConceptDefinitionComponentAccessorR4 accessor = Mockito.mock(
                ConceptDefinitionComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);

        for (Class<?> current = ConceptDefinitionComponentAccessorR4.class; current != null; current = current.getSuperclass()) {
            try {
                final Field field = current.getDeclaredField("concept");
                field.setAccessible(true);
                field.set(accessor, concept);
                return accessor;
            } catch (final NoSuchFieldException ignored) {
                // try the next class in the hierarchy
            }
        }

        throw new IllegalStateException("Unable to create a ConceptDefinitionComponentAccessorR4 instance");
    }
}
