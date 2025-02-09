package the.name.space.fhlintstone.accessors.implementations;

import java.net.URI;
import java.util.Optional;

import com.palantir.javapoet.TypeName;

/**
 * Utility to determine the HAPI framework class that represents a resource.
 */
public interface IFrameworkTypeLocator {

	/**
	 * Determines the framework type (if any) to represent the resource
	 *
	 * @param resourceURI the URI (including the http prefix!)
	 * @return the framework type
	 */
	Optional<TypeName> determineFrameworkType(URI resourceURI);

}
