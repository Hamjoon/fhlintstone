# Fhlintstone

## Introduction

Fhlintstone is a Java code generator to support [FHIR developers](https://hl7.org/fhir/) using the popular [HAPI FHIR](https://github.com/hapifhir) framework. 
Based on a [FHIR package](https://hl7.org/fhir/packages.html) containing a specification, it can be used to 

* generate Java enums for [ValueSets](https://www.hl7.org/fhir/valueset.html)
* generate Java classes to implement [custom resource and extension classes]( https://hapifhir.io/hapi-fhir/docs/model/custom_structures.html) and
* facilitate [handling profiles and extensions](https://hapifhir.io/hapi-fhir/docs/model/profiles_and_extensions.html) by providing builders tailored to the specific FHIR adaptations described by the package contents.

The main objectives of Fhlintstone are

* to support developers by automating repetitive tasks as much as possible,
* to produce high-quality (i.e. easily human-readable) code to support debugging,
* to support FHIR profiles and packages out-of-the-box (i.e. without local adaptation) as much as possible and
* to integrate itself into both manual and automated development workflows easily. 

The development of Fhlintstone has been initiated by and for the most part made possible with the support of [BITMARCK](https://www.bitmarck.de/). 
Fhlintstone is made available under the [Apache 2.0 License](LICENSES/Apache-2.0.txt).

## Installation

Currently, Fhlintstone is not published to a Maven artifact repository, so you have to compile and install it to your local repository before using it:

```
$ git clone https://codeberg.org/Fhlintstone/fhlintstone.git
$ cd fhlintstone
$ mvn clean install
```

Fhlintstone makes heavy use of automated tests on various levels, so the build process will likely take a few minutes to complete.

## Further Documentation

Once the installation process described above is finished, you can find the documentation in either of these locations:

* as individual files in the `target` folder of the cloned repository (e.g. `./fhlintstone-doc/target/docs`) 
* as a ZIP archive in the `target` folder of the cloned repository (e.g. `./fhlintstone-doc/target/classes`) 

You can also extract the documentation from the local repository using the following command:

```
$ mvn dependency:copy -Dartifact=de.fhlintstone:fhlintstone-doc:<VERSION>:zip -DoutputDirectory=.
```

This will provide the documentation as a ZIP archive in the current directory.

We recommended reading the user manual first.
