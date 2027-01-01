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
import javax.annotation.Nonnull;
import org.hl7.fhir.instance.model.api.IBase;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import de.fhlintstone.process.ContextProvider;
import de.fhlintstone.process.IContextProvider;

/**
 * Tests for {@link ContextProvider}.
 *
 * <p>All tests use real objects only: the {@code FhirContext} is created by the class under test itself
 * (via {@link FhirVersionEnum#newContext()}), nothing is mocked.</p>
 */
public class ContextProviderTest {

    private static final String NO_VERSION_SET =
            "Unable to instantiate the context without a FHIR version set.";
    private static final String VERSION_LOCKED =
            "Changing the FHIR version after context instantiation is not allowed.";

    private static FhirVersionEnum probedVersion;

    /**
     * Returns the first FHIR version whose runtime model is available on the class path, so that the
     * suite does not depend on one particular structures artefact.
     */
    private static synchronized FhirVersionEnum supportedFhirVersion() {
        if (probedVersion == null) {
            probedVersion = FhirVersionEnum.R4;
            for (final FhirVersionEnum candidate : new FhirVersionEnum[] {FhirVersionEnum.R4, FhirVersionEnum.DSTU3}) {
                try {
                    candidate.newContext();
                    probedVersion = candidate;
                    break;
                } catch (final Throwable ignored) {
                    // the runtime model of this FHIR version is not available, try the next one
                }
            }
        }
        return probedVersion;
    }

    private static FhirVersionEnum otherVersionOf(final FhirVersionEnum version) {
        return version == FhirVersionEnum.R4 ? FhirVersionEnum.DSTU3 : FhirVersionEnum.R4;
    }

    private static ContextProvider newProvider() {
        return new ContextProvider();
    }

    private static ContextProvider newProviderWithVersion() {
        final ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(supportedFhirVersion());
        return provider;
    }

    // ---------------------------------------------------------------------------------------------
    // getFhirVersion()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getFhirVersionIsEmptyWhileNoVersionHasBeenSet() {
        final IContextProvider provider = newProvider();

