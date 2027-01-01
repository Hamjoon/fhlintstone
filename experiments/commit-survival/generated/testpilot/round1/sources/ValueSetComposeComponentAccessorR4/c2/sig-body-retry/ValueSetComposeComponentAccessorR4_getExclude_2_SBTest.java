// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ValueSet;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4
// public ImmutableList<IConceptSetComponentAccessor> getExclude()
// @Override
//     public ImmutableList<IConceptSetComponentAccessor> getExclude() {
//         return this.composeComponent.getExclude().stream()
//                 .map(exclude -> getCache().getAccessor(exclude, IConceptSetComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ValueSetComposeComponentAccessorR4_getExclude_2_SBTest {

    private static final String EXCLUDED_SYSTEM = "http://example.com/fhir/CodeSystem/excluded";

    @Test
    public void testGetExclude() throws Exception {
        // given: a cache which hands out a (mocked) accessor for every excluded component
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        IConceptSetComponentAccessor mappedAccessor = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class)))
                .thenReturn(mappedAccessor);

        // given: a compose component holding two excluded concepts
        Object composeComponent = newComposeComponentWithTwoExcludes();
        assertNotNull("Could not build a compose component with two excluded concepts", composeComponent);

        // given: the accessor under test, wired with the mocked cache and the compose component
        ValueSetComposeComponentAccessorR4 subject = instantiate(cache, composeComponent);
        assertNotNull("Could not instantiate ValueSetComposeComponentAccessorR4", subject);

        // when: the excluded components are resolved
        ImmutableList<IConceptSetComponentAccessor> exclude = subject.getExclude();

        // then: every excluded component of the compose component is mapped to an accessor
        assertThat(exclude, Matchers.notNullValue());
        assertThat(exclude, Matchers.hasSize(2));
        assertThat(exclude, Matchers.everyItem(Matchers.sameInstance(mappedAccessor)));

        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptSetComponentAccessor.class));
    }

    /**
     * Builds a compose component which holds exactly two excluded concepts. The concrete model
     * types are resolved reflectively so that the test does not depend on the exact spelling of
     * the (nested) model classes.
     */
    private static Object newComposeComponentWithTwoExcludes() throws Exception {
        Class<?> composeType = findComposeComponentType();
        if (composeType == null) {
            return null;
        }

        Object realCompose = createRealComposeComponent(composeType);
        if (realCompose != null) {
            return realCompose;
        }
        return mockComposeComponent(composeType);
    }

    private static Class<?> findComposeComponentType() {
        for (Constructor<?> constructor : ValueSetComposeComponentAccessorR4.class.getDeclaredConstructors()) {
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if (hasGetExclude(parameterType)) {
                    return parameterType;
                }
            }
        }

        try {
            Method getCompose = ValueSet.class.getMethod("getCompose");
            if (hasGetExclude(getCompose.getReturnType())) {
                return getCompose.getReturnType();
            }
        } catch (Throwable ignored) {
            // the resource does not expose a compose element
        }
        return null;
    }

    private static boolean hasGetExclude(Class<?> type) {
        if (type == null) {
            return false;
        }
        try {
            Method getExclude = type.getMethod("getExclude");
            Class<?> returnType = getExclude.getReturnType();
            return Collection.class.isAssignableFrom(returnType) || returnType.isArray();
        } catch (Throwable e) {
            return false;
        }
    }

    private static Object createRealComposeComponent(Class<?> composeType) {
        try {
            Constructor<?> constructor = composeType.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object compose = constructor.newInstance();

            Method addExclude = findAddExclude(composeType);
            if (addExclude == null) {
                return null;
            }
            addExclude.setAccessible(true);

            Class<?> elementType = excludeElementType(composeType);
            for (int i = 0; i < 2; i++) {
                Object exclude;
                if (addExclude.getParameterCount() == 0) {
                    exclude = addExclude.invoke(compose);
                } else {
                    if (elementType == null) {
                        return null;
                    }
                    Constructor<?> excludeConstructor = elementType.getDeclaredConstructor();
                    excludeConstructor.setAccessible(true);
                    exclude = excludeConstructor.newInstance();
                    addExclude.invoke(compose, exclude);
                }

                if (exclude == null) {
                    return null;
                }
                addConcept(exclude, "code-" + (i + 1));
            }
            return compose;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Method findAddExclude(Class<?> type) {
        for (Method method : type.getMethods()) {
            if (!"addExclude".equals(method.getName()) || Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            if (method.getParameterCount() == 0) {
                return method;
            }
        }
        return null;
    }

    private static Class<?> excludeElementType(Class<?> composeType) {
        try {
            Method getExclude = composeType.getMethod("getExclude");
            Type genericReturnType = getExclude.getGenericReturnType();
            if (genericReturnType instanceof ParameterizedType) {
                Type argument = ((ParameterizedType) genericReturnType).getActualTypeArguments()[0];
                if (argument instanceof Class) {
                    return (Class<?>) argument;
                }
            }
            Class<?> returnType = getExclude.getReturnType();
            if (returnType.isArray()) {
                return returnType.getComponentType();
            }
        } catch (Throwable ignored) {
            // no element type available
        }
        return null;
    }

    private static void addConcept(Object exclude, String code) {
        try {
            Coding coding = new Coding();
            coding.setSystem(EXCLUDED_SYSTEM);
            coding.setCode(code);

            CodeableConcept concept = new CodeableConcept();
            concept.addCoding(coding);

            Method addConcept = exclude.getClass().getMethod("addConcept", CodeableConcept.class);
            addConcept.invoke(exclude, concept);
        } catch (Throwable ignored) {
            // the concepts are decoration only, the number of excluded components is what matters
        }
    }

    private static Object mockComposeComponent(Class<?> composeType) {
        try {
            Object mock = Mockito.mock(composeType);
            Method getExclude = composeType.getMethod("getExclude");
            getExclude.setAccessible(true);

            List<Object> excludes = new ArrayList<Object>();
            excludes.add(new Object());
            excludes.add(new Object());

            Mockito.when(getExclude.invoke(mock)).thenReturn(excludes);
            return mock;
        } catch (Throwable t) {
            return null;
        }
    }

    private static ValueSetComposeComponentAccessorR4 instantiate(IAccessorCache cache,
                                                                  Object composeComponent) throws Exception {
        Constructor<?> best = null;
        Object[] bestArguments = null;
        int bestScore = Integer.MIN_VALUE;

        for (Constructor<?> constructor : ValueSetComposeComponentAccessorR4.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();

            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            int score = 0;

            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> parameterType = parameterTypes[i];

                if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                    arguments[i] = cache;
                    score += 4;
                } else if (composeComponent != null && parameterType.isInstance(composeComponent)) {
                    arguments[i] = composeComponent;
                    score += 3;
                } else if (ValueSet.class.isAssignableFrom(parameterType)) {
                    Object resource = newValueSet(parameterType, composeComponent);
                    if (resource == null) {
                        usable = false;
                        break;
                    }
                    arguments[i] = resource;
                    score += 1;
                } else if (!parameterType.isPrimitive() && !parameterType.isArray()) {
                    arguments[i] = newInstanceOrMock(parameterType);
                    if (arguments[i] == null) {
                        usable = false;
                        break;
                    }
                } else {
                    usable = false;
                    break;
                }
            }

            if (usable) {
                int total = score - parameterTypes.length;
                if (total > bestScore) {
                    bestScore = total;
                    best = constructor;
                    bestArguments = arguments;
                }
            }
        }

        if (best == null) {
            return null;
        }
        return (ValueSetComposeComponentAccessorR4) best.newInstance(bestArguments);
    }

    private static Object newValueSet(Class<?> type, Object composeComponent) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object resource = constructor.newInstance();

            if (composeComponent != null) {
                try {
                    Method getCompose = type.getMethod("getCompose");
                    Class<?> composeType = getCompose.getReturnType();
                    if (composeType.isInstance(composeComponent)) {
                        Method setCompose = type.getMethod("setCompose", composeType);
                        setCompose.invoke(resource, composeComponent);
                    }
                } catch (Throwable ignored) {
                    // the resource does not expose a compose element
                }
            }
            return resource;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object newInstanceOrMock(Class<?> type) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable t) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                return null;
            }
        }
    }
}
