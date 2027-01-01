// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.function.Supplier;

import org.hl7.fhir.r5.model.CodeSystem;

import org.junit.Test;

import de.fhlintstone.accessors.model.CodeSystemAccessorR5;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.accessors.model.CodeSystemAccessorR5
// public ImmutableList<IConceptDefinitionComponentAccessor> getConcept()
public class CodeSystemAccessorR5_getConcept_4_STest {

    /**
     * Builds a {@link CodeSystemAccessorR5} without depending on the concrete cache type/package:
     * the (cache, resource) constructor is located reflectively and a usable cache instance
     * (real instance if available, otherwise a forgiving mock) is supplied.
     */
    private static CodeSystemAccessorR5 newAccessor(CodeSystem codeSystem) {
        Constructor<?> chosen = null;
        for (Constructor<?> candidate : CodeSystemAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] params = candidate.getParameterTypes();
            if (params.length == 2 && CodeSystem.class.isAssignableFrom(params[1])) {
                chosen = candidate;
                break;
            }
        }
        if (chosen == null) {
            throw new IllegalStateException(
                    "No (cache, CodeSystem) constructor found on " + CodeSystemAccessorR5.class);
        }
        chosen.setAccessible(true);
        Object cache = createCache(chosen.getParameterTypes()[0]);
        try {
            return (CodeSystemAccessorR5) chosen.newInstance(cache, codeSystem);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            throw new RuntimeException("Unable to instantiate CodeSystemAccessorR5", cause);
        }
    }

    private static Object createCache(Class<?> cacheType) {
        boolean instantiable = !cacheType.isInterface() && !Modifier.isAbstract(cacheType.getModifiers());
        if (instantiable) {
            try {
                Constructor<?> ctor = cacheType.getDeclaredConstructor();
                ctor.setAccessible(true);
                return ctor.newInstance();
            } catch (ReflectiveOperationException ignored) {
                // fall back to a mock below
            }
        }
        return Mockito.mock(cacheType, new CacheAnswer());
    }

    /**
     * A cache stand-in that never hands out nulls: suppliers are executed, abstract/interface
     * return types are mocked, otherwise the first fitting argument is returned.
     */
    private static final class CacheAnswer implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();
            Object[] args = invocation.getArguments();
            String name = method.getName();

            if ("toString".equals(name)) {
                return "mock-accessor-cache";
            }
            if ("hashCode".equals(name)) {
                return System.identityHashCode(invocation.getMock());
            }
            if ("equals".equals(name)) {
                return invocation.getMock() == (args.length > 0 ? args[0] : null);
            }

            Class<?> returnType = method.getReturnType();
            if (void.class.equals(returnType) || Void.class.equals(returnType)) {
                return null;
            }

            for (Object arg : args) {
                if (arg instanceof Supplier) {
                    try {
                        Object supplied = ((Supplier<?>) arg).get();
                        if (supplied != null) {
                            return supplied;
                        }
                    } catch (RuntimeException ignored) {
                        // ignore and continue with the other strategies
                    }
                }
            }

            if (returnType.isInterface() || Modifier.isAbstract(returnType.getModifiers())) {
                try {
                    return Mockito.mock(returnType, this);
                } catch (Throwable ignored) {
                    // fall through
                }
            }

            for (Object arg : args) {
                if (arg != null && returnType.isInstance(arg)) {
                    return arg;
                }
            }
            for (Object arg : args) {
                if (arg != null) {
                    return arg;
                }
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }
    }

    @Test
    public void testGetConcept() {
        // --- given: a code system resource holding two concepts -------------------
        CodeSystem.ConceptDefinitionComponent firstConcept =
                new CodeSystem.ConceptDefinitionComponent();
        firstConcept.setCode("concept-a");
        firstConcept.setDisplay("Concept A");

        CodeSystem.ConceptDefinitionComponent secondConcept =
                new CodeSystem.ConceptDefinitionComponent();
        secondConcept.setCode("concept-b");
        secondConcept.setDisplay("Concept B");

        CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(firstConcept);
        codeSystem.addConcept(secondConcept);

        // --- when / then: every concept is exposed as an accessor -----------------
        CodeSystemAccessorR5 accessor = newAccessor(codeSystem);

        assertNotNull("getConcept() must never return null", accessor.getConcept());
        assertThat("all concepts of the code system must be exposed",
                accessor.getConcept(), Matchers.hasSize(2));
        assertThat("no wrapped concept may be null",
                accessor.getConcept(), Matchers.everyItem(Matchers.notNullValue()));

        // --- and: a code system without concepts yields an empty list -------------
        CodeSystem emptyCodeSystem = new CodeSystem();
        Mockito.verifyNoInteractions(Mockito.mock(CodeSystem.class)); // keep mock framework warm

        CodeSystemAccessorR5 emptyAccessor = newAccessor(emptyCodeSystem);

        assertNotNull("getConcept() must never return null for a concept-less code system",
                emptyAccessor.getConcept());
        assertThat("a code system without concepts must map to an empty list",
                emptyAccessor.getConcept(), Matchers.empty());
        assertEquals(Collections.emptyList().size(), emptyAccessor.getConcept().size());
    }
}
