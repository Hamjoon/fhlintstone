package the.name.space.fhlintstone.accessors.implementations;

/*-
 * #%L
 * Fhlintstone FHIR implementation generator
 * %%
 * Copyright (C) 2025 Fhlintstone authors and contributors
 * %%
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
 * #L%
 */

import java.util.Optional;

import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.Bundle.BundleType;
import org.hl7.fhir.r4.model.Bundle.HTTPVerb;
import org.hl7.fhir.r4.model.Bundle.SearchEntryMode;
import org.hl7.fhir.r4.model.Composition.CompositionStatus;
import org.hl7.fhir.r4.model.Composition.DocumentConfidentiality;
import org.hl7.fhir.r4.model.Composition.DocumentRelationshipType;
import org.hl7.fhir.r4.model.Composition.SectionMode;
import org.hl7.fhir.r4.model.ContactPoint.ContactPointSystem;
import org.hl7.fhir.r4.model.ContactPoint.ContactPointUse;
import org.hl7.fhir.r4.model.Coverage.CoverageStatus;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.Enumeration;
import org.hl7.fhir.r4.model.Enumerations.AdministrativeGender;
import org.hl7.fhir.r4.model.HumanName.NameUse;
import org.hl7.fhir.r4.model.Identifier.IdentifierUse;
import org.hl7.fhir.r4.model.Patient.LinkType;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.codesystems.CompositionAttestationMode;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;

import the.name.space.fhlintstone.process.IContextProvider;

/**
 * Implementation of {@link IFrameworkTypeLocator} for FHIR Release R4.
 */
public class FrameworkTypeLocatorR4 extends FrameworkTypeLocatorBase {

	private final XLogger logger = XLoggerFactory.getXLogger(FrameworkTypeLocatorR4.class);

	/**
	 * Default constructor
	 *
	 * @param contextProvider the {@link IContextProvider} to use
	 */
	public FrameworkTypeLocatorR4(IContextProvider contextProvider) {
		super(contextProvider);
	}

	@Override
	protected Optional<TypeName> getWiredImplementation(String resourceURI) {
		this.logger.entry(resourceURI);

		// TODO This is a manually curated list, built for a specific use case.
		// TODO Find a better way to create this mapping.
		// TODO Also provide this for R4B and R5.

		final TypeName className = switch (resourceURI) {
			// ===== StructureDefinitions =====
			case "http://hl7.org/fhir/StructureDefinition/BackboneElement" -> ClassName.get(BackboneElement.class);
			case "http://hl7.org/fhir/StructureDefinition/Element" -> ClassName.get(Element.class);
			case "http://hl7.org/fhir/StructureDefinition/Resource" -> ClassName.get(Resource.class);

			// ===== ValueSets =====
			case "http://hl7.org/fhir/ValueSet/administrative-gender" ->
				ParameterizedTypeName.get(Enumeration.class, AdministrativeGender.class);
			case "http://hl7.org/fhir/ValueSet/bundle-type" ->
				ParameterizedTypeName.get(Enumeration.class, BundleType.class);
			case "http://hl7.org/fhir/ValueSet/composition-attestation-mode" ->
				ParameterizedTypeName.get(Enumeration.class, CompositionAttestationMode.class);
			case "http://hl7.org/fhir/ValueSet/composition-status" ->
				ParameterizedTypeName.get(Enumeration.class, CompositionStatus.class);
			case "http://hl7.org/fhir/ValueSet/contact-point-system" ->
				ParameterizedTypeName.get(Enumeration.class, ContactPointSystem.class);
			case "http://hl7.org/fhir/ValueSet/contact-point-use" ->
				ParameterizedTypeName.get(Enumeration.class, ContactPointUse.class);
			// "http://hl7.org/fhir/ValueSet/coverage-class" -> just a CodeableConcept
			// "http://hl7.org/fhir/ValueSet/coverage-copay-type" -> just a CodeableConcept
			// "http://hl7.org/fhir/ValueSet/doc-typecodes" -> just a CodeableConcept
			case "http://hl7.org/fhir/ValueSet/document-relationship-type" ->
				ParameterizedTypeName.get(Enumeration.class, DocumentRelationshipType.class);
			case "http://hl7.org/fhir/ValueSet/fm-status" ->
				ParameterizedTypeName.get(Enumeration.class, CoverageStatus.class);
			case "http://hl7.org/fhir/ValueSet/http-verb" ->
				ParameterizedTypeName.get(Enumeration.class, HTTPVerb.class);
			// "http://hl7.org/fhir/ValueSet/identifier-type" -> just a CodeableConcept
			case "http://hl7.org/fhir/ValueSet/identifier-use" ->
				ParameterizedTypeName.get(Enumeration.class, IdentifierUse.class);
			// "http://hl7.org/fhir/ValueSet/iso3166-1-2" -> apparently not mapped
			// "http://hl7.org/fhir/ValueSet/languages" -> just a CodeableConcept
			case "http://hl7.org/fhir/ValueSet/link-type" ->
				ParameterizedTypeName.get(Enumeration.class, LinkType.class);
			// "http://hl7.org/fhir/ValueSet/list-empty-reason" -> just a CodeableConcept
			case "http://hl7.org/fhir/ValueSet/list-mode" ->
				ParameterizedTypeName.get(Enumeration.class, SectionMode.class);
			// "http://hl7.org/fhir/ValueSet/list-order" -> just a CodeableConcept
			// "http://hl7.org/fhir/ValueSet/marital-status" -> just a CodeableConcept
			// "http://hl7.org/fhir/ValueSet/mimetypes" -> just a CodeType
			// "http://hl7.org/fhir/ValueSet/name-part-qualifier" -> apparently not mapped
			case "http://hl7.org/fhir/ValueSet/name-use" -> ParameterizedTypeName.get(Enumeration.class, NameUse.class);
			// "http://hl7.org/fhir/ValueSet/patient-contactrelationship" -> just a
			// CodeableConcept
			case "http://hl7.org/fhir/ValueSet/resource-types" -> ClassName.get(UriType.class);
			case "http://hl7.org/fhir/ValueSet/search-entry-mode" ->
				ParameterizedTypeName.get(Enumeration.class, SearchEntryMode.class);
			// "http://hl7.org/fhir/ValueSet/security-labels" -> just a Coding
			// "http://hl7.org/fhir/ValueSet/signature-type" -> just a Coding
			// "http://hl7.org/fhir/ValueSet/subscriber-relationship" -> just a
			// CodeableConcept
			case "http://terminology.hl7.org/ValueSet/v3-ConfidentialityClassification" ->
				ParameterizedTypeName.get(Enumeration.class, DocumentConfidentiality.class);

			// =====
			default -> null;
		};
		final Optional<TypeName> result = className == null ? Optional.empty() : Optional.of(className);
		return this.logger.exit(result);
	}

}