        assertThat(provider.getFhirVersion(), Matchers.notNullValue());
        assertFalse("A fresh provider must not expose a FHIR version.", provider.getFhirVersion().isPresent());
        assertEquals(Optional.empty(), provider.getFhirVersion());
    }

    @Test
    public void getFhirVersionReturnsTheVersionWhichHasBeenSet() {
        final ContextProvider provider = newProvider();

        provider.setFhirVersion(FhirVersionEnum.DSTU3);

        assertThat(provider.getFhirVersion(), Matchers.notNullValue());
        assertTrue(provider.getFhirVersion().isPresent());
        assertEquals(FhirVersionEnum.DSTU3, provider.getFhirVersion().get());
        assertEquals(Optional.of(FhirVersionEnum.DSTU3), provider.getFhirVersion());
    }

    @Test
    public void providersDoNotShareTheirState() {
        final ContextProvider first = newProvider();
        final ContextProvider second = newProvider();

        first.setFhirVersion(FhirVersionEnum.R4);

        assertEquals(Optional.of(FhirVersionEnum.R4), first.getFhirVersion());
        assertFalse(second.getFhirVersion().isPresent());
    }

    // ---------------------------------------------------------------------------------------------
    // setFhirVersion(..)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void setFhirVersionMayBeReplacedAsLongAsNoContextExists() {
        final ContextProvider provider = newProvider();

        provider.setFhirVersion(FhirVersionEnum.R4);
        provider.setFhirVersion(FhirVersionEnum.DSTU3);
        provider.setFhirVersion(FhirVersionEnum.DSTU3); // setting the same value again is a no-op

        assertEquals(Optional.of(FhirVersionEnum.DSTU3), provider.getFhirVersion());
    }

    @Test
    public void setFhirVersionAcceptsTheSameVersionAfterTheContextHasBeenCreated() {
        final ContextProvider provider = newProviderWithVersion();
        final FhirVersionEnum version = supportedFhirVersion();

        assertNotNull(provider.newJsonParser());

        // the context exists now, but re-applying the very same version is still allowed
        provider.setFhirVersion(version);

        assertEquals(Optional.of(version), provider.getFhirVersion());
        assertNotNull(provider.newJsonParser());
    }

    @Test
    public void setFhirVersionRejectsADifferentVersionAfterTheContextHasBeenCreated() {
        final ContextProvider provider = newProviderWithVersion();
        final FhirVersionEnum version = supportedFhirVersion();
        provider.newJsonParser(); // forces the instantiation of the context

        try {
            provider.setFhirVersion(otherVersionOf(version));
            fail("Changing the FHIR version after context instantiation must be rejected.");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(), Matchers.containsString(VERSION_LOCKED));
        }

        assertEquals(Optional.of(version), provider.getFhirVersion());
    }

    @Test
    public void setFhirVersionRejectsNullAfterTheContextHasBeenCreated() {
        final ContextProvider provider = newProviderWithVersion();
        provider.newJsonParser();

        try {
            provider.setFhirVersion(null);
            fail("Setting a null FHIR version after context instantiation must be rejected.");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(), Matchers.containsString(VERSION_LOCKED));
        }
    }

    @Test
    public void setFhirVersionRejectsNullBeforeTheContextHasBeenCreated() {
        final ContextProvider provider = newProvider();

        try {
            provider.setFhirVersion(null);
            fail("Storing a null FHIR version is not supported by the current implementation.");
        } catch (final NullPointerException e) {
            // Optional.of(..) refuses null, the previous state is kept untouched
            assertFalse(provider.getFhirVersion().isPresent());
        }
    }

    @Test
    public void unsuccessfulLookupsStillInstantiateTheContextAndLockTheFhirVersion() {
        final ContextProvider provider = newProvider();
        final FhirVersionEnum version = supportedFhirVersion();
        provider.setFhirVersion(version);

        assertEquals(Optional.empty(), provider.getResourceDefinition("ThisResourceDoesNotExist"));

        // the context has been built although the lookup failed, therefore the version is locked now
        try {
            provider.setFhirVersion(otherVersionOf(version));
            fail("The FHIR version must stay locked once the context has been instantiated.");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(), Matchers.containsString(VERSION_LOCKED));
        }

        assertEquals(Optional.of(version), provider.getFhirVersion());
    }

    // ---------------------------------------------------------------------------------------------
    // newJsonParser()  (exercises the private get())
    // ---------------------------------------------------------------------------------------------

    @Test
    public void newJsonParserReturnsAParserAndCachesTheContext() {
        final ContextProvider provider = newProviderWithVersion();

        final IParser parser = provider.newJsonParser();
        assertThat(parser, Matchers.notNullValue());

        // a second parser is served from the very same, already instantiated context
        assertThat(provider.newJsonParser(), Matchers.notNullValue());
        assertEquals(Optional.of(supportedFhirVersion()), provider.getFhirVersion());
    }

    @Test
    public void newJsonParserRequiresAFhirVersion() {
        final IContextProvider provider = newProvider();

        try {
            provider.newJsonParser();
            fail("Creating a parser without a FHIR version must fail.");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(), Matchers.containsString(NO_VERSION_SET));
        }

        assertFalse("A failed instantiation must not store a version.", provider.getFhirVersion().isPresent());
    }

    // ---------------------------------------------------------------------------------------------
    // getElementDefinition(String)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getElementDefinitionByNameReturnsEmptyIfNoFhirVersionIsSet() {
        // get() is called inside the protected try block, therefore the error is swallowed
        final IContextProvider provider = newProvider();

        final Optional<BaseRuntimeElementDefinition<?>> definition =
                provider.getElementDefinition("ThisElementDoesNotExist");

        assertThat(definition, Matchers.notNullValue());
        assertEquals(Optional.empty(), definition);
        assertFalse(provider.getFhirVersion().isPresent());
    }

    @Test
    public void getElementDefinitionByNameReturnsEmptyForUnknownNames() {
        final IContextProvider provider = newProviderWithVersion();

        final Optional<BaseRuntimeElementDefinition<?>> definition =
                provider.getElementDefinition("ThisElementDefinitionDoesNotExist");

        assertThat(definition, Matchers.notNullValue());
        assertEquals(Optional.empty(), definition);
    }

    @Test
    public void getElementDefinitionByNameToleratesANullName() {
        final IContextProvider provider = newProviderWithVersion();

        assertEquals(Optional.empty(), provider.getElementDefinition((String) null));
    }

    @Test
    public void getElementDefinitionByNameNeverThrowsAndAlwaysReturnsAnOptional() {
        final IContextProvider provider = newProviderWithVersion();

        // regardless of whether the underlying context resolves the name or reports an error,
        // the contract is: never throw, always return an Optional
        assertThat(provider.getElementDefinition("Patient"), Matchers.notNullValue());
        assertThat(provider.getElementDefinition("Patient.name"), Matchers.notNullValue());
    }

    // ---------------------------------------------------------------------------------------------
    // getElementDefinition(Class)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getElementDefinitionByTypeReturnsEmptyIfNoFhirVersionIsSet() {
        final IContextProvider provider = newProvider();

        final Optional<BaseRuntimeElementDefinition<?>> definition =
                provider.getElementDefinition((Class<? extends IBase>) IBase.class);

        assertThat(definition, Matchers.notNullValue());
        assertEquals(Optional.empty(), definition);
    }

    @Test
    public void getElementDefinitionByTypeReturnsEmptyIfNoTypeIsProvided() {
        final IContextProvider provider = newProviderWithVersion();

        assertEquals(Optional.empty(), provider.getElementDefinition((Class<? extends IBase>) null));
    }

    // ---------------------------------------------------------------------------------------------
    // getResourceDefinition(String)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getResourceDefinitionByNameResolvesKnownResources() {
        final IContextProvider provider = newProviderWithVersion();

        final Optional<RuntimeResourceDefinition> definition = provider.getResourceDefinition("Patient");

        assertThat(definition, Matchers.notNullValue());
        assertTrue("The Patient resource definition must be resolvable.", definition.isPresent());
    }

    @Test
    public void getResourceDefinitionByNameReturnsEmptyForUnknownResources() {
        final IContextProvider provider = newProviderWithVersion();

        final Optional<RuntimeResourceDefinition> definition =
                provider.getResourceDefinition("ThisResourceDoesNotExist");

        assertThat(definition, Matchers.notNullValue());
        assertEquals(Optional.empty(), definition);
    }

    @Test
    public void getResourceDefinitionByNameToleratesANullName() {
        final IContextProvider provider = newProviderWithVersion();

        assertEquals(Optional.empty(), provider.getResourceDefinition((String) null));
    }

    @Test
    public void getResourceDefinitionByNameReturnsEmptyIfNoFhirVersionIsSet() {
        final IContextProvider provider = newProvider();

        assertEquals(Optional.empty(), provider.getResourceDefinition("Patient"));
        assertFalse(provider.getFhirVersion().isPresent());
    }

    @Test
    public void repeatedLookupsReturnConsistentResults() {
        final ContextProvider provider = newProviderWithVersion();

        final Optional<RuntimeResourceDefinition> first = provider.getResourceDefinition("Patient");
        final Optional<RuntimeResourceDefinition> second = provider.getResourceDefinition("Patient");

        assertTrue(first.isPresent());
        assertTrue(second.isPresent());
        assertThat(second, Matchers.equalTo(first));
    }

    // ---------------------------------------------------------------------------------------------
    // getResourceDefinition(IBaseResource)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getResourceDefinitionForResourceReturnsEmptyIfNoInstanceIsProvided() {
        final IContextProvider provider = newProviderWithVersion();

        final Optional<RuntimeResourceDefinition> definition =
                provider.getResourceDefinition((IBaseResource) null);

        assertThat(definition, Matchers.notNullValue());
        assertEquals(Optional.empty(), definition);
    }

    @Test
    public void getResourceDefinitionForResourceReturnsEmptyIfNoFhirVersionIsSet() {
        final IContextProvider provider = newProvider();

        assertEquals(Optional.empty(), provider.getResourceDefinition((IBaseResource) null));
        assertFalse(provider.getFhirVersion().isPresent());
    }
}
