// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<String> getId()
// @Override
//     public Optional<String> getId() {
//         if (this.elementDefinition.hasId()) {
//             return Optional.of(this.elementDefinition.getId());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4B_getId_1_SBUTest {

    private static final String ELEMENT_DEFINITION_ID = "element-definition-id";

    @Test
    public void testGetId() throws Exception {
        // ElementDefinitionAccessorR4B is a thin wrapper around a FHIR ElementDefinition:
        //   * elementDefinition.hasId() == true  -> Optional.of(elementDefinition.getId())
        //   * elementDefinition.hasId() == false -> Optional.empty()
        // The wrapped model class and the constructor of the accessor are resolved
        // reflectively, therefore this test does not depend on the concrete FHIR
        // flavour (R4 / R4B / ...) that the accessor is built upon.
        final Class<?> elementType = findWrappedElementType();
        assertNotNull("ElementDefinitionAccessorR4B has to wrap an element definition", elementType);

        final Object elementDefinition = Mockito.mock(elementType);
        final Method hasId = elementType.getMethod("hasId");
        final Method getId = elementType.getMethod("getId");

        // 1) the wrapped element definition does not carry an id -> Optional.empty()
        Mockito.when(hasId.invoke(elementDefinition)).thenReturn(false);
        final Optional<String> idWithoutId = invokeGetId(createAccessor(elementType, elementDefinition));
        assertFalse("an element definition without id must not deliver an id", idWithoutId.isPresent());
        assertThat(idWithoutId, Matchers.equalTo(Optional.empty()));

        // 2) the wrapped element definition carries an id -> Optional.of(id)
        Mockito.when(hasId.invoke(elementDefinition)).thenReturn(true);
        Mockito.when(getId.invoke(elementDefinition)).thenReturn(ELEMENT_DEFINITION_ID);
        final Optional<String> idWithId = invokeGetId(createAccessor(elementType, elementDefinition));
        assertTrue("an element definition with an id must deliver that id", idWithId.isPresent());
        assertThat(idWithId, Matchers.equalTo(Optional.of(ELEMENT_DEFINITION_ID)));
    }

    @SuppressWarnings("unchecked")
    private static Optional<String> invokeGetId(Object accessor) throws Exception {
        final Method method = ElementDefinitionAccessorR4B.class.getMethod("getId");
        method.setAccessible(true);
        return (Optional<String>) method.invoke(accessor);
    }

    /**
     * Creates an accessor around the given (mocked) element definition. Every declared
     * constructor is tried; if none of them can be used, the accessor is instantiated
     * without running a constructor and the wrapped element definition is injected.
     */
    private static Object createAccessor(Class<?> elementType, Object elementDefinition) throws Exception {
        for (Constructor<?> constructor : ElementDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            int provided = 0;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(elementDefinition)) {
                    arguments[i] = elementDefinition;
                    provided++;
                } else {
                    arguments[i] = defaultValue(parameterTypes[i]);
                }
            }
            if (provided == 0) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next candidate constructor
            }
        }
        return createAccessorWithoutConstructor(elementDefinition);
    }

    private static Object createAccessorWithoutConstructor(Object elementDefinition) throws Exception {
        final ElementDefinitionAccessorR4B accessor =
                Mockito.mock(ElementDefinitionAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        final Field field = findField("elementDefinition");
        field.setAccessible(true);
        field.set(accessor, elementDefinition);
        return accessor;
    }

    private static Class<?> findWrappedElementType() {
        final Class<?> byName = fieldType("elementDefinition");
        if (byName != null) {
            return byName;
        }
        for (Class<?> current = ElementDefinitionAccessorR4B.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if ("ElementDefinition".equals(field.getType().getSimpleName())) {
                    return field.getType();
                }
            }
        }
        return null;
    }

    private static Class<?> fieldType(String name) {
        final Field field = findField(name);
        return field == null ? null : field.getType();
    }

    private static Field findField(String name) {
        for (Class<?> current = ElementDefinitionAccessorR4B.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue with the super class
            }
        }
        return null;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0.0f;
        }
        if (type == double.class) {
            return 0.0d;
        }
        return null;
    }
}
