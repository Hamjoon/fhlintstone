package de.fhlintstone.accessors.dependencies;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Enumerations.BindingStrength;
import org.hl7.fhir.r4.model.Enumerations.BindingStrength;

@ExtendWith(MockitoExtension.class)
class DependencyResourceVisitorR4_visitElementDefinitionBase_Test {

    private static final String LOCATION = "Patient.name";

    private static final String VALUE_SET_URL = "http://example.com/fhir/ValueSet/name-use";

    private static DependencyResourceVisitorR4 sharedFixtureMarker;

    private DependencyResourceVisitorR4 visitor;

    private IDependencyCollector mockCollector;

    /**
     * All binding strengths that fall into the {@code default} branch of the switch statement,
     * i.e. every strength which is neither {@code NULL} nor {@code EXAMPLE}.
     */
    private static final BindingStrength[] CHECKED_STRENGTHS = { BindingStrength.REQUIRED, BindingStrength.EXTENSIBLE, BindingStrength.PREFERRED };

    @BeforeAll
    static void setupBeforeAll() {
        // No shared expensive resources are required for this unit under test.
        // A trivial instance is created only to make sure the default constructor is usable.
        sharedFixtureMarker = new DependencyResourceVisitorR4();
        assertNotNull(sharedFixtureMarker, "DependencyResourceVisitorR4 must be instantiable");
    }

    @BeforeEach
    void setupBeforeEach() {
        visitor = new DependencyResourceVisitorR4();
        mockCollector = mock(IDependencyCollector.class);
        assertNotNull(visitor);
        assertNotNull(mockCollector);
    }

    @AfterEach
    void teardownAfterEach() {
        // release references so no state leaks between tests
        mockCollector = null;
        visitor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedFixtureMarker = null;
    }

    private static BindingStrength ext_placeholder() {
        return BindingStrength.PREFERRED;
    }

    /**
     * Builds an {@link ElementDefinition} whose binding component carries the given strength and -
     * if {@code valueSetUrl != null} - a ValueSet reference.
     */
    private static ElementDefinition elementDefinitionWithBinding(BindingStrength strength, String valueSetUrl) throws Exception {
        final ElementDefinition elementDefinition = new ElementDefinition();
        final ElementDefinition.ElementDefinitionBindingComponent binding = elementDefinition.getBinding();
        binding.setStrength(strength);
        if (valueSetUrl != null) {
            binding.setValueSet(valueSetUrl);
        }
        return elementDefinition;
    }

    @Test
    @DisplayName("Given a binding with a ValueSet and a real binding strength, when visiting the element definition, then the ValueSet is collected as BINDING_VALUE_SET")
    void testVisitElementDefinitionBase_withBindingValueSetAndStrength_collectsValueSet() throws DependencyException {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(LOCATION);
        final ElementDefinition.ElementDefinitionBindingComponent binding = elementDefinition.getBinding();
        binding.setStrength(BindingStrength.REQUIRED);
        binding.setValueSet(VALUE_SET_URL);
        // when
        visitor.visitElementDefinitionBase(elementDefinition, mockCollector, LOCATION);
        // then
        final ArgumentCaptor<String> captured = ArgumentCaptor.forClass(String.class);
        verify(mockCollector, times(1)).collect(captured.capture(), eq(IDependency.Origin.BINDING_VALUE_SET));
        assertSame(binding.getValueSet(), captured.getValue());
        assertEquals(VALUE_SET_URL, binding.getValueSet());
        verifyNoMoreInteractions(mockCollector);
    }

    @Test
    @DisplayName("Given a binding with strength EXAMPLE, when visiting the element definition, then no dependency is collected")
    void testVisitElementDefinitionBase_withExampleStrength_collectsNothing() throws DependencyException {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(LOCATION);
        final ElementDefinition.ElementDefinitionBindingComponent binding = elementDefinition.getBinding();
        binding.setStrength(BindingStrength.EXAMPLE);
        binding.setValueSet(VALUE_SET_URL);
        // when
        visitor.visitElementDefinitionBase(elementDefinition, mockCollector, LOCATION);
        // then
        verify(mockCollector, never()).collect(any(), any());
        verifyNoInteractions(mockCollector);
    }

