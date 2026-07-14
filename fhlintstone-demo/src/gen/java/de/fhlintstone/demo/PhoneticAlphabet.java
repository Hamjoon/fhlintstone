package de.fhlintstone.demo;

import jakarta.annotation.Generated;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4.model.Coding;

/**
 * Representation of the HL7 FHIR ValueSet PhoneticAlphabetVS.
 * (http://fhlintstone.de/demo/ValueSet/PhoneticAlphabet)
 */
@Generated(
		value = "fhlintstone",
		date = "2026-07-13T14:46:37.958755100Z"
)
public enum PhoneticAlphabet {
	/**
	 * A (Alfa)
	 */
	A,

	/**
	 * B (Bravo)
	 */
	B,

	/**
	 * C (Charlie)
	 */
	C,

	/**
	 * D (Delta)
	 */
	D,

	/**
	 * E (Echo)
	 */
	E,

	/**
	 * F (Foxtrot)
	 */
	F,

	/**
	 * G (Golf)
	 */
	G,

	/**
	 * H (Hotel)
	 */
	H,

	/**
	 * I (India)
	 */
	I,

	/**
	 * J (Juliett)
	 */
	J,

	/**
	 * K (Kilo)
	 */
	K,

	/**
	 * L (Lima)
	 */
	L,

	/**
	 * M (Mike)
	 */
	M,

	/**
	 * N (November)
	 */
	N,

	/**
	 * O (Oscar)
	 */
	O,

	/**
	 * P (Papa)
	 */
	P,

	/**
	 * Q (Quebec)
	 */
	Q,

	/**
	 * R (Romeo)
	 */
	R,

	/**
	 * S (Sierra)
	 */
	S,

	/**
	 * T (Tango)
	 */
	T,

	/**
	 * U (Uniform)
	 */
	U,

	/**
	 * V (Victor)
	 */
	V,

	/**
	 * W (Whiskey)
	 */
	W,

	/**
	 * X (Xray)
	 */
	X,

	/**
	 * Y (Yankee)
	 */
	Y,

	/**
	 * Z (Zulu)
	 */
	Z;

	/**
	 * Attempts to determine the {@link PhoneticAlphabet} value from the code provided.
	 * @param codeString the code to interpret
	 * @return the {@link PhoneticAlphabet} value if the code could be interpreted
	 * @throws FHIRException if the code does not match any of the known values
	 */
	public static PhoneticAlphabet fromCode(String codeString) throws FHIRException {
		if (codeString == null || "".equals(codeString)) {
			return null;
		}
		if ("A".equals(codeString)) {
			return A;
		}
		if ("B".equals(codeString)) {
			return B;
		}
		if ("C".equals(codeString)) {
			return C;
		}
		if ("D".equals(codeString)) {
			return D;
		}
		if ("E".equals(codeString)) {
			return E;
		}
		if ("F".equals(codeString)) {
			return F;
		}
		if ("G".equals(codeString)) {
			return G;
		}
		if ("H".equals(codeString)) {
			return H;
		}
		if ("I".equals(codeString)) {
			return I;
		}
		if ("J".equals(codeString)) {
			return J;
		}
		if ("K".equals(codeString)) {
			return K;
		}
		if ("L".equals(codeString)) {
			return L;
		}
		if ("M".equals(codeString)) {
			return M;
		}
		if ("N".equals(codeString)) {
			return N;
		}
		if ("O".equals(codeString)) {
			return O;
		}
		if ("P".equals(codeString)) {
			return P;
		}
		if ("Q".equals(codeString)) {
			return Q;
		}
		if ("R".equals(codeString)) {
			return R;
		}
		if ("S".equals(codeString)) {
			return S;
		}
		if ("T".equals(codeString)) {
			return T;
		}
		if ("U".equals(codeString)) {
			return U;
		}
		if ("V".equals(codeString)) {
			return V;
		}
		if ("W".equals(codeString)) {
			return W;
		}
		if ("X".equals(codeString)) {
			return X;
		}
		if ("Y".equals(codeString)) {
			return Y;
		}
		if ("Z".equals(codeString)) {
			return Z;
		}
		throw new FHIRException(String.format("Unknown PhoneticAlphabetVS code %s", codeString));
	}

	/**
	 * Returns the code associated with the enum value.
	 * @return the code associated with the enum value
	 */
	public String toCode() {
		switch(this) {
			case A: return "A";
			case B: return "B";
			case C: return "C";
			case D: return "D";
			case E: return "E";
			case F: return "F";
			case G: return "G";
			case H: return "H";
			case I: return "I";
			case J: return "J";
			case K: return "K";
			case L: return "L";
			case M: return "M";
			case N: return "N";
			case O: return "O";
			case P: return "P";
			case Q: return "Q";
			case R: return "R";
			case S: return "S";
			case T: return "T";
			case U: return "U";
			case V: return "V";
			case W: return "W";
			case X: return "X";
			case Y: return "Y";
			case Z: return "Z";
			default: return "?";
		}
	}

