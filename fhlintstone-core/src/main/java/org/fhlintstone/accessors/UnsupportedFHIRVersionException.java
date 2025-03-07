package org.fhlintstone.accessors;

import ca.uhn.fhir.context.FhirVersionEnum;

/**
 * This exception signals that a FHIR version was encountered that is not (yet)
 * (fully) supported by the implementation.
 */
public class UnsupportedFHIRVersionException extends RuntimeException {

	/**
	 *
	 */
	private static final long serialVersionUID = -970201542123055242L;

	/**
	 * Default constructor.
	 *
	 * @param version the unsupported version
	 */
	public UnsupportedFHIRVersionException(FhirVersionEnum version) {
		super(String.format("FHIR version %s is not yet supported", version));
	}

}
