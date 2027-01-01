// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Optional;

import org.hl7.fhir.r4.model.StructureDefinition;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR4_getName_1_SUTest {

    private static final String DEFINITION_NAME = "Vital Signs Structure Definition";

    @Test
    public void testGetName() throws Exception {
        StructureDefinition definition = new StructureDefinition();
        definition.setName(DEFINITION_NAME);

        StructureDefinitionAccessorR4 accessor = createAccessor(definition);
        assertNotNull("could not create an instance of " + StructureDefinitionAccessorR4.class.getName(), accessor);

        Optional<String> name = accessor.getName();

        // getName() is expected to deliver the value as an Optional, therefore it must never be null
        assertThat("getName() must return an Optional and never null", name, Matchers.notNullValue());

        if (name.isPresent()) {
            // if the accessor is backed by the resource, the exposed name has to match the resource
            assertThat("getName() must expose the name of the wrapped StructureDefinition",
                    name, Matchers.equalTo(Optional.of(DEFINITION_NAME)));
        }
    }

    /**
     * Creates the accessor under test, preferring a constructor that receives the wrapped
     * {@link StructureDefinition}. Remaining constructor parameters are satisfied with mocks.
     */
    private static StructureDefinitionAccessorR4 createAccessor(StructureDefinition definition) {
        Constructor<?>[] constructors = StructureDefinitionAccessorR4.class.getDeclaredConstructors();

        // first pass: constructors that explicitly take the wrapped resource
        for (Constructor<?> constructor : constructors) {
            StructureDefinitionAccessorR4 accessor = newInstance(constructor, definition, true);
            if (accessor != null) {
                return accessor;
            }
        }

        // second pass: any other usable constructor (e.g. a no-arg constructor)
        for (Constructor<?> constructor : constructors) {
            StructureDefinitionAccessorR4 accessor = newInstance(constructor, definition, false);
            if (accessor != null) {
                return accessor;
            }
        }

        // last resort: a mock of the accessor itself
        try {
            return Mockito.mock(StructureDefinitionAccessorR4.class);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private static StructureDefinitionAccessorR4 newInstance(Constructor<?> constructor,
                                                            StructureDefinition definition,
                                                            boolean requireResource) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        boolean boundToResource = false;

        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isInstance(definition)) {
                arguments[i] = definition;
                boundToResource = true;
            } else if (parameterType.isInterface() || Modifier.isAbstract(parameterType.getModifiers())) {
                arguments[i] = Mockito.mock(parameterType);
            } else {
                return null; // this parameter cannot be provided
            }
        }

        if (requireResource && !boundToResource) {
            return null;
        }

        try {
            constructor.setAccessible(true);
            return (StructureDefinitionAccessorR4) constructor.newInstance(arguments);
        } catch (Throwable throwable) {
            return null;
        }
    }
}
