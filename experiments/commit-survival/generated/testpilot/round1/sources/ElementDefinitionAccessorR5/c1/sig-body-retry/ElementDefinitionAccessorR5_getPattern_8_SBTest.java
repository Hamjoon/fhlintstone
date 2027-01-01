package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ElementDefinitionAccessorR5_getPattern_8_SBTest {

    @Test
    public void testGetPattern() throws Exception {
        // given
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ITypeAccessor patternAccessor = Mockito.mock(ITypeAccessor.class);

        Mockito.when(elementDefinition.hasPattern()).thenReturn(true);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(patternAccessor);

        ElementDefinitionAccessorR5 accessor = newAccessor(elementDefinition, cache);

        // when
        Optional<ITypeAccessor> pattern = accessor.getPattern();

        // then
        assertTrue("a pattern should be present", pattern.isPresent());
        assertThat("the cached type accessor should be returned", pattern.get(),
                sameInstance(patternAccessor));
        Mockito.verify(cache).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));

        // and: no pattern at all -> empty optional
        Mockito.when(elementDefinition.hasPattern()).thenReturn(false);

        Optional<ITypeAccessor> noPattern = accessor.getPattern();

        assertFalse("no pattern should be present", noPattern.isPresent());
    }

    /**
     * Creates the accessor under test independently of the exact parameter order of its
     * constructor (the resource and the cache may be declared in either order, and the
     * constructor may even be private).
     */
    private static ElementDefinitionAccessorR5 newAccessor(ElementDefinition elementDefinition,
                                                           IAccessorCache cache) throws Exception {
        List<Constructor<?>> constructors = new ArrayList<>();
        for (Class<?> type = ElementDefinitionAccessorR5.class;
             type != null && type != Object.class;
             type = type.getSuperclass()) {
            constructors.addAll(Arrays.asList(type.getDeclaredConstructors()));
        }

        // first try a constructor that consumes exactly the two given instances
        for (Constructor<?> constructor : constructors) {
            Object[] arguments = matchArguments(constructor.getParameterTypes(),
                    elementDefinition, cache, false);
            if (arguments != null) {
                return instantiate(constructor, arguments);
            }
        }

        // otherwise allow additional parameters to be filled with dummy values
        for (Constructor<?> constructor : constructors) {
            Object[] arguments = matchArguments(constructor.getParameterTypes(),
                    elementDefinition, cache, true);
            if (arguments != null) {
                return instantiate(constructor, arguments);
            }
        }

        throw new IllegalStateException("No suitable constructor found for ElementDefinitionAccessorR5");
    }

    private static ElementDefinitionAccessorR5 instantiate(Constructor<?> constructor, Object[] arguments)
            throws Exception {
        constructor.setAccessible(true);
        return (ElementDefinitionAccessorR5) constructor.newInstance(arguments);
    }

    private static Object[] matchArguments(Class<?>[] parameterTypes,
                                           ElementDefinition elementDefinition,
                                           IAccessorCache cache,
                                           boolean allowFillers) {
        Object[] arguments = new Object[parameterTypes.length];
        boolean definitionMatched = false;
        boolean cacheMatched = false;

        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];

            if (!definitionMatched && parameterType.isInstance(elementDefinition)) {
                arguments[i] = elementDefinition;
                definitionMatched = true;
            } else if (!cacheMatched && parameterType.isInstance(cache)) {
                arguments[i] = cache;
                cacheMatched = true;
            } else if (allowFillers && parameterType.isInterface()) {
                arguments[i] = Mockito.mock(parameterType);
            } else {
                return null;
            }
        }

        return definitionMatched && cacheMatched ? arguments : null;
    }
}
