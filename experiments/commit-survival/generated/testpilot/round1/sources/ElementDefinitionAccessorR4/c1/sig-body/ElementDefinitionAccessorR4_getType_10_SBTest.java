// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public ImmutableList<IElementTypeRefComponentAccessor> getType()
public class ElementDefinitionAccessorR4_getType_10_SBTest {

    @Test
    public void testGetType() throws Exception {
        // given
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);

        Object firstComponent = newTypeComponent();
        Object secondComponent = newTypeComponent();

        List<Object> components = new ArrayList<>();
        components.add(firstComponent);
        components.add(secondComponent);
        Mockito.doReturn(components).when(elementDefinition).getType();

        IElementTypeRefComponentAccessor firstTypeRef = Mockito.mock(IElementTypeRefComponentAccessor.class);
        IElementTypeRefComponentAccessor secondTypeRef = Mockito.mock(IElementTypeRefComponentAccessor.class);

        Mockito.doReturn(firstTypeRef, secondTypeRef)
                .when(cache)
                .getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class));

        ElementDefinitionAccessorR4 accessor = newAccessor(cache, elementDefinition);

        // when
        List<IElementTypeRefComponentAccessor> typeRefs = accessor.getType();

        // then
        assertNotNull("getType() must not return null", typeRefs);
        assertThat(typeRefs, Matchers.hasSize(2));
        assertThat(typeRefs, Matchers.contains(firstTypeRef, secondTypeRef));
        assertEquals(firstTypeRef, typeRefs.get(0));
        assertEquals(secondTypeRef, typeRefs.get(1));

        Mockito.verify(elementDefinition).getType();
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class));
    }

    /**
     * Creates a new instance of the type component returned by {@link ElementDefinition#getTypeName()}
     * without referring to its (version specific) class name.
     */
    private static Object newTypeComponent() throws Exception {
        ParameterizedType typeList =
                (ParameterizedType) ElementDefinition.class.getMethod("getType").getGenericReturnType();
        Class<?> componentClass = (Class<?>) typeList.getActualTypeArguments()[0];
        Constructor<?> componentConstructor = componentClass.getDeclaredConstructor();
        componentConstructor.setAccessible(true);
        return componentConstructor.newInstance();
    }

    /**
     * Builds the accessor under test, preferring its (cache, model) constructor.
     */
    private static ElementDefinitionAccessorR4 newAccessor(IAccessorCache cache, ElementDefinition elementDefinition)
            throws Exception {
        for (Constructor<?> constructor : ElementDefinitionAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length != 2) {
                continue;
            }
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(cache)) {
                    arguments[i] = cache;
                } else if (parameterTypes[i].isInstance(elementDefinition)) {
                    arguments[i] = elementDefinition;
                } else {
                    usable = false;
                    break;
                }
            }
            if (!usable) {
                continue;
            }
            constructor.setAccessible(true);
            return (ElementDefinitionAccessorR4) constructor.newInstance(arguments);
        }
        return newAccessorWithInjectedState(cache, elementDefinition);
    }

    /**
     * Fallback: create the accessor without invoking a constructor and inject the mocked collaborators.
     */
    private static ElementDefinitionAccessorR4 newAccessorWithInjectedState(IAccessorCache cache,
            ElementDefinition elementDefinition) throws Exception {
        ElementDefinitionAccessorR4 accessor =
                Mockito.mock(ElementDefinitionAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        for (Class<?> type = accessor.getClass(); type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (IAccessorCache.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    field.set(accessor, cache);
                } else if ("elementDefinition".equals(field.getName())) {
                    field.setAccessible(true);
                    field.set(accessor, elementDefinition);
                }
            }
        }
        return accessor;
    }
}
