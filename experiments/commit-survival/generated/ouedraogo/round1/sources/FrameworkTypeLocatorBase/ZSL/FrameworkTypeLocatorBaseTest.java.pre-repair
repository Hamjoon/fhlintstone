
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
package de.fhlintstone.accessors.implementations;

import ca.uhn.fhir.model.api.BaseRuntimeElementDefinition;
import ca.uhn.fhir.model.api.RuntimeResourceDefinition;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;

/**
 * Tests for {@link FrameworkTypeLocatorBase}.
 */
public class FrameworkTypeLocatorBaseTest {

    private static final String PATIENT_URL =
            FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient";
    private static final String CUSTOM_PROFILE_URL = "http://example.org/StructureDefinition/MyCustomProfile";
    private static final String VITALS_VALUE_SET_URL =
            FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX + "observation-vitalsigns";

    private static final TypeName WIDGET_TYPE = ClassName.get(Widget.class);
    private static final TypeName PATIENT_TYPE = ClassName.get(PatientResource.class);
    private static final TypeName CUSTOM_TYPE = ClassName.get(CustomResource.class);

    private static final Function<URI, Optional<TypeName>> NO_PREFERRED_TYPES = uri -> Optional.empty();

    private IContextProvider contextProvider;
    private TestFrameworkTypeLocator locator;

    /** Marker type used to emulate a generated (wired) implementation. */
    private static final class Widget {
    }

    /** Marker type used to emulate a HAPI resource implementation. */
    private static final class PatientResource {
    }

    /** Marker type used to emulate another HAPI resource implementation. */
    private static final class CustomResource {
    }

    /**
     * Concrete implementation of the abstract base class under test.
     */
    private static final class TestFrameworkTypeLocator extends FrameworkTypeLocatorBase {

        private final Map<String, Optional<TypeName>> wiredImplementations;

        TestFrameworkTypeLocator(final IContextProvider contextProvider,
                final Map<String, Optional<TypeName>> wiredImplementations) {
            super(contextProvider);
            this.wiredImplementations = wiredImplementations;
        }

        @Override
        protected Optional<TypeName> getWiredImplementation(final String resourceURI) {
            final Optional<TypeName> wired = this.wiredImplementations.get(resourceURI);
            return wired == null ? Optional.empty() : wired;
        }
    }

    @Before
    public void setUp() {
        this.contextProvider = Mockito.mock(IContextProvider.class);
        this.locator = new TestFrameworkTypeLocator(this.contextProvider,
                Collections.<String, Optional<TypeName>>emptyMap());
    }

    // ------------------------------------------------------------------
    // constants
    // ------------------------------------------------------------------

    @Test
    public void constantsHaveExpectedValues() {
        assertEquals("http://hl7.org/fhir/StructureDefinition/",
                FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX);
        assertEquals("http://hl7.org/fhir/ValueSet/", FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX);
    }

    // ------------------------------------------------------------------
    // determineType()
    // ------------------------------------------------------------------

    @Test
    public void determineTypeUsesWiredImplementationFirst() {
        final Map<String, Optional<TypeName>> wired = new HashMap<>();
        wired.put("fhir:BackboneElement", Optional.of(WIDGET_TYPE));
        final TestFrameworkTypeLocator wiredLocator =
                new TestFrameworkTypeLocator(this.contextProvider, wired);

        final Optional<TypeName> result = wiredLocator.determineType(URI.create("fhir:BackboneElement"));

        assertEquals(Optional.of(WIDGET_TYPE), result);
        Mockito.verifyNoMoreInteractions(this.contextProvider);
    }

    @Test
    public void determineTypeIsEmptyForUnknownNonHl7Uri() {
        final Optional<TypeName> result = this.locator.determineType(URI.create("http://example.org/Whatever"));

        assertFalse(result.isPresent());
        Mockito.verifyNoMoreInteractions(this.contextProvider);
    }

    @Test
    public void determineTypeResolvesHl7StructureDefinitionViaElementDefinition() {
        stubElementDefinition("Patient", PatientResource.class);

        final Optional<TypeName> result = this.locator.determineType(URI.create(PATIENT_URL));

        assertEquals(Optional.of(PATIENT_TYPE), result);
        Mockito.verify(this.contextProvider).getElementDefinition("Patient");
    }

