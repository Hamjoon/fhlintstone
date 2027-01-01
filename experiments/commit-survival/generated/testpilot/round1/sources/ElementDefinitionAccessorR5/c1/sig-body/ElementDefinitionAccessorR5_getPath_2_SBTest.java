// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getPath()
// @Override
//     public Optional<String> getPath() {
//         if (this.elementDefinition.hasPath()) {
//             return Optional.of(this.elementDefinition.getPath());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR5_getPath_2_SBTest {

    @Test
    public void testGetPath() {
        // given an element definition that carries a path
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("ElementDefinition.id");

        ElementDefinitionAccessorR5 accessor = newAccessor(elementDefinition);

        // when
        Optional<String> path = accessor.getPath();

        // then the configured path is wrapped into an Optional
        assertTrue("A set path must be present.", path.isPresent());
        assertEquals("ElementDefinition.id", path.get());
        assertThat(path, Matchers.is(Matchers.equalTo(Optional.of("ElementDefinition.id"))));

        // and given an element definition without any path
        ElementDefinition withoutPath = new ElementDefinition();
        Optional<String> emptyPath = newAccessor(withoutPath).getPath();

        // then no path is reported
        assertFalse("An unset path must not be present.", emptyPath.isPresent());
        assertThat(emptyPath, Matchers.is(Matchers.equalTo(Optional.<String>empty())));

        // and given an element definition with a blank path
        ElementDefinition blankPath = new ElementDefinition();
        blankPath.setPath("");

        // then the blank path is treated as "not set"
        assertThat(newAccessor(blankPath).getPath(),
                Matchers.is(Matchers.equalTo(Optional.<String>empty())));
    }

    /**
     * Creates an accessor for the given element definition, independent of the
     * concrete constructor signature of the accessor implementation.
     */
    private static ElementDefinitionAccessorR5 newAccessor(final ElementDefinition elementDefinition) {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        for (final Constructor<?> constructor : ElementDefinitionAccessorR5.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                final Class<?> parameterType = parameterTypes[i];
                if (parameterType.isAssignableFrom(ElementDefinition.class)) {
                    arguments[i] = elementDefinition;
                } else if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    arguments[i] = cache;
                } else {
                    usable = false;
                    break;
                }
            }

            if (!usable) {
                continue;
            }

            try {
                constructor.setAccessible(true);
                return (ElementDefinitionAccessorR5) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next candidate constructor
            }
        }

        return newMockedAccessor(elementDefinition);
    }

    /**
     * Fallback: creates an accessor that executes the real {@code getPath()}
     * implementation on top of the given element definition.
     */
    private static ElementDefinitionAccessorR5 newMockedAccessor(final ElementDefinition elementDefinition) {
        final ElementDefinitionAccessorR5 accessor =
                Mockito.mock(ElementDefinitionAccessorR5.class, Mockito.CALLS_REAL_METHODS);

        for (Class<?> type = ElementDefinitionAccessorR5.class; type != null; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())
                        || !field.getType().isAssignableFrom(ElementDefinition.class)) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(accessor, elementDefinition);
                    return accessor;
                } catch (ReflectiveOperationException ignored) {
                    // try the next field
                }
            }
        }

        throw new AssertionError("Unable to create an ElementDefinitionAccessorR5 for testing.");
    }
}
