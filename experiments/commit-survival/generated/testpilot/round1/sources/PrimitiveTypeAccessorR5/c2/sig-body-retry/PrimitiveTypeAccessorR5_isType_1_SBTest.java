// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.IntegerType;
import org.hl7.fhir.r5.model.StringType;

public class PrimitiveTypeAccessorR5_isType_1_SBTest {

    /**
     * Creates an accessor instance. The production constructor requires an
     * {@code IAccessorCache} plus the primitive type, therefore the cache is
     * created reflectively (dynamic proxy / no-arg instance) so that this test
     * does not depend on the concrete cache implementation.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static PrimitiveTypeAccessorR5 newAccessor(Object primitiveType) {
        List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(PrimitiveTypeAccessorR5.class.getDeclaredConstructors()));
        constructors.sort(Comparator.comparingInt(Constructor::getParameterCount).reversed());

        RuntimeException lastError = null;
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
            } catch (RuntimeException ignored) {
                // continue, setAccessible is optional
            }

            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                if (i == parameterTypes.length - 1
                        && parameterTypes[i].isAssignableFrom(primitiveType.getClass())) {
                    arguments[i] = primitiveType;
                } else {
                    arguments[i] = createStub(parameterTypes[i]);
                }
            }

            try {
                return (PrimitiveTypeAccessorR5) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ex) {
                lastError = new RuntimeException(
                        "Unable to instantiate PrimitiveTypeAccessorR5", ex);
            }
        }

        throw lastError != null
                ? lastError
                : new IllegalStateException("No usable constructor found for PrimitiveTypeAccessorR5");
    }

    private static Object createStub(Class<?> type) {
        if (type == null) {
            return null;
        }
        if (type.isInterface()) {
            return Proxy.newProxyInstance(
                    type.getClassLoader() != null
                            ? type.getClassLoader()
                            : PrimitiveTypeAccessorR5_isType_1_SBTest.class.getClassLoader(),
                    new Class<?>[]{type},
                    new StubInvocationHandler());
        }
        if (!Modifier.isAbstract(type.getModifiers())) {
            try {
                Constructor<?> noArg = type.getDeclaredConstructor();
                noArg.setAccessible(true);
                return noArg.newInstance();
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                return null;
            }
        }
        return null;
    }

    private static class StubInvocationHandler implements InvocationHandler {
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            switch (method.getName()) {
                case "equals":
                    return proxy == (args == null || args.length == 0 ? null : args[0]);
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "toString":
                    return "Stub";
                default:
                    break;
            }

            Class<?> returnType = method.getReturnType();
            if (returnType == void.class || returnType == Void.class) {
                return null;
            }
            if (returnType == boolean.class || returnType == Boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == char.class || returnType == Character.class) {
                return (char) 0;
            }
            if (returnType == byte.class || returnType == Byte.class) {
                return (byte) 0;
            }
            if (returnType == short.class || returnType == Short.class) {
                return (short) 0;
            }
            if (returnType == int.class || returnType == Integer.class) {
                return 0;
            }
            if (returnType == long.class || returnType == Long.class) {
                return 0L;
            }
            if (returnType == float.class || returnType == Float.class) {
                return 0f;
            }
            if (returnType == double.class || returnType == Double.class) {
                return 0d;
            }
            return null;
        }
    }

    @Test
    public void testIsType() {
        // accessor bound to a StringType
        PrimitiveTypeAccessorR5 stringAccessor = newAccessor(new StringType());
        assertTrue("StringType must be reported as PrimitiveDatatype.STRING",
                stringAccessor.isType(PrimitiveDatatype.STRING));
        assertFalse("StringType must not be reported as PrimitiveDatatype.INTEGER",
                stringAccessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse("StringType must not be reported as PrimitiveDatatype.BOOLEAN",
                stringAccessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse("StringType must not be reported as PrimitiveDatatype.URI",
                stringAccessor.isType(PrimitiveDatatype.URI));

        // accessor bound to an IntegerType
        PrimitiveTypeAccessorR5 integerAccessor = newAccessor(new IntegerType());
        assertTrue("IntegerType must be reported as PrimitiveDatatype.INTEGER",
                integerAccessor.isType(PrimitiveDatatype.INTEGER));
        assertFalse("IntegerType must not be reported as PrimitiveDatatype.STRING",
                integerAccessor.isType(PrimitiveDatatype.STRING));
        assertFalse("IntegerType must not be reported as PrimitiveDatatype.DECIMAL",
                integerAccessor.isType(PrimitiveDatatype.DECIMAL));

        // accessor bound to a BooleanType
        PrimitiveTypeAccessorR5 booleanAccessor = newAccessor(new BooleanType());
        assertTrue("BooleanType must be reported as PrimitiveDatatype.BOOLEAN",
                booleanAccessor.isType(PrimitiveDatatype.BOOLEAN));
        assertFalse("BooleanType must not be reported as PrimitiveDatatype.STRING",
                booleanAccessor.isType(PrimitiveDatatype.STRING));
        assertFalse("BooleanType must not be reported as PrimitiveDatatype.CODE",
                booleanAccessor.isType(PrimitiveDatatype.CODE));
    }
}
