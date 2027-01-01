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

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementDefinitionAccessorR4}.
 *
 * <p>All FHIR model objects used here are real {@code org.hl7.fhir.r4.model} instances.
 * The only test double is the {@link IAccessorCache}, because the public API surface of this
 * library exposes no concrete cache implementation - and none of the cache-delegating accessors
 * ({@code ITypeAccessor}, {@code IElementDefinitionBindingComponentAccessor},
 * {@code IElementTypeRefComponentAccessor}) is instantiated or mocked by these tests.</p>
 */
public class ElementDefinitionAccessorR4Test {

    private static final String ELEMENT_ID = "Patient.name";
    private static final String ELEMENT_PATH = "Patient.name.family";
    private static final String OTHER_PATH = "Patient.telecom";
    private static final String ELEMENT_DEFINITION_URL =
            "http://hl7.org/fhir/StructureDefinition/Patient#Patient.name.family";
    private static final String ELEMENT_SHORT = "Last name of a patient";

    private IAccessorCache cache;
    private ElementDefinition elementDefinition;
    private ElementDefinitionAccessorR4 accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        elementDefinition = new ElementDefinition();
        accessor = new ElementDefinitionAccessorR4(cache, elementDefinition);
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorWrapsTheGivenElementDefinition() {
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(IElementDefinitionAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IBackboneTypeAccessor.class));
        assertThat(accessor, Matchers.instanceOf(ITypeAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IElementAccessor.class));
    }

    @Test
    public void testConstructorKeepsALiveReferenceToTheWrappedElementDefinition() {
        elementDefinition.setPath(ELEMENT_PATH);
        assertThat(accessor.getPath(), Matchers.equalTo(Optional.of(ELEMENT_PATH)));

        // mutate the wrapped model after construction - the accessor must follow
        elementDefinition.setPath(OTHER_PATH);
        assertThat(accessor.getPath(), Matchers.equalTo(Optional.of(OTHER_PATH)));

        elementDefinition.setMin(7);
        assertThat(accessor.getMin(), Matchers.equalTo(Optional.of(7)));
    }

    @Test
    public void testUndeclaredPropertiesOfAFreshElementDefinitionAreReportedAsAbsent() {
        assertThat(accessor.getId(), Matchers.equalTo(Optional.<String>empty()));
        assertThat(accessor.getPath(), Matchers.equalTo(Optional.<String>empty()));
        assertThat(accessor.getMin(), Matchers.equalTo(Optional.<Integer>empty()));
        assertThat(accessor.getDefinition(), Matchers.equalTo(Optional.<String>empty()));
        assertThat(accessor.getShort(), Matchers.equalTo(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // getId()
    // ------------------------------------------------------------------

    @Test
    public void testGetIdReturnsPresentOptionalWhenIdIsSet() {
        elementDefinition.setId(ELEMENT_ID);

        Optional<String> id = accessor.getId();

        assertTrue(id.isPresent());
        assertThat(id, Matchers.equalTo(Optional.of(ELEMENT_ID)));
        assertThat(id.get(), Matchers.equalTo(ELEMENT_ID));
    }

    @Test
    public void testGetIdReturnsEmptyOptionalAfterIdWasResetToNull() {
        elementDefinition.setId(ELEMENT_ID);
        assertThat(accessor.getId(), Matchers.equalTo(Optional.of(ELEMENT_ID)));

        elementDefinition.setId(null);

        assertThat(accessor.getId(), Matchers.equalTo(Optional.<String>empty()));
    }

    @Test
    public void testGetIdIsStableAcrossRepeatedCalls() {
        elementDefinition.setId(ELEMENT_ID);

        assertThat(accessor.getId(), Matchers.equalTo(accessor.getId()));
        assertThat(accessor.getId(), Matchers.equalTo(Optional.of(ELEMENT_ID)));
    }

    // ------------------------------------------------------------------
    // getPath()
    // ------------------------------------------------------------------

    @Test
    public void testGetPathReturnsPresentOptionalWhenPathIsSet() {
        elementDefinition.setPath(ELEMENT_PATH);

        assertThat(accessor.getPath(), Matchers.equalTo(Optional.of(ELEMENT_PATH)));
    }

    @Test
    public void testGetPathReturnsEmptyOptionalWhenNoPathIsSet() {
        assertThat(accessor.getPath(), Matchers.equalTo(Optional.<String>empty()));
    }

    @Test
    public void testGetPathReturnsEmptyOptionalWhenPathIsAnEmptyString() {
        elementDefinition.setPath("");

        assertThat(accessor.getPath(), Matchers.equalTo(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // getMin()
    // ------------------------------------------------------------------

    @Test
    public void testGetMinReturnsPresentOptionalWhenMinimumIsDeclared() {
        elementDefinition.setMin(3);

        Optional<Integer> min = accessor.getMin();

        assertTrue(min.isPresent());
        assertThat(min, Matchers.equalTo(Optional.of(Integer.valueOf(3))));
    }

    @Test
    public void testGetMinReturnsEmptyOptionalWhenNoMinimumIsDeclared() {
        assertThat(accessor.getMin(), Matchers.equalTo(Optional.<Integer>empty()));
    }

    @Test
    public void testGetMinRoundTripsExtremeCardinalityValues() {
        elementDefinition.setMin(1);
        assertThat(accessor.getMin(), Matchers.equalTo(Optional.of(Integer.valueOf(1))));

        elementDefinition.setMin(Integer.MAX_VALUE);
        assertThat(accessor.getMin(), Matchers.equalTo(Optional.of(Integer.valueOf(Integer.MAX_VALUE))));
    }

    // ------------------------------------------------------------------
    // getMax()
    // ------------------------------------------------------------------

    @Test
    public void testGetMaxReturnsPresentOptionalWhenMaxIsSet() {
        elementDefinition.setMax("*");

        assertThat(accessor.getMax(), Matchers.equalTo(Optional.of("*")));

        elementDefinition.setMax("1..1");
        assertThat(accessor.getMax(), Matchers.equalTo(Optional.of("1..1")));

        elementDefinition.setMax("0..*");
        assertThat(accessor.getMax(), Matchers.equalTo(Optional.of("0..*")));
    }

    @Test
    public void testGetMaxReturnsEmptyOptionalWhenMaxIsCleared() {
        elementDefinition.setMax("1..*");
        assertThat(accessor.getMax(), Matchers.equalTo(Optional.of("1..*")));

        elementDefinition.setMax("");

        assertThat(accessor.getMax(), Matchers.equalTo(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // getDefinition()
    // ------------------------------------------------------------------

    @Test
    public void testGetDefinitionReturnsPresentOptionalWhenDefinitionIsSet() {
        elementDefinition.setDefinition(ELEMENT_DEFINITION_URL);

        assertThat(accessor.getDefinition(), Matchers.equalTo(Optional.of(ELEMENT_DEFINITION_URL)));
    }

    @Test
    public void testGetDefinitionReturnsEmptyOptionalWhenNoDefinitionIsSet() {
        assertThat(accessor.getDefinition(), Matchers.equalTo(Optional.<String>empty()));
    }

    @Test
    public void testGetDefinitionReturnsEmptyOptionalWhenDefinitionIsABlankString() {
        elementDefinition.setDefinition("");

        assertThat(accessor.getDefinition(), Matchers.equalTo(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // getShort()
    // ------------------------------------------------------------------

    @Test
    public void testGetShortReturnsPresentOptionalWhenShortIsSet() {
        elementDefinition.setShort(ELEMENT_SHORT);

        assertThat(accessor.getShort(), Matchers.equalTo(Optional.of(ELEMENT_SHORT)));
    }

    @Test
    public void testGetShortReturnsEmptyOptionalWhenNoShortIsSet() {
        assertThat(accessor.getShort(), Matchers.equalTo(Optional.<String>empty()));
    }

    @Test
    public void testGetShortReturnsEmptyOptionalWhenShortIsABlankString() {
        elementDefinition.setShort("");

        assertThat(accessor.getShort(), Matchers.equalTo(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // getFixed() / getPattern() / getBinding()
    // (cache-delegating: only the absence branch is reachable without
    //  instantiating accessors of this library, see class javadoc)
    // ------------------------------------------------------------------

    @Test
    public void testGetFixedReturnsEmptyOptionalWhenNoFixedValueIsDeclared() {
        Optional<ITypeAccessor> fixed = accessor.getFixed();

        assertThat(fixed, Matchers.equalTo(Optional.<ITypeAccessor>empty()));
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    @Test
    public void testGetPatternReturnsEmptyOptionalWhenNoPatternIsDeclared() {
        Optional<ITypeAccessor> pattern = accessor.getPattern();

        assertThat(pattern, Matchers.equalTo(Optional.<ITypeAccessor>empty()));
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    @Test
    public void testGetBindingReturnsEmptyOptionalWhenNoBindingIsDeclared() {
        Optional<IElementDefinitionBindingComponentAccessor> binding = accessor.getBinding();

        assertThat(binding, Matchers.equalTo(Optional.<IElementDefinitionBindingComponentAccessor>empty()));
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionBindingComponentAccessor.class));
    }

    // ------------------------------------------------------------------
    // getType()
    // ------------------------------------------------------------------

    @Test
    public void testGetTypeReturnsEmptyListWhenNoTypeIsDeclared() {
        List<IElementTypeRefComponentAccessor> types = accessor.getType();

        assertNotNull(types);
        assertThat(types, Matchers.empty());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class));
    }

    @Test
    public void testGetTypeReturnsAnIndependentImmutableListOnEveryCall() {
        List<IElementTypeRefComponentAccessor> first = accessor.getType();
        List<IElementTypeRefComponentAccessor> second = accessor.getType();

        assertThat(first, Matchers.equalTo(second));

        try {
            first.add(null);
            fail("Expected the type list to be immutable");
        } catch (UnsupportedOperationException expected) {
            // ImmutableList contract honoured
        }
    }

    // ------------------------------------------------------------------
    // typical use case: a fully populated element definition
    // ------------------------------------------------------------------

    @Test
    public void testAllScalarAccessorsReflectAFullyPopulatedElementDefinition() {
        elementDefinition.setId(ELEMENT_ID);
        elementDefinition.setPath(ELEMENT_PATH);
        elementDefinition.setMin(0);
        elementDefinition.setMin(1);
        elementDefinition.setMax("1..1");
        elementDefinition.setDefinition(ELEMENT_DEFINITION_URL);
        elementDefinition.setShort(ELEMENT_SHORT);

        ElementDefinitionAccessorR4 other = new ElementDefinitionAccessorR4(cache, elementDefinition);

        assertThat(accessor.getId(), Matchers.equalTo(Optional.of(ELEMENT_ID)));
        assertThat(accessor.getPath(), Matchers.equalTo(Optional.of(ELEMENT_PATH)));
        assertThat(accessor.getMin(), Matchers.equalTo(Optional.of(Integer.valueOf(1))));
        assertThat(accessor.getMax(), Matchers.equalTo(Optional.of("1..1")));
        assertThat(accessor.getDefinition(), Matchers.equalTo(Optional.of(ELEMENT_DEFINITION_URL)));
        assertThat(accessor.getShort(), Matchers.equalTo(Optional.of(ELEMENT_SHORT)));

        // the same wrapped model produces the same view
        assertThat(other.getPath(), Matchers.equalTo(accessor.getPath()));
        assertThat(other.getMin(), Matchers.equalTo(accessor.getMin()));
        assertThat(other.getMax(), Matchers.equalTo(accessor.getMax()));
        assertThat(other.getDefinition(), Matchers.equalTo(accessor.getDefinition()));
        assertThat(other.getShort(), Matchers.equalTo(accessor.getShort()));
        assertThat(other.getType(), Matchers.equalTo(accessor.getType()));
    }
}

