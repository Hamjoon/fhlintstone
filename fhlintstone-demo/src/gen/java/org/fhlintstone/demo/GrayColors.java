package org.fhlintstone.demo;

import jakarta.annotation.Generated;
import java.lang.String;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4.model.Coding;

/**
 * Representation of the HL7 FHIR ValueSet GrayColorsVS.
 * (http://fhlintstone.org/demo/ValueSet/GrayColors)
 */
@Generated(
		value = "fhlintstone",
		date = "2025-05-26T13:50:18.809514Z"
)
public enum GrayColors {
	/**
	 * Black ((no description available))
	 */
	BLACK,

	/**
	 * Dark_Gray ((no description available))
	 */
	DARK_GRAY,

	/**
	 * Dark_Slate_Gray ((no description available))
	 */
	DARK_SLATE_GRAY,

	/**
	 * Dim_Gray ((no description available))
	 */
	DIM_GRAY,

	/**
	 * Gainsboro ((no description available))
	 */
	GAINSBORO,

	/**
	 * Gray ((no description available))
	 */
	GRAY,

	/**
	 * Silver ((no description available))
	 */
	SILVER,

	/**
	 * White ((no description available))
	 */
	WHITE,

	/**
	 * White_Smoke ((no description available))
	 */
	WHITE_SMOKE;

	public static GrayColors fromCode(String codeString) throws FHIRException {
		if (codeString == null || "".equals(codeString)) {
			return null;
		}
		if ("Black".equals(codeString)) {
			return BLACK;
		}
		if ("Dark_Gray".equals(codeString)) {
			return DARK_GRAY;
		}
		if ("Dark_Slate_Gray".equals(codeString)) {
			return DARK_SLATE_GRAY;
		}
		if ("Dim_Gray".equals(codeString)) {
			return DIM_GRAY;
		}
		if ("Gainsboro".equals(codeString)) {
			return GAINSBORO;
		}
		if ("Gray".equals(codeString)) {
			return GRAY;
		}
		if ("Silver".equals(codeString)) {
			return SILVER;
		}
		if ("White".equals(codeString)) {
			return WHITE;
		}
		if ("White_Smoke".equals(codeString)) {
			return WHITE_SMOKE;
		}
		throw new FHIRException(String.format("Unknown GrayColorsVS code %s", codeString));
	}

	public String toCode() {
		switch(this) {
			case BLACK: return "Black";
			case DARK_GRAY: return "Dark_Gray";
			case DARK_SLATE_GRAY: return "Dark_Slate_Gray";
			case DIM_GRAY: return "Dim_Gray";
			case GAINSBORO: return "Gainsboro";
			case GRAY: return "Gray";
			case SILVER: return "Silver";
			case WHITE: return "White";
			case WHITE_SMOKE: return "White_Smoke";
			default: return "?";
		}
	}

	public static GrayColors fromCoding(Coding coding) throws FHIRException {
		if (coding.is("http://fhlintstone.org/demo/CodeSystem/NamedColorsBasic", "Black")) {
			return BLACK;
		}
		if (coding.is("http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended", "Dark_Gray")) {
			return DARK_GRAY;
		}
		if (coding.is("http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended", "Dark_Slate_Gray")) {
			return DARK_SLATE_GRAY;
		}
		if (coding.is("http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended", "Dim_Gray")) {
			return DIM_GRAY;
		}
		if (coding.is("http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended", "Gainsboro")) {
			return GAINSBORO;
		}
		if (coding.is("http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended", "Gray")) {
			return GRAY;
		}
		if (coding.is("http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended", "Silver")) {
			return SILVER;
		}
		if (coding.is("http://fhlintstone.org/demo/CodeSystem/NamedColorsBasic", "White")) {
			return WHITE;
		}
		if (coding.is("http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended", "White_Smoke")) {
			return WHITE_SMOKE;
		}
		throw new FHIRException(String.format("Unknown GrayColorsVS coding %s", coding));
	}

	public Coding toCoding() {
		switch(this) {
			case BLACK: return new Coding("http://fhlintstone.org/demo/CodeSystem/NamedColorsBasic", "Black", "(no description available)");
			case DARK_GRAY: return new Coding("http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended", "Dark_Gray", "(no description available)");
			case DARK_SLATE_GRAY: return new Coding("http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended", "Dark_Slate_Gray", "(no description available)");
			case DIM_GRAY: return new Coding("http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended", "Dim_Gray", "(no description available)");
			case GAINSBORO: return new Coding("http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended", "Gainsboro", "(no description available)");
			case GRAY: return new Coding("http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended", "Gray", "(no description available)");
			case SILVER: return new Coding("http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended", "Silver", "(no description available)");
			case WHITE: return new Coding("http://fhlintstone.org/demo/CodeSystem/NamedColorsBasic", "White", "(no description available)");
			case WHITE_SMOKE: return new Coding("http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended", "White_Smoke", "(no description available)");
			default:throw new FHIRException("Unexpected enum value");
		}
	}

	public String getSystem() {
		switch(this) {
			case BLACK: return "http://fhlintstone.org/demo/CodeSystem/NamedColorsBasic";
			case DARK_GRAY: return "http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended";
			case DARK_SLATE_GRAY: return "http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended";
			case DIM_GRAY: return "http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended";
			case GAINSBORO: return "http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended";
			case GRAY: return "http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended";
			case SILVER: return "http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended";
			case WHITE: return "http://fhlintstone.org/demo/CodeSystem/NamedColorsBasic";
			case WHITE_SMOKE: return "http://fhlintstone.org/demo/CodeSystem/NamedColorsExtended";
			default: return "?";
		}
	}

	public String getDisplay() {
		switch(this) {
			case BLACK: return "(no description available)";
			case DARK_GRAY: return "(no description available)";
			case DARK_SLATE_GRAY: return "(no description available)";
			case DIM_GRAY: return "(no description available)";
			case GAINSBORO: return "(no description available)";
			case GRAY: return "(no description available)";
			case SILVER: return "(no description available)";
			case WHITE: return "(no description available)";
			case WHITE_SMOKE: return "(no description available)";
			default: return "?";
		}
	}
}
