// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;

import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementTree_toString_4_SBUTest {

    private static final String EXPECTED_PREFIX = "ElementTree [structureDefinitionAccessor=";
    private static final String EXPECTED_ROOT_NODE_PART = ", rootNode=";
    private static final String EXPECTED_SUFFIX = "]";

    @Test
    public void testToString() {
        final IStructureDefinitionAccessor structureDefinitionAccessor =
                Mockito.mock(IStructureDefinitionAccessor.class);

        final ElementTree elementTree = createElementTree(structureDefinitionAccessor);

        final String stringRepresentation = elementTree.toString();

        // the string representation must not be null ...
        assertThat(stringRepresentation, Matchers.notNullValue());
        // ... must start with the class name and the structure definition accessor ...
        assertThat(stringRepresentation, Matchers.startsWith(EXPECTED_PREFIX));
        // ... must contain the root node part ...
        assertThat(stringRepresentation, Matchers.containsString(EXPECTED_ROOT_NODE_PART));
        // ... the root node part must follow the structure definition accessor part ...
        assertThat(stringRepresentation.lastIndexOf(EXPECTED_ROOT_NODE_PART),
                Matchers.greaterThan(EXPECTED_PREFIX.length()));
        // ... and must be closed properly.
        assertThat(stringRepresentation, Matchers.endsWith(EXPECTED_SUFFIX));
    }

    /**
     * Creates an {@link ElementTree} instance by using the most suitable available constructor.
     *
     * @param structureDefinitionAccessor the accessor which is used whenever the constructor expects one
     * @return a never {@code null} {@link ElementTree} instance
     */
    private static ElementTree createElementTree(final IStructureDefinitionAccessor structureDefinitionAccessor) {
        final StringBuilder failures = new StringBuilder();

        for (final Constructor<?> constructor : ElementTree.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                return (ElementTree) constructor.newInstance(
                        argumentsFor(constructor.getParameterTypes(), structureDefinitionAccessor));
            } catch (final ReflectiveOperationException | RuntimeException exception) {
                failures.append(constructor).append(" -> ").append(exception).append(System.lineSeparator());
            }
        }

        throw new AssertionError("Could not create an ElementTree instance."
                + System.lineSeparator() + failures);
    }

    private static Object[] argumentsFor(final Class<?>[] parameterTypes,
                                        final IStructureDefinitionAccessor structureDefinitionAccessor) {
        final Object[] arguments = new Object[parameterTypes.length];

        for (int index = 0; index < parameterTypes.length; index++) {
            final Class<?> parameterType = parameterTypes[index];

            if (parameterType.isInstance(structureDefinitionAccessor)) {
                arguments[index] = structureDefinitionAccessor;
            } else if (parameterType == String.class) {
                arguments[index] = "Patient";
            } else if (parameterType == boolean.class || parameterType == Boolean.class) {
                arguments[index] = Boolean.FALSE;
            } else if (parameterType == char.class || parameterType == Character.class) {
                arguments[index] = Character.valueOf(' ');
            } else if (parameterType == byte.class || parameterType == Byte.class) {
                arguments[index] = Byte.valueOf((byte) 0);
            } else if (parameterType == short.class || parameterType == Short.class) {
                arguments[index] = Short.valueOf((short) 0);
            } else if (parameterType == int.class || parameterType == Integer.class) {
                arguments[index] = Integer.valueOf(0);
            } else if (parameterType == long.class || parameterType == Long.class) {
                arguments[index] = Long.valueOf(0L);
            } else if (parameterType == float.class || parameterType == Float.class) {
                arguments[index] = Float.valueOf(0.0f);
            } else if (parameterType == double.class || parameterType == Double.class) {
                arguments[index] = Double.valueOf(0.0d);
            } else if (parameterType.isArray()) {
                arguments[index] = Array.newInstance(parameterType.getComponentType(), 0);
            } else if (parameterType.isInterface()) {
                arguments[index] = Mockito.mock(parameterType);
            } else {
                arguments[index] = null;
            }
        }

        return arguments;
    }
}
