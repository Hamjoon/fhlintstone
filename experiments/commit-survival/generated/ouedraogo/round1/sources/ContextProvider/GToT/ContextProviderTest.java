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
package de.fhlintstone.process;

import ca.uhn.fhir.context.BaseRuntimeElementDefinition;
import ca.uhn.fhir.context.FhirVersionEnum;
import ca.uhn.fhir.context.RuntimeResourceDefinition;
import ca.uhn.fhir.parser.IParser;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.instance.model.api.IBase;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit 4 test suite for {@link ContextProvider}.
 *
 * <p>The suite is driven exclusively through the public API of the class under test:
 * no library type is mocked or subclassed and no private member is injected.</p>
 */
public class ContextProviderTest {

    /** Name of an element/resource that exists in every FHIR revision supported by HAPI. */
    private static final String PATIENT = "Patient";

    /** Minimal valid payload used to obtain a genuine {@link IBaseResource} instance. */
    private static final String PATIENT_JSON = "{\"resourceType\": \"Patient\", \"id\": \"example\"}";

    /**
     * A single provider whose {@link ca.uhn.fhir.context.FhirContext} has already been instantiated.
     * Instantiating a FHIR context is expensive, therefore it happens exactly once for all
     * read-only lookups (edge case E10).
     */
    private static ContextProvider initialisedProvider;

    /** A brand new provider for every single test case. */
    private ContextProvider provider;

    @BeforeClass
    public static void createInitialisedProvider() {
        initialisedProvider = new ContextProvider();
        initialisedProvider.setFhirVersion(FhirVersionEnum.R4);
        // forces the lazy instantiation of the underlying FhirContext
        assertNotNull("The JSON parser must be creatable", initialisedProvider.newJsonParser());
    }

    @Before
    public void createFreshProvider() {
        provider = new ContextProvider();
    }

    /** Parses a real resource instance through the public parser factory of the class under test. */
    private static IBaseResource parsePatient() {
        return initialisedProvider.newJsonParser().parseResource(PATIENT_JSON);
    }

    /**
     * Returns a FHIR version different to the given one without hard-coding version specific
     * enum constants (portability, edge case E11).
     */
    private static FhirVersionEnum otherVersionThan(final FhirVersionEnum version) {
        for (final FhirVersionEnum candidate : FhirVersionEnum.values()) {
            if (!candidate.equals(version)) {
                return candidate;
            }
        }
        throw new IllegalStateException("No alternative FHIR version is available.");
    }

    // ------------------------------------------------------------------
    // Constructor + getFhirVersion()
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAContextProviderWithoutFhirVersion() {
        final ContextProvider fresh = new ContextProvider();

        assertThat(fresh, Matchers.instanceOf(IContextProvider.class));
        assertThat(fresh.getFhirVersion(), Matchers.is(Optional.empty()));
    }

    @Test
    public void testGetFhirVersionIsEmptyAsLongAsNoVersionHasBeenSet() {
        assertThat(provider.getFhirVersion(), Matchers.is(Optional.empty()));
        // repeated calls must not change anything
        assertThat(provider.getFhirVersion(), Matchers.is(Optional.empty()));
    }

    // ------------------------------------------------------------------
    // setFhirVersion(...)
    // ------------------------------------------------------------------

    @Test
    public void testSetFhirVersionStoresTheSelectedVersion() {
        provider.setFhirVersion(FhirVersionEnum.R4);

        assertEquals(Optional.of(FhirVersionEnum.R4), provider.getFhirVersion());
    }

    @Test
    public void testSetFhirVersionMayBeChangedWhileNoContextExistsYet() {
        provider.setFhirVersion(FhirVersionEnum.R4);

        final FhirVersionEnum other = otherVersionThan(FhirVersionEnum.R4);
        provider.setFhirVersion(other);

        assertEquals("The version may still be replaced before the context is created",
                Optional.of(other), provider.getFhirVersion());
    }

    @Test
    public void testSetFhirVersionRejectsNullBeforeTheContextIsCreated() {
        try {
            provider.setFhirVersion(null);
            fail("Expected a NullPointerException because Optional.of() does not accept null values.");
        } catch (final NullPointerException expected) {
            assertNotNull(expected);
        }

        assertThat("The state must stay untouched", provider.getFhirVersion(), Matchers.is(Optional.empty()));
    }

    @Test
    public void testSettingTheSameFhirVersionAgainAfterContextCreationIsAllowed() {
        // the shared provider already owns an instantiated context
        initialisedProvider.setFhirVersion(FhirVersionEnum.R4);

        assertEquals(Optional.of(FhirVersionEnum.R4), initialisedProvider.getFhirVersion());
    }

    @Test
    public void testChangingTheFhirVersionAfterContextCreationThrowsIllegalStateException() {
        final FhirVersionEnum other = otherVersionThan(FhirVersionEnum.R4);

        try {
            initialisedProvider.setFhirVersion(other);
            fail("Expected an IllegalStateException when changing the FHIR version after context instantiation.");
        } catch (final IllegalStateException expected) {
            assertThat(expected.getMessage(), Matchers.containsString("Changing the FHIR version"));
        }

        assertEquals("The stored version must not have been modified",
                Optional.of(FhirVersionEnum.R4), initialisedProvider.getFhirVersion());
    }

    // ------------------------------------------------------------------
    // newJsonParser()  (and the private get() it delegates to)
    // ------------------------------------------------------------------

