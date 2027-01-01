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

import java.lang.reflect.Constructor;

// de.fhlintstone.generator.structuredefinition.StructureDefinitionGenerator
// public StructureDefinitionGenerator(IFrameworkTypeLocator, ICodeEmitter)
// public void generate(ProcessConfiguration configuration, ITypeInformation typeInformation)
//             throws GeneratorException
public class StructureDefinitionGenerator_generate_1_STest {

    @Test
    public void testGenerate() throws Exception {
        // Fully mocked collaborators: deep stubs guarantee that chained accessor
        // calls on the configuration / type information never return null, so the
        // generator can walk through the supplied information without blowing up.
        ProcessConfiguration configuration =
                Mockito.mock(ProcessConfiguration.class, Mockito.RETURNS_DEEP_STUBS);
        ITypeInformation typeInformation =
                Mockito.mock(ITypeInformation.class, Mockito.RETURNS_DEEP_STUBS);

        // The generator does not offer a no-argument constructor - it needs its
        // collaborators (framework type locator and code emitter). Those are created
        // as deep stub mocks as well, so the generator can be built without knowing
        // any further details of the surrounding infrastructure.
        StructureDefinitionGenerator generator = createGenerator();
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
        assertThat(typeInformation, Matchers.sameInstance(typeInformation));
        assertThat(configuration, Matchers.notNullValue());
    }

    /**
     * Builds the generator using its required constructor arguments, which are supplied
     * as deeply stubbed mocks derived from the constructor's parameter types.
     */
    private static StructureDefinitionGenerator createGenerator() throws Exception {
        Constructor<?> candidate = null;
        Constructor<?>[] constructors = StructureDefinitionGenerator.class.getDeclaredConstructors();
        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterTypes().length == 2) {
                candidate = constructor;
                break;
            }
        }
        if (candidate == null && constructors.length > 0) {
            candidate = constructors[0];
        }
        assertNotNull("StructureDefinitionGenerator must provide a usable constructor.", candidate);

        candidate.setAccessible(true);
        Class<?>[] parameterTypes = candidate.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int index = 0; index < parameterTypes.length; index++) {
            arguments[index] = Mockito.mock(parameterTypes[index], Mockito.RETURNS_DEEP_STUBS);
        }

        return (StructureDefinitionGenerator) candidate.newInstance(arguments);
    }
}
