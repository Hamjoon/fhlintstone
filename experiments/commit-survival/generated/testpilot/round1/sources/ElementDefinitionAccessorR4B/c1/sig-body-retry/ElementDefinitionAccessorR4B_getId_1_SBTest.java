package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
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
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(ELEMENT_DEFINITION_ID);

        final ElementDefinitionAccessorR4B accessor = newAccessor(elementDefinition);
        assertNotNull("An accessor for the given element definition must be created", accessor);

        // when / then the id is wrapped into an Optional
        final Optional<String> id = accessor.getId();
        assertTrue("getId() must deliver a value for an element definition having an id", id.isPresent());
        assertEquals(ELEMENT_DEFINITION_ID, id.get());
        assertThat(id, Matchers.is(Matchers.equalTo(Optional.of(ELEMENT_DEFINITION_ID))));

        // given an element definition without an id
        final ElementDefinition elementDefinitionWithoutId = new ElementDefinition();

        // when / then an empty Optional is returned
        final Optional<String> idWithoutId = newAccessor(elementDefinitionWithoutId).getId();
        assertFalse("getId() must deliver an empty Optional for an element definition without an id",
                idWithoutId.isPresent());
        assertThat(idWithoutId, Matchers.is(Matchers.<Optional<String>>equalTo(Optional.<String>empty())));
    }

    /**
     * Creates an accessor for the given element definition, no matter which constructor
     * signature the accessor declares. Constructors that are able to receive the model
     * directly are preferred, afterwards the model is injected into a matching field.
     */
    private static ElementDefinitionAccessorR4B newAccessor(final ElementDefinition elementDefinition) throws Exception {
        final String id = elementDefinition.getId();

        final List<Constructor<?>> declaredConstructors = new ArrayList<>();
        for (final Constructor<?> constructor : ElementDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            declaredConstructors.add(constructor);
        }

        final List<Constructor<?>> modelConstructors = new ArrayList<>();
        final List<Constructor<?>> otherConstructors = new ArrayList<>();
        for (final Constructor<?> constructor : declaredConstructors) {
            if (acceptsModel(constructor.getParameterTypes())) {
                modelConstructors.add(constructor);
            } else {
                otherConstructors.add(constructor);
            }
        }
        modelConstructors.addAll(otherConstructors);

        Throwable lastFailure = null;
        for (final Constructor<?> constructor : modelConstructors) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                final Object model = modelFor(parameterTypes[i], elementDefinition, id);
                arguments[i] = (model != null) ? model : argumentFor(parameterTypes[i]);
            }
            try {
                constructor.setAccessible(true);
                final ElementDefinitionAccessorR4B accessor =
                        (ElementDefinitionAccessorR4B) constructor.newInstance(arguments);
                injectModelIfPossible(accessor, elementDefinition, id);
                return accessor;
            } catch (final Throwable throwable) {
                lastFailure = throwable;
            }
        }
        return newAccessorWithInjectedModel(elementDefinition, id, lastFailure);
    }

    private static boolean acceptsModel(final Class<?>[] parameterTypes) {
        for (final Class<?> parameterType : parameterTypes) {
            if (parameterType.isAssignableFrom(ElementDefinition.class) || isFhirResourceType(parameterType)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the given element definition (or an equivalent instance of the requested
     * model type carrying the same id) if the accessor expects a model for that parameter.
     */
    private static Object modelFor(final Class<?> parameterType,
                                   final ElementDefinition elementDefinition,
                                   final String id) {
        if (parameterType == null) {
            return null;
        }
        if (parameterType.isAssignableFrom(ElementDefinition.class)) {
            return elementDefinition;
        }
        if (isFhirResourceType(parameterType)) {
            return instantiateFhirResource(parameterType, id);
        }
        return null;
    }

    private static Object argumentFor(final Class<?> parameterType) {
        if (parameterType.isPrimitive()) {
            return defaultValue(parameterType);
        }
        if (IAccessorCache.class.isAssignableFrom(parameterType)) {
            return Mockito.mock(IAccessorCache.class);
        }
        try {
            return Mockito.mock(parameterType);
        } catch (final Throwable throwable) {
            return null;
        }
    }

    private static Object defaultValue(final Class<?> parameterType) {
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
        return null;
    }

    private static boolean isFhirResourceType(final Class<?> type) {
        if (type == null || type.isInterface() || type.isPrimitive() || type.isArray()) {
            return false;
        }
        if (!type.getName().startsWith("org.hl7.fhir")) {
            return false;
        }
        try {
            type.getDeclaredConstructor();
            type.getMethod("setId", String.class);
            return true;
        } catch (final Throwable throwable) {
            return false;
        }
    }

    private static Object instantiateFhirResource(final Class<?> type, final String id) {
        try {
            final Object instance = type.getDeclaredConstructor().newInstance();
            if (id != null) {
                type.getMethod("setId", String.class).invoke(instance, id);
            }
            return instance;
        } catch (final Throwable throwable) {
            return null;
        }
    }

    private static ElementDefinitionAccessorR4B newAccessorWithInjectedModel(final ElementDefinition elementDefinition,
                                                                            final String id,
                                                                            final Throwable cause) throws Exception {
        try {
            final ElementDefinitionAccessorR4B accessor =
                    Mockito.mock(ElementDefinitionAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
            if (!injectModelIfPossible(accessor, elementDefinition, id)) {
                throw new NoSuchFieldException("No field holding the element definition found.");
            }
            return accessor;
        } catch (final Exception exception) {
            throw new IllegalStateException("Unable to create an ElementDefinitionAccessorR4B instance.", cause);
        }
    }

    /**
     * Sets every still empty field of the accessor that is able to hold the model.
     *
     * @return true if at least one field has been filled
     */
    private static boolean injectModelIfPossible(final Object accessor,
                                                 final ElementDefinition elementDefinition,
                                                 final String id) {
        boolean injected = false;
        for (Class<?> type = accessor.getClass(); type != null; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                final Object value = modelFor(field.getType(), elementDefinition, id);
                if (value == null) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(accessor) == null) {
                        field.set(accessor, value);
                        injected = true;
                    }
                } catch (final Throwable throwable) {
                    // look at the next field / type of the hierarchy
                }
            }
        }
        return injected;
    }
}
