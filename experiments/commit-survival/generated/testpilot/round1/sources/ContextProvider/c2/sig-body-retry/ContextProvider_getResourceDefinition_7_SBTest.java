// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.process.ContextProvider
// public Optional<RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource)
// @Override
//     public Optional<RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource) {
//         logger.entry(theResource);
//         try {
//             return logger.exit(Optional.ofNullable(get().getResourceDefinition(theResource)));
//         } catch (final Exception e) {
//             logger.debug("Unable to load resource definition for {}: {}", theResource, e.getMessage());
//             return logger.exit(Optional.empty());
//         }
//     }
public class ContextProvider_getResourceDefinition_7_SBTest {

    @Test
    public void testGetResourceDefinition() throws Exception {
        // A provider without any usable context: every attempt to resolve a
        // definition either fails or yields nothing, so the documented
        // fallback (an empty Optional) has to be returned - never null.
        final ContextProvider provider =
                Mockito.mock(ContextProvider.class, Mockito.CALLS_REAL_METHODS);

        // ContextProvider declares more than one single-argument
        // "getResourceDefinition" overload (e.g. one taking a String and one
        // taking an IBaseResource), therefore a plain
        // "provider.getResourceDefinition(null)" call is ambiguous at compile
        // time. The IBaseResource overload is resolved reflectively so that an
        // untyped null can be handed over without touching the ambiguous
        // static overload resolution.
        final Method getResourceDefinition = resolveResourceDefinitionMethod();

        // The resource is deliberately left unresolved (null): the lookup cannot
        // deliver a definition, therefore getResourceDefinition() must degrade
        // gracefully instead of propagating the exception.
        final Object result = getResourceDefinition.invoke(provider, new Object[] { null });

        assertNotNull("getResourceDefinition() must always return an Optional", result);
        assertThat(result, Matchers.instanceOf(Optional.class));
        assertThat("no definition can be resolved for an unresolvable resource",
                ((Optional<?>) result).isPresent(), Matchers.is(false));
    }

    /**
     * Locates the single-argument {@code getResourceDefinition} overload that does
     * not take a {@link String} (i.e. the one accepting the base resource).
     */
    private static Method resolveResourceDefinitionMethod() throws NoSuchMethodException {
        final List<Method> candidates = Arrays.stream(ContextProvider.class.getMethods())
                .filter(m -> "getResourceDefinition".equals(m.getName()))
                .filter(m -> !Modifier.isStatic(m.getModifiers()))
                .filter(m -> m.getParameterCount() == 1)
                .filter(m -> !String.class.equals(m.getParameterTypes()[0]))
                .collect(Collectors.toList());

        if (candidates.isEmpty()) {
            throw new NoSuchMethodException(
                    "ContextProvider#getResourceDefinition(IBaseResource) not found");
        }

        return candidates.stream()
                .filter(m -> "IBaseResource".equals(m.getParameterTypes()[0].getSimpleName()))
                .findFirst()
                .orElse(candidates.get(0));
    }
}
