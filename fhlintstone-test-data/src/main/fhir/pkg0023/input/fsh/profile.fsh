Profile: FixedIdentifier
Id: fixed-identifier
Parent: Identifier
Title: "Fixed Identifier"
Description: "Identifier with fixed type"
* ^url = "http://fhlintstone.de/test/pkg0023/fixed-identifier"
* type = $identifier-type#MR (exactly)

Profile: PatternIdentifier
Id: pattern-identifier
Parent: Identifier
Title: "Pattern Identifier"
Description: "Identifier with patterned type"
* ^url = "http://fhlintstone.de/test/pkg0023/pattern-identifier"
* type = $identifier-type#MR

Profile: TestPatient
Id: test-patient
Parent: Patient
Title: "Test Patient"
Description: "Test Patient with fixed values"
* ^url = "http://fhlintstone.de/test/pkg0023/test-patient"

// meta.profile is excluded from the fixed values because it is set via annotation
* meta.profile = "http://fhlintstone.de/test/pkg0023/test-patient"

* extension contains
    PatientExtension named myExtension 0..*   
* extension[PatientExtension]
  * ^definition = "The formal definition of the Patient Extension."
  * ^short = "Short: Extension"
  * ^comment = "A comment on the Patient Extension."

// fixed value of a code attribute
* language = #en-NZ (exactly)

// fixed value of a boolean attribute
* active = true (exactly)

// fixed value of an integer attribute
* multipleBirth[x] only integer
* multipleBirth[x] = 0 (exactly)

// pattern for a coding attribute
* maritalStatus.coding = http://terminology.hl7.org/CodeSystem/v3-MaritalStatus#UNK "not recorded"

// pattern for a string attribute
* maritalStatus.text = "not recorded"

// pattern of a code in a nested class
* address.use = http://hl7.org/fhir/address-type#postal "postal"

// fixed value of a string in a nested class
* address.line = "FooBar 42" (exactly)
