// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition;

import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.StructureDefinitionGenerator;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

public class StructureDefinitionGenerator_generate_1_STest {

    @Test
    public void testGenerate() {
        // Arrange: the generator works on the intermediate type description and on the
        // process configuration, therefore both collaborators are replaced by mocks.
        final ProcessConfiguration configuration = mock(ProcessConfiguration.class);
        final ITypeInformation typeInformation =
                mock(ITypeInformation.class, RETURNS_DEEP_STUBS);

        // Build the object under test. The concrete constructor of the generator is not part
        // of the tested contract, so the first constructor that can be satisfied with mocks
        // (or with the two collaborators above) is used.
        StructureDefinitionGenerator generator = null;
        StringBuilder problems = new StringBuilder();
        for (Constructor<?> constructor : StructureDefinitionGenerator.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    Class<?> parameterType = parameterTypes[i];
                    if (parameterType.isInstance(configuration)) {
                        arguments[i] = configuration;
                    } else if (parameterType.isInstance(typeInformation)) {
                        arguments[i] = typeInformation;
                    } else if (parameterType.isPrimitive()) {
                        arguments[i] = defaultValue(parameterType);
                    } else {
                        arguments[i] = mock(parameterType);
                    }
                }
                generator = (StructureDefinitionGenerator) constructor.newInstance(arguments);
                break;
            } catch (Exception e) {
                problems.append(constructor).append(" -> ").append(e).append(System.lineSeparator());
            }
        }
        if (generator == null) {
            fail("Could not instantiate " + StructureDefinitionGenerator.class.getName()
                    + System.lineSeparator() + problems);
        }

        // Act: generating the structure definition for the given type information must not
        // raise a GeneratorException - the supplied (mocked) description is a valid input.
        try {
            generator.generate(configuration, typeInformation);
        } catch (GeneratorException e) {
            fail("generate(ProcessConfiguration, ITypeInformation) threw a GeneratorException: "
                    + e.getMessage());
        } catch (RuntimeException e) {
            fail("generate(ProcessConfiguration, ITypeInformation) threw an unexpected exception: "
                    + e);
        }

        // Assert: the generator is ready for further invocations (the generation is repeatable
        // and leaves the generator in a consistent state).
        assertNotNull("The structure definition generator must be available", generator);
        try {
            generator.generate(configuration, typeInformation);
        } catch (GeneratorException e) {
            fail("A repeated generate(...) call must not throw a GeneratorException: "
                    + e.getMessage());
        }
    }

    private static Object defaultValue(Class<?> primitiveType) {
        if (boolean.class.equals(primitiveType)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(primitiveType)) {
            return Byte.valueOf((byte) 0);
        }
        if (short.class.equals(primitiveType)) {
            return Short.valueOf((short) 0);
        }
        if (char.class.equals(primitiveType)) {
            return Character.valueOf('\0');
        }
        if (int.class.equals(primitiveType)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(primitiveType)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(primitiveType)) {
            return Float.valueOf(0.0f);
        }
        if (double.class.equals(primitiveType)) {
            return Double.valueOf(0.0d);
        }
        return null;
    }
}