    @Test
    @DisplayName("Given a binding without a strength, when visiting the element definition, then the binding is ignored")
    void testVisitElementDefinitionBase_withoutStrength_collectsNothing() throws DependencyException {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(LOCATION);
        final ElementDefinition.ElementDefinitionBindingComponent binding = elementDefinition.getBinding();
        assertFalse(binding.hasStrength(), "binding strength must not be set for this scenario");
        binding.setValueSet(VALUE_SET_URL);
        // when
        visitor.visitElementDefinitionBase(elementDefinition, mockCollector, LOCATION);
        // then
        verify(mockCollector, never()).collect(any(), any());
        verifyNoInteractions(mockCollector);
    }

    @Test
    @DisplayName("Given a binding with strength but without a ValueSet, when visiting the element definition, then no dependency is collected")
    void testVisitElementDefinitionBase_withStrengthWithoutValueSet_collectsNothing() throws DependencyException {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(LOCATION);
        final ElementDefinition.ElementDefinitionBindingComponent binding = elementDefinition.getBinding();
        binding.setStrength(BindingStrength.PREFERRED);
        assertFalse(binding.hasValueSet(), "binding must not contain a ValueSet for this scenario");
        // when
        visitor.visitElementDefinitionBase(elementDefinition, mockCollector, LOCATION);
        // then
        verify(mockCollector, never()).collect(any(), any());
        verifyNoInteractions(mockCollector);
    }

    @Test
    @DisplayName("Given an element definition without any binding, when visiting the element definition, then no dependency is collected")
    void testVisitElementDefinitionBase_withoutBinding_collectsNothing() throws DependencyException {
        // given
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.identifier.use");
        // when
        visitor.visitElementDefinitionBase(elementDefinition, mockCollector, LOCATION);
        // then
        assertNull(elementDefinition.getBinding().getStrength(), "no binding strength expected");
        verify(mockCollector, never()).collect(any(), any());
        verifyNoInteractions(mockCollector);
    }

    @Test
    @DisplayName("Given several element definitions with ValueSet bindings, when visiting each one, then every ValueSet is collected once")
    void testVisitElementDefinitionBase_multipleElements_collectsEveryValueSet() throws DependencyException {
        // given
        final String secondValueSetUrl = "http://example.com/fhir/ValueSet/administrative-gender";
        final ElementDefinition first = new ElementDefinition();
        first.getBinding().setStrength(BindingStrength.REQUIRED);
        first.getBinding().setValueSet(VALUE_SET_URL);
        final ElementDefinition second = new ElementDefinition();
        second.getBinding().setStrength(ext_placeholder());
        second.getBinding().setValueSet(secondValueSetUrl);
        // when
        visitor.visitElementDefinitionBase(first, mockCollector, LOCATION + "[0]");
        visitor.visitElementDefinitionBase(second, mockCollector, LOCATION + "[1]");
        // then
        verify(mockCollector, times(1)).collect(same(first.getBinding().getValueSet()), eq(IDependency.Origin.BINDING_VALUE_SET));
        verify(mockCollector, times(1)).collect(same(second.getBinding().getValueSet()), eq(IDependency.Origin.BINDING_VALUE_SET));
        verifyNoMoreInteractions(mockCollector);
    }

    /**
     * Group 1 - covers the false branch of the ternary operator ({@code binding.hasStrength()} == false
     * leads to {@link BindingStrength#NULL}) as well as an explicitly assigned {@code NULL} strength.
     * In both situations the binding must be silently ignored - even when a ValueSet reference exists.
     */
    @Test
    @DisplayName("Group 1: a binding without strength (or with an explicit NULL strength) is ignored")
    void testVisitElementDefinitionBase_whenStrengthIsNullOrExplicitlyNull_thenBindingIsIgnored() throws Exception {
        // ---- case 1a: binding component exists, but no strength has been assigned -------------
        final ElementDefinition withoutStrength = new ElementDefinition();
        final ElementDefinition.ElementDefinitionBindingComponent binding = withoutStrength.getBinding();
        binding.setValueSet(VALUE_SET_URL);
        assertFalse(binding.hasStrength(), "precondition: no binding strength has been assigned");
        assertTrue(binding.hasValueSet(), "precondition: a ValueSet reference is present but must be ignored");
        // when
        visitor.visitElementDefinitionBase(withoutStrength, mockCollector, "Patient.identifier");
        // then: the binding is dropped, the collector is never touched
        verify(mockCollector, never()).collect(any(), any());
        verifyNoInteractions(mockCollector);
        // ---- case 1b: strength is explicitly set to BindingStrength.NULL ----------------------
        clearInvocations(mockCollector);
        final ElementDefinition explicitNullStrength = elementDefinitionWithBinding(BindingStrength.NULL, "http://example.org/ValueSet/x");
        assertTrue(explicitNullStrength.getBinding().hasValueSet(), "precondition: the ValueSet is present, the NULL arm of the switch must still win");
        // when
        visitor.visitElementDefinitionBase(explicitNullStrength, mockCollector, "Observation.code");
        // then: branch precedence - the switch short-circuits before the hasValueSet() check
        verifyNoInteractions(mockCollector);
    }

