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
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ValueSetAccessorR5}.
 *
 * <p><b>Note on the cache:</b> {@code IAccessorCache} is an interface of this library and no
 * factory/constructor for a concrete implementation is part of the public API, therefore neither
 * a mock nor a hand written substitute may be used here. All tests therefore register {@code null}
 * as cache and only exercise code paths that do not dereference it - with one deliberately
 * constructed error scenario ({@link #getComposeDelegatesToRegisteredCacheWhenComposePresent()})
 * that proves the delegation to the cache really takes place.</p>
 */
public class ValueSetAccessorR5Test {

    /* ------------------------------------------------------------------ */
    /* helpers                                                            */
    /* ------------------------------------------------------------------ */

    private static ValueSetAccessorR5 accessorOf(final ValueSet valueSet) {
        return new ValueSetAccessorR5(null, valueSet);
    }

    private static ValueSet valueSet() {
        return new ValueSet();
    }

    /* ------------------------------------------------------------------ */
    /* constructor / type hierarchy                                       */
    /* ------------------------------------------------------------------ */

    @Test
    public void constructorWrapsTheGivenValueSetAndExposesItThroughTheAccessors() {
        final ValueSet valueSet = valueSet();
        valueSet.setName("Blood pressure panel");

        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(null, valueSet);

        assertThat(accessor, is(notNullValue()));
        assertThat(accessor, is(instanceOf(ValueSetAccessorR5.class)));
        assertThat(accessor, is(instanceOf(MetadataResourceAccessorR5.class)));
        assertThat(accessor, is(instanceOf(IValueSetAccessor.class)));
        assertThat(accessor, is(instanceOf(IMetadataResourceAccessor.class)));
        assertThat(accessor.getName(), is(Optional.of("Blood pressure panel")));
    }

    @Test
    public void accessorIsALiveViewOnTheWrappedValueSet() {
        final ValueSet valueSet = valueSet();
        final ValueSetAccessorR5 accessor = accessorOf(valueSet);

        // nothing set yet -> everything absent
        assertThat(accessor.getName(), is(Optional.empty()));
        assertThat(accessor.getUrl(), is(Optional.empty()));
        assertThat(accessor.getDescription(), is(Optional.empty()));

        // the accessor keeps a reference, not a copy
        valueSet.setName("changed afterwards");
        assertThat(accessor.getName(), is(Optional.of("changed afterwards")));

        valueSet.setDescription("and the description later");
        assertThat(accessor.getDescription(), is(Optional.of("and the description later")));

        valueSet.setUrl("http://example.org/ValueSet/later");
        assertThat(accessor.getUrl(), is(Optional.of("http://example.org/ValueSet/later")));
    }

    @Test
    public void toStringOfTheAccessorIsAvailable() {
        final ValueSetAccessorR5 accessor = accessorOf(valueSet());
        assertThat(accessor.toString(), is(notNullValue()));
    }

    /* ------------------------------------------------------------------ */
    /* getName()                                                          */
    /* ------------------------------------------------------------------ */

    @Test
    public void getNameReturnsTheWrappedNameWhenPresent() {
        final ValueSet valueSet = valueSet();
        valueSet.setName("LOINC most commonly tested lab tests");
        assertTrue(valueSet.hasName());

        final ValueSetAccessorR5 accessor = accessorOf(valueSet);

        assertThat(accessor.getName().isPresent(), is(true));
        assertThat(accessor.getName().get(), is("LOINC most commonly tested lab tests"));
        assertThat(accessor.getName(), is(Optional.of("LOINC most commonly tested lab tests")));
        // repeated calls are stable
        assertThat(accessor.getName(), is(accessor.getName()));
    }

    @Test
    public void getNameReturnsEmptyOptionalWhenNameIsAbsent() {
        final ValueSet valueSet = valueSet();
        valueSet.setUrl("http://example.org/ValueSet/no-name");
        assertFalse(valueSet.hasName());

        final ValueSetAccessorR5 accessor = accessorOf(valueSet);

        assertThat(accessor.getName(), is(Optional.empty()));
        assertThat(accessor.getName().isPresent(), is(false));
    }

    @Test
    public void getNameReportsAnEmptyStringAsPresentValue() {
        final ValueSet valueSet = valueSet();
        valueSet.setName("");

        final ValueSetAccessorR5 accessor = accessorOf(valueSet);

        // a non-null (even empty) element counts as "has ..." for the FHIR model
        assertThat(accessor.getName(), is(Optional.of("")));
    }

    /* ------------------------------------------------------------------ */
    /* getUrl()                                                           */
    /* ------------------------------------------------------------------ */

    @Test
    public void getUrlReturnsTheWrappedUrlWhenPresent() {
        final ValueSet valueSet = valueSet();
        valueSet.setUrl("http://fhir.example.org/ValueSet/lab-loinc");
        assertTrue(valueSet.hasUrl());

        final ValueSetAccessorR5 accessor = accessorOf(valueSet);

        assertThat(accessor.getUrl(), is(Optional.of("http://fhir.example.org/ValueSet/lab-loinc")));
    }

    @Test
    public void getUrlReturnsEmptyOptionalWhenUrlIsAbsent() {
        final ValueSet valueSet = valueSet();
        valueSet.setName("only a name");
        assertFalse(valueSet.hasUrl());

        final ValueSetAccessorR5 accessor = accessorOf(valueSet);

        assertThat(accessor.getUrl(), is(Optional.empty()));
    }

    @Test
    public void getUrlReportsAnEmptyStringAsPresentValue() {
        final ValueSet valueSet = valueSet();
        valueSet.setUrl("");

        assertThat(accessorOf(valueSet).getUrl(), is(Optional.of("")));
    }

    /* ------------------------------------------------------------------ */
    /* getDescription()                                                   */
    /* ------------------------------------------------------------------ */

    @Test
    public void getDescriptionReturnsTheWrappedDescriptionWhenPresent() {
        final ValueSet valueSet = valueSet();
        valueSet.setDescription("A curated list of laboratory tests.");
        assertTrue(valueSet.hasDescription());

        final ValueSetAccessorR5 accessor = accessorOf(valueSet);

        assertThat(accessor.getDescription(), is(Optional.of("A curated list of laboratory tests.")));
    }

    @Test
    public void getDescriptionReturnsEmptyOptionalWhenDescriptionIsAbsent() {
        final ValueSet valueSet = valueSet();
        valueSet.setName("only a name");
        assertFalse(valueSet.hasDescription());

        final ValueSetAccessorR5 accessor = accessorOf(valueSet);

        assertThat(accessor.getDescription(), is(Optional.empty()));
    }

    @Test
    public void metadataElementsAreIndependentlyPresentOrAbsent() {
        final ValueSet valueSet = valueSet();
        valueSet.setName("only a name");

        final ValueSetAccessorR5 accessor = accessorOf(valueSet);

        assertThat(accessor.getName().isPresent(), is(true));
        assertThat(accessor.getUrl(), is(Optional.empty()));
        assertThat(accessor.getDescription(), is(Optional.empty()));
    }

    /* ------------------------------------------------------------------ */
    /* getCompose()                                                       */
    /* ------------------------------------------------------------------ */

    @Test
    public void getComposeReturnsEmptyOptionalWhenComposeIsAbsent() {
        final ValueSet valueSet = valueSet();
        valueSet.setName("no compose here");
        valueSet.setUrl("http://example.org/ValueSet/without-compose");
        assertFalse(valueSet.hasCompose());

        final ValueSetAccessorR5 accessor = accessorOf(valueSet);

        assertThat(accessor.getCompose(), is(Optional.empty()));
        assertThat(accessor.getCompose().isPresent(), is(false));
    }

    @Test
    public void getComposeDelegatesToRegisteredCacheWhenComposePresent() {
        final ValueSet valueSet = valueSet();
        valueSet.setCompose(new ValueSet.ComposeComponent());
        assertTrue(valueSet.hasCompose());

        final ValueSetAccessorR5 accessor = accessorOf(valueSet);

        // The compose backbone must be handed over to the cache. Because no cache instance can be
        // built from the public API of this library, the (null) cache reference fails - which
        // proves that the delegation really happens instead of constructing a local accessor.
        try {
            accessor.getCompose();
            fail("expected the compose backbone to be looked up in the accessor cache");
        } catch (final NullPointerException expected) {
            // expected: the cache reference is used for the lookup
        }
    }

    /* ------------------------------------------------------------------ */
    /* realistic end-to-end scenario                                      */
    /* ------------------------------------------------------------------ */

    @Test
    public void exposesAllMetadataOfATypicalValueSet() {
        final ValueSet valueSet = valueSet();
        valueSet.setName("LOINC most commonly tested lab tests");
        valueSet.setUrl("http://fhir.example.org/ValueSet/lab-loinc");
        valueSet.setDescription("A curated list of laboratory tests.");
        valueSet.setCompose(new ValueSet.ComposeComponent());

        final ValueSetAccessorR5 accessor = accessorOf(valueSet);

        assertThat(accessor.getName(), is(Optional.of("LOINC most commonly tested lab tests")));
        assertThat(accessor.getUrl(), is(Optional.of("http://fhir.example.org/ValueSet/lab-loinc")));
        assertThat(accessor.getDescription(), is(Optional.of("A curated list of laboratory tests.")));
    }

    /* ------------------------------------------------------------------ */
    /* equals / hashCode (generated by @EqualsAndHashCode)                */
    /* ------------------------------------------------------------------ */

    @Test
    public void equalityIsReflexiveAndDistinguishesOtherResources() {
        final ValueSet first = valueSet();
        first.setUrl("http://example.org/ValueSet/a");
        final ValueSet second = valueSet();
        second.setUrl("http://example.org/ValueSet/b");

        final ValueSetAccessorR5 accessor = accessorOf(first);
        final ValueSetAccessorR5 alias = accessor;
        final ValueSetAccessorR5 other = accessorOf(second);

        assertEquals(accessor, alias);
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals(new Object()));
        assertNotEquals(accessor, other);
    }
}
