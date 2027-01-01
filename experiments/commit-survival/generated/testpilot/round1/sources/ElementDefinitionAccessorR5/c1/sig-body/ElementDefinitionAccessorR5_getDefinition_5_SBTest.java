// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getDefinition()
// @Override
//     public Optional<String> getDefinition() {
//         if (this.elementDefinition.hasDefinition()) {
//             return Optional.of(this.elementDefinition.getDefinition());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR5_getDefinition_5_SBTest {

    private static final String DEFINITION = "The definition of the element.";

    @Test
    public void testGetDefinition() throws Exception {
        // given an element definition that carries a definition
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setDefinition(DEFINITION);
        assertTrue("precondition: the element definition must have a definition",
                elementDefinition.hasDefinition());

        ElementDefinitionAccessorR5 accessor = newAccessor(elementDefinition);

        // when
        Optional<String> definition = accessor.getDefinition();

        // then the definition is returned as present optional
        assertTrue("getDefinition() must return a value if the element has a definition",
                definition.isPresent());
        assertThat(definition, Matchers.is(Optional.of(DEFINITION)));
        assertEquals(DEFINITION, definition.get());

        // and given an element definition without a definition
        ElementDefinition emptyElementDefinition = new ElementDefinition();
        assertFalse("precondition: the element definition must not have a definition",
                emptyElementDefinition.hasDefinition());

        ElementDefinitionAccessorR5 emptyAccessor = newAccessor(emptyElementDefinition);

        // when
        Optional<String> noDefinition = emptyAccessor.getDefinition();

        // then an empty optional is returned
        assertFalse("getDefinition() must not return a value if the element has no definition",
                noDefinition.isPresent());
        assertEquals(Optional.empty(), noDefinition);
    }

    /**
     * Creates the accessor under test. The constructor signature is resolved reflectively so that
     * the test does not depend on the exact parameter list (e.g. with or without an
     * {@code IAccessorCache}); any further parameters are replaced by mocks.
     */
    private static ElementDefinitionAccessorR5 newAccessor(ElementDefinition elementDefinition) throws Exception {
        for (Constructor<?> constructor : ElementDefinitionAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (!containsElementDefinition(parameterTypes)) {
                continue;
            }
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i] == ElementDefinition.class) {
                    arguments[i] = elementDefinition;
                } else if (parameterTypes[i].isPrimitive()) {
                    usable = false;
                    break;
                } else {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                }
            }
            if (!usable) {
                continue;
            }
            constructor.setAccessible(true);
            return (ElementDefinitionAccessorR5) constructor.newInstance(arguments);
        }

        // fallback: instantiate without invoking a constructor and inject the wrapped element
        ElementDefinitionAccessorR5 accessor = Mockito.mock(ElementDefinitionAccessorR5.class,
                Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
        Field field = ElementDefinitionAccessorR5.class.getDeclaredField("elementDefinition");
        field.setAccessible(true);
        field.set(accessor, elementDefinition);
        return accessor;
    }

    private static boolean containsElementDefinition(Class<?>[] parameterTypes) {
        for (Class<?> parameterType : parameterTypes) {
            if (parameterType == ElementDefinition.class) {
                return true;
            }
        }
        return false;
    }
}
