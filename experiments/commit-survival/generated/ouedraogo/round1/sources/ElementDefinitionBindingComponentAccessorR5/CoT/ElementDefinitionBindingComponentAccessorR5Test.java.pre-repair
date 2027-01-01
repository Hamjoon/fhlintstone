
/*
 * Unit tests for de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.BindingStrength;
import de.fhlintstone.accessors.model.ElementAccessorR5;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.Enumerations;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link ElementDefinitionBindingComponentAccessorR5}.
 *
 * <p>All model objects used here are real HAPI R5 instances created through their public
 * constructors/setters - nothing of the library is mocked except the {@link IAccessorCache}
 * collaborator, which is only handed to the super class.</p>
 */
public class ElementDefinitionBindingComponentAccessorR5Test {

    private static final String VALUE_SET_URL = "http://hl7.org/fhir/ValueSet/administrative-gender";

    /* ------------------------------------------------------------------ */
    /* helpers                                                             */
    /* ------------------------------------------------------------------ */

    private static IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    private static ElementDefinition.ElementDefinitionBindingComponent newComponent() {
        return new ElementDefinition.ElementDefinitionBindingComponent();
    }

    private static ElementDefinitionBindingComponentAccessorR5 accessorFor(
            ElementDefinition.ElementDefinitionBindingComponent component) {
        return new ElementDefinitionBindingComponentAccessorR5(newCache(), component);
    }

    private static ElementDefinitionBindingComponentAccessorR5 accessorWithStrength(
            Enumerations.BindingStrength strength) {
        return accessorFor(newComponent().setStrength(strength));
    }

    /* ================================================================== */
    /* constructor                                                         */
    /* ================================================================== */

    @Test
    public void testConstructorCreatesWrapper() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(newCache(), component);

