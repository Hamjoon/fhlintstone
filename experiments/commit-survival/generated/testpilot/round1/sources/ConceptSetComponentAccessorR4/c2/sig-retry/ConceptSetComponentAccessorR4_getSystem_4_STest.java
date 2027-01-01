// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import org.hl7.fhir.r4.model.ConceptSet;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4
// public Optional<String> getSystem()
public class ConceptSetComponentAccessorR4_getSystem_4_STest {

    private static final String SYSTEM = "http://terminology.hl7.org/CodeSystem/v3-ActCode";

    @Test
    public void testGetSystem() throws Exception {
        // given a concept set component that carries a system
        ConceptSet.ConceptSetComponent component = new ConceptSet.ConceptSetComponent();
        component.setSystem(SYSTEM);

        ConceptSetComponentAccessorR4 accessor = newAccessor(component);

        // when / then the system is exposed as an present Optional
        assertNotNull("getSystem() must never return null", accessor.getSystem());
        assertThat(accessor.getSystem().isPresent(), is(true));
        assertEquals(SYSTEM, accessor.getSystem().get());

        // and a component without a system results in an empty Optional
        ConceptSet.ConceptSetComponent withoutSystem = new ConceptSet.ConceptSetComponent();
        ConceptSetComponentAccessorR4 emptyAccessor = newAccessor(withoutSystem);

        assertNotNull(emptyAccessor.getSystem());
        assertThat(emptyAccessor.getSystem().isPresent(), is(false));
        assertEquals(Optional.empty(), emptyAccessor.getSystem());
    }

    /**
     * Creates the accessor under test for the given FHIR component, no matter which
     * constructor signature the accessor declares (the wrapped component plus any
     * additional dependencies such as an {@code IAccessorCache}).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static ConceptSetComponentAccessorR4 newAccessor(ConceptSet.ConceptSetComponent component) throws Exception {
        Constructor<?>[] constructors = ConceptSetComponentAccessorR4.class.getDeclaredConstructors();

        // first pass: a constructor that accepts the wrapped component
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            int componentIndex = -1;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(component)) {
                    componentIndex = i;
                    break;
                }
            }
            if (componentIndex < 0) {
                continue;
            }
            Object[] arguments = new Object[parameterTypes.length];
            arguments[componentIndex] = component;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (i != componentIndex) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                }
            }
            constructor.setAccessible(true);
            return (ConceptSetComponentAccessorR4) constructor.newInstance(arguments);
        }

        // second pass: a no-args constructor
        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterTypes().length == 0) {
                constructor.setAccessible(true);
                return (ConceptSetComponentAccessorR4) constructor.newInstance();
            }
        }

        throw new IllegalStateException("Unable to instantiate ConceptSetComponentAccessorR4");
    }
}
