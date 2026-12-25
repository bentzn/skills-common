<!-- Author Claude/bentzn -->
<!-- Copyright 2026 bentzn -->
<!-- SPDX-License-Identifier: Apache-2.0 -->
# Skills Common

The engine of a training web site, as a library: learning paths of short lessons, and flashcards as hidden multiple
choice. Mobile first, no login. A site adds its content, its name and its look. Lesson audio, the audio check and the
usage statistics are optional: each is off until the site gives it a directory.

Java 21, Spring Boot 4. What changed in a release: [CHANGELOG.md](CHANGELOG.md).

## Getting it

The library is not on Maven Central. Check out the tag of a release and install it in the local Maven repository:

```
mvn clean install
```

Then name it in the site's `pom.xml`:

```xml
<dependency>
  <groupId>com.bentzn.skills</groupId>
  <artifactId>skills-common</artifactId>
  <version>0.1.0</version>
</dependency>
```

## A site

1. A Spring Boot application with the dependency `com.bentzn.skills:skills-common`. The library registers itself.
   Put the application class in a package of its own, not in `com.bentzn.skills`, whose scan would find the library's
   classes a second time.
2. Its content: course files in `courses/`, learning paths in `courses/lessons/`. The formats:
   [flashcard-course-schema.md](docs/flashcard-course-schema.md),
   [learning-path-schema.md](docs/learning-path-schema.md).
3. Its name: `skills.site.name`.
4. Its look: `src/main/resources/static/site/site.css`, which sets the tokens of
   [theme.css](src/main/resources/public/css/theme.css) it wants to change and may load fonts:

```css
@import url("/fonts/my-fonts.css");
:root {
  --skills-font-sans: "My Font", sans-serif;
  --skills-accent: #7a3e9d;
}
```

A file of the site under `static/` replaces the library's file of the same path. `static/site/site.js` is loaded on
every page of the player and is empty here; it is the place for a visitor counter.

`site.css` is loaded after every stylesheet of the library, so a rule of the site wins over the library's rule on the
same selector.

### The audio buttons

A lesson with recordings has five buttons below its title. A paragraph is a block of the lesson that has a recording.

| Class | Button | Disabled |
| --- | --- | --- |
| `audio-previous` | Previous paragraph | in the first paragraph |
| `audio-rewind` | Rewind 5 seconds | at the start of the lesson |
| `audio-play` | Listen, or Pause | never |
| `audio-forward` | Fast forward 5 seconds | at the end of the lesson |
| `audio-next` | Next paragraph | in the last paragraph |

Each also has the class `audio-btn`. The group around them has the class `audio-controls`, and `playing` while the
lesson is being read. The icon is an SVG in the element `.ico`, drawn in the button's `color`. Up to 480 px width the
library makes the buttons narrower.

```css
.audio-controls { gap: 0; }
.audio-btn { border: 0; background: none; color: var(--skills-accent); }
.audio-btn:disabled { opacity: 0.4; }
.audio-play { border-radius: 50%; background: var(--skills-accent); color: var(--skills-surface); }
.playing .audio-play { background: var(--skills-ok); }
```

## Configuration

| Property | Default | Meaning |
| --- | --- | --- |
| `skills.site.name` | `Skills` | The site's name, in the header, the page title and the notice about the cookie |
| `skills.site.banner` | empty | A line at the top of every page of the player, e.g. `Public beta`. Empty: none |
| `skills.courses-dir` | `courses` | Course directory; a relative path resolves against the working directory |
| `skills.lessons-dir` | empty | Learning path directory; empty for `lessons/` inside the course directory |
| `skills.group-order` | empty | Order of the course groups in the course list, comma separated. Groups not named, and courses without a group, follow |
| `skills.audio-dir` | empty | Lesson audio directory; empty for `audio/` inside the course directory. Absent: no lesson is read aloud |
| `skills.review-dir` | empty | Where the editor's check of the lesson audio is stored. Empty: the check is not offered |
| `skills.stats-dir` | empty | Where the usage statistics are recorded, one file per UTC day. Empty: nothing is recorded and no cookie is set |
| `skills.stats-days` | `365` | Days the statistics are kept, today included; also the lifetime of the cookie `rs_learner` |
| `skills.geoip-file` | empty | Country table for the statistics: `first,last,country` per line, plain or `.gz`. Empty: every country is unknown |

Directories are listed on every request: files added, changed or removed take effect without a restart. A file that
fails validation is logged once per change and left out.

## Addresses

| Address | What it is |
| --- | --- |
| `/` | The player |
| `GET /api/site` | `{ "name", "banner" }` |
| `GET /api/courses`, `/api/courses/{id}` | The valid courses; one course file as stored |
| `GET /api/paths`, `/api/paths/{id}` | The valid learning paths; one learning path file as stored |
| `GET /api/audio/manifest.json`, `/api/audio/{sha256}.mp3` | The lesson audio; 404 where there is none |
| `GET /api/review/{path}/{lesson}`, `PUT /api/review/{path}/{lesson}/{block}` | The audio check; 404 where it is not offered |
| `POST /api/stats/event` | Records one page opened; 404 where nothing is recorded |
| `/stats`, `GET /stats/report?from=&to=` | The report of the usage statistics. The library puts no login on it: protect `/stats` in front of the service |

The audio manifest is
`{ "schemaVersion": 1, "engine", "voice", "paths": { <path id>: { <lesson id>: [ <file name> or null, ... ] } }, "texts": { ... } }`,
one entry per block of the lesson, in order; `texts`, of the same shape, holds the text spoken.

`/api/review` has no login either. Set `skills.review-dir` only where everyone who reaches the service may edit.
The editor's pages are shown on a loopback host and on a host whose name begins with `lab.`.

## Build

`mvn clean verify`: the unit tests, one of which runs a small site over HTTP, and SpotBugs.

## Security

What the library exposes, what it stores and how to report a vulnerability: [SECURITY.md](SECURITY.md).

## License

Apache-2.0, see [LICENSE](LICENSE).
