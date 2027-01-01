// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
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

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5
// public Optional<String> getDisplay()
// @Override
//     public Optional<String> getDisplay() {
//         if (this.concept.hasDisplay()) {
//             return Optional.of(this.concept.getDisplay());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptDefinitionComponentAccessorR5_getDisplay_1_SBTest {

    private static final String DISPLAY = "Beispielhafter Display-Text";

    @Test
    public void testGetDisplay() {
        // --- case 1: the wrapped concept carries a display -------------------
        ConceptDefinitionComponentAccessorR5 accessor = newAccessor(newElement(true, DISPLAY));

        Optional<String> display = accessor.getDisplay();

        assertTrue("A concept having a display must return that display.", display.isPresent());
        assertEquals(DISPLAY, display.get());
        assertThat(display, Matchers.equalTo(Optional.of(DISPLAY)));

        // --- case 2: the wrapped concept has no display ----------------------
        ConceptDefinitionComponentAccessorR5 accessorWithoutDisplay = newAccessor(newElement(false, null));

        Optional<String> missing = accessorWithoutDisplay.getDisplay();

        assertFalse("A concept without a display must not return a value.", missing.isPresent());
        assertThat(missing, Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Builds a wrapped FHIR element whose {@code hasDisplay()} / {@code getDisplay()} behaviour
     * is controlled by the given flags.
     */
    private static Object newElement(final boolean hasDisplay, final String display) {
        Class<?> elementType = elementType();
        Object element = Mockito.mock(elementType);

        try {
            Method hasDisplayMethod = findMethod(elementType, "hasDisplay");
            hasDisplayMethod.setAccessible(true);
            Boolean present = (Boolean) hasDisplayMethod.invoke(element);
            Mockito.when(present).thenReturn(Boolean.valueOf(hasDisplay));

            if (hasDisplay) {
                Method getDisplayMethod = findMethod(elementType, "getDisplay");
                getDisplayMethod.setAccessible(true);
                String value = (String) getDisplayMethod.invoke(element);
                Mockito.when(value).thenReturn(display);
            }
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(
                    "Unable to stub the wrapped FHIR element of type " + elementType.getName(), exception);
        }
        return element;
    }

    /**
     * Creates the accessor around the given element. The constructor (and therefore the exact
     * signature of the accessor) is resolved reflectively, so the test stays independent of it.
     */
    private static ConceptDefinitionComponentAccessorR5 newAccessor(final Object element) {
        try {
            Constructor<?> constructor = matchingConstructor(element);
            if (constructor != null) {
                constructor.setAccessible(true);
                return (ConceptDefinitionComponentAccessorR5) constructor
                        .newInstance(argumentsFor(constructor.getParameterTypes(), element));
            }

            // Fallback: instantiate without running the constructor and inject the element.
            ConceptDefinitionComponentAccessorR5 accessor = Mockito
                    .mock(ConceptDefinitionComponentAccessorR5.class, Mockito.CALLS_REAL_METHODS);
            Field field = elementField();
            field.setAccessible(true);
            field.set(accessor, element);
            return accessor;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to create " + ConceptDefinitionComponentAccessorR5.class, exception);
        }
    }

    private static Constructor<?> matchingConstructor(final Object element) {
        Constructor<?> result = null;
        for (Constructor<?> constructor : ConceptDefinitionComponentAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameters = constructor.getParameterTypes();
            boolean acceptsElement = false;
            for (Class<?> parameter : parameters) {
                if (parameter.isInstance(element)) {
                    acceptsElement = true;
                    break;
                }
            }
            if (acceptsElement && (result == null || parameters.length < result.getParameterCount())) {
                result = constructor;
            }
        }
        return result;
    }

    private static Object[] argumentsFor(final Class<?>[] parameters, final Object element) {
        Object[] arguments = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            Class<?> parameter = parameters[i];
            if (parameter.isInstance(element)) {
                arguments[i] = element;
            } else if (IAccessorCache.class.isAssignableFrom(parameter)) {
                arguments[i] = Mockito.mock(IAccessorCache.class);
            } else if (parameter.isPrimitive()) {
                arguments[i] = defaultValue(parameter);
            } else {
                arguments[i] = null;
            }
        }
        return arguments;
    }

    private static Object defaultValue(final Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class) {
            return Character.valueOf((char) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class) {
            return Double.valueOf(0D);
        }
        return null;
    }

    private static Class<?> elementType() {
        return elementField().getType();
    }

    private static Field elementField() {
        for (Field field : ConceptDefinitionComponentAccessorR5.class.getDeclaredFields()) {
            Class<?> type = field.getType();
            if (!type.isPrimitive() && hasMethod(type, "hasDisplay") && hasMethod(type, "getDisplay")) {
                return field;
            }
        }
        throw new IllegalStateException("No wrapped FHIR element found in "
                + ConceptDefinitionComponentAccessorR5.class.getName());
    }

    private static boolean hasMethod(final Class<?> type, final String name) {
        try {
            findMethod(type, name);
            return true;
        } catch (IllegalStateException notFound) {
            return false;
        }
    }

    private static Method findMethod(final Class<?> type, final String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredMethod(name);
            } catch (NoSuchMethodException ignored) {
                // try the next entry of the hierarchy
            }
        }
        throw new IllegalStateException("Method " + name + "() not found on " + type.getName());
    }
}
