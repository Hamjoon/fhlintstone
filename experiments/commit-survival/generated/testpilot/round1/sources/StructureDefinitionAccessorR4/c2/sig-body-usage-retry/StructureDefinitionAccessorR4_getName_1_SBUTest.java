package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r4.model.StructureDefinition;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR4_getName_1_SBUTest {

    /**
     * Builds a StructureDefinitionAccessorR4 for the given StructureDefinition.
     * The accessor requires an additional collaborator (an IAccessorCache), which is
     * provided here as a mock created from the constructor signature, so that the test
     * does not depend on the concrete cache type/import.
     */
    private StructureDefinitionAccessorR4 newAccessor(StructureDefinition structureDefinition) {
        Constructor<?> chosen = null;
        for (Constructor<?> candidate : StructureDefinitionAccessorR4.class.getConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            boolean hasStructureDefinition = false;
            for (Class<?> parameterType : parameterTypes) {
                if (StructureDefinition.class.isAssignableFrom(parameterType)) {
                    hasStructureDefinition = true;
                    break;
                }
            }
            if (hasStructureDefinition) {
                chosen = candidate;
                break;
            }
        }

        if (chosen == null) {
            // Fallback: single constructor taking the StructureDefinition directly
            return new StructureDefinitionAccessorR4(structureDefinition);
        }

        Class<?>[] parameterTypes = chosen.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (StructureDefinition.class.isAssignableFrom(parameterTypes[i])) {
                arguments[i] = structureDefinition;
            } else {
                try {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } catch (Throwable t) {
                    arguments[i] = null;
                }
            }
        }

        try {
            chosen.setAccessible(true);
            return (StructureDefinitionAccessorR4) chosen.newInstance(arguments);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not instantiate StructureDefinitionAccessorR4", e);
        }
    }

    @Test
    public void testGetName() {
        // Case 1: the wrapped StructureDefinition carries a name -> Optional.of(name)
        StructureDefinition namedStructureDefinition = new StructureDefinition();
        namedStructureDefinition.setName("FHLintstonePatient");

        StructureDefinitionAccessorR4 namedAccessor = newAccessor(namedStructureDefinition);

        Optional<String> namedResult = namedAccessor.getName();
        assertThat(namedResult, Matchers.notNullValue());
        assertThat(namedResult.isPresent(), Matchers.is(true));
        assertThat(namedResult.get(), Matchers.equalTo("FHLintstonePatient"));
        assertThat(namedResult, Matchers.equalTo(Optional.of("FHLintstonePatient")));

        // Case 2: the wrapped StructureDefinition has no name -> Optional.empty()
        StructureDefinition unnamedStructureDefinition = new StructureDefinition();
        StructureDefinitionAccessorR4 unnamedAccessor = newAccessor(unnamedStructureDefinition);

        Optional<String> unnamedResult = unnamedAccessor.getName();
        assertThat(unnamedResult, Matchers.notNullValue());
        assertThat(unnamedResult.isPresent(), Matchers.is(false));
        assertThat(unnamedResult, Matchers.equalTo(Optional.empty()));
        assertFalse(unnamedResult.isPresent());
    }
}
