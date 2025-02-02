package the.name.space.fhlintstone.packages;

import org.hl7.fhir.utilities.npm.NpmPackage;

/**
 * Representation of a FHIR package read from an input file.
 * This interface contains the methods that are only accessible within the core implementation package.
 * @see <a href="https://hl7.org/fhir/packages.html">FHIR Packages</a>
 */
interface IFhirPackageBase {

	/**
	 * Returns the NPM package object
	 * @return the NPM package object
	 */
	NpmPackage getNpmPackage();

}
