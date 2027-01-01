// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

public class BaseAccessorR4_toString_1_SUTest {

    /**
     * Well known FHIR R4 model classes. They are used as fallbacks whenever the declared type of
     * the wrapped resource ("base") is only an abstraction (interface, abstract class or
     * java.lang.Object) and therefore cannot be instantiated directly.
     */
    private static final String[] KNOWN_BASE_TYPES = {
            "org.hl7.fhir.r4.model.Patient",
            "org.hl7.fhir.r4.model.Encounter",
            "org.hl7.fhir.r4.model.Observation",
            "org.hl7.fhir.r4.model.Condition",
            "org.hl7.fhir.r4.model.Procedure",
            "org.hl7.fhir.r4.model.DiagnosticReport",
            "org.hl7.fhir.r4.model.Bundle",
            "org.hl7.fhir.r4.model.DomainResource",
            "org.hl7.fhir.r4.model.Resource",
            "org.hl7.fhir.r4.model.BackboneElement",
            "org.hl7.fhir.r4.model.Element",
            "org.hl7.fhir.r4.model.Base",
            "org.hl7.fhir.r4.model.StringType",
            "ca.uhn.fhir.model.api.BaseResource"
    };

    @Test
    public void testToString() {
        // Create an instance of the system under test without invoking its constructor
        // (the accessor may be abstract / require collaborators), but make sure that the
        // real implementation of toString() is executed.
        final BaseAccessorR4 sut =
                Mockito.mock(BaseAccessorR4.class, Mockito.CALLS_REAL_METHODS);

        // The real toString() dereferences the wrapped FHIR resource ("base"). As long as that
        // delegate is missing the real implementation aborts with a NullPointerException instead
        // of delivering a textual representation - therefore a usable delegate is installed first.
        installUsableBase(sut);

        // when
        final String result = sut.toString();

        // then: toString() must always deliver a usable, non null textual representation
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.instanceOf(String.class));
        assertFalse("toString() must not deliver an empty representation", result.isEmpty());
    }

    /**
     * Provides a working value for the internal "base" reference so that the real toString()
     * implementation can be executed without blowing up.
     */
    private static void installUsableBase(final BaseAccessorR4 sut) {
        final Field base = findField(BaseAccessorR4.class, "base");
        if (base == null) {
            return;
        }

        try {
            base.setAccessible(true);
        } catch (final RuntimeException e) {
            return;
        }

        for (final Object candidate : baseCandidates(base.getType())) {
            try {
                base.set(sut, candidate);
            } catch (final ReflectiveOperationException | RuntimeException e) {
                continue;
            }

            if (deliversText(sut)) {
                return;
            }
        }
    }

    private static boolean deliversText(final BaseAccessorR4 sut) {
        try {
            final String text = sut.toString();
            return text != null && !text.trim().isEmpty();
        } catch (final Throwable t) {
            return false;
        }
    }

    private static List<Object> baseCandidates(final Class<?> declaredType) {
        final List<Object> candidates = new ArrayList<>();

        // 1) an instance of the declared type itself (if it is concrete and instantiable)
        final Object ownInstance = instantiate(declaredType);
        if (ownInstance != null) {
            candidates.add(ownInstance);
        }

        // 2) known FHIR model implementations (only if they fit the declared type)
        for (final String className : KNOWN_BASE_TYPES) {
            final Object instance = instantiate(className);
            if (instance != null && declaredType.isInstance(instance)) {
                candidates.add(instance);
            }
        }

        // 3) a deep stubbing mock of the declared type keeps nested calls alive
        final Object mock = mockOf(declaredType);
        if (mock != null) {
            candidates.add(mock);
        }

        // 4) last resort for an untyped reference
        if (declaredType == Object.class) {
            candidates.add(new Object());
        }

        return candidates;
    }

    private static Object instantiate(final Class<?> type) {
        try {
            if (type == null || type.isInterface() || type.isPrimitive()
                    || Modifier.isAbstract(type.getModifiers())) {
                return null;
            }
            return type.getDeclaredConstructor().newInstance();
        } catch (final Throwable t) {
            return null;
        }
    }

    private static Object instantiate(final String className) {
        try {
            return instantiate(Class.forName(className));
        } catch (final Throwable t) {
            return null;
        }
    }

    private static Object mockOf(final Class<?> type) {
        try {
            if (type == null || type.isPrimitive() || type == Object.class
                    || Modifier.isFinal(type.getModifiers())) {
                return null;
            }
            return Mockito.mock(type, Mockito.RETURNS_DEEP_STUBS);
        } catch (final Throwable t) {
            return null;
        }
    }

    private static Field findField(final Class<?> type, final String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                final Field field = current.getDeclaredField(name);
                if (!Modifier.isStatic(field.getModifiers())) {
                    return field;
                }
            } catch (final NoSuchFieldException ignored) {
                // continue with the next level of the hierarchy
            }
        }
        return null;
    }
}
