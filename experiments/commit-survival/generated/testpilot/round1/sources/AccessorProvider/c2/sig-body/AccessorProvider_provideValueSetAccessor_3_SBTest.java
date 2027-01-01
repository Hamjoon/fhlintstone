// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import org.mockito.invocation.Invocation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class AccessorProvider_provideValueSetAccessor_3_SBTest {

    @Test
    public void testProvideValueSetAccessor() throws Exception {
        // given ------------------------------------------------------------------
        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        Mockito.when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));

        final ValueSet resource = new ValueSet();
        final IValueSetAccessor cachedAccessor = Mockito.mock(IValueSetAccessor.class);

        final Class<?> cacheType = resolveCacheType();
        assertNotNull("Could not determine the type of the accessor cache", cacheType);

        final Object cache = Mockito.mock(cacheType);
        stubGetAccessor(cache, resource, cachedAccessor);

        final AccessorProvider cut = newAccessorProvider(contextProvider, cache);

        // when -------------------------------------------------------------------
        final IBaseResource result = cut.provideValueSetAccessor(resource);

        // then -------------------------------------------------------------------
        assertNotNull("provideValueSetAccessor() must return an accessor", result);
        assertSame("The accessor handed out by the cache must be returned", cachedAccessor, result);

        final Collection<Invocation> invocations = Mockito.mockingDetails(cache).getInvocations();
        assertFalse("The cache must be asked for the accessor", invocations.isEmpty());
        final Invocation invocation = invocations.iterator().next();
        assertSame("The resource must be passed to the cache", resource, invocation.getArgument(0));
        assertSame("The cache must be asked for an IValueSetAccessor",
                IValueSetAccessor.class, invocation.getArgument(1));

        // a resource that is no org.hl7.fhir.r4.model.ValueSet must be rejected
        try {
            cut.provideValueSetAccessor(new CodeSystem());
            fail("Expected an IllegalArgumentException for a resource of the wrong type");
        } catch (final IllegalArgumentException expected) {
            assertThat(String.valueOf(expected.getMessage()),
                    expected.getMessage().contains("org.hl7.fhir.r4.model.ValueSet"));
        }
    }

    /**
     * Creates the provider under test and wires the mocked context provider and the mocked
     * accessor cache into it.
     */
    private static AccessorProvider newAccessorProvider(final IContextProvider contextProvider,
                                                        final Object cache) throws Exception {
        final Supplier<Object> cacheSupplier = new Supplier<Object>() {
            @Override
            public Object get() {
                return cache;
            }
        };

        for (final Constructor<?> constructor : AccessorProvider.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(contextProvider)) {
                    arguments[i] = contextProvider;
                } else if (parameterTypes[i].isAssignableFrom(cacheSupplier.getClass())) {
                    arguments[i] = cacheSupplier;
                } else if (parameterTypes[i].isInterface()) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } else {
                    usable = false;
                    break;
                }
            }
            if (!usable) {
                continue;
            }
            constructor.setAccessible(true);
            try {
                return (AccessorProvider) constructor.newInstance(arguments);
            } catch (final ReflectiveOperationException ignored) {
                // try the next candidate constructor
            }
        }

        // no usable constructor found - inject the collaborators into the fields instead
        final Constructor<?> defaultConstructor = AccessorProvider.class.getDeclaredConstructor();
        defaultConstructor.setAccessible(true);
        final AccessorProvider provider = (AccessorProvider) defaultConstructor.newInstance();
        for (Class<?> type = provider.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }
                field.setAccessible(true);
                if (IContextProvider.class.isAssignableFrom(field.getType())) {
                    field.set(provider, contextProvider);
                } else if (Supplier.class.isAssignableFrom(field.getType())) {
                    field.set(provider, cacheSupplier);
                }
            }
        }
        return provider;
    }

    /**
     * Determines the type that is supplied by the cache supplier of the provider under test.
     */
    private static Class<?> resolveCacheType() {
        for (Class<?> type = AccessorProvider.class; type != null && type != Object.class; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                final Class<?> candidate = suppliedTypeOf(field.getGenericType());
                if (candidate != null) {
                    return candidate;
                }
            }
            for (final Constructor<?> constructor : type.getDeclaredConstructors()) {
                for (final Type parameterType : constructor.getGenericParameterTypes()) {
                    final Class<?> candidate = suppliedTypeOf(parameterType);
                    if (candidate != null) {
                        return candidate;
                    }
                }
            }
        }
        return null;
    }

    private static Class<?> suppliedTypeOf(final Type type) {
        if (!(type instanceof ParameterizedType)) {
            return null;
        }
        final ParameterizedType parameterizedType = (ParameterizedType) type;
        if (!(parameterizedType.getRawType() instanceof Class)
                || !Supplier.class.isAssignableFrom((Class<?>) parameterizedType.getRawType())) {
            return null;
        }
        final Type suppliedType = parameterizedType.getActualTypeArguments()[0];
        return suppliedType instanceof Class ? (Class<?>) suppliedType : null;
    }

    /**
     * Stubs {@code cache.getAccessor(resource, IValueSetAccessor.class)} to return the given accessor.
     */
    private static void stubGetAccessor(final Object cache, final IBaseResource resource,
                                        final IValueSetAccessor accessor) throws Exception {
        for (final Method method : cache.getClass().getMethods()) {
            if (method.isSynthetic() || !"getAccessor".equals(method.getName()) || method.getParameterCount() != 2) {
                continue;
            }
            Mockito.when(method.invoke(cache, resource, IValueSetAccessor.class)).thenReturn(accessor);
            return;
        }
        throw new IllegalStateException("No 'getAccessor' method found on " + cache.getClass());
    }
}
