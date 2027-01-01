// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r4.model.StructureDefinition;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getUrl()
// @Override
//     public Optional<String> getUrl() {
//         if (this.structureDefinition.hasUrl()) {
//             return Optional.of(this.structureDefinition.getUrl());
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR5_getUrl_2_SBTest {

    private static final String EXPECTED_URL = "http://hl7.org/fhir/StructureDefinition/Patient";

    @Test
    public void testGetUrl() throws Exception {
        // given a structure definition that carries an url
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl(EXPECTED_URL);

        StructureDefinitionAccessorR5 accessor = newAccessor(structureDefinition);

        // when
        Optional<String> url = accessor.getUrl();

        // then the url of the wrapped structure definition is returned
        assertTrue("getUrl() must deliver a value if the structure definition has an url", url.isPresent());
        assertEquals(EXPECTED_URL, url.get());
        assertThat(url, Matchers.equalTo(Optional.of(EXPECTED_URL)));

        // and given a structure definition without an url
        StructureDefinition structureDefinitionWithoutUrl = new StructureDefinition();
        StructureDefinitionAccessorR5 accessorWithoutUrl = newAccessor(structureDefinitionWithoutUrl);

        // then an empty optional is returned
        Optional<String> emptyUrl = Optional.empty();
        assertThat(accessorWithoutUrl.getUrl(), Matchers.equalTo(emptyUrl));
        assertFalse("getUrl() must be empty if the structure definition has no url",
                accessorWithoutUrl.getUrl().isPresent());
    }

    /**
     * Creates an accessor for the given structure definition, independent of the
     * concrete constructor signature of the accessor (the surrounding services are mocked).
     */
    private static StructureDefinitionAccessorR5 newAccessor(final StructureDefinition structureDefinition)
            throws Exception {
        for (Constructor<?> constructor : StructureDefinitionAccessorR5.class.getDeclaredConstructors()) {
            Object[] arguments = argumentsFor(constructor, structureDefinition);
            if (arguments == null) {
                continue;
            }
            constructor.setAccessible(true);
            try {
                return (StructureDefinitionAccessorR5) constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // try the next candidate constructor
            }
        }
        throw new IllegalStateException("Unable to create an instance of StructureDefinitionAccessorR5");
    }

    private static Object[] argumentsFor(final Constructor<?> constructor,
                                        final StructureDefinition structureDefinition) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isInstance(structureDefinition)) {
                arguments[i] = structureDefinition;
            } else if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                arguments[i] = Mockito.mock(parameterType);
            } else if (parameterType.isInterface()) {
                arguments[i] = Mockito.mock(parameterType);
            } else {
                return null;
            }
        }
        return arguments;
    }
}
