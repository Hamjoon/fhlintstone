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
package de.fhlintstone.accessors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;

/**
 * Comprehensive JUnit 4 test suite for {@link AccessorProvider}.
 *
 * <p>All FHIR model objects are real instances created through their public no-argument
 * constructors. The two injected collaborators ({@link IContextProvider} and
 * {@link IPackageRegistry}) have no concrete implementation in the published API surface and
 * are therefore replaced by controlled test doubles.</p>
 */
public class AccessorProviderTest {

	private static final URI STRUCTURE_DEFINITION_URI =
			URI.create("http://fhlintstone.example.org/fhir/StructureDefinition/Patient");
	private static final URI VALUE_SET_URI =
			URI.create("http://fhlintstone.example.org/fhir/ValueSet/administrative-gender");
	private static final URI CODE_SYSTEM_URI =
			URI.create("http://fhlintstone.example.org/fhir/CodeSystem/administrative-gender");

	private static final String UNSUPPORTED_FHIR_VERSION_EXCEPTION = "UnsupportedFHIRVersionException";

	private IContextProvider contextProvider;
	private IPackageRegistry packageRegistry;
	private AccessorProvider underTest;

	@Before
	public void setUp() {
		this.contextProvider = Mockito.mock(IContextProvider.class);
		this.packageRegistry = Mockito.mock(IPackageRegistry.class);
		this.underTest = new AccessorProvider(this.contextProvider, this.packageRegistry);
		givenFhirVersion(FhirVersionEnum.R4);
	}

	// ------------------------------------------------------------------ fixtures

