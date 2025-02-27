package the.name.space.fhlintstone.packages;

import java.net.URI;

/**
 * This exception is thrown if the {@link IPackageRegistry} is queried for a resource URI that is supposed to be
 * unique, but multiple resources are found claiming that URI.
 */
public class AmbiguousResourceURIException extends Exception {

	private static final long serialVersionUID = 9152401533437377742L;

	private final URI uri;

	/**
	 * Creates a new exception for the given URI.
	 * @param uri the URI that has multiple ressources assigned to it
	 */
	public AmbiguousResourceURIException(URI uri) {
		super(String.format("The URI %s is not unique within the loaded packages", uri));
		this.uri = uri;
	}

	/**
	 * Returns the ambiguous URI.
	 * @return the ambiguous URI
	 */
	public URI getURI() {
		return this.uri;
	}

	// TODO improve error handling: carry the list of conflicting source resources in this Exception

}
