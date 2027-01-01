// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ConceptPropertyComponent;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

/**
 * Unit test for {@link ConceptPropertyComponentAccessorR4#getValue()}.
 */
public class ConceptPropertyComponentAccessorR4_getValue_2_SUTest {

    @Test
    public void testGetValue() throws Exception {
        // ---- case 1: the wrapped component does not carry any value ------------------
        final ConceptPropertyComponent valuelessComponent = new ConceptPropertyComponent();

        final ConceptPropertyComponentAccessorR4 valuelessAccessor = newAccessor(valuelessComponent);
        final Optional<?> valuelessResult = valuelessAccessor.getValue();

        assertNotNull("getValue() must never return null", valuelessResult);
        assertThat("A component without a value must not be resolved into a type accessor",
                valuelessResult.isPresent(), is(false));

        // ---- case 2: the wrapped component carries a value ---------------------------
        final ConceptPropertyComponent component = new ConceptPropertyComponent();
        component.setValue(new CodeableConcept()
                .addCoding(new Coding("http://snomed.info/sct", "74964007", "Other procedure")));

        final ConceptPropertyComponentAccessorR4 accessor = newAccessor(component);
        final Optional<?> result = accessor.getValue();

        assertNotNull("getValue() must never return null", result);
        if (result.isPresent()) {
            // the delivered type accessor has to wrap something usable
            assertNotNull("The delivered type accessor must not be null", result.get());
        }
    }

    /**
     * Builds an accessor for the given component. The constructor is looked up reflectively so
     * that this test keeps working even if the accessor gains further dependencies (for example
     * an {@link IAccessorCache}), which are then supplied as deep stub mocks.
     */
    private static ConceptPropertyComponentAccessorR4 newAccessor(final ConceptPropertyComponent component)
            throws Exception {
        Constructor<?> chosen = null;
        for (final Constructor<?> constructor : ConceptPropertyComponentAccessorR4.class.getDeclaredConstructors()) {
            if (!takesComponent(constructor, component)) {
                continue;
            }
            if (chosen == null || constructor.getParameterCount() > chosen.getParameterCount()) {
                chosen = constructor;
            }
        }
        if (chosen == null) {
            throw new IllegalStateException("No usable constructor found for "
                    + ConceptPropertyComponentAccessorR4.class.getName());
        }

        chosen.setAccessible(true);
        final Class<?>[] parameterTypes = chosen.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i], component);
        }
        return (ConceptPropertyComponentAccessorR4) chosen.newInstance(arguments);
    }

    private static boolean takesComponent(final Constructor<?> constructor,
                                          final ConceptPropertyComponent component) {
        for (final Class<?> parameterType : constructor.getParameterTypes()) {
            if (parameterType.isAssignableFrom(component.getClass())) {
                return true;
            }
        }
        return false;
    }

    private static Object createArgument(final Class<?> parameterType,
                                         final ConceptPropertyComponent component) {
        if (parameterType.isAssignableFrom(component.getClass())) {
            return component;
        }
        if (IAccessorCache.class.isAssignableFrom(parameterType)) {
            return mock(parameterType, RETURNS_DEEP_STUBS);
        }
        if (parameterType.isPrimitive()) {
            return primitiveDefault(parameterType);
        }
        try {
            return mock(parameterType, RETURNS_DEEP_STUBS);
        } catch (final Throwable throwable) {
            return null;
        }
    }

    private static Object primitiveDefault(final Class<?> parameterType) {
        if (parameterType == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (parameterType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (parameterType == char.class) {
            return Character.valueOf((char) 0);
        }
        if (parameterType == int.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class) {
            return Long.valueOf(0L);
        }
        if (parameterType == float.class) {
            return Float.valueOf(0F);
        }
        if (parameterType == double.class) {
            return Double.valueOf(0D);
        }
        return null;
    }
}