	private void givenFhirVersion(final FhirVersionEnum fhirVersion) {
		when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(fhirVersion));
	}

	private void givenUnknownFhirVersion() {
		when(this.contextProvider.getFhirVersion()).thenReturn(Optional.<FhirVersionEnum>empty());
	}

	private static StructureDefinition r4StructureDefinition() {
		final StructureDefinition resource = new StructureDefinition();
		resource.setUrl(STRUCTURE_DEFINITION_URI.toString());
		return resource;
	}

	private static ValueSet r4ValueSet() {
		final ValueSet resource = new ValueSet();
		resource.setUrl(VALUE_SET_URI.toString());
		return resource;
	}

	private static CodeSystem r4CodeSystem() {
		final CodeSystem resource = new CodeSystem();
		resource.setUrl(CODE_SYSTEM_URI.toString());
		return resource;
	}

	private static String simpleName(final Throwable throwable) {
		return throwable == null ? "<none>" : throwable.getClass().getSimpleName();
	}

	// ============================================================ constructor

	@Test
	public void constructorStoresBothCollaboratorsWithoutValidatingThem() {
		final AccessorProvider provider = new AccessorProvider(this.contextProvider, this.packageRegistry);

		assertNotNull("Constructor must not reject its collaborators", provider);
		// nothing is dereferenced until an accessor is requested
		assertNotNull(provider.provideStructureDefinitionAccessor(r4StructureDefinition()));
	}

	@Test
	public void constructorDefersFailuresUntilFirstUse() {
		final AccessorProvider providerWithoutCollaborators = new AccessorProvider(null, null);

		assertNotNull(providerWithoutCollaborators);
		assertThrows("Collaborators are only dereferenced lazily",
				NullPointerException.class,
				() -> providerWithoutCollaborators.provideStructureDefinitionAccessor(r4StructureDefinition()));
	}

	@Test
	public void equalityIsDerivedFromBothCollaborators() {
		final AccessorProvider sameDependencies =
				new AccessorProvider(this.contextProvider, this.packageRegistry);

		assertEquals("Identical collaborators must produce equal providers", underTest, sameDependencies);
		assertEquals(underTest.hashCode(), sameDependencies.hashCode());
		assertNotEquals("A different context provider must yield a different provider",
				underTest,
				new AccessorProvider(Mockito.mock(IContextProvider.class), this.packageRegistry));
		assertNotEquals("A different package registry must yield a different provider",
				underTest,
				new AccessorProvider(this.contextProvider, Mockito.mock(IPackageRegistry.class)));
	}

	// ======================================= provideStructureDefinitionAccessor(IBaseResource)

	@Test
	public void provideStructureDefinitionAccessorReturnsAccessorForR4Resource() {
		final IStructureDefinitionAccessor accessor =
				underTest.provideStructureDefinitionAccessor(r4StructureDefinition());

		assertNotNull("Expected a structure definition accessor", accessor);
		verify(this.contextProvider, atLeastOnce()).getFhirVersion();
	}

	@Test
	public void provideStructureDefinitionAccessorReturnsAccessorForR4BResource() {
		givenFhirVersion(FhirVersionEnum.R4B);

		final IStructureDefinitionAccessor accessor = underTest
				.provideStructureDefinitionAccessor(new org.hl7.fhir.r4b.model.StructureDefinition());

		assertNotNull(accessor);
	}

	@Test
	public void provideStructureDefinitionAccessorReturnsAccessorForR5Resource() {
		givenFhirVersion(FhirVersionEnum.R5);

		final IStructureDefinitionAccessor accessor = underTest
				.provideStructureDefinitionAccessor(new org.hl7.fhir.r5.model.StructureDefinition());

		assertNotNull(accessor);
	}

	@Test
	public void provideStructureDefinitionAccessorRejectsResourceOfDifferentType() {
		final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
				() -> underTest.provideStructureDefinitionAccessor(r4ValueSet()));

		assertThat(thrown.getMessage(),
				Matchers.containsString("Expected type org.hl7.fhir.r4.model.StructureDefinition"));
		assertThat(thrown.getMessage(),
				Matchers.containsString("actual type org.hl7.fhir.r4.model.ValueSet"));
	}

	@Test
	public void provideStructureDefinitionAccessorRejectsResourceOfAnotherFhirVersion() {
		final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
				() -> underTest.provideStructureDefinitionAccessor(new org.hl7.fhir.r5.model.StructureDefinition()));

		assertThat(thrown.getMessage(), Matchers.containsString("org.hl7.fhir.r5.model.StructureDefinition"));
	}

	@Test
	public void provideStructureDefinitionAccessorRejectsNullResource() {
		// the type guard dereferences resource.getClass() while building the message
		assertThrows(NullPointerException.class,
				() -> underTest.provideStructureDefinitionAccessor((IBaseResource) null));
	}

	@Test
	public void provideStructureDefinitionAccessorRejectsUnsupportedFhirVersion() {
		givenFhirVersion(FhirVersionEnum.DSTU2);

		final RuntimeException thrown = assertThrows(RuntimeException.class,
				() -> underTest.provideStructureDefinitionAccessor(r4StructureDefinition()));

		assertEquals(UNSUPPORTED_FHIR_VERSION_EXCEPTION, simpleName(thrown));
	}

	@Test
	public void provideStructureDefinitionAccessorPropagatesAbsentFhirVersion() {
		givenUnknownFhirVersion();

		assertThrows(NoSuchElementException.class,
				() -> underTest.provideStructureDefinitionAccessor(r4StructureDefinition()));
	}

	// =============================================== provideStructureDefinitionAccessor(URI)

	@Test
	public void provideStructureDefinitionAccessorResolvesResourceFromUri() throws Exception {
		when(this.packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI))
				.thenReturn(Optional.of(r4StructureDefinition()));

		final IStructureDefinitionAccessor accessor =
				underTest.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI);

		assertNotNull(accessor);
		verify(this.packageRegistry, times(1)).getUniqueResource(STRUCTURE_DEFINITION_URI);
	}

	@Test
	public void provideStructureDefinitionAccessorFailsWhenUriCannotBeResolved() {
		when(this.packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI))
				.thenReturn(Optional.<IBaseResource>empty());

		final UnresolvableURIException thrown = assertThrows(UnresolvableURIException.class,
				() -> underTest.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI));

		assertThat(thrown.getMessage(), Matchers.containsString("cannot be resolved"));
		assertThat(thrown.getMessage(), Matchers.containsString(STRUCTURE_DEFINITION_URI.toString()));
	}

	@Test
	public void provideStructureDefinitionAccessorPreservesCauseForAmbiguousUri() throws Exception {
		when(this.packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI))
				.thenThrow(new AmbiguousResourceURIException(STRUCTURE_DEFINITION_URI));

		final UnresolvableURIException thrown = assertThrows(UnresolvableURIException.class,
				() -> underTest.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI));

		assertThat(thrown.getMessage(), Matchers.containsString("is not unique"));
		assertTrue("The original ambiguity must be kept as cause",
				thrown.getCause() instanceof AmbiguousResourceURIException);
		assertEquals(STRUCTURE_DEFINITION_URI, ((AmbiguousResourceURIException) thrown.getCause()).getURI());
	}

	@Test
	public void provideStructureDefinitionAccessorRejectsResolvedResourceOfWrongType() throws Exception {
		when(this.packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI))
				.thenReturn(Optional.of(r4ValueSet()));

		final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
				() -> underTest.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI));

		assertThat(thrown.getMessage(), Matchers.containsString("org.hl7.fhir.r4.model.StructureDefinition"));
	}

	// ============================================================= provideValueSetAccessor(IBaseResource)

	@Test
	public void provideValueSetAccessorReturnsAccessorForR4Resource() {
		final IValueSetAccessor accessor = underTest.provideValueSetAccessor(r4ValueSet());

		assertNotNull("Expected a value set accessor", accessor);
		verify(this.contextProvider, atLeastOnce()).getFhirVersion();
	}

	@Test
	public void provideValueSetAccessorReturnsAccessorForR4BResource() {
		givenFhirVersion(FhirVersionEnum.R4B);

		assertNotNull(underTest.provideValueSetAccessor(new org.hl7.fhir.r4b.model.ValueSet()));
	}

	@Test
	public void provideValueSetAccessorReturnsAccessorForR5Resource() {
		givenFhirVersion(FhirVersionEnum.R5);

		assertNotNull(underTest.provideValueSetAccessor(new org.hl7.fhir.r5.model.ValueSet()));
	}

	@Test
	public void provideValueSetAccessorRejectsResourceOfDifferentType() {
		final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
				() -> underTest.provideValueSetAccessor(r4CodeSystem()));

		assertThat(thrown.getMessage(), Matchers.containsString("Expected type org.hl7.fhir.r4.model.ValueSet"));
		assertThat(thrown.getMessage(), Matchers.containsString("actual type org.hl7.fhir.r4.model.CodeSystem"));
	}

	@Test
	public void provideValueSetAccessorRejectsResourceOfAnotherFhirVersion() {
		final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
				() -> underTest.provideValueSetAccessor(new org.hl7.fhir.r4b.model.ValueSet()));

		assertThat(thrown.getMessage(), Matchers.containsString("org.hl7.fhir.r4b.model.ValueSet"));
	}

	@Test
	public void provideValueSetAccessorRejectsNullResource() {
		assertThrows(NullPointerException.class, () -> underTest.provideValueSetAccessor((IBaseResource) null));
	}

	@Test
	public void provideValueSetAccessorRejectsUnsupportedFhirVersion() {
		givenFhirVersion(FhirVersionEnum.DSTU2);

		final RuntimeException thrown =
				assertThrows(RuntimeException.class, () -> underTest.provideValueSetAccessor(r4ValueSet()));

		assertEquals(UNSUPPORTED_FHIR_VERSION_EXCEPTION, simpleName(thrown));
	}

	@Test
	public void provideValueSetAccessorPropagatesAbsentFhirVersion() {
		givenUnknownFhirVersion();

		assertThrows(NoSuchElementException.class, () -> underTest.provideValueSetAccessor(r4ValueSet()));
	}

	// ======================================================== provideValueSetAccessor(URI)

	@Test
	public void provideValueSetAccessorResolvesResourceFromUri() throws Exception {
		when(this.packageRegistry.getUniqueResource(VALUE_SET_URI)).thenReturn(Optional.of(r4ValueSet()));

		final IValueSetAccessor accessor = underTest.provideValueSetAccessor(VALUE_SET_URI);

		assertNotNull(accessor);
		verify(this.packageRegistry, times(1)).getUniqueResource(VALUE_SET_URI);
	}

	@Test
	public void provideValueSetAccessorFailsWhenUriCannotBeResolved() {
		when(this.packageRegistry.getUniqueResource(VALUE_SET_URI)).thenReturn(Optional.<IBaseResource>empty());

		final UnresolvableURIException thrown =
				assertThrows(UnresolvableURIException.class, () -> underTest.provideValueSetAccessor(VALUE_SET_URI));

		assertThat(thrown.getMessage(), Matchers.containsString("cannot be resolved"));
	}

	@Test
	public void provideValueSetAccessorPreservesCauseForAmbiguousUri() throws Exception {
		when(this.packageRegistry.getUniqueResource(VALUE_SET_URI))
				.thenThrow(new AmbiguousResourceURIException(VALUE_SET_URI));

		final UnresolvableURIException thrown =
				assertThrows(UnresolvableURIException.class, () -> underTest.provideValueSetAccessor(VALUE_SET_URI));

		assertThat(thrown.getMessage(), Matchers.containsString("is not unique"));
		assertTrue(thrown.getCause() instanceof AmbiguousResourceURIException);
	}

	// ========================================================= provideCodeSystemAccessor(IBaseResource)

	@Test
	public void provideCodeSystemAccessorReturnsAccessorForR4Resource() {
		final ICodeSystemAccessor accessor = underTest.provideCodeSystemAccessor(r4CodeSystem());

		assertNotNull("Expected a code system accessor", accessor);
		verify(this.contextProvider, atLeastOnce()).getFhirVersion();
	}

	@Test
	public void provideCodeSystemAccessorReturnsAccessorForR4BResource() {
		givenFhirVersion(FhirVersionEnum.R4B);

		assertNotNull(underTest.provideCodeSystemAccessor(new org.hl7.fhir.r4b.model.CodeSystem()));
	}

	@Test
	public void provideCodeSystemAccessorReturnsAccessorForR5Resource() {
		givenFhirVersion(FhirVersionEnum.R5);

		assertNotNull(underTest.provideCodeSystemAccessor(new org.hl7.fhir.r5.model.CodeSystem()));
	}

	@Test
	public void provideCodeSystemAccessorRejectsResourceOfDifferentType() {
		final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
				() -> underTest.provideCodeSystemAccessor(r4StructureDefinition()));

		assertThat(thrown.getMessage(), Matchers.containsString("Expected org.hl7.fhir.r4.model.CodeSystem"));
		assertThat(thrown.getMessage(), Matchers.containsString("received org.hl7.fhir.r4.model.StructureDefinition"));
	}

	@Test
	public void provideCodeSystemAccessorRejectsResourceOfAnotherFhirVersion() {
		final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
				() -> underTest.provideCodeSystemAccessor(new org.hl7.fhir.r4b.model.CodeSystem()));

		assertThat(thrown.getMessage(), Matchers.containsString("org.hl7.fhir.r4b.model.CodeSystem"));
	}

	@Test
	public void provideCodeSystemAccessorRejectsNullResource() {
		assertThrows(NullPointerException.class, () -> underTest.provideCodeSystemAccessor((IBaseResource) null));
	}

	@Test
	public void provideCodeSystemAccessorRejectsUnsupportedFhirVersion() {
		givenFhirVersion(FhirVersionEnum.DSTU2);

		final RuntimeException thrown =
				assertThrows(RuntimeException.class, () -> underTest.provideCodeSystemAccessor(r4CodeSystem()));

		assertEquals(UNSUPPORTED_FHIR_VERSION_EXCEPTION, simpleName(thrown));
	}

	@Test
	public void provideCodeSystemAccessorPropagatesAbsentFhirVersion() {
		givenUnknownFhirVersion();

		assertThrows(NoSuchElementException.class, () -> underTest.provideCodeSystemAccessor(r4CodeSystem()));
	}

	// ===================================================== provideCodeSystemAccessor(URI)

	@Test
	public void provideCodeSystemAccessorResolvesResourceFromUri() throws Exception {
		when(this.packageRegistry.getUniqueResource(CODE_SYSTEM_URI)).thenReturn(Optional.of(r4CodeSystem()));

		final ICodeSystemAccessor accessor = underTest.provideCodeSystemAccessor(CODE_SYSTEM_URI);

		assertNotNull(accessor);
		verify(this.packageRegistry, times(1)).getUniqueResource(CODE_SYSTEM_URI);
	}

	@Test
	public void provideCodeSystemAccessorFailsWhenUriCannotBeResolved() {
		when(this.packageRegistry.getUniqueResource(CODE_SYSTEM_URI)).thenReturn(Optional.<IBaseResource>empty());

		final UnresolvableURIException thrown =
				assertThrows(UnresolvableURIException.class, () -> underTest.provideCodeSystemAccessor(CODE_SYSTEM_URI));

		assertThat(thrown.getMessage(), Matchers.containsString("cannot be resolved"));
		assertThat(thrown.getMessage(), Matchers.containsString(CODE_SYSTEM_URI.toString()));
	}

	@Test
	public void provideCodeSystemAccessorPreservesCauseForAmbiguousUri() throws Exception {
		when(this.packageRegistry.getUniqueResource(CODE_SYSTEM_URI))
				.thenThrow(new AmbiguousResourceURIException(CODE_SYSTEM_URI));

		final UnresolvableURIException thrown =
				assertThrows(UnresolvableURIException.class, () -> underTest.provideCodeSystemAccessor(CODE_SYSTEM_URI));

		assertThat(thrown.getMessage(), Matchers.containsString("is not unique"));
		assertTrue(thrown.getCause() instanceof AmbiguousResourceURIException);
		assertEquals(CODE_SYSTEM_URI, ((AmbiguousResourceURIException) thrown.getCause()).getURI());
	}

	@Test
	public void provideCodeSystemAccessorRejectsResolvedResourceOfWrongType() throws Exception {
		when(this.packageRegistry.getUniqueResource(CODE_SYSTEM_URI)).thenReturn(Optional.of(r4StructureDefinition()));

		assertThrows(IllegalArgumentException.class, () -> underTest.provideCodeSystemAccessor(CODE_SYSTEM_URI));
	}

	// ============================================ cross-cutting consistency checks

	@Test
	public void allThreeUriOverloadsShareTheSameResolutionSemantics() throws Exception {
		final URI unknownUri = URI.create("http://fhlintstone.example.org/fhir/StructureDefinition/Unknown");
		when(this.packageRegistry.getUniqueResource(unknownUri)).thenReturn(Optional.<IBaseResource>empty());

		final UnresolvableURIException structureDefinition = assertThrows(UnresolvableURIException.class,
				() -> underTest.provideStructureDefinitionAccessor(unknownUri));
		final UnresolvableURIException valueSet = assertThrows(UnresolvableURIException.class,
				() -> underTest.provideValueSetAccessor(unknownUri));
		final UnresolvableURIException codeSystem = assertThrows(UnresolvableURIException.class,
				() -> underTest.provideCodeSystemAccessor(unknownUri));

		assertEquals(structureDefinition.getMessage(), valueSet.getMessage());
		assertEquals(valueSet.getMessage(), codeSystem.getMessage());
		verify(this.packageRegistry, times(3)).getUniqueResource(unknownUri);
	}

	@Test
	public void unsupportedVersionIsReportedConsistentlyByAllResourceOverloads() {
		givenFhirVersion(FhirVersionEnum.DSTU2);

		final RuntimeException structureDefinition = assertThrows(RuntimeException.class,
				() -> underTest.provideStructureDefinitionAccessor(r4StructureDefinition()));
		final RuntimeException valueSet = assertThrows(RuntimeException.class,
				() -> underTest.provideValueSetAccessor(r4ValueSet()));
		final RuntimeException codeSystem = assertThrows(RuntimeException.class,
				() -> underTest.provideCodeSystemAccessor(r4CodeSystem()));

		assertEquals(UNSUPPORTED_FHIR_VERSION_EXCEPTION, simpleName(structureDefinition));
		assertEquals(UNSUPPORTED_FHIR_VERSION_EXCEPTION, simpleName(valueSet));
		assertEquals(UNSUPPORTED_FHIR_VERSION_EXCEPTION, simpleName(codeSystem));
	}
}
