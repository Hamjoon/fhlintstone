// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;

import org.hl7.fhir.r5.model.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.ConceptPropertyComponent;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR5_getProperty_3_SBUTest {

    @Test
    public void testGetProperty() throws Exception {
        // given: a concept definition component without any property components
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();

        // the accessor cache hands out accessors for the nested property components
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IConceptPropertyComponentAccessor mappedPropertyAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.doReturn(mappedPropertyAccessor).when(cache).getAccessor(Mockito.any(), Mockito.any());

        ConceptDefinitionComponentAccessorR5 accessor = newAccessor(concept, cache);

        // when/then: no property components -> an empty (but never null) list
        assertNotNull(accessor.getProperty());
        assertThat(accessor.getProperty(), Matchers.empty());

        // when: one property component is added to the underlying concept
        concept.addProperty(new ConceptPropertyComponent());

        // then: exactly one accessor is returned for that component
        assertThat(accessor.getProperty(), Matchers.hasSize(1));
        assertThat(accessor.getProperty().get(0), Matchers.notNullValue());

        // when: a second property component is added afterwards
        concept.addProperty(new ConceptPropertyComponent());

        // then: every property component of the concept is represented by an accessor
        assertThat(accessor.getProperty(), Matchers.hasSize(2));
        assertThat(accessor.getProperty(), Matchers.everyItem(Matchers.notNullValue()));
    }

    /**
     * Builds the accessor under test from the given concept definition component and the
     * (mocked) accessor cache. The constructor of the accessor is resolved dynamically so that
     * the test does not depend on the order of the constructor parameters.
     */
    private static ConceptDefinitionComponentAccessorR5 newAccessor(final ConceptDefinitionComponent concept,
                                                                    final IAccessorCache cache) throws Exception {
        Constructor<?> candidate = null;
        Object[] arguments = null;
        int suppliedArguments = -1;

        for (Constructor<?> constructor : ConceptDefinitionComponentAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] constructorArguments = new Object[parameterTypes.length];
            int count = 0;
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isAssignableFrom(ConceptDefinitionComponent.class)) {
                    constructorArguments[i] = concept;
                    count++;
                } else if (parameterTypes[i].isAssignableFrom(IAccessorCache.class)) {
                    constructorArguments[i] = cache;
                    count++;
                } else {
                    usable = false;
                    break;
                }
            }

            if (usable && count > suppliedArguments) {
                suppliedArguments = count;
                candidate = constructor;
                arguments = constructorArguments;
            }
        }

        if (candidate == null) {
            throw new IllegalStateException(
                    "ConceptDefinitionComponentAccessorR5 does not provide a constructor that accepts the concept definition component and/or the accessor cache.");
        }

        candidate.setAccessible(true);
        return (ConceptDefinitionComponentAccessorR5) candidate.newInstance(arguments);
    }
}