        assertNotNull("the constructor must return a usable wrapper", accessor);
    }

    @Test
    public void testWrapperExposesAllExpectedTypes() {
        ElementDefinitionBindingComponentAccessorR5 accessor = accessorFor(newComponent());

        assertTrue(accessor instanceof IElementDefinitionBindingComponentAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof ElementAccessorR5);
        assertTrue(accessor instanceof BaseAccessorR5);
        assertTrue(accessor instanceof Accessor);
    }

    /* ================================================================== */
    /* isRequired()                                                        */
    /* ================================================================== */

    @Test
    public void testIsRequiredIsEmptyWhenStrengthMissing() {
        Optional<Boolean> result = accessorFor(newComponent()).isRequired();

        assertNotNull("isRequired() must never return null", result);
        assertFalse("a component without strength has no 'required' information", result.isPresent());
    }

    @Test
    public void testIsRequiredIsTrueForRequiredStrength() {
        Optional<Boolean> result = accessorWithStrength(Enumerations.BindingStrength.REQUIRED).isRequired();

        assertTrue(result.isPresent());
        assertEquals(Boolean.TRUE, result.get());
        assertTrue(result.get().booleanValue());
    }

    @Test
    public void testIsRequiredIsFalseForExtensibleStrength() {
        Optional<Boolean> result = accessorWithStrength(Enumerations.BindingStrength.EXTENSIBLE).isRequired();

        assertTrue(result.isPresent());
        assertEquals(Boolean.FALSE, result.get());
    }

    @Test
    public void testIsRequiredIsFalseForPreferredStrength() {
        Optional<Boolean> result = accessorWithStrength(Enumerations.BindingStrength.PREFERRED).isRequired();

        assertTrue(result.isPresent());
        assertEquals(Boolean.FALSE, result.get());
    }

    @Test
    public void testIsRequiredIsFalseForExampleStrength() {
        Optional<Boolean> result = accessorWithStrength(Enumerations.BindingStrength.EXAMPLE).isRequired();

        assertTrue(result.isPresent());
        assertEquals(Boolean.FALSE, result.get());
    }

    /* ================================================================== */
    /* getStrength()                                                       */
    /* ================================================================== */

    @Test
    public void testGetStrengthIsEmptyWhenStrengthMissing() {
        Optional<BindingStrength> result = accessorFor(newComponent()).getStrength();

        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetStrengthMapsRequired() {
        assertEquals(Optional.of(BindingStrength.REQUIRED),
                accessorWithStrength(Enumerations.BindingStrength.REQUIRED).getStrength());
    }

    @Test
    public void testGetStrengthMapsExtensible() {
        assertEquals(Optional.of(BindingStrength.EXTENSIBLE),
                accessorWithStrength(Enumerations.BindingStrength.EXTENSIBLE).getStrength());
    }

    @Test
    public void testGetStrengthMapsPreferred() {
        assertEquals(Optional.of(BindingStrength.PREFERRED),
                accessorWithStrength(Enumerations.BindingStrength.PREFERRED).getStrength());
    }

    @Test
    public void testGetStrengthMapsExample() {
        assertEquals(Optional.of(BindingStrength.EXAMPLE),
                accessorWithStrength(Enumerations.BindingStrength.EXAMPLE).getStrength());
    }

    /**
     * Covers the whole switch statement: every HAPI constant must land in a
     * dedicated {@code case} (i.e. never in the {@code default:} branch) and the
     * boolean projection of {@link ElementDefinitionBindingComponentAccessorR5#isRequired()}
     * must stay consistent with {@link ElementDefinitionBindingComponentAccessorR5#getStrength()}.
     */
    @Test
    public void testEveryHapiStrengthIsMappedAndConsistentWithIsRequired() {
        for (Enumerations.BindingStrength hapiStrength : EnumSet.allOf(Enumerations.BindingStrength.class)) {
            ElementDefinitionBindingComponentAccessorR5 accessor = accessorWithStrength(hapiStrength);

            Optional<BindingStrength> mapped = accessor.getStrength();
            assertTrue("HAPI strength " + hapiStrength + " must be mapped", mapped.isPresent());
            assertEquals(hapiStrength.name(), mapped.get().name());

            Optional<Boolean> required = accessor.isRequired();
            assertTrue("isRequired() must be present for strength " + hapiStrength, required.isPresent());
            assertEquals(hapiStrength == Enumerations.BindingStrength.REQUIRED, required.get().booleanValue());
        }
    }

    /* ================================================================== */
    /* getValueSet()                                                       */
    /* ================================================================== */

    @Test
    public void testGetValueSetIsEmptyWhenValueSetMissing() {
        Optional<String> result = accessorFor(newComponent()).getValueSet();

        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetValueSetReturnsConfiguredCanonicalUri() {
        ElementDefinitionBindingComponentAccessorR5 accessor =
                accessorFor(newComponent().setValueSet(VALUE_SET_URL));

        Optional<String> result = accessor.getValueSet();

        assertTrue(result.isPresent());
        assertEquals(VALUE_SET_URL, result.get());
    }

    @Test
    public void testStrengthAndValueSetAreIndependent() {
        ElementDefinitionBindingComponentAccessorR5 onlyStrength =
                accessorFor(newComponent().setStrength(Enumerations.BindingStrength.REQUIRED));
        assertTrue(onlyStrength.isRequired().get().booleanValue());
        assertFalse("no value set configured", onlyStrength.getValueSet().isPresent());

        ElementDefinitionBindingComponentAccessorR5 onlyValueSet =
                accessorFor(newComponent().setValueSet(VALUE_SET_URL));
        assertFalse("no strength configured", onlyValueSet.isRequired().isPresent());
        assertFalse(onlyValueSet.getStrength().isPresent());
        assertEquals(VALUE_SET_URL, onlyValueSet.getValueSet().get());
    }

    /* ================================================================== */
    /* edge cases                                                          */
    /* ================================================================== */

    @Test
    public void testRepeatedInvocationsAreIdempotent() {
        ElementDefinitionBindingComponentAccessorR5 accessor =
                accessorFor(newComponent().setValueSet(VALUE_SET_URL)
                        .setStrength(Enumerations.BindingStrength.PREFERRED));

        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
        assertEquals(Optional.of(BindingStrength.PREFERRED), accessor.getStrength());
        assertEquals(Optional.of(BindingStrength.PREFERRED), accessor.getStrength());
        assertEquals(Optional.of(VALUE_SET_URL), accessor.getValueSet());
        assertEquals(Optional.of(VALUE_SET_URL), accessor.getValueSet());
    }

    /**
     * The accessor is a thin live wrapper: changes made directly on the wrapped
     * model object must become visible through the accessors.
     */
    @Test
    public void testAccessorReflectsLaterMutationOfWrappedComponent() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        ElementDefinitionBindingComponentAccessorR5 accessor = accessorFor(component);

        assertFalse(accessor.isRequired().isPresent());
        assertFalse(accessor.getStrength().isPresent());
        assertFalse(accessor.getValueSet().isPresent());

        component.setValueSet("http://example.org/fhir/ValueSet/local");
        assertEquals("http://example.org/fhir/ValueSet/local", accessor.getValueSet().orElse(null));

        component.setStrength(Enumerations.BindingStrength.EXAMPLE);
        assertEquals(Optional.of(BindingStrength.EXAMPLE), accessor.getStrength());
        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());

        component.setStrength(Enumerations.BindingStrength.REQUIRED);
        assertEquals(Optional.of(Boolean.TRUE), accessor.isRequired());
    }

    @Test
    public void testClearingStrengthResetsIsRequiredAndGetStrength() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent()
                .setValueSet(VALUE_SET_URL)
                .setStrength(Enumerations.BindingStrength.REQUIRED);
        ElementDefinitionBindingComponentAccessorR5 accessor = accessorFor(component);

        assertEquals(Optional.of(Boolean.TRUE), accessor.isRequired());
        assertEquals(Optional.of(BindingStrength.REQUIRED), accessor.getStrength());

        component.setStrength(null);
        assertFalse("HAPI must report the element as absent", component.hasStrength());

        assertFalse(accessor.isRequired().isPresent());
        assertFalse(accessor.getStrength().isPresent());
        assertEquals("the value set must stay untouched",
                Optional.of(VALUE_SET_URL), accessor.getValueSet());
    }

    @Test
    public void testClearingValueSetResetsGetValueSet() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent()
                .setValueSet(VALUE_SET_URL)
                .setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        ElementDefinitionBindingComponentAccessorR5 accessor = accessorFor(component);

        assertEquals(Optional.of(VALUE_SET_URL), accessor.getValueSet());

        component.setValueSet(null);
        assertFalse(component.hasValueSet());

        assertFalse(accessor.getValueSet().isPresent());
        assertEquals("strength must stay untouched",
                Optional.of(BindingStrength.EXTENSIBLE), accessor.getStrength());
    }

    @Test
    public void testEmptyValueSetStringIsTreatedAsAbsent() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent().setValueSet("");

        assertFalse("HAPI normalises the empty string to 'absent'", component.hasValueSet());
        assertFalse(accessorFor(component).getValueSet().isPresent());
    }

    @Test
    public void testWhitespaceOnlyValueSetIsReturnedVerbatim() {
        ElementDefinitionBindingComponentAccessorR5 accessor =
                accessorFor(newComponent().setValueSet(" "));

        assertTrue("a blank URI is still a value for HAPI", accessor.getValueSet().isPresent());
        assertEquals(" ", accessor.getValueSet().get());
    }

    @Test
    public void testLongCanonicalValueSetUriRoundTrip() {
        StringBuilder longUri = new StringBuilder("http://tx.fhir.org/r4/ValueSet/");
        for (int i = 0; i < 64; i++) {
            longUri.append("segment-").append(i).append('/');
        }
        String uri = longUri.toString();

        assertEquals(uri, accessorFor(newComponent().setValueSet(uri)).getValueSet().orElse(null));
    }

    @Test
    public void testSpecialCharactersAndUnicodeInValueSetArePreserved() {
        String uri = "http://example.org/fhir/ValueSet/örder~mäßig?version=1.2.3#local";

        assertEquals(uri, accessorFor(newComponent().setValueSet(uri)).getValueSet().orElse(null));
    }

    @Test
    public void testLastStrengthAssignmentWins() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        ElementDefinitionBindingComponentAccessorR5 accessor = accessorFor(component);

        component.setStrength(Enumerations.BindingStrength.EXAMPLE);
        assertEquals(Optional.of(BindingStrength.EXAMPLE), accessor.getStrength());

        component.setStrength(Enumerations.BindingStrength.REQUIRED);
        assertEquals(Optional.of(BindingStrength.REQUIRED), accessor.getStrength());
        assertEquals(Optional.of(Boolean.TRUE), accessor.isRequired());

        component.setStrength(Enumerations.BindingStrength.PREFERRED);
        assertEquals(Optional.of(BindingStrength.PREFERRED), accessor.getStrength());
        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
    }

    @Test
    public void testTwoAccessorsWrappingTheSameComponentAgree() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent()
                .setValueSet(VALUE_SET_URL)
                .setStrength(Enumerations.BindingStrength.EXTENSIBLE);

        ElementDefinitionBindingComponentAccessorR5 first = accessorFor(component);
        ElementDefinitionBindingComponentAccessorR5 second = accessorFor(component);

        assertEquals(first.isRequired(), second.isRequired());
        assertEquals(first.getStrength(), second.getStrength());
        assertEquals(first.getValueSet(), second.getValueSet());
    }

    @Test
    public void testTwoAccessorsWrappingEqualComponentsBehaveIdentically() {
        ElementDefinitionBindingComponentAccessorR5 first = accessorFor(newComponent()
                .setValueSet(VALUE_SET_URL)
                .setStrength(Enumerations.BindingStrength.PREFERRED));
        ElementDefinitionBindingComponentAccessorR5 second = accessorFor(newComponent()
                .setValueSet(VALUE_SET_URL)
                .setStrength(Enumerations.BindingStrength.PREFERRED));

        assertEquals(Optional.of(Boolean.FALSE), first.isRequired());
        assertEquals(first.isRequired(), second.isRequired());
        assertEquals(first.getStrength(), second.getStrength());
        assertEquals(first.getValueSet(), second.getValueSet());
    }

    @Test
    public void testGettersDoNotModifyTheWrappedComponent() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent()
                .setValueSet(VALUE_SET_URL)
                .setStrength(Enumerations.BindingStrength.PREFERRED);
        ElementDefinitionBindingComponentAccessorR5 accessor = accessorFor(component);

        accessor.isRequired();
        accessor.getStrength();
        accessor.getValueSet();
        accessor.isRequired();
        accessor.getValueSet();

        assertTrue(component.hasStrength());
        assertEquals(Enumerations.BindingStrength.PREFERRED, component.getStrength());
        assertTrue(component.hasValueSet());
        assertEquals(VALUE_SET_URL, component.getValueSet());
    }

    @Test
    public void testUnrelatedBackbonePropertiesDoNotAffectResults() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setId("some-binding-id");

        ElementDefinitionBindingComponentAccessorR5 accessor = accessorFor(component);

        assertFalse(accessor.isRequired().isPresent());
        assertFalse(accessor.getStrength().isPresent());
        assertFalse(accessor.getValueSet().isPresent());
    }

    /**
     * Guards the mapping table used by {@code getStrength()}: the library enum must
     * provide a constant for every HAPI constant (plus the explicit {@code NULL}).
     */
    @Test
    public void testLibraryBindingStrengthCoversAllHapiStrengths() {
        Set<String> libraryNames = new HashSet<>();
        for (BindingStrength libraryStrength : BindingStrength.values()) {
            libraryNames.add(libraryStrength.name());
        }

        for (Enumerations.BindingStrength hapiStrength : EnumSet.allOf(Enumerations.BindingStrength.class)) {
            assertTrue("library enum misses constant " + hapiStrength.name(),
                    libraryNames.contains(hapiStrength.name()));
        }
        assertTrue("an explicit NULL constant is part of the contract",
                libraryNames.contains(BindingStrength.NULL.name()));
    }
}
