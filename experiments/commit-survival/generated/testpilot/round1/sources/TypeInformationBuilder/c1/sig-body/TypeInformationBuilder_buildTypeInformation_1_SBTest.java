// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.process.config.ProcessConfiguration;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Arrays;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

/**
 * Tests {@link TypeInformationBuilder#buildTypeInformation(ProcessConfiguration, IDependencyNode)}.
 */
public class TypeInformationBuilder_buildTypeInformation_1_SBTest {

    /**
     * The builder is handed a dependency node whose resource cannot be resolved by any of its
     * (mocked) collaborators. According to the contract of
     * {@code buildTypeInformation(ProcessConfiguration, IDependencyNode)} the builder must therefore
     * abort the processing and report a {@link GeneratorException} that names the offending resource.
     */
    @Test
    public void testBuildTypeInformation() throws Exception {
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        final IDependencyNode dependencyNode = Mockito.mock(IDependencyNode.class);

        final TypeInformationBuilder builder = newBuilderWithMockedCollaborators();

        try {
            builder.buildTypeInformation(configuration, dependencyNode);
            fail("Expected a GeneratorException because the resource of the dependency node can not be resolved.");
        } catch (GeneratorException exception) {
            assertNotNull("The generator exception has to carry a message.", exception.getMessage());
            assertThat(exception.getMessage(), Matchers.containsString("can not be resolved"));
        }

        Mockito.verify(dependencyNode, Mockito.atLeastOnce()).getResourceURI();
        Mockito.verifyNoMoreInteractions(configuration);
    }

    /**
     * Creates the builder under test. Every collaborator required by one of the declared constructors
     * is replaced by a mock, so that no resource of the dependency node can ever be resolved.
     */
    private static TypeInformationBuilder newBuilderWithMockedCollaborators() throws Exception {
        final Constructor<?>[] constructors = TypeInformationBuilder.class.getDeclaredConstructors();
        Arrays.sort(constructors,
                (first, second) -> Integer.compare(second.getParameterCount(), first.getParameterCount()));

        Exception lastFailure = null;
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                final Class<?>[] parameterTypes = constructor.getParameterTypes();
                final Object[] arguments = new Object[parameterTypes.length];
                for (int index = 0; index < parameterTypes.length; index++) {
                    arguments[index] = mockOrDefaultValue(parameterTypes[index]);
                }
                return (TypeInformationBuilder) constructor.newInstance(arguments);
            } catch (Exception failure) {
                lastFailure = failure;
            }
        }
        if (lastFailure != null) {
            throw lastFailure;
        }
        throw new IllegalStateException("TypeInformationBuilder does not declare any constructor.");
    }

    /**
     * Supplies a value for a constructor parameter: mocks for (interfaces and) classes, the neutral
     * value for enums and primitives.
     */
    private static Object mockOrDefaultValue(final Class<?> parameterType) {
        if (parameterType.isInterface()) {
            return Mockito.mock(parameterType);
        }
        if (parameterType.isEnum()) {
            final Object[] constants = parameterType.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }
        if (!parameterType.isPrimitive()) {
            try {
                return Mockito.mock(parameterType);
            } catch (RuntimeException notMockable) {
                return null;
            }
        }
        if (parameterType == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == byte.class) {
            return (byte) 0;
        }
        if (parameterType == short.class) {
            return (short) 0;
        }
        if (parameterType == int.class) {
            return 0;
        }
        if (parameterType == long.class) {
            return 0L;
        }
        if (parameterType == float.class) {
            return 0f;
        }
        if (parameterType == double.class) {
            return 0d;
        }
        if (parameterType == char.class) {
            return '\u0000';
        }
        return null;
    }
}
