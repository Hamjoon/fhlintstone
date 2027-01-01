// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.model.ITypeAccessor;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StringType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<ITypeAccessor> getPattern()
public class ElementDefinitionAccessorR5_getPattern_8_STest {

    @Test
    public void testGetPattern() {
        // given a plain element definition without any pattern
        ElementDefinition elementDefinition = new ElementDefinition();
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // the accessor takes the cache first and the wrapped element second
        ElementDefinitionAccessorR5 accessor =
                new ElementDefinitionAccessorR5(accessorCache, elementDefinition);

        // when no pattern is present the accessor must report an empty Optional
        Optional<ITypeAccessor> resultWithoutPattern = accessor.getPattern();
        assertThat(resultWithoutPattern.isPresent(), Matchers.is(false));

        // and when a pattern is set on the underlying element ...
        StringType pattern = new StringType();
        pattern.setValue("some-pattern-value");
        elementDefinition.setPattern(pattern);

        // ... the accessor must expose it as a present Optional
        Optional<ITypeAccessor> result = accessor.getPattern();
        assertThat(result.isPresent(), Matchers.is(true));
        assertThat(result.get(), Matchers.notNullValue());
    }
}
