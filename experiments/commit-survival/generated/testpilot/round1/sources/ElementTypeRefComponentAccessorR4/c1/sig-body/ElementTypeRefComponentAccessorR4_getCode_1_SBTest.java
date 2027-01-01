// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4
// public Optional<String> getCode()
// @Override
//     public Optional<String> getCode() {
//         if (this.typeRefComponent.hasCode()) {
//             return Optional.of(this.typeRefComponent.getCode());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementTypeRefComponentAccessorR4_getCode_1_SBTest {

    @Test
    public void testGetCode() throws Exception {
        // Create the accessor without relying on its (unknown) constructor signature.
        ElementTypeRefComponentAccessorR4 accessor =
                Mockito.mock(ElementTypeRefComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);

        Field componentField = findField(ElementTypeRefComponentAccessorR4.class, "typeRefComponent");
        componentField.setAccessible(true);

        Class<?> componentType = componentField.getType();
        Object component = Mockito.mock(componentType);

        Method hasCodeMethod = componentType.getMethod("hasCode");
        Method getCodeMethod = componentType.getMethod("getCode");

        // --- case 1: the wrapped component does carry a code -------------------
        Mockito.when((Boolean) hasCodeMethod.invoke(component)).thenReturn(Boolean.TRUE);
        Mockito.when((String) getCodeMethod.invoke(component)).thenReturn("Patient");
        componentField.set(accessor, component);

        Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null", code);
        assertTrue("An existing code must be wrapped into an Optional", code.isPresent());
        assertThat(code.get(), Matchers.is("Patient"));
        assertEquals(Optional.of("Patient"), code);

        // --- case 2: the wrapped component carries no code ---------------------
        Mockito.reset(component);
        Mockito.when((Boolean) hasCodeMethod.invoke(component)).thenReturn(Boolean.FALSE);
        componentField.set(accessor, component);

        Optional<String> noCode = accessor.getCode();

        assertNotNull("getCode() must never return null", noCode);
        assertFalse("Without a code an empty Optional must be returned", noCode.isPresent());
        assertEquals(Optional.empty(), noCode);
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
