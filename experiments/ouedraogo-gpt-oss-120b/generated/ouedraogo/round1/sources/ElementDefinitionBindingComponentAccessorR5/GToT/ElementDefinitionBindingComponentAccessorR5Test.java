package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r5.model.Enumerations;
import org.junit.Test;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

@RunWith(MockitoJUnitRunner.class)
public class ElementDefinitionBindingComponentAccessorR5Test {

    private IAccessorCache mockCache;

    @Before
    public void setUp() {
        // Mockito creates a mock that satisfies the IAccessorCache contract.
        mockCache = org.mockito.Mockito.mock(IAccessorCache.class);
    }

    /**
     * Helper that creates an accessor for the given binding component.
     */
    private ElementDefinitionBindingComponentAccessorR5 createAccessor(ElementDefinitionBindingComponent comp) {
        return new ElementDefinitionBindingComponentAccessorR5(mockCache, comp);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for isRequired()
     * --------------------------------------------------------------------- */

    @Test
    public void isRequired_whenStrengthIsRequired_returnsTrueOptional() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);
        Optional<Boolean> result = accessor.isRequired();

        assertTrue("Optional should be present", result.isPresent());
        assertTrue("Required strength must map to true", result.get());
    }

    @Test
    public void isRequired_whenStrengthIsNotRequired_returnsFalseOptional() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);
        Optional<Boolean> result = accessor.isRequired();

        assertTrue("Optional should be present", result.isPresent());
        assertFalse("Non‑required strength must map to false", result.get());
    }

    @Test
    public void isRequired_whenNoStrengthSet_returnsEmptyOptional() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent(); // no strength set

        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);
        Optional<Boolean> result = accessor.isRequired();

        assertFalse("Optional should be empty when strength is absent", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getStrength()
     * --------------------------------------------------------------------- */

    @Test
    public void getStrength_mapsExampleCorrectly() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXAMPLE);

        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);
        Optional<BindingStrength> result = accessor.getStrength();

        assertTrue(result.isPresent());
        assertEquals(BindingStrength.EXAMPLE, result.get());
    }

    @Test
    public void getStrength_mapsExtensibleCorrectly() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);
        Optional<BindingStrength> result = accessor.getStrength();

        assertTrue(result.isPresent());
        assertEquals(BindingStrength.EXTENSIBLE, result.get());
    }

    @Test
    public void getStrength_mapsPreferredCorrectly() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.PREFERRED);

        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);
        Optional<BindingStrength> result = accessor.getStrength();

        assertTrue(result.isPresent());
        assertEquals(BindingStrength.PREFERRED, result.get());
    }

    @Test
    public void getStrength_mapsRequiredCorrectly() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        comp.setStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);
        Optional<BindingStrength> result = accessor.getStrength();

        assertTrue(result.isPresent());
        assertEquals(BindingStrength.REQUIRED, result.get());
    }

    @Test
    public void getStrength_whenNoStrengthSet_returnsEmptyOptional() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent(); // strength not set

        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);
        Optional<BindingStrength> result = accessor.getStrength();

        assertFalse("Optional should be empty when strength is absent", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getValueSet()
     * --------------------------------------------------------------------- */

    @Test
    public void getValueSet_whenValueSetIsPresent_returnsOptionalWithValue() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        String url = "http://example.org/fhir/ValueSet/test";
        comp.setValueSet(url);

        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);
        Optional<String> result = accessor.getValueSet();

        assertTrue("Optional should be present", result.isPresent());
        assertEquals(url, result.get());
    }

    @Test
    public void getValueSet_whenValueSetIsAbsent_returnsEmptyOptional() {
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent(); // no value set

        ElementDefinitionBindingComponentAccessorR5 accessor = createAccessor(comp);
        Optional<String> result = accessor.getValueSet();

        assertFalse("Optional should be empty when valueSet is absent", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Edge‑case / defensive tests
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructor_nullCache_throwsNPE() {
        // The superclass does not explicitly guard against null, but a NPE will be thrown
        // when the Accessor constructor receives a null cache. This test documents that
        // behaviour.
        new ElementDefinitionBindingComponentAccessorR5(null, new ElementDefinitionBindingComponent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullBindingComponent_throwsNPE() {
        // Passing a null model object should also lead to an NPE from the superclass.
        new ElementDefinitionBindingComponentAccessorR5(mockCache, null);
    }
}
