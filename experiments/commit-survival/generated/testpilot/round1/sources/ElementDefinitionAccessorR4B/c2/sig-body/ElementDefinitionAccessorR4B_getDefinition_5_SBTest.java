// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;

import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<String> getDefinition()
// @Override
//     public Optional<String> getDefinition() {
//         if (this.elementDefinition.hasDefinition()) {
//             return Optional.of(this.elementDefinition.getDefinition());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4B_getDefinition_5_SBTest {

    @Test
    public void testGetDefinition() throws Exception {
        // an element definition that carries a definition
        ElementDefinition withDefinition = new ElementDefinition();
        withDefinition.setPath("Patient.name");
        withDefinition.setDefinition("The name of the patient.");

        // an element definition without any definition
        ElementDefinition withoutDefinition = new ElementDefinition();
        withoutDefinition.setPath("Patient.gender");

        // case 1: hasDefinition() == true -> Optional.of(...)
        ElementDefinitionAccessorR4B accessorWithDefinition = newAccessor(withDefinition);
        Optional<String> definition = accessorWithDefinition.getDefinition();

        assertTrue("getDefinition() must return a present Optional when the element has a definition",
                definition.isPresent());
        assertEquals("The name of the patient.", definition.get());
        assertThat(definition, Matchers.equalTo(Optional.of("The name of the patient.")));

        // case 2: hasDefinition() == false -> Optional.empty()
        ElementDefinitionAccessorR4B accessorWithoutDefinition = newAccessor(withoutDefinition);
        Optional<String> emptyDefinition = accessorWithoutDefinition.getDefinition();

        assertFalse("getDefinition() must return an empty Optional when the element has no definition",
                emptyDefinition.isPresent());
        assertEquals(Optional.empty(), emptyDefinition);
    }

    /**
     * Creates an accessor for the given {@link ElementDefinition}. The constructor of the
     * accessor is resolved reflectively so that the test works independently of the exact
     * constructor signature (with or without an {@link IAccessorCache}).
     */
    private static ElementDefinitionAccessorR4B newAccessor(ElementDefinition elementDefinition) throws Exception {
        for (Constructor<?> constructor : ElementDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> type = parameterTypes[i];
                if (type.isAssignableFrom(ElementDefinition.class)) {
                    arguments[i] = elementDefinition;
                } else if (type.isInterface()) {
                    arguments[i] = Mockito.mock(type);
                } else if (type.isEnum()) {
                    Object[] constants = type.getEnumConstants();
                    arguments[i] = (constants != null && constants.length > 0) ? constants[0] : null;
                } else if (type == boolean.class || type == Boolean.class) {
                    arguments[i] = Boolean.FALSE;
                } else if (type == int.class || type == Integer.class) {
                    arguments[i] = Integer.valueOf(0);
                } else if (type == long.class || type == Long.class) {
                    arguments[i] = Long.valueOf(0L);
                } else if (type == double.class || type == Double.class) {
                    arguments[i] = Double.valueOf(0d);
                } else if (type == float.class || type == Float.class) {
                    arguments[i] = Float.valueOf(0f);
                } else if (type == short.class || type == Short.class) {
                    arguments[i] = Short.valueOf((short) 0);
                } else if (type == byte.class || type == Byte.class) {
                    arguments[i] = Byte.valueOf((byte) 0);
                } else if (type == char.class || type == Character.class) {
                    arguments[i] = Character.valueOf('\0');
                } else if (type == String.class) {
                    arguments[i] = "";
                } else {
                    usable = false;
                }
            }

            if (!usable) {
                continue;
            }

            constructor.setAccessible(true);
            try {
                return (ElementDefinitionAccessorR4B) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next candidate constructor
            }
        }
        throw new IllegalStateException("Unable to create an ElementDefinitionAccessorR4B instance");
    }
}
