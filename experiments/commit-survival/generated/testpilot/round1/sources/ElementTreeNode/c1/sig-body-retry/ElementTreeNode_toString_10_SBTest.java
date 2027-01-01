// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class ElementTreeNode_toString_10_SBTest {

    private static final String LOCAL_NAME = "Patient.name";
    private static final String SLICE_NAME = "official";

    @Test
    public void testToString() throws Exception {
        // Arrange: a snapshot element (mocked accessor) plus a local name and a slice name
        IElementDefinitionAccessor snapshotElement = Mockito.mock(IElementDefinitionAccessor.class);

        ElementTreeNode node = createNode(snapshotElement, LOCAL_NAME, SLICE_NAME);
        assertNotNull("the created node must not be null", node);

        // Act
        String result = node.toString();

        // Assert
        assertNotNull("toString() must never return null", result);

        String expected = "ElementTreeNode [snapshotElement=" + readField(node, "snapshotElement")
                + ", localName=" + readField(node, "localName")
                + ", sliceName=" + readField(node, "sliceName")
                + "]";

        assertThat(result, startsWith("ElementTreeNode [snapshotElement="));
        assertThat(result, containsString(", localName=" + LOCAL_NAME + ", "));
        assertThat(result, endsWith("]"));
        assertEquals(expected, result);
    }

    /**
     * Builds an ElementTreeNode through its (only) declared constructor, filling every
     * parameter with a sensible value so that the node can be created independently of
     * the concrete types of the remaining parameters.
     */
    private static ElementTreeNode createNode(IElementDefinitionAccessor snapshotElement,
                                              String localName,
                                              String sliceName) throws Exception {
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : ElementTreeNode.class.getDeclaredConstructors()) {
            if (candidate.getParameterCount() == 8) {
                constructor = candidate;
                break;
            }
        }
        assertNotNull("ElementTreeNode must declare the eight argument constructor", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Type[] genericParameterTypes = constructor.getGenericParameterTypes();

        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = argument(parameterTypes[i], genericParameterTypes[i],
                    snapshotElement, localName, sliceName);
        }

        return (ElementTreeNode) constructor.newInstance(arguments);
    }

    private static Object argument(Class<?> rawType, Type genericType,
                                   IElementDefinitionAccessor snapshotElement,
                                   String localName, String sliceName) {
        if (Optional.class.equals(rawType)) {
            if (genericType instanceof ParameterizedType) {
                Type[] typeArguments = ((ParameterizedType) genericType).getActualTypeArguments();
                if (typeArguments.length == 1 && String.class.equals(typeArguments[0])) {
                    return Optional.of(sliceName);
                }
            }
            return Optional.empty();
        }
        if (IElementDefinitionAccessor.class.equals(rawType)) {
            return snapshotElement;
        }
        if (String.class.equals(rawType)) {
            return localName;
        }
        if (rawType.isEnum()) {
            Object[] constants = rawType.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (rawType.isInterface() || !Modifier.isFinal(rawType.getModifiers())) {
            try {
                return Mockito.mock(rawType);
            } catch (Throwable notMockable) {
                return null;
            }
        }
        return null;
    }

    private static String readField(Object target, String fieldName) throws Exception {
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                return String.valueOf(field.get(target));
            } catch (NoSuchFieldException alreadyCheckedSuperClass) {
                type = type.getSuperclass();
            }
        }
        throw new IllegalStateException("Field '" + fieldName + "' not found on " + target.getClass());
    }
}
