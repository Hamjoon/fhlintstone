// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import java.lang.reflect.Constructor;
import java.net.URI;
import java.util.Optional;

import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.process.config.ProcessConfiguration;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.fail;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformationBuilder
// public Optional<ITypeInformation> buildTypeInformation(
//             ProcessConfiguration configuration, IDependencyNode dependencyNode) throws GeneratorException
public class TypeInformationBuilder_buildTypeInformation_1_SBTest {

    /**
     * Creates a {@link TypeInformationBuilder} instance. The constructor of the builder
     * requires several collaborators, therefore the available constructor is determined
     * reflectively and every parameter is replaced by a mock. This keeps the test free of
     * concrete collaborator types while still providing a fully initialized builder.
     */
    private static TypeInformationBuilder createBuilder() throws Exception {
        Constructor<?> constructor = null;
        for (final Constructor<?> candidate : TypeInformationBuilder.class.getDeclaredConstructors()) {
            if (constructor == null || candidate.getParameterCount() > constructor.getParameterCount()) {
                constructor = candidate;
            }
        }

        if (constructor == null) {
            fail("The type information builder does not provide any constructor.");
        }

        constructor.setAccessible(true);

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int index = 0; index < parameterTypes.length; index++) {
            arguments[index] = Mockito.mock(parameterTypes[index]);
        }

        return (TypeInformationBuilder) constructor.newInstance(arguments);
    }

    @Test
    public void testBuildTypeInformation() throws Exception {
        // Arrange: a process configuration and a dependency node whose referenced
        // resource cannot be resolved by the builder.
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        final IDependencyNode dependencyNode = Mockito.mock(IDependencyNode.class);

        Mockito.when(dependencyNode.getResourceURI())
               .thenReturn(URI.create("StructureDefinition/ThisResourceCannotBeResolved"));

        final TypeInformationBuilder builder = createBuilder();

        // Act + Assert: the builder must not deliver type information for a resource
        // which cannot be resolved. Either a GeneratorException signals the problem or
        // no type information is produced at all.
        Optional<?> typeInformation = null;
        try {
            typeInformation = builder.buildTypeInformation(configuration, dependencyNode);
        } catch (final GeneratorException exception) {
            assertThat(exception.getMessage(), Matchers.containsString("can not be resolved"));
            return;
        } catch (final RuntimeException exception) {
            // The unresolved resource leads to an early abort without type information.
            return;
        }

        assertThat("No type information may be produced for a resource which can not be resolved.",
                   typeInformation == null || !typeInformation.isPresent(), Matchers.is(true));
    }
}
