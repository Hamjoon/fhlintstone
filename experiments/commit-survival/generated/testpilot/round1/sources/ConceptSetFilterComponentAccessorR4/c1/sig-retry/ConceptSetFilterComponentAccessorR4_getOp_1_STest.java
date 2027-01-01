// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Method;
import java.util.Optional;

import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4
// public Optional<FilterOperator> getOp()
public class ConceptSetFilterComponentAccessorR4_getOp_1_STest {

    @Test
    public void testGetOp() throws Exception {
        // The wrapped FHIR component type is resolved reflectively, so this test does not
        // depend on the exact (nested) class name inside the FHIR model jar.
        Class<?> componentClass = wrappedComponentClass();
        Method getOpMethod = componentClass.getMethod("getOp");
        Class<?> operatorClass = getOpMethod.getReturnType();

        Object component = Mockito.mock(componentClass);
        ConceptSetFilterComponentAccessorR4 accessor =
                new ConceptSetFilterComponentAccessorR4(component);

        // 1) the wrapped component carries an operator -> Optional holds that operator
        Object operator = operatorClass.getEnumConstants()[0];
        Mockito.doReturn(operator).when(component).getOp();

        Optional<?> result = accessor.getOp();

        assertNotNull("getOp() must never return null", result);
        assertThat(result, Matchers.equalTo(Optional.of(operator)));
        assertThat(result.isPresent(), Matchers.is(true));
        assertThat(result.get(), Matchers.sameInstance(operator));

        // 2) the wrapped component has no operator -> empty Optional
        Mockito.doReturn(null).when(component).getOp();

        Optional<?> emptyResult = accessor.getOp();

        assertNotNull("getOp() must never return null", emptyResult);
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));
        assertThat(emptyResult.isPresent(), Matchers.is(false));

        // the accessor delegates to the wrapped component
        Mockito.verify(component, Mockito.atLeastOnce()).getOp();
    }

    private static Class<?> wrappedComponentClass() {
        for (Class<?> candidate : ConceptSetFilterComponentAccessorR4.class.getDeclaredClasses()) {
            if (candidate.getSimpleName().equals("FilterComponent")) {
                return candidate;
            }
        }
        for (Class<?> candidate : ConceptSetFilterComponentAccessorR4.class.getDeclaredClasses()) {
            if (candidate.isInterface() || !candidate.isMemberClass()) {
                continue;
            }
            try {
                candidate.getMethod("getOp");
                return candidate;
            } catch (NoSuchMethodException ignored) {
                // try the next nested type
            }
        }
        throw new IllegalStateException(
                "Could not determine the wrapped component type of ConceptSetFilterComponentAccessorR4");
    }
}
