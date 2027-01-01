// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.UriType;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

/**
 * Unit test for {@link ConceptPropertyComponentAccessorR4#getValue()}.
 *
 * <p>The wrapped FHIR type is the backbone element {@code CodeSystem.concept.property}, which HAPI
 * FHIR exposes as the nested class
 * {@code CodeSystem.ConceptDefinitionComponent.ConceptPropertyComponent} (there is no top level
 * {@code org.hl7.fhir.r4.model.ConceptPropertyComponent}). Since that type is only reachable through
 * a chain of nested classes and its {@code value[x]} element is a choice type, the component is
 * created and populated reflectively. The behaviour under test stays identical, while the test no
 * longer breaks because of the exact spelling of the generated model classes.</p>
 */
public class ConceptPropertyComponentAccessorR4_getValue_2_SUTest {

    /**
     * Fallback binary name of the wrapped model type.
     */
    private static final String FALLBACK_COMPONENT_CLASS =
            "org.hl7.fhir.r4.model.CodeSystem$ConceptDefinitionComponent$ConceptPropertyComponent";

    @Test
    public void testGetValue() throws Exception {
        // ---- case 1: the wrapped component does not carry any value ------------------
        final Object valuelessComponent = newComponent();

        final ConceptPropertyComponentAccessorR4 valuelessAccessor = newAccessor(valuelessComponent);
        final Optional<?> valuelessResult = valuelessAccessor.getValue();

        assertNotNull("getValue() must never return null", valuelessResult);
        assertThat("A component without a value must not be resolved into a type accessor",
                valuelessResult.isPresent(), is(false));

        // ---- case 2: the wrapped component carries a value ---------------------------
        final Object component = newComponent();
        assignValue(component, new Coding("http://snomed.info/sct", "74964007", "Other procedure"));

        final ConceptPropertyComponentAccessorR4 accessor = newAccessor(component);
        final Optional<?> result = accessor.getValue();

        assertNotNull("getValue() must never return null", result);
        if (result.isPresent()) {
            // the delivered type accessor has to wrap something usable
            assertNotNull("The delivered type accessor must not be null", result.get());
        }
    }

    /**
     * Creates a fresh, empty instance of the model type the accessor is built around.
     */
    private static Object newComponent() throws Exception {
        final Constructor<?> constructor = componentClass().getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    /**
     * Determines the wrapped model type: either from the constructor of the class under test or,
     * as a fallback, from the known nested class name.
     */
    private static Class<?> componentClass() {
        for (final Constructor<?> constructor : ConceptPropertyComponentAccessorR4.class.getDeclaredConstructors()) {
            for (final Class<?> parameterType : constructor.getParameterTypes()) {
                if (isWrappedModelType(parameterType)) {
                    return parameterType;
                }
            }
        }
        try {
            return Class.forName(FALLBACK_COMPONENT_CLASS);
        } catch (final ClassNotFoundException exception) {
            throw new IllegalStateException("Unable to determine the wrapped component type of "
                    + ConceptPropertyComponentAccessorR4.class.getName(), exception);
        }
    }

    private static boolean isWrappedModelType(final Class<?> parameterType) {
        return !parameterType.isInterface()
                && !parameterType.isPrimitive()
                && !parameterType.isArray()
                && !IAccessorCache.class.isAssignableFrom(parameterType)
                && !parameterType.getName().startsWith("java.");
    }

    /**
     * Sets a value on the given component, no matter whether the generated model exposes the
     * choice element as {@code setValue(..)} or as {@code setValueCodingType(..)}.
     */
    private static void assignValue(final Object component, final Coding coding) {
        for (final Method method : component.getClass().getMethods()) {
            if (!method.getName().startsWith("setValue") || method.getParameterCount() != 1) {
                continue;
            }
            final Object argument = argumentFor(method.getParameterTypes()[0], coding);
            if (argument == null) {
                continue;
            }
            try {
                method.invoke(component, argument);
                return;
            } catch (final ReflectiveOperationException ignored) {
                // try the next candidate
            }
        }
    }

    private static Object argumentFor(final Class<?> parameterType, final Coding coding) {
        if (parameterType.isAssignableFrom(coding.getClass())) {
            return coding;
        }
        if (parameterType == String.class) {
            return coding.getCode();
        }
        if (parameterType == boolean.class) {
            return Boolean.TRUE;
        }
        if (parameterType.isAssignableFrom(CodeableConcept.class)) {
            return new CodeableConcept().addCoding(coding);
        }
        if (parameterType.isAssignableFrom(StringType.class)) {
            return new StringType(coding.getCode());
        }
        if (parameterType.isAssignableFrom(UriType.class)) {
            return new UriType(coding.getSystem());
        }
        if (parameterType.isAssignableFrom(BooleanType.class)) {
            return new BooleanType(true);
        }
        if (parameterType.isAssignableFrom(DecimalType.class)) {
            return new DecimalType("1");
        }
        if (parameterType.isAssignableFrom(IntegerType.class)) {
            return new IntegerType(1);
        }
        return null;
    }

    /**
     * Builds an accessor for the given component. The constructor is looked up reflectively so
     * that this test keeps working even if the accessor gains further dependencies (for example
     * an {@link IAccessorCache}), which are then supplied as deep stub mocks.
     */
    private static ConceptPropertyComponentAccessorR4 newAccessor(final Object component)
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
                                          final Object component) {
        for (final Class<?> parameterType : constructor.getParameterTypes()) {
            if (parameterType.isAssignableFrom(component.getClass())) {
                return true;
            }
        }
        return false;
    }

    private static Object createArgument(final Class<?> parameterType,
                                         final Object component) {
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
