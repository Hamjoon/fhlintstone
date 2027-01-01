package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR4B_getCode_1_SBUTest {

    /**
     * The concrete component type is not visible inside this test class, therefore it is
     * resolved from the constructor of the class under test (the constructor that takes
     * the component and the accessor cache).
     */
    private static Constructor<?> accessorConstructor() {
        for (Constructor<?> constructor : ConceptReferenceComponentAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2
                    && (IAccessorCache.class.isAssignableFrom(parameterTypes[0])
                    || IAccessorCache.class.isAssignableFrom(parameterTypes[1]))) {
                try {
                    constructor.setAccessible(true);
                } catch (RuntimeException ignored) {
                    // not relevant for public constructors
                }
                return constructor;
            }
        }
        throw new IllegalStateException("No suitable constructor found in "
                + ConceptReferenceComponentAccessorR4B.class.getName());
    }

    private static Class<?> componentType() {
        Class<?>[] parameterTypes = accessorConstructor().getParameterTypes();
        return IAccessorCache.class.isAssignableFrom(parameterTypes[0]) ? parameterTypes[1] : parameterTypes[0];
    }

    private static ConceptReferenceComponentAccessorR4B newAccessor(Object component, IAccessorCache cache)
            throws Exception {
        Constructor<?> constructor = accessorConstructor();
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = IAccessorCache.class.isAssignableFrom(parameterTypes[0])
                ? new Object[]{cache, component}
                : new Object[]{component, cache};
        return (ConceptReferenceComponentAccessorR4B) constructor.newInstance(arguments);
    }

    private static Object newMockComponent() {
        return Mockito.mock(componentType());
    }

    private static void stubComponentMethod(Object component, String methodName, Object value) throws Exception {
        Method method;
        try {
            method = componentType().getMethod(methodName);
        } catch (NoSuchMethodException e) {
            // the component does not provide this method at all -> nothing to stub
            return;
        }
        Object returnValue = value;
        if (Optional.class.equals(method.getReturnType())) {
            returnValue = Optional.ofNullable(value);
        }
        Mockito.when(method.invoke(component)).thenReturn(returnValue);
    }

    @Test
    public void testGetCode() throws Exception {
        // given: a shared accessor cache and a component that does carry a code
        final var cache = Mockito.mock(IAccessorCache.class);

        final var codedComponent = newMockComponent();
        stubComponentMethod(codedComponent, "hasCode", true);
        stubComponentMethod(codedComponent, "getCode", "123456789");

        final var codedAccessor = newAccessor(codedComponent, cache);

        // when / then: the code of the component is handed out as optional value
        final var code = codedAccessor.getCode();
        assertThat(code.isPresent(), Matchers.is(true));
        assertThat(code, Matchers.equalTo(Optional.of("123456789")));
        assertThat(code.get(), Matchers.is("123456789"));

        // given: a component that does not carry any code at all
        final var codelessComponent = newMockComponent();
        stubComponentMethod(codelessComponent, "hasCode", false);

        final var codelessAccessor = newAccessor(codelessComponent, cache);

        // when / then: an empty optional is returned instead of a code
        final var missingCode = codelessAccessor.getCode();
        assertThat(missingCode.isPresent(), Matchers.is(false));
        assertThat(missingCode, Matchers.equalTo(Optional.empty()));
    }
}
