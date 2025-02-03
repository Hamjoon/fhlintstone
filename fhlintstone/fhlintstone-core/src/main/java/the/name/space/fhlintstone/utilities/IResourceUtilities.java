package the.name.space.fhlintstone.utilities;

import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;

import the.name.space.fhlintstone.utilities.ResourceUtilities.ResourceURIContents;

/**
 * Auxiliary methods to work with {@link IBaseResource}s.
 */
public interface IResourceUtilities {

	/**
	 * Reads the URI and version information of a resource.
	 *
	 * @param resource the {@link IBaseResource} to examine
	 * @return a {@link ResourceURIContents} object containing the URI and version
	 *         information, if present
	 */
	ResourceURIContents readResourceURI(IBaseResource resource);

	/**
	 * Read the URL string of a resource (which might contain a |x.y.z version
	 * suffix!).
	 *
	 * @param resource the {@link IBaseResource} to examine
	 * @return the URL string associated with the resource
	 */
	Optional<String> readResourceURL(IBaseResource resource);

}