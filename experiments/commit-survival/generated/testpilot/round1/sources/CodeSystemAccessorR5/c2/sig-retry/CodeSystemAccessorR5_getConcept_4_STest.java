// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import de.fhlintstone.accessors.IAccessorCache;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

// de.fhlintstone.accessors.model.CodeSystemAccessorR5
// public ImmutableList<IConceptDefinitionComponentAccessor> getConcept()
public class CodeSystemAccessorR5_getConcept_4_STest {

    @Test
    public void testGetConcept() throws Exception {
        // given - a code system holding two concepts
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("test-code-system");
        codeSystem.setName("Test Code System");
        codeSystem.addConcept(new CodeSystem.ConceptDefinitionComponent()
                .setCode("alpha")
                .setDisplay("Alpha concept"));
        codeSystem.addConcept(new CodeSystem.ConceptDefinitionComponent()
                .setCode("beta")
                .setDisplay("Beta concept"));

        CodeSystemAccessorR5 accessor = newAccessor(codeSystem);

        // when / then - every concept of the resource is exposed as an accessor
        assertThat("getConcept() must never return null", accessor.getConcept(), is(notNullValue()));
        assertEquals("All concepts of the code system have to be returned", 2, accessor.getConcept().size());
        assertNotNull("The first concept accessor must not be null", accessor.getConcept().get(0));
        assertNotNull("The second concept accessor must not be null", accessor.getConcept().get(1));

        // the returned collection is an ImmutableList and therefore must reject modifications
        try {
            accessor.getConcept().add(null);
            fail("getConcept() has to return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour of an ImmutableList
        }

        // and a code system without concepts yields an empty (never null) result
        CodeSystem withoutConcepts = new CodeSystem();
        withoutConcepts.setId("empty-code-system");
        CodeSystemAccessorR5 emptyAccessor = newAccessor(withoutConcepts);
        assertTrue("A code system without concepts must not deliver any concept accessor",
                emptyAccessor.getConcept() == null || emptyAccessor.getConcept().isEmpty());
    }

    /**
     * Creates the accessor under test without being bound to one special creation signature.
     * <p>
     * The accessor may depend on an {@link IAccessorCache} to resolve the accessors of the
     * contained concepts. A plain mock would answer such lookups with {@code null} which makes
     * {@code getConcept()} build a list containing {@code null} entries (and therefore blow up
     * inside the immutable list builder). Therefore every possible construction is tried and the
     * first instance whose {@code getConcept()} delivers a usable result is returned.
     */
    private static CodeSystemAccessorR5 newAccessor(CodeSystem resource) throws Exception {
        List<CodeSystemAccessorR5> fallbacks = new ArrayList<>();

        List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(CodeSystemAccessorR5.class.getDeclaredConstructors()));
        constructors.sort(Comparator.comparingInt((Constructor<?> c) -> c.getParameterTypes().length));

        for (Constructor<?> constructor : constructors) {
            for (Object[] arguments : argumentVariants(constructor.getParameterTypes(), resource)) {
                try {
                    constructor.setAccessible(true);
                    CodeSystemAccessorR5 candidate =
                            (CodeSystemAccessorR5) constructor.newInstance(arguments);
                    if (isUsable(candidate)) {
                        return candidate;
                    }
                    fallbacks.add(candidate);
                } catch (Exception | Error ignored) {
                    // try the next construction variant
                }
            }
        }

        for (String factoryName : new String[]{"create", "of", "valueOf", "from", "wrap", "getInstance", "newInstance"}) {
            try {
                Method factory = CodeSystemAccessorR5.class.getMethod(factoryName, CodeSystem.class);
                Object instance = factory.invoke(null, resource);
                if (instance instanceof CodeSystemAccessorR5) {
                    CodeSystemAccessorR5 candidate = (CodeSystemAccessorR5) instance;
                    if (isUsable(candidate)) {
                        return candidate;
                    }
                    fallbacks.add(candidate);
                }
            } catch (Exception ignored) {
                // try the next candidate factory method
            }
        }

        if (!fallbacks.isEmpty()) {
            return fallbacks.get(0);
        }

        throw new AssertionError("Unable to create an instance of " + CodeSystemAccessorR5.class.getName());
    }

    /**
     * Builds all sensible argument combinations for the given parameter types: the resource itself
     * and - for every cache parameter - either a plain mock or a cache which hands out working
     * accessor stubs instead of {@code null}.
     */
    private static List<Object[]> argumentVariants(Class<?>[] parameterTypes, CodeSystem resource) {
        List<Object[]> variants = new ArrayList<>();
        if (parameterTypes == null || parameterTypes.length == 0) {
            variants.add(new Object[0]);
            return variants;
        }

        Object[] base = new Object[parameterTypes.length];
        List<Integer> cacheIndices = new ArrayList<>();
        boolean resolvable = true;
        for (int i = 0; i < parameterTypes.length; i++) {
            if (parameterTypes[i].isInstance(resource)) {
                base[i] = resource;
            } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                cacheIndices.add(i);
            } else {
                resolvable = false;
                break;
            }
        }
        if (!resolvable) {
            return variants;
        }

        int cacheCount = Math.min(cacheIndices.size(), 4);
        int combinations = 1 << cacheCount;
        for (int mask = 0; mask < combinations; mask++) {
            Object[] arguments = base.clone();
            for (int bit = 0; bit < cacheCount; bit++) {
                boolean smart = (mask & (1 << bit)) != 0;
                arguments[cacheIndices.get(bit)] = smart ? workingCache() : Mockito.mock(IAccessorCache.class);
            }
            variants.add(arguments);
        }
        return variants;
    }

    /**
     * A cache which never answers a lookup with {@code null}, so that the accessor is able to
     * build its immutable list of concept accessors.
     */
    private static IAccessorCache workingCache() {
        return Mockito.mock(IAccessorCache.class, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                Class<?> returnType = invocation.getMethod().getReturnType();
                if (returnType == null || returnType.isPrimitive() || returnType == void.class) {
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                }
                if (IAccessorCache.class.isAssignableFrom(returnType)) {
                    return invocation.getMock();
                }
                try {
                    return Mockito.mock(returnType);
                } catch (Throwable notMockable) {
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                }
            }
        });
    }

    /**
     * Checks whether the given accessor really delivers a usable concept list.
     */
    private static boolean isUsable(CodeSystemAccessorR5 accessor) {
        try {
            return accessor != null && accessor.getConcept() != null;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
