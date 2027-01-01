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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.model.ElementAccessorR4B;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ConceptReferenceComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptReferenceComponentAccessorR4B}.
 */
public class ConceptReferenceComponentAccessorR4BTest {

    private static final String CODE_VALUE = "concept-code";
    private static final String DISPLAY_VALUE = "Concept display";

    private IAccessorCache cache;
    private ConceptReferenceComponent component;
    private ConceptReferenceComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.component = new ConceptReferenceComponent();
        this.accessor = new ConceptReferenceComponentAccessorR4B(this.cache, this.component);
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstance() {
        assertNotNull("Constructor must return a non-null accessor",
                new ConceptReferenceComponentAccessorR4B(this.cache, new ConceptReferenceComponent()));
    }

    @Test
    public void testConstructorWorksWithNullCache() {
        // The cache is only used for registration/lookup, the accessors themselves must
        // still be constructible without a live cache instance.
        ConceptReferenceComponentAccessorR4B localAccessor =
                new ConceptReferenceComponentAccessorR4B(null, new ConceptReferenceComponent());
        assertNotNull(localAccessor);
        assertEquals(Optional.empty(), localAccessor.getCode());
        assertEquals(Optional.empty(), localAccessor.getDisplay());
    }

    @Test
    public void testAccessorIsInstanceOfAllExpectedTypes() {
        assertThat(this.accessor, is(instanceOf(ConceptReferenceComponentAccessorR4B.class)));
        assertThat(this.accessor, is(instanceOf(IConceptReferenceComponentAccessor.class)));
        assertThat(this.accessor, is(instanceOf(IBackboneElementAccessor.class)));
        assertThat(this.accessor, is(instanceOf(IElementAccessor.class)));
        assertThat(this.accessor, is(instanceOf(IBaseAccessor.class)));
        assertThat(this.accessor, is(instanceOf(IAccessor.class)));
        assertThat(this.accessor, is(instanceOf(BackboneElementAccessorR4B.class)));
        assertThat(this.accessor, is(instanceOf(ElementAccessorR4B.class)));
        assertThat(this.accessor, is(instanceOf(BaseAccessorR4B.class)));
        assertThat(this.accessor, is(instanceOf(Accessor.class)));
    }

    @Test
    public void testClassIsFinal() {
        assertTrue("The accessor class must be declared final",
                java.lang.reflect.Modifier.isFinal(ConceptReferenceComponentAccessorR4B.class.getModifiers()));
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeOnEmptyComponentReturnsEmptyOptional() {
        Optional<String> result = this.accessor.getCode();

        assertNotNull("getCode() must never return null", result);
        assertTrue("getCode() must be empty on an empty component", result.isEmpty());
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetCodeReturnsSetValue() {
        this.component.setCode(CODE_VALUE);

        Optional<String> result = this.accessor.getCode();

        assertThat(result, is(Optional.of(CODE_VALUE)));
        assertThat(result.get(), is(CODE_VALUE));
        assertTrue(result.isPresent());
    }

    @Test
    public void testGetCodeIsIdempotent() {
        this.component.setCode(CODE_VALUE);

        Optional<String> first = this.accessor.getCode();
        Optional<String> second = this.accessor.getCode();
        Optional<String> third = this.accessor.getCode();

        assertEquals(first, second);
        assertEquals(second, third);
        assertThat(first, is(Optional.of(CODE_VALUE)));
    }

    @Test
    public void testGetCodeWithSpecialCharacters() {
        String code = "urn:oid:1.2.276.0.7232#1.5.0";
        this.component.setCode(code);

        assertThat(this.accessor.getCode(), is(Optional.of(code)));
    }

    @Test
    public void testGetCodeWithWhitespaceOnlyValue() {
        this.component.setCode(" ");

        assertThat(this.accessor.getCode(), is(Optional.of(" ")));
    }

    @Test
    public void testGetCodeReflectsLaterModificationOfWrappedComponent() {
        assertEquals(Optional.empty(), this.accessor.getCode());

        this.component.setCode(CODE_VALUE);

        assertThat(this.accessor.getCode(), is(Optional.of(CODE_VALUE)));
    }

    @Test
    public void testGetCodeAfterValueIsReplaced() {
        this.component.setCode(CODE_VALUE);
        assertThat(this.accessor.getCode(), is(Optional.of(CODE_VALUE)));

        this.component.setCode("other-code");
        assertThat(this.accessor.getCode(), is(Optional.of("other-code")));
    }

    @Test
    public void testGetCodeIsUnaffectedByDisplay() {
        this.component.setDisplay(DISPLAY_VALUE);

        assertTrue("Display must not influence the code", this.accessor.getCode().isEmpty());
    }

    @Test
    public void testGetCodeDoesNotInfluenceDisplay() {
        this.component.setCode(CODE_VALUE);

        assertTrue("Code must not influence the display", this.accessor.getDisplay().isEmpty());
    }

    @Test
    public void testGetCodeWithIdSet() {
        this.component.setId("concept-reference-component-1");

        assertTrue(this.accessor.getCode().isEmpty());
        assertTrue(this.accessor.getDisplay().isEmpty());
    }

    @Test
    public void testGetCodeWithLongValue() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            builder.append("abc");
        }
        String longCode = builder.toString();
        this.component.setCode(longCode);

        assertThat(this.accessor.getCode().get(), is(longCode));
        assertEquals(longCode.length(), this.accessor.getCode().get().length());
    }

