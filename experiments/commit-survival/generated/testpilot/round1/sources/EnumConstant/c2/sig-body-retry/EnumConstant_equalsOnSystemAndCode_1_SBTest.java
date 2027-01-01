package de.fhlintstone.generator.valueset;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

// de.fhlintstone.generator.valueset.EnumConstant
// public boolean equalsOnSystemAndCode(EnumConstant other)
public class EnumConstant_equalsOnSystemAndCode_1_SBTest {

    private static final String SYSTEM = "http://terminology.example.org/CodeSystem/test-system";
    private static final String OTHER_SYSTEM = "http://terminology.example.org/CodeSystem/other-system";
    private static final String CODE = "active";
    private static final String OTHER_CODE = "inactive";

    @Test
    public void testEqualsOnSystemAndCode() throws Exception {
        // same system + same code, but different display and constantName
        EnumConstant base = newEnumConstant(SYSTEM, CODE, "Active", "ACTIVE");
        EnumConstant sameSystemAndCode = newEnumConstant(SYSTEM, CODE, "Something else", "SOMETHING_ELSE");

        // different code
        EnumConstant otherCode = newEnumConstant(SYSTEM, OTHER_CODE, "Active", "ACTIVE");

        // different system
        EnumConstant otherSystem = newEnumConstant(OTHER_SYSTEM, CODE, "Active", "ACTIVE");

        // different system and different code
        EnumConstant otherSystemAndCode = newEnumConstant(OTHER_SYSTEM, OTHER_CODE, "Active", "ACTIVE");

        assertNotNull("Fixture creation must work", base);
        assertNotNull("Fixture creation must work", sameSystemAndCode);
        assertNotNull("Fixture creation must work", otherCode);
        assertNotNull("Fixture creation must work", otherSystem);
        assertNotNull("Fixture creation must work", otherSystemAndCode);

        // reflexive: an instance is always equal to itself on system and code
        assertTrue("An EnumConstant must be equal to itself on system and code",
                base.equalsOnSystemAndCode(base));

        // system and code match -> true, even though display/constantName differ
        assertTrue("Equal system and code must be reported as equal",
                base.equalsOnSystemAndCode(sameSystemAndCode));
        assertTrue("The comparison must be symmetric",
                sameSystemAndCode.equalsOnSystemAndCode(base));

        // only the code differs -> false
        assertFalse("A different code must not be equal",
                base.equalsOnSystemAndCode(otherCode));
        assertFalse("A different code must not be equal (symmetric)",
                otherCode.equalsOnSystemAndCode(base));

        // only the system differs -> false
        assertFalse("A different system must not be equal",
                base.equalsOnSystemAndCode(otherSystem));
        assertFalse("A different system must not be equal (symmetric)",
                otherSystem.equalsOnSystemAndCode(base));

        // both differ -> false
        assertFalse("A different system and code must not be equal",
                base.equalsOnSystemAndCode(otherSystemAndCode));
        assertFalse(otherSystemAndCode.equalsOnSystemAndCode(base));

        // sanity check on the fixtures used above
        assertFalse("Fixture sanity: codes must differ", CODE.equals(OTHER_CODE));
        assertFalse("Fixture sanity: systems must differ", SYSTEM.equals(OTHER_SYSTEM));
    }

    /**
     * Creates an EnumConstant with the given values, independent of the exact
     * constructor signature: every declared constructor is tried (with all
     * sensible orderings of the given values) and afterwards the well known
     * fields are injected directly, so that system/code/display/constantName
     * end up with the requested values no matter how the class is built.
     */
    private static EnumConstant newEnumConstant(String system, String code, String display, String constantName)
            throws Exception {
        String[] values = new String[]{system, code, display, constantName};
        List<String> attempts = new ArrayList<String>();

        // 1) any declared constructor
        for (Constructor<?> ctor : candidateConstructors()) {
            for (Object[] args : argumentCombinations(ctor, values)) {
                try {
                    EnumConstant instance = (EnumConstant) ctor.newInstance(args);
                    applyKnownFields(instance, values);
                    return instance;
                } catch (Throwable t) {
                    attempts.add(ctor.toGenericString() + Arrays.toString(args) + " -> " + t);
                }
            }
        }

        // 2) static factory methods returning an EnumConstant
        for (Method factory : candidateFactories()) {
            try {
                EnumConstant instance = (EnumConstant) factory.invoke(null, (Object[]) values);
                applyKnownFields(instance, values);
                return instance;
            } catch (Throwable t) {
                attempts.add(factory.toGenericString() + " -> " + t);
            }
        }

        // 3) last resort: allocate without running any constructor
        EnumConstant allocated = allocateWithoutConstructor();
        if (allocated != null) {
            applyKnownFields(allocated, values);
            return allocated;
        }

        fail("Could not create an instance of " + EnumConstant.class.getName()
                + ". Declared constructors: " + Arrays.toString(EnumConstant.class.getDeclaredConstructors())
                + ". Attempts: " + attempts);
        return null; // unreachable
    }

