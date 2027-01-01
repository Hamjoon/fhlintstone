package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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
     * <p>The generator is wired with mocked collaborators (package registry, accessor provider,
     * framework type locator, generated type name registry, constant generator and code emitter)
     * and is fed mocked configurations. The test verifies that the generation of the value set
     * enum runs through with the injected collaborators and does not report a
     * {@link GeneratorException}.</p>
     *
     * <p>The collaborators are created from the declared constructor signature of the generator,
     * so the test stays valid no matter how many collaborators the constructor expects.</p>
     */
    @Test
    public void testGenerate() throws Exception {
        // given - the generator is set up with its collaborators
        Constructor<?> constructor = primaryConstructor(ValueSetGenerator.class);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = collaborator(parameterTypes[i]);
        }

        ValueSetGenerator generator = (ValueSetGenerator) constructor.newInstance(arguments);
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

    /**
     * Returns the constructor that expects the most arguments (i.e. the "real" wiring constructor).
     */
    private static Constructor<?> primaryConstructor(Class<?> type) {
        Constructor<?>[] declared = type.getDeclaredConstructors();
        List<Constructor<?>> candidates = new ArrayList<Constructor<?>>();
        for (Constructor<?> candidate : declared) {
            candidates.add(candidate);
        }
        if (candidates.isEmpty()) {
            throw new IllegalStateException(type.getName() + " declares no constructor");
        }

        final List<Constructor<?>> sorted = candidates;
        java.util.Collections.sort(sorted, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return right.getParameterTypes().length - left.getParameterTypes().length;
            }
        });
        return sorted.get(0);
    }

    /**
     * Creates a mock for a collaborator type, falling back to a neutral default value for types
     * that cannot be mocked (primitives, enums, strings, final classes).
     */
    private static Object collaborator(Class<?> type) {
        if (type.isPrimitive()) {
            return primitiveDefault(type);
        }
        if (String.class.equals(type) || type.isEnum() || Modifier.isFinal(type.getModifiers())) {
            return null;
        }
        return mock(type);
    }

    private static Object primitiveDefault(Class<?> type) {
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return Byte.valueOf((byte) 0);
        }
        if (short.class.equals(type)) {
            return Short.valueOf((short) 0);
        }
        if (char.class.equals(type)) {
            return Character.valueOf('\0');
        }
        if (int.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(type)) {
            return Float.valueOf(0F);
        }
        if (double.class.equals(type)) {
            return Double.valueOf(0D);
        }
        return null;
    }
}
