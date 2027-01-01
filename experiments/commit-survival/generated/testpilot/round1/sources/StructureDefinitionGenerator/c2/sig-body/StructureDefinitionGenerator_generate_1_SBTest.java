// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition;

import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionGenerator_generate_1_SBTest {

    /**
     * Tests {@link StructureDefinitionGenerator#generate(ProcessConfiguration, ITypeInformation)}.
     *
     * <p>The type information handed over to the generator carries no target class name
     * (the mocked {@code getTypeName()} simply returns {@code null}), therefore the value is
     * not an instance of {@code ClassName} and the generator is expected to abort the
     * generation with a {@link GeneratorException} instead of emitting any code.</p>
     */
    @Test
    public void testGenerate() throws Exception {
        final StructureDefinitionGenerator generator = createGenerator();
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        final ITypeInformation typeInformation = Mockito.mock(ITypeInformation.class);

        // Nothing is stubbed on purpose: getTypeName() returns null, which is never an
        // instance of ClassName, so the generator must reject this structure definition.

        try {
            generator.generate(configuration, typeInformation);
            fail("Expected a GeneratorException because the target type name is no ClassName.");
        } catch (final GeneratorException exception) {
            assertThat(exception.getMessage(), Matchers.containsString("is not a ClassName"));
        }
    }

    /**
     * Creates the generator under test independently of the concrete constructor signature by
     * using the constructor with the fewest parameters and supplying mocks / default values
     * for all of its parameters.
     */
    private static StructureDefinitionGenerator createGenerator() throws Exception {
        final Constructor<?>[] constructors = StructureDefinitionGenerator.class.getDeclaredConstructors();
        Arrays.sort(constructors,
                Comparator.comparingInt((Constructor<?> constructor) -> constructor.getParameterCount()));

        for (final Constructor<?> constructor : constructors) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];

            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = createArgument(parameterTypes[i]);
                if (arguments[i] == null) {
                    usable = false;
                    break;
                }
            }

            if (!usable) {
                continue;
            }

            constructor.setAccessible(true);
            try {
                return (StructureDefinitionGenerator) constructor.newInstance(arguments);
            } catch (final InstantiationException | IllegalAccessException | InvocationTargetException ignored) {
                // try the next candidate constructor
            }
        }

        throw new IllegalStateException("Unable to instantiate " + StructureDefinitionGenerator.class.getName());
    }

    /**
     * Supplies a value for the given parameter type: default values for primitives, enums and
     * arrays, mocks for interfaces and non final classes, {@code null} for everything else.
     */
    private static Object createArgument(final Class<?> parameterType) {
        if (parameterType == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (parameterType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (parameterType == int.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class) {
            return Long.valueOf(0L);
        }
        if (parameterType == float.class) {
            return Float.valueOf(0.0F);
        }
        if (parameterType == double.class) {
            return Double.valueOf(0.0D);
        }
        if (parameterType == char.class) {
            return Character.valueOf('\0');
        }
        if (parameterType.isEnum()) {
            final Object[] constants = parameterType.getEnumConstants();
            return (constants == null || constants.length == 0) ? null : constants[0];
        }
        if (parameterType.isArray()) {
            return Array.newInstance(parameterType.getComponentType(), 0);
        }
        if (parameterType.isInterface() || !Modifier.isFinal(parameterType.getModifiers())) {
            return Mockito.mock(parameterType);
        }
        return null;
    }
}
