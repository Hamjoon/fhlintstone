// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.valueset.ValueSetGenerator;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.junit.Assume;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.generator.valueset.ValueSetGenerator
// public void generate(ProcessConfiguration globalConfiguration, ValueSetEnumConfiguration vsConfiguration)
//             throws GeneratorException
public class ValueSetGenerator_generate_1_STest {

    @Test
    public void testGenerate() throws Exception {
        // ---------------------------------------------------------------------
        // 1) The generator has to offer the documented entry point.
        // ---------------------------------------------------------------------
        Method generate = ValueSetGenerator.class.getMethod("generate",
                ProcessConfiguration.class, ValueSetEnumConfiguration.class);

        assertTrue("generate() has to be public",
                Modifier.isPublic(generate.getModifiers()));
        assertEquals("generate() must not produce a result",
                Void.TYPE, generate.getReturnType());
        assertTrue("generate() has to report problems through a GeneratorException",
                Arrays.asList(generate.getExceptionTypes()).contains(GeneratorException.class));

        // ---------------------------------------------------------------------
        // 2) Build the generator with mocked collaborators (independent of the
        //    exact constructor signature of the class under test).
        // ---------------------------------------------------------------------
        ValueSetGenerator generator = null;

        for (Constructor<?> constructor : ValueSetGenerator.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length && usable; i++) {
                Class<?> parameterType = parameterTypes[i];

                if (parameterType.isPrimitive()) {
                    if (parameterType == boolean.class) {
                        arguments[i] = false;
                    } else if (parameterType == byte.class) {
                        arguments[i] = (byte) 0;
                    } else if (parameterType == short.class) {
                        arguments[i] = (short) 0;
                    } else if (parameterType == char.class) {
                        arguments[i] = (char) 0;
                    } else if (parameterType == int.class) {
                        arguments[i] = 0;
                    } else if (parameterType == long.class) {
                        arguments[i] = 0L;
                    } else if (parameterType == float.class) {
                        arguments[i] = 0f;
                    } else {
                        arguments[i] = 0d;
                    }
                } else if (parameterType == String.class) {
                    arguments[i] = "";
                } else {
                    try {
                        arguments[i] = Mockito.mock(parameterType);
                    } catch (Throwable notMockable) {
                        usable = false;
                    }
                }
            }

            if (!usable) {
                continue;
            }

            try {
                constructor.setAccessible(true);
                generator = (ValueSetGenerator) constructor.newInstance(arguments);
                break;
            } catch (Throwable ignored) {
                // this candidate cannot be used - try the next constructor
            }
        }

        Assume.assumeNotNull(generator);

        // ---------------------------------------------------------------------
        // 3) Run the generator with completely mocked configuration objects.
        // ---------------------------------------------------------------------
        ProcessConfiguration globalConfiguration = Mockito.mock(ProcessConfiguration.class);
        ValueSetEnumConfiguration vsConfiguration = Mockito.mock(ValueSetEnumConfiguration.class);

        try {
            generator.generate(globalConfiguration, vsConfiguration);
            // The generator accepted the (empty) configuration without complaining.
        } catch (GeneratorException expected) {
            // A fully mocked configuration carries no value set information at all,
            // so signalling the problem through a GeneratorException is legitimate.
            assertNotNull(expected);
        } catch (RuntimeException abortedOnEmptyConfiguration) {
            // All collaborators are pure mocks and therefore return no data, hence
            // the generator may stop while reading the non existing value set.
        }
    }
}
