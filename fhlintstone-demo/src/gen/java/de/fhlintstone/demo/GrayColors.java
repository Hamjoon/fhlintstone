package de.fhlintstone.demo;

import jakarta.annotation.Generated;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4.model.Coding;

/**
 * Representation of the HL7 FHIR ValueSet GrayColorsVS.
 * (http://fhlintstone.de/demo/ValueSet/GrayColors)
 */
@Generated(
		value = "fhlintstone",
		date = "2026-08-25T08:36:47.828733400Z"
)
public enum GrayColors {
	/**
	 * Black (Black (#000000FF))
	 */
	BLACK,

	/**
	 * Dark_Gray (DarkGray (#A9A9A9FF))
	 */
	DARK_GRAY,

	/**
	 * Dark_Slate_Gray (DarkSlateGray (#2F4F4FFF))
	 */
	DARK_SLATE_GRAY,

	/**
	 * Dim_Gray (DimGray (#696969FF))
	 */
	DIM_GRAY,

	/**
	 * Gainsboro (Gainsboro (#DCDCDCFF))
	 */
	GAINSBORO,

	/**
	 * Gray (Gray (#808080FF))
	 */
	GRAY,

	/**
	 * Silver (Silver (#C0C0C0FF))
	 */
	SILVER,

	/**
	 * White (White (#FFFFFFFF))
	 */
	WHITE,

	/**
	 * White_Smoke (WhiteSmoke (#F5F5F5FF))
	 */
	WHITE_SMOKE;

	/**
	 * Attempts to determine the {@link GrayColors} value from the code provided.
	 * @param codeString the code to interpret
	 * @return the {@link GrayColors} value if the code could be interpreted
	 * @throws FHIRException if the code does not match any of the known values
	 */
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

	/**
	 * Returns the code associated with the enum value.
	 * @return the code associated with the enum value
	 */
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

	/**
	 * Attempts to determine the {@link GrayColors} value from the Coding instance provided.
	 * @param coding the Coding to interpret
	 * @return the {@link GrayColors} value if the Coding could be interpreted
	 * @throws FHIRException if the Coding system or code does not match any of the known values
	 */
	public static GrayColors fromCoding(Coding coding) throws FHIRException {
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "Black")) {
			return BLACK;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended", "Dark_Gray")) {
			return DARK_GRAY;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended", "Dark_Slate_Gray")) {
			return DARK_SLATE_GRAY;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended", "Dim_Gray")) {
			return DIM_GRAY;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended", "Gainsboro")) {
			return GAINSBORO;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended", "Gray")) {
			return GRAY;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended", "Silver")) {
			return SILVER;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "White")) {
			return WHITE;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended", "White_Smoke")) {
			return WHITE_SMOKE;
		}
		throw new FHIRException(String.format("Unknown GrayColorsVS coding %s", coding));
	}

	/**
	 * Returns a Coding instance representing the enum value.
	 * @return a Coding instance representing the enum value
	 */
	public Coding toCoding() {
		switch(this) {
			case BLACK: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "Black", "Black (#000000FF)");
				coding.setVersion("0.1.0");
				return coding;
			}
			case DARK_GRAY: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended", "Dark_Gray", "DarkGray (#A9A9A9FF)");
				coding.setVersion("0.1.0");
				return coding;
			}
			case DARK_SLATE_GRAY: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended", "Dark_Slate_Gray", "DarkSlateGray (#2F4F4FFF)");
				coding.setVersion("0.1.0");
				return coding;
			}
			case DIM_GRAY: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended", "Dim_Gray", "DimGray (#696969FF)");
				coding.setVersion("0.1.0");
				return coding;
			}
			case GAINSBORO: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended", "Gainsboro", "Gainsboro (#DCDCDCFF)");
				coding.setVersion("0.1.0");
				return coding;
			}
			case GRAY: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended", "Gray", "Gray (#808080FF)");
				coding.setVersion("0.1.0");
				return coding;
			}
			case SILVER: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended", "Silver", "Silver (#C0C0C0FF)");
				coding.setVersion("0.1.0");
				return coding;
			}
			case WHITE: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "White", "White (#FFFFFFFF)");
				coding.setVersion("0.1.0");
				return coding;
			}
			case WHITE_SMOKE: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended", "White_Smoke", "WhiteSmoke (#F5F5F5FF)");
				coding.setVersion("0.1.0");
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
			case BLACK: return "http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic";
			case DARK_GRAY: return "http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended";
			case DARK_SLATE_GRAY: return "http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended";
			case DIM_GRAY: return "http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended";
			case GAINSBORO: return "http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended";
			case GRAY: return "http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended";
			case SILVER: return "http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended";
			case WHITE: return "http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic";
			case WHITE_SMOKE: return "http://fhlintstone.de/demo/CodeSystem/NamedColorsExtended";
			default: return "?";
		}
	}

	/**
	 * Returns the display text associated with the enum value.
	 * @return the display text associated with the enum value
	 */
	public String getDisplay() {
		switch(this) {
			case BLACK: return "Black (#000000FF)";
			case DARK_GRAY: return "DarkGray (#A9A9A9FF)";
			case DARK_SLATE_GRAY: return "DarkSlateGray (#2F4F4FFF)";
			case DIM_GRAY: return "DimGray (#696969FF)";
			case GAINSBORO: return "Gainsboro (#DCDCDCFF)";
			case GRAY: return "Gray (#808080FF)";
			case SILVER: return "Silver (#C0C0C0FF)";
			case WHITE: return "White (#FFFFFFFF)";
			case WHITE_SMOKE: return "WhiteSmoke (#F5F5F5FF)";
			default: return "?";
		}
	}
}
