// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

public class ElementDefinitionAccessorR5_getMax_4_SBTest {

    private static final String ELEMENT_DEFINITION_FIELD = "elementDefinition";
    private static final String MAX_VALUE = "17";

    @Test
    public void testGetMax() throws Exception {
        // given an element definition that declares a maximum cardinality
        ElementDefinitionAccessorR5 accessor = accessorWith(stubbedElementDefinition(true, MAX_VALUE));

        // when the maximum is requested
        Optional<String> max = accessor.getMax();

        // then the declared maximum is returned
        assertTrue("getMax() must return a value if the element definition has a maximum", max.isPresent());
        assertEquals(MAX_VALUE, max.get());
        assertThat(max, Matchers.equalTo(Optional.of(MAX_VALUE)));

        // and given an element definition without a maximum cardinality
        ElementDefinitionAccessorR5 accessorWithoutMaximum = accessorWith(stubbedElementDefinition(false, null));

        // when the maximum is requested again
        Optional<String> noMaximum = accessorWithoutMaximum.getMax();

        // then no value is returned
        assertFalse("getMax() must be empty if the element definition has no maximum", noMaximum.isPresent());
        assertThat(noMaximum, Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Creates a stubbed element definition model whose {@code hasMax()} / {@code getMax()} behaviour is defined.
     */
    private static Object stubbedElementDefinition(final boolean hasMaximum, final String maximum) throws Exception {
        Class<?> elementDefinitionType = elementType();
        Object elementDefinition = Mockito.mock(elementDefinitionType);

        Method hasMax = elementDefinitionType.getMethod("hasMax");
        Mockito.doReturn(Boolean.valueOf(hasMaximum)).when(elementDefinition);
        hasMax.invoke(elementDefinition);

        if (hasMaximum) {
            Method getMax = elementDefinitionType.getMethod("getMax");
            Mockito.doReturn(maximum).when(elementDefinition);
            getMax.invoke(elementDefinition);
        }

        return elementDefinition;
    }

    private static Class<?> elementType() throws Exception {
        return findElementDefinitionField().getType();
    }

    private static Field findElementDefinitionField() throws Exception {
        for (Class<?> type = ElementDefinitionAccessorR5.class; type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(ELEMENT_DEFINITION_FIELD);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // continue with the next entry of the class hierarchy
            }
        }
        throw new NoSuchFieldException("Field '" + ELEMENT_DEFINITION_FIELD + "' not found on "
                + ElementDefinitionAccessorR5.class.getName());
    }

    /**
     * Builds an accessor around the given element definition, using a constructor if one fits,
     * otherwise injecting the model into a real-method mock of the accessor.
     */
    private static ElementDefinitionAccessorR5 accessorWith(final Object elementDefinition) throws Exception {
        ElementDefinitionAccessorR5 accessor = accessorViaConstructor(elementDefinition);
        if (accessor != null) {
            return accessor;
        }
        accessor = Mockito.mock(ElementDefinitionAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        findElementDefinitionField().set(accessor, elementDefinition);
        return accessor;
    }

    private static ElementDefinitionAccessorR5 accessorViaConstructor(final Object elementDefinition) {
        Constructor<?> candidate = null;
        for (Constructor<?> constructor : ElementDefinitionAccessorR5.class.getDeclaredConstructors()) {
            if (candidate != null && constructor.getParameterCount() >= candidate.getParameterCount()) {
                continue;
            }
            if (!canBeCreatedWith(constructor, elementDefinition)) {
                continue;
            }
            candidate = constructor;
        }
        if (candidate == null) {
            return null;
        }
        try {
            candidate.setAccessible(true);
            return (ElementDefinitionAccessorR5) candidate.newInstance(argumentsFor(candidate, elementDefinition));
        } catch (RuntimeException | ReflectiveOperationException e) {
            return null;
        }
    }

    private static boolean canBeCreatedWith(final Constructor<?> constructor, final Object elementDefinition) {
        boolean acceptsElementDefinition = false;
        for (Class<?> parameterType : constructor.getParameterTypes()) {
            if (parameterType.isInstance(elementDefinition)) {
                acceptsElementDefinition = true;
            } else if (!isMockable(parameterType)) {
                return false;
            }
        }
        return acceptsElementDefinition;
    }

    private static boolean isMockable(final Class<?> type) {
        return type.isInterface() || !Modifier.isFinal(type.getModifiers());
    }

    private static Object[] argumentsFor(final Constructor<?> constructor, final Object elementDefinition) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = parameterTypes[i].isInstance(elementDefinition)
                    ? elementDefinition
                    : Mockito.mock(parameterTypes[i]);
        }
        return arguments;
    }
}
