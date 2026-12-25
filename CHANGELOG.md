<!-- Author Claude/bentzn -->
<!-- Copyright 2026 bentzn -->
<!-- SPDX-License-Identifier: Apache-2.0 -->
# Changelog

## 0.1.0 - 2026-12-25

The first public release.

- The engine of a training web site, as a library that a Spring Boot application takes as a dependency: learning paths
  of short lessons, and flashcards as hidden multiple choice. The site adds its content, its name and its look.
- Course and learning path files are read from directories and checked before they are served; the formats are in
  `docs/`.
- Lesson audio, optional: a lesson with recordings has five buttons, previous paragraph, rewind 5 seconds, play or
  pause, fast forward 5 seconds and next paragraph. A site can style each of them.
- A check of the lesson audio for the site's editor, optional.
- Usage statistics without names or addresses, with a report, optional.
