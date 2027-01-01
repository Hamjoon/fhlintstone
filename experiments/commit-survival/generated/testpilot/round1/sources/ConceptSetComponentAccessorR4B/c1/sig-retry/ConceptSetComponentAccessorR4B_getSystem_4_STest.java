package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B
// public Optional<String> getSystem()
public class ConceptSetComponentAccessorR4B_getSystem_4_STest {

    private static final String SYSTEM = "http://terminology.hl7.org/CodeSystem/system-xyz";

    @Test
    public void testGetSystem() throws Exception {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // a component that carries a system
        final Object component = newComponent();
        invokeSetSystem(component, SYSTEM);

        final ConceptSetComponentAccessorR4B accessor = newAccessor(component, cache);

        final Optional<String> result = accessor.getSystem();

        assertNotNull("getSystem() must never return null", result);
        assertTrue("getSystem() must return a present value", result.isPresent());
        assertThat(result, Matchers.equalTo(Optional.of(SYSTEM)));
        assertEquals(SYSTEM, result.get());

        // a component without a system must result in an empty Optional
        final Object emptyComponent = newComponent();
        final ConceptSetComponentAccessorR4B emptyAccessor = newAccessor(emptyComponent, cache);

        final Optional<String> emptyResult = emptyAccessor.getSystem();

        assertNotNull("getSystem() must never return null", emptyResult);
        assertFalse("getSystem() must be empty if no system is set", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // helpers - the concrete FHIR model class is resolved reflectively so
    // that the test does not depend on a specific model package/version.
    // ------------------------------------------------------------------

    private static boolean isCacheType(Class<?> type) {
        return IAccessorCache.class.isAssignableFrom(type);
    }

    private static Method findSetSystemMethod(Class<?> type) {
        Method fallback = null;
        for (Method m : type.getMethods()) {
            if (!"setSystem".equals(m.getName()) || m.getParameterCount() != 1) {
                continue;
            }
            Class<?> param = m.getParameterTypes()[0];
            if (param == String.class) {
                return m;
            }
            if (fallback == null && param.isAssignableFrom(String.class)) {
                fallback = m;
            }
        }
        return fallback;
    }

    private static Class<?> resolveComponentType() {
        // 1st pass: constructor parameter that looks like a component
        for (Constructor<?> c : ConceptSetComponentAccessorR4B.class.getConstructors()) {
            for (Class<?> p : c.getParameterTypes()) {
                if (!isCacheType(p)
                        && p.getSimpleName().contains("Component")
                        && findSetSystemMethod(p) != null) {
                    return p;
                }
            }
        }
        // 2nd pass: any non cache constructor parameter supporting setSystem(String)
        for (Constructor<?> c : ConceptSetComponentAccessorR4B.class.getConstructors()) {
            for (Class<?> p : c.getParameterTypes()) {
                if (!isCacheType(p) && findSetSystemMethod(p) != null) {
                    return p;
                }
            }
        }
        // 3rd pass: well known FHIR model locations
        String[] candidates = {
                "org.hl7.fhir.r4b.model.ConceptSet$ConceptSetComponent",
                "org.hl7.fhir.r4.model.ConceptSet$ConceptSetComponent",
                "org.hl7.fhir.r5.model.ConceptSet$ConceptSetComponent",
                "org.hl7.fhir.dstu3.model.ConceptSet$ConceptSetComponent",
                "org.hl7.fhir.r4.model.ConceptSetComponent"
        };
        for (String name : candidates) {
            try {
                Class<?> type = Class.forName(name);
                if (findSetSystemMethod(type) != null) {
                    return type;
                }
            } catch (ClassNotFoundException ignored) {
                // try the next candidate
            }
        }
        fail("Unable to determine the concept set component type");
        return null;
    }

    private static Object newComponent() throws Exception {
        final Class<?> type = resolveComponentType();
        final Constructor<?> ctor = type.getDeclaredConstructor();
        ctor.setAccessible(true);
        return ctor.newInstance();
    }

    private static void invokeSetSystem(Object component, String system) throws Exception {
        final Method setter = findSetSystemMethod(component.getClass());
        assertNotNull("component must provide setSystem(String)", setter);
        setter.invoke(component, system);
    }

    private static ConceptSetComponentAccessorR4B newAccessor(Object component, IAccessorCache cache)
            throws Exception {
        for (Constructor<?> c : ConceptSetComponentAccessorR4B.class.getConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 2 && params[0].isInstance(component) && isCacheType(params[1])) {
                return (ConceptSetComponentAccessorR4B) c.newInstance(component, cache);
            }
        }
        for (Constructor<?> c : ConceptSetComponentAccessorR4B.class.getConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 1 && params[0].isInstance(component)) {
                return (ConceptSetComponentAccessorR4B) c.newInstance(component);
            }
        }
        fail("Unable to instantiate ConceptSetComponentAccessorR4B");
        return null;
    }
}
