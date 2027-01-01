// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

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

    @Test
    public void testBuildTypeInformation() {
        // Arrange: a process configuration and a dependency node whose referenced
        // resource cannot be resolved by the builder.
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        final IDependencyNode dependencyNode = Mockito.mock(IDependencyNode.class);

        Mockito.when(dependencyNode.getResourceURI())
               .thenReturn("StructureDefinition/ThisResourceCannotBeResolved");

        final TypeInformationBuilder builder = new TypeInformationBuilder();

        // Act + Assert: the builder must signal the unresolvable resource with a
        // GeneratorException instead of returning type information.
        try {
            builder.buildTypeInformation(configuration, dependencyNode);
            fail("Expected a GeneratorException because the referenced resource can not be resolved.");
        } catch (final GeneratorException exception) {
            assertThat(exception.getMessage(), Matchers.containsString("can not be resolved"));
        }
    }
}
