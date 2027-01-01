// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.TypeName;
import de.fhlintstone.process.IContextProvider;
import java.util.Optional;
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
        // The locator needs a processing context, which is stubbed out here.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        // Build a target type description for one of the supported primitive datatypes.
        PrimitiveDatatype primitiveDatatype = PrimitiveDatatype.values()[0];
        TypeName targetType = new TypeName(primitiveDatatype);

        Optional<String> baseCastingMethod = typeLocator.getBaseCastingMethod(targetType);

        // The lookup must always deliver an Optional (never null) ...
        assertThat("getBaseCastingMethod() must never return null",
                baseCastingMethod, Matchers.notNullValue());

        // ... and if a casting method was found it has to be a usable, non-empty expression.
        if (baseCastingMethod.isPresent()) {
            String castingMethod = baseCastingMethod.get();
            assertThat(castingMethod, Matchers.notNullValue());
            assertFalse("A resolved casting method must not be empty",
                    castingMethod.trim().isEmpty());
        }

        // The lookup is deterministic: repeated calls deliver the same result.
        assertThat("getBaseCastingMethod() must be deterministic",
                typeLocator.getBaseCastingMethod(targetType),
                Matchers.equalTo(baseCastingMethod));
    }
}
