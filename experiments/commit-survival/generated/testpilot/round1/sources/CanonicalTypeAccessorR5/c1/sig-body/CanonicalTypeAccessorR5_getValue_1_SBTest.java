package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

public class CanonicalTypeAccessorR5_getValue_1_SBTest {

    private static final String CANONICAL_URL = "http://example.com/fhir/StructureDefinition/example";

    @Test
    public void testGetValue() throws Exception {
        // given: the accessor wraps a canonical type that actually carries a value
        CanonicalTypeAccessorR5 accessor = accessorWrapping(stubbedCanonicalType(CANONICAL_URL));

        // when
        Optional<String> value = accessor.getValue();

        // then
        assertTrue("getValue() has to return a present optional", value.isPresent());
        assertEquals(CANONICAL_URL, value.get());
        assertThat(value, Matchers.equalTo(Optional.of(CANONICAL_URL)));

        // and: a canonical type without a value is mapped to an empty optional
        CanonicalTypeAccessorR5 emptyAccessor = accessorWrapping(stubbedCanonicalType(null));
        assertThat(emptyAccessor.getValue(), Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Creates an accessor instance (real implementation, no constructor side effects) whose
     * {@code canonicalType} field is replaced by the given stub.
     */
    private static CanonicalTypeAccessorR5 accessorWrapping(final Object canonicalType) throws Exception {
        CanonicalTypeAccessorR5 accessor =
                Mockito.mock(CanonicalTypeAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        Field field = findField(CanonicalTypeAccessorR5.class, "canonicalType");
        field.setAccessible(true);
        field.set(accessor, canonicalType);
        return accessor;
    }

    /**
     * Stub of the declared type of the {@code canonicalType} field:
     * {@code hasValue()} reports whether a value exists, {@code getValue()} returns it.
     */
    private static Object stubbedCanonicalType(final String value) throws Exception {
        Class<?> canonicalTypeClass = findField(CanonicalTypeAccessorR5.class, "canonicalType").getType();
        return Mockito.mock(canonicalTypeClass, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                Method method = invocation.getMethod();
                if (method.getDeclaringClass() == Object.class) {
                    return objectMethodResult(method, invocation);
                }
                if ("hasValue".equals(method.getName())) {
                    return Boolean.valueOf(value != null);
                }
                if ("getValue".equals(method.getName())) {
                    return value;
                }
                return null;
            }
        });
    }

    private static Object objectMethodResult(Method method, InvocationOnMock invocation) {
        String name = method.getName();
        if ("toString".equals(name)) {
            return "CanonicalTypeStub";
        }
        if ("hashCode".equals(name)) {
            return Integer.valueOf(System.identityHashCode(invocation.getMock()));
        }
        if ("equals".equals(name)) {
            return Boolean.valueOf(invocation.getMock() == invocation.getArguments()[0]);
        }
        return null;
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignore) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
