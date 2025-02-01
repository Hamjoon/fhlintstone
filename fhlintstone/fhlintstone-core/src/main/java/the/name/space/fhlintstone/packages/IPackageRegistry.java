package the.name.space.fhlintstone.packages;

import java.io.File;

/**
 * Keeps track of the FHIR packages and their contents.
 * @see <a href="https://hl7.org/fhir/packages.html">FHIR Packages</a>
 */
public interface IPackageRegistry {

	/**
	 * Adds a package (contained in a NPM package file) to the registry.
	 * @param packageFile
	 * @return the package object
	 * @throws PackageFileException
	 */
	IFhirPackage register(File packageFile) throws PackageFileException;

}
