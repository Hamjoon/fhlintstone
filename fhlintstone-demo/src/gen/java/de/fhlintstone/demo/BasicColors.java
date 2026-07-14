package de.fhlintstone.demo;

import jakarta.annotation.Generated;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4.model.Coding;

/**
 * Representation of the HL7 FHIR ValueSet BasicColorsVS.
 * (http://fhlintstone.de/demo/ValueSet/BasicColors)
 */
@Generated(
		value = "fhlintstone",
		date = "2026-07-13T14:46:37.935752500Z"
)
public enum BasicColors {
	/**
	 * Black (Black (#000000FF))
	 */
	BLACK,

	/**
	 * Blue (Blue (#0000FFFF))
	 */
	BLUE,

	/**
	 * Cyan (Cyan (#00FFFFFF))
	 */
	CYAN,

	/**
	 * Dark_Red (DarkRed (#8B0000FF))
	 */
	DARK_RED,

	/**
	 * Lime (Lime (#00FF00FF))
	 */
	LIME,

	/**
	 * Magenta (Magenta (#FF00FFFF))
	 */
	MAGENTA,

	/**
	 * White (White (#FFFFFFFF))
	 */
	WHITE,

	/**
	 * Yellow (Yellow (#FFFF00FF))
	 */
	YELLOW;

	/**
	 * Attempts to determine the {@link BasicColors} value from the code provided.
	 * @param codeString the code to interpret
	 * @return the {@link BasicColors} value if the code could be interpreted
	 * @throws FHIRException if the code does not match any of the known values
	 */
	public static BasicColors fromCode(String codeString) throws FHIRException {
		if (codeString == null || "".equals(codeString)) {
			return null;
		}
		if ("Black".equals(codeString)) {
			return BLACK;
		}
		if ("Blue".equals(codeString)) {
			return BLUE;
		}
		if ("Cyan".equals(codeString)) {
			return CYAN;
		}
		if ("Dark_Red".equals(codeString)) {
			return DARK_RED;
		}
		if ("Lime".equals(codeString)) {
			return LIME;
		}
		if ("Magenta".equals(codeString)) {
			return MAGENTA;
		}
		if ("White".equals(codeString)) {
			return WHITE;
		}
		if ("Yellow".equals(codeString)) {
			return YELLOW;
		}
		throw new FHIRException(String.format("Unknown BasicColorsVS code %s", codeString));
	}

	/**
	 * Returns the code associated with the enum value.
	 * @return the code associated with the enum value
	 */
	public String toCode() {
		switch(this) {
			case BLACK: return "Black";
			case BLUE: return "Blue";
			case CYAN: return "Cyan";
			case DARK_RED: return "Dark_Red";
			case LIME: return "Lime";
			case MAGENTA: return "Magenta";
			case WHITE: return "White";
			case YELLOW: return "Yellow";
			default: return "?";
		}
	}

	/**
	 * Attempts to determine the {@link BasicColors} value from the Coding instance provided.
	 * @param coding the Coding to interpret
	 * @return the {@link BasicColors} value if the Coding could be interpreted
	 * @throws FHIRException if the Coding system or code does not match any of the known values
	 */
	public static BasicColors fromCoding(Coding coding) throws FHIRException {
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "Black")) {
			return BLACK;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "Blue")) {
			return BLUE;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "Cyan")) {
			return CYAN;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "Dark_Red")) {
			return DARK_RED;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "Lime")) {
			return LIME;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "Magenta")) {
			return MAGENTA;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "White")) {
			return WHITE;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "Yellow")) {
			return YELLOW;
		}
		throw new FHIRException(String.format("Unknown BasicColorsVS coding %s", coding));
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
			case BLUE: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "Blue", "Blue (#0000FFFF)");
				coding.setVersion("0.1.0");
				return coding;
			}
			case CYAN: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "Cyan", "Cyan (#00FFFFFF)");
				coding.setVersion("0.1.0");
				return coding;
			}
			case DARK_RED: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "Dark_Red", "DarkRed (#8B0000FF)");
				coding.setVersion("0.1.0");
				return coding;
			}
			case LIME: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "Lime", "Lime (#00FF00FF)");
				coding.setVersion("0.1.0");
				return coding;
			}
			case MAGENTA: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "Magenta", "Magenta (#FF00FFFF)");
				coding.setVersion("0.1.0");
				return coding;
			}
			case WHITE: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "White", "White (#FFFFFFFF)");
				coding.setVersion("0.1.0");
				return coding;
			}
			case YELLOW: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic", "Yellow", "Yellow (#FFFF00FF)");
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
			case BLUE: return "http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic";
			case CYAN: return "http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic";
			case DARK_RED: return "http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic";
			case LIME: return "http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic";
			case MAGENTA: return "http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic";
			case WHITE: return "http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic";
			case YELLOW: return "http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic";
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
			case BLUE: return "Blue (#0000FFFF)";
			case CYAN: return "Cyan (#00FFFFFF)";
			case DARK_RED: return "DarkRed (#8B0000FF)";
			case LIME: return "Lime (#00FF00FF)";
			case MAGENTA: return "Magenta (#FF00FFFF)";
			case WHITE: return "White (#FFFFFFFF)";
			case YELLOW: return "Yellow (#FFFF00FF)";
			default: return "?";
		}
	}
}
