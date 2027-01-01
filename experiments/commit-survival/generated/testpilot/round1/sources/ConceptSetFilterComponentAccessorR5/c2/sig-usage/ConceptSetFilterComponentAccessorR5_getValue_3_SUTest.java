package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link ConceptSetFilterComponentAccessorR5#getValue()}.
 */
public class ConceptSetFilterComponentAccessorR5_getValue_3_SUTest {

    private static final String FILTER_VALUE = "urn:iso:std:iso:3166";

    @Test
    public void testGetValue() {
        // given a filter component that carries a value
        final ValueSet.ConceptSetFilterComponent component = new ValueSet.ConceptSetFilterComponent();
        component.setValue(FILTER_VALUE);

        // when the accessor is created for that component
        final ConceptSetFilterComponentAccessorR5 sut = newAccessor(component);

        // then the accessor exposes exactly that value
        final Optional<String> value = sut.getValue();

        assertNotNull("getValue() must never return null", value);
        assertThat("getValue() must return the value of the wrapped filter component",
                value, Matchers.equalTo(Optional.of(FILTER_VALUE)));
    }

    /**
     * Creates the accessor under test. The behaviour of {@code getValue()} does not depend on the
     * exact constructor signature of the accessor, therefore the first constructor that can be
     * populated with the given target (further dependencies are satisfied with mocks/defaults) is
     * used.
     */
    private static ConceptSetFilterComponentAccessorR5 newAccessor(final Object target) {
        final List<Constructor<?>> constructors = new ArrayList<>(
                Arrays.asList(ConceptSetFilterComponentAccessorR5.class.getDeclaredConstructors()));
        constructors.sort(Comparator.comparingInt((Constructor<?> c) -> c.getParameterCount()));

        for (final Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            try {
                return (ConceptSetFilterComponentAccessorR5) constructor
                        .newInstance(newArguments(constructor, target));
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // this constructor does not fit - try the next one
            }
        }

        throw new AssertionError("Could not create an instance of "
                + ConceptSetFilterComponentAccessorR5.class.getName());
    }

    private static Object[] newArguments(final Constructor<?> constructor, final Object target) {
        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            final Class<?> parameterType = parameterTypes[i];

            if (parameterType.isInstance(target)) {
                arguments[i] = target;
            } else if (parameterType.isInterface()) {
                arguments[i] = Mockito.mock(parameterType);
            } else if (parameterType == boolean.class || parameterType == Boolean.class) {
                arguments[i] = Boolean.FALSE;
            } else if (parameterType.isPrimitive() || Number.class.isAssignableFrom(parameterType)) {
                arguments[i] = Integer.valueOf(0);
            } else {
                throw new IllegalArgumentException("Unsupported constructor parameter: " + parameterType);
            }
        }

        return arguments;
    }
}
