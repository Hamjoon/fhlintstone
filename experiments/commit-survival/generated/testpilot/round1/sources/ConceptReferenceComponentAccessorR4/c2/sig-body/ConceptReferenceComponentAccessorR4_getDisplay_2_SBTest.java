package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import org.hl7.fhir.r4.model.Questionnaire;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4
// public Optional<String> getDisplay()
// @Override
//     public Optional<String> getDisplay() {
//         if (this.component.hasDisplay()) {
//             return Optional.of(this.component.getDisplay());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptReferenceComponentAccessorR4_getDisplay_2_SBTest {

    @Test
    public void testGetDisplay() {
        // --- Case 1: the wrapped component provides a display value ---
        Questionnaire.QuestionnaireItemComponent.ConceptReferenceComponent componentWithDisplay =
                Mockito.mock(Questionnaire.QuestionnaireItemComponent.ConceptReferenceComponent.class);
        Mockito.when(componentWithDisplay.hasDisplay()).thenReturn(true);
        Mockito.when(componentWithDisplay.getDisplay()).thenReturn("Some Display Value");

        ConceptReferenceComponentAccessorR4 accessorWithDisplay =
                new ConceptReferenceComponentAccessorR4(componentWithDisplay);

        Optional<String> resultWithDisplay = accessorWithDisplay.getDisplay();

        assertThat(resultWithDisplay, is(notNullValue()));
        assertThat(resultWithDisplay.isPresent(), is(true));
        assertThat(resultWithDisplay.get(), is(equalTo("Some Display Value")));

        Mockito.verify(componentWithDisplay).hasDisplay();
        Mockito.verify(componentWithDisplay).getDisplay();

        // --- Case 2: the wrapped component does not provide a display value ---
        Questionnaire.QuestionnaireItemComponent.ConceptReferenceComponent componentWithoutDisplay =
                Mockito.mock(Questionnaire.QuestionnaireItemComponent.ConceptReferenceComponent.class);
        Mockito.when(componentWithoutDisplay.hasDisplay()).thenReturn(false);

        ConceptReferenceComponentAccessorR4 accessorWithoutDisplay =
                new ConceptReferenceComponentAccessorR4(componentWithoutDisplay);

        Optional<String> resultWithoutDisplay = accessorWithoutDisplay.getDisplay();

        assertThat(resultWithoutDisplay, is(notNullValue()));
        assertThat(resultWithoutDisplay.isPresent(), is(false));
        assertThat(resultWithoutDisplay, is(Optional.empty()));

        Mockito.verify(componentWithoutDisplay).hasDisplay();
        Mockito.verify(componentWithoutDisplay, Mockito.never()).getDisplay();
    }
}
