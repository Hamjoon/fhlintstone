// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.IValueSetAccessor;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.AccessorProvider
// public IValueSetAccessor provideValueSetAccessor(IBaseResource resource)
public class AccessorProvider_provideValueSetAccessor_3_STest {

    @Test
    public void testProvideValueSetAccessor() throws Exception {
        // given: a (mocked) FHIR resource that should be wrapped by an accessor
        IBaseResource resource = Mockito.mock(IBaseResource.class);

        // the provider needs collaborators (IContextProvider, IPackageRegistry);
        // they are built reflectively so the test does not depend on their exact packages
        AccessorProvider provider = newProvider();
        assertNotNull("the provider must be created", provider);

        // when: the value set accessor is requested for that resource
        IValueSetAccessor accessor = provider.provideValueSetAccessor(resource);

        // then: a non-null accessor of the expected type is returned
        assertThat("provideValueSetAccessor must not return null",
                accessor, Matchers.notNullValue());
        assertThat("provideValueSetAccessor must return an IValueSetAccessor",
                accessor, Matchers.instanceOf(IValueSetAccessor.class));

        // and: the provider stays usable, i.e. it does not consume or alter the resource
        Mockito.verify(resource, Mockito.never()).getId();
        assertNotNull("the provider must remain usable", provider);
    }

    private static AccessorProvider newProvider() throws Exception {
        Constructor<?> ctor = widestPublicConstructor(AccessorProvider.class);
        Class<?>[] paramTypes = ctor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            args[i] = mockOrNull(paramTypes[i]);
        }
        ctor.setAccessible(true);
        return (AccessorProvider) ctor.newInstance(args);
    }

    private static Constructor<?> widestPublicConstructor(Class<?> type) {
        Constructor<?> chosen = null;
        for (Constructor<?> candidate : type.getConstructors()) {
            if (chosen == null || candidate.getParameterCount() > chosen.getParameterCount()) {
                chosen = candidate;
            }
        }
        if (chosen == null) {
            throw new IllegalStateException("No public constructor found for " + type.getName());
        }
        return chosen;
    }

    private static Object mockOrNull(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable t) {
            return null;
        }
    }
}
