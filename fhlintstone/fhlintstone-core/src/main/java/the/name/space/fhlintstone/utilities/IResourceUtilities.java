package the.name.space.fhlintstone.utilities;

import java.net.URI;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;

/**
 * Auxiliary methods to work with {@link IBaseResource}s.
 */
public interface IResourceUtilities {

	/**
	 * Structure used to transfer the values extracted from the resource URI (may
	 * also contain a version).
	 *
	 * @param uri     the URI specified by the resource, if any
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
	ResourceURIContents readResourceURI(IBaseResource resource);

	/**
	 * Parses the URL string of a resource (which might contain a |x.y.z version
	 * suffix) and extracts the URI and version information..
	 *
	 * @param resourceURL the string to parse
	 * @return a {@link ResourceURIContents} object containing the URI and version
	 *         information, if present
	 */
	ResourceURIContents parseResourceURI(String resourceURL);

	/**
	 * Read the URL string of a resource (which might contain a |x.y.z version
	 * suffix!).
	 *
	 * @param resource the {@link IBaseResource} to examine
	 * @return the URL string associated with the resource
	 */
	Optional<String> readResourceURL(IBaseResource resource);

	/**
	 * Attempts to determine the URI to access a StructureDefinition from the type
	 * code. This method woll resolve FHIR types without the URL prefix (like
	 * boolean) and exchange the FHRIpath types.
	 *
	 * <b>Caution:</b> It can not be assumed that the URI is correct in all cases,
	 * nor that the corresponding resource can be located and loaded in all cases.
	 *
	 * @param typeCode
	 * @return the URI determined from the type code
	 */
	URI determineURIFromTypeCode(String typeCode);

}