// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Questionnaire;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetFilterComponentAccessorR4_getValue_3_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // Arrange: a ConceptSetFilterComponent that currently carries no value.
        final Questionnaire.ConceptSetFilterComponent filter =
                new Questionnaire.ConceptSetFilterComponent();

        // Build the accessor under test (works with a component only constructor as well as
        // with a constructor that additionally requires an IAccessorCache).
        Constructor<?> constructor = null;
        int bestScore = 0;
        for (Constructor<?> candidate :
                ConceptSetFilterComponentAccessorR4.class.getDeclaredConstructors()) {
            int score = 0;
            boolean usable = true;
            for (Class<?> parameterType : candidate.getParameterTypes()) {
                if (parameterType.isAssignableFrom(Questionnaire.ConceptSetFilterComponent.class)) {
                    score += 4;
                } else if (parameterType.isAssignableFrom(Questionnaire.class)) {
                    score += 2;
                } else if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    score += 1;
                } else {
                    usable = false;
                    break;
                }
            }
            if (usable && score > bestScore) {
                bestScore = score;
                constructor = candidate;
            }
        }
        assertNotNull("No suitable constructor found for ConceptSetFilterComponentAccessorR4",
                constructor);
        constructor.setAccessible(true);

        final Object[] arguments = new Object[constructor.getParameterCount()];
        for (int index = 0; index < arguments.length; index++) {
            final Class<?> parameterType = constructor.getParameterTypes()[index];
            if (parameterType.isAssignableFrom(Questionnaire.ConceptSetFilterComponent.class)) {
                arguments[index] = filter;
            } else if (parameterType.isAssignableFrom(Questionnaire.class)) {
                final Questionnaire questionnaire = new Questionnaire();
                questionnaire.addComponent(filter);
                arguments[index] = questionnaire;
            } else {
                arguments[index] = Mockito.mock(IAccessorCache.class);
            }
        }

        final ConceptSetFilterComponentAccessorR4 accessor =
                (ConceptSetFilterComponentAccessorR4) constructor.newInstance(arguments);

        // Act + Assert (1): no value present -> Optional.empty()
        assertFalse(filter.hasValue());
        final Optional<String> withoutValue = accessor.getValue();
        assertNotNull("getValue() must never return null", withoutValue);
        assertFalse("Expected an empty Optional when the filter has no value",
                withoutValue.isPresent());
        assertEquals(Optional.empty(), withoutValue);

        // Act + Assert (2): a value is set -> Optional holding exactly that value
        final String expectedValue = "http://terminology.hl7.org/CodeSystem/v3-ActCode";
        filter.setValue(expectedValue);
        assertTrue(filter.hasValue());
        assertEquals(expectedValue, filter.getValue());

        final Optional<String> withValue = accessor.getValue();
        assertNotNull("getValue() must never return null", withValue);
        assertTrue("Expected a present Optional when the filter has a value",
                withValue.isPresent());
        assertThat(withValue.get(), Matchers.equalTo(expectedValue));
        assertEquals(Optional.of(expectedValue), withValue);
    }
}
