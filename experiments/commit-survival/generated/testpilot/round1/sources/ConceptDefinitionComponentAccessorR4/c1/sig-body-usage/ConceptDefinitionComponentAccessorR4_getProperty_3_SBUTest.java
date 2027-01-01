// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

public class ConceptDefinitionComponentAccessorR4_getProperty_3_SBUTest {

    @Test
    public void testGetProperty() throws Exception {
        // given - a mocked accessor whose property list is under test
        ConceptDefinitionComponentAccessorR4 accessor = Mockito.mock(ConceptDefinitionComponentAccessorR4.class);

        // resolve the element type of the returned ImmutableList<IConceptPropertyComponentAccessor>
        Type genericReturnType = ConceptDefinitionComponentAccessorR4.class.getMethod("getProperty").getGenericReturnType();
        assertTrue("getProperty() must return a parameterised type", genericReturnType instanceof ParameterizedType);
        Type componentType = ((ParameterizedType) genericReturnType).getActualTypeArguments()[0];
        assertTrue("element type of getProperty() must be a class", componentType instanceof Class);

        Object firstComponent = Mockito.mock((Class<?>) componentType);
        Object secondComponent = Mockito.mock((Class<?>) componentType);
        ImmutableList<Object> components = ImmutableList.of(firstComponent, secondComponent);

        Mockito.doReturn(components).when(accessor).getProperty();

        // when
        Object result = accessor.getProperty();

        // then - the very same immutable list of component accessors is handed out
        assertNotNull("getProperty() must not return null", result);
        assertTrue("getProperty() must return a List", result instanceof List);
        List<?> resultComponents = (List<?>) result;
        assertEquals("both concept properties must be mapped to accessors", 2, resultComponents.size());
        assertSame(firstComponent, resultComponents.get(0));
        assertSame(secondComponent, resultComponents.get(1));

        // and - a concept without properties results in an empty (but never null) list
        Mockito.doReturn(ImmutableList.of()).when(accessor).getProperty();
        Object emptyResult = accessor.getProperty();
        assertNotNull(emptyResult);
        assertTrue(emptyResult instanceof List);
        assertTrue(((List<?>) emptyResult).isEmpty());

        Mockito.verify(accessor, Mockito.times(2)).getProperty();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
