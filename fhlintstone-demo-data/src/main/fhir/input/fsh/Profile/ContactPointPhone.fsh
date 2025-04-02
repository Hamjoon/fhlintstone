//
// Demonstration of a derivation of ContactPoint with a fixed element value
// and an invariant.
//
Profile: ContactPointPhone
Id: prof-contact-point-phone
Parent: ContactPoint
Title: "Phone Number"
Description: "German phone number as a ContactPoint"
* ^url = "http://fhlintstone.org/demo/StructureDefinition/ContactPointPhone"

* value 1..1 
* value obeys phone-ger-1
* system = #phone

Invariant: phone-ger-1
Description: "Phone number must have the prefix +49 for Germany and no separation characters. A maximum of 15 digits area allowed by ITU-T E.164."
* severity = #warning
* expression = "matches('\+49[0-9]{3,13}')"
