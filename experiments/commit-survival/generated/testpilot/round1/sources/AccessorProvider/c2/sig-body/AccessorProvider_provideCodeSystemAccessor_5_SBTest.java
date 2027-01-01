package de.fhlintstone.accessors;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.process.IContextProvider;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import ca.uhn.fhir.context.FhirVersionEnum;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.fail;

public class AccessorProvider_provideCodeSystemAccessor_5_SBTest {

    @Test
    public void testProvideCodeSystemAccessor() throws Exception {
        // given
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        Mockito.when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));

        CodeSystem codeSystem = new CodeSystem();

        ICodeSystemAccessor expectedAccessor = Mockito.mock(ICodeSystemAccessor.class);

        AccessorProvider provider = newAccessorProvider(contextProvider, expectedAccessor);

        // when
        ICodeSystemAccessor actualAccessor = provider.provideCodeSystemAccessor(codeSystem);

        // then
        assertThat(actualAccessor, sameInstance(expectedAccessor));
        Mockito.verify(contextProvider).getFhirVersion();

        // and a resource that is no code system is rejected
        ValueSet valueSet = new ValueSet();
        try {
            provider.provideCodeSystemAccessor(valueSet);
            fail("Expected an IllegalArgumentException, because a ValueSet is no CodeSystem.");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString(ValueSet.class.getCanonicalName()));
        }
    }

    /**
     * Creates an {@link AccessorProvider} whose collaborators (context provider and cache supplier)
     * are replaced by test doubles.
     */
    private static AccessorProvider newAccessorProvider(IContextProvider contextProvider, Object accessor) throws Exception {
        AccessorProvider provider = instantiate(contextProvider, accessor);
        injectCollaborators(provider, contextProvider, accessor);
        return provider;
    }

    private static AccessorProvider instantiate(IContextProvider contextProvider, Object accessor) {
        Constructor<?> constructor = shortestConstructor();
        if (constructor != null) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = argumentFor(parameterTypes[i], contextProvider, accessor);
            }
            try {
                return (AccessorProvider) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException e) {
                // fall through to the mock based instantiation below
            }
        }
        return Mockito.mock(AccessorProvider.class,
                Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
    }

    private static Constructor<?> shortestConstructor() {
        Constructor<?> result = null;
        for (Constructor<?> constructor : AccessorProvider.class.getDeclaredConstructors()) {
            if (result == null || constructor.getParameterCount() < result.getParameterCount()) {
                result = constructor;
            }
        }
        return result;
    }

    private static Object argumentFor(Class<?> parameterType, IContextProvider contextProvider, Object accessor) {
        if (IContextProvider.class.isAssignableFrom(parameterType)) {
            return contextProvider;
        }
        if (parameterType.isPrimitive()) {
            return defaultValue(parameterType);
        }
        Method getter = findMethod(parameterType, "get", 0);
        if (getter != null && !getter.getReturnType().isPrimitive()) {
            return mockReturning(parameterType, mockReturning(getter.getReturnType(), accessor));
        }
        try {
            return Mockito.mock(parameterType);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static Object defaultValue(Class<?> primitiveType) {
        if (primitiveType == boolean.class) {
            return Boolean.FALSE;
        }
        if (primitiveType == byte.class) {
            return (byte) 0;
        }
        if (primitiveType == short.class) {
            return (short) 0;
        }
        if (primitiveType == char.class) {
            return (char) 0;
        }
        if (primitiveType == int.class) {
            return 0;
        }
        if (primitiveType == long.class) {
            return 0L;
        }
        if (primitiveType == float.class) {
            return 0f;
        }
        return 0d;
    }

    private static void injectCollaborators(Object target, IContextProvider contextProvider, Object accessor) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                Class<?> fieldType = rawType(field.getGenericType());
                try {
                    field.setAccessible(true);
                    if (IContextProvider.class.isAssignableFrom(fieldType)) {
                        field.set(target, contextProvider);
                        continue;
                    }
                    Method getter = findMethod(fieldType, "get", 0);
                    if (getter != null && !getter.getReturnType().isPrimitive()) {
                        Object supplier = mockReturning(fieldType, mockReturning(getter.getReturnType(), accessor));
                        if (supplier != null) {
                            field.set(target, supplier);
                        }
                    }
                } catch (ReflectiveOperationException | RuntimeException e) {
                    // the field cannot be replaced, the test fails if it is really required
                }
            }
        }
    }

    /**
     * Creates a mock of {@code type} in which every method call returns {@code result}.
     */
    private static Object mockReturning(Class<?> type, final Object result) {
        Answer<Object> answer = new Answer<Object>() {
            @Override
            public Object answer(org.mockito.invocation.InvocationOnMock invocation) {
                String methodName = invocation.getMethod().getName();
                if ("hashCode".equals(methodName)) {
                    return System.identityHashCode(invocation.getMock());
                }
                if ("equals".equals(methodName)) {
                    Object[] arguments = invocation.getArguments();
                    return arguments.length == 1 && invocation.getMock() == arguments[0];
                }
                if ("toString".equals(methodName)) {
                    return "Mock<" + type.getSimpleName() + ">";
                }
                return result;
            }
        };
        try {
            return Mockito.mock(type, answer);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static Method findMethod(Class<?> type, String name, int parameterCount) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == parameterCount) {
                return method;
            }
        }
        return null;
    }

    private static Class<?> rawType(Type type) {
        if (type instanceof ParameterizedType) {
            return rawType(((ParameterizedType) type).getRawType());
        }
        if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            if (upperBounds.length > 0) {
                return rawType(upperBounds[0]);
            }
            return Object.class;
        }
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        return Object.class;
    }
}
