// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<String> getDescription()
// @Override
//     public Optional<String> getDescription() {
//         if (this.structureDefinition.hasDescription()) {
//             return Optional.of(this.structureDefinition.getDescription());
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR4_getDescription_3_SBTest {

    @Test
    public void testGetDescription() throws Exception {
        final String descriptionText = "A structure definition description used by this test.";

        // given a structure definition that carries a description
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setDescription(descriptionText);

        StructureDefinitionAccessorR4 accessor = newAccessor(structureDefinition);

        // when the description is requested
        Optional<String> result = accessor.getDescription();

        // then the stored description is returned
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(descriptionText, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(descriptionText)));

        // given a structure definition without any description
        StructureDefinition emptyStructureDefinition = new StructureDefinition();

        StructureDefinitionAccessorR4 emptyAccessor = newAccessor(emptyStructureDefinition);

        // when the description is requested
        Optional<String> emptyResult = emptyAccessor.getDescription();

        // then an empty optional is returned
        assertNotNull(emptyResult);
        assertFalse(emptyResult.isPresent());
        assertEquals(Optional.empty(), emptyResult);
    }

    /**
     * Creates the accessor for the given structure definition, filling every further
     * constructor argument (e.g. the accessor cache) with a mock or, as a fallback, with null.
     */
    private static StructureDefinitionAccessorR4 newAccessor(StructureDefinition structureDefinition) throws Exception {
        for (Constructor<?> constructor : StructureDefinitionAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (!acceptsStructureDefinition(parameterTypes)) {
                continue;
            }
            constructor.setAccessible(true);
            try {
                return (StructureDefinitionAccessorR4) constructor.newInstance(
                        arguments(parameterTypes, structureDefinition, true));
            } catch (Exception mockFailure) {
                return (StructureDefinitionAccessorR4) constructor.newInstance(
                        arguments(parameterTypes, structureDefinition, false));
            }
        }
        throw new IllegalStateException(
                "StructureDefinitionAccessorR4 provides no constructor accepting a StructureDefinition");
    }

    private static boolean acceptsStructureDefinition(Class<?>[] parameterTypes) {
        for (Class<?> parameterType : parameterTypes) {
            if (parameterType == StructureDefinition.class) {
                return true;
            }
        }
        return false;
    }

    private static Object[] arguments(Class<?>[] parameterTypes, StructureDefinition structureDefinition,
                                      boolean useMocks) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (parameterTypes[i] == StructureDefinition.class) {
                arguments[i] = structureDefinition;
            } else if (useMocks) {
                arguments[i] = Mockito.mock(parameterTypes[i]);
            } else {
                arguments[i] = null;
            }
        }
        return arguments;
    }
}
