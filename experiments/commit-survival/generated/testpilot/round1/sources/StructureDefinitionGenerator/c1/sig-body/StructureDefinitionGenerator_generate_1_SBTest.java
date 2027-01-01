package de.fhlintstone.generator.structuredefinition;

import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class StructureDefinitionGenerator_generate_1_SBTest {

    @Test
    public void testGenerate() {
        // The type information does not deliver a ClassName as target type name
        // (getTypeName() is not stubbed and therefore returns null), so the
        // generation has to be aborted with a GeneratorException.
        final ITypeInformation typeInformation = mock(ITypeInformation.class);
        final ProcessConfiguration configuration = mock(ProcessConfiguration.class);

        // The generator is created without invoking its constructor, but every
        // call is delegated to the real implementation.
        final StructureDefinitionGenerator generator =
                mock(StructureDefinitionGenerator.class, CALLS_REAL_METHODS);

        try {
            generator.generate(configuration, typeInformation);
            fail("Expected a GeneratorException, because the target type name is no ClassName.");
        } catch (final GeneratorException exception) {
            assertThat(exception.getMessage(), containsString("is not a ClassName"));
        }

        verify(typeInformation, atLeastOnce()).getTypeName();
    }
}
