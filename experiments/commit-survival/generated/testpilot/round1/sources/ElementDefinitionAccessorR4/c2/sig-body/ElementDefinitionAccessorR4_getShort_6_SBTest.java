// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<String> getShort()
// @Override
//     public Optional<String> getShort() {
//         if (this.elementDefinition.hasShort()) {
//             return Optional.of(this.elementDefinition.getShort());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4_getShort_6_SBTest {

    @Test
    public void testGetShort() throws Exception {
        // Case 1: the wrapped element definition does carry a short value.
        ElementDefinition withShort = new ElementDefinition();
        withShort.setPath("ElementDefinition.id");
        withShort.setShort("Identifier for the element");

        ElementDefinitionAccessorR4 accessorWithShort = createAccessor(withShort);
        Optional<String> resultWithShort = accessorWithShort.getShort();

        assertTrue("getShort() must deliver a value when the element definition has a short",
                resultWithShort.isPresent());
        assertEquals("Identifier for the element", resultWithShort.get());
        assertThat(resultWithShort, Matchers.equalTo(Optional.of("Identifier for the element")));

        // Case 2: the wrapped element definition carries no short value at all.
        ElementDefinition withoutShort = new ElementDefinition();
        withoutShort.setPath("ElementDefinition.id");

        ElementDefinitionAccessorR4 accessorWithoutShort = createAccessor(withoutShort);
        Optional<String> resultWithoutShort = accessorWithoutShort.getShort();

        assertFalse("getShort() must stay empty when the element definition has no short",
                resultWithoutShort.isPresent());
        assertThat(resultWithoutShort, Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Builds the accessor for the given element definition. The constructor lookup is kept
     * generic so that the accessor is instantiated with the model object it wraps.
     */
    private static ElementDefinitionAccessorR4 createAccessor(ElementDefinition elementDefinition) throws Exception {
        for (Constructor<?> constructor : ElementDefinitionAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean takesElementDefinition = false;
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (ElementDefinition.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = elementDefinition;
                    takesElementDefinition = true;
                } else if (parameterTypes[i].isInterface()) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } else {
                    usable = false;
                    break;
                }
            }

            if (usable && takesElementDefinition) {
                constructor.setAccessible(true);
                return (ElementDefinitionAccessorR4) constructor.newInstance(arguments);
            }
        }

        // Fallback: instantiate without touching a constructor and inject the wrapped model object.
        ElementDefinitionAccessorR4 accessor =
                Mockito.mock(ElementDefinitionAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        setFieldValue(accessor, "elementDefinition", elementDefinition);
        return accessor;
    }

    private static void setFieldValue(Object target, String fieldName, Object value) throws Exception {
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fieldName);
    }
}
