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
package org.fhlintstone.utilities;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.base.Strings;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import javax.inject.Named;
import org.fhlintstone.accessors.UnsupportedFHIRVersionException;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

/**
 * Auxiliary methods to work with {@link IBaseResource}s.
 */
@Named
public class ResourceUtilities implements IResourceUtilities {

    final XLogger logger = XLoggerFactory.getXLogger(ResourceUtilities.class);

    /**
     * Reads the URI and version information of a resource.
     *
     * @param resource the {@link IBaseResource} to examine
     * @return a {@link IResourceUtilities.ResourceURIContents} object containing
     *         the URI and version information, if present
     */
    @Override
    public ResourceURIContents readResourceURI(IBaseResource resource) {
        this.logger.entry(resource);
        final var resourceURL = readResourceURL(resource);
        if (resourceURL.isPresent()) {
            return this.logger.exit(parseResourceURI(resourceURL.get()));
        } else {
            return this.logger.exit(new ResourceURIContents(Optional.empty(), Optional.empty()));
        }
    }

    /**
     * Read the URL string of a resource (which might contain a |x.y.z version
     * suffix!).
     *
     * @param resource the {@link IBaseResource} to examine
     * @return the URL string associated with the resource
     */
    @Override
    public Optional<String> readResourceURL(IBaseResource resource) {
        this.logger.entry(resource);
        String uriString = "";
        final FhirVersionEnum fhirVersion = resource.getStructureFhirVersionEnum();
        if (fhirVersion == null) {
            throw this.logger.throwing(new IllegalArgumentException("No FHIR version reported for resource"));
        } else {
            switch (fhirVersion) {
                case R4:
                    if (resource instanceof final org.hl7.fhir.r4.model.MetadataResource metadataResource) {
                        uriString = metadataResource.getUrl();
                    }
                    break;
                case R4B:
                    if (resource instanceof final org.hl7.fhir.r4b.model.MetadataResource metadataResource) {
                        uriString = metadataResource.getUrl();
                    }
                    break;
                case R5:
                    if (resource instanceof final org.hl7.fhir.r5.model.MetadataResource metadataResource) {
                        uriString = metadataResource.getUrl();
                    }
                    break;
                default:
                    throw this.logger.throwing(new UnsupportedFHIRVersionException(fhirVersion));
            }
        }
        if (Strings.isNullOrEmpty(uriString)) {
            return this.logger.exit(Optional.empty());
        } else {
            return this.logger.exit(Optional.of(uriString));
        }
    }

    @Override
    public ResourceURIContents parseResourceURI(String resourceURL) {
        this.logger.entry(resourceURL);
        Optional<URI> resultURI = Optional.empty();
        Optional<String> resultVersion = Optional.empty();
        var uriString = resourceURL;
        // split version suffix if present
        final var pipeIndex = uriString.indexOf("|");
        if (pipeIndex >= 0) {
            resultVersion = Optional.of(uriString.substring(pipeIndex + 1));
            uriString = uriString.substring(0, pipeIndex);
        }

        // parse the remaining URI
        if (!uriString.isEmpty()) {
            try {
                final var uri = new URI(uriString);
                resultURI = Optional.of(uri);
            } catch (final URISyntaxException e) {
                throw this.logger.throwing(
                        new IllegalArgumentException(String.format("Malformed resource URI: %s", uriString), e));
            }
        }
        return this.logger.exit(new ResourceURIContents(resultURI, resultVersion));
    }

    @Override
    public URI determineURIFromTypeCode(String typeCode) {
        // TODO #13 add unit tests for this method
        this.logger.entry(typeCode);
        String url = "";
        if (typeCode.startsWith("http://hl7.org/fhirpath/")) {
            // see https://build.fhir.org/fhirpath.html#types
            switch (typeCode) {
                case "http://hl7.org/fhirpath/System.Boolean":
                    url = "http://hl7.org/fhir/StructureDefinition/boolean";
                    break;
                case "http://hl7.org/fhirpath/System.String":
                    url = "http://hl7.org/fhir/StructureDefinition/string";
                    break;
                case "http://hl7.org/fhirpath/System.Integer":
                    url = "http://hl7.org/fhir/StructureDefinition/integer";
                    break;
                case "http://hl7.org/fhirpath/System.Long":
                    url = "http://hl7.org/fhir/StructureDefinition/integer64";
                    break;
                case "http://hl7.org/fhirpath/System.Decimal":
                    url = "http://hl7.org/fhir/StructureDefinition/decimal";
                    break;
                case "http://hl7.org/fhirpath/System.DateTime":
                    url = "http://hl7.org/fhir/StructureDefinition/dateTime";
                    break;
                case "http://hl7.org/fhirpath/System.Time":
                    url = "http://hl7.org/fhir/StructureDefinition/time";
                    break;
                case "http://hl7.org/fhirpath/System.Quantity":
                    url = "http://hl7.org/fhir/StructureDefinition/Quantity";
                    break;
                default:
                    throw this.logger.throwing(
                            new IllegalArgumentException(String.format("Unknown FHIRpath type %s", typeCode)));
            }
        } else if (!typeCode.startsWith("http")) {
            url = "http://hl7.org/fhir/StructureDefinition/" + typeCode;
        } else {
            url = typeCode;
        }
        final var result = URI.create(url);
        return this.logger.exit(result);
    }
}
