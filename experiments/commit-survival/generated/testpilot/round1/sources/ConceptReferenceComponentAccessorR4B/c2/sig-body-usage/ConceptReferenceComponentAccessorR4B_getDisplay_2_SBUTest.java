// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r4b.model.CodeableConcept;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR4B_getDisplay_2_SBUTest {

    @Test
    public void testGetDisplay() throws Exception {
        // given: a concept reference component that carries a display
        final CodeableConcept.ConceptReferenceComponent componentWithDisplay = new CodeableConcept.ConceptReferenceComponent();
        componentWithDisplay.setDisplay("Some referenced concept");

        final ConceptReferenceComponentAccessorR4B accessorWithDisplay = createAccessor(componentWithDisplay);

        // when
        final Optional<String> display = accessorWithDisplay.getDisplay();

        // then: the display of the wrapped component is returned
        assertThat(display, Matchers.equalTo(Optional.of("Some referenced concept")));

        // given: a concept reference component without any display
        final CodeableConcept.ConceptReferenceComponent componentWithoutDisplay = new CodeableConcept.ConceptReferenceComponent();

        final ConceptReferenceComponentAccessorR4B accessorWithoutDisplay = createAccessor(componentWithoutDisplay);

        // when
        final Optional<String> emptyDisplay = accessorWithoutDisplay.getDisplay();

        // then: no display is available
        final Optional<String> expectedEmpty = Optional.empty();
        assertThat(emptyDisplay, Matchers.equalTo(expectedEmpty));
    }

    /**
     * Creates the accessor for the given component, filling every further constructor
     * parameter (e.g. an {@link IAccessorCache}) with a mock.
     */
    private static ConceptReferenceComponentAccessorR4B createAccessor(final CodeableConcept.ConceptReferenceComponent component) throws Exception {
        RuntimeException lastFailure = null;

        for (final Constructor<?> constructor : ConceptReferenceComponentAccessorR4B.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);

            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(component)) {
                    arguments[i] = component;
                } else {
                    try {
                        arguments[i] = Mockito.mock(parameterTypes[i]);
                    } catch (final RuntimeException exception) {
                        usable = false;
                        break;
                    }
                }
            }

            if (!usable) {
                continue;
            }

            try {
                return (ConceptReferenceComponentAccessorR4B) constructor.newInstance(arguments);
            } catch (final Exception exception) {
                lastFailure = new RuntimeException("Unable to create ConceptReferenceComponentAccessorR4B", exception);
            }
        }

        throw lastFailure != null ? lastFailure : new IllegalStateException("No suitable constructor found for ConceptReferenceComponentAccessorR4B");
    }
}
