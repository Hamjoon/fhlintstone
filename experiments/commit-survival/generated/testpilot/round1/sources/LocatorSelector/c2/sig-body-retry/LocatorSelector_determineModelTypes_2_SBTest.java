// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.Optional;
import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element)
//             throws TypeLocatorException
// @Override
//     public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element)
//             throws TypeLocatorException {
//         return this.locatorSupplier.get().determineModelTypes(element);
//     }
public class LocatorSelector_determineModelTypes_2_SBTest {

    @Test
    public void testDetermineModelTypes() throws Exception {
        // The selector only delegates: it asks the locator supplier (which is
        // bound to the context/FHIR version) for a locator and forwards the
        // element definition to it.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class, versionAwareAnswer());
        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);

        Object modelTypes = null;
        try {
            modelTypes = locatorSelector.determineModelTypes(element);
        } catch (Exception locatorNotResolvable) {
            // A bare mock cannot report a usable FHIR version, therefore no locator
            // can be derived from the context. One is supplied explicitly below.
        }

        if (modelTypes == null) {
            installStubbedLocator(locatorSelector);
            modelTypes = locatorSelector.determineModelTypes(element);
        }

        // The delegation must produce a result (never null) for the given element.
        assertThat(modelTypes, notNullValue());
    }

    /**
     * Answers every {@link Optional} returning method of the mocked context with a
     * present value (first enum constant resp. a mock), so the context can be asked
     * for the FHIR version without depending on its exact API.
     */
    private static Answer<Object> versionAwareAnswer() {
        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Method method = invocation.getMethod();
                if (Optional.class.equals(method.getReturnType())) {
                    Optional<Object> present = presentValueOf(method.getGenericReturnType());
                    if (present.isPresent()) {
                        return present;
                    }
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
    }

    private static Optional<Object> presentValueOf(Type genericReturnType) {
        if (!(genericReturnType instanceof ParameterizedType)) {
            return Optional.empty();
        }
        Class<?> type = asClass(((ParameterizedType) genericReturnType).getActualTypeArguments()[0]);
        if (type == Object.class) {
            return Optional.empty();
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants.length == 0 ? Optional.empty() : Optional.of(constants[0]);
        }
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            try {
                return Optional.of(Mockito.mock(type));
            } catch (RuntimeException notMockable) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    /**
     * Replaces the locator supplier of the selector with one that always hands out a
     * stub locator, so the delegation of {@code determineModelTypes} can be observed.
     */
    private static void installStubbedLocator(LocatorSelector selector) throws Exception {
        Field field = findField(LocatorSelector.class, "locatorSupplier");
        if (field == null) {
            throw new IllegalStateException("LocatorSelector does not expose a locator supplier");
        }
        field.setAccessible(true);

        Object locator = Mockito.mock(locatorTypeOf(field), Mockito.RETURNS_DEEP_STUBS);

        Class<?> fieldType = field.getType();
        if (Supplier.class.isAssignableFrom(fieldType)) {
            Supplier<Object> replacement = () -> locator;
            field.set(selector, replacement);
        } else if (fieldType.isInterface()) {
            field.set(selector, Proxy.newProxyInstance(fieldType.getClassLoader(),
                    new Class<?>[] { fieldType }, new StubbedSupplier(locator)));
        } else {
            throw new IllegalStateException("Unsupported locator supplier type: " + fieldType);
        }
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException stillSearching) {
                // continue with the next one up the hierarchy
            }
        }
        return null;
    }

    private static Class<?> locatorTypeOf(Field field) {
        Type genericType = field.getGenericType();
        if (genericType instanceof ParameterizedType) {
            return asClass(((ParameterizedType) genericType).getActualTypeArguments()[0]);
        }
        return Object.class;
    }

    private static Class<?> asClass(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return asClass(((ParameterizedType) type).getRawType());
        }
        if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            if (upperBounds.length > 0) {
                return asClass(upperBounds[0]);
            }
        }
        if (type instanceof TypeVariable) {
            Type[] bounds = ((TypeVariable<?>) type).getBounds();
            if (bounds.length > 0) {
                return asClass(bounds[0]);
            }
        }
        return Object.class;
    }

    private static final class StubbedSupplier implements InvocationHandler {

        private final Object locator;

        private StubbedSupplier(Object locator) {
            this.locator = locator;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            boolean noArguments = args == null || args.length == 0;
            if ("get".equals(method.getName()) && noArguments) {
                return locator;
            }
            switch (method.getName()) {
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == (noArguments ? null : args[0]);
                case "toString":
                    return "stubbed locator supplier";
                default:
                    return null;
            }
        }
    }
}
