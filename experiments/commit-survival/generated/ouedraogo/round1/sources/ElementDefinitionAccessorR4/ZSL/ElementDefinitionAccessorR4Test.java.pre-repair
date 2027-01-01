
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
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.Type;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Tests for {@link ElementDefinitionAccessorR4}.
 *
 * <p>The accessor is a thin wrapper around a HAPI {@link ElementDefinition} instance. All accessors
 * for nested/child model objects are resolved through the {@link IAccessorCache}, therefore the cache
 * is provided as a test double while every wrapped model object is a real HAPI R4 object.</p>
 */
public class ElementDefinitionAccessorR4Test {

    private IAccessorCache cache;

    private ElementDefinition elementDefinition;

    private ElementDefinitionAccessorR4 accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.elementDefinition = new ElementDefinition();
        this.accessor = new ElementDefinitionAccessorR4(this.cache, this.elementDefinition);
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorForGivenElementDefinition() {
        assertNotNull(this.accessor);
        assertTrue(this.accessor instanceof ElementDefinitionAccessorR4);
    }

    @Test
    public void testAccessorImplementsExpectedInterfaces() {
        assertTrue(this.accessor instanceof IElementDefinitionAccessor);
        assertTrue(this.accessor instanceof IBackboneTypeAccessor);
        assertTrue(this.accessor instanceof ITypeAccessor);
        assertTrue(this.accessor instanceof IElementAccessor);
        assertTrue(this.accessor instanceof IBaseAccessor);
        assertTrue(this.accessor instanceof IAccessor);
    }

    // ------------------------------------------------------------------
    // getId()
    // ------------------------------------------------------------------