    /**
     * Group 2 - covers the {@code case BindingStrength.EXAMPLE} arm: example bindings are only logged
     * and therefore never turned into a dependency, no matter whether a ValueSet is defined or not.
     */
    @Test
    @DisplayName("Group 2: a binding with EXAMPLE strength is skipped, regardless of a present ValueSet")
    void testVisitElementDefinitionBase_whenStrengthIsExample_thenBindingIsSkipped() throws Exception {
        // given: an example binding that does carry a ValueSet reference
        final ElementDefinition exampleBinding = elementDefinitionWithBinding(BindingStrength.EXAMPLE, "http://example.org/ValueSet/example");
        assertTrue(exampleBinding.getBinding().hasValueSet(), "precondition: the example binding references a ValueSet");
        // when
        visitor.visitElementDefinitionBase(exampleBinding, mockCollector, "Encounter.type");
        // then
        verify(mockCollector, never()).collect(any(), any());
        verifyNoInteractions(mockCollector);
        // given: an example binding without any ValueSet reference (identical expected outcome)
        clearInvocations(mockCollector);
        final ElementDefinition exampleWithoutValueSet = elementDefinitionWithBinding(BindingStrength.EXAMPLE, null);
        // when
        visitor.visitElementDefinitionBase(exampleWithoutValueSet, mockCollector, "Encounter.type");
        // then
        verifyNoInteractions(mockCollector);
    }

    /**
     * Group 3 - covers the {@code default} arm of the switch combined with the true branch of
     * {@code if (binding.hasValueSet())} for every remaining strength value (REQUIRED, EXTENSIBLE, PREFERRED).
     * The referenced ValueSet must be handed to the collector exactly once with origin BINDING_VALUE_SET.
     */
    @Test
    @DisplayName("Group 3: checked bindings with a ValueSet forward the ValueSet as BINDING_VALUE_SET dependency")
    void testVisitElementDefinitionBase_whenCheckedStrengthWithValueSet_thenValueSetIsCollected() throws Exception {
        for (final BindingStrength strength : CHECKED_STRENGTHS) {
            // given
            clearInvocations(mockCollector);
            final ElementDefinition elementDefinition = elementDefinitionWithBinding(strength, VALUE_SET_URL);
            assertTrue(elementDefinition.getBinding().hasValueSet(), "precondition: a ValueSet is configured");
            // when
            visitor.visitElementDefinitionBase(elementDefinition, mockCollector, LOCATION);
            // then: exactly one dependency, carrying the very ValueSet reference of the binding
            verify(mockCollector, times(1)).collect(eq(elementDefinition.getBinding().getValueSet()), eq(IDependency.Origin.BINDING_VALUE_SET));
            verifyNoMoreInteractions(mockCollector);
        }
    }

    /**
     * Group 4 - covers the {@code else} branch inside the {@code default} arm: a checked binding without
     * a ValueSet only produces a warning ("dependency graph may be incomplete") but no dependency.
     */
    @Test
    @DisplayName("Group 4: checked bindings without a ValueSet produce no dependency")
    void testVisitElementDefinitionBase_whenCheckedStrengthWithoutValueSet_thenNothingIsCollected() throws Exception {
        for (final BindingStrength strength : CHECKED_STRENGTHS) {
            // given
            clearInvocations(mockCollector);
            final ElementDefinition elementDefinition = elementDefinitionWithBinding(strength, null);
            assertFalse(elementDefinition.getBinding().hasValueSet(), "precondition: no ValueSet is configured");
            // when
            visitor.visitElementDefinitionBase(elementDefinition, mockCollector, LOCATION);
            // then
            verify(mockCollector, never()).collect(any(), any());
            verifyNoInteractions(mockCollector);
        }
    }

