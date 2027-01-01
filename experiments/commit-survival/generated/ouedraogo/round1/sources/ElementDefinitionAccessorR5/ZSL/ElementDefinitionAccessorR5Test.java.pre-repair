
/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.Type;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Comprehensive unit tests for {@link ElementDefinitionAccessorR5}.
 *
 * <p>All tested behaviour is exercised with real HAPI R5 model objects ({@link ElementDefinition},
 * {@link Type}) and real accessor instances where possible. Only the {@link IAccessorCache}
 * collaborator - which is a lookup service owned by the surrounding framework - is replaced by a
 * test double.</p>
 */
public class ElementDefinitionAccessorR5Test {

    private static final String ELEMENT_ID = "StructureDefinition.patient-bundle.element.0";
    private static final String ELEMENT_PATH = "Patient.name";
    private static final String MIN_VALUE_STRING = "3";
    private static final String MAX_VALUE = "*";
    private static final String DEFINITION_TEXT = "The name of a patient.";
    private static final String SHORT_TEXT = "Name of a patient";
    private static final String FIXED_SYSTEM = "http://hl7.org/fhir/resource-types";
    private static final String PATTERN_SYSTEM = "http://hl7.org/fhir/valueset-administrative-gender";
    private static final String VALUE_SET_URL = "http://hl7.org/fhir/ValueSet/administrative-gender";
    private static final String TYPE_REF_PATIENT = "http://hl7.org/fhir/StructureDefinition/Patient";
    private static final String TYPE_REF_OBSERVATION = "http://hl7.org/fhir/StructureDefinition/Observation";

