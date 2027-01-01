// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.CodeType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptPropertyComponentAccessorR4B_getValue_2_SBTest {

    @Test
    public void testGetValue() {
        // ---- given: a property that actually carries a value --------------------
        // NOTE: in the R4B model the datatype is CodeType (there is no "Code" class)
        CodeType value = new CodeType("http://example.com/code#42");

        CodeSystem.ConceptPropertyComponent property =
                Mockito.mock(CodeSystem.ConceptPropertyComponent.class);
        Mockito.when(property.hasValue()).thenReturn(true);
        Mockito.when(property.getValue()).thenReturn(value);

        ITypeAccessor expectedAccessor = Mockito.mock(ITypeAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(value, ITypeAccessor.class)).thenReturn(expectedAccessor);

        ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(property, cache);

        // ---- when --------------------------------------------------------------
        Optional<ITypeAccessor> result = accessor.getValue();

        // ---- then: the cached accessor of the property value is returned --------
        assertTrue("getValue() must be present when the property has a value", result.isPresent());
        assertThat(result.get(), Matchers.sameInstance(expectedAccessor));
        Mockito.verify(cache).getAccessor(value, ITypeAccessor.class);

        // ---- and: a property without a value yields an empty optional ----------
        CodeSystem.ConceptPropertyComponent emptyProperty =
                Mockito.mock(CodeSystem.ConceptPropertyComponent.class);
        Mockito.when(emptyProperty.hasValue()).thenReturn(false);

        IAccessorCache emptyCache = Mockito.mock(IAccessorCache.class);
        ConceptPropertyComponentAccessorR4B emptyAccessor =
                new ConceptPropertyComponentAccessorR4B(emptyProperty, emptyCache);

        Optional<ITypeAccessor> emptyResult = emptyAccessor.getValue();

        assertFalse("getValue() must be empty when the property has no value", emptyResult.isPresent());
        Mockito.verifyNoMoreInteractions(emptyCache);
    }
}
