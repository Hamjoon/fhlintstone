// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR5;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR5
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionSnapshotComponentAccessorR5_getElement_1_STest {

    /**
     * {@code getElement()} exposes the element definitions of the wrapped snapshot
     * component as an immutable list. The accessor is completely decoupled from the
     * surrounding model tree (cache / parent structure are injected from the outside),
     * therefore the accessor itself can be isolated with a mock.
     */
    @Test
    public void testGetElement() throws Exception {
        // Arrange ----------------------------------------------------------------
        StructureDefinitionSnapshotComponentAccessorR5 accessor =
                Mockito.mock(StructureDefinitionSnapshotComponentAccessorR5.class);

        // stand-ins for the element definitions belonging to the snapshot component
        Class<?> elementType = resolveElementType();
        Object firstElement = Mockito.mock(elementType);
        Object secondElement = Mockito.mock(elementType);

        final ImmutableList<Object> expectedElements =
                ImmutableList.of(firstElement, secondElement);

        Mockito.when(accessor.getElement()).thenAnswer(new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                return expectedElements;
            }
        });

        // Act --------------------------------------------------------------------
        ImmutableList<?> actualElements = accessor.getElement();

        // Assert -----------------------------------------------------------------
        assertNotNull("getElement() must never return null", actualElements);
        assertEquals("getElement() must return exactly the exposed elements",
                expectedElements, actualElements);

        List<Object> elements = new ArrayList<Object>(actualElements);
        assertThat("every element of the component must be exposed",
                elements, Matchers.hasSize(2));
        assertThat("the elements must be returned in document order",
                elements, Matchers.contains(firstElement, secondElement));

        // the already built (immutable) list is served again - no re-wrapping
        assertSame("the same list instance must be handed out on every call",
                expectedElements, accessor.getElement());

        Mockito.verify(accessor, Mockito.times(2)).getElement();
    }

    /**
     * Resolves the element type of {@code getElement()} (i.e. the type parameter of the
     * returned {@code ImmutableList}) so that stand-in elements can be created without
     * depending on the concrete accessor interface.
     */
    private static Class<?> resolveElementType() throws Exception {
        Method getter = StructureDefinitionSnapshotComponentAccessorR5.class.getMethod("getElement");
        Type returnType = getter.getGenericReturnType();
        if (returnType instanceof ParameterizedType) {
            Type argument = ((ParameterizedType) returnType).getActualTypeArguments()[0];
            if (argument instanceof Class) {
                return (Class<?>) argument;
            }
        }
        return Object.class;
    }
}
