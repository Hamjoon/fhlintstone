package the.name.space.fhlintstone.accessors.utilities;

import org.hl7.fhir.exceptions.DefinitionException;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.utilities.npm.NpmPackage;

import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;

/**
 * Release-independent wrapper for the HAPI ProfileUtilities. This interface and
 * the corresponding implementations are used to make as much of the rest of the
 * core library release-independent, i.e. shield it from the various HAPI FHIR
 * release package differences.
 */
public interface IProfileUtilities {

	/**
	 * Loads a package into the context.
	 *
	 * @param pkg
	 */
	void loadPackage(NpmPackage pkg);

	/**
	 * Given a base (snapshot) profile structure, and a differential profile,
	 * generate a new snapshot profile
	 *
	 * @param base        the base structure on which the differential will be
	 *                    applied
	 * @param derived     the derived structure containing the differential
	 * @param url         where the base has relative urls for profile references,
	 *                    these need to be converted to absolutes by prepending this
	 *                    URL (e.g. the canonical URL)
	 * @param webUrl      where the base has relative urls in markdown, these need
	 *                    to be converted to absolutes by prepending this URL (this
	 *                    is not the same as the canonical URL)
	 * @param profileName
	 * @throws FHIRException
	 * @throws DefinitionException
	 */
	void generateSnapshot(IStructureDefinitionAccessor base, IStructureDefinitionAccessor derived, String url,
			String webUrl, String profileName) throws DefinitionException, FHIRException;

}
