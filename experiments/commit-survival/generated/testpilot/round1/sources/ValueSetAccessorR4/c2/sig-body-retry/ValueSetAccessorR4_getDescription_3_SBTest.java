// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ValueSetAccessorR4
// public Optional<String> getDescription()
// @Override
//     public Optional<String> getDescription() {
//         if (this.valueSet.hasDescription()) {
//             return Optional.of(this.valueSet.getDescription());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ValueSetAccessorR4_getDescription_3_SBTest {

    @Test
    public void testGetDescription() throws Exception {
        // --- case 1: the value set carries a description -------------------
        ValueSet valueSetWithDescription = new ValueSet();
        // ValueSet.description is a 0..1 element in R4, therefore HAPI exposes
        // setDescription(String) (and no addDescription(String)).
        valueSetWithDescription.setDescription("A selection of loinc codes");
        assertTrue("the value set must report a description",
                valueSetWithDescription.hasDescription());

        ValueSetAccessorR4 accessor = newAccessor(valueSetWithDescription);

        Optional<String> description = accessor.getDescription();

        assertNotNull("getDescription() must never return null", description);
        assertTrue("description must be present when the value set has one",
                description.isPresent());
        assertEquals("A selection of loinc codes", description.get());

        // --- case 2: the value set has no description ----------------------
        ValueSet valueSetWithoutDescription = new ValueSet();
        assertFalse("a fresh value set must not have a description",
                valueSetWithoutDescription.hasDescription());

        ValueSetAccessorR4 emptyAccessor = newAccessor(valueSetWithoutDescription);

        Optional<String> emptyDescription = emptyAccessor.getDescription();

        assertNotNull("getDescription() must never return null", emptyDescription);
        assertFalse("description must be empty when the value set has none",
                emptyDescription.isPresent());
        assertEquals(Optional.empty(), emptyDescription);
    }

    /**
     * Creates a {@link ValueSetAccessorR4} for the given value set, no matter which
     * constructor signature (with or without an additional {@link IAccessorCache})
     * the accessor declares.
     */
    private static ValueSetAccessorR4 newAccessor(ValueSet valueSet) throws Exception {
        for (Constructor<?> constructor : ValueSetAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean valueSetParameterFound = false;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(valueSet)) {
                    arguments[i] = valueSet;
                    valueSetParameterFound = true;
                } else if (parameterTypes[i].isInterface()) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } else if (parameterTypes[i].isPrimitive()) {
                    arguments[i] = null; // left untouched by newInstance
                } else {
                    arguments[i] = null;
                }
            }

            if (valueSetParameterFound) {
                constructor.setAccessible(true);
                return (ValueSetAccessorR4) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("No usable constructor found for ValueSetAccessorR4");
    }
}
