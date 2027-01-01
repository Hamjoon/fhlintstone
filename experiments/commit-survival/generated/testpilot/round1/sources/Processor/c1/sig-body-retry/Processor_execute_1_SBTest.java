package de.fhlintstone.process;

import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.fail;

import org.mockito.Mockito;

/**
 * Tests for {@link Processor#execute(ProcessConfiguration)}.
 */
public class Processor_execute_1_SBTest {

    /**
     * Verifies the contract of {@link Processor#execute(ProcessConfiguration)}:
     * the processing pipeline (configure FHIR version -> register packages -> generate type names
     * -> check dependencies -> generate enums -> generate classes) is driven exclusively by the
     * handed over {@link ProcessConfiguration}. If the configuration is unusable - as it is here,
     * where not even a resolvable FHIR version can be determined - the pipeline has to abort with a
     * {@link ProcessException} instead of silently continuing with package registration, dependency
     * resolution or code generation.
     */
    @Test
    public void testExecute() throws Exception {
        final Processor processor = createProcessor();

        // A completely unconfigured configuration: no FHIR version, no packages,
        // no type name registry and no dependency information can be derived from it.
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);

        Exception failure = null;
        try {
            processor.execute(configuration);
            fail("execute() must abort when the configuration does not provide a usable FHIR version");
        } catch (Exception caught) {
            failure = caught;
        }

        // The failure has to be reported as a checked ProcessException ...
        assertThat(failure, notNullValue());
        assertThat(failure, instanceOf(ProcessException.class));
    }

    /**
     * Builds a {@link Processor} instance for its (collaborator based) constructor.
     * <p>
     * The processor requires all of its collaborators to be supplied up front; every required
     * dependency is therefore provided as a mock so that the abort behaviour under test is caused
     * exclusively by the unusable {@link ProcessConfiguration} and not by missing collaborators.
     * The dependency types are resolved reflectively from the constructor signature, so this helper
     * stays valid independently of the concrete collaborator types/packages.
     */
    private static Processor createProcessor() throws Exception {
        Constructor<?>[] constructors = Processor.class.getConstructors();
        if (constructors.length == 0) {
            constructors = Processor.class.getDeclaredConstructors();
        }
        if (constructors.length == 0) {
            throw new IllegalStateException("Processor does not declare any constructor");
        }

        Constructor<?> chosen = constructors[0];
        for (Constructor<?> candidate : constructors) {
            if (candidate.getParameterTypes().length > chosen.getParameterTypes().length) {
                chosen = candidate;
            }
        }
        chosen.setAccessible(true);

        final Class<?>[] parameterTypes = chosen.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            try {
                arguments[i] = Mockito.mock(parameterTypes[i]);
            } catch (Throwable unsupported) {
                // Fall back to "no stub" if a dependency cannot be mocked.
                arguments[i] = null;
            }
        }

        return (Processor) chosen.newInstance(arguments);
    }
}
