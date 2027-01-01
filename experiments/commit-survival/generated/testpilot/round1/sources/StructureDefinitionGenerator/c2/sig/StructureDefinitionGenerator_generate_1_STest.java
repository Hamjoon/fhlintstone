// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.StructureDefinitionGenerator;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.StructureDefinitionGenerator
// public void generate(ProcessConfiguration configuration, ITypeInformation typeInformation)
//             throws GeneratorException
public class StructureDefinitionGenerator_generate_1_STest {

    @Test
    public void testGenerate() {
        // Fully mocked collaborators: deep stubs guarantee that chained accessor
        // calls on the configuration / type information never return null, so the
        // generator can walk through the supplied information without blowing up.
        ProcessConfiguration configuration =
                Mockito.mock(ProcessConfiguration.class, Mockito.RETURNS_DEEP_STUBS);
        ITypeInformation typeInformation =
                Mockito.mock(ITypeInformation.class, Mockito.RETURNS_DEEP_STUBS);

        StructureDefinitionGenerator generator = new StructureDefinitionGenerator();
        assertNotNull("The structure definition generator must be instantiated.", generator);

        try {
            generator.generate(configuration, typeInformation);
        } catch (GeneratorException exception) {
            fail("generate(ProcessConfiguration, ITypeInformation) must complete without a "
                    + "GeneratorException for a properly mocked configuration and type "
                    + "information, but it threw: " + exception.getMessage());
        }

        // The passed in type information has to be handled by the generator, i.e. it must
        // still be the very same (untouched) instance afterwards.
        assertThat(typeInformation, Matchers.sameInstance(Mockito.mock(ITypeInformation.class)));
        assertThat(configuration, Matchers.notNullValue());
    }
}
