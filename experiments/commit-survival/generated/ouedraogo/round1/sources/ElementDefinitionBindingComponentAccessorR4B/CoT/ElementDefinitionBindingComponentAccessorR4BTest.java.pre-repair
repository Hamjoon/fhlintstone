package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.lang.reflect.Modifier;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.Enumerations;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link ElementDefinitionBindingComponentAccessorR4B}.
 *
 * <p>No mocking framework is used for the library types: a tiny hand written
 * {@link IAccessorCache} stub is used and all FHIR model objects are built with
 * their public constructors/setters.</p>
 */
public class ElementDefinitionBindingComponentAccessorR4BTest {

    /* ------------------------------------------------------------------ */
    /* helpers                                                             */
    /* ------------------------------------------------------------------ */

    /** Minimal, hand written cache implementation (no mocking). */
    private static final class StubAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private static ElementDefinition.ElementDefinitionBindingComponent newComponent() {
        return new ElementDefinition.ElementDefinitionBindingComponent();
    }

    private static ElementDefinitionBindingComponentAccessorR4B accessorFor(
            ElementDefinition.ElementDefinitionBindingComponent component) {
        return new ElementDefinitionBindingComponentAccessorR4B(new StubAccessorCache(), component);
    }

    private static ElementDefinitionBindingComponentAccessorR4B accessorWithStrength(
            Enumerations.BindingStrength strength) {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(strength);
        return accessorFor(component);
    }

    private static ElementDefinitionBindingComponentAccessorR4B accessorWithValueSet(String valueSet) {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet(valueSet);
        return accessorFor(component);
    }

    /* ------------------------------------------------------------------ */
    /* constructor                                                         */
    /* ------------------------------------------------------------------ */

