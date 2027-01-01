package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.hl7.fhir.r4.model.StructureDefinition;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

public class StructureDefinitionAccessorR4_getName_1_SUTest {

    @Test
    public void testGetName() throws Exception {
        // given
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName("VitalSignsObservation");

        StructureDefinitionAccessorR4 accessor = createAccessor(structureDefinition);

        // when
        Optional<String> name = accessor.getName();

        // then
        assertThat("getName() must never return null", name, Matchers.notNullValue());
        assertThat("getName() must return the name of the wrapped StructureDefinition",
                name, Matchers.equalTo(Optional.of("VitalSignsObservation")));
    }

    /**
     * Builds the accessor under test for the given resource. Additional service
     * dependencies (e.g. an accessor cache) are replaced by mocks, so that the
     * accessor can be tested independently of its environment.
     */
    private static StructureDefinitionAccessorR4 createAccessor(StructureDefinition structureDefinition) throws Exception {
        List<Constructor<?>> constructors = new ArrayList<>(
                Arrays.asList(StructureDefinitionAccessorR4.class.getDeclaredConstructors()));
        constructors.sort((left, right) -> Integer.compare(left.getParameterCount(), right.getParameterCount()));

        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> parameterType = parameterTypes[i];
                if (parameterType.isInstance(structureDefinition)) {
                    arguments[i] = structureDefinition;
                } else if (parameterType.isInterface()) {
                    arguments[i] = Mockito.mock(parameterType);
                } else {
                    usable = false;
                    break;
                }
            }

            if (usable) {
                constructor.setAccessible(true);
                return (StructureDefinitionAccessorR4) constructor.newInstance(arguments);
            }
        }

        throw new AssertionError("StructureDefinitionAccessorR4 could not be instantiated");
    }
}
