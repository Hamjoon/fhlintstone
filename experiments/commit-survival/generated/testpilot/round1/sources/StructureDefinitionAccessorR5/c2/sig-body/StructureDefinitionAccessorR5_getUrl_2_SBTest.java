package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.*;

public class StructureDefinitionAccessorR5_getUrl_2_SBTest {

    private static final String PROFILE_URL = "http://hl7.org/fhir/StructureDefinition/test-profile";

    @Test
    public void testGetUrl() throws Exception {
        // given: a structure definition that defines a url
        StructureDefinitionAccessorR5 accessor = newAccessor(PROFILE_URL);

        // then: the url is handed out as a present optional
        assertTrue(accessor.getUrl().isPresent());
        assertThat(accessor.getUrl().get(), equalTo(PROFILE_URL));
        assertThat(accessor.getUrl(), equalTo(Optional.of(PROFILE_URL)));

        // given: a structure definition that does not define a url
        StructureDefinitionAccessorR5 accessorWithoutUrl = newAccessor(null);

        // then: an empty optional is handed out
        assertFalse(accessorWithoutUrl.getUrl().isPresent());
        assertThat(accessorWithoutUrl.getUrl(), equalTo(Optional.empty()));
    }

    /**
     * Creates a {@link StructureDefinitionAccessorR5} around a freshly created structure definition.
     * The concrete model type is taken from the constructor of the accessor, the remaining
     * dependencies (e.g. the accessor cache) are replaced by mocks.
     *
     * @param url the url to set on the structure definition or {@code null} to leave it unset
     */
    private static StructureDefinitionAccessorR5 newAccessor(String url) throws Exception {
        for (Constructor<?> constructor : StructureDefinitionAccessorR5.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            try {
                Object[] arguments = buildArguments(constructor.getParameterTypes(), url);
                return (StructureDefinitionAccessorR5) constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // try the next declared constructor
            }
        }
        throw new IllegalStateException("StructureDefinitionAccessorR5 does not provide a usable constructor");
    }

    private static Object[] buildArguments(Class<?>[] parameterTypes, String url) throws Exception {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                arguments[i] = Mockito.mock(IAccessorCache.class);
            } else if (!parameterType.isInterface() && hasNoArgsConstructor(parameterType)) {
                Constructor<?> modelConstructor = parameterType.getDeclaredConstructor();
                modelConstructor.setAccessible(true);
                Object model = modelConstructor.newInstance();
                if (url != null) {
                    try {
                        parameterType.getMethod("setUrl", String.class).invoke(model, url);
                    } catch (NoSuchMethodException ignored) {
                        // this parameter is no structure definition
                    }
                }
                arguments[i] = model;
            } else {
                arguments[i] = null;
            }
        }
        return arguments;
    }

    private static boolean hasNoArgsConstructor(Class<?> type) {
        try {
            type.getDeclaredConstructor();
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }
}
