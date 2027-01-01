package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Verifies {@link ConceptPropertyComponentAccessorR4B#getCode()}, which wraps the code of the
 * underlying property into an {@link Optional}: present when {@code hasCode()} is {@code true},
 * empty otherwise.
 */
public class ConceptPropertyComponentAccessorR4B_getCode_1_SBUTest {

    private static final String CODE = "urn:oid:2.16.724.1.1#8867-4";

    @Test
    public void testGetCode() throws Exception {
        // Arrange: a property that does carry a code.
        final ConceptPropertyComponentAccessorR4B accessorWithCode = newAccessor(true, CODE);

        // Act
        final Optional<String> code = accessorWithCode.getCode();

        // Assert
        assertTrue("A property providing a code must report that code.", code.isPresent());
        assertThat(code, is(Optional.of(CODE)));
        assertEquals(CODE, code.get());

        // Arrange: a property that provides no code at all.
        final ConceptPropertyComponentAccessorR4B accessorWithoutCode = newAccessor(false, null);

        // Act
        final Optional<String> noCode = accessorWithoutCode.getCode();

        // Assert
        assertFalse("A property without a code must not report a code.", noCode.isPresent());
        assertEquals(Optional.empty(), noCode);
    }

    /**
     * Builds the accessor under test around a stubbed property whose {@code hasCode()} /
     * {@code getCode()} behaviour is controlled by the caller, so that both branches of
     * {@code getCode()} can be exercised.
     *
     * @param hasCode what the wrapped property reports for {@code hasCode()}
     * @param code    what the wrapped property returns for {@code getCode()}
     */
    private static ConceptPropertyComponentAccessorR4B newAccessor(final boolean hasCode, final String code)
            throws Exception {
        for (final Constructor<?> constructor : ConceptPropertyComponentAccessorR4B.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 0) {
                continue;
            }
            constructor.setAccessible(true);

            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = stubbedProperty(parameterTypes[i], hasCode, code);
            }
            return (ConceptPropertyComponentAccessorR4B) constructor.newInstance(arguments);
        }
        throw new IllegalStateException(
                "Unable to instantiate " + ConceptPropertyComponentAccessorR4B.class.getName());
    }

    private static Object stubbedProperty(final Class<?> type, final boolean hasCode, final String code) {
        final Answer<Object> answer = new Answer<Object>() {
            @Override
            public Object answer(final InvocationOnMock invocation) throws Throwable {
                final String method = invocation.getMethod().getName();
                if ("hasCode".equals(method)) {
                    return hasCode;
                }
                if ("getCode".equals(method)) {
                    return code;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
        return Mockito.mock(type, Mockito.withSettings().defaultAnswer(answer));
    }
}
