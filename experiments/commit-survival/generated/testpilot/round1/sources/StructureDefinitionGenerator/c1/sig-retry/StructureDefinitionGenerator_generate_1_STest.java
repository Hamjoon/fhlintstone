// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition;

import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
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
        StructureDefinitionGenerator generator = createGenerator(configuration, typeInformation);
        assertNotNull("The structure definition generator must be available", generator);

        // Act: the purely mocked type information does not provide a real class name as target
        // type name. The generator therefore has to reject the input - the relevant contract is
        // that this happens as a controlled GeneratorException (never as an unchecked
        // exception) and that the behaviour is stable for repeated invocations.
        Throwable firstResult = generate(generator, configuration, typeInformation);
        Throwable secondResult = generate(generator, configuration, typeInformation);

        // Assert
        if (firstResult == null) {
            // The mocked model happened to be accepted - then the generation must be repeatable.
            assertNull("A repeated generate(...) call must not throw", secondResult);
            return;
        }

        assertTrue("generate(...) must report the problem as a GeneratorException, but threw: "
                        + firstResult,
                firstResult instanceof GeneratorException);

        GeneratorException exception = (GeneratorException) firstResult;
        assertNotNull("The GeneratorException must carry a reason", exception.getMessage());
        assertFalse("The reason of the GeneratorException must not be empty",
                exception.getMessage().trim().isEmpty());
        assertTrue("The reason must point to the rejected target type name, but was: "
                        + exception.getMessage(),
                exception.getMessage().contains("ClassName"));

        assertTrue("A repeated generate(...) call must fail in the same controlled way, but threw: "
                        + secondResult,
                secondResult instanceof GeneratorException);
    }

    private static StructureDefinitionGenerator createGenerator(ProcessConfiguration configuration,
                                                               ITypeInformation typeInformation) {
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
                return (StructureDefinitionGenerator) constructor.newInstance(arguments);
            } catch (Exception e) {
                problems.append(constructor).append(" -> ").append(e).append(System.lineSeparator());
            }
        }
        throw new AssertionError("Could not instantiate " + StructureDefinitionGenerator.class.getName()
                + System.lineSeparator() + problems);
    }

    private static Throwable generate(StructureDefinitionGenerator generator,
                                      ProcessConfiguration configuration,
                                      ITypeInformation typeInformation) {
        try {
            generator.generate(configuration, typeInformation);
            return null;
        } catch (Throwable throwable) {
            return throwable;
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
