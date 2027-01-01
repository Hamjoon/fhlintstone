
package de.fhlintstone.accessors.model;

/*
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
 */

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.MetadataResourceAccessorR4;
import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link ValueSetAccessorR4}.
 *
 * <p>Note on {@code getCompose()}: the positive branch of that method dereferences the managed
 * {@link IAccessorCache}. The allowed API surface exposes {@code IAccessorCache} only as an
 * interface with no published implementation and no factory, and the project rules forbid mocking
 * or implementing library interfaces. Therefore only the "no compose defined" branch is asserted
 * here; the delegation itself is intentionally not faked.</p>
 */
public class ValueSetAccessorR4Test {

    /** No cache implementation is available; every method under test except getCompose() ignores it. */
    private static final IAccessorCache NO_CACHE = null;

    private static final String NAME = "Blood glucose codes";
    private static final String URL = "http://example.org/fhir/ValueSet/blood-glucose";
    private static final String DESCRIPTION = "LOINC codes used to report a blood glucose result.";

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ValueSet populatedValueSet() {
        ValueSet valueSet = new ValueSet();
        valueSet.setName(NAME);
        valueSet.setUrl(URL);
        valueSet.setDescription(DESCRIPTION);
        return valueSet;
    }

    private static ValueSetAccessorR4 accessorFor(ValueSet valueSet) {
        return new ValueSetAccessorR4(NO_CACHE, valueSet);
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsTheGivenValueSet() {
        ValueSet valueSet = populatedValueSet();

        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        assertNotNull("the accessor must be created", accessor);
        assertTrue("must expose the value set accessor contract",
                accessor instanceof IValueSetAccessor);
        assertTrue("must expose the metadata resource contract",
                accessor instanceof IMetadataResourceAccessor);
        assertTrue("must extend the R4 metadata resource accessor",
                accessor instanceof MetadataResourceAccessorR4);
        assertTrue("must also be a plain R4 resource accessor",
                accessor instanceof ResourceAccessorR4);

        // the wrapped instance is reachable through the accessors ...
        assertThat(accessor.getName(), Matchers.equalTo(Optional.of(NAME)));
        assertThat(accessor.getUrl(), Matchers.equalTo(Optional.of(URL)));
        assertThat(accessor.getDescription(), Matchers.equalTo(Optional.of(DESCRIPTION)));
    }

    @Test
    public void wrapperCanBeBuiltWithoutAnAccessorCache() {
        // A brand new, completely empty model must still yield a usable, fully "absent" wrapper.
        ValueSetAccessorR4 accessor = accessorFor(new ValueSet());

        assertNotNull(accessor);
        assertThat(accessor.getName(), Matchers.equalTo(Optional.empty()));
        assertThat(accessor.getUrl(), Matchers.equalTo(Optional.empty()));
        assertThat(accessor.getDescription(), Matchers.equalTo(Optional.empty()));
        assertThat(accessor.getCompose(), Matchers.equalTo(Optional.empty()));
    }

    // ------------------------------------------------------------------
    // getName()
    // ------------------------------------------------------------------

    @Test
    public void getNameReturnsTheNameWhenItIsSet() {
        ValueSet valueSet = new ValueSet();
        valueSet.setName(NAME);

        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        Optional<String> name = accessor.getName();
        assertTrue("a set name must be reported as present", name.isPresent());
        assertThat(name, Matchers.equalTo(Optional.of(NAME)));
        assertThat(name.get(), Matchers.equalTo(NAME));
    }

    @Test
    public void getNameReturnsEmptyWhenNoNameIsSet() {
        ValueSetAccessorR4 accessor = accessorFor(new ValueSet());

        Optional<String> name = accessor.getName();

        assertThat(name, Matchers.equalTo(Optional.empty()));
        assertThat(name.isPresent(), Matchers.is(false));
    }

    @Test
    public void getNameTreatsAnEmptyNameAsPresent() {
        // The R4 model distinguishes "not set" (null) from "set to the empty string".
        ValueSet valueSet = new ValueSet();
        valueSet.setName("");

        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        assertThat(accessor.getName(), Matchers.equalTo(Optional.of("")));
    }

    @Test
    public void getNameFollowsTheWrappedValueSet() {
        ValueSet valueSet = new ValueSet();
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        assertThat(accessor.getName(), Matchers.equalTo(Optional.empty()));

        valueSet.setName(NAME);
        assertThat(accessor.getName(), Matchers.equalTo(Optional.of(NAME)));

        valueSet.setName(null);
        assertThat(accessor.getName(), Matchers.equalTo(Optional.empty()));
    }

    // ------------------------------------------------------------------
    // getUrl()
    // ------------------------------------------------------------------

    @Test
    public void getUrlReturnsTheUrlWhenItIsSet() {
        ValueSet valueSet = new ValueSet();
        valueSet.setUrl(URL);

        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        Optional<String> url = accessor.getUrl();
        assertTrue("a set url must be reported as present", url.isPresent());
        assertThat(url, Matchers.equalTo(Optional.of(URL)));
    }

    @Test
    public void getUrlReturnsEmptyWhenNoUrlIsSet() {
        // name/description present, url missing -> only the url must degrade to empty
        ValueSet valueSet = new ValueSet();
        valueSet.setName(NAME);
        valueSet.setDescription(DESCRIPTION);

        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        assertThat(accessor.getUrl(), Matchers.equalTo(Optional.empty()));
        assertThat(accessor.getName(), Matchers.equalTo(Optional.of(NAME)));
        assertThat(accessor.getDescription(), Matchers.equalTo(Optional.of(DESCRIPTION)));
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void getDescriptionReturnsTheDescriptionWhenItIsSet() {
        ValueSet valueSet = new ValueSet();
        valueSet.setDescription(DESCRIPTION);

        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        Optional<String> description = accessor.getDescription();
        assertTrue("a set description must be reported as present", description.isPresent());
        assertThat(description, Matchers.equalTo(Optional.of(DESCRIPTION)));
    }

    @Test
    public void getDescriptionReturnsEmptyWhenNoDescriptionIsSet() {
        ValueSetAccessorR4 accessor = accessorFor(new ValueSet());

        assertThat(accessor.getDescription(), Matchers.equalTo(Optional.empty()));
        assertThat(accessor.getDescription().isPresent(), Matchers.is(false));
    }

    // ------------------------------------------------------------------
    // cross-cutting accessor behaviour
    // ------------------------------------------------------------------

    @Test
    public void attributesAreReportedIndependently() {
        ValueSet valueSet = new ValueSet();
        valueSet.setUrl(URL);

        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        assertThat(accessor.getName(), Matchers.equalTo(Optional.empty()));
        assertThat(accessor.getUrl(), Matchers.equalTo(Optional.of(URL)));
        assertThat(accessor.getDescription(), Matchers.equalTo(Optional.empty()));
        assertThat(accessor.getCompose(), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void repeatedInvocationsAreStable() {
        ValueSetAccessorR4 accessor = accessorFor(populatedValueSet());

        for (int i = 0; i < 3; i++) {
            assertThat(accessor.getName(), Matchers.equalTo(Optional.of(NAME)));
            assertThat(accessor.getUrl(), Matchers.equalTo(Optional.of(URL)));
            assertThat(accessor.getDescription(), Matchers.equalTo(Optional.of(DESCRIPTION)));
            assertThat(accessor.getCompose(), Matchers.equalTo(Optional.empty()));
        }
    }

    @Test
    public void readingDoesNotModifyTheWrappedValueSet() {
        ValueSet valueSet = populatedValueSet();
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        accessor.getName();
        accessor.getUrl();
        accessor.getDescription();
        accessor.getCompose();

        assertThat(valueSet.getName(), Matchers.equalTo(NAME));
        assertThat(valueSet.getUrl(), Matchers.equalTo(URL));
        assertThat(valueSet.getDescription(), Matchers.equalTo(DESCRIPTION));
        assertThat(valueSet.hasName(), Matchers.is(true));
        assertThat(valueSet.hasUrl(), Matchers.is(true));
        assertThat(valueSet.hasDescription(), Matchers.is(true));
        assertThat(valueSet.hasCompose(), Matchers.is(false));
    }

    @Test
    public void accessorsSharingAValueSetShareItsState() {
        ValueSet valueSet = new ValueSet();
        ValueSetAccessorR4 first = accessorFor(valueSet);
        ValueSetAccessorR4 second = accessorFor(valueSet);

        assertThat(second.getName(), Matchers.equalTo(Optional.empty()));

        valueSet.setName(NAME);

        assertThat(first.getName(), Matchers.equalTo(Optional.of(NAME)));
        assertThat(second.getName(), Matchers.equalTo(Optional.of(NAME)));
    }

    // ------------------------------------------------------------------
    // getCompose()
    // ------------------------------------------------------------------

    @Test
    public void getComposeReturnsEmptyWhenNoComposeIsDefined() {
        ValueSetAccessorR4 accessor = accessorFor(new ValueSet());

        Optional<?> compose = accessor.getCompose();

        assertThat(compose, Matchers.equalTo(Optional.empty()));
        assertThat(compose.isPresent(), Matchers.is(false));
    }

    @Test
    public void getComposeStaysEmptyWhileTheRestOfTheModelIsPopulated() {
        // A realistic value set without a composition must still report "no compose".
        ValueSet valueSet = populatedValueSet();
        ValueSetAccessorR4 accessor = accessorFor(valueSet);

        assertThat(accessor.getCompose(), Matchers.equalTo(Optional.empty()));
        assertThat(accessor.getName(), Matchers.equalTo(Optional.of(NAME)));
        assertThat(accessor.getUrl(), Matchers.equalTo(Optional.of(URL)));
        assertThat(accessor.getDescription(), Matchers.equalTo(Optional.of(DESCRIPTION)));
    }

    // ------------------------------------------------------------------
    // equals()/hashCode()  (@EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void accessorsWrappingTheSameValueSetAreEqual() {
        ValueSet valueSet = populatedValueSet();
        ValueSetAccessorR4 first = accessorFor(valueSet);
        ValueSetAccessorR4 second = accessorFor(valueSet);

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());

        assertNotEquals(first, null);
        assertNotEquals(first, new Object());
    }

    @Test
    public void accessorsWrappingDifferentValueSetsAreNotEqual() {
        ValueSetAccessorR4 populated = accessorFor(populatedValueSet());
        ValueSetAccessorR4 empty = accessorFor(new ValueSet());

        assertNotEquals(populated, empty);
        assertNotEquals(empty, populated);
    }
}

