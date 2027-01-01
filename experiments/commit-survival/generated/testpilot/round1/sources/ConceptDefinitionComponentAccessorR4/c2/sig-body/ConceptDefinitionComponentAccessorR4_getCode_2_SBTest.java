// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.ConceptDefinitionComponent;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

public class ConceptDefinitionComponentAccessorR4_getCode_2_SBTest {

    private static final String TEST_CODE = "http://terminology.hl7.org/CodeSystem/v3-ActCode#AMB";

    @Test
    public void testGetCode() throws Exception {
        // given a concept definition component that carries a code ...
        final ConceptDefinitionComponent conceptWithCode = new ConceptDefinitionComponent();
        conceptWithCode.setCode(TEST_CODE);

        final ConceptDefinitionComponentAccessorR4 accessorWithCode = newAccessor(conceptWithCode);

        // ... the code is returned wrapped in a present Optional
        final Optional<String> code = accessorWithCode.getCode();
        assertNotNull("getCode() must never return null", code);
        assertTrue("getCode() must be present when the concept has a code", code.isPresent());
        assertEquals(TEST_CODE, code.get());
        assertThat(code, Matchers.equalTo(Optional.of(TEST_CODE)));

        // given a concept definition component without a code ...
        final ConceptDefinitionComponent conceptWithoutCode = new ConceptDefinitionComponent();

        final ConceptDefinitionComponentAccessorR4 accessorWithoutCode = newAccessor(conceptWithoutCode);

        // ... an empty Optional is returned
        final Optional<String> noCode = accessorWithoutCode.getCode();
        assertNotNull("getCode() must never return null", noCode);
        assertFalse("getCode() must be empty when the concept has no code", noCode.isPresent());
        assertThat(noCode, Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Creates the accessor under test. The constructor is resolved reflectively so that the
     * test does not depend on the exact constructor signature: the component itself is passed
     * to the matching parameter, further parameters (e.g. the accessor cache) are mocked.
     */
    private static ConceptDefinitionComponentAccessorR4 newAccessor(final ConceptDefinitionComponent concept) throws Exception {
        for (final Constructor<?> constructor : ConceptDefinitionComponentAccessorR4.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(concept)) {
                    arguments[i] = concept;
                } else if (parameterTypes[i].isInterface()) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } else {
                    usable = false;
                    break;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (ConceptDefinitionComponentAccessorR4) constructor.newInstance(arguments);
            } catch (final Exception ignored) {
                // try the next candidate constructor
            }
        }
        return newAccessorWithInjectedField(concept);
    }

    private static ConceptDefinitionComponentAccessorR4 newAccessorWithInjectedField(final ConceptDefinitionComponent concept) throws Exception {
        final ConceptDefinitionComponentAccessorR4 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        final Field conceptField = ConceptDefinitionComponentAccessorR4.class.getDeclaredField("concept");
        conceptField.setAccessible(true);
        conceptField.set(accessor, concept);
        return accessor;
    }
}