    // ------------------------------------------------------------------
    // getDisplay()
    // ------------------------------------------------------------------

    @Test
    public void testGetDisplayOnEmptyComponentReturnsEmptyOptional() {
        Optional<String> result = this.accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", result);
        assertTrue("getDisplay() must be empty on an empty component", result.isEmpty());
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetDisplayReturnsSetValue() {
        this.component.setDisplay(DISPLAY_VALUE);

        Optional<String> result = this.accessor.getDisplay();

        assertThat(result, is(Optional.of(DISPLAY_VALUE)));
        assertThat(result.get(), is(DISPLAY_VALUE));
        assertTrue(result.isPresent());
    }

    @Test
    public void testGetDisplayIsIdempotent() {
        this.component.setDisplay(DISPLAY_VALUE);

        Optional<String> first = this.accessor.getDisplay();
        Optional<String> second = this.accessor.getDisplay();

        assertEquals(first, second);
        assertThat(first, is(Optional.of(DISPLAY_VALUE)));
    }

    @Test
    public void testGetDisplayWithSpecialCharacters() {
        String display = "Concept <display> & \"quotes\" / umlauts: äöüß";
        this.component.setDisplay(display);

        assertThat(this.accessor.getDisplay(), is(Optional.of(display)));
    }

    @Test
    public void testGetDisplayWithWhitespaceOnlyValue() {
        this.component.setDisplay("\t");

        assertThat(this.accessor.getDisplay(), is(Optional.of("\t")));
    }

    @Test
    public void testGetDisplayReflectsLaterModificationOfWrappedComponent() {
        assertEquals(Optional.empty(), this.accessor.getDisplay());

        this.component.setDisplay(DISPLAY_VALUE);

        assertThat(this.accessor.getDisplay(), is(Optional.of(DISPLAY_VALUE)));
    }

    @Test
    public void testGetDisplayAfterValueIsReplaced() {
        this.component.setDisplay(DISPLAY_VALUE);
        assertThat(this.accessor.getDisplay(), is(Optional.of(DISPLAY_VALUE)));

        this.component.setDisplay("other display");
        assertThat(this.accessor.getDisplay(), is(Optional.of("other display")));
    }

    @Test
    public void testGetDisplayIsUnaffectedByCode() {
        this.component.setCode(CODE_VALUE);

        assertTrue(this.accessor.getDisplay().isEmpty());
    }

    @Test
    public void testGetLongDisplay() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            builder.append("xyz ");
        }
        String longDisplay = builder.toString();
        this.component.setDisplay(longDisplay);

