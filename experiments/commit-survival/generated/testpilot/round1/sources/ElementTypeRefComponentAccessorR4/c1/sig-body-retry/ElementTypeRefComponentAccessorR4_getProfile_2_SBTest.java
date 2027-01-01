// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.ElementDefinition;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

public class ElementTypeRefComponentAccessorR4_getProfile_2_SBTest {

    @Test
    public void testGetProfile() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        CanonicalType firstProfile = new CanonicalType("StructureDefinition/patient");
        CanonicalType secondProfile = new CanonicalType("StructureDefinition/observation");
        ICanonicalTypeAccessor firstProfileAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        ICanonicalTypeAccessor secondProfileAccessor = Mockito.mock(ICanonicalTypeAccessor.class);

        ElementDefinition.TypeRefComponent typeRefComponent = Mockito.mock(ElementDefinition.TypeRefComponent.class);
        Mockito.when(typeRefComponent.hasProfile()).thenReturn(true);
        Mockito.when(typeRefComponent.getProfile()).thenReturn(List.of(firstProfile, secondProfile));

        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(firstProfileAccessor, secondProfileAccessor);

        ElementTypeRefComponentAccessorR4 accessor = newAccessor(typeRefComponent, cache);

        var profile = accessor.getProfile();

        // every declared profile is mapped through the accessor cache, in order
        assertThat(profile, Matchers.hasSize(2));
        assertThat(profile, Matchers.contains(firstProfileAccessor, secondProfileAccessor));

        Mockito.verify(typeRefComponent).hasProfile();
        Mockito.verify(cache).getAccessor(firstProfile, ICanonicalTypeAccessor.class);
        Mockito.verify(cache).getAccessor(secondProfile, ICanonicalTypeAccessor.class);

        // a component without any profile yields an empty (immutable) list
        ElementDefinition.TypeRefComponent emptyTypeRefComponent = Mockito.mock(ElementDefinition.TypeRefComponent.class);
        Mockito.when(emptyTypeRefComponent.hasProfile()).thenReturn(false);

        ElementTypeRefComponentAccessorR4 emptyAccessor = newAccessor(emptyTypeRefComponent, cache);

        assertThat(emptyAccessor.getProfile(), Matchers.hasSize(0));
        Mockito.verify(emptyTypeRefComponent, Mockito.never()).getProfile();
        Mockito.verifyNoMoreInteractions(cache);
    }

    /**
     * Builds the accessor under test, matching the wrapped component and the cache to the
     * constructor parameters (independent of the parameter order).
     */
    private static ElementTypeRefComponentAccessorR4 newAccessor(Object... preferredArguments) throws Exception {
        Constructor<?>[] constructors = ElementTypeRefComponentAccessorR4.class.getDeclaredConstructors();
        for (boolean onlyPreferredArguments : new boolean[]{true, false}) {
            for (Constructor<?> constructor : constructors) {
                Object[] arguments = argumentsFor(constructor.getParameterTypes(), preferredArguments, onlyPreferredArguments);
                if (arguments == null) {
                    continue;
                }
                constructor.setAccessible(true);
                ElementTypeRefComponentAccessorR4 accessor =
                        (ElementTypeRefComponentAccessorR4) constructor.newInstance(arguments);
                for (Object preferredArgument : preferredArguments) {
                    injectIfNull(accessor, preferredArgument);
                }
                return accessor;
            }
        }
        throw new IllegalStateException("No usable constructor found for ElementTypeRefComponentAccessorR4");
    }

    private static Object[] argumentsFor(Class<?>[] parameterTypes, Object[] preferredArguments, boolean onlyPreferredArguments) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            Object argument = null;
            for (Object preferredArgument : preferredArguments) {
                if (preferredArgument != null && parameterType.isInstance(preferredArgument)) {
                    argument = preferredArgument;
                    break;
                }
            }
            if (argument == null) {
                if (onlyPreferredArguments || !isMockable(parameterType)) {
                    return null;
                }
                argument = Mockito.mock(parameterType);
            }
            arguments[i] = argument;
        }
        return arguments;
    }

    private static boolean isMockable(Class<?> type) {
        return type.isInterface() || (!type.isPrimitive() && !Modifier.isFinal(type.getModifiers()));
    }

    private static void injectIfNull(Object target, Object value) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !field.getType().isInstance(value)) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(target) == null) {
                        field.set(target, value);
                    }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // the constructor already provided everything the accessor needs
                }
            }
        }
    }
}
