// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Tests {@link ElementDefinitionAccessorR4B#getId()}.
 */
public class ElementDefinitionAccessorR4B_getId_1_SBTest {

    private static final String ELEMENT_DEFINITION_ID = "ElementDefinition/test-id";

    @Test
    public void testGetId() throws Exception {
        // given an element definition that carries an id
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(ELEMENT_DEFINITION_ID);

        ElementDefinitionAccessorR4B accessor = newAccessor(elementDefinition);

        // when / then the id is wrapped into an Optional
        Optional<String> id = accessor.getId();
        assertTrue("getId() must deliver a value for an element definition having an id", id.isPresent());
        assertEquals(ELEMENT_DEFINITION_ID, id.get());
        assertThat(id, Matchers.is(Matchers.equalTo(Optional.of(ELEMENT_DEFINITION_ID))));

        // given an element definition without an id
        ElementDefinition elementDefinitionWithoutId = new ElementDefinition();

        // when / then an empty Optional is returned
        Optional<String> idWithoutId = newAccessor(elementDefinitionWithoutId).getId();
        assertFalse("getId() must deliver an empty Optional for an element definition without an id",
                idWithoutId.isPresent());
        assertThat(idWithoutId, Matchers.is(Matchers.<Optional<String>>equalTo(Optional.<String>empty())));
    }

    /**
     * Creates an accessor for the given element definition, no matter which constructor
     * signature the accessor declares.
     */
    private static ElementDefinitionAccessorR4B newAccessor(final ElementDefinition elementDefinition) throws Exception {
        Throwable lastFailure = null;
        for (final Constructor<?> constructor : ElementDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = argumentFor(parameterTypes[i], elementDefinition);
            }
            try {
                constructor.setAccessible(true);
                return (ElementDefinitionAccessorR4B) constructor.newInstance(arguments);
            } catch (final Throwable throwable) {
                lastFailure = throwable;
            }
        }
        return newAccessorWithInjectedModel(elementDefinition, lastFailure);
    }

    private static Object argumentFor(final Class<?> parameterType, final ElementDefinition elementDefinition) {
        if (!parameterType.isPrimitive() && parameterType.isAssignableFrom(ElementDefinition.class)) {
            return elementDefinition;
        }
        if (!parameterType.isPrimitive() && IAccessorCache.class.isAssignableFrom(parameterType)) {
            return Mockito.mock(IAccessorCache.class);
        }
        if (parameterType == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (parameterType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (parameterType == char.class) {
            return Character.valueOf((char) 0);
        }
        if (parameterType == int.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class) {
            return Long.valueOf(0L);
        }
        if (parameterType == float.class) {
            return Float.valueOf(0f);
        }
        if (parameterType == double.class) {
            return Double.valueOf(0d);
        }
        if (!parameterType.isPrimitive()) {
            try {
                return Mockito.mock(parameterType);
            } catch (final RuntimeException exception) {
                return null;
            }
        }
        return null;
    }

    private static ElementDefinitionAccessorR4B newAccessorWithInjectedModel(final ElementDefinition elementDefinition,
                                                                            final Throwable cause) throws Exception {
        try {
            final ElementDefinitionAccessorR4B accessor =
                    Mockito.mock(ElementDefinitionAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
            injectModel(accessor, elementDefinition);
            return accessor;
        } catch (final Exception exception) {
            throw new IllegalStateException("Unable to create an ElementDefinitionAccessorR4B instance.", cause);
        }
    }

    private static void injectModel(final Object accessor, final Object model) throws Exception {
        for (Class<?> type = accessor.getClass(); type != null; type = type.getSuperclass()) {
            try {
                final Field field = type.getDeclaredField("elementDefinition");
                field.setAccessible(true);
                field.set(accessor, model);
                return;
            } catch (final NoSuchFieldException exception) {
                // look at the next type of the hierarchy
            }
        }
        throw new NoSuchFieldException("No field 'elementDefinition' found.");
    }
}
