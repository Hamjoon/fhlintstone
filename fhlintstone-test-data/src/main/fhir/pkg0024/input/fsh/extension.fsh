Extension: ExtensionPatientDate
Context: Patient
Title: "Date Extension of Patient"
Description: "Extension of Patient with a date field"
* value[x] 1..1
* value[x] only dateTime

Extension: ExtensionPatientString
Context: Patient
Title: "String Extension of Patient"
Description: "Extension of Patient with a string field"
* value[x] 1..1
* value[x] only string

Extension: ExtensionPatientInteger
Context: Patient
Title: "Integer Extension of Patient"
Description: "Extension of Patient with a integer field"
* value[x] 1..1
* value[x] only integer

Extension: ExtensionPatientBoolean
Context: Patient
Title: "Boolean Extension of Patient"
Description: "Extension of Patient with a boolean field"
* value[x] 1..1
* value[x] only boolean

Extension: ExtensionGenderString
Context: Patient
Title: "String Extension of Patient.gender"
Description: "Extension of Patient.gender with a string field"
* value[x] 1..1
* value[x] only string

Extension: ExtensionHumanNameString
Context: HumanName
Title: "String Extension of HumanName"
Description: "Extension of HumanName with a non-repeating string field"
* value[x] 1..1
* value[x] only string

Extension: ExtensionContactInteger
Context: BackboneElement
Title: "Integer Extension of Patient.contaxt"
Description: "Extension of Patient.contact with a non-repeating integer field"
* value[x] 1..1
* value[x] only integer

Extension: ExtensionSpecializedPatientLevelOne
Context: Patient
Title: "Level One Extension of SpecializedPatient"
Description: "Complex Extension on Level One (extends SpecializedPatient)"
* extension contains 
    stringField 0..1 and
    ExtensionSpecializedPatientLevelTwo named levelTwo 0..*
* extension[stringField]
  * value[x] only string

Extension: ExtensionSpecializedPatientLevelTwo
Context: Extension
Title: "Level Two Extension of SpecializedPatient"
Description: "Complex Extension on Level Two (extends the Level One Extension)"
* extension contains 
    stringField 0..1 and
    ExtensionSpecializedPatientLevelThree named levelThree 0..*
* extension[stringField]
  * value[x] only string

Extension: ExtensionSpecializedPatientLevelThree
Context: Extension
Title: "Level Three Extension of SpecializedPatient"
Description: "Complex Extension on Level Three (extends the Level Two Extension)"
* extension contains 
    stringField 0..1  
* extension[stringField]
  * value[x] only string  

Extension: ExtensionWithChoiceField
Context: Patient
Title: "Extension with choice field"
Description: "Complex Extension that contains a multi-type (choice) attribute"  
* extension contains
    data     0..1 and
    validity 1..1
* extension[data]
  * value[x] 1..1
  * value[x] only string or dateTime or boolean
* extension[validity]
  * value[x] only Period

Extension: ExtensionWithFixedValue
Context: Patient
Title: "Complex Extension with fixed values"
Description: "Complex Extension of Patient with fixed values"
* extension contains 
    stringField      0..* and
    fixedStringField 1..1
* extension[stringField]
  * value[x] only string
* extension[fixedStringField]
  * value[x] only string
  * valueString = "Fixed Value" (exactly)

Extension: ExtensionManagingOrganization
Context: Reference
Title: "Integer Extension of Patient.managingOrganization"
Description: "Extension of Patient.managingOrganization with a non-repeating integer field"
* value[x] 1..1
* value[x] only integer

Extension: ModifierExtensionWithFixedValue
Context: Patient
Title: "Complex Modifier Extension with fixed values"
Description: "Complex Modifier Extension of Patient with fixed values"
* . ?!
* . ^isModifierReason = "Test modifier extension for fixed value generation"
* extension contains 
    stringField      0..* and
    fixedStringField 1..1
* extension[stringField]
  * value[x] only string
* extension[fixedStringField]
  * value[x] only string
  * valueString = "Fixed Modifier Value" (exactly)