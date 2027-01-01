// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.util.Optional;

import com.squareup.javapoet.TypeName;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public Optional<String> getBaseCastingMethod(TypeName targetType)
public class FrameworkTypeLocatorR4_getBaseCastingMethod_12_STest {

    @Test
    public void testGetBaseCastingMethod() {
        // The locator needs a processing context, so hand it a mocked provider.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 frameworkTypeLocator = new FrameworkTypeLocatorR4(contextProvider);

        // A primitive datatype is a perfectly valid lookup target for the locator.
        TypeName targetType = TypeName.get(PrimitiveDatatype.class);

        Optional<String> baseCastingMethod = frameworkTypeLocator.getBaseCastingMethod(targetType);

        // The contract is an Optional, therefore the result must never be null.
        assertThat("getBaseCastingMethod() must always return an Optional",
                baseCastingMethod, Matchers.notNullValue());

        // Looking the very same type up again has to deliver a stable result.
        Optional<String> repeatedLookup = frameworkTypeLocator.getBaseCastingMethod(targetType);
        assertThat("repeated lookups for the same TypeName must be stable",
                repeatedLookup, Matchers.equalTo(baseCastingMethod));

        // Whenever a casting method is resolved it has to carry meaningful content.
        if (baseCastingMethod.isPresent()) {
            assertThat("a resolved casting method must not be blank",
                    baseCastingMethod.get().trim(), Matchers.not(Matchers.isEmptyString()));
        }
    }
}
