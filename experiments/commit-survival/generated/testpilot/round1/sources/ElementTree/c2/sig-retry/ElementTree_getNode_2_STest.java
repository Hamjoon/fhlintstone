// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.fhir.elements.ElementTree
// public Optional<IElementTreeNode> getNode(String id)
public class ElementTree_getNode_2_STest {

    private static final String ROOT_ID = "Patient";
    private static final String CHILD_ID = "Patient.name";
    private static final String UNKNOWN_ID = "Patient.name.given";

    @Test
    public void testGetNode() {
        // given a structure definition that provides a small element hierarchy
        final Map<String, IElementDefinitionAccessor> elements =
                new LinkedHashMap<String, IElementDefinitionAccessor>();
        elements.put(ROOT_ID, elementAccessor(ROOT_ID));
        elements.put(CHILD_ID, elementAccessor(CHILD_ID));

        IStructureDefinitionAccessor structureDefinition = Mockito.mock(
                IStructureDefinitionAccessor.class, new AccessorAnswer(elements, ROOT_ID, 0));

        ElementTree elementTree = new ElementTree(structureDefinition);

        // when / then: known ids are resolved to their tree nodes
        Optional<?> rootNode = elementTree.getNode(ROOT_ID);
        assertNotNull("getNode must never return null", rootNode);
        assertTrue("the root node should be part of the tree", rootNode.isPresent());
        assertThat(rootNode.get(), notNullValue());

        Optional<?> childNode = elementTree.getNode(CHILD_ID);
        assertNotNull("getNode must never return null", childNode);
        assertTrue("the child node should be part of the tree", childNode.isPresent());
        assertThat(childNode.get(), notNullValue());

        // when / then: unknown ids are not part of the tree
        assertFalse("an unknown id must not be resolved",
                elementTree.getNode(UNKNOWN_ID).isPresent());
        assertFalse("an empty id must not be resolved",
                elementTree.getNode("").isPresent());
    }

    /**
     * Creates a single element definition accessor which reports the given id for
     * every identifier like accessor (getId(), getUrl(), getName(), ...).
     */
    private static IElementDefinitionAccessor elementAccessor(String id) {
        return Mockito.mock(IElementDefinitionAccessor.class,
                new AccessorAnswer(Collections.<String, IElementDefinitionAccessor>emptyMap(), id, 0));
    }

    /**
     * Generic answer for the fhir accessor interfaces: it hands out the configured
     * element hierarchy for every collection returning method, the configured
     * identifier for every String / Optional&lt;String&gt; returning method and a
     * nested accessor mock for every nested fhir interface.
     */
    private static final class AccessorAnswer implements Answer<Object> {

        private static final int MAX_INVOCATIONS = 10000;
        private static final int MAX_NESTING = 3;

        private final Map<String, IElementDefinitionAccessor> elements;
        private final String id;
        private final int depth;
        private int invocations;

        private AccessorAnswer(Map<String, IElementDefinitionAccessor> elements, String id, int depth) {
            this.elements = elements;
            this.id = id;
            this.depth = depth;
        }

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            if (++invocations > MAX_INVOCATIONS) {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }

            Class<?> returnType = invocation.getMethod().getReturnType();

            if (Optional.class.equals(returnType)) {
                Class<?> valueType = firstTypeArgument(invocation.getMethod().getGenericReturnType());
                if (valueType != null && IElementDefinitionAccessor.class.isAssignableFrom(valueType)) {
                    return Optional.ofNullable(singleElement(invocation));
                }
                if (valueType == null
                        || String.class.equals(valueType)
                        || CharSequence.class.isAssignableFrom(valueType)) {
                    return Optional.of(id);
                }
                return Optional.empty();
            }

            if (String.class.equals(returnType) || CharSequence.class.isAssignableFrom(returnType)) {
                return id;
            }

            if (IElementDefinitionAccessor.class.isAssignableFrom(returnType)) {
                return singleElement(invocation);
            }

            if (Iterable.class.isAssignableFrom(returnType)) {
                Collection<IElementDefinitionAccessor> values = elements.values();
                if (Set.class.isAssignableFrom(returnType)) {
                    return new LinkedHashSet<IElementDefinitionAccessor>(values);
                }
                return new ArrayList<IElementDefinitionAccessor>(values);
            }

            if (depth < MAX_NESTING
                    && returnType.isInterface()
                    && returnType.getName().startsWith("de.fhlintstone")) {
                return Mockito.mock(returnType, new AccessorAnswer(elements, id, depth + 1));
            }

            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }

        private IElementDefinitionAccessor singleElement(InvocationOnMock invocation) {
            for (Object argument : invocation.getArguments()) {
                if (argument instanceof String) {
                    return elements.get(argument);
                }
            }
            return elements.isEmpty() ? null : elements.values().iterator().next();
        }

        private static Class<?> firstTypeArgument(Type type) {
            if (type instanceof ParameterizedType) {
                Type[] arguments = ((ParameterizedType) type).getActualTypeArguments();
                if (arguments.length > 0 && arguments[0] instanceof Class) {
                    return (Class<?>) arguments[0];
                }
            }
            return null;
        }
    }
}
