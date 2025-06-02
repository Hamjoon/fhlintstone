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
		date = "2025-06-02T10:33:57.690374400Z"
)
public enum ColorAbsentReason {
	/**
	 * asked-declined ((no description available))
	 */
	ASKED_DECLINED,

	/**
	 * asked-unknown ((no description available))
	 */
	ASKED_UNKNOWN,

	/**
	 * not-asked ((no description available))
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
			case ASKED_DECLINED: return new Coding("http://terminology.hl7.org/CodeSystem/data-absent-reason", "asked-declined", "(no description available)");
			case ASKED_UNKNOWN: return new Coding("http://terminology.hl7.org/CodeSystem/data-absent-reason", "asked-unknown", "(no description available)");
			case NOT_ASKED: return new Coding("http://terminology.hl7.org/CodeSystem/data-absent-reason", "not-asked", "(no description available)");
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
			case ASKED_DECLINED: return "(no description available)";
			case ASKED_UNKNOWN: return "(no description available)";
			case NOT_ASKED: return "(no description available)";
			default: return "?";
		}
	}
}