        assertThat(this.accessor.getDisplay().get(), is(longDisplay));
    }

    // ------------------------------------------------------------------
    // combinations
    // ------------------------------------------------------------------

    @Test
    public void testCodeAndDisplaySetTogether() {
        this.component.setCode(CODE_VALUE).setDisplay(DISPLAY_VALUE);

        assertThat(this.accessor.getCode(), is(Optional.of(CODE_VALUE)));
        assertThat(this.accessor.getDisplay(), is(Optional.of(DISPLAY_VALUE)));
    }

    @Test
    public void testCodeAndDisplayAreIndependent() {
        this.component.setCode("code-1");
        this.component.setDisplay("display-1");
        this.component.setCode("code-2");

        assertThat(this.accessor.getCode(), is(Optional.of("code-2")));
        assertThat(this.accessor.getDisplay(), is(Optional.of("display-1")));

        this.component.setDisplay("display-2");

        assertThat(this.accessor.getCode(), is(Optional.of("code-2")));
        assertThat(this.accessor.getDisplay(), is(Optional.of("display-2")));
    }

    @Test
    public void testAccessorsForDifferentComponentsAreIndependent() {
        ConceptReferenceComponent otherComponent = new ConceptReferenceComponent();
        otherComponent.setCode("other-code");
        ConceptReferenceComponentAccessorR4B otherAccessor =
                new ConceptReferenceComponentAccessorR4B(this.cache, otherComponent);

        assertThat(this.accessor.getCode(), is(Optional.empty()));
        assertThat(otherAccessor.getCode(), is(Optional.of("other-code")));

        this.component.setCode("own-code");

        assertThat(this.accessor.getCode(), is(Optional.of("own-code")));
        assertThat(otherAccessor.getCode(), is(Optional.of("other-code")));
    }

    @Test
    public void testOptionalResultsAreConsistentWithWrappedComponent() {
        this.component.setCode(CODE_VALUE);
        this.component.setDisplay(DISPLAY_VALUE);

        assertEquals(this.component.getCode(), this.accessor.getCode().orElse(null));
        assertEquals(this.component.getDisplay(), this.accessor.getDisplay().orElse(null));
        assertTrue(this.component.hasCode());
        assertTrue(this.component.hasDisplay());
    }

    // ------------------------------------------------------------------
    // equals / hashCode (generated with callSuper = true)
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        assertEquals(this.accessor, this.accessor);
        assertThat(this.accessor.hashCode(), is(this.accessor.hashCode()));
    }

    @Test
    public void testEqualsWithNull() {
        assertFalse(this.accessor.equals(null));
    }

    @Test
    public void testEqualsWithDifferentType() {
        assertFalse(this.accessor.equals(new ConceptReferenceComponent()));
        assertFalse(this.accessor.equals("concept-reference-component"));
        assertFalse(this.accessor.equals(new Object()));
    }

    @Test
    public void testHashCodeIsStable() {
        this.component.setCode(CODE_VALUE);
        int firstHash = this.accessor.hashCode();
        int secondHash = this.accessor.hashCode();

        assertEquals(firstHash, secondHash);
    }

    @Test
    public void testTwoAccessorsForTheSameComponentAreNotNecessarilyEqual() {
        ConceptReferenceComponentAccessorR4B secondAccessor =
                new ConceptReferenceComponentAccessorR4B(this.cache, this.component);

        // equals() is generated with callSuper = true, therefore identity of the
        // super implementation participates in the comparison.
        assertNotEquals(this.accessor, secondAccessor);
    }

    @Test
    public void testAccessorWithNullCacheIsSupported() {
        ConceptReferenceComponentAccessorR4B localAccessor =
                new ConceptReferenceComponentAccessorR4B(null, this.component);

        assertNotNull(localAccessor);
        assertNotEquals(localAccessor, this.accessor);
    }

    // ------------------------------------------------------------------
    // interaction with the cache
    // ------------------------------------------------------------------

    @Test
    public void testGettersDoNotQueryTheCache() {
        this.component.setCode(CODE_VALUE);
        this.component.setDisplay(DISPLAY_VALUE);

        assertThat(this.accessor.getCode(), is(Optional.of(CODE_VALUE)));
        assertThat(this.accessor.getDisplay(), is(Optional.of(DISPLAY_VALUE)));

        Mockito.verifyNoInteractions(this.cache);
    }

    @Test
    public void testWrappedComponentIsNotCopied() {
        ConceptReferenceComponent source = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4B localAccessor =
                new ConceptReferenceComponentAccessorR4B(this.cache, source);

        source.setCode("late-code");

        assertSame("The accessor must operate on the very same component instance",
                "late-code", localAccessor.getCode().get());
        assertThat(source.getCode(), is(localAccessor.getCode().get()));
        assertThat(source.getDisplay(), is(not(nullValue())));
        assertThat(source.getDisplay().length(), is(emptyString().length()));
        assertNull(source.getDisplay());
    }
}
