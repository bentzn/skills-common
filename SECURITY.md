<!-- Author Claude/bentzn -->
<!-- Copyright 2026 bentzn -->
<!-- SPDX-License-Identifier: Apache-2.0 -->
# Security

Reviewed 2026-12-25 for 0.1.0

Release class: D - see [Publishing security classes](https://github.com/raposza/raposza#publishing-security-classes)

Class D is for a public library. Before a release the build, the unit tests with SpotBugs, a scan for secrets, a
check of every dependency and plugin against known advisories, and a review of every change have passed on the
released source within the last 24 hours.

## Reporting a vulnerability

Write to th@bentzn.com. A report sent by any other route may not reach anyone.

Include what you did, what happened and what you expected, in enough detail to reproduce it. A proof of concept is
welcome. A scanner report without one is not a report.

No response time is promised. This is a small project.

## What this is

A library for a Spring Boot web application, the site. It adds a static player and an API for courses and learning
paths. It starts no process and opens no port: the site's own configuration decides where the application listens.
There is no login, no account and no stored score. Everything the library serves is public to whoever reaches the
site, unless the site puts access control in front of it.

## What it answers to

- Read only: `GET /api/site`, `GET /api/courses`, `GET /api/courses/{id}`, `GET /api/paths`, `GET /api/paths/{id}`,
  `GET /api/audio/manifest.json`, `GET /api/audio/{sha256}.mp3`, and the static files of the player and of the
  report page.
- Where `skills.review-dir` is set: `GET /api/review/{path}/{lesson}` and `PUT /api/review/{path}/{lesson}/{block}`.
  They have no login: whoever reaches the site can read and overwrite the check of the audio. Set the property only
  where access control in front of the site admits the editor alone. That the player shows the editor's pages on some
  host names only is no access control.
- Where `skills.stats-dir` is set: `POST /api/stats/event` and `GET /stats/report`. They have no login: whoever
  reaches the site can add events and read the report. Protect `/stats` in front of the site, and leave
  `/api/stats/event` open for the player. The counts are what was posted, not proof of use.
- Without those two properties, which is the default, these addresses answer 404 and the library writes nothing.

## Files

- Course files, learning path files and lesson audio are read from their directories and never written. An id must
  match `[A-Za-z0-9_-][A-Za-z0-9._-]*`, so it cannot hold a path separator or start with a dot, and cannot name a
  file outside its directory. Of the audio directory only `manifest.json` and files named by 64 lowercase
  hexadecimal digits and `.mp3` are served.
- Whoever can write to these directories decides what the site serves. Let only the operator write there.
- Course and learning path files are validated before they are served. One that fails is logged and left out; a valid
  one is served as stored, every field included.
- The check of the audio is stored as one file per lesson, only for a path and a lesson the site has and a block the
  lesson has. A comment is at most 20,000 characters.
- The statistics are stored as one file per UTC day. An event holds the time, a random id, which page was opened, a
  country and whether the browser says it is a mobile one: no IP address, no user agent, no name, no score. The
  country is looked up in the table `skills.geoip-file`, and the address is then dropped. Files older than
  `skills.stats-days` are deleted. A day's file stops growing at 64 MiB; later events of that day are dropped.
- The address for that lookup is taken from the header `X-Real-IP` only when the request comes from loopback, that is
  from a reverse proxy on the same machine, and from the connection otherwise. The cookie is marked Secure when the
  request came over TLS or the header `X-Forwarded-Proto` says so.

## In the browser

- Text from course and learning path files is inserted as text, never as HTML, so a file cannot bring markup or
  script into the player. Reference links must be `https://`; they open with `rel="noopener noreferrer"`.
- The library's pages load scripts and styles from the site itself and from nowhere else. `site/site.css` and
  `site/site.js` are the site's own: what they load is the site's responsibility.
- Two cookies, and only where the statistics are recorded: `rs_learner`, a random id, HttpOnly and SameSite=Lax; and
  `rs_notice`, set when the visitor has acknowledged the notice about it.
- No security headers are set, such as Content-Security-Policy. Set them in the site or in front of it.

## Limits

- There is no rate limit. The directories are listed on every request, and each event adds a line to a file. Put a
  reverse proxy with limits in front of a public site.
- There is no limit on the size of a course or learning path file.

## Dependencies

At run time `spring-boot-starter-webmvc` and what it brings, in the versions Spring Boot 4.2.1 manages. A site that
sets another Spring Boot version gets the versions of that one.
