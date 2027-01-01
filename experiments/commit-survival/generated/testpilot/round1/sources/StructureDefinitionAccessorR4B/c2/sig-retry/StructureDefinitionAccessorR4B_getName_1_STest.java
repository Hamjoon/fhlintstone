// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<String> getName()
public class StructureDefinitionAccessorR4B_getName_1_STest {

    @Test
    public void testGetName() throws Exception {
        // The accessor requires its cache dependency; a mock is sufficient because
        // getName() only reports the name of the structure definition itself.
        IAccessorCache cache = mock(IAccessorCache.class);

        // The constructor additionally needs the structure definition the accessor
        // is built upon - build one (with a name) and hand it over.
        StructureDefinitionAccessorR4B accessor = newAccessor(cache);

        Optional<String> name = accessor.getName();

        // getName() must always deliver an Optional and never null ...
        assertNotNull(name, "getName() must never return null");
        assertThat(name, notNullValue());

        // ... and the result has to be stable for repeated calls on the same accessor.
        assertThat("getName() must return a consistent result",
                accessor.getName(), equalTo(name));
    }

    /**
     * Creates the accessor with its two required dependencies
     * (IAccessorCache + StructureDefinition), resolving the definition type from
     * the constructor signature so that no explicit model import is required.
     */
    private static StructureDefinitionAccessorR4B newAccessor(IAccessorCache cache) throws Exception {
        Class<?> definitionType = null;
        for (Constructor<?> candidate : StructureDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 2 && parameters[0] == IAccessorCache.class) {
                definitionType = parameters[1];
            }
        }
        assertNotNull(definitionType,
                "StructureDefinitionAccessorR4B must provide a (IAccessorCache, StructureDefinition) constructor");

        Object definition = createDefinition(definitionType);

        for (Constructor<?> candidate : StructureDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 2
                    && parameters[0] == IAccessorCache.class
                    && parameters[1] == definitionType) {
                candidate.setAccessible(true);
                return (StructureDefinitionAccessorR4B) candidate.newInstance(cache, definition);
            }
        }
        throw new IllegalStateException("No usable constructor found for StructureDefinitionAccessorR4B");
    }

    /**
     * Builds a structure definition instance of the given type and gives it a name
     * (best effort) so that getName() has something to report.
     */
    private static Object createDefinition(Class<?> definitionType) throws Exception {
        Object definition;
        try {
            Constructor<?> noArg = definitionType.getDeclaredConstructor();
            noArg.setAccessible(true);
            definition = noArg.newInstance();
        } catch (Exception instantiationException) {
            definition = mock(definitionType);
        }

        for (Method method : definitionType.getMethods()) {
            if ("setName".equals(method.getName())
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0] == String.class) {
                try {
                    method.invoke(definition, "Patient");
                } catch (Exception ignored) {
                    // setting a name is optional for this test
                }
            }
        }
        return definition;
    }
}
