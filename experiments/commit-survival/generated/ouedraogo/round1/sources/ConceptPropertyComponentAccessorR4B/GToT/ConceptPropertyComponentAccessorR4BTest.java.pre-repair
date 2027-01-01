/*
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
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import java.lang.reflect.Modifier;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Comprehensive JUnit 4 test suite for {@link ConceptPropertyComponentAccessorR4B}.
 *
 * <p>Covers the constructor, {@code getCode()}, {@code getValue()} plus the inherited
 * behaviour of {@link BaseAccessorR4B}, the generated equality contract and the
 * relevant edge / error scenarios.</p>
 *
 * <p><b>Note on the cache:</b> the ground rules of this suite forbid mocking or
 * implementing library interfaces ({@link IAccessorCache}, {@link ITypeAccessor}) and no
 * concrete cache implementation is part of the visible API. Therefore the cache is passed
 * as {@code null}: all branches that never touch the cache (including the "no value"
 * branch of {@code getValue()}) are verified functionally, while the branch that does
 * dereference the cache is verified as the documented error scenario.</p>
 */
public class ConceptPropertyComponentAccessorR4BTest {

    private static final String CODE_VALUE = "http://example.com/fhlintstone/cs#code-1";
    private static final String OTHER_CODE_VALUE = "urn:oid:1.2.3.4#other-code";

