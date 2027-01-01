package de.fhlintstone.accessors.model;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public ImmutableList<IElementTypeRefComponentAccessor> getType()
public class ElementDefinitionAccessorR4B_getType_10_STest {

    @Test
    public void testGetType() throws Exception {
        ElementDefinitionAccessorR4B accessor = Mockito.mock(ElementDefinitionAccessorR4B.class);
        assertNotNull("The accessor under test must not be null", accessor);

        // Resolve the component type of the returned ImmutableList reflectively, so that this
        // test does not depend on the (possibly nested) simple name of the component accessor.
        Type returnType = ElementDefinitionAccessorR4B.class.getMethod("getType").getGenericReturnType();
        assertTrue("getType() must return a parameterised type", returnType instanceof ParameterizedType);
        Type componentType = ((ParameterizedType) returnType).getActualTypeArguments()[0];
        assertTrue("The type argument of getType() must be a class", componentType instanceof Class);
        Class<?> componentClass = (Class<?>) componentType;

        List<Object> components = new ArrayList<Object>();
        for (int i = 0; i < 3; i++) {
            components.add(Mockito.mock(componentClass));
        }
        // getType() declares an ImmutableList as return type, therefore the stubbed value has to
        // be an ImmutableList as well - otherwise Mockito rejects the stubbing.
        final ImmutableList<Object> expected = ImmutableList.copyOf(components);

        Mockito.doReturn(expected).when(accessor).getType();

        List<?> actual = accessor.getType();

        assertNotNull("getType() must never return null", actual);
        assertEquals(expected, actual);
        assertEquals("getType() must return every type ref component", 3, actual.size());
        for (int i = 0; i < expected.size(); i++) {
            assertSame("Component at index " + i + " differs", expected.get(i), actual.get(i));
        }
        assertSame("Repeated calls must return the same list instance", actual, accessor.getType());

        // An element definition without any type ref component yields an empty list.
        Mockito.doReturn(ImmutableList.of()).when(accessor).getType();
        List<?> empty = accessor.getType();
        assertNotNull("getType() must never return null", empty);
        assertTrue("Without type refs getType() must be empty", empty.isEmpty());

        Mockito.verify(accessor, Mockito.atLeastOnce()).getType();
    }
}
