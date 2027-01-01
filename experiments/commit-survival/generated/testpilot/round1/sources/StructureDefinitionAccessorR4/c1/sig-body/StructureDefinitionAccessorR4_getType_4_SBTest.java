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

public class StructureDefinitionAccessorR4_getType_4_SBTest {

    @Test
    public void testGetType() throws Exception {
        // --- case 1: the StructureDefinition carries a type -> Optional.of(type)
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setType("Patient");

        StructureDefinitionAccessorR4 accessor = newAccessor(structureDefinition);

        assertTrue("hasType() should be true for the prepared resource",
                structureDefinition.hasType());
        assertThat(accessor.getType(), Matchers.is(Optional.<String>of("Patient")));
        assertThat(accessor.getType(), Matchers.is(Optional.of(structureDefinition.getType())));

        // --- case 2: the StructureDefinition has no type -> Optional.empty()
        StructureDefinition withoutType = new StructureDefinition();
        assertFalse("hasType() should be false for an empty resource",
                withoutType.hasType());

        StructureDefinitionAccessorR4 emptyAccessor = newAccessor(withoutType);

        assertThat(emptyAccessor.getType(), Matchers.is(Optional.<String>empty()));
        assertThat(emptyAccessor.getType().isPresent(), Matchers.is(false));
    }

    /**
     * Creates the accessor under test independently of the exact constructor signature
     * (the model object is always injected, remaining parameters are filled with mocks).
     */
    private static StructureDefinitionAccessorR4 newAccessor(StructureDefinition structureDefinition)
            throws Exception {
        for (Constructor<?> constructor : StructureDefinitionAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> parameterType = parameterTypes[i];
                if (parameterType.isAssignableFrom(structureDefinition.getClass())) {
                    arguments[i] = structureDefinition;
                } else if (parameterType.isInterface()) {
                    arguments[i] = Mockito.mock(parameterType);
                } else if (parameterType == boolean.class) {
                    arguments[i] = Boolean.FALSE;
                } else if (parameterType == byte.class) {
                    arguments[i] = (byte) 0;
                } else if (parameterType == short.class) {
                    arguments[i] = (short) 0;
                } else if (parameterType == int.class) {
                    arguments[i] = 0;
                } else if (parameterType == long.class) {
                    arguments[i] = 0L;
                } else if (parameterType == float.class) {
                    arguments[i] = 0f;
                } else if (parameterType == double.class) {
                    arguments[i] = 0d;
                } else if (parameterType == char.class) {
                    arguments[i] = (char) 0;
                } else if (parameterType == IAccessorCache.class) {
                    arguments[i] = Mockito.mock(IAccessorCache.class);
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
        throw new IllegalStateException("Could not instantiate "
                + StructureDefinitionAccessorR4.class.getName());
    }
}