    @Test
    public void determineTypeFallsBackToResourceDefinition() {
        stubElementDefinitionEmpty("Patient");
        stubResourceDefinition("Patient", PatientResource.class);

        final Optional<TypeName> result = this.locator.determineType(URI.create(PATIENT_URL));

        assertEquals(Optional.of(PATIENT_TYPE), result);
        Mockito.verify(this.contextProvider).getResourceDefinition("Patient");
    }

    @Test
    public void determineTypePrefersElementDefinitionOverResourceDefinition() {
        stubElementDefinition("Patient", PatientResource.class);
        stubResourceDefinition("Patient", CustomResource.class);

        final Optional<TypeName> result = this.locator.determineType(URI.create(PATIENT_URL));

        assertEquals(Optional.of(PATIENT_TYPE), result);
        Mockito.verify(this.contextProvider, Mockito.never()).getResourceDefinition(Mockito.anyString());
    }

    @Test
    public void determineTypeIsEmptyIfNeitherElementNorResourceDefinitionIsKnown() {
        stubElementDefinitionEmpty("Unknown");
        stubResourceDefinitionEmpty("Unknown");

        final Optional<TypeName> result = this.locator.determineType(
                URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Unknown"));

        assertFalse(result.isPresent());
    }

    @Test
    public void determineTypeStripsOnlyThePrefixOnce() {
        stubElementDefinitionEmpty("Some/Thing");
        stubResourceDefinitionEmpty("Some/Thing");

        final Optional<TypeName> result = this.locator.determineType(
                URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Some/Thing"));

        assertFalse(result.isPresent());
        Mockito.verify(this.contextProvider).getElementDefinition("Some/Thing");
        Mockito.verify(this.contextProvider).getResourceDefinition("Some/Thing");
    }

    // ------------------------------------------------------------------
    // makeAbsoluteStructureDefinitionReference()
    // ------------------------------------------------------------------

    @Test
    public void makeAbsoluteStructureDefinitionReferenceKeepsAbsoluteUris() throws Exception {
        final URI uri = this.locator.makeAbsoluteStructureDefinitionReference(
                "http://example.org/StructureDefinition/Patient");

        assertEquals(URI.create("http://example.org/StructureDefinition/Patient"), uri);
        assertTrue(uri.isAbsolute());
    }

    @Test
    public void makeAbsoluteStructureDefinitionReferencePrefixesRelativeReferences() throws Exception {
        final URI uri = this.locator.makeAbsoluteStructureDefinitionReference("Patient");

        assertEquals(URI.create(PATIENT_URL), uri);
    }

    @Test
    public void makeAbsoluteStructureDefinitionReferenceRejectsInvalidUris() {
        try {
            this.locator.makeAbsoluteStructureDefinitionReference("Not A Valid Uri");
            fail("Expected a URISyntaxException");
        } catch (final URISyntaxException e) {
            assertTrue(e instanceof URISyntaxException);
        }
    }

    // ------------------------------------------------------------------
    // makeAbsoluteValueSetReference()
    // ------------------------------------------------------------------

    @Test
    public void makeAbsoluteValueSetReferenceKeepsAbsoluteUris() throws Exception {
        final URI uri = this.locator.makeAbsoluteValueSetReference(VITALS_VALUE_SET_URL);

        assertEquals(URI.create(VITALS_VALUE_SET_URL), uri);
    }

    @Test
    public void makeAbsoluteValueSetReferencePrefixesRelativeReferences() throws Exception {
        final URI uri = this.locator.makeAbsoluteValueSetReference("observation-vitalsigns");

        assertEquals(URI.create(VITALS_VALUE_SET_URL), uri);
    }

    @Test
    public void makeAbsoluteValueSetReferenceRejectsInvalidUris() {
        try {
            this.locator.makeAbsoluteValueSetReference("Also Not Valid");
            fail("Expected a URISyntaxException");
        } catch (final URISyntaxException e) {
            assertTrue(e instanceof URISyntaxException);
        }
    }

    // ------------------------------------------------------------------
    // determineModelTypes() - basic behaviour
    // ------------------------------------------------------------------

    @Test
    public void determineModelTypesIsEmptyIfElementHasNoTypes() throws Exception {
        final IElementDefinitionAccessor element = element("Patient.name",
                Collections.<IElementTypeRefComponentAccessor>emptyList());

        final ImmutableCollection<IMappedType> result = this.locator.determineModelTypes(element);

        assertThat(result, hasSize(0));
        assertTrue(result.isEmpty());
    }

    @Test
    public void determineModelTypesSingleArgumentVariantUsesFrameworkTypes() throws Exception {
        stubResourceDefinition("Patient", PatientResource.class);
        final IElementDefinitionAccessor element = element("Patient.name",
                Collections.singletonList(typeRef(Optional.of("Patient"),
                        Collections.<ICanonicalTypeAccessor>emptyList())));

        final ImmutableCollection<IMappedType> singleArg = this.locator.determineModelTypes(element);
        final ImmutableCollection<IMappedType> withEmptyMapper = this.locator.determineModelTypes(element,
                NO_PREFERRED_TYPES);

        assertThat(singleArg, hasSize(1));
        assertThat(withEmptyMapper, hasSize(1));
        final IMappedType mapped = singleArg.iterator().next();
        assertEquals(Optional.of("Patient"), mapped.getTypeCode());
        assertEquals(Optional.of(URI.create(PATIENT_URL)), mapped.getTypeCodeURI());
        assertEquals(Optional.of(PATIENT_TYPE), mapped.getFrameworkType());
        assertEquals(Optional.empty(), mapped.getPreferredType());
        assertEquals(Optional.empty(), mapped.getProfile());
        assertEquals(Optional.empty(), mapped.getProfileURI());
    }

    @Test
    public void determineModelTypesUsesPreferredTypeForTypeCode() throws Exception {
        final IElementDefinitionAccessor element = element("Patient.name",
                Collections.singletonList(typeRef(Optional.of("Patient"),
                        Collections.<ICanonicalTypeAccessor>emptyList())));

        final ImmutableCollection<IMappedType> result = this.locator.determineModelTypes(element,
                preferredTypeFor(URI.create(PATIENT_URL), WIDGET_TYPE));

        assertThat(result, hasSize(1));
        final IMappedType mapped = result.iterator().next();
        assertEquals(Optional.of("Patient"), mapped.getTypeCode());
        assertEquals(Optional.of(URI.create(PATIENT_URL)), mapped.getTypeCodeURI());
        assertEquals(Optional.of(WIDGET_TYPE), mapped.getPreferredType());
        assertEquals(Optional.empty(), mapped.getFrameworkType());
    }

    @Test
    public void determineModelTypesUsesPreferredTypeForProfile() throws Exception {
        final IElementDefinitionAccessor element = element("Patient.telecom",
                Collections.singletonList(typeRef(Optional.of("Patient"),
                        Collections.singletonList(profile(CUSTOM_PROFILE_URL)))));

        final ImmutableCollection<IMappedType> result = this.locator.determineModelTypes(element,
                preferredTypeFor(URI.create(CUSTOM_PROFILE_URL), WIDGET_TYPE));

        assertThat(result, hasSize(1));
        final IMappedType mapped = result.iterator().next();
        assertEquals(Optional.of(CUSTOM_PROFILE_URL), mapped.getProfile());
        assertEquals(Optional.of(URI.create(CUSTOM_PROFILE_URL)), mapped.getProfileURI());
        assertEquals(Optional.of("Patient"), mapped.getTypeCode());
        assertEquals(Optional.of(URI.create(PATIENT_URL)), mapped.getTypeCodeURI());
        assertEquals(Optional.of(WIDGET_TYPE), mapped.getPreferredType());
        assertEquals(Optional.empty(), mapped.getFrameworkType());
    }

    @Test
    public void determineModelTypesResolvesProfileToFrameworkType() throws Exception {
        stubResourceDefinition("Patient", PatientResource.class);
        final IElementDefinitionAccessor element = element("Patient.name",
                Collections.singletonList(typeRef(Optional.of("Patient"),
                        Collections.singletonList(profile(PATIENT_URL)))));

        final ImmutableCollection<IMappedType> result = this.locator.determineModelTypes(element);

        assertThat(result, hasSize(1));
        final IMappedType mapped = result.iterator().next();
        assertEquals(Optional.of(PATIENT_URL), mapped.getProfile());
        assertEquals(Optional.of(URI.create(PATIENT_URL)), mapped.getProfileURI());
        assertEquals(Optional.of(PATIENT_TYPE), mapped.getFrameworkType());
        assertEquals(Optional.empty(), mapped.getPreferredType());
    }

    @Test
    public void determineModelTypesSkipsUnresolvableProfilesWithoutTypeCode() throws Exception {
        final IElementDefinitionAccessor element = element("Patient.name",
                Collections.singletonList(typeRef(Optional.<String>empty(),
                        Collections.singletonList(profile(CUSTOM_PROFILE_URL)))));

        final ImmutableCollection<IMappedType> result = this.locator.determineModelTypes(element);

        assertThat(result, hasSize(0));
    }

    @Test
    public void determineModelTypesFallsBackToTypeCodeWhenProfileCannotBeResolved() throws Exception {
        stubResourceDefinition("Patient", PatientResource.class);
        final IElementDefinitionAccessor element = element("Patient.name",
                Collections.singletonList(typeRef(Optional.of("Patient"),
                        Collections.singletonList(profile(CUSTOM_PROFILE_URL)))));

        final ImmutableCollection<IMappedType> result = this.locator.determineModelTypes(element);

        assertThat(result, hasSize(1));
        final IMappedType mapped = result.iterator().next();
        assertEquals(Optional.of("Patient"), mapped.getTypeCode());
        assertEquals(Optional.of(URI.create(PATIENT_URL)), mapped.getTypeCodeURI());
        assertEquals(Optional.of(PATIENT_TYPE), mapped.getFrameworkType());
        assertEquals(Optional.empty(), mapped.getProfile());
        assertEquals(Optional.empty(), mapped.getProfileURI());
    }

    @Test
    public void determineModelTypesSkipsTypeWithoutCodeAndWithoutProfile() throws Exception {
        final IElementDefinitionAccessor element = element("Patient.name",
                Collections.singletonList(typeRef(Optional.<String>empty(),
                        Collections.<ICanonicalTypeAccessor>emptyList())));

        final ImmutableCollection<IMappedType> result = this.locator.determineModelTypes(element);

        assertThat(result, hasSize(0));
    }

    @Test
    public void determineModelTypesCombinesSeveralTypes() throws Exception {
        stubResourceDefinition("Patient", PatientResource.class);
        final IElementTypeRefComponentAccessor codeOnly = typeRef(Optional.of("Patient"),
                Collections.<ICanonicalTypeAccessor>emptyList());
        final IElementTypeRefComponentAccessor profiled = typeRef(Optional.of("backboneelement"),
                Collections.singletonList(profile(CUSTOM_PROFILE_URL)));
        final IElementDefinitionAccessor element = element("Patient.contained",
                Arrays.asList(codeOnly, profiled));

        final ImmutableCollection<IMappedType> result = this.locator.determineModelTypes(element,
                preferredTypeFor(URI.create(CUSTOM_PROFILE_URL), WIDGET_TYPE));

        assertThat(result, hasSize(2));
        boolean sawCodeMapping = false;
        boolean sawProfileMapping = false;
        for (final IMappedType mapped : result) {
            if (mapped.getProfile().isPresent()) {
                sawProfileMapping = true;
                assertEquals(Optional.of(WIDGET_TYPE), mapped.getPreferredType());
            } else {
                sawCodeMapping = true;
                assertEquals(Optional.of(PATIENT_TYPE), mapped.getFrameworkType());
            }
        }
        assertTrue(sawCodeMapping);
        assertTrue(sawProfileMapping);
    }

    @Test
    public void determineModelTypesToleratesInvalidTypeCodeWhenProfileIsValid() throws Exception {
        stubResourceDefinition("Patient", PatientResource.class);
        final IElementDefinitionAccessor element = element("Patient.name",
                Collections.singletonList(typeRef(Optional.of("Bad Type Code"),
                        Collections.singletonList(profile(PATIENT_URL)))));

        final ImmutableCollection<IMappedType> result = this.locator.determineModelTypes(element);

        assertThat(result, hasSize(1));
        final IMappedType mapped = result.iterator().next();
        assertEquals(Optional.of("Bad Type Code"), mapped.getTypeCode());
        assertEquals(Optional.empty(), mapped.getTypeCodeURI());
        assertEquals(Optional.of(PATIENT_URL), mapped.getProfile());
        assertEquals(Optional.of(PATIENT_TYPE), mapped.getFrameworkType());
    }

    @Test
    public void determineModelTypesThrowsForInvalidProfileUri() throws Exception {
        final IElementDefinitionAccessor element = element("Patient.name",
                Collections.singletonList(typeRef(Optional.of("Patient"),
                        Collections.singletonList(profile("Not A Valid Profile")))));

        try {
            this.locator.determineModelTypes(element);
            fail("Expected a TypeLocatorException");
        } catch (final TypeLocatorException e) {
            assertEquals("Element Patient.name has an invalid type profile URI", e.getMessage());
            assertTrue(e.getCause() instanceof URISyntaxException);
        }
    }

    @Test
    public void determineModelTypesThrowsForInvalidTypeCodeUri() throws Exception {
        final IElementDefinitionAccessor element = element("Patient.name",
                Collections.singletonList(typeRef(Optional.of("Bad Type Code"),
                        Collections.<ICanonicalTypeAccessor>emptyList())));

        try {
            this.locator.determineModelTypes(element, preferredTypeFor(URI.create(PATIENT_URL), WIDGET_TYPE));
            fail("Expected a TypeLocatorException");
        } catch (final TypeLocatorException e) {
            assertEquals("Element Patient.name has an invalid type code URI", e.getMessage());
            assertTrue(e.getCause() instanceof URISyntaxException);
        }
    }

    @Test
    public void determineModelTypesUsesPlaceholderForElementsWithoutId() throws Exception {
        final IElementDefinitionAccessor element = element(null,
                Collections.singletonList(typeRef(Optional.of("Patient"),
                        Collections.singletonList(profile("Not A Valid Profile")))));

        try {
            this.locator.determineModelTypes(element);
            fail("Expected a TypeLocatorException");
        } catch (final TypeLocatorException e) {
            assertEquals("Element (no ID) has an invalid type profile URI", e.getMessage());
        }
    }

    @Test
    public void determineModelTypesHandlesMultipleProfilesOnOneType() throws Exception {
        stubResourceDefinition("Patient", PatientResource.class);
        final IElementDefinitionAccessor element = element("Patient.name",
                Collections.singletonList(typeRef(Optional.of("Patient"),
                        Arrays.asList(profile(CUSTOM_PROFILE_URL), profile(PATIENT_URL)))));

        final ImmutableCollection<IMappedType> result = this.locator.determineModelTypes(element);

        assertThat(result, hasSize(1));
        final IMappedType mapped = result.iterator().next();
        assertEquals(Optional.of(PATIENT_URL), mapped.getProfile());
        assertEquals(Optional.of(PATIENT_TYPE), mapped.getFrameworkType());
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static IElementDefinitionAccessor element(final String id,
            final Collection<IElementTypeRefComponentAccessor> types) {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.ofNullable(id));
        Mockito.when(element.getType()).thenReturn(ImmutableList.copyOf(types));
        return element;
    }

    private static IElementTypeRefComponentAccessor typeRef(final Optional<String> code,
            final Collection<ICanonicalTypeAccessor> profiles) {
        final IElementTypeRefComponentAccessor type = Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(type.getCode()).thenReturn(code);
        Mockito.when(type.getProfile()).thenReturn(ImmutableList.copyOf(profiles));
        return type;
    }

    private static ICanonicalTypeAccessor profile(final String url) {
        final ICanonicalTypeAccessor profile = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.when(profile.getValue()).thenReturn(Optional.ofNullable(url));
        return profile;
    }

    private static Function<URI, Optional<TypeName>> preferredTypeFor(final URI uri, final TypeName type) {
        return candidate -> uri.equals(candidate) ? Optional.of(type) : Optional.empty();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void stubElementDefinition(final String name, final Class<?> implementingClass) {
        final BaseRuntimeElementDefinition definition = Mockito.mock(BaseRuntimeElementDefinition.class);
        Mockito.doReturn(implementingClass).when(definition).getImplementingClass();
        Mockito.doReturn(Optional.of(definition)).when(this.contextProvider).getElementDefinition(name);
    }

    private void stubElementDefinitionEmpty(final String name) {
        Mockito.doReturn(Optional.<BaseRuntimeElementDefinition<?>>empty())
                .when(this.contextProvider).getElementDefinition(name);
    }

    private void stubResourceDefinition(final String name, final Class<?> implementingClass) {
        final RuntimeResourceDefinition definition = Mockito.mock(RuntimeResourceDefinition.class);
        Mockito.doReturn(implementingClass).when(definition).getImplementingClass();
        Mockito.doReturn(Optional.of(definition)).when(this.contextProvider).getResourceDefinition(name);
    }

    private void stubResourceDefinitionEmpty(final String name) {
        Mockito.doReturn(Optional.<RuntimeResourceDefinition>empty())
                .when(this.contextProvider).getResourceDefinition(name);
    }
}

