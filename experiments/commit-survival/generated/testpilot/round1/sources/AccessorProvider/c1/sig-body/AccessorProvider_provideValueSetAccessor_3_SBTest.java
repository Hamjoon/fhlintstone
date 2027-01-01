package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class AccessorProvider_provideValueSetAccessor_3_SBTest {

    @Test
    public void testProvideValueSetAccessor() throws Exception {
        // ------------------------------------------------------------------
        // arrange
        // ------------------------------------------------------------------

        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        // The FHIR version enum is read from the signature of
        // IContextProvider#getFhirVersion() so that this test stays
        // independent of the concrete enum type used by the production code.
        Type versionType = IContextProvider.class.getMethod("getFhirVersion").getGenericReturnType();
        Class<?> fhirVersionClass = (Class<?>) ((ParameterizedType) versionType).getActualTypeArguments()[0];
        Object fhirVersionR4 = Enum.valueOf(fhirVersionClass.asSubclass(Enum.class), "R4");
        Mockito.when(contextProvider.getFhirVersion()).thenReturn((Optional) Optional.of(fhirVersionR4));

        // The cache handing out the accessors is mocked as well. Its type is
        // taken from the declaration of the cache supplier field.
        Field cacheSupplierField = AccessorProvider.class.getDeclaredField("cacheSupplier");
        Type cacheType = ((ParameterizedType) cacheSupplierField.getGenericType()).getActualTypeArguments()[0];
        if (cacheType instanceof WildcardType) {
            cacheType = ((WildcardType) cacheType).getUpperBounds()[0];
        }
        Class<?> cacheClass = (Class<?>) cacheType;

        Object cache = Mockito.mock(cacheClass);
        IValueSetAccessor expectedAccessor = Mockito.mock(IValueSetAccessor.class);

        Method getAccessor = null;
        for (Method candidate : cacheClass.getMethods()) {
            if ("getAccessor".equals(candidate.getName()) && candidate.getParameterCount() == 2) {
                getAccessor = candidate;
                break;
            }
        }
        assertNotNull("The accessor cache is expected to offer a getAccessor(..) method", getAccessor);

        ValueSet resource = new ValueSet();
        Mockito.when(getAccessor.invoke(cache, resource, IValueSetAccessor.class)).thenReturn(expectedAccessor);

        Object supplier = Mockito.mock(cacheSupplierField.getType());
        @SuppressWarnings("unchecked")
        Supplier<Object> cacheSupplier = (Supplier<Object>) supplier;
        Mockito.when(cacheSupplier.get()).thenReturn(cache);

        // Create the provider with the mocked collaborators, no matter which
        // constructor signature the production code offers.
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : AccessorProvider.class.getDeclaredConstructors()) {
            if (constructor == null || candidate.getParameterCount() < constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        assertNotNull(constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (parameterTypes[i].isInstance(contextProvider)) {
                arguments[i] = contextProvider;
            } else if (Supplier.class.isAssignableFrom(parameterTypes[i])) {
                arguments[i] = cacheSupplier;
            } else if (parameterTypes[i].isInterface()) {
                arguments[i] = Mockito.mock(parameterTypes[i]);
            }
        }
        AccessorProvider provider = (AccessorProvider) constructor.newInstance(arguments);

        // Wire the collaborators as well, in case the provider relies on
        // field injection instead of constructor injection.
        Field contextProviderField = AccessorProvider.class.getDeclaredField("contextProvider");
        contextProviderField.setAccessible(true);
        try {
            contextProviderField.set(provider, contextProvider);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // already supplied through the constructor
        }
        cacheSupplierField.setAccessible(true);
        try {
            cacheSupplierField.set(provider, cacheSupplier);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // already supplied through the constructor
        }

        // ------------------------------------------------------------------
        // act
        // ------------------------------------------------------------------

        IValueSetAccessor actualAccessor = provider.provideValueSetAccessor(resource);

        // ------------------------------------------------------------------
        // assert
        // ------------------------------------------------------------------

        assertThat(actualAccessor, Matchers.notNullValue());
        assertThat(actualAccessor, Matchers.sameInstance(expectedAccessor));
        Mockito.verify(cacheSupplier, Mockito.atLeastOnce()).get();

        // A resource that does not match the current FHIR version is rejected.
        try {
            provider.provideValueSetAccessor(new org.hl7.fhir.r4.model.CodeSystem());
            fail("An IllegalArgumentException was expected for a resource of the wrong type");
        } catch (IllegalArgumentException expected) {
            assertThat(expected.getMessage(), Matchers.containsString("org.hl7.fhir.r4.model.ValueSet"));
        }
    }
}
