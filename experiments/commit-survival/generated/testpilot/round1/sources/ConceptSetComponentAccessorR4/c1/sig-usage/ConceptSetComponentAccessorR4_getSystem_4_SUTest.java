// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import org.hl7.fhir.r4.model.ConceptSet;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetComponentAccessorR4_getSystem_4_SUTest {

    @Test
    public void testGetSystem() {
        final String expectedSystem = "http://terminology.hl7.org/CodeSystem/concept-reference-status";

        // arrange: a R4 ConceptSet component carrying a system
        ConceptSet.ConceptSetComponent component = new ConceptSet.ConceptSetComponent();
        component.setSystem(expectedSystem);

        // act
        ConceptSetComponentAccessorR4 accessor = createAccessor(component);
        Optional<String> actualSystem = accessor.getSystem();

        // assert
        assertNotNull("The accessor must be created", accessor);
        assertNotNull("getSystem() must never return null", actualSystem);
        assertTrue("getSystem() must report a value when the component has a system", actualSystem.isPresent());
        assertThat(actualSystem, Matchers.equalTo(Optional.of(expectedSystem)));
        assertThat(actualSystem.get(), Matchers.is(expectedSystem));
    }

    /**
     * Creates the accessor under test for the given (nested) FHIR component, independent of the
     * exact constructor signature (the wrapped element alone or together with an accessor cache).
     */
    private static ConceptSetComponentAccessorR4 createAccessor(final ConceptSet.ConceptSetComponent component) {
        List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(ConceptSetComponentAccessorR4.class.getDeclaredConstructors()));
        constructors.sort((first, second) -> Integer.compare(first.getParameterCount(), second.getParameterCount()));

        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isPrimitive()) {
                    usable = false;
                    break;
                } else if (parameterTypes[i].isInstance(component)) {
                    arguments[i] = component;
                } else if (parameterTypes[i].isInterface()) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } else {
                    arguments[i] = null;
                }
            }

            if (!usable) {
                continue;
            }

            try {
                constructor.setAccessible(true);
                return (ConceptSetComponentAccessorR4) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException e) {
                // try the next candidate constructor
            }
        }

        throw new AssertionError("Unable to instantiate " + ConceptSetComponentAccessorR4.class.getName());
    }
}
