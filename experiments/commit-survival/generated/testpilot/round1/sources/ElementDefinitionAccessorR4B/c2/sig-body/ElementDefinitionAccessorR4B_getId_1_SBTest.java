// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

public class ElementDefinitionAccessorR4B_getId_1_SBTest {

    @Test
    public void testGetId() throws Exception {
        ElementDefinitionAccessorR4B accessor = createAccessor();

        Field field = findField("elementDefinition");
        assertNotNull("ElementDefinitionAccessorR4B must hold the wrapped element definition", field);
        field.setAccessible(true);

        Class<?> definitionType = field.getType();
        Object elementDefinition = Mockito.mock(definitionType);

        Method hasIdMethod = definitionType.getMethod("hasId");
        Method getIdMethod = definitionType.getMethod("getId");

        // the wrapped element definition carries an id
        Mockito.when(hasIdMethod.invoke(elementDefinition)).thenReturn(Boolean.TRUE);
        Mockito.when(getIdMethod.invoke(elementDefinition)).thenReturn("ElementDefinition.id");

        field.set(accessor, elementDefinition);

        Optional<String> id = accessor.getId();

        assertThat("getId() must never return null", id, Matchers.notNullValue());
        assertTrue("getId() must be present when the element definition has an id", id.isPresent());
        assertEquals("ElementDefinition.id", id.get());

        // the wrapped element definition carries no id
        Mockito.when(hasIdMethod.invoke(elementDefinition)).thenReturn(Boolean.FALSE);

        Optional<String> emptyId = accessor.getId();

        assertThat("getId() must never return null", emptyId, Matchers.notNullValue());
        assertFalse("getId() must be empty when the element definition has no id", emptyId.isPresent());
    }

    private static ElementDefinitionAccessorR4B createAccessor() throws Exception {
        try {
            return Mockito.mock(ElementDefinitionAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        } catch (RuntimeException | Error ex) {
            for (Constructor<?> constructor : ElementDefinitionAccessorR4B.class.getDeclaredConstructors()) {
                try {
                    constructor.setAccessible(true);
                    Class<?>[] parameterTypes = constructor.getParameterTypes();
                    Object[] arguments = new Object[parameterTypes.length];
                    for (int i = 0; i < parameterTypes.length; i++) {
                        arguments[i] = Mockito.mock(parameterTypes[i]);
                    }
                    return (ElementDefinitionAccessorR4B) constructor.newInstance(arguments);
                } catch (Throwable ignored) {
                    // try the next constructor
                }
            }
            throw new IllegalStateException("Could not create an ElementDefinitionAccessorR4B instance");
        }
    }

    private static Field findField(String name) {
        Class<?> type = ElementDefinitionAccessorR4B.class;
        while (type != null && type != Object.class) {
            try {
                return type.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                type = type.getSuperclass();
            }
        }
        return null;
    }
}