    private static List<Constructor<?>> candidateConstructors() {
        List<Constructor<?>> ctors =
                new ArrayList<Constructor<?>>(Arrays.asList(EnumConstant.class.getDeclaredConstructors()));
        Collections.sort(ctors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> a, Constructor<?> b) {
                int result = Integer.compare(stringCompatibleCount(b), stringCompatibleCount(a));
                if (result != 0) {
                    return result;
                }
                return Integer.compare(a.getParameterTypes().length, b.getParameterTypes().length);
            }
        });
        for (Constructor<?> ctor : ctors) {
            try {
                ctor.setAccessible(true);
            } catch (Throwable ignored) {
                // keep going, newInstance will report the problem
            }
        }
        return ctors;
    }

    private static int stringCompatibleCount(Constructor<?> ctor) {
        int count = 0;
        for (Class<?> type : ctor.getParameterTypes()) {
            if (type == String.class || type == Object.class) {
                count++;
            }
        }
        return count;
    }

    private static List<Method> candidateFactories() {
        List<Method> result = new ArrayList<Method>();
        for (Method method : EnumConstant.class.getDeclaredMethods()) {
            if (!Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            if (!EnumConstant.class.equals(method.getReturnType())) {
                continue;
            }
            if (method.getParameterTypes().length != 4) {
                continue;
            }
            boolean usable = true;
            for (Class<?> type : method.getParameterTypes()) {
                if (type != String.class && type != Object.class) {
                    usable = false;
                    break;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                method.setAccessible(true);
            } catch (Throwable ignored) {
                // keep going
            }
            result.add(method);
        }
        return result;
    }

    /**
     * All orderings of the given values over the String/Object parameters of the
     * constructor (primitives receive their default value). The natural order
     * (system, code, display, constantName) comes first.
     */
    private static List<Object[]> argumentCombinations(Constructor<?> ctor, String[] values) {
        Class<?>[] params = ctor.getParameterTypes();
        List<Integer> slots = new ArrayList<Integer>();
        for (int i = 0; i < params.length; i++) {
            Class<?> type = params[i];
            if (type == String.class || type == Object.class) {
                slots.add(Integer.valueOf(i));
            } else if (!type.isPrimitive()) {
                return Collections.emptyList(); // unsupported parameter type
            }
        }

        List<Object[]> result = new ArrayList<Object[]>();
        Set<String> seen = new LinkedHashSet<String>();
        for (int[] permutation : permutations(values.length)) {
            Object[] args = new Object[params.length];
            for (int i = 0; i < params.length; i++) {
                int slotIndex = slots.indexOf(Integer.valueOf(i));
                if (slotIndex >= 0) {
                    args[i] = values[permutation[slotIndex % permutation.length]];
                } else {
                    args[i] = defaultValue(params[i]);
                }
            }
            if (seen.add(Arrays.deepToString(args))) {
                result.add(args);
            }
        }
        return result;
    }

    private static List<int[]> permutations(int n) {
        int[] current = new int[n];
        for (int i = 0; i < n; i++) {
            current[i] = i;
        }
        List<int[]> result = new ArrayList<int[]>();
        permute(current, 0, result);
        return result;
    }

    private static void permute(int[] current, int start, List<int[]> result) {
        if (start == current.length) {
            result.add(current.clone());
            return;
        }
        for (int i = start; i < current.length; i++) {
            swap(current, start, i);
            permute(current, start + 1, result);
            swap(current, start, i);
        }
    }

    private static void swap(int[] array, int a, int b) {
        int tmp = array[a];
        array[a] = array[b];
        array[b] = tmp;
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class) {
            return Character.valueOf((char) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }

    private static void applyKnownFields(Object target, String[] values) {
        setFirstMatchingField(target,
                new String[]{"system", "codeSystem", "systemUrl", "systemUri", "systemOid", "url"}, values[0]);
        setFirstMatchingField(target,
                new String[]{"code", "codeValue", "codeString"}, values[1]);
        setFirstMatchingField(target,
                new String[]{"display", "displayName", "label", "title"}, values[2]);
        setFirstMatchingField(target,
                new String[]{"constantName", "enumName", "constant", "fieldName"}, values[3]);
    }

    private static void setFirstMatchingField(Object target, String[] names, Object value) {
        for (String name : names) {
            if (writeField(target, name, value)) {
                return;
            }
        }
    }

    private static boolean writeField(Object target, String fieldName, Object value) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(fieldName);
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!field.getType().isInstance(value)) {
                    continue;
                }
                field.setAccessible(true);
                field.set(target, value);
                return true;
            } catch (NoSuchFieldException e) {
                // look in the next class of the hierarchy
            } catch (Throwable t) {
                return false;
            }
        }
        return false;
    }

    private static EnumConstant allocateWithoutConstructor() {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return (EnumConstant) allocateInstance.invoke(unsafe, EnumConstant.class);
        } catch (Throwable t) {
            return null;
        }
    }
}
