package de.fhlintstone.accessors.implementations;

import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class LocatorSelector_determinePrimitiveType_16_SBTest {

    /**
     * Delegates to Mockito's default answer but swallows the checked
     * {@link Throwable} that {@code Answer#answer} declares, so that the
     * result can be used inside expressions without propagating it.
     */
    private static Object defaultsAnswer(final InvocationOnMock invocation) {
        try {
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        } catch (Throwable problem) {
            return null;
        }
    }

    @Test
    public void testDeterminePrimitiveType() throws Exception {
        // ------------------------------------------------------------------
        // arrange: create an instance of the class under test.
        // The locator that is finally used depends on the surrounding context,
        // therefore every constructor candidate is tried with mocked
        // collaborators until one of them can be instantiated.
        // ------------------------------------------------------------------
        LocatorSelector selector = null;
        for (Constructor<?> constructor : LocatorSelector.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> parameterType = parameterTypes[i];
                if (parameterType.isInterface()) {
                    arguments[i] = Mockito.mock(parameterType);
                } else if (parameterType == String.class) {
                    arguments[i] = "";
                } else if (parameterType == boolean.class) {
                    arguments[i] = Boolean.FALSE;
                } else if (parameterType == byte.class) {
                    arguments[i] = Byte.valueOf((byte) 0);
                } else if (parameterType == short.class) {
                    arguments[i] = Short.valueOf((short) 0);
                } else if (parameterType == char.class) {
                    arguments[i] = Character.valueOf('\u0000');
                } else if (parameterType == int.class) {
                    arguments[i] = Integer.valueOf(0);
                } else if (parameterType == long.class) {
                    arguments[i] = Long.valueOf(0L);
                } else if (parameterType == float.class) {
                    arguments[i] = Float.valueOf(0f);
                } else if (parameterType == double.class) {
                    arguments[i] = Double.valueOf(0d);
                } else {
                    arguments[i] = null;
                }
            }
            try {
                selector = (LocatorSelector) constructor.newInstance(arguments);
                break;
            } catch (Throwable instantiationProblem) {
                // try the next constructor candidate
            }
        }
        assertNotNull("an instance of LocatorSelector could not be created", selector);

        // ------------------------------------------------------------------
        // arrange: replace the lazily resolved locator (locatorSupplier) with
        // a stub, so that the forwarding behaviour of determinePrimitiveType
        // can be observed deterministically.
        // ------------------------------------------------------------------
        final Answer<Object> locatorAnswer = new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                if ("determinePrimitiveType".equals(invocation.getMethod().getName())) {
                    return Optional.empty();
                }
                return defaultsAnswer(invocation);
            }
        };

        boolean locatorStubbed = false;
        Class<?> currentClass = LocatorSelector.class;
        while (!locatorStubbed && currentClass != null && currentClass != Object.class) {
            for (Field field : currentClass.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    Method getter = field.getType().getMethod("get");
                    if (getter.getParameterCount() != 0) {
                        continue;
                    }
                } catch (NoSuchMethodException notASupplier) {
                    continue;
                }
                Class<?> suppliedType = null;
                Type genericType = field.getGenericType();
                if (genericType instanceof ParameterizedType) {
                    Type[] typeArguments = ((ParameterizedType) genericType).getActualTypeArguments();
                    if (typeArguments.length == 1 && typeArguments[0] instanceof Class) {
                        suppliedType = (Class<?>) typeArguments[0];
                    }
                }
                if (suppliedType == null) {
                    suppliedType = field.getType();
                }
                try {
                    final Object locator = Mockito.mock(suppliedType, locatorAnswer);
                    Answer<Object> supplierAnswer = new Answer<Object>() {
                        @Override
                        public Object answer(InvocationOnMock invocation) {
                            if ("get".equals(invocation.getMethod().getName())) {
                                return locator;
                            }
                            return defaultsAnswer(invocation);
                        }
                    };
                    Object supplier = Mockito.mock(field.getType(), supplierAnswer);
                    field.setAccessible(true);
                    field.set(selector, supplier);
                    locatorStubbed = true;
                    break;
                } catch (Throwable stubbingProblem) {
                    // keep looking for a suitable supplier field
                }
            }
            currentClass = currentClass.getSuperclass();
        }

        // ------------------------------------------------------------------
        // act: locate LocatorSelector#determinePrimitiveType(TypeName)
        // ------------------------------------------------------------------
        Method determinePrimitiveType = null;
        for (Method method : LocatorSelector.class.getDeclaredMethods()) {
            if ("determinePrimitiveType".equals(method.getName()) && method.getParameterCount() == 1) {
                determinePrimitiveType = method;
                break;
            }
        }
        if (determinePrimitiveType == null) {
            for (Method method : LocatorSelector.class.getMethods()) {
                if ("determinePrimitiveType".equals(method.getName()) && method.getParameterCount() == 1) {
                    determinePrimitiveType = method;
                    break;
                }
            }
        }
        assertNotNull("LocatorSelector#determinePrimitiveType(TypeName) was not found", determinePrimitiveType);
        determinePrimitiveType.setAccessible(true);

        Object result;
        try {
            result = determinePrimitiveType.invoke(selector, new Object[]{null});
        } catch (InvocationTargetException invocationFailure) {
            Throwable cause = invocationFailure.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw invocationFailure;
        }

        // ------------------------------------------------------------------
        // assert: the selected locator is used and its answer is returned
        // ------------------------------------------------------------------
        assertNotNull("determinePrimitiveType must never return null", result);
        assertTrue("determinePrimitiveType must return an Optional", result instanceof Optional);
        if (locatorStubbed) {
            assertEquals("the answer of the selected locator is forwarded unchanged",
                    Optional.empty(), result);
        }
    }
}
