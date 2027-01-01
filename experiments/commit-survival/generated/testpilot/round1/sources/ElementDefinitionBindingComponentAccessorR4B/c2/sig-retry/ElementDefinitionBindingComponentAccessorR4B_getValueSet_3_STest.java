// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B
// public Optional<String> getValueSet()
public class ElementDefinitionBindingComponentAccessorR4B_getValueSet_3_STest {

    private static final String VALUE_SET_URL = "http://www.example.org/fhir/ValueSet/blood-pressure";

    @Test
    public void testGetValueSet() throws Exception {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // a binding component that carries a value set reference
        final Object binding = newBinding(VALUE_SET_URL);

        final ElementDefinitionBindingComponentAccessorR4B accessor = newAccessor(cache, binding);

        final Optional<String> valueSet = accessor.getValueSet();
        assertThat("the value set must be present", valueSet.isPresent(), Matchers.is(true));
        assertThat(valueSet.get(), Matchers.equalTo(VALUE_SET_URL));

        // a binding component without any value set reference yields an empty result
        final Object emptyBinding = newBinding(null);
        final Optional<String> emptyValueSet = newAccessor(cache, emptyBinding).getValueSet();
        assertThat("no value set must not be reported", emptyValueSet.isPresent(), Matchers.is(false));
    }

    /**
     * Builds the accessor for the given binding component, filling in every constructor
     * parameter that is either the binding component itself or the accessor cache.
     */
    private static ElementDefinitionBindingComponentAccessorR4B newAccessor(final IAccessorCache cache,
                                                                           final Object binding)
            throws Exception {
        Constructor<?> cacheOnlyConstructor = null;

        for (final Constructor<?> constructor : ElementDefinitionBindingComponentAccessorR4B.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 0) {
                continue;
            }

            final Object[] arguments = new Object[parameterTypes.length];
            boolean resolvable = true;
            boolean hasBinding = false;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(binding)) {
                    arguments[i] = binding;
                    hasBinding = true;
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = cache;
                } else {
                    resolvable = false;
                    break;
                }
            }

            if (resolvable && hasBinding) {
                constructor.setAccessible(true);
                return (ElementDefinitionBindingComponentAccessorR4B) constructor.newInstance(arguments);
            }

            if (resolvable && cacheOnlyConstructor == null) {
                cacheOnlyConstructor = constructor;
            }
        }

        if (cacheOnlyConstructor != null) {
            cacheOnlyConstructor.setAccessible(true);
            return (ElementDefinitionBindingComponentAccessorR4B) cacheOnlyConstructor.newInstance(cache);
        }

        throw new IllegalStateException("Unable to create an instance of "
                + ElementDefinitionBindingComponentAccessorR4B.class.getName());
    }

    /**
     * Creates a fresh binding component, optionally carrying the given value set.
     */
    private static Object newBinding(final String valueSetUrl) throws Exception {
        final Object binding = newInstance(findBindingComponentType());
        if (valueSetUrl == null) {
            return binding;
        }
        if (!applyValueSet(binding, valueSetUrl)) {
            throw new IllegalStateException("Unable to set the value set on " + binding.getClass().getName());
        }
        return binding;
    }

    /**
     * Determines the type of the binding component handled by the accessor without
     * referring to it statically (its exact name/location varies between the model versions).
     */
    private static Class<?> findBindingComponentType() {
        final Set<Class<?>> candidates = new LinkedHashSet<>();

        for (final Constructor<?> constructor : ElementDefinitionBindingComponentAccessorR4B.class.getDeclaredConstructors()) {
            for (final Class<?> type : constructor.getParameterTypes()) {
                candidates.add(type);
            }
        }
        for (final Method method : ElementDefinitionBindingComponentAccessorR4B.class.getDeclaredMethods()) {
            candidates.add(method.getReturnType());
            for (final Class<?> type : method.getParameterTypes()) {
                candidates.add(type);
            }
        }

        Class<?> fallback = null;
        for (final Class<?> candidate : candidates) {
            if (isCacheType(candidate) || !isInstantiable(candidate)) {
                continue;
            }
            if (candidate.getSimpleName().toLowerCase().contains("binding") && hasValueSetMember(candidate)) {
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }

        if (fallback != null) {
            return fallback;
        }

        throw new IllegalStateException("Unable to determine the binding component type used by "
                + ElementDefinitionBindingComponentAccessorR4B.class.getName());
    }

    private static boolean isCacheType(final Class<?> type) {
        return IAccessorCache.class.isAssignableFrom(type);
    }

    private static boolean isInstantiable(final Class<?> type) {
        if (type == null || type.isInterface() || type.isArray() || type.isPrimitive()
                || Modifier.isAbstract(type.getModifiers()) || type.getName().startsWith("java.")) {
            return false;
        }
        for (final Constructor<?> constructor : type.getDeclaredConstructors()) {
            if (constructor.getParameterCount() == 0) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasValueSetMember(final Class<?> type) {
        for (final Method method : type.getMethods()) {
            final String name = method.getName();
            if (("setValueSet".equals(name) || "getValueSet".equals(name)) && method.getParameterCount() <= 1) {
                return true;
            }
        }
        return false;
    }

    private static Object newInstance(final Class<?> type) throws Exception {
        for (final Constructor<?> constructor : type.getDeclaredConstructors()) {
            if (constructor.getParameterCount() == 0) {
                constructor.setAccessible(true);
                return constructor.newInstance(new Object[0]);
            }
        }
        throw new IllegalStateException("Unable to instantiate " + type.getName());
    }

    private static boolean applyValueSet(final Object target, final String valueSetUrl) throws Exception {
        if (invokeValueSetSetter(target, valueSetUrl)) {
            return true;
        }

        // the target might be the surrounding element instead of the binding component itself
        final Object component = childComponent(target, "getBinding", "addBinding");
        return component != null && invokeValueSetSetter(component, valueSetUrl);
    }

    private static Object childComponent(final Object target, final String... names) throws Exception {
        for (final String name : names) {
            for (final Method method : target.getClass().getMethods()) {
                if (method.getName().equals(name) && method.getParameterCount() == 0) {
                    final Object result = method.invoke(target);
                    if (result != null) {
                        return result;
                    }
                }
            }
        }
        return null;
    }

    private static boolean invokeValueSetSetter(final Object target, final String valueSetUrl) throws Exception {
        for (final Method method : target.getClass().getMethods()) {
            final String name = method.getName();
            if (!"setValueSet".equals(name) && !"setValueSetElement".equals(name)) {
                continue;
            }
            if (method.getParameterCount() != 1) {
                continue;
            }

            final Object argument = convert(method.getParameterTypes()[0], valueSetUrl);
            if (argument == null) {
                continue;
            }

            method.setAccessible(true);
            method.invoke(target, argument);
            return true;
        }
        return false;
    }

    private static Object convert(final Class<?> parameterType, final String value) throws Exception {
        if (parameterType == String.class || parameterType == CharSequence.class || parameterType == Object.class
                || parameterType.isInstance(value)) {
            return value;
        }
        for (final Constructor<?> constructor : parameterType.getConstructors()) {
            if (constructor.getParameterCount() == 1 && constructor.getParameterTypes()[0] == String.class) {
                return constructor.newInstance(value);
            }
        }
        return null;
    }
}