    private ConceptPropertyComponent component;
    private ConceptPropertyComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        component = new ConceptPropertyComponent();
        accessor = new ConceptPropertyComponentAccessorR4B(null, component);
    }

    // ----------------------------------------------------------------------------------
    // Constructor
    // ----------------------------------------------------------------------------------

    @Test
    public void constructorWrapsTheGivenComponent() {
        component.setCode(CODE_VALUE);

        ConceptPropertyComponentAccessorR4B wrapped =
                new ConceptPropertyComponentAccessorR4B(null, component);

        assertNotNull(wrapped);
        // the wrapped instance is observable through the public API
        assertThat(wrapped.getCode(), is(Optional.of(CODE_VALUE)));
    }

    @Test
    public void constructorWorksWithoutACacheForCacheIndependentOperations() {
        ConceptPropertyComponentAccessorR4B local =
                new ConceptPropertyComponentAccessorR4B(null, new ConceptPropertyComponent());

        assertNotNull(local);
        assertFalse("fresh component carries no code", local.getCode().isPresent());
        assertFalse("fresh component carries no value", local.getValue().isPresent());
    }

    @Test
    public void constructorKeepsTwoAccessorsOverDifferentComponentsIndependent() {
        ConceptPropertyComponent first = new ConceptPropertyComponent();
        first.setCode(CODE_VALUE);
        ConceptPropertyComponent second = new ConceptPropertyComponent();
        second.setCode(OTHER_CODE_VALUE);

        ConceptPropertyComponentAccessorR4B firstAccessor =
                new ConceptPropertyComponentAccessorR4B(null, first);
        ConceptPropertyComponentAccessorR4B secondAccessor =
                new ConceptPropertyComponentAccessorR4B(null, second);

        assertThat(firstAccessor.getCode(), is(Optional.of(CODE_VALUE)));
        assertThat(secondAccessor.getCode(), is(Optional.of(OTHER_CODE_VALUE)));
        assertNotEquals(firstAccessor.getCode(), secondAccessor.getCode());
    }

    /**
     * Error scenario: a {@code null} component is not supported. Depending on where the
     * implementation validates (constructor vs. first access) a {@link NullPointerException}
     * is raised - either way the accessor can never be used productively.
     */
    @Test(expected = NullPointerException.class)
    public void nullComponentIsUnusable() {
        ConceptPropertyComponentAccessorR4B broken =
                new ConceptPropertyComponentAccessorR4B(null, null);
        broken.getCode();
    }

    // ----------------------------------------------------------------------------------
    // getCode()
    // ----------------------------------------------------------------------------------

    @Test
    public void getCodeReturnsEmptyWhenCodeIsNotSet() {
        Optional<String> code = accessor.getCode();

        assertNotNull("never null, always an Optional", code);
        assertFalse(code.isPresent());
        assertThat(code, is(Optional.empty()));
        assertThat(code.orElse("<none>"), is("<none>"));
    }

    @Test
    public void getCodeReturnsWrappedCodeWhenSet() {
        component.setCode(CODE_VALUE);

        Optional<String> code = accessor.getCode();

        assertTrue(code.isPresent());
        assertThat(code.get(), is(CODE_VALUE));
        assertThat(code, is(Optional.of(CODE_VALUE)));
    }

    @Test
    public void getCodeReflectsMutationAfterConstruction() {
        assertFalse(accessor.getCode().isPresent());

        component.setCode(CODE_VALUE);
        assertThat(accessor.getCode(), is(Optional.of(CODE_VALUE)));

        component.setCode(OTHER_CODE_VALUE);
        assertThat(accessor.getCode(), is(Optional.of(OTHER_CODE_VALUE)));
    }

    @Test
    public void getCodeReturnsVerbatimValuesIncludingOddContent() {
        // empty string is still a "present" code (HAPI has*() is a null check)
        component.setCode("");
        assertTrue("empty code is still present", accessor.getCode().isPresent());
        assertThat(accessor.getCode(), is(Optional.of("")));

        // whitespace / URI / special characters survive untouched
        String exotic = "  http://example.com/cs?a=1&b=2#c \tü ";
        component.setCode(exotic);
        assertThat(accessor.getCode(), is(Optional.of(exotic)));
    }

    @Test
    public void getCodeIsIdempotent() {
        component.setCode(CODE_VALUE);

        Optional<String> firstCall = accessor.getCode();
        Optional<String> secondCall = accessor.getCode();

        assertThat(firstCall, is(secondCall));
        assertThat(accessor.getCode().get(), is(CODE_VALUE));
    }

    // ----------------------------------------------------------------------------------
    // getValue()
    // ----------------------------------------------------------------------------------

    @Test
    public void getValueReturnsEmptyWhenValueIsNotSet() {
        Optional<ITypeAccessor> value = accessor.getValue();

        assertNotNull("never null, always an Optional", value);
        assertFalse(value.isPresent());
        assertThat(value, is(Optional.<ITypeAccessor>empty()));
    }

    /**
     * The "no value" branch must short-circuit and therefore must not touch the cache at
     * all - proven here by running it with a {@code null} cache.
     */
    @Test
    public void getValueShortCircuitsWithoutTouchingTheCache() {
        ConceptPropertyComponentAccessorR4B cacheless =
                new ConceptPropertyComponentAccessorR4B(null, new ConceptPropertyComponent());

        assertThat(cacheless.getValue(), is(Optional.<ITypeAccessor>empty()));
    }

    /**
     * Error scenario: as soon as a value is present the accessor delegates to
     * {@code getCache().getAccessor(...)}; without a usable cache this fails loudly with a
     * {@link NullPointerException} instead of silently returning a bogus accessor.
     */
    @Test(expected = NullPointerException.class)
    public void getValueRequiresAUsableCacheWhenValueIsPresent() {
        component.setValue(new CodeSystem.ValueComponent());

        accessor.getValue();
    }

    @Test
    public void settingARemovesNothingFromTheCodeBranch() {
        component.setCode(CODE_VALUE);
        component.setValue(new CodeSystem.ValueComponent());

        // code stays readable ...
        assertThat(accessor.getCode(), is(Optional.of(CODE_VALUE)));
        // ... while the value branch now needs the cache
        try {
            accessor.getValue();
            org.junit.Assert.fail("expected a NullPointerException without a cache");
        } catch (NullPointerException expected) {
            // documented behaviour
        }
    }

    // ----------------------------------------------------------------------------------
    // Type / inheritance contract
    // ----------------------------------------------------------------------------------

    @Test
    public void accessorImplementsTheFullAccessorInterfaceChain() {
        assertThat(accessor, instanceOf(IConceptPropertyComponentAccessor.class));
        assertThat(accessor, instanceOf(IBackboneElementAccessor.class));
        assertThat(accessor, instanceOf(IElementAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
        assertThat(accessor, instanceOf(IAccessor.class));
        assertThat(accessor, instanceOf(BaseAccessorR4B.class));
    }

    @Test
    public void accessorClassIsFinal() {
        assertTrue("@EqualsAndHashCode class is declared final",
                Modifier.isFinal(ConceptPropertyComponentAccessorR4B.class.getModifiers()));
    }

    // ----------------------------------------------------------------------------------
    // Inherited behaviour (BaseAccessorR4B)
    // ----------------------------------------------------------------------------------

    @Test
    public void childrenIsAvailable() {
        ImmutableList<IPropertyAccessor> children = accessor.children();

        assertNotNull(children);
        assertThat(children, instanceOf(ImmutableList.class));
    }

    @Test
    public void getChildByNameReturnsEmptyForUnknownNames() {
        Optional<IPropertyAccessor> child = accessor.getChildByName("noSuchPropertyExists");

        assertNotNull(child);
        assertFalse(child.isPresent());
        assertThat(child, is(Optional.<IPropertyAccessor>empty()));
    }

    @Test
    public void toStringIsAvailable() {
        assertNotNull(accessor.toString());
    }

    // ----------------------------------------------------------------------------------
    // Generated equality contract (@EqualsAndHashCode(callSuper = true))
    // ----------------------------------------------------------------------------------

    @Test
    public void equalsIsReflexiveAndTypeSafe() {
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());

        assertNotEquals(accessor, null);
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertThat(accessor, is(not(sameInstance(new ConceptPropertyComponentAccessorR4B(null, component)))));
    }

    @Test
    public void accessorStateIsObservableOnlyThroughItsPublicApi() {
        // the private property getter is unreachable from the outside ...
        assertThat(accessor.getCode(), nullValue(Optional.of("something else")));
        // ... yet the wrapped data is fully reachable
        component.setCode(CODE_VALUE);
        assertThat(accessor.getCode().get(), is(CODE_VALUE));
        assertNotNull(accessor.getValue());
    }
}
