// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<String> getPath()
public class ElementDefinitionAccessorR4_getPath_2_STest {

    private static final String PATH = "Patient.name.family";

    @Test
    public void testGetPath() throws Exception {
        // given: an R4 element definition that carries a FHIRPath
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath(PATH);

        // the accessor may additionally need the accessor cache (mocked, unused by getPath())
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionAccessorR4 accessor = createAccessor(elementDefinition, cache);

        // sanity check of the fixture
        assertThat(elementDefinition.getPath(), Matchers.equalTo(PATH));

        // when / then: the accessor exposes the path of the wrapped element definition
        Optional<String> path = accessor.getPath();

        assertNotNull("getPath() must never return null", path);
        assertThat(path.isPresent(), Matchers.is(true));
        assertThat(path.get(), Matchers.equalTo(PATH));
        assertThat(accessor.getPath(), Matchers.equalTo(Optional.of(PATH)));
    }

    /**
     * Builds the accessor with the available collaborators, independent of the
     * order/number of the constructor parameters (element definition and/or cache).
     */
    private static ElementDefinitionAccessorR4 createAccessor(ElementDefinition elementDefinition,
                                                             IAccessorCache cache) throws Exception {
        for (Constructor<?> constructor : ElementDefinitionAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isAssignableFrom(ElementDefinition.class)) {
                    arguments[i] = elementDefinition;
                } else if (parameterTypes[i].isAssignableFrom(IAccessorCache.class)) {
                    arguments[i] = cache;
                } else {
                    usable = false;
                    break;
                }
            }

            if (usable) {
                constructor.setAccessible(true);
                return (ElementDefinitionAccessorR4) constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("No suitable constructor of ElementDefinitionAccessorR4 found");
    }
}
