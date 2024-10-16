# Change Log
All notable changes to this project will be documented in this file, which follows the guidelines
on [Keep a CHANGELOG](http://keepachangelog.com/). This project adheres to
[Semantic Versioning](http://semver.org/).

## [Unreleased]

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
