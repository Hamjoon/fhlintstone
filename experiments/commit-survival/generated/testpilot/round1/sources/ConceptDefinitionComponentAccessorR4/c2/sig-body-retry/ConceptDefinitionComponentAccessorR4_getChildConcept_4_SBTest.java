// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.model.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept()
public class ConceptDefinitionComponentAccessorR4_getChildConcept_4_SBTest {

    @Test
    public void testGetChildConcept() throws Throwable {

        // the accessor is created from the wrapped model object and an accessor cache;
        // the concrete model type is not visible for this test, therefore it is resolved
        // at runtime by means of the (model, IAccessorCache) constructor
        Constructor<?> constructor = modelConstructor();
        assertNotNull("ConceptDefinitionComponentAccessorR4 must provide a constructor taking the model and an IAccessorCache",
                constructor);

        int modelParameter = modelParameterIndex(constructor);
        int cacheParameter = cacheParameterIndex(constructor);

        Class<?> modelType = constructor.getParameterTypes()[modelParameter];
        Method childConceptGetter = childConceptGetter(modelType);
        assertNotNull(modelType.getName() + " must provide a getter for the child concepts", childConceptGetter);

        Class<?> childType = elementType(childConceptGetter);
        if (childType == null) {
            childType = guessChildType(modelType);
        }
        assertNotNull(modelType.getName() + "#" + childConceptGetter.getName() + " must expose the type of its child concepts",
                childType);

        // given a concept that owns two child concept definition components
        Object firstChild = Mockito.mock(childType);
        Object secondChild = Mockito.mock(childType);
        Object concept = Mockito.mock(modelType,
                childConceptAnswer(childConceptGetter.getName(), Arrays.asList(firstChild, secondChild)));

        // given a cache that resolves every child component to its own accessor
        final IConceptDefinitionComponentAccessor firstChildAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor secondChildAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class,
                accessorCacheAnswer(firstChild, firstChildAccessor, secondChild, secondAccessor));

        ConceptDefinitionComponentAccessorR4 accessor = (ConceptDefinitionComponentAccessorR4) constructor
                .newInstance(constructorArguments(constructor, modelParameter, cacheParameter, concept, cache));

        // when the child concepts are requested
        Object childConcepts = accessor.getChildConcept();

        // then every child component has been mapped to its accessor, keeping the original order
        assertNotNull("getChildConcept() must not return null", childConcepts);
        assertTrue("getChildConcept() must return a collection", childConcepts instanceof Collection);
        Collection<?> mappedChildConcepts = (Collection<?>) childConcepts;
        assertEquals(Arrays.asList(firstChildAccessor, secondChildAccessor),
                new ArrayList<Object>(mappedChildConcepts));
        assertEquals(2, mappedChildConcepts.size());
        assertThat(mappedChildConcepts, Matchers.contains((Object) firstChildAccessor, (Object) secondChildAccessor));

        // and a concept without any child component results in an empty list
        Object childlessConcept = Mockito.mock(modelType,
                childConceptAnswer(childConceptGetter.getName(), Collections.<Object>emptyList()));
        ConceptDefinitionComponentAccessorR4 childlessAccessor = (ConceptDefinitionComponentAccessorR4) constructor
                .newInstance(constructorArguments(constructor, modelParameter, cacheParameter, childlessConcept, cache));

