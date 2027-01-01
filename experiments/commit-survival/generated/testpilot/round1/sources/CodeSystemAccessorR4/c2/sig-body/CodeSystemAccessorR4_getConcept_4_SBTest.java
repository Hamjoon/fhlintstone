// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import org.hl7.fhir.r4.model.CodeSystem;

import com.google.common.collect.ImmutableList;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4
// public ImmutableList<IConceptDefinitionComponentAccessor> getConcept()
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CodeSystemAccessorR4_getConcept_4_SBTest {

    @Test
    public void testGetConcept() throws Exception {
        // --- given ---------------------------------------------------------
        CodeSystem.ConceptDefinitionComponent firstComponent = new CodeSystem.ConceptDefinitionComponent();
        firstComponent.setCode("concept-one");
        CodeSystem.ConceptDefinitionComponent secondComponent = new CodeSystem.ConceptDefinitionComponent();
        secondComponent.setCode("concept-two");

        CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(firstComponent);
        codeSystem.addConcept(secondComponent);

        IConceptDefinitionComponentAccessor firstAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondAccessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.doReturn(firstAccessor).when(cache)
                .getAccessor(firstComponent, IConceptDefinitionComponentAccessor.class);
        Mockito.doReturn(secondAccessor).when(cache)
                .getAccessor(secondComponent, IConceptDefinitionComponentAccessor.class);

        CodeSystemAccessorR4 accessor = newAccessor(codeSystem, cache);

        // --- when ----------------------------------------------------------
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        // --- then ----------------------------------------------------------
        assertNotNull("getConcept() must never return null", concepts);
        assertEquals("every concept definition component must be mapped", 2, concepts.size());
        assertSame("the first component must be resolved through the cache",
                firstAccessor, concepts.get(0));
        assertSame("the second component must be resolved through the cache",
                secondAccessor, concepts.get(1));
        assertEquals(ImmutableList.of(firstAccessor, secondAccessor), concepts);

        Mockito.verify(cache).getAccessor(firstComponent, IConceptDefinitionComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondComponent, IConceptDefinitionComponentAccessor.class);

        // a code system without concepts simply yields an empty (but never null) list
        CodeSystemAccessorR4 emptyAccessor = newAccessor(new CodeSystem(), cache);
        assertThat(emptyAccessor.getConcept(), Matchers.empty());
    }

    /**
     * Creates the accessor under test, handing over the mocked cache and the code system
     * to whichever constructor the class exposes.
     */
    private static CodeSystemAccessorR4 newAccessor(CodeSystem codeSystem, IAccessorCache cache)
            throws Exception {
        Constructor<?> preferred = null;
        Object[] preferredArguments = null;
        Constructor<?> alternative = null;
        Object[] alternativeArguments = null;

        for (Constructor<?> constructor : CodeSystemAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean resolvable = true;
            boolean usesCache = false;
            boolean usesCodeSystem = false;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(cache)) {
                    arguments[i] = cache;
                    usesCache = true;
                } else if (parameterTypes[i].isInstance(codeSystem)) {
                    arguments[i] = codeSystem;
                    usesCodeSystem = true;
                } else {
                    resolvable = false;
                    break;
                }
            }

            if (!resolvable) {
                continue;
            }
            if (usesCache && usesCodeSystem) {
                preferred = constructor;
                preferredArguments = arguments;
                break;
            }
            if (alternative == null) {
                alternative = constructor;
                alternativeArguments = arguments;
            }
        }

        Constructor<?> selected = preferred != null ? preferred : alternative;
        Object[] selectedArguments = preferred != null ? preferredArguments : alternativeArguments;
        if (selected == null) {
            throw new IllegalStateException(
                    "No suitable constructor found in " + CodeSystemAccessorR4.class.getName());
        }

        try {
            selected.setAccessible(true);
        } catch (RuntimeException ignored) {
            // the constructor may still be publicly accessible
        }
        CodeSystemAccessorR4 accessor = (CodeSystemAccessorR4) selected.newInstance(selectedArguments);
        ensureCacheAvailable(accessor, cache);
        return accessor;
    }

    /**
     * Best effort: makes sure the accessor hands out the mocked cache from {@code getCache()}.
     */
    private static void ensureCacheAvailable(CodeSystemAccessorR4 accessor, IAccessorCache cache) {
        for (Class<?> type = accessor.getClass(); type != null && type != Object.class;
                type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType() == Object.class
                        || !field.getType().isInstance(cache)) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(accessor) != cache) {
                        field.set(accessor, cache);
                    }
                } catch (RuntimeException | IllegalAccessException ignored) {
                    // purely defensive - the constructor normally wires the cache already
                }
            }
        }
    }
}
