//
// The SpecializedPatient is a derivation of the GeneralPatient to demonstrate the generation of the inheritance hierarchy 
// and the handling of stacked profiles.
//
Profile: SpecializedPatient
Id: prof-specialized-patient
Parent: GeneralPatient
Title: "Specialized Profile of Patient"
Description: "Profile of the General Patient to demonstrate some more capabilities."
* ^url = "http://fhlintstone.org/demo/StructureDefinition/SpecializedPatient"

// enforce the profile in the metadata
* meta 1..1
* meta.profile 1..1                  
* meta.profile = "http://fhlintstone.org/demo/StructureDefinition/SpecializedPatient" (exactly)

// add an extension to hold some color information
* extension contains
    ColorExtension named color 0..1  
* extension[ColorExtension]
  * ^definition = "The formal definition of the Color Extension."
  * ^short      = "Color choices"
  * ^comment    = "A comment on the Color Extension."

// specify slicing of the telecom information and designate a mandatory phone numb er
* telecom
  * ^slicing.discriminator.type = #pattern
  * ^slicing.discriminator.path = "system"
  * ^slicing.rules              = #open
  * ^slicing.ordered            = false
* telecom contains phone 1..1 
* telecom[phone] only ContactPointPhone

// restrict the address to at-most a single entry and use an extended address type
* address ..1                        
* address only CustomAddress

// suppress the photo entirely
* photo 0..0                         

// specify slicing of the link information with a restricted reference type
* link
  * ^slicing.discriminator.type = #pattern
  * ^slicing.discriminator.path = "type"
  * ^slicing.rules              = #open
  * ^slicing.ordered            = false
* link contains duplicate 0..*
* link[duplicate]
  * other only Reference(Patient)
  * type = #replaces (exactly)