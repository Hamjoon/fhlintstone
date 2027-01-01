// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.FhirUtilities;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

// de.fhlintstone.fhir.FhirUtilities
// public static ImmutableList<IConceptDefinitionComponentAccessor> flattenConceptHierarchy(
//             List<IConceptDefinitionComponentAccessor> concepts)
public class FhirUtilities_flattenConceptHierarchy_1_STest {

    /**
     * Creates a mock concept that behaves like a leaf concept: every accessor method
     * returning a collection (or an optional/iterator) yields an empty container instead
     * of {@code null}, so that flattening a hierarchy of such concepts cannot run into a
     * NullPointerException. Identity semantics for equals()/hashCode() are preserved.
     */
    private static IConceptDefinitionComponentAccessor leafConcept() {
        final IConceptDefinitionComponentAccessor[] self =
                new IConceptDefinitionComponentAccessor[1];

        Answer<Object> answer = new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Method method = invocation.getMethod();

                if (method.getDeclaringClass() == Object.class) {
                    String name = method.getName();
                    if ("equals".equals(name)) {
                        Object[] args = invocation.getArguments();
                        return self[0] == (args != null && args.length > 0 ? args[0] : null);
                    }
                    if ("hashCode".equals(name)) {
                        return System.identityHashCode(self[0]);
                    }
                    return "IConceptDefinitionComponentAccessor mock";
                }

                Class<?> returnType = method.getReturnType();
                if (Collection.class.isAssignableFrom(returnType)) {
                    return Collections.emptyList();
                }
                if (Iterable.class.isAssignableFrom(returnType)) {
                    return Collections.emptyList();
                }
                if (Iterator.class.isAssignableFrom(returnType)) {
                    return Collections.<IConceptDefinitionComponentAccessor>emptyList().iterator();
                }
                if (Optional.class.isAssignableFrom(returnType)) {
                    return Optional.empty();
                }
                return defaultValueOf(returnType);
            }
        };

        IConceptDefinitionComponentAccessor concept =
                Mockito.mock(IConceptDefinitionComponentAccessor.class, answer);
        self[0] = concept;
        return concept;
    }

    private static Object defaultValueOf(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == Boolean.TYPE) {
            return Boolean.FALSE;
        }
        if (type == Byte.TYPE) {
            return (byte) 0;
        }
        if (type == Short.TYPE) {
            return (short) 0;
        }
        if (type == Character.TYPE) {
            return (char) 0;
        }
        if (type == Integer.TYPE) {
            return 0;
        }
        if (type == Long.TYPE) {
            return 0L;
        }
        if (type == Float.TYPE) {
            return 0.0f;
        }
        if (type == Double.TYPE) {
            return 0.0d;
        }
        return null;
    }

    @Test
    public void testFlattenConceptHierarchy() {
        // 1) An empty hierarchy has nothing to flatten -> an empty (but never null) result.
        List<IConceptDefinitionComponentAccessor> emptyInput =
                Collections.<IConceptDefinitionComponentAccessor>emptyList();

        List<IConceptDefinitionComponentAccessor> emptyResult =
                FhirUtilities.flattenConceptHierarchy(emptyInput);

        assertNotNull("flattenConceptHierarchy must never return null", emptyResult);
        assertTrue("An empty concept hierarchy must flatten to an empty list",
                emptyResult.isEmpty());

        // 2) Concepts that do not carry any nested components are kept as they are,
        //    in their original order, and the result is a fresh, non-null list.
        IConceptDefinitionComponentAccessor first = leafConcept();
        IConceptDefinitionComponentAccessor second = leafConcept();

        List<IConceptDefinitionComponentAccessor> concepts =
                new ArrayList<IConceptDefinitionComponentAccessor>(Arrays.asList(first, second));

        List<IConceptDefinitionComponentAccessor> flattened =
                FhirUtilities.flattenConceptHierarchy(concepts);

        assertNotNull("flattenConceptHierarchy must never return null", flattened);
        assertThat("Every concept of the hierarchy has to appear in the flattened result",
                flattened, Matchers.hasItems(first, second));
        assertThat("Flattening concepts without nested components must not drop or duplicate entries",
                flattened, Matchers.hasSize(concepts.size()));

        // 3) The source list must not be modified by the flattening.
        assertThat("The input list must stay untouched",
                concepts, Matchers.contains(first, second));
    }
}
