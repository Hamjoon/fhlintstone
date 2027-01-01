// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5
// public Optional<String> getCode()
public class ElementTypeRefComponentAccessorR5_getCode_1_SBTest {

    private static final String CODE = "http://hl7.org/fhir/resource-types";

    @Test
    public void testGetCode() throws Exception {
        // --- case 1: the wrapped component carries a code -------------------
        ElementDefinition.TypeRefComponent typeRefComponent = new ElementDefinition.TypeRefComponent();
        typeRefComponent.setCode(CODE);

        ElementTypeRefComponentAccessorR5 accessor = newAccessor(typeRefComponent);

        Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null.", code);
        assertTrue("A component with a code must yield a present Optional.", code.isPresent());
        assertThat(code.get(), equalTo(CODE));

        // --- case 2: the wrapped component carries no code ------------------
        ElementDefinition.TypeRefComponent emptyComponent = new ElementDefinition.TypeRefComponent();

        ElementTypeRefComponentAccessorR5 emptyAccessor = newAccessor(emptyComponent);

        Optional<String> emptyCode = emptyAccessor.getCode();

        assertNotNull("getCode() must never return null.", emptyCode);
        assertFalse("A component without a code must yield an empty Optional.", emptyCode.isPresent());
    }

    /**
     * Builds the accessor around the given type ref component. The concrete constructor
     * signature (target component plus optional collaborator such as an {@link IAccessorCache})
     * is resolved reflectively so that the test stays independent of the remaining parameters.
     */
    private static ElementTypeRefComponentAccessorR5 newAccessor(ElementDefinition.TypeRefComponent typeRefComponent)
            throws Exception {
        for (Constructor<?> constructor : ElementTypeRefComponentAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();

            int componentIndex = -1;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isAssignableFrom(typeRefComponent.getClass())) {
                    componentIndex = i;
                    break;
                }
            }
            if (componentIndex < 0) {
                continue;
            }

            Object[] arguments = new Object[parameterTypes.length];
            arguments[componentIndex] = typeRefComponent;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (i != componentIndex) {
                    arguments[i] = dummyArgument(parameterTypes[i]);
                }
            }

            constructor.setAccessible(true);
            return (ElementTypeRefComponentAccessorR5) constructor.newInstance(arguments);
        }
        throw new IllegalStateException("No usable constructor found for ElementTypeRefComponentAccessorR5.");
    }

    private static Object dummyArgument(Class<?> parameterType) {
        if (parameterType.isInterface()) {
            return Mockito.mock(parameterType);
        }
        if (parameterType == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == int.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class) {
            return Long.valueOf(0L);
        }
        return null;
    }
}
