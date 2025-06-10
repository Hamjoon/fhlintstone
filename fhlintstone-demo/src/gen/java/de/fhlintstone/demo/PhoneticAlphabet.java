package de.fhlintstone.demo;

import jakarta.annotation.Generated;
import java.lang.String;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4.model.Coding;

/**
 * Representation of the HL7 FHIR ValueSet PhoneticAlphabetVS.
 * (http://fhlintstone.de/demo/ValueSet/PhoneticAlphabet)
 */
@Generated(
		value = "fhlintstone",
		date = "2025-06-10T11:50:51.782433100Z"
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
			case A: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "A", "Alfa");
			case B: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "B", "Bravo");
			case C: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "C", "Charlie");
			case D: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "D", "Delta");
			case E: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "E", "Echo");
			case F: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "F", "Foxtrot");
			case G: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "G", "Golf");
			case H: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "H", "Hotel");
			case I: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "I", "India");
			case J: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "J", "Juliett");
			case K: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "K", "Kilo");
			case L: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "L", "Lima");
			case M: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "M", "Mike");
			case N: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "N", "November");
			case O: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "O", "Oscar");
			case P: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "P", "Papa");
			case Q: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "Q", "Quebec");
			case R: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "R", "Romeo");
			case S: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "S", "Sierra");
			case T: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "T", "Tango");
			case U: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "U", "Uniform");
			case V: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "V", "Victor");
			case W: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "W", "Whiskey");
			case X: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "X", "Xray");
			case Y: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "Y", "Yankee");
			case Z: return new Coding("http://fhlintstone.de/demo/CodeSystem/PhoneticAlphabet", "Z", "Zulu");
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
