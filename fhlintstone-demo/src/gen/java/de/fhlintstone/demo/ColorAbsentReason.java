package de.fhlintstone.demo;

import jakarta.annotation.Generated;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4.model.Coding;

/**
 * Representation of the HL7 FHIR ValueSet ColorAbsentReasonVS.
 * (http://fhlintstone.de/demo/ValueSet/ColorAbsentReason)
 */
@Generated(
		value = "fhlintstone",
		date = "2026-08-25T08:36:47.825732200Z"
)
public enum ColorAbsentReason {
	/**
	 * asked-declined (Asked But Declined)
	 */
	ASKED_DECLINED,

	/**
	 * asked-unknown (Asked But Unknown)
	 */
	ASKED_UNKNOWN,

	/**
	 * not-asked (Not Asked)
	 */
	NOT_ASKED;

	/**
	 * Attempts to determine the {@link ColorAbsentReason} value from the code provided.
	 * @param codeString the code to interpret
	 * @return the {@link ColorAbsentReason} value if the code could be interpreted
	 * @throws FHIRException if the code does not match any of the known values
	 */
	public static ColorAbsentReason fromCode(String codeString) throws FHIRException {
		if (codeString == null || "".equals(codeString)) {
			return null;
		}
		if ("asked-declined".equals(codeString)) {
			return ASKED_DECLINED;
		}
		if ("asked-unknown".equals(codeString)) {
			return ASKED_UNKNOWN;
		}
		if ("not-asked".equals(codeString)) {
			return NOT_ASKED;
		}
		throw new FHIRException(String.format("Unknown ColorAbsentReasonVS code %s", codeString));
	}

	/**
	 * Returns the code associated with the enum value.
	 * @return the code associated with the enum value
	 */
	public String toCode() {
		switch(this) {
			case ASKED_DECLINED: return "asked-declined";
			case ASKED_UNKNOWN: return "asked-unknown";
			case NOT_ASKED: return "not-asked";
			default: return "?";
		}
	}

	/**
	 * Attempts to determine the {@link ColorAbsentReason} value from the Coding instance provided.
	 * @param coding the Coding to interpret
	 * @return the {@link ColorAbsentReason} value if the Coding could be interpreted
	 * @throws FHIRException if the Coding system or code does not match any of the known values
	 */
	public static ColorAbsentReason fromCoding(Coding coding) throws FHIRException {
		if (coding.is("http://terminology.hl7.org/CodeSystem/data-absent-reason", "asked-declined")) {
			return ASKED_DECLINED;
		}
		if (coding.is("http://terminology.hl7.org/CodeSystem/data-absent-reason", "asked-unknown")) {
			return ASKED_UNKNOWN;
		}
		if (coding.is("http://terminology.hl7.org/CodeSystem/data-absent-reason", "not-asked")) {
			return NOT_ASKED;
		}
		throw new FHIRException(String.format("Unknown ColorAbsentReasonVS coding %s", coding));
	}

	/**
	 * Returns a Coding instance representing the enum value.
	 * @return a Coding instance representing the enum value
	 */
	public Coding toCoding() {
		switch(this) {
			case ASKED_DECLINED: {
				final Coding coding = new Coding("http://terminology.hl7.org/CodeSystem/data-absent-reason", "asked-declined", "Asked But Declined");
				coding.setVersion("4.0.1");
				return coding;
			}
			case ASKED_UNKNOWN: {
				final Coding coding = new Coding("http://terminology.hl7.org/CodeSystem/data-absent-reason", "asked-unknown", "Asked But Unknown");
				coding.setVersion("4.0.1");
				return coding;
			}
			case NOT_ASKED: {
				final Coding coding = new Coding("http://terminology.hl7.org/CodeSystem/data-absent-reason", "not-asked", "Not Asked");
				coding.setVersion("4.0.1");
				return coding;
			}
			default:throw new FHIRException("Unexpected enum value");
		}
	}

	/**
	 * Returns the code system associated with the enum value.
	 * @return the code system associated with the enum value
	 */
	public String getSystem() {
		switch(this) {
			case ASKED_DECLINED: return "http://terminology.hl7.org/CodeSystem/data-absent-reason";
			case ASKED_UNKNOWN: return "http://terminology.hl7.org/CodeSystem/data-absent-reason";
			case NOT_ASKED: return "http://terminology.hl7.org/CodeSystem/data-absent-reason";
			default: return "?";
		}
	}

	/**
	 * Returns the display text associated with the enum value.
	 * @return the display text associated with the enum value
	 */
	public String getDisplay() {
		switch(this) {
			case ASKED_DECLINED: return "Asked But Declined";
			case ASKED_UNKNOWN: return "Asked But Unknown";
			case NOT_ASKED: return "Not Asked";
			default: return "?";
		}
	}
}
