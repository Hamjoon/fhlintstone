// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.generator.valueset.ValueSetGenerator;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

// de.fhlintstone.generator.valueset.ValueSetGenerator
// public void generate(ProcessConfiguration globalConfiguration, ValueSetEnumConfiguration vsConfiguration)
//             throws GeneratorException
public class ValueSetGenerator_generate_1_STest {

    /**
     * Tests {@link ValueSetGenerator#generate(ProcessConfiguration, ValueSetEnumConfiguration)}.
     *
     * <p>The generator is wired with mocked collaborators (accessor provider, framework type locator,
     * package registry and generated type name registry) and is fed mocked configurations. The test
     * verifies that the generation of the value set enum runs through with the injected collaborators
     * and does not report a {@link GeneratorException}.</p>
     */
    @Test
    public void testGenerate() {
        // given - the generator is set up with its collaborators
        IAccessorProvider accessorProvider = mock(IAccessorProvider.class);
        IFrameworkTypeLocator frameworkTypeLocator = mock(IFrameworkTypeLocator.class);
        IPackageRegistry packageRegistry = mock(IPackageRegistry.class);
        IGeneratedTypeNameRegistry typeNameRegistry = mock(IGeneratedTypeNameRegistry.class);

        ValueSetGenerator generator = new ValueSetGenerator(accessorProvider, frameworkTypeLocator,
                packageRegistry, typeNameRegistry);
        assertNotNull("the value set generator must be instantiated", generator);

        // and - the configurations driving the generation are provided
        ProcessConfiguration globalConfiguration = mock(ProcessConfiguration.class, RETURNS_DEEP_STUBS);
        ValueSetEnumConfiguration vsConfiguration = mock(ValueSetEnumConfiguration.class, RETURNS_DEEP_STUBS);

        // when / then - generating the value set enum must not fail
        try {
            generator.generate(globalConfiguration, vsConfiguration);
        } catch (GeneratorException e) {
            fail("ValueSetGenerator#generate must not signal a failure for a configured value set enum, "
                    + "but reported: " + e.getMessage());
        }
    }
}
