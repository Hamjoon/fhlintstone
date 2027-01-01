// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public ImmutableList<IElementTreeNode> getChildren()
public class ElementTreeNode_getChildren_3_SBTest {

    @Test
    public void testGetChildren() throws Exception {
        final IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);

        final ElementTreeNode node = newElementTreeNode(accessor);
        assertNotNull("An ElementTreeNode instance could not be created", node);

        final List<?> children = node.getChildren();

        // getChildren() must always deliver a list (never null)
        assertThat("getChildren() must never return null", children, Matchers.notNullValue());

        // the children are served from the node list cache, so the same list is delivered on every call
        assertSame("getChildren() must return the cached list of children", children, node.getChildren());

        // the returned list is an ImmutableList and therefore must not be modifiable
        try {
            @SuppressWarnings("unchecked")
            final List<Object> modifiableChildren = (List<Object>) children;
            modifiableChildren.add(new Object());
            fail("The list returned by getChildren() must be unmodifiable");
        } catch (final UnsupportedOperationException expected) {
            // expected - the list of children is immutable
        }
    }

    /**
     * Creates an ElementTreeNode by using the constructor which needs the least amount of
     * arguments, filling every parameter with a harmless dummy value (mocks for interfaces).
     */
    private static ElementTreeNode newElementTreeNode(final IElementDefinitionAccessor accessor) throws Exception {
        final List<Constructor<?>> constructors =
                new ArrayList<Constructor<?>>(Arrays.asList(ElementTreeNode.class.getDeclaredConstructors()));

        // simple insertion sort - the constructor with the fewest parameters is tried first
        for (int i = 1; i < constructors.size(); i++) {
            for (int j = i; j > 0
                    && constructors.get(j).getParameterTypes().length
                            < constructors.get(j - 1).getParameterTypes().length; j--) {
                final Constructor<?> upper = constructors.get(j - 1);
                constructors.set(j - 1, constructors.get(j));
                constructors.set(j, upper);
            }
        }

        Exception lastFailure = null;
        for (final Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            try {
                return (ElementTreeNode) constructor.newInstance(
                        createArguments(constructor.getParameterTypes(), accessor));
            } catch (final Exception exception) {
                lastFailure = exception;
            }
        }

        throw new IllegalStateException("Unable to create an instance of "
                + ElementTreeNode.class.getName(), lastFailure);
    }

    private static Object[] createArguments(final Class<?>[] parameterTypes,
                                            final IElementDefinitionAccessor accessor) {
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i], accessor);
        }
        return arguments;
    }

    private static Object createArgument(final Class<?> parameterType,
                                         final IElementDefinitionAccessor accessor) {
        if (IElementDefinitionAccessor.class.isAssignableFrom(parameterType)) {
            return accessor;
        }
        if (parameterType == boolean.class || parameterType == Boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == byte.class || parameterType == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (parameterType == short.class || parameterType == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (parameterType == char.class || parameterType == Character.class) {
            return Character.valueOf('\0');
        }
        if (parameterType == double.class || parameterType == Double.class) {
            return Double.valueOf(0d);
        }
        if (parameterType == float.class || parameterType == Float.class) {
            return Float.valueOf(0f);
        }
        if (parameterType == long.class || parameterType == Long.class) {
            return Long.valueOf(0L);
        }
        if (parameterType == int.class || parameterType == Integer.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == String.class) {
            return "";
        }
        if (parameterType.isEnum()) {
            final Object[] constants = parameterType.getEnumConstants();
            return constants != null && constants.length > 0 ? constants[0] : null;
        }
        if (parameterType.isInterface()) {
            return Mockito.mock(parameterType);
        }
        if (Collection.class.isAssignableFrom(parameterType)) {
            return new ArrayList<Object>();
        }
        return null;
    }
}
