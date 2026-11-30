# Change Log
All notable changes to this project will be documented in this file, which follows the guidelines
on [Keep a CHANGELOG](http://keepachangelog.com/). This project adheres to
[Semantic Versioning](http://semver.org/).

## [Unreleased]
### Security
- Compile against the Maven 3.9.16 APIs instead of 3.6.3, as `provided` dependencies along with `enforcer-api`, so
  the vulnerable `maven-core` and `maven-compat` 3.6.3
  ([CVE-2021-26291](https://www.cve.org/CVERecord?id=CVE-2021-26291)) are no longer carried onto the enforcer
  plugin's classpath. At runtime the rule uses the APIs of the Maven running the build

## [17.0.2] - 2026-11-30
### Fixed
- The latest-version rules (MoJ interfaces, core domain, service parent pom) now compare a dependency only with
  released versions that have the same major version, which is the Java version. They used to compare with the
  `RELEASE` version, the one deployed most recently, so once Java 25 releases were deployed, a Java 17 build
  using the latest Java 17 release failed (e.g. usersgroups-query-api 17.104.51 against 25.104.52). Snapshots are
  ignored, and a 17.103.x version is still required to move to a newer 17.104.x release.

## [17.0.1] - 2024-10-18
### Changed
- Latest service parent pom enforcer rule should ignore patch version while verifying current version with latest available release version

## [17.0.0] - 2024-07-16
### Added
- Add enforcer rules to verify core domain and service parent pom on latest release version

### Changed
- Rename RequireLatestVersionsRule to RequireLatestMojInterfaceRule

## [11.0.0-M1] - 2021-05-20
### Changed
- Updated to Java 11
- Updated maven-parent-pom to 11.0.0-M3
- Updated common-bom to 11.0.0-M7
- Updated enforcer-api to 3.0.0-M3
- Updated maven to 3.6.3

## [1.2.0] - 2019-06-24
### Added
- Check all framework plugin types

## [1.1.1] - 2016-12-07

### Fixed
- Only consider release versions not snapshots

## [1.1.0] - 2016-12-06

### Changed
- Reimplemented artifact discovery to use standard Maven classes rather than Artifactory-specific REST calls.

## [1.0.2] - 2016-11-09

### Added

- Initial release

[Unreleased]: https://github.com/CJSCommonPlatform/require-latest-versions-enforcer-rule/compare/release-1.1.1...HEAD
[1.1.1]: https://github.com/CJSCommonPlatform/require-latest-versions-enforcer-rule/compare/release-1.1.0...release-1.1.1
[1.1.0]: https://github.com/CJSCommonPlatform/require-latest-versions-enforcer-rule/compare/release-1.0.2...release-1.1.0
[1.0.2]: https://github.com/CJSCommonPlatform/require-latest-versions-enforcer-rule/commits/release-1.0.2
