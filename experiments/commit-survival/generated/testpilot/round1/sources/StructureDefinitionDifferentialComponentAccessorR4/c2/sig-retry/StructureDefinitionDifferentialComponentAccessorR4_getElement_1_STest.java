package de.fhlintstone.accessors.model;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionDifferentialComponentAccessorR4_getElement_1_STest {

    @Test
    public void testGetElement() {
        // given: a differential component holding two element definitions
        StructureDefinition.Differential differential = new StructureDefinition.Differential();
        differential.getElement().add(new ElementDefinition().setId("name"));
        differential.getElement().add(new ElementDefinition().setId("gender"));

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class, new AccessorDeliveringAnswer());

        // when: the accessor is created and its elements are requested
        StructureDefinitionDifferentialComponentAccessorR4 accessor =
                new StructureDefinitionDifferentialComponentAccessorR4(differential, accessorCache);

        // then: every element of the differential is exposed as an accessor
        assertThat(accessor.getElement(), Matchers.notNullValue());
        assertThat(accessor.getElement(), Matchers.hasSize(2));
        assertEquals(2, accessor.getElement().size());
    }

    /**
     * Delivers a mock for whatever the cache is asked to provide, so that the accessor
     * never receives {@code null} (immutable collections reject null elements).
     */
    private static class AccessorDeliveringAnswer implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) {
            for (Object argument : invocation.getArguments()) {
                if (argument instanceof Class) {
                    Object mock = tryMock((Class<?>) argument);
                    if (mock != null) {
                        return mock;
                    }
                }
            }

            Class<?> returnType = invocation.getMethod().getReturnType();
            if (isMockable(returnType)) {
                Object mock = tryMock(returnType);
                if (mock != null) {
                    return mock;
                }
            }

            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }

        private boolean isMockable(Class<?> type) {
            return type != null
                    && !type.isPrimitive()
                    && type != Void.TYPE
                    && type != String.class
                    && type != Class.class
                    && !type.isEnum();
        }

        private Object tryMock(Class<?> type) {
            try {
                return Mockito.mock(type);
            } catch (RuntimeException exception) {
                return null;
            }
        }
    }
}
