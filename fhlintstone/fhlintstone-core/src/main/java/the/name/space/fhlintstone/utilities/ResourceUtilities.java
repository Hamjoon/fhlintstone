package the.name.space.fhlintstone.utilities;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;

import javax.inject.Named;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.base.Strings;

import ca.uhn.fhir.context.FhirVersionEnum;

/**
 * Auxiliary methods to work with {@link IBaseResource}s.
 */
@Named
public class ResourceUtilities implements IResourceUtilities {

	final XLogger logger = XLoggerFactory.getXLogger(ResourceUtilities.class);

	/**
	 * Structure used to transfer the values extracted from the resource URI (may
	 * also contain a version).
	 * @param uri the URI specified by the resource, if any
	 * @param version the version suffix contained in the URI, if any
	 */
	public record ResourceURIContents(Optional<URI> uri, Optional<String> version) {
	}

	/**
	 * Reads the URI and version information of a resource.
	 *
	 * @param resource the {@link IBaseResource} to examine
	 * @return a {@link ResourceURIContents} object containing the URI and version
	 *         information, if present
	 */
	@Override
	public ResourceURIContents readResourceURI(IBaseResource resource) {
		this.logger.entry(resource);
		Optional<URI> resultURI = Optional.empty();
		Optional<String> resultVersion = Optional.empty();
		final var resourceURL = readResourceURL(resource);
		if (resourceURL.isPresent()) {
			var uriString = resourceURL.get();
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
							new IllegalStateException(String.format("Malformed resource URI: %s", uriString), e));
				}
			}
		}
		return this.logger.exit(new ResourceURIContents(resultURI, resultVersion));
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
				// TODO introduce new exception to make it easier to locate version switch statements
				throw this.logger.throwing(
						new IllegalArgumentException(String.format("Unsupported FHIR version %s", fhirVersion)));
			}
		}
		if (Strings.isNullOrEmpty(uriString)) {
			return this.logger.exit(Optional.empty());
		} else {
			return this.logger.exit(Optional.of(uriString));
		}
	}

}
