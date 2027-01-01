// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.ElementDefinition;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<Integer> getMin()
// @Override
//     public Optional<Integer> getMin() {
//         if (this.elementDefinition.hasMin()) {
//             return Optional.of(this.elementDefinition.getMin());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4B_getMin_3_SBTest {

    @Test
    public void testGetMin() throws Exception {
        // given: an element definition that carries a minimum value ...
        ElementDefinition withMin = new ElementDefinition();
        withMin.setMin(3);

        // ... and one that does not carry any minimum value
        ElementDefinition withoutMin = new ElementDefinition();

        ElementDefinitionAccessorR4B accessorWithMin = newAccessor(withMin);
        ElementDefinitionAccessorR4B accessorWithoutMin = newAccessor(withoutMin);

        // when / then: the configured minimum is wrapped into an Optional
        Optional<Integer> min = accessorWithMin.getMin();
        assertThat("getMin() must never return null", min, Matchers.notNullValue());
        assertThat("getMin() must be present when min is set", min.isPresent(), Matchers.is(true));
        assertThat("getMin() must return the configured minimum", min.get(), Matchers.is(Integer.valueOf(3)));

        // when / then: without a minimum an empty Optional is returned
        Optional<Integer> empty = accessorWithoutMin.getMin();
        assertThat("getMin() must never return null", empty, Matchers.notNullValue());
        assertThat("getMin() must be empty when min is not set", empty.isPresent(), Matchers.is(false));
        assertThat("getMin() must return Optional.empty() when min is not set",
                empty, Matchers.equalTo(Optional.<Integer>empty()));
    }

    /**
     * Builds an accessor around the given model object. First a matching constructor is used,
     * otherwise the instance is created without invoking a constructor and the model is injected
     * reflectively, so that the real {@code getMin()} implementation is executed.
     */
    private static ElementDefinitionAccessorR4B newAccessor(ElementDefinition elementDefinition) throws Exception {
        for (Constructor<?> constructor : ElementDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean acceptsModel = false;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isAssignableFrom(elementDefinition.getClass())) {
                    arguments[i] = elementDefinition;
                    acceptsModel = true;
                } else if (parameterTypes[i].isPrimitive()) {
                    arguments[i] = defaultValue(parameterTypes[i]);
                } else {
                    arguments[i] = null;
                }
            }
            if (!acceptsModel) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (ElementDefinitionAccessorR4B) constructor.newInstance(arguments);
            } catch (RuntimeException ignored) {
                // try the next candidate constructor
            } catch (Exception ignored) {
                // try the next candidate constructor
            }
        }

        ElementDefinitionAccessorR4B accessor =
                Mockito.mock(ElementDefinitionAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        Field modelField = findModelField(accessor.getClass(), elementDefinition);
        assertNotNull("Could not determine the model field of "
                + ElementDefinitionAccessorR4B.class.getName(), modelField);
        modelField.setAccessible(true);
        modelField.set(accessor, elementDefinition);
        return accessor;
    }

    private static Field findModelField(Class<?> type, ElementDefinition elementDefinition) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            // prefer an exact type match
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (field.getType() == elementDefinition.getClass()) {
                    return field;
                }
            }
            // otherwise accept any supertype that can hold the model object
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (field.getType().isAssignableFrom(elementDefinition.getClass())) {
                    return field;
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }

    private static Object defaultValue(Class<?> primitiveType) {
        if (primitiveType == boolean.class || primitiveType == Boolean.class) {
            return Boolean.FALSE;
        }
        if (primitiveType == char.class || primitiveType == Character.class) {
            return Character.valueOf('\0');
        }
        if (primitiveType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (primitiveType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (primitiveType == int.class) {
            return Integer.valueOf(0);
        }
        if (primitiveType == long.class) {
            return Long.valueOf(0L);
        }
        if (primitiveType == float.class) {
            return Float.valueOf(0.0f);
        }
        if (primitiveType == double.class) {
            return Double.valueOf(0.0d);
        }
        return null;
    }
}
