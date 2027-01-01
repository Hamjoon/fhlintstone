// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4
// public Optional<Boolean> isRequired()
public class ElementDefinitionBindingComponentAccessorR4_isRequired_1_STest {

    /**
     * A cache stub that never returns {@code null}: every Optional-returning method
     * yields an empty Optional, primitive/boxed primitives yield their default value.
     */
    private static IAccessorCache createSafeCacheStub() {
        return Mockito.mock(IAccessorCache.class, (InvocationOnMock invocation) -> {
            Class<?> returnType = invocation.getMethod().getReturnType();

            if (Optional.class.isAssignableFrom(returnType)) {
                return Optional.empty();
            }
            if (returnType == boolean.class || returnType == Boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == int.class || returnType == Integer.class) {
                return 0;
            }
            if (returnType == long.class || returnType == Long.class) {
                return 0L;
            }
            if (returnType == String.class) {
                return null;
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
    }

    @Test
    public void testIsRequired() {
        // given: an (empty) binding component of an ElementDefinition together with a stubbed accessor cache
        // NOTE: in the R4 model the binding component type is ElementDefinition.Binding
        ElementDefinition.Binding bindingComponent = new ElementDefinition.Binding();
        IAccessorCache cache = createSafeCacheStub();

        // when: the accessor is created and the queried property is read
        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(bindingComponent, cache);

        Optional<Boolean> isRequired = accessor.isRequired();

        // then: the accessor always delivers an Optional result (never null) ...
        assertNotNull("isRequired() must return an Optional, even if no information is available", isRequired);
        assertThat(isRequired, Matchers.instanceOf(Optional.class));

        // ... and repeated evaluations stay consistent (the cached value is not corrupted)
        Optional<Boolean> isRequiredAgain = accessor.isRequired();
        assertEquals("isRequired() must return a stable result", isRequired, isRequiredAgain);

        // any delivered value has to be a plain Boolean statement
        if (isRequired.isPresent()) {
            assertTrue(isRequired.get() instanceof Boolean);
        }
    }
}