        Object emptyChildConcepts = childlessAccessor.getChildConcept();
        assertNotNull("getChildConcept() must not return null for a concept without children", emptyChildConcepts);
        assertTrue(((Collection<?>) emptyChildConcepts).isEmpty());
    }

    private static Constructor<?> modelConstructor() {
        for (Constructor<?> constructor : ConceptDefinitionComponentAccessorR4.class.getConstructors()) {
            if (modelParameterIndex(constructor) >= 0 && cacheParameterIndex(constructor) >= 0) {
                return constructor;
            }
        }
        return null;
    }

    private static int modelParameterIndex(Constructor<?> constructor) {
        Class<?>[] parameters = constructor.getParameterTypes();
        for (int i = 0; i < parameters.length; i++) {
            if (!IAccessorCache.class.isAssignableFrom(parameters[i])) {
                return i;
            }
        }
        return -1;
    }

    private static int cacheParameterIndex(Constructor<?> constructor) {
        Class<?>[] parameters = constructor.getParameterTypes();
        for (int i = 0; i < parameters.length; i++) {
            if (IAccessorCache.class.isAssignableFrom(parameters[i])) {
                return i;
            }
        }
        return -1;
    }

    private static Object[] constructorArguments(Constructor<?> constructor, int modelParameter, int cacheParameter,
                                                 Object model, IAccessorCache cache) {
        Object[] arguments = new Object[constructor.getParameterTypes().length];
        arguments[modelParameter] = model;
        arguments[cacheParameter] = cache;
        return arguments;
    }

    private static Method childConceptGetter(Class<?> type) {
        Method exactMatch = null;
        Method conceptMatch = null;
        Method collectionMatch = null;
        for (Method method : type.getMethods()) {
            if (method.getParameterTypes().length != 0) {
                continue;
            }
            Class<?> returnType = method.getReturnType();
            if (!Collection.class.isAssignableFrom(returnType) && !returnType.isArray()) {
                continue;
            }
            String name = method.getName();
            if (name.equals("getConcept") || name.equals("getConcepts") || name.equals("getConceptElement")) {
                if (exactMatch == null) {
                    exactMatch = method;
                }
            } else if (name.toLowerCase().contains("concept")) {
                if (conceptMatch == null) {
                    conceptMatch = method;
                }
            } else if (collectionMatch == null) {
                collectionMatch = method;
            }
        }
        if (exactMatch != null) {
            return exactMatch;
        }
        if (conceptMatch != null) {
            return conceptMatch;
        }
        if (collectionMatch != null) {
            return collectionMatch;
        }
        try {
            return type.getMethod("getConcept");
        } catch (NoSuchMethodException ignored) {
            return null;
        }
    }

    private static Class<?> elementType(Method getter) {
        Class<?> returnType = getter.getReturnType();
        if (returnType.isArray()) {
            return returnType.getComponentType();
        }
        Type genericReturnType = getter.getGenericReturnType();
        if (genericReturnType instanceof ParameterizedType) {
            for (Type typeArgument : ((ParameterizedType) genericReturnType).getActualTypeArguments()) {
                Class<?> resolved = resolve(typeArgument);
                if (resolved != null) {
                    return resolved;
                }
            }
        }
        return null;
    }

    private static Class<?> resolve(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return (Class<?>) ((ParameterizedType) type).getRawType();
        }
        if (type instanceof GenericArrayType) {
            return resolve(((GenericArrayType) type).getGenericComponentType());
        }
        if (type instanceof WildcardType) {
            WildcardType wildcard = (WildcardType) type;
            for (Type bound : wildcard.getLowerBounds()) {
                Class<?> resolved = resolve(bound);
                if (resolved != null) {
                    return resolved;
                }
            }
            for (Type bound : wildcard.getUpperBounds()) {
                Class<?> resolved = resolve(bound);
                if (resolved != null && !Object.class.equals(resolved)) {
                    return resolved;
                }
            }
        }
        return null;
    }

    private static Class<?> guessChildType(Class<?> modelType) {
        Package modelPackage = modelType.getPackage();
        if (modelPackage != null) {
            try {
                return Class.forName(modelPackage.getName() + ".Concept");
            } catch (ClassNotFoundException ignored) {
                return null;
            }
        }
        return null;
    }

    private static Answer<Object> childConceptAnswer(final String getterName, final List<?> children) {
        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Method method = invocation.getMethod();
                if (method.getName().equals(getterName) && method.getParameterTypes().length == 0) {
                    return children;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
    }

    private static Answer<Object> accessorCacheAnswer(final Object firstChild,
                                                     final IConceptDefinitionComponentAccessor firstChildAccessor,
                                                     final Object secondChild,
                                                     final IConceptDefinitionComponentAccessor secondChildAccessor) {
        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Object[] arguments = invocation.getArguments();
                if (arguments.length > 0) {
                    Object argument = arguments[0];
                    if (argument instanceof Collection) {
                        List<Object> accessors = new ArrayList<Object>();
                        for (Object child : (Collection<?>) argument) {
                            accessors.add(accessorFor(child, firstChild, firstChildAccessor, secondChild,
                                    secondChildAccessor));
                        }
                        return accessors;
                    }
                    Object accessor = accessorFor(argument, firstChild, firstChildAccessor, secondChild,
                            secondChildAccessor);
                    if (accessor != null) {
                        return accessor;
                    }
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
    }

    private static Object accessorFor(Object child, Object firstChild, Object firstChildAccessor, Object secondChild,
                                     Object secondChildAccessor) {
        if (child == firstChild) {
            return firstChildAccessor;
        }
        if (child == secondChild) {
            return secondChildAccessor;
        }
        return null;
    }
}
