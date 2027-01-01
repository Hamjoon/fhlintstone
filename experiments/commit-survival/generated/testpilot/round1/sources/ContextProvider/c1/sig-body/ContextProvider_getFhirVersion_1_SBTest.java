// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.process.ContextProvider;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.process.ContextProvider
// public Optional<FhirVersionEnum> getFhirVersion()
// @Override
//     public Optional<FhirVersionEnum> getFhirVersion() {
//         return this.fhirVersion;
//     }
public class ContextProvider_getFhirVersion_1_SBTest {

    /** Name of the field that is handed out by {@link ContextProvider#getFhirVersion()}. */
    private static final String FHIR_VERSION_FIELD = "fhirVersion";

    @Test
    public void testGetFhirVersion() {
        Optional<FhirVersionEnum> expected = Optional.of(FhirVersionEnum.R4);

        ContextProvider contextProvider = createContextProvider(expected);
        assertNotNull("a ContextProvider instance is required for this test", contextProvider);

        Optional<FhirVersionEnum> actual = contextProvider.getFhirVersion();

        // getFhirVersion() must always deliver an Optional, never null ...
        assertNotNull("getFhirVersion() must not return null", actual);
        // ... and it must return exactly the supplied FHIR version.
        assertThat(actual, Matchers.equalTo(expected));
        // the returned value is stable, i.e. the provider does not change it on repeated calls
        assertThat(contextProvider.getFhirVersion(), Matchers.equalTo(expected));
    }

    /**
     * Creates a {@link ContextProvider} whose FHIR version is {@code fhirVersion}.
     * The concrete constructor signatures are not part of the behaviour under test, so the
     * instance is created reflectively and the backing field is afterwards aligned with the
     * expected value.
     */
    private static ContextProvider createContextProvider(Optional<FhirVersionEnum> fhirVersion) {
        for (Constructor<?> constructor : ContextProvider.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                ContextProvider instance = (ContextProvider) constructor.newInstance(
                        defaultArguments(constructor.getParameterTypes(), fhirVersion));
                applyFhirVersion(instance, fhirVersion);
                return instance;
            } catch (Exception ignored) {
                // this constructor cannot be used - try the next declared one
            }
        }
        // last resort: create the instance without invoking any constructor
        ContextProvider instance = Mockito.mock(ContextProvider.class, Mockito.CALLS_REAL_METHODS);
        applyFhirVersion(instance, fhirVersion);
        return instance;
    }

    private static void applyFhirVersion(ContextProvider contextProvider, Optional<FhirVersionEnum> fhirVersion) {
        try {
            Field field = ContextProvider.class.getDeclaredField(FHIR_VERSION_FIELD);
            field.setAccessible(true);
            field.set(contextProvider, fhirVersion);
        } catch (ReflectiveOperationException ignored) {
            // the constructor is expected to have initialised the field already
        }
    }

    private static Object[] defaultArguments(Class<?>[] parameterTypes, Optional<FhirVersionEnum> fhirVersion) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultArgument(parameterTypes[i], fhirVersion);
        }
        return arguments;
    }

    private static Object defaultArgument(Class<?> type, Optional<FhirVersionEnum> fhirVersion) {
        if (type == Optional.class) {
            return fhirVersion;
        }
        if (type == FhirVersionEnum.class) {
            return fhirVersion.orElse(FhirVersionEnum.R4);
        }
        if (type == String.class) {
            return "";
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == char.class) {
            return '\0';
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0F;
        }
        if (type == double.class) {
            return 0D;
        }
        return null;
    }
}