    @Test
    public void testNewJsonParserWithoutFhirVersionThrowsIllegalStateException() {
        try {
            provider.newJsonParser();
            fail("Expected an IllegalStateException when no FHIR version has been set.");
        } catch (final IllegalStateException expected) {
            assertThat(expected.getMessage(), Matchers.containsString("without a FHIR version set"));
        }

        assertThat(provider.getFhirVersion(), Matchers.is(Optional.empty()));
    }

    @Test
    public void testNewJsonParserInstantiatesTheContextLazily() {
        final ContextProvider lazy = new ContextProvider();
        assertThat(lazy.getFhirVersion(), Matchers.is(Optional.empty()));

        lazy.setFhirVersion(FhirVersionEnum.R4);
        final IParser parser = lazy.newJsonParser();

        assertNotNull("A parser must be handed out once a version is known", parser);
        assertEquals(Optional.of(FhirVersionEnum.R4), lazy.getFhirVersion());

        // the context is now cached, therefore the version became immutable
        try {
            lazy.setFhirVersion(otherVersionThan(FhirVersionEnum.R4));
            fail("Expected an IllegalStateException after the context has been instantiated.");
        } catch (final IllegalStateException expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void testNewJsonParserReusesTheAlreadyInstantiatedContext() {
        final IParser first = initialisedProvider.newJsonParser();
        final IParser second = initialisedProvider.newJsonParser();

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame("Every call hands out a fresh parser backed by the cached context", first, second);
    }

    // ------------------------------------------------------------------
    // getElementDefinition(...)
    // ------------------------------------------------------------------

    @Test
    public void testGetElementDefinitionByNameResolvesAKnownElement() {
        final Optional<BaseRuntimeElementDefinition<?>> definition =
                initialisedProvider.getElementDefinition(PATIENT);

        assertTrue("Patient must be resolvable", definition.isPresent());
        assertNotNull(definition.get());
    }

    @Test
    public void testGetElementDefinitionWithUnknownNameReturnsAnEmptyOptional() {
        final Optional<BaseRuntimeElementDefinition<?>> definition =
                initialisedProvider.getElementDefinition("ThisElementDoesNotExist");

        assertThat(definition, Matchers.is(Optional.<BaseRuntimeElementDefinition<?>>empty()));
    }

    @Test
    public void testGetElementDefinitionWithNullNameReturnsAnEmptyOptional() {
        final Optional<BaseRuntimeElementDefinition<?>> definition =
                initialisedProvider.getElementDefinition((String) null);

        assertThat("Lookup failures are swallowed and reported as an empty Optional",
                definition, Matchers.is(Optional.<BaseRuntimeElementDefinition<?>>empty()));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testGetElementDefinitionByTypeResolvesTheTypeOfAParsedResource() {
        final IBaseResource patient = parsePatient();
        final Class<? extends IBase> patientType = (Class<? extends IBase>) patient.getClass();

        final Optional<BaseRuntimeElementDefinition<?>> definition =
                initialisedProvider.getElementDefinition(patientType);

        assertTrue("The type of a parsed resource must be resolvable", definition.isPresent());
        assertNotNull(definition.get());
    }

    @Test
    public void testGetElementDefinitionWithUnmappedTypeReturnsAnEmptyOptional() {
        // a plain marker interface is not a registered FHIR resource type
        final Optional<BaseRuntimeElementDefinition<?>> definition =
                initialisedProvider.getElementDefinition(IBaseResource.class);

        assertThat(definition, Matchers.is(Optional.<BaseRuntimeElementDefinition<?>>empty()));
    }

    // ------------------------------------------------------------------
    // getResourceDefinition(...)
    // ------------------------------------------------------------------

    @Test
    public void testGetResourceDefinitionByNameResolvesAKnownResource() {
        final Optional<RuntimeResourceDefinition> definition =
                initialisedProvider.getResourceDefinition(PATIENT);

        assertTrue("Patient must be resolvable", definition.isPresent());
        assertNotNull(definition.get());
    }

    @Test
    public void testGetResourceDefinitionWithUnknownNameReturnsAnEmptyOptional() {
        final Optional<RuntimeResourceDefinition> definition =
                initialisedProvider.getResourceDefinition("ThisResourceDoesNotExist");

        assertThat(definition, Matchers.is(Optional.<RuntimeResourceDefinition>empty()));
    }

    @Test
    public void testGetResourceDefinitionOfResourceInstanceResolvesItsDefinition() {
        final IBaseResource patient = parsePatient();

        final Optional<RuntimeResourceDefinition> fromInstance = initialisedProvider.getResourceDefinition(patient);
        final Optional<RuntimeResourceDefinition> fromName = initialisedProvider.getResourceDefinition(PATIENT);

        assertTrue("The definition of a real resource instance must be resolvable", fromInstance.isPresent());
        assertNotNull(fromInstance.get());
        assertTrue("The name based lookup must succeed as well", fromName.isPresent());
    }

    @Test
    public void testGetResourceDefinitionWithNullResourceReturnsAnEmptyOptional() {
        final Optional<RuntimeResourceDefinition> definition =
                initialisedProvider.getResourceDefinition((IBaseResource) null);

        assertThat("The defensive catch converts the internal failure into an empty Optional",
                definition, Matchers.is(Optional.<RuntimeResourceDefinition>empty()));
    }
}
