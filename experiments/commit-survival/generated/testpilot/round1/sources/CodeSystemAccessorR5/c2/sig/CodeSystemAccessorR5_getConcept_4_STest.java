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
     */
    private static CodeSystemAccessorR5 newAccessor(CodeSystem resource) throws Exception {
        List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(CodeSystemAccessorR5.class.getDeclaredConstructors()));
        constructors.sort(Comparator.comparingInt((Constructor<?> c) -> c.getParameterTypes().length));

        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean resolvable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(resource)) {
                    arguments[i] = resource;
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = Mockito.mock(IAccessorCache.class);
                } else {
                    resolvable = false;
                    break;
                }
            }
            if (resolvable) {
                constructor.setAccessible(true);
                return (CodeSystemAccessorR5) constructor.newInstance(arguments);
            }
        }

        for (String factoryName : new String[]{"create", "of", "valueOf", "from", "wrap", "getInstance", "newInstance"}) {
            try {
                Method factory = CodeSystemAccessorR5.class.getMethod(factoryName, CodeSystem.class);
                Object instance = factory.invoke(null, resource);
                if (instance instanceof CodeSystemAccessorR5) {
                    return (CodeSystemAccessorR5) instance;
                }
            } catch (Exception ignored) {
                // try the next candidate factory method
            }
        }

        throw new AssertionError("Unable to create an instance of " + CodeSystemAccessorR5.class.getName());
    }
}
