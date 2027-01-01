// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Flatten a hierarchical concept tree (usually from a code system).
 * @param concepts A list of concepts on the first level of the hierachy to flatten
 * @return A flattened list of all concepts in the hierarchy
 */
// de.fhlintstone.fhir.FhirUtilities
// public static ImmutableList<IConceptDefinitionComponentAccessor> flattenConceptHierarchy(
//         List<IConceptDefinitionComponentAccessor> concepts)
public class FhirUtilities_flattenConceptHierarchy_1_SDTest {

    /**
     * The accessor method that delivers the sub concepts of a concept is searched
     * dynamically, because its exact name is not known at compile time.
     */
    private static final List<Method> SUB_CONCEPT_ACCESSORS = findSubConceptAccessors();

    private static List<Method> findSubConceptAccessors() {
        List<Method> byType = new ArrayList<Method>();
        List<Method> byName = new ArrayList<Method>();
        List<Method> collections = new ArrayList<Method>();

        for (Method method : IConceptDefinitionComponentAccessor.class.getMethods()) {
            boolean collectionLike = isCollectionLike(method.getReturnType());
            Class<?> elementType = collectionLike ? elementType(method) : null;

            if (elementType != null
                    && IConceptDefinitionComponentAccessor.class.isAssignableFrom(elementType)) {
                byType.add(method);
            } else if (method.getName().toLowerCase().contains("concept")) {
                byName.add(method);
            } else if (collectionLike) {
                collections.add(method);
            }
        }

        if (!byType.isEmpty()) {
            return byType;
        }
        if (!byName.isEmpty()) {
            return byName;
        }
        return collections;
    }

    private static boolean isCollectionLike(Class<?> type) {
        return Collection.class.isAssignableFrom(type)
                || Iterable.class.isAssignableFrom(type)
                || type.isArray();
    }

    private static Class<?> elementType(Method method) {
        Class<?> returnType = method.getReturnType();
        if (returnType.isArray()) {
            return returnType.getComponentType();
        }
        Type genericReturnType = method.getGenericReturnType();
        if (genericReturnType instanceof ParameterizedType) {
            Type[] typeArguments = ((ParameterizedType) genericReturnType).getActualTypeArguments();
            if (typeArguments.length == 1) {
                return erase(typeArguments[0]);
            }
        }
        return null;
    }

    private static Class<?> erase(Type type) {
        if (type instanceof Class<?>) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return (Class<?>) ((ParameterizedType) type).getRawType();
        }
        if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            if (upperBounds.length > 0) {
                return erase(upperBounds[0]);
            }
        }
        return Object.class;
    }

    private static Object defaultValue(Method method) {
        Class<?> returnType = method.getReturnType();
        if (returnType == void.class) {
            return null;
        }
        if (!returnType.isPrimitive()) {
            if (Collection.class.isAssignableFrom(returnType)
                    || Iterable.class.isAssignableFrom(returnType)) {
                return Collections.emptyList();
            }
            if (returnType.isArray()) {
                return Array.newInstance(returnType.getComponentType(), 0);
            }
            return null;
        }
        if (returnType == boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (returnType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (returnType == int.class) {
            return Integer.valueOf(0);
        }
        if (returnType == long.class) {
            return Long.valueOf(0L);
        }
        if (returnType == float.class) {
            return Float.valueOf(0f);
        }
        if (returnType == double.class) {
            return Double.valueOf(0d);
        }
        if (returnType == char.class) {
            return Character.valueOf((char) 0);
        }
        return null;
    }

    private static IConceptDefinitionComponentAccessor concept(
            final List<IConceptDefinitionComponentAccessor> subConcepts) {
        return Mockito.mock(IConceptDefinitionComponentAccessor.class, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Method method = invocation.getMethod();
                if (SUB_CONCEPT_ACCESSORS.contains(method)) {
                    return subConcepts;
                }
                return defaultValue(method);
            }
        });
    }

    @Test
    public void testFlattenConceptHierarchy() {
        // build a small hierarchy:
        //   A
        //    \-- B
        //          \-- C
        //   D
        List<IConceptDefinitionComponentAccessor> noChildren = Collections
                .<IConceptDefinitionComponentAccessor>emptyList();

        IConceptDefinitionComponentAccessor conceptC = concept(noChildren);
        IConceptDefinitionComponentAccessor conceptD = concept(noChildren);
        IConceptDefinitionComponentAccessor conceptB = concept(
                Arrays.<IConceptDefinitionComponentAccessor>asList(conceptC));
        IConceptDefinitionComponentAccessor conceptA = concept(
                Arrays.<IConceptDefinitionComponentAccessor>asList(conceptB));

        List<IConceptDefinitionComponentAccessor> topLevel = Arrays
                .<IConceptDefinitionComponentAccessor>asList(conceptA, conceptD);

        List<IConceptDefinitionComponentAccessor> flattened = FhirUtilities
                .flattenConceptHierarchy(topLevel);

        // all concepts of the hierarchy are contained exactly once ...
        assertNotNull("flattened hierarchy must not be null", flattened);
        assertEquals("all concepts of the hierarchy must be flattened", 4, flattened.size());

        // ... in depth first order, keeping the original instances
        assertThat(flattened, Matchers.contains(Matchers.sameInstance(conceptA),
                Matchers.sameInstance(conceptB), Matchers.sameInstance(conceptC),
                Matchers.sameInstance(conceptD)));

        // an empty hierarchy stays empty
        List<IConceptDefinitionComponentAccessor> emptyResult = FhirUtilities
                .flattenConceptHierarchy(Collections.<IConceptDefinitionComponentAccessor>emptyList());
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());
    }
}
