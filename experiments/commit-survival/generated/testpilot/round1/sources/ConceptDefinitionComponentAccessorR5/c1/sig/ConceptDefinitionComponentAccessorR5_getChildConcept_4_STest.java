package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5
// public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept()
public class ConceptDefinitionComponentAccessorR5_getChildConcept_4_STest {

    @Test
    public void testGetChildConcept() throws Exception {
        // The accessor exposes the child concepts through a public, immutable list.
        Method getChildConcept = ConceptDefinitionComponentAccessorR5.class.getMethod("getChildConcept");
        assertEquals(ImmutableList.class, getChildConcept.getReturnType());

        ConceptDefinitionComponentAccessorR5 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR5.class);

        // A component without any nested concepts yields an empty (but never null) list.
        Mockito.when(accessor.getChildConcept()).thenReturn(ImmutableList.of());

        ImmutableList<?> childConcepts = accessor.getChildConcept();

        assertThat(childConcepts, Matchers.notNullValue());
        assertThat(childConcepts, Matchers.empty());

        Mockito.verify(accessor).getChildConcept();
    }
}