	/**
	 * Attempts to determine the {@link PhoneticAlphabet} value from the Coding instance provided.
	 * @param coding the Coding to interpret
	 * @return the {@link PhoneticAlphabet} value if the Coding could be interpreted
	 * @throws FHIRException if the Coding system or code does not match any of the known values
	 */
	public static PhoneticAlphabet fromCoding(Coding coding) throws FHIRException {
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "A")) {
			return A;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "B")) {
			return B;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "C")) {
			return C;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "D")) {
			return D;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "E")) {
			return E;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "F")) {
			return F;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "G")) {
			return G;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "H")) {
			return H;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "I")) {
			return I;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "J")) {
			return J;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "K")) {
			return K;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "L")) {
			return L;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "M")) {
			return M;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "N")) {
			return N;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "O")) {
			return O;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "P")) {
			return P;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "Q")) {
			return Q;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "R")) {
			return R;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "S")) {
			return S;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "T")) {
			return T;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "U")) {
			return U;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "V")) {
			return V;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "W")) {
			return W;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "X")) {
			return X;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "Y")) {
			return Y;
		}
		if (coding.is("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "Z")) {
			return Z;
		}
		throw new FHIRException(String.format("Unknown PhoneticAlphabetVS coding %s", coding));
	}

	/**
	 * Returns a Coding instance representing the enum value.
	 * @return a Coding instance representing the enum value
	 */
	public Coding toCoding() {
		switch(this) {
			case A: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "A", "Alfa");
				coding.setVersion("0.1.0");
				return coding;
			}
			case B: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "B", "Bravo");
				coding.setVersion("0.1.0");
				return coding;
			}
			case C: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "C", "Charlie");
				coding.setVersion("0.1.0");
				return coding;
			}
			case D: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "D", "Delta");
				coding.setVersion("0.1.0");
				return coding;
			}
			case E: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "E", "Echo");
				coding.setVersion("0.1.0");
				return coding;
			}
			case F: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "F", "Foxtrot");
				coding.setVersion("0.1.0");
				return coding;
			}
			case G: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "G", "Golf");
				coding.setVersion("0.1.0");
				return coding;
			}
			case H: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "H", "Hotel");
				coding.setVersion("0.1.0");
				return coding;
			}
			case I: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "I", "India");
				coding.setVersion("0.1.0");
				return coding;
			}
			case J: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "J", "Juliett");
				coding.setVersion("0.1.0");
				return coding;
			}
			case K: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "K", "Kilo");
				coding.setVersion("0.1.0");
				return coding;
			}
			case L: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "L", "Lima");
				coding.setVersion("0.1.0");
				return coding;
			}
			case M: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "M", "Mike");
				coding.setVersion("0.1.0");
				return coding;
			}
			case N: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "N", "November");
				coding.setVersion("0.1.0");
				return coding;
			}
			case O: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "O", "Oscar");
				coding.setVersion("0.1.0");
				return coding;
			}
			case P: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "P", "Papa");
				coding.setVersion("0.1.0");
				return coding;
			}
			case Q: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "Q", "Quebec");
				coding.setVersion("0.1.0");
				return coding;
			}
			case R: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "R", "Romeo");
				coding.setVersion("0.1.0");
				return coding;
			}
			case S: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "S", "Sierra");
				coding.setVersion("0.1.0");
				return coding;
			}
			case T: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "T", "Tango");
				coding.setVersion("0.1.0");
				return coding;
			}
			case U: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "U", "Uniform");
				coding.setVersion("0.1.0");
				return coding;
			}
			case V: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "V", "Victor");
				coding.setVersion("0.1.0");
				return coding;
			}
			case W: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "W", "Whiskey");
				coding.setVersion("0.1.0");
				return coding;
			}
			case X: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "X", "Xray");
				coding.setVersion("0.1.0");
				return coding;
			}
			case Y: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "Y", "Yankee");
				coding.setVersion("0.1.0");
				return coding;
			}
			case Z: {
				final Coding coding = new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "Z", "Zulu");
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
			case A: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case B: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case C: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case D: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case E: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case F: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case G: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case H: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case I: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case J: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case K: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case L: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case M: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case N: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case O: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case P: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case Q: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case R: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case S: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case T: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case U: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case V: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case W: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case X: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case Y: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			case Z: return "http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet";
			default: return "?";
		}
	}

	/**
	 * Returns the display text associated with the enum value.
	 * @return the display text associated with the enum value
	 */
	public String getDisplay() {
		switch(this) {
			case A: return "Alfa";
			case B: return "Bravo";
			case C: return "Charlie";
			case D: return "Delta";
			case E: return "Echo";
			case F: return "Foxtrot";
			case G: return "Golf";
			case H: return "Hotel";
			case I: return "India";
			case J: return "Juliett";
			case K: return "Kilo";
			case L: return "Lima";
			case M: return "Mike";
			case N: return "November";
			case O: return "Oscar";
			case P: return "Papa";
			case Q: return "Quebec";
			case R: return "Romeo";
			case S: return "Sierra";
			case T: return "Tango";
			case U: return "Uniform";
			case V: return "Victor";
			case W: return "Whiskey";
			case X: return "Xray";
			case Y: return "Yankee";
			case Z: return "Zulu";
			default: return "?";
		}
	}
}