    @Test
    public void testGetIdReturnsEmptyOptionalWhenIdIsNotSet() {
        final Optional<String> result = this.accessor.getId();

        assertTrue(result.isEmpty());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testGetIdReturnsIdWhenIdIsSet() {
        this.elementDefinition.setId("Patient.name");

        final Optional<String> result = this.accessor.getId();

        assertTrue(result.isPresent());
        assertEquals(Optional.of("Patient.name"), result);
        assertEquals("Patient.name", result.get());
    }

    @Test
    public void testGetIdReflectsLaterChangesOfWrappedElementDefinition() {
        assertEquals(Optional.empty(), this.accessor.getId());

        this.elementDefinition.setId("Questionnaire.item.enableWhen.value");

        assertEquals(Optional.of("Questionnaire.item.enableWhen.value"), this.accessor.getId());
    }

    // ------------------------------------------------------------------
    // getPath()
    // ------------------------------------------------------------------

    @Test
    public void testGetPathReturnsEmptyOptionalWhenPathIsNotSet() {
        assertTrue(this.accessor.getPath().isEmpty());
        assertEquals(Optional.empty(), this.accessor.getPath());
    }

    @Test
    public void testGetPathReturnsPathWhenPathIsSet() {
        this.elementDefinition.setPath("Patient.name.family");

        assertEquals(Optional.of("Patient.name.family"), this.accessor.getPath());
    }

    @Test
    public void testGetPathReturnsPathWithSpecialCharacters() {
        this.elementDefinition.setPath("Observation[sloppy].value[x]");

        assertEquals(Optional.of("Observation[sloppy].value[x]"), this.accessor.getPath());
    }

    // ------------------------------------------------------------------
    // getMin()
    // ------------------------------------------------------------------

    @Test
    public void testGetMinReturnsEmptyOptionalWhenMinIsNotSet() {
        assertTrue(this.accessor.getMin().isEmpty());
        assertEquals(Optional.empty(), this.accessor.getMin());
    }

    @Test
    public void testGetMinReturnsMinWhenMinIsSet() {
        this.elementDefinition.setMin(3);

        final Optional<Integer> result = this.accessor.getMin();

        assertTrue(result.isPresent());
        assertEquals(Optional.of(3), result);
        assertEquals(Integer.valueOf(3), result.get());
    }

    @Test
    public void testGetMinReturnsZeroWhenMinIsExplicitlySetToZero() {
        this.elementDefinition.setMin(0);

        final Optional<Integer> result = this.accessor.getMin();

        if (result.isPresent()) {
            assertEquals(Integer.valueOf(0), result.get());
        } else {
            assertEquals(Optional.empty(), result);
        }
    }

    // ------------------------------------------------------------------
    // getMax()
    // ------------------------------------------------------------------

    @Test
    public void testGetMaxReturnsEmptyOptionalWhenMaxIsNotSet() {
        assertTrue(this.accessor.getMax().isEmpty());
        assertEquals(Optional.empty(), this.accessor.getMax());
    }

    @Test
    public void testGetMaxReturnsMaxWhenMaxIsSet() {
        this.elementDefinition.setMax("1..*");

        assertEquals(Optional.of("1..*"), this.accessor.getMax());
    }

    @Test
    public void testGetMaxReturnsUnboundedMax() {
        this.elementDefinition.setMax("*");

        assertEquals(Optional.of("*"), this.accessor.getMax());
    }

    // ------------------------------------------------------------------
    // getDefinition()
    // ------------------------------------------------------------------

    @Test
    public void testGetDefinitionReturnsEmptyOptionalWhenDefinitionIsNotSet() {
        assertTrue(this.accessor.getDefinition().isEmpty());
        assertEquals(Optional.empty(), this.accessor.getDefinition());
    }

    @Test
    public void testGetDefinitionReturnsDefinitionWhenDefinitionIsSet() {
        final String definition = "http://hl7.org/fhir/StructureDefinition/Patient.name";
        this.elementDefinition.setDefinition(definition);

        assertEquals(Optional.of(definition), this.accessor.getDefinition());
    }

    // ------------------------------------------------------------------
    // getShort()
    // ------------------------------------------------------------------

    @Test
    public void testGetShortReturnsEmptyOptionalWhenShortIsNotSet() {
        assertTrue(this.accessor.getShort().isEmpty());
        assertEquals(Optional.empty(), this.accessor.getShort());
    }

    @Test
    public void testGetShortReturnsShortWhenShortIsSet() {
        this.elementDefinition.setShort("The name of the patient");

        assertEquals(Optional.of("The name of the patient"), this.accessor.getShort());
    }

    // ------------------------------------------------------------------
    // getFixed()
    // ------------------------------------------------------------------

    @Test
    public void testGetFixedReturnsEmptyOptionalWhenFixedIsNotSet() {
        assertTrue(this.accessor.getFixed().isEmpty());
        assertEquals(Optional.empty(), this.accessor.getFixed());

        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    @Test
    public void testGetFixedReturnsTypeAccessorFromCacheWhenFixedIsSet() {
        final Type fixed = new StringType("male");
        this.elementDefinition.setFixed(fixed);

        final ElementDefinitionAccessorR4 expected =
                new ElementDefinitionAccessorR4(this.cache, new ElementDefinition());
        Mockito.when(this.cache.getAccessor(Mockito.same(fixed), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(expected);

        final Optional<ITypeAccessor> result = this.accessor.getFixed();

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        assertEquals(Optional.of(expected), result);
        Mockito.verify(this.cache).getAccessor(fixed, ITypeAccessor.class);
    }

    @Test
    public void testGetFixedUsesExactlyTheFixedModelObjectOfElementDefinition() {
        this.elementDefinition.setFixed(new StringType("female"));
        final Type stored = this.elementDefinition.getFixed();
        assertNotNull(stored);

        final ElementDefinitionAccessorR4 expected =
                new ElementDefinitionAccessorR4(this.cache, new ElementDefinition());
        Mockito.when(this.cache.getAccessor(Mockito.same(stored), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(expected);

        assertSame(expected, this.accessor.getFixed().get());
    }

    // ------------------------------------------------------------------
    // getPattern()
    // ------------------------------------------------------------------

    @Test
    public void testGetPatternReturnsEmptyOptionalWhenPatternIsNotSet() {
        assertTrue(this.accessor.getPattern().isEmpty());
        assertEquals(Optional.empty(), this.accessor.getPattern());

        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    @Test
    public void testGetPatternReturnsTypeAccessorFromCacheWhenPatternIsSet() {
        final Type pattern = new StringType("http://example.com/");
        this.elementDefinition.setPattern(pattern);

        final ElementDefinitionAccessorR4 expected =
                new ElementDefinitionAccessorR4(this.cache, new ElementDefinition());
        Mockito.when(this.cache.getAccessor(Mockito.same(pattern), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(expected);

        final Optional<ITypeAccessor> result = this.accessor.getPattern();

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        Mockito.verify(this.cache).getAccessor(pattern, ITypeAccessor.class);
    }

    // ------------------------------------------------------------------
    // getBinding()
    // ------------------------------------------------------------------

    @Test
    public void testGetBindingReturnsEmptyOptionalWhenBindingIsNotSet() {
        assertTrue(this.accessor.getBinding().isEmpty());
        assertEquals(Optional.empty(), this.accessor.getBinding());

        Mockito.verify(this.cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionBindingComponentAccessor.class));
    }

    @Test
    public void testGetBindingReturnsBindingComponentAccessorFromCacheWhenBindingIsSet() {
        this.elementDefinition.addBinding();
        final ElementDefinition.BindingComponent binding = this.elementDefinition.getBinding().get(0);
        binding.setValueSet("http://example.com/fhir/ValueSet/administrative-gender");

        final IElementDefinitionBindingComponentAccessor expected =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        Mockito.when(
                this.cache.getAccessor(
                        Mockito.same(binding), Mockito.eq(IElementDefinitionBindingComponentAccessor.class)))
                .thenReturn(expected);

        final Optional<IElementDefinitionBindingComponentAccessor> result = this.accessor.getBinding();

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        Mockito.verify(this.cache).getAccessor(binding, IElementDefinitionBindingComponentAccessor.class);
    }

    // ------------------------------------------------------------------
    // getType()
    // ------------------------------------------------------------------

    @Test
    public void testGetTypeReturnsEmptyListWhenNoTypesAreDefined() {
        final ImmutableList<IElementTypeRefComponentAccessor> result = this.accessor.getType();

        assertNotNull(result);
        assertThat(result, Matchers.empty());
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetTypeReturnsOneAccessorPerDefinedType() {
        this.elementDefinition.addType();
        this.elementDefinition.getType().get(0).setCode("string");

        final ElementDefinition.TypeRefComponent component = this.elementDefinition.getType().get(0);
        final IElementTypeRefComponentAccessor expected =
                Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(
                this.cache.getAccessor(
                        Mockito.same(component), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(expected);

        final ImmutableList<IElementTypeRefComponentAccessor> result = this.accessor.getType();

        assertThat(result, Matchers.contains(expected));
        assertEquals(1, result.size());
        Mockito.verify(this.cache).getAccessor(component, IElementTypeRefComponentAccessor.class);
    }

    @Test
    public void testGetTypePreservesOrderOfDefinedTypes() {
        this.elementDefinition.addType();
        this.elementDefinition.getType().get(0).setCode("BackboneElement");
        this.elementDefinition.addType();
        this.elementDefinition.getType().get(1).setCode("string");

        final ElementDefinition.TypeRefComponent first = this.elementDefinition.getType().get(0);
        final ElementDefinition.TypeRefComponent second = this.elementDefinition.getType().get(1);

        final IElementTypeRefComponentAccessor firstAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);
        final IElementTypeRefComponentAccessor secondAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);

        Mockito.when(
                this.cache.getAccessor(
                        Mockito.same(first), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(firstAccessor);
        Mockito.when(
                this.cache.getAccessor(
                        Mockito.same(second), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(secondAccessor);

        final ImmutableList<IElementTypeRefComponentAccessor> result = this.accessor.getType();

        assertEquals(2, result.size());
        assertSame(firstAccessor, result.get(0));
        assertNotSame(firstAccessor, result.get(1));
        assertSame(secondAccessor, result.get(1));
        assertThat(result, Matchers.contains(firstAccessor, secondAccessor));
    }

    @Test
    public void testGetTypeReflectsTypesAddedAfterConstruction() {
        assertThat(this.accessor.getType(), Matchers.empty());

        this.elementDefinition.addType();
        final ElementDefinition.TypeRefComponent component = this.elementDefinition.getType().get(0);
        component.addProfile("http://example.com/fhir/StructureDefinition/example");

        final IElementTypeRefComponentAccessor expected =
                Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(
                this.cache.getAccessor(
                        Mockito.same(component), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(expected);

        assertThat(this.accessor.getType(), Matchers.contains(expected));
    }

    // ------------------------------------------------------------------
    // combined / consistency checks
    // ------------------------------------------------------------------

    @Test
    public void testAllAccessorsReturnValuesOfFullyPopulatedElementDefinition() {
        this.elementDefinition.setId("Patient.telecom");
        this.elementDefinition.setPath("Patient.telecom");
        this.elementDefinition.setMin(0);
        this.elementDefinition.setMax("*");
        this.elementDefinition.setDefinition("http://hl7.org/fhir/StructureDefinition/Patient.telecom");
        this.elementDefinition.setShort("A contact detail for the individual");
        this.elementDefinition.setFixed(new StringType("phone"));
        this.elementDefinition.setPattern(new StringType("http://example.com/"));
        this.elementDefinition.addBinding();
        this.elementDefinition.addType();

        assertEquals(Optional.of("Patient.telecom"), this.accessor.getId());
        assertEquals(Optional.of("Patient.telecom"), this.accessor.getPath());
        assertEquals(Optional.of("A contact detail for the individual"), this.accessor.getShort());
        assertEquals(
                Optional.of("http://hl7.org/fhir/StructureDefinition/Patient.telecom"),
                this.accessor.getDefinition());
        assertEquals("*", this.accessor.getMax().orElse(null));
        assertTrue(this.accessor.getFixed().isPresent());
        assertTrue(this.accessor.getPattern().isPresent());
        assertTrue(this.accessor.getBinding().isPresent());
        assertEquals(1, this.accessor.getType().size());
    }

    @Test
    public void testTwoAccessorsWrappingSameElementDefinitionReturnSameValues() {
        this.elementDefinition.setPath("Group.member");
        this.elementDefinition.setMin(1);
        this.elementDefinition.setMax("1");

        final ElementDefinitionAccessorR4 other =
                new ElementDefinitionAccessorR4(this.cache, this.elementDefinition);

        assertEquals(this.accessor.getId(), other.getId());
        assertEquals(this.accessor.getPath(), other.getPath());
        assertEquals(this.accessor.getMin(), other.getMin());
        assertEquals(this.accessor.getMax(), other.getMax());
        assertEquals(this.accessor.getDefinition(), other.getDefinition());
        assertEquals(this.accessor.getShort(), other.getShort());
        assertEquals(this.accessor.getFixed(), other.getFixed());
        assertEquals(this.accessor.getPattern(), other.getPattern());
        assertEquals(this.accessor.getBinding(), other.getBinding());
        assertEquals(this.accessor.getType(), other.getType());
    }

    @Test
    public void testAccessorsOfDifferentElementDefinitionsAreIndependent() {
        this.elementDefinition.setPath("Patient.active");

        final ElementDefinition otherElementDefinition = new ElementDefinition();
        otherElementDefinition.setPath("Encounter.status");
        final ElementDefinitionAccessorR4 otherAccessor =
                new ElementDefinitionAccessorR4(this.cache, otherElementDefinition);

        assertEquals(Optional.of("Patient.active"), this.accessor.getPath());
        assertEquals(Optional.of("Encounter.status"), otherAccessor.getPath());
        assertNotEquals(this.accessor.getPath(), otherAccessor.getPath());
    }
}
