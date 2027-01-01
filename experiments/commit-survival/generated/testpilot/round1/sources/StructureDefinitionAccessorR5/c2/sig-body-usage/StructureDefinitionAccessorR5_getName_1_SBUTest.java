// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

import org.hl7.fhir.r5.model.StructureDefinition;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

public class StructureDefinitionAccessorR5_getName_1_SBUTest {

    @Test
    public void testGetName() throws Exception {
        // given a StructureDefinition that carries a name
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName("TestStructureDefinition");

        StructureDefinitionAccessorR5 accessor = newAccessor(structureDefinition);

        // when the name is retrieved
        Optional<String> name = accessor.getName();

        // then the name is returned as a present Optional
        assertThat("getName() must not return null", name, Matchers.notNullValue());
        assertTrue("getName() must return a present Optional", name.isPresent());
        assertThat(name.get(), Matchers.equalTo("TestStructureDefinition"));

        // and a StructureDefinition without a name results in an empty Optional
        StructureDefinition unnamedStructureDefinition = new StructureDefinition();
        Optional<String> emptyName = newAccessor(unnamedStructureDefinition).getName();

        assertThat("getName() must be empty if no name is set", emptyName,
                Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Creates an accessor for the given StructureDefinition. The constructor of the
     * accessor is determined reflectively so that the test does not depend on the
     * exact constructor signature (e.g. an additional cache parameter).
     */
    private static StructureDefinitionAccessorR5 newAccessor(StructureDefinition structureDefinition) throws Exception {
        for (Constructor<?> constructor : StructureDefinitionAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();

            int structureDefinitionIndex = -1;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(structureDefinition)) {
                    structureDefinitionIndex = i;
                    break;
                }
            }
            if (structureDefinitionIndex < 0) {
                continue;
            }

            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (i == structureDefinitionIndex) {
                    arguments[i] = structureDefinition;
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
                return (StructureDefinitionAccessorR5) constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // try the next candidate constructor
            }
        }

        // fallback: use a partial mock and inject the wrapped StructureDefinition
        StructureDefinitionAccessorR5 accessor =
                Mockito.mock(StructureDefinitionAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        injectStructureDefinition(accessor, structureDefinition);
        return accessor;
    }

    private static void injectStructureDefinition(StructureDefinitionAccessorR5 accessor,
                                                  StructureDefinition structureDefinition) throws Exception {
        for (Class<?> type = StructureDefinitionAccessorR5.class; type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField("structureDefinition");
                field.setAccessible(true);
                field.set(accessor, structureDefinition);
                return;
            } catch (NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        throw new IllegalStateException("Could not inject the StructureDefinition into the accessor");
    }
}
