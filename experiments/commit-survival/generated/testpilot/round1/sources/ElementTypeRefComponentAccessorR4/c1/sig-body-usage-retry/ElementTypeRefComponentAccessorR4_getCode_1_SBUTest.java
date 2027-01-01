package de.fhlintstone.accessors.model;

import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ElementTypeRefComponentAccessorR4_getCode_1_SBUTest {

    private static final String TYPE_CODE = "http://hl7.org/fhir/resource-types#Patient";

    @Test
    public void testGetCode() throws Exception {
        // given a type ref component that provides a code
        final ElementTypeRefComponentAccessorR4 accessor = newAccessor(true, TYPE_CODE);

        // when the code is requested
        final Optional<String> code = accessor.getCode();

        // then the code of the wrapped component is returned
        assertTrue(code.isPresent());
        assertThat(code.get(), equalTo(TYPE_CODE));

        // and given a type ref component that provides no code at all
        final ElementTypeRefComponentAccessorR4 accessorWithoutCode = newAccessor(false, null);

        // when the code is requested
        final Optional<String> codeWithoutCode = accessorWithoutCode.getCode();

        // then no code is reported
        assertFalse(codeWithoutCode.isPresent());
    }

    /**
     * Builds the accessor under test with a stubbed type ref component.
     */
    private static ElementTypeRefComponentAccessorR4 newAccessor(final boolean hasCode, final String code) throws Exception {
        final Constructor<?> constructor = findConstructor();
        constructor.setAccessible(true);

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = isTypeRefComponent(parameterTypes[i])
                    ? Mockito.mock(parameterTypes[i], new CodeAnswer(hasCode, code))
                    : Mockito.mock(parameterTypes[i]);
        }

        return (ElementTypeRefComponentAccessorR4) constructor.newInstance(arguments);
    }

    private static Constructor<?> findConstructor() {
        final Constructor<?>[] constructors = ElementTypeRefComponentAccessorR4.class.getDeclaredConstructors();

        return Arrays.stream(constructors)
                .filter(constructor -> Arrays.stream(constructor.getParameterTypes())
                        .anyMatch(ElementTypeRefComponentAccessorR4_getCode_1_SBUTest::isTypeRefComponent))
                .min(Comparator.comparingInt((Constructor<?> constructor) -> constructor.getParameterCount()))
                .orElse(constructors[0]);
    }

    private static boolean isTypeRefComponent(final Class<?> type) {
        return declaresMethod(type, "hasCode") && declaresMethod(type, "getCode");
    }

    private static boolean declaresMethod(final Class<?> type, final String name) {
        return Arrays.stream(type.getMethods()).anyMatch(method -> method.getName().equals(name));
    }

    /**
     * Answers {@code hasCode()} / {@code getCode()} of the wrapped type ref component.
     */
    private static final class CodeAnswer implements Answer<Object> {

        private final boolean hasCode;
        private final String code;

        private CodeAnswer(final boolean hasCode, final String code) {
            this.hasCode = hasCode;
            this.code = code;
        }

        @Override
        public Object answer(final InvocationOnMock invocation) throws Throwable {
            final String methodName = invocation.getMethod().getName();
            if ("hasCode".equals(methodName)) {
                return Boolean.valueOf(this.hasCode);
            }
            if ("getCode".equals(methodName)) {
                return this.code;
            }
            try {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            } catch (final Throwable throwable) {
                throw throwable;
            }
        }
    }
}
