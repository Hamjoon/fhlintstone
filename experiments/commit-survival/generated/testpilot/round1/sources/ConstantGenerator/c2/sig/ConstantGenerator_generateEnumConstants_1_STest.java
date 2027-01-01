// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.valueset.ConstantGenerator;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.List;

/**
 * Tests {@link ConstantGenerator#generateEnumConstants(IValueSetAccessor)}.
 */
public class ConstantGenerator_generateEnumConstants_1_STest {

    @Test
    public void testGenerateEnumConstants() throws Exception {
        // A value set without any content: every accessor of the chain is answered with
        // an empty collection resp. a mock, therefore no enum constant can be derived.
        IValueSetAccessor valueSetAccessor =
                Mockito.mock(IValueSetAccessor.class, Mockito.RETURNS_DEEP_STUBS);

        ConstantGenerator constantGenerator = newConstantGenerator();

        Object enumConstants = constantGenerator.generateEnumConstants(valueSetAccessor);

        assertThat("generateEnumConstants must always return a result.",
                enumConstants, Matchers.notNullValue());
        assertTrue("The result must be a list of enum constants.",
                enumConstants instanceof List);
        assertEquals("An empty value set must not yield any enum constant.",
                0, ((List<?>) enumConstants).size());
    }

    /**
     * Creates the generator under test. The collaborator arguments are replaced by mocks
     * so that the test does not depend on a concrete package registry / accessor provider.
     */
    private static ConstantGenerator newConstantGenerator() throws Exception {
        Constructor<?>[] constructors = ConstantGenerator.class.getDeclaredConstructors();
        Constructor<?> constructor = constructors[0];
        for (Constructor<?> candidate : constructors) {
            if (candidate.getParameterCount() < constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i]);
        }
        return (ConstantGenerator) constructor.newInstance(arguments);
    }

    private static Object createArgument(Class<?> type) throws Exception {
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return Mockito.mock(type);
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }
        if (type == String.class) {
            return "";
        }
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (Exception ignored) {
            return null;
        }
    }
}
