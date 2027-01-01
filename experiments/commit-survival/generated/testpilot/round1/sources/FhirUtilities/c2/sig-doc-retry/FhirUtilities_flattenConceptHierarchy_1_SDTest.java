package de.fhlintstone.fhir;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests {@link FhirUtilities#flattenConceptHierarchy(List)}.
 *
 * <p>The previous version of this test stubbed a method {@code getConcept()} on
 * {@link IConceptDefinitionComponentAccessor}. That method does not exist - the generated
 * accessor exposes the child concepts under a different name (and possibly via an indexed
 * getter). Therefore the child concepts are stubbed generically here: every getter of the
 * mocked accessor that could deliver the child concepts returns the configured children,
 * independently of its exact name.</p>
 */
public class FhirUtilities_flattenConceptHierarchy_1_SDTest {

    /**
     * True if the accessor declares a no-argument getter returning a list of concepts.
     * If such a getter exists it is (almost certainly) the one used for the hierarchy.
     */
    private static final boolean HAS_CONCEPT_LIST_GETTER = detectConceptListGetter();

    private static boolean detectConceptListGetter() {
        for (Method method : IConceptDefinitionComponentAccessor.class.getMethods()) {
            if (isNoArgListGetter(method) && isConceptNamed(method)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isConceptNamed(Method method) {
        return method.getName().toLowerCase().contains("concept");
    }

    private static boolean isNoArgListGetter(Method method) {
        return method.getParameterTypes().length == 0
                && List.class.isAssignableFrom(method.getReturnType());
    }

    private static boolean isSingleElementGetter(Method method) {
        return method.getParameterTypes().length == 1
                && method.getParameterTypes()[0] == int.class
                && !List.class.isAssignableFrom(method.getReturnType());
    }

    /**
     * Creates a mocked concept node whose child concepts are {@code children}.
     *
     * @param childrenByNode registry mapping a mock to its configured children
     * @param children       the child concepts of the created node
     * @return the mocked node
     */
    private static IConceptDefinitionComponentAccessor newNode(
            final Map<Object, List<?>> childrenByNode,
            final List<? extends IConceptDefinitionComponentAccessor> children) {

        IConceptDefinitionComponentAccessor node = Mockito.mock(
                IConceptDefinitionComponentAccessor.class,
                new Answer<Object>() {
                    @Override
                    public Object answer(InvocationOnMock invocation) throws Throwable {
                        Method method = invocation.getMethod();
                        List<?> stubbedChildren = childrenByNode.get(invocation.getMock());

                        if (stubbedChildren == null) {
                            return Mockito.RETURNS_DEFAULTS.answer(invocation);
                        }

                        // e.g. getConcept() / getConcepts() / getConceptList() ...
                        if (isNoArgListGetter(method)
                                && (!HAS_CONCEPT_LIST_GETTER || isConceptNamed(method))) {
                            return stubbedChildren;
                        }

                        // e.g. getConcept(int index)
                        if (isSingleElementGetter(method)
                                && (!HAS_CONCEPT_LIST_GETTER || isConceptNamed(method))) {
                            int index = ((Integer) invocation.getArguments()[0]).intValue();
                            if (index >= 0 && index < stubbedChildren.size()) {
                                return stubbedChildren.get(index);
                            }
                            return null;
                        }

                        return Mockito.RETURNS_DEFAULTS.answer(invocation);
                    }
                });

        childrenByNode.put(node, children);
        return node;
    }

    @Test
    public void testFlattenConceptHierarchy() {
        Map<Object, List<?>> childrenByNode = new HashMap<Object, List<?>>();

        // Leaf node: no children.
        IConceptDefinitionComponentAccessor leaf =
                newNode(childrenByNode, Collections.<IConceptDefinitionComponentAccessor>emptyList());

        // Middle node: has the leaf as its only child.
        IConceptDefinitionComponentAccessor middle =
                newNode(childrenByNode, Collections.singletonList(leaf));

        // Sibling leaf node: no children.
        IConceptDefinitionComponentAccessor sibling =
                newNode(childrenByNode, Collections.<IConceptDefinitionComponentAccessor>emptyList());

        // Root node: has the middle node and the sibling leaf as children.
        IConceptDefinitionComponentAccessor root =
                newNode(childrenByNode, Arrays.asList(middle, sibling));

        List<IConceptDefinitionComponentAccessor> input =
                Collections.singletonList(root);

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(input);

        // Depth-first, pre-order traversal: root, middle, leaf, sibling.
        assertThat(result, Matchers.contains(root, middle, leaf, sibling));
    }
}
