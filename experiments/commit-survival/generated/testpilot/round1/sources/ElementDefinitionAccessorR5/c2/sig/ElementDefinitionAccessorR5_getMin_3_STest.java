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
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<Integer> getMin()
public class ElementDefinitionAccessorR5_getMin_3_STest {

    @Test
    public void testGetMin() throws Exception {
        // given an element definition that defines a minimum cardinality
        org.hl7.fhir.r5.model.ElementDefinition elementDefinition = new org.hl7.fhir.r5.model.ElementDefinition();
        elementDefinition.setMin(3);

        ElementDefinitionAccessorR5 accessor = newElementDefinitionAccessor(elementDefinition);

        // then the minimum cardinality is exposed as an Optional holding that value
        assertNotNull("The accessor must be created", accessor);
        Optional<Integer> min = accessor.getMin();
        assertNotNull("getMin() must never return null", min);
        assertTrue("getMin() must be present if a minimum cardinality is defined", min.isPresent());
        assertThat(min, Matchers.<Optional<Integer>>equalTo(Optional.of(3)));
        assertEquals(Integer.valueOf(3), min.get());

        // and no minimum cardinality is reported as an empty Optional
        org.hl7.fhir.r5.model.ElementDefinition elementWithoutMin = new org.hl7.fhir.r5.model.ElementDefinition();
        Optional<Integer> minWithoutValue = newElementDefinitionAccessor(elementWithoutMin).getMin();
        assertNotNull("getMin() must never return null", minWithoutValue);
        assertThat(minWithoutValue, Matchers.<Optional<Integer>>equalTo(Optional.<Integer>empty()));
    }

    /**
     * Creates the accessor for the given FHIR R5 element definition. Any further
     * required collaborator (e.g. an {@link IAccessorCache}) is supplied as a mock.
     */
    private static ElementDefinitionAccessorR5 newElementDefinitionAccessor(
            org.hl7.fhir.r5.model.ElementDefinition elementDefinition) throws Exception {

        for (Constructor<?> constructor : ElementDefinitionAccessorR5.class.getDeclaredConstructors()) {
            Object[] arguments = resolveArguments(constructor.getParameterTypes(), elementDefinition);
            if (arguments == null) {
                continue;
            }
            constructor.setAccessible(true);
            Object instance = constructor.newInstance(arguments);
            if (instance instanceof ElementDefinitionAccessorR5) {
                return (ElementDefinitionAccessorR5) instance;
            }
        }

        for (Method method : ElementDefinitionAccessorR5.class.getDeclaredMethods()) {
            if (!Modifier.isStatic(method.getModifiers())
                    || !ElementDefinitionAccessorR5.class.equals(method.getReturnType())) {
                continue;
            }
            Object[] arguments = resolveArguments(method.getParameterTypes(), elementDefinition);
            if (arguments == null) {
                continue;
            }
            method.setAccessible(true);
            Object instance = method.invoke(null, arguments);
            if (instance instanceof ElementDefinitionAccessorR5) {
                return (ElementDefinitionAccessorR5) instance;
            }
        }

        throw new IllegalStateException("Unable to create an instance of "
                + ElementDefinitionAccessorR5.class.getName());
    }

    /**
     * Returns the arguments for the given parameter types, using the element definition
     * for the matching parameter and mocks for all remaining collaborators, or {@code null}
     * if the signature cannot be satisfied.
     */
    private static Object[] resolveArguments(Class<?>[] parameterTypes,
            org.hl7.fhir.r5.model.ElementDefinition elementDefinition) {
        Object[] arguments = new Object[parameterTypes.length];
        boolean usesElementDefinition = false;
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isPrimitive() || parameterType.isArray()) {
                return null;
            }
            if (parameterType.isAssignableFrom(elementDefinition.getClass())) {
                arguments[i] = elementDefinition;
                usesElementDefinition = true;
            } else {
                try {
                    arguments[i] = Mockito.mock(parameterType);
                } catch (Throwable throwable) {
                    return null;
                }
            }
        }
        return usesElementDefinition ? arguments : null;
    }
}
