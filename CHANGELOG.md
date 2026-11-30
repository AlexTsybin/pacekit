# Changelog

All notable changes to this project will be documented
in this file.

The format is based on
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.1.1] - 2026-11-30

### Changed

- Automated Maven Central publishing via GitHub Actions.
- Automated artifact signing using a dedicated GPG signing subkey.
- Automated creation of GitHub releases.
- Release documentation links are pinned to the corresponding Git commit.

## [0.1.0] - 2026-11-29

### Added

- Type-safe distance, pace, and speed models using Kotlin value classes.
- Metric and imperial unit conversions.
- Average pace and speed calculations.
- Estimated finish time calculations with optional additional time for stops and delays.
- Support for Kotlin Duration.
- Input validation for calculation arguments and model values.
- Public API documentation with usage examples.
- Kotlin/JVM library targeting Java 11 bytecode.

  [Unreleased]: https://github.com/AlexTsybin/pacekit/compare/v0.1.1...HEAD
  [0.1.0]: https://github.com/AlexTsybin/pacekit/releases/tag/v0.1.0
  [0.1.1]: https://github.com/AlexTsybin/pacekit/compare/v0.1.0...v0.1.1