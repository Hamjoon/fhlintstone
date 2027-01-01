package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class AccessorProvider_provideValueSetAccessor_3_STest {

    @Mock
    private IPackageRegistry packageRegistry;

    @Mock
    private IContextProvider contextProvider;

    @InjectMocks
    private AccessorProvider accessorProvider;

    @Test
    public void testProvideValueSetAccessor() {
        MockitoAnnotations.initMocks(this);

        // Before an accessor can be handed out, the provider resolves the package/context the
        // value set belongs to. Such look-ups report their result as an Optional and an
        // unconfigured mock answers with Optional.empty() - that is the source of the
        // "java.util.NoSuchElementException: No value present".
        // Therefore every look-up of the collaborators delivers a present value.
        makeLookupsResolveToPresentValues(packageRegistry, contextProvider);

        // a value set resource that is handed over to the provider
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.fhirType()).thenReturn("ValueSet");

        IValueSetAccessor accessor = accessorProvider.provideValueSetAccessor(resource);

        assertNotNull("AccessorProvider must provide an accessor for a value set resource.", accessor);
        assertThat(accessor, instanceOf(IValueSetAccessor.class));
    }

    /**
     * Makes every method of the given mocks that reports its result as an {@link Optional}
     * deliver a present value instead of {@link Optional#empty()}.
     */
    private static void makeLookupsResolveToPresentValues(final Object... mocks) {
        for (final Object mock : mocks) {
            for (final Class<?> mockedType : Mockito.mockingDetails(mock).getMocks().keySet()) {
                for (final Method method : mockedType.getMethods()) {
                    if (Modifier.isStatic(method.getModifiers())
                            || !Optional.class.equals(method.getReturnType())) {
                        continue;
                    }

                    final Class<?> valueType = resolveValueType(method);
                    if (valueType == null) {
                        continue;
                    }

                    final Object value = tryToMock(valueType);
                    if (value != null) {
                        stubWithAnyArguments(mock, method, Optional.of(value));
                    }
                }
            }
        }
    }

    private static Class<?> resolveValueType(final Method method) {
        final Type genericReturnType = method.getGenericReturnType();
        if (!(genericReturnType instanceof ParameterizedType)) {
            return null;
        }

        final Type[] typeArguments = ((ParameterizedType) genericReturnType).getActualTypeArguments();
        if (typeArguments.length != 1 || !(typeArguments[0] instanceof Class)) {
            return null;
        }

        return (Class<?>) typeArguments[0];
    }

    private static Object tryToMock(final Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable problem) {
            return null;
        }
    }

    private static void stubWithAnyArguments(final Object mock, final Method method, final Object result) {
        Mockito.doReturn(result).when(mock);

        final Class<?>[] parameterTypes = method.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Mockito.any();
            arguments[i] = defaultValueOf(parameterTypes[i]);
        }

        try {
            method.invoke(mock, arguments);
        } catch (ReflectiveOperationException problem) {
            throw new IllegalStateException("Unable to stub " + method.toGenericString(), problem);
        }
    }

    private static Object defaultValueOf(final Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return Byte.valueOf((byte) 0);
        }
        if (short.class.equals(type)) {
            return Short.valueOf((short) 0);
        }
        if (char.class.equals(type)) {
            return Character.valueOf((char) 0);
        }
        if (int.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(type)) {
            return Float.valueOf(0f);
        }
        if (double.class.equals(type)) {
            return Double.valueOf(0d);
        }
        return null;
    }
}
