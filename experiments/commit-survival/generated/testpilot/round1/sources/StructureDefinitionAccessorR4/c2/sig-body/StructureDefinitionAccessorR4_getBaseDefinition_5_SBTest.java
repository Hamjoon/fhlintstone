// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

public class StructureDefinitionAccessorR4_getBaseDefinition_5_SBTest {

    private static final String PROFILE_URL = "http://example.org/StructureDefinition/Test";
    private static final String BASE_DEFINITION_URL = "http://example.org/StructureDefinition/Base";

    @Test
    public void testGetBaseDefinition() throws Exception {
        // given a structure definition that declares a base definition
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl(PROFILE_URL);
        structureDefinition.setBaseDefinition(BASE_DEFINITION_URL);

        StructureDefinitionAccessorR4 accessor = newAccessor(structureDefinition);

        // when reading the base definition
        Optional<String> baseDefinition = accessor.getBaseDefinition();

        // then it is handed back as a present optional
        assertTrue("a base definition should be returned", baseDefinition.isPresent());
        assertEquals(BASE_DEFINITION_URL, baseDefinition.get());

        // and given a structure definition without a base definition
        StructureDefinition withoutBaseDefinition = new StructureDefinition();
        withoutBaseDefinition.setUrl("http://example.org/StructureDefinition/WithoutBase");

        Optional<String> emptyBaseDefinition = newAccessor(withoutBaseDefinition).getBaseDefinition();

        // then an empty optional is returned
        assertFalse("no base definition should be returned", emptyBaseDefinition.isPresent());
        assertEquals(Optional.empty(), emptyBaseDefinition);
    }

    /**
     * Creates the accessor under test for the given structure definition.
     */
    private static StructureDefinitionAccessorR4 newAccessor(StructureDefinition structureDefinition) throws Exception {
        List<Exception> problems = new ArrayList<>();

        List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(StructureDefinitionAccessorR4.class.getDeclaredConstructors()));
        constructors.sort((first, second) -> Boolean.compare(
                !takesStructureDefinition(first.getParameterTypes(), structureDefinition),
                !takesStructureDefinition(second.getParameterTypes(), structureDefinition)));

        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = resolveArguments(parameterTypes, structureDefinition);
            if (arguments == null) {
                continue;
            }
            StructureDefinitionAccessorR4 accessor = instantiate(constructor, arguments, problems);
            if (accessor != null) {
                return accessor;
            }
        }

        for (String factoryMethodName : Arrays.asList("of", "create", "valueOf", "from", "wrap")) {
            try {
                Method factoryMethod =
                        StructureDefinitionAccessorR4.class.getMethod(factoryMethodName, StructureDefinition.class);
                if (Modifier.isStatic(factoryMethod.getModifiers())) {
                    return (StructureDefinitionAccessorR4) factoryMethod.invoke(null, structureDefinition);
                }
            } catch (Exception exception) {
                problems.add(exception);
            }
        }

        throw new IllegalStateException("Could not create a StructureDefinitionAccessorR4",
                problems.isEmpty() ? null : problems.get(0));
    }

    private static boolean takesStructureDefinition(Class<?>[] parameterTypes, StructureDefinition structureDefinition) {
        for (Class<?> parameterType : parameterTypes) {
            if (parameterType.isInstance(structureDefinition)) {
                return true;
            }
        }
        return false;
    }

    private static Object[] resolveArguments(Class<?>[] parameterTypes, StructureDefinition structureDefinition) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isInstance(structureDefinition)) {
                arguments[i] = structureDefinition;
            } else if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                arguments[i] = mock(IAccessorCache.class);
            } else if (parameterType == String.class) {
                arguments[i] = "";
            } else if (parameterType.isPrimitive()) {
                arguments[i] = defaultValue(parameterType);
            } else {
                try {
                    arguments[i] = mock(parameterType);
                } catch (RuntimeException exception) {
                    return null;
                }
            }
        }
        return arguments;
    }

    private static StructureDefinitionAccessorR4 instantiate(Constructor<?> constructor, Object[] arguments,
            List<Exception> problems) {
        try {
            constructor.setAccessible(true);
            return (StructureDefinitionAccessorR4) constructor.newInstance(arguments);
        } catch (Exception exception) {
            problems.add(exception);
            return null;
        }
    }

    private static Object defaultValue(Class<?> parameterType) {
        if (parameterType == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == byte.class) {
            return (byte) 0;
        }
        if (parameterType == short.class) {
            return (short) 0;
        }
        if (parameterType == char.class) {
            return (char) 0;
        }
        if (parameterType == int.class) {
            return 0;
        }
        if (parameterType == long.class) {
            return 0L;
        }
        if (parameterType == float.class) {
            return 0F;
        }
        return 0D;
    }
}
