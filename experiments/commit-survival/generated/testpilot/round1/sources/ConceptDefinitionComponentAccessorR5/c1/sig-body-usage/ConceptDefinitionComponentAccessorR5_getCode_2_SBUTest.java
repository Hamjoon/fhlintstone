package de.fhlintstone.accessors.model;

import org.hl7.fhir.r5.model.ConceptDefinitionComponent;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Optional;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR5_getCode_2_SBUTest {

    @Test
    public void testGetCode() throws Exception {
        // given a concept definition component that carries a code ...
        final ConceptDefinitionComponent componentWithCode = new ConceptDefinitionComponent();
        componentWithCode.setCode("89762-0");

        // ... and one that does not carry any code
        final ConceptDefinitionComponent componentWithoutCode = new ConceptDefinitionComponent();

        final ConceptDefinitionComponentAccessorR5 accessorWithCode = newAccessor(componentWithCode);
        final ConceptDefinitionComponentAccessorR5 accessorWithoutCode = newAccessor(componentWithoutCode);

        // when the code is present, it is returned wrapped in an Optional
        final Optional<String> codeWithCode = accessorWithCode.getCode();
        assertTrue("The code should be present", codeWithCode.isPresent());
        assertThat(codeWithCode, Matchers.equalTo(Optional.<String>of("89762-0")));

        // when no code is present, an empty Optional is returned
        final Optional<String> codeWithoutCode = accessorWithoutCode.getCode();
        assertFalse("The code should not be present", codeWithoutCode.isPresent());
        assertThat(codeWithoutCode, Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Creates the accessor under test for the given FHIR component, independent of the
     * concrete constructor signature (with or without an additional cache argument).
     */
    private static ConceptDefinitionComponentAccessorR5 newAccessor(final ConceptDefinitionComponent concept)
            throws Exception {
        final Constructor<?>[] constructors = ConceptDefinitionComponentAccessorR5.class.getDeclaredConstructors();

        for (final Constructor<?> constructor : constructors) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isInstance(concept)) {
                constructor.setAccessible(true);
                return (ConceptDefinitionComponentAccessorR5) constructor.newInstance(concept);
            }
        }

        for (final Constructor<?> constructor : constructors) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length > 1 && parameterTypes[0].isInstance(concept)) {
                constructor.setAccessible(true);
                final Object[] arguments = new Object[parameterTypes.length];
                arguments[0] = concept;
                for (int i = 1; i < parameterTypes.length; i++) {
                    arguments[i] = mockArgument(parameterTypes[i]);
                }
                return (ConceptDefinitionComponentAccessorR5) constructor.newInstance(arguments);
            }
        }

        throw new IllegalStateException(
                "ConceptDefinitionComponentAccessorR5 provides no constructor accepting a ConceptDefinitionComponent.");
    }

    private static Object mockArgument(final Class<?> type) {
        if (type.isPrimitive() || Modifier.isFinal(type.getModifiers())) {
            return null;
        }
        return Mockito.mock(type);
    }
}
