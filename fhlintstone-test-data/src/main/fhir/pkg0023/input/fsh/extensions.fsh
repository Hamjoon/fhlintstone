Extension: PatientExtension
Id: test-extension-patient
Context: Patient
Title: "Patient Extension"
Description: "Complex Extension (extends Patient)"
* ^url = "http://fhlintstone.de/test/pkg0023/test-extension-patient"
* extension contains 
    stringField 0..* and
    fixedStringField 1..1
* extension[stringField]
  * ^definition = "The formal definition of the String Field."
  * ^short = "String Field"
  * ^comment = "A comment on the String Field."
  * value[x] only string
* extension[fixedStringField]
  * ^definition = "The formal definition of the Fixed String Field."
  * ^short = "Fixed String Field"
  * ^comment = "A comment on the Fixed String Field."
  * value[x] only string
  * valueString = "Fixed Value" (exactly)

Extension: PatientModifierExtension
Id: test-modifier-extension-patient
Context: Patient
Title: "Patient Modifier Extension"
Description: "Complex Modifier Extension (extends Patient)"
* ^url = "http://fhlintstone.de/test/pkg0023/test-modifier-extension-patient"
* . ?!
* . ^isModifierReason = "Test modifier extension for fixed value generation"
* extension contains 
    stringField 0..* and
    fixedStringField 1..1
* extension[stringField]
  * ^definition = "The formal definition of the String Field."
  * ^short = "String Field"
  * ^comment = "A comment on the String Field."
  * value[x] only string
* extension[fixedStringField]
  * ^definition = "The formal definition of the Fixed String Field."
  * ^short = "Fixed String Field"
  * ^comment = "A comment on the Fixed String Field."
  * value[x] only string
  * valueString = "Fixed Modifier Value" (exactly)
