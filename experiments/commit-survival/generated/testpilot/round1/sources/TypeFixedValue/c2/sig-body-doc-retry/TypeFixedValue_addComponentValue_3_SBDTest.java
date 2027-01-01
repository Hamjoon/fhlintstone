// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@link TypeFixedValue#addComponentValue(ITypeFixedValue)}, which adds a
 * component of a complex fixed value to the parent value.
 */
public class TypeFixedValue_addComponentValue_3_SBDTest {

    /**
     * Adds two component values to a fixed value and verifies that both components
     * are kept (in insertion order) by the parent value.
     */
    @Test
    public void testAddComponentValue() throws Exception {
        // given: a parent fixed value without any component and two component values
        TypeFixedValue fixedValue = newFixedValue();
        ITypeFixedValue firstComponent = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue secondComponent = Mockito.mock(ITypeFixedValue.class);

        assertTrue("fixed value must start without components",
                readComponentValues(fixedValue).isEmpty());

        // when: the components are added to the parent value
        fixedValue.addComponentValue(firstComponent);
        fixedValue.addComponentValue(secondComponent);

        // then: both components are stored, in the order they were added
        List<?> componentValues = readComponentValues(fixedValue);
        assertEquals("both component values must have been added", 2, componentValues.size());
        assertThat(componentValues, Matchers.contains(firstComponent, secondComponent));

        // and: adding the same component again stores it a second time (no deduplication)
        fixedValue.addComponentValue(firstComponent);
        assertThat(readComponentValues(fixedValue),
                Matchers.contains(firstComponent, secondComponent, firstComponent));
    }

    /**
     * Creates a new, empty fixed value by invoking the declared constructor of
     * {@link TypeFixedValue} with suitable arguments.
     *
     * <p>The constructor of {@code TypeFixedValue} requires several arguments
     * (names, a type name and an optional parent value). They are determined
     * reflectively so that the test does not depend on the concrete parameter
     * types of the constructor.</p>
     *
     * @return a newly created fixed value without any component value
     * @throws Exception if the fixed value cannot be created
     */
    private static TypeFixedValue newFixedValue() throws Exception {
        Constructor<?> constructor = findSuitableConstructor();
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Type[] genericParameterTypes = constructor.getGenericParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i], genericParameterTypes[i]);
        }

        return (TypeFixedValue) constructor.newInstance(arguments);
    }

    /**
     * Searches the constructor of {@link TypeFixedValue} that takes an optional
     * parent value as its last parameter.
     *
     * @return the constructor to use for creating a fixed value
     */
    private static Constructor<?> findSuitableConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> constructor : TypeFixedValue.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length > 0
                    && Optional.class.isAssignableFrom(parameterTypes[parameterTypes.length - 1])) {
                return constructor;
            }
            if (fallback == null) {
                fallback = constructor;
            }
        }
        assertNotNull("TypeFixedValue must declare a constructor", fallback);
        return fallback;
    }

    /**
     * Creates a value for a constructor parameter according to its type.
     *
     * @param parameterType the declared type of the parameter
     * @param genericType   the generic type of the parameter
     * @return a usable argument value
     */
    private static Object createArgument(Class<?> parameterType, Type genericType) {
        if (String.class.equals(parameterType)) {
            return "";
        }
        if (Optional.class.isAssignableFrom(parameterType)) {
            if (genericType instanceof ParameterizedType
                    && StringifiedValue.class.equals(((ParameterizedType) genericType).getRawType())) {
                return Optional.of(Mockito.mock(StringifiedValue.class));
            }
            return Optional.empty();
        }
        if (!parameterType.isPrimitive()
                && (parameterType.isInterface() || !Modifier.isFinal(parameterType.getModifiers()))) {
            return Mockito.mock(parameterType);
        }
        return null;
    }

    /**
     * Reads the internal component list of the given fixed value.
     *
     * @param fixedValue the value whose components are read
     * @return a mutable copy of the stored component values
     * @throws Exception if the component list cannot be accessed
     */
    private static List<?> readComponentValues(TypeFixedValue fixedValue) throws Exception {
        Field componentValueList = TypeFixedValue.class.getDeclaredField("componentValueList");
        componentValueList.setAccessible(true);
        Object value = componentValueList.get(fixedValue);
        assertNotNull("the component value list must be initialised", value);
        return new ArrayList<Object>((List<?>) value);
    }
}
