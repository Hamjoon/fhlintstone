// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ConceptReferenceComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

public class ConceptReferenceComponentAccessorR5_getCode_1_SBTest {

    @Test
    public void testGetCode() throws Exception {
        // given: a component that carries a code
        ConceptReferenceComponent componentWithCode = Mockito.mock(ConceptReferenceComponent.class);
        Mockito.when(componentWithCode.hasCode()).thenReturn(true);
        Mockito.when(componentWithCode.getCode()).thenReturn("urn:oid:1.2.3.4.5");

        ConceptReferenceComponentAccessorR5 accessor = newAccessor(componentWithCode);

        // when / then: the code of the wrapped component is returned
        Optional<String> code = accessor.getCode();
        assertTrue("getCode() must return a value if the component has a code", code.isPresent());
        assertThat(code.get(), Matchers.equalTo("urn:oid:1.2.3.4.5"));

        // given: a component that does not carry a code
        ConceptReferenceComponent componentWithoutCode = Mockito.mock(ConceptReferenceComponent.class);
        Mockito.when(componentWithoutCode.hasCode()).thenReturn(false);

        // when / then: an empty optional is returned and the code is never read
        Optional<String> noCode = newAccessor(componentWithoutCode).getCode();
        assertFalse("getCode() must be empty if the component has no code", noCode.isPresent());
        assertThat(noCode, Matchers.equalTo(Optional.<String>empty()));
        Mockito.verify(componentWithoutCode, Mockito.never()).getCode();
    }

    /**
     * Builds the accessor under test, independent of whether its constructor
     * additionally requires an {@link IAccessorCache}.
     */
    private static ConceptReferenceComponentAccessorR5 newAccessor(final ConceptReferenceComponent component) throws Exception {
        for (final Constructor<?> constructor : ConceptReferenceComponentAccessorR5.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();

            int componentParameter = -1;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(component)) {
                    componentParameter = i;
                    break;
                }
            }
            if (componentParameter < 0) {
                continue;
            }

            final Object[] arguments = new Object[parameterTypes.length];
            arguments[componentParameter] = component;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (i != componentParameter && IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                }
            }

            constructor.setAccessible(true);
            return (ConceptReferenceComponentAccessorR5) constructor.newInstance(arguments);
        }
        throw new IllegalStateException("No constructor accepting a ConceptReferenceComponent was found.");
    }
}