    private IAccessorCache cache;
    private ElementDefinition elementDefinition;
    private ElementDefinitionAccessorR5 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.elementDefinition = new ElementDefinition();
        this.accessor = new ElementDefinitionAccessorR5(this.cache, this.elementDefinition);
    }

    private ElementDefinitionAccessorR5 accessorFor(final ElementDefinition definition) {
        return new ElementDefinitionAccessorR5(this.cache, definition);
    }

    private Type newType(final String system) {
        final Type type = new Type();
        type.setCode(system);
        return type;
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesNonNullAccessor() {
        assertNotNull(this.accessor);
        assertNotNull(accessorFor(new ElementDefinition()));
    }

    @Test
    public void testAccessorExtendsExpectedTypes() {
        assertTrue(this.accessor instanceof ElementDefinitionAccessorR5);
        assertTrue(this.accessor instanceof BackboneTypeAccessorR5);
        assertTrue(this.accessor instanceof TypeAccessorR5);
        assertTrue(this.accessor instanceof ElementAccessorR5);
        assertTrue(this.accessor instanceof IElementDefinitionAccessor);
        assertTrue(this.accessor instanceof IBackboneTypeAccessor);
        assertTrue(this.accessor instanceof ITypeAccessor);
        assertTrue(this.accessor instanceof IElementAccessor);
        assertTrue(this.accessor instanceof IBaseAccessor);
    }

    @Test
    public void testAccessorReflectsLaterChangesOfWrappedElementDefinition() {
        this.elementDefinition.setPath(ELEMENT_PATH);
        assertEquals(Optional.of(ELEMENT_PATH), this.accessor.getPath());

        this.elementDefinition.setPath("Patient.name.family");
        assertEquals(Optional.of("Patient.name.family"), this.accessor.getPath());

        this.elementDefinition.setId("another-id");
        assertEquals(Optional.of("another-id"), this.accessor.getId());

        this.elementDefinition.setMin(7);
        assertEquals(Optional.of(Integer.valueOf(7)), this.accessor.getMin());
    }

    @Test
    public void testAccessorIsReflexivelyEqual() {
        assertEquals(this.accessor, this.accessor);
        assertEquals(this.accessor.hashCode(), this.accessor.hashCode());
    }

    // ------------------------------------------------------------------
    // empty element definition
    // ------------------------------------------------------------------

    @Test
    public void testEmptyElementDefinitionYieldsEmptyOptionals() {
        assertFalse(this.accessor.getId().isPresent());
        assertFalse(this.accessor.getPath().isPresent());
        assertFalse(this.accessor.getMin().isPresent());
        assertFalse(this.accessor.getMax().isPresent());
        assertFalse(this.accessor.getDefinition().isPresent());
        assertFalse(this.accessor.getShort().isPresent());
        assertFalse(this.accessor.getFixed().isPresent());
        assertFalse(this.accessor.getPattern().isPresent());
        assertFalse(this.accessor.getBinding().isPresent());

        assertEquals(Optional.empty(), this.accessor.getId());
        assertEquals(Optional.empty(), this.accessor.getPath());
        assertEquals(Optional.empty(), this.accessor.getMin());
        assertEquals(Optional.empty(), this.accessor.getMax());
        assertEquals(Optional.empty(), this.accessor.getDefinition());
        assertEquals(Optional.empty(), this.accessor.getShort());
        assertEquals(Optional.empty(), this.accessor.getFixed());
        assertEquals(Optional.empty(), this.accessor.getPattern());
        assertEquals(Optional.empty(), this.accessor.getBinding());
    }

    @Test
    public void testEmptyElementDefinitionYieldsEmptyTypeList() {
        final ImmutableList<IElementTypeRefComponentAccessor> types = this.accessor.getType();
        assertNotNull(types);
        assertTrue(types.isEmpty());
        assertEquals(0, types.size());
    }

    // ------------------------------------------------------------------
    // getId()
    // ------------------------------------------------------------------

    @Test
    public void testGetIdReturnsValueIfPresent() {
        this.elementDefinition.setId(ELEMENT_ID);

        final Optional<String> id = this.accessor.getId();
        assertTrue(id.isPresent());
        assertEquals(ELEMENT_ID, id.get());
        assertEquals(Optional.of(ELEMENT_ID), id);
    }

    @Test
    public void testGetIdReturnsEmptyIfNotSet() {
        assertFalse(this.accessor.getId().isPresent());
    }

    // ------------------------------------------------------------------
    // getPath()
    // ------------------------------------------------------------------

    @Test
    public void testGetPathReturnsValueIfPresent() {
        this.elementDefinition.setPath(ELEMENT_PATH);

        final Optional<String> path = this.accessor.getPath();
        assertTrue(path.isPresent());
        assertEquals(ELEMENT_PATH, path.get());
        assertEquals(Optional.of(ELEMENT_PATH), path);
    }

    @Test
    public void testGetPathReturnsEmptyIfNotSet() {
        assertFalse(this.accessor.getPath().isPresent());
    }

    // ------------------------------------------------------------------
    // getMin()
    // ------------------------------------------------------------------

    @Test
    public void testGetMinReturnsValueIfPresent() {
        this.elementDefinition.setMin(Integer.parseInt(MIN_VALUE_STRING));

        final Optional<Integer> min = this.accessor.getMin();
        assertTrue(min.isPresent());
        assertEquals(Integer.valueOf(3), min.get());
        assertEquals(Optional.of(3), min);
    }

    @Test
    public void testGetMinReturnsZeroIfExplicitlySetToZero() {
        this.elementDefinition.setMin(0);

        final Optional<Integer> min = this.accessor.getMin();
        assertTrue(min.isPresent());
        assertEquals(Optional.of(0), min);
    }

    @Test
    public void testGetMinReturnsEmptyIfNotSet() {
        assertFalse(this.accessor.getMin().isPresent());
    }

    // ------------------------------------------------------------------
    // getMax()
    // ------------------------------------------------------------------

    @Test
    public void testGetMaxReturnsValueIfPresent() {
        this.elementDefinition.setMax(MAX_VALUE);

        final Optional<String> max = this.accessor.getMax();
        assertTrue(max.isPresent());
        assertEquals(MAX_VALUE, max.get());
        assertEquals(Optional.of(MAX_VALUE), max);
    }

    @Test
    public void testGetMaxReturnsEmptyIfNotSet() {
        assertFalse(this.accessor.getMax().isPresent());
    }

    // ------------------------------------------------------------------
    // getDefinition()
    // ------------------------------------------------------------------

    @Test
    public void testGetDefinitionReturnsValueIfPresent() {
        this.elementDefinition.setDefinition(DEFINITION_TEXT);

        final Optional<String> definition = this.accessor.getDefinition();
        assertTrue(definition.isPresent());
        assertEquals(DEFINITION_TEXT, definition.get());
        assertEquals(Optional.of(DEFINITION_TEXT), definition);
    }

    @Test
    public void testGetDefinitionReturnsEmptyIfNotSet() {
        assertFalse(this.accessor.getDefinition().isPresent());
    }

    // ------------------------------------------------------------------
    // getShort()
    // ------------------------------------------------------------------

    @Test
    public void testGetShortReturnsValueIfPresent() {
        this.elementDefinition.setShort(SHORT_TEXT);

        final Optional<String> shortText = this.accessor.getShort();
        assertTrue(shortText.isPresent());
        assertEquals(SHORT_TEXT, shortText.get());
        assertEquals(Optional.of(SHORT_TEXT), shortText);
    }

    @Test
    public void testGetShortReturnsEmptyIfNotSet() {
        assertFalse(this.accessor.getShort().isPresent());
    }

    // ------------------------------------------------------------------
    // getFixed()
    // ------------------------------------------------------------------

    @Test
    public void testGetFixedReturnsTypeAccessorIfPresent() {
        final Type fixed = this.newType(FIXED_SYSTEM);
        this.elementDefinition.setFixed(fixed);

        final ITypeAccessor expected = new TypeAccessorR5(this.cache, fixed);
        Mockito.when(this.cache.getAccessor(fixed, ITypeAccessor.class)).thenReturn(expected);

        final Optional<ITypeAccessor> result = this.accessor.getFixed();
        assertTrue(result.isPresent());
        assertSame(expected, result.get());
    }

    @Test
    public void testGetFixedReturnsEmptyIfNotSet() {
        assertFalse(this.accessor.getFixed().isPresent());
    }

    // ------------------------------------------------------------------
    // getPattern()
    // ------------------------------------------------------------------

    @Test
    public void testGetPatternReturnsTypeAccessorIfPresent() {
        final Type pattern = this.newType(PATTERN_SYSTEM);
        this.elementDefinition.setPattern(pattern);

        final ITypeAccessor expected = new TypeAccessorR5(this.cache, pattern);
        Mockito.when(this.cache.getAccessor(pattern, ITypeAccessor.class)).thenReturn(expected);

        final Optional<ITypeAccessor> result = this.accessor.getPattern();
        assertTrue(result.isPresent());
        assertSame(expected, result.get());
    }

    @Test
    public void testGetPatternReturnsEmptyIfNotSet() {
        assertFalse(this.accessor.getPattern().isPresent());
    }

    @Test
    public void testGetFixedAndPatternAreIndependent() {
        final Type fixed = this.newType(FIXED_SYSTEM);
        final Type pattern = this.newType(PATTERN_SYSTEM);
        this.elementDefinition.setFixed(fixed);
        this.elementDefinition.setPattern(pattern);

        final ITypeAccessor fixedAccessor = new TypeAccessorR5(this.cache, fixed);
        final ITypeAccessor patternAccessor = new TypeAccessorR5(this.cache, pattern);
        Mockito.when(this.cache.getAccessor(fixed, ITypeAccessor.class)).thenReturn(fixedAccessor);
        Mockito.when(this.cache.getAccessor(pattern, ITypeAccessor.class)).thenReturn(patternAccessor);

        assertSame(fixedAccessor, this.accessor.getFixed().orElseThrow(() -> new AssertionError("fixed missing")));
        assertSame(patternAccessor, this.accessor.getPattern().orElseThrow(() -> new AssertionError("pattern missing")));
    }

    // ------------------------------------------------------------------
    // getBinding()
    // ------------------------------------------------------------------

    @Test
    public void testGetBindingReturnsComponentAccessorIfPresent() {
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setValueSet(VALUE_SET_URL);
        this.elementDefinition.setBinding(binding);

        final IElementDefinitionBindingComponentAccessor expected =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(binding, IElementDefinitionBindingComponentAccessor.class))
                .thenReturn(expected);

        final Optional<IElementDefinitionBindingComponentAccessor> result = this.accessor.getBinding();
        assertTrue(result.isPresent());
        assertSame(expected, result.get());
    }

    @Test
    public void testGetBindingReturnsEmptyIfNotSet() {
        assertFalse(this.accessor.getBinding().isPresent());
    }

    // ------------------------------------------------------------------
    // getType()
    // ------------------------------------------------------------------

    @Test
    public void testGetTypeReturnsEmptyListIfNoTypesAreSet() {
        assertThat(this.accessor.getType(), Matchers.empty());
    }

    @Test
    public void testGetTypeReturnsSingleTypeAccessor() {
        final ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        typeRef.setCode(TYPE_REF_PATIENT);
        this.elementDefinition.setType(Arrays.asList(typeRef));

        final IElementTypeRefComponentAccessor expected = Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(typeRef, IElementTypeRefComponentAccessor.class)).thenReturn(expected);

        final ImmutableList<IElementTypeRefComponentAccessor> result = this.accessor.getType();
        assertEquals(1, result.size());
        assertSame(expected, result.get(0));
        assertThat(result, Matchers.contains(expected));
    }

    @Test
    public void testGetTypePreservesOrderOfAllTypeRefs() {
        final ElementDefinition.TypeRefComponent patient = new ElementDefinition.TypeRefComponent();
        patient.setCode(TYPE_REF_PATIENT);
        final ElementDefinition.TypeRefComponent observation = new ElementDefinition.TypeRefComponent();
        observation.setCode(TYPE_REF_OBSERVATION);

        final List<ElementDefinition.TypeRefComponent> typeRefs = Arrays.asList(patient, observation);
        this.elementDefinition.setType(typeRefs);

        final IElementTypeRefComponentAccessor patientAccessor = Mockito.mock(IElementTypeRefComponentAccessor.class);
        final IElementTypeRefComponentAccessor observationAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(patient, IElementTypeRefComponentAccessor.class)).thenReturn(patientAccessor);
        Mockito.when(this.cache.getAccessor(observation, IElementTypeRefComponentAccessor.class))
                .thenReturn(observationAccessor);

        final ImmutableList<IElementTypeRefComponentAccessor> result = this.accessor.getType();
        assertEquals(2, result.size());
        assertSame(patientAccessor, result.get(0));
        assertSame(observationAccessor, result.get(1));
        assertThat(result, Matchers.contains(patientAccessor, observationAccessor));
    }

    @Test
    public void testGetTypeReflectsAddedTypeRefs() {
        final ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        typeRef.setCode(TYPE_REF_PATIENT);

        final IElementTypeRefComponentAccessor expected = Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(typeRef, IElementTypeRefComponentAccessor.class)).thenReturn(expected);

        assertEquals(0, this.accessor.getType().size());

        this.elementDefinition.setType(Arrays.asList(typeRef));

        final ImmutableList<IElementTypeRefComponentAccessor> result = this.accessor.getType();
        assertEquals(1, result.size());
        assertSame(expected, result.get(0));
    }

    // ------------------------------------------------------------------
    // combined usage
    // ------------------------------------------------------------------

    @Test
    public void testFullyPopulatedElementDefinition() {
        final Type fixed = this.newType(FIXED_SYSTEM);
        final Type pattern = this.newType(PATTERN_SYSTEM);
        final ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        binding.setValueSet(VALUE_SET_URL);
        final ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        typeRef.setCode(TYPE_REF_PATIENT);

        this.elementDefinition.setId(ELEMENT_ID);
        this.elementDefinition.setPath(ELEMENT_PATH);
        this.elementDefinition.setMin(1);
        this.elementDefinition.setMax("1");
        this.elementDefinition.setDefinition(DEFINITION_TEXT);
        this.elementDefinition.setShort(SHORT_TEXT);
        this.elementDefinition.setFixed(fixed);
        this.elementDefinition.setPattern(pattern);
        this.elementDefinition.setBinding(binding);
        this.elementDefinition.setType(Arrays.asList(typeRef));

        final ITypeAccessor fixedAccessor = new TypeAccessorR5(this.cache, fixed);
        final ITypeAccessor patternAccessor = new TypeAccessorR5(this.cache, pattern);
        final IElementDefinitionBindingComponentAccessor bindingAccessor =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        final IElementTypeRefComponentAccessor typeRefAccessor = Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(this.cache.getAccessor(fixed, ITypeAccessor.class)).thenReturn(fixedAccessor);
        Mockito.when(this.cache.getAccessor(pattern, ITypeAccessor.class)).thenReturn(patternAccessor);
        Mockito.when(this.cache.getAccessor(binding, IElementDefinitionBindingComponentAccessor.class))
                .thenReturn(bindingAccessor);
        Mockito.when(this.cache.getAccessor(typeRef, IElementTypeRefComponentAccessor.class)).thenReturn(typeRefAccessor);

        assertEquals(Optional.of(ELEMENT_ID), this.accessor.getId());
        assertEquals(Optional.of(ELEMENT_PATH), this.accessor.getPath());
        assertEquals(Optional.of(Integer.valueOf(1)), this.accessor.getMin());
        assertEquals(Optional.of("1"), this.accessor.getMax());
        assertEquals(Optional.of(DEFINITION_TEXT), this.accessor.getDefinition());
        assertEquals(Optional.of(SHORT_TEXT), this.accessor.getShort());
        assertEquals(Optional.of(fixedAccessor), this.accessor.getFixed());
        assertEquals(Optional.of(patternAccessor), this.accessor.getPattern());
        assertEquals(Optional.of(bindingAccessor), this.accessor.getBinding());
        assertThat(this.accessor.getType(), Matchers.contains(typeRefAccessor));
    }
}

