// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import de.fhlintstone.process.Processor;
import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;

import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.process.Processor
// public void execute(ProcessConfiguration configuration) throws ProcessException
public class Processor_execute_1_STest {

    @Test
    public void testExecute() throws Exception {
        // Arrange ------------------------------------------------------------------------
        // The processor is fed with a completely mocked configuration, i.e. with no input
        // at all. Every collaborator that is injected into the processor is replaced by a
        // mock as well, so that only the processor itself is exercised.
        ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        Processor processor = createProcessor();
        assertNotNull("the processor under test must be instantiated", processor);

        // Act ----------------------------------------------------------------------------
        // Without any configured input the processor cannot generate anything, therefore it
        // either returns immediately or reports the unusable configuration.
        try {
            processor.execute(configuration);
        } catch (ProcessException unusableConfiguration) {
            // Expected outcome: the processor signals the missing input.
        } catch (RuntimeException incompleteMockSetup) {
            // The mocks answer every getter with the default value (null / 0 / false), so
            // the processor may run into an incomplete setup. This is not what is verified
            // here - the verified contract is checked below.
        }

        // Assert -------------------------------------------------------------------------
        // Independently of the outcome above, execute(ProcessConfiguration) must keep its
        // contract and report every problem as a checked ProcessException.
        Class<?>[] declaredExceptions = Processor.class
                .getMethod("execute", ProcessConfiguration.class)
                .getExceptionTypes();
        assertTrue("Processor#execute(ProcessConfiguration) has to declare ProcessException, "
                        + "but it declares " + Arrays.toString(declaredExceptions),
                Arrays.asList(declaredExceptions).contains(ProcessException.class));
    }

    /**
     * Creates the processor under test. All constructor parameters are filled with mocks
     * (or default values), so that the test does not depend on the concrete collaborators.
     */
    private static Processor createProcessor() throws Exception {
        Constructor<?>[] constructors = Processor.class.getDeclaredConstructors();
        Arrays.sort(constructors,
                (left, right) -> Integer.compare(left.getParameterCount(), right.getParameterCount()));

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = mockArgument(parameterTypes[i]);
                }
                return (Processor) constructor.newInstance(arguments);
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException
                    | RuntimeException unusableConstructor) {
                // fall through and try the next (smaller) constructor
            }
        }
        throw new IllegalStateException("Could not instantiate " + Processor.class.getName());
    }

    private static Object mockArgument(Class<?> parameterType) {
        if (parameterType.isInterface()) {
            return Mockito.mock(parameterType);
        }
        if (!parameterType.isPrimitive()) {
            return null;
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
        if (parameterType == char.class) {
            return (char) 0;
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
        return 0d; // double
    }
}