    @Test
    public void testConstructorWrapsGivenComponentAndExposesFullInterfaceHierarchy() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet("http://example.org/fhir/ValueSet/test");

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);

        assertNotNull(accessor);
        assertTrue(accessor instanceof IElementDefinitionBindingComponentAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);

        // the wrapped component really is the one handed in
        assertEquals(Optional.of("http://example.org/fhir/ValueSet/test"), accessor.getValueSet());
    }

    @Test
    public void testConstructorAcceptsCompletelyEmptyComponent() {
        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(newComponent());

        assertNotNull(accessor);
        assertEquals(Optional.empty(), accessor.isRequired());
        assertEquals(Optional.empty(), accessor.getStrength());
        assertEquals(Optional.empty(), accessor.getValueSet());
    }

    @Test
    public void testClassIsDeclaredFinal() {
        assertTrue("accessor class must be final",
                Modifier.isFinal(ElementDefinitionBindingComponentAccessorR4B.class.getModifiers()));
    }

    /* ------------------------------------------------------------------ */
    /* isRequired()                                                        */
    /* ------------------------------------------------------------------ */

    @Test
    public void testIsRequiredReturnsTrueForRequiredStrength() {
        Optional<Boolean> result = accessorWithStrength(Enumerations.BindingStrength.REQUIRED).isRequired();

        assertTrue(result.isPresent());
        assertTrue(result.get().booleanValue());
        assertThat(result, Matchers.equalTo(Optional.<Boolean>of(Boolean.TRUE)));
    }

    @Test
    public void testIsRequiredReturnsFalseForExtensiblePreferredAndExample() {
        assertFalse(accessorWithStrength(Enumerations.BindingStrength.EXTENSIBLE).isRequired().get());
        assertFalse(accessorWithStrength(Enumerations.BindingStrength.PREFERRED).isRequired().get());
        assertFalse(accessorWithStrength(Enumerations.BindingStrength.EXAMPLE).isRequired().get());

        assertThat(accessorWithStrength(Enumerations.BindingStrength.EXTENSIBLE).isRequired(),
                Matchers.equalTo(Optional.<Boolean>of(Boolean.FALSE)));
    }

    @Test
    public void testIsRequiredIsEmptyWhenNoStrengthIsSet() {
        Optional<Boolean> result = accessorFor(newComponent()).isRequired();

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testIsRequiredIsIndependentOfValueSet() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet("http://example.org/fhir/ValueSet/administrative-gender");

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);

        assertEquals(Optional.empty(), accessor.isRequired());
        assertEquals(Optional.of("http://example.org/fhir/ValueSet/administrative-gender"),
                accessor.getValueSet());
    }

    /* ------------------------------------------------------------------ */
    /* getStrength()                                                       */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetStrengthMapsEveryKnownFhirStrength() {
        assertEquals(Optional.of(BindingStrength.REQUIRED),
                accessorWithStrength(Enumerations.BindingStrength.REQUIRED).getStrength());
        assertEquals(Optional.of(BindingStrength.EXTENSIBLE),
                accessorWithStrength(Enumerations.BindingStrength.EXTENSIBLE).getStrength());
        assertEquals(Optional.of(BindingStrength.PREFERRED),
                accessorWithStrength(Enumerations.BindingStrength.PREFERRED).getStrength());
        assertEquals(Optional.of(BindingStrength.EXAMPLE),
                accessorWithStrength(Enumerations.BindingStrength.EXAMPLE).getStrength());
    }

    @Test
    public void testGetStrengthIsEmptyWhenNoStrengthIsSet() {
        assertEquals(Optional.empty(), accessorFor(newComponent()).getStrength());
    }

    @Test
    public void testGetStrengthNeverMapsToThePlaceholderConstant() {
        for (Enumerations.BindingStrength fhirStrength
                : new Enumerations.BindingStrength[]{Enumerations.BindingStrength.REQUIRED,
                        Enumerations.BindingStrength.EXTENSIBLE,
                        Enumerations.BindingStrength.PREFERRED,
                        Enumerations.BindingStrength.EXAMPLE}) {
            Optional<BindingStrength> mapped = accessorWithStrength(fhirStrength).getStrength();

            assertTrue(mapped.isPresent());
            assertNotEquals("NULL placeholder must never be returned", BindingStrength.NULL, mapped.get());
        }
    }

    @Test
    public void testIsRequiredAndGetStrengthAreConsistent() {
        for (Enumerations.BindingStrength fhirStrength
                : new Enumerations.BindingStrength[]{Enumerations.BindingStrength.REQUIRED,
                        Enumerations.BindingStrength.EXTENSIBLE,
                        Enumerations.BindingStrength.PREFERRED,
                        Enumerations.BindingStrength.EXAMPLE}) {
            ElementDefinitionBindingComponentAccessorR4B accessor = accessorWithStrength(fhirStrength);

            Optional<Boolean> required = accessor.isRequired();
            Optional<BindingStrength> strength = accessor.getStrength();

            assertTrue(required.isPresent());
            assertTrue(strength.isPresent());
            assertEquals(Boolean.valueOf(Enumerations.BindingStrength.REQUIRED == fhirStrength), required);
            assertEquals(Boolean.valueOf(strength.get() == BindingStrength.REQUIRED), required);
        }
    }

    /* ------------------------------------------------------------------ */
    /* getValueSet()                                                       */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetValueSetReturnsConfiguredUri() {
        String uri = "http://hl7.org/fhir/ValueSet/administrative-gender";

        Optional<String> result = accessorWithValueSet(uri).getValueSet();

        assertTrue(result.isPresent());
        assertEquals(uri, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(uri)));
    }

    @Test
    public void testGetValueSetIsEmptyWhenNothingIsConfigured() {
        assertEquals(Optional.empty(), accessorFor(newComponent()).getValueSet());
    }

    @Test
    public void testGetValueSetKeepsVersionQualifierAndInnerBlanksUnchanged() {
        String uri = "http://example.org/fhir/ValueSet/my-codes|1.2.3";

        assertEquals(Optional.of(uri), accessorWithValueSet(uri).getValueSet());
    }

    @Test
    public void testGetValueSetHandlesLongAndNonAsciiUris() {
        StringBuilder longUri = new StringBuilder("http://example.org/fhir/ValueSet/");
        for (int i = 0; i < 200; i++) {
            longUri.append('a');
        }
        String unicodeUri = "http://example.org/fhir/ValueSet/gr\u00fc\u00dfe";

        assertEquals(Optional.of(longUri.toString()), accessorWithValueSet(longUri.toString()).getValueSet());
        assertEquals(Optional.of(unicodeUri), accessorWithValueSet(unicodeUri).getValueSet());
    }

    /* ------------------------------------------------------------------ */
    /* edge cases / error handling                                         */
    /* ------------------------------------------------------------------ */

    @Test
    public void testEmptyStringValueSetIsStillConsideredPresent() {
        ElementDefinitionBindingComponentAccessorR4B accessor = accessorWithValueSet("");

        assertTrue(accessor.getValueSet().isPresent());
        assertEquals("", accessor.getValueSet().get());
    }

    @Test
    public void testClearingStrengthRestoresEmptyResults() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.REQUIRED);
        component.setStrength((Enumerations.BindingStrength) null);

        assertFalse(component.hasStrength());

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);
        assertEquals(Optional.empty(), accessor.getStrength());
        assertEquals(Optional.empty(), accessor.isRequired());
    }

    @Test
    public void testSettingStrengthToNullEnumRemovesItAgain() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.PREFERRED);
        component.setStrength(Enumerations.BindingStrength.NULL);

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);

        assertEquals(Optional.empty(), accessor.getStrength());
        if (component.hasStrength()) {
            // defensive: the HAPI model always clears the field for NULL
            fail("strength should have been cleared");
        }
        assertEquals(Optional.empty(), accessor.isRequired());
    }

    @Test
    public void testClearingValueSetMakesItAbsentAgain() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet("http://example.org/fhir/ValueSet/temporary");

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);
        assertEquals(Optional.of("http://example.org/fhir/ValueSet/temporary"), accessor.getValueSet());

        component.setValueSet(null);

        assertFalse(component.hasValueSet());
        assertEquals(Optional.empty(), accessor.getValueSet());
    }

    @Test
    public void testChangesAppliedAfterConstructionAreVisible() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);

        assertEquals(Optional.empty(), accessor.isRequired());
        assertEquals(Optional.empty(), accessor.getStrength());
        assertEquals(Optional.empty(), accessor.getValueSet());

        component.setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        component.setValueSet("http://example.org/fhir/ValueSet/latest");

        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
        assertEquals(Optional.of(BindingStrength.EXTENSIBLE), accessor.getStrength());
        assertEquals(Optional.of("http://example.org/fhir/ValueSet/latest"), accessor.getValueSet());
    }

    @Test
    public void testTwoAccessorsOnTheSameComponentShareTheUnderlyingState() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        ElementDefinitionBindingComponentAccessorR4B first = accessorFor(component);
        ElementDefinitionBindingComponentAccessorR4B second = accessorFor(component);

        component.setStrength(Enumerations.BindingStrength.REQUIRED);
        component.setValueSet("http://example.org/fhir/ValueSet/shared");

        assertEquals(first.getValueSet(), second.getValueSet());
        assertEquals(first.isRequired(), second.isRequired());
        assertEquals(first.getStrength(), second.getStrength());
        assertEquals(Optional.of("http://example.org/fhir/ValueSet/shared"), second.getValueSet());
    }

    @Test
    public void testReadersDoNotModifyTheWrappedComponent() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.EXAMPLE);
        component.setValueSet("http://example.org/fhir/ValueSet/read-only");

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);

        Optional<Boolean> beforeRequired = accessor.isRequired();
        Optional<BindingStrength> beforeStrength = accessor.getStrength();
        Optional<String> beforeValueSet = accessor.getValueSet();

        // repeated calls are idempotent
        assertEquals(beforeRequired, accessor.isRequired());
        assertEquals(beforeStrength, accessor.getStrength());
        assertEquals(beforeValueSet, accessor.getValueSet());

        // model untouched
        assertTrue(component.hasStrength());
        assertEquals(Enumerations.BindingStrength.EXAMPLE, component.getStrength());
        assertEquals("http://example.org/fhir/ValueSet/read-only", component.getValueSet());
    }

    @Test
    public void testUnrelatedPropertiesSuchAsIdDoNotInfluenceTheResults() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setId("binding-1");
        component.setStrength(Enumerations.BindingStrength.PREFERRED);

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);

        assertEquals(Optional.of(BindingStrength.PREFERRED), accessor.getStrength());
        assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
        assertEquals(Optional.empty(), accessor.getValueSet());
    }

    @Test
    public void testToStringOfWrapperIsAvailable() {
        ElementDefinitionBindingComponentAccessorR4B accessor = accessorWithValueSet("http://example.org/fhir/ValueSet/x");

        assertNotNull(accessor.toString());
    }

    /* ------------------------------------------------------------------ */
    /* equals() / hashCode()                                               */
    /* ------------------------------------------------------------------ */

    @Test
    public void testEqualsIsReflexiveAndHashCodeIsStable() {
        ElementDefinitionBindingComponentAccessorR4B accessor =
                accessorWithStrength(Enumerations.BindingStrength.REQUIRED);

        assertEquals(accessor, accessor);
        int firstHash = accessor.hashCode();
        assertEquals(firstHash, accessor.hashCode());
    }

    @Test
    public void testEqualsRejectsNullAndForeignObjects() {
        ElementDefinitionBindingComponentAccessorR4B accessor =
                accessorWithStrength(Enumerations.BindingStrength.REQUIRED);

        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals("http://example.org/fhir/ValueSet/x"));
        assertFalse(accessor.equals(newComponent()));
    }

    @Test
    public void testSeparateWrappersAroundTheSameComponentAreNotEqual() {
        // @EqualsAndHashCode(callSuper = true) delegates to the superclass, whose
        // equals() is the identity based Object.equals() -> wrappers differ.
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR4B first = accessorFor(component);
        ElementDefinitionBindingComponentAccessorR4B second = accessorFor(component);

        assertNotEquals(first, second);
        assertEquals(first.getValueSet(), second.getValueSet());
    }

    @Test
    public void testEqualsWorksAcrossIdenticalComponentsThroughTheSameInstance() {
        ElementDefinition.ElementDefinitionBindingComponent component = newComponent();
        component.setValueSet("http://example.org/fhir/ValueSet/same-instance");

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(component);

        assertEquals(accessor, accessor);
        assertEquals(Optional.of("http://example.org/fhir/ValueSet/same-instance"), accessor.getValueSet());
        assertSame(accessor.getValueSet(), accessor.getValueSet().isPresent()
                ? Optional.of(accessor.getValueSet().get()) : Optional.<String>empty());
    }
}
