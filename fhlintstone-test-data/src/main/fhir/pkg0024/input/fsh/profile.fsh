// ===== structures ===============================================================================

Profile: ExtendedAddress
Parent: Address
Title: "Extended Address"
Description: "Extended Address with structured line information"
* line
  * extension 
    * ^slicing.discriminator.type = #value
    * ^slicing.discriminator.path = "url"
    * ^slicing.rules = #open
  * extension contains $iso21090-ADXP-streetName   named streetName  0..1 and
                       $iso21090-ADXP-houseNumber  named houseNumber 0..1 and
                       $iso21090-ADXP-houseNumber  named houseNumber2 0..1

Profile: FixedIdentifier
Parent: Identifier
Title: "Fixed Identifier"
Description: "Identifier with fixed type"
* type = $identifier-type#MR (exactly)

Profile: PatternIdentifier
Parent: Identifier
Title: "Pattern Identifier"
Description: "Identifier with patterned type"
* type = $identifier-type#MR

Profile: PatientGeneral
Parent: Patient
Title: "General Patient"
Description: "General Patient (first level of derivation)"
* extension contains ExtensionPatientDate    named dateExt     0..1 and
                     ExtensionPatientString  named stringsExt  0..* and
                     ExtensionPatientInteger named integersExt 1..* and
                     ExtensionPatientBoolean named booleanExt  1..1
// TODO #161 disabled until top-level classes for anonymous nested types are supported
// * name.extension contains ExtensionHumanNameString named stringExt   0..1
* gender
  * extension contains ExtensionGenderString named genderExt 0..1
* contact.extension contains ExtensionContactInteger named integerExt  0..1
* managingOrganization.extension contains ExtensionManagingOrganization named integerExt 0..1

Profile: PatientSpecialized
Parent: PatientGeneral
Title: "Specialized Patient"
Description: "Specialized Patient (second level of derivation)"
* address only ExtendedAddress
* extension contains ExtensionSpecializedPatientLevelOne named levelOneExt 0..1 and
                     ExtensionWithChoiceField            named choiceExt   0..*

Profile: PatientFixed
Parent: PatientGeneral
Title: "Patient with Fixed Values"
Description: "Patient with some fixed and pattern values set"
* extension contains ExtensionWithFixedValue named fixedExt 0..*
* modifierExtension contains ModifierExtensionWithFixedValue named modifierFixedExt 0..*
* language = #en-NZ (exactly)
* active = true (exactly)
* multipleBirth[x] only integer
* multipleBirth[x] = 0 (exactly)
* maritalStatus.coding = http://terminology.hl7.org/CodeSystem/v3-MaritalStatus#UNK "not recorded"
* maritalStatus.text = "not recorded"
* address.type = http://hl7.org/fhir/address-type#postal "postal"
* address.line = "FooBar 42" (exactly)

// ===== instances ================================================================================

Instance: SamplePatientGeneral01
InstanceOf: PatientGeneral
Description: "Sample of PatientGeneral"
* active = true
* name[+]
  * use = #official "Official"
  * text = "John Doe"
  * family = "Doe"
  * given = "John"
* gender = #male
  * extension[genderExt].valueString = "GenderExtString"
// TODO #161 disabled until top-level classes for anonymous nested types are supported
//  * extension[stringExt].valueString = "String on Name"
* contact[+]
  * relationship.coding = http://terminology.hl7.org/CodeSystem/v2-0131#C "Emergency Contact"
  * name
    * use = #official "Official"
    * text = "Jane Doe"
    * family = "Doe"
    * given = "Jane"
  * extension[integerExt].valueInteger = 7
* extension[dateExt].valueDateTime = "2024-01-02T03:04:05+06:00"
* extension[stringsExt][+].valueString = "String 1"
* extension[stringsExt][+].valueString = "String 2"
* extension[stringsExt][+].valueString = "String 3"
* extension[integersExt][+].valueInteger = 1
* extension[integersExt][+].valueInteger = 2
* extension[integersExt][+].valueInteger = 42
* extension[booleanExt].valueBoolean = true
* managingOrganization
  * extension[integerExt].valueInteger = 21
  * reference = "urn:uid:8db0281e-c542-4895-af78-27cf0665030f"
  * type = "Organization"
  * display = "Some Organization"

Instance: SamplePatientSpecialized01
InstanceOf: PatientSpecialized
Description: "Sample of PatientSpecialized"
* active = true
* name[+]
  * use = #official "Official"
  * text = "John Doe"
  * family = "Doe"
  * given = "John"
* address[+]
  * line[+] = "Sample Street 42a"
    * extension[streetName].valueString  = "Sample Street"
    * extension[houseNumber].valueString = "42a"
    * extension[houseNumber2].valueString = "44"
  * city = "Smalltown"
  * postalCode = "12345"
  * country = "NZ"
* extension[integersExt][+].valueInteger = 42
* extension[booleanExt].valueBoolean = true
* extension[levelOneExt]
  * extension[stringField].valueString = "Level One String"
  * extension[levelTwo][+]
    * extension[stringField].valueString = "Level Two A String"
    * extension[levelThree][+]
      * extension[stringField].valueString = "Level Three A1 String"
    * extension[levelThree][+]
      * extension[stringField].valueString = "Level Three A2 String"
  * extension[levelTwo][+]
    * extension[stringField].valueString = "Level Two B String"
    * extension[levelThree][+]
      * extension[stringField].valueString = "Level Three B1 String"
    * extension[levelThree][+]
      * extension[stringField].valueString = "Level Three B2 String"     
* extension[choiceExt][+]
  * extension[data].valueString = "some string"
  * extension[validity].valuePeriod
    * start = "2020-01-01"
    * end   = "2020-12-31"
* extension[choiceExt][+]
  * extension[data].valueDateTime = "1980-02-03T05:06:07+01:00"
  * extension[validity].valuePeriod
    * start = "2021-01-01"
    * end   = "2021-12-31"
* extension[choiceExt][+]
  * extension[data].valueBoolean = true
  * extension[validity].valuePeriod
    * start = "2022-01-01"
    * end   = "2022-12-31"
