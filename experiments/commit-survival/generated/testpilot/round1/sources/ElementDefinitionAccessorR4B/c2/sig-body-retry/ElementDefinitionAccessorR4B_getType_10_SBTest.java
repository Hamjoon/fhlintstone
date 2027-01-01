// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementDefinitionAccessorR4B_getType_10_SBTest {

    @Test
    public void testGetType() throws Exception {
        // given ---------------------------------------------------------------
        // The wrapped model reports two type components ("integer" and "string").
        Class<?> modelClass = wrappedModelClass();
        Object elementDefinition = Mockito.mock(modelClass);

        ElementDefinition.TypeRefComponent integerComponent =
                Mockito.mock(ElementDefinition.TypeRefComponent.class);
        ElementDefinition.TypeRefComponent stringComponent =
                Mockito.mock(ElementDefinition.TypeRefComponent.class);

        List<ElementDefinition.TypeRefComponent> typeComponents =
                Arrays.asList(integerComponent, stringComponent);

        Method getTypeOnModel = modelClass.getMethod("getType");
        Mockito.when(getTypeOnModel.invoke(elementDefinition)).thenReturn(typeComponents);

        IElementTypeRefComponentAccessor integerAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);
        IElementTypeRefComponentAccessor stringAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(integerAccessor)
                .thenReturn(stringAccessor);

        ElementDefinitionAccessorR4B accessor = newAccessor(elementDefinition, cache);

        // when ----------------------------------------------------------------
        List<IElementTypeRefComponentAccessor> types = accessor.getType();

        // then ----------------------------------------------------------------
        assertNotNull("getType() must never return null", types);
        assertEquals("exactly one accessor per type component", 2, types.size());
        assertThat(types, Matchers.contains(integerAccessor, stringAccessor));
        assertSame("first type component must be mapped first", integerAccessor, types.get(0));
        assertSame("second type component must be mapped second", stringAccessor, types.get(1));

        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class));
    }

    /**
     * Builds the accessor under test, handing over the mocked model and the mocked cache.
     */
    private static ElementDefinitionAccessorR4B newAccessor(Object elementDefinition, IAccessorCache cache)
            throws Exception {
        Constructor<?> constructor = cacheAwareConstructor();
        if (constructor != null) {
            Class<?>[] parameters = constructor.getParameterTypes();
            Object[] arguments = new Object[parameters.length];
            for (int i = 0; i < parameters.length; i++) {
                Class<?> parameter = parameters[i];
                if (IAccessorCache.class.isAssignableFrom(parameter)) {
                    arguments[i] = cache;
                } else if (parameter.isInstance(elementDefinition)) {
                    arguments[i] = elementDefinition;
                } else if (parameter.isPrimitive()) {
                    arguments[i] = defaultValue(parameter);
                } else {
                    arguments[i] = Mockito.mock(parameter);
                }
            }
            constructor.setAccessible(true);
            return (ElementDefinitionAccessorR4B) constructor.newInstance(arguments);
        }

        // No usable constructor: instantiate without running one and inject the collaborators.
        ElementDefinitionAccessorR4B accessor =
                Mockito.mock(ElementDefinitionAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        injectCollaborators(accessor, elementDefinition, cache);
        return accessor;
    }

    /**
     * Looks for the constructor that receives the accessor cache.
     */
    private static Constructor<?> cacheAwareConstructor() {
        Constructor<?> best = null;
        for (Constructor<?> candidate : ElementDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            int cacheParameters = 0;
            int otherParameters = 0;
            for (Class<?> parameter : parameters) {
                if (IAccessorCache.class.isAssignableFrom(parameter)) {
                    cacheParameters++;
                } else if (!parameter.isPrimitive() && !parameter.isArray()) {
                    otherParameters++;
                }
            }
            if (cacheParameters != 1 || otherParameters == 0) {
                continue;
            }
            if (best == null || parameters.length < best.getParameterTypes().length) {
                best = candidate;
            }
        }
        return best;
    }

    /**
     * Determines the type of the wrapped element definition ("elementDefinition" field).
     */
    private static Class<?> wrappedModelClass() {
        for (Class<?> type = ElementDefinitionAccessorR4B.class;
             type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())
                        && "elementDefinition".equals(field.getName())) {
                    return field.getType();
                }
            }
        }
        throw new IllegalStateException("Unable to determine the wrapped element definition of "
                + ElementDefinitionAccessorR4B.class.getName());
    }

    private static void injectCollaborators(Object target, Object elementDefinition, IAccessorCache cache)
            throws Exception {
        for (Class<?> type = target.getClass();
             type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                if (IAccessorCache.class.isAssignableFrom(field.getType())) {
                    field.set(target, cache);
                } else if (field.getType().isInstance(elementDefinition)) {
                    field.set(target, elementDefinition);
                }
            }
        }
    }

    private static Object defaultValue(Class<?> parameter) {
        if (parameter == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameter == byte.class) {
            return (byte) 0;
        }
        if (parameter == short.class) {
            return (short) 0;
        }
        if (parameter == int.class) {
            return 0;
        }
        if (parameter == long.class) {
            return 0L;
        }
        if (parameter == float.class) {
            return 0F;
        }
        if (parameter == double.class) {
            return 0D;
        }
        if (parameter == char.class) {
            return '\0';
        }
        return null;
    }
}
