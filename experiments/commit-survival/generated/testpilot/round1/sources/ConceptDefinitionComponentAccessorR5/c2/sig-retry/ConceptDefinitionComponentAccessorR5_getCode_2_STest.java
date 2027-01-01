// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.function.Supplier;

import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5
// public Optional<String> getCode()
public class ConceptDefinitionComponentAccessorR5_getCode_2_STest {

    /**
     * The accessor requires an IAccessorCache as first constructor argument.
     * To stay independent of a concrete cache implementation the test creates
     * a harmless stub (proxy) for whatever type the constructor expects.
     */
    private ConceptDefinitionComponentAccessorR5 createAccessor(
            CodeSystem.ConceptDefinitionComponent component) throws Exception {

        Constructor<?> target = null;
        for (Constructor<?> candidate : ConceptDefinitionComponentAccessorR5.class.getConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 2
                    && CodeSystem.ConceptDefinitionComponent.class.isAssignableFrom(parameterTypes[1])) {
                target = candidate;
                break;
            }
        }

        assertNotNull("ConceptDefinitionComponentAccessorR5 must offer a constructor "
                + "(cache, ConceptDefinitionComponent)", target);

        Object cache = createCacheStub(target.getParameterTypes()[0]);
        return (ConceptDefinitionComponentAccessorR5) target.newInstance(cache, component);
    }

    private Object createCacheStub(Class<?> cacheType) {
        if (cacheType == null || !cacheType.isInterface()) {
            try {
                return cacheType.getDeclaredConstructor().newInstance();
            } catch (Exception ignored) {
                return null;
            }
        }

        InvocationHandler handler = new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                String name = method.getName();
                if ("hashCode".equals(name)) {
                    return System.identityHashCode(proxy);
                }
                if ("equals".equals(name)) {
                    return proxy == (args == null ? null : args[0]);
                }
                if ("toString".equals(name)) {
                    return "AccessorCacheStub";
                }

                // If the cache asks for a lazily computed value, deliver it.
                if (args != null) {
                    for (Object arg : args) {
                        if (arg instanceof Supplier) {
                            return ((Supplier<?>) arg).get();
                        }
                    }
                }

                Class<?> returnType = method.getReturnType();
                if (returnType == Optional.class) {
                    return Optional.empty();
                }
                if (!returnType.isPrimitive()) {
                    return null;
                }
                if (returnType == boolean.class) {
                    return Boolean.FALSE;
                }
                if (returnType == char.class) {
                    return (char) 0;
                }
                if (returnType == byte.class) {
                    return (byte) 0;
                }
                if (returnType == short.class) {
                    return (short) 0;
                }
                if (returnType == int.class) {
                    return 0;
                }
                if (returnType == long.class) {
                    return 0L;
                }
                if (returnType == float.class) {
                    return 0f;
                }
                if (returnType == double.class) {
                    return 0d;
                }
                return null;
            }
        };

        return Proxy.newProxyInstance(cacheType.getClassLoader(),
                new Class<?>[] { cacheType }, handler);
    }

    @Test
    public void testGetCode() throws Exception {
        // given
        CodeSystem.ConceptDefinitionComponent component = new CodeSystem.ConceptDefinitionComponent();
        component.setCode("8867-4");

        ConceptDefinitionComponentAccessorR5 accessor = createAccessor(component);

        // when
        Optional<String> code = accessor.getCode();

        // then
        assertNotNull("getCode() must never return null", code);
        assertTrue("A component with a code must return a present Optional", code.isPresent());
        assertEquals("8867-4", code.get());
        assertThat(accessor.getCode(), Matchers.equalTo(Optional.of("8867-4")));

        // a component without a code results in an empty Optional
        CodeSystem.ConceptDefinitionComponent emptyComponent = new CodeSystem.ConceptDefinitionComponent();
        ConceptDefinitionComponentAccessorR5 emptyAccessor = createAccessor(emptyComponent);

        Optional<String> emptyCode = emptyAccessor.getCode();
        assertNotNull("getCode() must never return null", emptyCode);
        assertFalse("A component without a code must return an empty Optional", emptyCode.isPresent());
        assertThat(emptyCode, Matchers.equalTo(Optional.empty()));
    }
}
