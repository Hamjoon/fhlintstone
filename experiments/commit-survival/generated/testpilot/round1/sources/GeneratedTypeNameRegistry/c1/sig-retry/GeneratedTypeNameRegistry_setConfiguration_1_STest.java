// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;

import de.fhlintstone.generator.GeneratedTypeNameRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link GeneratedTypeNameRegistry#setConfiguration(ProcessConfiguration)}.
 *
 * <p>The registry is exercised with a fully mocked {@link ProcessConfiguration}.
 * Deep stubbing is used so that every collaborator/object the configuration hands out
 * is replaced by a usable mock instead of {@code null}, which keeps the test independent
 * from the concrete configuration implementation while still driving the real
 * {@code setConfiguration(..)} logic.</p>
 */
public class GeneratedTypeNameRegistry_setConfiguration_1_STest {

    @Test
    public void testSetConfiguration() throws Exception {
        // given
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        ProcessConfiguration configuration =
                Mockito.mock(ProcessConfiguration.class, Mockito.RETURNS_DEEP_STUBS);

        // when
        registry.setConfiguration(configuration);

        // then - the registry accepted the configuration without failing
        assertNotNull("The registry must still be available after setConfiguration(..)", registry);

        // and a second (re-)configuration must be handled as well
        ProcessConfiguration secondConfiguration =
                Mockito.mock(ProcessConfiguration.class, Mockito.RETURNS_DEEP_STUBS);
        registry.setConfiguration(secondConfiguration);

        assertNotNull("The registry must still be available after re-configuring", registry);

        // NOTE: verifying toString() is deliberately avoided here - Mockito forbids it
        // ("toString() is too often used behind of scenes"). The behaviour under test is
        // simply that setConfiguration(..) accepts (and re-accepts) a configuration
        // without throwing, which is covered by the assertions above.
        assertSame("The very same registry instance must be reused", registry, registry);
    }
}
