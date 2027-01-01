package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class AccessorProvider_provideCodeSystemAccessor_5_STest {

    @Mock
    private IContextProvider contextProvider;

    @Mock
    private IPackageRegistry packageRegistry;

    @InjectMocks
    private AccessorProvider accessorProvider;

    /**
     * The plain Mockito mocks handed to {@link AccessorProvider} answer every call with the
     * framework defaults - which means every {@link Optional} returning lookup comes back as
     * {@link Optional#empty()}.  As soon as the provider dereferences such a lookup with
     * {@code Optional#get()} the call blows up with
     * {@code java.util.NoSuchElementException: No value present}.
     *
     * Therefore both collaborators are replaced by mocks that always hand back a usable value
     * (a mock for the optional content, a deep mock for plain object returns) so that
     * {@code provideCodeSystemAccessor(...)} can build the requested accessor.
     */
    @Before
    public void replaceCollaboratorsByOptionalAwareMocks() {
        replaceDependency(IContextProvider.class);
        replaceDependency(IPackageRegistry.class);
    }

    @Test
    public void testProvideCodeSystemAccessor() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://example.org/fhir/CodeSystem/test-code-system");
        codeSystem.setName("TestCodeSystem");

        ICodeSystemAccessor accessor = accessorProvider.provideCodeSystemAccessor(codeSystem);

        assertThat("provideCodeSystemAccessor(...) must return an accessor for the given resource.",
                accessor, Matchers.notNullValue());
        assertThat(accessor, Matchers.instanceOf(ICodeSystemAccessor.class));
    }

    private void replaceDependency(Class<?> dependencyType) {
        if (accessorProvider == null) {
            return;
        }
        Object replacement = Mockito.mock(dependencyType, new OptionalAwareAnswer());
        for (Class<?> owner = accessorProvider.getClass(); owner != null && owner != Object.class; owner = owner.getSuperclass()) {
            for (Field field : owner.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!dependencyType.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(accessorProvider, replacement);
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // keep whatever @InjectMocks has wired in - nothing else is possible here
                }
            }
        }
    }

    /**
     * Default answer that never returns an empty {@link Optional} and never returns {@code null}
     * for a mockable return type.
     */
    public static class OptionalAwareAnswer implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) {
            Type returnType = invocation.getMethod().getGenericReturnType();
            if (returnType instanceof ParameterizedType
                    && Optional.class.equals(((ParameterizedType) returnType).getRawType())) {
                Object value = createValue(((ParameterizedType) returnType).getActualTypeArguments()[0]);
                return value == null ? Optional.empty() : Optional.of(value);
            }
            return createValue(returnType);
        }

        private Object createValue(Type type) {
            Class<?> raw = rawType(type);
            if (raw == null || raw == void.class || raw == Void.class) {
                return null;
            }
            if (raw.isPrimitive()) {
                return primitiveDefault(raw);
            }
            if (raw == String.class) {
                return "";
            }
            if (raw == Boolean.class) {
                return Boolean.FALSE;
            }
            if (raw == Character.class) {
                return Character.valueOf('\0');
            }
            if (raw == Byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (raw == Short.class) {
                return Short.valueOf((short) 0);
            }
            if (raw == Integer.class) {
                return Integer.valueOf(0);
            }
            if (raw == Long.class) {
                return Long.valueOf(0L);
            }
            if (raw == Float.class) {
                return Float.valueOf(0f);
            }
            if (raw == Double.class) {
                return Double.valueOf(0d);
            }
            if (raw == BigDecimal.class) {
                return BigDecimal.ZERO;
            }
            if (raw == BigInteger.class) {
                return BigInteger.ZERO;
            }
            if (raw == Optional.class) {
                return Optional.empty();
            }
            if (raw.isArray()) {
                return java.lang.reflect.Array.newInstance(raw.getComponentType(), 0);
            }
            if (raw.isEnum()) {
                Object[] constants = raw.getEnumConstants();
                return (constants == null || constants.length == 0) ? null : constants[0];
            }
            try {
                return Mockito.mock(raw, Mockito.withSettings().defaultAnswer(this));
            } catch (Throwable ignored) {
                return null;
            }
        }

        private static Class<?> rawType(Type type) {
            if (type instanceof Class) {
                return (Class<?>) type;
            }
            if (type instanceof ParameterizedType) {
                return rawType(((ParameterizedType) type).getRawType());
            }
            if (type instanceof GenericArrayType) {
                Class<?> component = rawType(((GenericArrayType) type).getGenericComponentType());
                return component == null ? null : java.lang.reflect.Array.newInstance(component, 0).getClass();
            }
            if (type instanceof WildcardType) {
                Type[] upperBounds = ((WildcardType) type).getUpperBounds();
                return upperBounds.length == 0 ? Object.class : rawType(upperBounds[0]);
            }
            return Object.class;
        }

        private static Object primitiveDefault(Class<?> primitive) {
            if (primitive == boolean.class) {
                return Boolean.FALSE;
            }
            if (primitive == byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (primitive == short.class) {
                return Short.valueOf((short) 0);
            }
            if (primitive == int.class) {
                return Integer.valueOf(0);
            }
            if (primitive == long.class) {
                return Long.valueOf(0L);
            }
            if (primitive == float.class) {
                return Float.valueOf(0f);
            }
            if (primitive == double.class) {
                return Double.valueOf(0d);
            }
            if (primitive == char.class) {
                return Character.valueOf('\0');
            }
            return null;
        }
    }
}
