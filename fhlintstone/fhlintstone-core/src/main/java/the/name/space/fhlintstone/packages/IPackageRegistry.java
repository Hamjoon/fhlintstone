package the.name.space.fhlintstone.packages;

import java.io.File;

/**
 * Keeps track of the FHIR packages and their contents.
 * @see https://hl7.org/fhir/packages.html
 */
public interface IPackageRegistry {

	/**
	 * Adds a package (contained in a NPM package file) to the registry.
	 * @param packageFile
	 */
	IFhirPackage register(File packageFile) throws PackageFileException;

}
