// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicInteger;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import static org.junit.Assert.*;

/**
 * Tests {@link PropertyAccessorR4#hasValues()}.
 *
 * <p>The wrapped property type is resolved reflectively so that this test does not
 * depend on the (possibly nested / relocated) simple name of the property type.</p>
 */
public class PropertyAccessorR4_hasValues_7_SBTest {

    private static final String HAS_VALUES = "hasValues";

    /**
     * An {@link Answer} that reports a fixed "hasValues()" result and counts how often
     * the wrapped property has been asked for it.
     */
    private static class HasValuesAnswer implements Answer<Object> {

        private final boolean valuesPresent;
        private final AtomicInteger calls = new AtomicInteger();

        HasValuesAnswer(boolean valuesPresent) {
            this.valuesPresent = valuesPresent;
        }

        int calls() {
            return calls.get();
        }

        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();
            if (HAS_VALUES.equals(method.getName()) && method.getReturnType() == boolean.class) {
                calls.incrementAndGet();
                return Boolean.valueOf(valuesPresent);
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }
    }

    @Test
    public void testHasValues() throws Exception {
        Constructor<?> ctor = propertyConstructor();
        Class<?> propertyType = ctor.getParameterTypes()[0];

        // A property that reports values -> the accessor must report values as well.
        HasValuesAnswer presentAnswer = new HasValuesAnswer(true);
        Object presentProperty = Mockito.mock(propertyType, presentAnswer);
        Object presentAccessor = ctor.newInstance(presentProperty);

        assertTrue("hasValues() should delegate 'true' from the wrapped property",
                invokeHasValues(presentAccessor));
        assertTrue("the wrapped property must be asked for its values",
                presentAnswer.calls() > 0);

        // A property without values -> the accessor must report no values.
        HasValuesAnswer emptyAnswer = new HasValuesAnswer(false);
        Object emptyProperty = Mockito.mock(propertyType, emptyAnswer);
        Object emptyAccessor = ctor.newInstance(emptyProperty);

        assertFalse("hasValues() should delegate 'false' from the wrapped property",
                invokeHasValues(emptyAccessor));
        assertTrue("the wrapped property must be asked for its values",
                emptyAnswer.calls() > 0);

        // The result always mirrors the wrapped property exactly.
        assertEquals("both properties must have been queried exactly once",
                Integer.valueOf(1), Integer.valueOf(presentAnswer.calls()));
        assertEquals("both properties must have been queried exactly once",
                Integer.valueOf(1), Integer.valueOf(emptyAnswer.calls()));
    }

    /** Finds the constructor that receives the wrapped property. */
    private static Constructor<?> propertyConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : PropertyAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] params = candidate.getParameterTypes();
            if (params.length != 1) {
                continue;
            }
            candidate.setAccessible(true);
            if (declaresHasValues(params[0])) {
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        if (fallback != null) {
            return fallback;
        }
        throw new IllegalStateException("PropertyAccessorR4 exposes no usable constructor");
    }

    private static boolean declaresHasValues(Class<?> type) {
        for (Method method : type.getMethods()) {
            if (HAS_VALUES.equals(method.getName()) && method.getReturnType() == boolean.class) {
                return true;
            }
        }
        return false;
    }

    private static boolean invokeHasValues(Object accessor) throws Exception {
        Method method = PropertyAccessorR4.class.getMethod(HAS_VALUES);
        Object result = method.invoke(accessor);
        assertNotNull("hasValues() must not return null", result);
        return ((Boolean) result).booleanValue();
    }
}