    /**
     * Group 5 - verifies the error handling of the ValueSet branch: an exception thrown while collecting
     * the binding dependency bubbles up unchanged (it is neither swallowed nor wrapped).
     */
    @Test
    @DisplayName("Group 5: an exception raised by the collector is propagated unchanged")
    void testVisitElementDefinitionBase_whenCollectorThrows_thenExceptionIsPropagated() throws Exception {
        // given
        final ElementDefinition elementDefinition = elementDefinitionWithBinding(BindingStrength.PREFERRED, "http://example.org/ValueSet/pref");
        doThrow(new DependencyException("cannot resolve")).when(mockCollector).collect(any(), any());
        // when
        final DependencyException thrown = assertThrows(DependencyException.class, () -> visitor.visitElementDefinitionBase(elementDefinition, mockCollector, "CarePlan.activity.detail"));
        // then: the original failure is reported to the caller
        assertEquals("cannot resolve", thrown.getMessage());
        verify(mockCollector, times(1)).collect(eq(elementDefinition.getBinding().getValueSet()), eq(IDependency.Origin.BINDING_VALUE_SET));
        verifyNoMoreInteractions(mockCollector);
    }

    /**
     * Group 6 - the visitor delegates the interpretation of the binding's value[x] completely to the
     * HAPI model. Therefore exotic reference forms (urn:oid) are forwarded verbatim and no premature
     * resolution / URI validation happens inside {@code visitElementDefinitionBase}. Furthermore only a
     * single dependency is emitted, even if the value[x] slot has been written more than once.
     */
    @Test
    @DisplayName("Group 6: alternative ValueSet reference forms are forwarded untouched - exactly once")
    void testVisitElementDefinitionBase_alternativeValueSetForms_areForwardedExactlyOnce() throws Exception {
        // ---- case 6a: a non HTTP based canonical reference (urn:oid) --------------------------
        final ElementDefinition oidElement = elementDefinitionWithBinding(BindingStrength.PREFERRED, "urn:oid:1.2.276.0.76.11.1008");
        assertTrue(oidElement.getBinding().hasValueSet(), "precondition: the OID reference is recognised as a ValueSet");
        // when
        visitor.visitElementDefinitionBase(oidElement, mockCollector, "Device.udi");
        // then: the reference is delegated verbatim, no URISyntaxException is raised by the visitor
        verify(mockCollector, times(1)).collect(eq(oidElement.getBinding().getValueSet()), eq(IDependency.Origin.BINDING_VALUE_SET));
        verifyNoMoreInteractions(mockCollector);
        // ---- case 6b: the value[x] slot is written twice -> still exactly one dependency -------
        clearInvocations(mockCollector);
        final ElementDefinition overwritten = new ElementDefinition();
        final ElementDefinition.ElementDefinitionBindingComponent binding = overwritten.getBinding();
        binding.setStrength(BindingStrength.EXTENSIBLE);
        binding.setValueSet("http://example.org/ValueSet/first");
        binding.setValueSet("http://example.org/ValueSet/other");
        assertTrue(binding.hasValueSet(), "precondition: a ValueSet reference is resolvable");
        // when
        visitor.visitElementDefinitionBase(overwritten, mockCollector, "StructureDefinition.definition");
        // then: precedence is decided by the model, the visitor never collects twice
        verify(mockCollector, times(1)).collect(eq(binding.getValueSet()), eq(IDependency.Origin.BINDING_VALUE_SET));
        verifyNoMoreInteractions(mockCollector);
    }

    /**
     * Group 7a - the method performs no defensive null check: a {@code null} element definition must
     * fail fast with an unchecked {@link NullPointerException} instead of silently doing nothing.
     */
    @Test
    @DisplayName("Group 7a: a null ElementDefinition fails fast with a NullPointerException")
    void testVisitElementDefinitionBase_whenElementDefinitionIsNull_thenNullPointerIsThrown() {
        // given / when / then
        assertThrows(NullPointerException.class, () -> visitor.visitElementDefinitionBase(null, mockCollector, LOCATION));
        // no dependency handling has been started at all
        verifyNoInteractions(mockCollector);
    }

    /**
     * Group 7b - a broken/incomplete model object whose {@code getBinding()} yields {@code null} makes the
     * method dereference the binding component unconditionally; the switch is never entered and the
     * collector is not touched.
     */
    @Test
    @DisplayName("Group 7b: a null binding component fails fast with a NullPointerException")
    void testVisitElementDefinitionBase_whenBindingComponentIsNull_thenNullPointerIsThrown() {
        // given
        final ElementDefinition brokenElementDefinition = mock(ElementDefinition.class);
        when(brokenElementDefinition.getBinding()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> visitor.visitElementDefinitionBase(brokenElementDefinition, mockCollector, "Observation.code"));
        // the binding component was requested, but no dependency was collected
        verify(brokenElementDefinition, atLeastOnce()).getBinding();
        verifyNoInteractions(mockCollector);
    }
}
