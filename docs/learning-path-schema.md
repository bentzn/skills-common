<!-- Author Claude/bentzn -->
<!-- Copyright 2026 bentzn -->
<!-- SPDX-License-Identifier: Apache-2.0 -->
# Learning path format — schemaVersion 1

Format of a learning path file: one path, such as an introduction, and its lessons in order. A lesson is text:
headings, paragraphs and lists. The service serves the file as stored; the player shows the path's lessons on one
page and each lesson on a page of its own.

The files are `*.json` in the directory `lessons/` inside the course directory (`skills.lessons-dir` overrides
it). The file name without `.json` is the path's id: `lessons/basics.json` is `basics`.

---

## 1. File rules

| Rule | Value |
|---|---|
| Encoding | UTF-8, no BOM |
| Syntax | Strict JSON (RFC 8259): no comments, no trailing commas |
| Unknown fields | Not allowed anywhere. They are a validation error |

---

## 2. Structure

```
{
  schemaVersion: 1
  path: { title, qualification?, summary, flashcards? }
  lessons: [
    {
      id
      title
      minutes
      objectives?: [objective id, ...]
      units?: [knowledge unit id, ...]
      body: [ { h: text } | { p: text } | { ul: [text, ...] }, ... ]
    },
    ...
  ]
}
```

`?` = optional.

---

## 3. Field reference

### 3.1 `path`

| Field | Rules |
|---|---|
| `title` | Non-empty. Shown as the path's name |
| `qualification` | Id of the qualification the path prepares for, e.g. `Q-BASIC`: `Q-` and upper-case letters, digits and `-` |
| `summary` | Non-empty. One or two sentences: what the path covers and for whom |
| `flashcards` | Id of a course in the course directory (`basics_cards` for `basics_cards.json`): the path's flashcards. The path's page shows them as one more item after the lessons |

### 3.2 Lesson

| Field | Rules |
|---|---|
| `id` | Lower-case letters, digits and `-`, starting with a letter or digit. Unique within the file. Stable: it is the lesson's address |
| `title` | Non-empty |
| `minutes` | Integer > 0: the time the lesson is meant to take |
| `objectives` | Non-empty if present. Ids of the objectives the lesson serves (`OBJ-E00`, `OBJ-P01.02`), none twice |
| `units` | Non-empty if present. Ids of the knowledge units the lesson teaches (`KU-A01.001`), in the order taught, none twice |
| `body` | Non-empty. The lesson text, block by block |

### 3.3 Body blocks

A block is an object with exactly one field.

| Block | Shown as |
|---|---|
| `{ "h": text }` | A heading inside the lesson |
| `{ "p": text }` | A paragraph |
| `{ "ul": [text, ...] }` | A bulleted list; at least one item |

---

## 4. Text conventions

Every text is non-empty and has no leading or trailing whitespace. It is plain text: HTML is never interpreted.
Inline code is wrapped in single backticks, in pairs. A paragraph may also hold a code block between ```` ``` ````
fences, as in the course format; headings, list items, titles and the summary may not.

---

## 5. Ids of the site's own

`qualification`, `objectives` and `units` name things the site defines, such as the entries of its syllabus. The
service checks their form (section 3) and nothing else: whether an id exists is for the site to check in its own tests.

---

## 6. Example

```json
{
  "schemaVersion": 1,
  "path": { "title": "Basics", "qualification": "Q-BASIC", "summary": "Ledgers in plain language." },
  "lessons": [
    {
      "id": "what-a-ledger-is",
      "title": "What a ledger is",
      "minutes": 5,
      "objectives": ["OBJ-E00", "OBJ-E01"],
      "units": ["KU-A01.001"],
      "body": [
        { "h": "Ledgers" },
        { "p": "A ledger is a record of who owns what and who owes what to whom." },
        { "ul": ["A ledger records who owns what.", "A shared ledger replaces separate copies."] }
      ]
    }
  ]
}
```
