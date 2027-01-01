// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import org.hl7.fhir.r5.model.Coding;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5
// public Optional<ITypeAccessor> getValue()
// @Override
//     public Optional<ITypeAccessor> getValue() {
//         if (this.property.hasValue()) {
//             return Optional.of(getCache().getAccessor(this.property.getValue(), ITypeAccessor.class));
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptPropertyComponentAccessorR5_getValue_2_SBTest {

    // ----------------------------------------------------------------------
    // helpers: the concrete type of the wrapped "concept property" is an
    // inner/backbone class of a FHIR resource, therefore it is resolved via
    // reflection instead of hard coding a (possibly wrong) class name.
    // ----------------------------------------------------------------------

    private static List<Method> allMethods(Class<?> type) {
        List<Method> methods = new ArrayList<>();
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            methods.addAll(Arrays.asList(c.getDeclaredMethods()));
        }
        return methods;
    }

    private static Class<?> propertyType() {
        // 1.) look for the field holding the property
        for (Class<?> c = ConceptPropertyComponentAccessorR5.class;
             c != null && c != Object.class;
             c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                Class<?> t = f.getType();
                if (t.isPrimitive() || t == Object.class || IAccessorCache.class.isAssignableFrom(t)) {
                    continue;
                }
                if (f.getName().toLowerCase().contains("propert")) {
                    return t;
                }
            }
        }
        // 2.) fallback: derive it from the constructor signature
        for (Constructor<?> ctor : ConceptPropertyComponentAccessorR5.class.getDeclaredConstructors()) {
            for (Class<?> t : ctor.getParameterTypes()) {
                if (!t.isPrimitive() && t != Object.class && !IAccessorCache.class.isAssignableFrom(t)) {
                    return t;
                }
            }
        }
        throw new AssertionError("unable to determine the type of the wrapped concept property");
    }

    private static Object newProperty() throws Exception {
        Class<?> type = propertyType();
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            throw new AssertionError("the concept property type " + type.getName() + " cannot be instantiated");
        }
        Constructor<?> ctor = type.getDeclaredConstructor();
        ctor.setAccessible(true);
        return ctor.newInstance();
    }

    private static Object newPropertyWithValue(Coding coding) throws Exception {
        Object property = newProperty();
        Method setter = null;
        for (Method m : allMethods(property.getClass())) {
            if (!m.getName().startsWith("set") || m.getParameterCount() != 1) {
                continue;
            }
            if (!m.getParameterTypes()[0].isInstance(coding)) {
                continue;
            }
            if (m.getName().equals("setValueCoding")) {
                setter = m;
                break;
            }
            if (setter == null) {
                setter = m;
            }
        }
        if (setter == null) {
            throw new AssertionError("no suitable value setter found on " + property.getClass().getName());
        }
        setter.setAccessible(true);
        setter.invoke(property, coding);
        return property;
    }

    private static Object readValue(Object property) throws Exception {
        for (Method m : allMethods(property.getClass())) {
            if (m.getName().equals("getValue") && m.getParameterCount() == 0) {
                m.setAccessible(true);
                return m.invoke(property);
            }
        }
        throw new AssertionError("the concept property provides no getValue()");
    }

    private static ConceptPropertyComponentAccessorR5 newAccessor(Object property, IAccessorCache cache)
            throws Exception {
        Constructor<?>[] ctors = ConceptPropertyComponentAccessorR5.class.getDeclaredConstructors();
        Arrays.sort(ctors, (a, b) -> Integer.compare(a.getParameterCount(), b.getParameterCount()));
        for (Constructor<?> ctor : ctors) {
            Class<?>[] params = ctor.getParameterTypes();
            Object[] args = new Object[params.length];
            boolean usable = true;
            for (int i = 0; i < params.length; i++) {
                if (IAccessorCache.class.isAssignableFrom(params[i])) {
                    args[i] = cache;
                } else if (params[i].isInstance(property)) {
                    args[i] = property;
                } else {
                    usable = false;
                    break;
                }
            }
            if (usable) {
                ctor.setAccessible(true);
                return (ConceptPropertyComponentAccessorR5) ctor.newInstance(args);
            }
        }
        throw new AssertionError("no suitable constructor found in "
                + ConceptPropertyComponentAccessorR5.class.getName());
    }

    @Test
    public void testGetValue() throws Exception {
        // ------------------------------------------------------------------
        // given: a concept property that carries a value + a mocked cache
        // ------------------------------------------------------------------
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ITypeAccessor cachedAccessor = Mockito.mock(ITypeAccessor.class);

        Coding coding = new Coding();
        coding.setSystem("http://example.org/fhir/CodeSystem/concept-property");
        coding.setCode("test-code");
        coding.setDisplay("Test Concept Property");

        Object property = newPropertyWithValue(coding);
        Object expectedValue = readValue(property);
        assertNotNull("the property has to carry a value", expectedValue);

        ConceptPropertyComponentAccessorR5 accessor = newAccessor(property, cache);

        Mockito.when(cache.getAccessor(expectedValue, ITypeAccessor.class)).thenReturn(cachedAccessor);

        // ------------------------------------------------------------------
        // when
        // ------------------------------------------------------------------
        Optional<ITypeAccessor> value = accessor.getValue();

        // ------------------------------------------------------------------
        // then: the cached accessor of the property value is returned
        // ------------------------------------------------------------------
        assertNotNull("getValue() must never return null", value);
        assertTrue("an existing value has to be wrapped into an Optional", value.isPresent());
        assertThat("the accessor delivered by the cache has to be returned",
                value.get(), Matchers.is(Matchers.sameInstance(cachedAccessor)));
        Mockito.verify(cache).getAccessor(expectedValue, ITypeAccessor.class);

        // ------------------------------------------------------------------
        // and: a property without a value results in Optional.empty()
        // ------------------------------------------------------------------
        IAccessorCache unusedCache = Mockito.mock(IAccessorCache.class);
        Object emptyProperty = newProperty();
        ConceptPropertyComponentAccessorR5 emptyAccessor = newAccessor(emptyProperty, unusedCache);

        Optional<ITypeAccessor> emptyValue = emptyAccessor.getValue();

        assertNotNull("getValue() must never return null", emptyValue);
        assertFalse("a missing value must not be wrapped into an Optional", emptyValue.isPresent());
        assertEquals(Optional.empty(), emptyValue);
        Mockito.verify(unusedCache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }
}
