package de.fhlintstone.demo;

import jakarta.annotation.Generated;
import java.lang.String;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4.model.Coding;

/**
 * Representation of the HL7 FHIR ValueSet ColorAbsentReasonVS.
 * (http://fhlintstone.de/demo/ValueSet/ColorAbsentReason)
 */
@Generated(
		value = "fhlintstone",
		date = "2025-06-09T14:43:41.560350100Z"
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

	public String toCode() {
		switch(this) {
			case ASKED_DECLINED: return "asked-declined";
			case ASKED_UNKNOWN: return "asked-unknown";
			case NOT_ASKED: return "not-asked";
			default: return "?";
		}
	}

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

	public Coding toCoding() {
		switch(this) {
			case ASKED_DECLINED: return new Coding("http://terminology.hl7.org/CodeSystem/data-absent-reason", "asked-declined", "Asked But Declined");
			case ASKED_UNKNOWN: return new Coding("http://terminology.hl7.org/CodeSystem/data-absent-reason", "asked-unknown", "Asked But Unknown");
			case NOT_ASKED: return new Coding("http://terminology.hl7.org/CodeSystem/data-absent-reason", "not-asked", "Not Asked");
			default:throw new FHIRException("Unexpected enum value");
		}
	}

	public String getSystem() {
		switch(this) {
			case ASKED_DECLINED: return "http://terminology.hl7.org/CodeSystem/data-absent-reason";
			case ASKED_UNKNOWN: return "http://terminology.hl7.org/CodeSystem/data-absent-reason";
			case NOT_ASKED: return "http://terminology.hl7.org/CodeSystem/data-absent-reason";
			default: return "?";
		}
	}

	public String getDisplay() {
		switch(this) {
			case ASKED_DECLINED: return "Asked But Declined";
			case ASKED_UNKNOWN: return "Asked But Unknown";
			case NOT_ASKED: return "Not Asked";
			default: return "?";
		}
	}
}
