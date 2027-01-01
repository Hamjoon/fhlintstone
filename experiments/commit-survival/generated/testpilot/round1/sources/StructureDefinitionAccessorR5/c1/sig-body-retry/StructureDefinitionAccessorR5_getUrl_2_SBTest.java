// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Optional;

import org.hl7.fhir.r4.model.StructureDefinition;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getUrl()
// @Override
//     public Optional<String> getUrl() {
//         if (this.structureDefinition.hasUrl()) {
//             return Optional.of(this.structureDefinition.getUrl());
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR5_getUrl_2_SBTest {

    private static final String EXPECTED_URL = "http://hl7.org/fhir/StructureDefinition/Patient";

    @Test
    public void testGetUrl() throws Exception {
        // given a structure definition that carries an url
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl(EXPECTED_URL);

        StructureDefinitionAccessorR5 accessor = newAccessor(structureDefinition);
        assertNotNull("an accessor instance must be created", accessor);

        // when
        Optional<String> url = accessor.getUrl();

        // then the url of the wrapped structure definition is returned
        assertTrue("getUrl() must deliver a value if the structure definition has an url", url.isPresent());
        assertEquals(EXPECTED_URL, url.get());
        assertThat(url, Matchers.equalTo(Optional.of(EXPECTED_URL)));

        // and given a structure definition without an url
        StructureDefinition structureDefinitionWithoutUrl = new StructureDefinition();
        StructureDefinitionAccessorR5 accessorWithoutUrl = newAccessor(structureDefinitionWithoutUrl);
        assertNotNull("an accessor instance must be created", accessorWithoutUrl);

        // then an empty optional is returned
        Optional<String> emptyUrl = Optional.empty();
        assertThat(accessorWithoutUrl.getUrl(), Matchers.equalTo(emptyUrl));
        assertFalse("getUrl() must be empty if the structure definition has no url",
                accessorWithoutUrl.getUrl().isPresent());
    }

    /**
     * Creates an accessor for the given structure definition, independent of the
     * concrete constructor signature of the accessor (the surrounding services are mocked).
     *
     * <p>If no constructor can be used (private/abstract class, unexpected parameters,
     * failing initialization, ...) an instance is created without invoking any
     * constructor and the wrapped structure definition is injected afterwards.</p>
     */
    private static StructureDefinitionAccessorR5 newAccessor(final StructureDefinition structureDefinition)
            throws Exception {
        Exception lastError = null;

        for (Constructor<?> constructor : StructureDefinitionAccessorR5.class.getDeclaredConstructors()) {
            Object[] arguments = argumentsFor(constructor, structureDefinition);
            if (arguments == null) {
                continue;
            }
            constructor.setAccessible(true);
            try {
                return (StructureDefinitionAccessorR5) constructor.newInstance(arguments);
            } catch (Exception e) {
                lastError = e;
                // try the next candidate constructor
            }
        }

        // fallback: create the instance without calling a constructor and inject the definition
        try {
            StructureDefinitionAccessorR5 accessor = Mockito.mock(StructureDefinitionAccessorR5.class,
                    Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
            injectStructureDefinition(accessor, structureDefinition);
            return accessor;
        } catch (Throwable t) {
            if (lastError == null) {
                lastError = t;
            }
        }

        throw new IllegalStateException("Unable to create an instance of StructureDefinitionAccessorR5", lastError);
    }

    private static Object[] argumentsFor(final Constructor<?> constructor,
                                        final StructureDefinition structureDefinition) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isInstance(structureDefinition)) {
                arguments[i] = structureDefinition;
            } else if (IAccessorCache.class.isAssignableFrom(parameterType)
                    || parameterType.isInterface()
                    || Modifier.isAbstract(parameterType.getModifiers())) {
                arguments[i] = Mockito.mock(parameterType);
            } else if (parameterType.isPrimitive()) {
                arguments[i] = defaultValue(parameterType);
            } else if (parameterType.equals(String.class)) {
                arguments[i] = "";
            } else if (parameterType.isEnum()) {
                Object[] constants = parameterType.getEnumConstants();
                arguments[i] = (constants == null || constants.length == 0) ? null : constants[0];
            } else {
                Object instance = instantiate(parameterType);
                if (instance == null) {
                    return null;
                }
                arguments[i] = instance;
            }
        }
        return arguments;
    }

    private static Object defaultValue(final Class<?> parameterType) {
        if (boolean.class.equals(parameterType)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(parameterType)) {
            return (byte) 0;
        }
        if (short.class.equals(parameterType)) {
            return (short) 0;
        }
        if (char.class.equals(parameterType)) {
            return (char) 0;
        }
        if (int.class.equals(parameterType)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(parameterType)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(parameterType)) {
            return Float.valueOf(0f);
        }
        if (double.class.equals(parameterType)) {
            return Double.valueOf(0d);
        }
        return null;
    }

    private static Object instantiate(final Class<?> type) {
        try {
            Constructor<?> candidate = type.getDeclaredConstructor();
            candidate.setAccessible(true);
            return candidate.newInstance();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Sets the wrapped structure definition on the given accessor by reflection,
     * searching the field in the whole class hierarchy of the accessor.
     */
    private static void injectStructureDefinition(final Object target,
                                                  final StructureDefinition structureDefinition) throws Exception {
        for (Class<?> current = StructureDefinitionAccessorR5.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (field.getType().equals(StructureDefinition.class)) {
                    field.setAccessible(true);
                    field.set(target, structureDefinition);
                    return;
                }
            }
        }
        // second attempt: any field that can hold the structure definition
        for (Class<?> current = StructureDefinitionAccessorR5.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (field.getType().isInstance(structureDefinition)) {
                    field.setAccessible(true);
                    field.set(target, structureDefinition);
                    return;
                }
            }
        }
        throw new IllegalStateException("No field holding the structure definition found in "
                + StructureDefinitionAccessorR5.class.getName());
    }
}
