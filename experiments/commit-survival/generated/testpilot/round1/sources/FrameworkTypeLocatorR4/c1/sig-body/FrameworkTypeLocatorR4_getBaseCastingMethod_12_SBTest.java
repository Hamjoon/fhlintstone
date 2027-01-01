// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.Substance;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertNotNull;

public class FrameworkTypeLocatorR4_getBaseCastingMethod_12_SBTest {

    @Test
    public void testGetBaseCastingMethod() {
        FrameworkTypeLocatorR4 typeLocator = createTypeLocator();
        assertNotNull("the type locator under test", typeLocator);

        // a data type that is covered by the locator -> the matching casting method
        Optional<String> addressCastingMethod = typeLocator.getBaseCastingMethod(new Address().getTypeName());
        assertThat(addressCastingMethod, is(Optional.of("castToAddress")));

        Optional<String> humanNameCastingMethod = typeLocator.getBaseCastingMethod(new HumanName().getTypeName());
        assertThat(humanNameCastingMethod, is(Optional.of("castToHumanName")));

        // a type that is not covered by the locator -> no casting method
        Optional<String> unsupportedCastingMethod = typeLocator.getBaseCastingMethod(new Substance().getTypeName());
        assertThat(unsupportedCastingMethod, is(Optional.<String>empty()));
    }

    /**
     * Creates the object under test without depending on a concrete constructor signature:
     * every declared constructor is tried with mocked/defaulted arguments, falling back to a
     * partial mock that delegates to the real implementation.
     */
    private static FrameworkTypeLocatorR4 createTypeLocator() {
        for (Constructor<?> constructor : FrameworkTypeLocatorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = createArgument(parameterTypes[i]);
            }
            try {
                constructor.setAccessible(true);
                return (FrameworkTypeLocatorR4) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next declared constructor
            }
        }
        return Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.CALLS_REAL_METHODS);
    }

    private static Object createArgument(Class<?> parameterType) {
        if (parameterType.isPrimitive()) {
            if (parameterType == boolean.class) {
                return Boolean.FALSE;
            }
            if (parameterType == int.class) {
                return Integer.valueOf(0);
            }
            if (parameterType == long.class) {
                return Long.valueOf(0L);
            }
            if (parameterType == double.class) {
                return Double.valueOf(0d);
            }
            if (parameterType == float.class) {
                return Float.valueOf(0f);
            }
            if (parameterType == short.class) {
                return Short.valueOf((short) 0);
            }
            if (parameterType == byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (parameterType == char.class) {
                return Character.valueOf('\u0000');
            }
            return null;
        }
        if (parameterType.isInterface() || !Modifier.isFinal(parameterType.getModifiers())) {
            try {
                return Mockito.mock(parameterType);
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }
}
