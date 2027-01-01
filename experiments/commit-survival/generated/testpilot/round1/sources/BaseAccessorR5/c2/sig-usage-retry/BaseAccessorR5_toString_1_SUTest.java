// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// usage #1
//         address.setCity("Lost Place");
//         address.setPostalCode("973156");
//         address.setCountry("Land Before Our Time");
//
//         final var preferredCommunication = patient.addCommunication();
//         preferredCommunication.setPreferred(true);
//         preferredCommunication.setLanguage(
//                 new CodeableConcept(new Coding("urn:ietf:bcp:47", "en-NZ", "English (New Zealand)")));
//
//         final var phonetic = patient.getPhoneticFirstRep();
//         phonetic.setValue(PhoneticAlphabet.S.toString());
//
//         final var color = patient.getColor();
//         color.setBasicColor(BasicColors.LIME.toCoding());
//         color.setFullColor(NamedColors.LIME_GREEN.toCoding());
//         color.getColorAbsentBooleanType().setValue(false);
//         color.getValidity().setStart(getDate(1979, 1, 1), TemporalPrecisionEnum.DAY);
//         color.getValidity().setEnd(getDate(2034, 12, 31), TemporalPrecisionEnum.DAY);
//         return patient;
//     }
// de.fhlintstone.accessors.model.BaseAccessorR5
// public String toString()
public class BaseAccessorR5_toString_1_SUTest {

    @Test
    public void testToString() {
        // BaseAccessorR5 is the common base type of all generated R5 accessors, so a
        // partial mock is used: it instantiates the type without knowing how a concrete
        // accessor is built, while still delegating to the real toString() implementation.
        final BaseAccessorR5 accessor = Mockito.mock(BaseAccessorR5.class, Mockito.CALLS_REAL_METHODS);

        // A partial mock is created without running any constructor, therefore every
        // collaborator the real toString() dereferences (e.g. the "base" accessor) is still
        // null and the real implementation would blow up with a NullPointerException.
        // Provide harmless placeholders for all still-null instance state first, so that
        // toString() can be exercised against a fully initialised object graph.
        initializeState(accessor);

        final String result = accessor.toString();

        assertThat("BaseAccessorR5#toString() must never return null",
                result, Matchers.notNullValue());
        assertThat("BaseAccessorR5#toString() must return a reproducible representation",
                result, Matchers.equalTo(accessor.toString()));
    }

    /**
     * Replaces every still-null instance field (declared by {@link BaseAccessorR5} or one of
     * its super classes) with a harmless placeholder value. Fields that already carry a value
     * and fields that cannot be provided are left untouched.
     */
    private static void initializeState(final Object target) {
        for (Class<?> owner = BaseAccessorR5.class; owner != null && owner != Object.class; owner = owner.getSuperclass()) {
            for (final Field field : owner.getDeclaredFields()) {
                final int modifiers = field.getModifiers();
                if (Modifier.isStatic(modifiers) || field.isSynthetic()) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(target) != null) {
                        continue;
                    }
                    final Object placeholder = placeholderFor(field.getType());
                    if (placeholder != null) {
                        field.set(target, placeholder);
                    }
                } catch (final Throwable ignored) {
                    // best effort - a field that cannot be provided simply stays as it is
                }
            }
        }
    }

    private static Object placeholderFor(final Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf(' ');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0.0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0.0d);
        }
        if (type == String.class) {
            return "";
        }
        if (type == Object.class) {
            return new Object();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            final Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
            return null;
        }
        if (SortedSet.class.isAssignableFrom(type)) {
            return new TreeSet<Object>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new LinkedHashSet<Object>();
        }
        if (List.class.isAssignableFrom(type) || Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (SortedMap.class.isAssignableFrom(type)) {
            return new TreeMap<Object, Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new LinkedHashMap<Object, Object>();
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type == Date.class) {
            return new Date(0L);
        }
        if (type == UUID.class) {
            return new UUID(0L, 0L);
        }
        if (type == BigDecimal.class) {
            return BigDecimal.ZERO;
        }
        if (type == BigInteger.class) {
            return BigInteger.ZERO;
        }
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return mock(type);
        }
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (final Throwable ignored) {
            return mock(type);
        }
    }

    private static Object mock(final Class<?> type) {
        try {
            // deep stubs keep chained calls inside toString() from collapsing into nulls
            return Mockito.mock(type, Mockito.RETURNS_DEEP_STUBS);
        } catch (final Throwable deepStubbingFailed) {
            try {
                return Mockito.mock(type);
            } catch (final Throwable mockingFailed) {
                return null;
            }
        }
    }
}
